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

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import net.mcreator.generator.GeneratorFlavor;

import javax.annotation.Nullable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public abstract class MCSoundElement<T extends MCSound> implements IElement {
	private final String name;
	private List<T> files;
	@Nullable private String subtitle;

	public MCSoundElement(String name, List<T> files, @Nullable String subtitle) {
		this.name = name;
		this.files = files;
		this.subtitle = subtitle;
	}

	@Override public String toString() {
		return getName();
	}

	@Override public boolean equals(Object element) {
		return element instanceof MCSoundElement && name.equals(((MCSoundElement<?>) element).getName());
	}

	@Override public int hashCode() {
		return name.hashCode();
	}

	@Override public String getName() {
		return name;
	}

	public String getJavaName() {
		return name.toUpperCase(Locale.ENGLISH).replace(".", "_").replace("/", "_").replace(":", "_").replace("-", "_");
	}

	public List<T> getFiles() {
		return files;
	}

	public void setFiles(List<T> files) {
		this.files = files;
	}

	public @Nullable String getSubtitle() {
		return subtitle;
	}

	public void setSubtitle(@Nullable String subtitle) {
		this.subtitle = subtitle;
	}

	public static class MCSoundElementDeserializer implements JsonDeserializer<MCSoundElement<?>> {
		private final boolean isBedrock;

		public MCSoundElementDeserializer(@Nullable GeneratorFlavor generatorFlavor) {
			this.isBedrock = generatorFlavor == GeneratorFlavor.ADDON;
		}

		@SuppressWarnings("unchecked") @Override
		public MCSoundElement<?> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
				throws JsonParseException {
			JsonObject jsonObject = json.getAsJsonObject();

			List<MCSound> files;
			try {
				files = context.deserialize(jsonObject.get("files").getAsJsonArray(), (isBedrock ?
						new TypeToken<List<BESoundElement.BESound>>() {} :
						new TypeToken<List<SoundElement.JavaSound>>() {}).getType());
			} catch (Exception e) {
				files = new ArrayList<>();
			}

			// MCreator 2026.2 converter
			String category = "neutral";
			if (jsonObject.has("category") && jsonObject.get("category").getAsString() instanceof String str) {
				List<String> oldFiles;
				if (jsonObject.has("file")) {
					oldFiles = Collections.singletonList(jsonObject.get("file").getAsString());
				} else {
					try {
						oldFiles = context.deserialize(jsonObject.get("files").getAsJsonArray(),
								new TypeToken<List<String>>() {}.getType());
					} catch (Exception e) {
						oldFiles = new ArrayList<>();
					}
				}
				List<MCSound> finalFiles = files;
				category = str;

				if (isBedrock) {
					oldFiles.forEach(oldFile -> finalFiles.add(new BESoundElement.BESound(oldFile)));
				} else {
					oldFiles.forEach(oldFile -> finalFiles.add(new SoundElement.JavaSound(oldFile)));
					files.forEach(file -> ((SoundElement.JavaSound) file).setCategory(str));
				}
			} else if (isBedrock) {
				category = getObjValue(jsonObject, "beCategory", category);
			}

			String name = jsonObject.get("name").getAsString();
			String subtitle = getObjValue(jsonObject, "subtitle", null);

			return isBedrock ?
					new BESoundElement(name, category, (List<BESoundElement.BESound>) (List<?>) files,
							getFloatValue(jsonObject, "min"), getFloatValue(jsonObject, "max"), subtitle) :
					new SoundElement(name, (List<SoundElement.JavaSound>) (List<?>) files, subtitle);
		}

		private static Float getFloatValue(JsonObject jsonObject, String name) {
			return jsonObject.has(name) ? jsonObject.get(name).getAsFloat() : 0;
		}

		private static String getObjValue(JsonObject jsonObject, String name, String defaultValue) {
			return jsonObject.has(name) ? jsonObject.get(name).getAsString() : defaultValue;
		}
	}

}
