# BentoPods

A companion app that adds AirPods-specific features to Android:

* Battery level for pods & case, with charging status
* Ear detection with automatic play/pause
* Automatically connect phone & AirPods
* Popup when the case is opened or the device connects
* Home-screen widgets
* Theme customization and device controls (noise modes, stem actions)

**Every feature is unlocked.** BentoPods has no ads, no tracking and no
in-app purchases.

## About this fork

BentoPods is a fork of [CAPod](https://github.com/d4rken-org/capod) by
Matthias Urhahn / d4rken-org, based on version 5.8.0-rc1. The connectivity
engine is upstream CAPod's; BentoPods rebrands the app, unlocks the
Pro/sponsor-gated features for everyone, and is being redesigned with a
premium, iOS-inspired interface.

Upstream credit and licensing: see [NOTICE.md](NOTICE.md). The code is
licensed under the GNU General Public License v3.0 (see LICENSE). CAPod
icons, logos and marketing assets are not covered by that license and are
not used here; BentoPods uses its own name and icon.


## Building

See [BUILDING-BENTOPODS.md](BUILDING-BENTOPODS.md). Short version:
`./gradlew :app:assembleFossDebug` (JDK 21), or use the GitHub Actions
workflow in this repository.

## Privacy

See [PRIVACY.md](PRIVACY.md). Short version: no ads, no data collection;
everything stays on your device.

## AirPods keys

Exact battery values need your AirPods' identity key (IRK) and encryption
key, which you extract once from a Mac paired with the same AirPods and
paste into BentoPods on your phone. The keys never leave your device.

The upstream CAPod project maintains a step-by-step extraction guide that
applies unchanged to BentoPods:
[capod.darken.eu/airpod-keys](https://capod.darken.eu/airpod-keys)
(guide by the CAPod project, linked with credit).

## Support

Questions, feature requests and bug reports:
[github.com/bstawy/BentoPods/issues](https://github.com/bstawy/BentoPods/issues)
