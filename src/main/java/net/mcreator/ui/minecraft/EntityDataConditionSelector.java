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

package net.mcreator.ui.minecraft;

import net.mcreator.blockly.data.Dependency;
import net.mcreator.element.parts.procedure.Procedure;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.component.util.ComboBoxFullWidthPopup;
import net.mcreator.ui.component.util.ComboBoxUtil;
import net.mcreator.ui.help.IHelpContext;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.minecraft.states.PropertyData;
import net.mcreator.ui.minecraft.states.PropertyDataWithValue;
import net.mcreator.ui.procedure.AbstractProcedureSelector;
import net.mcreator.ui.procedure.ProcedureSelector;
import net.mcreator.util.ListUtils;
import net.mcreator.workspace.elements.VariableTypeLoader;

import javax.annotation.Nullable;
import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import java.awt.*;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class EntityDataConditionSelector extends JPanel {

	private final JComboBox<String> conditionSource = new JComboBox<>();
	private final ProcedureSelector condition;
	private final Supplier<List<PropertyDataWithValue<?>>> entityDataListProvider;

	public EntityDataConditionSelector(IHelpContext helpContext, MCreator mcreator, String eventName,
			Supplier<List<PropertyDataWithValue<?>>> entityDataListProvider) {
		super(new BorderLayout(5, 0));
		setOpaque(false);
		this.entityDataListProvider = entityDataListProvider;

		condition = new ProcedureSelector(helpContext, mcreator, eventName, ProcedureSelector.Side.CLIENT, true,
				VariableTypeLoader.BuiltInTypes.LOGIC,
				Dependency.fromString("x:number/y:number/z:number/world:world/entity:entity")).makeInline();

		conditionSource.addPopupMenuListener(new ComboBoxFullWidthPopup() {
			@Override public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
				reloadConditionSources();
				super.popupMenuWillBecomeVisible(e);
			}
		});
		conditionSource.addActionListener(_ -> updateConditionEnabled());
		conditionSource.setPrototypeDisplayValue("XXXXXXXXXXXXXXXXXX");

		reloadConditionSources();
		conditionSource.setSelectedIndex(0);

		add(conditionSource, BorderLayout.WEST);
		add(condition, BorderLayout.CENTER);
	}

	public void refreshListKeepSelected(@Nullable AbstractProcedureSelector.ReloadContext context) {
		condition.refreshListKeepSelected(context);
		reloadConditionSources();
	}

	public void entityDataListChanged() {
		reloadConditionSources();
		if (conditionSource.getSelectedIndex() == -1)
			conditionSource.setSelectedIndex(0);
	}

	private void reloadConditionSources() {
		ComboBoxUtil.updateComboBoxContents(conditionSource,
				ListUtils.merge(Collections.singleton(L10N.t("elementgui.living_entity.layer_condition_procedure")),
						entityDataListProvider.get().stream().filter(e -> e.property() instanceof PropertyData.LogicType)
								.map(e -> e.property().getName()).toList()));
	}

	private void updateConditionEnabled() {
		condition.setEnabled(isEnabled() && conditionSource.getSelectedIndex() <= 0);
	}

	@Override public void setEnabled(boolean enabled) {
		super.setEnabled(enabled);
		conditionSource.setEnabled(enabled);
		updateConditionEnabled();
	}

	public Procedure getSelectedProcedure() {
		return condition.getSelectedProcedure();
	}

	@Nullable public String getSelectedSyncedData() {
		return conditionSource.getSelectedIndex() > 0 ? (String) conditionSource.getSelectedItem() : null;
	}

	public void setCondition(Procedure procedure, @Nullable String syncedData) {
		condition.setSelectedProcedure(procedure);
		reloadConditionSources();
		if (syncedData != null)
			conditionSource.setSelectedItem(syncedData);
		else if (conditionSource.getItemCount() > 0)
			conditionSource.setSelectedIndex(0);
		updateConditionEnabled();
	}

}
