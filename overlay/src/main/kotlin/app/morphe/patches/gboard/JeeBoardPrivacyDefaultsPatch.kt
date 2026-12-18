// SPDX-License-Identifier: GPL-3.0-only
package app.morphe.patches.gboard

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.shared.setApplicationMetaData
import org.w3c.dom.Element

/**
 * Conservative manifest-only privacy defaults for the exact JeeBoard target.
 * Does not intercept typing, clipboard, feature requests or internet access.
 * This is not a complete telemetry firewall.
 */
val jeeBoardPrivacyDefaultsPatch = resourcePatch(
    name = "Lord Seventh - Privacy defaults",
    description = "Opt out of Cronet telemetry and disable known metrics and federated training components. Keeps internet access for requested online features. Does not guarantee all telemetry is blocked.",
    default = true,
) {
    compatibleWith(Compatibility(name = "Gboard", packageName = "com.google.android.inputmethod.latin", targets = listOf(AppTarget(version = "18.8.3.1022711984-release-arm64-v8a"))))

    execute {
        val file = get("AndroidManifest.xml")
        check(file.exists()) { "Lord Seventh privacy: AndroidManifest.xml not found" }
        val ns = "http://schemas.android.com/apk/res/android"
        val disabled = setOf(
            "com.google.android.libraries.inputmethod.featuresplit.metrics.FeatureSplitMultiprocessMetricsService",
            "com.google.android.apps.inputmethod.libs.trainingcache.examplestoreservice.ExampleStoreServiceMultiplexer",
            "com.google.android.apps.inputmethod.libs.trainingcache.replaycache.precomputedfeature.speech.examplestoreservice.SpeechPrecomputedFeatureExampleStoreService",
            "com.google.android.apps.inputmethod.libs.trainingcache.replaycache.sanitycheckeval.nwpp13n.examplestoreservice.NWPSanityCheckEvalExampleStoreService",
            "com.google.android.libraries.inputmethod.trainingcache.localcomputation.LocalComputationResultHandlingService",
            "com.google.android.libraries.inputmethod.trainingcache.trainer.dynamictrainer.FederatedResultHandlingService",
            "com.google.android.gms.learning.internal.training.InAppTrainingService",
            "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver"
        )
        val initializers = setOf(
            "com.google.android.libraries.inputmethod.appdoctor.initializer.AppDoctorInitializer",
            "com.google.android.libraries.inputmethod.appstart.initializer.AppStartTrackerInitializer",
            "com.google.android.libraries.inputmethod.metrics.initializer.MetricsManagerInitializer",
            "com.google.android.libraries.inputmethod.flogger.initializer.FloggerInitializer"
        )
        var changed = 0
        document(file.absolutePath).use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: error("Lord Seventh privacy: missing application")
            application.setApplicationMetaData("android.net.http.EnableTelemetry", "false")
            for (tag in listOf("service", "receiver")) {
                val nodes = application.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val node = nodes.item(i) as? Element ?: continue
                    if (node.getAttributeNS(ns, "name") in disabled) {
                        node.setAttributeNS(ns, "android:enabled", "false")
                        changed++
                    }
                }
            }
            val metas = application.getElementsByTagName("meta-data")
            for (i in metas.length - 1 downTo 0) {
                val node = metas.item(i) as? Element ?: continue
                val name = node.getAttributeNS(ns, "name")
                if (name == "android.net.http.EnableTelemetry") {
                    node.setAttributeNS(ns, "android:value", "false")
                } else if (name in initializers && node.parentNode?.nodeName == "provider") {
                    node.parentNode.removeChild(node)
                    changed++
                }
            }
        }
        println("[Lord Seventh privacy] Cronet opt-out applied; affected metrics/training declarations: $changed. Internet permission retained.")
    }
}
