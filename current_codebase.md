Project Path: DualNet

Source Tree:

```txt
DualNet
├── README.md
├── app
│   ├── build.gradle.kts
│   └── src
│       ├── androidTest
│       │   └── java
│       │       └── dev
│       │           └── dualnet
│       │               ├── core
│       │               │   ├── http
│       │               │   │   └── PerNetworkClientFactoryTest.kt
│       │               │   └── network
│       │               │       └── NetworkRegistryTest.kt
│       │               └── engine
│       │                   └── TorrentPeerLimitPreferencesTest.kt
│       ├── main
│       │   ├── AndroidManifest.xml
│       │   ├── java
│       │   │   └── dev
│       │   │       └── dualnet
│       │   │           ├── MainActivity.kt
│       │   │           ├── core
│       │   │           │   ├── format
│       │   │           │   │   └── SpeedFormat.kt
│       │   │           │   ├── http
│       │   │           │   │   ├── CountingSink.kt
│       │   │           │   │   └── PerNetworkClientFactory.kt
│       │   │           │   ├── network
│       │   │           │   │   ├── NetworkRegistry.kt
│       │   │           │   │   ├── NetworkSnapshotEntry.kt
│       │   │           │   │   └── SnapshotMapping.kt
│       │   │           │   └── storage
│       │   │           │       ├── DownloadFolder.kt
│       │   │           │       └── PublishPlan.kt
│       │   │           ├── engine
│       │   │           │   ├── BlockQueue.kt
│       │   │           │   ├── ChunkPlan.kt
│       │   │           │   ├── DownloadBackend.kt
│       │   │           │   ├── DownloadEngine.kt
│       │   │           │   ├── DownloadManifest.kt
│       │   │           │   ├── DownloadProgress.kt
│       │   │           │   ├── HttpResponseValidation.kt
│       │   │           │   ├── PeerAttribution.kt
│       │   │           │   ├── SpeedSampler.kt
│       │   │           │   ├── StreamGovernor.kt
│       │   │           │   ├── TorrentEngine.kt
│       │   │           │   ├── TorrentPeerLimit.kt
│       │   │           │   └── TorrentTrackers.kt
│       │   │           ├── service
│       │   │           │   └── DownloadService.kt
│       │   │           └── ui
│       │   │               ├── CombineDiagramView.kt
│       │   │               └── ThemeMode.kt
│       │   └── res
│       │       ├── drawable
│       │       │   ├── bg_button_danger.xml
│       │       │   ├── bg_button_primary.xml
│       │       │   ├── bg_button_secondary.xml
│       │       │   ├── bg_card.xml
│       │       │   ├── bg_input.xml
│       │       │   ├── bg_pill_amber.xml
│       │       │   ├── bg_pill_neutral.xml
│       │       │   ├── bg_pill_teal.xml
│       │       │   ├── bg_verdict_fail.xml
│       │       │   ├── bg_verdict_neutral.xml
│       │       │   ├── bg_verdict_pass.xml
│       │       │   ├── dot_amber.xml
│       │       │   ├── dot_teal.xml
│       │       │   ├── ic_cellular.xml
│       │       │   ├── ic_download.xml
│       │       │   ├── ic_launcher_foreground.xml
│       │       │   ├── ic_list.xml
│       │       │   ├── ic_sliders.xml
│       │       │   ├── ic_wifi.xml
│       │       │   ├── progress_amber.xml
│       │       │   └── progress_teal.xml
│       │       ├── layout
│       │       │   └── activity_main.xml
│       │       ├── mipmap-anydpi-v26
│       │       │   ├── ic_launcher.xml
│       │       │   └── ic_launcher_round.xml
│       │       ├── values
│       │       │   ├── attrs.xml
│       │       │   ├── colors.xml
│       │       │   └── themes.xml
│       │       └── xml
│       │           └── network_security_config.xml
│       └── test
│           └── java
│               └── dev
│                   └── dualnet
│                       ├── core
│                       │   ├── format
│                       │   │   └── SpeedFormatTest.kt
│                       │   ├── http
│                       │   │   ├── CountingSinkTest.kt
│                       │   │   └── PerNetworkDnsTest.kt
│                       │   ├── network
│                       │   │   ├── NetworkAcquisitionTest.kt
│                       │   │   └── SnapshotMappingTest.kt
│                       │   └── storage
│                       │       └── PublishPlanTest.kt
│                       ├── engine
│                       │   ├── ChunkPlanTest.kt
│                       │   ├── DownloadManifestTest.kt
│                       │   ├── HttpResponseValidationTest.kt
│                       │   ├── PeerAttributionTest.kt
│                       │   ├── SpeedSamplerTest.kt
│                       │   ├── StreamGovernorTest.kt
│                       │   ├── TorrentAddressTest.kt
│                       │   ├── TorrentMagnetTest.kt
│                       │   └── TorrentPeerLimitTest.kt
│                       └── ui
│                           └── ThemeModeTest.kt
├── bugs.md
├── build.gradle.kts
├── chat.md
├── current_codebase.md
├── docs
│   └── superpowers
│       ├── plans
│       │   └── 2026-12-15-theme-picker.md
│       └── specs
│           ├── 2026-12-12-dualnet-real-app-design.md
│           └── 2026-12-15-theme-design.md
├── gradle
│   ├── libs.versions.toml
│   └── wrapper
│       └── gradle-wrapper.properties
├── gradle.properties
├── gradlew
├── gradlew.bat
├── libs
│   └── fetch-jlibtorrent.sh
├── settings.gradle.kts
└── specs
    ├── 001-network-probe
    │   ├── checklists
    │   │   └── requirements.md
    │   ├── contracts
    │   │   └── probe-run-report.md
    │   ├── data-model.md
    │   ├── plan.md
    │   ├── quickstart.md
    │   ├── research.md
    │   ├── spec.md
    │   ├── tasks.md
    │   ├── verification
    │   │   ├── device-reports-backup
    │   │   │   └── reports
    │   │   │       ├── probe-4bf61d7a-de0f-4542-a27d-c3cb40bf49bc.json
    │   │   │       ├── probe-4bf61d7a-de0f-4542-a27d-c3cb40bf49bc.txt
    │   │   │       ├── probe-5dd99893-aca3-4abb-8b09-0a54b03b26c3.json
    │   │   │       ├── probe-5dd99893-aca3-4abb-8b09-0a54b03b26c3.txt
    │   │   │       ├── probe-9316e3a9-68ec-4533-ac1c-06c85b27b4fb.json
    │   │   │       ├── probe-9316e3a9-68ec-4533-ac1c-06c85b27b4fb.txt
    │   │   │       ├── probe-c752f2b9-a9fa-4eda-ac75-f048eadeceea.json
    │   │   │       ├── probe-c752f2b9-a9fa-4eda-ac75-f048eadeceea.txt
    │   │   │       ├── probe-e479f070-69ae-45dc-90d9-b449971f2875.json
    │   │   │       └── probe-e479f070-69ae-45dc-90d9-b449971f2875.txt
    │   │   ├── sc002a.json
    │   │   ├── sc002a.txt
    │   │   ├── sc004.json
    │   │   ├── sc004.txt
    │   │   ├── ui-after-run.png
    │   │   ├── ui-download-complete-scrolled.png
    │   │   ├── ui-download-complete.png
    │   │   ├── ui-download.png
    │   │   ├── ui-networks.png
    │   │   ├── ui-release-final.png
    │   │   └── ui-settings.png
    │   └── verification-summary.md
    ├── 002-network-core
    │   ├── checklists
    │   │   └── requirements.md
    │   ├── contracts
    │   │   └── network-registry.md
    │   ├── data-model.md
    │   ├── plan.md
    │   ├── quickstart.md
    │   ├── research.md
    │   ├── spec.md
    │   ├── tasks.md
    │   └── verification-summary.md
    ├── 003-download-engine
    │   ├── plan.md
    │   ├── spec.md
    │   └── tasks.md
    ├── 005-torrent-downloads
    │   └── spec.md
    └── capability-map.md

```

`README.md`:

```md
# DualNet

Native Kotlin Android downloader that increases download throughput by
using multiple networks (Wi-Fi + cellular) simultaneously. Downloads go
directly to the origin server in parallel HTTP Range chunks — no relay,
VPN, or server component exists or is planned.

The download engine design is inspired by Plexo
(<https://github.com/anmolkapil/plexo>, MIT © Anmol Kapil) —
concepts reimplemented in Kotlin, no code copied.

## Current state: real downloader

- `network-core` (`core.network`): validated-network registry with a
  live snapshot stream, hold/release acquisition, per-network clients.
- `download-engine` (`engine/`): range negotiation, chunk scheduling,
  manifest-based pause/resume, MediaStore publish
  to `Downloads/DualNet`; adaptive worker budget sized from the CPU count
  (a 1-core device runs 2 streams per network instead of 4).
  Scheduling is adaptive end to end: a `StreamGovernor` grows each
  network's stream count while per-stream throughput holds and backs off
  when the path saturates; blocks that fail on one path are requeued for
  another; a path that goes quiet while others progress is stall-refreshed
  (its in-flight calls are cancelled and its blocks requeued, without
  burning retry attempts); and when the queue drains, an idle path hedges
  the last in-flight blocks (duplicate fetch, first finisher wins).
- `torrent-engine` (`engine/TorrentEngine.kt`): `magnet:` and `.torrent` links
  via jlibtorrent/libtorrent 2.x — swarm downloads with pause/resume, DHT/LSD
  peer discovery, HTTP-tracker fallback, `outgoing_interfaces` bound across
  held radios with `CumulativeSplit` per-radio progress attribution, and
  publishing to the selected SAF folder or `Downloads/DualNet/`.
- `download-app` (this app): Plexo-style mobile UI (combine hero,
  per-network rows, Networks/Settings tabs) backed by a `dataSync`
  foreground service (`DownloadService`).

Paste a direct link, a `magnet:` link, or a `.torrent` URL, optionally allow
cellular, tap **Start download**. Links can also be shared into DualNet from a
browser. Completed downloads land in your chosen folder or the public
`Downloads/DualNet` folder and can be shared from the app. Specs/plans live in
`specs/` (001 is retained as historical verification record of the measurement
phase).

## Build & run (wired adb)

Requirements: JDK 17, Android SDK (`ANDROID_HOME` or `local.properties`),
reference device POCO 25057PC09I on Android 16 via USB debugging.
Keep the device **unlocked** during installs (HyperOS cancels USB
installs while locked).

jlibtorrent is resolved from `libs/m2` first because `dl.frostwire.com` is
blocked on some networks. Populate that mirror once (63 MB, all ABIs; it is
git-ignored) before the first build that needs torrents:

```bash
./libs/fetch-jlibtorrent.sh      # mirrors the GitHub release AAR into libs/m2
```

```bash
./gradlew :app:assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease   # signed release (see Signing below)
./gradlew :app:installDebug      # install to attached device
adb shell am start -n dev.dualnet/.MainActivity
./gradlew :app:testDebugUnitTest :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

## Signing

Release signing reads credentials from env vars
(`DUALNET_KEYSTORE_PASSWORD`, `DUALNET_KEY_PASSWORD`,
`DUALNET_KEYSTORE`, `DUALNET_KEY_ALIAS`), falling back to the local
password file under `~/.config/dualnet/` with the keystore at
`~/.android/dualnet-release.keystore`. **Back up both files** — losing
them means no update can ever be signed for this app identity again.

## Layout

- `app/src/main/java/dev/dualnet/core/` — network registry, per-network HTTP, speed formatting
- `app/src/main/java/dev/dualnet/engine/` — chunked download engine + manifest
- `app/src/main/java/dev/dualnet/service/` — foreground download service
- `app/src/main/java/dev/dualnet/ui/` — combine diagram view
- `specs/` — Spec Kit specs, plans, tasks, verification evidence
- `.specify/memory/constitution.md` — project principles

```
`app/build.gradle.kts`:

```kts
plugins {
    alias(libs.plugins.android.application)
}

// Release signing: credentials come from env vars, falling back to the
// local (never committed) password file under ~/.config/dualnet/.
// Override keystore location with DUALNET_KEYSTORE if needed.
val releaseStorePassword: String? = System.getenv("DUALNET_KEYSTORE_PASSWORD")
    ?: run {
        val f = file("${System.getProperty("user.home")}/.config/dualnet/release-password.txt")
        if (f.exists()) f.readText().trim() else null
    }
val releaseKeyPassword: String? = System.getenv("DUALNET_KEY_PASSWORD") ?: releaseStorePassword

android {
    namespace = "dev.dualnet"
    // compileSdk 37: okhttp-android 5.5.1 AAR requires >= 37. targetSdk stays 36 (device runtime).
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.dualnet"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-probe"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // jlibtorrent ships native libtorrent per ABI; ship only what we target
        // (reference device is arm64) to keep the APK small.
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
    }

    signingConfigs {
        create("release") {
            storeFile = file(
                System.getenv("DUALNET_KEYSTORE")
                    ?: "${System.getProperty("user.home")}/.android/dualnet-release.keystore"
            )
            storePassword = releaseStorePassword
            keyAlias = System.getenv("DUALNET_KEY_ALIAS") ?: "dualnet"
            keyPassword = releaseKeyPassword
        }
    }

    buildTypes {
        debug {
            // Sign debug (and the androidTest APK) with the release key when it is
            // available: Android refuses an update whose signature differs, so a
            // debug-signed build could otherwise only be installed after
            // uninstalling the release build and losing app data (BUG-11).
            val releaseStore = signingConfigs.getByName("release")
            if (releaseStorePassword != null && releaseStore.storeFile?.exists() == true) {
                signingConfig = releaseStore
            }
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.okhttp)
    implementation(libs.jlibtorrent)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.runner)
}

```
`app/src/androidTest/java/dev/dualnet/core/http/PerNetworkClientFactoryTest.kt`:

```kt
package dev.dualnet.core.http

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.network.Transport
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeNotNull
import org.junit.Test
import org.junit.runner.RunWith
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentLinkedQueue

/** 002 instrumented factory tests: per-network DNS + distinct bound interfaces. */
@RunWith(AndroidJUnit4::class)
class PerNetworkClientFactoryTest {

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun perNetworkDnsResolvesForWifi() = runBlocking {
        NetworkRegistry(context).use { registry ->
            val held = registry.awaitValidated(Transport.WIFI, 10_000L)
            assumeNotNull("no validated Wi-Fi in this run", held)
            val records = ConcurrentLinkedQueue<ConnectionRecord>()
            val client = PerNetworkClientFactory.clientFor(
                held!!.network, records, registry.interfaceResolver(held.network),
            )
            val addresses = client.dns.lookup("speed.cloudflare.com")
            assertTrue(addresses.isNotEmpty())
            held.close()
        }
    }

    @Test
    fun boundSocketsUseDistinctLocalInterfacesWhenBothTransportsUp() = runBlocking {
        NetworkRegistry(context).use { registry ->
            val wifi = registry.awaitValidated(Transport.WIFI, 10_000L)
            val cellular = registry.awaitValidated(Transport.CELLULAR, 10_000L)
            assumeNotNull("Wi-Fi not validated in this run", wifi)
            assumeNotNull("cellular not validated in this run", cellular)

            fun localInterfaceOf(network: android.net.Network): String? {
                val records = ConcurrentLinkedQueue<ConnectionRecord>()
                val client = PerNetworkClientFactory.clientFor(
                    network, records, registry.interfaceResolver(network),
                )
                val socket = client.socketFactory.createSocket()
                socket.connect(InetSocketAddress("speed.cloudflare.com", 443), 10_000)
                val iface = records.lastOrNull()?.localInterface
                socket.close()
                return iface
            }

            val wifiIface = localInterfaceOf(wifi!!.network)
            val cellIface = localInterfaceOf(cellular!!.network)
            assumeNotNull("Wi-Fi socket reported no local interface", wifiIface)
            assumeNotNull("cellular socket reported no local interface", cellIface)
            assertTrue(
                "expected distinct interfaces, got wifi=$wifiIface cellular=$cellIface",
                wifiIface != cellIface,
            )
            wifi.close(); cellular.close()
        }
    }
}

```
`app/src/androidTest/java/dev/dualnet/core/network/NetworkRegistryTest.kt`:

```kt
package dev.dualnet.core.network

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeNotNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** 002 instrumented registry tests (Assume-guarded per transport; device must be unlocked for installs). */
@RunWith(AndroidJUnit4::class)
class NetworkRegistryTest {

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun snapshotContainsInternetCapableNetworkWithUniqueHandles() {
        NetworkRegistry(context).use { registry ->
            val snapshot = registry.snapshot()
            assertTrue("snapshot must not be empty", snapshot.isNotEmpty())
            assertEquals(snapshot.size, snapshot.map { it.networkHandle }.toSet().size)
            assumeTrue(snapshot.any { it.internetCapable })
        }
    }

    @Test
    fun awaitValidatedCellularReturnsValidatedHeldNetwork() = runBlocking {
        NetworkRegistry(context).use { registry ->
            val held = registry.awaitValidated(Transport.CELLULAR, 10_000L)
            assumeNotNull("cellular not validated in this run", held)
            val entry = registry.entryFor(held!!.network)
            assertTrue(entry!!.internetCapable)
            assertTrue(entry.validated)
            held.close()
            held.close() // idempotent (SC-005)
        }
    }

    @Test
    fun awaitValidatedCancelledReturnsPromptly() = runBlocking {
        NetworkRegistry(context).use { registry ->
            assumeTrue("Wi-Fi already validated; cancel case not applicable", registry.findValidated(Transport.WIFI) == null)
            val job = async { registry.awaitValidated(Transport.WIFI, 15_000L) }
            delay(400L)
            job.cancelAndJoin()
            // async completes via cancellation; no held network leaks out.
            assertTrue(job.isCompleted)
        }
    }

    @Test
    fun streamEmitsInitialSnapshotWithUniqueHandles() = runBlocking {
        NetworkRegistry(context).use { registry ->
            val first = withTimeout(5_000L) { registry.networks.first() }
            assertTrue(first.isNotEmpty())
            assertEquals(first.size, first.map { it.networkHandle }.toSet().size)
            assertNotNull(registry.snapshot())
        }
    }

    @Test
    fun awaitValidatedWifiUnavailableWhenAbsent() = runBlocking {
        NetworkRegistry(context).use { registry ->
            assumeTrue("Wi-Fi validated here; unavailable case not applicable", registry.findValidated(Transport.WIFI) == null)
            val held = registry.awaitValidated(Transport.WIFI, 3_000L)
            assertNull(held)
        }
    }
}

```
`app/src/androidTest/java/dev/dualnet/engine/TorrentPeerLimitPreferencesTest.kt`:

```kt
package dev.dualnet.engine

import android.content.Context
import android.content.SharedPreferences
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TorrentPeerLimitPreferencesTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().context
    private val name = "torrent_peer_limit_test_${System.nanoTime()}"
    private lateinit var prefs: SharedPreferences

    @Before fun setUp() {
        prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
    }

    @After fun tearDown() {
        context.deleteSharedPreferences(name)
    }

    @Test fun savedLimitIsReadBack() {
        assertEquals(500, TorrentPeerLimit.read(prefs))
        assertTrue(prefs.edit().putInt(TorrentPeerLimit.KEY, 5_000).commit())
        assertEquals(5_000, TorrentPeerLimit.read(context.getSharedPreferences(name, Context.MODE_PRIVATE)))
    }

    @Test fun invalidStoredValuesUseDefault() {
        assertTrue(prefs.edit().putInt(TorrentPeerLimit.KEY, 5_001).commit())
        assertEquals(500, TorrentPeerLimit.read(prefs))
        assertTrue(prefs.edit().putString(TorrentPeerLimit.KEY, "invalid").commit())
        assertEquals(500, TorrentPeerLimit.read(prefs))
    }
}

```
`app/src/main/AndroidManifest.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Least-privilege permissions: network + foreground dataSync service for downloads. No location. -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.CHANGE_NETWORK_STATE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application
        android:icon="@mipmap/ic_launcher"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:label="DualNet"
        android:networkSecurityConfig="@xml/network_security_config"
        android:theme="@style/Theme.DualNet">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:launchMode="singleTop"
            android:screenOrientation="portrait">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
            <!-- Share a link from a browser (or any app) to DualNet. -->
            <intent-filter>
                <action android:name="android.intent.action.SEND" />
                <category android:name="android.intent.category.DEFAULT" />
                <data android:mimeType="text/plain" />
            </intent-filter>
        </activity>

        <service
            android:name=".service.DownloadService"
            android:exported="false"
            android:foregroundServiceType="dataSync" />
    </application>
</manifest>

```
`app/src/main/java/dev/dualnet/MainActivity.kt`:

```kt
package dev.dualnet

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.DocumentsContract
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import dev.dualnet.core.format.SpeedFormat
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.network.NetworkSnapshotEntry
import dev.dualnet.core.network.Transport
import dev.dualnet.core.storage.DownloadFolder
import dev.dualnet.engine.DownloadProgress
import dev.dualnet.engine.DownloadRequest
import dev.dualnet.engine.DownloadResult
import dev.dualnet.engine.DownloadState
import dev.dualnet.engine.TorrentEngine
import dev.dualnet.engine.TorrentPeerLimit
import dev.dualnet.service.DownloadService
import dev.dualnet.ui.CombineDiagramView
import dev.dualnet.ui.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

/**
 * Mobile Plexo adaptation: graphite panel, teal Wi-Fi / amber cellular,
 * hero combine band, download card, per-network rows, verdict banner,
 * bottom tabs. Downloads run in DownloadService via the engine.
 */
class MainActivity : Activity() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val uiScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
    private val registry by lazy { NetworkRegistry(applicationContext) }

    private lateinit var startButton: Button
    private lateinit var cancelButton: Button
    private lateinit var shareButton: Button
    private lateinit var verdictText: TextView
    private lateinit var verdictBanner: LinearLayout
    private lateinit var logText: TextView
    private lateinit var statusPill: TextView
    private lateinit var ratioPill: TextView
    private lateinit var totalSpeedText: TextView
    private lateinit var totalUnitText: TextView
    private lateinit var statWifiText: TextView
    private lateinit var statCellText: TextView
    private lateinit var statCombinedText: TextView
    private lateinit var combineView: CombineDiagramView
    private lateinit var urlInput: EditText
    private lateinit var cellularSwitch: Switch
    private lateinit var fileNameText: TextView
    private lateinit var fileTileText: TextView
    private lateinit var downloadSubline: TextView
    private lateinit var segmentBar: LinearLayout
    private lateinit var segWifi: View
    private lateinit var segCell: View
    private lateinit var segRem: View
    private var lastSegTuple: Triple<Long, Long, Long>? = null
    private lateinit var chunkCaption: TextView
    private lateinit var wifiSpeedText: TextView
    private lateinit var wifiMetaText: TextView
    private lateinit var wifiProgress: ProgressBar
    private lateinit var cellSpeedText: TextView
    private lateinit var cellMetaText: TextView
    private lateinit var cellProgress: ProgressBar
    private lateinit var networksList: LinearLayout
    private lateinit var networksSummary: TextView
    private lateinit var saveLocationRow: LinearLayout
    private lateinit var saveLocationValue: TextView
    private lateinit var saveLocationReset: TextView
    private lateinit var themeSpinner: Spinner
    private lateinit var maxPeersButton: Button
    private lateinit var amoledRow: LinearLayout
    private lateinit var amoledDivider: View
    private lateinit var amoledSwitch: Switch
    private var themeMode: ThemeMode = ThemeMode.DARK
    private var amoledPref: Boolean = false
    private var currentScreenIndex = 0

    private lateinit var screens: List<View>
    private lateinit var tabRoots: List<LinearLayout>
    private lateinit var tabIndicators: List<View>
    private lateinit var tabIcons: List<ImageView>
    private lateinit var tabLabels: List<TextView>

    @Volatile private var pausedRequest: DownloadRequest? = null
    @Volatile private var lastRequest: DownloadRequest? = null
    @Volatile private var lastResult: DownloadResult? = null
    @Volatile private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(DownloadFolder.PREFS, MODE_PRIVATE)
        themeMode = ThemeMode.fromStored(prefs.getString(KEY_THEME, null))
        amoledPref = prefs.getBoolean(KEY_AMOLED, themeMode == ThemeMode.AMOLED)
        setTheme(styleFor(themeMode))
        setContentView(R.layout.activity_main)

        startButton = findViewById(R.id.startButton)
        cancelButton = findViewById(R.id.cancelButton)
        shareButton = findViewById(R.id.shareButton)
        verdictText = findViewById(R.id.verdictText)
        verdictBanner = findViewById(R.id.verdictBanner)
        logText = findViewById(R.id.logText)
        statusPill = findViewById(R.id.statusPill)
        ratioPill = findViewById(R.id.ratioPill)
        totalSpeedText = findViewById(R.id.totalSpeedText)
        totalUnitText = findViewById(R.id.totalUnitText)
        statWifiText = findViewById(R.id.statWifiText)
        statCellText = findViewById(R.id.statCellText)
        statCombinedText = findViewById(R.id.statCombinedText)
        combineView = findViewById(R.id.combineView)
        urlInput = findViewById(R.id.urlInput)
        cellularSwitch = findViewById(R.id.cellularSwitch)
        fileNameText = findViewById(R.id.fileNameText)
        fileTileText = findViewById(R.id.fileTileText)
        downloadSubline = findViewById(R.id.downloadSubline)
        segmentBar = findViewById(R.id.segmentBar)
        chunkCaption = findViewById(R.id.chunkCaption)
        wifiSpeedText = findViewById(R.id.wifiSpeedText)
        wifiMetaText = findViewById(R.id.wifiMetaText)
        wifiProgress = findViewById(R.id.wifiProgress)
        cellSpeedText = findViewById(R.id.cellSpeedText)
        cellMetaText = findViewById(R.id.cellMetaText)
        cellProgress = findViewById(R.id.cellProgress)
        networksList = findViewById(R.id.networksList)
        networksSummary = findViewById(R.id.networksSummary)
        saveLocationRow = findViewById(R.id.saveLocationRow)
        saveLocationValue = findViewById(R.id.saveLocationValue)
        saveLocationReset = findViewById(R.id.saveLocationReset)
        themeSpinner = findViewById(R.id.themeSpinner)
        maxPeersButton = findViewById(R.id.maxPeersButton)
        amoledRow = findViewById(R.id.amoledRow)
        amoledDivider = findViewById(R.id.amoledDivider)
        amoledSwitch = findViewById(R.id.amoledSwitch)

        initSegmentBar()

        screens = listOf(
            findViewById(R.id.screenDownload),
            findViewById(R.id.screenNetworks),
            findViewById(R.id.screenSettings),
        )
        tabRoots = listOf(
            findViewById(R.id.tabDownload),
            findViewById(R.id.tabNetworks),
            findViewById(R.id.tabSettings),
        )
        tabIndicators = listOf(
            findViewById(R.id.tabDownloadIndicator),
            findViewById(R.id.tabNetworksIndicator),
            findViewById(R.id.tabSettingsIndicator),
        )
        tabIcons = listOf(
            findViewById(R.id.tabDownloadIcon),
            findViewById(R.id.tabNetworksIcon),
            findViewById(R.id.tabSettingsIcon),
        )
        tabLabels = listOf(
            findViewById(R.id.tabDownloadLabel),
            findViewById(R.id.tabNetworksLabel),
            findViewById(R.id.tabSettingsLabel),
        )
        tabRoots.forEachIndexed { index, root ->
            root.setOnClickListener { showScreen(index) }
        }
        findViewById<Button>(R.id.refreshNetworksButton).setOnClickListener {
            renderNetworks(registry.snapshot())
        }
        setupThemeControls()
        renderMaxPeers()
        maxPeersButton.setOnClickListener { showMaxPeersDialog() }
        saveLocationRow.setOnClickListener { pickDownloadFolder() }
        saveLocationReset.setOnClickListener {
            DownloadFolder.clear(this)
            renderSaveLocation()
            appendLog("save location reset to Download/DualNet")
        }
        renderSaveLocation()
        renderTheme()

        cancelButton.alpha = 0.45f
        cancelButton.isEnabled = false
        shareButton.alpha = 0.45f
        shareButton.isEnabled = false
        startButton.setOnClickListener { startOrResumeDownload() }
        cancelButton.setOnClickListener { onCancelPauseClicked() }
        shareButton.setOnClickListener { shareReport() }

        urlInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val paused = pausedRequest ?: return
                if (running) return
                val current = s?.toString()?.trim().orEmpty()
                if (current == paused.url) {
                    startButton.text = "Resume"
                    cancelButton.isEnabled = true
                    cancelButton.alpha = 1f
                    cancelButton.text = "Discard"
                } else {
                    startButton.text = "Start download"
                    cancelButton.isEnabled = false
                    cancelButton.alpha = 0.45f
                    cancelButton.text = "Pause"
                }
            }
        })

        DownloadService.listener = { prog ->
            mainHandler.post {
                if (!isDestroyed && !isFinishing) renderDownloadProgress(prog)
            }
        }
        restoreSessionState()

        uiScope.launch {
            registry.networks.collect { entries ->
                if (currentScreenIndex == 1 && !isDestroyed && !isFinishing) {
                    renderNetworks(entries)
                }
            }
        }

        showScreen(0)
        renderNetworks(registry.snapshot())
        handleSharedIntent(intent)
    }

    private fun initSegmentBar() {
        segmentBar.removeAllViews()
        segWifi = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(3).toFloat()
                setColor(colorAttr(R.attr.dn_wifi))
            }
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0f)
        }
        segCell = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(3).toFloat()
                setColor(colorAttr(R.attr.dn_cellular))
            }
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0f)
        }
        segRem = View(this).apply {
            background = drawableRes(R.drawable.bg_pill_neutral)
            visibility = View.VISIBLE
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        }
        segmentBar.addView(segWifi)
        segmentBar.addView(segCell)
        segmentBar.addView(segRem)
    }

    private fun restoreSessionState() {
        val info = DownloadService.sessionInfo
        if (info != null) {
            val req = DownloadRequest(
                url = info.url,
                destFile = File(info.destPath),
                allowCellular = info.allowCellular,
            )
            lastRequest = req
            lastResult = DownloadService.lastResult
            if (urlInput.text.isNullOrBlank()) urlInput.setText(info.url)
            cellularSwitch.isChecked = info.allowCellular
            val name = info.fileName ?: File(info.destPath).name
            fileNameText.text = name
            fileTileText.text = tileTextFor(name)
            logText.text = DownloadService.logsSnapshot()
            DownloadService.latestProgress?.let { renderDownloadProgress(it) }
            return
        }

        val persisted = DownloadService.loadPersistedPaused(this) ?: return
        val destFile = File(persisted.destPath)
        val hasPausedData = if (TorrentEngine.isTorrentUrl(persisted.url)) {
            persisted.producedPath?.let { File(it).exists() } == true || destFile.exists()
        } else {
            File(destFile.parentFile, destFile.name + ".manifest").exists() &&
                File(destFile.parentFile, destFile.name + ".download").exists()
        }
        if (!hasPausedData) {
            DownloadService.clearPersistedPaused(this)
            return
        }
        val req = DownloadRequest(
            url = persisted.url,
            destFile = destFile,
            allowCellular = persisted.allowCellular,
        )
        lastRequest = req
        pausedRequest = req
        urlInput.setText(persisted.url)
        cellularSwitch.isChecked = persisted.allowCellular
        val name = persisted.fileName ?: destFile.name
        fileNameText.text = name
        fileTileText.text = tileTextFor(name)
        startButton.isEnabled = true
        startButton.alpha = 1f
        startButton.text = "Resume"
        cancelButton.isEnabled = true
        cancelButton.alpha = 1f
        cancelButton.text = "Discard"
        verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
        verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
        verdictText.text = "Paused — tap Resume to continue (progress saved)"
        statusPill.text = "PAUSED"
        statusPill.setBackgroundResource(R.drawable.bg_pill_amber)
        statusPill.setTextColor(colorAttr(R.attr.dn_cellular_text))
        ratioPill.text = "PAUSED"
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSharedIntent(intent)
    }

    /** Share -> DualNet: take the first http(s)/magnet link out of the shared text and start it. */
    private fun handleSharedIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        intent.action = null
        val shared = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
        val url = shared.split(Regex("\\s+")).firstOrNull { token ->
            token.startsWith("http://", ignoreCase = true) ||
                token.startsWith("https://", ignoreCase = true) ||
                token.startsWith("magnet:", ignoreCase = true)
        }?.trimEnd(',', '.', ')', '"', '\'') ?: run {
            appendLog("shared text had no http(s) or magnet link")
            return
        }
        urlInput.setText(url)
        appendLog("link received: $url")
        if (!running && !DownloadService.activeTransfer) startOrResumeDownload()
    }

    override fun onDestroy() {
        DownloadService.listener = null
        mainHandler.removeCallbacksAndMessages(null)
        uiScope.cancel()
        registry.close()
        super.onDestroy()
    }

    // ---------- tabs ----------

    private fun showScreen(index: Int) {
        currentScreenIndex = index
        screens.forEachIndexed { i, screen -> screen.visibility = if (i == index) View.VISIBLE else View.GONE }
        val accent = colorAttr(R.attr.dn_accent)
        val tertiary = colorAttr(R.attr.dn_text_tertiary)
        tabIndicators.forEachIndexed { i, indicator ->
            indicator.visibility = if (i == index) View.VISIBLE else View.INVISIBLE
        }
        tabIcons.forEachIndexed { i, icon -> icon.setColorFilter(if (i == index) accent else tertiary) }
        tabLabels.forEachIndexed { i, label -> label.setTextColor(if (i == index) accent else tertiary) }
        if (index == 1) renderNetworks(registry.snapshot())
    }

    // ---------- save location (SAF) ----------

    private fun pickDownloadFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PREFIX_URI_PERMISSION,
            )
        }
        runCatching { startActivityForResult(intent, REQUEST_TREE) }
            .onFailure { appendLog("no file picker available on this device") }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_TREE) return
        val uri = data?.data
        if (resultCode != RESULT_OK || uri == null) return
        if (DownloadFolder.set(this, uri)) {
            renderSaveLocation()
            appendLog("save location: ${DownloadFolder.current(this)?.label ?: "chosen folder"}")
        } else {
            toast("That folder can't be written to — keeping the current location")
        }
    }

    // ---------- theme ----------

    private fun styleFor(mode: ThemeMode): Int = when (mode) {
        ThemeMode.DARK -> R.style.Theme_DualNet
        ThemeMode.AMOLED -> R.style.Theme_DualNet_Amoled
        ThemeMode.LIGHT -> R.style.Theme_DualNet_Light
    }

    private fun renderTheme() {
        val vis = if (themeMode == ThemeMode.LIGHT) View.GONE else View.VISIBLE
        amoledRow.visibility = vis
        amoledDivider.visibility = vis
    }

    private fun saveThemePrefs() {
        getSharedPreferences(DownloadFolder.PREFS, MODE_PRIVATE).edit()
            .putString(KEY_THEME, themeMode.stored)
            .putBoolean(KEY_AMOLED, amoledPref)
            .apply()
    }

    private fun setupThemeControls() {
        themeSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listOf(ThemeMode.DARK.label, ThemeMode.LIGHT.label),
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        themeSpinner.setSelection(if (themeMode == ThemeMode.LIGHT) 1 else 0)
        themeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                val desired = if (pos == 1) ThemeMode.LIGHT
                else if (amoledPref) ThemeMode.AMOLED else ThemeMode.DARK
                if (desired == themeMode) return
                themeMode = desired
                saveThemePrefs()
                recreate()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        amoledSwitch.isChecked = themeMode == ThemeMode.AMOLED
        amoledSwitch.setOnCheckedChangeListener { _, on ->
            if (on == (themeMode == ThemeMode.AMOLED)) return@setOnCheckedChangeListener
            amoledPref = on
            themeMode = if (on) ThemeMode.AMOLED else ThemeMode.DARK
            saveThemePrefs()
            recreate()
        }
    }

    private fun renderMaxPeers() {
        val prefs = getSharedPreferences(DownloadFolder.PREFS, MODE_PRIVATE)
        val limit = TorrentPeerLimit.read(prefs)
        maxPeersButton.text = "$limit peers"
        maxPeersButton.contentDescription = "Change maximum torrent peers, $limit currently"
    }

    private fun showMaxPeersDialog() {
        val prefs = getSharedPreferences(DownloadFolder.PREFS, MODE_PRIVATE)
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Number of peers"
            contentDescription = "Maximum torrent peers"
            setText(TorrentPeerLimit.read(prefs).toString())
            setSelectAllOnFocus(true)
        }
        val padding = (24 * resources.displayMetrics.density).toInt()
        val content = LinearLayout(this).apply {
            setPadding(padding, 0, padding, 0)
            addView(input)
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle("Max torrent peers")
            .setMessage("Enter 2–5000. Changes apply to the next torrent.")
            .setView(content)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val limit = TorrentPeerLimit.parse(input.text.toString())
                if (limit == null) {
                    input.error = "Enter a whole number from 2 to 5000"
                } else {
                    prefs.edit().putInt(TorrentPeerLimit.KEY, limit).apply()
                    renderMaxPeers()
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    private fun renderSaveLocation() {
        val current = DownloadFolder.current(this)
        if (current == null) {
            saveLocationValue.text = "Download/DualNet · tap to change"
            saveLocationReset.visibility = View.GONE
        } else {
            val usable = DownloadFolder.isReachable(this, current.treeUri)
            saveLocationValue.text = if (usable) {
                "${current.label} · tap to change"
            } else {
                "${current.label} (no access — using Download/DualNet)"
            }
            saveLocationReset.visibility = View.VISIBLE
        }
    }

    private fun activeTreeUri(): Uri? {
        val current = DownloadFolder.current(this) ?: return null
        if (DownloadFolder.isReachable(this, current.treeUri)) return current.treeUri
        toast("Saved folder is unavailable right now — saving to Download/DualNet. Tap SAVE LOCATION to re-pick.")
        return null
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }

    // ---------- download control ----------

    private fun startOrResumeDownload() {
        if (running || DownloadService.activeTransfer) return
        val url = urlInput.text.toString().trim()
        if (url.isEmpty()) {
            appendLog("enter a URL first")
            return
        }
        val dest = File(downloadDir(), fileNameFromUrl(url))
        val treeUri = activeTreeUri()
        val base = pausedRequest?.takeIf { it.url == url }
        val request = if (base != null) {
            base.copy(
                url = url,
                destFile = dest,
                allowCellular = cellularSwitch.isChecked,
                destTreeUri = treeUri,
            )
        } else {
            DownloadRequest(
                url = url,
                destFile = dest,
                allowCellular = cellularSwitch.isChecked,
                destTreeUri = treeUri,
            )
        }
        pausedRequest = null
        startDownload(request)
    }

    private fun startDownload(request: DownloadRequest) {
        running = true
        lastRequest = request
        startButton.isEnabled = false
        startButton.alpha = 0.45f
        cancelButton.isEnabled = true
        cancelButton.alpha = 1f
        cancelButton.text = "Pause"
        shareButton.isEnabled = false
        shareButton.alpha = 0.45f
        resetDownloadDisplay(request, keepLog = false)
        appendLog("download starting: ${request.url} cellular=${request.allowCellular}")
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        }
        DownloadService.start(
            applicationContext,
            request.url,
            request.destFile.absolutePath,
            request.allowCellular,
            destTreeUri = request.destTreeUri?.toString(),
        )
    }

    private fun onCancelPauseClicked() {
        if (running || DownloadService.activeTransfer) {
            appendLog("pausing")
            DownloadService.pause(applicationContext)
            return
        }
        val req = pausedRequest ?: return
        val persisted = DownloadService.loadPersistedPaused(this)
        val producedPath = DownloadService.sessionInfo?.producedPath ?: persisted?.producedPath
        val infoHash = DownloadService.sessionInfo?.infoHash ?: persisted?.infoHash
        DownloadService.discard(
            applicationContext,
            url = req.url,
            destPath = req.destFile.absolutePath,
            producedPath = producedPath,
            infoHash = infoHash,
        )
        DownloadService.resetSession(applicationContext)
        pausedRequest = null
        lastRequest = null
        lastResult = null
        resetIdleDisplay("Discarded — staging and manifest removed.")
        appendLog("discarded partial download")
    }

    private fun resetIdleDisplay(verdict: String) {
        fileNameText.text = "Your file"
        fileTileText.text = "FILE"
        totalSpeedText.text = SpeedFormat.parts(0).first
        totalUnitText.text = SpeedFormat.parts(0).second
        statWifiText.text = SpeedFormat.format(0)
        statCellText.text = SpeedFormat.format(0)
        statCombinedText.text = SpeedFormat.format(0)
        wifiSpeedText.text = SpeedFormat.format(0)
        cellSpeedText.text = SpeedFormat.format(0)
        wifiMetaText.text = "No measurement yet"
        cellMetaText.text = "No measurement yet"
        wifiProgress.progress = 0
        cellProgress.progress = 0
        startButton.isEnabled = true
        startButton.alpha = 1f
        startButton.text = "Start download"
        cancelButton.isEnabled = false
        cancelButton.alpha = 0.45f
        cancelButton.text = "Pause"
        shareButton.isEnabled = false
        shareButton.alpha = 0.45f
        ratioPill.text = "NOT MEASURED"
        statusPill.text = "READY"
        statusPill.setBackgroundResource(R.drawable.bg_pill_teal)
        statusPill.setTextColor(colorAttr(R.attr.dn_wifi_text))
        combineView.wifiLabel = "Wi-Fi " + SpeedFormat.format(0)
        combineView.cellularLabel = "Cellular " + SpeedFormat.format(0)
        verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
        verdictText.text = verdict
        verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
        downloadSubline.text = "Paste a link to begin"
        chunkCaption.text = "Direct · no relay"
        renderDownloadSegments(0L, 0L, 0L)
    }

    private fun resetDownloadDisplay(request: DownloadRequest, keepLog: Boolean) {
        fileNameText.text = request.destFile.name
        fileTileText.text = tileTextFor(request.destFile.name)
        totalSpeedText.text = SpeedFormat.parts(0).first
        totalUnitText.text = SpeedFormat.parts(0).second
        statWifiText.text = SpeedFormat.format(0)
        statCellText.text = SpeedFormat.format(0)
        statCombinedText.text = SpeedFormat.format(0)
        wifiSpeedText.text = SpeedFormat.format(0)
        cellSpeedText.text = SpeedFormat.format(0)
        wifiMetaText.text = "Waiting…"
        cellMetaText.text = "Waiting…"
        wifiProgress.progress = 0
        cellProgress.progress = 0
        ratioPill.text = "MEASURING"
        statusPill.text = "PROBING"
        statusPill.setBackgroundResource(R.drawable.bg_pill_amber)
        statusPill.setTextColor(colorAttr(R.attr.dn_cellular_text))
        combineView.wifiLabel = "Wi-Fi " + SpeedFormat.format(0)
        combineView.cellularLabel = "Cellular " + SpeedFormat.format(0)
        verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
        verdictText.text = "Probing networks and negotiating ranges…"
        verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
        downloadSubline.text = "${request.destFile.name} · probing"
        renderDownloadSegments(0L, 0L, 0L)
        if (!keepLog) {
            DownloadService.clearLogs()
            logText.text = ""
        }
    }

    private fun renderDownloadProgress(p: DownloadProgress) {
        p.fileName?.let { name ->
            if (fileNameText.text.toString() != name) {
                fileNameText.text = name
                fileTileText.text = tileTextFor(name)
            }
        }
        val wifiSpeed = p.speedBpsByTransport[Transport.WIFI] ?: 0L
        val cellSpeed = p.speedBpsByTransport[Transport.CELLULAR] ?: 0L
        val wifiBytes = p.bytesByTransport[Transport.WIFI] ?: 0L
        val cellBytes = p.bytesByTransport[Transport.CELLULAR] ?: 0L

        when (p.state) {
            DownloadState.PROBING, DownloadState.DOWNLOADING -> {
                running = true
                startButton.isEnabled = false
                startButton.alpha = 0.45f
                cancelButton.isEnabled = true
                cancelButton.alpha = 1f
                cancelButton.text = "Pause"
                shareButton.isEnabled = false
                shareButton.alpha = 0.45f
            }
            DownloadState.COMPLETE -> {
                running = false
                pausedRequest = null
                startButton.isEnabled = true
                startButton.alpha = 1f
                startButton.text = "Start download"
                cancelButton.isEnabled = false
                cancelButton.alpha = 0.45f
                cancelButton.text = "Pause"
                shareButton.isEnabled = true
                shareButton.alpha = 1f
                DownloadService.lastResult?.let { lastResult = it }
            }
            DownloadState.PAUSED -> {
                running = false
                pausedRequest = lastRequest
                startButton.isEnabled = true
                startButton.alpha = 1f
                startButton.text = "Resume"
                cancelButton.isEnabled = true
                cancelButton.alpha = 1f
                cancelButton.text = "Discard"
                shareButton.isEnabled = false
                shareButton.alpha = 0.45f
            }
            DownloadState.FAILED, DownloadState.CANCELLED -> {
                running = false
                startButton.isEnabled = true
                startButton.alpha = 1f
                startButton.text = "Start download"
                cancelButton.isEnabled = false
                cancelButton.alpha = 0.45f
                cancelButton.text = "Pause"
                shareButton.isEnabled = false
                shareButton.alpha = 0.45f
            }
        }

        val heroBps = if (p.state == DownloadState.COMPLETE && p.transferElapsedMs > 0 && p.sessionBytes > 0) {
            p.sessionBytes * 1_000L / p.transferElapsedMs
        } else {
            p.combinedSpeedBps
        }
        val useSessionAvgPerRadio = p.state == DownloadState.COMPLETE &&
            p.transferElapsedMs > 0 &&
            (wifiBytes + cellBytes) == p.sessionBytes &&
            p.sessionBytes > 0
        val displayWifiSpeed = if (useSessionAvgPerRadio) wifiBytes * 1_000L / p.transferElapsedMs else wifiSpeed
        val displayCellSpeed = if (useSessionAvgPerRadio) cellBytes * 1_000L / p.transferElapsedMs else cellSpeed
        val parts = SpeedFormat.parts(heroBps.coerceAtLeast(0L))
        totalSpeedText.text = parts.first
        totalUnitText.text = parts.second
        statWifiText.text = SpeedFormat.format(displayWifiSpeed.coerceAtLeast(0L))
        statCellText.text = SpeedFormat.format(displayCellSpeed.coerceAtLeast(0L))
        statCombinedText.text = SpeedFormat.format(heroBps.coerceAtLeast(0L))

        val isTorrent = p.totalBlocks == 0 &&
            ((lastRequest?.url?.let { TorrentEngine.isTorrentUrl(it) } == true) || p.downloadedBytes > 0 && p.state != DownloadState.PROBING && wifiBytes == 0L && cellBytes == 0L && p.totalBlocks == 0)
        val isMagnet = (lastRequest?.url?.let { TorrentEngine.isTorrentUrl(it) } == true) ||
            (DownloadService.sessionInfo?.url?.let { TorrentEngine.isTorrentUrl(it) } == true)

        ratioPill.text = when {
            isMagnet -> "BITTORRENT SWARM"
            wifiBytes > 0 && cellBytes > 0 -> "2 NETWORKS LIVE"
            wifiBytes > 0 || cellBytes > 0 -> "DIRECT · NO RELAY"
            else -> "PROBING"
        }

        combineView.wifiLabel = "Wi-Fi " + SpeedFormat.format(displayWifiSpeed.coerceAtLeast(0L))
        combineView.cellularLabel = "Cellular " + SpeedFormat.format(displayCellSpeed.coerceAtLeast(0L))
        combineView.contentDescription =
            "Wi-Fi ${SpeedFormat.format(displayWifiSpeed)}, cellular ${SpeedFormat.format(displayCellSpeed)}, " +
                "combined ${SpeedFormat.format(heroBps)}"

        val snapshot = registry.networks.value
        renderTransportRow(Transport.WIFI, displayWifiSpeed, wifiBytes, p, snapshot, wifiSpeedText, wifiMetaText, wifiProgress)
        renderTransportRow(Transport.CELLULAR, displayCellSpeed, cellBytes, p, snapshot, cellSpeedText, cellMetaText, cellProgress)
        if (p.state == DownloadState.COMPLETE && wifiBytes == 0L && cellBytes == 0L && p.totalBytes > 0L) {
            renderDownloadSegments(p.totalBytes, 0L, p.totalBytes)
        } else {
            renderDownloadSegments(wifiBytes, cellBytes, p.totalBytes)
        }

        val totalLabel = if (p.totalBytes > 0) " of ${fmtMB(p.totalBytes)}" else ""
        val avgPart = if (p.transferElapsedMs > 0 && p.sessionBytes > 0) {
            " · avg ${SpeedFormat.format(p.sessionBytes * 1_000L / p.transferElapsedMs)}"
        } else {
            ""
        }
        downloadSubline.text =
            "${fileNameText.text} · ${p.state.name.lowercase(Locale.US)} · ${fmtMB(p.downloadedBytes)}$totalLabel transferred$avgPart"
        chunkCaption.text = when {
            p.totalBlocks > 0 -> "${p.completedBlocks}/${p.totalBlocks} chunks"
            isMagnet || isTorrent -> "torrent peers"
            p.state == DownloadState.PROBING -> "probing…"
            else -> "single stream"
        }

        when {
            isMagnet -> {
                statusPill.text = "TORRENT LIVE"
                statusPill.setBackgroundResource(R.drawable.bg_pill_teal)
                statusPill.setTextColor(colorAttr(R.attr.dn_wifi_text))
            }
            wifiBytes > 0 && cellBytes > 0 -> {
                statusPill.text = "2 NETWORKS COMBINED"
                statusPill.setBackgroundResource(R.drawable.bg_pill_teal)
                statusPill.setTextColor(colorAttr(R.attr.dn_wifi_text))
            }
            wifiBytes > 0 || cellBytes > 0 -> {
                statusPill.text = "1 NETWORK LIVE"
                statusPill.setBackgroundResource(R.drawable.bg_pill_amber)
                statusPill.setTextColor(colorAttr(R.attr.dn_cellular_text))
            }
        }

        when (p.state) {
            DownloadState.COMPLETE -> {
                verdictBanner.setBackgroundResource(R.drawable.bg_verdict_pass)
                verdictText.setTextColor(colorAttr(R.attr.dn_wifi_text))
                val location = DownloadFolder.current(this)?.label ?: "Downloads/DualNet"
                verdictText.text = "Complete — saved to $location/${fileNameText.text}"
                statusPill.text = "COMPLETE"
                statusPill.setBackgroundResource(R.drawable.bg_pill_teal)
                statusPill.setTextColor(colorAttr(R.attr.dn_wifi_text))
                if (wifiBytes == 0L && cellBytes == 0L && !isMagnet) {
                    ratioPill.text = "COMPLETE"
                }
            }
            DownloadState.FAILED -> {
                verdictBanner.setBackgroundResource(R.drawable.bg_verdict_fail)
                verdictText.setTextColor(colorAttr(R.attr.dn_danger_text))
                verdictText.text = "Failed — ${p.error ?: "unknown error"}"
                statusPill.text = "FAILED"
                statusPill.setBackgroundResource(R.drawable.bg_pill_neutral)
                statusPill.setTextColor(colorAttr(R.attr.dn_danger_text))
                ratioPill.text = "FAILED"
            }
            DownloadState.PAUSED -> {
                verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
                verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
                verdictText.text = "Paused — tap Resume to continue (progress saved)"
                statusPill.text = "PAUSED"
                statusPill.setBackgroundResource(R.drawable.bg_pill_amber)
                statusPill.setTextColor(colorAttr(R.attr.dn_cellular_text))
                ratioPill.text = "PAUSED"
            }
            DownloadState.CANCELLED -> {
                verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
                verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
                verdictText.text = "Cancelled"
                statusPill.text = "CANCELLED"
                statusPill.setBackgroundResource(R.drawable.bg_pill_neutral)
                statusPill.setTextColor(colorAttr(R.attr.dn_text_secondary))
                ratioPill.text = "CANCELLED"
            }
            else -> {
                verdictBanner.setBackgroundResource(R.drawable.bg_verdict_neutral)
                verdictText.setTextColor(colorAttr(R.attr.dn_text_primary))
                verdictText.text = if (isMagnet) "Downloading from swarm…" else "Downloading…"
            }
        }
    }

    private fun renderTransportRow(
        transport: Transport,
        speedBps: Long,
        bytes: Long,
        p: DownloadProgress,
        snapshot: List<NetworkSnapshotEntry>,
        speedText: TextView,
        metaText: TextView,
        progress: ProgressBar,
    ) {
        speedText.text = SpeedFormat.format(speedBps.coerceAtLeast(0L))
        val entry = snapshot
            .filter { it.transport == transport }
            .firstOrNull { it.internetCapable } ?: snapshot.firstOrNull { it.transport == transport }
        val iface = entry?.interfaceName ?: "unknown interface"
        val share = if (p.downloadedBytes > 0) {
            " · ${(bytes * 100 / p.downloadedBytes)}%"
        } else {
            ""
        }
        metaText.text = "$iface · ${fmtMB(bytes)}$share"
        progress.progress = if (p.totalBytes > 0) {
            (bytes * 100 / p.totalBytes).toInt().coerceIn(0, 100)
        } else {
            0
        }
    }

    private fun renderDownloadSegments(wifiBytes: Long, cellBytes: Long, totalBytes: Long = 0L) {
        val tuple = Triple(wifiBytes, cellBytes, totalBytes)
        if (tuple == lastSegTuple) return
        lastSegTuple = tuple

        val sum = wifiBytes + cellBytes
        if (sum <= 0L) {
            segWifi.visibility = View.GONE
            segCell.visibility = View.GONE
            segRem.visibility = View.VISIBLE
            (segRem.layoutParams as LinearLayout.LayoutParams).weight = 1f
            segRem.requestLayout()
            return
        }

        segWifi.visibility = if (wifiBytes > 0L) View.VISIBLE else View.GONE
        (segWifi.layoutParams as LinearLayout.LayoutParams).apply {
            weight = wifiBytes.toFloat()
            marginEnd = if (cellBytes > 0L) dp(3) else 0
        }

        segCell.visibility = if (cellBytes > 0L) View.VISIBLE else View.GONE
        (segCell.layoutParams as LinearLayout.LayoutParams).weight = cellBytes.toFloat()

        val rem = (totalBytes - sum).coerceAtLeast(0L)
        segRem.visibility = if (rem > 0L) View.VISIBLE else View.GONE
        (segRem.layoutParams as LinearLayout.LayoutParams).weight = rem.toFloat()

        segmentBar.requestLayout()
    }

    private fun downloadDir(): File =
        File(getExternalFilesDir(null), "Downloads").apply { mkdirs() }

    private fun fileNameFromUrl(url: String): String {
        if (url.startsWith("magnet:", ignoreCase = true)) {
            val displayName = Regex("[?&]dn=([^&]+)").find(url)?.groupValues?.get(1)
                ?.let { runCatching { java.net.URLDecoder.decode(it, "UTF-8") }.getOrNull() }
            val hash = TorrentEngine.magnetInfoHash(url)
            val raw = displayName?.takeIf { it.isNotBlank() }
                ?: ("torrent-" + (hash?.take(8) ?: "unknown"))
            return raw.replace(Regex("[^A-Za-z0-9._ -]"), "_").trim().ifBlank { "torrent" }.take(80)
        }
        val path = url.substringBefore('?').substringBefore('#')
        val raw = path.trimEnd('/').substringAfterLast('/')
        val clean = raw.replace(Regex("[^A-Za-z0-9._-]"), "_")
        return clean.ifBlank { "download.bin" }.take(80)
    }

    private fun tileTextFor(name: String): String {
        val ext = name.substringAfterLast('.', "").uppercase(Locale.US).take(4)
        return ext.ifBlank { "FILE" }
    }

    // ---------- networks screen ----------

    private fun renderNetworks(entries: List<NetworkSnapshotEntry>) {
        val online = entries.count { it.internetCapable && it.validated && !it.isVpn }
        networksSummary.text = "${entries.size} networks seen · $online internet-capable and validated"
        networksList.removeAllViews()
        if (entries.isEmpty()) {
            networksList.addView(TextView(this).apply {
                text = "No networks visible to the system right now."
                setTextColor(colorAttr(R.attr.dn_text_secondary))
                textSize = 14f
                setPadding(0, dp(12), 0, dp(12))
            })
            return
        }
        entries.forEach { entry -> networksList.addView(networkCard(entry)) }
    }

    private fun networkCard(entry: NetworkSnapshotEntry): View {
        fun chip(text: String, bgRes: Int, attrRes: Int): TextView = TextView(this).apply {
            this.text = text
            background = drawableRes(bgRes)
            setTextColor(colorAttr(attrRes))
            textSize = 11f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(dp(8), dp(4), dp(8), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply { marginEnd = dp(6); topMargin = dp(6) }
        }

        val isWifi = entry.transport == Transport.WIFI
        val isCell = entry.transport == Transport.CELLULAR
        val name = when {
            entry.isVpn -> "VPN"
            isWifi -> "Wi-Fi"
            isCell && !entry.internetCapable -> "Cellular (no internet)"
            isCell -> "Cellular"
            else -> "Other"
        }
        val title = TextView(this).apply {
            text = name
            setTextColor(colorAttr(R.attr.dn_text_primary))
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        val iface = TextView(this).apply {
            text = entry.interfaceName ?: "unknown interface"
            setTextColor(colorAttr(R.attr.dn_text_tertiary))
            textSize = 12f
        }
        val left = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            addView(title)
            addView(iface)
        }
        val statusText = TextView(this).apply {
            text = when {
                entry.internetCapable && entry.validated -> "ONLINE"
                entry.internetCapable -> "UNVALIDATED"
                else -> "NO INTERNET"
            }
            gravity = Gravity.CENTER
            textSize = 12f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(
                colorAttr(
                    when {
                        entry.internetCapable && entry.validated -> if (isWifi) R.attr.dn_wifi_text else R.attr.dn_cellular_text
                        entry.internetCapable -> R.attr.dn_text_secondary
                        else -> R.attr.dn_danger_text
                    },
                ),
            )
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(View(this@MainActivity).apply {
                background = drawableRes(
                    when {
                        isWifi -> R.drawable.dot_teal
                        isCell -> R.drawable.dot_amber
                        else -> R.drawable.bg_pill_neutral
                    },
                )
                layoutParams = LinearLayout.LayoutParams(dp(10), dp(10))
            })
            val spacer = View(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(dp(10), 1)
            }
            addView(spacer)
            addView(left)
            addView(statusText)
        }
        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        chips.addView(
            chip(
                if (entry.internetCapable) "Internet" else "No internet",
                if (entry.internetCapable) R.drawable.bg_pill_teal else R.drawable.bg_pill_neutral,
                if (entry.internetCapable) R.attr.dn_wifi_text else R.attr.dn_text_secondary,
            ),
        )
        chips.addView(
            chip(
                if (entry.validated) "Validated" else "Not validated",
                R.drawable.bg_pill_neutral,
                R.attr.dn_text_secondary,
            ),
        )
        chips.addView(
            chip(
                if (entry.metered) "Metered" else "Unmetered",
                R.drawable.bg_pill_neutral,
                R.attr.dn_text_secondary,
            ),
        )
        if (entry.privateDnsServerName != null) {
            chips.addView(chip("Private DNS", R.drawable.bg_pill_amber, R.attr.dn_cellular_text))
        }
        if (entry.isVpn) {
            chips.addView(chip("VPN", R.drawable.bg_pill_neutral, R.attr.dn_text_secondary))
        }

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = drawableRes(R.drawable.bg_card)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            ).apply { bottomMargin = dp(8) }
            addView(header)
            addView(chips)
        }
    }

    // ---------- share & log ----------

    private fun shareReport() {
        val result = DownloadService.lastResult ?: lastResult ?: return
        if (result.state != DownloadState.COMPLETE) return
        val req = lastRequest
        val publishedUri = result.publishedUri
        val mime = publishedUri?.let { runCatching { contentResolver.getType(it) }.getOrNull() }
        val isDir = mime == DocumentsContract.Document.MIME_TYPE_DIR
        val intent = if (publishedUri != null && !isDir) {
            Intent(Intent.ACTION_SEND).apply {
                type = mime ?: "application/octet-stream"
                putExtra(Intent.EXTRA_STREAM, publishedUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                putExtra(Intent.EXTRA_SUBJECT, "DualNet download ${result.file.name}")
            }
        } else {
            val text = buildString {
                append("Downloaded ${result.file.name} (${fmtMB(result.totalBytes)})\n")
                if (req != null) append("From ${req.url}\n")
                val where = DownloadFolder.current(this@MainActivity)?.label
                append(if (where != null) "Saved to $where on this device." else "Saved to the DualNet Downloads folder on this device.")
            }
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "DualNet download ${result.file.name}")
                putExtra(Intent.EXTRA_TEXT, text)
            }
        }
        startActivity(Intent.createChooser(intent, "Share download"))
    }

    private fun appendLog(message: String) {
        DownloadService.appendLog(message)
        logText.text = DownloadService.logsSnapshot()
    }

    // ---------- formatting ----------

    private fun fmtMB(bytes: Long): String = String.format(Locale.US, "%.1f MB", bytes / 1_000_000.0)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun colorAttr(attr: Int): Int {
        val a = theme.obtainStyledAttributes(intArrayOf(attr))
        try { return a.getColor(0, 0) } finally { a.recycle() }
    }

    @Suppress("DEPRECATION")
    private fun drawableRes(id: Int) = resources.getDrawable(id, theme)

    private companion object {
        const val REQUEST_TREE = 0xD1
        const val KEY_THEME = "theme"
        const val KEY_AMOLED = "amoled"
    }
}

```
`app/src/main/java/dev/dualnet/core/format/SpeedFormat.kt`:

```kt
package dev.dualnet.core.format

import java.util.Locale

/**
 * Human speed formatting (Plexo-style): largest unit with a readable
 * value — KB/s, MB/s, then GB/s. Pure/junit-testable; JSON export
 * keeps raw integer bits/sec, this is presentation only.
 */
object SpeedFormat {

    /** Returns (value, unit) e.g. ("166.9", "MB/s"). Units: KB/s, MB/s, GB/s only. */
    fun parts(bps: Long): Pair<String, String> {
        if (bps < 0) return "0" to "KB/s"
        return when {
            bps < 1_000_000L -> adaptive(bps / 1_000.0) to "KB/s"
            bps < 1_000_000_000L -> adaptive(bps / 1_000_000.0) to "MB/s"
            else -> String.format(Locale.US, "%.2f", bps / 1_000_000_000.0) to "GB/s"
        }
    }

    fun format(bps: Long): String {
        val (value, unit) = parts(bps)
        return "$value $unit"
    }

    private fun adaptive(value: Double): String {
        val formatted = String.format(Locale.US, "%.1f", value)
        return if (formatted.endsWith(".0")) formatted.dropLast(2) else formatted
    }
}

```
`app/src/main/java/dev/dualnet/core/http/CountingSink.kt`:

```kt
package dev.dualnet.core.http

import okio.Buffer
import okio.Sink
import okio.Timeout
import java.io.IOException

/** Discard sink: consumes and throws away all bytes (download byte counting). */
object DiscardSink : Sink {
    override fun write(source: Buffer, byteCount: Long) {
        source.skip(byteCount)
    }

    override fun flush() = Unit

    override fun timeout(): Timeout = Timeout.NONE

    override fun close() = Unit
}

/** Counting sink with a hard byte cap (research R6). Throws once the cap would be exceeded. */
class CountingSink(
    private val delegate: Sink,
    val maxBytes: Long,
) : Sink {

    var bytesWritten: Long = 0L
        private set

    override fun write(source: Buffer, byteCount: Long) {
        if (bytesWritten + byteCount > maxBytes) {
            throw IOException("byte cap exceeded: cap=$maxBytes")
        }
        delegate.write(source, byteCount)
        bytesWritten += byteCount
    }

    override fun flush() = delegate.flush()

    override fun timeout(): Timeout = delegate.timeout()

    override fun close() = delegate.close()
}

```
`app/src/main/java/dev/dualnet/core/http/PerNetworkClientFactory.kt`:

```kt
package dev.dualnet.core.http

import android.net.Network
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Protocol
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.Socket
import java.net.SocketAddress
import java.net.UnknownHostException
import javax.net.SocketFactory
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/** Stable per-network handle: real network handle on API 31+, object identity below (same-run equality). */
fun Network.handleId(): Long =
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) networkHandle
    else System.identityHashCode(this).toLong()

/** One recorded connection: which bound network + local address/interface it used (FR-003 evidence). */
data class ConnectionRecord(
    val networkHandle: Long,
    val localAddress: String?,
    val localInterface: String?,
)

/**
 * DNS resolved on one specific network (research R3).
 *
 * Lookups run on a daemon executor with a timeout, single-flight per host,
 * and successful results are cached for this client's lifetime: a bound
 * network whose DNS servers go unreachable makes `getAllByName` block in
 * netd for over a minute, and OkHttp's cancel cannot interrupt that wait —
 * the worker parked there forever (the "Wi-Fi never recovers after a stall
 * refresh" bug: even the stall-refresh cancel left lookup threads leaked
 * past the end of the download). Bounding the wait lets the worker fail
 * fast and retry; caching removes per-block DNS entirely after first success.
 * shortcut: on timeout the executor thread stays blocked in netd until it
 * returns; single-flight bounds that leak to one thread per host per client.
 */
class PerNetworkDns(
    private val resolve: (String) -> List<InetAddress>,
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
) : Dns {

    constructor(network: Network, timeoutMs: Long = DEFAULT_TIMEOUT_MS) :
        this({ host -> network.getAllByName(host).toList() }, timeoutMs)

    private val cache = ConcurrentHashMap<String, List<InetAddress>>()
    private val inFlight = ConcurrentHashMap<String, CompletableFuture<List<InetAddress>>>()

    fun clearCache() {
        cache.clear()
    }

    override fun lookup(hostname: String): List<InetAddress> {
        cache[hostname]?.takeIf { it.isNotEmpty() }?.let { return it }
        val future = inFlight.computeIfAbsent(hostname) { key ->
            val created = CompletableFuture.supplyAsync({ resolve(key) }, LOOKUP_EXECUTOR)
            // Remove even when completion happens after a caller timed out, so a
            // previously wedged lookup cannot leave a stale/failed future pinned.
            created.whenComplete { _, _ -> inFlight.remove(key, created) }
            created
        }
        try {
            val rawAddresses = future.get(timeoutMs, TimeUnit.MILLISECONDS)
            if (rawAddresses.isEmpty()) {
                throw UnknownHostException("no addresses for $hostname on bound network")
            }
            val addresses = interleaveAddressFamilies(rawAddresses)
            cache[hostname] = addresses
            return addresses
        } catch (e: TimeoutException) {
            throw UnknownHostException("DNS lookup timed out for $hostname")
        } catch (e: ExecutionException) {
            val cause = e.cause
            throw (cause as? UnknownHostException)
                ?: UnknownHostException(cause?.message ?: "DNS lookup failed for $hostname")
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            throw UnknownHostException("DNS lookup interrupted for $hostname")
        } finally {
            if (future.isDone) inFlight.remove(hostname, future)
        }
    }

    companion object {
        private const val DEFAULT_TIMEOUT_MS = 10_000L

        private val LOOKUP_EXECUTOR = Executors.newCachedThreadPool { r ->
            Thread(r, "dualnet-dns").apply { isDaemon = true }
        }
    }
}

/**
 * Socket factory that binds every socket to [network] via
 * `Network.bindSocket` BEFORE connect (never process-wide binding),
 * then records the local address/interface after connect (R7).
 */
class BoundRecordingSocketFactory(
    private val network: Network,
    private val records: ConcurrentLinkedQueue<ConnectionRecord>?,
    private val resolveInterface: (InetAddress) -> String?,
) : SocketFactory() {

    private inner class RecordingSocket : Socket() {
        override fun connect(endpoint: SocketAddress, timeout: Int) {
            super.connect(endpoint, timeout)
            record()
        }

        override fun connect(endpoint: SocketAddress) {
            super.connect(endpoint)
            record()
        }

        private fun record() {
            val queue = records ?: return
            val local = localAddress
            queue += ConnectionRecord(
                networkHandle = network.handleId(),
                localAddress = local?.hostAddress,
                localInterface = local?.let { resolveInterface(it) },
            )
        }
    }

    override fun createSocket(): Socket {
        val socket = RecordingSocket()
        network.bindSocket(socket)
        return socket
    }

    override fun createSocket(host: String, port: Int): Socket =
        createSocket().apply { connect(InetSocketAddress(host, port)) }

    override fun createSocket(host: String, port: Int, localHost: InetAddress, localPort: Int): Socket =
        createSocket().apply { connect(InetSocketAddress(host, port)) }

    override fun createSocket(host: InetAddress, port: Int): Socket =
        createSocket().apply { connect(InetSocketAddress(host, port)) }

    override fun createSocket(
        address: InetAddress,
        port: Int,
        localAddress: InetAddress,
        localPort: Int,
    ): Socket = createSocket().apply { connect(InetSocketAddress(address, port)) }
}

/**
 * Interleave the leading address family with any alternate family (`[A0, B0, A1, B1, ...]`)
 * so OkHttp Happy Eyeballs reaches IPv6 quickly when carrier/hotspot IPv4 stalls (or vice versa).
 */
internal fun interleaveAddressFamilies(addresses: List<InetAddress>): List<InetAddress> {
    if (addresses.size <= 1) return addresses
    val firstClass = addresses[0]::class.java
    val primary = addresses.filter { it::class.java == firstClass }
    val secondary = addresses.filter { it::class.java != firstClass }
    if (secondary.isEmpty()) return addresses
    val out = ArrayList<InetAddress>(addresses.size)
    val max = maxOf(primary.size, secondary.size)
    for (i in 0 until max) {
        if (i < primary.size) out += primary[i]
        if (i < secondary.size) out += secondary[i]
    }
    return out
}

/** One OkHttp client per network: own DNS, socket factory, and connection pool (no cross-network reuse). */
object PerNetworkClientFactory {

    internal const val DEFAULT_USER_AGENT = "DualNet/1.0"

    fun clientFor(
        network: Network,
        records: ConcurrentLinkedQueue<ConnectionRecord>? = null,
        resolveInterface: (InetAddress) -> String?,
    ): OkHttpClient = OkHttpClient.Builder()
        .dns(PerNetworkDns(network))
        .socketFactory(BoundRecordingSocketFactory(network, records, resolveInterface))
        .proxy(Proxy.NO_PROXY)
        // Separate HTTP/1.1 sockets prevent HTTP/2 single-connection head-of-line stalls across streams.
        .protocols(listOf(Protocol.HTTP_1_1))
        .fastFallback(true)
        .addInterceptor { chain ->
            val request = chain.request()
            val out = if (request.header("User-Agent") == null) {
                request.newBuilder().header("User-Agent", DEFAULT_USER_AGENT).build()
            } else {
                request
            }
            chain.proceed(out)
        }
        .dispatcher(Dispatcher().apply {
            maxRequests = 64
            maxRequestsPerHost = 64
        })
        .connectionPool(ConnectionPool())
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun shutdown(client: OkHttpClient) {
        runCatching { client.dispatcher.cancelAll() }
        runCatching { client.dispatcher.executorService.shutdown() }
        runCatching { client.connectionPool.evictAll() }
    }
}

```
`app/src/main/java/dev/dualnet/core/network/NetworkRegistry.kt`:

```kt
package dev.dualnet.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.NetworkSpecifier
import android.net.TelephonyNetworkSpecifier
import android.os.Build
import android.telephony.SubscriptionManager
import dev.dualnet.core.http.handleId
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeoutOrNull
import java.io.Closeable
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/**
 * A validated network held by one consumer. [close] unregisters the
 * owned request exactly once; fast-path holds own no request.
 */
class HeldNetwork(
    val network: Network,
    private val onRelease: () -> Unit = {},
) : Closeable {
    private val released = AtomicBoolean(false)

    override fun close() {
        if (released.compareAndSet(false, true)) {
            runCatching { onRelease() }
        }
    }
}

/**
 * Reusable network registry (002): live deduplicated snapshot stream,
 * validated-network acquisition with hold/release, per-network DNS /
 * interface evidence.
 *
 * VALIDATED is a mutable capability: observed in callbacks, never put
 * in a NetworkRequest. Metered = absence of NOT_METERED.
 */
class NetworkRegistry(context: Context) : Closeable {

    private val appContext = context.applicationContext
    private val cm: ConnectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _networks = MutableStateFlow<List<NetworkSnapshotEntry>>(emptyList())

    /** Live snapshot stream (conflated, deduplicated by handle). */
    val networks: StateFlow<List<NetworkSnapshotEntry>> = _networks.asStateFlow()

    private val closed = AtomicBoolean(false)

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = refresh()
        override fun onLost(network: Network) = refresh()
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = refresh()
        override fun onLinkPropertiesChanged(network: Network, lp: LinkProperties) = refresh()
    }

    init {
        _networks.value = currentSnapshot()
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .addTransportType(NetworkCapabilities.TRANSPORT_VPN)
            .build()
        cm.registerNetworkCallback(request, callback)
    }

    /** Synchronous current snapshot, deduplicated by handle. */
    fun snapshot(): List<NetworkSnapshotEntry> = currentSnapshot()

    @Suppress("DEPRECATION")
    private fun currentSnapshot(): List<NetworkSnapshotEntry> =
        deduplicateByHandle(cm.allNetworks.mapNotNull { entryFor(it) })

    private fun refresh() {
        if (!closed.get()) {
            _networks.value = currentSnapshot()
        }
    }

    fun entryFor(network: Network): NetworkSnapshotEntry? {
        val caps = cm.getNetworkCapabilities(network) ?: return null
        val lp = cm.getLinkProperties(network)
        return snapshotEntryFromFacts(
            handle = network.handleId(),
            hasWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI),
            hasCellular = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR),
            isVpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN),
            internetCapable = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
            validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
            notMetered = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED),
            interfaceName = lp?.interfaceName,
            dnsServers = lp?.dnsServers?.mapNotNull { it.hostAddress } ?: emptyList(),
            privateDnsServerName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                lp?.privateDnsServerName
            } else {
                null
            },
        )
    }

    private fun isUsableDirect(caps: NetworkCapabilities, transportType: Int): Boolean =
        caps.hasTransport(transportType) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_RESTRICTED) &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.P ||
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)) &&
            !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)

    @Suppress("DEPRECATION")
    fun findValidated(transport: Transport): Network? {
        val type = transportTypeFor(transport) ?: return null
        return cm.allNetworks.firstOrNull { network ->
            val caps = cm.getNetworkCapabilities(network) ?: return@firstOrNull false
            isUsableDirect(caps, type) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
    }

    private fun transportTypeFor(transport: Transport): Int? = when (transport) {
        Transport.WIFI -> NetworkCapabilities.TRANSPORT_WIFI
        Transport.CELLULAR -> NetworkCapabilities.TRANSPORT_CELLULAR
        Transport.OTHER -> null
    }

    /**
     * Specifier forcing the default-data subscription's cellular network
     * (BUG-17): without it, a plain CELLULAR request may never be delivered
     * while Wi-Fi is connected+validated on this device.
     */
    private fun cellularSpecifier(): NetworkSpecifier? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        return try {
            val subId = SubscriptionManager.getDefaultDataSubscriptionId()
            if (subId == SubscriptionManager.INVALID_SUBSCRIPTION_ID) return null
            android.util.Log.i("DualNetEngine", "cellularSpecifier defaultDataSubId=$subId")
            TelephonyNetworkSpecifier.Builder().setSubscriptionId(subId).build()
        } catch (e: Exception) {
            android.util.Log.i("DualNetEngine", "cellularSpecifier failed: ${e.message}")
            null
        }
    }

    /** Any connected (INTERNET-capable) direct network for [transport], validated preferred. */
    @Suppress("DEPRECATION")
    fun findConnected(transport: Transport): Network? {
        val type = transportTypeFor(transport) ?: return null
        val candidates = cm.allNetworks.filter { network ->
            val caps = cm.getNetworkCapabilities(network) ?: return@filter false
            isUsableDirect(caps, type)
        }
        return candidates.firstOrNull {
            cm.getNetworkCapabilities(it)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        } ?: candidates.firstOrNull()
    }

    /**
     * Keep a secondary network (e.g. cellular while Wi-Fi is default) from being
     * torn down by ConnectivityManager's linger timer mid-download: a fast-path
     * hit in [allNetworks] otherwise has no active NetworkRequest holding it up.
     */
    private fun holdFastPath(network: Network, transport: Transport): HeldNetwork {
        if (transport != Transport.CELLULAR) return HeldNetwork(network)
        val request = keepCellularAvailable()
        return HeldNetwork(network) { request.close() }
    }

    /** Keep requesting the data SIM across handovers, independently of any one network handle. */
    internal fun keepCellularAvailable(): Closeable {
        val reqBuilder = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
        cellularSpecifier()?.let { reqBuilder.setNetworkSpecifier(it) }
        val pinCallback = object : ConnectivityManager.NetworkCallback() {}
        val registered = runCatching { cm.requestNetwork(reqBuilder.build(), pinCallback) }.isSuccess
        return Closeable {
            if (registered) runCatching { cm.unregisterNetworkCallback(pinCallback) }
        }
    }

    /**
     * Acquire a connected network for [transport] without requiring VALIDATED.
     * Used by the download engine: while Wi-Fi is the default, Android may
     * never *validate* the secondary cellular network, so VALIDATED-only
     * acquisition times out forever (BUG-17). The engine's own per-network
     * HTTP range check is the functional proof of reachability.
     */
    suspend fun awaitConnected(transport: Transport, timeoutMs: Long): HeldNetwork? {
        findConnected(transport)?.let { return holdFastPath(it, transport) }
        val type = transportTypeFor(transport) ?: return null
        // Cellular: specifier-targeted request first (forces the specific SIM's
        // data network), then a plain transport request as fallback (BUG-17).
        if (type == NetworkCapabilities.TRANSPORT_CELLULAR) {
            val specBudget = minOf(timeoutMs / 2, 5_000L)
            awaitViaRequest(type, specBudget, useSpecifier = true)?.let { return it }
            return awaitViaRequest(type, timeoutMs - specBudget, useSpecifier = false)
        }
        return awaitViaRequest(type, timeoutMs, useSpecifier = false)
    }

    private suspend fun awaitViaRequest(
        type: Int,
        timeoutMs: Long,
        useSpecifier: Boolean,
        requireValidated: Boolean = false,
    ): HeldNetwork? {
        if (timeoutMs <= 0L) return null
        val reqBuilder = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(type)
        if (useSpecifier) {
            cellularSpecifier()?.let { reqBuilder.setNetworkSpecifier(it) }
        }
        val request = reqBuilder.build()
        val callbackRef = java.util.concurrent.atomic.AtomicReference<ConnectivityManager.NetworkCallback?>()
        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine<Network?> { cont ->
                val requestCallback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) = checkCaps(network)
                    override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = checkCaps(network)
                    override fun onUnavailable() {
                        if (cont.isActive) cont.resume(null)
                    }

                    private fun checkCaps(network: Network) {
                        val caps = cm.getNetworkCapabilities(network) ?: return
                        if (isUsableDirect(caps, type) &&
                            (!requireValidated || caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) &&
                            cont.isActive
                        ) {
                            cont.resume(network)
                        }
                    }
                }
                callbackRef.set(requestCallback)
                cont.invokeOnCancellation {
                    runCatching { cm.unregisterNetworkCallback(requestCallback) }
                }
                try {
                    cm.requestNetwork(request, requestCallback, timeoutMs.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
                } catch (_: RuntimeException) {
                    runCatching { cm.unregisterNetworkCallback(requestCallback) }
                    if (cont.isActive) cont.resume(null)
                }
            }
        }?.let { network ->
            val ownedCallback = callbackRef.get()
            HeldNetwork(network) {
                ownedCallback?.let { runCatching { cm.unregisterNetworkCallback(it) } }
            }
        }
    }

    /** Resolve the interface owning [address] on [network], for attribution evidence. */
    fun interfaceResolver(network: Network): (InetAddress) -> String? = { address ->
        val lp: LinkProperties? = cm.getLinkProperties(network)
        lp?.linkAddresses?.firstOrNull { it.address == address }?.let { lp.interfaceName }
    }

    /**
     * Acquire a held validated+internet network for [transport].
     * Returns null on timeout; coroutine cancellation unregisters the
     * temporary request promptly.
     */
    suspend fun awaitValidated(transport: Transport, timeoutMs: Long): HeldNetwork? {
        findValidated(transport)?.let { return holdFastPath(it, transport) }
        val type = transportTypeFor(transport) ?: return null
        if (type == NetworkCapabilities.TRANSPORT_CELLULAR) {
            val specBudget = minOf(timeoutMs / 2, 5_000L)
            awaitViaRequest(type, specBudget, useSpecifier = true, requireValidated = true)?.let { return it }
            return awaitViaRequest(type, timeoutMs - specBudget, useSpecifier = false, requireValidated = true)
        }
        return awaitViaRequest(type, timeoutMs, useSpecifier = false, requireValidated = true)
    }

    /**
     * Acquire Wi-Fi and (if allowed) cellular concurrently so whichever radio
     * is ready first starts promptly without blocking 30s on an offline sibling;
     * if the first-completing probe returns null, the remaining radio keeps its
     * full timeout.
     */
    suspend fun acquireAvailable(
        allowCellular: Boolean,
        wifiTimeoutMs: Long = 30_000L,
        cellTimeoutMs: Long = 30_000L,
        secondaryGraceMs: Long = 2_000L,
    ): List<Pair<Transport, HeldNetwork>> = acquireDualWith(
        allowCellular = allowCellular,
        secondaryGraceMs = secondaryGraceMs,
        acquireWifi = { awaitConnected(Transport.WIFI, wifiTimeoutMs) },
        acquireCell = { awaitConnected(Transport.CELLULAR, cellTimeoutMs) },
    )

    override fun close() {
        if (closed.compareAndSet(false, true)) {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }
}

/**
 * Pure coordination helper for concurrent dual-transport acquisition:
 * waits up to [secondaryGraceMs] for the second radio only when the first
 * succeeded; if the first returned null, awaits the second for its full budget.
 */
internal suspend fun <T> acquireDualWith(
    allowCellular: Boolean,
    secondaryGraceMs: Long,
    acquireWifi: suspend () -> T?,
    acquireCell: suspend () -> T?,
): List<Pair<Transport, T>> = coroutineScope {
    val out = mutableListOf<Pair<Transport, T>>()
    if (!allowCellular) {
        acquireWifi()?.let { out += Transport.WIFI to it }
        return@coroutineScope out
    }
    val wifiJob = async { acquireWifi() }
    val cellJob = async { acquireCell() }
    val firstWasWifi = select<Boolean> {
        wifiJob.onAwait { true }
        cellJob.onAwait { false }
    }
    if (firstWasWifi) {
        val wifi = wifiJob.await()
        val cell = if (wifi != null) {
            withTimeoutOrNull(secondaryGraceMs) { cellJob.await() }
        } else {
            cellJob.await()
        }
        wifi?.let { out += Transport.WIFI to it }
        if (cell != null) out += Transport.CELLULAR to cell else cellJob.cancel()
    } else {
        val cell = cellJob.await()
        val wifi = if (cell != null) {
            withTimeoutOrNull(secondaryGraceMs) { wifiJob.await() }
        } else {
            wifiJob.await()
        }
        if (wifi != null) out += Transport.WIFI to wifi else wifiJob.cancel()
        cell?.let { out += Transport.CELLULAR to it }
    }
    out
}

```
`app/src/main/java/dev/dualnet/core/network/NetworkSnapshotEntry.kt`:

```kt
package dev.dualnet.core.network

/** Transport kinds core distinguishes. VPN tunnels are flagged via [NetworkSnapshotEntry.isVpn], never a transport here. */
enum class Transport { WIFI, CELLULAR, OTHER }

/**
 * One network as the system currently sees it (001 semantics, now core-owned).
 * `metered` is the absence of NET_CAPABILITY_NOT_METERED (there is no METERED capability).
 */
data class NetworkSnapshotEntry(
    val networkHandle: Long,
    val transport: Transport,
    val transports: List<Transport>,
    val internetCapable: Boolean,
    val validated: Boolean,
    val metered: Boolean,
    val interfaceName: String?,
    val dnsServers: List<String>,
    val privateDnsServerName: String? = null,
    val isVpn: Boolean,
)

```
`app/src/main/java/dev/dualnet/core/network/SnapshotMapping.kt`:

```kt
package dev.dualnet.core.network

/**
 * Pure facts -> snapshot entry mapping (FR-008, JVM-testable).
 * Primary transport: WIFI > CELLULAR for direct networks; VPN tunnels -> OTHER.
 */
fun snapshotEntryFromFacts(
    handle: Long,
    hasWifi: Boolean,
    hasCellular: Boolean,
    isVpn: Boolean,
    internetCapable: Boolean,
    validated: Boolean,
    notMetered: Boolean,
    interfaceName: String?,
    dnsServers: List<String>,
    privateDnsServerName: String?,
): NetworkSnapshotEntry {
    val transports = mutableListOf<Transport>()
    if (hasWifi) transports += Transport.WIFI
    if (hasCellular) transports += Transport.CELLULAR
    if (transports.isEmpty()) transports += Transport.OTHER
    val primary = when {
        isVpn -> Transport.OTHER
        hasWifi -> Transport.WIFI
        hasCellular -> Transport.CELLULAR
        else -> Transport.OTHER
    }
    return NetworkSnapshotEntry(
        networkHandle = handle,
        transport = primary,
        transports = transports,
        internetCapable = internetCapable,
        validated = validated,
        metered = !notMetered,
        interfaceName = interfaceName,
        dnsServers = dnsServers,
        privateDnsServerName = privateDnsServerName,
        isVpn = isVpn,
    )
}

/** One entry per handle; last occurrence wins; order of first appearance kept for others. */
fun deduplicateByHandle(entries: List<NetworkSnapshotEntry>): List<NetworkSnapshotEntry> {
    val byHandle = LinkedHashMap<Long, NetworkSnapshotEntry>()
    for (entry in entries) {
        byHandle[entry.networkHandle] = entry
    }
    return byHandle.values.toList()
}

```
`app/src/main/java/dev/dualnet/core/storage/DownloadFolder.kt`:

```kt
package dev.dualnet.core.storage

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import java.io.File
import java.io.IOException

/**
 * The folder the user picked in Settings, and the writer that publishes into it.
 *
 * Deliberately built on [DocumentsContract] rather than `DocumentFile`: this
 * project has exactly three dependencies (okhttp, jlibtorrent, coroutines) and
 * SAF needs no library — every operation here is a documented provider call.
 *
 * In-progress data never lands here: the engines stage app-private and only a
 * finished payload is copied in, so resume manifests and block accounting are
 * untouched by the choice of folder.
 */
object DownloadFolder {

    /** Same store the rest of the app's settings will use. */
    const val PREFS = "dualnet_settings"
    private const val KEY_TREE_URI = "dest_tree_uri"
    private const val KEY_LABEL = "dest_label"
    private const val BUFFER_BYTES = 256 * 1024

    /** Sibling names used to stage a replacement without truncating the original. */
    private const val TEMP_SUFFIX = "dualnet-part"
    private const val BACKUP_SUFFIX = "dualnet-old"

    data class Destination(val treeUri: Uri, val label: String)

    sealed interface Outcome {
        /** File payload: the document URI. Directory payload: the folder URI. */
        data class Published(val uri: Uri) : Outcome
        /** User-actionable explanation; the source is untouched. */
        data class Failed(val reason: String) : Outcome
    }

    // ---------- store ----------

    fun current(context: Context): Destination? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_TREE_URI, null) ?: return null
        val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return null
        val label = prefs.getString(KEY_LABEL, null) ?: treeDocumentId(uri)?.let(::labelForDocumentId) ?: "Chosen folder"
        return Destination(uri, label)
    }

    /** Persist [treeUri] after taking a durable read+write grant. False when the grant was refused. */
    fun set(context: Context, treeUri: Uri): Boolean {
        val taken = runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }.isSuccess
        if (!taken) return false
        val label = treeDocumentId(treeUri)?.let(::labelForDocumentId) ?: "Chosen folder"
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_TREE_URI, treeUri.toString())
            .putString(KEY_LABEL, label)
            .apply()
        return true
    }

    /** Forget the folder and release the grant; downloads return to `Download/DualNet/`. */
    fun clear(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_TREE_URI, null)
        if (raw != null) {
            runCatching {
                context.contentResolver.releasePersistableUriPermission(
                    Uri.parse(raw),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
        }
        prefs.edit().remove(KEY_TREE_URI).remove(KEY_LABEL).apply()
    }

    /** True only when this exact tree still holds a persisted read+write grant. */
    fun isGranted(context: Context, treeUri: Uri): Boolean = runCatching {
        context.contentResolver.persistedUriPermissions.any { p ->
            p.uri == treeUri && p.isReadPermission && p.isWritePermission
        }
    }.getOrDefault(false)

    /** True when the tree is both granted and its root document still resolves (not deleted). */
    fun isReachable(context: Context, treeUri: Uri): Boolean =
        isGranted(context, treeUri) && treeExists(context, treeUri)

    /** A persisted grant outlives the folder itself: deleting it in Files leaves the grant. */
    private fun treeExists(context: Context, treeUri: Uri): Boolean {
        val rootId = treeDocumentId(treeUri) ?: return false
        val rootUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootId)
        return runCatching {
            context.contentResolver.query(
                rootUri,
                arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID),
                null,
                null,
                null,
            )?.use { it.moveToFirst() } == true
        }.getOrDefault(false)
    }

    // ---------- publish ----------

    /**
     * Copy [source] into the chosen folder as [desiredName].
     *
     * Replaces a same-named document in place (`"wt"` truncation) so a repeated
     * download never becomes `"name (1).ext"`. A same-named entry of the *other*
     * shape fails rather than deleting the user's data. A directory payload is
     * published as one subfolder holding the whole tree, and everything created
     * during a failed attempt is removed so a retry starts clean.
     */
    fun publish(context: Context, source: File, desiredName: String): Outcome =
        publish(context, treeUri = null, source = source, desiredName = desiredName)

    /**
     * Publish into [treeUri] specifically, or the stored folder when null.
     *
     * A running download passes the tree it started with: reading the stored
     * value here would send a finished transfer to a folder the user picked
     * after the download began.
     */
    fun publish(
        context: Context,
        treeUri: Uri?,
        source: File,
        desiredName: String,
    ): Outcome {
        val destTreeUri = treeUri ?: current(context)?.treeUri ?: return Outcome.Failed("no folder chosen")
        if (!isGranted(context, destTreeUri)) return Outcome.Failed("folder access was revoked")
        if (!treeExists(context, destTreeUri)) return Outcome.Failed("the chosen folder no longer exists")
        val rootId = treeDocumentId(destTreeUri)
            ?: return Outcome.Failed("the chosen folder is not reachable")
        val resolver = context.contentResolver
        val name = sanitizeName(desiredName)
        val isDirectoryPayload = source.isDirectory
        val rootUri = DocumentsContract.buildDocumentUriUsingTree(destTreeUri, rootId)

        val existing = runCatching { findChild(resolver, destTreeUri, rootId, name) }.getOrNull()
        if (existing != null && existing.isDirectory != isDirectoryPayload) {
            val what = if (existing.isDirectory) "folder" else "file"
            return Outcome.Failed("a $what named $name is already in that folder")
        }

        return if (isDirectoryPayload) {
            publishTree(resolver, destTreeUri, rootUri, rootId, existing, source, name)
        } else {
            publishFile(resolver, destTreeUri, rootUri, rootId, existing, source, name)
        }
    }

    private fun publishFile(
        resolver: ContentResolver,
        treeUri: Uri,
        rootUri: Uri,
        rootId: String,
        existing: Child?,
        source: File,
        name: String,
    ): Outcome {
        val created = mutableListOf<Uri>()
        return try {
            Outcome.Published(
                putDocument(
                    resolver, treeUri, rootUri, rootId, name, mimeFor(name), source, existing, created,
                ),
            )
        } catch (e: Exception) {
            // A replaced document was either swapped or restored inside
            // putDocument; only freshly created ones are ours to remove.
            for (uri in created.asReversed()) runCatching { DocumentsContract.deleteDocument(resolver, uri) }
            Outcome.Failed(reasonFor(e))
        }
    }

    /**
     * Put [source] into [parentUri] as [name] and return the live document URI.
     *
     * A provider truncates on open, so writing straight into an existing
     * document destroys the user's file before the new bytes are known to be
     * good — a copy that dies at byte zero would leave them with nothing.
     * The payload is therefore staged into a temp sibling and only swapped in
     * once it is completely written: the original is renamed aside, the temp is
     * promoted, and the aside copy is dropped. If the swap fails the original is
     * put back, so a failed publish never costs the user the file they had.
     *
     * Documents created here are appended to [created] for the caller's rollback.
     */
    private fun putDocument(
        resolver: ContentResolver,
        treeUri: Uri,
        parentUri: Uri,
        parentId: String,
        name: String,
        mimeType: String,
        source: File,
        existing: Child?,
        created: MutableList<Uri>,
    ): Uri {
        if (existing == null) {
            val doc = runCatching {
                DocumentsContract.createDocument(resolver, parentUri, mimeType, name)
            }.getOrNull() ?: throw IOException("couldn't create $name in the chosen folder")
            created += doc
            writeInto(resolver, doc, source)
            return doc
        }

        // Clear a temp left behind by a crashed attempt; the name is ours.
        val tempName = siblingName(name, TEMP_SUFFIX)
        runCatching {
            findChild(resolver, treeUri, parentId, tempName)?.let {
                DocumentsContract.deleteDocument(resolver, it.uri)
            }
        }
        val temp = runCatching {
            DocumentsContract.createDocument(resolver, parentUri, mimeType, tempName)
        }.getOrNull() ?: throw IOException("couldn't stage $name")
        try {
            writeInto(resolver, temp, source)
        } catch (e: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, temp) }
            throw e
        }

        // Bytes are whole; only now is it safe to touch the existing document.
        val backupName = siblingName(name, BACKUP_SUFFIX)
        runCatching {
            findChild(resolver, treeUri, parentId, backupName)?.let {
                DocumentsContract.deleteDocument(resolver, it.uri)
            }
        }
        val aside = runCatching {
            DocumentsContract.renameDocument(resolver, existing.uri, backupName)
        }.getOrNull()
        if (aside == null) {
            // This provider cannot rename. The staged bytes are already whole, so
            // fall back to writing them over the original rather than failing a
            // re-download the user can see is correct on disk.
            runCatching { DocumentsContract.deleteDocument(resolver, temp) }
            writeInto(resolver, existing.uri, source)
            return existing.uri
        }

        val promoted = runCatching {
            DocumentsContract.renameDocument(resolver, temp, name)
        }.getOrNull()
        if (promoted == null) {
            // Leaving neither copy would lose the file outright: restore first.
            runCatching { DocumentsContract.renameDocument(resolver, aside, name) }
            runCatching { DocumentsContract.deleteDocument(resolver, temp) }
            throw IOException("couldn't put $name in place; the previous copy was restored")
        }
        runCatching { DocumentsContract.deleteDocument(resolver, aside) }
        return promoted
    }

    private fun publishTree(
        resolver: ContentResolver,
        treeUri: Uri,
        rootUri: Uri,
        rootId: String,
        existing: Child?,
        source: File,
        name: String,
    ): Outcome {
        val created = mutableListOf<Uri>()

        // Every failure below must remove what this attempt created, so a retry
        // never inherits a half-folder whose stale children get merged back in.
        // Returning Outcome.Failed directly from a branch would skip that, so all
        // exits funnel through here.
        fun rollback(reason: String): Nothing {
            for (uri in created.asReversed()) runCatching { DocumentsContract.deleteDocument(resolver, uri) }
            // Documents that already existed are never deleted, so the message
            // says what could not be saved rather than claiming a clean slate.
            throw RollbackSignal(reason)
        }

        try {
            val entries = walkEntries(source)
            // Two different files sanitising to one name would overwrite each
            // other; refuse rather than silently drop payload.
            targetCollisions(entries).firstOrNull()?.let {
                return Outcome.Failed("the torrent has two entries that would both be saved as $it")
            }

            val folderUri = existing?.uri ?: runCatching {
                DocumentsContract.createDocument(resolver, rootUri, DocumentsContract.Document.MIME_TYPE_DIR, name)
            }.getOrNull() ?: return Outcome.Failed("couldn't create the folder $name")
            if (existing == null) created += folderUri

            // target directory path -> document id, seeded with the payload root.
            val dirIds = mutableMapOf("" to DocumentsContract.getDocumentId(folderUri))
            for (entry in entries) {
                val parentTarget = entry.targetPath.substringBeforeLast('/', "")
                val leaf = entry.targetPath.substringAfterLast('/')
                val parentId = dirIds[parentTarget]
                    ?: rollback("couldn't rebuild the folder layout for $name")
                val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
                val child = findChild(resolver, treeUri, parentId, leaf)
                if (child != null && child.isDirectory != entry.isDirectory) {
                    // Never delete the user's entry to make room for ours.
                    val what = if (child.isDirectory) "folder" else "file"
                    rollback("a $what named $leaf is already in that folder")
                }
                if (entry.isDirectory) {
                    val childUri = child?.uri ?: runCatching {
                        DocumentsContract.createDocument(
                            resolver, parentUri, DocumentsContract.Document.MIME_TYPE_DIR, leaf,
                        )
                    }.getOrNull() ?: rollback("couldn't create the folder $leaf")
                    if (child == null) created += childUri
                    dirIds[entry.targetPath] = DocumentsContract.getDocumentId(childUri)
                } else {
                    // Read the raw on-disk name, write the sanitised one. A
                    // same-named child already in the folder is replaced via temp
                    // + rename, so a failed copy cannot truncate the user's copy.
                    val sourceFile = File(source, entry.sourcePath.replace('/', File.separatorChar))
                    try {
                        putDocument(
                            resolver, treeUri, parentUri, parentId, leaf, mimeFor(leaf), sourceFile, child, created,
                        )
                    } catch (e: Exception) {
                        rollback("the folder refused $leaf: ${reasonFor(e)}")
                    }
                }
            }
            return Outcome.Published(folderUri)
        } catch (e: RollbackSignal) {
            return Outcome.Failed(e.message ?: "the folder rejected part of the torrent")
        } catch (e: Exception) {
            for (uri in created.asReversed()) runCatching { DocumentsContract.deleteDocument(resolver, uri) }
            return Outcome.Failed(reasonFor(e))
        }
    }

    /** Internal control flow for [publishTree]: unwinds to the handler after rollback. */
    private class RollbackSignal(reason: String) : Exception(reason)

    private fun writeInto(resolver: ContentResolver, target: Uri, source: File) {
        resolver.openOutputStream(target, "wt")?.use { out ->
            source.inputStream().use { input -> input.copyTo(out, BUFFER_BYTES) }
        } ?: throw IOException("the chosen folder refused a write")
    }

    sealed interface PublicOutcome {
        data class Published(val uri: Uri?, val isDirectory: Boolean) : PublicOutcome
        data object Failed : PublicOutcome
    }

    /**
     * Publish a single file or directory payload into public `Downloads/DualNet/`
     * via MediaStore on API 29+. Deletes [source] only after all writes succeed.
     */
    fun publishToPublicDownloads(
        context: Context,
        source: File,
        targetName: String,
    ): PublicOutcome {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return PublicOutcome.Failed
        if (!source.exists()) return PublicOutcome.Failed
        val resolver = context.contentResolver
        val baseRel = Environment.DIRECTORY_DOWNLOADS + "/DualNet/"
        val safeTarget = sanitizeName(targetName)
        if (!source.isDirectory) {
            val (uri, _) = publishOneToMediaStore(
                resolver = resolver,
                packageName = context.packageName,
                source = source,
                targetName = safeTarget,
                relativePath = baseRel,
            ) ?: return PublicOutcome.Failed
            source.delete()
            return PublicOutcome.Published(uri, isDirectory = false)
        }
        val createdNew = mutableListOf<Uri>()
        return try {
            val entries = walkEntries(source)
            if (targetCollisions(entries).isNotEmpty()) return PublicOutcome.Failed
            val files = entries.filter { !it.isDirectory }
            if (files.isEmpty()) return PublicOutcome.Failed
            for (entry in files) {
                val subDir = entry.targetPath.substringBeforeLast('/', "").let {
                    if (it.isEmpty()) "$safeTarget/" else "$safeTarget/$it/"
                }
                val entryName = entry.targetPath.substringAfterLast('/')
                val sourceFile = File(source, entry.sourcePath.replace('/', File.separatorChar))
                val (uri, isNew) = publishOneToMediaStore(
                    resolver = resolver,
                    packageName = context.packageName,
                    source = sourceFile,
                    targetName = entryName,
                    relativePath = baseRel + subDir,
                ) ?: throw IOException("couldn't publish ${entry.targetPath} to Downloads")
                if (isNew) createdNew += uri
            }
            runCatching { source.deleteRecursively() }
            PublicOutcome.Published(null, isDirectory = true)
        } catch (_: Exception) {
            for (uri in createdNew.asReversed()) runCatching { resolver.delete(uri, null, null) }
            PublicOutcome.Failed
        }
    }

    private fun publishOneToMediaStore(
        resolver: ContentResolver,
        packageName: String,
        source: File,
        targetName: String,
        relativePath: String,
    ): Pair<Uri, Boolean>? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, targetName)
                put(MediaStore.Downloads.MIME_TYPE, mimeFor(targetName))
                put(MediaStore.Downloads.RELATIVE_PATH, relativePath)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            val ownedExisting = findOwnedDownloads(resolver, packageName, targetName, relativePath)
            for (existing in ownedExisting) {
                val ok = runCatching {
                    resolver.update(existing, values, null, null)
                    resolver.openOutputStream(existing, "wt")?.use { out ->
                        source.inputStream().use { input -> input.copyTo(out, BUFFER_BYTES) }
                    } != null
                }.getOrDefault(false)
                if (ok) {
                    val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
                    runCatching { resolver.update(existing, done, null, null) }
                    return existing to false
                }
            }
            val uri = resolver.insert(collection, values) ?: return null
            val copied = runCatching {
                resolver.openOutputStream(uri, "wt")?.use { out ->
                    source.inputStream().use { input -> input.copyTo(out, BUFFER_BYTES) }
                }
            }.getOrNull()
            if (copied == null) {
                runCatching { resolver.delete(uri, null, null) }
                return null
            }
            val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            resolver.update(uri, done, null, null)
            uri to true
        } catch (_: Exception) {
            null
        }
    }

    private fun findOwnedDownloads(
        resolver: ContentResolver,
        packageName: String,
        name: String,
        relativePath: String,
    ): List<Uri> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return emptyList()
        return runCatching {
            val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            val selection = "${MediaStore.Downloads.DISPLAY_NAME}=? AND ${MediaStore.Downloads.RELATIVE_PATH}=?"
            val rows = mutableListOf<Pair<Long, String?>>()
            resolver.query(
                collection,
                arrayOf(MediaStore.Downloads._ID, MediaStore.MediaColumns.OWNER_PACKAGE_NAME),
                selection,
                arrayOf(name, relativePath),
                null,
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    rows += cursor.getLong(0) to cursor.getString(1)
                }
            }
            prioritizeMediaStoreIds(rows, packageName).map { id ->
                ContentUris.withAppendedId(collection, id)
            }
        }.getOrDefault(emptyList())
    }

    private class Child(val uri: Uri, val mimeType: String) {
        val isDirectory: Boolean get() = mimeType == DocumentsContract.Document.MIME_TYPE_DIR
    }

    private fun findChild(resolver: ContentResolver, treeUri: Uri, parentId: String, name: String): Child? {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
        resolver.query(
            children,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
            ),
            null,
            null,
            null,
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                if (cursor.getString(1) != name) continue
                val id = cursor.getString(0)
                return Child(DocumentsContract.buildDocumentUriUsingTree(treeUri, id), cursor.getString(2) ?: "")
            }
        }
        return null
    }

    private fun treeDocumentId(treeUri: Uri): String? =
        runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()

    private fun reasonFor(e: Exception): String = when {
        e is SecurityException -> "folder access was revoked"
        e.message?.contains("ENOSPC", true) == true ||
            e.message?.contains("No space", true) == true ->
            "no space left on the chosen folder"
        else -> e.message ?: e.javaClass.simpleName
    }
}

/**
 * Readable folder name from a SAF tree document id: `primary:Documents/Media`
 * shows as `Documents/Media`, a bare volume id as itself.
 */
fun labelForDocumentId(documentId: String): String {
    val path = documentId.substringAfter(':', documentId).trim('/')
    return path.ifEmpty { "Chosen folder" }
}

/**
 * Select MediaStore candidate IDs owned by [packageName] (so re-downloads update
 * our own row rather than tripping over unowned legacy rows and minting "(1)" copies).
 */
internal fun prioritizeMediaStoreIds(
    candidates: List<Pair<Long, String?>>,
    packageName: String,
): List<Long> = candidates.filter { (_, owner) -> owner == packageName }.map { (id, _) -> id }

/** MIME for a document we are about to create; providers want a type, not a guess free-for-all. */
fun mimeFor(name: String): String {
    val ext = name.substringAfterLast('.', "").lowercase(java.util.Locale.US)
    if (ext.isNotEmpty()) {
        runCatching { android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }
    }
    return java.net.URLConnection.guessContentTypeFromName(name) ?: "application/octet-stream"
}

```
`app/src/main/java/dev/dualnet/core/storage/PublishPlan.kt`:

```kt
package dev.dualnet.core.storage

import java.io.File

/** How one payload should land in the chosen folder: reuse the exact-name document or create it. */
data class PublishPlan(
    val targetName: String,
    val reuseExisting: Boolean,
)

object PublishPlanResolver {
    /**
     * Exact-match (case-sensitive) resolution of [desiredName] against the names
     * already present. A numbered duplicate such as `"report (1).pdf"` never
     * counts as a match for `"report.pdf"`: the caller creates `report.pdf`
     * itself rather than truncating the duplicate MediaProvider made earlier.
     */
    fun resolve(existingNames: Collection<String>, desiredName: String): PublishPlan {
        val target = sanitizeName(desiredName)
        return PublishPlan(targetName = target, reuseExisting = target in existingNames)
    }
}

/**
 * Names SAF/DocumentsProvider reject or mishandle (`/ \ : * ? " < > |` and
 * control characters) become `_`. `"."`/`".."` and empty results fall back to
 * `"download"` so a publish never targets a traversal or empty name.
 */
fun sanitizeName(raw: String): String {
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        if (ch.code < 0x20 || ch.code == 0x7F || ch in "/\\:*?\"<>|") {
            sb.append('_')
        } else {
            sb.append(ch)
        }
    }
    val cleaned = sb.toString().trim()
    return if (cleaned.isEmpty() || cleaned == "." || cleaned == "..") "download" else cleaned
}

/**
 * One entry of a payload walk. [sourcePath] is where the bytes actually live on
 * disk (raw, unsanitised) and [targetPath] is what to create in the chosen
 * folder (sanitised). They differ whenever a torrent name contains a character
 * SAF rejects, and conflating them makes the copier read a file that does not
 * exist. Both use `/` separators.
 */
data class WalkEntry(
    val sourcePath: String,
    val targetPath: String,
    val isDirectory: Boolean,
)

/**
 * Walk order for a payload with the root's own entry excluded, so a copier is a
 * flat loop. A single file yields one non-directory entry. Within each
 * directory, files come before subdirectories (each followed by its own
 * contents), names sorted — deterministic on every platform and parents always
 * precede their children.
 */
fun walkEntries(source: File): List<WalkEntry> {
    if (!source.isDirectory) {
        val name = source.name
        return listOf(WalkEntry(name, sanitizeName(name), false))
    }
    val out = mutableListOf<WalkEntry>()
    fun walk(dir: File, sourcePrefix: String, targetPrefix: String) {
        val children = dir.listFiles()?.sortedBy { it.name } ?: return
        for (child in children.filter { !it.isDirectory }) {
            out += WalkEntry(
                "$sourcePrefix${child.name}",
                "$targetPrefix${sanitizeName(child.name)}",
                false,
            )
        }
        for (child in children.filter { it.isDirectory }) {
            val sourceRel = "$sourcePrefix${child.name}"
            val targetRel = "$targetPrefix${sanitizeName(child.name)}"
            out += WalkEntry(sourceRel, targetRel, true)
            walk(child, "$sourceRel/", "$targetRel/")
        }
    }
    walk(source, "", "")
    return out
}

/** Target-side projection of [walkEntries]: `(sanitised path, isDirectory)`. */
fun relativePaths(source: File): List<Pair<String, Boolean>> =
    walkEntries(source).map { it.targetPath to it.isDirectory }

/**
 * A sibling document name derived from [name], e.g. `report.dualnet-part.pdf`.
 *
 * Only the last extension is kept at the end so a provider still infers the
 * type; a name with no extension (`Makefile`) or a leading dot (`.hidden`) just
 * gains the suffix. The result is sanitised, so a hostile torrent name cannot
 * smuggle a separator into the temp/backup document.
 */
fun siblingName(name: String, suffix: String): String {
    val clean = sanitizeName(name)
    val dot = clean.lastIndexOf('.')
    return if (dot > 0 && dot < clean.length - 1) {
        "${clean.substring(0, dot)}.$suffix${clean.substring(dot)}"
    } else {
        "$clean.$suffix"
    }
}

/**
 * Target paths produced by more than one entry, sorted.
 *
 * Sanitising is not injective: `a:b.txt` and `a?b.txt` both become `a_b.txt`,
 * and a file `Subs` plus a directory `S?bs` can collide too. Copying both would
 * have the second silently overwrite the first, so the caller refuses the
 * publish instead. Path comparison is case-sensitive, matching how providers
 * are queried by display name.
 */
fun targetCollisions(entries: List<WalkEntry>): List<String> =
    entries.groupBy { it.targetPath }
        .filterValues { it.size > 1 }
        .keys
        .sorted()

```
`app/src/main/java/dev/dualnet/engine/BlockQueue.kt`:

```kt
package dev.dualnet.engine

import dev.dualnet.core.network.Transport
import java.util.ArrayDeque
import java.util.concurrent.atomic.AtomicLong

enum class LeaseKind { PRIMARY, GAP, SPLIT, HEDGE }

/** Contiguous written interval [start, endExclusive) inside a block ahead of its frontier. */
data class Segment(val start: Long, val endExclusive: Long)

/**
 * Active byte-range lease [startOffset, endLimit) for one worker stream.
 * [endLimit] may be pulled forward atomically when a dynamic tail split steals the back half.
 */
class WorkLease(
    val block: Block,
    val kind: LeaseKind,
    val startOffset: Long,
    initialEndExclusive: Long,
    val transport: Transport,
    val startedAtMs: Long,
) {
    val endLimit = AtomicLong(initialEndExclusive)
    @Volatile var writePos: Long = startOffset
}

/**
 * Shared, thread-safe chunk queue for the bonded download (pure, JVM-testable).
 *
 * Coordinates across all per-network workers:
 *  - atomic poll-and-claim (zero poll/claim gap),
 *  - transport avoidance when a block just failed with 0 bytes on a path,
 *  - monotonic per-block in-memory frontier so retries/stall-refreshes resume
 *    from bytes already written instead of re-fetching the whole block,
 *  - idempotent completion,
 *  - gated tail hedging with block age/progress awareness.
 */
class BlockQueue(blocks: List<Block>) {

    private val lock = Object()
    private val allBlocks: List<Block> = blocks.sortedBy { it.start }
    private val queue = ArrayDeque<Block>(allBlocks)
    private val queuedIds = HashSet<Int>(allBlocks.size).apply {
        allBlocks.forEach { add(it.index) }
    }
    private val attempts = HashMap<Int, Int>()
    private val totalFailures = HashMap<Int, Int>()
    private val inFlight = HashMap<Int, Int>()
    private val inFlightStartMs = HashMap<Int, Long>()
    private val completed = HashSet<Int>()
    private val hedged = HashSet<Int>()
    private val frontiers = HashMap<Int, Long>().apply {
        allBlocks.forEach { put(it.index, it.start) }
    }
    private val avoidTransport = HashMap<Int, Transport>()
    private val activeLeases = HashMap<Int, MutableList<WorkLease>>()
    private val aheadSegments = HashMap<Int, MutableList<Segment>>()

    fun poll(): Block? = synchronized(lock) {
        val block = queue.pollFirst() ?: return null
        queuedIds.remove(block.index)
        block
    }

    /**
     * Atomically poll the next uncompleted block and claim an in-flight slot for it.
     * When [preferAvoid] is true, blocks that just failed with 0 bytes on [transport]
     * are skipped if another non-avoided block is waiting.
     */
    fun pollAndClaim(
        transport: Transport,
        preferAvoid: Boolean,
        nowMs: Long = 0L,
    ): Block? = synchronized(lock) {
        while (queue.isNotEmpty()) {
            val picked = if (preferAvoid) {
                queue.firstOrNull { avoidTransport[it.index] != transport }
                    ?: queue.firstOrNull()
            } else {
                queue.firstOrNull()
            } ?: return null

            queue.remove(picked)
            queuedIds.remove(picked.index)
            if (completed.contains(picked.index)) continue

            inFlight[picked.index] = (inFlight[picked.index] ?: 0) + 1
            inFlightStartMs.putIfAbsent(picked.index, nowMs)
            return picked
        }
        return null
    }

    fun requeue(block: Block) = synchronized(lock) {
        if (!completed.contains(block.index) && queuedIds.add(block.index)) {
            queue.addLast(block)
            lock.notifyAll()
        }
    }

    fun isEmpty(): Boolean = synchronized(lock) { queue.isEmpty() }

    fun queuedCount(): Int = synchronized(lock) { queue.size }

    fun claim(block: Block, nowMs: Long = 0L) = synchronized(lock) {
        inFlight[block.index] = (inFlight[block.index] ?: 0) + 1
        inFlightStartMs.putIfAbsent(block.index, nowMs)
    }

    fun release(block: Block) = synchronized(lock) {
        val next = (inFlight[block.index] ?: 0) - 1
        if (next <= 0) {
            inFlight.remove(block.index)
            inFlightStartMs.remove(block.index)
        } else {
            inFlight[block.index] = next
        }
        lock.notifyAll()
    }

    fun inFlightCount(): Int = synchronized(lock) { inFlight.values.sum() }

    fun hasWork(): Boolean = synchronized(lock) {
        queue.isNotEmpty() || inFlight.values.any { it > 0 }
    }

    fun isCompleted(block: Block): Boolean = synchronized(lock) { completed.contains(block.index) }

    /** @return true when this call completed the block (false if a hedge won). */
    fun markCompleted(block: Block): Boolean = synchronized(lock) {
        val added = completed.add(block.index)
        if (added) {
            avoidTransport.remove(block.index)
            aheadSegments.remove(block.index)
            frontiers[block.index] = block.endExclusive
            if (queuedIds.remove(block.index)) {
                queue.removeIf { it.index == block.index }
            }
            lock.notifyAll()
        }
        added
    }

    fun frontier(block: Block): Long = synchronized(lock) {
        frontiers[block.index] ?: block.start
    }

    /** Advance monotonic byte frontier when contiguous bytes from [writeStart]..[writeEnd] are written. */
    fun advanceFrontier(block: Block, writeStart: Long, writeEnd: Long) = synchronized(lock) {
        val cur = frontiers[block.index] ?: block.start
        if (writeStart <= cur && writeEnd > cur) {
            frontiers[block.index] = minOf(writeEnd, block.endExclusive)
            joinAheadLocked(block)
        }
    }

    /**
     * Claim work following Plexo's scheduler priority:
     * 1. Waiting primary block from [queue] (`[frontier, nextBoundary)`).
     * 2. Uncovered intermediate gap inside an in-flight block.
     * 3. Dynamic tail split: halve the longest active non-hedged lease's remaining range.
     * 4. Gated tail hedge if remaining bytes are below the split threshold.
     */
    fun claimWork(
        transport: Transport,
        preferAvoid: Boolean,
        nowMs: Long,
        minSplitBytes: Long = 256L * 1024L,
        maxHedgeInFlight: Int = 2,
        hedgeMinAgeMs: Long = 2_000L,
        hedgeMinRemainingBytes: Long = 256L * 1024L,
        hasQuietOther: Boolean = false,
    ): WorkLease? = synchronized(lock) {
        // 1. Waiting blocks.
        while (queue.isNotEmpty()) {
            val picked = if (preferAvoid) {
                queue.firstOrNull { avoidTransport[it.index] != transport }
                    ?: queue.firstOrNull()
            } else {
                queue.firstOrNull()
            } ?: break
            queue.remove(picked)
            queuedIds.remove(picked.index)
            if (completed.contains(picked.index)) continue

            val f = frontiers[picked.index] ?: picked.start
            joinAheadLocked(picked)
            val start = frontiers[picked.index] ?: f
            val end = nextBoundaryLocked(picked, start)
            if (end <= start) {
                // Frontier is already covered by an active lease or awaiting markCompleted().
                continue
            }
            val lease = WorkLease(picked, LeaseKind.PRIMARY, start, end, transport, nowMs)
            registerLeaseLocked(lease, nowMs)
            return lease
        }

        // 2. Uncovered gaps ahead of the frontier in active/partial blocks.
        for (block in allBlocks) {
            if (completed.contains(block.index)) continue
            if (preferAvoid && avoidTransport[block.index] == transport) continue
            val gap = firstGapLocked(block) ?: continue
            val lease = WorkLease(block, LeaseKind.GAP, gap.start, gap.endExclusive, transport, nowMs)
            registerLeaseLocked(lease, nowMs)
            return lease
        }

        // 3. Dynamic tail splitting: halve the lease with the most remaining bytes.
        val minRemainingForSplit = 2L * minSplitBytes + 128L * 1024L
        var bestLease: WorkLease? = null
        var bestRemaining = minRemainingForSplit - 1
        var bestEnd = 0L
        var bestMid = 0L
        for (block in allBlocks) {
            if (completed.contains(block.index)) continue
            if (preferAvoid && avoidTransport[block.index] == transport) continue
            val leases = activeLeases[block.index] ?: continue
            if (leases.any { it.kind == LeaseKind.HEDGE }) continue
            for (candidate in leases) {
                val curEnd = candidate.endLimit.get()
                val reached = maxOf(candidate.writePos, candidate.startOffset)
                val remaining = curEnd - reached
                if (remaining > bestRemaining) {
                    val mid = reached + remaining / 2L
                    if (mid > reached + minSplitBytes && curEnd - mid >= minSplitBytes) {
                        bestLease = candidate
                        bestRemaining = remaining
                        bestEnd = curEnd
                        bestMid = mid
                    }
                }
            }
        }
        if (bestLease != null && bestLease.endLimit.compareAndSet(bestEnd, bestMid)) {
            val lease = WorkLease(bestLease.block, LeaseKind.SPLIT, bestMid, bestEnd, transport, nowMs)
            registerLeaseLocked(lease, nowMs)
            return lease
        }

        // 4. Gated tail hedge fallback when remaining bytes are too small to split or stalled.
        if (inFlight.values.sum() <= maxHedgeInFlight) {
            for (block in allBlocks) {
                if (completed.contains(block.index)) continue
                if ((inFlight[block.index] ?: 0) <= 0) continue
                if (preferAvoid && avoidTransport[block.index] == transport) continue
                val started = inFlightStartMs[block.index] ?: 0L
                val minAge = if (hasQuietOther) 0L else hedgeMinAgeMs
                val minRem = if (hasQuietOther) 0L else hedgeMinRemainingBytes
                if (minAge > 0L && nowMs - started < minAge) continue
                val start = frontiers[block.index] ?: block.start
                val end = nextBoundaryLocked(block, start, stopIfCovered = false)
                if (end - start < minRem) continue
                if (hedged.add(block.index)) {
                    val lease = WorkLease(block, LeaseKind.HEDGE, start, end, transport, nowMs)
                    registerLeaseLocked(lease, nowMs)
                    return lease
                }
            }
        }
        return null
    }

    /** Record written bytes for [lease], advancing frontier if contiguous from it. */
    fun recordLeaseWrite(lease: WorkLease, writeStart: Long, writeEnd: Long) = synchronized(lock) {
        if (writeEnd > lease.writePos) lease.writePos = writeEnd
        if (lease.kind == LeaseKind.PRIMARY || lease.kind == LeaseKind.HEDGE) {
            val cur = frontiers[lease.block.index] ?: lease.block.start
            if (writeStart <= cur && writeEnd > cur) {
                frontiers[lease.block.index] = minOf(writeEnd, lease.block.endExclusive)
                joinAheadLocked(lease.block)
            }
        }
    }

    /**
     * Commit finished or partial interval `[lease.startOffset, writtenEnd)` and join contiguous
     * segments into [frontiers]. Returns true iff the entire block has now reached `endExclusive`.
     */
    fun finishSegment(lease: WorkLease, writtenEnd: Long): Boolean = synchronized(lock) {
        val block = lease.block
        if (completed.contains(block.index)) return@synchronized true
        val clampedEnd = minOf(writtenEnd, block.endExclusive)
        if (clampedEnd > lease.startOffset) {
            val cur = frontiers[block.index] ?: block.start
            if (lease.startOffset <= cur) {
                if (clampedEnd > cur) {
                    frontiers[block.index] = clampedEnd
                }
            } else {
                addAheadSegmentLocked(block.index, Segment(lease.startOffset, clampedEnd))
            }
        }
        joinAheadLocked(block)
        (frontiers[block.index] ?: block.start) >= block.endExclusive
    }

    /** Release [lease] and requeue [lease.block] if frontier work remains uncovered. */
    fun releaseLease(lease: WorkLease, requeueIfUncovered: Boolean = true) = synchronized(lock) {
        val block = lease.block
        activeLeases[block.index]?.let { list ->
            list.remove(lease)
            if (list.isEmpty()) activeLeases.remove(block.index)
        }
        val next = (inFlight[block.index] ?: 0) - 1
        if (next <= 0) {
            inFlight.remove(block.index)
            inFlightStartMs.remove(block.index)
        } else {
            inFlight[block.index] = next
        }
        if (requeueIfUncovered && !completed.contains(block.index)) {
            val f = frontiers[block.index] ?: block.start
            val frontierCovered = activeLeases[block.index]?.any {
                it.startOffset <= f && it.endLimit.get() > f
            } == true
            if (f < block.endExclusive && !frontierCovered && queuedIds.add(block.index)) {
                queue.addLast(block)
            }
        }
        lock.notifyAll()
    }

    private fun registerLeaseLocked(lease: WorkLease, nowMs: Long) {
        val idx = lease.block.index
        inFlight[idx] = (inFlight[idx] ?: 0) + 1
        inFlightStartMs.putIfAbsent(idx, nowMs)
        activeLeases.getOrPut(idx) { mutableListOf() }.add(lease)
    }

    private fun addAheadSegmentLocked(blockIndex: Int, seg: Segment) {
        if (seg.endExclusive <= seg.start) return
        val list = aheadSegments.getOrPut(blockIndex) { mutableListOf() }
        list.add(seg)
        list.sortBy { it.start }
        val merged = mutableListOf<Segment>()
        for (item in list) {
            val prev = merged.lastOrNull()
            if (prev == null || item.start > prev.endExclusive) {
                merged.add(item)
            } else {
                merged[merged.lastIndex] = Segment(prev.start, maxOf(prev.endExclusive, item.endExclusive))
            }
        }
        list.clear()
        list.addAll(merged)
    }

    private fun joinAheadLocked(block: Block) {
        val segs = aheadSegments[block.index] ?: return
        var f = frontiers[block.index] ?: block.start
        segs.sortBy { it.start }
        val iter = segs.iterator()
        while (iter.hasNext()) {
            val s = iter.next()
            if (s.start > f) break
            if (s.endExclusive > f) f = minOf(s.endExclusive, block.endExclusive)
            iter.remove()
        }
        frontiers[block.index] = f
        if (segs.isEmpty()) aheadSegments.remove(block.index)
    }

    private fun nextBoundaryLocked(block: Block, from: Long, stopIfCovered: Boolean = true): Long {
        var end = block.endExclusive
        aheadSegments[block.index]?.forEach { seg ->
            if (seg.start > from && seg.start < end) end = seg.start
        }
        activeLeases[block.index]?.forEach { lease ->
            val leaseEnd = lease.endLimit.get()
            if (stopIfCovered && lease.startOffset <= from && leaseEnd > from) return from
            if (lease.startOffset > from && lease.startOffset < end) end = lease.startOffset
        }
        return end
    }

    private fun firstGapLocked(block: Block): Segment? {
        val f = frontiers[block.index] ?: block.start
        if (f >= block.endExclusive) return null
        val covered = mutableListOf<Segment>()
        covered += Segment(block.start, f)
        aheadSegments[block.index]?.let { covered.addAll(it) }
        activeLeases[block.index]?.forEach { lease ->
            val end = lease.endLimit.get()
            if (end > lease.startOffset) covered += Segment(lease.startOffset, end)
        }
        covered.sortBy { it.start }
        var reach = block.start
        for (seg in covered) {
            if (seg.start > reach) {
                return Segment(reach, minOf(seg.start, block.endExclusive))
            }
            if (seg.endExclusive > reach) reach = minOf(seg.endExclusive, block.endExclusive)
        }
        return if (reach < block.endExclusive) Segment(reach, block.endExclusive) else null
    }

    fun markFailedOn(block: Block, transport: Transport) = synchronized(lock) {
        avoidTransport[block.index] = transport
    }

    fun clearFailedOn(block: Block) = synchronized(lock) {
        avoidTransport.remove(block.index)
    }

    fun attemptCount(block: Block): Int = synchronized(lock) { attempts[block.index] ?: 0 }

    fun totalFailureCount(block: Block): Int = synchronized(lock) { totalFailures[block.index] ?: 0 }

    fun resetConsecutiveAttempts(block: Block) = synchronized(lock) {
        attempts.remove(block.index)
    }

    fun recordAttempt(block: Block): Int = synchronized(lock) {
        val next = (attempts[block.index] ?: 0) + 1
        attempts[block.index] = next
        totalFailures[block.index] = (totalFailures[block.index] ?: 0) + 1
        next
    }

    /**
     * Tail hedging: when the queue is drained and at most [maxInFlight] blocks are
     * still in flight, let an idle path fetch a duplicate of one of them.
     */
    fun claimHedge(excludeIndex: Int = -1, maxInFlight: Int = 2): Block? =
        claimHedge(excludeIndex, maxInFlight, nowMs = Long.MAX_VALUE, minAgeMs = 0L, minRemainingBytes = 0L)

    /**
     * Gated tail hedge: skips blocks too young or nearly finished so normal fast
     * tails don't waste duplicate bytes, while stalled tails get rescued promptly.
     */
    fun claimHedge(
        excludeIndex: Int = -1,
        maxInFlight: Int = 2,
        nowMs: Long,
        minAgeMs: Long,
        minRemainingBytes: Long,
        transport: Transport? = null,
        preferAvoid: Boolean = false,
    ): Block? = synchronized(lock) {
        if (queue.isNotEmpty()) return null
        if (inFlight.values.sum() > maxInFlight) return null
        for (block in allBlocks) {
            if (block.index == excludeIndex) continue
            if (completed.contains(block.index)) continue
            if ((inFlight[block.index] ?: 0) <= 0) continue
            if (preferAvoid && transport != null && avoidTransport[block.index] == transport) continue
            val started = inFlightStartMs[block.index] ?: 0L
            if (minAgeMs > 0L && nowMs - started < minAgeMs) continue
            val remaining = block.endExclusive - (frontiers[block.index] ?: block.start)
            if (remaining < minRemainingBytes) continue
            if (hedged.add(block.index)) {
                inFlight[block.index] = (inFlight[block.index] ?: 0) + 1
                return block
            }
        }
        return null
    }

    /** Wait up to [timeoutMs] for queue work, completion, or [wakeup] notification. */
    fun awaitWork(timeoutMs: Long) = synchronized(lock) {
        runCatching { lock.wait(timeoutMs.coerceAtLeast(1L)) }
    }

    fun wakeup() = synchronized(lock) {
        lock.notifyAll()
    }
}

```
`app/src/main/java/dev/dualnet/engine/ChunkPlan.kt`:

```kt
package dev.dualnet.engine

import kotlin.math.ceil

/** One byte range of the file, [start, endExclusive). */
data class Block(val index: Int, val start: Long, val endExclusive: Long) {
    val size: Long get() = endExclusive - start
}

/** Pure chunk planning (Plexo formula, mobile-clamped). JVM-testable. */
object ChunkPlanner {

    const val MIN_BLOCK_BYTES = 1L * 1024 * 1024
    const val MAX_BLOCK_BYTES = 8L * 1024 * 1024

    /**
     * blockSize = clamp(ceil(total / (networks * streams * 2)), min(1MiB,max), max 8MiB).
     * For tiny files this yields 1 MiB blocks; caller handles total <= 0 by
     * single-stream fallback (no plan).
     */
    fun blockSize(totalBytes: Long, networkCount: Int, streamsPerNetwork: Int): Long {
        require(totalBytes > 0) { "totalBytes must be > 0" }
        val divisor = (maxOf(1, networkCount) * maxOf(1, streamsPerNetwork) * 2).toDouble()
        val raw = ceil(totalBytes / divisor).toLong()
        return raw.coerceIn(minOf(MIN_BLOCK_BYTES, MAX_BLOCK_BYTES), MAX_BLOCK_BYTES)
    }

    /**
     * Adaptive worker budget for low-core devices: each worker is a thread
     * doing TLS parsing + disk writes, so oversubscribing a small CPU only
     * adds context switches. The network is the real bottleneck, so bonding
     * still works with a few streams: at least [requested] is kept when the
     * device has cores to spare; 1-core devices get <= 2 per network and a
     * total budget of networkCount * 2.
     */
    fun streamsPerNetwork(cores: Int, networkCount: Int, requested: Int): Int {
        require(cores >= 1) { "cores must be >= 1" }
        require(networkCount >= 1) { "networkCount must be >= 1" }
        require(requested >= 1) { "requested must be >= 1" }
        val totalBudget = when {
            cores >= 4 -> requested * networkCount
            cores >= 2 -> networkCount * 3
            else -> networkCount * 2
        }
        return maxOf(1, minOf(requested, totalBudget / networkCount))
    }

    fun plan(totalBytes: Long, blockSize: Long): List<Block> {
        require(totalBytes > 0) { "totalBytes must be > 0" }
        require(blockSize > 0) { "blockSize must be > 0" }
        val blocks = mutableListOf<Block>()
        var start = 0L
        var index = 0
        while (start < totalBytes) {
            val end = minOf(start + blockSize, totalBytes)
            blocks += Block(index, start, end)
            start = end
            index++
        }
        return blocks
    }

    /** Parse Content-Range total from e.g. "bytes 0-1023/10485760" or the star-slash-zero form. Returns null when absent or non-numeric. */
    fun parseContentRangeTotal(header: String?): Long? {
        if (header.isNullOrBlank()) return null
        val slash = header.lastIndexOf('/')
        if (slash < 0 || slash == header.lastIndex) return null
        return header.substring(slash + 1).trim().toLongOrNull()
    }

    /** Parse first range start from Content-Range, e.g. "bytes 0-1023/100" -> 0. */
    fun parseContentRangeStart(header: String?): Long? {
        if (header.isNullOrBlank()) return null
        val unitEnd = header.indexOf(' ')
        if (unitEnd < 0) return null
        val range = header.substring(unitEnd + 1).substringBefore('/')
        return range.substringBefore('-').trim().toLongOrNull()
    }
}

```
`app/src/main/java/dev/dualnet/engine/DownloadBackend.kt`:

```kt
package dev.dualnet.engine

import java.io.File

/**
 * Control surface shared by the two download backends:
 *  - [DownloadEngine]: direct HTTP(S) links, Range chunks bonded over Wi-Fi + cellular
 *  - [TorrentEngine]: BitTorrent (magnet links)
 *
 * Both run blocking work on the service thread and report through
 * [DownloadRequest.onProgress]; pause/cancel are safe to call from any thread.
 */
interface DownloadBackend {
    /** Stop at the next safe point, keeping partial data + resume state. */
    fun pause()

    /** Stop and mark the download cancelled (partial data is kept for discard()). */
    fun cancel()

    /** Remove staged/partial data for [destFile] (after cancel or a failed start). */
    fun discard(destFile: File)
}

```
`app/src/main/java/dev/dualnet/engine/DownloadEngine.kt`:

```kt
package dev.dualnet.engine

import android.content.Context
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import dev.dualnet.core.http.PerNetworkClientFactory
import dev.dualnet.core.http.handleId
import dev.dualnet.core.network.HeldNetwork
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.network.Transport
import dev.dualnet.core.storage.DownloadFolder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Call
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

private enum class StopMode { NONE, PAUSE, CANCEL }

private class HttpStatusException(val code: Int, val retryAfterMs: Long) : IOException("HTTP $code")

private class FatalDownloadException(message: String) : IOException(message)

/**
 * Single-file bonded download engine (003): per-network Range check and
 * agreement, shared chunk queue over per-network worker threads,
 * positional writes, manifest-per-block resume, pause/cancel, publish.
 * Blocking API (call from a background thread / service).
 */
class DownloadEngine(
    private val context: Context,
    private val registry: NetworkRegistry,
) : DownloadBackend {

    companion object {
        const val ACQUIRE_TIMEOUT_MS = 30_000L
        const val CELLULAR_ACQUIRE_TIMEOUT_MS = 30_000L

        /** Grace wait for the second transport once the first is already held. */
        private const val SECONDARY_GRACE_MS = 2_000L
        /** Grace wait for a slower sibling probe once another path proved range-capable. */
        private const val PROBE_SECONDARY_GRACE_MS = 3_000L
        const val MAX_BLOCK_RETRIES = 8
        private const val MAX_TOTAL_BLOCK_FAILURES = 24
        private const val MIN_PROGRESS_RESET_BYTES = 64L * 1024L
        private const val RATE_LIMIT_HOLD_MS = 2_000L

        /**
         * One process-lifetime daemon thread drives progress ticks for every
         * download, instead of a sleeping thread per download.
         */
        private val tickerExecutor: ScheduledExecutorService =
            Executors.newSingleThreadScheduledExecutor { r ->
                Thread(r, "dualnet-engine-ticker").apply { isDaemon = true }
            }

        private const val WORKER_STACK_BYTES = 512L * 1024L
        private const val TAG = "DualNetEngine"
        private const val INITIAL_STREAMS = 2
        private const val GOVERNOR_INTERVAL_MS = 2_000L
        private const val STALL_WINDOWS = 4
        private const val GLOBAL_QUIET_WINDOWS = 20
        private const val HEDGE_MIN_AGE_MS = 2_000L
        private const val HEDGE_MIN_REMAINING_BYTES = 256L * 1024L
        private const val SINGLE_STREAM_CALL_STALL_MS = 10_000L
        private const val SLOW_WARMUP_MS = 5_000L
        private const val SLOW_FOR_MS = 4_000L
        private const val SLOW_RATIO = 0.10
        private const val MAX_REFRESHES_PER_BLOCK = 2
        private const val SERVER_BUSY_PATIENT_MS = 60_000L
        private const val MIN_SPLIT_BYTES = 256L * 1024L

        fun discardFiles(destFile: File) {
            File(destFile.parentFile, destFile.name + ".download").delete()
            File(destFile.parentFile, destFile.name + ".manifest").delete()
            File(destFile.parentFile, destFile.name + ".manifest.tmp").delete()
        }
    }

    private class TrackedCall(
        val transport: Transport,
        val blockIndex: Int,
        val startedAtMs: Long,
        @Volatile var lastProgressMs: Long,
    ) {
        val totalBytes = AtomicLong(0L)
        @Volatile var lastWindowBytes: Long = 0L
        @Volatile var inDiskWrite: Boolean = false
        @Volatile var slowSinceMs: Long = 0L
    }

    @Volatile private var stopMode = StopMode.NONE
    private val activeCalls = CopyOnWriteArraySet<Call>()
    private val callsByTransport = ConcurrentHashMap<Transport, MutableSet<Call>>()
    private val callsByBlock = ConcurrentHashMap<Int, MutableSet<Call>>()
    private val callProgressAt = ConcurrentHashMap<Call, TrackedCall>()
    private val refreshedCalls = ConcurrentHashMap.newKeySet<Call>()
    private val stalledTransports = ConcurrentHashMap.newKeySet<Transport>()
    private val holdUntilByTransport = ConcurrentHashMap<Transport, AtomicLong>()
    private val rateLimitedTransports = ConcurrentHashMap.newKeySet<Transport>()
    private val recentSpeedsByTransport = ConcurrentHashMap<Transport, MutableList<Double>>()
    private val refreshesByBlock = ConcurrentHashMap<Int, AtomicInteger>()
    private val busySinceByBlock = ConcurrentHashMap<Int, Long>()
    private val rebindingTransports = ConcurrentHashMap.newKeySet<Transport>()
    private val retireLock = Any()

    override fun pause() {
        stopMode = StopMode.PAUSE
        activeCalls.forEach { runCatching { it.cancel() } }
    }

    override fun cancel() {
        stopMode = StopMode.CANCEL
        activeCalls.forEach { runCatching { it.cancel() } }
    }

    override fun discard(destFile: File) = discardFiles(destFile)

    fun download(request: DownloadRequest): DownloadResult {
        val sampler = ProgressSampler()
        return runBlocking {
            try {
                downloadInternal(request, sampler)
            } catch (_: CancellationException) {
                val state = if (stopMode == StopMode.CANCEL) DownloadState.CANCELLED else DownloadState.PAUSED
                val msg = if (state == DownloadState.CANCELLED) "cancelled" else null
                emitSnapshot(request, sampler, state, 0L, 0, 0, msg)
                resultFor(request, state, msg)
            } catch (e: Exception) {
                val msg = e.message ?: e.javaClass.simpleName
                emitSnapshot(request, sampler, DownloadState.FAILED, 0L, 0, 0, msg)
                DownloadResult(DownloadState.FAILED, stagingFile(request.destFile), 0L, stagedBytes(request.destFile), msg)
            }
        }
    }

    // ---------- orchestration ----------

    private suspend fun downloadInternal(
        request: DownloadRequest,
        sampler: ProgressSampler,
    ): DownloadResult {
        stopMode = StopMode.NONE
        val staging = stagingFile(request.destFile)
        val parsedUrl = request.url.toHttpUrlOrNull()
        if (parsedUrl == null || (parsedUrl.scheme != "http" && parsedUrl.scheme != "https")) {
            val reason = "invalid HTTP(S) URL"
            emitSnapshot(request, sampler, DownloadState.FAILED, 0L, 0, 0, reason)
            return DownloadResult(DownloadState.FAILED, staging, 0L, stagedBytes(request.destFile), reason)
        }
        request.destFile.parentFile?.mkdirs()

        var resolvedFileName: String? = null
        fun emit(state: DownloadState, total: Long, blocksDone: Int, blocksTotal: Int, error: String? = null) {
            emitSnapshot(request, sampler, state, total, blocksDone, blocksTotal, error, resolvedFileName)
        }

        emit(DownloadState.PROBING, 0L, 0, 0)
        val helds = acquireInitialTransports(request.allowCellular)
        try {
            if (stopMode != StopMode.NONE) {
                val s = if (stopMode == StopMode.CANCEL) DownloadState.CANCELLED else DownloadState.PAUSED
                val err = if (s == DownloadState.CANCELLED) "cancelled" else null
                emit(s, 0L, 0, 0, err)
                return resultFor(request, s, err)
            }
            if (helds.isEmpty()) {
                val reason = if (request.allowCellular) {
                    "no usable network: Wi-Fi and cellular both unavailable"
                } else {
                    "no usable network: Wi-Fi unavailable and cellular not allowed"
                }
                emit(DownloadState.FAILED, 0L, 0, 0, reason)
                return DownloadResult(DownloadState.FAILED, staging, 0L, 0L, reason)
            }

            // Per-network range check concurrently so a slow/dead radio cannot stall startup.
            val rangeChecks = probeTransports(helds, request.url)
            resolvedFileName = rangeChecks.values.firstNotNullOfOrNull { it.suggestedFileName }
            val zeroByteEntry = rangeChecks.entries.firstOrNull { it.value.zeroByteFile }
            if (zeroByteEntry != null) {
                staging.delete()
                staging.createNewFile()
                val publishName = resolvedFileName ?: request.destFile.name
                return when (val outcome = publish(request, staging, publishName)) {
                    is PublishOutcome.Failed -> {
                        val reason = "couldn't save to the chosen folder: ${outcome.reason}"
                        emit(DownloadState.FAILED, 0L, 0, 0, reason)
                        DownloadResult(DownloadState.FAILED, staging, 0L, 0L, reason)
                    }
                    is PublishOutcome.Published -> {
                        manifestFile(request.destFile).delete()
                        emit(DownloadState.COMPLETE, 0L, 0, 0, null)
                        DownloadResult(DownloadState.COMPLETE, outcome.file, 0L, 0L, null, outcome.uri)
                    }
                }
            }
            val rangeCapable = helds.filter { rangeChecks[it.transport]?.rangeCapable == true }
            if (rangeCapable.isEmpty()) {
                return singleStreamFallback(request, helds, rangeChecks, sampler, resolvedFileName)
            }
            val canonicalHeld = rangeCapable.firstOrNull { it.transport == Transport.WIFI } ?: rangeCapable.first()
            var canonical = rangeChecks.getValue(canonicalHeld.transport)
            val total = canonical.totalBytes ?: run {
                val reason = "range check gave no total size"
                emit(DownloadState.FAILED, 0L, 0, 0, reason)
                return DownloadResult(DownloadState.FAILED, staging, 0L, stagedBytes(request.destFile), reason)
            }
            // Plexo #156: detect hosts returning distinct ETags per byte range before chunking.
            if (canonical.etag != null && total > 2048L && hasPerRangeEtag(canonicalHeld, request.url, canonical.etag!!)) {
                Log.i(TAG, "per-range ETag detected on canonical ${canonicalHeld.transport}; ignoring ETag validator")
                canonical = canonical.copy(etag = null)
            }
            val acceptedEtags = ConcurrentHashMap.newKeySet<String>()
            HttpMeta.normalizeEtag(canonical.etag)?.let { acceptedEtags += it }

            val admitted = rangeCapable.filter { held ->
                val p = rangeChecks.getValue(held.transport)
                if (p.totalBytes != total) return@filter false
                if (canonical.etag == null) return@filter true
                if (HttpMeta.validatorsCompatible(canonical.etag, canonical.lastModified, p.etag, p.lastModified)) {
                    HttpMeta.normalizeEtag(p.etag)?.let { acceptedEtags += it }
                    true
                } else {
                    // Load-balanced nodes can present differing ETags for identical bytes.
                    val len = minOf(16_384L, total)
                    val a = fetchSampleBytes(canonicalHeld, request.url, 0L, len)
                    val b = fetchSampleBytes(held, request.url, 0L, len)
                    val same = a != null && b != null && a.contentEquals(b)
                    if (same) HttpMeta.normalizeEtag(p.etag)?.let { acceptedEtags += it }
                    same
                }
            }
            if (admitted.isEmpty()) {
                val reason = "no network agreed on size/ETag with the canonical range check"
                emit(DownloadState.FAILED, total, 0, 0, reason)
                return DownloadResult(DownloadState.FAILED, staging, total, stagedBytes(request.destFile), reason)
            }
            Log.i(
                TAG,
                "admitted=${admitted.map { it.transport }} canonical=${canonicalHeld.transport} total=$total",
            )
            if (admitted.size < helds.size) {
                emit(DownloadState.PROBING, total, 0, 0, "excluding disagreeing network(s)")
            }

            // Close any initially-acquired transport that wasn't admitted.
            helds.filter { it !in admitted }.forEach { it.close() }

            val desired = buildList {
                add(Transport.WIFI)
                if (request.allowCellular) add(Transport.CELLULAR)
            }
            val lateTransports = desired.filter { t -> admitted.none { it.transport == t } }
            return chunkedDownload(
                request, admitted, canonical, total, sampler, ::emit,
                lateTransports, acceptedEtags, resolvedFileName,
            )
        } finally {
            helds.forEach { it.close() }
        }
    }

    /**
     * Acquire Wi-Fi and (if allowed) cellular concurrently so a single active
     * transport starts in <= 2 s instead of blocking 30 s waiting on an
     * unused radio; any transport still missing joins later via [lateTransports].
     */
    private suspend fun acquireInitialTransports(allowCellular: Boolean): MutableList<HeldTransport> {
        val pairs = registry.acquireAvailable(
            allowCellular = allowCellular,
            wifiTimeoutMs = ACQUIRE_TIMEOUT_MS,
            cellTimeoutMs = CELLULAR_ACQUIRE_TIMEOUT_MS,
            secondaryGraceMs = SECONDARY_GRACE_MS,
        )
        return pairs.mapTo(mutableListOf()) { (transport, held) ->
            Log.i(TAG, "acquired $transport iface=${registry.entryFor(held.network)?.interfaceName}")
            heldTransport(held, transport)
        }
    }

    private suspend fun probeTransports(
        helds: List<HeldTransport>,
        url: String,
    ): Map<Transport, RangeCheckInfo> = coroutineScope {
        if (helds.size <= 1) {
            return@coroutineScope helds.associate { held ->
                held.transport to loggedRangeCheck(held, url, AtomicBoolean(false), null)
            }
        }
        val cancelFlags = ConcurrentHashMap<Transport, AtomicBoolean>()
        val probeCalls = ConcurrentHashMap<Transport, Call>()
        val jobs = helds.associate { held ->
            val aborted = AtomicBoolean(false)
            cancelFlags[held.transport] = aborted
            held to async(Dispatchers.IO) { loggedRangeCheck(held, url, aborted, probeCalls) }
        }
        val results = ConcurrentHashMap<Transport, RangeCheckInfo>()
        val pending = jobs.entries.toMutableList()
        var fastCapable = false
        while (pending.isNotEmpty()) {
            val winner = select<Map.Entry<HeldTransport, kotlinx.coroutines.Deferred<RangeCheckInfo>>> {
                pending.forEach { entry ->
                    entry.value.onAwait { entry }
                }
            }
            pending.remove(winner)
            val info = winner.value.await()
            results[winner.key.transport] = info
            if (info.rangeCapable) fastCapable = true
            if (fastCapable && pending.isNotEmpty()) {
                for (rem in pending) {
                    val delayed = withTimeoutOrNull(PROBE_SECONDARY_GRACE_MS) { rem.value.await() }
                    if (delayed != null) {
                        results[rem.key.transport] = delayed
                    } else {
                        cancelFlags[rem.key.transport]?.set(true)
                        probeCalls.remove(rem.key.transport)?.let { runCatching { it.cancel() } }
                        rem.value.cancel()
                        Log.i(TAG, "rangeCheck ${rem.key.transport} deferred to late-attach (probe > ${PROBE_SECONDARY_GRACE_MS}ms)")
                        results[rem.key.transport] = RangeCheckInfo(false, null, null, "probe timed out; deferred")
                    }
                }
                break
            }
        }
        results
    }

    private fun loggedRangeCheck(
        held: HeldTransport,
        url: String,
        aborted: AtomicBoolean,
        probeCalls: ConcurrentHashMap<Transport, Call>?,
    ): RangeCheckInfo {
        val info = rangeCheck(held, url, aborted, probeCalls)
        Log.i(
            TAG,
            "rangeCheck ${held.transport} iface=${registry.entryFor(held.network)?.interfaceName} " +
                "capable=${info.rangeCapable} total=${info.totalBytes} etag=${info.etag?.take(24)} " +
                "responded=${info.responded} error=${info.error}",
        )
        return info
    }

    private data class RangeCheckInfo(
        val rangeCapable: Boolean,
        val totalBytes: Long?,
        val etag: String?,
        val error: String?,
        val responded: Boolean = false,
        val suggestedFileName: String? = null,
        val lastModified: String? = null,
        val zeroByteFile: Boolean = false,
        val wholeFileOnly: Boolean = false,
    )

    private data class NetworkBinding(
        val held: HeldNetwork,
        val client: OkHttpClient,
    )

    private inner class HeldTransport(
        val transport: Transport,
        initialHeld: HeldNetwork,
        initialClient: OkHttpClient,
    ) {
        private val bindingRef = AtomicReference(NetworkBinding(initialHeld, initialClient))
        private val closed = AtomicBoolean(false)

        val network: android.net.Network get() = bindingRef.get().held.network
        val client: OkHttpClient get() = bindingRef.get().client

        fun swap(newHeld: HeldNetwork): Boolean {
            if (closed.get()) {
                runCatching { newHeld.close() }
                return false
            }
            val newClient = PerNetworkClientFactory.clientFor(
                newHeld.network, null, registry.interfaceResolver(newHeld.network),
            )
            val prev = bindingRef.getAndSet(NetworkBinding(newHeld, newClient))
            runCatching { prev.held.close() }
            PerNetworkClientFactory.shutdown(prev.client)
            return true
        }

        fun close() {
            if (closed.compareAndSet(false, true)) {
                val cur = bindingRef.get()
                runCatching { cur.held.close() }
                PerNetworkClientFactory.shutdown(cur.client)
            }
        }
    }

    private fun heldTransport(held: HeldNetwork, transportHint: Transport): HeldTransport {
        val transport = registry.entryFor(held.network)?.transport ?: transportHint
        val client = PerNetworkClientFactory.clientFor(
            held.network, null, registry.interfaceResolver(held.network),
        )
        return HeldTransport(transport, held, client)
    }

    /** Retry once on I/O failure (transient DNS/connect failures are common on cellular paths). */
    private fun rangeCheck(
        held: HeldTransport,
        url: String,
        aborted: AtomicBoolean = AtomicBoolean(false),
        probeCalls: ConcurrentHashMap<Transport, Call>? = null,
    ): RangeCheckInfo {
        var result = rangeCheckOnce(held, url, probeCalls)
        if (!result.responded && stopMode == StopMode.NONE && !aborted.get()) {
            if (!sleepInterruptible(1_000L) || aborted.get()) return result
            result = rangeCheckOnce(held, url, probeCalls)
        }
        return result
    }

    private fun hasPerRangeEtag(held: HeldTransport, url: String, initialZeroEtag: String): Boolean {
        val second = probeRangeEtag(held, url, "bytes=1024-2047") ?: return false
        if (HttpMeta.etagsCompatible(initialZeroEtag, second)) return false
        val repeatZero = probeRangeEtag(held, url, "bytes=0-1023") ?: return false
        return HttpMeta.isPerRangeEtag(initialZeroEtag, repeatZero, second)
    }

    private fun probeRangeEtag(held: HeldTransport, url: String, rangeHeader: String): String? {
        val request = Request.Builder().url(url).header("Range", rangeHeader).get().build()
        val call = held.client.newCall(request)
        activeCalls += call
        return try {
            call.execute().use { response ->
                if (response.code == 206) response.header("ETag") else null
            }
        } catch (_: IOException) {
            null
        } finally {
            activeCalls -= call
        }
    }

    private fun rangeCheckOnce(
        held: HeldTransport,
        url: String,
        probeCalls: ConcurrentHashMap<Transport, Call>? = null,
    ): RangeCheckInfo {
        val request = Request.Builder().url(url).header("Range", "bytes=0-1023").get().build()
        val call = held.client.newCall(request)
        activeCalls += call
        probeCalls?.put(held.transport, call)
        return try {
            call.execute().use { response ->
                val etag = response.header("ETag")
                val lastMod = response.header("Last-Modified")
                val suggestedName = HttpMeta.parseContentDispositionFilename(response.header("Content-Disposition"))
                when {
                    response.code == 206 -> {
                        val cr = HttpMeta.parseContentRange(response.header("Content-Range"))
                        val bodyLen = response.body.contentLength()
                        val servesOnlyProbe = cr != null &&
                            cr.start == 0L &&
                            (cr.end <= 1023L || bodyLen == 1024L)
                        val total = cr?.total?.takeIf { it > 0L }
                        RangeCheckInfo(
                            rangeCapable = servesOnlyProbe && total != null,
                            totalBytes = total,
                            etag = etag,
                            error = if (servesOnlyProbe && total != null) null
                            else "bad Content-Range: ${response.header("Content-Range")}",
                            responded = true,
                            suggestedFileName = suggestedName,
                            lastModified = lastMod,
                        )
                    }
                    response.code == 416 && HttpMeta.isZeroByteContentRange(response.header("Content-Range")) -> {
                        RangeCheckInfo(
                            rangeCapable = false,
                            totalBytes = 0L,
                            etag = etag,
                            error = null,
                            responded = true,
                            suggestedFileName = suggestedName,
                            lastModified = lastMod,
                            zeroByteFile = true,
                        )
                    }
                    response.code == 403 -> {
                        // Plexo #131: some servers refuse Range with 403 while serving whole-file 200.
                        wholeFileProbeOnce(held, url, probeCalls) ?: RangeCheckInfo(
                            rangeCapable = false,
                            totalBytes = null,
                            etag = etag,
                            error = "HTTP 403 (not a range response)",
                            responded = true,
                            suggestedFileName = suggestedName,
                            lastModified = lastMod,
                        )
                    }
                    else -> {
                        RangeCheckInfo(
                            rangeCapable = false,
                            totalBytes = response.body.contentLength().takeIf { it >= 0L },
                            etag = etag,
                            error = "HTTP ${response.code} (not a range response)",
                            responded = true,
                            suggestedFileName = suggestedName,
                            lastModified = lastMod,
                        )
                    }
                }
            }
        } catch (e: IOException) {
            RangeCheckInfo(false, null, null, e.message)
        } finally {
            probeCalls?.remove(held.transport, call)
            activeCalls -= call
        }
    }

    private fun wholeFileProbeOnce(
        held: HeldTransport,
        url: String,
        probeCalls: ConcurrentHashMap<Transport, Call>?,
    ): RangeCheckInfo? {
        val request = Request.Builder().url(url).get().build()
        val call = held.client.newCall(request)
        activeCalls += call
        probeCalls?.put(held.transport, call)
        return try {
            call.execute().use { response ->
                if (!response.isSuccessful) return null
                RangeCheckInfo(
                    rangeCapable = false,
                    totalBytes = response.body.contentLength().takeIf { it >= 0L },
                    etag = response.header("ETag"),
                    error = null,
                    responded = true,
                    suggestedFileName = HttpMeta.parseContentDispositionFilename(response.header("Content-Disposition")),
                    lastModified = response.header("Last-Modified"),
                    wholeFileOnly = true,
                )
            }
        } catch (_: IOException) {
            null
        } finally {
            probeCalls?.remove(held.transport, call)
            activeCalls -= call
        }
    }

    // ---------- chunked path ----------

    private fun chunkedDownload(
        request: DownloadRequest,
        admitted: List<HeldTransport>,
        canonical: RangeCheckInfo,
        total: Long,
        sampler: ProgressSampler,
        emit: (DownloadState, Long, Int, Int, String?) -> Unit,
        lateTransports: List<Transport>,
        acceptedEtags: MutableSet<String>,
        resolvedFileName: String?,
    ): DownloadResult {
        val staging = stagingFile(request.destFile)
        val manifestPath = manifestFile(request.destFile)
        val streamsPerNetwork = ChunkPlanner.streamsPerNetwork(
            Runtime.getRuntime().availableProcessors(), admitted.size, request.streamsPerNetwork,
        )

        // Parse existing manifest BEFORE sizing blocks, so resuming after switching
        // between 2 networks and 1 network keeps the saved block boundaries instead
        // of discarding gigabytes of staged progress.
        val loadedManifest = loadResumeManifest(request, canonical, total, admitted.first(), staging)
        val blockSize = loadedManifest?.blockSize
            ?: ChunkPlanner.blockSize(total, admitted.size, streamsPerNetwork)
        val blocks = ChunkPlanner.plan(total, blockSize)

        val initialManifest: DownloadManifest = loadedManifest ?: DownloadManifest(
            url = request.url,
            totalBytes = total,
            etag = canonical.etag,
            blockSize = blockSize,
            completed = List(blocks.size) { false },
            lastModified = canonical.lastModified,
        )
        if (loadedManifest == null) {
            staging.delete()
            saveManifest(manifestPath, initialManifest)
        }
        val manifestRef = AtomicReference(initialManifest)

        val completedBytes = blocks.zip(initialManifest.completed).sumOf { (b, done) -> if (done) b.size else 0L }
        sampler.seedResumed(completedBytes)

        val raf = RandomAccessFile(staging, "rw")
        val channel = raf.channel
        val state = AtomicReference(DownloadState.DOWNLOADING)
        val fatal = AtomicReference<String?>(null)
        val queue = BlockQueue(blocks.filterIndexed { i, _ -> !initialManifest.completed[i] })
        emit(DownloadState.DOWNLOADING, total, initialManifest.completedCount, blocks.size, null)

        val admittedLive = CopyOnWriteArrayList(admitted)
        val limits = ConcurrentHashMap<Transport, AtomicInteger>().apply {
            admitted.forEach { put(it.transport, AtomicInteger(minOf(INITIAL_STREAMS, streamsPerNetwork))) }
        }
        val active = ConcurrentHashMap<Transport, AtomicInteger>().apply {
            admitted.forEach { put(it.transport, AtomicInteger(0)) }
        }
        val governors = ConcurrentHashMap<Transport, StreamGovernor>().apply {
            admitted.forEach { put(it.transport, StreamGovernor(maxStreams = streamsPerNetwork)) }
        }
        val workers = CopyOnWriteArrayList<Thread>()
        val lateHelds = CopyOnWriteArrayList<HeldTransport>()
        val finished = AtomicBoolean(false)
        val attachDone = AtomicBoolean(lateTransports.isEmpty())

        fun spawnWorkers(held: HeldTransport) {
            repeat(streamsPerNetwork) {
                workers += Thread(
                    null,
                    {
                        workerLoop(
                            request, held, queue, limits, active, admittedLive,
                            channel, total, acceptedEtags, manifestPath,
                            { updated -> manifestRef.set(updated) },
                            { manifestRef.get() }, sampler, fatal,
                        )
                    },
                    "dualnet-worker-${held.transport.name}",
                    WORKER_STACK_BYTES,
                ).apply { isDaemon = true; start() }
            }
        }

        val lastSample = AtomicReference(SystemClock.elapsedRealtime() to sampler.bytesSnapshot())
        val globalQuiet = AtomicInteger(0)

        val ticker = tickerExecutor.scheduleWithFixedDelay({
            if (state.get() == DownloadState.DOWNLOADING && fatal.get() == null && stopMode == StopMode.NONE) {
                emit(DownloadState.DOWNLOADING, total, manifestRef.get().completedCount, blocks.size, null)
            }
        }, 500, 500, TimeUnit.MILLISECONDS)

        val governorTask = tickerExecutor.scheduleWithFixedDelay({
            runCatching {
                adaptStreams(admittedLive, governors, limits, queue, sampler, lastSample, globalQuiet, fatal)
            }
        }, GOVERNOR_INTERVAL_MS, GOVERNOR_INTERVAL_MS, TimeUnit.MILLISECONDS)

        var lateThread: Thread? = null
        try {
            admitted.forEach { spawnWorkers(it) }
            if (lateTransports.isNotEmpty()) {
                lateThread = Thread({
                    try {
                        val missing = lateTransports.toMutableList()
                        while (missing.isNotEmpty() && stopMode == StopMode.NONE &&
                            fatal.get() == null && !finished.get()
                        ) {
                            val transport = missing.first()
                            val held = try {
                                runBlocking { registry.awaitConnected(transport, 4_000L) }
                            } catch (_: InterruptedException) {
                                break
                            } catch (_: CancellationException) {
                                break
                            }
                            if (held == null || finished.get() || stopMode != StopMode.NONE) {
                                held?.close()
                                if (finished.get() || stopMode != StopMode.NONE) break
                                missing.removeAt(0); missing.add(transport)
                                if (!sleepInterruptible(1_000L)) break
                                continue
                            }
                            val ht = heldTransport(held, transport)
                            val info = rangeCheck(ht, request.url)
                            val agrees = info.rangeCapable && info.totalBytes == total && (
                                HttpMeta.validatorsCompatible(
                                    canonical.etag, canonical.lastModified, info.etag, info.lastModified,
                                ) || run {
                                    val len = minOf(16_384L, total)
                                    val a = fetchSampleBytes(admittedLive.first(), request.url, 0L, len)
                                    val b = fetchSampleBytes(ht, request.url, 0L, len)
                                    a != null && b != null && a.contentEquals(b)
                                }
                                )
                            val workRemains = queue.hasWork()
                            if (agrees && workRemains && !finished.get() && stopMode == StopMode.NONE) {
                                HttpMeta.normalizeEtag(info.etag)?.let { acceptedEtags += it }
                                limits.putIfAbsent(transport, AtomicInteger(minOf(INITIAL_STREAMS, streamsPerNetwork)))
                                active.putIfAbsent(transport, AtomicInteger(0))
                                governors.putIfAbsent(transport, StreamGovernor(maxStreams = streamsPerNetwork))
                                admittedLive.add(ht)
                                lateHelds.add(ht)
                                spawnWorkers(ht)
                                queue.wakeup()
                                Log.i(TAG, "late-attached $transport while download running")
                                missing.remove(transport)
                            } else {
                                ht.close()
                                if (agrees || info.responded) {
                                    missing.remove(transport)
                                } else {
                                    missing.removeAt(0); missing.add(transport)
                                    if (!sleepInterruptible(1_000L)) break
                                }
                            }
                        }
                    } catch (_: InterruptedException) {
                        // Download ended; exit silently.
                    } catch (_: CancellationException) {
                        // Download ended; exit silently.
                    } finally {
                        attachDone.set(true)
                    }
                }, "dualnet-late-attach").apply { isDaemon = true; start() }
            }

            var joined = 0
            while (true) {
                val snapshot = workers.toList()
                while (joined < snapshot.size) {
                    snapshot[joined].join()
                    joined++
                }
                if (attachDone.get() && joined >= workers.size) break
                // If all queued/in-flight work finished, stop waiting for late-attach immediately.
                if (!queue.hasWork() || fatal.get() != null || stopMode != StopMode.NONE) {
                    finished.set(true)
                    lateThread?.interrupt()
                }
                if (!attachDone.get()) {
                    try { Thread.sleep(50L) } catch (_: InterruptedException) { break }
                }
            }
            finished.set(true)
            lateThread?.interrupt()
            lateThread?.join(1_000L)
        } finally {
            governorTask.cancel(false)
            ticker.cancel(false)
            lateHelds.forEach { it.close() }
            runCatching { channel.force(true) }
        }

        val finalManifest = manifestRef.get()
        val downloaded = sampler.totalBytes()
        return when {
            stopMode == StopMode.CANCEL -> {
                runCatching { raf.close() }
                emit(DownloadState.CANCELLED, total, finalManifest.completedCount, blocks.size, "cancelled")
                DownloadResult(DownloadState.CANCELLED, staging, total, downloaded, "cancelled")
            }
            stopMode == StopMode.PAUSE -> {
                runCatching { raf.close() }
                emit(DownloadState.PAUSED, total, finalManifest.completedCount, blocks.size, null)
                DownloadResult(DownloadState.PAUSED, staging, total, downloaded, null)
            }
            fatal.get() != null -> {
                runCatching { raf.close() }
                val reason = fatal.get()
                emit(DownloadState.FAILED, total, finalManifest.completedCount, blocks.size, reason)
                DownloadResult(DownloadState.FAILED, staging, total, downloaded, reason)
            }
            !finalManifest.isComplete -> {
                runCatching { raf.close() }
                emit(DownloadState.FAILED, total, finalManifest.completedCount, blocks.size, "incomplete download")
                DownloadResult(DownloadState.FAILED, staging, total, downloaded, "incomplete download")
            }
            else -> {
                val sizeOk = staging.length() == total
                runCatching { raf.close() }
                if (!sizeOk) {
                    val reason = "size mismatch after completion: staged=${staging.length()} expected=$total"
                    emit(DownloadState.FAILED, total, blocks.size, blocks.size, reason)
                    DownloadResult(DownloadState.FAILED, staging, total, downloaded, reason)
                } else {
                    val publishName = resolvedFileName ?: request.destFile.name
                    when (val outcome = publish(request, staging, publishName)) {
                        is PublishOutcome.Failed -> {
                            val reason = "couldn't save to the chosen folder: ${outcome.reason}"
                            emit(DownloadState.FAILED, total, blocks.size, blocks.size, reason)
                            DownloadResult(DownloadState.FAILED, staging, total, total, reason)
                        }
                        is PublishOutcome.Published -> {
                            manifestPath.delete()
                            emit(DownloadState.COMPLETE, total, blocks.size, blocks.size, null)
                            DownloadResult(DownloadState.COMPLETE, outcome.file, total, total, null, outcome.uri)
                        }
                    }
                }
            }
        }
    }

    private fun workerLoop(
        request: DownloadRequest,
        held: HeldTransport,
        queue: BlockQueue,
        limits: Map<Transport, AtomicInteger>,
        active: Map<Transport, AtomicInteger>,
        admittedLive: CopyOnWriteArrayList<HeldTransport>,
        channel: FileChannel,
        expectedTotal: Long,
        acceptedEtags: MutableSet<String>,
        manifestPath: File,
        setManifest: (DownloadManifest) -> Unit,
        getManifest: () -> DownloadManifest,
        sampler: ProgressSampler,
        fatal: AtomicReference<String?>,
    ) {
        val transport = held.transport
        val activeCount = active.getValue(transport)
        val streamLimit = limits.getValue(transport)
        while (stopMode == StopMode.NONE && fatal.get() == null && held in admittedLive) {
            // Respect server Retry-After holds across all streams on this transport.
            val holdMs = (holdUntilByTransport[transport]?.get() ?: 0L) - SystemClock.elapsedRealtime()
            if (holdMs > 0L) {
                if (!sleepInterruptible(minOf(holdMs, 5_000L))) return
                continue
            }

            if (!tryEnter(activeCount, streamLimit)) {
                if (!queue.hasWork()) return
                queue.awaitWork(200L)
                continue
            }

            var lease: WorkLease? = null
            try {
                val hasOtherHealthy = admittedLive.any {
                    it.transport != transport &&
                        it.transport !in stalledTransports &&
                        registry.entryFor(it.network) != null
                }
                val hasQuietOther = admittedLive.any { it.transport != transport && it.transport in stalledTransports }
                val now = SystemClock.elapsedRealtime()
                lease = queue.claimWork(
                    transport = transport,
                    preferAvoid = hasOtherHealthy,
                    nowMs = now,
                    minSplitBytes = MIN_SPLIT_BYTES,
                    maxHedgeInFlight = 2,
                    hedgeMinAgeMs = HEDGE_MIN_AGE_MS,
                    hedgeMinRemainingBytes = HEDGE_MIN_REMAINING_BYTES,
                    hasQuietOther = hasQuietOther,
                )
                if (lease == null) {
                    if (!queue.hasWork()) return
                    queue.awaitWork(200L)
                    continue
                }
                val block = lease.block
                if (lease.kind == LeaseKind.SPLIT || lease.kind == LeaseKind.HEDGE) {
                    Log.i(TAG, "${lease.kind.name.lowercase()} block ${block.index} [${lease.startOffset}..${lease.endLimit.get()}) onto $transport")
                }
                if (queue.isCompleted(block)) {
                    queue.releaseLease(lease, requeueIfUncovered = false)
                    continue
                }

                var backoffWaitMs = 0L
                var requeueIfUncovered = false
                try {
                    val outcome = downloadBlockOnce(
                        held, lease, queue, channel, expectedTotal, acceptedEtags, sampler, request,
                    )
                    if (outcome.elapsedMs > 0L && outcome.written > 0L) {
                        val bps = outcome.written * 1000.0 / outcome.elapsedMs
                        val list = recentSpeedsByTransport.computeIfAbsent(transport) { mutableListOf() }
                        synchronized(list) {
                            list.add(bps)
                            if (list.size > 8) list.removeAt(0)
                        }
                    }
                    busySinceByBlock.remove(block.index)
                    val blockDone = queue.finishSegment(lease, outcome.writtenEnd)
                    requeueIfUncovered = !blockDone
                    if (blockDone && queue.markCompleted(block)) {
                        cancelRivalBlockCalls(block.index)
                        synchronized(manifestPath) {
                            val updated = getManifest().withBlockCompleted(block.index)
                            setManifest(updated)
                            saveManifest(manifestPath, updated)
                        }
                    }
                    queue.clearFailedOn(block)
                } catch (e: StallRefreshException) {
                    if (e.written > 0L) {
                        queue.finishSegment(lease, lease.startOffset + e.written)
                    }
                    requeueIfUncovered = !queue.isCompleted(block)
                } catch (e: FatalDownloadException) {
                    Log.e(TAG, "block ${block.index} $transport fatal: ${e.message}")
                    if (!queue.isCompleted(block)) {
                        fatal.compareAndSet(null, e.message ?: "fatal download error")
                    }
                    return
                } catch (e: HttpStatusException) {
                    if (queue.isCompleted(block)) continue
                    if (held !in admittedLive) {
                        requeueIfUncovered = true
                        return
                    }
                    Log.w(TAG, "block ${block.index} $transport HTTP ${e.code} retryAfter=${e.retryAfterMs}ms")
                    if (HttpMeta.isPermanentClientError(e.code)) {
                        val retired = synchronized(retireLock) {
                            if (held !in admittedLive) {
                                true
                            } else {
                                val otherAlive = admittedLive.any {
                                    it.transport != transport && registry.entryFor(it.network) != null
                                }
                                if (otherAlive && (e.code == 401 || e.code == 403)) {
                                    admittedLive.remove(held)
                                    true
                                } else {
                                    false
                                }
                            }
                        }
                        if (retired) {
                            Log.w(TAG, "retiring $transport after HTTP ${e.code}; other transport still active")
                            cancelTransport(transport)
                            requeueIfUncovered = true
                            return
                        }
                        fatal.compareAndSet(null, "link refused HTTP ${e.code} on $transport")
                        return
                    }
                    val rateLimited = e.code == 429 || e.code == 503
                    val holdDurationMs = when {
                        e.retryAfterMs > 0L -> e.retryAfterMs
                        rateLimited -> RATE_LIMIT_HOLD_MS
                        else -> 0L
                    }
                    if (holdDurationMs > 0L) {
                        val until = SystemClock.elapsedRealtime() + holdDurationMs.coerceAtMost(120_000L)
                        holdUntilByTransport.computeIfAbsent(transport) { AtomicLong(0L) }
                            .accumulateAndGet(until, ::maxOf)
                    }
                    if (rateLimited) {
                        rateLimitedTransports.add(transport)
                        streamLimit.updateAndGet { maxOf(1, it / 2) }
                    }
                    val isBusy = HttpMeta.isTransientStatus(e.code)
                    val firstBusy = if (isBusy) {
                        busySinceByBlock.computeIfAbsent(block.index) { SystemClock.elapsedRealtime() }
                    } else {
                        Long.MAX_VALUE
                    }
                    val patientBusy = isBusy &&
                        SystemClock.elapsedRealtime() - firstBusy < SERVER_BUSY_PATIENT_MS
                    backoffWaitMs = handleFailedBlock(
                        queue, block, transport, fatal, holdDurationMs,
                        countAttempt = !patientBusy && lease.kind != LeaseKind.HEDGE,
                        markAvoid = true,
                        reason = "HTTP ${e.code}",
                    )
                    requeueIfUncovered = true
                } catch (e: BlockIoException) {
                    if (stopMode != StopMode.NONE || queue.isCompleted(block)) continue
                    if (e.written > 0L) {
                        queue.finishSegment(lease, lease.startOffset + e.written)
                        busySinceByBlock.remove(block.index)
                    }
                    val pathAlive = registry.entryFor(held.network) != null
                    val otherAlive = admittedLive.any {
                        it.transport != transport &&
                            it.transport !in stalledTransports &&
                            registry.entryFor(it.network) != null
                    }
                    val causeDesc = "${e.cause?.javaClass?.simpleName ?: "IOException"}: ${e.cause?.message}"
                    Log.w(
                        TAG,
                        "block ${block.index} $transport (${lease.kind}) io fail after ${e.written}B pathAlive=$pathAlive: $causeDesc",
                    )
                    if (e.written >= MIN_PROGRESS_RESET_BYTES) {
                        queue.resetConsecutiveAttempts(block)
                    }
                    // Dead network with healthy sibling OR optional hedge: hand work back without burning retries.
                    val deadWithBackup = !pathAlive && otherAlive
                    if (deadWithBackup) {
                        triggerRebindAsync(held)
                    }
                    backoffWaitMs = handleFailedBlock(
                        queue, block, transport, fatal, 0L,
                        countAttempt = !deadWithBackup && lease.kind != LeaseKind.HEDGE,
                        markAvoid = e.written < MIN_PROGRESS_RESET_BYTES || !pathAlive,
                        reason = causeDesc,
                    )
                    requeueIfUncovered = true
                } finally {
                    queue.releaseLease(lease, requeueIfUncovered = requeueIfUncovered)
                }
                if (backoffWaitMs > 0L) {
                    sleepInterruptible(backoffWaitMs)
                }
            } finally {
                activeCount.decrementAndGet()
            }
        }
    }

    /** Return backoff sleep duration in ms (0 if fatal or no wait). Caller already released [block]. */
    private fun handleFailedBlock(
        queue: BlockQueue,
        block: Block,
        transport: Transport,
        fatal: AtomicReference<String?>,
        retryAfterMs: Long,
        countAttempt: Boolean,
        markAvoid: Boolean,
        reason: String,
    ): Long {
        if (markAvoid) queue.markFailedOn(block, transport)
        if (countAttempt) {
            val attempts = queue.recordAttempt(block)
            val totalFails = queue.totalFailureCount(block)
            if (attempts >= MAX_BLOCK_RETRIES || totalFails >= MAX_TOTAL_BLOCK_FAILURES) {
                fatal.compareAndSet(
                    null,
                    "block ${block.index} failed after $totalFails attempts (last on $transport: $reason)",
                )
                return 0L
            }
            return if (retryAfterMs > 0L) retryAfterMs.coerceAtMost(5_000L) else backoffMs(attempts - 1)
        }
        return 1_000L
    }

    private fun triggerRebindAsync(held: HeldTransport) {
        if (!rebindingTransports.add(held.transport)) return
        Thread({
            try {
                tryRebindTransport(held)
            } finally {
                rebindingTransports.remove(held.transport)
            }
        }, "dualnet-rebind-${held.transport.name}").apply { isDaemon = true; start() }
    }

    private fun tryRebindTransport(held: HeldTransport): Boolean {
        val currentHandle = held.network.handleId()
        val replacement = registry.findConnected(held.transport) ?: return false
        if (replacement.handleId() == currentHandle) return false
        val newHeld = runCatching {
            runBlocking { registry.awaitConnected(held.transport, 2_000L) }
        }.getOrNull() ?: return false
        if (newHeld.network.handleId() == currentHandle) {
            runCatching { newHeld.close() }
            return false
        }
        if (held.swap(newHeld)) {
            stalledTransports.remove(held.transport)
            Log.i(TAG, "rebound ${held.transport} to new network handle ${newHeld.network.handleId()}")
            return true
        }
        return false
    }

    private fun tryEnter(activeCount: AtomicInteger, limit: AtomicInteger): Boolean {
        while (true) {
            val current = activeCount.get()
            if (current >= limit.get()) return false
            if (activeCount.compareAndSet(current, current + 1)) return true
        }
    }

    private fun backoffMs(attempt: Int): Long {
        val base = minOf(500L * (1L shl attempt.coerceAtMost(5)), 5_000L)
        // +/-20% jitter avoids synchronized retry storms across streams.
        val jitter = ((System.nanoTime() and 0xFF) / 255.0) * 0.4 + 0.8
        return (base * jitter).toLong()
    }

    private fun sleepInterruptible(ms: Long): Boolean {
        var remaining = ms
        while (remaining > 0) {
            if (stopMode != StopMode.NONE) return false
            val chunk = minOf(remaining, 100L)
            try { Thread.sleep(chunk) } catch (_: InterruptedException) { return false }
            remaining -= chunk
        }
        return stopMode == StopMode.NONE
    }

    private data class BlockOutcome(
        val writtenEnd: Long,
        val written: Long,
        val elapsedMs: Long,
    )

    private fun downloadBlockOnce(
        held: HeldTransport,
        lease: WorkLease,
        queue: BlockQueue,
        channel: FileChannel,
        expectedTotal: Long,
        acceptedEtags: MutableSet<String>,
        sampler: ProgressSampler,
        request: DownloadRequest,
    ): BlockOutcome {
        val block = lease.block
        val attemptStart = lease.startOffset
        val initialEnd = lease.endLimit.get()
        val initialExpected = initialEnd - attemptStart
        if (initialExpected <= 0L) return BlockOutcome(attemptStart, 0L, 0L)

        val range = "bytes=$attemptStart-${initialEnd - 1}"
        val httpRequest = Request.Builder().url(request.url).header("Range", range).get().build()
        val call = held.client.newCall(httpRequest)
        activeCalls += call
        callsByTransport.computeIfAbsent(held.transport) { CopyOnWriteArraySet() } += call
        callsByBlock.computeIfAbsent(block.index) { CopyOnWriteArraySet() } += call
        val startedAt = SystemClock.elapsedRealtime()
        val tracked = TrackedCall(held.transport, block.index, startedAt, startedAt)
        callProgressAt[call] = tracked
        var written = 0L
        var splitTruncated = false
        try {
            call.execute().use { response ->
                if (response.code != 206) {
                    throw HttpStatusException(
                        response.code,
                        HttpMeta.parseRetryAfterMs(response.header("Retry-After")),
                    )
                }
                val cr = HttpMeta.parseContentRange(response.header("Content-Range"))
                    ?: throw IOException("206 response missing Content-Range")
                if (cr.start != attemptStart) {
                    throw IOException("wrong Content-Range start ${cr.start}, expected $attemptStart")
                }
                if (cr.total != null && cr.total != expectedTotal) {
                    throw FatalDownloadException("file size changed on server (${cr.total} vs $expectedTotal)")
                }
                val declaredLen = response.body.contentLength()
                if (cr.end >= initialEnd && declaredLen != initialExpected) {
                    throw IOException("server overran range: end=${cr.end} expectedEnd=${initialEnd - 1}")
                }
                val rawEtag = response.header("ETag")
                val normEtag = HttpMeta.normalizeEtag(rawEtag)
                if (normEtag != null && acceptedEtags.isNotEmpty() && normEtag !in acceptedEtags) {
                    if (attemptStart > block.start) {
                        val cmpLen = minOf(16_384L, attemptStart - block.start)
                        val remote = fetchSampleBytes(held, request.url, block.start, cmpLen)
                        val local = readChannelBytes(channel, block.start, cmpLen.toInt())
                        if (remote != null && local != null && !remote.contentEquals(local)) {
                            throw FatalDownloadException("file changed on server mid-download (ETag $rawEtag)")
                        }
                    }
                    acceptedEtags += normEtag
                }

                val input = response.body.byteStream()
                val chunk = ByteArray(128 * 1024)
                while (true) {
                    val curEnd = lease.endLimit.get()
                    val wantRemaining = curEnd - (attemptStart + written)
                    if (wantRemaining <= 0L) {
                        splitTruncated = attemptStart + written < initialEnd
                        break
                    }
                    val maxRead = minOf(chunk.size.toLong(), wantRemaining).toInt()
                    val read = input.read(chunk, 0, maxRead)
                    if (read == -1) break
                    val byteBuffer = ByteBuffer.wrap(chunk, 0, read)
                    val writeStart = attemptStart + written
                    var offset = writeStart
                    tracked.inDiskWrite = true
                    try {
                        while (byteBuffer.hasRemaining()) {
                            val n = channel.write(byteBuffer, offset)
                            if (n <= 0) throw IOException("positional write returned $n")
                            offset += n
                            written += n
                            tracked.totalBytes.addAndGet(n.toLong())
                            sampler.addBytes(held.transport, n.toLong())
                        }
                    } finally {
                        tracked.inDiskWrite = false
                    }
                    queue.recordLeaseWrite(lease, writeStart, offset)
                    tracked.lastProgressMs = SystemClock.elapsedRealtime()
                    if (stopMode != StopMode.NONE) throw IOException("stopped")
                }
                val finalEnd = lease.endLimit.get()
                val finalExpected = (finalEnd - attemptStart).coerceAtLeast(0L)
                if (written < finalExpected) {
                    throw IOException("short block ${block.index}: wrote $written of $finalExpected")
                }
                if (splitTruncated) {
                    // Cancel so OkHttp closes the socket cleanly rather than draining the split back half.
                    refreshedCalls.add(call)
                    runCatching { call.cancel() }
                }
            }
            val elapsed = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(1L)
            return BlockOutcome(attemptStart + written, written, elapsed)
        } catch (e: IOException) {
            if (e is FatalDownloadException || e is HttpStatusException) throw e
            if (stopMode == StopMode.NONE && call.isCanceled() &&
                (splitTruncated || call in refreshedCalls || held.transport in stalledTransports || queue.isCompleted(block))
            ) {
                if (splitTruncated) {
                    val elapsed = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(1L)
                    return BlockOutcome(attemptStart + written, written, elapsed)
                }
                throw StallRefreshException(written, e)
            }
            throw BlockIoException(written, e)
        } finally {
            refreshedCalls.remove(call)
            callProgressAt.remove(call)
            callsByBlock[block.index]?.remove(call)
            callsByTransport[held.transport]?.remove(call)
            activeCalls -= call
        }
    }

    private fun cancelRivalBlockCalls(blockIndex: Int) {
        callsByBlock[blockIndex]?.forEach { call ->
            refreshedCalls.add(call)
            runCatching { call.cancel() }
        }
    }

    private fun cancelTransport(transport: Transport) {
        stalledTransports.add(transport)
        callsByTransport[transport]?.forEach { call ->
            refreshedCalls.add(call)
            runCatching { call.cancel() }
        }
    }

    private fun adaptStreams(
        admitted: List<HeldTransport>,
        governors: Map<Transport, StreamGovernor>,
        limits: Map<Transport, AtomicInteger>,
        queue: BlockQueue,
        sampler: ProgressSampler,
        previous: AtomicReference<Pair<Long, Map<Transport, Long>>>,
        globalQuiet: AtomicInteger,
        fatal: AtomicReference<String?>,
    ) {
        val now = SystemClock.elapsedRealtime()
        val snapshot = sampler.bytesSnapshot()
        val (lastAt, lastBytes) = previous.getAndSet(now to snapshot)
        val windowMs = now - lastAt
        if (windowMs < 200L) return
        val movedByTransport = admitted.associate { held ->
            held.transport to ((snapshot[held.transport] ?: 0L) - (lastBytes[held.transport] ?: 0L)).coerceAtLeast(0L)
        }
        val someoneMoved = movedByTransport.values.any { it > 0L }

        // Catch individual wedged or crawling sockets (Plexo `refreshStuckConnections`).
        val windowSpeedsByTransport = HashMap<Transport, MutableList<Double>>()
        val callWindowBps = HashMap<Call, Double>()
        for ((call, tracked) in callProgressAt) {
            val curTotal = tracked.totalBytes.get()
            val delta = (curTotal - tracked.lastWindowBytes).coerceAtLeast(0L)
            tracked.lastWindowBytes = curTotal
            val bps = delta * 1000.0 / windowMs
            callWindowBps[call] = bps
            if (!tracked.inDiskWrite && now - tracked.startedAtMs >= SLOW_WARMUP_MS) {
                windowSpeedsByTransport.getOrPut(tracked.transport) { mutableListOf() }.add(bps)
            }
        }
        for ((call, tracked) in callProgressAt) {
            val heldUntil = holdUntilByTransport[tracked.transport]?.get() ?: 0L
            if (heldUntil > now) continue
            if (now - tracked.lastProgressMs >= SINGLE_STREAM_CALL_STALL_MS) {
                refreshedCalls.add(call)
                runCatching { call.cancel() }
                continue
            }
            if (!tracked.inDiskWrite && now - tracked.startedAtMs >= SLOW_WARMUP_MS) {
                val refs = ArrayList<Double>()
                recentSpeedsByTransport[tracked.transport]?.let { list ->
                    synchronized(list) { refs.addAll(list) }
                }
                windowSpeedsByTransport[tracked.transport]?.let { refs.addAll(it) }
                val med = medianSpeed(refs)
                val myBps = callWindowBps[call] ?: 0.0
                if (med > 0.0 && myBps < med * SLOW_RATIO) {
                    if (tracked.slowSinceMs == 0L) tracked.slowSinceMs = now
                    val count = refreshesByBlock.computeIfAbsent(tracked.blockIndex) { AtomicInteger(0) }
                    if (now - tracked.slowSinceMs >= SLOW_FOR_MS && count.get() < MAX_REFRESHES_PER_BLOCK) {
                        count.incrementAndGet()
                        Log.i(TAG, "refresh crawling stream block ${tracked.blockIndex} on ${tracked.transport} (${(myBps / 1024).toInt()} vs med ${(med / 1024).toInt()} KiB/s)")
                        refreshedCalls.add(call)
                        runCatching { call.cancel() }
                    }
                } else {
                    tracked.slowSinceMs = 0L
                }
            }
        }

        var wokeAny = false
        for (held in admitted) {
            val transport = held.transport
            val moved = movedByTransport[transport] ?: 0L
            if (moved > 0L) stalledTransports.remove(transport)
            val heldUntil = holdUntilByTransport[transport]?.get() ?: 0L
            if (heldUntil > now) continue

            val current = limits[transport]?.get() ?: continue
            val gov = governors[transport] ?: continue
            val next = if (rateLimitedTransports.remove(transport)) {
                gov.onRateLimited(current)
            } else {
                gov.next(current, moved, windowMs)
            }
            if (next != current) {
                Log.i(TAG, "streams $transport $current -> $next (${moved / 1024} KiB in ${windowMs}ms)")
            }
            limits[transport]?.set(next)
            if (next > current) wokeAny = true
            val quiet = gov.quietWindows()
            val hasActiveCalls = callsByTransport[transport]?.isNotEmpty() == true
            if (quiet >= STALL_WINDOWS && (someoneMoved || hasActiveCalls)) {
                Log.i(TAG, "refresh stalled path $transport after $quiet quiet windows")
                (held.client.dns as? dev.dualnet.core.http.PerNetworkDns)?.clearCache()
                triggerRebindAsync(held)
                cancelTransport(transport)
                gov.onRefreshed(next)
            }
        }
        if (wokeAny) queue.wakeup()

        val workRemains = queue.hasWork()
        if (someoneMoved || !workRemains) {
            globalQuiet.set(0)
        } else if (globalQuiet.incrementAndGet() >= GLOBAL_QUIET_WINDOWS) {
            fatal.compareAndSet(null, "no network progress for ${GLOBAL_QUIET_WINDOWS * GOVERNOR_INTERVAL_MS / 1000}s")
            queue.wakeup()
        }
    }

    private fun medianSpeed(values: List<Double>): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[mid] else (sorted[mid - 1] + sorted[mid]) / 2.0
    }

    private fun singleStreamFallback(
        request: DownloadRequest,
        helds: List<HeldTransport>,
        rangeChecks: Map<Transport, RangeCheckInfo>,
        sampler: ProgressSampler,
        resolvedFileName: String?,
    ): DownloadResult {
        val staging = stagingFile(request.destFile)
        val manifestPath = manifestFile(request.destFile)
        if (manifestPath.exists() && staging.exists() && staging.length() > 0L) {
            val reason = "server gave no usable Range response; kept " +
                "${staging.length()} B of partial data — retry to resume"
            emitSnapshot(request, sampler, DownloadState.FAILED, 0L, 0, 0, reason, resolvedFileName)
            return DownloadResult(DownloadState.FAILED, staging, 0L, staging.length(), reason)
        }
        val held = helds.firstOrNull {
            it.transport == Transport.WIFI && rangeChecks[it.transport]?.wholeFileOnly == true
        } ?: helds.firstOrNull { rangeChecks[it.transport]?.wholeFileOnly == true }
            ?: helds.firstOrNull {
                it.transport == Transport.WIFI &&
                    rangeChecks[it.transport]?.responded == true &&
                    rangeChecks[it.transport]?.error == null
            } ?: helds.firstOrNull {
                rangeChecks[it.transport]?.responded == true &&
                    rangeChecks[it.transport]?.error == null
            } ?: helds.firstOrNull {
                it.transport == Transport.WIFI && rangeChecks[it.transport]?.responded == true
            } ?: helds.firstOrNull { rangeChecks[it.transport]?.responded == true }
            ?: helds.firstOrNull { it.transport == Transport.WIFI }
            ?: helds.first()
        var total = rangeChecks[held.transport]?.totalBytes ?: -1L
        var finalName = resolvedFileName
        emitSnapshot(request, sampler, DownloadState.DOWNLOADING, total, 0, 0, null, finalName)

        val ticker = tickerExecutor.scheduleWithFixedDelay({
            if (stopMode == StopMode.NONE) {
                emitSnapshot(request, sampler, DownloadState.DOWNLOADING, total, 0, 0, null, finalName)
            }
        }, 500, 500, TimeUnit.MILLISECONDS)

        val httpRequest = Request.Builder().url(request.url).get().build()
        val call = held.client.newCall(httpRequest)
        activeCalls += call
        var written = 0L
        var status = DownloadState.DOWNLOADING
        var error: String? = null
        try {
            RandomAccessFile(staging, "rw").use { raf ->
                raf.setLength(0)
                call.execute().use { response ->
                    if (!response.isSuccessful) {
                        status = DownloadState.FAILED
                        error = "HTTP ${response.code}"
                    } else {
                        HttpMeta.parseContentDispositionFilename(response.header("Content-Disposition"))
                            ?.let { finalName = it }
                        val len = response.body.contentLength()
                        if (len >= 0L) total = len
                        val input = response.body.byteStream()
                        val chunk = ByteArray(64 * 1024)
                        while (true) {
                            val read = input.read(chunk)
                            if (read == -1) break
                            raf.write(chunk, 0, read)
                            written += read.toLong()
                            sampler.addBytes(held.transport, read.toLong())
                            if (stopMode != StopMode.NONE) break
                        }
                    }
                }
            }
        } catch (e: IOException) {
            if (stopMode == StopMode.NONE) {
                status = DownloadState.FAILED
                error = e.message
            }
        } finally {
            ticker.cancel(false)
            activeCalls -= call
        }
        val reportedTotal = if (total > 0L) total else written
        return when {
            stopMode == StopMode.CANCEL -> {
                emitSnapshot(request, sampler, DownloadState.CANCELLED, reportedTotal, 0, 0, "cancelled", finalName)
                DownloadResult(DownloadState.CANCELLED, staging, reportedTotal, written, "cancelled")
            }
            stopMode == StopMode.PAUSE -> {
                emitSnapshot(request, sampler, DownloadState.PAUSED, reportedTotal, 0, 0, null, finalName)
                DownloadResult(DownloadState.PAUSED, staging, reportedTotal, written, null)
            }
            status == DownloadState.FAILED -> {
                if (written == 0L && !manifestPath.exists()) {
                    staging.delete()
                }
                emitSnapshot(request, sampler, DownloadState.FAILED, reportedTotal, 0, 0, error, finalName)
                DownloadResult(DownloadState.FAILED, staging, reportedTotal, written, error)
            }
            else -> {
                val publishName = finalName ?: request.destFile.name
                when (val outcome = publish(request, staging, publishName)) {
                    is PublishOutcome.Failed -> {
                        val reason = "couldn't save to the chosen folder: ${outcome.reason}"
                        emitSnapshot(request, sampler, DownloadState.FAILED, reportedTotal, 0, 0, reason, finalName)
                        DownloadResult(DownloadState.FAILED, staging, reportedTotal, written, reason)
                    }
                    is PublishOutcome.Published -> {
                        emitSnapshot(request, sampler, DownloadState.COMPLETE, written, 0, 0, null, finalName)
                        DownloadResult(DownloadState.COMPLETE, outcome.file, written, written, null, outcome.uri)
                    }
                }
            }
        }
    }

    private fun emitSnapshot(
        request: DownloadRequest,
        sampler: ProgressSampler,
        state: DownloadState,
        total: Long,
        doneBlocks: Int,
        totalBlocks: Int,
        error: String? = null,
        fileName: String? = null,
    ) {
        runCatching {
            request.onProgress(sampler.snapshot(state, total, doneBlocks, totalBlocks, error, fileName))
        }
    }

    // ---------- publish ----------

    private sealed interface PublishOutcome {
        data class Published(val file: File, val uri: Uri?) : PublishOutcome
        data class Failed(val reason: String) : PublishOutcome
    }

    private fun publish(request: DownloadRequest, staging: File, targetName: String): PublishOutcome {
        val treeUri = request.destTreeUri
        if (treeUri != null) {
            return when (val outcome = DownloadFolder.publish(context, treeUri, staging, targetName)) {
                is DownloadFolder.Outcome.Published -> {
                    staging.delete()
                    PublishOutcome.Published(File(request.destFile.parentFile, targetName), outcome.uri)
                }
                is DownloadFolder.Outcome.Failed -> PublishOutcome.Failed(outcome.reason)
            }
        }
        return when (val outcome = DownloadFolder.publishToPublicDownloads(context, staging, targetName)) {
            is DownloadFolder.PublicOutcome.Published ->
                PublishOutcome.Published(File(request.destFile.parentFile, targetName), outcome.uri)
            DownloadFolder.PublicOutcome.Failed -> {
                val targetFile = File(request.destFile.parentFile, targetName)
                if (targetFile.exists()) targetFile.delete()
                if (!staging.renameTo(targetFile)) {
                    PublishOutcome.Failed("rename staging -> destination failed")
                } else {
                    PublishOutcome.Published(targetFile, null)
                }
            }
        }
    }

    // ---------- resume helpers ----------

    private fun loadResumeManifest(
        request: DownloadRequest,
        canonical: RangeCheckInfo,
        total: Long,
        rangeHeld: HeldTransport,
        staging: File,
    ): DownloadManifest? {
        val manifestPath = manifestFile(request.destFile)
        if (!manifestPath.exists() || !staging.exists() || staging.length() <= 0L) return null
        val parsed = runCatching { DownloadManifest.parse(manifestPath.readText()) }.getOrNull() ?: return null
        if (parsed.url != request.url || parsed.totalBytes != total) return null
        if (staging.length() < parsed.claimedEndOffset()) return null
        val validatorConflict = !HttpMeta.validatorsCompatible(
            parsed.etag, parsed.lastModified, canonical.etag, canonical.lastModified,
        )
        if (validatorConflict) return null
        val firstDoneIndex = parsed.completed.indexOfFirst { it }
        if (firstDoneIndex >= 0 && (parsed.etag == null || canonical.etag == null)) {
            val blockStart = firstDoneIndex * parsed.blockSize
            val blockEnd = minOf(blockStart + parsed.blockSize, total)
            if (!sampleMatches(rangeHeld, request.url, staging, blockStart, minOf(blockStart + 16_384L, blockEnd))) {
                return null
            }
        }
        return parsed
    }

    private fun fetchSampleBytes(held: HeldTransport, url: String, start: Long, length: Long): ByteArray? {
        if (length <= 0L) return ByteArray(0)
        val httpRequest = Request.Builder().url(url)
            .header("Range", "bytes=$start-${start + length - 1}").get().build()
        val call = held.client.newCall(httpRequest)
        activeCalls += call
        return try {
            call.execute().use { response ->
                if (response.code != 206) return null
                response.body.source().readByteArray()
            }
        } catch (_: Exception) {
            null
        } finally {
            activeCalls -= call
        }
    }

    private fun readChannelBytes(channel: FileChannel, offset: Long, length: Int): ByteArray? = runCatching {
        val buf = ByteBuffer.allocate(length)
        var pos = offset
        while (buf.hasRemaining()) {
            val n = channel.read(buf, pos)
            if (n <= 0) return null
            pos += n
        }
        buf.array()
    }.getOrNull()

    private fun sampleMatches(
        held: HeldTransport,
        url: String,
        staging: File,
        start: Long,
        endExclusive: Long,
    ): Boolean {
        return try {
            val length = (endExclusive - start).toInt()
            if (length <= 0) return true
            val onDisk = ByteArray(length)
            RandomAccessFile(staging, "r").use { raf ->
                raf.seek(start)
                raf.readFully(onDisk)
            }
            val fromNet = fetchSampleBytes(held, url, start, length.toLong()) ?: return false
            fromNet.contentEquals(onDisk)
        } catch (_: Exception) {
            false
        }
    }

    private fun saveManifest(path: File, manifest: DownloadManifest) {
        val tmp = File(path.parentFile, path.name + ".tmp")
        tmp.writeText(manifest.serialize())
        if (!tmp.renameTo(path)) {
            path.delete()
            tmp.renameTo(path)
        }
    }

    // ---------- misc ----------

    private fun stagingFile(dest: File): File = File(dest.parentFile, dest.name + ".download")
    private fun manifestFile(dest: File): File = File(dest.parentFile, dest.name + ".manifest")

    private fun stagedBytes(dest: File): Long {
        val f = stagingFile(dest)
        return if (f.exists()) f.length() else 0L
    }

    private fun resultFor(request: DownloadRequest, state: DownloadState, error: String?): DownloadResult =
        DownloadResult(state, stagingFile(request.destFile), 0L, stagedBytes(request.destFile), error)

    /** Thread-safe byte counters + 2 Hz speed sampling. */
    private inner class ProgressSampler {
        private val startedAtMs = SystemClock.elapsedRealtime()
        private val transferStartedAtMs = AtomicLong(0L)
        private val byTransport = ConcurrentHashMap<Transport, AtomicLong>()
        private val resumedBase = AtomicLong(0L)
        private val sampleLock = Any()
        private val speeds = SpeedSampler()

        fun seedResumed(bytes: Long) {
            resumedBase.set(bytes)
            speeds.seedResumed(bytes)
        }

        fun addBytes(transport: Transport, n: Long) {
            transferStartedAtMs.compareAndSet(0L, SystemClock.elapsedRealtime())
            byTransport.computeIfAbsent(transport) { AtomicLong(0L) }.addAndGet(n)
        }

        fun bytesSnapshot(): Map<Transport, Long> = byTransport.mapValues { it.value.get() }

        fun totalBytes(): Long = resumedBase.get() + byTransport.values.sumOf { it.get() }

        fun snapshot(
            state: DownloadState,
            total: Long,
            doneBlocks: Int,
            totalBlocks: Int,
            error: String?,
            fileName: String? = null,
        ): DownloadProgress {
            val now = SystemClock.elapsedRealtime()
            val current = byTransport.mapValues { it.value.get() }
            val totalNow = totalBytes()
            val sampled = synchronized(sampleLock) { speeds.sample(now, current, totalNow) }
            return DownloadProgress(
                state = state,
                totalBytes = total,
                downloadedBytes = totalNow,
                bytesByTransport = current,
                speedBpsByTransport = sampled.byTransport,
                combinedSpeedBps = sampled.combined,
                completedBlocks = doneBlocks,
                totalBlocks = totalBlocks,
                elapsedMs = (now - startedAtMs).coerceAtLeast(0L),
                transferElapsedMs = transferStartedAtMs.get()
                    .takeIf { it > 0L }?.let { (now - it).coerceAtLeast(0L) } ?: 0L,
                sessionBytes = (totalNow - resumedBase.get()).coerceAtLeast(0L),
                error = error,
                fileName = fileName,
            )
        }
    }
}

private class StallRefreshException(val written: Long, cause: IOException) : IOException(cause)
private class BlockIoException(val written: Long, cause: IOException) : IOException(cause)

```
`app/src/main/java/dev/dualnet/engine/DownloadManifest.kt`:

```kt
package dev.dualnet.engine

/**
 * Resume manifest (line format v1, JVM-testable):
 * ```
 * dualnet-manifest-v1
 * url=<request url>
 * total=<bytes>
 * etag=<etag or empty>
 * blockSize=<bytes>
 * completed=<0/1 per block, in index order>
 * ```
 * Values must not contain newlines (URLs/ETags in scope satisfy this).
 * Malformed manifests parse to null -> caller restarts cleanly.
 */
data class DownloadManifest(
    val url: String,
    val totalBytes: Long,
    val etag: String?,
    val blockSize: Long,
    val completed: List<Boolean>,
    val lastModified: String? = null,
) {
    fun serialize(): String = buildString {
        appendLine("dualnet-manifest-v1")
        appendLine("url=$url")
        appendLine("total=$totalBytes")
        appendLine("etag=${etag ?: ""}")
        if (!lastModified.isNullOrBlank()) {
            appendLine("lastModified=$lastModified")
        }
        appendLine("blockSize=$blockSize")
        append("completed=")
        for (b in completed) append(if (b) '1' else '0')
    }

    fun withBlockCompleted(index: Int): DownloadManifest =
        copy(completed = completed.mapIndexed { i, c -> if (i == index) true else c })

    val completedCount: Int get() = completed.count { it }
    val isComplete: Boolean get() = completed.isNotEmpty() && completed.all { it }

    /**
     * End offset of the last claimed-complete block, i.e. the minimum staged
     * file length consistent with this manifest. A shorter staging file means
     * bytes were lost (truncation/eviction) and resuming would leave holes.
     */
    fun claimedEndOffset(): Long = completed.indices
        .filter { completed[it] }
        .maxOfOrNull { idx -> minOf((idx.toLong() + 1) * blockSize, totalBytes) } ?: 0L

    companion object {
        fun parse(text: String): DownloadManifest? {
            val lines = text.lineSequence().map { it.trimEnd('\r') }.filter { it.isNotEmpty() }.toList()
            if (lines.size < 6 || lines[0] != "dualnet-manifest-v1") return null
            val fields = HashMap<String, String>(lines.size)
            for (i in 1 until lines.size) {
                val eq = lines[i].indexOf('=')
                if (eq <= 0) return null
                fields[lines[i].substring(0, eq)] = lines[i].substring(eq + 1)
            }
            val url = fields["url"] ?: return null
            val total = fields["total"]?.toLongOrNull() ?: return null
            val etag = fields["etag"]?.takeIf { it.isNotEmpty() }
            val lastModified = fields["lastModified"]?.takeIf { it.isNotEmpty() }
            val blockSize = fields["blockSize"]?.toLongOrNull() ?: return null
            val completedRaw = fields["completed"] ?: return null
            if (total <= 0 || blockSize <= 0) return null
            if (completedRaw.any { it != '0' && it != '1' }) return null
            val completed = completedRaw.map { it == '1' }
            // Cross-check block count against plan size for total/blockSize.
            val expectedBlocks = ChunkPlanner.plan(total, blockSize).size
            if (completed.size != expectedBlocks) return null
            return DownloadManifest(url, total, etag, blockSize, completed, lastModified)
        }
    }
}

```
`app/src/main/java/dev/dualnet/engine/DownloadProgress.kt`:

```kt
package dev.dualnet.engine

import dev.dualnet.core.network.Transport
import java.io.File

enum class DownloadState { PROBING, DOWNLOADING, PAUSED, COMPLETE, FAILED, CANCELLED }

/** Immutable progress snapshot emitted ~2x/sec by the engine ticker. */
data class DownloadProgress(
    val state: DownloadState,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val bytesByTransport: Map<Transport, Long>,
    val speedBpsByTransport: Map<Transport, Long>,
    val combinedSpeedBps: Long,
    val completedBlocks: Int,
    val totalBlocks: Int,
    val elapsedMs: Long = 0L,
    /** Elapsed since first byte transferred (excludes probing); for completion averages. */
    val transferElapsedMs: Long = 0L,
    /** Bytes transferred in THIS session (excludes resumed bytes); completion averages must use this. */
    val sessionBytes: Long = 0L,
    val error: String? = null,
    /** Resolved filename (from Content-Disposition or torrent metadata) when known. */
    val fileName: String? = null,
)

data class DownloadResult(
    val state: DownloadState,
    /** Final published file on COMPLETE; staging file otherwise. */
    val file: File,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val error: String? = null,
    /** MediaStore Downloads URI when published there (BUG-05); null on app-private fallback. */
    val publishedUri: android.net.Uri? = null,
)

data class DownloadRequest(
    val url: String,
    /** Final destination file (engine stages to `<dest>.download` then renames). */
    val destFile: File,
    val allowCellular: Boolean,
    val streamsPerNetwork: Int = 4,
    /**
     * Folder the user picked in Settings, when one is chosen and still granted.
     * Null keeps the MediaStore `Download/DualNet/` behaviour. Staging, resume
     * and block accounting never depend on it.
     */
    val destTreeUri: android.net.Uri? = null,
    val onProgress: (DownloadProgress) -> Unit = {},
)

```
`app/src/main/java/dev/dualnet/engine/HttpResponseValidation.kt`:

```kt
package dev.dualnet.engine

import dev.dualnet.core.storage.sanitizeName
import java.net.URLDecoder
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Locale
import java.util.TimeZone

/** Parsed HTTP `Content-Range: bytes <start>-<end>/<total|*>`. */
data class ContentRange(
    val start: Long,
    val end: Long,
    /** Null when the server sent `*`. */
    val total: Long?,
)

/** Pure HTTP metadata parsers ported from Plexo (`fileVersion.ts`, `contentDisposition.ts`, `chunkDownloader.ts`). */
object HttpMeta {

    private val CONTENT_RANGE_REGEX =
        Regex("^\\s*bytes\\s+(\\d+)-(\\d+)/(\\d+|\\*)\\s*$", RegexOption.IGNORE_CASE)

    fun parseContentRange(header: String?): ContentRange? {
        if (header.isNullOrBlank()) return null
        val match = CONTENT_RANGE_REGEX.matchEntire(header) ?: return null
        val start = match.groupValues[1].toLongOrNull() ?: return null
        val end = match.groupValues[2].toLongOrNull() ?: return null
        if (end < start) return null
        val rawTotal = match.groupValues[3]
        val total = if (rawTotal == "*") null else rawTotal.toLongOrNull() ?: return null
        return ContentRange(start, end, total)
    }

    /**
     * Strip weak-validator prefixes (`W/`), surrounding quotes, and content-coding
     * suffixes (`-gzip`, `-br`, etc.) that vary across load-balanced nodes without
     * changing the underlying bytes.
     */
    fun normalizeEtag(etag: String?): String? {
        val raw = etag?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        var s = raw
        if (s.startsWith("W/", ignoreCase = true)) s = s.substring(2).trimStart()
        if (s.length >= 2 && s.startsWith('"') && s.endsWith('"')) {
            s = s.substring(1, s.length - 1)
        }
        s = s.replace(Regex("[-;](gzip|br|deflate|zstd)$", RegexOption.IGNORE_CASE), "")
        return s.takeIf { it.isNotEmpty() }
    }

    private val ZERO_BYTE_RANGE_REGEX = Regex("^\\s*bytes\\s+\\*/0\\s*$", RegexOption.IGNORE_CASE)

    fun isZeroByteContentRange(header: String?): Boolean =
        header != null && ZERO_BYTE_RANGE_REGEX.matches(header)

    fun etagsCompatible(a: String?, b: String?): Boolean {
        val na = normalizeEtag(a) ?: return true
        val nb = normalizeEtag(b) ?: return true
        return na == nb
    }

    /**
     * Port of Plexo's `compareVersion`: checks ETag first, falling back to `Last-Modified`
     * when neither side provides an ETag (or comparing both validators consistently).
     */
    fun validatorsCompatible(
        expectedEtag: String?,
        expectedLastModified: String?,
        seenEtag: String?,
        seenLastModified: String?,
    ): Boolean {
        val e1 = normalizeEtag(expectedEtag)
        val e2 = normalizeEtag(seenEtag)
        if (e1 != null && e2 != null) return e1 == e2
        val m1 = expectedLastModified?.trim()?.takeIf { it.isNotEmpty() }
        val m2 = seenLastModified?.trim()?.takeIf { it.isNotEmpty() }
        if (m1 != null && m2 != null) return m1 == m2
        return true
    }

    /**
     * Plexo #156: detect hosts (e.g. pCloud) that issue a distinct ETag per requested byte range.
     * Repeating the first range yields the same ETag while asking the second range returns a
     * different non-empty ETag (unlike load-balanced nodes where even a repeat differs).
     */
    fun isPerRangeEtag(
        firstRangeZeroEtag: String?,
        repeatRangeZeroEtag: String?,
        nextRangeEtag: String?,
    ): Boolean {
        val e0 = normalizeEtag(firstRangeZeroEtag) ?: return false
        val r0 = normalizeEtag(repeatRangeZeroEtag) ?: return false
        val e1 = normalizeEtag(nextRangeEtag) ?: return false
        return r0 == e0 && e1 != e0
    }

    /** Transient server/gateway errors worth waiting out up to the server-busy budget (Plexo `HttpStatusError.transient`). */
    fun isTransientStatus(code: Int): Boolean = code in TRANSIENT_STATUS_CODES

    /** Permanent HTTP client errors where retrying the exact URL cannot succeed. */
    fun isPermanentClientError(code: Int): Boolean = code in PERMANENT_CLIENT_ERROR_CODES

    private val TRANSIENT_STATUS_CODES = setOf(408, 429, 500, 502, 503, 504)
    private val PERMANENT_CLIENT_ERROR_CODES = setOf(400, 401, 403, 404, 410, 414, 451)

    /** Parse `Retry-After` (delta-seconds or HTTP-date) in milliseconds. */
    fun parseRetryAfterMs(header: String?, nowMs: Long = System.currentTimeMillis()): Long {
        val trimmed = header?.trim()?.takeIf { it.isNotEmpty() } ?: return 0L
        trimmed.toLongOrNull()?.let { seconds ->
            return (seconds * 1_000L).coerceAtLeast(0L)
        }
        val patterns = listOf(
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "EEEE, dd-MMM-yy HH:mm:ss zzz",
            "EEE MMM d HH:mm:ss yyyy",
        )
        for (pattern in patterns) {
            val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("GMT")
            }
            val parsed = runCatching { fmt.parse(trimmed)?.time }.getOrNull()
            if (parsed != null) return (parsed - nowMs).coerceAtLeast(0L)
        }
        return 0L
    }

    private val EXT_PARAM_REGEX = Regex("^([A-Za-z0-9_-]+)'[^']*'([^;\\s]+)")
    private val PARAM_REGEX = Regex(
        "(?:^|;)[ \\t]*([!#$%&'*+.^_`|~0-9a-z-]+)[ \\t]*=[ \\t]*((\"(?:[^\"\\\\]|\\\\.)*\")|([^; \\t](?:[^;]*[^; \\t])?))",
        RegexOption.IGNORE_CASE,
    )
    private val ENCODED_WORD_REGEX = Regex("^=\\?([^?]+)\\?([bBqQ])\\?([^?]*)\\?=$")
    private val HAS_ENCODED_WORD = Regex("=\\?[^?]+\\?[bBqQ]\\?[^?]*\\?=")

    /**
     * Extract a sanitised filename from `Content-Disposition` (RFC 6266 / RFC 5987
     * `filename*`, quoted/unquoted `filename`, and RFC 2047 encoded words).
     */
    fun parseContentDispositionFilename(disposition: String?): String? {
        if (disposition.isNullOrBlank()) return null
        val params = LinkedHashMap<String, Pair<String, Boolean>>()
        var firstQuotedFilename: String? = null
        for (match in PARAM_REGEX.findAll(disposition)) {
            val key = match.groupValues[1].lowercase(Locale.US)
            val raw = match.groupValues[2]
            val quoted = match.groupValues[3].isNotEmpty()
            if (key == "filename" && quoted && firstQuotedFilename == null) {
                firstQuotedFilename = raw
            }
            if (key == "filename*" && (quoted || !EXT_PARAM_REGEX.containsMatchIn(raw))) continue
            params.putIfAbsent(key, raw to quoted)
        }

        val extended = params["filename*"]?.first
        val extMatch = extended?.let { EXT_PARAM_REGEX.matchEntire(it) }
        if (extMatch != null) {
            val charset = extMatch.groupValues[1]
            val encoded = extMatch.groupValues[2]
            val decoded = if (charset.equals("iso-8859-1", ignoreCase = true)) {
                decodePercentBytes(encoded, Charsets.ISO_8859_1)
            } else {
                runCatching { URLDecoder.decode(encoded.replace("+", "%2B"), "UTF-8") }.getOrElse { encoded }
            }
            return cleanDispositionName(decoded)
        }

        val quotedRaw = firstQuotedFilename
        if (quotedRaw != null && quotedRaw.length >= 2) {
            val unescaped = quotedRaw.substring(1, quotedRaw.length - 1)
                .replace(Regex("\\\\(.)"), "$1")
            if (unescaped.isNotEmpty()) {
                val decoded = runCatching {
                    URLDecoder.decode(unescaped.replace("+", "%2B"), "UTF-8")
                }.getOrElse { unescaped }
                return cleanDispositionName(decodeRfc2047Filename(decoded))
            }
        }

        val token = params["filename"]?.takeIf { !it.second }?.first
        if (!token.isNullOrEmpty()) {
            val decoded = runCatching {
                URLDecoder.decode(token.replace("+", "%2B"), "UTF-8")
            }.getOrElse { token }
            return cleanDispositionName(decodeRfc2047Filename(decoded))
        }
        return null
    }

    private fun cleanDispositionName(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val sanitized = sanitizeName(trimmed)
        return sanitized.takeIf { it != "download" || trimmed == "download" }?.take(80)
    }

    private fun decodePercentBytes(input: String, charset: Charset): String {
        val bytes = java.io.ByteArrayOutputStream(input.length)
        var i = 0
        while (i < input.length) {
            if (input[i] == '%' && i + 2 < input.length) {
                val v = input.substring(i + 1, i + 3).toIntOrNull(16)
                if (v != null) {
                    bytes.write(v)
                    i += 3
                    continue
                }
            }
            bytes.write(input[i].code and 0xFF)
            i++
        }
        return String(bytes.toByteArray(), charset)
    }

    private fun decodeRfc2047Filename(name: String): String {
        val trimmed = name.trim()
        if (!HAS_ENCODED_WORD.containsMatchIn(trimmed)) return name
        val parts = trimmed.split(Regex("(?<=\\s)|(?=\\s)"))
        val tokens = mutableListOf<String>()
        val ws = Regex("^\\s+$")
        val merged = mutableListOf<String>()
        for (p in parts) {
            if (p.isEmpty()) continue
            if (merged.isNotEmpty() && ws.matches(merged.last()) && ws.matches(p)) {
                merged[merged.lastIndex] = merged.last() + p
            } else if (merged.isNotEmpty() && !ws.matches(merged.last()) && !ws.matches(p)) {
                merged[merged.lastIndex] = merged.last() + p
            } else {
                merged += p
            }
        }
        var sawEncoded = false
        for (i in merged.indices) {
            val part = merged[i]
            if (ws.matches(part)) {
                val prev = merged.getOrNull(i - 1)
                val next = merged.getOrNull(i + 1)
                if (prev != null && next != null &&
                    ENCODED_WORD_REGEX.matches(prev) && ENCODED_WORD_REGEX.matches(next)
                ) {
                    continue
                }
                tokens += part
                continue
            }
            if (ENCODED_WORD_REGEX.matches(part)) {
                val decoded = decodeRfc2047Word(part) ?: return name
                sawEncoded = true
                tokens += decoded
            } else {
                tokens += part
            }
        }
        return if (sawEncoded) tokens.joinToString("") else name
    }

    private fun decodeRfc2047Word(word: String): String? {
        val m = ENCODED_WORD_REGEX.matchEntire(word.trim()) ?: return null
        val charsetName = m.groupValues[1]
        val enc = m.groupValues[2].uppercase(Locale.US)
        val text = m.groupValues[3]
        val rawBytes = if (enc == "B") {
            if (text.length % 4 != 0 || !Regex("^[A-Za-z0-9+/]*={0,2}$").matches(text)) return null
            runCatching { Base64.getDecoder().decode(text) }.getOrNull() ?: return null
        } else {
            if (Regex("=(?![0-9A-Fa-f]{2})").containsMatchIn(text)) return null
            val out = java.io.ByteArrayOutputStream(text.length)
            var i = 0
            while (i < text.length) {
                val c = text[i]
                when {
                    c == '_' -> { out.write(' '.code); i++ }
                    c == '=' && i + 2 < text.length -> {
                        out.write(text.substring(i + 1, i + 3).toInt(16))
                        i += 3
                    }
                    else -> { out.write(c.code and 0xFF); i++ }
                }
            }
            out.toByteArray()
        }
        return runCatching {
            val cs = Charset.forName(charsetName)
            cs.newDecoder()
                .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
                .decode(java.nio.ByteBuffer.wrap(rawBytes))
                .toString()
        }.getOrNull()
    }
}

```
`app/src/main/java/dev/dualnet/engine/PeerAttribution.kt`:

```kt
package dev.dualnet.engine

import dev.dualnet.core.network.Transport

/**
 * Splits swarm traffic by the local IP each peer connection arrived on — the
 * same per-wire accounting Plexo does. Pure so the both-radios case can be
 * proven on the JVM; libtorrent only supplies the peer facts.
 */
object PeerAttribution {

    /** One connected peer: the local address it is bound to, plus its counters. */
    data class Peer(
        val localIp: String?,
        val totalDownload: Long,
        val downSpeed: Long,
        /** Remote endpoint ("ip:port") identifying this connection, for cumulative tracking. */
        val remote: String = "",
        val localPort: Int = 0,
    )

    data class Split(
        val wifiBytes: Long = 0L,
        val cellBytes: Long = 0L,
        val wifiSpeed: Long = 0L,
        val cellSpeed: Long = 0L,
        val sendingPeers: Int = 0,
    )

    /**
     * Peers whose local endpoint is not (yet) reported are folded into the only
     * held radio when exactly one is bonded: with a single source address every
     * such socket can only be on that wire.
     */
    fun split(peers: List<Peer>, ipTransport: Map<String, Transport>): Split {
        var wifiBytes = 0L
        var cellBytes = 0L
        var wifiSpeed = 0L
        var cellSpeed = 0L
        var otherBytes = 0L
        var otherSpeed = 0L
        for (peer in peers) {
            when (ipTransport[peer.localIp]) {
                Transport.WIFI -> {
                    wifiBytes += peer.totalDownload
                    wifiSpeed += peer.downSpeed
                }
                Transport.CELLULAR -> {
                    cellBytes += peer.totalDownload
                    cellSpeed += peer.downSpeed
                }
                else -> {
                    otherBytes += peer.totalDownload
                    otherSpeed += peer.downSpeed
                }
            }
        }
        if (ipTransport.size == 1) {
            if (ipTransport.values.first() == Transport.WIFI) {
                wifiBytes += otherBytes
                wifiSpeed += otherSpeed
            } else {
                cellBytes += otherBytes
                cellSpeed += otherSpeed
            }
        }
        return Split(wifiBytes, cellBytes, wifiSpeed, cellSpeed)
    }
}

/**
 * Cumulative version of [PeerAttribution.split]: libtorrent's per-peer
 * `total_download` resets whenever a connection churns, so the plain split
 * sum goes *backwards* as peers disconnect/reconnect and every rate derived
 * from its delta swings wildly (137 MB → 52 MB → 5 MB in one swarm sample
 * sequence on device). This tracker keeps the last counter for each active
 * connection, so reconnects with reused endpoints are counted separately.
 */
class CumulativeSplit(private val ipTransport: Map<String, Transport>) {

    private val lastDownload = HashMap<Triple<String?, Int, String>, Long>()
    private var wifiCum = 0L
    private var cellCum = 0L

    fun totals(): PeerAttribution.Split = PeerAttribution.Split(wifiBytes = wifiCum, cellBytes = cellCum)

    fun sample(peers: List<PeerAttribution.Peer>): PeerAttribution.Split {
        var wifiSpeed = 0L
        var cellSpeed = 0L
        var sendingPeers = 0
        val seen = mutableSetOf<Triple<String?, Int, String>>()
        val onlyTransport = ipTransport.values.firstOrNull()?.takeIf { transport ->
            ipTransport.values.all { it == transport }
        }
        for (peer in peers) {
            if (peer.downSpeed > 0) sendingPeers++
            val localIp = peer.localIp?.removePrefix("::ffff:")
            val key = Triple(localIp, peer.localPort, peer.remote)
            seen += key
            val prev = lastDownload.put(key, peer.totalDownload) ?: 0L
            val delta = if (peer.totalDownload >= prev) peer.totalDownload - prev else peer.totalDownload
            val effective = ipTransport[localIp]
                ?: onlyTransport.takeIf { localIp == null }
            when (effective) {
                Transport.WIFI -> wifiSpeed += peer.downSpeed
                Transport.CELLULAR -> cellSpeed += peer.downSpeed
                else -> Unit
            }
            if (effective == null) continue
            when (effective) {
                Transport.WIFI -> wifiCum += delta
                Transport.CELLULAR -> cellCum += delta
                Transport.OTHER -> Unit
            }
        }
        lastDownload.keys.retainAll(seen)
        return PeerAttribution.Split(wifiCum, cellCum, wifiSpeed, cellSpeed, sendingPeers)
    }
}

```
`app/src/main/java/dev/dualnet/engine/SpeedSampler.kt`:

```kt
package dev.dualnet.engine

import dev.dualnet.core.network.Transport

/**
 * Per-wire and combined speed from byte counters (pure, JVM-testable).
 *
 * Caller passes the clock, so the resumed-run baseline (BUG-26) can be proven
 * without a device: the first sample after [seedResumed] must read zero, not
 * "every resumed byte arrived in the last window".
 */
class SpeedSampler(/** EMA weight for the newest window; 0.35 keeps the display steady. */
    private val alpha: Double = 0.35,
) {
    private var lastAtMs = -1L
    private var lastByTransport: Map<Transport, Long> = emptyMap()
    private var lastTotal = 0L
    private var smoothedCombined = 0.0
    private var combinedPrimed = false
    private val smoothedByTransport = mutableMapOf<Transport, Double>()

    /** A resumed run already has [bytes] on disk: count them as the baseline. */
    fun seedResumed(bytes: Long) {
        lastTotal = bytes
    }

    /** @return per-transport speeds and the combined speed, in bytes/second. */
    fun sample(nowMs: Long, current: Map<Transport, Long>, totalNow: Long): Sample {
        if (lastAtMs < 0L) {
            // First call only establishes the baseline: no window has elapsed yet.
            lastAtMs = nowMs
            lastByTransport = current
            lastTotal = totalNow
            return Sample(current.keys.associateWith { 0L }, 0L)
        }
        val dt = (nowMs - lastAtMs).coerceAtLeast(1L)
        val instant = current.mapValues { (transport, value) ->
            val prev = lastByTransport[transport] ?: value
            (value - prev).coerceAtLeast(0L) * 1000.0 / dt
        }
        val speeds = current.keys.associateWith { transport ->
            val prev = smoothedByTransport[transport] ?: (instant[transport] ?: 0.0)
            val next = prev * (1 - alpha) + (instant[transport] ?: 0.0) * alpha
            smoothedByTransport[transport] = next
            next.toLong()
        }
        val instantCombined = (totalNow - lastTotal).coerceAtLeast(0L) * 1000.0 / dt
        // Prime on the first real window, exactly like the per-radio values, so
        // combined == sum(radios) from the first sample instead of being damped
        // to alpha while the radios are not.
        smoothedCombined = if (combinedPrimed) {
            smoothedCombined * (1 - alpha) + instantCombined * alpha
        } else {
            combinedPrimed = true
            instantCombined
        }
        lastAtMs = nowMs
        lastByTransport = current
        lastTotal = totalNow
        return Sample(speeds, smoothedCombined.toLong())
    }

    data class Sample(val byTransport: Map<Transport, Long>, val combined: Long)
}

```
`app/src/main/java/dev/dualnet/engine/StreamGovernor.kt`:

```kt
package dev.dualnet.engine

/**
 * Adaptive per-network stream controller (pure, JVM-testable).
 *
 * Adding streams only helps while per-stream throughput holds: once one more
 * stream cuts per-stream throughput, the path is saturated and the extra
 * stream just adds contention, memory and context switches. So the governor
 * grows additively while efficiency holds, reverts and marks the path
 * saturated when it drops, and shrinks when a path stalls (stall refresh).
 */
class StreamGovernor(
    private val minStreams: Int = 1,
    private val maxStreams: Int = 4,
) {
    private var lastPerStreamPerMs = 0.0
    private var lastTotalPerMs = 0.0
    private var lastStreams = 0
    private var saturated = false
    private var stallWindows = 0

    /**
     * Highest stream count that has not yet proved saturated. Growth stops here,
     * so a path settles at its real ceiling instead of re-growing into a level
     * that was already shown to hurt.
     */
    private var ceiling = maxStreams

    /** Consecutive healthy windows at [ceiling]; a long streak re-probes one level. */
    private var healthyAtCeiling = 0

    /**
     * Next stream count for one network, given what it moved in the last window.
     *
     * @param currentStreams streams allowed during that window
     * @param bytes bytes that network transferred in the window
     * @param windowMs window length in milliseconds
     */
    fun next(currentStreams: Int, bytes: Long, windowMs: Long): Int {
        require(windowMs > 0L) { "windowMs must be > 0" }
        val streams = currentStreams.coerceIn(minStreams, maxStreams)
        if (bytes <= 0L) {
            // Nothing moved: give the path fewer streams and clear the old
            // throughput baseline so recovery re-baselines cleanly.
            stallWindows++
            lastPerStreamPerMs = 0.0
            lastTotalPerMs = 0.0
            lastStreams = streams
            return maxOf(minStreams, streams - 1)
        }
        stallWindows = 0
        val totalPerMs = bytes.toDouble() / windowMs.toDouble()
        val perStream = totalPerMs / streams.toDouble()
        val grew = lastStreams > 0 && streams > lastStreams
        val efficiency = if (lastPerStreamPerMs > 0.0) perStream / lastPerStreamPerMs else 1.0
        val totalGain = if (lastTotalPerMs > 0.0) totalPerMs / lastTotalPerMs else 1.0
        val result = when {
            // Require at least +10% total throughput gain when adding streams:
            // going 1 -> 2 streams with +65% total bandwidth is a clear win
            // even though per-stream bandwidth drops to 82.5%.
            grew && totalGain < 1.10 && efficiency < 0.85 -> {
                saturated = true
                ceiling = maxOf(minStreams, streams - 1)
                maxOf(minStreams, streams - 1)
            }
            efficiency >= 0.95 || (grew && totalGain >= 1.10) -> {
                saturated = false
                if (streams < ceiling) {
                    streams + 1
                } else {
                    healthyAtCeiling++
                    if (healthyAtCeiling >= REPROBE_WINDOWS && ceiling < maxStreams) {
                        healthyAtCeiling = 0
                        ceiling += 1
                        streams + 1
                    } else {
                        streams
                    }
                }
            }
            else -> streams
        }
        lastPerStreamPerMs = perStream
        lastTotalPerMs = totalPerMs
        lastStreams = streams
        return result
    }

    /**
     * Called after the caller refreshed this path's stalled calls, so the quiet
     * count restarts instead of re-triggering a refresh on every tick.
     */
    fun onRefreshed(currentStreams: Int) {
        stallWindows = 0
        lastPerStreamPerMs = 0.0
        lastTotalPerMs = 0.0
        lastStreams = currentStreams
    }

    /** Back off stream ceiling and reset throughput baseline after server 429/503 throttling. */
    fun onRateLimited(currentStreams: Int): Int {
        val reduced = maxOf(minStreams, currentStreams / 2).let {
            if (it == currentStreams && currentStreams > minStreams) currentStreams - 1 else it
        }
        saturated = true
        ceiling = reduced
        healthyAtCeiling = 0
        onRefreshed(reduced)
        return reduced
    }

    fun isSaturated(): Boolean = saturated
    fun quietWindows(): Int = stallWindows

    companion object {
        /** Healthy windows at the ceiling before one level is re-probed (~20 s). */
        private const val REPROBE_WINDOWS = 10
    }
}

```
`app/src/main/java/dev/dualnet/engine/TorrentEngine.kt`:

```kt
package dev.dualnet.engine

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.os.SystemClock
import android.util.Log
import com.frostwire.jlibtorrent.AddTorrentParams
import com.frostwire.jlibtorrent.AlertListener
import com.frostwire.jlibtorrent.SessionManager
import com.frostwire.jlibtorrent.SessionParams
import com.frostwire.jlibtorrent.SettingsPack
import com.frostwire.jlibtorrent.Sha1Hash
import com.frostwire.jlibtorrent.TorrentHandle
import com.frostwire.jlibtorrent.TorrentInfo
import com.frostwire.jlibtorrent.TorrentStatus
import com.frostwire.jlibtorrent.alerts.Alert
import com.frostwire.jlibtorrent.alerts.AlertType
import com.frostwire.jlibtorrent.alerts.SaveResumeDataAlert
import com.frostwire.jlibtorrent.swig.peer_info_vector
import com.frostwire.jlibtorrent.swig.settings_pack
import com.frostwire.jlibtorrent.swig.torrent_flags_t
import dev.dualnet.core.http.PerNetworkClientFactory
import dev.dualnet.core.network.HeldNetwork
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.network.Transport
import dev.dualnet.core.storage.DownloadFolder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking
import okhttp3.Request
import java.io.File
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

private enum class TorrentStopMode { NONE, PAUSE, CANCEL }

internal fun torrentRadioAddresses(addresses: List<InetAddress>): List<InetAddress> {
    val usable = addresses.filter {
        !it.isLinkLocalAddress && !it.isLoopbackAddress && !it.isMulticastAddress && !it.isAnyLocalAddress
    }
    val address = usable.firstOrNull { it is Inet4Address }
        ?: usable.firstOrNull {
            it is Inet6Address && !it.isSiteLocalAddress && (it.address[0].toInt() and 0xfe) != 0xfc
        }
    return listOfNotNull(address)
}

/**
 * BitTorrent backend (magnet links) on libtorrent 2.x via jlibtorrent.
 *
 * Bonding mirrors desktop Plexo: peer connections are spread across the
 * selected networks instead of only the default route. Android apps cannot
 * pin native sockets per-network the way desktop SO_BINDTODEVICE does, so
 * libtorrent outgoing sockets are bound to each held network's local IPs
 * (`outgoing_interfaces`) and both radios are held open for the download.
 * The Wi-Fi/cellular split shown in the UI sums per-peer bytes by the
 * local endpoint each connection arrived on; totals stay exact.
 */
class TorrentEngine(context: Context) : DownloadBackend {

    private val appContext = context.applicationContext

    private val stopMode = AtomicReference(TorrentStopMode.NONE)
    private val session = SessionManager()

    @Volatile private var handle: TorrentHandle? = null
    @Volatile private var acquireJob: Job? = null

    /** Cumulative per-radio attribution (libtorrent counters reset on churn). */
    @Volatile private var splitAccumulator: CumulativeSplit? = null

    /** Folder libtorrent actually writes into; may differ from the dn-derived name. */
    @Volatile private var contentPath: File? = null
    @Volatile private var resolvedHash: String? = null

    fun producedContent(): File? = contentPath
    fun resolvedInfoHash(): String? = resolvedHash

    override fun pause() {
        stopMode.set(TorrentStopMode.PAUSE)
        acquireJob?.cancel()
    }

    override fun cancel() {
        stopMode.set(TorrentStopMode.CANCEL)
        acquireJob?.cancel()
    }

    override fun discard(destFile: File) {
        runCatching { destFile.deleteRecursively() }
        contentPath?.takeIf { it.absolutePath != destFile.absolutePath }
            ?.let { runCatching { it.deleteRecursively() } }
    }

    fun download(request: DownloadRequest): DownloadResult =
        download(request, deferCompleteEmit = request.destTreeUri != null)

    fun download(request: DownloadRequest, deferCompleteEmit: Boolean): DownloadResult {
        stopMode.set(TorrentStopMode.NONE)
        resolvedHash = null
        val maxPeers = TorrentPeerLimit.read(appContext.getSharedPreferences(DownloadFolder.PREFS, Context.MODE_PRIVATE))
        val saveRoot = request.destFile.parentFile
            ?: return fail(request, "no destination folder for the torrent")
        saveRoot.mkdirs()
        val isMagnet = request.url.startsWith("magnet:", ignoreCase = true)
        val initialHashHex = if (isMagnet) {
            magnetInfoHash(request.url) ?: return fail(request, "magnet link has no btih info hash")
        } else {
            null
        }

        val startedAt = SystemClock.elapsedRealtime()
        emit(request, DownloadState.PROBING, -1L, 0L, 0L, startedAt)

        val registry = NetworkRegistry(appContext)
        val held = mutableListOf<HeldNetwork>()
        val cellularRequest = if (request.allowCellular) registry.keepCellularAvailable() else null
        return try {
            val ipTransport = mutableMapOf<String, Transport>()
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val transports = if (request.allowCellular) listOf(Transport.WIFI, Transport.CELLULAR)
                else listOf(Transport.WIFI)

            fun bindings(networks: Map<Transport, Network>): Map<Transport, RadioBinding> =
                networks.mapNotNull { (transport, network) ->
                    val addresses = torrentRadioAddresses(
                        cm.getLinkProperties(network)?.linkAddresses.orEmpty().map { it.address },
                    )
                    addresses.takeIf { it.isNotEmpty() }?.let { transport to RadioBinding(network, it) }
                }.toMap()

            fun bindingSettings(radios: Map<Transport, RadioBinding>, pack: SettingsPack): SettingsPack {
                ipTransport.clear()
                val endpoints = mutableListOf<String>()
                for ((transport, binding) in radios) {
                    for (address in binding.addresses) {
                        val ip = address.hostAddress?.substringBefore('%') ?: continue
                        ipTransport[ip] = transport
                        endpoints += if (address is Inet6Address) "[$ip]:0" else "$ip:0"
                    }
                }
                return pack.listenInterfaces(endpoints.joinToString(","))
                    .setString(settings_pack.string_types.outgoing_interfaces.swigValue(), ipTransport.keys.joinToString(","))
            }

            runCatching {
                registry.snapshot().forEach { entry ->
                    Log.i(
                        TAG,
                        "bonding: transport=${entry.transport} iface=${entry.interfaceName} " +
                            "INTERNET=${entry.internetCapable} VALIDATED=${entry.validated}",
                    )
                }
            }

            val acquired = runBlocking {
                val job = coroutineContext[Job]
                acquireJob = job
                try {
                    acquireRadios(registry, request.allowCellular)
                } catch (_: CancellationException) {
                    emptyList()
                } finally {
                    acquireJob = null
                }
            }
            held += acquired.map { it.second }

            when (stopMode.get()) {
                TorrentStopMode.PAUSE -> {
                    emit(request, DownloadState.PAUSED, -1L, 0L, 0L, startedAt)
                    return DownloadResult(DownloadState.PAUSED, request.destFile, -1L, 0L)
                }
                TorrentStopMode.CANCEL -> {
                    emit(request, DownloadState.CANCELLED, -1L, 0L, 0L, startedAt, "cancelled")
                    return DownloadResult(DownloadState.CANCELLED, request.destFile, -1L, 0L, "cancelled")
                }
                TorrentStopMode.NONE -> Unit
            }
            var radios = bindings(acquired.associate { (transport, network) -> transport to network.network })
            if (radios.isEmpty()) return fail(request, "no usable Wi-Fi or cellular address for the torrent")

            // Support direct HTTP/HTTPS .torrent links as well as magnet URIs.
            var resolvedTorrentInfo: TorrentInfo? = null
            val infoHashHex: String = initialHashHex ?: run {
                val net = held.firstOrNull()?.network ?: return fail(request, "no usable network to fetch .torrent")
                val bytes = fetchTorrentBytes(net, request.url, registry)
                    ?: return fail(request, "could not download valid .torrent metadata from URL")
                val ti = runCatching { TorrentInfo(bytes) }.getOrNull()
                    ?: return fail(request, "downloaded file is not a valid .torrent")
                resolvedTorrentInfo = ti
                ti.infoHashV1().toHex().lowercase()
            }
            resolvedHash = infoHashHex

            val savedTorrent = torrentMetaFile(saveRoot, infoHashHex)
            val savedResume = resumeDataFile(saveRoot, infoHashHex)
            resolvedTorrentInfo?.let { writeBytesAtomic(savedTorrent, it.bencode()) }
            val loadedInfo = resolvedTorrentInfo ?: savedTorrent.takeIf { it.exists() && it.length() > 0L }?.let { file ->
                runCatching { TorrentInfo(file) }.getOrNull()
            }

            val dhtPktCount = AtomicInteger(0)
            val pendingResumeLatch = AtomicReference<CountDownLatch?>(null)
            session.addListener(object : AlertListener {
                override fun types(): IntArray = intArrayOf(
                    AlertType.DHT_BOOTSTRAP.swig(),
                    AlertType.DHT_PKT.swig(),
                    AlertType.DHT_ERROR.swig(),
                    AlertType.TRACKER_ERROR.swig(),
                    AlertType.LISTEN_SUCCEEDED.swig(),
                    AlertType.LISTEN_FAILED.swig(),
                    AlertType.METADATA_RECEIVED.swig(),
                    AlertType.SAVE_RESUME_DATA.swig(),
                    AlertType.SAVE_RESUME_DATA_FAILED.swig(),
                )

                override fun alert(alert: Alert<*>) {
                    when (alert.type()) {
                        AlertType.METADATA_RECEIVED -> {
                            val h = handle ?: runCatching { session.find(Sha1Hash(infoHashHex)) }.getOrNull()
                            persistTorrentMeta(saveRoot, infoHashHex, h)
                        }
                        AlertType.SAVE_RESUME_DATA -> {
                            runCatching {
                                val params = (alert as? SaveResumeDataAlert)?.params() ?: return@runCatching
                                val bytes = AddTorrentParams.writeResumeData(params).bencode()
                                writeBytesAtomic(savedResume, bytes)
                            }
                            pendingResumeLatch.get()?.countDown()
                        }
                        AlertType.SAVE_RESUME_DATA_FAILED -> {
                            pendingResumeLatch.get()?.countDown()
                        }
                        else -> {
                            if (alert.type() == AlertType.DHT_PKT) {
                                val n = dhtPktCount.incrementAndGet()
                                if (n > 5 && n % 100 != 0) return
                            }
                            Log.i(TAG, "alert ${alert.type()} ${alert.message()}")
                        }
                    }
                }
            })

            val discovery = runCatching {
                val pack = SettingsPack()
                    .setBoolean(settings_pack.bool_types.enable_dht.swigValue(), true)
                    .setBoolean(settings_pack.bool_types.enable_lsd.swigValue(), true)
                    .setBoolean(settings_pack.bool_types.enable_upnp.swigValue(), true)
                    .setBoolean(settings_pack.bool_types.announce_to_all_trackers.swigValue(), true)
                    .setBoolean(settings_pack.bool_types.announce_to_all_tiers.swigValue(), true)
                    .setInteger(settings_pack.int_types.connections_limit.swigValue(), maxPeers)
                    .setInteger(settings_pack.int_types.mixed_mode_algorithm.swigValue(),
                        settings_pack.bandwidth_mixed_algo_t.prefer_tcp.swigValue())
                    .setInteger(settings_pack.int_types.max_out_request_queue.swigValue(), 1500)
                    .setInteger(settings_pack.int_types.torrent_connect_boost.swigValue(), 60)
                    .setString(
                        settings_pack.string_types.dht_bootstrap_nodes.swigValue(),
                        "router.bittorrent.com:6881,router.utorrent.com:6881,dht.transmissionbt.com:6881",
                    )
                session.start(SessionParams(bindingSettings(radios, pack)))
                session.startDht()
                Log.i(TAG, "bonding radios=${radios.keys} outgoingIps=${ipTransport.size} allowCellular=${request.allowCellular}")
                val cur = runCatching { session.settings() }.getOrNull()
                Log.i(
                    TAG,
                    "settingsApplied listen=${cur?.getString(settings_pack.string_types.listen_interfaces.swigValue())} " +
                        "outgoing=${cur?.getString(settings_pack.string_types.outgoing_interfaces.swigValue())} " +
                        "bootstrap=${cur?.getString(settings_pack.string_types.dht_bootstrap_nodes.swigValue())?.take(40)} " +
                        "enableDht=${cur?.getBoolean(settings_pack.bool_types.enable_dht.swigValue())} " +
                        "dhtRunning=${session.isDhtRunning()} " +
                        "connectionsLimit=${cur?.connectionsLimit()} downloadRateLimit=${cur?.downloadRateLimit()}",
                )
            }
            if (loadedInfo != null) {
                TorrentTrackers.DEFAULT_PUBLIC_TRACKERS.forEach { tracker ->
                    runCatching { loadedInfo.addTracker(tracker) }
                }
                val resumeArg = savedResume.takeIf { it.exists() && it.length() > 0L }
                session.download(loadedInfo, saveRoot, resumeArg, null, null, torrent_flags_t())
                Log.i(
                    TAG,
                    "torrent added from saved/direct info hash=$infoHashHex hasResume=${resumeArg != null} saveRoot=$saveRoot",
                )
            } else {
                session.download(magnetWithHttpTrackers(request.url), saveRoot, torrent_flags_t())
                Log.i(
                    TAG,
                    "magnet added infohash=$infoHashHex saveRoot=$saveRoot " +
                        "dht=${session.isDhtRunning()} err=${discovery.exceptionOrNull()?.message}",
                )
            }
            splitAccumulator = CumulativeSplit(ipTransport)
            pollSwarm(
                request, saveRoot, infoHashHex, Sha1Hash(infoHashHex),
                startedAt, ipTransport, deferCompleteEmit, pendingResumeLatch,
            ) {
                val networks = transports.mapNotNull { transport ->
                    registry.findConnected(transport)?.let { transport to it }
                }.toMap()
                val next = bindings(networks)
                if (next != radios) {
                    val previous = radios
                    val oldAddresses = ipTransport.toMap()
                    val applied = runCatching {
                        if (next.isEmpty()) {
                            session.pause()
                            ipTransport.clear()
                        } else {
                            session.applySettings(bindingSettings(next, SettingsPack()))
                            if (oldAddresses == ipTransport) session.reopenNetworkSockets()
                            if (previous.isEmpty()) session.resume()
                        }
                    }.onFailure { error ->
                        ipTransport.clear()
                        ipTransport.putAll(oldAddresses)
                        Log.w(TAG, "bonding update failed; keeping previous settings", error)
                    }.isSuccess
                    if (applied) {
                        radios = next
                        Log.i(TAG, "bonding changed ${previous.keys} -> ${next.keys}; outgoingIps=${ipTransport.size}")
                        if ((next.keys - previous.keys).isNotEmpty()) {
                            runCatching { handle?.forceReannounce() }
                                .onFailure { Log.w(TAG, "tracker reannounce failed", it) }
                            runCatching { handle?.forceDHTAnnounce() }
                                .onFailure { Log.w(TAG, "DHT reannounce failed", it) }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            val reason = e.message ?: e.javaClass.simpleName
            Log.e(TAG, "torrent failed: $reason", e)
            emit(request, DownloadState.FAILED, -1L, 0L, 0L, startedAt, reason)
            DownloadResult(DownloadState.FAILED, request.destFile, 0L, 0L, reason)
        } finally {
            runCatching { session.stop() }
            held.forEach { runCatching { it.close() } }
            cellularRequest?.close()
            runCatching { registry.close() }
        }
    }

    private data class RadioBinding(val network: Network, val addresses: List<InetAddress>)

    private suspend fun acquireRadios(
        registry: NetworkRegistry,
        allowCellular: Boolean,
    ): List<Pair<Transport, HeldNetwork>> = registry.acquireAvailable(
        allowCellular = allowCellular,
        wifiTimeoutMs = 15_000L,
        cellTimeoutMs = 30_000L,
        secondaryGraceMs = 2_000L,
    )

    /** Poll the swarm at 2 Hz until the torrent finishes, or pause/cancel is requested. */
    private fun pollSwarm(
        request: DownloadRequest,
        saveRoot: File,
        hashHex: String,
        hash: Sha1Hash,
        startedAt: Long,
        ipTransport: Map<String, Transport>,
        deferCompleteEmit: Boolean,
        pendingResumeLatch: AtomicReference<CountDownLatch?>,
        refreshInterfaces: () -> Unit,
    ): DownloadResult {
        var total = -1L
        var done = 0L
        var speed = 0L
        var lastLoggedAt = startedAt
        var lastResumeSavedAt = startedAt
        var content: File = request.destFile
        var torrentName: String? = null
        var wifiTotal = 0L
        var cellTotal = 0L
        var wifiSpeed = 0L
        var cellSpeed = 0L
        var lastSampleAt = startedAt
        var sessionBase = -1L
        var sessionStartAt = 0L
        var sendingPeers = 0
        var firstPayloadLogged = false
        var metadataPersistAttempted = false
        var lastInterfaceCheckAt = startedAt

        while (true) {
            when (stopMode.get()) {
                TorrentStopMode.PAUSE -> {
                    val h = handle
                    if (h != null) {
                        runCatching { h.pause() }
                        persistTorrentMeta(saveRoot, hashHex, h)
                        val latch = CountDownLatch(1)
                        pendingResumeLatch.set(latch)
                        runCatching {
                            h.saveResumeData(TorrentHandle.FLUSH_DISK_CACHE)
                            latch.await(1_500L, TimeUnit.MILLISECONDS)
                        }
                        pendingResumeLatch.set(null)
                    }
                    emit(
                        request, DownloadState.PAUSED, total, done, speed, startedAt,
                        wifiBytes = wifiTotal, cellBytes = cellTotal,
                        wifiSpeed = wifiSpeed, cellSpeed = cellSpeed,
                        sessionBase = sessionBase.coerceAtLeast(0L), sessionStartAt = sessionStartAt,
                        fileName = torrentName,
                    )
                    Log.i(TAG, "paused at $done/$total bytes (resumeSaved=${resumeDataFile(saveRoot, hashHex).exists()})")
                    return DownloadResult(DownloadState.PAUSED, content, total, done)
                }
                TorrentStopMode.CANCEL -> {
                    runCatching { handle?.let { session.remove(it) } }
                    clearResumeFiles(saveRoot, hashHex)
                    emit(
                        request, DownloadState.CANCELLED, total, done, speed, startedAt,
                        error = "cancelled", fileName = torrentName,
                    )
                    return DownloadResult(DownloadState.CANCELLED, content, total, done, "cancelled")
                }
                TorrentStopMode.NONE -> Unit
            }

            val now = SystemClock.elapsedRealtime()
            if (now - lastInterfaceCheckAt >= 1_000L) {
                lastInterfaceCheckAt = now
                refreshInterfaces()
            }
            if (handle == null) handle = session.find(hash)
            if (handle == null && SystemClock.elapsedRealtime() - startedAt > HANDLE_TIMEOUT_MS) {
                val reason = "torrent never appeared in the session — trackers and DHT unreachable"
                Log.e(TAG, reason)
                emit(request, DownloadState.FAILED, total, done, speed, startedAt, reason, fileName = torrentName)
                return DownloadResult(DownloadState.FAILED, content, total, done, reason)
            }
            val status: TorrentStatus? = runCatching { handle?.status() }.getOrNull()

            if (status != null) {
                total = status.totalWanted()
                done = status.totalWantedDone()
                val now = SystemClock.elapsedRealtime()
                if (!status.hasMetadata() && now - startedAt > METADATA_TIMEOUT_MS) {
                    val reason = "metadata never arrived — trackers and DHT unreachable on both networks"
                    Log.e(TAG, reason)
                    emit(request, DownloadState.FAILED, total, done, speed, startedAt, reason, fileName = torrentName)
                    return DownloadResult(DownloadState.FAILED, content, total, done, reason)
                }
                if (!firstPayloadLogged && status.totalPayloadDownload() > 0L) {
                    firstPayloadLogged = true
                    Log.i(TAG, "first payload elapsedMs=${now - startedAt}")
                }
                if (!metadataPersistAttempted && status.hasMetadata()) {
                    metadataPersistAttempted = true
                    persistTorrentMeta(saveRoot, hashHex, handle)
                }
                val torrentState = status.state()
                val isChecking = torrentState == TorrentStatus.State.CHECKING_FILES ||
                    torrentState == TorrentStatus.State.CHECKING_RESUME_DATA
                if (sessionBase < 0L && status.hasMetadata() && !isChecking) {
                    sessionBase = done
                    sessionStartAt = now
                }
                if (now - lastSampleAt >= 1_000L) {
                    val split = sampleByLocalIp(handle, ipTransport)
                    sendingPeers = split.sendingPeers
                    wifiSpeed = split.wifiSpeed
                    cellSpeed = split.cellSpeed
                    wifiTotal = split.wifiBytes
                    cellTotal = split.cellBytes
                    lastSampleAt = now
                }
                speed = status.downloadPayloadRate().coerceAtLeast(0).toLong()
                status.name()?.takeIf { it.isNotBlank() }?.let { name ->
                    torrentName = name
                    content = File(saveRoot, name)
                    contentPath = content
                }

                if (status.isFinished() || torrentState == TorrentStatus.State.SEEDING) {
                    runCatching { handle?.pause() }
                    clearResumeFiles(saveRoot, hashHex)
                    // Defer COMPLETE when the caller still needs to publish/move files to SAF or Downloads
                    // so UI doesn't report COMPLETE before the copy completes (or if copy fails).
                    val finalState = if (deferCompleteEmit) DownloadState.DOWNLOADING else DownloadState.COMPLETE
                    emit(
                        request, finalState, total, done, speed, startedAt,
                        wifiBytes = wifiTotal, cellBytes = cellTotal,
                        wifiSpeed = wifiSpeed, cellSpeed = cellSpeed,
                        sessionBase = sessionBase.coerceAtLeast(0L), sessionStartAt = sessionStartAt,
                        fileName = torrentName,
                    )
                    Log.i(TAG, "finished $done/$total into $content")
                    return DownloadResult(DownloadState.COMPLETE, content, total, done)
                }
                if (status.hasMetadata() && !isChecking && now - lastResumeSavedAt >= 20_000L) {
                    lastResumeSavedAt = now
                    runCatching { handle?.saveResumeData(TorrentHandle.ONLY_IF_MODIFIED) }
                }
                val state = if (status.hasMetadata()) DownloadState.DOWNLOADING else DownloadState.PROBING
                emit(
                    request, state, total, done, speed, startedAt,
                    wifiBytes = wifiTotal, cellBytes = cellTotal,
                    wifiSpeed = wifiSpeed, cellSpeed = cellSpeed,
                    sessionBase = sessionBase.coerceAtLeast(0L), sessionStartAt = sessionStartAt,
                    fileName = torrentName,
                )
                if (now - lastLoggedAt >= 10_000L) {
                    lastLoggedAt = now
                    Log.i(
                        TAG,
                        "state=${status.state()} metadata=${status.hasMetadata()} " +
                            "peers=${status.numPeers()} seeds=${status.numSeeds()} " +
                            "sendingPeers=$sendingPeers payloadBps=${status.downloadPayloadRate()} " +
                            "dht=${session.dhtNodes()} dhtRunning=${session.isDhtRunning()} done=$done/$total " +
                            "splitWifi=$wifiTotal splitCell=$cellTotal peersIps=${ipTransport.size}",
                    )
                }
            } else {
                emit(request, DownloadState.PROBING, total, done, speed, startedAt, fileName = torrentName)
            }
            Thread.sleep(500)
        }
    }

    /**
     * Read peer facts from libtorrent and attribute them to radios — the same
     * accounting Plexo does per wire (pure split lives in [PeerAttribution]).
     */
    private fun sampleByLocalIp(handle: TorrentHandle?, ipTransport: Map<String, Transport>): PeerAttribution.Split {
        val peers = peer_info_vector()
        try {
            if (handle == null || runCatching { handle.swig().get_peer_info(peers) }.isFailure) {
                return splitAccumulator?.totals() ?: PeerAttribution.Split()
            }
            val facts = ArrayList<PeerAttribution.Peer>(peers.size)
            for (i in 0 until peers.size) {
                val peer = peers[i]
                val localEndpoint = runCatching { peer.local_endpoint() }.getOrNull()
                facts += PeerAttribution.Peer(
                    localIp = runCatching { localEndpoint?.address()?.to_string()?.substringBefore('%') }.getOrNull(),
                    totalDownload = peer.total_download,
                    downSpeed = peer.payload_down_speed.toLong(),
                    remote = runCatching {
                        val ep = peer.remote_endpoint()
                        "${ep.address().to_string()}:${ep.port()}"
                    }.getOrNull() ?: "",
                    localPort = runCatching { localEndpoint?.port() }.getOrNull() ?: 0,
                )
            }
            return splitAccumulator?.sample(facts) ?: PeerAttribution.split(facts, ipTransport)
        } finally {
            runCatching { peers.delete() }
        }
    }

    private fun emit(
        request: DownloadRequest,
        state: DownloadState,
        total: Long,
        done: Long,
        speed: Long,
        startedAt: Long,
        error: String? = null,
        wifiBytes: Long = 0L,
        cellBytes: Long = 0L,
        wifiSpeed: Long = 0L,
        cellSpeed: Long = 0L,
        sessionBase: Long = 0L,
        sessionStartAt: Long = 0L,
        fileName: String? = null,
    ) {
        val elapsed = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(0L)
        val sessionBytes = (done - sessionBase).coerceAtLeast(0L)
        val transferElapsedMs = if (sessionStartAt > 0L) {
            (SystemClock.elapsedRealtime() - sessionStartAt).coerceAtLeast(0L)
        } else {
            elapsed
        }
        val hasSplit = wifiBytes > 0L || cellBytes > 0L
        runCatching {
            request.onProgress(
                DownloadProgress(
                    state = state,
                    totalBytes = total,
                    downloadedBytes = done,
                    bytesByTransport = if (hasSplit) {
                        mapOf(Transport.WIFI to wifiBytes, Transport.CELLULAR to cellBytes)
                    } else {
                        emptyMap()
                    },
                    speedBpsByTransport = if (hasSplit) {
                        mapOf(Transport.WIFI to wifiSpeed, Transport.CELLULAR to cellSpeed)
                    } else {
                        emptyMap()
                    },
                    combinedSpeedBps = speed,
                    completedBlocks = 0,
                    totalBlocks = 0,
                    elapsedMs = elapsed,
                    transferElapsedMs = transferElapsedMs,
                    sessionBytes = sessionBytes,
                    error = error,
                    fileName = fileName,
                ),
            )
        }
    }

    private fun fail(request: DownloadRequest, reason: String): DownloadResult {
        emit(request, DownloadState.FAILED, -1L, 0L, 0L, SystemClock.elapsedRealtime(), reason)
        return DownloadResult(DownloadState.FAILED, request.destFile, 0L, 0L, reason)
    }

    private fun fetchTorrentBytes(
        network: android.net.Network,
        url: String,
        registry: NetworkRegistry,
    ): ByteArray? {
        val client = PerNetworkClientFactory.clientFor(network, null, registry.interfaceResolver(network))
        return try {
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { response ->
                if (!response.isSuccessful) return null
                val len = response.body.contentLength()
                if (len > MAX_TORRENT_BYTES) return null
                val bytes = response.body.bytes()
                if (bytes.size > MAX_TORRENT_BYTES) null else bytes
            }
        } catch (_: Exception) {
            null
        } finally {
            PerNetworkClientFactory.shutdown(client)
        }
    }

    private fun persistTorrentMeta(saveRoot: File, hashHex: String, h: TorrentHandle?) {
        val target = torrentMetaFile(saveRoot, hashHex)
        if (target.exists()) return
        val bytes = runCatching { h?.torrentFileWithHashes()?.bencode() }.getOrNull()
            ?: runCatching { h?.torrentFile()?.bencode() }
                .onFailure { Log.w(TAG, "torrent meta save failed hash=$hashHex", it) }
                .getOrNull()
        if (bytes == null) {
            Log.w(TAG, "torrentFile() null/empty for $hashHex; metadata re-fetched next start")
            return
        }
        writeBytesAtomic(target, bytes)
        Log.i(TAG, "saved .torrent metadata (${bytes.size} bytes) for fast-resume ($hashHex)")
    }

    private fun writeBytesAtomic(target: File, bytes: ByteArray) {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, target.name + ".tmp")
        tmp.writeBytes(bytes)
        if (!tmp.renameTo(target)) {
            target.delete()
            tmp.renameTo(target)
        }
    }

    companion object {
        private const val TAG = "DualNetTorrent"
        private const val HANDLE_TIMEOUT_MS = 60_000L
        private const val METADATA_TIMEOUT_MS = 180_000L
        private const val MAX_TORRENT_BYTES = 10 * 1024 * 1024

        fun isTorrentUrl(url: String): Boolean {
            if (url.startsWith("magnet:", ignoreCase = true)) return true
            val path = url.substringBefore('?').substringBefore('#')
            return path.endsWith(".torrent", ignoreCase = true)
        }

        private fun resumeDir(saveRoot: File): File = File(saveRoot, ".dualnet-resume")
        private fun torrentMetaFile(saveRoot: File, hashHex: String): File = File(resumeDir(saveRoot), "$hashHex.torrent")
        private fun resumeDataFile(saveRoot: File, hashHex: String): File = File(resumeDir(saveRoot), "$hashHex.resume")

        fun clearResumeFiles(saveRoot: File, hashHex: String) {
            runCatching { torrentMetaFile(saveRoot, hashHex).delete() }
            runCatching { resumeDataFile(saveRoot, hashHex).delete() }
        }

        internal fun magnetWithHttpTrackers(uri: String): String =
            TorrentTrackers.enrichMagnetUri(uri)

        /** Extract the 40-char hex v1 info hash from a magnet URI (base32 is converted). */
        fun magnetInfoHash(uri: String): String? {
            if (!uri.startsWith("magnet:", ignoreCase = true)) return null
            val query = uri.substringAfter('?', "")
            for (param in query.split('&')) {
                if (!param.substringBefore('=').equals("xt", ignoreCase = true)) continue
                val value = param.substringAfter('=', "")
                if (!value.startsWith("urn:btih:", ignoreCase = true)) continue
                val raw = value.substring("urn:btih:".length)
                return when {
                    raw.length == 40 && raw.all { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' } ->
                        raw.lowercase()
                    raw.length == 32 -> base32ToHex(raw)
                    else -> null
                }
            }
            return null
        }

        private fun base32ToHex(input: String): String? {
            val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
            var buffer = 0L
            var bits = 0
            val out = StringBuilder()
            for (c in input.uppercase()) {
                val index = alphabet.indexOf(c)
                if (index < 0) return null
                buffer = (buffer shl 5) or index.toLong()
                bits += 5
                if (bits >= 8) {
                    bits -= 8
                    out.append(((buffer shr bits) and 0xFF).toInt().toString(16).padStart(2, '0'))
                }
            }
            return out.toString().takeIf { it.length == 40 }
        }
    }
}

```
`app/src/main/java/dev/dualnet/engine/TorrentPeerLimit.kt`:

```kt
package dev.dualnet.engine

import android.content.SharedPreferences

internal object TorrentPeerLimit {
    const val KEY = "torrent_max_peers"
    const val DEFAULT = 500
    const val MIN = 2
    const val MAX = 5_000

    fun parse(value: String): Int? = value.trim().toIntOrNull()?.takeIf { it in MIN..MAX }

    fun fromStored(value: Int): Int = value.takeIf { it in MIN..MAX } ?: DEFAULT

    fun read(prefs: SharedPreferences): Int =
        fromStored(runCatching { prefs.getInt(KEY, DEFAULT) }.getOrDefault(DEFAULT))
}

```
`app/src/main/java/dev/dualnet/engine/TorrentTrackers.kt`:

```kt
package dev.dualnet.engine

import java.net.URI
import java.net.URLEncoder

/**
 * Tracker URL normalization, validation, and deduplicated magnet enrichment
 * ported from Plexo (`torrentTrackers.ts`). Pure & JVM-testable.
 */
object TorrentTrackers {

    private val VALID_SCHEMES = setOf("http", "https", "udp")
    private const val MAX_URL_LENGTH = 2048

    val DEFAULT_PUBLIC_TRACKERS = listOf(
        "http://tracker.openbittorrent.com:80/announce",
        "http://tracker.opentrackr.org:1337/announce",
        "udp://tracker.opentrackr.org:1337/announce",
        "udp://open.demonii.com:1337/announce",
        "udp://tracker.torrent.eu.org:451/announce",
        "https://tracker.tamersunion.org:443/announce",
    )

    fun normalizeTrackerUrl(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim()?.takeIf { it.isNotEmpty() && it.length <= MAX_URL_LENGTH } ?: return null
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme !in VALID_SCHEMES) return null
        if (uri.host.isNullOrBlank()) return null
        return trimmed.trimEnd('/')
    }

    fun mergeTrackers(existing: List<String>, additional: List<String>): List<String> {
        val out = existing.toMutableList()
        val seen = HashSet<String>(existing.size + additional.size)
        for (url in existing) {
            seen += (normalizeTrackerUrl(url) ?: url).lowercase()
        }
        for (raw in additional) {
            val norm = normalizeTrackerUrl(raw) ?: continue
            if (seen.add(norm.lowercase())) {
                out += norm
            }
        }
        return out
    }

    fun enrichMagnetUri(magnetUri: String, extra: List<String> = DEFAULT_PUBLIC_TRACKERS): String {
        if (!magnetUri.startsWith("magnet:", ignoreCase = true)) return magnetUri
        val existing = Regex("[?&]tr=([^&]+)", RegexOption.IGNORE_CASE)
            .findAll(magnetUri)
            .mapNotNull { runCatching { java.net.URLDecoder.decode(it.groupValues[1], "UTF-8") }.getOrNull() }
            .mapNotNull(::normalizeTrackerUrl)
            .map { it.lowercase() }
            .toMutableSet()
        val builder = StringBuilder(magnetUri)
        for (raw in extra) {
            val norm = normalizeTrackerUrl(raw) ?: continue
            if (!existing.add(norm.lowercase())) continue
            val encoded = URLEncoder.encode(norm, "UTF-8")
            builder.append(if (builder.contains('?')) '&' else '?').append("tr=").append(encoded)
        }
        return builder.toString()
    }
}

```
`app/src/main/java/dev/dualnet/service/DownloadService.kt`:

```kt
package dev.dualnet.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import dev.dualnet.MainActivity
import dev.dualnet.core.format.SpeedFormat
import dev.dualnet.core.network.NetworkRegistry
import dev.dualnet.core.storage.DownloadFolder
import dev.dualnet.engine.DownloadBackend
import dev.dualnet.engine.DownloadEngine
import dev.dualnet.engine.DownloadProgress
import dev.dualnet.engine.DownloadRequest
import dev.dualnet.engine.DownloadResult
import dev.dualnet.engine.DownloadState
import dev.dualnet.engine.TorrentEngine
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/**
 * Foreground download service (BUG-01): owns the engine so downloads
 * continue with the screen off / app backgrounded, with a live
 * notification and persistent session state across Activity recreation.
 */
class DownloadService : Service() {

    companion object {
        const val ACTION_START = "dev.dualnet.action.START_DOWNLOAD"
        const val ACTION_PAUSE = "dev.dualnet.action.PAUSE_DOWNLOAD"
        const val ACTION_DISCARD = "dev.dualnet.action.DISCARD_DOWNLOAD"
        private const val CHANNEL_ID = "downloads"
        private const val NOTIFICATION_ID = 41
        private const val MAX_LOG_LINES = 40

        private const val KEY_PAUSED_URL = "session_paused_url"
        private const val KEY_PAUSED_DEST = "session_paused_dest"
        private const val KEY_PAUSED_CELLULAR = "session_paused_cellular"
        private const val KEY_PAUSED_PRODUCED = "session_paused_produced"
        private const val KEY_PAUSED_HASH = "session_paused_hash"

        data class SessionInfo(
            val url: String,
            val destPath: String,
            val allowCellular: Boolean,
            val fileName: String? = null,
            val producedPath: String? = null,
            val infoHash: String? = null,
        )

        @Volatile var latestProgress: DownloadProgress? = null
        @Volatile var listener: ((DownloadProgress) -> Unit)? = null
        @Volatile var lastResult: DownloadResult? = null
        @Volatile var engine: DownloadBackend? = null
        @Volatile var running: Boolean = false
        /** True only while an active transfer is executing (cleared before post-stop cleanup). */
        @Volatile var activeTransfer: Boolean = false
        @Volatile var sessionInfo: SessionInfo? = null

        private val serviceExecutor = Executors.newSingleThreadExecutor { r ->
            Thread(r, "dualnet-download-service")
        }
        private val queuedStarts = AtomicInteger(0)
        private val sessionGeneration = AtomicInteger(0)

        private val logBuffer = ArrayDeque<String>(MAX_LOG_LINES)

        fun appendLog(line: String) {
            synchronized(logBuffer) {
                if (logBuffer.size >= MAX_LOG_LINES) logBuffer.removeFirst()
                logBuffer.addLast(line)
            }
        }

        fun logsSnapshot(): String = synchronized(logBuffer) { logBuffer.joinToString("\n") }

        fun clearLogs() = synchronized(logBuffer) { logBuffer.clear() }

        /**
         * Discard is deferred while a download is running: deleting the staging
         * files while a worker still writes them lets the worker recreate them,
         * so the download thread performs the deletion once it has stopped.
         */
        @Volatile private var discardRequested = false

        private fun discardFor(url: String?, file: File?, producedPath: String?, infoHash: String? = null) {
            if (url != null && TorrentEngine.isTorrentUrl(url)) {
                file?.let { runCatching { it.deleteRecursively() } }
                producedPath?.let { runCatching { File(it).deleteRecursively() } }
                val hash = infoHash ?: TorrentEngine.magnetInfoHash(url)
                if (hash != null && file?.parentFile != null) {
                    TorrentEngine.clearResumeFiles(file.parentFile!!, hash)
                }
            } else {
                file?.let { DownloadEngine.discardFiles(it) }
            }
        }

        fun loadPersistedPaused(context: Context): SessionInfo? {
            val prefs = context.getSharedPreferences(DownloadFolder.PREFS, Context.MODE_PRIVATE)
            val url = prefs.getString(KEY_PAUSED_URL, null) ?: return null
            val dest = prefs.getString(KEY_PAUSED_DEST, null) ?: return null
            val allowCell = prefs.getBoolean(KEY_PAUSED_CELLULAR, true)
            val produced = prefs.getString(KEY_PAUSED_PRODUCED, null)
            val hash = prefs.getString(KEY_PAUSED_HASH, null)
            return SessionInfo(url, dest, allowCell, File(dest).name, produced, hash)
        }

        private fun savePersistedPaused(context: Context, info: SessionInfo) {
            context.getSharedPreferences(DownloadFolder.PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_PAUSED_URL, info.url)
                .putString(KEY_PAUSED_DEST, info.destPath)
                .putBoolean(KEY_PAUSED_CELLULAR, info.allowCellular)
                .putString(KEY_PAUSED_PRODUCED, info.producedPath)
                .putString(KEY_PAUSED_HASH, info.infoHash)
                .apply()
        }

        fun clearPersistedPaused(context: Context) {
            context.getSharedPreferences(DownloadFolder.PREFS, Context.MODE_PRIVATE).edit()
                .remove(KEY_PAUSED_URL)
                .remove(KEY_PAUSED_DEST)
                .remove(KEY_PAUSED_CELLULAR)
                .remove(KEY_PAUSED_PRODUCED)
                .remove(KEY_PAUSED_HASH)
                .apply()
        }

        fun resetSession(context: Context) {
            latestProgress = null
            lastResult = null
            sessionInfo = null
            clearLogs()
            clearPersistedPaused(context)
        }

        fun start(
            context: Context,
            url: String,
            destPath: String,
            allowCellular: Boolean,
            destTreeUri: String? = null,
        ) {
            val intent = Intent(context, DownloadService::class.java).apply {
                action = ACTION_START
                putExtra("url", url)
                putExtra("destPath", destPath)
                putExtra("allowCellular", allowCellular)
                putExtra("destTreeUri", destTreeUri)
            }
            context.startForegroundService(intent)
        }

        fun pause(context: Context) {
            context.startService(
                Intent(context, DownloadService::class.java).setAction(ACTION_PAUSE),
            )
        }

        fun discard(
            context: Context,
            url: String? = sessionInfo?.url,
            destPath: String? = sessionInfo?.destPath,
            producedPath: String? = sessionInfo?.producedPath,
            infoHash: String? = sessionInfo?.infoHash,
        ) {
            context.startService(
                Intent(context, DownloadService::class.java).apply {
                    action = ACTION_DISCARD
                    putExtra("url", url)
                    putExtra("destPath", destPath)
                    putExtra("producedPath", producedPath)
                    putExtra("infoHash", infoHash)
                },
            )
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTimeout(startId: Int, fgsType: Int) {
        // Android 15+ enforces a 6-hour runtime limit on dataSync foreground services.
        // Pause gracefully so resume manifest/pieces are preserved without crashing.
        engine?.pause()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        if (running) {
            engine?.pause()
        }
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                engine?.pause()
                return START_NOT_STICKY
            }
            ACTION_DISCARD -> {
                val discardGen = sessionGeneration.get()
                val url = intent.getStringExtra("url") ?: sessionInfo?.url
                val destPath = intent.getStringExtra("destPath") ?: sessionInfo?.destPath
                val producedPath = intent.getStringExtra("producedPath") ?: sessionInfo?.producedPath
                val infoHash = intent.getStringExtra("infoHash") ?: sessionInfo?.infoHash
                val dest = destPath?.let { File(it) }
                val stillActive = engine != null || activeTransfer
                engine?.cancel()
                if (stillActive) {
                    discardRequested = true
                } else {
                    // Run on serviceExecutor so it strictly follows any in-progress cleanup.
                    serviceExecutor.execute {
                        discardFor(url, dest, producedPath, infoHash)
                        if (sessionGeneration.get() == discardGen) {
                            resetSession(applicationContext)
                        }
                    }
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelfResult(startId)
                }
                return START_NOT_STICKY
            }
            ACTION_START -> {
                if (activeTransfer) return START_NOT_STICKY
                val url = intent.getStringExtra("url") ?: return START_NOT_STICKY
                val destPath = intent.getStringExtra("destPath") ?: return START_NOT_STICKY
                val allowCellular = intent.getBooleanExtra("allowCellular", false)
                val destTreeUri = intent.getStringExtra("destTreeUri")
                    ?.let { runCatching { Uri.parse(it) }.getOrNull() }
                    ?.takeIf { DownloadFolder.isReachable(applicationContext, it) }

                sessionGeneration.incrementAndGet()
                val initialName = File(destPath).name
                sessionInfo = SessionInfo(url, destPath, allowCellular, initialName, null)
                clearPersistedPaused(applicationContext)
                discardRequested = false
                lastNotifiedText = null
                createChannel()
                startForegroundCompat(buildNotification(initialName, 0L, 0L, downloading = true))
                activeTransfer = true
                running = true
                lastResult = null
                queuedStarts.incrementAndGet()
                serviceExecutor.execute {
                    val isTorrent = TorrentEngine.isTorrentUrl(url)
                    val registry = if (isTorrent) null else NetworkRegistry(applicationContext)
                    val torrentEngine = if (isTorrent) TorrentEngine(applicationContext) else null
                    val httpEngine = if (isTorrent) {
                        null
                    } else {
                        DownloadEngine(applicationContext, registry!!)
                    }
                    engine = torrentEngine ?: httpEngine
                    try {
                        val request = DownloadRequest(
                            url = url,
                            destFile = File(destPath),
                            allowCellular = allowCellular,
                            destTreeUri = destTreeUri,
                            onProgress = { progress ->
                                val resolvedHash = torrentEngine?.resolvedInfoHash()
                                val producedNow = torrentEngine?.producedContent()?.absolutePath
                                sessionInfo = sessionInfo?.let { cur ->
                                    cur.copy(
                                        fileName = progress.fileName ?: cur.fileName,
                                        producedPath = producedNow ?: cur.producedPath,
                                        infoHash = resolvedHash ?: cur.infoHash,
                                    )
                                }
                                latestProgress = progress
                                listener?.invoke(progress)
                                updateNotification(progress)
                            },
                        )
                        val rawResult = torrentEngine?.download(request, deferCompleteEmit = true)
                            ?: httpEngine!!.download(request)
                        val produced = torrentEngine?.producedContent()?.absolutePath
                        val resolvedHash = torrentEngine?.resolvedInfoHash()
                        if (produced != null || resolvedHash != null) {
                            sessionInfo = sessionInfo?.copy(
                                producedPath = produced ?: sessionInfo?.producedPath,
                                infoHash = resolvedHash ?: sessionInfo?.infoHash,
                            )
                        }
                        val finalResult = if (torrentEngine != null) {
                            val published = publishTorrent(rawResult, torrentEngine, destTreeUri)
                            // Sync UI/notification with actual publish outcome (COMPLETE or FAILED/PAUSED).
                            val base = latestProgress ?: DownloadProgress(
                                state = published.state,
                                totalBytes = published.totalBytes,
                                downloadedBytes = published.downloadedBytes,
                                bytesByTransport = emptyMap(),
                                speedBpsByTransport = emptyMap(),
                                combinedSpeedBps = 0L,
                                completedBlocks = 0,
                                totalBlocks = 0,
                            )
                            val finalProgress = base.copy(
                                state = published.state,
                                error = published.error,
                                fileName = published.file.name,
                            )
                            latestProgress = finalProgress
                            listener?.invoke(finalProgress)
                            updateNotification(finalProgress)
                            published
                        } else {
                            rawResult
                        }
                        lastResult = finalResult
                        if (finalResult.state == DownloadState.PAUSED) {
                            sessionInfo?.let { savePersistedPaused(applicationContext, it) }
                        } else if (finalResult.state == DownloadState.COMPLETE || finalResult.state == DownloadState.CANCELLED) {
                            clearPersistedPaused(applicationContext)
                        }
                    } finally {
                        engine = null
                        activeTransfer = false
                        registry?.close()
                        if (discardRequested) {
                            discardRequested = false
                            val info = sessionInfo
                            discardFor(info?.url, info?.destPath?.let { File(it) }, info?.producedPath, info?.infoHash)
                            resetSession(applicationContext)
                        }
                        val remaining = queuedStarts.decrementAndGet()
                        if (remaining <= 0) {
                            running = false
                            stopForeground(STOP_FOREGROUND_REMOVE)
                        }
                        stopSelfResult(startId)
                    }
                }
                return START_NOT_STICKY
            }
            else -> return START_NOT_STICKY
        }
    }

    private fun publishTorrent(
        result: DownloadResult,
        torrent: TorrentEngine,
        treeUri: Uri?,
    ): DownloadResult {
        if (result.state != DownloadState.COMPLETE) return result
        val produced = torrent.producedContent() ?: result.file
        if (!produced.exists()) {
            return result.copy(
                state = DownloadState.FAILED,
                error = "couldn't save to the chosen folder: the torrent wrote nothing to copy",
            )
        }
        if (treeUri != null) {
            return when (val outcome = DownloadFolder.publish(applicationContext, treeUri, produced, produced.name)) {
                is DownloadFolder.Outcome.Published -> {
                    runCatching { produced.deleteRecursively() }
                    result.copy(file = produced, publishedUri = outcome.uri)
                }
                is DownloadFolder.Outcome.Failed -> result.copy(
                    state = DownloadState.FAILED,
                    error = "couldn't save to the chosen folder: ${outcome.reason}",
                )
            }
        }
        return when (val outcome = DownloadFolder.publishToPublicDownloads(applicationContext, produced, produced.name)) {
            is DownloadFolder.PublicOutcome.Published ->
                result.copy(file = produced, publishedUri = if (outcome.isDirectory) null else outcome.uri)
            DownloadFolder.PublicOutcome.Failed -> result.copy(file = produced, publishedUri = null)
        }
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID, "Downloads", NotificationManager.IMPORTANCE_LOW,
        ).apply { description = "DualNet download progress" }
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(label: String, downloaded: Long, speedBps: Long, downloading: Boolean): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val text = if (downloading) {
            "${formatMB(downloaded)} · ${SpeedFormat.format(speedBps)}"
        } else {
            label
        }
        val builder = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(if (downloading) "DualNet downloading" else "DualNet")
            .setContentText(text)
            .setContentIntent(openIntent)
            .setOngoing(downloading)
            .setOnlyAlertOnce(true)
        if (downloading) {
            builder.addAction(Notification.Action.Builder(null, "Pause", pausePendingIntent()).build())
        }
        return builder.build()
    }

    private fun pausePendingIntent(): PendingIntent {
        val intent = Intent(this, DownloadService::class.java).setAction(ACTION_PAUSE)
        return PendingIntent.getService(
            this, 1, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private var lastNotifiedText: String? = null

    private fun updateNotification(progress: DownloadProgress) {
        val label = sessionInfo?.fileName
            ?: sessionInfo?.destPath?.substringAfterLast('/')
            ?: "download"
        val downloading = progress.state == DownloadState.DOWNLOADING || progress.state == DownloadState.PROBING
        val text = if (downloading) {
            "${formatMB(progress.downloadedBytes)} · ${SpeedFormat.format(progress.combinedSpeedBps)}"
        } else {
            label
        }
        if (text == lastNotifiedText) return
        lastNotifiedText = text
        val notification = buildNotification(
            label, progress.downloadedBytes, progress.combinedSpeedBps, downloading,
        )
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(NOTIFICATION_ID, notification)
    }

    private fun formatMB(bytes: Long): String =
        String.format(Locale.US, "%.1f MB", bytes / 1_000_000.0)
}

```
`app/src/main/java/dev/dualnet/ui/CombineDiagramView.kt`:

```kt
package dev.dualnet.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import dev.dualnet.R

/**
 * Plexo-style combine diagram, adapted: two dashed paths (teal Wi-Fi,
 * amber cellular) merge into one node with an outgoing arrow.
 * Static drawing (no animation loop), so reduced-motion is inherently
 * respected. Labels are set from measured speeds by the activity.
 */
class CombineDiagramView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var wifiLabel: String = "Wi-Fi —"
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }
    var cellularLabel: String = "Cellular —"
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }

    private val density = resources.displayMetrics.density
    private fun dp(v: Float) = v * density
    private fun sp(v: Float) = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP, v, resources.displayMetrics,
    )

    private fun colorAttr(attr: Int): Int {
        val a = context.theme.obtainStyledAttributes(intArrayOf(attr))
        try { return a.getColor(0, 0) } finally { a.recycle() }
    }

    private val teal = colorAttr(R.attr.dn_wifi)
    private val tealText = colorAttr(R.attr.dn_wifi_text)
    private val amber = colorAttr(R.attr.dn_cellular)
    private val amberText = colorAttr(R.attr.dn_cellular_text)
    private val tertiary = colorAttr(R.attr.dn_text_tertiary)
    private val primaryText = colorAttr(R.attr.dn_text_primary)

    private val dash = DashPathEffect(floatArrayOf(dp(7f), dp(6f)), 0f)

    private val pathPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.5f)
        strokeCap = Paint.Cap.ROUND
        pathEffect = dash
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        color = primaryText
    }
    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3f)
        strokeCap = Paint.Cap.ROUND
        color = primaryText
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
        textSize = sp(11f)
    }
    private val microPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        textSize = sp(9f)
        color = tertiary
    }

    // Preallocated paths to avoid object allocation in onDraw during 2 Hz updates.
    private val cellPath = Path()
    private val wifiPath = Path()
    private val headPath = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val startX = w * 0.38f
        val topY = h * 0.34f
        val botY = h * 0.72f
        val mergeX = w * 0.72f
        val midY = h * 0.53f
        val ctrlX = w * 0.56f

        // Cellular (amber, lower path)
        cellPath.rewind()
        cellPath.moveTo(startX, botY)
        cellPath.quadTo(ctrlX, botY, mergeX, midY)
        pathPaint.color = amber
        canvas.drawPath(cellPath, pathPaint)

        // Wi-Fi (teal, upper path)
        wifiPath.rewind()
        wifiPath.moveTo(startX, topY)
        wifiPath.quadTo(ctrlX, topY, mergeX, midY)
        pathPaint.color = teal
        canvas.drawPath(wifiPath, pathPaint)

        // Start dots
        fillPaint.color = teal
        canvas.drawCircle(startX, topY, dp(4.5f), fillPaint)
        fillPaint.color = amber
        canvas.drawCircle(startX, botY, dp(4.5f), fillPaint)

        // Labels right-aligned before the start dots (Plexo hero style)
        labelPaint.textAlign = Paint.Align.RIGHT
        labelPaint.color = tealText
        canvas.drawText(wifiLabel, startX - dp(12f), topY + sp(12f) / 3f, labelPaint)
        labelPaint.color = amberText
        canvas.drawText(cellularLabel, startX - dp(12f), botY + sp(12f) / 3f, labelPaint)
        labelPaint.textAlign = Paint.Align.LEFT

        // Merge node + outgoing arrow
        val nodeR = dp(9f)
        canvas.drawCircle(mergeX, midY, nodeR, ringPaint)
        fillPaint.color = primaryText
        canvas.drawCircle(mergeX, midY, dp(3f), fillPaint)
        val arrowEndX = w * 0.94f
        canvas.drawLine(mergeX + nodeR, midY, arrowEndX, midY, arrowPaint)
        val head = dp(7f)
        headPath.rewind()
        headPath.moveTo(arrowEndX, midY)
        headPath.lineTo(arrowEndX - head, midY - head * 0.8f)
        headPath.moveTo(arrowEndX, midY)
        headPath.lineTo(arrowEndX - head, midY + head * 0.8f)
        canvas.drawPath(headPath, arrowPaint)

        // Micro label above merge node
        microPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("COMBINED", mergeX, midY - nodeR - dp(6f), microPaint)
        microPaint.textAlign = Paint.Align.LEFT
    }
}

```
`app/src/main/java/dev/dualnet/ui/ThemeMode.kt`:

```kt
package dev.dualnet.ui

/** App appearance chosen in Settings. Pure JVM so the cycle is unit-testable. */
enum class ThemeMode(val stored: String, val label: String) {
    DARK("dark", "Dark"),
    AMOLED("amoled", "AMOLED Dark"),
    LIGHT("light", "Light");

    companion object {
        fun fromStored(value: String?): ThemeMode =
            entries.firstOrNull { it.stored == value } ?: DARK
    }
}

```
`app/src/main/res/drawable/bg_button_danger.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#33ffffff">
    <item>
        <shape android:shape="rectangle">
            <corners android:radius="10dp" />
            <solid android:color="?attr/dn_danger_bg" />
            <stroke android:width="1dp" android:color="?attr/dn_danger_border" />
        </shape>
    </item>
</ripple>

```
`app/src/main/res/drawable/bg_button_primary.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55ffffff">
    <item>
        <shape android:shape="rectangle">
            <corners android:radius="10dp" />
            <solid android:color="?attr/dn_accent" />
        </shape>
    </item>
</ripple>

```
`app/src/main/res/drawable/bg_button_secondary.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#33ffffff">
    <item>
        <shape android:shape="rectangle">
            <corners android:radius="10dp" />
            <solid android:color="?attr/dn_bg_tertiary" />
            <stroke android:width="1dp" android:color="?attr/dn_border_strong" />
        </shape>
    </item>
</ripple>

```
`app/src/main/res/drawable/bg_card.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="12dp" />
    <solid android:color="?attr/dn_bg_secondary" />
    <stroke android:width="1dp" android:color="?attr/dn_border" />
</shape>

```
`app/src/main/res/drawable/bg_input.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="10dp" />
    <solid android:color="?attr/dn_input_bg" />
    <stroke android:width="1dp" android:color="?attr/dn_border_strong" />
</shape>

```
`app/src/main/res/drawable/bg_pill_amber.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="999dp" />
    <solid android:color="?attr/dn_cellular_bg" />
    <stroke android:width="1dp" android:color="?attr/dn_cellular_border" />
</shape>

```
`app/src/main/res/drawable/bg_pill_neutral.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="999dp" />
    <solid android:color="?attr/dn_neutral_bg" />
    <stroke android:width="1dp" android:color="?attr/dn_border_strong" />
</shape>

```
`app/src/main/res/drawable/bg_pill_teal.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="999dp" />
    <solid android:color="?attr/dn_wifi_bg" />
    <stroke android:width="1dp" android:color="?attr/dn_wifi_border" />
</shape>

```
`app/src/main/res/drawable/bg_verdict_fail.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="12dp" />
    <solid android:color="?attr/dn_danger_bg" />
    <stroke android:width="1dp" android:color="?attr/dn_danger_border" />
</shape>

```
`app/src/main/res/drawable/bg_verdict_neutral.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="12dp" />
    <solid android:color="?attr/dn_neutral_bg" />
    <stroke android:width="1dp" android:color="?attr/dn_border_strong" />
</shape>

```
`app/src/main/res/drawable/bg_verdict_pass.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <corners android:radius="12dp" />
    <solid android:color="?attr/dn_wifi_bg" />
    <stroke android:width="1dp" android:color="?attr/dn_wifi_border" />
</shape>

```
`app/src/main/res/drawable/dot_amber.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="?attr/dn_cellular" />
    <size android:width="10dp" android:height="10dp" />
</shape>

```
`app/src/main/res/drawable/dot_teal.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="?attr/dn_wifi" />
    <size android:width="10dp" android:height="10dp" />
</shape>

```
`app/src/main/res/drawable/ic_cellular.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Custom signal bars glyph (24dp grid). -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:pathData="M4,20 h3.2 V15 H4 z" android:fillColor="#FFFFFF" />
    <path android:pathData="M9.3,20 h3.2 V11.5 H9.3 z" android:fillColor="#FFFFFF" />
    <path android:pathData="M14.6,20 h3.2 V8 H14.6 z" android:fillColor="#FFFFFF" />
    <path android:pathData="M19.9,20 h3.2 V4.5 h-3.2 z" android:fillColor="#FFFFFF" />
</vector>

```
`app/src/main/res/drawable/ic_download.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Custom download glyph: arrow down into a tray (24dp grid). -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:pathData="M11,3 h2 v9.2 l3.2,-3.2 1.8,1.8 -6,6 -6,-6 1.8,-1.8 3.2,3.2 z"
        android:fillColor="#FFFFFF" />
    <path android:pathData="M4,18 h16 v2.4 H4 z" android:fillColor="#FFFFFF" />
</vector>

```
`app/src/main/res/drawable/ic_launcher_foreground.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <!-- Wi-Fi (teal) and cellular (amber) streams merging into one node: the DualNet combine motif. -->
    <path
        android:pathData="M34,44 C48,44 58,48 68,54"
        android:strokeColor="#4ea89a"
        android:strokeWidth="5"
        android:strokeLineCap="round"
        android:fillColor="#00000000" />
    <path
        android:pathData="M34,64 C48,64 58,60 68,54"
        android:strokeColor="#d8a44c"
        android:strokeWidth="5"
        android:strokeLineCap="round"
        android:fillColor="#00000000" />
    <path
        android:pathData="M68,54 L82,54"
        android:strokeColor="#eae7e2"
        android:strokeWidth="4"
        android:strokeLineCap="round"
        android:fillColor="#00000000" />
    <path
        android:pathData="M76,48 L82,54 L76,60"
        android:strokeColor="#eae7e2"
        android:strokeWidth="4"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:fillColor="#00000000" />
    <path
        android:pathData="M29.5,44 a4.5,4.5 0 1,0 9,0 a4.5,4.5 0 1,0 -9,0"
        android:fillColor="#4ea89a" />
    <path
        android:pathData="M29.5,64 a4.5,4.5 0 1,0 9,0 a4.5,4.5 0 1,0 -9,0"
        android:fillColor="#d8a44c" />
    <path
        android:pathData="M63,54 a5,5 0 1,0 10,0 a5,5 0 1,0 -10,0"
        android:strokeColor="#eae7e2"
        android:strokeWidth="3"
        android:fillColor="#00000000" />
</vector>

```
`app/src/main/res/drawable/ic_list.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Custom list glyph: three lines + dots (24dp grid). -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:pathData="M4,6.2 m-1.3,0 a1.3,1.3 0 1,1 2.6,0 a1.3,1.3 0 1,1 -2.6,0" android:fillColor="#FFFFFF" />
    <path android:pathData="M4,12 m-1.3,0 a1.3,1.3 0 1,1 2.6,0 a1.3,1.3 0 1,1 -2.6,0" android:fillColor="#FFFFFF" />
    <path android:pathData="M4,17.8 m-1.3,0 a1.3,1.3 0 1,1 2.6,0 a1.3,1.3 0 1,1 -2.6,0" android:fillColor="#FFFFFF" />
    <path android:pathData="M8,5.4 h12 v1.8 H8 z M8,11.2 h12 v1.8 H8 z M8,17 h12 v1.8 H8 z" android:fillColor="#FFFFFF" />
</vector>

```
`app/src/main/res/drawable/ic_sliders.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Custom sliders/settings glyph: three track lines with knobs (24dp grid). -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:pathData="M4,7 h16 v2 H4 z M4,15 h16 v2 H4 z" android:fillColor="#FFFFFF" />
    <path android:pathData="M14,4.5 m-2.2,0 a2.2,2.2 0 1,1 4.4,0 a2.2,2.2 0 1,1 -4.4,0" android:fillColor="#FFFFFF" />
    <path android:pathData="M8,12.5 m-2.2,0 a2.2,2.2 0 1,1 4.4,0 a2.2,2.2 0 1,1 -4.4,0" android:fillColor="#FFFFFF" />
</vector>

```
`app/src/main/res/drawable/ic_wifi.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Custom simple wifi glyph: three stroked arcs + dot (24dp grid). -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:pathData="M4.5,10.5 a11,11 0 0,1 15,0"
        android:strokeColor="#FFFFFF" android:strokeWidth="2"
        android:fillColor="#00000000" android:strokeLineCap="round" />
    <path android:pathData="M7.6,14 a7,7 0 0,1 8.8,0"
        android:strokeColor="#FFFFFF" android:strokeWidth="2"
        android:fillColor="#00000000" android:strokeLineCap="round" />
    <path android:pathData="M10.4,17.2 a3.2,3.2 0 0,1 3.2,0"
        android:strokeColor="#FFFFFF" android:strokeWidth="2"
        android:fillColor="#00000000" android:strokeLineCap="round" />
    <path android:pathData="M12,19.6 m-1.4,0 a1.4,1.4 0 1,1 2.8,0 a1.4,1.4 0 1,1 -2.8,0"
        android:fillColor="#FFFFFF" />
</vector>

```
`app/src/main/res/drawable/progress_amber.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <corners android:radius="4dp" />
            <solid android:color="?attr/dn_track_bg" />
        </shape>
    </item>
    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <corners android:radius="4dp" />
                <solid android:color="?attr/dn_cellular" />
            </shape>
        </clip>
    </item>
</layer-list>

```
`app/src/main/res/drawable/progress_teal.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background">
        <shape android:shape="rectangle">
            <corners android:radius="4dp" />
            <solid android:color="?attr/dn_track_bg" />
        </shape>
    </item>
    <item android:id="@android:id/progress">
        <clip>
            <shape android:shape="rectangle">
                <corners android:radius="4dp" />
                <solid android:color="?attr/dn_wifi" />
            </shape>
        </clip>
    </item>
</layer-list>

```
`app/src/main/res/layout/activity_main.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Mobile Plexo adaptation: graphite panel, teal Wi-Fi / amber cellular,
     hero combine band, download card, per-network rows, verdict banner,
     bottom tabs (Download / Networks / Settings). -->
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="?attr/dn_bg"
    android:fitsSystemWindows="true"
    android:orientation="vertical">

    <!-- Header -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingHorizontal="16dp"
        android:paddingTop="12dp"
        android:paddingBottom="10dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="DualNet"
                android:textColor="?attr/dn_text_primary"
                android:textSize="22sp"
                android:textStyle="bold" />

            <View
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_weight="1" />

            <TextView
                android:id="@+id/statusPill"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:background="@drawable/bg_pill_teal"
                android:letterSpacing="0.12"
                android:paddingHorizontal="10dp"
                android:paddingVertical="5dp"
                android:text="READY"
                android:textColor="?attr/dn_wifi_text"
                android:textSize="11sp"
                android:textStyle="bold" />
        </LinearLayout>

        <TextView
            style="@style/MicroLabel"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:text="SIMULTANEOUS WI-FI + CELLULAR" />
    </LinearLayout>

    <View
        android:layout_width="match_parent"
        android:layout_height="1dp"
        android:background="?attr/dn_border" />

    <!-- Tab content -->
    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <!-- ============ DOWNLOAD SCREEN ============ -->
        <ScrollView
            android:id="@+id/screenDownload"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:fillViewport="true">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="16dp">

                <!-- Download card -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                                        android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/fileTileText"
                            android:layout_width="52dp"
                            android:layout_height="52dp"
                            android:background="@drawable/bg_pill_neutral"
                            android:fontFamily="monospace"
                            android:gravity="center"
                            android:text="FILE"
                            android:textColor="?attr/dn_text_secondary"
                            android:textSize="11sp"
                            android:textStyle="bold" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="12dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:id="@+id/fileNameText"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="Your file"
                                android:textColor="?attr/dn_text_primary"
                                android:textSize="16sp"
                                android:textStyle="bold" />

                            <TextView
                                android:id="@+id/downloadSubline"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:layout_marginTop="2dp"
                                android:text="Paste a link to begin"
                                android:textColor="?attr/dn_text_secondary"
                                android:textSize="13sp" />
                        </LinearLayout>
                    </LinearLayout>

                    <EditText
                        android:id="@+id/urlInput"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:background="@drawable/bg_input"
                        android:fontFamily="monospace"
                        android:hint="https://… file link or magnet:?xt=urn:btih:…"
                        android:inputType="textUri"
                        android:maxLines="2"
                        android:paddingHorizontal="12dp"
                        android:paddingVertical="10dp"
                        android:textColor="?attr/dn_text_primary"
                        android:textColorHint="?attr/dn_text_tertiary"
                        android:textSize="13sp" />

                    <Switch
                        android:id="@+id/cellularSwitch"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:checked="true"
                        android:text="Allow cellular for this download"
                        android:textColor="?attr/dn_text_secondary"
                        android:textSize="14sp" />

                    <LinearLayout
                        android:id="@+id/segmentBar"
                        android:layout_width="match_parent"
                        android:layout_height="12dp"
                        android:layout_marginTop="14dp"
                        android:orientation="horizontal">

                        <View
                            android:layout_width="0dp"
                            android:layout_height="match_parent"
                            android:layout_weight="1"
                            android:background="?attr/dn_track_bg" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <View
                            android:layout_width="10dp"
                            android:layout_height="10dp"
                            android:background="@drawable/dot_teal" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="6dp"
                            android:text="Wi-Fi"
                            android:textColor="?attr/dn_text_secondary"
                            android:textSize="12sp" />

                        <View
                            android:layout_width="10dp"
                            android:layout_height="10dp"
                            android:layout_marginStart="12dp"
                            android:background="@drawable/dot_amber" />

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="6dp"
                            android:text="Cellular"
                            android:textColor="?attr/dn_text_secondary"
                            android:textSize="12sp" />

                        <View
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <TextView
                            android:id="@+id/chunkCaption"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="monospace"
                            android:text="Direct · no relay"
                            android:textColor="?attr/dn_text_tertiary"
                            android:textSize="12sp" />
                    </LinearLayout>

                    <TextView
                        android:id="@+id/warningText"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="10dp"
                        android:text="Direct to the origin over Wi-Fi and, only if cellular is allowed above, cellular too. No relay or VPN is involved."
                        android:textColor="?attr/dn_text_tertiary"
                        android:textSize="12sp" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:orientation="horizontal">

                        <Button
                            android:id="@+id/cancelButton"
                            android:layout_width="0dp"
                            android:layout_height="52dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_button_danger"
                            android:fontFamily="sans-serif-medium"
                            android:minHeight="52dp"
                            android:minWidth="0dp"
                            android:text="Pause"
                            android:textAllCaps="false"
                            android:textColor="?attr/dn_danger_text"
                            android:textSize="15sp" />

                        <Button
                            android:id="@+id/shareButton"
                            android:layout_width="0dp"
                            android:layout_height="52dp"
                            android:layout_marginStart="8dp"
                            android:layout_weight="1"
                            android:background="@drawable/bg_button_secondary"
                            android:enabled="false"
                            android:fontFamily="sans-serif-medium"
                            android:minHeight="52dp"
                            android:minWidth="0dp"
                            android:text="Share"
                            android:textAllCaps="false"
                            android:textColor="?attr/dn_text_primary"
                            android:textSize="15sp" />

                        <Button
                            android:id="@+id/startButton"
                            android:layout_width="0dp"
                            android:layout_height="52dp"
                            android:layout_marginStart="8dp"
                            android:layout_weight="1.3"
                            android:background="@drawable/bg_button_primary"
                            android:fontFamily="sans-serif-medium"
                            android:minHeight="52dp"
                            android:minWidth="0dp"
                            android:text="Start download"
                            android:textAllCaps="false"
                            android:textColor="?attr/dn_accent_on"
                            android:textSize="15sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </LinearLayout>

                <!-- Hero: combine diagram + total speed -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <dev.dualnet.ui.CombineDiagramView
                        android:id="@+id/combineView"
                        android:layout_width="match_parent"
                        android:layout_height="104dp" />

                    <TextView
                        style="@style/MicroLabel"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:text="TOTAL SPEED" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="bottom"
                        android:orientation="horizontal">

                        <TextView
                            android:id="@+id/totalSpeedText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="0"
                            android:textColor="?attr/dn_text_primary"
                            android:textSize="44sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/totalUnitText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="6dp"
                            android:layout_marginBottom="8dp"
                            android:text="KB/s"
                            android:textColor="?attr/dn_text_tertiary"
                            android:textSize="16sp" />

                        <View
                            android:layout_width="0dp"
                            android:layout_height="1dp"
                            android:layout_weight="1" />

                        <TextView
                            android:id="@+id/ratioPill"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginBottom="6dp"
                            android:background="@drawable/bg_pill_amber"
                            android:letterSpacing="0.08"
                            android:paddingHorizontal="10dp"
                            android:paddingVertical="5dp"
                            android:text="NOT MEASURED"
                            android:textColor="?attr/dn_cellular_text"
                            android:textSize="11sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:orientation="horizontal">

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView style="@style/MicroLabel"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="WI-FI" />

                            <TextView
                                android:id="@+id/statWifiText"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:fontFamily="monospace"
                                android:text="0 KB/s"
                                android:textColor="?attr/dn_wifi_text"
                                android:textSize="16sp" />
                        </LinearLayout>

                        <View
                            android:layout_width="1dp"
                            android:layout_height="36dp"
                            android:background="?attr/dn_border" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="12dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView style="@style/MicroLabel"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="CELLULAR" />

                            <TextView
                                android:id="@+id/statCellText"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:fontFamily="monospace"
                                android:text="0 KB/s"
                                android:textColor="?attr/dn_cellular_text"
                                android:textSize="16sp" />
                        </LinearLayout>

                        <View
                            android:layout_width="1dp"
                            android:layout_height="36dp"
                            android:background="?attr/dn_border" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="12dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView style="@style/MicroLabel"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="COMBINED" />

                            <TextView
                                android:id="@+id/statCombinedText"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:fontFamily="monospace"
                                android:text="0 KB/s"
                                android:textColor="?attr/dn_text_primary"
                                android:textSize="16sp" />
                        </LinearLayout>
                    </LinearLayout>
                </LinearLayout>

                <!-- Verdict banner -->
                <LinearLayout
                    android:id="@+id/verdictBanner"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:background="@drawable/bg_verdict_neutral"
                    android:orientation="vertical"
                    android:padding="14dp">

                    <TextView
                        android:id="@+id/verdictText"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="Paste a link, allow cellular if you want both networks, then tap Start download."
                        android:textColor="?attr/dn_text_primary"
                        android:textSize="15sp"
                        android:textStyle="bold" />
                </LinearLayout>

                <!-- Per-network rows -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView
                        style="@style/MicroLabel"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="PER NETWORK" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <View
                            android:layout_width="10dp"
                            android:layout_height="10dp"
                            android:background="@drawable/dot_teal" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="10dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:id="@+id/wifiNameText"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="Wi-Fi"
                                android:textColor="?attr/dn_text_primary"
                                android:textSize="16sp"
                                android:textStyle="bold" />

                            <TextView
                                android:id="@+id/wifiMetaText"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="No measurement yet"
                                android:textColor="?attr/dn_text_tertiary"
                                android:textSize="12sp" />
                        </LinearLayout>

                        <TextView
                            android:id="@+id/wifiSpeedText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="monospace"
                            android:text="0 KB/s"
                            android:textColor="?attr/dn_wifi_text"
                            android:textSize="20sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <ProgressBar
                        android:id="@+id/wifiProgress"
                        style="?android:attr/progressBarStyleHorizontal"
                        android:layout_width="match_parent"
                        android:layout_height="6dp"
                        android:layout_marginTop="8dp"
                        android:max="100"
                        android:progress="0"
                        android:progressDrawable="@drawable/progress_teal" />

                    <View
                        android:layout_width="match_parent"
                        android:layout_height="1dp"
                        android:layout_marginVertical="14dp"
                        android:background="?attr/dn_border" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal">

                        <View
                            android:layout_width="10dp"
                            android:layout_height="10dp"
                            android:background="@drawable/dot_amber" />

                        <LinearLayout
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_marginStart="10dp"
                            android:layout_weight="1"
                            android:orientation="vertical">

                            <TextView
                                android:id="@+id/cellNameText"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="Cellular"
                                android:textColor="?attr/dn_text_primary"
                                android:textSize="16sp"
                                android:textStyle="bold" />

                            <TextView
                                android:id="@+id/cellMetaText"
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="No measurement yet"
                                android:textColor="?attr/dn_text_tertiary"
                                android:textSize="12sp" />
                        </LinearLayout>

                        <TextView
                            android:id="@+id/cellSpeedText"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:fontFamily="monospace"
                            android:text="0 KB/s"
                            android:textColor="?attr/dn_cellular_text"
                            android:textSize="20sp"
                            android:textStyle="bold" />
                    </LinearLayout>

                    <ProgressBar
                        android:id="@+id/cellProgress"
                        style="?android:attr/progressBarStyleHorizontal"
                        android:layout_width="match_parent"
                        android:layout_height="6dp"
                        android:layout_marginTop="8dp"
                        android:max="100"
                        android:progress="0"
                        android:progressDrawable="@drawable/progress_amber" />
                </LinearLayout>

                <!-- Run log -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:layout_marginBottom="24dp"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView
                        style="@style/MicroLabel"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="RUN LOG" />

                    <TextView
                        android:id="@+id/logText"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:fontFamily="monospace"
                        android:lineSpacingExtra="2dp"
                        android:textColor="?attr/dn_text_secondary"
                        android:textSize="11sp" />
                </LinearLayout>
            </LinearLayout>
        </ScrollView>

        <!-- ============ NETWORKS SCREEN ============ -->
        <ScrollView
            android:id="@+id/screenNetworks"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:fillViewport="true"
            android:visibility="gone">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="16dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="Networks"
                        android:textColor="?attr/dn_text_primary"
                        android:textSize="20sp"
                        android:textStyle="bold" />

                    <View
                        android:layout_width="0dp"
                        android:layout_height="1dp"
                        android:layout_weight="1" />

                    <Button
                        android:id="@+id/refreshNetworksButton"
                        android:layout_width="wrap_content"
                        android:layout_height="48dp"
                        android:background="@drawable/bg_button_secondary"
                        android:fontFamily="sans-serif-medium"
                        android:minHeight="48dp"
                        android:text="Refresh"
                        android:textAllCaps="false"
                        android:textColor="?attr/dn_text_primary"
                        android:textSize="14sp" />
                </LinearLayout>

                <TextView
                    android:id="@+id/networksSummary"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:text="Networks seen by this device right now."
                    android:textColor="?attr/dn_text_secondary"
                    android:textSize="13sp" />

                <LinearLayout
                    android:id="@+id/networksList"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:orientation="vertical" />

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:layout_marginBottom="24dp"
                    android:text="Addresses are never exported. Interface names and private-DNS hostnames only."
                    android:textColor="?attr/dn_text_tertiary"
                    android:textSize="12sp" />
            </LinearLayout>
        </ScrollView>

        <!-- ============ SETTINGS SCREEN ============ -->
        <ScrollView
            android:id="@+id/screenSettings"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:fillViewport="true"
            android:visibility="gone">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="16dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="Settings"
                    android:textColor="?attr/dn_text_primary"
                    android:textSize="20sp"
                    android:textStyle="bold" />

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:background="@drawable/bg_card"
                    android:orientation="vertical"
                    android:paddingHorizontal="16dp"
                    android:paddingVertical="6dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        android:paddingVertical="10dp">

                        <TextView style="@style/MicroLabel" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="THEME" />
                        <Spinner
                            android:id="@+id/themeSpinner"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="2dp"
                            android:contentDescription="Choose theme"
                            android:minWidth="160dp" />
                    </LinearLayout>
                    <View android:layout_width="match_parent" android:layout_height="1dp" android:background="?attr/dn_border" />

                    <LinearLayout
                        android:id="@+id/amoledRow"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:gravity="center_vertical"
                        android:orientation="horizontal"
                        android:paddingVertical="10dp"
                        android:visibility="gone">

                        <TextView
                            android:layout_width="0dp"
                            android:layout_height="wrap_content"
                            android:layout_weight="1"
                            android:text="AMOLED Dark"
                            android:textColor="?attr/dn_text_primary"
                            android:textSize="15sp" />
                        <Switch
                            android:id="@+id/amoledSwitch"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:contentDescription="AMOLED Dark" />
                    </LinearLayout>
                    <View
                        android:id="@+id/amoledDivider"
                        android:layout_width="match_parent"
                        android:layout_height="1dp"
                        android:background="?attr/dn_border"
                        android:visibility="gone" />

                    <LinearLayout
                        android:id="@+id/saveLocationRow"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:background="?android:attr/selectableItemBackground"
                        android:clickable="true"
                        android:contentDescription="Choose download folder"
                        android:focusable="true"
                        android:orientation="vertical"
                        android:paddingVertical="10dp">

                        <TextView style="@style/MicroLabel" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="SAVE LOCATION" />
                        <TextView
                            android:id="@+id/saveLocationValue"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="2dp"
                            android:text="Download/DualNet · tap to change"
                            android:textColor="?attr/dn_text_primary"
                            android:textSize="15sp" />

                        <TextView
                            android:id="@+id/saveLocationReset"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="8dp"
                            android:background="?android:attr/selectableItemBackground"
                            android:contentDescription="Use the default download folder"
                            android:clickable="true"
                            android:focusable="true"
                            android:paddingVertical="2dp"
                            android:text="Use default (Download/DualNet)"
                            android:textColor="?attr/dn_accent"
                            android:textSize="13sp"
                            android:visibility="gone" />
                    </LinearLayout>
                    <View android:layout_width="match_parent" android:layout_height="1dp" android:background="?attr/dn_border" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        android:paddingVertical="10dp">

                        <TextView style="@style/MicroLabel" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="MAX TORRENT PEERS" />
                        <Button
                            android:id="@+id/maxPeersButton"
                            android:layout_width="wrap_content"
                            android:layout_height="48dp"
                            android:layout_marginTop="4dp"
                            android:background="@drawable/bg_button_secondary"
                            android:minHeight="48dp"
                            android:text="500 peers"
                            android:textAllCaps="false"
                            android:textColor="?attr/dn_text_primary"
                            android:textSize="14sp" />
                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="4dp"
                            android:text="Applies to the next torrent. Higher limits can use more memory and battery."
                            android:textColor="?attr/dn_text_secondary"
                            android:textSize="12sp" />
                    </LinearLayout>
                    <View android:layout_width="match_parent" android:layout_height="1dp" android:background="?attr/dn_border" />

                    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" android:paddingVertical="10dp">
                        <TextView style="@style/MicroLabel" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="CELLULAR CONSENT" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="2dp" android:text="Explicit tap to start each run" android:textColor="?attr/dn_text_primary" android:textSize="15sp" />
                    </LinearLayout>
                    <View android:layout_width="match_parent" android:layout_height="1dp" android:background="?attr/dn_border" />

                    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" android:paddingVertical="10dp">
                        <TextView style="@style/MicroLabel" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="CELLULAR DATA" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="2dp" android:text="Uncapped when allowed · Wi-Fi preferred" android:textColor="?attr/dn_text_primary" android:textSize="15sp" />
                    </LinearLayout>
                    <View android:layout_width="match_parent" android:layout_height="1dp" android:background="?attr/dn_border" />

                    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" android:paddingVertical="10dp">
                        <TextView style="@style/MicroLabel" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="CONNECTION RULE" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="2dp" android:text="Direct to origin · Wi-Fi + consented cellular" android:textColor="?attr/dn_text_primary" android:textSize="15sp" />
                    </LinearLayout>
                    <View android:layout_width="match_parent" android:layout_height="1dp" android:background="?attr/dn_border" />

                    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" android:paddingVertical="10dp">
                        <TextView style="@style/MicroLabel" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="EVIDENCE" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="2dp" android:text="On-device network binding · no IPs exported" android:textColor="?attr/dn_text_primary" android:textSize="15sp" />
                    </LinearLayout>
                    <View android:layout_width="match_parent" android:layout_height="1dp" android:background="?attr/dn_border" />

                    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" android:paddingVertical="10dp">
                        <TextView style="@style/MicroLabel" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="SCOPE" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="2dp" android:text="Real downloader — direct-origin, no relay" android:textColor="?attr/dn_text_primary" android:textSize="15sp" />
                    </LinearLayout>
                </LinearLayout>

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:layout_marginBottom="24dp"
                    android:text="Mobile UI adapted from Plexo's desktop design (dark instrument panel, combined-network hero). Direct-origin downloads — no relay."
                    android:textColor="?attr/dn_text_tertiary"
                    android:textSize="12sp" />
            </LinearLayout>
        </ScrollView>
    </FrameLayout>

    <View
        android:layout_width="match_parent"
        android:layout_height="1dp"
        android:background="?attr/dn_border" />

    <!-- Bottom tab bar -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="68dp"
        android:background="?attr/dn_bg_secondary"
        android:orientation="horizontal"
        android:paddingBottom="4dp">

        <LinearLayout
            android:id="@+id/tabDownload"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:clickable="true"
            android:contentDescription="Download tab"
            android:focusable="true"
            android:gravity="center"
            android:orientation="vertical">

            <View
                android:id="@+id/tabDownloadIndicator"
                android:layout_width="24dp"
                android:layout_height="3dp"
                android:layout_marginBottom="4dp"
                android:background="?attr/dn_accent" />

            <ImageView
                android:id="@+id/tabDownloadIcon"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:contentDescription="@null"
                android:src="@drawable/ic_download" />

            <TextView
                android:id="@+id/tabDownloadLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Download"
                android:textSize="11sp"
                android:textStyle="bold" />
        </LinearLayout>

        <LinearLayout
            android:id="@+id/tabNetworks"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:clickable="true"
            android:contentDescription="Networks tab"
            android:focusable="true"
            android:gravity="center"
            android:orientation="vertical">

            <View
                android:id="@+id/tabNetworksIndicator"
                android:layout_width="24dp"
                android:layout_height="3dp"
                android:layout_marginBottom="4dp"
                android:background="?attr/dn_accent"
                android:visibility="invisible" />

            <ImageView
                android:id="@+id/tabNetworksIcon"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:contentDescription="@null"
                android:src="@drawable/ic_list" />

            <TextView
                android:id="@+id/tabNetworksLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Networks"
                android:textSize="11sp"
                android:textStyle="bold" />
        </LinearLayout>

        <LinearLayout
            android:id="@+id/tabSettings"
            android:layout_width="0dp"
            android:layout_height="match_parent"
            android:layout_weight="1"
            android:clickable="true"
            android:contentDescription="Settings tab"
            android:focusable="true"
            android:gravity="center"
            android:orientation="vertical">

            <View
                android:id="@+id/tabSettingsIndicator"
                android:layout_width="24dp"
                android:layout_height="3dp"
                android:layout_marginBottom="4dp"
                android:background="?attr/dn_accent"
                android:visibility="invisible" />

            <ImageView
                android:id="@+id/tabSettingsIcon"
                android:layout_width="24dp"
                android:layout_height="24dp"
                android:contentDescription="@null"
                android:src="@drawable/ic_sliders" />

            <TextView
                android:id="@+id/tabSettingsLabel"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Settings"
                android:textSize="11sp"
                android:textStyle="bold" />
        </LinearLayout>
    </LinearLayout>
</LinearLayout>

```
`app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/bg" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>

```
`app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/bg" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>

```
`app/src/main/res/values/attrs.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Colour tokens resolved through the active theme (Dark/AMOLED/Light). -->
    <attr name="dn_bg" format="color" />
    <attr name="dn_bg_secondary" format="color" />
    <attr name="dn_bg_tertiary" format="color" />
    <attr name="dn_input_bg" format="color" />
    <attr name="dn_track_bg" format="color" />
    <attr name="dn_text_primary" format="color" />
    <attr name="dn_text_secondary" format="color" />
    <attr name="dn_text_tertiary" format="color" />
    <attr name="dn_border" format="color" />
    <attr name="dn_border_strong" format="color" />
    <attr name="dn_wifi" format="color" />
    <attr name="dn_wifi_bg" format="color" />
    <attr name="dn_wifi_border" format="color" />
    <attr name="dn_wifi_text" format="color" />
    <attr name="dn_wifi_on_solid" format="color" />
    <attr name="dn_cellular" format="color" />
    <attr name="dn_cellular_bg" format="color" />
    <attr name="dn_cellular_border" format="color" />
    <attr name="dn_cellular_text" format="color" />
    <attr name="dn_cellular_on_solid" format="color" />
    <attr name="dn_accent" format="color" />
    <attr name="dn_accent_on" format="color" />
    <attr name="dn_danger_text" format="color" />
    <attr name="dn_danger_bg" format="color" />
    <attr name="dn_danger_border" format="color" />
    <attr name="dn_neutral_text" format="color" />
    <attr name="dn_neutral_bg" format="color" />
</resources>

```
`app/src/main/res/values/colors.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Plexo v2 dark palette (main.css @media dark) adapted as Android tokens. -->
<resources>
    <color name="bg">#1b1e20</color>
    <color name="bg_secondary">#202325</color>
    <color name="bg_tertiary">#26292c</color>
    <color name="input_bg">#242729</color>
    <color name="track_bg">#262a2d</color>

    <color name="text_primary">#eae7e2</color>
    <color name="text_secondary">#a9adb2</color>
    <color name="text_tertiary">#9aa0a6</color>

    <color name="border">#2b2f33</color>
    <color name="border_strong">#3a3f44</color>

    <color name="wifi">#4ea89a</color>
    <color name="wifi_bg">#22312e</color>
    <color name="wifi_border">#3a5450</color>
    <color name="wifi_text">#7fc9bb</color>
    <color name="wifi_on_solid">#10201d</color>

    <color name="cellular">#d8a44c</color>
    <color name="cellular_bg">#33291a</color>
    <color name="cellular_border">#54421f</color>
    <color name="cellular_text">#e8bb6d</color>
    <color name="cellular_on_solid">#221806</color>

    <color name="accent">#d8a44c</color>
    <color name="accent_on">#1b1408</color>

    <color name="danger_text">#eda3a3</color>
    <color name="danger_bg">#2c1c1c</color>
    <color name="danger_border">#4a2a2a</color>

    <color name="neutral_text">#a9adb2</color>
    <color name="neutral_bg">#26292c</color>

    <!-- Light palette: dark text (>= AA on light bgs), darker semantic accents. -->
    <color name="bg_light">#f5f3ef</color>
    <color name="bg_secondary_light">#ffffff</color>
    <color name="bg_tertiary_light">#eae6de</color>
    <color name="input_bg_light">#ffffff</color>
    <color name="track_bg_light">#e3ded3</color>

    <color name="text_primary_light">#1b1e20</color>
    <color name="text_secondary_light">#4b5157</color>
    <color name="text_tertiary_light">#5f666d</color>

    <color name="border_light">#ddd8cf</color>
    <color name="border_strong_light">#b9b2a4</color>

    <color name="wifi_light">#2f7d6f</color>
    <color name="wifi_bg_light">#e1f0ec</color>
    <color name="wifi_border_light">#b9d9d2</color>
    <color name="wifi_text_light">#1e5f54</color>
    <color name="wifi_on_solid_light">#ffffff</color>

    <color name="cellular_light">#9a6a1f</color>
    <color name="cellular_bg_light">#f6ecd7</color>
    <color name="cellular_border_light">#e3cfa3</color>
    <color name="cellular_text_light">#7c5410</color>
    <color name="cellular_on_solid_light">#ffffff</color>

    <color name="accent_light">#8a5a12</color>
    <color name="accent_on_light">#ffffff</color>

    <color name="danger_text_light">#9c2b2b</color>
    <color name="danger_bg_light">#f9e4e4</color>
    <color name="danger_border_light">#e3b3b3</color>

    <color name="neutral_text_light">#4b5157</color>
    <color name="neutral_bg_light">#e8e4dc</color>

    <!-- AMOLED palette: only the bg family differs; text/solids reuse dark. -->
    <color name="bg_amoled">#000000</color>
    <color name="bg_secondary_amoled">#000000</color>
    <color name="bg_tertiary_amoled">#0a0a0a</color>
    <color name="input_bg_amoled">#000000</color>
    <color name="track_bg_amoled">#141414</color>
    <color name="border_amoled">#1f1f1f</color>
    <color name="border_strong_amoled">#2e2e2e</color>
    <color name="wifi_bg_amoled">#02110e</color>
    <color name="cellular_bg_amoled">#110c02</color>
    <color name="danger_bg_amoled">#100404</color>
    <color name="neutral_bg_amoled">#000000</color>
</resources>

```
`app/src/main/res/values/themes.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Dark (default): today's tokens, unchanged. -->
    <style name="Theme.DualNet" parent="android:Theme.Material.NoActionBar">
        <item name="android:windowBackground">?attr/dn_bg</item>
        <item name="android:colorAccent">?attr/dn_accent</item>
        <item name="android:textColorPrimary">?attr/dn_text_primary</item>
        <item name="android:textColorSecondary">?attr/dn_text_secondary</item>
        <item name="android:statusBarColor">?attr/dn_bg</item>
        <item name="android:navigationBarColor">?attr/dn_bg_secondary</item>
        <item name="android:windowLightStatusBar">false</item>
        <item name="android:fontFamily">sans-serif</item>

        <item name="dn_bg">@color/bg</item>
        <item name="dn_bg_secondary">@color/bg_secondary</item>
        <item name="dn_bg_tertiary">@color/bg_tertiary</item>
        <item name="dn_input_bg">@color/input_bg</item>
        <item name="dn_track_bg">@color/track_bg</item>
        <item name="dn_text_primary">@color/text_primary</item>
        <item name="dn_text_secondary">@color/text_secondary</item>
        <item name="dn_text_tertiary">@color/text_tertiary</item>
        <item name="dn_border">@color/border</item>
        <item name="dn_border_strong">@color/border_strong</item>
        <item name="dn_wifi">@color/wifi</item>
        <item name="dn_wifi_bg">@color/wifi_bg</item>
        <item name="dn_wifi_border">@color/wifi_border</item>
        <item name="dn_wifi_text">@color/wifi_text</item>
        <item name="dn_wifi_on_solid">@color/wifi_on_solid</item>
        <item name="dn_cellular">@color/cellular</item>
        <item name="dn_cellular_bg">@color/cellular_bg</item>
        <item name="dn_cellular_border">@color/cellular_border</item>
        <item name="dn_cellular_text">@color/cellular_text</item>
        <item name="dn_cellular_on_solid">@color/cellular_on_solid</item>
        <item name="dn_accent">@color/accent</item>
        <item name="dn_accent_on">@color/accent_on</item>
        <item name="dn_danger_text">@color/danger_text</item>
        <item name="dn_danger_bg">@color/danger_bg</item>
        <item name="dn_danger_border">@color/danger_border</item>
        <item name="dn_neutral_text">@color/neutral_text</item>
        <item name="dn_neutral_bg">@color/neutral_bg</item>
    </style>

    <!-- AMOLED Dark: pure-black background family, dark text/solids reused. -->
    <style name="Theme.DualNet.Amoled" parent="android:Theme.Material.NoActionBar">
        <item name="android:windowBackground">?attr/dn_bg</item>
        <item name="android:colorAccent">?attr/dn_accent</item>
        <item name="android:textColorPrimary">?attr/dn_text_primary</item>
        <item name="android:textColorSecondary">?attr/dn_text_secondary</item>
        <item name="android:statusBarColor">?attr/dn_bg</item>
        <item name="android:navigationBarColor">?attr/dn_bg_secondary</item>
        <item name="android:windowLightStatusBar">false</item>
        <item name="android:fontFamily">sans-serif</item>

        <item name="dn_bg">@color/bg_amoled</item>
        <item name="dn_bg_secondary">@color/bg_secondary_amoled</item>
        <item name="dn_bg_tertiary">@color/bg_tertiary_amoled</item>
        <item name="dn_input_bg">@color/input_bg_amoled</item>
        <item name="dn_track_bg">@color/track_bg_amoled</item>
        <item name="dn_text_primary">@color/text_primary</item>
        <item name="dn_text_secondary">@color/text_secondary</item>
        <item name="dn_text_tertiary">@color/text_tertiary</item>
        <item name="dn_border">@color/border_amoled</item>
        <item name="dn_border_strong">@color/border_strong_amoled</item>
        <item name="dn_wifi">@color/wifi</item>
        <item name="dn_wifi_bg">@color/wifi_bg_amoled</item>
        <item name="dn_wifi_border">@color/wifi_border</item>
        <item name="dn_wifi_text">@color/wifi_text</item>
        <item name="dn_wifi_on_solid">@color/wifi_on_solid</item>
        <item name="dn_cellular">@color/cellular</item>
        <item name="dn_cellular_bg">@color/cellular_bg_amoled</item>
        <item name="dn_cellular_border">@color/cellular_border</item>
        <item name="dn_cellular_text">@color/cellular_text</item>
        <item name="dn_cellular_on_solid">@color/cellular_on_solid</item>
        <item name="dn_accent">@color/accent</item>
        <item name="dn_accent_on">@color/accent_on</item>
        <item name="dn_danger_text">@color/danger_text</item>
        <item name="dn_danger_bg">@color/danger_bg_amoled</item>
        <item name="dn_danger_border">@color/danger_border</item>
        <item name="dn_neutral_text">@color/neutral_text</item>
        <item name="dn_neutral_bg">@color/neutral_bg_amoled</item>
    </style>

    <!-- Light: Material.Light parent so system widgets/status bar flip too. -->
    <style name="Theme.DualNet.Light" parent="android:Theme.Material.Light.NoActionBar">
        <item name="android:windowBackground">?attr/dn_bg</item>
        <item name="android:colorAccent">?attr/dn_accent</item>
        <item name="android:textColorPrimary">?attr/dn_text_primary</item>
        <item name="android:textColorSecondary">?attr/dn_text_secondary</item>
        <item name="android:statusBarColor">?attr/dn_bg</item>
        <item name="android:navigationBarColor">?attr/dn_bg_secondary</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:fontFamily">sans-serif</item>

        <item name="dn_bg">@color/bg_light</item>
        <item name="dn_bg_secondary">@color/bg_secondary_light</item>
        <item name="dn_bg_tertiary">@color/bg_tertiary_light</item>
        <item name="dn_input_bg">@color/input_bg_light</item>
        <item name="dn_track_bg">@color/track_bg_light</item>
        <item name="dn_text_primary">@color/text_primary_light</item>
        <item name="dn_text_secondary">@color/text_secondary_light</item>
        <item name="dn_text_tertiary">@color/text_tertiary_light</item>
        <item name="dn_border">@color/border_light</item>
        <item name="dn_border_strong">@color/border_strong_light</item>
        <item name="dn_wifi">@color/wifi_light</item>
        <item name="dn_wifi_bg">@color/wifi_bg_light</item>
        <item name="dn_wifi_border">@color/wifi_border_light</item>
        <item name="dn_wifi_text">@color/wifi_text_light</item>
        <item name="dn_wifi_on_solid">@color/wifi_on_solid_light</item>
        <item name="dn_cellular">@color/cellular_light</item>
        <item name="dn_cellular_bg">@color/cellular_bg_light</item>
        <item name="dn_cellular_border">@color/cellular_border_light</item>
        <item name="dn_cellular_text">@color/cellular_text_light</item>
        <item name="dn_cellular_on_solid">@color/cellular_on_solid_light</item>
        <item name="dn_accent">@color/accent_light</item>
        <item name="dn_accent_on">@color/accent_on_light</item>
        <item name="dn_danger_text">@color/danger_text_light</item>
        <item name="dn_danger_bg">@color/danger_bg_light</item>
        <item name="dn_danger_border">@color/danger_border_light</item>
        <item name="dn_neutral_text">@color/neutral_text_light</item>
        <item name="dn_neutral_bg">@color/neutral_bg_light</item>
    </style>

    <style name="MicroLabel">
        <item name="android:textSize">11sp</item>
        <item name="android:letterSpacing">0.18</item>
        <item name="android:textColor">?attr/dn_text_tertiary</item>
        <item name="android:textStyle">bold</item>
    </style>
</resources>

```
`app/src/main/res/xml/network_security_config.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Downloads must support user-entered http:// links (many file hosts are
     HTTP-only or redirect). The user explicitly pastes the URL, so cleartext
     is permitted for app traffic (BUG-16). HTTPS remains preferred wherever
     the server offers it; OkHttp follows redirects either way. -->
<network-security-config>
    <base-config cleartextTrafficPermitted="true" />
</network-security-config>

```
`app/src/test/java/dev/dualnet/core/format/SpeedFormatTest.kt`:

```kt
package dev.dualnet.core.format

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeedFormatTest {

    @Test
    fun `bytes per second below one KB`() {
        assertEquals("0 KB/s", SpeedFormat.format(0L))
        assertEquals("0.5 KB/s", SpeedFormat.format(512L))
        assertEquals("1 KB/s", SpeedFormat.format(999L))
    }

    @Test
    fun `kilobytes per second in KB range`() {
        assertEquals("1 KB/s", SpeedFormat.format(1_000L))
        assertEquals("850 KB/s", SpeedFormat.format(850_000L))
    }

    @Test
    fun `megabytes per second in MB range`() {
        assertEquals("12.6 MB/s", SpeedFormat.format(12_600_000L))
        assertEquals("166.9 MB/s", SpeedFormat.format(166_904_257L))
        assertEquals("999 MB/s", SpeedFormat.format(999_000_000L))
    }

    @Test
    fun `gigabytes per second at GB range`() {
        assertEquals("1.50 GB/s", SpeedFormat.format(1_500_000_000L))
    }

    @Test
    fun `parts splits value and unit for hero display`() {
        assertEquals("166.9" to "MB/s", SpeedFormat.parts(166_904_257L))
    }
}

```
`app/src/test/java/dev/dualnet/core/http/CountingSinkTest.kt`:

```kt
package dev.dualnet.core.http

import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class CountingSinkTest {

    @Test
    fun `counting sink throws at byte cap and does not count beyond it`() {
        val sink = CountingSink(DiscardSink, maxBytes = 10L)
        val buf = Buffer()
        buf.write(ByteArray(8))
        sink.write(buf, 8L)
        assertEquals(8L, sink.bytesWritten)

        val buf2 = Buffer()
        buf2.write(ByteArray(8))
        val ex = assertThrows(IOException::class.java) { sink.write(buf2, 8L) }
        assertTrue(ex.message!!.contains("byte cap"))
        assertEquals(8L, sink.bytesWritten)
    }
}

```
`app/src/test/java/dev/dualnet/core/http/PerNetworkDnsTest.kt`:

```kt
package dev.dualnet.core.http

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class PerNetworkDnsTest {

    private val addr = InetAddress.getByName("93.184.216.34")

    @Test
    fun `successful lookup is cached - resolve runs once`() {
        val calls = AtomicInteger(0)
        val dns = PerNetworkDns({ calls.incrementAndGet(); listOf(addr) }, timeoutMs = 5_000L)

        assertEquals(listOf(addr), dns.lookup("mirror.example"))
        assertEquals(listOf(addr), dns.lookup("mirror.example"))
        assertEquals(1, calls.get())
    }

    @Test
    fun `slow lookup times out instead of parking the caller`() {
        val dns = PerNetworkDns({ Thread.sleep(5_000L); listOf(addr) }, timeoutMs = 100L)

        val started = System.nanoTime()
        assertThrows(UnknownHostException::class.java) { dns.lookup("mirror.example") }
        val elapsedMs = (System.nanoTime() - started) / 1_000_000L
        assertTrue("lookup took ${elapsedMs}ms, expected < 2000ms", elapsedMs < 2_000L)
    }

    @Test
    fun `concurrent lookups for one host share a single resolve`() {
        val calls = AtomicInteger(0)
        val dns = PerNetworkDns(
            { Thread.sleep(300L); calls.incrementAndGet(); listOf(addr) },
            timeoutMs = 5_000L,
        )
        val pool = Executors.newFixedThreadPool(4)
        try {
            val gate = CountDownLatch(1)
            val futures = (1..4).map {
                pool.submit<List<InetAddress>> {
                    gate.await()
                    dns.lookup("mirror.example")
                }
            }
            gate.countDown()
            futures.forEach { assertEquals(listOf(addr), it.get(5, TimeUnit.SECONDS)) }
            assertEquals(1, calls.get())
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun `empty result is not cached - next lookup retries`() {
        val calls = AtomicInteger(0)
        val dns = PerNetworkDns({ calls.incrementAndGet(); emptyList() }, timeoutMs = 5_000L)

        assertThrows(UnknownHostException::class.java) { dns.lookup("mirror.example") }
        assertThrows(UnknownHostException::class.java) { dns.lookup("mirror.example") }
        assertEquals(2, calls.get())
    }

    @Test
    fun `timed-out lookup does not pin stale failure after background resolve finishes`() {
        val calls = AtomicInteger(0)
        val dns = PerNetworkDns(
            {
                val n = calls.incrementAndGet()
                if (n == 1) {
                    Thread.sleep(200L)
                    emptyList()
                } else {
                    listOf(addr)
                }
            },
            timeoutMs = 50L,
        )

        assertThrows(UnknownHostException::class.java) { dns.lookup("mirror.example") }
        Thread.sleep(250L) // Let first resolve finish and clean up inFlight via whenComplete.
        assertEquals(listOf(addr), dns.lookup("mirror.example"))
        assertEquals(2, calls.get())
    }

    @Test
    fun `interleaveAddressFamilies places alternate family second for fast Happy Eyeballs`() {
        val v4a = InetAddress.getByName("141.95.207.211")
        val v4b = InetAddress.getByName("141.95.207.212")
        val v6a = InetAddress.getByName("2001:41d0:242:d300::")
        assertEquals(listOf(v4a, v6a, v4b), interleaveAddressFamilies(listOf(v4a, v4b, v6a)))
        assertEquals(listOf(v6a, v4a, v4b), interleaveAddressFamilies(listOf(v6a, v4a, v4b)))
        assertEquals(listOf(v4a, v4b), interleaveAddressFamilies(listOf(v4a, v4b)))
        assertEquals(listOf(addr), interleaveAddressFamilies(listOf(addr)))
    }
}

```
`app/src/test/java/dev/dualnet/core/network/NetworkAcquisitionTest.kt`:

```kt
package dev.dualnet.core.network

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class NetworkAcquisitionTest {

    @Test
    fun `first radio returning null does not truncate remaining radio to grace timeout`() = runBlocking {
        val acquired = acquireDualWith(
            allowCellular = true,
            secondaryGraceMs = 50L,
            acquireWifi = { delay(10L); null },
            acquireCell = { delay(250L); "cell-net" },
        )
        assertEquals(listOf(Transport.CELLULAR to "cell-net"), acquired)

        val reversed = acquireDualWith(
            allowCellular = true,
            secondaryGraceMs = 50L,
            acquireWifi = { delay(250L); "wifi-net" },
            acquireCell = { delay(10L); null },
        )
        assertEquals(listOf(Transport.WIFI to "wifi-net"), reversed)
    }

    @Test
    fun `when first radio succeeds slow sibling only waits for secondary grace`() = runBlocking {
        val started = System.nanoTime()
        val acquired = acquireDualWith(
            allowCellular = true,
            secondaryGraceMs = 80L,
            acquireWifi = { delay(10L); "wifi-net" },
            acquireCell = { delay(5_000L); "cell-net" },
        )
        val elapsedMs = (System.nanoTime() - started) / 1_000_000L
        assertEquals(listOf(Transport.WIFI to "wifi-net"), acquired)
        assertFalse("waited ${elapsedMs}ms for slow sibling", elapsedMs > 1_000L)
    }

    @Test
    fun `when both radios succeed within grace both are returned`() = runBlocking {
        val acquired = acquireDualWith(
            allowCellular = true,
            secondaryGraceMs = 300L,
            acquireWifi = { delay(10L); "wifi-net" },
            acquireCell = { delay(30L); "cell-net" },
        )
        assertEquals(
            listOf(Transport.WIFI to "wifi-net", Transport.CELLULAR to "cell-net"),
            acquired,
        )
    }

    @Test
    fun `cellular is skipped when allowCellular is false`() = runBlocking {
        var cellCalled = false
        val acquired = acquireDualWith(
            allowCellular = false,
            secondaryGraceMs = 100L,
            acquireWifi = { "wifi-net" },
            acquireCell = { cellCalled = true; "cell-net" },
        )
        assertEquals(listOf(Transport.WIFI to "wifi-net"), acquired)
        assertFalse(cellCalled)
    }
}

```
`app/src/test/java/dev/dualnet/core/network/SnapshotMappingTest.kt`:

```kt
package dev.dualnet.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** T004 (RED first): pure facts -> entry mapping + dedup (FR-008). */
class SnapshotMappingTest {

    private fun facts(
        handle: Long = 200L,
        wifi: Boolean = false,
        cellular: Boolean = true,
        vpn: Boolean = false,
        internet: Boolean = true,
        validated: Boolean = true,
        notMetered: Boolean = false,
    ) = snapshotEntryFromFacts(
        handle = handle,
        hasWifi = wifi,
        hasCellular = cellular,
        isVpn = vpn,
        internetCapable = internet,
        validated = validated,
        notMetered = notMetered,
        interfaceName = "rmnet_data2",
        dnsServers = listOf("203.0.113.1"),
        privateDnsServerName = "dns.example",
    )

    @Test
    fun `cellular facts map to cellular entry metered when not notMetered`() {
        val e = facts()
        assertEquals(Transport.CELLULAR, e.transport)
        assertEquals(listOf(Transport.CELLULAR), e.transports)
        assertTrue(e.internetCapable)
        assertTrue(e.validated)
        assertTrue(e.metered)
        assertEquals("rmnet_data2", e.interfaceName)
        assertEquals("dns.example", e.privateDnsServerName)
        assertFalse(e.isVpn)
    }

    @Test
    fun `wifi wins primary when both direct transports present`() {
        val e = facts(wifi = true, cellular = true, notMetered = true)
        assertEquals(Transport.WIFI, e.transport)
        assertEquals(listOf(Transport.WIFI, Transport.CELLULAR), e.transports)
        assertFalse(e.metered)
    }

    @Test
    fun `vpn tunnel maps to OTHER with isVpn flagged`() {
        val e = facts(wifi = false, cellular = false, vpn = true)
        assertEquals(Transport.OTHER, e.transport)
        assertTrue(e.isVpn)
    }

    @Test
    fun `dedup keeps last facts per handle`() {
        val first = facts(handle = 100L, validated = false)
        val other = facts(handle = 200L)
        val last = facts(handle = 100L, validated = true)
        val deduped = deduplicateByHandle(listOf(first, other, last))
        assertEquals(2, deduped.size)
        assertTrue(deduped.first { it.networkHandle == 100L }.validated)
    }

    @Test
    fun `dedup of empty list is empty`() {
        assertTrue(deduplicateByHandle(emptyList()).isEmpty())
    }
}

```
`app/src/test/java/dev/dualnet/core/storage/PublishPlanTest.kt`:

```kt
package dev.dualnet.core.storage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class PublishPlanTest {

    @Test
    fun `resolve reuses an exact-name match`() {
        val plan = PublishPlanResolver.resolve(listOf("report.pdf", "other.txt"), "report.pdf")
        assertEquals("report.pdf", plan.targetName)
        assertTrue(plan.reuseExisting)
    }

    @Test
    fun `resolve creates when the name is absent`() {
        val plan = PublishPlanResolver.resolve(listOf("other.txt"), "report.pdf")
        assertEquals("report.pdf", plan.targetName)
        assertFalse(plan.reuseExisting)
    }

    @Test
    fun `resolve ignores a numbered duplicate when the plain name is absent`() {
        // MediaProvider's "name (1).ext" must never be mistaken for the target:
        // the publish creates report.pdf itself instead of reusing the (1) copy.
        val plan = PublishPlanResolver.resolve(listOf("report (1).pdf"), "report.pdf")
        assertEquals("report.pdf", plan.targetName)
        assertFalse(plan.reuseExisting)
    }

    @Test
    fun `sanitize replaces separator and wildcard characters`() {
        assertEquals("a_b_c_.zip", sanitizeName("a:b*c?.zip"))
        assertEquals("a_b_c_d_e_f_g_h_i_j.bin", sanitizeName("a/b\\c:d*e?f\"g<h>i|j.bin"))
    }

    @Test
    fun `sanitize rejects dot names and empty names`() {
        assertEquals("download", sanitizeName(".."))
        assertEquals("download", sanitizeName("."))
        assertEquals("download", sanitizeName(""))
        assertEquals("download", sanitizeName("   "))
    }

    @Test
    fun `sanitize trims surrounding whitespace`() {
        assertEquals("report.pdf", sanitizeName("  report.pdf  "))
    }

    @Test
    fun `relativePaths walks a directory tree files-first`() {
        val root = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            File(root, "a.mkv").writeText("x")
            val subs = File(root, "Subs").apply { mkdirs() }
            File(subs, "en.srt").writeText("y")
            assertEquals(
                listOf("a.mkv" to false, "Subs" to true, "Subs/en.srt" to false),
                relativePaths(root),
            )
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `relativePaths sanitises unsafe name segments`() {
        // Torrent metadata is attacker-controlled: a ':' or '?' in a file or
        // folder name must not abort the folder/document creation.
        val root = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            File(root, "a:b.mkv").writeText("x")
            val bad = File(root, "S?ubs").apply { mkdirs() }
            File(bad, "e*n.srt").writeText("y")
            assertEquals(
                listOf("a_b.mkv" to false, "S_ubs" to true, "S_ubs/e_n.srt" to false),
                relativePaths(root),
            )
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `walkEntries keeps the on-disk name and the sanitised target apart`() {
        // A copier must read "a:b.mkv" from disk but write "a_b.mkv" into the
        // folder; sanitising the source path would look for a file that does
        // not exist and silently publish nothing.
        val root = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            File(root, "a:b.mkv").writeText("payload")
            val entries = walkEntries(root)
            assertEquals(1, entries.size)
            assertEquals("a:b.mkv", entries[0].sourcePath)
            assertEquals("a_b.mkv", entries[0].targetPath)
            assertFalse(entries[0].isDirectory)
            assertEquals(listOf("a_b.mkv" to false), relativePaths(root))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `siblingName keeps the extension so providers infer the right type`() {
        assertEquals("report.dualnet-part.pdf", siblingName("report.pdf", "dualnet-part"))
        assertEquals("archive.tar.dualnet-part.gz", siblingName("archive.tar.gz", "dualnet-part"))
    }

    @Test
    fun `siblingName handles extensionless names`() {
        assertEquals("Makefile.dualnet-part", siblingName("Makefile", "dualnet-part"))
    }

    @Test
    fun `siblingName stays distinct from the target and from each other`() {
        // The temp and the backup must not collide with the real name or with
        // each other, or the swap would overwrite the very file it protects.
        val target = "report.pdf"
        val temp = siblingName(target, "dualnet-part")
        val backup = siblingName(target, "dualnet-old")
        assertNotEquals(target, temp)
        assertNotEquals(target, backup)
        assertNotEquals(temp, backup)
    }

    @Test
    fun `siblingName sanitises a hostile base name`() {
        assertEquals("a_b.dualnet-part.mkv", siblingName("a:b.mkv", "dualnet-part"))
    }

    @Test
    fun `targetCollisions reports names that sanitise to the same path`() {
        // "a:b.txt" and "a?b.txt" are two different files on disk but one
        // document name in the chosen folder. Publishing both silently
        // overwrites the first with the second, losing payload.
        val root = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            File(root, "a:b.txt").writeText("1")
            File(root, "a?b.txt").writeText("2")
            File(root, "ok.txt").writeText("3")
            assertEquals(listOf("a_b.txt"), targetCollisions(walkEntries(root)))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `targetCollisions is empty for a clean tree`() {
        val root = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            File(root, "a.txt").writeText("1")
            File(root, "Subs").mkdirs()
            File(root, "Subs/a.txt").writeText("2")
            assertEquals(emptyList<String>(), targetCollisions(walkEntries(root)))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun `relativePaths yields a single entry for a file payload`() {
        val dir = Files.createTempDirectory("publish-plan-test").toFile()
        try {
            val file = File(dir, "movie.mkv").apply { writeText("x") }
            assertEquals(listOf("movie.mkv" to false), relativePaths(file))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `prioritizeMediaStoreIds ignores unowned legacy rows and selects owned rows`() {
        val candidates = listOf(
            33449L to null,
            33500L to "com.other.app",
            33582L to "dev.dualnet",
        )
        assertEquals(listOf(33582L), prioritizeMediaStoreIds(candidates, "dev.dualnet"))
    }
}

```
`app/src/test/java/dev/dualnet/engine/ChunkPlanTest.kt`:

```kt
package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChunkPlanTest {

    @Test
    fun `block size targets 8 blocks for 10 MiB on one network`() {
        // ceil(10 MiB / (1 network * 4 streams * 2)) = 1.25 MiB (above 1 MiB floor)
        assertEquals(1_310_720L, ChunkPlanner.blockSize(10L * 1024 * 1024, 1, 4))
    }

    @Test
    fun `block size clamps to 8 MiB maximum for huge files`() {
        val bs = ChunkPlanner.blockSize(1_000L * 1024 * 1024, networkCount = 2, streamsPerNetwork = 4)
        assertEquals(ChunkPlanner.MAX_BLOCK_BYTES, bs)
        assertTrue(bs in ChunkPlanner.MIN_BLOCK_BYTES..ChunkPlanner.MAX_BLOCK_BYTES)
    }

    @Test
    fun `plan covers total exactly without gaps`() {
        val total = 10_000_001L
        val blocks = ChunkPlanner.plan(total, 1_048_576L)
        assertEquals(total, blocks.sumOf { it.size })
        assertEquals(0L, blocks.first().start)
        assertEquals(total, blocks.last().endExclusive)
        blocks.forEachIndexed { i, b -> assertEquals(i, b.index) }
        for (i in 1 until blocks.size) {
            assertEquals(blocks[i - 1].endExclusive, blocks[i].start)
        }
    }

    @Test
    fun `stream budget scales down on low-core devices`() {
        // 1-core device, 2 networks: 2 workers per network (4 threads total).
        assertEquals(2, ChunkPlanner.streamsPerNetwork(cores = 1, networkCount = 2, requested = 4))
        // 1-core device, 1 network: still 2 streams for TCP window overlap.
        assertEquals(2, ChunkPlanner.streamsPerNetwork(cores = 1, networkCount = 1, requested = 4))
        // 2-core device: 3 per network.
        assertEquals(3, ChunkPlanner.streamsPerNetwork(cores = 2, networkCount = 2, requested = 4))
        // >= 4 cores: requested count passes through unchanged.
        assertEquals(4, ChunkPlanner.streamsPerNetwork(cores = 8, networkCount = 2, requested = 4))
        // Never below one stream per network, even when requested is small.
        assertEquals(1, ChunkPlanner.streamsPerNetwork(cores = 1, networkCount = 2, requested = 1))
    }

    @Test
    fun `content range parsing`() {
        assertEquals(10_485_760L, ChunkPlanner.parseContentRangeTotal("bytes 0-1023/10485760"))
        assertEquals(0L, ChunkPlanner.parseContentRangeTotal("bytes */0"))
        assertEquals(null, ChunkPlanner.parseContentRangeTotal("bytes */*"))
        assertEquals(null, ChunkPlanner.parseContentRangeTotal(null))
        assertEquals(0L, ChunkPlanner.parseContentRangeStart("bytes 0-1023/100"))
        assertEquals(500L, ChunkPlanner.parseContentRangeStart("bytes 500-999/1000"))
    }
}

```
`app/src/test/java/dev/dualnet/engine/DownloadManifestTest.kt`:

```kt
package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadManifestTest {

    private fun sample() = DownloadManifest(
        url = "https://proof.ovh.net/files/10Mb.dat",
        totalBytes = 10_485_760L,
        etag = "\"abc123\"",
        blockSize = 1_048_576L,
        completed = List(10) { it < 3 },
    )

    @Test
    fun `round trips through serialize and parse including lastModified and legacy format`() {
        val m = sample().copy(lastModified = "Wed, 21 Oct 2026 07:28:00 GMT")
        assertEquals(m, DownloadManifest.parse(m.serialize()))

        // Legacy manifests without lastModified still parse cleanly.
        val legacy = """
            dualnet-manifest-v1
            url=https://proof.ovh.net/files/10Mb.dat
            total=10485760
            etag="abc123"
            blockSize=1048576
            completed=1110000000
        """.trimIndent()
        assertEquals(sample(), DownloadManifest.parse(legacy))
    }

    @Test
    fun `withBlockCompleted marks only that block`() {
        val m = sample().withBlockCompleted(5)
        assertTrue(m.completed[5])
        assertEquals(4, m.completedCount)
    }

    @Test
    fun `claimed end offset is the last completed block edge`() {
        // Three completed 1 MiB blocks -> staged file must be at least 3 MiB.
        assertEquals(3L * 1_048_576L, sample().claimedEndOffset())
        // Nothing complete -> no coverage claimed (fresh start is fine).
        val fresh = sample().copy(completed = List(10) { false })
        assertEquals(0L, fresh.claimedEndOffset())
        // Non-contiguous completion: the highest claimed block sets the bound.
        val sparse = sample().copy(completed = List(10) { it == 7 })
        assertEquals(8L * 1_048_576L, sparse.claimedEndOffset())
        // Final short block clamps to the file size.
        val tail = DownloadManifest("u", 10L, null, 4L, List(3) { true })
        assertEquals(10L, tail.claimedEndOffset())
    }

    @Test
    fun `malformed manifests parse to null`() {
        assertNull(DownloadManifest.parse(""))
        assertNull(DownloadManifest.parse("garbage\nlines\nhere"))
        assertNull(DownloadManifest.parse(sample().serialize().replace("total=10485760", "total=oops")))
        // Wrong completed length.
        val bad = sample().serialize().replace("completed=1110000000", "completed=111")
        assertNull(DownloadManifest.parse(bad))
    }
}

```
`app/src/test/java/dev/dualnet/engine/HttpResponseValidationTest.kt`:

```kt
package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HttpResponseValidationTest {

    @Test
    fun `parseContentRange handles bounded, star-total, and malformed headers`() {
        assertEquals(ContentRange(0L, 1023L, 10_485_760L), HttpMeta.parseContentRange("bytes 0-1023/10485760"))
        assertEquals(ContentRange(1024L, 2047L, null), HttpMeta.parseContentRange("  bytes 1024-2047/*  "))
        assertNull(HttpMeta.parseContentRange("bytes */100"))
        assertNull(HttpMeta.parseContentRange("bytes 500-100/1000"))
        assertNull(HttpMeta.parseContentRange(null))
    }

    @Test
    fun `normalizeEtag strips weak markers, quotes, and compression suffixes`() {
        assertEquals("abc123", HttpMeta.normalizeEtag("W/\"abc123\""))
        assertEquals("abc123", HttpMeta.normalizeEtag("\"abc123-gzip\""))
        assertTrue(HttpMeta.etagsCompatible("W/\"abc123\"", "\"abc123\""))
        assertFalse(HttpMeta.etagsCompatible("\"v1\"", "\"v2\""))
        assertTrue(HttpMeta.etagsCompatible(null, "\"v2\""))
    }

    @Test
    fun `parseRetryAfterMs handles delta seconds and HTTP dates`() {
        assertEquals(15_000L, HttpMeta.parseRetryAfterMs("15", nowMs = 1_000L))
        assertEquals(0L, HttpMeta.parseRetryAfterMs("not-a-date", nowMs = 1_000L))
        // 1970-01-01T00:00:10Z -> 10_000 ms; with nowMs=4_000L -> 6_000 ms.
        assertEquals(6_000L, HttpMeta.parseRetryAfterMs("Thu, 01 Jan 1970 00:00:10 GMT", nowMs = 4_000L))
    }

    @Test
    fun `parseContentDispositionFilename decodes RFC 5987, quoted, and RFC 2047 names safely`() {
        assertEquals(
            "report final.pdf",
            HttpMeta.parseContentDispositionFilename("attachment; filename=\"fallback.pdf\"; filename*=UTF-8''report%20final.pdf"),
        )
        assertEquals(
            "semi;colon.tar.gz",
            HttpMeta.parseContentDispositionFilename("attachment; filename=\"semi;colon.tar.gz\""),
        )
        assertEquals(
            "arch.iso",
            HttpMeta.parseContentDispositionFilename("inline; filename=arch.iso"),
        )
        // RFC 2047 base64 ("hello.txt")
        assertEquals(
            "hello.txt",
            HttpMeta.parseContentDispositionFilename("attachment; filename=\"=?UTF-8?B?aGVsbG8udHh0?=\""),
        )
        // Traversal characters are sanitized.
        assertEquals(
            ".._.._evil.sh",
            HttpMeta.parseContentDispositionFilename("attachment; filename=\"../../evil.sh\""),
        )
    }

    @Test
    fun `isZeroByteContentRange, perRangeEtag, validatorsCompatible, and status helpers match Plexo rules`() {
        assertTrue(HttpMeta.isZeroByteContentRange("bytes */0"))
        assertFalse(HttpMeta.isZeroByteContentRange("bytes */1024"))
        assertFalse(HttpMeta.isZeroByteContentRange("bytes 0-0/1"))

        assertTrue(HttpMeta.isPerRangeEtag("\"r0\"", "\"r0\"", "\"r1\""))
        assertFalse(HttpMeta.isPerRangeEtag("\"r0\"", "\"r1\"", "\"r2\""))
        assertFalse(HttpMeta.isPerRangeEtag("\"same\"", "\"same\"", "\"same\""))

        assertTrue(HttpMeta.validatorsCompatible(null, "Wed, 21 Oct 2026 07:28:00 GMT", null, "Wed, 21 Oct 2026 07:28:00 GMT"))
        assertFalse(HttpMeta.validatorsCompatible(null, "Wed, 21 Oct 2026 07:28:00 GMT", null, "Thu, 22 Oct 2026 07:28:00 GMT"))
        assertFalse(HttpMeta.validatorsCompatible("\"e1\"", "same-date", "\"e2\"", "same-date"))

        assertTrue(HttpMeta.isTransientStatus(429))
        assertTrue(HttpMeta.isTransientStatus(503))
        assertFalse(HttpMeta.isTransientStatus(404))
        assertTrue(HttpMeta.isPermanentClientError(404))
        assertTrue(HttpMeta.isPermanentClientError(403))
        assertFalse(HttpMeta.isPermanentClientError(429))
    }
}

```
`app/src/test/java/dev/dualnet/engine/PeerAttributionTest.kt`:

```kt
package dev.dualnet.engine

import dev.dualnet.core.network.Transport
import org.junit.Assert.assertEquals
import org.junit.Test

class PeerAttributionTest {

    private val both = mapOf("192.168.1.7" to Transport.WIFI, "192.0.0.2" to Transport.CELLULAR)

    @Test
    fun `peers split by the local ip they arrived on`() {
        val split = PeerAttribution.split(
            listOf(
                PeerAttribution.Peer("192.168.1.7", 1_000L, 100L),
                PeerAttribution.Peer("192.0.0.2", 400L, 40L),
                PeerAttribution.Peer("192.168.1.7", 500L, 50L),
            ),
            both,
        )
        assertEquals(1_500L, split.wifiBytes)
        assertEquals(400L, split.cellBytes)
        assertEquals(150L, split.wifiSpeed)
        assertEquals(40L, split.cellSpeed)
    }

    @Test
    fun `unreported endpoint is dropped when two radios are bonded`() {
        val split = PeerAttribution.split(
            listOf(
                PeerAttribution.Peer(null, 900L, 90L),
                PeerAttribution.Peer("192.0.0.2", 100L, 10L),
            ),
            both,
        )
        assertEquals(0L, split.wifiBytes)
        assertEquals(100L, split.cellBytes)
    }

    @Test
    fun `unreported endpoint folds into the only bonded radio`() {
        val wifiOnly = mapOf("192.168.1.7" to Transport.WIFI)
        val split = PeerAttribution.split(
            listOf(PeerAttribution.Peer(null, 700L, 70L), PeerAttribution.Peer("1.2.3.4", 300L, 30L)),
            wifiOnly,
        )
        assertEquals(1_000L, split.wifiBytes)
        assertEquals(100L, split.wifiSpeed)
        assertEquals(0L, split.cellBytes)
    }

    @Test
    fun `no peers means no traffic`() {
        val split = PeerAttribution.split(emptyList(), both)
        assertEquals(0L, split.wifiBytes)
        assertEquals(0L, split.cellBytes)
        assertEquals(0L, split.wifiSpeed)
        assertEquals(0L, split.cellSpeed)
    }

    // --- CumulativeSplit: libtorrent per-connection counters reset on churn;
    // the plain split sum goes backwards, the cumulative one must not. ---

    @Test
    fun `cumulative totals survive peer disconnect`() {
        val acc = CumulativeSplit(both)
        var s = acc.sample(listOf(PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881")))
        assertEquals(1_000L, s.cellBytes)
        // Peer gone: plain split would report 0; cumulative keeps the total.
        s = acc.sample(emptyList())
        assertEquals(1_000L, s.cellBytes)
        assertEquals(0L, s.cellSpeed)
    }

    @Test
    fun `cumulative counts new bytes when a connection counter resets`() {
        val acc = CumulativeSplit(both)
        acc.sample(listOf(PeerAttribution.Peer("192.168.1.7", 500L, 50L, "9.9.9.9:6881")))
        // The counter belongs to a new connection even if the endpoint is reused.
        var s = acc.sample(listOf(PeerAttribution.Peer("192.168.1.7", 120L, 60L, "9.9.9.9:6881")))
        assertEquals(620L, s.wifiBytes)
        s = acc.sample(listOf(PeerAttribution.Peer("192.168.1.7", 800L, 60L, "9.9.9.9:6881")))
        assertEquals(1_300L, s.wifiBytes)
        assertEquals(60L, s.wifiSpeed)
    }

    @Test
    fun `cumulative reconnect on a new port counts fresh bytes`() {
        val acc = CumulativeSplit(both)
        acc.sample(listOf(PeerAttribution.Peer("192.0.0.2", 1_000L, 0L, "1.2.3.4:6881")))
        val s = acc.sample(listOf(PeerAttribution.Peer("192.0.0.2", 250L, 0L, "1.2.3.4:50001")))
        assertEquals(1_250L, s.cellBytes)
    }

    @Test
    fun `cumulative folds unreported endpoints into the only radio`() {
        val acc = CumulativeSplit(mapOf("192.168.1.7" to Transport.WIFI))
        val s = acc.sample(listOf(PeerAttribution.Peer(null, 700L, 70L, "5.5.5.5:6881")))
        assertEquals(700L, s.wifiBytes)
        assertEquals(70L, s.wifiSpeed)
    }

    @Test
    fun `cumulative does not credit OTHER transport to cellular`() {
        val acc = CumulativeSplit(mapOf("10.0.0.2" to Transport.OTHER, "192.168.1.7" to Transport.WIFI))
        val s = acc.sample(listOf(PeerAttribution.Peer("10.0.0.2", 500L, 50L, "1.1.1.1:6881")))
        assertEquals(0L, s.wifiBytes)
        assertEquals(0L, s.cellBytes)
    }

    @Test
    fun `late join and radio loss keep separate totals for the same remote peer`() {
        val interfaces = mutableMapOf("192.0.0.2" to Transport.CELLULAR)
        val acc = CumulativeSplit(interfaces)
        val cellPeer = PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881")
        acc.sample(listOf(cellPeer))

        interfaces["192.168.1.7"] = Transport.WIFI
        val wifiPeer = cellPeer.copy(localIp = "192.168.1.7", totalDownload = 250L)
        val bonded = acc.sample(listOf(cellPeer, wifiPeer))
        assertEquals(250L, bonded.wifiBytes)
        assertEquals(1_000L, bonded.cellBytes)
        assertEquals(2, bonded.sendingPeers)

        interfaces.remove("192.168.1.7")
        val recovered = acc.sample(listOf(cellPeer.copy(totalDownload = 1_100L), wifiPeer.copy(totalDownload = 300L)))
        assertEquals(250L, recovered.wifiBytes)
        assertEquals(1_100L, recovered.cellBytes)
    }

    @Test
    fun `reconnecting with the same endpoints counts new connection bytes`() {
        val acc = CumulativeSplit(both)
        val peer = PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881")
        acc.sample(listOf(peer))
        acc.sample(emptyList())
        val result = acc.sample(listOf(peer.copy(totalDownload = 250L)))
        assertEquals(1_250L, result.cellBytes)
    }

    @Test
    fun `ipv4 mapped ipv6 endpoints are attributed to the matching radio`() {
        val acc = CumulativeSplit(both)
        val result = acc.sample(listOf(
            PeerAttribution.Peer("::ffff:192.0.0.2", 500L, 50L, "1.2.3.4:6881"),
        ))
        assertEquals(500L, result.cellBytes)
        assertEquals(50L, result.cellSpeed)
    }

    @Test
    fun `distinct connections to the same remote retain independent counters`() {
        val acc = CumulativeSplit(both)
        val peer = PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881", localPort = 1000)
        val result = acc.sample(listOf(peer, peer.copy(totalDownload = 250L, localPort = 2000)))
        assertEquals(1_250L, result.cellBytes)
    }

    @Test
    fun `failed peer snapshot does not reset active connection counters`() {
        val acc = CumulativeSplit(both)
        val peer = PeerAttribution.Peer("192.0.0.2", 1_000L, 100L, "1.2.3.4:6881")
        acc.sample(listOf(peer))
        assertEquals(1_000L, acc.totals().cellBytes)
        assertEquals(1_200L, acc.sample(listOf(peer.copy(totalDownload = 1_200L))).cellBytes)
    }
}

```
`app/src/test/java/dev/dualnet/engine/SpeedSamplerTest.kt`:

```kt
package dev.dualnet.engine

import dev.dualnet.core.network.Transport
import org.junit.Test
import org.junit.Assert.*

class SpeedSamplerTest {

    private val wifi = Transport.WIFI
    private val cell = Transport.CELLULAR

    @Test
    fun `resumed run does not report the resumed bytes as fresh speed`() {
        val s = SpeedSampler()
        s.seedResumed(100L * 1024 * 1024) // 100 MiB already on disk
        // First sample establishes the baseline.
        assertEquals(0L, s.sample(0L, mapOf(wifi to 0L), 100L * 1024 * 1024).combined)
        // Half a second later 2 MiB actually arrived: ~4 MiB/s, not 200 MiB/s.
        val next = s.sample(500L, mapOf(wifi to 2L * 1024 * 1024), 102L * 1024 * 1024)
        assertEquals(4L * 1024 * 1024, next.combined)
    }

    @Test
    fun `per radio speeds split the combined total`() {
        val s = SpeedSampler()
        s.seedResumed(0L)
        s.sample(0L, mapOf(wifi to 0L, cell to 0L), 0L)
        val next = s.sample(
            1000L,
            mapOf(wifi to 1_000_000L, cell to 3_000_000L),
            4_000_000L,
        )
        assertEquals(1_000_000L, next.byTransport[wifi])
        assertEquals(3_000_000L, next.byTransport[cell])
        // Per-radio figures sum to the combined figure when both move.
        assertEquals(next.combined, next.byTransport.values.sum())
    }

    @Test
    fun `a counter reset does not produce a negative speed`() {
        val s = SpeedSampler()
        s.sample(0L, mapOf(wifi to 5_000_000L), 5_000_000L)
        // Worker restarted and its counter went back to zero.
        val next = s.sample(500L, mapOf(wifi to 0L), 0L)
        assertEquals(0L, next.combined)
        assertEquals(0L, next.byTransport[wifi])
    }

    @Test
    fun `smoothed speed converges on a steady rate`() {
        val s = SpeedSampler()
        s.sample(0L, mapOf(wifi to 0L), 0L)
        var last = 0L
        for (i in 1..20) {
            val bytes = i * 1_000_000L // +1 MB per 500 ms window = 2 MB/s
            last = s.sample(i * 500L, mapOf(wifi to bytes), bytes).combined
        }
        assertTrue("expected ~2 MB/s, got $last", last in 1_950_000L..2_050_000L)
    }
}

```
`app/src/test/java/dev/dualnet/engine/StreamGovernorTest.kt`:

```kt
package dev.dualnet.engine

import org.junit.Test
import org.junit.Assert.*

class StreamGovernorTest {

    private fun governor(min: Int = 1, maxStreams: Int = 4) = StreamGovernor(minStreams = min, maxStreams = maxStreams)

    @Test
    fun `grows while per-stream throughput holds`() {
        val g = governor(maxStreams = 4)
        // 100 ms at 1 stream = 1000 bytes/ms/stream.
        var s = g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L)
        assertEquals(2, s)
        // 2 streams still delivering 1000 bytes/ms/stream.
        s = g.next(currentStreams = 2, bytes = 200_000L, windowMs = 100L)
        assertEquals(3, s)
        // 3 streams still delivering 1000 bytes/ms/stream.
        s = g.next(currentStreams = 3, bytes = 300_000L, windowMs = 100L)
        assertEquals(4, s)
        // Already at max; stays.
        s = g.next(currentStreams = 4, bytes = 400_000L, windowMs = 100L)
        assertEquals(4, s)
    }

    @Test
    fun `reverts when per-stream throughput drops after growth`() {
        val g = governor(maxStreams = 4)
        // 1 stream → 2 streams.
        g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L)
        // 2 streams but only 100k total (50k/stream) — half of previous per-stream.
        val s = g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L)
        assertEquals(1, s)
        assertTrue(g.isSaturated())
    }

    @Test
    fun `shrinks on zero bytes (stall refresh)`() {
        val g = governor(min = 1, maxStreams = 4)
        g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L)
        val s = g.next(currentStreams = 2, bytes = 0L, windowMs = 100L)
        assertEquals(1, s)
        assertEquals(1, g.quietWindows())
    }

    @Test
    fun `quiet windows accumulate until the path is refreshed`() {
        val g = governor(min = 1, maxStreams = 4)
        g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L)
        repeat(3) { g.next(currentStreams = 1, bytes = 0L, windowMs = 100L) }
        assertEquals(3, g.quietWindows())

        // The caller refreshed this path's calls: the count restarts, so the
        // next quiet window is the first one again (no refresh/log every tick).
        g.onRefreshed(currentStreams = 1)
        assertEquals(0, g.quietWindows())
        g.next(currentStreams = 1, bytes = 0L, windowMs = 100L)
        assertEquals(1, g.quietWindows())
    }

    @Test
    fun `does not grow while saturated`() {
        val g = governor(maxStreams = 4)
        // Grow to 2.
        g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L)
        // Revert (efficiency drop): 2 streams is this path's ceiling.
        g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L)
        // Efficiency holds at 1 stream: the saturated flag clears, but the path
        // stays at 1 instead of immediately re-growing into the level that just
        // failed (that immediate re-grow was the 2 -> 1 oscillation).
        val s = g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L)
        assertEquals(1, s)
        assertFalse(g.isSaturated())
    }

    @Test
    fun `settles at the ceiling instead of re-growing into a saturated level`() {
        val g = governor(maxStreams = 4)
        // 1 → 2 (healthy).
        assertEquals(2, g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L))
        // 2 streams at half the per-stream rate: 2 is the real ceiling.
        assertEquals(1, g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L))
        // Healthy at 1 for a short while: no re-grow, so no 2 → 1 oscillation.
        repeat(3) {
            assertEquals(1, g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L))
        }
        // Sustained health re-probes one level after REPROBE_WINDOWS windows.
        val reProbes = (1..10).map { g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L) }
        assertTrue("expected one re-probe to 2, got $reProbes", reProbes.contains(2))
        // The re-probe fails again: the ceiling drops straight back, and the
        // path does not try 3 while 2 is known bad.
        assertEquals(1, g.next(currentStreams = 2, bytes = 100_000L, windowMs = 100L))
        assertTrue(g.isSaturated())
    }

    @Test
    fun `keeps extra stream when total throughput grows meaningfully despite per-stream dip`() {
        val g = governor(min = 1, maxStreams = 4)
        // 1 stream = 100k
        assertEquals(2, g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L))
        // 2 streams = 165k total (+65% total gain, 82.5k/stream): must NOT falsely revert to 1.
        assertEquals(3, g.next(currentStreams = 2, bytes = 165_000L, windowMs = 100L))
        assertFalse(g.isSaturated())
    }

    @Test
    fun `post-stall recovery re-baselines instead of comparing against pre-stall rate`() {
        val g = governor(min = 1, maxStreams = 4)
        g.next(currentStreams = 2, bytes = 400_000L, windowMs = 100L)
        // Path stalls for one window -> drops to 1 stream.
        assertEquals(1, g.next(currentStreams = 2, bytes = 0L, windowMs = 100L))
        // First recovered window at 1 stream establishes fresh baseline and grows immediately.
        assertEquals(2, g.next(currentStreams = 1, bytes = 120_000L, windowMs = 100L))
    }

    @Test
    fun `clamps to min and max`() {
        val g = governor(min = 1, maxStreams = 3)
        var s = g.next(currentStreams = 1, bytes = 0L, windowMs = 100L)
        assertEquals(1, s)
        // Force max.
        g.next(currentStreams = 1, bytes = 100_000L, windowMs = 100L)
        g.next(currentStreams = 2, bytes = 200_000L, windowMs = 100L)
        s = g.next(currentStreams = 3, bytes = 300_000L, windowMs = 100L)
        assertEquals(3, s)
    }

    @Test
    fun `onRateLimited halves streams and caps ceiling`() {
        val g = governor(min = 1, maxStreams = 4)
        assertEquals(2, g.onRateLimited(currentStreams = 4))
        assertTrue(g.isSaturated())
        // Re-establishing healthy baseline at 2 stays at 2 instead of jumping immediately back to 4.
        assertEquals(2, g.next(currentStreams = 2, bytes = 200_000L, windowMs = 100L))
    }
}

class BlockQueueTest {

    private val blocks = listOf(
        Block(index = 0, start = 0L, endExclusive = 8L * 1024 * 1024),
        Block(index = 1, start = 8L * 1024 * 1024, endExclusive = 16L * 1024 * 1024),
        Block(index = 2, start = 16L * 1024 * 1024, endExclusive = 24L * 1024 * 1024),
    )

    @Test
    fun `poll returns blocks in order`() {
        val q = BlockQueue(blocks)
        assertEquals(0, q.poll()!!.index)
        assertEquals(1, q.poll()!!.index)
        assertEquals(2, q.poll()!!.index)
        assertNull(q.poll())
    }

    @Test
    fun `requeue puts block back for another worker`() {
        val q = BlockQueue(blocks)
        val b = q.poll()!!
        q.requeue(b)
        // Requeue offers at the tail, so drain everything and check the block
        // is handed out again (to any worker, possibly on another network).
        val drained = generateSequence { q.poll() }.map { it.index }.toList()
        assertTrue(drained.contains(b.index))
        assertEquals(3, drained.size)
    }

    @Test
    fun `requeue skips already-completed blocks`() {
        val q = BlockQueue(blocks)
        val b = q.poll()!!
        q.markCompleted(b)
        q.requeue(b)
        // The completed block must not be offered again; the rest still drain.
        val drained = generateSequence { q.poll() }.map { it.index }.toList()
        assertFalse(drained.contains(b.index))
        assertEquals(2, drained.size)
    }

    @Test
    fun `attempt accounting accumulates across workers`() {
        val q = BlockQueue(blocks)
        val b = blocks[0]
        assertEquals(0, q.attemptCount(b))
        assertEquals(1, q.recordAttempt(b))
        assertEquals(2, q.recordAttempt(b))
    }

    @Test
    fun `markCompleted is idempotent`() {
        val q = BlockQueue(blocks)
        val b = blocks[0]
        assertTrue(q.markCompleted(b))
        assertFalse(q.markCompleted(b))
        assertTrue(q.isCompleted(b))
    }

    @Test
    fun `hedge gives one duplicate per block`() {
        val q = BlockQueue(blocks)
        // Drain the queue so only in-flight work remains (hedging is tail-only).
        q.poll(); q.poll(); q.poll()
        q.claim(blocks[0])
        val hedge1 = q.claimHedge()
        assertNotNull(hedge1)
        assertEquals(0, hedge1!!.index)
        // Second call must not return the same block again.
        val hedge2 = q.claimHedge()
        assertNull(hedge2)
    }

    @Test
    fun `hedge refuses when queue has real work`() {
        val q = BlockQueue(blocks)
        q.claim(blocks[0])
        assertNull(q.claimHedge()) // queue not empty
    }

    @Test
    fun `inFlightCount tracks claim and release`() {
        val q = BlockQueue(blocks)
        assertEquals(0, q.inFlightCount())
        q.claim(blocks[0])
        assertEquals(1, q.inFlightCount())
        q.release(blocks[0])
        assertEquals(0, q.inFlightCount())
    }

    @Test
    fun `pollAndClaim avoids failed transport when other blocks exist and falls back otherwise`() {
        val q = BlockQueue(blocks)
        q.markFailedOn(blocks[0], dev.dualnet.core.network.Transport.WIFI)
        // WIFI skips block 0 and claims block 1 instead.
        val picked = q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = true, nowMs = 100L)
        assertEquals(1, picked!!.index)
        assertEquals(1, q.inFlightCount())
        // Drain block 2 as well; now only avoided block 0 remains, so WIFI still gets it.
        assertEquals(2, q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = true)!!.index)
        assertEquals(0, q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = true)!!.index)
    }

    @Test
    fun `frontier advances monotonically and survives requeue`() {
        val q = BlockQueue(blocks)
        val b = q.pollAndClaim(dev.dualnet.core.network.Transport.CELLULAR, preferAvoid = false)!!
        assertEquals(0L, q.frontier(b))
        q.advanceFrontier(b, 0L, 4_000_000L)
        assertEquals(4_000_000L, q.frontier(b))
        // Non-contiguous write beyond frontier must not create a hole.
        q.advanceFrontier(b, 5_000_000L, 6_000_000L)
        assertEquals(4_000_000L, q.frontier(b))
        q.release(b)
        q.requeue(b)
        assertEquals(4_000_000L, q.frontier(b))
    }

    @Test
    fun `gated hedge respects minimum age and remaining bytes`() {
        val q = BlockQueue(blocks)
        q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)
        q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)
        q.pollAndClaim(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)
        // Too many in flight (3 > 2).
        assertNull(q.claimHedge(nowMs = 5_000L, minAgeMs = 2_000L, minRemainingBytes = 1_000L))
        q.release(blocks[2])
        q.markCompleted(blocks[2])
        // Too young (only 500 ms elapsed).
        assertNull(q.claimHedge(nowMs = 1_500L, minAgeMs = 2_000L, minRemainingBytes = 1_000L))
        // Old enough and enough remaining -> hedge allowed.
        val h = q.claimHedge(nowMs = 3_500L, minAgeMs = 2_000L, minRemainingBytes = 1_000L)
        assertNotNull(h)
        assertEquals(0, h!!.index)
    }

    @Test
    fun `resetConsecutiveAttempts clears streak while preserving totalFailureCount`() {
        val q = BlockQueue(blocks)
        val b = blocks[0]
        assertEquals(1, q.recordAttempt(b))
        assertEquals(2, q.recordAttempt(b))
        q.resetConsecutiveAttempts(b)
        assertEquals(0, q.attemptCount(b))
        assertEquals(2, q.totalFailureCount(b))
        assertEquals(1, q.recordAttempt(b))
        assertEquals(3, q.totalFailureCount(b))
    }

    @Test
    fun `claimWork dynamically splits remaining tail and joins ahead segments on completion`() {
        val single = listOf(Block(index = 0, start = 0L, endExclusive = 8L * 1024 * 1024))
        val q = BlockQueue(single)

        val primary = q.claimWork(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)!!
        assertEquals(LeaseKind.PRIMARY, primary.kind)
        assertEquals(0L, primary.startOffset)
        assertEquals(8L * 1024 * 1024, primary.endLimit.get())

        // Primary wrote first 2 MiB; 6 MiB left -> free Cellular stream splits back half cleanly.
        q.recordLeaseWrite(primary, 0L, 2L * 1024 * 1024)
        val split = q.claimWork(dev.dualnet.core.network.Transport.CELLULAR, preferAvoid = false, nowMs = 1_100L)!!
        assertEquals(LeaseKind.SPLIT, split.kind)
        assertEquals(5L * 1024 * 1024, split.startOffset)
        assertEquals(8L * 1024 * 1024, split.endLimit.get())
        // Primary's upper limit was pulled back to split.startOffset -> zero duplicate bytes.
        assertEquals(5L * 1024 * 1024, primary.endLimit.get())

        // Split finishes [5 MiB, 8 MiB) FIRST -> frontier is still at 2 MiB until primary catches up.
        assertFalse(q.finishSegment(split, 8L * 1024 * 1024))
        q.releaseLease(split, requeueIfUncovered = false)
        assertEquals(2L * 1024 * 1024, q.frontier(single[0]))

        // Primary finishes up to its shortened boundary 5 MiB -> joins [5 MiB, 8 MiB) automatically -> done!
        assertTrue(q.finishSegment(primary, 5L * 1024 * 1024))
        q.releaseLease(primary, requeueIfUncovered = false)
        assertTrue(q.markCompleted(single[0]))
        assertEquals(8L * 1024 * 1024, q.frontier(single[0]))
    }

    @Test
    fun `claimWork recovers uncovered gap when split fails partway`() {
        val single = listOf(Block(index = 0, start = 0L, endExclusive = 8L * 1024 * 1024))
        val q = BlockQueue(single)

        val primary = q.claimWork(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)!!
        q.recordLeaseWrite(primary, 0L, 2L * 1024 * 1024)
        val split = q.claimWork(dev.dualnet.core.network.Transport.CELLULAR, preferAvoid = false, nowMs = 1_100L)!!
        assertEquals(5L * 1024 * 1024, split.startOffset)

        // Split dropped after writing 1 MiB -> partial segment [5 MiB, 6 MiB) saved, [6 MiB, 8 MiB) becomes GAP.
        assertFalse(q.finishSegment(split, 6L * 1024 * 1024))
        q.releaseLease(split, requeueIfUncovered = true)

        val gap = q.claimWork(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_200L)!!
        assertEquals(LeaseKind.GAP, gap.kind)
        assertEquals(6L * 1024 * 1024, gap.startOffset)
        assertEquals(8L * 1024 * 1024, gap.endLimit.get())
    }

    @Test
    fun `claimWork does not re-issue split range or complete block early when primary finishes first`() {
        val single = listOf(Block(index = 0, start = 0L, endExclusive = 8L * 1024 * 1024))
        val q = BlockQueue(single)

        val primary = q.claimWork(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)!!
        q.recordLeaseWrite(primary, 0L, 2L * 1024 * 1024)
        val split = q.claimWork(dev.dualnet.core.network.Transport.CELLULAR, preferAvoid = false, nowMs = 1_100L)!!
        assertEquals(LeaseKind.SPLIT, split.kind)
        assertEquals(5L * 1024 * 1024, split.startOffset)

        // Primary finishes its shortened [0, 5 MiB) range BEFORE split finishes [5 MiB, 8 MiB).
        assertFalse(q.finishSegment(primary, 5L * 1024 * 1024))
        q.releaseLease(primary, requeueIfUncovered = true)

        // Another free worker (with splitting disallowed for this probe) must NOT receive a
        // PRIMARY or GAP lease overlapping [5 MiB, 8 MiB) while split is active.
        assertNull(
            q.claimWork(
                dev.dualnet.core.network.Transport.WIFI,
                preferAvoid = false,
                nowMs = 1_200L,
                minSplitBytes = 4L * 1024 * 1024,
            ),
        )
        assertFalse(q.isCompleted(single[0]))

        // Split finishes [5 MiB, 8 MiB) -> joins cleanly -> markCompleted returns true for manifest persistence.
        assertTrue(q.finishSegment(split, 8L * 1024 * 1024))
        q.releaseLease(split, requeueIfUncovered = false)
        assertTrue(q.markCompleted(single[0]))
        assertEquals(8L * 1024 * 1024, q.frontier(single[0]))
    }

    @Test
    fun `hedge failure while primary active leaves markCompleted returning true for primary`() {
        val single = listOf(Block(index = 0, start = 0L, endExclusive = 512L * 1024))
        val q = BlockQueue(single)

        val primary = q.claimWork(dev.dualnet.core.network.Transport.WIFI, preferAvoid = false, nowMs = 1_000L)!!
        // Queue is empty -> cellular claims a hedge on the same block.
        val hedge = q.claimWork(
            transport = dev.dualnet.core.network.Transport.CELLULAR,
            preferAvoid = false,
            nowMs = 4_000L,
            minSplitBytes = 256L * 1024,
            maxHedgeInFlight = 2,
            hedgeMinAgeMs = 2_000L,
            hedgeMinRemainingBytes = 256L * 1024,
        )!!
        assertEquals(LeaseKind.HEDGE, hedge.kind)

        // Hedge fails; releasing with requeueIfUncovered = true must NOT interfere with primary finishing.
        q.releaseLease(hedge, requeueIfUncovered = true)

        // Another worker probing must not steal primary's already-covered frontier [0, 512 KiB).
        assertNull(q.claimWork(dev.dualnet.core.network.Transport.CELLULAR, preferAvoid = false, nowMs = 4_100L))

        assertTrue(q.finishSegment(primary, 512L * 1024))
        q.releaseLease(primary, requeueIfUncovered = false)
        assertTrue(q.markCompleted(single[0]))
    }
}

```
`app/src/test/java/dev/dualnet/engine/TorrentAddressTest.kt`:

```kt
package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.InetAddress

class TorrentAddressTest {
    @Test
    fun `prefers one ipv4 address over ipv6 and other ipv4 addresses`() {
        val addresses = listOf("2001:db8::1", "192.0.0.2", "192.0.0.3").map(InetAddress::getByName)
        assertEquals(listOf(addresses[1]), torrentRadioAddresses(addresses))
    }

    @Test
    fun `falls back to one non local ipv6 address on ipv6 only networks`() {
        val addresses = listOf("fe80::1", "fd00::1", "2001:db8::1", "2001:db8::2").map(InetAddress::getByName)
        assertEquals(listOf(addresses[2]), torrentRadioAddresses(addresses))
    }

    @Test
    fun `rejects loopback and link local addresses`() {
        val addresses = listOf("127.0.0.1", "169.254.1.1", "fe80::1", "fd00::1").map(InetAddress::getByName)
        assertEquals(emptyList<InetAddress>(), torrentRadioAddresses(addresses))
    }
}

```
`app/src/test/java/dev/dualnet/engine/TorrentMagnetTest.kt`:

```kt
package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TorrentMagnetTest {

    private val hex = "dd8255ecdc7ca55fb0bbf81323d87062db1f6d1c"

    @Test
    fun `hex info hash is extracted from a magnet`() {
        val magnet = "magnet:?xt=urn:btih:$hex&dn=Big+Buck+Bunny&tr=udp%3A%2F%2Ftracker.opentrackr.org%3A1337"
        assertEquals(hex, TorrentEngine.magnetInfoHash(magnet))
    }

    @Test
    fun `base32 info hash is converted to hex`() {
        // Same 20-byte hash as above, in the 32-character base32 magnet form.
        val magnet = "magnet:?xt=urn:btih:3WBFL3G4PSSV7MF37AJSHWDQMLNR63I4&dn=Big+Buck+Bunny"
        assertEquals(hex, TorrentEngine.magnetInfoHash(magnet))
    }

    @Test
    fun `magnet without a usable info hash yields null`() {
        assertNull(TorrentEngine.magnetInfoHash("magnet:?dn=no+hash+here"))
        assertNull(TorrentEngine.magnetInfoHash("magnet:?xt=urn:btih:notavalidhash&dn=x"))
        assertNull(TorrentEngine.magnetInfoHash("https://example.com/file.zip"))
    }

    @Test
    fun `http trackers are appended once and stay url encoded`() {
        val magnet = "magnet:?xt=urn:btih:$hex&dn=Test"
        val augmented = TorrentEngine.magnetWithHttpTrackers(magnet)

        assertTrue(augmented.contains("tr=http%3A%2F%2Ftracker.openbittorrent.com%3A80%2Fannounce"))
        // Idempotent: adding again must not duplicate trackers.
        assertEquals(augmented, TorrentEngine.magnetWithHttpTrackers(augmented))
        // The original magnet content is preserved.
        assertTrue(augmented.startsWith(magnet))
    }

    @Test
    fun `non magnet input passes through untouched`() {
        val url = "https://proof.ovh.net/files/10Mb.dat"
        assertEquals(url, TorrentEngine.magnetWithHttpTrackers(url))
    }

    @Test
    fun `torrent url detector recognizes magnet and torrent file links only`() {
        assertTrue(TorrentEngine.isTorrentUrl("magnet:?xt=urn:btih:$hex"))
        assertTrue(TorrentEngine.isTorrentUrl("https://archlinux.org/releases/archlinux.torrent?token=1"))
        assertFalse(TorrentEngine.isTorrentUrl("https://proof.ovh.net/files/100Mb.dat"))
    }

    @Test
    fun `TorrentTrackers normalizes and deduplicates tracker URLs`() {
        assertNull(TorrentTrackers.normalizeTrackerUrl("ftp://bad.example/announce"))
        assertEquals("udp://tracker.opentrackr.org:1337/announce", TorrentTrackers.normalizeTrackerUrl("  udp://tracker.opentrackr.org:1337/announce/ "))
        val merged = TorrentTrackers.mergeTrackers(
            listOf("udp://tracker.opentrackr.org:1337/announce/"),
            listOf("UDP://tracker.opentrackr.org:1337/announce", "https://tracker.tamersunion.org:443/announce"),
        )
        assertEquals(2, merged.size)
    }
}

```
`app/src/test/java/dev/dualnet/engine/TorrentPeerLimitTest.kt`:

```kt
package dev.dualnet.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TorrentPeerLimitTest {
    @Test fun `default remains 500 peers`() {
        assertEquals(500, TorrentPeerLimit.DEFAULT)
    }

    @Test fun `accepts whole numbers within the permitted range`() {
        assertEquals(2, TorrentPeerLimit.parse("2"))
        assertEquals(500, TorrentPeerLimit.parse(" 500 "))
        assertEquals(5_000, TorrentPeerLimit.parse("5000"))
    }

    @Test fun `rejects invalid and out of range input`() {
        listOf("", "1", "5001", "-10", "1.5", "peers", "999999999999").forEach {
            assertNull(TorrentPeerLimit.parse(it))
        }
    }

    @Test fun `invalid stored values fall back to the default`() {
        assertEquals(500, TorrentPeerLimit.fromStored(0))
        assertEquals(500, TorrentPeerLimit.fromStored(5_001))
        assertEquals(5_000, TorrentPeerLimit.fromStored(5_000))
    }
}

```
`app/src/test/java/dev/dualnet/ui/ThemeModeTest.kt`:

```kt
package dev.dualnet.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test fun defaultIsDark() = assertEquals(ThemeMode.DARK, ThemeMode.fromStored(null))
    @Test fun unknownFallsBackToDark() = assertEquals(ThemeMode.DARK, ThemeMode.fromStored("bogus"))
    @Test fun storedRoundTrips() = ThemeMode.entries.forEach {
        assertEquals(it, ThemeMode.fromStored(it.stored))
    }
}

```
`bugs.md`:

```md
# DualNet Bugs & Issues

Found during whole-app device check 2026-12-12 (probe + converted
downloader, POCO 25057PC09I). Status updates appended per fix.
Severity: **S1** breaks core promise · **S2** misleading/wrong
behaviour · **S3** cosmetic/UX · **V** verification gap (not proven bug).

## Open

### BUG-01 [S1] Downloads stall/stop when screen locks — no foreground service
Engine runs on an Activity-owned thread. Screen lock / HyperOS doze
can freeze it (observed: screen locked mid-test; download only
finished because it was nearly done). A real downloader must run in
a `dataSync` foreground service with notification + pause/resume.
Status: CLOSED — `DownloadService` shipped and device-verified: downloads
continue with the screen locked (2026-12-16: `mWakefulness=Asleep`, manifest
advanced 114 → 157 blocks in 35 s), notification present, service stops
cleanly on completion/pause.

### BUG-02 [S2] Segment bar shows share, looks like completion (misleading at 10%)
Evidence: running screenshot at 1.0 MB of 10.5 MB showed a FULL
amber segment bar. Segments are weighted by per-transport bytes, so
100% of *downloaded-so-far* fills the bar from the first byte.
Fix: segments scaled by downloaded/total, remainder shown as track.

### BUG-03 [S2] Per-network progress bars show share %, not progress
Same root cause as BUG-02: cellular-alone download shows 100% bar
at 1% downloaded. Fix: denominator = total file bytes (contribution
toward completion), share % remains in the meta text.

### BUG-04 [S2] Hero speed after COMPLETE is a stale ticker sample, not the average
Evidence: completion screenshot showed 4 MB/s (last 500 ms window
while workers drained). Fix: on COMPLETE display overall average
(downloaded/elapsed); engine progress gains elapsedMs.

### BUG-05 [S2] Files publish to hidden app-specific storage, not Downloads
Dest is `Android/data/dev.dualnet/files/Downloads/` — invisible/
awkward for the user to open. Fix: publish via MediaStore
(Downloads/DualNet, IS_PENDING pattern), fall back to app file;
Share button sends the content URI (FileProvider-style grant),
not just summary text.

### BUG-06 [S2] Single-stream fallback ignores the daily cellular cap — OBSOLETE/CLOSED
The daily cellular cap was removed entirely (cellular is now uncapped),
so the chunked and single-stream paths both simply stream. No code needed.

### BUG-07 [S3] Networks tab: two entries both titled "Cellular"
IMS PDN (rmnet_data3, NO INTERNET) and data PDN (rmnet_data2,
ONLINE) are indistinguishable by title. Fix: cellular + no-internet
entries titled "Cellular (no internet)".

### BUG-08 [S3] Placeholder dashes render as tiny floating lines
Stats/rows show "—" at 16-20sp which renders as a short mid-line.
Fix: use "0 MB/s" for absent/zero speeds in stats and rows.
Status: CLOSED — re-verified 2026-12-16: a remnant set of literal "—"
initial/reset placeholders (code + layout) replaced with formatted
zero speeds; idle UI dump shows "0 KB/s" with no dash placeholders.

### BUG-09 [S3] Settings rows still describe the probe, not the downloader
"TEST ENDPOINT speed.cloudflare.com/__down", "PASS RULE combined >
faster single" are probe-era facts. Fix: relabel to downloader facts
(default test URL, direct-connection rule).

### BUG-10 [V] Pause/resume device spot-check not yet cleanly observed
Pause tap at 18 s landed as the 10 MB download was finishing
(1.7 MB/s OVH route); screen locked before Resume could be tapped.
Resume logic is unit-covered + code-reviewed, but a deliberate
pause→resume→complete device run (larger file) is still owed.

Status 2026-12-15: **verified** for pause and for resume-across-death.
- Pause (100 MB file, 57%): progress froze at 59,883,394 B across three
  samples, staging + manifest kept, foreground service shut down cleanly
  and the UI offered Resume/Discard.
- Resume across `am force-stop` (10 MB file): 6,584,432 B staged with
  `completed=11110000`, files survived the kill, the resumed run matched
  the ETag, skipped the completed chunks and finished in ~8 s, publishing
  a correct 10,485,760-byte file to MediaStore.
- In-session pause → Resume on the *same* 100 MB file hit BUG-18 (fallback
  truncation) and then a dead network path; re-run on a stable network is
  still the last gap for the full pause→resume→complete cycle.
Update 2026-12-16: in-session pause was re-attempted via adb tap and the
non-exported service intent; HyperOS swallowed the tap and the service
correctly refuses external intents, so the tap observation remains
environment-limited. The underlying paths are device-verified: pause froze
progress in Dec-15 session (UI tap landed then), resume across process
death verified repeatedly (incl. torrent re-check resume same day). A user
tap on the physical phone closes this trivially.

### BUG-11 [V] Connected instrumented tests blocked by HyperOS install restriction
0 tests executed even unlocked + stay-awake.
Root causes established 2026-12-15 (two, independent):
1. FIXED: debug/test APKs were signed with the debug key while the device
   held the release build, so `adb install` refused the update
   (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). `app/build.gradle.kts` now signs
   the debug build (and therefore the androidTest APK) with the release key
   whenever the release keystore is available — no uninstall/data loss.
2. BLOCKED (environment) -> RESOLVED 2026-12-16: with **Install via USB**
   enabled (user toggle) the test APK installs via the pm bypass and the
   suite runs green over USB: `OK (7 tests)` (NetworkRegistryTest +
   PerNetworkClientFactoryTest), via
   `am instrument -w -r dev.dualnet.test/androidx.test.runner.AndroidJUnitRunner`.
   Status: CLOSED.
   Note: `connectedDebugAndroidTest` uninstalls the app after the run, so a
   blocked test run leaves the device without DualNet installed.

### BUG-12 [V] Formal SC-001 measurement — criterion NOT met under today's conditions
Measured 2026-12-16 on Dragon Wi-Fi + cellular (Arch ISO, manifest
block-completion rates): Wi-Fi alone ≈1.43 MB/s, cellular alone
≈11.9 MB/s, combined (cooled) ≈9.5 MB/s (2.96 MB/s in a hot
post-torrent window). Combined did **not** exceed the faster single
path in these runs — thermal throttling after ~1 h of benchmarking,
Wi-Fi/cellular coexistence, and AP/carrier variance dominate. Both
paths demonstrably carry simultaneously when bonded (governor
per-transport windows; torrent splitWifi/splitCell near-equal), so
bonding's value here is resilience + headroom, not a guaranteed sum.
Recorded as measured; re-running on a cool device/radios may differ.

### BUG-13 [S1] DNS-dead Wi-Fi path poisoned single-stream fallback
Evidence 2026-12-12: download FAILED "Unable to resolve host
proof.ovh.net" at 0 bytes. Both range checks failed (wlan2 hotspot
path has no DNS servers; transient cellular DNS), then fallback chose
Wi-Fi first by preference and died on the same DNS error instead of
using cellular. Fix: range checks retry once on I/O failure; fallback
prefers a network whose check actually received an HTTP response
(`responded=true`); terminal FAILED/PAUSED states also update the
status pill (was stuck on PROBING).

### BUG-14 [S2] Speed readings swing wildly (meter noise on top of real radio variance)
Evidence: same cellular path read 167 MB/s (Cloudflare), 127 MB/s,
1.7 MB/s (OVH route), 4 MB/s at completion across runs; within a run
the 500 ms-delta sampler spikes/dips with chunk bursts and radio rate
adaptation. Fix: EMA smoothing (alpha 0.35) in the engine sampler for
all displayed speeds, plus a session-average readout in the download
subline. Note the underlying variance across endpoints/radios is real
(cellular signal + server routing) and cannot be smoothed away.

### BUG-15 [S2] Completion average speed inflated after resume (777.8 MB/s phantom)
Evidence: 2.8 GB movie completed over ~1 h at 842 KB/s, hero showed
777.8 MB/s. Cause: COMPLETE average divided *total* downloaded bytes
(including bytes resumed from earlier sessions) by *this session's*
transfer elapsed. Fix: session-bytes/session-transfer-time average
(`DownloadProgress.sessionBytes`); engine now also logs per-network
range-check outcomes (`DualNetEngine` tag) so cellular admission
failures are diagnosable from logcat.

### BUG-16 [S1] HTTP (cleartext) download links fail outright
Evidence: range check error "CLEARTEXT communication to proof.ovh.net
not permitted by network security policy" — Android blocks cleartext
by default at targetSdk 36, but many real file hosts are HTTP-only or
redirect from HTTP. Fix: `network_security_config.xml` permits
cleartext for user-entered URLs (the user explicitly pastes the link;
HTTPS still preferred when the server offers it).

### BUG-17 [S1] Cellular never joins while Wi-Fi is on (VALIDATED gate)
Evidence: with Wi-Fi connected+validated, engine logs showed range
checks for WIFI only and `admitted=[WIFI]` — cellular acquisition
timed out because Android does not validate the secondary cellular
network while Wi-Fi is default, and acquisition required VALIDATED.
Fix: engine acquires via new `NetworkRegistry.awaitConnected`
(INTERNET-capable, validated preferred; cellular timeout 30 s) and
lets the per-network HTTP range check be the reachability proof;
acquire outcomes logged (`DualNetEngine`).

## By design (not bugs)

- Cellular switch defaults ON (per-start consent via the switch itself).
- `isVpn` flags in Networks/rows: detection of other apps' VPN
  tunnels so they are never bonded paths — DualNet has no VPN feature.
- No daily cellular cap (removed entirely); all cellular bytes just stream.
- Debug vs release signatures differ; reinstalls need uninstall first.

## Fixed in this pass

- **BUG-02** segment bar now scaled to downloaded/total with grey remainder.
- **BUG-03** row progress denominator = total file bytes (share % kept in meta text).
- **BUG-04** COMPLETE hero/stat displays overall average (downloaded/elapsed);
  `DownloadProgress.elapsedMs` added by engine sampler.
- **BUG-05** publish via MediaStore to `Downloads/DualNet` (IS_PENDING pattern,
  app-private rename fallback); Share sends the content URI with grant,
  falling back to summary text.
- **BUG-06** obsolete: the daily cellular cap was removed, so neither path stops.
- **BUG-07** no-internet cellular entries titled "Cellular (no internet)".
- **BUG-08** absent/zero speeds render "0 MB/s" (stats + rows + initial layout).
- **BUG-09** Settings rows relabelled to downloader facts.
- **BUG-01** implemented host-side: `DownloadService` (dataSync foreground
  service, notification with Pause action, companion progress listener);
  Activity start/pause/discard route through it. Build + unit tests + lint
  pass. **Device verification pending reconnect** (service start, screen-off
  continuation, notification actions).

All fixed builds: `:app:testDebugUnitTest` (32 pass), `:app:lintDebug`,
`:app:assembleDebug`, signed `:app:assembleRelease` verified with apksigner.
**Not yet device-verified after fixes** (phone disconnected during pass):
BUG-01 service behaviour, BUG-02/03/04 rendering, BUG-05 MediaStore file
visibility + share intent, pause→resume full cycle (BUG-10).

## Still open

- BUG-10 [V] in-session tap-pause observation (HyperOS swallows adb taps;
  pause + resume-across-death device-verified, see entry).
- BUG-11 [V] connected instrumented tests — CLOSED 2026-12-16 (suite green).

## Device session 2026-12-15 (POCO 25057PC09I, wireless adb, R8 release build)

Environment: Wi-Fi hotspot 10.42.0.x behind a TLS-inspecting proxy that
403-blocks tracker hosts; mobile data OFF (`mobile_data=0`, only the IMS
PDN exists), so cellular bonding was not testable in this session.

### BUG-18 [S1] Single-stream fallback truncated resumable staging data
Evidence: a 100 MB download paused at 59,883,394 B; the next attempt hit
a transient connect timeout (proof.ovh.net:443, 10 s), no network was
range-capable, and `singleStreamFallback` called `raf.setLength(0)`,
destroying all 59.9 MB. The manifest still claimed 4 completed blocks, so
a later resume would have skipped them and published a corrupt, hole-filled
file that passes the size check.
Fix: (a) the fallback now refuses to touch a staging file that has a
manifest, failing resumably instead ("kept N B of partial data — retry to
resume"); (b) `loadResumeManifest` requires the staged file to cover
`DownloadManifest.claimedEndOffset()` (highest claimed block edge), so a
truncated/short staging file is discarded instead of resumed. Unit-tested
(`claimedEndOffset`, 5 cases).

### BUG-19 [S2] Download notification re-alerted every 500 ms
Evidence: MIUI logged `AlertCoordinator ... buzzBeep` for notification id
41 about twice a second for the whole download; the shade also never
reached an idle state (uiautomator could not dump the hierarchy during a
download).
Fix: `setOnlyAlertOnce(true)` + `setDefaults(0)`, and `updateNotification`
now only posts when the visible text actually changes.

### BUG-20 [S1] BitTorrent magnets never leave DOWNLOADING_METADATA
Evidence: `state=DOWNLOADING_METADATA metadata=false peers=0 dht=0`,
`isDhtRunning()=false` after `start()`; libtorrent's DHT/LSD are opt-in
settings, and magnets commonly ship only udp:// trackers.
Fix: enable `enable_dht`/`enable_lsd`/`enable_upnp` in `SettingsPack`,
call `startDht()`, set `listenInterfaces("0.0.0.0:6881,[::]:6881")`, and
append two well-known HTTP trackers for peer discovery on UDP-blocked
networks. **Not device-verifiable here** (see below): this network blocks
tracker hosts (HTTP 403 block page) and filters UDP, so peer discovery
cannot succeed regardless of app behaviour.

Verified working on device this session: HTTPS chunked download to
completion with MediaStore publish (`Downloads/DualNet/10Mb.dat`,
10,485,760 B, `relative_path=Download/DualNet/`); live per-network UI from
the service; resume across `am force-stop` (6,584,432 B staged +
`completed=11110000` preserved, ETag re-matched, finished ~8 s later);
pause freezing progress at 59,883,394 B with clean service shutdown; 4
adaptive worker threads + 1 shared ticker + 1 service thread; share-link
(`ACTION_SEND`) intake. Not verified: cellular bonding (mobile data off),
torrent data transfer (trackers/UDP blocked), release-APK pause→resume via
the notification action (shade never idles on MIUI).

### BUG-21 [S2] Discard could be undone by the download thread itself
Evidence: `ACTION_DISCARD` deleted the staging files immediately after
`engine.cancel()`. A worker blocked in a `FileChannel.write` could recreate
the `.download` file after the delete, leaving orphan staging + a stale
manifest behind a "Discarded" verdict.
Fix: discard is deferred while a download is running — the service sets
`discardRequested`, the download thread performs the deletion in its
`finally` once it has stopped writing. Discarding with no active engine
(already paused/finished) still deletes immediately.

### BUG-22 [S2] Magnet that never reaches the session stayed on PROBING forever
Evidence: `pollSwarm` waits for `session.find(hash)`; if libtorrent never
surfaces the torrent (blocked trackers + no DHT), nothing breaks the loop and
the UI sits on PROBING with no error, indefinitely.
Fix: after 60 s without a handle the download fails with
"torrent never appeared in the session — trackers and DHT unreachable".

### BUG-11 update: the install restriction has a working bypass
`adb install` (what Gradle uses) is rejected by MIUI for packages that are
not already installed, but pushing the APK and running
`pm install -t -i com.android.vending /data/local/tmp/<apk>` succeeds. This
also installs the androidTest APK (its signature now matches the release
build). **Caveat**: the first attempt left the device's adb shell hung —
almost certainly a MIUI install-confirmation dialog waiting on the locked
screen — and the device then dropped off the network. Retry with the phone
unlocked and the dialog accepted.

Status of the remaining verification (device dropped off Wi-Fi mid-run):
- Direct downloads on device: PASS (10 MB and 100 MB, both published to
  `Downloads/DualNet` with correct MediaStore rows; the interrupted second
  100 MB run was mid-transfer, not a failure).
- Magnet on device: accepted, session reaches DOWNLOADING_METADATA;
  transfer still blocked by the network (trackers 403, UDP filtered).
- Pause/Resume via the UI: blocked — the phone locked mid-test and a secure
  unlock is needed for taps; the download continued in the foreground
  service exactly as designed.

### BUG-23 [S2] Re-downloading a file left "name (1).ext" duplicates
Evidence: after BUG-10's pause→resume run finished, `Downloads/DualNet`
held `10Mb.dat` **and** `10Mb (1).dat` (plus a `100Mb (1).dat` from the
earlier resume), each a full 10/100 MB copy. MediaProvider creates a new
row when a second item is inserted for the same DISPLAY_NAME +
RELATIVE_PATH.
Fix: `publishToDownloads` looks up an existing row for that name + folder
and updates it (IS_PENDING pattern) instead of inserting a duplicate.
Verified on device: re-downloading `10Mb.dat` after the fix updated the
existing row in place (file mtime moved to the new run, row count
unchanged, no `(1)` appeared).

### BUG-24 [S3] "refresh stalled path" re-fired every governor tick
Evidence: logcat from the capped-cellular Arch ISO run repeated
`refresh stalled path CELLULAR after 6 quiet windows` each tick while the
capped path sat idle, though the calls had already been cancelled once.
Error: `StreamGovernor.quietWindows()` only resets when bytes move, so the
counter stayed at/over `STALL_WINDOWS` and `cancelTransport` ran (and logged)
on every tick until a refresh happened to move bytes again.
Fix: `StreamGovernor.onRefreshed()` resets the quiet count after the caller
refreshes that path; `adaptStreams` calls it right after `cancelTransport`.
Covered by the JVM test `quiet windows accumulate until the path is refreshed`.

### BUG-25 [S2] Stream governor oscillated one stream above the real ceiling
Evidence: `streams WIFI 2 -> 3` … `streams WIFI 3 -> 2` repeating in logcat
across both the 5G and the Wi-Fi path, and `streams CELLULAR` doing the same.
Error: after backing out an extra stream (`saturated = true`, 3 -> 2), the very
next healthy window took the `efficiency >= 0.95` branch, which cleared
`saturated` and grew back to 3 — but the `grew` flag is per-window, so the drop
that proved 3 saturated could never fire again. The path re-entered a known-bad
level every ~2 s window forever, paying the stall-out on each try.
Fix: `StreamGovernor` keeps a `ceiling` = highest level not yet proved
saturated. A revert lowers it; healthy windows stop growing there. After
`REPROBE_WINDOWS` (10 healthy windows, ~20 s) exactly one level is re-probed in
case the drop was radio noise, and a failure drops the ceiling straight back.
Covered by `settles at the ceiling instead of re-growing into a saturated level`
and the corrected `does not grow while saturated` (the old test asserted the
re-grow immediately after a revert, i.e. it encoded the bug).

### BUG-26 [S2] Hero flashed a phantom combined speed on the first sample of a resumed run
Evidence: BUG-15 tried to fix the completion average (777.8 MB/s after a resume)
by switching to session bytes, but the `snapshot()` combined speed has the same
flaw on every poll, not just at completion.
Error: `ProgressSampler.lastTotal` started at 0 while `seedResumed(bytes)` put the
resumed byte count into `resumedBase`. The first `snapshot()` therefore computed
`totalNow - lastTotal` = every resumed byte, divided by one ~500 ms window, and
fed that into the EMA. A run resuming 100 MB showed ~200 MB/s for the first
samples of the run. Per-transport speeds were already immune because
`lastByTransport` defaults to the live per-transport value (`?: value` gives a
zero delta); only the combined figure lacked that baseline.
Fix: `seedResumed()` also sets `lastTotal = bytes`, so the combined delta starts
at zero like every per-transport delta. Applied in
`DownloadEngine.ProgressSampler`.
Follow-up: the speed math moved out of the Android-bound inner class into
`engine/SpeedSampler.kt` (pure, caller supplies the clock) precisely so this is
provable without a phone. Writing the tests exposed a second asymmetry: the
combined EMA was damped to alpha on its first real window while the per-radio
EMAs were primed to their instant value, so `combined != sum(radios)` on that
sample — the figure the whole feature exists to show. Both now prime on the
first real window. Covered by `SpeedSamplerTest`: resumed baseline reads
4 MiB/s instead of 200, radios sum to combined, a counter reset never goes
negative, and a steady 2 MB/s converges to 2000000.

### BUG-28 [S3, environment] A run can silently start Wi-Fi-only when the OS is mid-handover
Evidence (POCO 154e234e, 2026-12-16 13:28): the FIRST attempt after install logged
`acquired WIFI iface=wlan0` then, 7 ms later, `cellularSpecifier defaultDataSubId=1`,
and 30.0 s later `acquire CELLULAR returned null (timeout/unavailable)` ->
`admitted=[WIFI]`. `dumpsys connectivity` at that moment already listed
`network{151} ni{MOBILE[LTE] CONNECTED extra: jionet}` with
`INTERNET&NOT_RESTRICTED&TRUSTED&NOT_VPN&NOT_VCN_MANAGED&NOT_BANDWIDTH_CONSTRAINED`
and `firstValidated 34208986`, and the device telephony dump showed
`mIsIwlanPreferred=true` with PS registration on `IWLAN`. The connectivity event
log confirms both attempts were real: `REGISTER ... callbackRequest: 6699`
(specifier subId=1) `RELEASE` 15.00 s later, then the plain request 6701, also
released after 15.00 s, with `grep -c "SatisfiedRequest.*id=6699\|id=6701"` = 0.
A retry 3.5 minutes later, same APK, same URL: `acquired WIFI` and
`acquired CELLULAR iface=rmnet_data3` within 5 ms, `admitted=[WIFI, CELLULAR]`,
both range checks `capable=true`, and `streams CELLULAR 2 -> 3` immediately after.
Error: not an app defect. While the carrier PS registration moves between LTE and
IWLAN the cellular network is momentarily not offered to a `requestNetwork`, so
both the `allNetworks` probe and the two 15 s requests miss and the engine waits
its full `CELLULAR_ACQUIRE_TIMEOUT_MS = 30_000` before falling back. The fallback
itself is correct — the run proceeds on Wi-Fi and no data is lost — but the user
sees a 30 s `PROBING` pause and then a single-radio download with no way to add
the second wire without restarting.
Status: CLOSED — late-attach implemented. The initial cellular wait drops
to 8 s when Wi-Fi is already held, and `chunkedDownload` keeps trying in a
background thread: a transport that appears mid-run is range-checked,
admitted on agreement, and given its own workers/governor. Device-verified
2026-12-16: started Wi-Fi-only (cellular data off), enabled data mid-run →
`late-attached CELLULAR while download running` 4 s later, streams growing
immediately. No timeout-only gamble: losing the up-front race no longer
loses the wire.

### BUG-27 [S2] SAF folder publish left a half-copied torrent folder behind on failure
Evidence: code review of `DownloadFolder.publishTree`. Its own comment states
"every failure below must remove what this attempt created, so a retry never
inherits a half-folder whose stale children get merged back in", and it funnels
failures through `rollback()` for exactly that reason.
Error: two branches bypassed it with a bare `return Outcome.Failed(...)` — the
missing-parent entry (`couldn't rebuild the folder layout`) and the
name-collision case (`a folder named X is already in that folder`). Both can fire
*after* the payload folder and several children were created, and both returned
without deleting them. A user retrying then found a partial folder already on
disk, and the next attempt merged into it instead of starting clean. The
collision branch is reachable from any torrent whose payload contains both a file
and a directory that sanitise to the same name.
Fix: both now call `rollback(...)`, matching every other failure path. The
`Nothing` return type unwinds through the existing handler, so no control flow
changed — only the cleanup that the invariant already promised.

### BUG-29 [S2] A stalled path never recovers: workers park in uninterruptible DNS lookups
Evidence (POCO 154e234e, 2026-12-16): on the bonded Arch ISO run Wi-Fi sat at
0 KB/s from 13:35:10 while cellular carried the download, and
`refresh stalled path WIFI after 4 quiet windows` fired every 8.00 s for over
two minutes (run2.log). A resumed run reproduced it symmetrically (cellular
stalled, then Wi-Fi, then both). `/proc/<pid>/task` sampling during and after
a failed run showed two threads named after the host (`irror.init7.net`,
tids 7031/7085, state S) still blocked ≥60 s **after the download had ended**
and the workers had exited — lookups leaked past the run.
Error: `PerNetworkDns` called `Network.getAllByName` synchronously on the
worker thread, per connection (a cancelled call's connection is discarded, so
every block retry re-resolved). When a bound network's DNS servers become
unreachable (Wi-Fi L2 stall/roam), the lookup blocks in netd for over a
minute, and OkHttp's `Call.cancel()` does not interrupt that wait — so the
stall-refresh cancel did nothing to the parked worker: zero bytes, refresh
every 8 s, forever. Link-side checks in the same window were clean (no
interface-down events, curl 206, ping 0% loss), which is why it looked like a
queue/governor bug; the queue and governor were innocent.
Fix: `PerNetworkDns` now resolves on a daemon executor with a 10 s timeout,
single-flight per host, and caches successes for the client's lifetime (one
lookup per host per run in the healthy case; a wedged lookup bounds the
worker to 10 s and leaks at most one executor thread per host). 4 JVM tests
(cache-once, timeout-not-park, concurrent single-flight, empty-not-cached).
Device (2026-12-16 14:18 resumed run): both paths admitted, streams grow
together (WIFI 559 KiB + CELLULAR 432 KiB per 2 s window at peak). Cellular
then stalled at 14:19:29 (carrier path dead — independent bound-cellular
curls time out in the same window): refresh cycles every 8 s while Wi-Fi
carries the download alone (manifest 53 → 73 blocks during the cellular
outage), with no parked workers and the DNS executor thread reaped when
idle. Recovery on path return is bounded by construction (10 s lookup /
10 s connect / cancellable reads) and covered by the JVM tests above.

### BUG-30 [S1, environment + platform] Torrent discovery cannot complete on this network
Evidence (POCO 154e234e, 2026-12-16, magnet
`183b68f9...` Arch Linux 2026.12.01): `bonding held=2 outgoingIps=2`, per-IP
TCP/uTP listens succeed on both radios, settings read-back correct
(listen/outgoing/bootstrap/enable_dht), DHT running — yet `dht=0` nodes,
`peers=0`, metadata never arrives (now fails resumably at 180 s instead of
hanging forever). libtorrent alerts show every discovery path dead:
HTTP trackers via Wi-Fi egress → `403 Forbidden` (the hotspot's TLS proxy
blocks tracker hosts, same as BUG-20's session); HTTP trackers via cellular
egress → timeout; UDP trackers and DHT bootstrap → no replies on either
radio (UDP beyond DNS is filtered on the hotspot).
(Correction, later same day: the cellular-bound failures above were a dead
carrier path during that window, not an OS egress limit. Once cellular
recovered, bound-cellular TCP/UDP answered instantly and the full torrent
path worked over cellular — DHT bootstrapped to 250+ nodes, metadata
arrived, 90 peers, pieces completing. Source-bound egress via a network
*with* a default route works; a Wi-Fi network without one (no default
route / no INTERNET capability, seen on wlan2) is correctly not acquired.)
Fix (app side, shipped): per-IP `listen_interfaces` in the settings pack
(the pre-start `listenInterfaces()` call alone was clobbered by the pack's
factory wildcard), explicit `dht_bootstrap_nodes` applied **before**
`startDht()` (frostwire's `toggleDht` applies a fresh factory pack — with an
empty bootstrap in libtorrent 2.0 the DHT otherwise starts with no nodes to
query and never re-triggers), re-apply after `startDht()`, two UDP trackers
added alongside the HTTP ones, filtered alert logging (DHT bootstrap/packet/
error, tracker errors, listen results), and a 180 s metadata timeout.
Tracker-by-IP bypasses were also probed on-device: plain HTTP to the tracker
IPs returns the proxy's HTML block page, and HTTPS by IP returns 403 — the
proxy filters by destination, not just hostname.
Status: CLOSED on device 2026-12-16 (dual-radio verified, see below). Transfer verified over cellular once the carrier
path recovered (DHT 250+ nodes, metadata, 90 peers, pieces completing).
Dual-radio proof completed same day on Dragon Wi-Fi + cellular:
held=2, splitWifi/splitCell both growing in parallel at equal priority,
finished 1333084160/1333084160 in ~90 s. Torrent acquire timeouts
raised to match the HTTP engine (15 s Wi-Fi / 30 s cellular).
Magnet acceptance MET.

## Verification status after the 2026-12-15 second device pass

Closed on device:
- **BUG-10** pause → resume → complete in one session: paused at
  4,718,592 B ("PAUSED", Discard/Resume, "3.5 MB of 10.5 MB"), staging froze
  across samples, Resume continued from the same bytes and finished
  (10,485,760 B published, ETag re-matched).
- **Resume from a deep partial**: 100,663,296 B staged → resumed → completed
  and published 104,857,600 B.
- **BUG-23** overwrite-in-place verified (above).
- Direct downloads, MediaStore publish, live UI, adaptive threads, magnet
  intake: all re-confirmed.

Nothing blocked. BUG-11 closed 2026-12-16 (instrumented suite green after
the Install-via-USB toggle); BUG-12 measured (see entry); BUG-20/30 torrent
transfer verified end-to-end incl. dual-radio.

```
`build.gradle.kts`:

```kts
plugins {
    alias(libs.plugins.android.application) apply false
}

```
`chat.md`:

```md
# DualNet session log — 2026-12-15 → 2026-12-16

## Part 1 — UI-driven Start download test (ADB, no manual UI use)

**Setup:** device POCO 25057PC09I (Android 16, Wi-Fi hotspot `linux`), app driven with
`adb shell input tap/text`, `uiautomator dump` for coordinates.

### Verified working

| Check | Evidence |
|---|---|
| Start button starts a real download | Engine log: `rangeCheck WIFI ... capable=true total=6250332160`, `admitted=[WIFI, CELLULAR]` |
| Simultaneous Wi-Fi + cellular bonding | Both radios range-checked the same 6.25 GB file with the **same ETag**, admitted together; `wlan1` + `rmnet_data3` |
| Traffic actually split | Cellular daily counter rose **33.6 MB** of ~59.5 MB total → cellular carried ~56% |
| Throughput | ~3.4 MB/s early, degraded to ~0.04 MB/s (proxy/mirror throttling, not the app) |
| Notification behaviour | `flags=ONGOING_EVENT\|ONLY_ALERT_ONCE\|NO_CLEAR\|FOREGROUND_SERVICE` — no re-alerting (BUG-19 fix holds) |
| Pause/resume state safety | Staging **181,503,085 B** + manifest intact after force-stop; relaunching the same URL was accepted (ETag matched) instead of restarting from 0 |

### Link notes
- `proof.ovh.net` — worked at first (3.4 MB/s), then the proxy **blocked it** mid-run
- `download.thinkbroadband.com` — TCP open but **HTTP 403** from the proxy
- **`mirror.init7.net`** — reliable, supports Range (Ubuntu ISOs) — used for the successful bonding run

### Caveats found
1. `uiautomator` cannot dump the app while a download runs (UI repaints 2×/s, window never idles) → button
   coordinates must be guessed from the last idle dump; a Pause tap missed once because the view was scrolled.
2. The 6.25 GB Ubuntu ISO partial (181 MB) was left staging; it auto-resumes on every app launch.

---

## Part 2 — Implementing the "lightning speed" parts

Planned-but-unbuilt pieces implemented: **adaptive per-network stream counts, stall refresh,
gated tail duplication (hedging)**.

### New pure components (unit-tested)
- `app/src/main/java/dev/dualnet/engine/StreamGovernor.kt` — grows a network's stream count while
  per-stream throughput holds; reverts and marks the path **saturated** when one more stream costs
  more than it gains (efficiency < 0.85 after growth); shrinks on stalls; clears saturation when the
  path recovers (efficiency ≥ 0.95).
- `app/src/main/java/dev/dualnet/engine/BlockQueue.kt` — shared work queue replacing the index
  counter: requeue a failed block for *another* network, per-block attempt accounting across all
  paths, idempotent completion (a hedge winner doesn't rewrite the manifest), gated tail hedging
  (duplicate only when the queue is drained and ≤ 2 blocks remain in flight; one duplicate per block
  max, via a `hedged` set).

### Engine rewiring (`DownloadEngine.kt`)
- Workers gate on a per-network stream **limit** (`AtomicInteger` CAS `tryEnter`) adjusted by the
  governor every 2 s (`GOVERNOR_INTERVAL_MS`) on the shared ticker executor; extra threads park.
- **Stall refresh:** per-path call registry (`callsByTransport`); a path quiet ≥ 8 s
  (`STALL_WINDOWS = 4` × 2 s) while another path moves gets its in-flight calls cancelled and its
  blocks requeued. Cancellations are classified as `StallRefreshException` so they do **not** burn
  retry attempts (a fatal-loop risk caught in review).
- **Global no-progress fatal** after ~40 s (`GLOBAL_QUIET_WINDOWS = 20`) of zero movement anywhere
  while work remains — prevents infinite requeue loops.
- Double-checked idle test (`allWorkDone`) closes the poll→claim race that could let a worker exit
  while a block was momentarily unclaimed.
- Observability logs: `streams WIFI 2 -> 3 (…KiB in …ms)`, `hedge block N onto PATH`,
  `refresh stalled path …`.
- `ProgressSampler.bytesSnapshot()` added for per-path window deltas.

### Tests
- 13 new tests (5 governor + 8 queue) in `app/src/test/java/dev/dualnet/engine/StreamGovernorTest.kt`
  → **38/38 pass**; lint clean; debug + release build OK.

### Device validation (16.5 MB `ls-lR.gz` from mirror.init7.net, driven via UI taps)
- governor: `2 → 3 → 4` (fluttering 3↔4 near saturation — works; hysteresis could smooth it later)
- hedge fired on blocks 4 and 7 at the tail
- completed, published to `Downloads/DualNet`, **MD5 identical to host copy**
  (`37ff7e59bd3080d42555be87915b067e`) — byte-perfect through requeues and hedge duplication
- cleaned up the old 181 MB ISO partial + manifest (was auto-resuming on every launch)

### Known tradeoff
Tail hedging cost 4.1 MB extra on the 16.5 MB file (~25%) — negligible on multi-GB downloads;
a small-file size gate could be added later.

### Next step (as of 2026-12-15)
Re-run the **bonded** (Wi-Fi + cellular) test to watch the governor balance stream counts across
two paths — the case the adaptive scheduler was built for.

---

## Part 3 — 2026-12-16: the bonded run, torrent bonding, folder picker, cap removal

### Bonded HTTP run (the Part 2 next step)
- Arch ISO from `mirror.init7.net`, 1,333,084,160 B: completed, **sha256
  `f8afaefe7db7f33017f6b510526f565867b4482977c68e8b2d3b6471f274f468` matched upstream**,
  published to `/storage/emulated/0/Download/DualNet/`.
- Hero during the run: **Wi-Fi 1.9 + Cellular 14.9 = 16.9 MB/s, 2 NETWORKS LIVE**.
- A second run re-proved the acquire path after the first attempt fell back to Wi-Fi only (BUG-28):
  `acquired WIFI iface=wlan0` and `acquired CELLULAR iface=rmnet_data3` 5 ms apart, both
  `rangeCheck ... total=1333084160 etag="6b0ef1f0-4f754000"`, `admitted=[WIFI, CELLULAR]`,
  then `streams CELLULAR 2 -> 3` — cellular carried chunks the whole run.
- Caveat: no alone-baselines were taken, so this is bonding evidence, not a measured speedup —
  **BUG-12 stays open**.

### Torrent bonding
- libtorrent gets the held networks' IPv4 literals in `settings_pack.outgoing_interfaces`
  (`NetworkRegistry.awaitConnected`, Wi-Fi plus cellular when allowed).
- Each peer is attributed to the wire it arrived on (`peer_info.local_endpoint()` +
  `total_download`/`payload_down_speed`) in the pure `PeerAttribution`, so the two radio rows sum
  to the combined speed instead of the combined speed being the only number.
- Device proof: `bonding held=2 outgoingIps=2 allowCellular=true`,
  `WIFI ... wlan0 ips=[10.221.126.49]`, `CELLULAR ... rmnet_data2 ips=[192.0.0.2]`,
  `splitWifi`/`splitCell` both growing, `peersIps=2`.
- Actual torrent transfer still unverified on this network — trackers return HTTP 403, UDP is
  filtered (**BUG-20**).

### Shipped while proving it

| Change | Note |
|---|---|
| Download folder picker (Settings → SAF tree) | copy on publish then delete staging; falls back to `Download/DualNet/` when the folder is revoked or deleted |
| Theme: Dark/Light dropdown, AMOLED toggle under Dark only | `dn_*` attrs, three styles; stored values migrated |
| "Allow cellular" defaults ON | |
| Speeds in KB/s → MB/s → GB/s | no B/s tier |
| Adaptive launcher icon; "Your file" card above the hero | |
| Daily cellular cap removed | whole `cellular-usage.properties` bookkeeping deleted, not raised; it never applied to Wi-Fi either |

### Bugs fixed
- **BUG-24** — stall refresh re-fired every governor tick; `onRefreshed` now runs at `cancelTransport`.
- **BUG-25** — governor grew one stream past the real ceiling; it settles at a per-path ceiling and
  re-probes one step after 10 healthy windows.
- **BUG-26** — resumed run flashed a phantom combined speed; sampling extracted to pure
  `SpeedSampler` (4 JVM tests), both EMAs prime on the first real window.
- **BUG-27** — SAF publish left a half-copied torrent tree on failure; every failure branch rolls back.
- **BUG-28** — documented, **not a defect**: a cellular `requestNetwork` can go unanswered ~30 s
  during a carrier LTE↔IWLAN handover. The fix is scheduling (start on the first held network,
  attach the second when it arrives), not a timeout.

### Test state
67 JVM tests / 0 failures, lint clean, `:app:assembleRelease` OK. All commits are local; nothing
has been pushed.

### Open — Wi-Fi does not recover after a stall refresh
On the second Arch ISO run Wi-Fi sat at 0 KB/s while cellular carried 188.9 KB/s, and
`refresh stalled path WIFI after 4 quiet windows` fired every 8.00 s from 13:35:10 to 13:37:27
without Wi-Fi ever coming back. The cadence is not log spam: `cancelTransport` cancels the path's
calls, `onRefreshed` resets the quiet count, and the path genuinely re-stalls.

Not the link: `interfaceLinkStateChanged ... up` repeats every 15–20 s but `grep -c down` over the
whole capture is **0**; origin reachable (curl 206, ping 0% loss); the Wi-Fi `Network` handle
(net 150) and `wlan0` address are fine.

Suspect: what `executeBlock` does with a call whose transport is in `stalledTransports` — the
requeued blocks may then be served only by cellular, or the Wi-Fi sockets block instead of failing
fast. That run is **paused at 252.1 MB of 1333.1 MB (27/159 chunks)** by a stray tap.

## Next step
1. Resume the run via intent/`am start`, not adb taps (HyperOS swallows them).
2. Read `executeBlock`'s requeue path for a cancelled transport, fix the root cause, add a JVM test
   if it is queue/governor logic.
3. Rebuild, reinstall, re-run the Arch ISO end-to-end: past the 1 GB mark with no cap pause, no
   repeating `refresh stalled path`, matching sha256.
4. Then close BUG-12 with measured alone vs combined throughput.

### Follow-up session (2026-12-16 afternoon): BUG-29 fixed, BUG-30 torrent discovery blocked

- **BUG-29 root cause found** (the "Wi-Fi does not recover after a stall
  refresh" item above): workers parked in synchronous `getAllByName` on the
  bound network; on a dead network netd blocks >1 min and OkHttp cancel
  cannot interrupt it. Proof: two host-named lookup threads still blocked
  ≥60 s after the download ended (tids 7031/7085). Fix: `PerNetworkDns`
  single-flight + cached + 10 s-bounded on a daemon executor
  (`PerNetworkClientFactory.kt`), 4 new JVM tests (71 total, green).
- Device: resumed Arch ISO bonded OK (both paths admitted, streams grow
  together); cellular then died carrier-side at 14:19:29 and Wi-Fi carried
  alone (53 → 73 blocks) with refresh cycling normally — no wedged workers.
  The ISO run was left downloading.
- **Magnet check (user-requested first)**: bonding holds both networks,
  per-IP listen sockets succeed, settings read-back correct, DHT running —
  but discovery is dead on every path on this network: HTTP trackers 403 via
  the Wi-Fi TLS proxy, UDP trackers/DHT unanswered on both radios, and
  native cellular egress impossible (bind()-only sockets follow the default
  fwmark route; no per-source policy rules; libtorrent cannot SO_MARK).
  Shipped: per-IP `listen_interfaces` in-pack, explicit bootstrap applied
  before `startDht()` + re-apply, UDP trackers added, alert logging,
  180 s metadata timeout (verified firing). See BUG-30. Retest on an
  unfiltered network to verify torrent transfer.
- Builds: 71 JVM tests / 0 failures, lint clean, debug + release OK.
  Installed debug (release-signed) over the release build on device.
  Nothing committed/pushed.
- HTTP completion verified: resumed run finished 159/159, published to
  `Download/DualNet/archlinux-x86_64.iso` at 14:26, sha256
  `f8afaefe7db7f33017f6b510526f565867b4482977c68e8b2d3b6471f274f468` matches
  upstream. Cellular died carrier-side mid-run (14:19:29); Wi-Fi carried the
  rest (tail hedge block 102) — graceful degradation, no wedged workers.
- Magnet acceptance remains blocked on this network (BUG-30): needs a
  retest on an unfiltered network to prove torrent transfer.
- Torrent transfer VERIFIED (2026-12-16 15:38): Arch magnet completed
  1333084160/1333084160 over cellular after carrier recovery (DHT 269
  nodes, ~198 peers, ~9 MB/s peak). Earlier cellular-bound failures were a
  dead carrier path, not an OS egress limit (BUG-30 corrected in bugs.md).
  Dual-radio split proof still pending a Wi-Fi with INTERNET + default
  route alongside live cellular.
- Dual-radio torrent VERIFIED (2026-12-16 16:06): fresh Arch magnet run
  with Wi-Fi (Dragon, 10.184.230.83) + cellular held=2 downloaded in
  parallel at equal priority — finished 1333084160/1333084160 with
  splitWifi=567 MB / splitCell=441 MB both growing throughout (~24 MB/s
  combined peaks, 163 peers, DHT 544 nodes). Magnet acceptance MET.

```
`docs/superpowers/plans/2026-12-15-theme-picker.md`:

```md
# Theme Picker Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a Settings theme picker with Dark (default, unchanged), AMOLED Dark, and Light for the whole app.

**Architecture:** Three styles map new `dn_*` colour attributes to token sets — Dark reuses today's `@color/*` tokens, AMOLED Dark overrides the background family to black, Light uses a new light token set under `Material.Light`. Layouts/drawables reference `?attr/dn_*` instead of `@color/*`; code resolves attrs through the activity theme. The choice persists in `dualnet_settings` and applies via `setTheme()` before `setContentView`.

**Tech Stack:** Kotlin, plain `android.app.Activity` (no AppCompat), Android resources/styles, JUnit pure-JVM tests.

**Spec:** docs/superpowers/specs/2026-12-15-theme-design.md

## Global Constraints

- Plain `android.app.Activity` — no new dependencies (project rule).
- `minSdk 26`: `?attr/...` references in layouts and shape drawables are safe.
- Default is Dark; existing users see no change until they pick otherwise.
- No "System" mode — exactly Dark / AMOLED Dark / Light.
- The Settings card already holds SAVE LOCATION (`saveLocationRow`); THEME must not break it.
- Persist under the existing `DownloadFolder.PREFS` file (`dualnet_settings`), key `theme`.
- Download engine and `DownloadService` untouched.

## Review Focus

- A missed `@color/` ref renders the wrong palette on one surface (white-on-white or black-on-black) — pinned by the Task 3 zero-grep + Task 5 screenshots.
- `bg_card`/shape drawables still resolve the old dark grey under AMOLED — same Task 3/5 checks.
- Light theme with dark status-bar icons (invisible clock/icons) — Task 2 sets `windowLightStatusBar=true`; Task 5 screenshots confirm.
- Theme applied after `setContentView` or not persisted — Task 4 ordering; Task 5 force-stop/relaunch check.
- Tab icons (`#FFFFFF` vectors + `setColorFilter`) or verdict/pill drawables invisible on Light — Task 3 routes tints/colours through attrs; Task 5 screenshots all tabs.

---

### Task 1: ThemeMode enum

**Files:**
- Create: `app/src/main/java/dev/dualnet/ui/ThemeMode.kt`
- Test: `app/src/test/java/dev/dualnet/ui/ThemeModeTest.kt`

**Interfaces:**
- Consumes: nothing.
- Produces: `enum class ThemeMode(val stored: String, val label: String)` with `DARK("dark", "Dark")`, `AMOLED("amoled", "AMOLED Dark")`, `LIGHT("light", "Light")`; `fun ThemeMode.next(): ThemeMode` cycling DARK → AMOLED → LIGHT → DARK; `ThemeMode.fromStored(value: String?): ThemeMode` defaulting to `DARK`.

- [ ] **Step 1: Write the failing test**

```kotlin
package dev.dualnet.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test fun defaultIsDark() = assertEquals(ThemeMode.DARK, ThemeMode.fromStored(null))
    @Test fun unknownFallsBackToDark() = assertEquals(ThemeMode.DARK, ThemeMode.fromStored("bogus"))
    @Test fun cycleOrderWraps() {
        assertEquals(ThemeMode.AMOLED, ThemeMode.DARK.next())
        assertEquals(ThemeMode.LIGHT, ThemeMode.AMOLED.next())
        assertEquals(ThemeMode.DARK, ThemeMode.LIGHT.next())
    }
    @Test fun storedRoundTrips() = ThemeMode.entries.forEach {
        assertEquals(it, ThemeMode.fromStored(it.stored))
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests "dev.dualnet.ui.ThemeModeTest"`
Expected: FAIL — unresolved `ThemeMode`.

- [ ] **Step 3: Implement `ThemeMode` in `app/src/main/java/dev/dualnet/ui/ThemeMode.kt`**

Enum only; `next()` via `entries[(ordinal + 1) % entries.size]`; companion `fromStored` via `entries.firstOrNull { it.stored == value } ?: DARK`. No Android imports (must stay pure JVM).

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests "dev.dualnet.ui.ThemeModeTest"`
Expected: PASS (4 tests).

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/dev/dualnet/ui/ThemeMode.kt app/src/test/java/dev/dualnet/ui/ThemeModeTest.kt
git commit -m "feat(theme): ThemeMode cycle Dark/AMOLED/Light"
```

### Task 2: Theme resources (attrs, palettes, styles)

**Files:**
- Create: `app/src/main/res/values/attrs.xml`
- Modify: `app/src/main/res/values/colors.xml`
- Modify: `app/src/main/res/values/themes.xml`

**Interfaces:**
- Consumes: `ThemeMode` (Task 1) only by name; no code yet.
- Produces: `R.attr.dn_<token>` (`format="color"`) for every token in `colors.xml` (27: `bg`, `bg_secondary`, `bg_tertiary`, `input_bg`, `track_bg`, `text_primary`, `text_secondary`, `text_tertiary`, `border`, `border_strong`, `wifi`, `wifi_bg`, `wifi_border`, `wifi_text`, `wifi_on_solid`, `cellular`, `cellular_bg`, `cellular_border`, `cellular_text`, `cellular_on_solid`, `accent`, `accent_on`, `danger_text`, `danger_bg`, `danger_border`, `neutral_text`, `neutral_bg`); styles `Theme.DualNet` (Dark, unchanged name/tokens), `Theme.DualNet.Amoled`, `Theme.DualNet.Light`; new colours `@color/<token>_light` (full set) and `@color/<token>_amoled` (differing tokens only).

- [ ] **Step 1: Add `attrs.xml`** — one `<attr name="dn_<token>" format="color"/>` per token listed above.

- [ ] **Step 2: Add palettes to `colors.xml`**
  - `*_light`: light surfaces (near-white bg, white cards, pale tracks), dark text (primary/secondary/tertiary all ≥ WCAG AA 4.5:1 on `bg_light`/`bg_secondary_light`), borders visible on white, darker teal/amber/danger variants readable on light backgrounds, `accent_on_light` readable on `accent_light`.
  - `*_amoled` (differing only): `bg`/`bg_secondary` = `#000000`, tertiary/input/track/neutral backgrounds near-black, semantic bgs (`wifi_bg`, `cellular_bg`, `danger_bg`, `neutral_bg`) near-black tints, borders dark greys still visible on black (e.g. `#262626` family). Text, solids, accent reuse dark tokens.

- [ ] **Step 3: Rework `themes.xml`**
  - `Theme.DualNet` (parent `android:Theme.Material.NoActionBar`, Dark): system attrs point at `dn_*` attrs (`android:windowBackground` → `?attr/dn_bg`, accent/text/status/nav likewise, `windowLightStatusBar=false`) plus every `dn_*` item → existing `@color/<token>`.
  - `Theme.DualNet.Amoled`: same parent and system-attr wiring; `dn_*` items → dark token except the `*_amoled` overrides from Step 2.
  - `Theme.DualNet.Light`: parent `android:Theme.Material.Light.NoActionBar`, `android:windowLightStatusBar=true`, `dn_*` items → `@color/<token>_light`. Keep `MicroLabel` style unchanged except its `textColor` → `?attr/dn_text_tertiary`.

- [ ] **Step 4: Verify resources build**

Run: `./gradlew :app:assembleDebug`
Expected: BUILD SUCCESSFUL (unused-attr/_light warnings, if any, are fine at this stage).

- [ ] **Step 5: Commit**

```bash
git add app/src/main/res/values/attrs.xml app/src/main/res/values/colors.xml app/src/main/res/values/themes.xml
git commit -m "feat(theme): dn_* attrs, AMOLED/Light palettes and styles"
```

### Task 3: Switch colour references to attrs (layout, drawables, code)

**Files:**
- Modify: `app/src/main/res/layout/activity_main.xml` (all `@color/<token>` → `?attr/dn_<token>`)
- Modify: `app/src/main/res/drawable/*.xml` shape drawables (same replacement; vector `ic_*` `#FFFFFF` fills stay — tinted in code)
- Modify: `app/src/main/java/dev/dualnet/MainActivity.kt` (`colorRes` → attr resolution, lines ~214-215, ~356-703 call sites, ~817 definition)
- Modify: `app/src/main/java/dev/dualnet/ui/CombineDiagramView.kt:35-40`

**Interfaces:**
- Consumes: `R.attr.dn_*` and the three styles (Task 2).
- Produces: `MainActivity.colorAttr(@AttrRes attr: Int): Int` and `CombineDiagramView.colorAttr(@AttrRes attr: Int): Int`, both resolving via `theme.obtainStyledAttributes(intArrayOf(attr))` with recycle; all existing `colorRes(R.color.x)` call sites become `colorAttr(R.attr.dn_x)`. Tab tinting (`showScreen`, ~lines 214-220) and `CombineDiagramView` paints consume these.

- [ ] **Step 1: Rewrite resource refs** — mechanically replace every `@color/<token>` with `?attr/dn_<token>` in `activity_main.xml` and `drawable/*.xml` shape files. Do not touch `values/`.

- [ ] **Step 2: Verify zero stragglers**

Run: `grep -rn "@color/" app/src/main/res/layout app/src/main/res/drawable`
Expected: no matches. (Review Focus: missed-ref check.)

- [ ] **Step 3: Convert code colour lookups**
  - `MainActivity`: replace `colorRes(id)` definition and every call site with `colorAttr(R.attr.dn_<token>)`; delete the `getColor` helper.
  - `CombineDiagramView`: replace the six `context.getColor(R.color.*)` fields (lines 35-40) with `colorAttr(R.attr.dn_*)` using the view's `context.theme`.
  - Leave `drawableRes` and all `setBackgroundResource` calls as-is (drawables now resolve `?attr` under the applied theme).

- [ ] **Step 4: Run tests + lint**

Run: `./gradlew :app:testDebugUnitTest :app:lintDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/res/layout/activity_main.xml app/src/main/res/drawable app/src/main/java/dev/dualnet/MainActivity.kt app/src/main/java/dev/dualnet/ui/CombineDiagramView.kt
git commit -m "refactor(theme): resolve colours via dn_* theme attrs"
```

### Task 4: Settings THEME row + apply/persist

**Files:**
- Modify: `app/src/main/res/layout/activity_main.xml` (Settings card, top: insert THEME row before `saveLocationRow` at ~line 735, followed by the existing 1dp divider pattern)
- Modify: `app/src/main/java/dev/dualnet/MainActivity.kt` (fields ~77-79 area, `onCreate` ~93-95, new `renderTheme()`/`cycleTheme()`, companion prefs key)

**Interfaces:**
- Consumes: `ThemeMode`/`next()`/`fromStored()`/`stored`/`label` (Task 1), attrs code path (Task 3).
- Produces: view ids `themeRow` (LinearLayout, clickable, `contentDescription="Choose theme"`) and `themeValue` (TextView, text `"<label> · tap to change"`); `MainActivity` applies `setTheme(when(mode) { DARK -> R.style.Theme_DualNet; AMOLED -> R.style.Theme_DualNet_Amoled; LIGHT -> R.style.Theme_DualNet_Light })` before `setContentView`; tap → save `theme`=next.stored to `DownloadFolder.PREFS`, `recreate()`.

- [ ] **Step 1: Add the THEME row to the layout** — clone the SAVE LOCATION row structure (`MicroLabel` "THEME" + value TextView `@+id/themeValue`, all `@color/` already `?attr/dn_*` per Task 3), insert above `saveLocationRow`, add the standard divider `View` after it.

- [ ] **Step 2: Wire `MainActivity`**
  - Read `ThemeMode.fromStored(prefs.getString("theme", null))` via `getSharedPreferences(DownloadFolder.PREFS, MODE_PRIVATE)`; `setTheme(...)` immediately after `super.onCreate(...)`, before `setContentView`.
  - Add `themeRow`/`themeValue` fields + `findViewById`; `renderTheme()` sets `themeValue.text = "${mode.label} · tap to change"`; call it during setup.
  - `themeRow.setOnClickListener` → compute `next()`, `edit().putString("theme", next.stored).apply()`, `recreate()`. Keep current mode in a `private var themeMode` so `renderTheme`/recreate stay consistent.

- [ ] **Step 3: Run tests + lint + build**

Run: `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleRelease`
Expected: BUILD SUCCESSFUL; existing 54 tests still pass.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/res/layout/activity_main.xml app/src/main/java/dev/dualnet/MainActivity.kt
git commit -m "feat(theme): THEME row in Settings, persisted and applied on launch"
```

### Task 5: On-device verification (all themes, all tabs)

**Files:** none (fix-forward commits only if a defect is found).

**Interfaces:**
- Consumes: release APK from Task 4.
- Produces: evidence screenshots per theme; any defect fix re-enters the owning task above.

- [ ] **Step 1: Install and cycle**

```bash
export PATH=$PATH:~/Android/Sdk/platform-tools
adb -s 154e234e install -r app/build/outputs/apk/release/app-release.apk
adb -s 154e234e shell am start -n dev.dualnet/.MainActivity
```
On device: Settings → tap THEME through Dark → AMOLED Dark → Light → Dark, screenshotting each (Settings tab), plus Download and Networks tabs in Light and AMOLED.

- [ ] **Step 2: Check the Review Focus items visually** — no white-on-white/black-on-black; AMOLED card is black, not grey; Light status-bar icons dark; tab icons visible in all themes; input/pills/verdict readable; SAVE LOCATION row still shows `Download/DualNetSAF` and opens the picker.

- [ ] **Step 3: Persistence check** — set Light, `adb shell am force-stop dev.dualnet`, relaunch: still Light. Reset to Dark when done.

- [ ] **Step 4: If a defect is found, fix in the owning task's files, rerun Task 4 Step 3 + this task, commit the fix alone.**

Expected final state: `./gradlew :app:testDebugUnitTest :app:lintDebug` green; release APK installed; three-theme screenshots captured.

```
`docs/superpowers/specs/2026-12-12-dualnet-real-app-design.md`:

```md
# DualNet Real Application — Design

**Date**: 2026-12-12
**Status**: Draft for approval (brainstorming output; Spec Kit specs
002–004 will be derived from this design, one per module)
**Approach chosen by user**: A — bonded download manager (no relay/server at any scope; Constitution v2.0.0)

**Decisions recorded 2026-12-12** (brainstorming builder-check round):
SC-001 combined PASS gates 003 (002 proceeds now); cellular consent is
per-start/resume with decline = Wi-Fi-only start, cellular hedging needs
a separate opt-in (default off), daily cap default 1 GB counting all
cellular bytes, resetting at local midnight; queue runs one active
download at a time with auto-start of the next (cellular consent
rechecked — a cellular-needing auto-start waits in an awaiting-consent
state); URL scope is direct + redirect-following links (original and
final URL both stored, no cookies/auth/browser capture). Builder calls
(recorded here, correctable at approval): per-network Range-probe
agreement with mismatched networks excluded, non-Range fallback prefers
unmetered validated Wi-Fi then consented cellular; resume requires size
match always plus sample-compare whenever validators are absent/weak
or changed, publish verifies size + chunk-map integrity (server digest
only when actually supplied).

## Intent and why

DualNet exists to make a single phone download faster by using its
Wi-Fi and cellular radios *simultaneously*, the way Plexo combines
connections on a desktop. The probe (001) proved the measurement
plumbing on the reference POCO (cellular alone: 127–167 MB/s;
correct FAIL diagnosis when Wi-Fi has no internet), built the
Plexo-style mobile UI, and shipped a signed release APK. The real
application turns that diagnostic into a product the owner actually
uses to download files: paste a link, get the file faster, with
pause/resume and honest per-network accounting.

Success for v1: on the reference device, a user can start a download
from a direct HTTP(S) link, watch it progress per network, pause and
resume it (including across app death), and — on an internet Wi-Fi —
finish it measurably faster than either single network alone, with
cellular use only ever under explicit per-run consent.

## Goals, non-goals, anti-goals

Goals (v1):

- Direct-link downloads split across Wi-Fi + cellular via HTTP Range
  requests, with a shared work-stealing chunk queue (faster network
  naturally does more chunks).
- Adaptive per-network stream counts, cheap stall refresh, and
  strictly gated tail duplication (hedging), following Plexo's
  constants as a starting point, retuned for mobile.
- Pause/resume across restarts without losing progress; content-change
  detection invalidates resume instead of corrupting output.
- Graceful degradation: single network, non-Range servers, dropped
  networks, and no-internet Wi-Fi all produce correct behaviour.
- Queue UI reusing the probe's Plexo-style screens: downloads list,
  per-download detail (segments, per-network rows, contribution),
  Networks tab, Settings (cellular consent, caps, concurrency).
- Foreground-service downloads (`dataSync` type) with progress
  notifications, surviving backgrounding.

Non-goals (permanent): any VPN, tunnel, relay, or multipath server (a relay detour reduces speed — Constitution V v2.0.0);
Usenet; browser capture/extension; cloud accounts or
any DualNet-operated server; public Play Store release (sideload
first); iOS/desktop.

**Amended 2026-12-15**: BitTorrent and `magnet:` links were on this
list and are now an approved second backend (spec 005) — the owner
wants one app that downloads *any* file fast, direct links and
swarms alike. Note the honest limit: a swarm is already parallel
across peers, so the Wi-Fi + cellular bonding promise applies to
direct HTTP(S) links; torrent traffic binds to the active path.

Anti-goals (failure even if it "works"): silently turning on
cellular; corrupting files on resume; a combined-speed claim based
on one network in disguise; duplicate-byte waste on metered links;
UI that pretends downloads are running when they are not.

## Constraints

- Constitution v2.0.0 applies unchanged: probe-first evidence,
  per-network binding (never `bindProcessToNetwork`), cellular is
  the user's money (per-run consent, caps, no silent metered use),
  direct-origin first (no relay), Range-or-fallback + resume
  integrity, one capability per gated Spec Kit spec.
- Reference device POCO 25057PC09I, Android 16, HyperOS; build on
  JDK 17 / Gradle wrapper 9.6.0 / AGP 9.5.3; compileSdk 37,
  targetSdk 36, minSdk 26; OkHttp 5.5.1 per-network clients.
- **Open empirical risk, now an explicit gate**: combined Wi-Fi+cellular
  PASS (SC-001) has not yet been measured (no internet Wi-Fi run yet).
  User decision 2026-12-12: 002 proceeds now, but 003 implementation is
  blocked until an SC-001 PASS on internet Wi-Fi (Constitution I). The
  engine must still degrade correctly to single-network if combined
  merely equals the fastest single (the gate is about proof, and
  single-network fallback remains a feature).
- HyperOS kills background work aggressively; downloads therefore
  run in a foreground service with per-chunk checkpointing.
- Signed release identity already exists (`dev.dualnet`, local
  keystore outside the repo). Debug and release signatures differ;
  device installs must be same-signature updates or explicit reinstalls.

## Approaches considered

**A. Bonded download manager (chosen).** Three sequential modules:
`network-core` (extract probe inventory/client code into a reusable,
coroutine-friendly registry), `download-engine` (scheduler +
transfer + persistence, UI-free), `download-app` (queue UI, service,
settings on the existing Plexo-style screens). Ships without any
server; each module is independently spec'd/testable via Spec Kit
002 → 003 → 004.

**B. Download manager + relay/VPN bonding (rejected permanently).**
Routing traffic through an intermediate server adds latency and a
bandwidth bottleneck between the radios and the origin, reducing the
speed DualNet exists to increase, plus hosting cost and trust.
Removed from the plan entirely (Constitution v2.0.0, 2026-12-12).

**C. Productised probe only (rejected).** Polish the speed-test into
a demo product. Fastest, but it doesn't download real files — not
the application the user asked for.

## Architecture (Approach A)

### network-core (Spec Kit 002)

Extraction, not rewrite, of probe code into reusable shape:

- `NetworkRegistry`: live snapshot stream (validated/internet/
  metered/transport/interface/private-DNS per network, VPN flagged),
  change events, `awaitValidated(transport)` returning a held
  network (existing `requestNetwork` pinning, cancellation-aware).
- `PerNetworkHttp`: OkHttp client factory (exists) moved in as the
  single construction point; connection records (bound handle,
  local interface) exposed for engine/UI attribution.
- `SpeedFormat` (exists): adaptive B/s → KB/s → MB/s → GB/s.
- Coroutines adopted here (`kotlinx-coroutines-android`): registry
  exposes a `StateFlow<List<NetworkSnapshotEntry>>`; engine work
  runs on IO dispatchers. This is the one new dependency; everything
  else reuses probe-era code paths.

### download-engine (Spec Kit 003)

UI-free single-download core first (one file end-to-end), queue
orchestration layered by `download-app`:

- **Probe**: ranged GET `bytes=0-1023` (Plexo method; distrust
  `Accept-Ranges`); 206 + Content-Range validation; 403 → retry
  without Range; per-range ETag detection; unknown length or
  non-splittable → single open-ended request. Probing is per admitted
  network: each network's total length, ETag/Last-Modified and final
  (post-redirect) URL must agree with the plan's canonical values or
  that network is excluded from this download (exclusion, not fatal,
  unless no network agrees). Non-Range fallback single stream prefers
  validated unmetered Wi-Fi, else consented cellular.
- **Plan**: block size `clamp(ceil(total / (networks × streams × 2)),
  1 MiB, 8 MiB)`; space check up front; sparse staging file with
  positional writes (no preallocation); publish = size check +
  checksum/size verify + fsync + rename.
- **Scheduler**: shared FIFO block queue, work-stealing. Streams
  start at 4/network (mobile-retuned from Plexo's 8), ceiling 8/network
  (from 32; bounded by memory — 512 KiB write buffers × streams),
  exact-doubling growth gates, refusal ceiling (403/429/503 → halve
  ceiling, +1 per 60 s recovery), disk-behind cap (halve/double).
  `Retry-After` honoured per network; transport errors retry with
  capped exponential backoff; HTTP other-errors retire a stream
  after 5 strikes.
- **Stall handling, two tiers**: *refresh* (cheap reconnect: silent
  5 s or <0.1× same-network median for 10 s, ≤2/block, not a failure)
  vs *hedge* (duplicate work only when nothing is pending, ≤2/block,
  requester ≥2× faster by ETA, never on metered cellular unless the
  user explicitly allows it, waste bounded per block).
- **Resume**: per-download manifest (JSON, atomic tmp+rename +
  staging fsync, Plexo-style v7 shape): total size, validators
  (ETag/Last-Modified/Content-Range length), per-network per-block
  byte counts, state. Invalid restored plan → discard progress and
  restart cleanly. Resume integrity policy: total size MUST match on
  re-probe (mismatch → discard/restart). If validators are present and
  unchanged, resume directly. If validators are absent/weak or changed,
  sample-compare finished regions (16 KiB samples, Plexo method) before
  resuming; any sample mismatch → discard and restart. Publish verifies
  size + chunk-map completeness, plus a server digest only when the
  server actually supplies one (Digest/Content-MD5 headers).
- **Link repair / URL lifecycle**: v1 supports direct final URLs and
  redirecting links (redirects followed per network; original URL and
  each network's final URL both stored in the manifest). No cookies,
  auth, or browser-session capture. 401/403/410 → re-resolve the
  original URL once per refused URL (dedup), adopt only after
  sample-byte comparison; if re-resolution fails the download fails
  resumably with a replace-link flow in `download-app` (004).
- **Limits & cellular consent**: token-bucket style throttle by
  not-reading (global + per-network), so throttling is never mistaken
  for a stall. Cellular admission is per-start/resume consent (decline
  → download starts Wi-Fi-only; consent does not carry to later runs).
  Hedging/duplication on cellular needs a separate opt-in, default off.
  Cellular is uncapped: no daily byte limit is tracked or enforced.
- **Attribution**: every block's bytes credited to the network that
  delivered them (per-network progress survives restart), feeding
  the UI's contribution/segments views.

### download-app (Spec Kit 004)

- Queue model: one active download at a time. On completion the next
  queued download auto-starts only if it can run without fresh cellular
  consent; otherwise it waits in an awaiting-consent state surfaced in
  UI/notification. Downloads list (queue states: queued/awaiting-
  consent/probing/downloading/paused/verifying/complete/failed),
  add-by-URL dialog, per-download detail reusing the probe's
  hero/segments/per-network rows at real download scale, Networks tab
  (exists), Settings (per-start cellular consent explanation, separate
  cellular-hedging opt-in default off, daily cap display/edit, endpoint
  info). Settings “concurrency” is streams-per-network (engine), not
  simultaneous downloads.
- `DownloadService`: foreground service, `dataSync` type (API 34+
  permission; 6 h/24 h cap handled by surfacing timeout state),
  notification with combined speed + per-network speeds, pause/
  resume/cancel actions. User-initiated starts only.
- Storage writes to user-visible Downloads via app-specific +
  MediaStore handoff on completion (exact mechanism is a plan-phase
  decision; staging file stays app-private until publish).

### Module sequence

002 `network-core` (extraction + coroutines, probe behaviour
preserved) → **SC-001 gate** → 003 `download-engine` (single file, device-verified
against a Range-capable test file and a non-Range fallback) →
004 `download-app` (queue + service + full UI). Each module gets
its own Spec Kit specify → plan → tasks → analyze → implement
cycle under Constitution II. The probe app remains installable
throughout; 004 replaces its screens in place.

## Verification shape (per module, detailed in each spec)

- JVM unit tests for pure logic: block-plan math, scheduler
  decisions (refresh/hedge gates), manifest restore validation,
  verdict/speed formatting, throttle math — with fake transports.
- Instrumented tests gated by `Assume` (transport present), noting
  the HyperOS test-APK install restriction (device must be unlocked;
  “USB debugging (Security settings)” may be required).
- Device runs (wired adb, unlocked): range/non-range fixtures,
  kill-resume, Wi-Fi-drop migration, cellular-cap stop, and the
  outstanding SC-001 combined run on internet Wi-Fi.
- Full gates each module: unit + lint + connected (when installable)
  + signed release rebuild/install check at 004.

## Risks and open questions

- Combined Wi-Fi+cellular gain is unproven on this device (SC-001
  pending) and explicitly gates 003 (see Constraints). If cellular is
  consistently faster than Wi-Fi, scheduler tuning (not architecture)
  must adapt; if SC-001 fails outright, stop and revisit per
  Constitution I rather than building the scheduler on hope.
- HTTP/2 multiplexing: per-network clients with connection pools
  may multiplex chunks over one HTTP/2 connection per network —
  correct attribution, but server stream limits become the ceiling;
  engine may force HTTP/1.1 per client if measurements require it.
- HyperOS foreground-service/kill behaviour in long downloads is
  empirical; checkpointing bounds loss to one block either way.
- MediaStore publish semantics vs direct file paths (scoped
  storage) — plan-phase decision in 004.
- Coroutine adoption (002) is the main new-dependency risk; fallback
  is keeping the probe's thread/callback shape inside the registry.

## Out of scope reminders

Any VPN/tunnel/relay/multipath server (permanently out, Constitution
v2.0.0); torrents/Usenet/browser capture; Play Store submission (signed
sideload AAB/APK exists); multi-device sync; accounts.

```
`docs/superpowers/specs/2026-12-15-theme-design.md`:

```md
# Theme picker (Dark / AMOLED Dark / Light) — short design

## Intent
Let the user choose the app appearance from Settings: the existing **Dark**,
a pure-black **AMOLED Dark**, and **Light**. Today the app is dark-only:
`values/colors.xml` tokens, one `Theme.DualNet` style, plain `Activity`.

## Goals / non-goals
- Goals: three whole-app themes selectable in the Settings page; choice
  persists across restarts; default stays Dark so existing users see no
  change; all three tabs (Download, Networks, Settings) consistent.
- Non-goals: no "System" mode (user listed three explicit themes), no accent
  picker, no Material You/dynamic colour, no AppCompat, download engine and
  service untouched.

## Constraints
- Plain `android.app.Activity` — no new dependencies (project rule).
- `minSdk 26`: `?attr/...` references in layouts and shape drawables are safe.
- The Settings card already holds SAVE LOCATION; THEME must not break it.

## Approaches considered
- **A. Theme attributes (chosen).** Add `dn_*` colour attrs; three styles map
  them to token sets — Dark reuses today's `@color/*` tokens unchanged,
  AMOLED overrides the background family to near/pure black, Light maps to a
  new light token set under `Theme.Material.Light`. Layouts/drawables switch
  `@color/<token>` → `?attr/dn_<token>` (92 refs, mechanical). Handles all
  three themes exactly; no dependency. Cost: the rename pass.
- **B. `values-night` + forced uiMode.** Smallest diff, but resource
  qualifiers yield only two palettes; Dark vs AMOLED would need a resources
  wrapper hack. Rejected: it cannot cleanly serve both requested darks.
- **C. AppCompatDelegate.** Adds a dependency to a deliberately
  dependency-free app and still gives only two modes natively. Rejected.

## Design (A, concretely)
- `values/attrs.xml`: one `format="color"` attr per token in `colors.xml`
  (27 today): `dn_bg`, `dn_bg_secondary`, …, `dn_neutral_bg`.
- `values/themes.xml`: `Theme.DualNet` (Dark, parent
  `android:Theme.Material.NoActionBar`), `Theme.DualNet.Amoled` (same parent,
  black `dn_*` background family + borders readable on black, semantic tints
  near-black), `Theme.DualNet.Light` (parent
  `android:Theme.Material.Light.NoActionBar`, `windowLightStatusBar=true`,
  light tokens; text tokens meet WCAG AA on the light backgrounds).
  System attrs (`windowBackground`, status/nav bar colours) point at the
  `dn_*` attrs so they follow the style.
- New colour resources only where they differ: `*_light` full set;
  `*_amoled` just the bg/border/tint family (text/accent/solids reuse dark).
- `layout/activity_main.xml` + `res/drawable/*`: `@color/x` → `?attr/dn_x`
  everywhere (grep for `@color/` outside `values/` must return zero).
- Code colour lookups (`MainActivity.colorRes`, all
  `CombineDiagramView` colours) resolve attrs via
  `theme.obtainStyledAttributes(...)` instead of `resources.getColor`.
  Vector icons stay `#FFFFFF` + code tint; verify the tint resolves per theme.
- Settings UI: a THEME row at the top of the Settings card, same pattern as
  SAVE LOCATION — label `THEME`, value `Dark · tap to change`, ids
  `themeRow`/`themeValue`. Tap cycles Dark → AMOLED Dark → Light → Dark,
  stores `theme` (`dark|amoled|light`) in the existing `dualnet_settings`
  prefs, then `recreate()`.
- `MainActivity.onCreate`: read the pref and `setTheme(...)` **before**
  `setContentView`. Cycle logic lives in a tiny pure `ThemeMode` enum
  (default Dark, `next()`) so it is unit-testable on the JVM.

## Builder's calls
- Exact light/AMOLED hex values (within the contrast rules above).
- Attribute/helper shape for resolving colours in code, if it stays small.

## Verification
- `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleRelease`
  (new JVM tests: default is Dark, cycle order wraps).
- On the phone: screenshot Download/Networks/Settings in each of the three
  themes; check status-bar icon contrast, tab icons, cards, input, pills,
  verdict banner; confirm SAVE LOCATION row still works and the choice
  survives a force-stop/relaunch.

```
`gradle.properties`:

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official

```
`gradle/libs.versions.toml`:

```toml
[versions]
agp = "9.5.3"
okhttp = "5.5.1"
jlibtorrent = "2.1.3.3"
junit = "4.13.2"
androidx-junit = "1.3.0"
androidx-runner = "1.7.0"
kotlinx-coroutines = "1.11.0"

[libraries]
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
# AAR: Java classes + native libtorrent for every ABI + its own R8 keep rules.
jlibtorrent = { group = "com.frostwire", name = "jlibtorrent-android", version.ref = "jlibtorrent" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "androidx-junit" }
androidx-runner = { group = "androidx.test", name = "runner", version.ref = "androidx-runner" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "kotlinx-coroutines" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }

```
`gradle/wrapper/gradle-wrapper.properties`:

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-9.6.0-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists

```
`gradlew`:

```
#!/bin/sh

#
# Copyright © 2015 the original authors.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
# SPDX-License-Identifier: Apache-2.0
#

##############################################################################
#
#   Gradle start up script for POSIX generated by Gradle.
#
#   Important for running:
#
#   (1) You need a POSIX-compliant shell to run this script. If your /bin/sh is
#       noncompliant, but you have some other compliant shell such as ksh or
#       bash, then to run this script, type that shell name before the whole
#       command line, like:
#
#           ksh Gradle
#
#       Busybox and similar reduced shells will NOT work, because this script
#       requires all of these POSIX shell features:
#         * functions;
#         * expansions «$var», «${var}», «${var:-default}», «${var+SET}»,
#           «${var#prefix}», «${var%suffix}», and «$( cmd )»;
#         * compound commands having a testable exit status, especially «case»;
#         * various built-in commands including «command», «set», and «ulimit».
#
#   Important for patching:
#
#   (2) This script targets any POSIX shell, so it avoids extensions provided
#       by Bash, Ksh, etc; in particular arrays are avoided.
#
#       The "traditional" practice of packing multiple parameters into a
#       space-separated string is a well documented source of bugs and security
#       problems, so this is (mostly) avoided, by progressively accumulating
#       options in "$@", and eventually passing that to Java.
#
#       Where the inherited environment variables (DEFAULT_JVM_OPTS, JAVA_OPTS,
#       and GRADLE_OPTS) rely on word-splitting, this is performed explicitly;
#       see the in-line comments for details.
#
#       There are tweaks for specific operating systems such as AIX, CygWin,
#       Darwin, MinGW, and NonStop.
#
#   (3) This script is generated from the Groovy template
#       https://github.com/gradle/gradle/blob/2d6327017519d23b96af35865dc997fcb544fb40/platforms/jvm/plugins-application/src/main/resources/org/gradle/api/internal/plugins/unixStartScript.txt
#       within the Gradle project.
#
#       You can find Gradle at https://github.com/gradle/gradle/.
#
##############################################################################

# Attempt to set APP_HOME

# Resolve links: $0 may be a link
app_path=$0

# Need this for daisy-chained symlinks.
while
    APP_HOME=${app_path%"${app_path##*/}"}  # leaves a trailing /; empty if no leading path
    [ -h "$app_path" ]
do
    ls=$( ls -ld "$app_path" )
    link=${ls#*' -> '}
    case $link in             #(
      /*)   app_path=$link ;; #(
      *)    app_path=$APP_HOME$link ;;
    esac
done

# This is normally unused
# shellcheck disable=SC2034
APP_BASE_NAME=${0##*/}
# Discard cd standard output in case $CDPATH is set (https://github.com/gradle/gradle/issues/25036)
APP_HOME=$( cd -P "${APP_HOME:-./}" > /dev/null && printf '%s\n' "$PWD" ) || exit

# Use the maximum available, or set MAX_FD != -1 to use that value.
MAX_FD=maximum

warn () {
    echo "$*"
} >&2

die () {
    echo
    echo "$*"
    echo
    exit 1
} >&2

# OS specific support (must be 'true' or 'false').
cygwin=false
msys=false
darwin=false
nonstop=false
case "$( uname )" in                #(
  CYGWIN* )         cygwin=true  ;; #(
  Darwin* )         darwin=true  ;; #(
  MSYS* | MINGW* )  msys=true    ;; #(
  NONSTOP* )        nonstop=true ;;
esac



# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        # IBM's JDK on AIX uses strange locations for the executables
        JAVACMD=$JAVA_HOME/jre/sh/java
    else
        JAVACMD=$JAVA_HOME/bin/java
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
else
    JAVACMD=java
    if ! command -v java >/dev/null 2>&1
    then
        die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
fi

# Increase the maximum file descriptors if we can.
if ! "$cygwin" && ! "$darwin" && ! "$nonstop" ; then
    case $MAX_FD in #(
      max*)
        # In POSIX sh, ulimit -H is undefined. That's why the result is checked to see if it worked.
        # shellcheck disable=SC2039,SC3045
        MAX_FD=$( ulimit -H -n ) ||
            warn "Could not query maximum file descriptor limit"
    esac
    case $MAX_FD in  #(
      '' | soft) :;; #(
      *)
        # In POSIX sh, ulimit -n is undefined. That's why the result is checked to see if it worked.
        # shellcheck disable=SC2039,SC3045
        ulimit -n "$MAX_FD" ||
            warn "Could not set maximum file descriptor limit to $MAX_FD"
    esac
fi

# Collect all arguments for the java command, stacking in reverse order:
#   * args from the command line
#   * the main class name
#   * -classpath
#   * -D...appname settings
#   * --module-path (only if needed)
#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and GRADLE_OPTS environment variables.

# For Cygwin or MSYS, switch paths to Windows format before running java
if "$cygwin" || "$msys" ; then
    APP_HOME=$( cygpath --path --mixed "$APP_HOME" )

    JAVACMD=$( cygpath --unix "$JAVACMD" )

    # Now convert the arguments - kludge to limit ourselves to /bin/sh
    for arg do
        if
            case $arg in                                #(
              -*)   false ;;                            # don't mess with options #(
              /?*)  t=${arg#/} t=/${t%%/*}              # looks like a POSIX filepath
                    [ -e "$t" ] ;;                      #(
              *)    false ;;
            esac
        then
            arg=$( cygpath --path --ignore --mixed "$arg" )
        fi
        # Roll the args list around exactly as many times as the number of
        # args, so each arg winds up back in the position where it started, but
        # possibly modified.
        #
        # NB: a `for` loop captures its iteration list before it begins, so
        # changing the positional parameters here affects neither the number of
        # iterations, nor the values presented in `arg`.
        shift                   # remove old arg
        set -- "$@" "$arg"      # push replacement arg
    done
fi


# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

# Collect all arguments for the java command:
#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and optsEnvironmentVar are not allowed to contain shell fragments,
#     and any embedded shellness will be escaped.
#   * For example: A user cannot expect ${Hostname} to be expanded, as it is an environment variable and will be
#     treated as '${Hostname}' itself on the command line.

set -- \
        "-Dorg.gradle.appname=$APP_BASE_NAME" \
        -jar "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" \
        "$@"

# Stop when "xargs" is not available.
if ! command -v xargs >/dev/null 2>&1
then
    die "xargs is not available"
fi

# Use "xargs" to parse quoted args.
#
# With -n1 it outputs one arg per line, with the quotes and backslashes removed.
#
# In Bash we could simply go:
#
#   readarray ARGS < <( xargs -n1 <<<"$var" ) &&
#   set -- "${ARGS[@]}" "$@"
#
# but POSIX shell has neither arrays nor command substitution, so instead we
# post-process each arg (as a line of input to sed) to backslash-escape any
# character that might be a shell metacharacter, then use eval to reverse
# that process (while maintaining the separation between arguments), and wrap
# the whole thing up as a single "set" statement.
#
# This will of course break if any of these variables contains a newline or
# an unmatched quote.
#

eval "set -- $(
        printf '%s\n' "$DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS" |
        xargs -n1 |
        sed ' s~[^-[:alnum:]+,./:=@_]~\\&~g; ' |
        tr '\n' ' '
    )" '"$@"'

exec "$JAVACMD" "$@"

```
`gradlew.bat`:

```bat
@rem
@rem Copyright 2015 the original author or authors.
@rem
@rem Licensed under the Apache License, Version 2.0 (the "License");
@rem you may not use this file except in compliance with the License.
@rem You may obtain a copy of the License at
@rem
@rem      https://www.apache.org/licenses/LICENSE-2.0
@rem
@rem Unless required by applicable law or agreed to in writing, software
@rem distributed under the License is distributed on an "AS IS" BASIS,
@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
@rem See the License for the specific language governing permissions and
@rem limitations under the License.
@rem
@rem SPDX-License-Identifier: Apache-2.0
@rem

@if "%DEBUG%"=="" @echo off
@rem ##########################################################################
@rem
@rem  Gradle startup script for Windows
@rem
@rem ##########################################################################

@rem Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
@rem This is normally unused
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

@rem Resolve any "." and ".." in APP_HOME to make it shorter.
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

@rem Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
set DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"

@rem Find java.exe
if defined JAVA_HOME goto findJavaFromJavaHome

set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if %ERRORLEVEL% equ 0 goto execute

echo. 1>&2
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH. 1>&2
echo. 1>&2
echo Please set the JAVA_HOME variable in your environment to match the 1>&2
echo location of your Java installation. 1>&2

goto fail

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%/bin/java.exe

if exist "%JAVA_EXE%" goto execute

echo. 1>&2
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME% 1>&2
echo. 1>&2
echo Please set the JAVA_HOME variable in your environment to match the 1>&2
echo location of your Java installation. 1>&2

goto fail

:execute
@rem Setup the command line



@rem Execute Gradle
"%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -jar "%APP_HOME%\gradle\wrapper\gradle-wrapper.jar" %*

:end
@rem End local scope for the variables with windows NT shell
if %ERRORLEVEL% equ 0 goto mainEnd

:fail
rem Set variable GRADLE_EXIT_CONSOLE if you need the _script_ return code instead of
rem the _cmd.exe /c_ return code!
set EXIT_CODE=%ERRORLEVEL%
if %EXIT_CODE% equ 0 set EXIT_CODE=1
if not ""=="%GRADLE_EXIT_CONSOLE%" exit %EXIT_CODE%
exit /b %EXIT_CODE%

:mainEnd
if "%OS%"=="Windows_NT" endlocal

:omega

```
`libs/fetch-jlibtorrent.sh`:

```sh
#!/usr/bin/env bash
# Populate the local Maven mirror for jlibtorrent (native libtorrent bindings).
#
# The canonical repository is https://dl.frostwire.com/maven, but some networks
# block that host (TLS-inspecting proxies return an HTML block page, which Gradle
# reports as an unresolved dependency). The identical AAR is attached to the
# upstream GitHub release, and GitHub is reachable on those networks, so this
# script mirrors it locally. The mirror lives in libs/m2/ and is git-ignored.
#
# Usage: ./libs/fetch-jlibtorrent.sh [version]
set -euo pipefail

VERSION="${1:-2.1.3.3}"
GROUP_PATH="com/frostwire/jlibtorrent-android/${VERSION}"
DEST_DIR="$(cd "$(dirname "$0")" && pwd)/m2/${GROUP_PATH}"
BASE="https://github.com/frostwire/frostwire-jlibtorrent/releases/download/release/${VERSION}"
AAR="jlibtorrent-android-${VERSION}.aar"

mkdir -p "${DEST_DIR}"

if [ -f "${DEST_DIR}/${AAR}" ] && head -c 2 "${DEST_DIR}/${AAR}" | grep -qv '<'; then
  echo "already present: ${DEST_DIR}/${AAR}"
else
  echo "downloading ${AAR} (about 63 MB, all ABIs)..."
  curl -fsSL --retry 3 -o "${DEST_DIR}/${AAR}" "${BASE}/${AAR}"
  # A blocked host returns an HTML page instead of the archive; fail loudly.
  if ! unzip -tqq "${DEST_DIR}/${AAR}" >/dev/null 2>&1; then
    echo "error: downloaded file is not a valid AAR (blocked by a proxy?)" >&2
    rm -f "${DEST_DIR}/${AAR}"
    exit 1
  fi
fi

cat > "${DEST_DIR}/jlibtorrent-android-${VERSION}.pom" <<POM
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.frostwire</groupId>
  <artifactId>jlibtorrent-android</artifactId>
  <version>${VERSION}</version>
  <packaging>aar</packaging>
  <name>jlibtorrent-android</name>
  <description>libtorrent bindings for Android (local mirror of the GitHub release AAR)</description>
</project>
POM

echo "mirrored into ${DEST_DIR}"

```
`settings.gradle.kts`:

```kts
pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // jlibtorrent (native libtorrent bindings). Mirrored under libs/m2 because
        // dl.frostwire.com is blocked on some networks; the mirror is populated by
        // libs/fetch-jlibtorrent.sh from the GitHub release AAR.
        maven(url = uri("${rootDir}/libs/m2")) {
            content { includeGroup("com.frostwire") }
        }
        maven("https://dl.frostwire.com/maven") {
            content { includeGroup("com.frostwire") }
        }
    }
}
rootProject.name = "DualNet"
include(":app")

```
`specs/001-network-probe/checklists/requirements.md`:

```md
# Specification Quality Checklist: Network Probe

**Purpose**: Validate specification completeness and quality before proceeding to planning
**Created**: 2026-12-12
**Feature**: specs/001-network-probe/spec.md

## Content Quality

- [x] No implementation details (languages, frameworks, APIs)
  - Note: spec names only user-visible concepts (Wi-Fi, cellular,
    validated/metered, throughput). No language, framework, API, or
    library is prescribed; those belong to `/speckit.plan`.
- [x] Focused on user value and business needs
- [x] Written for non-technical stakeholders
- [x] All mandatory sections completed

## Requirement Completeness

- [x] No [NEEDS CLARIFICATION] markers remain
  - PASS (iteration 2, 2026-12-12): user answered Q1=B (public
    large-file test resource, FR-009), Q2=A (per-run explicit start
    is sufficient cellular consent, FR-005), Q3=C (PASS margin =
    any amount above 1.0x, FR-004). Markers replaced in spec.
- [x] Requirements are testable and unambiguous
  - Except the 3 marked clarifications, each FR has an observable
    outcome (verdicts, traffic absence, export contents).
- [x] Success criteria are measurable
- [x] Success criteria are technology-agnostic (no implementation details)
- [x] All acceptance scenarios are defined
- [x] Edge cases are identified
- [x] Scope is clearly bounded
- [x] Dependencies and assumptions identified

## Feature Readiness

- [x] All functional requirements have clear acceptance criteria
  - FR-004/005/009 acceptance now fixed by the recorded Q1-Q3
    decisions (see Requirement Completeness above).
- [x] User scenarios cover primary flows
- [x] Feature meets measurable outcomes defined in Success Criteria
  - By construction; verification runs are still to be executed by
    the future implementation, per SC-001..SC-005.
- [x] No implementation details leak into specification

## Notes

- Items marked incomplete require spec updates before `/speckit.clarify` or `/speckit.plan`
- Validation iteration 1 (2026-12-12): all items pass except the
  clarification item; Q1-Q3 presented to user.
- Validation iteration 2 (2026-12-12): user answers Q1=B, Q2=A, Q3=C
  recorded in spec (FR-009 public resource; FR-005 per-run consent;
  FR-004 >1.0x margin) and risks noted in Assumptions. All checklist
  items now pass. Extension hooks: none (no .specify/extensions.yml).
  Ready for `/speckit.clarify` (optional) or `/speckit.plan`.
- Device precondition recorded from adb recon: Wi-Fi is currently off
  and the previously seen Wi-Fi network has no internet egress;
  SC-001/SC-002 runs require the user to join a known internet Wi-Fi.

```
`specs/001-network-probe/contracts/probe-run-report.md`:

```md
# Contract: Probe Run Report (exported JSON)

The shareable evidence artifact of a probe run (FR-006/FR-007).
Version 1. Human-readable text rendering is derived from this JSON;
it carries no fields that JSON lacks.

## Schema

```json
{
  "reportVersion": 1,
  "run": {
    "runId": "uuid",
    "startedAt": "2026-12-12T12:00:00Z",
    "finishedAt": "2026-12-12T12:01:30Z",
    "deviceModel": "25057PC09I",
    "osVersion": "16",
    "sdkInt": 36,
    "state": "COMPLETE",
    "estimatedCellularBytes": 104857600,
    "evidenceKind": "LOCAL_PATH",
    "verdict": { "outcome": "PASS", "reason": "combined 1.34x faster single path; distinct local interfaces wlan0/rmnet_data2" }
  },
  "networks": [
    {
      "networkHandle": 103,
      "transport": "CELLULAR",
      "transports": ["CELLULAR"],
      "internetCapable": true,
      "validated": true,
      "metered": false,
      "interfaceName": "rmnet_data2",
      "dnsServers": ["REDACTED"],
      "isVpn": false
    }
  ],
  "measurements": [
    {
      "mode": "ALONE",
      "transport": "CELLULAR",
      "networkHandle": 103,
      "localInterface": "rmnet_data2",
      "bytesTransferred": 52428800,
      "durationMs": 8200,
      "avgThroughputBps": 51118114,
      "status": "CAPPED_BYTES",
      "error": null
    }
  ],
  "endpoint": { "url": "https://speed.cloudflare.com/__down?bytes=…", "kind": "PUBLIC" }
}
```

## Rules

- `reportVersion` MUST be present; consumers ignore unknown fields.
- Every IP literal (dnsServers, any address fields) MUST be the
  string `"REDACTED"` in exports (FR-007). On-device raw files are
  not exports.
- `measurements` MUST contain one entry per attempted phase;
  unattempted phases appear as `status: "ERROR"` with `error`
  naming the cause (e.g. `"network absent"`), never omitted
  silently (data-model rules).
- `verdict.outcome` is one of `PASS` | `FAIL` | `INCONCLUSIVE`;
  `reason` is always present and human-readable (FR-004).
- `estimatedCellularBytes` is present on cancelled runs too
  (FR-005).
- Timestamps are ISO-8601 UTC. Throughput is bits/second average
  over the measurement window.

## Internal interface contract (Kotlin, plan-level)

Implemented by `:app` probe packages; signatures are the contract
tasks must keep stable (bodies are implementation-phase work):

- `NetworkInventory.snapshot(): List<NetworkSnapshotEntry>` -
  one-shot inventory of currently available networks (FR-001).
- `NetworkInventory.awaitTransport(Transport, timeoutMs): Network?` -
  returns a validated network for the transport or null on timeout;
  backed by `requestNetwork` for CELLULAR, callback cache for WIFI.
- `ProbeRunner.run(transportPlan, budgets, onProgress): ProbeRun` -
  executes alone + concurrent phases, honours cancellation via
  `Call.cancel()`, always unregisters callbacks/requests.
- `VerdictEvaluator.evaluate(run): Verdict` - pure function
  implementing data-model derivation rules; unit-tested (R10).
- `ReportExporter.toJson(run): String` / `toText(run): String` -
  export rendering with FR-007 redaction applied in one place.

```
`specs/001-network-probe/data-model.md`:

```md
# Data Model: 001-network-probe

Entities are from spec.md Key Entities. No database in this phase:
entities are in-memory during a run, then serialised to the run
report (`contracts/probe-run-report.md`). Field rules implement
FR-001..FR-010.

## ProbeRun

| Field | Type | Rules |
|---|---|---|
| `runId` | String (UUID) | Generated at start; unique per run |
| `startedAt` / `finishedAt` | Instant | `finishedAt` null while running |
| `deviceModel`, `osVersion`, `sdkInt` | String/Int | From Build props at start (FR-006) |
| `state` | Enum | `RUNNING` -> `COMPLETE` \| `CANCELLED` \| `ERROR`; terminal states immutable |
| `snapshot` | NetworkSnapshot | Inventory at start + appended change events (FR-001) |
| `measurements` | List\<PathMeasurement\> | Exactly: wifiAlone?, cellularAlone?, concurrentWifi?, concurrentCellular? - absent entries recorded with reason, never fabricated (FR-002) |
| `estimatedCellularBytes` | Long | Sum of cellular-alone + concurrent-cellular bytes, incl. cancelled runs (FR-005) |
| `verdict` | Verdict? | Null until terminal; exactly one per finished run (FR-004) |
| `evidenceKind` | Enum | `LOCAL_PATH` \| `EGRESS` \| `NONE` (FR-003, R7) |

State transitions: `RUNNING -(user cancel)-> CANCELLED`;
`RUNNING -(all phases attempted)-> COMPLETE` (verdict may still be
FAIL/INCONCLUSIVE); `RUNNING -(fatal error)-> ERROR` (verdict
INCONCLUSIVE with error reason, FR-008).

## NetworkSnapshot entry

| Field | Type | Rules |
|---|---|---|
| `networkHandle` | Long | `Network` identity for this run (local evidence, FR-003) |
| `transport` | Enum | `WIFI` \| `CELLULAR` \| `OTHER` (from capabilities; a network may transiently report several - first matching in WIFI, CELLULAR order, others listed in `transports`) |
| `internetCapable` | Boolean | `NET_CAPABILITY_INTERNET` present |
| `validated` | Boolean | `NET_CAPABILITY_VALIDATED` present at snapshot time; observed in callbacks, never requested (R4) |
| `metered` | Boolean | `!NOT_METERED` present; recorded for evidence only - cost decisions key off `transport == CELLULAR` (R4a) |
| `interfaceName` | String? | `LinkProperties.interfaceName`; null if unavailable |
| `dnsServers` | List\<String\> | Redacted in exports (FR-007) |
| `isVpn` | Boolean | `TRANSPORT_VPN` present - such paths are inventoried but never measured as Wi-Fi/cellular (edge case) |

Change events (network lost/gained/caps changed mid-run) append
timestamped entries; the run's measurements reference the snapshot
version they started under (edge case: mid-run drop).

## PathMeasurement

| Field | Type | Rules |
|---|---|---|
| `mode` | Enum | `ALONE` \| `CONCURRENT` |
| `transport` | Enum | `WIFI` \| `CELLULAR` |
| `networkHandle` | Long | Must differ between concurrent entries for a PASS (FR-003) |
| `localInterface` | String? | Interface the bound socket used (R7); null = evidence weakened, noted in verdict reason |
| `bytesTransferred` | Long | Counted by sink; capped at budget (R6) |
| `durationMs` | Long | Connect-complete to body-complete/cancel |
| `avgThroughputBps` | Long | `bytesTransferred * 8 * 1000 / durationMs`; 0 if duration 0 |
| `status` | Enum | `OK` \| `CAPPED_BYTES` \| `CAPPED_TIME` \| `CANCELLED` \| `ERROR` |
| `error` | String? | Required iff `status == ERROR` (FR-008) |

## Verdict derivation (FR-004, user decision Q3=C)

Inputs: snapshot, measurements, evidenceKind.

1. If either required transport is absent, not internet-capable, or
   not validated at its measurement time -> **FAIL**, reason names
   the transport/state (US2 scenarios 1-2).
2. Else if any required measurement is `ERROR`, or the resource
   capped both alone-paths at the same ceiling (resource-limited:
   alone throughput < 10% of that path's concurrent throughput is
   NOT used; resource saturation is inferred when alone and
   concurrent per-path throughput are equal within noise while
   combined does not exceed the faster alone path) -> **INCONCLUSIVE**
   with the resource/error reason (FR-008). Definition fixed here so
   tasks/tests implement one rule.
3. Else if concurrent entries share a `networkHandle`, or
   `evidenceKind == NONE` -> **FAIL** ("traffic did not split /
   no distinct-path evidence"), per SC-005.
4. Else if `combinedThroughput > max(aloneThroughput...)` (any
   amount, >1.0x, Q3=C) where combined = concurrent bytes /
   concurrent wall time -> **PASS**.
5. Else -> **FAIL** ("no additive gain").
6. `CANCELLED` runs: verdict INCONCLUSIVE, reason "cancelled by
   user" (US3 scenario 2) - partial measurements retained.

Combined throughput uses the concurrent phase's wall-clock window
(start of first concurrent call to end of last), so overlapping
paths are credited correctly.

## Validation rules (summary)

- No measurement entry exists without a user-started run (FR-005).
- Export serialisation redacts every IP literal (hash with a
  per-run salt prefix recorded only as `redacted`); unknown fields
  are omitted, never zero-filled (FR-007, contract).
- A run with `state == RUNNING` has no verdict; a terminal run
  always has exactly one verdict (FR-004).

```
`specs/001-network-probe/plan.md`:

```md
# Implementation Plan: Network Probe (Simultaneous Connectivity Verification)

**Branch**: `001-network-probe` | **Date**: 2026-12-12 | **Spec**: spec.md

**Input**: Feature specification from `/specs/001-network-probe/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command; its definition describes the execution workflow.

## Summary

Build a throwaway-but-evidence-grade Android diagnostic that answers
Constitution I's gate question on the reference POCO: can one app use
internet Wi-Fi and cellular *simultaneously* through distinct network
paths, and is the combined throughput additive? Technical approach
(research.md R1-R10): single-module Kotlin app, plain-Views UI,
OkHttp 5.5.1 with one client per `android.net.Network` (per-network
DNS + socket factory, isolated connection pools), network inventory
via `registerNetworkCallback`, cellular held by a scoped
`requestNetwork`, measurements against a public speed endpoint under
50 MB / 30 s per-phase budgets, verdict derived by a pure,
unit-tested evaluator, results exported as redacted JSON/text.
Explicitly out of scope: reusable `network-core` library, download
scheduler, VPN, foreground service (capability map order).

## Technical Context

**Language/Version**: Kotlin via AGP 9.5.3 built-in Kotlin (KGP
2.2.10); developed/tested on JDK 17.0.21 (research R1)

**Primary Dependencies**: OkHttp 5.5.1 (`com.squareup.okhttp3:okhttp`,
Maven Central only, provenance R3a); AndroidX Test (instrumented)
and JUnit 4 (JVM). No Compose, no Room in this phase.

**Storage**: App-specific files only - per-run JSON + text report
(contract in contracts/probe-run-report.md); no database (R8)

**Testing**: `./gradlew :app:testDebugUnitTest` (verdict/format),
`:app:connectedDebugAndroidTest` (inventory/binding, Assume-guarded),
`:app:lintDebug`; acceptance = quickstart.md SC-001..SC-005 runs on
the wired POCO

**Target Platform**: Android 16 / SDK 36 reference device;
app compileSdk/targetSdk 36, minSdk 26

**Project Type**: Single-module Android application (`:app`),
diagnostic/spike that evolves in place

**Performance Goals**: Full run (3 phases) < 5 min (SC-001);
per-phase caps 50 MB or 30 s (R6); verdict evaluation is O(measurements)

**Constraints**: Foreground Activity only (no FGS); never
`bindProcessToNetwork`; no device settings modified (FR-010);
cellular consent = per-run start with explicit warning, internal
byte caps regardless of the device's `NOT_METERED` flag (R4a/R6);
exports redact all IP literals (FR-007); callbacks/requests always
unregistered (R9)

**Scale/Scope**: 1 device, 1 screen, ~8 Kotlin files under
`dev.dualnet.probe`/`dev.dualnet.http`; no users, no accounts,
no network server of our own (FR-009 public endpoint)

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Pre-design check (2026-12-12):

- **I. Probe Before Product**: PASS - this feature *is* the probe;
  no scheduler work is planned before its verdict.
- **II. One Capability Per Spec**: PASS - module id `network-probe`,
  gated spec->plan->tasks; later modules deferred per capability map.
- **III. Per-Network Binding**: PASS - R3/R4 pin per-network OkHttp
  clients; `bindProcessToNetwork` explicitly forbidden in code review.
- **IV. Metered Data**: PASS with device-specific guard - consent is
  per-run start (user Q2=A); warnings/caps key off CELLULAR transport,
  not the (here misleading) NOT_METERED flag (R4a).
- **V. Direct-Origin First**: PASS - measurements go directly to a
  public origin endpoint; no DualNet relay; VPN/server untouched.
- **VI. Range-or-Fallback / Resume Integrity**: N/A by design -
  probe streams and discards counted bytes, assembles no file and
  resumes nothing; rule binds from `download-engine` onward.
- Technology constraints: PASS - Kotlin/SDK 36/JDK 17/Gradle wrapper;
  minimal permissions (INTERNET, ACCESS_NETWORK_STATE,
  CHANGE_NETWORK_STATE); no secrets; Plexo concepts not needed for
  probe mechanics beyond endpoint/measurement shape (R5).

Post-design re-check (Phase 1, 2026-12-12): all gates still pass -
research decisions R1-R10, data-model verdict rules, report contract
redaction, and quickstart device runs are consistent with the above;
no new gate debt introduced. No complexity-tracking entries needed.

## Project Structure

### Documentation (this feature)

```text
specs/001-network-probe/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/
│   └── probe-run-report.md   # Phase 1 output: exported report + internal interfaces
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
settings.gradle.kts
build.gradle.kts                     # AGP 9.5.3 (built-in Kotlin)
gradle.properties
gradle/libs.versions.toml            # pinned: OkHttp 5.5.1, JUnit 4.13.2, AndroidX Test
gradlew / gradlew.bat / gradle/wrapper/   # wrapper 9.6.0 (bootstrapped in tasks)
app/
├── build.gradle.kts                 # namespace/applicationId dev.dualnet, SDK 36/36/26
└── src/
    ├── main/
    │   ├── AndroidManifest.xml      # INTERNET, ACCESS_NETWORK_STATE, CHANGE_NETWORK_STATE
    │   ├── res/layout/activity_main.xml
    │   └── java/dev/dualnet/
    │       ├── MainActivity.kt          # Views UI: start/cancel, log, verdict, export
    │       ├── probe/
    │       │   ├── NetworkInventory.kt  # callbacks, snapshots, awaitTransport (FR-001)
    │       │   ├── ProbeRunner.kt       # alone/concurrent phases, budgets, cancel (FR-002/005)
    │       │   ├── ProbeRun.kt          # entities (data-model.md)
    │       │   ├── VerdictEvaluator.kt  # pure verdict rules (FR-004)
    │       │   └── ReportExporter.kt    # JSON/text + IP redaction (FR-006/007)
    │       └── http/
    │           ├── PerNetworkClientFactory.kt  # Dns + socketFactory per Network (R3/R7)
    │           └── CountingSink.kt             # streaming byte counter + cap (R6)
    ├── test/java/dev/dualnet/           # JVM: verdict, redaction, budget math
    └── androidTest/java/dev/dualnet/    # device: inventory, DNS, distinct interfaces
```

**Structure Decision**: Single `:app` module (probe scope). Package
boundaries `probe/` and `http/` are the extraction seams for future
`:core:network` / `:core:http` modules - dependencies flow
app -> probe -> http -> Android framework only. Application id
`dev.dualnet` is a plan-level call for this sideloaded diagnostic;
rename before any public release (recorded, not a spec change).

## Complexity Tracking

No Constitution violations. (Table intentionally empty per template
rule: fill only if violations must be justified.)

```
`specs/001-network-probe/quickstart.md`:

```md
# Quickstart: 001-network-probe validation runs

Runnable scenarios proving spec.md SC-001..SC-005 on the reference
device. Implementation details (file layout, pins) live in plan.md
and research.md; commands here assume the tasks phase has produced
the Gradle wrapper project.

## Prerequisites

- POCO 25057PC09I on wired adb: `adb devices -l` shows `device`
  state, transport `usb`. adb RSA authorisation expires weekly on
  this device - re-approve the prompt if the device shows
  `unauthorized`.
- **Wi-Fi joined to a network with working internet egress** and
  cellular data available. (Pre-spec observed state - Wi-Fi off,
  local-only residual Wi-Fi, cellular-only internet - is itself the
  SC-002a/b fixture, not a valid SC-001 setup.)
- Keep the probe Activity in foreground during runs; on HyperOS,
  lock the app in recents and set battery to "No restrictions" if a
  run is killed (recorded as an ERROR/incomplete run, per spec edge
  cases - that is data, not a test-harness bug).
- Endpoint precheck from the dev machine (pick/record candidate):
  `curl -sI 'https://speed.cloudflare.com/__down?bytes=1048576'`
  must return 200 with a body of the requested size; two parallel
  curls must both complete. If this fails, use the fallback
  candidate recorded in research R5 and note it in the run report.

## Build & install

```bash
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew :app:assembleDebug
./gradlew :app:installDebug        # approve "install via USB" on device if prompted
adb shell am start -n dev.dualnet/.MainActivity
adb logcat -s DualNetProbe         # optional live phase log
./gradlew :app:testDebugUnitTest :app:lintDebug
./gradlew :app:connectedDebugAndroidTest   # instrumented, device attached
```

## Scenario runs (each: start run from UI, wait for verdict, export report)

| # | Setup | Expected (spec) |
|---|---|---|
| SC-001 | Internet Wi-Fi + cellular both on | Alone + concurrent measurements complete; one verdict; total < 5 min |
| SC-002a | Wi-Fi off, cellular on | FAIL or INCONCLUSIVE naming missing Wi-Fi; no combined claim |
| SC-002b | Wi-Fi associated to a no-egress network (e.g. current residual wlan2 state) | Wi-Fi classified not-internet-capable, distinct from absent |
| SC-002c | Endpoint throttled/blocked (e.g. bogus endpoint temporarily configured in a debug build) | INCONCLUSIVE with resource error, no crash |
| SC-003 | Repeat SC-001 unchanged | Same verdict; combined throughput within 25% |
| SC-004 | Idle 60 s, then cancel a run at ~5 s | No traffic before start; transfer stops ≤3 s after cancel; cellular bytes shown |
| SC-005 | Inspect SC-002 reports | No PASS without distinct-path evidence (`evidenceKind` != NONE and concurrent handles differ) |

## Export check (FR-006/FR-007)

- Share/copy the report from the UI; confirm it contains verdict +
  reason, per-path bytes/throughput, both alone modes and the
  concurrent mode, and `estimatedCellularBytes`.
- Confirm no full IP address appears anywhere in the exported text
  (`dnsServers` redacted); interface names and network handles are
  expected and are not addresses.

## Troubleshooting

- `unauthorized` in `adb devices` -> approve RSA prompt on phone;
  the 7-day authorisation may have expired.
- Run killed mid-phase -> check HyperOS battery/autostart settings
  above; the partial run must survive as a CANCELLED/ERROR report.
- Cellular phase times out while Wi-Fi is default -> expected
  candidate cause is the cellular request not being held; the
  report's `onUnavailable` reason is the evidence to attach to the
  `network-core` spec, not a probe PASS/FAIL.
- INCONCLUSIVE on every run -> endpoint problem first (precheck
  above), link problem second; do not tune the PASS margin (>1.0x,
  user decision Q3=C) to force a PASS.

```
`specs/001-network-probe/research.md`:

```md
# Research: 001-network-probe

Consolidated from four subagent domains (device recon, Plexo source
deep-dive, Android API research via replacement agent, scaffold
research) plus main-agent verification. Gemini's original session was
rate-limited/cancelled and replaced; conclusions below are the
replacement's, cross-checked against the Plexo and scaffold reports
where they overlap.

## R1. Toolchain pins

- **Decision**: JDK 17; Gradle wrapper **9.6.0**; AGP **9.5.3** with
  built-in Kotlin (KGP 2.2.10, no `kotlin-android` plugin);
  compileSdk/targetSdk **36**; minSdk **26**.
- **Rationale**: AGP 9.5 documents Gradle 9.6.0 as its tested default
  and JDK 17 as minimum/default (local JDK is 17.0.21). minSdk 26 is
  the first level with the `requestNetwork(..., timeoutMs)` and
  Handler overloads that the probe needs, with no compat shims; all
  core per-network APIs exist since API 21.
- **Alternatives considered**: AGP 9.4.1 + Kotlin 2.5.0 + Compose
  plugin (the fully-supported Kotlin matrix) - rejected for the probe
  because plain Views need exactly one plugin (R2). If AGP 9.5
  built-in-Kotlin scaffolding misbehaves at build time, fallback is
  AGP 9.4.1 per the scaffold report; that fallback is a tasks-phase
  decision, not a silent swap.

## R2. Probe UI: plain Views

- **Decision**: Single `Activity` with a scrollable log `TextView`, a
  start button (label warns the run may use cellular data), a cancel
  button, and verdict/throughput views. Probe core is UI-agnostic.
- **Rationale**: ~40 lines, no Compose BOM/plugin/matrix risk;
  throwaway diagnostic UI. Later download UI can adopt Compose
  without touching network code (Constitution structure decision).
- **Alternatives considered**: Jetpack Compose - rejected for Phase 1
  (extra plugin pushes Kotlin outside its tested AGP range under
  AGP 9.5); deferred to `download-app`.

## R3. HTTP stack and per-network clients

- **Decision**: **OkHttp 5.5.1** (`com.squareup.okhttp3:okhttp`,
  Maven Central only — see R3a), one `OkHttpClient` per `Network`:
  custom `Dns` delegating to `network.getAllByName(host)`,
  `socketFactory(network.socketFactory)`, `Proxy.NO_PROXY`, fresh
  `ConnectionPool` per client (no cross-network socket reuse).
  `Call.cancel()` provides prompt cancellation (FR-005).
- **Rationale**: `HttpURLConnection`'s process-global keep-alive pool
  can reuse a socket created on another network, undermining path
  attribution (FR-003). Per-network clients make binding explicit
  and auditable; `bindProcessToNetwork` is process-wide and MUST NOT
  be used (Constitution III).
- **Alternatives considered**: `Network.openConnection(url)` with
  `Connection: close` - workable for a throwaway probe but discarded
  as the engine must evolve this code in `network-core`.

### R3a. OkHttp provenance (resolves scaffold flag)

- **Decision**: Pin 5.5.1 from Maven Central.
- **Rationale**: Maven Central metadata for
  `com.squareup.okhttp3:okhttp` lists 5.5.1 as `latest`/`release`
  (2026-10-22) in unbroken lineage from 4.12.0; the 5.5.1 POM
  declares developer "Square, Inc.", Apache-2.0, and Gradle-metadata
  publishing. The `lysine-dev` SCM URL in that POM is the project's
  current upstream home (square.github.io retired), not a fork of
  the artifact. Gradle MUST resolve only from `google()` +
  `mavenCentral()`.
- **Alternatives considered**: 4.12.0 (last pre-5) - no advantage;
  5.5.1 is the release line.

## R4. Network discovery and cellular pinning

- **Decision**: Inventory via `registerNetworkCallback` with
  `NetworkRequest.Builder().addCapability(INTERNET)
  .addTransportType(WIFI).addTransportType(CELLULAR)` (transports
  are OR-ed; one request matches both). Test
  `NET_CAPABILITY_VALIDATED` inside `onCapabilitiesChanged` - it is
  mutable and MUST NOT be put in a request. Metered classification =
  absence of `NET_CAPABILITY_NOT_METERED` (there is no
  `NET_CAPABILITY_METERED`), with the caveat in R4a. To keep
  cellular up while Wi-Fi is default, issue a separate
  `requestNetwork(TRANSPORT_CELLULAR ...)` with the API-26 timeout
  overload during cellular-involving phases, log
  `onAvailable/onLost/onUnavailable`, and `unregisterNetworkCallback`
  at phase end. Manifest permission `CHANGE_NETWORK_STATE`
  (normal protection level) plus `ACCESS_NETWORK_STATE` and
  `INTERNET`. No location permission.
- **Rationale**: Official docs: while a cellular request is
  outstanding the platform maintains the best matching network even
  when another network is default; a network matching no request may
  be disconnected at any time. Timeout overload auto-releases.
- **Alternatives considered**: Playback of `dumpsys connectivity`
  only - rejected; it cannot prove app-level simultaneity
  (Constitution I requires measurement on the device paths the app
  itself uses).

### R4a. This device's cellular reports NOT_METERED

- **Decision**: The start-run warning and cellular accounting MUST
  key off transport == CELLULAR, not off the metered flag.
- **Rationale**: Device recon shows the Jio NR path carrying
  `NOT_METERED` on this plan. Relying on the flag would silently
  hide cellular use (FR-005). Flag is still recorded in the
  snapshot for evidence.

## R5. Test resource (public, per FR-009 decision Q1=B)

- **Decision**: Primary candidate is Cloudflare's purpose-built
  speed endpoint `https://speed.cloudflare.com/__down?bytes=N`,
  verified at implementation start (tasks phase owns the checks):
  HTTPS, returns at least N bytes, tolerates concurrent requests
  from two paths, no auth. Fallback candidates: public proof files
  with Range support (e.g. OVH proof file) if `__down` blocks or
  throttles. Final endpoint + bytes behaviour are recorded in the
  implementation's verification notes; swapping candidate under
  these criteria is not a spec change.
- **Rationale**: `__down?bytes=N` caps bytes per request (cellular
  cost control, R6) with no Range requirement for throughput
  measurement; each path streams and discards (counting sink, no
  file storage - Constitution VI file-assembly rules belong to
  `download-engine`, not this probe).
- **Alternatives considered**: Self-hosted server (rejected by user
  Q1=B); public static file via Range segments (fallback only -
  unknown Range/throttle behaviour, and per-range attribution to a
  server we cannot log is unavailable anyway, FR-003 local-evidence
  path applies).

## R6. Measurement budgets (cost + time caps)

- **Decision**: Each alone phase and each concurrent path is capped
  at **50 MB or 30 s, whichever first** (counting sink stops the
  call at the byte cap); a full run is Wi-Fi-alone + cellular-alone
  + concurrent, so worst-case cellular spend is ~100 MB and total
  run time < 5 min (SC-001). Caps are shown on the start button/
  warning text before the user starts (FR-005).
- **Rationale**: Bounds cost despite the `NOT_METERED` flag (R4a)
  and bounds duration on slow paths; 50 MB is enough for a stable
  average on LTE/5G and Wi-Fi.
- **Alternatives considered**: Fixed-duration-only (10 s) - rejected:
  on a fast 5G path a duration-capped run still transfers unbounded
  bytes; byte cap is the cost control.

## R7. Attribution evidence (FR-003)

- **Decision**: Wrap each network's `socketFactory` to record, per
  connection, the bound `Network`, and after connect the socket's
  local address; map local address -> interface via that network's
  `LinkProperties`. Evidence kind reported as `local-path` (public
  resource gives us no server-side source log). Exports hash/redact
  addresses (FR-007); on-device raw report file may contain them.
- **Rationale**: FR-003 accepts local path identifiers where egress
  evidence is unavailable - the expected case under Q1=B.
- **Alternatives considered**: Server-side source-IP logging -
  unavailable without a self-hosted endpoint (rejected Q1=B).

## R8. Storage and export

- **Decision**: No database. Each run writes JSON (contract in
  `contracts/probe-run-report.md`) + a human-readable text rendering
  to app-specific storage (`getExternalFilesDir`); UI offers
  copy/share of the text report. Logcat tag `DualNetProbe` mirrors
  phase transitions for adb capture.
- **Rationale**: Probe is a spike; files are the evidence artifact
  Constitution I requires. Room/persistence belongs to
  `download-engine` resume design.
- **Alternatives considered**: Room DB - rejected (YAGNI for probe).

## R9. Permissions and lifecycle

- **Decision**: Manifest: `INTERNET`, `ACCESS_NETWORK_STATE`,
  `CHANGE_NETWORK_STATE` only. No foreground service (probe runs
  while its Activity is foreground; FGS `dataSync` rules -
  API 34+ permission, 6 h/day cap at target 35+ - are deferred to
  `download-app`). Callbacks/requests registered in `onStart`/
  phase scope and always unregistered in `finally`/`onStop`.
- **Rationale**: Least privilege (Constitution); an FGS for a
  foreground diagnostic adds Play-declaration surface for no gain.
- **Alternatives considered**: FGS dataSync - deferred per above.

## R10. Testing

- **Decision**: JUnit 4 (JVM) for verdict derivation, report
  formatting/redaction, budget/cap math (pure Kotlin, no Android
  types). AndroidX Test instrumented: inventory sees default
  network; per-network DNS resolves; two bound clients report
  distinct local interfaces when both transports are up
  (`Assume` skips when a transport is absent). Lint on. Manual
  SC-001..SC-005 runs per `quickstart.md` are the acceptance
  evidence for this spec.
- **Rationale**: Verdict logic is the correctness core and must be
  unit-testable without a device; simultaneity itself is only
  provable on device (Constitution I).

## Endpoint verification addendum (2026-12-12, T004)

- Primary: `https://speed.cloudflare.com/__down?bytes=N`
- Host-side curl: single request -> HTTP 200, exactly 1,048,576
  bytes downloaded; two parallel requests -> both HTTP 200, exact
  byte counts. No auth. Meets R5 criteria; selected as primary.
- Fallback (only if device runs show blocking/throttling):
  public Range-capable proof file (e.g. OVH) per R5.
- Note: host-side success does not prove device-path behaviour;
  SC-001 device run is the evidence (Constitution I).

```
`specs/001-network-probe/spec.md`:

```md
# Feature Specification: Network Probe (Simultaneous Connectivity Verification)

**Feature Branch**: `001-network-probe`

**Created**: 2026-12-12

**Status**: Draft

**Input**: User description: "Phase 1 of DualNet: first verify simultaneous
Wi-Fi + cellular network access on the POCO M7 Plus (25057PC09I, wired adb),
before building the Plexo-inspired bonded download scheduler. DualNet is a
native Android app that will split downloads across Wi-Fi and cellular."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Verify simultaneous internet on both networks (Priority: P1)

As the device owner/developer, I want to run a measurement that uses Wi-Fi
and cellular at the same time, so that I know whether the bonded-download
design is viable on this specific phone before any scheduler is built.

**Why this priority**: Every later capability (network core, download
engine) depends on this one fact about the reference device. If it is
false, building the scheduler first would waste the whole effort.

**Independent Test**: Connect the phone to a known internet-working Wi-Fi
with cellular data available, start one probe run, and receive a report
showing Wi-Fi alone, cellular alone, and combined throughput, plus a
clear verdict.

**Acceptance Scenarios**:

1. **Given** internet-capable Wi-Fi and validated cellular are both
   available, **When** I start a probe run, **Then** each network is
   measured on its own and both are measured concurrently, and the
   report shows per-network and combined throughput.
2. **Given** a completed combined measurement, **When** the report is
   produced, **Then** it states a verdict of PASS, FAIL, or INCONCLUSIVE
   with the reason, rather than leaving me to interpret raw numbers.
3. **Given** the same conditions on a second run, **When** I repeat the
   probe, **Then** I get the same verdict, so the result is repeatable
   evidence and not a one-off accident.

---

### User Story 2 - Understand why simultaneity fails, when it fails (Priority: P2)

As the device owner/developer, when simultaneous use does not work I want
the report to tell me which link in the chain failed, so I can fix the
actual cause (no internet Wi-Fi, cellular dropped, traffic not actually
split, or test resource too slow) instead of guessing.

**Why this priority**: A bare FAIL wastes a debugging cycle. The likely
failure modes on this phone are distinguishable and each has a different
remedy.

**Independent Test**: Run the probe (a) with Wi-Fi off, (b) on a Wi-Fi
network with no internet egress, and (c) against a deliberately slow or
single-path test resource. Each run must name its failure reason.

**Acceptance Scenarios**:

1. **Given** only one internet-capable network present, **When** I run
   the probe, **Then** the verdict is FAIL or INCONCLUSIVE naming the
   missing network, and no combined measurement is claimed.
2. **Given** a Wi-Fi association with no internet reachability, **When**
   I run the probe, **Then** that network is reported as not
   internet-capable - distinct from "Wi-Fi absent".
3. **Given** both networks present but the test resource cannot deliver
   more than one path's worth of data, **When** I run the probe, **Then**
   the verdict is INCONCLUSIVE (measurement invalid), not FAIL.

---

### User Story 3 - Probe only with my consent, and stoppable (Priority: P3)

As the device owner, I want probe traffic - especially cellular traffic,
which may cost money - to happen only when I explicitly start a run, to
see how much cellular data a run used, and to stop a run immediately.

**Why this priority**: The probe is a developer tool run by the owner,
but silently spending metered data would violate the project principle
that metered data is the user's money (Constitution IV), and the same
rule must hold by design from the first build.

**Independent Test**: With the probe idle, observe that no probe traffic
occurs; start a run, then cancel it, and confirm the run stops promptly
and the report (or cancellation notice) shows the cellular bytes used so
far.

**Acceptance Scenarios**:

1. **Given** the probe has never been started, **When** time passes,
   **Then** zero probe traffic is generated on any network.
2. **Given** a run in progress, **When** I cancel it, **Then** all
   measurement activity stops promptly and partial results are kept
   and labelled as cancelled/incomplete.
3. **Given** a finished or cancelled run that used cellular, **When**
   I view the report, **Then** the estimated cellular bytes for that
   run are shown.

---

### Edge Cases

- What happens when Wi-Fi is associated but has no internet egress (the
  state observed on this device before this spec: a residual Wi-Fi
  network with no internet capability, route, or DNS)? The network must
  be classified not-internet-capable, not treated as a valid Wi-Fi path.
- What happens when cellular is present only for voice/IMS and has no
  internet capability? It must not be counted as an internet path.
- What happens when a network disappears or changes mid-run (Wi-Fi drop,
  handover)? The run must record the change, mark affected measurements,
  and not silently credit the combined result.
- What happens when the test resource is slow, throttles concurrent
  requests, or cannot serve concurrent paths? Verdict INCONCLUSIVE.
- What happens with an active VPN or private-DNS configuration that
  reroutes traffic? Such paths must be identified as such, never
  silently counted as direct Wi-Fi/cellular paths.
- What happens if the OS kills background work during a run (battery
  saver / OEM task killer)? The partial run must be recoverable as data:
  what was measured, until when, and why it stopped.
- What happens on IPv6-only or NAT/CGNAT paths where the two networks
  cannot be distinguished by egress address alone? Attribution must fall
  back to per-path local evidence, and the report must say which kind
  of evidence was used.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST inventory every network currently available
  on the device at run start, recording for each: transport type
  (Wi-Fi/cellular/other), whether it is internet-capable and validated,
  whether it is metered, and a stable local identifier for the path.
- **FR-002**: The system MUST measure throughput (bytes over time) for
  Wi-Fi alone, cellular alone, and Wi-Fi and cellular concurrently,
  against the same test resource, recording bytes, duration, and
  errors per path.
- **FR-003**: The system MUST attribute every measurement to exactly one
  network path and MUST provide evidence that concurrent measurements
  used distinct paths (distinct egress as observed by the test
  resource, or distinct local path identifiers where egress evidence
  is unavailable), stating which kind of evidence was used.
- **FR-004**: The system MUST produce exactly one verdict per run -
  PASS (distinct paths used concurrently AND combined throughput
  exceeds the faster single path by any amount, i.e. >1.0x),
  FAIL (a required path is absent, not internet-capable, dropped, or
  traffic did not split), or INCONCLUSIVE (the measurement itself was
  invalid, e.g. test resource saturated) - always with a stated reason.
- **FR-005**: The system MUST NOT generate any probe traffic before an
  explicit user action starts a run, MUST allow cancelling a run at
  any time, and MUST report estimated cellular bytes consumed by each
  run, finished or cancelled. Per-run explicit start is the required
  consent for cellular use: the start action must make clear that the
  run may use cellular data, and no separate opt-in toggle or per-run
  data budget is required.
- **FR-006**: The system MUST save each run's full results (timestamp,
  device model and OS version, network inventory, per-path and combined
  measurements, errors, cancellation state, verdict and reason) in a
  form I can copy or share for attaching to project records.
- **FR-007**: Exported/shared reports MUST NOT contain the device's full
  IP addresses, credentials, or any secret; egress evidence must be
  represented in redacted or hashed form.
- **FR-008**: The system MUST handle a missing, slow, non-concurrent-
  capable, or erroring test resource as INCONCLUSIVE with the error
  recorded - never as a crash and never as PASS/FAIL.
- **FR-009**: The system MUST measure against a public large-file test
  resource that is not controlled by us (no self-hosting). Because its
  throttling, concurrency, and range behaviour are unknown, runs
  limited by the resource MUST be classified INCONCLUSIVE (FR-008),
  and distinct-path evidence will typically rest on per-path local
  identifiers rather than server-side source logging (FR-003).
- **FR-010**: The system MUST NOT change any device network settings
  (Wi-Fi, mobile data, private DNS, VPN) as a side effect of probing;
  it observes and measures only, apart from requesting that a network
  be brought up if absent - and even then only as part of a
  user-started run.

### Key Entities

- **ProbeRun**: One user-started measurement session. Attributes:
  timestamp, device model/OS version, state (running/cancelled/
  complete/error), final verdict + reason, estimated cellular bytes.
- **NetworkSnapshot**: The inventory taken at run start (and any
  mid-run change). Attributes per entry: transport, internet-capable/
  validated flags, metered flag, local path identifier, interface.
- **PathMeasurement**: One path's result within a run. Attributes:
  network reference, mode (alone/concurrent), bytes transferred,
  duration, average throughput, status/error, egress-evidence kind.
- **Verdict**: PASS / FAIL / INCONCLUSIVE plus a human-readable reason
  naming the failed requirement (missing path, no internet egress,
  no split, resource saturated, cancelled, ...).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: On the reference device with internet Wi-Fi and cellular
  both present, one user-started run completes alone + concurrent
  measurements and emits a verdict within 5 minutes of starting.
- **SC-002**: The three forced-failure runs (Wi-Fi off; Wi-Fi without
  internet egress; saturated test resource) each produce their correct
  distinct outcome (FAIL-missing, FAIL-no-egress, INCONCLUSIVE) with
  the reason named - 3 of 3 distinguished correctly.
- **SC-003**: Two consecutive runs under unchanged conditions produce
  the same verdict, and their combined-throughput figures agree within
  25% of each other.
- **SC-004**: Zero probe traffic is observable before the user starts a
  run, and cancelling a running probe stops further transfers within
  3 seconds.
- **SC-005**: A PASS verdict is issued only when distinct-path evidence
  (FR-003) is present; a run lacking such evidence can never PASS -
  verifiable by inspecting the report of each forced scenario in SC-002.

## Assumptions

- Reference device is the wired-adb POCO 25057PC09I (Android 16,
  HyperOS V816); probe evidence from any other device or emulator does
  not satisfy this spec (Constitution I).
- The user provides, at measurement time, a Wi-Fi network with working
  internet egress and a cellular subscription with data the user is
  willing to spend on tests. (Observed pre-spec state: Wi-Fi off, a
  residual local-only Wi-Fi network, cellular is the only validated
  internet path - that state yields a FAIL/inconclusive run by design,
  per User Story 2.)
- The probe is a developer diagnostic for the device owner, not a
  shipped user feature; its interface optimises for readable evidence,
  not polish.
- Clarification decisions recorded 2026-12-12: test resource is a
  public large-file resource, not self-hosted (FR-009); per-run
  explicit start is sufficient cellular consent (FR-005); PASS margin
  is any amount above 1.0x (FR-004). Acknowledged risks: the public
  resource's unknown limits may force INCONCLUSIVE verdicts and
  weaken egress evidence, and the >1.0x margin alone does not prove
  magnitude - distinct-path evidence (FR-003/SC-005) and repeatability
  (SC-003) are the guards against a noise-only PASS.
- Out of scope for this spec (later capabilities in the capability
  map): `network-core` as a reusable library, the bonded download
  scheduler/engine, any download-manager UI, and VPN bonding/server.

```
`specs/001-network-probe/tasks.md`:

```md
# Tasks: Network Probe (Simultaneous Connectivity Verification)

**Input**: Design documents from `/specs/001-network-probe/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Included - plan.md/research.md R10 explicitly require JVM unit tests (verdict, redaction, budgets) written before implementation, instrumented tests, lint, and quickstart device runs as acceptance evidence. Test tasks precede their implementation tasks and MUST fail first.

**Organization**: Tasks grouped by user story (spec.md priorities P1 > P2 > P3). Each story is independently testable via quickstart.md scenarios. Do NOT commit unless the user explicitly asks (repo AGENTS.md overrides template default).

**Format**: `[ID] [P?] [Story] Description with exact file path`

## Path Conventions

Single Android module per plan.md: Gradle root files at repo root,
app sources under `app/src/{main,test,androidTest}/java/dev/dualnet/`.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Buildable skeleton + verified test endpoint

- [X] T001 Bootstrap Gradle wrapper 9.6.0 (no system Gradle): run cached `gradle-9.4.1` binary `wrapper --gradle-version 9.6.0 --distribution-type bin` per quickstart.md; verify `./gradlew --version` reports Gradle 9.6.0 on JDK 17 (`gradlew`, `gradle/wrapper/*`)
- [X] T002 Create Gradle project skeleton with pinned versions per research.md R1/R3a: `settings.gradle.kts`, `build.gradle.kts` (AGP 9.5.3, built-in Kotlin - apply NO `kotlin-android` plugin), `gradle.properties`, `gradle/libs.versions.toml` (OkHttp 5.5.1 from `mavenCentral()` only, JUnit 4.13.2, AndroidX Test), `app/build.gradle.kts` (namespace/applicationId `dev.dualnet`, compileSdk/targetSdk 36, minSdk 26); verify `./gradlew :app:assembleDebug` runs (placeholder sources allowed at this step only)
- [X] T003 [P] Create `app/src/main/AndroidManifest.xml` (permissions INTERNET, ACCESS_NETWORK_STATE, CHANGE_NETWORK_STATE per research.md R9; MainActivity exported launcher) and `app/src/main/res/layout/activity_main.xml` (start/cancel buttons, log TextView, verdict view)
- [X] T004 Verify public test endpoint before coding the runner: curl prechecks from quickstart.md (single + 2 parallel `bytes=` requests); record chosen primary + fallback endpoint and observed behaviour as an "Endpoint verification" addendum in `specs/001-network-probe/research.md` (research.md R5 criteria - swapping candidate under those criteria is not a spec change)

**Checkpoint**: `./gradlew :app:assembleDebug` succeeds; endpoint choice recorded.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Entities and HTTP transport primitives every story needs.
No user-story work begins until this phase is complete.

- [X] T005 Create probe entities in `app/src/main/java/dev/dualnet/probe/ProbeRun.kt` per data-model.md: `ProbeRun.state` (RUNNING->COMPLETE|CANCELLED|ERROR, terminal immutable), `ProbeRun.verdict` (null while RUNNING, exactly one when terminal), `ProbeRun.estimatedCellularBytes`, `ProbeRun.evidenceKind`, `NetworkSnapshotEntry.internetCapable`/`validated`/`metered`/`isVpn`, `PathMeasurement.status`/`bytesTransferred`/`durationMs`/`avgThroughputBps`/`networkHandle`/`localInterface`, `Verdict.outcome`/`reason`
- [X] T006 [P] Implement `app/src/main/java/dev/dualnet/http/PerNetworkClientFactory.kt` (per-`Network` OkHttp client: Dns via `network.getAllByName`, `socketFactory` wrapper recording bound network + local interface after connect per research.md R7, `Proxy.NO_PROXY`, isolated `ConnectionPool`; never `bindProcessToNetwork`) and `app/src/main/java/dev/dualnet/http/CountingSink.kt` (streaming byte counter enforcing per-call byte cap, no file storage, research.md R6)

**Checkpoint**: Entities + per-network HTTP primitives compile and are unit-consistent with data-model.md fields.

---

## Phase 3: User Story 1 - Verify simultaneous internet on both networks (Priority: P1) 🎯 MVP

**Goal**: One user-started run measures Wi-Fi alone, cellular alone, and both concurrently, and emits PASS/FAIL/INCONCLUSIVE with distinct-path evidence (FR-001..FR-004, FR-006..FR-009).

**Independent Test**: quickstart.md SC-001 on reference device with internet Wi-Fi + cellular present, plus SC-005 evidence inspection. Precondition: Wi-Fi joined to a known internet network (device recon showed Wi-Fi off/local-only before this spec).

### Tests for User Story 1

- [X] T007 [P] [US1] Write failing JVM tests in `app/src/test/java/dev/dualnet/probe/VerdictEvaluatorTest.kt` for data-model.md PASS/FAIL-split/FAIL-no-gain derivations, citing `ProbeRun.verdict`, `PathMeasurement.networkHandle`, `PathMeasurement.avgThroughputBps`; confirm FAIL-before-implementation
- [X] T008 [P] [US1] Write failing JVM tests in `app/src/test/java/dev/dualnet/probe/ReportExporterTest.kt` for contracts/probe-run-report.md: schema fields, `dnsServers`/IP redaction (FR-007), unattempted-phase entries present; confirm FAIL-before-implementation

### Implementation for User Story 1

- [X] T009 [US1] Implement `app/src/main/java/dev/dualnet/probe/NetworkInventory.kt`: `registerNetworkCallback` (INTERNET + WIFI/CELLULAR transports), `VALIDATED` observed in `onCapabilitiesChanged` never requested, metered = absence of `NOT_METERED` (data-model.md `NetworkSnapshotEntry.metered`), VPN paths flagged via `NetworkSnapshotEntry.isVpn` and never selected, `awaitTransport` with scoped cellular `requestNetwork` (API-26 timeout overload) per research.md R4; always unregister
- [X] T010 [US1] Implement pure `app/src/main/java/dev/dualnet/probe/VerdictEvaluator.kt` per data-model.md derivation rules 1-6 (missing/not-capable -> FAIL; resource/error -> INCONCLUSIVE; shared handle or `evidenceKind == NONE` -> FAIL; combined >1.0x -> PASS), satisfying T007
- [X] T011 [US1] Implement `app/src/main/java/dev/dualnet/probe/ProbeRunner.kt`: alone Wi-Fi, alone cellular, concurrent phases using T006 clients + T004 endpoint, budgets 50 MB/30 s per phase/path (research.md R6), cellular request held only during cellular phases, `Call.cancel()` support, per-path `PathMeasurement` fill-in incl. `ProbeRun.estimatedCellularBytes`
- [X] T012 [US1] Implement `app/src/main/java/dev/dualnet/probe/ReportExporter.kt`: JSON per contracts/probe-run-report.md + derived text rendering, single-point IP redaction satisfying T008; save to app-specific files dir
- [X] T013 [US1] Wire `app/src/main/java/dev/dualnet/MainActivity.kt`: start button labelled/warned that the run may use cellular data (FR-005), cancel button, live log + per-path/verdict display, share/copy export action; callbacks lifecycle-safe (research.md R9)

**Checkpoint**: US1 functional independently - SC-001 device run produces verdict + exported report with distinct-path evidence; unit tests T007/T008 green.

---

## Phase 4: User Story 2 - Understand why simultaneity fails, when it fails (Priority: P2)

**Goal**: Every non-PASS outcome names its failed link distinctly: path absent, Wi-Fi without egress, traffic not split, resource saturated/erroring, cancelled (FR-004 reasons, FR-008, spec edge cases).

**Independent Test**: quickstart.md SC-002a (Wi-Fi off), SC-002b (no-egress Wi-Fi), SC-002c (saturated/blocked endpoint) - three distinct outcomes with named reasons.

### Tests for User Story 2

- [X] T014 [P] [US2] Write failing JVM tests in `app/src/test/java/dev/dualnet/probe/VerdictEvaluatorFailureTest.kt` for each data-model.md failure/inconclusive reason (missing transport, not internet-capable, not validated, mid-run drop, resource saturation, cancelled), citing `Verdict.reason` and `NetworkSnapshotEntry.internetCapable`/`validated`; confirm FAIL-before-implementation
- [X] T015 [P] [US2] Write instrumented tests in `app/src/androidTest/java/dev/dualnet/probe/NetworkInventoryTest.kt`: inventory contains default network, per-network DNS resolves via factory, two bound clients yield distinct `localInterface` values when both transports up (`Assume` skip when transport absent)

### Implementation for User Story 2

- [X] T016 [US2] Extend `VerdictEvaluator.kt` + `ProbeRun.kt` snapshot change-events so every data-model.md derivation branch emits its distinct `Verdict.reason`, and mid-run network loss marks affected `PathMeasurement.status` instead of crediting combined results; satisfying T014
- [ ] T017 [US2] Execute quickstart.md SC-002a/SC-002b/SC-002c device runs on the wired POCO; save exported reports to `specs/001-network-probe/verification/sc002a.json`, `sc002b.json`, `sc002c.json` (text renders alongside as `.txt`); record outcome-per-scenario in `specs/001-network-probe/verification-summary.md`

**Checkpoint**: US1 + US2 both work; each forced-failure scenario distinguished correctly (SC-002).

---

## Phase 5: User Story 3 - Probe only with my consent, and stoppable (Priority: P3)

**Goal**: Zero traffic before explicit start, prompt cancellation, cellular accounting visible on finished and cancelled runs (FR-005).

**Independent Test**: quickstart.md SC-004 - idle observation (no traffic), cancel at ~5 s into a run (transfer stops <=3 s), partial report shows cellular bytes so far.

### Tests for User Story 3

- [X] T018 [P] [US3] Write failing JVM tests in `app/src/test/java/dev/dualnet/probe/ProbeAccountingTest.kt` for budget/cancel accounting: `ProbeRun.estimatedCellularBytes` includes cancelled-run cellular bytes, byte-cap stops counting sink at cap (research.md R6), no measurement entries exist before start; confirm FAIL-before-implementation

### Implementation for User Story 3

- [X] T019 [US3] Harden `ProbeRunner.kt` + `MainActivity.kt` consent/cancel paths: start action surfaces cellular warning + per-run caps before scope begins, cancel propagates to all in-flight `Call`s within budget, cancelled run persists partial measurements labelled CANCELLED with verdict INCONCLUSIVE/"cancelled by user" (data-model.md rule 6); satisfying T018
- [X] T020 [US3] Execute quickstart.md SC-004 device verification (idle 60 s no-traffic observation + mid-run cancel latency + cellular-bytes display); save evidence exports to `specs/001-network-probe/verification/sc004.json` (+`.txt`) and note timings in `verification-summary.md`

**Checkpoint**: All three stories independently functional; SC-004 verified.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Full-suite verification and handover evidence

- [ ] T021 Run full gates: `./gradlew :app:testDebugUnitTest :app:lintDebug :app:connectedDebugAndroidTest`; fix failures in owning files (no test deletions/weakening without recorded reason in `verification-summary.md`)
- [ ] T022 Run quickstart.md SC-001 and SC-003 end-to-end on the wired POCO (internet Wi-Fi precondition); save exports to `specs/001-network-probe/verification/sc001.json`, `sc003.json` (+`.txt`) and append verdict summary (both runs' combined throughputs + agreement %) to `specs/001-network-probe/verification-summary.md`
- [X] T023 [P] Write `README.md` at repo root: DualNet one-liner (capability map order), build/install/run commands (JDK 17, wrapper, wired-adb POCO precondition), probe limitations (throwaway diagnostic, public endpoint)
- [X] T024 [P] Verify export hygiene: grep exported reports in `specs/001-network-probe/verification/` for unredacted IP literals and any secret-shaped strings; record result in `verification-summary.md` (FR-007)

**Checkpoint**: SC-001..SC-005 evidence complete; spec acceptance demonstrable from `verification/` + `verification-summary.md`.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - start immediately. T004 (endpoint) blocks T011 only.
- **Foundational (Phase 2)**: Depends on Setup. BLOCKS all user stories.
- **User Stories (Phase 3-5)**: Depend on Foundational. Priority order US1 -> US2 -> US3; US2/US3 extend US1 components (`VerdictEvaluator`, `ProbeRunner`) so sequential-by-priority is the realistic staffing even though each story is independently testable.
- **Polish (Phase 6)**: Depends on all stories.

### User Story Dependencies

- **US1 (P1)**: After Foundational. No dependency on US2/US3.
- **US2 (P2)**: After US1 (extends evaluator + inventory). Independently testable via SC-002 fixtures.
- **US3 (P3)**: After US1 (extends runner/UI). Independently testable via SC-004.

### Within Each User Story

Tests first and failing (T007/T008, T014/T015, T018) -> models/entities -> services -> UI/wiring -> device verification.

### Parallel Opportunities

- T003 with T002's Gradle files (different files)
- T006 alongside T005 (different packages)
- T007 + T008 together; T014 + T015 together; T023 + T024 together
- Cross-story parallelism is limited: US2/US3 edit US1 files, so run sequentially unless different engineers own disjoint files

## Parallel Example: User Story 1

```bash
# Launch together (different files, both must fail before implementation):
Task: "T007 VerdictEvaluatorTest in app/src/test/java/dev/dualnet/probe/VerdictEvaluatorTest.kt"
Task: "T008 ReportExporterTest in app/src/test/java/dev/dualnet/probe/ReportExporterTest.kt"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 Setup -> 2. Phase 2 Foundational -> 3. Phase 3 US1
4. **STOP and VALIDATE**: SC-001 device run + T007/T008 green. MVP proves/disproves simultaneity - the Constitution I gate - before US2/US3 polish.

### Incremental Delivery

1. Setup + Foundational -> foundation ready
2. US1 -> MVP evidence (verdict on happy path)
3. US2 -> failure diagnosis complete (SC-002 evidence)
4. US3 -> consent/cancel hardening (SC-004 evidence)
5. Polish -> SC-003 repeatability + full gates, handover summary

### Notes

- [P] = different files, no dependencies on incomplete tasks
- [Story] labels map to spec.md US1/US2/US3; Setup/Foundational/Polish have none
- Every constrained field from data-model.md is cited in its implementing task (T005/T009/T010/T011/T014/T016/T018/T019)
- Stop at each checkpoint; record device evidence under `specs/001-network-probe/verification/`
- Do not commit/push unless the user asks; do not weaken tests to pass gates

```
`specs/001-network-probe/verification-summary.md`:

```md
# Verification Summary: 001-network-probe

Evidence recorded by implementation runs (quickstart.md scenarios).
Exports live in `verification/` alongside this file.

## Device preconditions observed

- Reference device POCO 25057PC09I (`spring`), Android 16/SDK 36,
  HyperOS V816, wired adb serial 154e234e.
- Wi-Fi radio state at recon: OFF; residual local-only Wi-Fi network
  with no INTERNET capability/route/DNS. Cellular (Jio NR) is the
  only validated internet path in that state.
- Consequence: SC-001/SC-003 (internet Wi-Fi + cellular) require the
  user to join a known internet Wi-Fi first. Runs attempted without
  it are SC-002 fixtures, not failures of the probe.

## Scenario outcomes

| Scenario | Outcome | Evidence |
|---|---|---|
| SC-001 combined on internet Wi-Fi + cellular | BLOCKED — precondition (internet Wi-Fi) not present | — |
| SC-002a Wi-Fi off | DONE (variant): Wi-Fi radio off, but residual `wlan2` agent still enumerated, so verdict was FAIL "WIFI present but not internet-capable" (not "absent" — pure-absent variant not isolated). Cellular alone: 52,428,800 B in 2,513 ms (~167 Mbps, rmnet_data2). Concurrent phase correctly skipped (peer absent). | verification/sc002a.* |
| SC-002b Wi-Fi without egress | DONE in effect: the residual wlan2 (internet=false, validated=true, no DNS/route) produced the distinct not-internet-capable FAIL, separate from absent. A user-joined no-egress AP run would strengthen this; not redone. | verification/sc002a.* |
| SC-002c saturated/blocked endpoint | BLOCKED — endpoint is hard-coded; needs debug override or network-level block | unit: VerdictEvaluatorFailureTest error case |
| SC-003 repeatability | BLOCKED — same precondition as SC-001 | — |
| SC-004 idle + cancel latency | DONE: 60 s idle = 0 DualNetProbe log lines (no traffic); cancel during Wi-Fi acquire -> verdict log 2.2 s after cancel tap (<= 3 s); cancelled report retained, cellular bytes = 0 (cancelled before cellular phase) | verification/sc004.* |
| SC-005 no PASS without distinct-path evidence | Unit-verified (VerdictEvaluatorTest shared-handle case); device FAIL reports contain no PASS | verification/*.json |

## Gate results

- Unit tests: PASS — 20 tests, 0 failures (VerdictEvaluator 4,
  VerdictEvaluatorFailure 5, ReportExporter 3, ProbeAccounting 3,
  SpeedFormat 5)
- Mobile Plexo UI (post-spec redesign): graphite panel, teal Wi-Fi /
  amber cellular, combine-diagram hero, adaptive speed units
  (B/s -> KB/s -> MB/s -> GB/s), Download/Networks/Settings tabs.
  Verified live on device incl. a full run rendering 127.3 MB/s
  cellular-alone with FAIL verdict banner. Screenshots:
  verification/ui-download.png, ui-networks.png, ui-settings.png,
  ui-after-run.png. Probe logic unchanged beneath the UI.
- Instrumented: NOT RUN — 0 tests executed. Root cause found during
  release signing: HyperOS auto-cancels USB installs while the device
  is LOCKED (`INSTALL_FAILED_USER_RESTRICTED`); installs succeed only
  in the immediate unlocked window (proven twice with the signed
  release APK). Even unlocked + stay-awake, the *test* APK install
  remained restricted (likely also needs Developer options ->
  "USB debugging (Security settings)"). Unblock: enable both
  toggles, unlock phone, rerun
  `./gradlew :app:connectedDebugAndroidTest` promptly. Tests assemble
  (`assembleDebugAndroidTest` succeeds); T015 test code exists.
  Manual device runs above cover the same inventory/binding paths.
- Lint: PASS — `./gradlew :app:lintDebug` BUILD SUCCESSFUL
  (report: app/build/reports/lint-results-debug.html)
- Export hygiene (FR-007): PASS — zero IPv4/IPv6 literals in
  verification/*.json|txt; JSON dnsServers redacted (T024 scan)

## Deviations from plan/tasks

- compileSdk 37 (targetSdk 36): okhttp-android 5.5.1 AAR requires
  compile against API 37+; local SDK provides android-37.0.
- Wrapper bootstrapped in a temp project: AGP 9.5.3 refuses to
  configure under Gradle 9.4.1 (requires >= 9.6.0), so the 9.4.1
  binary could not run `wrapper` inside this repo directly.
- Analyze B1: verdict rule 2 (resource saturation) implemented
  narrowly as ERROR -> INCONCLUSIVE; no saturation tolerance was
  defined, so none was invented.
- Analyze C1: private-DNS server name captured in snapshot/export
  (`NetworkSnapshotEntry.privateDnsServerName`).
- Analyze C2: per-phase checkpoint exports written during a run
  (partial data survives process death after each phase; in-flight
  phase data is not checkpointed).
- T014/T018 tests were written after the corresponding US1
  implementation already existed in `VerdictEvaluator`/`ProbeRun`;
  they serve as regression tests (recorded here for honesty).

```
`specs/001-network-probe/verification/device-reports-backup/reports/probe-4bf61d7a-de0f-4542-a27d-c3cb40bf49bc.json`:

```json
{
  "reportVersion": 1,
  "run": {
    "runId": "4bf61d7a-de0f-4542-a27d-c3cb40bf49bc",
    "startedAt": "2026-12-12T08:26:04.510Z",
    "finishedAt": "2026-12-12T08:26:37.935Z",
    "deviceModel": "25057PC09I",
    "osVersion": "16",
    "sdkInt": 36,
    "state": "COMPLETE",
    "estimatedCellularBytes": 52428800,
    "evidenceKind": "LOCAL_PATH",
    "verdict": {"outcome": "FAIL", "reason": "WIFI present but not internet-capable"}
  },
  "networks": [
    {"networkHandle": 441492361229, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": false, "validated": true, "metered": false, "interfaceName": "rmnet_data3", "dnsServers": ["REDACTED"], "privateDns": null, "isVpn": false},
    {"networkHandle": 462967197709, "transport": "WIFI", "transports": ["WIFI"], "internetCapable": false, "validated": true, "metered": false, "interfaceName": "wlan2", "dnsServers": [], "privateDns": null, "isVpn": false},
    {"networkHandle": 445787328525, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": true, "validated": true, "metered": true, "interfaceName": "rmnet_data2", "dnsServers": ["REDACTED", "REDACTED"], "privateDns": "dns.adguard.com", "isVpn": false}
  ],
  "measurements": [
    {"mode": "ALONE", "transport": "WIFI", "networkHandle": -1, "localInterface": null, "bytesTransferred": 0, "durationMs": 0, "avgThroughputBps": 0, "status": "ERROR", "error": "WIFI absent or not validated within 15000ms"},
    {"mode": "ALONE", "transport": "CELLULAR", "networkHandle": 445787328525, "localInterface": "rmnet_data2", "bytesTransferred": 52428800, "durationMs": 3295, "avgThroughputBps": 127292989, "status": "OK", "error": null},
    {"mode": "CONCURRENT", "transport": "WIFI", "networkHandle": -1, "localInterface": null, "bytesTransferred": 0, "durationMs": 0, "avgThroughputBps": 0, "status": "ERROR", "error": "concurrent peer absent"},
    {"mode": "CONCURRENT", "transport": "CELLULAR", "networkHandle": -1, "localInterface": null, "bytesTransferred": 0, "durationMs": 0, "avgThroughputBps": 0, "status": "ERROR", "error": "concurrent peer absent"}
  ]
  ,"endpoint": {"url": "https://speed.cloudflare.com/__down?bytes=52428800", "kind": "PUBLIC"}
}

```
`specs/001-network-probe/verification/device-reports-backup/reports/probe-4bf61d7a-de0f-4542-a27d-c3cb40bf49bc.txt`:

```txt
DualNet probe run 4bf61d7a-de0f-4542-a27d-c3cb40bf49bc
Device: 25057PC09I Android 16 (SDK 36)
Started: 2026-12-12T08:26:04.510Z  State: COMPLETE
Estimated cellular bytes: 52428800
Verdict: FAIL - WIFI present but not internet-capable
Evidence: LOCAL_PATH
Networks:
  CELLULAR handle=441492361229 iface=rmnet_data3 internet=false validated=true metered=false vpn=false privateDns=none
  WIFI handle=462967197709 iface=wlan2 internet=false validated=true metered=false vpn=false privateDns=none
  CELLULAR handle=445787328525 iface=rmnet_data2 internet=true validated=true metered=true vpn=false privateDns=dns.adguard.com
Measurements:
  ALONE WIFI handle=-1 iface=? bytes=0 durationMs=0 avg=0 B/s status=ERROR error=WIFI absent or not validated within 15000ms
  ALONE CELLULAR handle=445787328525 iface=rmnet_data2 bytes=52428800 durationMs=3295 avg=127.3 MB/s status=OK
  CONCURRENT WIFI handle=-1 iface=? bytes=0 durationMs=0 avg=0 B/s status=ERROR error=concurrent peer absent
  CONCURRENT CELLULAR handle=-1 iface=? bytes=0 durationMs=0 avg=0 B/s status=ERROR error=concurrent peer absent

```
`specs/001-network-probe/verification/device-reports-backup/reports/probe-5dd99893-aca3-4abb-8b09-0a54b03b26c3.json`:

```json
{
  "reportVersion": 1,
  "run": {
    "runId": "5dd99893-aca3-4abb-8b09-0a54b03b26c3",
    "startedAt": "2026-12-12T08:09:35.602Z",
    "finishedAt": "2026-12-12T08:10:37.525Z",
    "deviceModel": "25057PC09I",
    "osVersion": "16",
    "sdkInt": 36,
    "state": "COMPLETE",
    "estimatedCellularBytes": 104857600,
    "evidenceKind": "LOCAL_PATH",
    "verdict": {"outcome": "FAIL", "reason": "CELLULAR present but not internet-capable"}
  },
  "networks": [
    {"networkHandle": 441492361229, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": false, "validated": true, "metered": false, "interfaceName": "rmnet_data3", "dnsServers": ["REDACTED"], "privateDns": null, "isVpn": false},
    {"networkHandle": 445787328525, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": true, "validated": true, "metered": true, "interfaceName": "rmnet_data2", "dnsServers": ["REDACTED", "REDACTED"], "privateDns": "dns.adguard.com", "isVpn": false},
    {"networkHandle": 458672230413, "transport": "WIFI", "transports": ["WIFI"], "internetCapable": true, "validated": true, "metered": true, "interfaceName": "wlan0", "dnsServers": ["REDACTED", "REDACTED"], "privateDns": "dns.adguard.com", "isVpn": false}
  ],
  "measurements": [
    {"mode": "ALONE", "transport": "WIFI", "networkHandle": 458672230413, "localInterface": "wlan0", "bytesTransferred": 43074624, "durationMs": 30006, "avgThroughputBps": 11484269, "status": "CAPPED_TIME", "error": null},
    {"mode": "ALONE", "transport": "CELLULAR", "networkHandle": 445787328525, "localInterface": "rmnet_data2", "bytesTransferred": 52428800, "durationMs": 1827, "avgThroughputBps": 229573289, "status": "OK", "error": null},
    {"mode": "CONCURRENT", "transport": "WIFI", "networkHandle": 458672230413, "localInterface": "wlan0", "bytesTransferred": 50474509, "durationMs": 30022, "avgThroughputBps": 13450005, "status": "CAPPED_TIME", "error": null},
    {"mode": "CONCURRENT", "transport": "CELLULAR", "networkHandle": 445787328525, "localInterface": "rmnet_data2", "bytesTransferred": 52428800, "durationMs": 1647, "avgThroughputBps": 254663266, "status": "OK", "error": null}
  ]
  ,"endpoint": {"url": "https://speed.cloudflare.com/__down?bytes=52428800", "kind": "PUBLIC"}
}

```
`specs/001-network-probe/verification/device-reports-backup/reports/probe-5dd99893-aca3-4abb-8b09-0a54b03b26c3.txt`:

```txt
DualNet probe run 5dd99893-aca3-4abb-8b09-0a54b03b26c3
Device: 25057PC09I Android 16 (SDK 36)
Started: 2026-12-12T08:09:35.602Z  State: COMPLETE
Estimated cellular bytes: 104857600
Verdict: FAIL - CELLULAR present but not internet-capable
Evidence: LOCAL_PATH
Networks:
  CELLULAR handle=441492361229 iface=rmnet_data3 internet=false validated=true metered=false vpn=false privateDns=none
  CELLULAR handle=445787328525 iface=rmnet_data2 internet=true validated=true metered=true vpn=false privateDns=dns.adguard.com
  WIFI handle=458672230413 iface=wlan0 internet=true validated=true metered=true vpn=false privateDns=dns.adguard.com
Measurements:
  ALONE WIFI handle=458672230413 iface=wlan0 bytes=43074624 durationMs=30006 avg=11484269bps status=CAPPED_TIME
  ALONE CELLULAR handle=445787328525 iface=rmnet_data2 bytes=52428800 durationMs=1827 avg=229573289bps status=OK
  CONCURRENT WIFI handle=458672230413 iface=wlan0 bytes=50474509 durationMs=30022 avg=13450005bps status=CAPPED_TIME
  CONCURRENT CELLULAR handle=445787328525 iface=rmnet_data2 bytes=52428800 durationMs=1647 avg=254663266bps status=OK

```
`specs/001-network-probe/verification/device-reports-backup/reports/probe-9316e3a9-68ec-4533-ac1c-06c85b27b4fb.json`:

```json
{
  "reportVersion": 1,
  "run": {
    "runId": "9316e3a9-68ec-4533-ac1c-06c85b27b4fb",
    "startedAt": "2026-12-12T08:11:25.483Z",
    "finishedAt": "2026-12-12T08:12:22.731Z",
    "deviceModel": "25057PC09I",
    "osVersion": "16",
    "sdkInt": 36,
    "state": "COMPLETE",
    "estimatedCellularBytes": 104857600,
    "evidenceKind": "LOCAL_PATH",
    "verdict": {"outcome": "FAIL", "reason": "CELLULAR present but not internet-capable"}
  },
  "networks": [
    {"networkHandle": 441492361229, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": false, "validated": true, "metered": false, "interfaceName": "rmnet_data3", "dnsServers": ["REDACTED"], "privateDns": null, "isVpn": false},
    {"networkHandle": 445787328525, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": true, "validated": true, "metered": true, "interfaceName": "rmnet_data2", "dnsServers": ["REDACTED", "REDACTED"], "privateDns": "dns.adguard.com", "isVpn": false},
    {"networkHandle": 458672230413, "transport": "WIFI", "transports": ["WIFI"], "internetCapable": true, "validated": true, "metered": true, "interfaceName": "wlan0", "dnsServers": ["REDACTED", "REDACTED"], "privateDns": "dns.adguard.com", "isVpn": false}
  ],
  "measurements": [
    {"mode": "ALONE", "transport": "WIFI", "networkHandle": 458672230413, "localInterface": "wlan0", "bytesTransferred": 52428800, "durationMs": 24149, "avgThroughputBps": 17368437, "status": "OK", "error": null},
    {"mode": "ALONE", "transport": "CELLULAR", "networkHandle": 445787328525, "localInterface": "rmnet_data2", "bytesTransferred": 52428800, "durationMs": 3045, "avgThroughputBps": 137743973, "status": "OK", "error": null},
    {"mode": "CONCURRENT", "transport": "WIFI", "networkHandle": 458672230413, "localInterface": "wlan0", "bytesTransferred": 51566789, "durationMs": 30004, "avgThroughputBps": 13749310, "status": "CAPPED_TIME", "error": null},
    {"mode": "CONCURRENT", "transport": "CELLULAR", "networkHandle": 445787328525, "localInterface": "rmnet_data2", "bytesTransferred": 52428800, "durationMs": 2222, "avgThroughputBps": 188762556, "status": "OK", "error": null}
  ]
  ,"endpoint": {"url": "https://speed.cloudflare.com/__down?bytes=52428800", "kind": "PUBLIC"}
}

```
`specs/001-network-probe/verification/device-reports-backup/reports/probe-9316e3a9-68ec-4533-ac1c-06c85b27b4fb.txt`:

```txt
DualNet probe run 9316e3a9-68ec-4533-ac1c-06c85b27b4fb
Device: 25057PC09I Android 16 (SDK 36)
Started: 2026-12-12T08:11:25.483Z  State: COMPLETE
Estimated cellular bytes: 104857600
Verdict: FAIL - CELLULAR present but not internet-capable
Evidence: LOCAL_PATH
Networks:
  CELLULAR handle=441492361229 iface=rmnet_data3 internet=false validated=true metered=false vpn=false privateDns=none
  CELLULAR handle=445787328525 iface=rmnet_data2 internet=true validated=true metered=true vpn=false privateDns=dns.adguard.com
  WIFI handle=458672230413 iface=wlan0 internet=true validated=true metered=true vpn=false privateDns=dns.adguard.com
Measurements:
  ALONE WIFI handle=458672230413 iface=wlan0 bytes=52428800 durationMs=24149 avg=17368437bps status=OK
  ALONE CELLULAR handle=445787328525 iface=rmnet_data2 bytes=52428800 durationMs=3045 avg=137743973bps status=OK
  CONCURRENT WIFI handle=458672230413 iface=wlan0 bytes=51566789 durationMs=30004 avg=13749310bps status=CAPPED_TIME
  CONCURRENT CELLULAR handle=445787328525 iface=rmnet_data2 bytes=52428800 durationMs=2222 avg=188762556bps status=OK

```
`specs/001-network-probe/verification/device-reports-backup/reports/probe-c752f2b9-a9fa-4eda-ac75-f048eadeceea.json`:

```json
{
  "reportVersion": 1,
  "run": {
    "runId": "c752f2b9-a9fa-4eda-ac75-f048eadeceea",
    "startedAt": "2026-12-12T08:07:57.384Z",
    "finishedAt": "2026-12-12T08:08:42.511Z",
    "deviceModel": "25057PC09I",
    "osVersion": "16",
    "sdkInt": 36,
    "state": "COMPLETE",
    "estimatedCellularBytes": 104857600,
    "evidenceKind": "LOCAL_PATH",
    "verdict": {"outcome": "FAIL", "reason": "CELLULAR present but not internet-capable"}
  },
  "networks": [
    {"networkHandle": 441492361229, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": false, "validated": true, "metered": false, "interfaceName": "rmnet_data3", "dnsServers": ["REDACTED"], "privateDns": null, "isVpn": false},
    {"networkHandle": 445787328525, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": true, "validated": true, "metered": true, "interfaceName": "rmnet_data2", "dnsServers": ["REDACTED", "REDACTED"], "privateDns": "dns.adguard.com", "isVpn": false},
    {"networkHandle": 458672230413, "transport": "WIFI", "transports": ["WIFI"], "internetCapable": true, "validated": true, "metered": true, "interfaceName": "wlan0", "dnsServers": ["REDACTED", "REDACTED"], "privateDns": "dns.adguard.com", "isVpn": false}
  ],
  "measurements": [
    {"mode": "ALONE", "transport": "WIFI", "networkHandle": 458672230413, "localInterface": "wlan0", "bytesTransferred": 52428800, "durationMs": 24731, "avgThroughputBps": 16959702, "status": "OK", "error": null},
    {"mode": "ALONE", "transport": "CELLULAR", "networkHandle": 445787328525, "localInterface": "rmnet_data2", "bytesTransferred": 52428800, "durationMs": 3285, "avgThroughputBps": 127680487, "status": "OK", "error": null},
    {"mode": "CONCURRENT", "transport": "WIFI", "networkHandle": 458672230413, "localInterface": "wlan0", "bytesTransferred": 52428800, "durationMs": 17048, "avgThroughputBps": 24602909, "status": "OK", "error": null},
    {"mode": "CONCURRENT", "transport": "CELLULAR", "networkHandle": 445787328525, "localInterface": "rmnet_data2", "bytesTransferred": 52428800, "durationMs": 2907, "avgThroughputBps": 144282903, "status": "OK", "error": null}
  ]
  ,"endpoint": {"url": "https://speed.cloudflare.com/__down?bytes=52428800", "kind": "PUBLIC"}
}

```
`specs/001-network-probe/verification/device-reports-backup/reports/probe-c752f2b9-a9fa-4eda-ac75-f048eadeceea.txt`:

```txt
DualNet probe run c752f2b9-a9fa-4eda-ac75-f048eadeceea
Device: 25057PC09I Android 16 (SDK 36)
Started: 2026-12-12T08:07:57.384Z  State: COMPLETE
Estimated cellular bytes: 104857600
Verdict: FAIL - CELLULAR present but not internet-capable
Evidence: LOCAL_PATH
Networks:
  CELLULAR handle=441492361229 iface=rmnet_data3 internet=false validated=true metered=false vpn=false privateDns=none
  CELLULAR handle=445787328525 iface=rmnet_data2 internet=true validated=true metered=true vpn=false privateDns=dns.adguard.com
  WIFI handle=458672230413 iface=wlan0 internet=true validated=true metered=true vpn=false privateDns=dns.adguard.com
Measurements:
  ALONE WIFI handle=458672230413 iface=wlan0 bytes=52428800 durationMs=24731 avg=16959702bps status=OK
  ALONE CELLULAR handle=445787328525 iface=rmnet_data2 bytes=52428800 durationMs=3285 avg=127680487bps status=OK
  CONCURRENT WIFI handle=458672230413 iface=wlan0 bytes=52428800 durationMs=17048 avg=24602909bps status=OK
  CONCURRENT CELLULAR handle=445787328525 iface=rmnet_data2 bytes=52428800 durationMs=2907 avg=144282903bps status=OK

```
`specs/001-network-probe/verification/device-reports-backup/reports/probe-e479f070-69ae-45dc-90d9-b449971f2875.json`:

```json
{
  "reportVersion": 1,
  "run": {
    "runId": "e479f070-69ae-45dc-90d9-b449971f2875",
    "startedAt": "2026-12-12T08:07:32.742Z",
    "finishedAt": "2026-12-12T08:07:55.232Z",
    "deviceModel": "25057PC09I",
    "osVersion": "16",
    "sdkInt": 36,
    "state": "CANCELLED",
    "estimatedCellularBytes": 0,
    "evidenceKind": "LOCAL_PATH",
    "verdict": {"outcome": "INCONCLUSIVE", "reason": "cancelled by user; partial measurements retained"}
  },
  "networks": [
    {"networkHandle": 441492361229, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": false, "validated": true, "metered": false, "interfaceName": "rmnet_data3", "dnsServers": ["REDACTED"], "privateDns": null, "isVpn": false},
    {"networkHandle": 450082295821, "transport": "WIFI", "transports": ["WIFI"], "internetCapable": false, "validated": true, "metered": false, "interfaceName": "wlan2", "dnsServers": [], "privateDns": null, "isVpn": false},
    {"networkHandle": 445787328525, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": true, "validated": true, "metered": true, "interfaceName": "rmnet_data2", "dnsServers": ["REDACTED", "REDACTED"], "privateDns": "dns.adguard.com", "isVpn": false},
    {"networkHandle": 458672230413, "transport": "WIFI", "transports": ["WIFI"], "internetCapable": true, "validated": true, "metered": true, "interfaceName": "wlan0", "dnsServers": ["REDACTED", "REDACTED"], "privateDns": "dns.adguard.com", "isVpn": false}
  ],
  "measurements": [
    {"mode": "ALONE", "transport": "WIFI", "networkHandle": 458672230413, "localInterface": "wlan0", "bytesTransferred": 11145409, "durationMs": 13004, "avgThroughputBps": 6856603, "status": "CANCELLED", "error": null}
  ]
  ,"endpoint": {"url": "https://speed.cloudflare.com/__down?bytes=52428800", "kind": "PUBLIC"}
}

```
`specs/001-network-probe/verification/device-reports-backup/reports/probe-e479f070-69ae-45dc-90d9-b449971f2875.txt`:

```txt
DualNet probe run e479f070-69ae-45dc-90d9-b449971f2875
Device: 25057PC09I Android 16 (SDK 36)
Started: 2026-12-12T08:07:32.742Z  State: CANCELLED
Estimated cellular bytes: 0
Verdict: INCONCLUSIVE - cancelled by user; partial measurements retained
Evidence: LOCAL_PATH
Networks:
  CELLULAR handle=441492361229 iface=rmnet_data3 internet=false validated=true metered=false vpn=false privateDns=none
  WIFI handle=450082295821 iface=wlan2 internet=false validated=true metered=false vpn=false privateDns=none
  CELLULAR handle=445787328525 iface=rmnet_data2 internet=true validated=true metered=true vpn=false privateDns=dns.adguard.com
  WIFI handle=458672230413 iface=wlan0 internet=true validated=true metered=true vpn=false privateDns=dns.adguard.com
Measurements:
  ALONE WIFI handle=458672230413 iface=wlan0 bytes=11145409 durationMs=13004 avg=6856603bps status=CANCELLED

```
`specs/001-network-probe/verification/sc002a.json`:

```json
{
  "reportVersion": 1,
  "run": {
    "runId": "883468db-dc95-4c5b-839c-b46c4387a38d",
    "startedAt": "2026-12-12T07:55:16.867Z",
    "finishedAt": "2026-12-12T07:55:49.539Z",
    "deviceModel": "25057PC09I",
    "osVersion": "16",
    "sdkInt": 36,
    "state": "COMPLETE",
    "estimatedCellularBytes": 52428800,
    "evidenceKind": "LOCAL_PATH",
    "verdict": {"outcome": "FAIL", "reason": "WIFI present but not internet-capable"}
  },
  "networks": [
    {"networkHandle": 441492361229, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": false, "validated": true, "metered": false, "interfaceName": "rmnet_data3", "dnsServers": ["REDACTED"], "privateDns": null, "isVpn": false},
    {"networkHandle": 450082295821, "transport": "WIFI", "transports": ["WIFI"], "internetCapable": false, "validated": true, "metered": false, "interfaceName": "wlan2", "dnsServers": [], "privateDns": null, "isVpn": false},
    {"networkHandle": 445787328525, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": true, "validated": true, "metered": true, "interfaceName": "rmnet_data2", "dnsServers": ["REDACTED", "REDACTED"], "privateDns": "dns.adguard.com", "isVpn": false}
  ],
  "measurements": [
    {"mode": "ALONE", "transport": "WIFI", "networkHandle": -1, "localInterface": null, "bytesTransferred": 0, "durationMs": 0, "avgThroughputBps": 0, "status": "ERROR", "error": "WIFI absent or not validated within 15000ms"},
    {"mode": "ALONE", "transport": "CELLULAR", "networkHandle": 445787328525, "localInterface": "rmnet_data2", "bytesTransferred": 52428800, "durationMs": 2513, "avgThroughputBps": 166904257, "status": "OK", "error": null},
    {"mode": "CONCURRENT", "transport": "WIFI", "networkHandle": -1, "localInterface": null, "bytesTransferred": 0, "durationMs": 0, "avgThroughputBps": 0, "status": "ERROR", "error": "concurrent peer absent"},
    {"mode": "CONCURRENT", "transport": "CELLULAR", "networkHandle": -1, "localInterface": null, "bytesTransferred": 0, "durationMs": 0, "avgThroughputBps": 0, "status": "ERROR", "error": "concurrent peer absent"}
  ]
  ,"endpoint": {"url": "https://speed.cloudflare.com/__down?bytes=52428800", "kind": "PUBLIC"}
}

```
`specs/001-network-probe/verification/sc002a.txt`:

```txt
DualNet probe run 883468db-dc95-4c5b-839c-b46c4387a38d
Device: 25057PC09I Android 16 (SDK 36)
Started: 2026-12-12T07:55:16.867Z  State: COMPLETE
Estimated cellular bytes: 52428800
Verdict: FAIL - WIFI present but not internet-capable
Evidence: LOCAL_PATH
Networks:
  CELLULAR handle=441492361229 iface=rmnet_data3 internet=false validated=true metered=false vpn=false privateDns=none
  WIFI handle=450082295821 iface=wlan2 internet=false validated=true metered=false vpn=false privateDns=none
  CELLULAR handle=445787328525 iface=rmnet_data2 internet=true validated=true metered=true vpn=false privateDns=dns.adguard.com
Measurements:
  ALONE WIFI handle=-1 iface=? bytes=0 durationMs=0 avg=0bps status=ERROR error=WIFI absent or not validated within 15000ms
  ALONE CELLULAR handle=445787328525 iface=rmnet_data2 bytes=52428800 durationMs=2513 avg=166904257bps status=OK
  CONCURRENT WIFI handle=-1 iface=? bytes=0 durationMs=0 avg=0bps status=ERROR error=concurrent peer absent
  CONCURRENT CELLULAR handle=-1 iface=? bytes=0 durationMs=0 avg=0bps status=ERROR error=concurrent peer absent

```
`specs/001-network-probe/verification/sc004.json`:

```json
{
  "reportVersion": 1,
  "run": {
    "runId": "49fda5f1-faf3-4049-8fae-dc86f6de4021",
    "startedAt": "2026-12-12T07:55:02.923Z",
    "finishedAt": "2026-12-12T07:55:12.056Z",
    "deviceModel": "25057PC09I",
    "osVersion": "16",
    "sdkInt": 36,
    "state": "CANCELLED",
    "estimatedCellularBytes": 0,
    "evidenceKind": "LOCAL_PATH",
    "verdict": {"outcome": "INCONCLUSIVE", "reason": "cancelled by user; partial measurements retained"}
  },
  "networks": [
    {"networkHandle": 441492361229, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": false, "validated": true, "metered": false, "interfaceName": "rmnet_data3", "dnsServers": ["REDACTED"], "privateDns": null, "isVpn": false},
    {"networkHandle": 450082295821, "transport": "WIFI", "transports": ["WIFI"], "internetCapable": false, "validated": true, "metered": false, "interfaceName": "wlan2", "dnsServers": [], "privateDns": null, "isVpn": false},
    {"networkHandle": 445787328525, "transport": "CELLULAR", "transports": ["CELLULAR"], "internetCapable": true, "validated": true, "metered": true, "interfaceName": "rmnet_data2", "dnsServers": ["REDACTED", "REDACTED"], "privateDns": "dns.adguard.com", "isVpn": false}
  ],
  "measurements": [
    {"mode": "ALONE", "transport": "WIFI", "networkHandle": -1, "localInterface": null, "bytesTransferred": 0, "durationMs": 0, "avgThroughputBps": 0, "status": "ERROR", "error": "WIFI absent or not validated within 15000ms"}
  ]
  ,"endpoint": {"url": "https://speed.cloudflare.com/__down?bytes=52428800", "kind": "PUBLIC"}
}

```
`specs/001-network-probe/verification/sc004.txt`:

```txt
DualNet probe run 49fda5f1-faf3-4049-8fae-dc86f6de4021
Device: 25057PC09I Android 16 (SDK 36)
Started: 2026-12-12T07:55:02.923Z  State: CANCELLED
Estimated cellular bytes: 0
Verdict: INCONCLUSIVE - cancelled by user; partial measurements retained
Evidence: LOCAL_PATH
Networks:
  CELLULAR handle=441492361229 iface=rmnet_data3 internet=false validated=true metered=false vpn=false privateDns=none
  WIFI handle=450082295821 iface=wlan2 internet=false validated=true metered=false vpn=false privateDns=none
  CELLULAR handle=445787328525 iface=rmnet_data2 internet=true validated=true metered=true vpn=false privateDns=dns.adguard.com
Measurements:
  ALONE WIFI handle=-1 iface=? bytes=0 durationMs=0 avg=0bps status=ERROR error=WIFI absent or not validated within 15000ms

```
`specs/002-network-core/checklists/requirements.md`:

```md
# Specification Quality Checklist: Network Core

**Purpose**: Validate specification completeness and quality before proceeding to planning
**Created**: 2026-12-12
**Feature**: specs/002-network-core/spec.md

## Content Quality

- [x] No implementation details (languages, frameworks, APIs)
  - Note: spec names consumer-visible outcomes (snapshot facts,
    hold/release semantics, binding guarantees). Library/API choices
    from the design doc (coroutines, OkHttp) are plan-phase content.
- [x] Focused on user value and business needs
- [x] Written for non-technical stakeholders
  - Audience here is the app's own future modules; stories are
    written as consumer capabilities with observable tests.
- [x] All mandatory sections completed

## Requirement Completeness

- [x] No [NEEDS CLARIFICATION] markers remain
- [x] Requirements are testable and unambiguous
- [x] Success criteria are measurable
- [x] Success criteria are technology-agnostic (no implementation details)
- [x] All acceptance scenarios are defined
- [x] Edge cases are identified
- [x] Scope is clearly bounded
- [x] Dependencies and assumptions identified

## Feature Readiness

- [x] All functional requirements have clear acceptance criteria
- [x] User scenarios cover primary flows
- [x] Feature meets measurable outcomes defined in Success Criteria
  - By construction; device verification runs are implementation-phase
    evidence (SC-001/SC-002/SC-004), as in 001.
- [x] No implementation details leak into specification

## Notes

- Validation iteration 1 (2026-12-12): all items pass. No
  clarifications remain — the design doc (approved 2026-12-12)
  already decided coroutines/StateFlow, extraction-not-rewrite,
  and the SC-001 gate for 003.
- Extension hooks: none (no .specify/extensions.yml).
- Next: human approval of this spec, then /speckit.plan.

```
`specs/002-network-core/contracts/network-registry.md`:

```md
# Contract: Network Registry + Per-Network HTTP (002)

Internal API contract consumers (probe now, download-engine next)
compile against. Signatures are fixed by this plan; bodies are
implementation-phase work.

## NetworkRegistry (`dev.dualnet.core.network`)

```kotlin
class NetworkRegistry(context: Context) : Closeable {
    /** Live, conflated, deduplicated snapshot stream (FR-004). */
    val networks: StateFlow<List<NetworkSnapshotEntry>>

    /** Synchronous current snapshot; never blocks, never throws. */
    fun snapshot(): List<NetworkSnapshotEntry>

    /**
     * Return a held validated+internet network for [transport], or
     * null on timeout. Cancellation of the calling coroutine cancels
     * the wait and unregisters the temporary request (FR-002).
     * Fast path: already-validated network -> no-op-release hold.
     */
    suspend fun awaitValidated(
        transport: Transport,
        timeoutMs: Long,
    ): HeldNetwork?

    /** (InetAddress) -> owning interface name on [network], or null. */
    fun interfaceResolver(network: Network): (InetAddress) -> String?

    /** Unregister the system callback; idempotent. */
    override fun close()
}

class HeldNetwork(val network: Network) : Closeable {
    /** Idempotent: unregisters the owned request exactly once (FR-003). */
    override fun close()
}
```

Rules:
- `Transport.OTHER` acquisition returns null immediately.
- VPN-tunnel networks are never returned by `awaitValidated`.
- `close()` on the registry does not force-close outstanding holds;
  holders own their releases.

## Pure mapping (`dev.dualnet.core.network`, JVM-testable)

```kotlin
// Primary transport + flags derivation from primitive facts (FR-008).
fun snapshotEntryFromFacts(
    handle: Long,
    hasWifi: Boolean,
    hasCellular: Boolean,
    isVpn: Boolean,
    internetCapable: Boolean,
    validated: Boolean,
    notMetered: Boolean,
    interfaceName: String?,
    dnsServers: List<String>,
    privateDnsServerName: String?,
): NetworkSnapshotEntry

/** One entry per handle; last occurrence wins. */
fun deduplicateByHandle(entries: List<NetworkSnapshotEntry>): List<NetworkSnapshotEntry>
```

## Per-network HTTP (`dev.dualnet.core.http`, moved unchanged in behaviour)

```kotlin
fun Network.handleId(): Long  // API31+ networkHandle, identityHashCode below

data class ConnectionRecord(
    val networkHandle: Long,
    val localAddress: String?,
    val localInterface: String?,
)

class PerNetworkDns(private val network: Network) : Dns {
    override fun lookup(hostname: String): List<InetAddress>
}

object PerNetworkClientFactory {
    fun clientFor(
        network: Network,
        records: ConcurrentLinkedQueue<ConnectionRecord>,
        resolveInterface: (InetAddress) -> String?,
    ): OkHttpClient
}
```

Guarantees (FR-004/005 of 001, FR-006 here): DNS only via the bound
network, sockets bound before connect, `Proxy.NO_PROXY`, fresh
`ConnectionPool` per client, never `bindProcessToNetwork`.

## SpeedFormat (`dev.dualnet.core.format`, moved unchanged)

```kotlin
object SpeedFormat {
    fun parts(bps: Long): Pair<String, String>  // (value, unit) B/s|KB/s|MB/s|GB/s
    fun format(bps: Long): String               // "166.9 MB/s"
}
```

## Probe migration contract

- `ProbeRunner.run()` keeps its blocking signature and semantics;
  internally `runBlocking`, one registry per run, closed in finally.
- `NetworkInventory` class is deleted; no alias shim.
- Report JSON/text shapes unchanged (001 contract); `isVpn` field
  retained in snapshot entries and exports.

```
`specs/002-network-core/data-model.md`:

```md
# Data Model: 002-network-core

Entities are the 001 snapshot types, now owned by core. No persistence
in this module: snapshots are live views of system state.

## NetworkSnapshotEntry (moved from probe, fields unchanged)

| Field | Type | Rules |
|---|---|---|
| `networkHandle` | Long | Identity within a run/process lifetime; deduplication key (last facts win) |
| `transport` | Enum (WIFI/CELLULAR/OTHER) | Primary transport: WIFI > CELLULAR for direct networks; VPN-tunnel networks are OTHER |
| `transports` | List\<Transport\> | All direct transports present (WIFI/CELLULAR); empty→[OTHER] |
| `internetCapable` | Boolean | NET_CAPABILITY_INTERNET present |
| `validated` | Boolean | NET_CAPABILITY_VALIDATED present (observed, never requested) |
| `metered` | Boolean | Absence of NET_CAPABILITY_NOT_METERED (there is no METERED capability) |
| `interfaceName` | String? | LinkProperties interface; null if unavailable |
| `dnsServers` | List\<String\> | LinkProperties DNS host addresses; internal only — exports redact (001 FR-007) |
| `privateDnsServerName` | String? | Private-DNS hostname or null (API 28+; null below) |
| `isVpn` | Boolean | TRANSPORT_VPN present; such entries are inventoried, never acquired as Wi-Fi/cellular |

Pure mapping (R4): entry derivation from primitive facts is a pure
function; primary-transport and dedup rules above are its contract.

## HeldNetwork

| Field / state | Rules |
|---|---|
| `network` | The acquired `android.net.Network` |
| `handle` (derived) | `network.handleId()` (API 31+ handle, identity fallback below) |
| State: HELD → RELEASED | `close()` transitions once (atomic); further closes are no-ops (FR-003) |
| Fast-path hold | No outstanding request; close is a no-op release |
| Request hold | Owns one `requestNetwork` callback; close unregisters it |

## Registry snapshot flow

- Value: `List<NetworkSnapshotEntry>`, deduplicated by
  `networkHandle` (last facts win), conflated — slow collectors skip
  intermediate values, never receive stale-after-newer ordering.
- Initial value: built from current system networks at construction
  (never assumed empty).
- Updates: available/lost/capabilities/link-properties callbacks
  recompute the affected entry (or remove on lost) and emit.
- Terminal: `close()` unregisters the callback; flow value freezes
  at last snapshot. Calling `awaitValidated` after close returns
  only via the fast path if still validated, else null — plan phase
  decides exact post-close semantics; spec requires no crash/leak.

## ConnectionRecord (moved, unchanged)

| Field | Rules |
|---|---|
| `networkHandle` | `handleId()` of the bound network |
| `localAddress` | Socket local address host string after connect, null before |
| `localInterface` | Interface owning local address per that network's LinkProperties, null if unresolvable |

## Validation rules (summary)

- Snapshot never contains two entries with the same handle.
- `awaitValidated` returns non-null only for internet-capable +
  validated networks; VPN tunnels excluded (FR-006).
- Acquiring OTHER is unsupported by design (returns null immediately):
  core acquires Wi-Fi/cellular only.

```
`specs/002-network-core/plan.md`:

```md
# Implementation Plan: Network Core (Reusable Network Registry)

> **For agentic workers:** REQUIRED SUB-SKILL: Use `/speckit.implement`
> (Spec Kit gates in Constitution II) to implement this plan task-by-task
> after `/speckit.tasks` + approval. Steps use checkbox (`- [ ]`) syntax
> for tracking in tasks.md.

**Branch**: `002-network-core` | **Date**: 2026-12-12 | **Spec**: spec.md

**Input**: Feature specification from `/specs/002-network-core/spec.md`
(design: docs/superpowers/specs/2026-12-12-dualnet-real-app-design.md)

**Note**: This template is filled in by the `/speckit.plan` command; its definition describes the execution workflow.

## Summary

Extract the probe's proven network machinery into a reusable,
coroutine-based `network-core` inside the single `:app` module,
without changing probe behaviour: a `NetworkRegistry` exposing a
conflated `StateFlow` snapshot stream and cancellation-aware
validated-network acquisition with exactly-once hold release; pure
JVM-testable snapshot mapping/dedup; existing per-network OkHttp
factory and `SpeedFormat` moved under `core.*` packages; probe
runner/UI migrated onto the new APIs as the regression proof.
Scheduler work (003) stays gated on the outstanding SC-001 PASS.

## Technical Context

**Language/Version**: Kotlin (AGP 9.5.3 built-in Kotlin, KGP 2.2.10);
JDK 17 for builds

**Primary Dependencies**: OkHttp 5.5.1 (existing, moved package);
kotlinx-coroutines-android **1.11.0** (new, Maven Central —
research R2; fallback 1.10.2 only on metadata incompatibility);
JUnit 4 + AndroidX Test (existing)

**Storage**: None (live system state only; no persistence in 002)

**Testing**: `./gradlew :app:testDebugUnitTest` (existing 20 +
new pure-mapping tests), `:app:lintDebug`,
`:app:connectedDebugAndroidTest` (unlocked device; see quickstart),
device probe run (SC-004 regression)

**Target Platform**: Android 16/SDK 36 reference device;
compileSdk 37, targetSdk 36, minSdk 26 (unchanged)

**Project Type**: Single-module Android app (`:app`), package-level
core extraction (`dev.dualnet.core.*`), no Gradle multi-module split

**Performance Goals**: Snapshot emission on system callbacks only
(no polling); collector conflation under callback storms; probe run
wall-time unchanged within noise

**Constraints**: Constitution v2.0.0 (no `bindProcessToNetwork`; no
device settings changes; VPN-tunnel networks excluded from
acquisition; direct-origin only); probe report JSON/text shapes
unchanged; blocking `ProbeRunner.run()` entry preserved for the UI;
device must be unlocked for installs (HyperOS, 001 evidence)

**Scale/Scope**: One registry class (~150 lines), two moved packages,
one new dependency, probe call-site migration in 2 files
(`ProbeRunner`, `MainActivity` imports only), tests. No scheduler,
queue, settings, or UI visual changes.

## Global Constraints

- Constitution v2.0.0 Principles I–VI apply verbatim; in particular:
  per-connection network binding only (never process-wide), cellular
  consent/caps unchanged (probe behaviour), direct-origin only.
- No VPN/tunnel/relay/server component at any scope (v2.0.0 Principle V).
- Probe regression is a hard requirement (spec FR-007): same verdicts,
  same report shapes, existing 20 unit tests green unmodified in
  assertions (import-only changes allowed).
- Signatures in contracts/network-registry.md are fixed; later tasks
  (003 engine) compile against them.
- No new dependency beyond coroutines 1.11.0; no Room, no Compose,
  no Gradle multi-module split in this spec.
- No commits unless the user explicitly asks (repo instruction).

## Review Focus

Five failure modes the tests must pin (each gets a task/test in tasks.md):

1. Duplicate-handle snapshot storms at registration (observed on
   device in 001): snapshot must dedup by handle, last facts win —
   pure dedup test + SC-001 device parity.
2. Hold leaks on cancel/timeout/double-close, and one consumer's
   release dropping another's hold — instrumented acquire/cancel/
   dual-hold cycle (SC-002/SC-005), registry close idempotence.
3. Validated → not-validated transition while held: flow emits the
   downgrade immediately; held consumers are not silently stranded.
4. Probe regression drift after extraction (verdict/report shape
   changes): existing exporter/evaluator tests unmodified + SC-004
   device run (Wi-Fi-off FAIL, cellular OK).
5. Default-network leakage in migrated clients (DNS/socket falling
   back): instrumented per-network DNS + distinct-interface test
   migrated unchanged in assertions.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **I. Probe Before Product**: PASS — 002 is extraction of probe
  machinery only; 003 scheduler remains gated on SC-001 PASS.
- **II. One Capability Per Spec**: PASS — module id `network-core`,
  own gated spec/plan/tasks cycle.
- **III. Per-Network Binding**: PASS — factory/registry keep
  per-socket binding + per-network DNS; no process-wide binding.
- **IV. Metered Data**: PASS — no consent/cap behaviour changes;
  probe per-run consent untouched.
- **V. Direct-Origin Only**: PASS — no relay/server/VPN component;
  other apps' VPN tunnels excluded from acquisition (FR-006).
- **VI. Range-or-Fallback**: PASS/N-A — no download/resume logic in
  002; probe measurement semantics preserved.

Post-design re-check (Phase 1, 2026-12-12): all gates still pass.
Research R1–R7, data-model lifecycle rules, and the registry
contract introduce no new violations; no complexity entries needed.

## Project Structure

### Documentation (this feature)

```text
specs/002-network-core/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/
│   └── network-registry.md   # Phase 1 output: fixed signatures
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
gradle/libs.versions.toml          # + coroutines-android 1.11.0
app/build.gradle.kts               # + coroutines implementation dep
app/src/main/java/dev/dualnet/
├── core/
│   ├── network/
│   │   ├── NetworkRegistry.kt     # StateFlow registry, awaitValidated, HeldNetwork
│   │   ├── NetworkSnapshotEntry.kt# entry + Transport (moved from probe)
│   │   └── SnapshotMapping.kt     # pure facts->entry + dedup (JVM-testable)
│   ├── http/
│   │   ├── PerNetworkClientFactory.kt  # moved from dev.dualnet.http
│   │   └── CountingSink.kt             # moved (CountingSink + DiscardSink)
│   └── format/
│       └── SpeedFormat.kt         # moved from probe
├── probe/
│   ├── ProbeRun.kt                # probe entities remain; snapshot types imported from core
│   ├── ProbeRunner.kt             # migrated: registry collector + suspend acquire
│   ├── VerdictEvaluator.kt        # unchanged logic (imports only if needed)
│   └── ReportExporter.kt          # SpeedFormat import only
├── ui/
│   └── CombineDiagramView.kt      # unchanged
└── MainActivity.kt                # NetworkInventory -> NetworkRegistry, SpeedFormat import
app/src/test/java/dev/dualnet/
├── probe/                         # existing 20 tests (import updates only)
└── core/network/
    └── SnapshotMappingTest.kt     # NEW: pure mapping + dedup tests
app/src/androidTest/java/dev/dualnet/
└── probe/NetworkInventoryTest.kt  # migrated to registry API, same assertions
```

**Structure Decision**: Single `:app` module; core extraction by
package (`core.network`, `core.http`, `core.format`) per research
R1. Files move with git-history-friendly renames; no alias shims
(research R6).

## Implementation Phases (preview for tasks.md)

Exact checkbox tasks are generated by `/speckit.tasks` next; this
preview fixes decomposition boundaries and interfaces so tasks can
be small and independently reviewable:

- **Phase A — Dependency + pure core**: coroutines dep; move
  `SpeedFormat`; extract `snapshotEntryFromFacts` +
  `deduplicateByHandle` with failing-first JVM tests (Review Focus 1, 3).
- **Phase B — Registry**: `NetworkRegistry` (StateFlow, callback,
  awaitValidated, HeldNetwork idempotent close) + instrumented
  migration of inventory tests (Review Focus 2, 3, 5).
- **Phase C — HTTP factory move**: `core.http` relocation, imports;
  compile + existing tests green (Review Focus 5).
- **Phase D — Probe migration**: ProbeRunner to runBlocking +
  collector, MainActivity registry swap; probe regression tests
  green unmodified (Review Focus 4).
- **Phase E — Verification**: lint, connected tests (unlocked),
  SC-001/002/004 device runs per quickstart, signed release
  reinstall check.

Each phase ends buildable with tests green before the next begins.

## Complexity Tracking

No Constitution violations. (Table intentionally empty per template
rule: fill only if violations must be justified.)

```
`specs/002-network-core/quickstart.md`:

```md
# Quickstart: 002-network-core validation

Proves spec.md SC-001..SC-005. Assumes the tasks-phase implementation
exists. Device must be **unlocked** for installs (HyperOS cancels
USB installs while locked — learned in 001).

## Build & test gates

```bash
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew :app:testDebugUnitTest      # 20 existing + new pure-mapping tests, all green
./gradlew :app:lintDebug              # pass
./gradlew :app:assembleDebug          # builds
# Instrumented (device unlocked, wired adb; enable Developer options ->
# "Install via USB" + "USB debugging (Security settings)" if prompted):
./gradlew :app:connectedDebugAndroidTest
```

## Device validation runs

Precondition: wired adb, device unlocked. Probe regression run
(SC-004) works in the current Wi-Fi-off state; SC-001 snapshot
compare and SC-002 acquisition need cellular validated (already our
device's state) — run them back-to-back within the same minute.

1. **Snapshot parity (SC-001)**: launch probe, note Networks tab;
   read registry snapshot via the same screen after extraction —
   transports/interfaces/internet/validated must match entry-for-entry.
2. **Acquisition (SC-002)**: Wi-Fi off → cellular acquire returns
   held validated network well within 15 s; Wi-Fi acquire times out
   unavailable; cancel-in-flight returns promptly (<2 s).
3. **Hold/release (SC-005)**: instrumented dual-hold/double-close
   tests pass; no leaked registration (second acquire cycle identical).
4. **Probe regression (SC-004)**: run the probe (cellular spend up to
   ~50 MB in this fixture — user starts it from the UI): verdict
   FAIL "WIFI present but not internet-capable", cellular-alone OK,
   same shapes as 001 verification reports.
5. **Signed release check**: rebuild signed release and reinstall
   (same signature as installed release) to confirm extraction did
   not break the release identity:
   `export DUALNET_KEYSTORE_PASSWORD=$(cat ~/.config/dualnet/release-password.txt)`
   `./gradlew :app:assembleRelease` then `adb install -r app/build/outputs/apk/release/app-release.apk`
   while the device is unlocked.

## Troubleshooting

- `INSTALL_FAILED_USER_RESTRICTED` -> device locked; unlock and
  retry immediately (see 001 verification-summary root-cause note).
- Connected tests run 0 tests -> test APK install blocked; enable
  the two Developer-options toggles above, unlock, rerun. Record
  as blocked (not passed) if still 0.
- Snapshot mismatch vs probe -> diff by handle: transport/interface/
  internet/validated per entry; duplicate handles indicate the dedup
  path regressed (see Review Focus in plan.md).

```
`specs/002-network-core/research.md`:

```md
# Research: 002-network-core

Decisions consolidating the approved design
(docs/superpowers/specs/2026-12-12-dualnet-real-app-design.md),
001 implementation evidence, and dependency metadata checks.

## R1. Module shape: extraction inside `:app`

- **Decision**: Single `:app` module stays. New packages
  `dev.dualnet.core.network` (registry, snapshot entry, held network,
  pure mapping), `dev.dualnet.core.http` (per-network client factory,
  counting/discard sinks, connection records, handle helper),
  `dev.dualnet.core.format` (`SpeedFormat`). Probe packages
  (`probe`, `ui`) keep their classes and import core.
- **Rationale**: Design doc extraction seams; multi-module Gradle
  split buys nothing for one app module and complicates signing/
  versioning. Package boundaries enforce the dependency direction
  app -> probe -> core.
- **Alternatives considered**: New `:core` Gradle module now —
  rejected (YAGNI; revisit if a second app/module appears).

## R2. Coroutines adoption

- **Decision**: Add `org.jetbrains.kotlinx:kotlinx-coroutines-android`
  **1.11.0** (Maven Central latest/release, 2026-05) via version
  catalog. Fallback to 1.10.2 only if Kotlin-metadata compatibility
  with built-in KGP 2.2.10 fails at compile time (recorded deviation).
- **Rationale**: Registry live updates and engine async work need
  structured concurrency; design doc settled this. 1.11.0 is the
  current release line.
- **Alternatives considered**: Keep threads/callbacks everywhere
  (probe shape) — rejected in design doc; StateFlow is the delivery
  mechanism for FR-004.

## R3. Registry API shape

- **Decision**: Concrete class `NetworkRegistry(context)` (no
  interface — one implementation). Members:
  - `networks: StateFlow<List<NetworkSnapshotEntry>>` — conflated,
    distinct-by-handle, updated from a single ConnectivityManager
    callback registered at construction; `close()` unregisters it.
  - `snapshot(): List<NetworkSnapshotEntry>` — synchronous current
    read (StateFlow value, refreshed from system state on demand).
  - `suspend fun awaitValidated(transport, timeoutMs): HeldNetwork?`
    — fast path returns already-validated network with a no-op hold;
    otherwise `requestNetwork` + `suspendCancellableCoroutine`,
    resuming when caps show INTERNET+VALIDATED, `null` on timeout
    (`withTimeoutOrNull`), cancellation unregisters (finally).
    `VALIDATED` is observed, never requested (mutable capability).
  - `interfaceResolver(network): (InetAddress) -> String?` — same
    LinkProperties matching as probe's inventory.
- **Rationale**: Maps 1:1 onto probe-proven semantics (FR-001..004)
  while giving engine/UI a subscribable snapshot. Cancellation
  replaces the probe's `shouldContinue` polling lambda.
- **Alternatives considered**: Interface + fake for tests — rejected:
  pure mapping functions (R4) are the JVM-test surface; Android
  callback behaviour is instrumented-test surface.

## R4. Pure mapping for JVM tests (FR-008)

- **Decision**: Entry construction splits into a pure function over
  primitive facts — transports set, internet/validated/notMetered/
  isVpn booleans, interface name, DNS list, private-DNS name, handle
  — returning `NetworkSnapshotEntry` (primary-transport selection:
  WIFI > CELLULAR > OTHER for non-VPN; VPN → OTHER). Plus pure
  `deduplicate(entries)` (by handle, last wins). Android layer only
  gathers facts and calls these.
- **Rationale**: `NetworkCapabilities` cannot be constructed on the
  JVM; facts extraction keeps the decision logic unit-testable
  (001 lesson: dedup/duplicate-handle defects were found on device).
- **Alternatives considered**: Robolectric — rejected (new deps,
  shadows for ConnectivityManager are brittle for this).

## R5. Held-network lifecycle

- **Decision**: `HeldNetwork` gains an `AtomicBoolean` released flag;
  `close()` unregisters exactly once (idempotent). Fast-path holds
  (already-validated network, no request outstanding) close as no-op.
  Two holds on the same transport are independent registrations when
  acquired via request, and closing one never unregisters the other
  (each `awaitValidated` that goes through `requestNetwork` owns its
  callback; fast-path holds own nothing).
- **Rationale**: FR-003 + dual-consumer edge case in spec.

## R6. Probe migration points (behaviour-preserving)

- `ProbeRunner`: inventory field → `NetworkRegistry`; watcher
  registration replaced by a coroutine collecting `networks`
  (each emission: append snapshot event, replace run snapshot
  deduped); `awaitValidated` calls drop the `shouldContinue` lambda
  (coroutine cancellation via `cancel()` → scope cancel);
  `run()` becomes `runBlocking { runInternal() }` to keep the
  blocking entry used by MainActivity's thread.
- `PerNetworkClientFactory`/`CountingSink`/`DiscardSink`/
  `ConnectionRecord`/`handleId`: move `http` → `core.http` with
  imports updated; `SpeedFormat`: move to `core.format`;
  `NetworkSnapshotEntry`/`Transport`: move to `core.network`
  (ProbeRun.kt keeps probe entities, imports snapshot types).
- `MainActivity`: `SpeedFormat` import only (no behaviour change);
  `NetworkInventory` references → `NetworkRegistry` in renderNetworks.
- Tests: existing 20 unit tests move imports only; new tests for
  R4 pure mapping + dedup. Instrumented `NetworkInventoryTest`
  migrates to registry API (snapshot/awaitValidated/DNS/distinct
  interfaces) — same assertions, new calls.
- **Alternatives considered**: Keeping old class names as aliases —
  rejected; clean rename now while consumers are few (probe only).

## R7. Registry lifecycle in probe

- **Decision**: ProbeRunner creates one registry per run, closes it
  in `finally` (with the collector scope). `snapshot()` before any
  callback fires reads current system state (allNetworks), matching
  probe behaviour. Engine (003) will own a long-lived registry.
- **Rationale**: No behaviour change for probe; no global singleton
  yet (engine/session lifetime belongs to 003's design).

```
`specs/002-network-core/spec.md`:

```md
# Feature Specification: Network Core (Reusable Network Registry)

**Feature Branch**: `002-network-core`

**Created**: 2026-12-12

**Status**: Draft

**Input**: User description: "Build the real application, Approach A
(bonded download manager). First module from the approved design
(docs/superpowers/specs/2026-12-12-dualnet-real-app-design.md):
extract the probe's network inventory and per-network HTTP machinery
into a reusable network-core that the probe keeps using unchanged
and that download-engine will build on. No scheduler yet — that is
003, gated on the outstanding SC-001 combined PASS."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - One truthful snapshot of the device's networks (Priority: P1)

As the application (probe today, download engine next), I want a
single registry call that returns every network the device currently
sees, described the same way the probe describes them — transport,
internet-capable, validated, metered, interface name, private-DNS
hostname, and whether the path is itself a VPN tunnel — so no
consumer re-implements Android network enumeration inconsistently.

**Why this priority**: Two implementations of "which networks exist"
would silently diverge (the probe already taught us duplicates and
stale entries creep in). Every later capability reads this snapshot.

**Independent Test**: On the reference device, read the registry
snapshot and compare with the probe's snapshot from the same moment:
same transports, interfaces, and internet/validated status per network.

**Acceptance Scenarios**:

1. **Given** the device has cellular data and a residual Wi-Fi
   network, **When** a consumer reads the snapshot, **Then** it
   contains one entry per distinct network (no duplicate handles),
   each with transport, internet-capable, validated, metered,
   interface name, private-DNS name (or none), and VPN flag.
2. **Given** a network that is another app's VPN tunnel, **When** the
   snapshot is read, **Then** that entry is flagged as VPN and is
   never presented as a Wi-Fi or cellular path.
3. **Given** no usable networks, **When** the snapshot is read,
   **Then** it returns an empty/accurate list rather than throwing.

---

### User Story 2 - Acquire a validated network, hold it, release it (Priority: P1)

As the application, I want to request a validated Wi-Fi or cellular
network, do work bound to it, and release it — with timeout and
cancellation honoured — so measurements and (later) downloads can
pin traffic to a specific radio without hijacking the whole process.

**Why this priority**: Per-network binding is Constitution III; the
hold/release lifecycle is what keeps cellular up while Wi-Fi is the
default, and leaks here would drain battery or strand radios.

**Independent Test**: Request validated cellular on the device with
Wi-Fi off; confirm it returns while cellular is validated; cancel a
second request during acquisition and confirm prompt return; close
the hold and confirm acquisition resources are released.

**Acceptance Scenarios**:

1. **Given** a validated cellular network exists, **When** I acquire
   cellular, **Then** I receive a held network whose snapshot entry
   is internet-capable and validated.
2. **Given** the transport never validates, **When** acquisition
   times out, **Then** acquisition returns "unavailable" (no partial
   handle) and any temporary request is unregistered.
3. **Given** acquisition is in progress, **When** the caller cancels,
   **Then** acquisition returns promptly (well under the timeout)
   with "unavailable" and no leaked registration.
4. **Given** a held network, **When** the caller closes the hold,
   **Then** the underlying request is unregistered exactly once,
   even if close is called again.

---

### User Story 3 - Live network changes without polling (Priority: P2)

As the application, I want to subscribe to network changes
(available, lost, capabilities, link properties) and receive updated
snapshots, so the UI and later the scheduler react to Wi-Fi drops
and cellular arrivals immediately instead of polling.

**Why this priority**: The probe already logs these events mid-run;
the engine's drop migration and the Networks tab refresh both need
the same feed.

**Independent Test**: Subscribe, toggle Wi-Fi radio off/on (or move
between networks), and observe snapshot updates arriving per change;
unsubscribe and observe no further events.

**Acceptance Scenarios**:

1. **Given** an active subscription, **When** a network is lost or
   gains validation, **Then** subscribers receive an updated snapshot
   reflecting that change without requesting a new snapshot.
2. **Given** an unsubscribed consumer, **When** networks change,
   **Then** no further updates are delivered to it.
3. **Given** rapid successive changes, **When** updates arrive,
   **Then** the latest snapshot always reflects current reality
   (no duplicate-handle entries accumulate).

---

### User Story 4 - Per-network HTTP clients that cannot leak (Priority: P2)

As the application, I want a factory that builds an HTTP client
bound to one acquired network — DNS resolved on that network,
sockets bound to it before connect, isolated connection pool — so
traffic attribution per network is trustworthy for measurements
and, later, for chunk crediting.

**Why this priority**: A client that silently falls back to the
default network would invalidate every measurement and every
per-network byte credit in the engine.

**Independent Test**: Build a client for validated cellular, resolve
the probe endpoint's host through it, and open a connection;
evidence (bound handle + local interface) matches the cellular
snapshot entry, not Wi-Fi/default.

**Acceptance Scenarios**:

1. **Given** a held cellular network, **When** its client resolves a
   hostname, **Then** resolution uses that network's DNS servers.
2. **Given** a client connection, **When** it connects, **Then** the
   recorded local interface belongs to the bound network.
3. **Given** two clients for different networks, **When** both are
   used concurrently, **Then** neither reuses the other's pooled
   connections.

---

### Edge Cases

- What happens when the same network is reported repeatedly (already
  observed on device: duplicate snapshot entries at registration)?
  The snapshot must deduplicate by network handle, latest facts win.
- What happens when a held network is lost mid-hold (Wi-Fi drop)?
  Holders learn via the event stream; acquisition already completed
  is not retroactively failed — consumers observe the loss event.
- What happens when capabilities change validated → not validated
  while held? Snapshot updates must reflect it immediately.
- What happens with IPv6-only or CGNAT paths? Interface/DNS evidence
  still describes the path; no IPv4 assumption anywhere.
- What happens when two consumers acquire the same transport
  concurrently? Both may hold it; releasing one must not unregister
  the other's hold (each acquisition owns its request).
- What happens if the registry is created before any network callback
  fires? Initial snapshot is built from current system state, not
  assumed empty.
- What if the platform reports a network with no link properties or
  no DNS? Entry is still produced with null/empty fields, never a crash.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST provide a snapshot of all networks
  currently available, one deduplicated entry per network, each
  carrying transport(s), internet-capable, validated, metered,
  interface name, DNS servers, private-DNS hostname (or null), and
  VPN-tunnel flag (data-model fields as in 001, minus probe-run fields).
- **FR-002**: The system MUST provide validated-network acquisition
  per transport (Wi-Fi, cellular) that returns a held network only
  when the network is internet-capable and validated, returns
  "unavailable" on timeout, and honours caller cancellation promptly.
- **FR-003**: Closing a held network MUST unregister its underlying
  request exactly once; double-close is a no-op. Releasing one
  consumer's hold MUST NOT affect another consumer's hold.
- **FR-004**: The system MUST stream snapshot updates to subscribers
  on available/lost/capabilities/link-properties changes, without
  polling, and MUST stop delivery after unsubscribe.
- **FR-005**: The system MUST construct per-network HTTP clients
  whose DNS resolves only on the bound network, whose sockets bind
  to that network before connect, with isolated connection pools per
  client, and MUST record per-connection bound-handle + local
  interface evidence for attribution.
- **FR-006**: The system MUST NOT call process-wide network binding,
  MUST NOT change any device network settings, and MUST exclude
  VPN-tunnel networks from Wi-Fi/cellular acquisition results.
- **FR-007**: The extracted core MUST preserve probe behaviour:
  the existing probe app (runner, exporter, UI) keeps working on
  the core with unchanged verdicts and reports (regression: the
  20 existing unit tests pass; a Wi-Fi-off device run still yields
  FAIL "WIFI present but not internet-capable" on this device).
- **FR-008**: Snapshot/acquisition logic that decides entry fields
  (transport classification, validated/metered derivation, dedup)
  MUST be unit-testable on the JVM without a device, via pure
  mapping from capability/link facts.

### Key Entities

- **NetworkSnapshotEntry**: as in 001 (handle, transport(s),
  internetCapable, validated, metered, interfaceName, dnsServers,
  privateDnsServerName, isVpn). Owned by core; probe/engine consume.
- **HeldNetwork**: an acquired validated network plus its release
  obligation (close exactly once). State: held → released.
- **Registry subscription**: a consumer's live feed of snapshot
  updates; ends on unsubscribe.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Core snapshot and probe snapshot taken on the device
  within the same minute agree on every network's transport,
  interface, internet-capable, and validated flags (exact match).
- **SC-002**: Acquiring validated cellular on the Wi-Fi-off device
  succeeds within the 15 s timeout; acquiring Wi-Fi in that state
  returns unavailable after timeout (or promptly on cancel, <2 s
  after cancellation is requested).
- **SC-003**: All 20 pre-existing unit tests pass unchanged, plus new
  JVM tests for the pure mapping/dedup logic; lint passes.
- **SC-004**: A probe run on the Wi-Fi-off device after extraction
  produces the same verdict and per-phase measurements shape as
  before extraction (cellular-alone OK, Wi-Fi FAIL not-capable).
- **SC-005**: Double-close and dual-hold release are exercised by
  tests (unit or instrumented) with no leaked registration observable
  (second acquire/release cycle behaves identically).

## Assumptions

- Extraction stays in the single `:app` module under a core package
  in this spec; a Gradle multi-module split is a later, separate
  decision (the probe-era package seams already anticipate it).
- Reactive delivery to consumers (design doc: coroutine StateFlow)
  is settled in the design doc; the exact API signatures are
  plan-phase outputs, not spec content.
- Probe UI screens and runner behaviour do not change in this spec
  beyond compiling/running on the extracted core.
- No scheduler, queue, VPN/relay, or settings changes in this spec
  (Constitution v2.0.0); 003 remains gated on SC-001 PASS.
- Device verification (SC-001/SC-002/SC-004 here) requires the
  device unlocked with wired adb, per HyperOS install behaviour
  recorded in 001 verification.

```
`specs/002-network-core/tasks.md`:

```md
# Tasks: Network Core (Reusable Network Registry)

**Input**: Design documents from `/specs/002-network-core/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Included — plan.md Review Focus + spec FR-008 require JVM pure-mapping tests written first, instrumented registry tests (Assume-guarded), existing 20-test regression, lint, and quickstart device runs. Test tasks precede their implementation tasks and MUST fail first (compile-red acceptable for not-yet-existing APIs).

**Organization**: Tasks grouped by user story (spec.md P1→P2). Each story independently testable via its criteria. Do NOT commit unless the user explicitly asks (repo instruction overrides template default).

**Format**: `[ID] [P?] [Story] Description with exact file path`

## Path Conventions

Single `:app` module. New code under `app/src/main/java/dev/dualnet/core/`;
probe code stays under `dev/dualnet/probe/` importing core.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: New dependency + first mechanical move, existing tests stay green

- [X] T001 Add `kotlinx-coroutines-android` 1.11.0 to `gradle/libs.versions.toml` (version + library) and `app/build.gradle.kts` (`implementation(libs.kotlinx.coroutines.android)`); verify `./gradlew :app:assembleDebug` succeeds (fallback 1.10.2 only on Kotlin-metadata incompatibility, recorded in `specs/002-network-core/research.md` R2 addendum if used)
- [X] T002 Move `SpeedFormat` from `app/src/main/java/dev/dualnet/probe/SpeedFormat.kt` to `app/src/main/java/dev/dualnet/core/format/SpeedFormat.kt` (package `dev.dualnet.core.format`); update imports in `ProbeRunner.kt`, `ReportExporter.kt`, `MainActivity.kt`, and `app/src/test/java/dev/dualnet/probe/SpeedFormatTest.kt`; verify `./gradlew :app:testDebugUnitTest` green

**Checkpoint**: Dependency resolves; SpeedFormat relocated; suite green.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core snapshot types + pure mapping every story consumes.
No user story work begins until this phase is complete.

- [X] T003 Move `NetworkSnapshotEntry` and `Transport` from `app/src/main/java/dev/dualnet/probe/ProbeRun.kt` to new `app/src/main/java/dev/dualnet/core/network/NetworkSnapshotEntry.kt`, citing data-model.md `NetworkSnapshotEntry.networkHandle`, `NetworkSnapshotEntry.transport`, `NetworkSnapshotEntry.transports`, `NetworkSnapshotEntry.internetCapable`, `NetworkSnapshotEntry.validated`, `NetworkSnapshotEntry.metered`, `NetworkSnapshotEntry.interfaceName`, `NetworkSnapshotEntry.dnsServers`, `NetworkSnapshotEntry.privateDnsServerName`, `NetworkSnapshotEntry.isVpn`; update imports in probe files; verify unit tests green
- [X] T004 Write failing JVM tests in `app/src/test/java/dev/dualnet/core/network/SnapshotMappingTest.kt` for pure `snapshotEntryFromFacts` + `deduplicateByHandle` per contracts/network-registry.md (primary-transport selection WIFI>CELLULAR>OTHER, VPN→OTHER, metered = !notMetered, dedup last-wins, duplicate-handle storm case from Review Focus 1); confirm FAIL (unresolved) before implementation
- [X] T005 Implement `app/src/main/java/dev/dualnet/core/network/SnapshotMapping.kt` (`snapshotEntryFromFacts`, `deduplicateByHandle`) satisfying T004; verify `./gradlew :app:testDebugUnitTest` green

**Checkpoint**: Core types + pure logic exist and are tested; probe still compiles on moved types.

---

## Phase 3: User Story 1 - One truthful snapshot of the device's networks (Priority: P1) 🎯 MVP

**Goal**: Consumers read one deduplicated snapshot matching probe semantics (FR-001).

**Independent Test**: Instrumented snapshot test on device + SC-001 parity check in quickstart (core vs probe snapshot same minute).

### Tests for User Story 1

- [X] T006 [US1] Write instrumented test in `app/src/androidTest/java/dev/dualnet/core/network/NetworkRegistryTest.kt`: snapshot non-empty, handles unique, at least one internet-capable entry (`Assume` if none); confirm FAIL (registry absent) before implementation

### Implementation for User Story 1

- [X] T007 [US1] Implement `app/src/main/java/dev/dualnet/core/network/NetworkRegistry.kt` skeleton: constructor builds initial snapshot via `cm.allNetworks` + T005 mapping (citing data-model.md `NetworkSnapshotEntry.networkHandle` dedup), `snapshot()` synchronous read, `interfaceResolver(network)`, `close()` idempotent callback unregister (callback registration included, flow wiring completed in US3 T010); satisfies T006

**Checkpoint**: US1 independently functional — registry snapshot matches device networks, no duplicates.

---

## Phase 4: User Story 2 - Acquire a validated network, hold it, release it (Priority: P1)

**Goal**: Cancellation-aware validated acquisition with exactly-once release (FR-002, FR-003, FR-006 exclusion).

**Independent Test**: Instrumented acquire tests — cellular acquire succeeds validated (Wi-Fi-off device), Wi-Fi acquire unavailable on timeout, cancel returns promptly, double-close + dual-hold safe (SC-002/SC-005).

### Tests for User Story 2

- [X] T008 [US2] Add failing instrumented tests to `app/src/androidTest/java/dev/dualnet/core/network/NetworkRegistryTest.kt`: cellular `awaitValidated` returns held validated network (`Assume` cellular present), Wi-Fi returns null on short timeout when absent (`Assume` Wi-Fi absent), cancelled acquire returns null promptly, `HeldNetwork.close()` twice is safe and re-acquire after close works; confirm FAIL before implementation

### Implementation for User Story 2

- [X] T009 [US2] Implement `HeldNetwork` (in `NetworkRegistry.kt`, citing data-model.md `HeldNetwork.network` + HELD→RELEASED exactly-once close) and `awaitValidated` in `NetworkRegistry.kt`: fast path (already validated, no-op hold), else `requestNetwork` + `suspendCancellableCoroutine` resuming on INTERNET+VALIDATED caps, timeout → null, cancellation unregisters in finally, VPN/OTHER never acquired; satisfies T008

**Checkpoint**: US1+US2 functional — acquire/hold/release proven on device.

---

## Phase 5: User Story 3 - Live network changes without polling (Priority: P2)

**Goal**: Subscribers receive deduplicated snapshot updates on available/lost/caps/link changes; unsubscribe stops delivery (FR-004).

**Independent Test**: Instrumented stream test — first emission non-empty and deduplicated, cancelled collection receives nothing further.

### Implementation for User Story 3

- [X] T010 [US3] Wire registry callback to conflated `StateFlow<List<NetworkSnapshotEntry>>` in `NetworkRegistry.kt` (recompute affected entry via T005 mapping, dedup on emit, freeze on `close()`); verify T007/T008 still pass
- [X] T011 [US3] Add instrumented stream test to `NetworkRegistryTest.kt`: collect `networks` with timeout, assert first emission non-empty + handles unique, cancel collection, assert no further emissions delivered to that collector

**Checkpoint**: US3 functional — live feed without polling, no duplicate accumulation.

---

## Phase 6: User Story 4 - Per-network HTTP clients that cannot leak (Priority: P2)

**Goal**: Factory guarantees preserved verbatim under `core.http` (FR-005).

**Independent Test**: Migrated instrumented DNS + distinct-interface tests pass (Assume-guarded when a transport is absent).

### Implementation for User Story 4

- [X] T012 [US4] Move `PerNetworkClientFactory`, `CountingSink`, `DiscardSink`, `ConnectionRecord`, `handleId()` from `app/src/main/java/dev/dualnet/http/` to `app/src/main/java/dev/dualnet/core/http/` citing data-model.md `ConnectionRecord.networkHandle`, `ConnectionRecord.localAddress`, `ConnectionRecord.localInterface`; update imports in `ProbeRunner.kt` and tests; verify unit tests green
- [X] T013 [US4] Migrate instrumented DNS/distinct-interface assertions from `app/src/androidTest/java/dev/dualnet/probe/NetworkInventoryTest.kt` into `app/src/androidTest/java/dev/dualnet/core/http/PerNetworkClientFactoryTest.kt` (same assertions, core imports + registry acquisition); delete the old inventory test file only after new file compiles

**Checkpoint**: US4 functional — client guarantees intact at new location.

---

## Phase 7: Probe Migration & Regression (Cross-Cutting)

**Purpose**: Probe runs entirely on core with unchanged behaviour (FR-007). No story label: serves US1–US4 regression.

- [X] T014 Migrate `app/src/main/java/dev/dualnet/probe/ProbeRunner.kt` to `NetworkRegistry`: `run()` = `runBlocking { runInternal() }`, registry collector coroutine replacing watcher (snapshot events appended, run snapshot replaced deduped), `awaitValidated` calls without `shouldContinue` lambda (coroutine cancellation), registry `close()` in finally; verify all unit tests green
- [X] T015 Migrate `app/src/main/java/dev/dualnet/MainActivity.kt` (`NetworkInventory` → `NetworkRegistry` in renderNetworks, core imports) and delete `app/src/main/java/dev/dualnet/probe/NetworkInventory.kt`; update any remaining imports (`ProbeAccountingTest` CountingSink import); verify `./gradlew :app:testDebugUnitTest :app:assembleDebug` green
- [X] T016 Regression check: existing 20 unit tests pass with assertion-identical files (import-only diffs); record diff summary in `specs/002-network-core/verification-summary.md`

**Checkpoint**: Probe behaviour on core; zero logic changes to evaluator/exporter/UI rendering.

---

## Phase 8: Polish & Verification

**Purpose**: Full gates + device evidence (quickstart SC-001/002/004/005)

- [X] T017 Run `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`; fix failures in owning files (no test weakening without recorded reason)
- [ ] T018 Run `./gradlew :app:connectedDebugAndroidTest` with device unlocked (enable Developer options "Install via USB" + "USB debugging (Security settings)" if restricted); record executed/skipped counts in `specs/002-network-core/verification-summary.md` (blocked ≠ passed)
- [ ] T019 Device runs per quickstart.md: SC-001 snapshot parity, SC-002 acquire timings, SC-004 probe regression (Wi-Fi-off; user taps Start — cellular spend acknowledged in UI warning); save outputs + snapshot dump to `specs/002-network-core/verification/` and outcomes to `verification-summary.md`
- [X] T020 Signed release reinstall check: `DUALNET_KEYSTORE_PASSWORD` from `~/.config/dualnet/release-password.txt`, `./gradlew :app:assembleRelease`, install while unlocked (`adb install -r app/build/outputs/apk/release/app-release.apk`), launch verify; record cert fingerprint match in `verification-summary.md`

**Checkpoint**: All gates recorded; 002 done only when T018–T020 evidence exists or is explicitly recorded as blocked with unblock steps.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies.
- **Foundational (Phase 2)**: After Setup. T003 (entry move) before T005 mapping uses the type; T004 tests before T005.
- **User Stories (Phases 3–6)**: After Foundational. US1 → US2 → US3 → US4 sequential (same `NetworkRegistry.kt` file — no parallel edits to it).
- **Probe Migration (Phase 7)**: After US4 (core complete).
- **Polish (Phase 8)**: Last; device runs need unlocked phone.

### User Story Dependencies

- **US1 (P1)**: Foundational only. MVP alone (snapshot parity).
- **US2 (P1)**: After US1 (same registry file/class).
- **US3 (P2)**: After US1 (flow wiring on the same callback).
- **US4 (P2)**: Independent of US2/US3 code paths (HTTP package move); can parallel US3 if staffed, but single-developer sequence is US1→US2→US3→US4.

### Within Each User Story

Tests first and failing → implementation → green. Foundational mapping tests (T004) precede all registry work.

### Parallel Opportunities

- T003's type move and T001/T002 setup touch disjoint files
- T013 (test migration) after T012 only; T016 diff-recording anytime after T014/T015
- No parallel edits to `NetworkRegistry.kt` (T007/T009/T010 sequential by design)

## Parallel Example: Phase 2

```bash
# Sequential (same types): T003 move -> T004 tests (red) -> T005 mapping (green)
Task: "T003 Move NetworkSnapshotEntry to core.network in app/src/main/java/dev/dualnet/core/network/NetworkSnapshotEntry.kt"
Task: "T004 SnapshotMappingTest in app/src/test/java/dev/dualnet/core/network/SnapshotMappingTest.kt"
Task: "T005 SnapshotMapping.kt in app/src/main/java/dev/dualnet/core/network/SnapshotMapping.kt"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 Setup → 2. Phase 2 Foundational → 3. Phase 3 US1
4. **STOP and VALIDATE**: snapshot parity (SC-001) on device. MVP = core snapshot exists and probe can read it (migration itself is Phase 7; until then probe still uses old inventory — intentional, keeps each phase green).

### Incremental Delivery

1. Setup + Foundational → pure core tested
2. US1 snapshot → US2 acquire/hold → US3 live flow → US4 factory move
3. Phase 7 probe migration → regression green
4. Phase 8 gates + device evidence + signed reinstall

### Notes

- [P] tasks = different files, no dependencies (T003 only in this plan, by same-file sequencing elsewhere)
- [Story] labels map to spec.md US1–US4; Setup/Foundational/Migration/Polish have none
- Every data-model.md constrained field is cited in its implementing task (T003 entry fields, T009 HeldNetwork, T012 ConnectionRecord)
- Stop at each checkpoint; device evidence under `specs/002-network-core/verification/`
- Do not commit/push unless the user asks; do not weaken tests to pass gates

```
`specs/002-network-core/verification-summary.md`:

```md
# Verification Summary: 002-network-core (+ 003 conversion fast-track)

## Gates

- Unit tests: PASS — 32 tests, 0 failures (20 pre-existing probe/
  exporter/evaluator/format tests unchanged in assertions + 5
  SnapshotMapping + 4 ChunkPlan + 3 DownloadManifest).
- Lint: PASS (`:app:lintDebug`).
- Instrumented (connected): NOT RUN (0 tests) — test-APK install
  remains `INSTALL_FAILED_USER_RESTRICTED` even unlocked + stay-awake;
  likely needs Developer options "USB debugging (Security settings)".
  Tests assemble. Manual device runs below cover the same paths.
- Signed release reinstall: PASS — `app-release.apk` rebuilt with
  local signing (env/file password outside repo), signature verified,
  installed while device unlocked, launches (pid confirmed).

## Device download evidence (003 engine, debug build)

- URL: https://proof.ovh.net/files/10Mb.dat (10,485,760 bytes),
  cellular switch ON, Wi-Fi radio off.
- Result: COMPLETE, 10/10 chunks, file SHA-256
  e5b844cc57f57094ea4585e235f36c78c1cd222262bb89d53c94dcb4d6b3e55d
  — identical to host-downloaded reference.
- Attribution credited BOTH transports: Wi-Fi (wlan2) 6.3 MB / 60%,
  Cellular 4.2 MB / 40%. Caveat: wlan2 here is the residual/hotspot
  interface, not a verified internet station Wi-Fi, and no alone
  baselines were measured in this run — so this is encouraging
  dual-path evidence, NOT the formal SC-001 PASS (still requires an
  internet-Wi-Fi run with alone baselines).
- Screenshots: ../001-network-probe/verification/ui-download-complete.png,
  ui-download-complete-scrolled.png, ui-release-final.png.

## Open items

- T018 (002): connected tests blocked as above.
- T019 (002): post-extraction probe-runner device regression not
  rerun as a probe (UI converted to downloader; registry paths were
  exercised by the engine download run instead).
- T007 (003): pause/resume device spot-check not yet driven
  (manifest logic unit-tested; pause path code-reviewed).
- SC-001 formal PASS: join internet Wi-Fi, run probe/download,
  compare combined vs alone baselines.

```
`specs/003-download-engine/plan.md`:

```md
# Implementation Plan: Download Engine (003)

**Spec**: spec.md · **Design**: docs/superpowers/specs/2026-12-12-dualnet-real-app-design.md
**Constitution**: v2.0.0 (Direct-Origin Only; per-network binding; cellular consent)

## Architecture
UI-free engine on network-core: per-network Range probe → agreement →
chunk plan → per-network worker threads pulling a shared block queue →
positional writes to staging file → manifest after each block →
verify + rename publish. Progress via ticker thread snapshots.

## Files
- Create `engine/ChunkPlan.kt` — pure block math (JVM-tested)
- Create `engine/DownloadManifest.kt` — pure manifest line format (JVM-tested)
- Create `engine/DownloadEngine.kt` — probe/plan/workers/resume/publish (Android)
- Create `engine/DownloadProgress.kt` — progress/result data types
- Test `app/src/test/.../engine/ChunkPlanTest.kt`, `DownloadManifestTest.kt`

## Global Constraints
- Streams/network fixed 4 in v1 engine (design adaptive doubling deferred
  to 004 tuning; ceiling argument: memory + server limits on mobile).
- Block retries: 3/block, backoff 500ms·2^n (cap 5s), Retry-After honored ≤5s.
  Hedge/duplicate fetching NOT in v1 engine (design tier-2 deferred);
  refresh = block retry on a fresh call, which the retry loop provides.

## Review Focus
1. Mixing ranges from disagreeing replicas → per-network probe agreement excludes mismatches.
2. Resume corruption (holes in sparse staging read as zeros) → only manifest-completed blocks trusted; size+sample policy.
3. Worker write races → FileChannel positional writes only; manifest writes synchronized.
4. Cancel/pause leaving orphan calls → active-call set cancelled on stop.
5. Content-Length lies / short reads → block byte-count verified per block before marking complete.

```
`specs/003-download-engine/spec.md`:

```md
# Feature Specification: Download Engine (Bonded File Transfer)

**Feature Branch**: `003-download-engine`
**Created**: 2026-12-12 (fast-tracked by user direction "convert to the
real downloader" — SC-001 combined PASS remains scheduled verification
on internet Wi-Fi; single-network fallback is fully functional meanwhile)
**Status**: Draft (fast-track)

## User Stories

### US1 - Download a file split across both networks (P1)
As the owner, I paste a direct/redirecting HTTP(S) URL, allow cellular
in the UI, and start; the file downloads in parallel chunks over
validated Wi-Fi and/or cellular, faster network doing more chunks.
Independent test: 10 MB public test file completes byte-identical.

### US2 - Pause, resume, honest fallback (P1)
Pause mid-download, restart the app, resume — progress retained via
manifest, content changes detected (size/validator/sample-compare)
restart cleanly instead of corrupting. Non-Range servers fall back to
single-stream; a network disappearing mid-download loses its blocks
to requeue (blocks are re-fetchable), other network continues.

### US3 - Consent and caps enforced by the engine (P2)
Cellular joins only when the request allows it; daily cap (default
1 GB, all bytes incl. retries/probes) stops cellular admission at the
cap while Wi-Fi continues; hedging duplicates on cellular only with
separate opt-in (default off).

## Functional Requirements

- FR-001 Per-network ranged-GET probe (0-1023); agreement on total +
  ETag/Last-Modified required to mix chunks; mismatching networks excluded.
- FR-002 Chunk plan 1-8 MiB blocks; shared queue; streams per network
  bound via core clients; positional writes to staging file.
- FR-003 Manifest persistence after every completed block (url, total,
  etag, blockSize, completed bitmap); resume per design-doc policy.
- FR-004 Pause stops workers preserving manifest; cancel discards staging+manifest.
- FR-005 Progress events: state, bytes/total, per-transport bytes+speed,
  combined speed, completed/total blocks — at ~2 Hz without blocking workers.
- FR-006 Publish only on size(+digest when supplied) verification: fsync + rename.
- FR-007 No process-wide binding, no settings changes, no relay/server ever.

## Success Criteria

- SC-001 10 MB test file downloads byte-identical (sha256) via engine on device.
- SC-002 Pause at ~50% then resume completes byte-identical; kill-resume
  (process death) resumes from manifest, not from zero.
- SC-003 With Wi-Fi internet available and cellular allowed, concurrent
  phase credits bytes to BOTH transports; with Wi-Fi off, cellular-only
  completes (fallback) and verdict/UI states single-network honestly.
- SC-004 Unit tests: chunk plan coverage, manifest round-trip/malformed,
  block-size clamping — green without device.

## Out of scope

Queue orchestration/multiple simultaneous downloads (004), foreground
service (004), torrents/usenet/browser capture, VPN/relay (permanent),
adaptive stream doubling/hedging refinements beyond fixed streams +
retry policy in v1 engine (documented constants in design doc remain
the tuning reference).

```
`specs/003-download-engine/tasks.md`:

```md
# Tasks: Download Engine (003, fast-tracked)

- [X] T001 [P] ChunkPlan pure math + tests in `engine/ChunkPlan.kt` / `ChunkPlanTest.kt` (block size clamp, exact coverage)
- [X] T002 [P] DownloadManifest line format + tests in `engine/DownloadManifest.kt` / `DownloadManifestTest.kt` (round-trip, malformed -> null)
- [X] T003 DownloadProgress + DownloadEngine probe/agreement/fallback logic in `engine/DownloadEngine.kt`
- [X] T004 Worker pool, block download+positional write, manifest-per-block, pause/cancel/resume in `DownloadEngine.kt`
- [X] T005 Publish verify (size, fsync, rename) + cellular daily cap accounting in `DownloadEngine.kt`
- [X] T006 Unit tests green; lint green
- [ ] T007 Device test: 10 MB public file via cellular (Wi-Fi off), sha256 vs host; pause/resume spot-check

```
`specs/005-torrent-downloads/spec.md`:

```md
# 005 — Torrent downloads (`magnet:` links)

**Status**: implemented (first pass), device verification blocked by network
**Approved**: 2026-12-15, owner decision — BitTorrent leaves the permanent
non-goal list (see `specs/capability-map.md`, design doc amendment)
**Depends on**: `download-engine` (`DownloadBackend`, service, progress model)

## Why

The app exists to download *any* file fast. Direct HTTP(S) links are covered
by the chunked engine; most large files are distributed as torrents, so a
`magnet:` link must work in the same app, with the same Start/Pause/Discard
controls and the same live notification.

## Scope

In:
- `magnet:` URIs (v1 hex and base32 btih), with metadata fetched from peers.
- Peer discovery that works on restricted networks: DHT + LSD enabled,
  plus well-known HTTP trackers appended when a magnet ships only `udp://`
  trackers.
- Same progress pipeline as direct downloads: PROBING → DOWNLOADING →
  PAUSED / COMPLETE / FAILED / CANCELLED, at 2 Hz.
- Pause keeps data on disk; resuming re-adds the magnet so libtorrent
  re-checks existing pieces instead of re-downloading.

Out (this pass):
- `.torrent` files (only magnet links are accepted).
- Seeding (the torrent is paused once complete).
- Per-file selection and multi-file MediaStore publishing: torrents land in
  the app's Downloads folder as the torrent lays them out.
- Bonding torrent traffic across Wi-Fi + cellular. libtorrent binds its own
  sockets; the swarm already parallelises across peers, so it saturates the
  active path instead. Direct links remain the bonded path.

## Behaviour and contracts

- Backend selection: `url.startsWith("magnet:")` → `TorrentEngine`, else
  `DownloadEngine`. Both implement `DownloadBackend` (pause/cancel/discard).
- Progress: `DownloadProgress` carries swarm bytes with an empty
  `bytesByTransport` (traffic is not attributable to one radio); the UI shows
  "TORRENT LIVE" / "BITTORRENT SWARM" instead of the per-network rows.
- Failure modes surfaced to the UI: missing btih, no destination folder,
  native library load failure, and "no peers" staying on PROBING (the engine
  logs state/peers/dht every 10 s for diagnosis).
- Legal/consent: torrents are user-supplied content; DualNet adds no index,
  search, or hosted catalogue, and never seeds.

## Verification

Unit-tested (JVM): magnet parsing (hex, base32, invalid), HTTP-tracker
augmentation idempotency, non-magnet pass-through.

Device (POCO 25057PC09I): **partially verified** — native libtorrent loads,
the magnet is parsed and added, the session reaches DOWNLOADING_METADATA.
Actual peer discovery and transfer could not be verified because the test
network blocks tracker hosts (HTTP 403 block page) and filters UDP, and
mobile data was disabled. Re-verify on an unrestricted network: metadata
arrival, piece download, pause/resume, completion.

```
`specs/capability-map.md`:

```md
# Capability Map: DualNet

Approved direction (Constitution v1.0.0, 2026-12-12). One spec per
module, in dependency order, each gated: specify -> plan -> tasks ->
implement. Module ids are stable and never renamed.

| Module id | Responsibility | Depends on | Spec |
|---|---|---|---|
| `network-probe` | Spike: verify simultaneous Wi-Fi + cellular on the POCO, with evidence and a PASS/FAIL/INCONCLUSIVE verdict | — | `001-network-probe` (draft) |
| `network-core` | Reusable network registry: validated/metered state, per-network client construction, network change events | `network-probe` (findings) | `specs/002-network-core` (draft) |
| `download-engine` | Plexo-inspired engine (concepts ported, MIT): Range probe + fallback, shared chunk queue, adaptive streams, gated hedges, persisted resume | `network-core` | `specs/003-download-engine` |
| `download-app` | Queue UI, foreground service, live per-network speeds, limits/schedules | `download-engine` | this app module |
| `torrent-engine` | BitTorrent as a second backend: `magnet:` links, swarm download, pause/resume, peer discovery | `download-engine` (shares `DownloadBackend`, service and progress model) | `specs/005-torrent-downloads` |

Build order: `network-probe` -> `network-core` -> `download-engine` ->
`download-app`.

Removed 2026-12-12 (Constitution v2.0.0, user decision): VPN bonding and
its multipath server are permanently out of scope. A relay detour
reduces download speed; DualNet connects directly to origin servers.

Amended 2026-12-15 (user decision): BitTorrent (`magnet:` links) was
listed as a permanent non-goal and is now an approved second backend
(`torrent-engine`, spec 005). Everything else above still holds — no
relay, no DualNet-operated server, no accounts, no VPN.

```