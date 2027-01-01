/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2012-2020, Pylo
 * Copyright (C) 2020-2022, Pylo, opensource contributors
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

package net.mcreator.ui.blockly;

import com.formdev.flatlaf.FlatClientProperties;
import net.mcreator.blockly.BlocklyTemplateIO;
import net.mcreator.blockly.BlocklyVariables;
import net.mcreator.blockly.data.BlocklyLoader;
import net.mcreator.blockly.data.ToolboxBlock;
import net.mcreator.blockly.data.ToolboxCategory;
import net.mcreator.io.ResourcePointer;
import net.mcreator.io.TemplatesLoader;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.component.JScrollablePopupMenu;
import net.mcreator.ui.component.TransparentToolBar;
import net.mcreator.ui.component.util.ComponentUtils;
import net.mcreator.ui.component.util.PanelUtils;
import net.mcreator.ui.dialogs.file.FileDialogs;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.init.UIRES;
import net.mcreator.ui.laf.themes.Theme;
import net.mcreator.ui.modgui.IBlocklyPanelHolder;
import net.mcreator.util.ColorUtils;
import net.mcreator.util.StringUtils;
import net.mcreator.workspace.elements.VariableElement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;

public class BlocklyEditorToolbar extends TransparentToolBar {

	private static final Logger LOG = LogManager.getLogger(BlocklyEditorToolbar.class);

	private final JScrollablePopupMenu results = new JScrollablePopupMenu();
	private final JButton templateLib;

	private final BlocklyPanel blocklyPanel;

	private final JTextField search;

	private final MCreator mcreator;

	public BlocklyEditorToolbar(MCreator mcreator, BlocklyEditorType blocklyEditorType, BlocklyPanel blocklyPanel) {
		this(mcreator, blocklyEditorType, blocklyPanel, null, true);
	}

	public BlocklyEditorToolbar(MCreator mcreator, BlocklyEditorType blocklyEditorType, BlocklyPanel blocklyPanel,
			boolean hasSearchBar) {
		this(mcreator, blocklyEditorType, blocklyPanel, null, hasSearchBar);
	}

	public BlocklyEditorToolbar(MCreator mcreator, BlocklyEditorType blocklyEditorType, BlocklyPanel blocklyPanel,
			IBlocklyPanelHolder.IBlocklyPanelVariablesHolder blocklyPanelVariablesHolder,
			JComponent... extraComponents) {
		this(mcreator, blocklyEditorType, blocklyPanel, blocklyPanelVariablesHolder, true, extraComponents);
	}

