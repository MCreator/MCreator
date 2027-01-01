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

package net.mcreator.workspace.elements;

import javax.annotation.Nullable;
import java.util.List;

public class SoundElement extends MCSoundElement<SoundElement.JavaSound> {

	public SoundElement(String name, List<JavaSound> files, @Nullable String subtitle) {
		super(name, files, subtitle);
	}

	public static class JavaSound extends MCSound {
		private String category = "neutral";
		private int attenuationDistance = 16;

		public JavaSound(String name) {
			super(name);
		}

		public JavaSound(String name, double volume, double pitch, int weight, int attenuationDistance,
				String category) {
			super(name, volume, pitch, weight);

			this.category = category;
			this.attenuationDistance = attenuationDistance;
		}

		public String getCategory() {
			return category;
		}

		public void setCategory(String category) {
			this.category = category;
		}

		public int getAttenuationDistance() {
			return attenuationDistance;
		}

		public void setAttenuationDistance(int attenuationDistance) {
			this.attenuationDistance = attenuationDistance;
		}

		public boolean isInline() {
			return isInline(category.equals("record") || category.equals("music")) && attenuationDistance == 16;
		}
	}
}
