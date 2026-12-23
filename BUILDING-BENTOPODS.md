# Building BentoPods (CAPod fork)

Upstream: CAPod 5.8.0-rc1, commit 1c2bb94924bb742c25064cff54807483cf4c772b.
License: GPL-3.0 (LICENSE); attribution in NOTICE.md. Own name/icon; applicationId com.mohamedbastawy.bentopods.

## Option A: GitHub Actions (easiest)
Push this repo to GitHub, open Actions -> "Build BentoPods (FOSS debug)" -> Run workflow,
download the bentopods-foss-debug artifact APK and install it (installs alongside CAPod).

## Option B: Mac / Android Studio
Open the project in Android Studio (JDK 21), let it sync (downloads Gradle 9.3.1,
dependencies, Android platform 37), then Build -> Build APK(s) with the fossDebug variant,
or run: ./gradlew :app:assembleFossDebug

## Release signing
A fork keystore exists in the maintainer workspace under signing/ (not in source zips).
Release build: set STORE_PATH, STORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD env vars, then
./gradlew :app:assembleFossRelease

## First run
Grant Bluetooth/notification permissions, create profile: AirPods 4 with ANC,
select paired device, enter MagicAccIRK + MagicAccEncKey in the app only.
