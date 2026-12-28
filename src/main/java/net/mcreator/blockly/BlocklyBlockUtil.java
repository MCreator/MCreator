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

package net.mcreator.blockly;

import net.mcreator.preferences.PreferencesManager;
import net.mcreator.util.XMLUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.annotation.Nullable;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BlocklyBlockUtil {

	/**
	 * Returns the start block (trigger block) for the given XML document
	 *
	 * @param document XML document to look in
	 * @return Start block XML element or null if not found
	 */
	public static Element getStartBlock(Document document, String typeBlockName) {
		XPathFactory xpathFactory = XPathFactory.newInstance();
		XPath xpath = xpathFactory.newXPath();
		NodeList blocks;
		try {
			blocks = (NodeList) xpath.evaluate("block", document.getDocumentElement(), XPathConstants.NODESET);
		} catch (XPathExpressionException e) {
			return null;
		}
		Element start_block = null;
		for (int i = 0; i < blocks.getLength() && start_block == null; i++) {
			if (blocks.item(i) instanceof Element block) {
				if (block.getAttribute("type").equals(typeBlockName)) {
					start_block = block;
				}
			}
		}
		return start_block;
	}

	/**
	 * Returns the variables tag for the given XML document
	 *
	 * @param document XML document to look in
	 * @return Variables XML element or null if not found
	 */
	@Nullable public static Element getVariables(Document document) {
		XPathFactory xpathFactory = XPathFactory.newInstance();
		XPath xpath = xpathFactory.newXPath();
		NodeList variablesElements;
		try {
			variablesElements = (NodeList) xpath.evaluate("variables", document.getDocumentElement(), XPathConstants.NODESET);
		} catch (XPathExpressionException e) {
			return null;
		}

		if (variablesElements.item(0) instanceof Element element) {
			return element;
		}

		return null;
	}

	public static List<Element> getBlockProcedureStartingWithBlock(Element start_block) {
		List<Element> base_blocks = new ArrayList<>();
		List<Element> nextblock = XMLUtil.getChildrenWithName(start_block, "block");
		if (!nextblock.isEmpty()) {
			Element block = nextblock.getFirst();
			if (block != null) {
				base_blocks.add(block);
				// after we have first block, we can find all other blocks
				base_blocks.addAll(getBlockProcedureStartingWithNext(block));
			}
		}
		return base_blocks;
	}

	/**
	 * Returns the list of blocks that are directly arranged in the procedural order for the
	 * given start block under which to look for next elements
	 * <p>
	 * NOTE: The first element under given start_block must be "next" in order for this method
	 * to work.
	 *
	 * @param start_block The block under which to look for elements
	 * @return List of blocks under given block in execute order
	 */
	public static List<Element> getBlockProcedureStartingWithNext(Element start_block) {
		Element current = start_block;
		List<Element> base_blocks = new ArrayList<>();
		while (true) {
			// get next element if there is one
			List<Element> nextchildren = XMLUtil.getChildrenWithName(current, "next");
			if (nextchildren.isEmpty())
				break;
			Element next = nextchildren.getFirst();
			if (next == null)
				break;

			List<Element> nextblock = XMLUtil.getChildrenWithName(next, "block", "shadow");
			if (nextblock.isEmpty())
				break;
			Element block = nextblock.getFirst();
			if (block != null) {
				base_blocks.add(block);
				current = block;
			}
		}
		return base_blocks;
	}

	/**
	 * Calculates block's full color out of its hue value.
	 *
	 * @param hue The block's hue number
	 * @return Block's render number
	 */
	public static Color getBlockColorFromHUE(int hue) {
		return Color.getHSBColor(hue / 360f, PreferencesManager.PREFERENCES.blockly.colorSaturation.get() / 100f,
				PreferencesManager.PREFERENCES.blockly.colorValue.get() / 100f);
	}

	/**
	 * Returns the type of the block attached to an input element
	 *
	 * @param input The input node of the block
	 * @return The type of the block attached to the input, or null if no block is attached
	 */
	public static String getInputBlockType(Element input) {
		List<Element> outputBlocks = XMLUtil.getChildrenWithName(input, "block", "shadow");
		return outputBlocks.isEmpty() ? null : outputBlocks.getFirst().getAttribute("type");
	}

}
