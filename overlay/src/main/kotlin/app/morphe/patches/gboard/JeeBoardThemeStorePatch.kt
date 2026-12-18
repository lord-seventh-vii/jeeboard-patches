// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.patches.gboard

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourcePatch
import com.google.gson.JsonParser
import dev.jason.gboardpatches.patches.gboard.gboardCustomThemePatch

/**
 * Adds the checksum-pinned Lord Seventh packs to the upstream Custom Theme gallery.
 * Uses its existing on-demand downloader, cache and native importer.
 * Catalog refresh needs a new patch bundle; no runtime network hooks are added.
 */
val jeeBoardThemeStorePatch = resourcePatch(
    name = "Lord Seventh - Theme Store (experimental)",
    description = "Adds 500 original static palette variants in ten downloadable packs to Custom Theme. Uses the existing verified downloader. Import/rendering not device-tested.",
    default = false,
) {
    compatibleWith(Compatibility(name = "Gboard", packageName = "com.google.android.inputmethod.latin", targets = listOf(AppTarget(version = "18.8.3.1022711984-release-arm64-v8a"))))
    dependsOn(gboardCustomThemePatch)

    finalize {
        val target = this["assets/gboard-custom-themes/catalog.json", false]
        check(target.isFile) { "Custom Theme catalog missing" }
        val original = JsonParser.parseString(target.readText()).asJsonObject
        val loader = object {}.javaClass.classLoader
        val incoming = loader.getResourceAsStream("jeeboard-theme-assets/catalog.json")?.bufferedReader()?.use { JsonParser.parseReader(it).asJsonObject }
            ?: error("Lord Seventh theme catalog missing")
        check(original.get("schemaVersion").asInt == 1 && incoming.get("schemaVersion").asInt == 1)
        val packs = incoming.getAsJsonArray("packs")
        check(packs.size() == 10 && packs.sumOf { it.asJsonObject.getAsJsonArray("themes").size() } == 500)
        for (element in packs) {
            val pack = element.asJsonObject
            check(pack.get("url").asString.startsWith("https://github.com/lord-seventh-vii/jeeboard-themes/releases/download/themes-v1/"))
            check(pack.get("sha256").asString.matches(Regex("[a-f0-9]{64}")))
            check(pack.get("bytes").asLong in 1L..(16L * 1024L * 1024L))
            original.getAsJsonArray("packs").add(pack)
        }
        target.writeText(original.toString())
    }
}
