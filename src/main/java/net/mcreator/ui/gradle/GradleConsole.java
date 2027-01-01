/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2020 Pylo and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package net.mcreator.ui.gradle;

import com.sun.management.OperatingSystemMXBean;
import net.mcreator.Launcher;
import net.mcreator.gradle.*;
import net.mcreator.io.OutputStreamEventHandler;
import net.mcreator.java.ClassFinder;
import net.mcreator.java.DeclarationFinder;
import net.mcreator.java.ProjectJarManager;
import net.mcreator.java.debug.JVMDebugClient;
import net.mcreator.java.monitoring.JMXMonitorClient;
import net.mcreator.java.monitoring.JMXMonitorEventListener;
import net.mcreator.plugin.MCREvent;
import net.mcreator.plugin.events.workspace.WorkspaceTaskFinishedEvent;
import net.mcreator.preferences.PreferencesManager;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.MCreatorApplication;
import net.mcreator.ui.action.impl.gradle.ClearAllGradleCachesAction;
import net.mcreator.ui.component.ConsolePane;
import net.mcreator.ui.component.SimpleLineChart;
import net.mcreator.ui.component.util.ComponentUtils;
import net.mcreator.ui.component.util.KeyStrokes;
import net.mcreator.ui.component.util.PanelUtils;
import net.mcreator.ui.component.util.ThreadUtil;
import net.mcreator.ui.dialogs.CodeErrorDialog;
import net.mcreator.ui.ide.CodeEditorView;
import net.mcreator.ui.ide.ProjectFileOpener;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.init.UIRES;
import net.mcreator.ui.laf.themes.Theme;
import net.mcreator.ui.notifications.NotificationsRenderer;
import net.mcreator.ui.search.ISearchable;
import net.mcreator.ui.variants.modmaker.ModMaker;
import net.mcreator.util.DesktopUtils;
import net.mcreator.util.HtmlUtils;
import net.mcreator.util.math.TimeUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.gradle.tooling.*;

