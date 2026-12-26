/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2026 The Railways Team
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

import net.fabricmc.loom.task.RemapJarTask

architectury.neoForge()

loom {
    val common = project(":common")
    accessWidenerPath = common.loom.accessWidenerPath

    if (findProject(":fabric") == null) {
        runs {
            create("datagen") {
                data()

                name = "Minecraft Data"
                programArgs("--all", "--mod", "railways")
                programArgs("--output", common.file("src/generated/resources").absolutePath)
                programArgs("--existing", common.file("src/main/resources").absolutePath)
                programArgs("--existing-mod", "create")

                environmentVariable("DATAGEN", "TRUE")
            }
        }
    }

    neoForge {
        log4jConfigs.setFrom(project(":neoforge").file("log4j.xml"))

        runs.configureEach {
            // force proper color logs
            vmArg("-Dterminal.jline=true")
        }
    }
}

tasks.named<RemapJarTask>("remapJar") {
    atAccessWideners.add(loom.accessWidenerPath.get().asFile.name)
}

dependencies {
    neoForge("net.neoforged:neoforge:${"neoforge_version"()}")

    // Create and its dependencies
    modImplementation("com.simibubi.create:create-${"minecraft_version"()}:${"create_neoforge_version"()}:slim") { isTransitive = false }
    modImplementation("net.createmod.ponder:ponder-neoforge:${"ponder_version"()}+mc${"minecraft_version"()}")
    modImplementation("com.tterrag.registrate:Registrate:${"registrate_neoforge_version"()}")
    modCompileOnly("dev.engine-room.flywheel:flywheel-neoforge-api-${"minecraft_version"()}:${"flywheel_version"()}")
    modRuntimeOnly("dev.engine-room.flywheel:flywheel-neoforge-${"minecraft_version"()}:${"flywheel_version"()}")

    // Development QOL
    modLocalRuntime("dev.emi:emi-neoforge:${"emi_version"()}")

    modCompileOnly("mezz.jei:jei-${"minecraft_version"()}-common-api:${"jei_version"()}")
    modCompileOnly("mezz.jei:jei-${"minecraft_version"()}-neoforge-api:${"jei_version"()}")
    modLocalRuntime("mezz.jei:jei-${"minecraft_version"()}-neoforge:${"jei_version"()}")

    modCompileOnly("de.maxhenkel.voicechat:voicechat-api:${"voicechat_api_version"()}")

    if ("enable_simple_voice_chat"().toBoolean()) {
        modLocalRuntime("maven.modrinth:simple-voice-chat:forge-${"voicechat_version"()}")
    }

    // mod compat for tracks
    if ("enable_hexcasting"().toBoolean()) {
        modLocalRuntime("at.petra-k.paucal:paucal-forge-${"minecraft_version"()}:${"paucal_version"()}")
        modLocalRuntime("at.petra-k.hexcasting:hexcasting-forge-${"minecraft_version"()}:${"hexcasting_version"()}") {
            exclude(group = "com.github.Virtuoel", module = "Pehkui")
            exclude(group = "net.minecraftforge", module = "forge")
            exclude(group = "top.theillusivec4.curios", module = "curios-forge")
            exclude(group = "mezz.jei", module = "jei-1.19.2-forge")
        }
        //modApi("com.github.Virtuoel:Pehkui:${pehkui_version}-${minecraft_version}-forge") // probably not needed
        modLocalRuntime("vazkii.patchouli:Patchouli:${"minecraft_version"()}-${"patchouli_version"()}")
        modLocalRuntime("thedarkcolour:kotlinforforge:${"kotlin_for_neoforge_version"()}")
    }

    if ("enable_byg"().toBoolean()) {
        modLocalRuntime("maven.modrinth:biomesyougo:${"byg_version"()}-forge")
    }
    if ("enable_byg"().toBoolean() || "enable_bop"().toBoolean()) {
        modLocalRuntime("maven.modrinth:terrablender:${"terrablender_version_neoforge"()}")
    }
    if ("enable_bop"().toBoolean()) {
        modLocalRuntime("curse.maven:biomesoplenty-220318:${"bop_version"()}")
    }
    if ("enable_dnd"().toBoolean()) {
        modLocalRuntime("maven.modrinth:create-dreams-and-desires:${"dnd_version"()}")
    }
    if ("enable_quark"().toBoolean()) {
        modLocalRuntime("org.violetmoon.quark:Quark:${"quark_version"()}")
        modLocalRuntime("org.violetmoon.zeta:zeta:${"zeta_version"()}")
    }

    if ("enable_tfc"().toBoolean()) {
        modLocalRuntime("vazkii.patchouli:Patchouli:${"minecraft_version"()}-${"patchouli_version"()}-FORGE")
        modLocalRuntime("maven.modrinth:terrafirmacraft:${"tfc_version"()}")
    }

    if ("enable_sodium_rubidium"().toBoolean()) {
        modLocalRuntime("maven.modrinth:rubidium:${"rubidium_version"()}")
    }

    if ("enable_sc"().toBoolean()) {
        modLocalRuntime("curse.maven:securitycraft-64760:${"sc_version"()}")
    }

    // Sable
    if ("enable_sable"().toBoolean()) {
        modLocalRuntime("dev.ryanhcode.sable:sable-neoforge-${"minecraft_version"()}:${"sable_version"()}")
        modLocalRuntime("foundry.veil:veil-neoforge-${"minecraft_version"()}:${"sable_veil_version"()}") {
            exclude("maven.modrinth")
            exclude("me.fallenbreath")
        }
        forgeRuntimeLibrary("gg.moonflower:molang-compiler:${"sable_molang_compiler_version"()}")
        forgeRuntimeLibrary("io.github.ocelot:glsl-processor:${"sable_glsl_processor_version"()}")
    }

    include(modApi("dev.ryanhcode.sable-companion:sable-companion-common-${"minecraft_version"()}:[${"sable_companion_version"()},)") {
        version { prefer("sable_companion_version"()) }
    })


    compileOnly(annotationProcessor("io.github.llamalad7:mixinextras-common:${"mixin_extras_version"()}")!!)!!
    implementation(include("io.github.llamalad7:mixinextras-neoforge:${"mixin_extras_version"()}")!!)!!
}

operator fun String.invoke(): String {
    return rootProject.ext[this] as? String
        ?: throw IllegalStateException("Property $this is not defined")
}
