/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2025 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.railwayteam.railways.config;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.NotImplementedException;
import org.jetbrains.annotations.ApiStatus;

import dev.architectury.injectables.annotations.ExpectPlatform;

@SuppressWarnings("unused")
public class CRConfigs {
    @ExpectPlatform
    public static CClient client() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static CCommon common() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static CServer server() {
        throw new AssertionError();
    }

    public static String migrateClient(String contents) {
        Map<String, String> m = new HashMap<>();
        m.put("conductorSpyShader", "useConductorSpyShader");
        m.put("extendedCouplerDebug", "showExtendedCouplerDebug");
        m.put("trackOverlayOffset", "trackOverlayOffset");
        m.put("skipClientsideDerailing", "skipClientDerailing");

        m.put("trainSmokePercentage", "smoke.smokePercentage");
        m.put("trainSmokeLifetime", "smoke.smokeLifetime");
        m.put("smokeTextureQuality", "smoke.smokeQuality");

        Map<String, String> trueMap = new HashMap<>();
        for (Map.Entry<String, String> entry : m.entrySet()) {
            trueMap.put("general." + entry.getKey(), "client." + entry.getValue());
        }
        return migrate(contents, trueMap);
    }

    public static String migrateCommon(String contents) {
        Map<String, String> m = new HashMap<>();
        m.put("registerMissingTracks", "registerMissingTracks");
        m.put("disableDatafixer", "disableDatafixer");

        Map<String, String> trueMap = new HashMap<>();
        for (Map.Entry<String, String> entry : m.entrySet()) {
            trueMap.put("general." + entry.getKey(), entry.getValue());
        }
        return migrate(contents, trueMap);
    }

    private static class TomlGroup {
        private final Map<String, TomlGroup> subgroups = new HashMap<>();
        private final Map<String, String> entries = new HashMap<>();
        private final String path;

        private static TomlGroup root() {
            return new TomlGroup("");
        }

        private TomlGroup(String path) {
            this.path = path;
        }

        public boolean isRoot() {
            return path.isEmpty();
        }

        public void add(String key, String value) {
            if (!isRoot())
                throw new NotImplementedException();

            String[] pieces = key.split("\\.");
            String subKey = pieces[pieces.length - 1];
            TomlGroup targetedGroup = this;
            for (int i = 0; i < pieces.length - 1; i++) {
                targetedGroup = targetedGroup.getOrCreateSubGroup(pieces[i]);
            }
            targetedGroup.entries.put(subKey, value);
        }

        private TomlGroup getOrCreateSubGroup(String subKey) {
            return subgroups.computeIfAbsent(subKey, (sk) -> new TomlGroup(path.isEmpty() ? sk : path + "." + sk));
        }

        private void write(StringBuilder b) {
            if (!isRoot()) {
                b.append("\n[").append(path).append("]");
            }

            for (Map.Entry<String, String> entry : entries.entrySet()) {
                b.append("\n").append(entry.getKey()).append(" = ").append(entry.getValue());
            }

            for (TomlGroup subGroup : subgroups.values()) {
                subGroup.write(b);
            }
        }

        private String write() {
            StringBuilder b = new StringBuilder();
            b.append("# Automatically written by a converter");
            write(b);
            b.append("\n");
            return b.toString();
        }
    }

    @ApiStatus.Internal
    public static String migrate(String contents, Map<String, String> pathMap) {
        TomlGroup root = TomlGroup.root();
        String keyPrefix = "";
        List<String> lines = contents.lines().toList();
        for (String line : lines) {
            if (line.isEmpty())
                continue;
            int commentIdx = line.indexOf('#');
            if (commentIdx != -1)
                line = line.substring(0, commentIdx);
            line = line
                .trim()
                .replaceAll(" ", "");

            if (line.isEmpty())
                continue;

            if (line.startsWith("[") && line.endsWith("]")) {
                keyPrefix = line.substring(1, line.length() - 1) + ".";
            } else if (line.contains("=")) {
                String[] pieces = line.split("=", 2);
                String key = keyPrefix + pieces[0].trim();
                if (!pathMap.containsKey(key))
                    continue;
                root.add(pathMap.get(key), pieces[1].trim());
            }
        }

        return root.write();
    }

    @ExpectPlatform
    public static boolean getDisableDatafixer() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean getRegisterMissingTracks() {
        throw new AssertionError();
    }
}
