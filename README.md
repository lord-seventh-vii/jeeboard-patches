# Lord Seventh Patches

Experimental independent Morphe patch source for Gboard. Not affiliated with Google or Morphe.

**No stable release is available.** The GitHub Actions preview workflow compiles a pinned upstream baseline plus Lord Seventh overlays and only publishes a prerelease if compilation and structural checks pass. Device testing and full network/privacy verification remain outstanding.

Target: `com.google.android.inputmethod.latin`, `18.8.3.1022711984-release-arm64-v8a` (ARM64).

## Experimental installation

After a successful preview release and metadata publication, open Morphe Manager > Sources > + > Remote. The experimental branch's direct metadata address is:

`https://raw.githubusercontent.com/lord-seventh-vii/jeeboard-patches/refs/heads/dev/patches-bundle.json`

The regular repository URL is reserved for a stable feed. Do not add both or combine independent Gboard patch sources. Enable expert mode to select optional patches; do not blindly enable every patch. Keep a working fallback keyboard.

- **Lord Seventh - Privacy defaults**: default-on targeted manifest opt-outs and disabled known metrics/training components. Internet remains available; not a complete telemetry firewall. Online AI/translation may send requested content to their providers.
- **Lord Seventh - Offline mode**: optional removal of the app's INTERNET permission. Do not select it if you want the online theme gallery.
- **Lord Seventh - Theme Store (experimental)**: optional resource overlay adding 500 original static palette variants in ten packs to the upstream Custom Theme gallery. Enable Custom Theme within Gboard's patch settings as needed. Packs download on demand and are checksum-pinned; actual import/rendering is untested. Catalog changes require a new patch bundle and repatching; live catalog refresh is not implemented.

Some sensitive or feature-breaking upstream patches are made opt-in at patch-selection time. Their runtime behavior and mutual compatibility have not been comprehensively audited.

The Custom branding patch defaults to **Lord Seventh** for the Android app label. Existing installs must be repatched to change that label. Repository and package identifiers remain unchanged; the gallery is accessed through Custom Theme.

## Source and licenses

See [SOURCE.md](SOURCE.md) and the [pinned upstream source](https://github.com/assc0d3r/GLYPHCHEMY/tree/f14e0fd39e34e9e45b135ff30704ea19893ae034) for build inputs and attribution. The Lord Seventh overlays are GPL-3.0-only. No original or modified APK is distributed.

Theme packs: https://github.com/lord-seventh-vii/jeeboard-themes/releases
