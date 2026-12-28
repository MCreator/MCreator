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

package net.mcreator.blockly;

import net.mcreator.ui.init.L10N;
import net.mcreator.util.XMLUtil;
import net.mcreator.workspace.Workspace;
import net.mcreator.workspace.elements.VariableElement;
import net.mcreator.workspace.elements.VariableType;
import net.mcreator.workspace.elements.VariableTypeLoader;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.annotation.Nullable;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record BlocklyVariables(BlocklyToCode generator) {

	public List<VariableElement> processLocalVariables(Element variables_block) {
		List<VariableElement> varlist = new ArrayList<>();

		if (variables_block != null) {
			List<Element> variables = XMLUtil.getChildrenWithName(variables_block, "variable");
			for (Element variable : variables) {
				String type = variable.getAttribute("type");
				String name = variable.getAttribute("id");
				VariableType variableType = VariableTypeLoader.INSTANCE.fromName(type);
				if (variableType != null && variableType.getBlocklyVariableType() != null) {
					VariableElement element = new VariableElement(name);
					element.setType(variableType);
					element.setScope(VariableType.Scope.LOCAL);
					varlist.add(element); // add variable to the array of variables
				} else {
					generator.addCompileNote(new BlocklyCompileNote(BlocklyCompileNote.Type.WARNING,
							L10N.t("blockly.warnings.skip_unknown_var_type")));
				}
			}
		}

		return varlist;
	}

	public static boolean isPlayerVariableForWorkspace(Workspace workspace, String field) {
		if (field == null)
			return false;
		String[] name = field.split(":");
		if (name.length == 2 && name[0].equals("global")) {
			VariableElement variable = workspace.getVariableElementByName(name[1]);
			if (variable == null)
				return false;
			VariableType.Scope scope = variable.getScope();
			return scope == VariableType.Scope.PLAYER_LIFETIME || scope == VariableType.Scope.PLAYER_PERSISTENT;
		}
		return false;
	}

	public static boolean isGlobalVariableForWorkspace(Workspace workspace, String field) {
		if (field == null)
			return false;
		String[] name = field.split(":");
		return name.length == 2 && name[0].equals("global") && workspace.getVariableElementByName(name[1]) != null;
	}

	public static boolean isVariableTypeCompatible(VariableType blockType, @Nullable VariableType variableType) {
		return variableType != null && blockType.getBlocklyVariableType() != null && blockType.getBlocklyVariableType()
				.equals(variableType.getBlocklyVariableType());
	}

	public static Set<VariableElement> tryToExtractVariables(String xml) {
		Set<VariableElement> retval = new HashSet<>();

		try {
			Document doc = DocumentBuilderFactory.newDefaultInstance().newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
			doc.getDocumentElement().normalize();

			Element variables = XMLUtil.getFirstChildrenWithName(doc.getDocumentElement(), "variables");

			if (variables != null) {
				for (Element variable : XMLUtil.getChildrenWithName(variables, "variable")) {
					VariableElement element = new VariableElement(variable.getAttribute("id"));
					element.setType(VariableTypeLoader.INSTANCE.fromName(variable.getAttribute("type")));
					retval.add(element);
				}
			} else { // This might be an older template, so we check the old way to be safe
				return extractVariablesFromBlockNames(xml);
			}
		} catch (SAXException | IOException | ParserConfigurationException ignored) {
			return extractVariablesFromBlockNames(xml);
		}

		return retval;
	}

	private static Set<VariableElement> extractVariablesFromBlockNames(String xml) {
		Set<VariableElement> retval = new HashSet<>();
		for (VariableType elementType : VariableTypeLoader.INSTANCE.getAllVariableTypes()) {
			Matcher m = Pattern.compile("<block type=\"(?:variables_set_" + elementType.getName() + "|variables_get_"
							+ elementType.getName() + ")\">(?:<mutation.*?\"/>)?<field name=\"VAR\">(.*?)</field>")
					.matcher(xml);

			try {
				while (m.find()) {
					if (m.group(1).startsWith("local:")) {
						VariableElement element = new VariableElement(m.group(1).replaceFirst("local:", ""));
						element.setType(elementType);
						retval.add(element);
					}
				}
			} catch (Exception ignored) {
			}
		}
		return retval;
	}

}