import javax.annotation.Nullable;
import javax.management.remote.JMXConnector;
import javax.swing.*;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.DefaultCaret;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.lang.management.MemoryMXBean;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class GradleConsole extends JPanel implements ISearchable {

	private static final Logger LOG = LogManager.getLogger("Gradle Console");

	public static final String GRADLE_SYNC_TASK = "@sync";

	private static final Pattern ANSI_REMOVER = Pattern.compile("\u001B\\[[;\\d]*m");

	private static final Color COLOR_TASK_START = new Color(0xBBD9D0);
	private static final Color COLOR_TASK_COMPLETE = new Color(0xbbe86c);
	private static final Color COLOR_UNIMPORTANT = new Color(0x7B7B7B);
	private static final Color COLOR_BRACKET = new Color(0xB0B0B0);
	private static final Color COLOR_LOGLEVEL_TRACE = new Color(0x8abeb7);
	private static final Color COLOR_LOGLEVEL_DEBUG = new Color(0xAABE92);
	private static final Color COLOR_LOGLEVEL_INFO = new Color(0x94BD68);
	private static final Color COLOR_LOGLEVEL_WARN = new Color(0xf0c674);
	private static final Color COLOR_LOGLEVEL_ERROR = new Color(0xF98771);
	private static final Color COLOR_LOGLEVEL_FATAL = new Color(0xcc6666);
	private static final Color COLOR_MARKER_CLIENTSIDE = new Color(0x81BE8D);
	private static final Color COLOR_MARKER_SERVERSIDE = new Color(0x8489A8);
	private static final Color COLOR_MARKER_MAIN = new Color(0x9BB2C7);
	private static final Color COLOR_STDERR = new Color(0x61D0AE);

	private final ConsolePane pan = new ConsolePane();

	private final List<GradleStateListener> stateListeners = new ArrayList<>();

	private final MCreator ref;

	private final JToggleButton slock = new JToggleButton(UIRES.get("16px.lock"));
	private final JToggleButton searchen = new JToggleButton(UIRES.get("16px.search"));

	public static final int READY = 0;
	public static final int RUNNING = 1;
	public static final int ERROR = -1;

	private int status = READY;
	private boolean gradleSetupTaskRunning = false;

	private final ConsoleSearchBar searchBar = new ConsoleSearchBar();

	private final SimpleLineChart cpuChart = new SimpleLineChart();
	private final SimpleLineChart memoryChart = new SimpleLineChart();

	private final JPanel monitorPanel = new JPanel();

	private CancellationTokenSource cancellationSource = GradleConnector.newCancellationTokenSource();

	// a flag to prevent infinite re-runs in case when re-run does not solve the build problem
	public boolean rerunFlag = false;

	// Gradle console may be associated with a debug client
	@Nullable private JVMDebugClient debugClient = null;

	@Nullable private JMXMonitorClient jmxMonitorClient = null;

	// crash help notification is shown at most once per session
	private static boolean crashHelpShown = false;

	public GradleConsole(MCreator ref) {
		this.ref = ref;

		pan.addHyperlinkListener(e -> {
			if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
				String url = e.getURL().toString().replace("file:", "");
				String fileurl = url.replaceAll(":[0-9]+", "");
				String[] split = url.split(":");
				int linenum = Integer.parseInt(split[split.length - 1].trim()) - 1;
				File file = new File(fileurl.replaceAll("build[/|\\\\]sources", "src"));
				if (file.exists()) { // we got the data in file format
					ProjectFileOpener.openFileAtLine(ref, file, linenum);
				} else { // we got FQDN instead
					try {
						ProjectJarManager jarManager = ref.getGenerator().getProjectJarManager();
						if (jarManager != null) {
							if (fileurl.contains(
									"/")) { // we don't have just FQDN but also module definition which we need to remove
								fileurl = fileurl.substring(fileurl.lastIndexOf("/") + 1);
							}

							DeclarationFinder.InClassPosition position = ClassFinder.fqdnToInClassPosition(
									ref.getWorkspace(), fileurl, "mod.mcreator", jarManager);

							if (position != null) {
								CodeEditorView codeEditorView = ProjectFileOpener.openFileSpecific(ref,
										position.classFileNode, position.openInReadOnly, position.caret,
										position.virtualFile);
								if (codeEditorView != null)
									codeEditorView.jumpToLine(linenum);
							}
						}
					} catch (SecurityException | IllegalArgumentException ex) {
						LOG.info("Loading JARs for code editor failed. Error: {}", ex.getMessage());
					}
				}
			}
		});

		searchBar.reinstall(pan);

		pan.setBorder(BorderFactory.createEmptyBorder(9, 0, 0, 0));

		JScrollPane mainScrollPane = new JScrollPane(pan, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		mainScrollPane.setBorder(
				BorderFactory.createMatteBorder(0, 10, 0, 0, Theme.current().getSecondAltBackgroundColor()));
		mainScrollPane.setBackground(Theme.current().getSecondAltBackgroundColor());

		JScrollBar vertical = mainScrollPane.getVerticalScrollBar();
		vertical.addAdjustmentListener(e -> {
			if (!e.getValueIsAdjusting()) {
				int maxValue = vertical.getMaximum() - vertical.getVisibleAmount();
				int currentValue = vertical.getValue();
				float fraction = (float) currentValue / (float) maxValue;

				if (slock.isSelected() && fraction > 0.99)
					slock.setSelected(false);
					// only turn off scroll lock if scrolled more than 85% above the bottom, and we have at least 2000 scroll entries
				else if (!slock.isSelected() && fraction < 0.85 && maxValue > 2000)
					slock.setSelected(true);
			}
		});

		slock.addActionListener(e -> {
			if (pan.getCaret() instanceof DefaultCaret defaultCaret) {
				defaultCaret.setUpdatePolicy(
						slock.isSelected() ? DefaultCaret.NEVER_UPDATE : DefaultCaret.ALWAYS_UPDATE);
			}
		});

		setLayout(new BorderLayout());

		setBorder(BorderFactory.createMatteBorder(0, 5, 0, 0, Theme.current().getSecondAltBackgroundColor()));

		searchBar.setVisible(false);

		JPanel outerholder = new JPanel(new BorderLayout());
		outerholder.add("North", searchBar);
		outerholder.add("Center", mainScrollPane);
		outerholder.setOpaque(false);

		searchBar.setBorder(BorderFactory.createEmptyBorder(6, 10, 5, 0));

		JLabel cpuLabel = L10N.label("performance_monitor.cpu");
		cpuLabel.setForeground(Theme.current().getAltForegroundColor());
		cpuLabel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.current().getAltBackgroundColor()));

		JLabel memoryLabel = L10N.label("performance_monitor.memory");
		memoryLabel.setForeground(Theme.current().getAltForegroundColor());
		memoryLabel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.current().getAltBackgroundColor()));

		cpuChart.setChartColor(COLOR_LOGLEVEL_INFO);
		cpuChart.setMaxPoints(3 * 60);
		cpuChart.setYLimits(0, 100);
		cpuChart.addLinkedChart(memoryChart);
		cpuChart.setLabelFormatter(d -> {
			String xLabel = Instant.ofEpochMilli((long) d[0]).atZone(ZoneId.systemDefault())
					.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
			String yLabel = String.format("%d%%", (int) Math.round(d[1]));
			return new String[] { xLabel, yLabel };
		});

		memoryChart.setChartColor(COLOR_LOGLEVEL_TRACE);
		memoryChart.setMaxPoints(3 * 60);
		memoryChart.addLinkedChart(cpuChart);
		memoryChart.setLabelFormatter(d -> {
			String xLabel = Instant.ofEpochMilli((long) d[0]).atZone(ZoneId.systemDefault())
					.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
			String yLabel = String.format("%d MB", (int) Math.round(d[1]));
			return new String[] { xLabel, yLabel };
		});

		monitorPanel.setOpaque(false);
		monitorPanel.setLayout(new GridLayout(2, 1, 15, 15));
		monitorPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
		monitorPanel.setPreferredSize(new Dimension(400, 0));
		monitorPanel.add(PanelUtils.centerAndSouthElement(cpuChart, cpuLabel));
		monitorPanel.add(PanelUtils.centerAndSouthElement(memoryChart, memoryLabel));
		monitorPanel.setOpaque(false);
		monitorPanel.setVisible(false);

		outerholder.add("East", monitorPanel);

		add("Center", outerholder);

		JToolBar options = new JToolBar(null, SwingConstants.VERTICAL);
		options.setFloatable(false);
		options.setBackground(Theme.current().getSecondAltBackgroundColor());

		searchen.setToolTipText(L10N.t("dialog.gradle_console.search"));
		searchen.setCursor(new Cursor(Cursor.HAND_CURSOR));
		options.add(searchen);

		KeyStrokes.registerKeyStroke(
				KeyStroke.getKeyStroke(KeyEvent.VK_F, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()), pan,
				new AbstractAction() {
					@Override public void actionPerformed(ActionEvent actionEvent) {
						searchen.setSelected(true);
					}
				});

		JButton buildbt = new JButton(UIRES.get("16px.build"));
		buildbt.setCursor(new Cursor(Cursor.HAND_CURSOR));
		buildbt.setToolTipText(L10N.t("dialog.gradle_console.start_build"));
		buildbt.setOpaque(false);
		buildbt.addActionListener(e -> ref.getActionRegistry().buildWorkspace.doAction());
		options.add(buildbt);

		JButton rungradletask = new JButton(UIRES.get("16px.runtask"));
		rungradletask.setCursor(new Cursor(Cursor.HAND_CURSOR));
		rungradletask.setToolTipText(L10N.t("dialog.gradle_console.run_specific_task"));
		rungradletask.setOpaque(false);
		rungradletask.addActionListener(e -> ref.getActionRegistry().runGradleTask.doAction());
		options.add(rungradletask);

		options.add(ComponentUtils.deriveFont(new JLabel(" "), 2));

		JButton cpc = new JButton(UIRES.get("16px.copyclipboard"));
		cpc.setCursor(new Cursor(Cursor.HAND_CURSOR));
		cpc.setToolTipText(L10N.t("dialog.gradle_console.copy_contents_clipboard"));
		cpc.setOpaque(false);
		cpc.addActionListener(e -> {
			StringSelection stringSelection = new StringSelection(getConsoleText());
			Clipboard clpbrd = Toolkit.getDefaultToolkit().getSystemClipboard();
			clpbrd.setContents(stringSelection, null);
		});
		options.add(cpc);

		JButton clr = new JButton(UIRES.get("16px.clear"));
		clr.setCursor(new Cursor(Cursor.HAND_CURSOR));
		clr.setToolTipText(L10N.t("dialog.gradle_console.clear"));
		clr.addActionListener(e -> {
			pan.clearConsole();
			searchBar.reinstall(pan);
		});
		clr.setOpaque(false);
		options.add(clr);
		options.add(clr);

		options.add(ComponentUtils.deriveFont(new JLabel(" "), 2));

		slock.setToolTipText(L10N.t("dialog.gradle_console.lock_scroll"));
		slock.setCursor(new Cursor(Cursor.HAND_CURSOR));
		options.add(slock);

		options.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

		setBackground(Theme.current().getSecondAltBackgroundColor());
		add("West", options);

		searchen.addChangeListener(e -> searchBar.setVisible(searchen.isSelected()));
		searchBar.addComponentListener(new ComponentAdapter() {
			@Override public void componentHidden(ComponentEvent e) {
				searchen.setSelected(false);
			}
		});
	}

	public String getConsoleText() {
		return HtmlUtils.html2text(pan.getText());
	}

	private void scrollToBottom() {
		if (!slock.isSelected() && pan.isDisplayable()) // check if pan is displayable,
			// so we don't get IllegalComponentStateException: see http://www.oreilly.com/openbook/javawt/book/ch13.pdf, page 467
			pan.setCaretPosition(pan.getDocument().getLength());
	}

	public void addGradleStateListener(GradleStateListener gradleStateListener) {
		stateListeners.add(gradleStateListener);
	}

	public void exec(String command) {
		execImpl(command, null, null, null);
	}

	public void exec(String command, @Nullable GradleTaskFinishedListener taskSpecificListener) {
		execImpl(command, taskSpecificListener, null, null);
	}

	public void exec(String command, @Nullable JVMDebugClient jvmDebugClient) {
		execImpl(command, null, null, jvmDebugClient);
	}

	@SuppressWarnings("unchecked")
	private void execImpl(String command, @Nullable GradleTaskFinishedListener taskSpecificListener,
			@Nullable ProgressListener progressListener, @Nullable JVMDebugClient optionalDebugClient) {
		status = RUNNING;

		LOG.info("Executing Gradle task: {}", command);

		final var commandTokens = command.split(" ");
		final var commands = Arrays.stream(commandTokens).filter(e -> !e.contains("--")).toArray(String[]::new);
		final var arguments = Arrays.stream(commandTokens).filter(e -> e.contains("--")).collect(Collectors.toList());
		final boolean isGradleSync = Arrays.asList(commands).contains(GRADLE_SYNC_TASK);

		ref.getBottomDockRegion().getDockStrip().repaint();
		ref.getStatusBar().reloadGradleIndicator();

		stateListeners.forEach(listener -> listener.taskStarted(command));

		StringBuffer taskOut = new StringBuffer();
		StringBuffer taskErr = new StringBuffer();

		pan.clearConsole();
		searchBar.reinstall(pan);

		if (isGradleSync) {
			append("Executing Gradle synchronization tasks", COLOR_TASK_START);
			ref.getStatusBar().setGradleMessage("Gradle sync");
		} else {
			append("Executing Gradle task: " + command, COLOR_TASK_START);
			ref.getStatusBar().setGradleMessage("Gradle: " + command);
		}

		String java_home = GradleUtils.getJavaHome();

		if (ref.getApplication() != null) {
			String deviceInfo = "Build info: MCreator " + Launcher.version.getFullString() + ", " + ref.getWorkspace()
					.getGenerator().getGeneratorName() + ", " + ref.getApplication().getDeviceInfo().getSystemBits()
					+ "-bit, " + ref.getApplication().getDeviceInfo().getRamAmountMB() + " MB, " + ref.getApplication()
					.getDeviceInfo().getOsName() + ", JVM " + ref.getApplication().getDeviceInfo().getJvmVersion()
					+ ", JAVA_HOME: " + (java_home != null ? java_home : "Default (not set)") + ", started on: "
					+ new SimpleDateFormat("yyyy-MM-dd-HH:mm:ss").format(Calendar.getInstance().getTime());
			append(deviceInfo, COLOR_UNIMPORTANT);
			taskOut.append(deviceInfo);

			if (!ref.getWorkspaceSettings().getMCreatorDependencies().isEmpty()) {
				String apiInfo = "Loaded APIs: " + ref.getWorkspaceSettings().getMCreatorDependencies().stream()
						.map(e -> e.split(":")[0]).collect(Collectors.joining(", "));
				append(apiInfo, COLOR_UNIMPORTANT);
				taskOut.append(apiInfo);
			}

			if (PreferencesManager.PREFERENCES.gradle.offline.get()) {
				append("Gradle is running in offline mode. Some features may not work properly!", COLOR_LOGLEVEL_WARN);
			}

			append(" ");
		}

		// reset mod problems
		ref.getWorkspace().resetModElementCompilesStatus();

		long millis = System.currentTimeMillis();

		if (PreferencesManager.PREFERENCES.gradle.offline.get() && gradleSetupTaskRunning) {
			JOptionPane.showMessageDialog(ref, L10N.t("dialog.gradle_console.offline_mode_message"),
					L10N.t("dialog.gradle_console.offline_mode_title"), JOptionPane.WARNING_MESSAGE);
			PreferencesManager.PREFERENCES.gradle.offline.set(false);
		}

		var projectConnection = GradleUtils.getGradleProjectConnection(ref.getWorkspace());

		ConfigurableLauncher<?> task;
		if (isGradleSync) {
			String extraSyncTask = ref.getGeneratorConfiguration().getGradleTaskFor("sync_task");
			if (extraSyncTask != null) {
				task = GradleUtils.getGradleSyncLauncher(ref.getGeneratorConfiguration(), projectConnection,
						extraSyncTask);
			} else {
				task = GradleUtils.getGradleSyncLauncher(ref.getGeneratorConfiguration(), projectConnection);
			}
		} else {
			task = GradleUtils.getGradleTaskLauncher(ref.getGeneratorConfiguration(), projectConnection, commands);

			Map<String, String> environment = GradleUtils.getEnvironment(java_home);

			if (optionalDebugClient != null) {
				this.debugClient = optionalDebugClient;
				this.debugClient.init(environment, cancellationSource.token());
				if (ref instanceof ModMaker modMaker)
					modMaker.getDebugPanel().startDebug(this.debugClient);
			} else {
				this.debugClient = null;
			}

			// We make sure only one monitor runs for server run where client is run too
			if (PreferencesManager.PREFERENCES.gradle.enablePerformanceMonitor.get()) {
				if (this.jmxMonitorClient == null || !this.jmxMonitorClient.isActive()) {
					this.jmxMonitorClient = new JMXMonitorClient(environment, new JMXMonitorEventListener() {

						private boolean initial = true;

						@Override public void connected(JMXConnector jmxConnector) {
							cpuChart.clear();
							memoryChart.clear();
							monitorPanel.setVisible(true);
						}

						@Override public void disconnected() {
							monitorPanel.setVisible(false);
						}

						@Override public void dataRefresh(MemoryMXBean memoryMXBean, OperatingSystemMXBean osMXBean) {
							if (initial) {
								memoryChart.setYLimits(0,
										(double) memoryMXBean.getHeapMemoryUsage().getMax() / 1024 / 1024);

								initial = false;
							}

							long timestamp = System.currentTimeMillis();

							cpuChart.addPoint(timestamp, osMXBean.getProcessCpuLoad() * 100);
							memoryChart.addPoint(timestamp, (double) (memoryMXBean.getHeapMemoryUsage().getUsed()
									+ memoryMXBean.getNonHeapMemoryUsage().getUsed()) / 1024 / 1024);
						}
					}, 1000);
				}
			}

			task.setEnvironmentVariables(environment);
		}

		if (PreferencesManager.PREFERENCES.gradle.offline.get())
			arguments.add("--offline");

		task.addArguments(arguments);

		task.withCancellationToken(cancellationSource.token());

		task.setStandardOutput(new OutputStreamEventHandler(rawLine -> SwingUtilities.invokeLater(() -> {
			String line = ANSI_REMOVER.matcher(rawLine).replaceAll("");

			taskOut.append(line).append("\n");

			if (line.startsWith("Note: Some input files use or ov"))
				return;
			if (line.startsWith("Note: Recompile with -Xlint"))
				return;
			if (line.startsWith("Note: Some input files use unch"))
				return;
			if (line.contains("Advanced terminal features are not available in this environment"))
				return;
			if (line.contains("Disabling terminal, you're running in an unsupported environment"))
				return;
			if (line.contains("uses or overrides a deprecated API"))
				return;
			if (line.contains("unchecked or unsafe operations"))
				return;
			if (line.startsWith("Deprecated Gradle features were used"))
				return;
			if (line.startsWith("WARNING: (c) 2020 Microsoft Corporation."))
				return;
			if (line.contains("to show the individual deprecation warnings and determine"))
				return;
			if (line.contains("#sec:command_line_warnings"))
				return;
			if (line.startsWith("*** Started working on "))
				return;
			if (line.contains("Problems report is available at:"))
				return;

			if (line.startsWith("WARNING: This project is configured to use the official obfuscation")) {
				append("The code of this workspace uses official obfuscation mappings provided by Mojang. These mappings fall under their associated license you should be fully aware of.",
						COLOR_LOGLEVEL_WARN);
				append("(c) 2020 Microsoft Corporation. These mappings are provided \"as-is\" and you bear the risk of using them. You may copy and use the mappings for development purposes,",
						COLOR_BRACKET);
				append("but you may not redistribute the mappings complete and unmodified. Microsoft makes no warranties, express or implied, with respect to the mappings provided here.",
						COLOR_BRACKET);
				append("Use and modification of this document or the source code (in any form) of Minecraft: Java Edition is governed by the Minecraft End User License Agreement available",
						COLOR_BRACKET);
				append("at https://account.mojang.com/documents/minecraft_eula.", COLOR_BRACKET);
				append(" ");
				return;
			}

			if (line.startsWith(":") || line.startsWith(">")) {
				if (line.contains(" UP-TO-DATE") || line.contains(" NO-SOURCE") || line.contains(" SKIPPED")
						|| line.contains(" FROM-CACHE"))
					appendPlainText(line, COLOR_UNIMPORTANT);
				else
					appendPlainText(line, Theme.current().getForegroundColor());
			} else if (line.startsWith("BUILD SUCCESSFUL")) {
				append(" ");
				appendPlainText(line, COLOR_TASK_COMPLETE);
			} else {
				appendAutoColor(line);
			}
		})));

		task.setStandardError(new OutputStreamEventHandler(line -> SwingUtilities.invokeLater(() -> {
			taskErr.append(line).append("\n");

			if (line.startsWith("[")) {
				appendAutoColor(line);
			} else {
				if (line.startsWith("Note: Some input files use or ov"))
					return;
				if (line.startsWith("Note: Recompile with -Xlint"))
					return;
				if (line.startsWith("Note: Some input files use unch"))
					return;
				if (line.contains("uses or overrides a deprecated API"))
					return;
				if (line.contains("unchecked or unsafe operations"))
					return;
				if (line.startsWith("WARNING: An illegal reflective access"))
					return;
				if (line.startsWith("WARNING: Illegal reflective access"))
					return;
				if (line.startsWith("WARNING: Please consider reporting this"))
					return;
				if (line.startsWith("WARNING: Use --illegal-access=warn to enable"))
					return;
				if (line.startsWith("WARNING: All illegal access operations will"))
					return;
				if (line.startsWith("SLF4J: "))
					return;
				if (line.startsWith("Cannot inject duplicate file mcp/client/Start.class"))
					return;

				if (line.startsWith("Picked up JAVA_TOOL_OPTIONS: "))
					append(line, COLOR_UNIMPORTANT);
				else
					append(line, COLOR_STDERR);
			}
		})));

		task.addProgressListener(
				(ProgressListener) event -> ref.getStatusBar().setGradleMessage(event.getDescription()));

		if (progressListener != null) {
			task.addProgressListener(progressListener);
		}

		ResultHandler<Void> resultHandler = new ResultHandler<>() {
			@Override public void onComplete(Void result) {
				SwingUtilities.invokeLater(() -> {
					ref.getWorkspace().checkFailingGradleDependenciesAndClear(); // clear flag without checking

					succeed();
					MCREvent.event(new WorkspaceTaskFinishedEvent.TaskSuccessful(ref));
					taskComplete(GradleResultCode.STATUS_OK);
				});
			}

			@Override public void onFailure(GradleConnectionException failure) {
				SwingUtilities.invokeLater(() -> {
					AtomicBoolean errorhandled = new AtomicBoolean(false);

					boolean workspaceReportedFailingGradleDependencies = ref.getWorkspace()
							.checkFailingGradleDependenciesAndClear();

					if (failure instanceof BuildException) {
						if (GradleErrorDecoder.doesErrorSuggestRerun(taskErr.toString() + taskOut)) {
							if (!rerunFlag) {
								rerunFlag = true;

								LOG.warn("Gradle task suggested re-run. Attempting re-running task: {}", command);

								// Re-run the same command with the same listener
								execImpl(command, taskSpecificListener, progressListener, debugClient);

								return;
							}
						} else if (GradleErrorDecoder.isErrorDueToJMXPortIssues(taskErr.toString() + taskOut)) {
							if (!rerunFlag) {
								rerunFlag = true;

								LOG.warn(
										"Gradle task failed due to JMX port issues. Disabling JMX and attempting re-running task: {}",
										command);

								PreferencesManager.PREFERENCES.gradle.enablePerformanceMonitor.set(false);

								// Re-run the same command with the same listener
								execImpl(command, taskSpecificListener, progressListener, debugClient);

								return;
							}
						} else if (workspaceReportedFailingGradleDependencies
								|| GradleErrorDecoder.isErrorCausedByCorruptedCaches(taskErr.toString() + taskOut)) {
							AtomicBoolean shouldReturn = new AtomicBoolean(false);
							ThreadUtil.runOnSwingThreadAndWait(() -> {
								Object[] options = { "Clear Gradle caches", "Clear entire Gradle folder",
										"<html><font color=gray>Do nothing" };
								int reply = JOptionPane.showOptionDialog(ref,
										L10N.t("dialog.gradle_console.gradle_caches_corrupted_message"),
										L10N.t("dialog.gradle_console.gradle_caches_corrupted_title"),
										JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, options,
										options[0]);
								if (reply == 0 || reply == 1) {
									taskComplete(GradleResultCode.GRADLE_CACHEDATA_ERROR);

									ClearAllGradleCachesAction.clearAllGradleCaches(ref, reply == 1,
											workspaceReportedFailingGradleDependencies);

									shouldReturn.set(true);
								}
								errorhandled.set(true);
							});

							if (shouldReturn.get())
								return;
						} else if (taskErr.toString().contains("compileJava FAILED") || taskOut.toString()
								.contains("compileJava FAILED")) {
							ThreadUtil.runOnSwingThreadAndWait(() -> errorhandled.set(
									CodeErrorDialog.showCodeErrorDialog(ref, taskErr.toString() + taskOut)));
						}
						append(" ");
						append("BUILD FAILED", COLOR_LOGLEVEL_ERROR);
					} else if (failure instanceof BuildCancelledException) {
						append(" ");
						append("TASK CANCELED", COLOR_LOGLEVEL_WARN);
						succeed();
						taskComplete(GradleResultCode.STATUS_OK);
						return;
					} else if (failure.getCause().getClass().getSimpleName().equals("DaemonDisappearedException")
							// workaround for MDK bug with gradle daemon
							&& command.startsWith("run")) {
						append(" ");
						append("RUN COMPLETE", COLOR_TASK_COMPLETE);
						succeed();
						taskComplete(GradleResultCode.STATUS_OK);
						return;
					} else {
						String exception = ExceptionUtils.getStackTrace(failure);
						taskErr.append(exception);

						Arrays.stream(exception.split("\n")).forEach(line -> {
							if (!line.trim().isEmpty())
								append(line);
						});

						append(" ");
						append("TASK EXECUTION FAILED", COLOR_LOGLEVEL_ERROR);
					}

					fail();

					GradleResultCode resultcode = GradleResultCode.STATUS_OK;

					if (!errorhandled.get())
						resultcode = GradleErrorDecoder.processErrorAndShowMessage(taskOut.toString(),
								taskErr.toString(), ref);

					if (resultcode == GradleResultCode.STATUS_OK)
						resultcode = GradleResultCode.GRADLE_BUILD_FAILED;

					if (resultcode == GradleResultCode.JAVA_RUN_CRASHED && !crashHelpShown
							&& !PreferencesManager.PREFERENCES.hidden.crashHelpHidden.get()) {
						crashHelpShown = true;
						ref.addNotification(UIRES.get("18px.info"), L10N.t("notification.crash_help.msg"),
								new NotificationsRenderer.ActionButton(L10N.t("notification.crash_help.open_guide"),
										_ -> {
									PreferencesManager.PREFERENCES.hidden.crashHelpHidden.set(true);
									DesktopUtils.browseSafe(MCreatorApplication.SERVER_DOMAIN
											+ "/wiki/minecraft-crashed-while-testing-my-mod");
								}), new NotificationsRenderer.ActionButton(L10N.t("notification.crash_help.hide"),
										_ -> PreferencesManager.PREFERENCES.hidden.crashHelpHidden.set(true)));
					}

					MCREvent.event(new WorkspaceTaskFinishedEvent.TaskError(ref, resultcode, taskOut.toString(),
							taskErr.toString()));

					taskComplete(resultcode);
				});
			}

			private void fail() {
				status = ERROR;
				ref.getBottomDockRegion().getDockStrip().repaint();
				ref.getStatusBar().reloadGradleIndicator();
				ref.getStatusBar().setGradleMessage(L10N.t("gradle.idle"));
			}

			private void succeed() {
				status = READY;
				ref.getBottomDockRegion().getDockStrip().repaint();
				ref.getStatusBar().reloadGradleIndicator();
				ref.getStatusBar().setGradleMessage(L10N.t("gradle.idle"));

				// on success, we clear the re-run flag
				if (rerunFlag) {
					rerunFlag = false;
					LOG.info("Clearing the re-run flag after a successful re-run");
				}
			}

			private void taskComplete(GradleResultCode mcreatorGradleStatus) {
				appendPlainText("Task completed in " + TimeUtils.millisToLongDHMS(System.currentTimeMillis() - millis),
						Color.gray);
				append(" ");

				MCREvent.event(new WorkspaceTaskFinishedEvent.TaskCompleted(ref, mcreatorGradleStatus));

				if (debugClient != null) {
					if (ref instanceof ModMaker modMaker)
						modMaker.getDebugPanel().stopDebug();
					debugClient.stop();
					debugClient = null;
				}

				if (jmxMonitorClient != null) {
					jmxMonitorClient.stop();
					jmxMonitorClient = null;
				}

				if (taskSpecificListener != null)
					taskSpecificListener.onTaskFinished(mcreatorGradleStatus);

				stateListeners.forEach(listener -> listener.taskFinished(mcreatorGradleStatus));

				// reload mods view to display errors
				ref.reloadWorkspaceTabContents();

				ref.getGenerator().refreshWorkspaceClassInfo();
			}
		};

		if (task instanceof BuildLauncher buildLauncher) {
			buildLauncher.run(resultHandler);
		} else {
			BuildActionExecuter<?> buildLauncher = (BuildActionExecuter<?>) task;
			((BuildActionExecuter<Void>) buildLauncher).run(resultHandler);
		}
	}

	public int getStatus() {
		return status;
	}

	public void markRunning() {
		status = RUNNING;
	}

	public void markReady() {
		status = READY;
	}

	public void setGradleSetupTaskRunningFlag(boolean b) {
		gradleSetupTaskRunning = b;
	}

	public boolean isGradleSetupTaskRunning() {
		return gradleSetupTaskRunning;
	}

	public void cancelTask() {
		cancellationSource.cancel();
		cancellationSource = GradleConnector.newCancellationTokenSource();
	}

	public void append(String text) {
		append(text, Theme.current().getForegroundColor());
	}

	private void appendAutoColor(String text) {
		pan.beginTransaction();

		if (!text.isEmpty()) {
			if (!text.endsWith("\n"))
				text = text + "\n";

			if (text.trim().startsWith("[")) {
				String[] bracketsAndText = text.split("]: ", 2);
				String[] data = (bracketsAndText[0] + "]: ").split("] \\[");

				Color threadColorMarker = null;

				for (int i = 0; i < data.length; i++) {
					String bracketText = data[i];
					if (i == 0)
						bracketText = bracketText + "] ";
					else if (i == data.length - 1)
						bracketText = "[" + bracketText;
					else
						bracketText = "[" + bracketText + "] ";

					Color bracketColor = Theme.current().getForegroundColor();

					// default bracket color
					if (bracketText.contains("]") && bracketText.contains("["))
						bracketColor = COLOR_BRACKET;

					// timestamp color
					if (bracketText.contains(":") && !bracketText.contains("]: ")) {
						bracketColor = COLOR_UNIMPORTANT;
					} else if (threadColorMarker == null) { // handle log levels
						if (bracketText.contains("/TRACE]"))
							bracketColor = COLOR_LOGLEVEL_TRACE;
						else if (bracketText.contains("/DEBUG]"))
							bracketColor = COLOR_LOGLEVEL_DEBUG;
						else if (bracketText.contains("/INFO]"))
							bracketColor = COLOR_LOGLEVEL_INFO;
						else if (bracketText.contains("/WARN]"))
							bracketColor = COLOR_LOGLEVEL_WARN;
						else if (bracketText.contains("/ERROR]") || bracketText.contains("STDERR]"))
							bracketColor = COLOR_LOGLEVEL_ERROR;
						else if (bracketText.contains("/FATAL]"))
							bracketColor = COLOR_LOGLEVEL_FATAL;
					} else {
						bracketColor = threadColorMarker;
						threadColorMarker = null;
					}

					// special bracket colors
					if (bracketText.contains("Client") || bracketText.contains("Render"))
						threadColorMarker = COLOR_MARKER_CLIENTSIDE;
					else if (bracketText.contains("Server"))
						threadColorMarker = COLOR_MARKER_SERVERSIDE;
					else if (bracketText.contains("main/"))
						threadColorMarker = COLOR_MARKER_MAIN;

					SimpleAttributeSet keyWord = new SimpleAttributeSet();
					StyleConstants.setForeground(keyWord, bracketColor);
					pan.insertString(bracketText, keyWord);
				}

				if (bracketsAndText.length > 1)
					append(bracketsAndText[1], Theme.current().getForegroundColor());
			} else {
				append(text, Theme.current().getForegroundColor());
			}
		}

		pan.endTransaction();

		scrollToBottom();
	}

	private final Pattern cepattern = Pattern.compile("\\.java:\\d+: error:");
	private final Pattern cwpattern = Pattern.compile("\\.java:\\d+: warning:");
	private final Pattern repattern = Pattern.compile("\\(.*\\.java:\\d+\\)");

	public void append(String text, Color c) {
		if (cepattern.matcher(text).find()) {
			appendErrorWithCodeLine(text);
		} else if (repattern.matcher(text).find()) {
			appendErrorWithCodeLine2(text);
		} else if (cwpattern.matcher(text).find()) {
			appendPlainText(text, COLOR_LOGLEVEL_WARN);
		} else {
			appendPlainText(text, c);
		}
	}

	private void appendErrorWithCodeLine(String text) {
		if (!text.isEmpty()) {
			String err = text.replaceAll(": error:.*", "");
			String othr = text.replaceAll(".+\\.java:\\d+", "") + "\n";
			SimpleAttributeSet keyWord = new SimpleAttributeSet();
			StyleConstants.setForeground(keyWord, COLOR_LOGLEVEL_ERROR);
			pan.insertLink(err.trim(), err.trim(), othr, keyWord);
		}
		scrollToBottom();
	}

	private final Pattern jpattern = Pattern.compile("\\((.+?)\\.java:\\d+\\)");

	private void appendErrorWithCodeLine2(String text) {
		if (!text.isEmpty()) {
			try {
				Matcher matcher = jpattern.matcher(text);
				matcher.find();
				String crashClassName = matcher.group(1);
				String packageName = text.split("at ")[1].split("\\." + crashClassName)[0];
				String classLine = text.split("\\.java:")[1].split("\\)")[0];

				SimpleAttributeSet keyWord = new SimpleAttributeSet();
				StyleConstants.setForeground(keyWord, Theme.current().getForegroundColor());
				pan.insertString(text.split("\\(")[0] + "(", keyWord);
				StyleConstants.setForeground(keyWord, Theme.current().getInterfaceAccentColor());
				pan.insertLink(packageName + "." + crashClassName + ":" + classLine,
						text.split("\\(")[1].split("\\)")[0], "", keyWord);
				StyleConstants.setForeground(keyWord, Theme.current().getForegroundColor());
				pan.insertString(")" + text.split("\\(")[1].split("\\)")[1], keyWord);
			} catch (Exception ignored) {  // workspace can be null or we can fail to parse error link
				// if we fail to print styled, fallback to plaintext
				appendPlainText(text, Theme.current().getForegroundColor());
			}
			scrollToBottom();
		}
	}

	public void appendPlainText(String text, Color c) {
		if (!text.isEmpty()) {
			if (!text.endsWith("\n"))
				text = text + "\n";
			SimpleAttributeSet keyWord = new SimpleAttributeSet();
			StyleConstants.setForeground(keyWord, c);
			pan.insertString(text, keyWord);
		}
		scrollToBottom();
	}

	@Nullable public JVMDebugClient getDebugClient() {
		return debugClient;
	}

	@Override public void search(@Nullable String searchTerm) {
		if (!searchen.isSelected())
			searchen.doClick();

		searchBar.getSearchField().requestFocusInWindow();

		if (searchTerm != null)
			searchBar.getSearchField().setText(searchTerm);
	}

}
