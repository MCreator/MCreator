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

package net.mcreator.workspace.elements;

import javax.annotation.Nullable;
import java.util.List;

public class BESoundElement extends MCSoundElement<BESoundElement.BESound> {
	private String beCategory;
	private double minAttenuationDistance;
	private double maxAttenuationDistance;

	public BESoundElement(String name, List<BESound> files, @Nullable String subtitle) {
		this(name, "neutral", files, 0, 0, subtitle);
	}

	public BESoundElement(String name, String beCategory, List<BESound> files, double minAttenuationDistance,
			double maxAttenuationDistance, @Nullable String subtitle) {
		super(name, files, subtitle);
		this.beCategory = beCategory;
		this.minAttenuationDistance = minAttenuationDistance;
		this.maxAttenuationDistance = maxAttenuationDistance;
	}

	public String getBECategory() {
		return beCategory;
	}

	public double getMinAttenuationDistance() {
		return (float) minAttenuationDistance;
	}

	public double getMaxAttenuationDistance() {
		return (float) maxAttenuationDistance;
	}

	public void setBECategory(String beCategory) {
		this.beCategory = beCategory;
	}

	public void setMinAttenuationDistance(double minAttenuationDistance) {
		this.minAttenuationDistance = minAttenuationDistance;
	}

	public void setMaxAttenuationDistance(double maxAttenuationDistance) {
		this.maxAttenuationDistance = maxAttenuationDistance;
	}

	public static class BESound extends MCSound {
		private boolean beIs3D = true;
		private boolean beInterruptible = true;

		public BESound(String name) {
			super(name);
		}

		public BESound(String name, double volume, double pitch, int weight, boolean beIs3D, boolean beInterruptible) {
			super(name, volume, pitch, weight);

			this.beIs3D = beIs3D;
			this.beInterruptible = beInterruptible;
		}

		public boolean isBEIs3D() {
			return beIs3D;
		}

		public void setBEIs3D(boolean beIs3D) {
			this.beIs3D = beIs3D;
		}

		public boolean isBEInterruptible() {
			return beInterruptible;
		}

		public void setBEInterruptible(boolean beInterruptible) {
			this.beInterruptible = beInterruptible;
		}

		@Override
		public boolean isInline(boolean isStream) {
			return super.isInline(isStream) && beIs3D && beInterruptible;
		}
	}
}