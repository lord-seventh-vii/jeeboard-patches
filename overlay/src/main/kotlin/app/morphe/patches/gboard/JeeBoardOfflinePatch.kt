// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.patches.gboard

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Optional offline mode. Denies the app its own INTERNET permission.
 * This is not an OS firewall and cannot prevent other apps' network activity.
 */
val jeeBoardOfflinePatch = resourcePatch(
    name = "Lord Seventh - Offline mode",
    description = "Removes INTERNET permission. Disables online theme downloads, cloud AI, GIF search and other network features. Downloaded themes remain local.",
    default = false,
) {
    compatibleWith(Compatibility(name = "Gboard", packageName = "com.google.android.inputmethod.latin", targets = listOf(AppTarget(version = "18.8.3.1022711984-release-arm64-v8a"))))
    dependsOn(jeeBoardPrivacyDefaultsPatch)
    finalize {
        val ns = "http://schemas.android.com/apk/res/android"
        val file = get("AndroidManifest.xml")
        check(file.exists()) { "Lord Seventh offline: manifest missing" }
        document(file.absolutePath).use { doc ->
            for (tag in listOf("uses-permission", "uses-permission-sdk-23", "uses-permission-sdk-m")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in nodes.length - 1 downTo 0) {
                    val node = nodes.item(i) as? Element ?: continue
                    if (node.getAttributeNS(ns, "name") == "android.permission.INTERNET" ||
                        node.getAttribute("android:name") == "android.permission.INTERNET") {
                        node.parentNode.removeChild(node)
                    }
                }
            }
        }
    }
}
