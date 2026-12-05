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

package net.mcreator.util;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ClasspathUtils {

	// <name>-<version number><optional qualifier or classifier>.jar
	private static final Pattern VERSIONED_LIBRARY = Pattern.compile("^(.+?)-(\\d+(?:\\.\\d+)*)(.*)\\.jar$");

	/**
	 * @return Pairs of libraries on the class path that are the same library in two different versions
	 */
	public static List<String> findConflictingLibraries() {
		List<String> conflicts = new ArrayList<>();
		Map<String, String> libraries = new HashMap<>();
		for (String entry : System.getProperty("java.class.path").split(File.pathSeparator)) {
			String fileName = new File(entry).getName();
			Matcher matcher = VERSIONED_LIBRARY.matcher(fileName);
			if (matcher.matches()) {
				// libraries are the same if they only differ in the version number
				String other = libraries.putIfAbsent(matcher.group(1) + matcher.group(3), fileName);
				if (other != null && !other.equals(fileName))
					conflicts.add(other + ", " + fileName);
			}
		}
		return conflicts;
	}

}
