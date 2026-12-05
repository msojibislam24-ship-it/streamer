# Streamer

Android app that runs **CloudStream extensions** (.cs3) and Stremio add-ons — rebuilt on the
[Stream Goat](https://github.com/sherazi5110/stream-goat) architecture, which compiles the
CloudStream library from pinned upstream source so extensions keep exact binary compatibility.

Since v12 the app has its own brand: the monoline "S" mark, intro, launcher icons, TV banner
and offline state are Streamer's own (the [glyph geometry](android/app/src/main/java/io/github/sherazi5110/cloudstream/ui/Brand.kt)
is point-symmetric by construction).

Based on Stream Goat by Syed Ali Hamza (GPL-3.0, see LICENSE). CloudStream library source from
[recloudstream/cloudstream](https://github.com/recloudstream/cloudstream) (GPL-3.0).

## How the build works

The CloudStream `library` (the exact API every .cs3 extension is compiled against) is **not** a
Maven/JitPack dependency here — CI clones it at a pinned commit and compiles it from source:

```bash
./scripts/fetch-upstream.sh     # clones recloudstream/cloudstream + NiceHttp into upstream/
cd android
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew assembleRelease
```

APKs land in `android/app/build/outputs/apk/release/` (one per CPU type + a universal one).
On GitHub, every push to `main` builds automatically (`.github/workflows/android.yml`) and
publishes the universal APK to a release tagged `v12.0.<run number>` — the same version the
APK reports, so the app's in-app update check can compare releases.

## Adding extension repositories

In the app: Settings → Extensions → add a CloudStream repository URL (any repo the official
CloudStream app accepts, e.g. `https://cs.repo/` shortcodes work too). The app ships with no
sources; you add your own and are responsible for what you play.
