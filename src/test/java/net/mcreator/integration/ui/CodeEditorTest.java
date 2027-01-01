/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2012-2020, Pylo
 * Copyright (C) 2020-2026, Pylo, opensource contributors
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

package net.mcreator.integration.ui;

import com.google.gson.JsonParser;
import net.mcreator.generator.Generator;
import net.mcreator.generator.GeneratorConfiguration;
import net.mcreator.generator.GeneratorFlavor;
import net.mcreator.integration.IntegrationTestSetup;
import net.mcreator.integration.TestWorkspaceDataProvider;
import net.mcreator.io.FileIO;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.ide.CodeEditorView;
import net.mcreator.ui.ide.ProjectFileOpener;
import org.fife.ui.autocomplete.AutoCompletion;
import org.fife.ui.rsyntaxtextarea.RSyntaxDocument;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.fife.ui.rsyntaxtextarea.Token;
import org.fife.ui.rsyntaxtextarea.TokenTypes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(IntegrationTestSetup.class) public class CodeEditorTest {

	private static final List<String> LINE_SEPARATORS = List.of("\n", "\r\n", "\r");

	private static final List<String> JAVA_CODE = List.of("package net.mcreator.test;", "", "import java.util.List;",
			"", "/**", " * Test class", " */", "public class EditorTest {", "", "\t// line comment",
			"\tprivate final List<String> list = List.of(\"a\", \"b\");", "", "\tpublic int size() {",
			"\t\treturn list.size();", "\t}", "", "}");

	private static MCreator mcreator;

	@BeforeAll public static void initTest(@TempDir File tempDir) {
		GeneratorConfiguration generatorConfiguration = GeneratorConfiguration.getRecommendedGeneratorForBaseLanguage(
				Generator.GENERATOR_CACHE.values(), GeneratorFlavor.BaseLanguage.JAVA);

		if (generatorConfiguration == null)
			fail("Failed to load any Forge flavored generator for this unit test");

		mcreator = MCreator.create(null,
				TestWorkspaceDataProvider.createTestWorkspace(tempDir, generatorConfiguration, false, false, null));
	}

	@Test public void testLineSeparators() throws Throwable {
		for (String eol : LINE_SEPARATORS) {
			String code = String.join(eol, JAVA_CODE) + eol;
			File file = writeFile("LineSeparators" + LINE_SEPARATORS.indexOf(eol) + ".java", code);

			CodeEditorView cev = openEditor(file, SyntaxConstants.SYNTAX_STYLE_JAVA);

			SwingUtilities.invokeAndWait(() -> {
				// Document only uses \n regardless of the line separator of the file
				assertEquals(String.join("\n", JAVA_CODE) + "\n", cev.te.getText());
				assertEquals(JAVA_CODE.size() + 1, cev.te.getLineCount());
				assertEquals(cev.te.getText().indexOf("public class"), cev.te.getCaretPosition());
				assertFalse(cev.wasChanged());

				testTokens(cev, true);

				assertNotNull(cev.getParser());
				assertTrue(cev.getParser().parse((RSyntaxDocument) cev.te.getDocument(), cev.te.getSyntaxEditingStyle())
						.getNotices().isEmpty());

				// Saving unchanged file should not alter its contents
				cev.saveCode();
				assertEquals(code, FileIO.readFileToString(file));

				// Changes should be saved with the original line separator
				cev.te.insert("// inserted\n", 0);
				assertTrue(cev.wasChanged());
				cev.saveCode();
				assertFalse(cev.wasChanged());
				assertEquals("// inserted" + eol + code, FileIO.readFileToString(file));

				// Reloading should pick up external changes
				FileIO.writeStringToFile(code, file);
				cev.te.insert("// unsaved\n", 0);
				cev.reloadCode();
				assertFalse(cev.wasChanged());
				assertEquals(String.join("\n", JAVA_CODE) + "\n", cev.te.getText());

				testTokens(cev, true);
			});
		}
	}

	@Test public void testOpenAtCaret() throws Throwable {
		for (String eol : LINE_SEPARATORS) {
			String code = String.join(eol, JAVA_CODE) + eol;
			File file = writeFile("OpenAtCaret" + LINE_SEPARATORS.indexOf(eol) + ".java", code);

			SwingUtilities.invokeAndWait(() -> {
				CodeEditorView cev = ProjectFileOpener.openFileSpecific(mcreator, file, true, code.indexOf("size()"),
						file);
				assertNotNull(cev);
				assertEquals(cev.te.getText().indexOf("size()"), cev.te.getCaretPosition());

				// Read-only editor should never be marked as changed
				assertTrue(cev.readOnly);
				assertFalse(cev.te.isEditable());
				cev.te.setText(code);
				assertFalse(cev.wasChanged());
			});
		}
	}

	@Test public void testSyntaxStyles() throws Throwable {
		Map<String, String> styles = new LinkedHashMap<>();
		styles.put("test.json", SyntaxConstants.SYNTAX_STYLE_JSON);
		styles.put("pack.mcmeta", SyntaxConstants.SYNTAX_STYLE_JSON);
		styles.put("test.mcfunction", "text/mcfunction");
		styles.put("test.xml", SyntaxConstants.SYNTAX_STYLE_XML);
		styles.put("test.properties", SyntaxConstants.SYNTAX_STYLE_PROPERTIES_FILE);
		styles.put("test.lang", SyntaxConstants.SYNTAX_STYLE_PROPERTIES_FILE);
		styles.put("test.gradle", SyntaxConstants.SYNTAX_STYLE_GROOVY);
		styles.put("test.md", SyntaxConstants.SYNTAX_STYLE_MARKDOWN);
		styles.put("test.fsh", SyntaxConstants.SYNTAX_STYLE_C);
		styles.put("test.js", SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT);
		styles.put("test.yaml", SyntaxConstants.SYNTAX_STYLE_YAML);
		styles.put("test.csv", SyntaxConstants.SYNTAX_STYLE_CSV);
		styles.put("test.txt", SyntaxConstants.SYNTAX_STYLE_NONE);

		for (Map.Entry<String, String> style : styles.entrySet()) {
			assertTrue(CodeEditorView.isFileSupported(style.getKey()));

			String code = "{\r\n\t\"key\": \"value\",\r\n\t\"list\": [ 1, 2, 3 ]\r\n}\r\n";
			File file = writeFile(style.getKey(), code);

			CodeEditorView cev = openEditor(file, style.getValue());

			SwingUtilities.invokeAndWait(() -> {
				assertEquals(code.replace("\r\n", "\n"), cev.te.getText());

				testTokens(cev, false);

				cev.saveCode();
				assertEquals(code, FileIO.readFileToString(file));
			});
		}

		assertFalse(CodeEditorView.isFileSupported("test.png"));
	}

	@Test public void testReformat() throws Throwable {
		for (String eol : LINE_SEPARATORS) {
			String json = "{" + eol + "\"key\":\"value\"," + eol + "\"list\":[1,2,3]" + eol + "}";
			File jsonFile = writeFile("Reformat" + LINE_SEPARATORS.indexOf(eol) + ".json", json);

			CodeEditorView jsonEditor = openEditor(jsonFile, SyntaxConstants.SYNTAX_STYLE_JSON);

			SwingUtilities.invokeAndWait(() -> {
				jsonEditor.reformatTheCodeOnly();
				assertTrue(jsonEditor.wasChanged());
				assertFalse(jsonEditor.te.getText().contains("\r"));
				testTokens(jsonEditor, false);

				jsonEditor.saveCode();
				testLineSeparator(eol, FileIO.readFileToString(jsonFile));
				assertEquals(JsonParser.parseString(json), JsonParser.parseString(FileIO.readFileToString(jsonFile)));
			});

			String java = String.join(eol, JAVA_CODE).replace("\t", "") + eol;
			File javaFile = writeFile("Reformat" + LINE_SEPARATORS.indexOf(eol) + ".java", java);

			CodeEditorView javaEditor = openEditor(javaFile, SyntaxConstants.SYNTAX_STYLE_JAVA);

			SwingUtilities.invokeAndWait(() -> {
				javaEditor.reformatTheCodeOnly();
				assertTrue(javaEditor.wasChanged());
				assertFalse(javaEditor.te.getText().contains("\r"));
				assertTrue(javaEditor.te.getText().contains("\tpublic int size() {"));
				testTokens(javaEditor, true);

				javaEditor.saveCode();
				testLineSeparator(eol, FileIO.readFileToString(javaFile));
			});
		}
	}

	@Test public void testSearch() throws Throwable {
		File file = writeFile("Search.java", String.join("\r\n", JAVA_CODE));

		CodeEditorView cev = openEditor(file, SyntaxConstants.SYNTAX_STYLE_JAVA);

		SwingUtilities.invokeAndWait(() -> {
			assertFalse(cev.sed.isVisible());
			cev.search("size");
			assertTrue(cev.sed.isVisible());
			assertFalse(cev.rep.isVisible());
			assertEquals("size", cev.sed.getSearchField().getText());
		});
	}

	@Test public void testAutocomplete() throws Throwable {
		File file = writeFile("Autocomplete.java", String.join("\r\n", JAVA_CODE));

		CodeEditorView cev = openEditor(file, SyntaxConstants.SYNTAX_STYLE_JAVA);

		SwingUtilities.invokeAndWait(() -> {
			// Type start of the method name in the method body and parse the code so completions are up to date
			int caret = cev.te.getText().indexOf("return");
			cev.te.insert("siz\n\t\t", caret);
			cev.te.setCaretPosition(caret + 3);
			assertNotNull(cev.getParser());
			cev.getParser().parse((RSyntaxDocument) cev.te.getDocument(), cev.te.getSyntaxEditingStyle());

			// When autocomplete popup is open, enter key inserts the selected completion instead of a new line
			cev.te.setSize(800, 600); // popup is positioned at the caret, which needs text area with size
			pressKey(cev, AutoCompletion.getDefaultTriggerKey());
			pressKey(cev, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0));
			assertTrue(cev.te.getText().contains("\t\tsize()\n\t\treturn"), cev.te.getText());

			testTokens(cev, true);
		});
	}

	@Test public void testPaste() throws Throwable {
		for (String eol : LINE_SEPARATORS) {
			String code = String.join("\n", JAVA_CODE) + "\n";
			File file = writeFile("Paste" + LINE_SEPARATORS.indexOf(eol) + ".java", code);

			CodeEditorView cev = openEditor(file, SyntaxConstants.SYNTAX_STYLE_JAVA);

			SwingUtilities.invokeAndWait(() -> {
				cev.te.setCaretPosition(0);
				assertTrue(cev.te.getTransferHandler()
						.importData(cev.te, new StringSelection("// pasted 1" + eol + "// pasted 2" + eol)));
				assertTrue(cev.wasChanged());

				// Pasted text should not bring other line separators into the document
				assertEquals("// pasted 1\n// pasted 2\n" + code, cev.te.getText());

				testTokens(cev, true);

				cev.saveCode();
				assertEquals("// pasted 1\n// pasted 2\n" + code, FileIO.readFileToString(file));
			});
		}
	}

	private static void pressKey(CodeEditorView cev, KeyStroke keyStroke) {
		cev.te.getActionMap().get(cev.te.getInputMap().get(keyStroke))
				.actionPerformed(new ActionEvent(cev.te, ActionEvent.ACTION_PERFORMED, null));
	}

	private static File writeFile(String name, String code) {
		File file = new File(mcreator.getWorkspaceFolder(), "code_editor_test/" + name);
		FileIO.writeStringToFile(code, file);
		return file;
	}

	private static CodeEditorView openEditor(File file, String expectedSyntaxStyle) throws Throwable {
		AtomicReference<CodeEditorView> cev = new AtomicReference<>(null);
		SwingUtilities.invokeAndWait(() -> cev.set(ProjectFileOpener.openCodeFile(mcreator, file)));
		assertNotNull(cev.get());

		boolean isJava = SyntaxConstants.SYNTAX_STYLE_JAVA.equals(expectedSyntaxStyle);

		// Code support is loaded in a separate thread, so wait for it to complete
		long start = System.currentTimeMillis();
		while (!expectedSyntaxStyle.equals(cev.get().te.getSyntaxEditingStyle()) || (isJava
				&& cev.get().getBreakpointHandler() == null)) {
			//noinspection BusyWait
			Thread.sleep(50);

			if (System.currentTimeMillis() - start > 20000)
				throw new TimeoutException();
		}

		return cev.get();
	}

	private static void testTokens(CodeEditorView cev, boolean failOnErrorTokens) {
		String[] lines = cev.te.getText().split("\n", -1);
		assertEquals(lines.length, cev.te.getLineCount());

		for (int line = 0; line < lines.length; line++) {
			StringBuilder lexemes = new StringBuilder();
			for (Token token = cev.te.getTokenListForLine(line);
				 token != null && token.isPaintable(); token = token.getNextToken()) {
				if (failOnErrorTokens && token.getType() >= TokenTypes.ERROR_IDENTIFIER)
					fail("Error token in line " + (line + 1) + ": " + token.getLexeme());
				lexemes.append(token.getLexeme());
			}
			assertEquals(lines[line], lexemes.toString());
		}
	}

	private static void testLineSeparator(String eol, String code) {
		assertTrue(code.contains(eol));
		for (String other : LINE_SEPARATORS) {
			if (!other.equals(eol))
				assertFalse(code.replace(eol, "").contains(other));
		}
	}

}
