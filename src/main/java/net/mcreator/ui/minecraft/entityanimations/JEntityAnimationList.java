/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2012-2020, Pylo
 * Copyright (C) 2020-2024, Pylo, opensource contributors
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

import net.mcreator.element.types.LivingEntity;
import net.mcreator.minecraft.DataListEntry;
import net.mcreator.ui.MCreator;
import net.mcreator.ui.component.entries.JSimpleEntriesList;
import net.mcreator.ui.component.util.ComponentUtils;
import net.mcreator.ui.help.IHelpContext;
import net.mcreator.ui.init.L10N;
import net.mcreator.ui.minecraft.states.PropertyDataWithValue;

import javax.swing.*;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class JEntityAnimationList extends JSimpleEntriesList<JEntityAnimationListEntry, LivingEntity.AnimationEntry> {

	private final Supplier<List<PropertyDataWithValue<?>>> entityDataListProvider;
	private final Predicate<DataListEntry> animationAvailable;

	public JEntityAnimationList(MCreator mcreator, IHelpContext gui,
			Supplier<List<PropertyDataWithValue<?>>> entityDataListProvider,
			Predicate<DataListEntry> animationAvailable) {
		super(mcreator, gui);
		this.entityDataListProvider = entityDataListProvider;
		this.animationAvailable = animationAvailable;

		add.setText(L10N.t("elementgui.living_entity.add_playable_animation"));

		ComponentUtils.borderWrap(this);
	}

	@Override
	protected JEntityAnimationListEntry newEntry(JPanel parent, List<JEntityAnimationListEntry> entryList,
			boolean userAction) {
		return new JEntityAnimationListEntry(mcreator, gui, parent, entryList, entityDataListProvider,
				animationAvailable);
	}

	public void entityDataListChanged() {
		entryList.forEach(JEntityAnimationListEntry::entityDataListChanged);
	}

}