	/**
	 * <p>A {@link BlocklyEditorToolbar} is the top panel added on every Java {@link BlocklyPanel}.
	 * It contains buttons like templates, an export and an import template buttons.</p>
	 *
	 * @param mcreator                    <p>The {@link MCreator} instance used</p>
	 * @param blocklyEditorType           <p>Type of the Blockly editor this toolbar will be used on.</p>
	 * @param blocklyPanel                <p>The {@link BlocklyPanel} to use for some features</p>
	 * @param blocklyPanelVariablesHolder <p>When a {@link IBlocklyPanelHolder.IBlocklyPanelVariablesHolder} is passed, features specific to {@link net.mcreator.element.types.Procedure} such as variables are enabled.</p>
	 * @param hasSearchBar                <p>If this toolbar will have a search bar.</p>
	 * @param extraComponents             <p>List of additional {@link JComponent} to show inside the toolbar.</p>
	 */
	public BlocklyEditorToolbar(MCreator mcreator, BlocklyEditorType blocklyEditorType, BlocklyPanel blocklyPanel,
			IBlocklyPanelHolder.IBlocklyPanelVariablesHolder blocklyPanelVariablesHolder, boolean hasSearchBar,
			JComponent... extraComponents) {
		this.blocklyPanel = blocklyPanel;
		this.mcreator = mcreator;

		setBorder(null);

		List<ResourcePointer> templates = TemplatesLoader.loadTemplates(blocklyEditorType.extension(),
				blocklyEditorType.extension());

		BlocklyTemplateDropdown templateDropdown = new BlocklyTemplateDropdown(blocklyPanel, templates,
				blocklyPanelVariablesHolder);

		templateLib = L10N.button("blockly.templates." + blocklyEditorType.registryName());
		templateLib.setPreferredSize(new Dimension(155, 16));
		templateLib.setIcon(UIRES.get("18px.templatelib"));
		templatesButtonStyle(templateLib);

		if (!templates.isEmpty())
			add(templateLib);

		templateLib.addMouseListener(new MouseAdapter() {
			@Override public void mouseClicked(MouseEvent e) {
				templateDropdown.show(e.getComponent(), e.getComponent().getWidth(), 0);
			}
		});

		search = new JTextField() {
			@Override public void paintComponent(Graphics g) {
				super.paintComponent(g);
				if (getText().isEmpty()) {
					Graphics2D g2 = (Graphics2D) g;
					g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
					g.setFont(g.getFont().deriveFont(11f));
					g.setColor(Theme.current().getAltForegroundColor());
					g.drawString(L10N.t("blockly.search_" + blocklyEditorType.registryName()), 8, 18);
				}
			}
		};
		search.setBackground(ColorUtils.applyAlpha(search.getBackground(), 100));

		if (hasSearchBar) {
			search.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
			search.addFocusListener(new FocusAdapter() {
				@Override public void focusLost(FocusEvent e) {
					super.focusLost(e);
					search.setText("");
					results.setFocusable(true);
				}
			});
			search.setPreferredSize(new Dimension(340, 22));

			final Timer searchDebounceTimer = new Timer(100, _ -> updateSearch(blocklyEditorType));
			searchDebounceTimer.setRepeats(false);
			search.getDocument().addDocumentListener(new DocumentListener() {
				@Override public void insertUpdate(DocumentEvent e) {
					triggerSearch();
				}

				@Override public void removeUpdate(DocumentEvent e) {
					triggerSearch();
				}

				@Override public void changedUpdate(DocumentEvent e) {
					triggerSearch();
				}

				private void triggerSearch() {
					searchDebounceTimer.restart();
				}
			});
			search.addKeyListener(new KeyAdapter() {
				@Override public void keyPressed(KeyEvent e) {
					if (!results.isVisible())
						return;
					switch (e.getKeyCode()) {
					case KeyEvent.VK_DOWN -> moveResultSelection(1);
					case KeyEvent.VK_UP -> moveResultSelection(-1);
					case KeyEvent.VK_ESCAPE -> results.setVisible(false);
					case KeyEvent.VK_ENTER -> {
						JMenuItem armedResult = armedResult();
						if (armedResult != null)
							armedResult.doClick();
					}
					}
				}
			});

			JComponent searchWrapper = PanelUtils.join(FlowLayout.LEFT, 0, 0, search);
			searchWrapper.setBorder(BorderFactory.createEmptyBorder(0, 1, 0, 0));
			searchWrapper.setMaximumSize(
					new Dimension(search.getPreferredSize().width + 1, search.getPreferredSize().height));
			add(searchWrapper);
		}

		for (var component : extraComponents) {
			add(component);
		}

		add(Box.createHorizontalGlue());

		JButton export = L10N.button("blockly.templates." + blocklyEditorType.registryName() + ".export");
		export.setIcon(UIRES.get("18px.export"));
		add(export);
		export.addActionListener(_ -> {
			File exp = FileDialogs.getSaveDialog(mcreator, new String[] { "." + blocklyEditorType.extension() });
			if (exp != null) {
				new Thread(() -> {
					try {
						BlocklyTemplateIO.exportBlocklySetup(blocklyPanel.getXML(), exp, blocklyEditorType);
					} catch (Exception e) {
						LOG.error(e.getMessage(), e);
						JOptionPane.showMessageDialog(mcreator,
								L10N.t("blockly.templates." + blocklyEditorType.registryName()
										+ ".export_failed.message"),
								L10N.t("blockly.templates." + blocklyEditorType.registryName()
										+ ".export_failed.title"), JOptionPane.WARNING_MESSAGE);
					}
				}, "Blockly-Blocks-Exporter").start();
			}
		});
		styleButton(export);
		export.setForeground(Theme.current().getAltForegroundColor());

		JButton import_ = L10N.button("blockly.templates." + blocklyEditorType.registryName() + ".import");
		import_.setIcon(UIRES.get("18px.import"));
		add(import_);
		import_.addActionListener(_ -> {
			File imp = FileDialogs.getOpenDialog(mcreator, new String[] { blocklyEditorType.extension() });
			if (imp != null) {
				// Run import in a separate thread to avoid blocking the UI and to avoid deadlocks on macOS
				new Thread(() -> {
					try {
						String procedureXml = BlocklyTemplateIO.importBlocklyXML(imp);
						if (blocklyPanelVariablesHolder != null) {
							Set<VariableElement> localVariables = BlocklyVariables.tryToExtractVariables(blocklyEditorType, procedureXml);
							List<VariableElement> existingLocalVariables = blocklyPanel.getLocalVariablesList();

							for (VariableElement localVariable : localVariables) {
								if (existingLocalVariables.contains(localVariable))
									continue; // skip if variable with this name already exists

								blocklyPanel.addLocalVariable(localVariable.getName(),
										localVariable.getType().getBlocklyVariableType());
								blocklyPanelVariablesHolder.getLocalVariablesListModel().addElement(localVariable);
							}
						}
						blocklyPanel.addBlocksFromXML(procedureXml);
					} catch (Exception e) {
						LOG.error("Failed to import Blockly template", e);
						SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(mcreator,
								L10N.t("blockly.templates." + blocklyEditorType.registryName()
										+ ".import_failed.message"),
								L10N.t("blockly.templates." + blocklyEditorType.registryName()
										+ ".import_failed.title"), JOptionPane.WARNING_MESSAGE));
					}
				}, "Blockly-Template-Import").start();
			}
		});
		styleButton(import_);
		import_.setForeground(Theme.current().getAltForegroundColor());

