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

public abstract class MCSound {
	private String fileName;
	private double volume;
	private double pitch;
	private int weight;

	public MCSound(String fileName) {
		this(fileName, 1f, 1f, 1);
	}

	public MCSound(String name, double volume, double pitch, int weight) {
		this.fileName = name;
		this.volume = volume;
		this.pitch = pitch;
		this.weight = weight;
	}

	public String getName() {
		return fileName;
	}

	public void setName(String name) {
		this.fileName = name;
	}

	public double getVolume() {
		return (float) volume;
	}

	public void setVolume(double volume) {
		this.volume = volume;
	}

	public double getPitch() {
		return (float) pitch;
	}

	public void setPitch(double pitch) {
		this.pitch = pitch;
	}

	public int getWeight() {
		return weight;
	}

	public void setWeight(int weight) {
		this.weight = weight;
	}

	public boolean isInline(boolean isStream) {
		return volume == 1 && pitch == 1 && weight == 1 && !isStream;
	}

	@Override public String toString() {
		return fileName;
	}
}