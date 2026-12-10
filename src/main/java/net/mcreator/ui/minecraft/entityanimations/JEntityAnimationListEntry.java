/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2012-2020, Pylo
 * Copyright (C) 2020-2023, Pylo, opensource contributors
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

package net.mcreator.ui.minecraft.entityanimations;

import net.mcreator.blockly.data.Dependency;
import net.mcreator.element.parts.Animation;
import net.mcreator.element.types.LivingEntity;
import net.mcreator.minecraft.DataListEntry;
import net.mcreator.minecraft.ElementUtil;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.component.JEmptyBox;
import net.mcreator.ui.component.entries.JSimpleListEntry;
import net.mcreator.ui.component.util.ComboBoxFullWidthPopup;
import net.mcreator.ui.component.util.ComboBoxUtil;
import net.mcreator.ui.help.HelpUtils;
import net.mcreator.ui.help.IHelpContext;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.minecraft.DataListComboBox;
import net.mcreator.ui.minecraft.states.PropertyData;
import net.mcreator.ui.minecraft.states.PropertyDataWithValue;
import net.mcreator.ui.procedure.ProcedureSelector;
import net.mcreator.util.ListUtils;
import net.mcreator.workspace.elements.VariableTypeLoader;

import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import java.awt.*;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class JEntityAnimationListEntry extends JSimpleListEntry<LivingEntity.AnimationEntry> {

	private final MCreator mcreator;
	private final Supplier<List<PropertyDataWithValue<?>>> entityDataListProvider;
	private final Predicate<DataListEntry> animationAvailable;
	private boolean loadingAnimation;

	private final DataListComboBox animation;
	private final JComboBox<String> conditionSource = new JComboBox<>();
	private final ProcedureSelector condition;

	private final JSpinner speed = new JSpinner(new SpinnerNumberModel(1, 0, 100, 0.1));
	private final JSpinner amplitude = new JSpinner(new SpinnerNumberModel(1, 0, 1000, 0.1));

	private final JCheckBox walking = new JCheckBox(L10N.t("elementgui.animations.animation_walking"));

	public JEntityAnimationListEntry(MCreator mcreator, IHelpContext gui, JPanel parent,
			List<JEntityAnimationListEntry> entryList,
			Supplier<List<PropertyDataWithValue<?>>> entityDataListProvider,
			Predicate<DataListEntry> animationAvailable) {
		super(parent, entryList);
		this.mcreator = mcreator;
		this.entityDataListProvider = entityDataListProvider;
		this.animationAvailable = animationAvailable;

		line.setLayout(new BorderLayout(2, 2));
		line.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

		condition = new ProcedureSelector(gui.withEntry("animations/condition_animation"), mcreator,
				L10N.t("elementgui.animations.animation_condition"), ProcedureSelector.Side.CLIENT, true,
				VariableTypeLoader.BuiltInTypes.LOGIC,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity")).makeInline();

		conditionSource.addPopupMenuListener(new ComboBoxFullWidthPopup() {
			@Override public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
				reloadConditionSources();
				super.popupMenuWillBecomeVisible(e);
			}
		});
		conditionSource.addActionListener(
				_ -> condition.setEnabled(isEnabled() && conditionSource.getSelectedIndex() <= 0));
		conditionSource.setPrototypeDisplayValue("XXXXXXXXXXXXXXXXXXXXX");

		animation = new DataListComboBox(mcreator) {
			@Override public void setSelectedItem(Object item) {
				if (loadingAnimation || !(item instanceof DataListEntry entry) || animationAvailable.test(entry))
					super.setSelectedItem(item);
			}
		};
		animation.setPrototypeDisplayValue(new DataListEntry.Dummy("XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"));
		ListCellRenderer<? super DataListEntry> animationRenderer = animation.getRenderer();
		animation.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
			Component component = animationRenderer.getListCellRendererComponent(list, value, index, isSelected,
					cellHasFocus);
			component.setEnabled(value == null || animationAvailable.test(value));
			return component;
		});
		animation.addActionListener(_ -> refreshAnimationOptions(isEnabled()));

		JPanel topLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
		JPanel bottomLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));

		topLine.setOpaque(false);
		bottomLine.setOpaque(false);

		topLine.add(HelpUtils.wrapWithHelpButton(gui.withEntry("animations/animation"),
				L10N.label("elementgui.animations.animation")));
		topLine.add(animation);

		topLine.add(HelpUtils.wrapWithHelpButton(gui.withEntry("animations/animation_speed"),
				L10N.label("elementgui.animations.animation_speed")));
		topLine.add(speed);

		topLine.add(new JEmptyBox(40, 2));

		topLine.add(HelpUtils.wrapWithHelpButton(gui.withEntry("animations/animation_walking"), walking));

		topLine.add(HelpUtils.wrapWithHelpButton(gui.withEntry("animations/animation_amplitude"),
				L10N.label("elementgui.animations.animation_amplitude")));
		topLine.add(amplitude);

		bottomLine.add(HelpUtils.wrapWithHelpButton(gui.withEntry("animations/condition_source"),
				L10N.label("elementgui.animations.animation_condition_source")));
		bottomLine.add(conditionSource);

		bottomLine.add(condition);

		line.add(topLine, BorderLayout.NORTH);
		line.add(bottomLine, BorderLayout.SOUTH);

		walking.addActionListener(_ -> refreshAnimationOptions(isEnabled()));
		refreshAnimationOptions(true);

		speed.setPreferredSize(new Dimension(55, 36));
		amplitude.setPreferredSize(new Dimension(55, 36));

		conditionSource.setPreferredSize(new Dimension(220, 36));
	}

	@Override public void reloadDataLists() {
		condition.refreshListKeepSelected(null);
		reloadConditionSources();

		loadingAnimation = true;
		ComboBoxUtil.updateComboBoxContents(animation, ElementUtil.loadEntityAnimations(mcreator.getWorkspace()));
		loadingAnimation = false;
	}

	private void refreshAnimationOptions(boolean enabled) {
		boolean pose = "pose".equals(animation.getSelectedItem().getType());
		speed.setEnabled(enabled && !pose);
		walking.setEnabled(enabled && !pose);
		amplitude.setEnabled(enabled && !pose && walking.isSelected());
	}

	private void reloadConditionSources() {
		ComboBoxUtil.updateComboBoxContents(conditionSource,
				ListUtils.merge(Collections.singleton(L10N.t("elementgui.animations.animation_condition_procedure")),
						logicEntityDataNames()));
	}

	private List<String> logicEntityDataNames() {
		return entityDataListProvider.get().stream().filter(e -> e.property() instanceof PropertyData.LogicType)
				.map(e -> e.property().getName()).toList();
	}

	void entityDataListChanged() {
		reloadConditionSources();
		if (conditionSource.getSelectedIndex() == -1) // selected entity data entry was removed
			conditionSource.setSelectedIndex(0);
	}

	@Override protected void setEntryEnabled(boolean enabled) {
		animation.setEnabled(enabled);
		conditionSource.setEnabled(enabled);
		condition.setEnabled(enabled && conditionSource.getSelectedIndex() <= 0);
		refreshAnimationOptions(enabled);
	}

	@Override public LivingEntity.AnimationEntry getEntry() {
		LivingEntity.AnimationEntry entry = new LivingEntity.AnimationEntry();
		entry.animation = new Animation(mcreator.getWorkspace(), animation.getSelectedItem());
		entry.condition = condition.getSelectedProcedure();
		entry.syncedDataCondition =
				conditionSource.getSelectedIndex() > 0 ? (String) conditionSource.getSelectedItem() : null;
		entry.speed = (double) speed.getValue();
		entry.amplitude = (double) amplitude.getValue();
		entry.walking = walking.isSelected();
		return entry;
	}

	@Override public void setEntry(LivingEntity.AnimationEntry e) {
		loadingAnimation = true;
		animation.setSelectedItem(e.animation);
		loadingAnimation = false;
		condition.setSelectedProcedure(e.condition);
		if (e.syncedDataCondition != null)
			conditionSource.setSelectedItem(e.syncedDataCondition);
		else if (conditionSource.getItemCount() > 0)
			conditionSource.setSelectedIndex(0);
		condition.setEnabled(isEnabled() && conditionSource.getSelectedIndex() <= 0);
		speed.setValue(e.speed);
		amplitude.setValue(e.amplitude);
		walking.setSelected(e.walking);
		refreshAnimationOptions(isEnabled());
	}

}