		results.setBackground(Theme.current().getBackgroundColor());
		results.setBorder(BorderFactory.createEmptyBorder());
		results.putClientProperty(FlatClientProperties.POPUP_BORDER_CORNER_RADIUS, 0);
		results.setMaximumVisibleRows(16);
	}

	private final Map<ToolboxBlock, JMenuItem> blockMenuItemCache = new HashMap<>();

	private List<ToolboxBlock> allBlocks = null;

	private static final Pattern searchSanitizer = Pattern.compile("[^ \\p{L}\\p{Nd}/._-]+");
	private static final Pattern blockNameSanitizer = Pattern.compile("(?:%\\d+|\\s)+");

	private void updateSearch(BlocklyEditorType blocklyEditorType) {
		if (allBlocks == null) {
			allBlocks = BlocklyLoader.INSTANCE.getAllToolboxBlocksFor(mcreator.getGeneratorConfiguration(),
					blocklyEditorType);
		}

		if (!search.getText().isBlank()) {
			String lowerCaseSearch = search.getText().toLowerCase(Locale.ROOT);
			String[] keyWords = searchSanitizer.matcher(lowerCaseSearch).replaceAll("").split(" ");

			String trimmedSearch = lowerCaseSearch.trim();

			Map<ToolboxBlock, Integer> scores = new LinkedHashMap<>();
			for (ToolboxBlock block : allBlocks) {
				String lcBlockName = blockNameSanitizer.matcher(block.getName().toLowerCase(Locale.ROOT))
						.replaceAll(" ").trim();

				int score = 0;

				if (lcBlockName.equals(trimmedSearch))
					score += 100;
				else if (lcBlockName.startsWith(trimmedSearch))
					score += 50;
				else if (lcBlockName.contains(trimmedSearch))
					score += 30;

				if (block.getMachineName().contains(trimmedSearch))
					score += 20;

				int keyWordCount = 0;
				int matchedKeyWords = 0;
				for (String keyWord : keyWords) {
					if (keyWord.isEmpty())
						continue;

					keyWordCount++;
					if (lcBlockName.contains(keyWord)) {
						matchedKeyWords++;
						score += 1;
					}
				}

				if (keyWordCount > 0 && keyWordCount == matchedKeyWords)
					score += 10;

				if (score > 0)
					scores.put(block, score);
			}

			List<ToolboxBlock> filtered = new ArrayList<>(scores.keySet());
			filtered.sort((a, b) -> Integer.compare(scores.get(b), scores.get(a)));

			if (!filtered.isEmpty()) {
				results.removeAll();

				for (ToolboxBlock toolboxBlock : filtered) {
					results.add(blockMenuItemCache.computeIfAbsent(toolboxBlock, block -> {
						JMenuItem menuItem = new JMenuItem(getHTMLForBlock(block));
						menuItem.addActionListener(_ -> {
							search.setText(null);
							results.setVisible(false);
							blocklyPanel.focusBlockly();

							new Thread(() -> {
								if (block.getToolboxXML() != null) {
									blocklyPanel.addBlocksFromXML("<xml>" + block.getToolboxXML() + "</xml>", true);
								} else {
									blocklyPanel.addBlocksFromXML(
											"<xml><block type=\"" + block.getMachineName() + "\"></block></xml>", true);
								}
							}, "Blockly-Blocks-Adder").start();
						});
						return menuItem;
					}));
				}

				results.setFocusable(false);
				results.show(search, 0, 24);
				results.pack(); // show is a no-op if already visible, so make sure the new items get laid out
				MenuSelectionManager.defaultManager().setSelectedPath(new MenuElement[] { results });
			} else {
				results.setVisible(false);
			}
		} else {
			results.setVisible(false);
		}
	}

	private JMenuItem armedResult() {
		MenuElement[] path = MenuSelectionManager.defaultManager().getSelectedPath();
		return path.length > 1 && path[0] == results && path[1] instanceof JMenuItem item ? item : null;
	}

	private void moveResultSelection(int delta) {
		List<MenuElement> items = Arrays.asList(results.getSubElements());
		JMenuItem item = (JMenuItem) items.get(Math.clamp(items.indexOf(armedResult()) + delta, 0, items.size() - 1));
		MenuSelectionManager.defaultManager().setSelectedPath(new MenuElement[] { results, item });
		results.scrollRectToVisible(item.getBounds());
	}

	public void setTemplateLibButtonWidth(int w) {
		templateLib.setPreferredSize(new Dimension(w, 16));
	}

	private static final Pattern anyLetter = Pattern.compile(".*\\p{L}.*");

	private String getHTMLForBlock(ToolboxBlock block) {
		StringBuilder builder = new StringBuilder("<html>");

		List<ToolboxCategory> categories = new ArrayList<>();
		traverseCategories(categories, block.getToolboxCategory());

		if (categories.isEmpty()) {
			String category_raw = block.getToolboxCategoryRaw();
			if (category_raw != null && !category_raw.isBlank()) {
				categories.add(ToolboxCategory.tryGetBuiltin(category_raw));
			}
		}

		for (int i = categories.size() - 1; i >= 0; i--) {
			ToolboxCategory category = categories.get(i);
			builder.append("<span style='background: #")
					.append(Integer.toHexString(category.getColor().getRGB()).substring(2)).append(";'>&nbsp;")
					.append(category.getName()).append("&nbsp;</span>");
			if (i != 0)
				builder.append("<span style='background: #444444;'>&nbsp;&#x25B8;&nbsp;</span>");
		}

		String name = block.getName();
		if (anyLetter.matcher(name).matches()) {
			name = StringUtils.abbreviateString(name, 130); // make sure we don't display too long texts
			name = name.replaceAll("[0-9%]+(?:\\\\.\\\\.\\\\.)?$",
					""); // make sure to strip away potential reminders of %N parameters
		} else {
			name = StringUtils.uppercaseFirstLetter(block.getMachineName().replace("_", " "));
		}

		builder.append("&nbsp;&nbsp;");
		builder.append(name.replaceAll("%\\d+?",
				"&nbsp;<span style='background: #444444'>&nbsp;&nbsp;&nbsp;&nbsp;</span>&nbsp;"));

		return builder.toString();
	}

	private void traverseCategories(List<ToolboxCategory> categories, ToolboxCategory category) {
		if (category != null) {
			categories.add(category);
			if (category.getParent() != null)
				traverseCategories(categories, category.getParent());
		}
	}

	public static void styleButton(AbstractButton button) {
		button.setBorder(
				BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 1, 1, 0, new Color(0, 0, 0, 0)),
						BorderFactory.createCompoundBorder(
								BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1),
								BorderFactory.createMatteBorder(1, 3, 1, 5, new Color(0, 0, 0, 0)))));
		ComponentUtils.deriveFont(button, 11);
	}

	private static void templatesButtonStyle(AbstractButton button) {
		button.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 1, 1, 1, UIManager.getColor("Component.borderColor")),
				BorderFactory.createEmptyBorder(1, 0, 1, 0)));
		ComponentUtils.deriveFont(button, 11);
	}

	public JTextField getSearchField() {
		return search;
	}

}
