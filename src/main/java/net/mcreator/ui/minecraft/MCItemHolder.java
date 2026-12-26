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

package net.mcreator.ui.minecraft;

import net.mcreator.element.parts.MItemBlock;
import net.mcreator.generator.mapping.NameMapper;
import net.mcreator.minecraft.DataListEntry;
import net.mcreator.minecraft.MCItem;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.dialogs.MCItemSelectorDialog;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.init.UIRES;
import net.mcreator.ui.validation.IValidable;
import net.mcreator.ui.validation.ValidationResult;
import net.mcreator.ui.validation.Validator;
import net.mcreator.ui.validation.validators.MCItemHolderValidator;
import net.mcreator.util.image.EmptyIcon;
import net.mcreator.util.image.ImageUtils;

import javax.annotation.Nonnull;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class MCItemHolder extends JButton implements IValidable {

	private static final Color bg = new Color(140, 140, 140);

	@Nonnull private String block = "";
	private boolean validReference = true;
	private final MCItemSelectorDialog selectorDialog;

	private boolean showValidation = true;
	private boolean removeButtonHover;
	private boolean openOnRightClick = true;

	private final List<ActionListener> listeners = new ArrayList<>();

	private final MCreator mcreator;

	public MCItemHolder(MCreator mcreator, MCItem.ListProvider blocksConsumer) {
		this(mcreator, blocksConsumer, false, false);
	}

	public MCItemHolder(MCreator mcreator, MCItem.ListProvider blocksConsumer, boolean supportTags) {
		this(mcreator, blocksConsumer, supportTags, false);
	}

	public MCItemHolder(MCreator mcreator, MCItem.ListProvider blocksConsumer, boolean supportTags,
			boolean hasPotions) {
		this.mcreator = mcreator;
		selectorDialog = new MCItemSelectorDialog(mcreator, blocksConsumer, supportTags, hasPotions);
		selectorDialog.setItemSelectedListener(_ -> {
			MCItem selectedItem = selectorDialog.getSelectedMCItem();
			if (selectedItem != null) {
				setBlock(new MItemBlock(mcreator.getWorkspace(), selectedItem.getName()));
			}
		});
		initGUI();
	}

	public MCItemHolder disableRightClick() {
		this.openOnRightClick = false;
		return this;
	}

	public void addBlockSelectedListener(ActionListener al) {
		listeners.add(al);
	}

	public void setBlock(MItemBlock mItemBlock) {
		// Broken references are kept so they can be shown, but are treated as empty by the getters
		if (mItemBlock != null && mItemBlock.getUnmappedValue() != null && !mItemBlock.getUnmappedValue().isEmpty()) {
			setIcon(new ImageIcon(ImageUtils.resizeAA(
					MCItem.getBlockIconBasedOnName(mcreator.getWorkspace(), mItemBlock.getUnmappedValue()).getImage(),
					25)));
			this.block = mItemBlock.getUnmappedValue();
			this.validReference = mItemBlock.isValidReference();
		} else {
			setIcon(new EmptyIcon(25, 25));
			block = "";
			validReference = true;
		}
		listeners.forEach(listener -> listener.actionPerformed(new ActionEvent("", 0, "")));
		getValidationStatus();
	}

	public MItemBlock getBlock() {
		return new MItemBlock(mcreator.getWorkspace(), validReference ? block : "");
	}

	/**
	 * @return true if selector has item defined (air doesn't count as an item)
	 */
	public boolean containsItem() {
		return validReference && !(block.isEmpty() || block.equals("Blocks.AIR") || block.equals("Blocks.VOID_AIR")
				|| block.equals("Blocks.CAVE_AIR"));
	}

	/**
	 * @return true if selector has item defined (air also counts)
	 */
	public boolean containsItemOrAir() {
		return validReference && !block.isEmpty();
	}

	public boolean containsAir() {
		return containsItemOrAir() && !containsItem();
	}

	private void initGUI() {
		setMargin(new Insets(0, 0, 0, 0));
		setIcon(new EmptyIcon(25, 25));
		setCursor(new Cursor(Cursor.HAND_CURSOR));
		setContentAreaFilled(false);
		setFocusPainted(false);
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder());
		addMouseListener(new MouseAdapter() {
			@Override public void mouseClicked(MouseEvent e) {
				if (isEnabled() && (e.getButton() != MouseEvent.BUTTON3 || openOnRightClick)) {
					if ((e.getButton() == MouseEvent.BUTTON2
							|| e.getX() > 1 && e.getX() < 11 && e.getY() < getHeight() - 1
							&& e.getY() > getHeight() - 11) && !block.isEmpty()) {
						setBlock(null);
					} else {
						// If custom element is removed while this holder is loaded, validReference might not be updated yet
						var toSelect = (block.isEmpty() || block.startsWith("TAG:") || !getBlock().isValidReference()) ?
								null :
								new MCItem(new DataListEntry.Dummy(block));
						selectorDialog.setInitialSelection(toSelect);
						selectorDialog.setVisible(true); // show block selector
					}
					repaint();
				}
			}

			@Override public void mouseExited(MouseEvent e) {
				removeButtonHover = false;
				repaint();
			}
		});
		addMouseMotionListener(new MouseMotionAdapter() {
			@Override public void mouseMoved(MouseEvent e) {
				super.mouseMoved(e);
				removeButtonHover =
						e.getX() > 1 && e.getX() < 11 && e.getY() < getHeight() - 1 && e.getY() > getHeight() - 11;
				repaint();
			}
		});
	}

	@Override public void paintComponent(Graphics g) {

		if (showValidation && validator != null && currentValidationResult != null
				&& currentValidationResult.type() != ValidationResult.Type.PASSED)
			g.setColor(currentValidationResult.type().getColor());
		else if (!validReference)
			g.setColor(ValidationResult.Type.ERROR.getColor());
		else
			g.setColor(isEnabled() ? bg : bg.brighter());

		g.fillRect(0, 0, getWidth(), getHeight());

		super.paintComponent(g);

		if (showValidation) {
			if (!block.isEmpty()) {
				ImageIcon removeIcon;
				if (removeButtonHover || !isEnabled()) {
					removeIcon = ImageUtils.changeSaturation(UIRES.get("18px.remove"), 0.6f);
				} else {
					removeIcon = UIRES.get("18px.remove");
				}
				g.drawImage(removeIcon.getImage(), 0, getHeight() - 11, 11, 11, null);
			}

			if (validator != null && currentValidationResult != null
					&& currentValidationResult.type() != ValidationResult.Type.PASSED) {
				currentValidationResult.type().icon(11).paintIcon(this, g, getWidth() - 11, getHeight() - 11);
			}

		}

	}

	public void setValidationShownFlag(boolean showValidation) {
		this.showValidation = showValidation;
		repaint();
	}

	public MCItemHolder requireValue(String errorMessageKey) {
		return requireValue(errorMessageKey, false);
	}

	public MCItemHolder requireValue(String errorMessageKey, boolean considerAirAsEmpty) {
		MCItemHolderValidator validator = new MCItemHolderValidator(this).setEmptyMessage(L10N.t(errorMessageKey));
		if (considerAirAsEmpty)
			validator.considerAirAsEmpty();
		this.setValidator(validator);
		return this;
	}

	private void updateTooltipText() {
		boolean hasValidationMessage =
				currentValidationResult != null && currentValidationResult.type() != ValidationResult.Type.PASSED;
		if (!validReference) {
			this.setToolTipText(
					L10N.t("mcitemholder.broken_reference", block.replace(NameMapper.MCREATOR_PREFIX, "")) + (
							hasValidationMessage ?
									"\n" + currentValidationResult.message() :
									""));
		} else if (!block.isEmpty()) {
			String readableName = getBlock().getDataListEntry().map(DataListEntry::getReadableName)
					.orElse(block.replace(NameMapper.MCREATOR_PREFIX, ""));
			this.setToolTipText(readableName + (hasValidationMessage ?
					"\n" + currentValidationResult.message() :
					""));
		} else if (hasValidationMessage) {
			this.setToolTipText(currentValidationResult.message());
		} else {
			this.setToolTipText(null);
		}
	}

	//validation code
	private Validator validator = null;
	private ValidationResult currentValidationResult = null;

	@Override public ValidationResult getValidationStatus() {
		ValidationResult validationResult = validator == null ? null : validator.validateIfEnabled(this);

		this.currentValidationResult = validationResult;

		//repaint as new validation status might have to be rendered
		repaint();
		// Update tooltip text as validation status might have changed
		updateTooltipText();

		return validationResult;
	}

	@Override public void setValidator(Validator validator) {
		this.validator = validator;
	}

	@Override public Validator getValidator() {
		return validator;
	}
}