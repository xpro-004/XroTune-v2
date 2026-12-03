# XroTune — repository notes

Android YouTube Music client. Kotlin + Compose, `com.xrotune.app`, minSdk 24 / target 36.

## Build

```bash
export JAVA_HOME=/workspace/tools/jdk-17.0.21.1+2
export ANDROID_HOME=/workspace/tools/android-sdk
/workspace/tools/gradle-9.3.1/bin/gradle --no-daemon :app:assembleDebug
```

APK → `app/build/outputs/apk/debug/app-debug.apk` (17.6 MB, unminified) or
`app/build/outputs/apk/release/app-release.apk` (4 MB, R8 + resource shrinking). `compileDebugKotlin` (~40 s) is enough for
fast iteration; `assembleDebug` (~100 s) validates the manifest merger.

## Playback architecture

Two foreground services, deliberately shaped like Spotify's:

| Component | Role |
|---|---|
| `player/PlaybackService` | `MediaSessionService`, `foregroundServiceType=mediaPlayback`. Promotes itself to foreground in `onCreate` with a placeholder notification on the same notification id Media3 later takes over (otherwise the 5 s `startForegroundService` deadline kills the process while the stream URL is still resolving). `START_STICKY`, survives task removal while the queue is non-empty. |
| `player/PlaybackKeeperService` | Silent `mediaPlayback\|dataSync` service holding process priority for the whole session, mirroring `com.spotify.musicappplatform.state.foregroundkeeperservice`. Stopped only when playback is explicitly stopped. |
| `MusicPlaybackCoordinator` (in `player/MusicPlayerManager.kt`) | Queue state, resolve-and-start, `PlaybackStateStore` persistence, resolve cache + 10 s timeout + retry, next-track prefetch. |
| `player/PlaybackDiagnostics` | Records why the last session ended; surfaced at the bottom of the Downloads screen. |

Stream URLs are scraped live, so never let playback wait on an unbounded resolve — that was the
original "music keeps stopping" bug.

## Verifying playback survives on device

```bash
adb shell dumpsys activity services com.xrotune.app   # both services should be foreground
adb logcat -b crash | grep ForegroundService           # should stay empty
adb shell am kill com.xrotune.app                      # playback should keep going
```

## Conventions

- Theme tokens live in `ui/theme/Encore` (`colors`, `typography`, `shapes`); new screens use them,
  not raw hex.
- Radii scale is 2/4/6/8/16 dp; no gradients, flat fills only.

## APK size

Keep it small:

- Icons come from `ui/components/XroIcons.kt` (generated from the official Material SVG set).
  Do **not** add `material-icons-extended` back — it costs ~11k classes and ~30 MB of dex.
- Release runs R8 with `isShrinkResources`; `app/proguard-rules.pro` holds the Moshi,
  Retrofit, Room and media3 keeps. Re-run `assembleRelease` after adding any
  reflection-based library and check `app/build/outputs/mapping/release/` for warnings.

## Working agreement (set by the owner)

The owner drives. Do **exactly** what is asked, nothing more.

- **Never build, compile, run tests, sign, bump the version, commit, push or publish a
  release unless the owner explicitly asks for that step.** Reading code, probing the API
  with curl and explaining are fine; anything that produces or ships an artifact is not.
- If a task looks like it needs several steps, state the plan and the open questions
  **first**, wait for a go-ahead, then do only the agreed part.
- Do not "helpfully" fix adjacent problems. Report them and stop.
- Report findings with evidence (status codes, file:line), not opinions.
