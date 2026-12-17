# AI Coding Guide

## Project overview

- Java Android app for the Sense of Silence and Zigmund Afraid music catalogs.
- Modules: `presentation` (Android UI and app services), `data` (Room and
  Retrofit implementations), and `domain` (interfaces and models).
- Architecture is MVVM plus use-case/repository boundaries. `presentation`
  depends on `domain` and `data`; `data` depends on `domain`; `domain` contains
  no Android framework types.
- Central Gradle catalog: `gradle/libs.versions.toml`. Version/source levels and
  shared dependencies are in `build.gradle`.

## Build and test

- Use `./gradlew assembleDebug` for a normal app build.
- Use `./gradlew presentation:test` for presentation JVM tests.
- Use `./gradlew test` for all module JVM tests.
- Use `./gradlew bundleRelease` for the release AAB used by Codemagic.
- Use `./gradlew connectedAndroidTest` only when an emulator/device is
  available; there are currently very few instrumented-test dependencies.
- The presentation module targets Java 11; the data Android library targets Java
  17; the domain Java library targets Java 11.
- Keep release signing and secrets out of source control. Codemagic creates
  `key.properties` and `presentation/build.gradle` consumes it. Local signing
  variables are read from `key.properties` or root `env.*`/environment
  properties in `build.gradle`.
- Do not edit generated view-binding, generated Room, or build output files.

## Architecture and data flow

- Domain contracts live in `domain/src/main/java/io/github/turskyi/domain`:
    - `repository/SongsRepository.java` defines repository operations.
    - `usecase/GetSongsUseCase.java` defines the presentation-facing use case.
    - `entities/pojo/Song.java` and `entities/enums/Album.java` are shared
      models.
- Data implementations live in `data/src/main/java/io/github/turskyi/data`:
    - `local/AppDatabase.java`, `local/*Dao.java`, and `local/entity/*`
      implement Room persistence.
    - `remote/SensilenceApiService.java` and `remote/dto/*` implement Retrofit
      data access.
    - `repository/SongsRepositoryImpl.java` implements cache-first/offline
      fallback behavior.
    - `repository/NetworkBoundResource.java` coordinates cached and remote
      results.
- Presentation code lives under
  `presentation/src/main/java/com/music/android/sensilence`:
    - `features/home/MainActivity.java` hosts the two-band `ViewPager2`
      navigation.
    - `features/senseofsilence/` and `features/zigmundafraid/` contain feature
      UI and ViewModels.
    - `common/` contains shared UI/models; `player/` contains Media3 playback;
      `features/widget/` contains app widgets.
- Bind domain interfaces to implementations with Hilt `@Binds` modules in
  `presentation/src/main/java/com/music/android/sensilence/di/RepositoryModule.java`
  and `UseCaseModule.java`.
- Hilt is configured in `App.java`, `NetworkModule.java`, and the DI modules
  under `presentation/src/main/java/com/music/android/sensilence/di/`.

## State, UI, and asynchronous patterns

- Android entry points use `@AndroidEntryPoint`; application setup uses
  `@HiltAndroidApp`; ViewModels use `@HiltViewModel` and constructor `@Inject`.
- ViewModels extend `BaseViewModel`, add RxJava `Disposable` instances to
  `CompositeDisposable`, and clear it in `onCleared()`.
- Expose state from ViewModels as `LiveData`; when RxJava callbacks arrive, post
  values with `postValue` rather than mutating UI objects directly.
- Inflate XML views through generated binding classes, for example
  `ActivityMainBinding.inflate(...)` and
  `FragmentSenseOfSilenceBinding.inflate(...)`; do not add new `findViewById`
  usage when a binding is available.
- Main navigation uses `ViewPager2`, `FragmentStateAdapter`
  (`MusicBandPageAdapter`), and `TabLayoutMediator`. It has no Jetpack
  Navigation graph.
- Feature activities receive album selection through
  `SenseOfSilenceFragment.EXTRA_ALBUM` and `Album` values rather than
  introducing a separate route system.
- Preserve existing album and band enum names in `domain/entities/enums/`; UI
  text for them comes from localized resources.

## Room and network conventions

- Database name and schema version are defined by `NetworkModule.java` and
  `AppDatabase.java`. The database is `songs.db`, and Room migration 1→2 is
  explicitly installed.
- Add schema changes only with a matching migration in `AppDatabase.java`; do
  not silently rely on destructive migration.
- Retrofit endpoints are defined in `SensilenceApiService.java` and use Gson
  plus `RxJava3CallAdapterFactory`.
- Network responses use DTOs in
  `data/src/main/java/io/github/turskyi/data/remote/dto/`; map them to
  `SongEntity` or `AlbumEntity` before Room writes and to domain `Song` objects
  before presentation use.
- Preserve the repository fallback contract: read Room first, fetch songs and
  albums remotely, save a successful album-specific refresh, and return cached
  songs on network failure. If Room cannot be read, return the album-specific
  hardcoded fallback without refreshing. Empty or failed refreshes use the
  hardcoded fallback rather than stale cache in the current implementation.
- Keep hardcoded fallback resources and URL construction in
  `SongsRepositoryImpl.fetchSongsForAlbum(...)`/`createSong(...)`; fallback
  entries are not written to Room.

## Resources and playback

- Resource locales are restricted to `en` and `uk` in
  `presentation/build.gradle`.
- Keep localized user-facing text in
  `presentation/src/main/res/values*/strings.xml` and album/band song resources
  used by the data fallback in `data/src/main/res/values*/strings.xml`.
- Image and audio references are resource IDs for the legacy fallback, while
  remote DTOs may provide `coverUrl`, `audioUrl`, `lyrics`, and
  `karaokeAudioUrl` strings.
- Playback is implemented by `PlaybackService.java` and
  `PlaybackController.java` using Jetpack Media3.
  `PlaybackController.isSameSong(...)` identifies songs by audio link.
- Widget classes are under
  `presentation/src/main/java/com/music/android/sensilence/features/widget/`;
  changes to widget pinning or localized refresh behavior may require matching
  manifest receivers and XML metadata under `presentation/src/main/res/xml/`.

## Tests

- JVM unit tests live under
  `presentation/src/test/java/com/music/android/sensilence/` and use JUnit 4
  (`org.junit.Test`). The only currently discoverable tests cover domain model
  behavior, lyric catalog behavior, and `PlaybackController` matching.
- Example test style: `PlaybackControllerTest.java` uses static JUnit assertions
  and package-specific test names such as `isSameSong_matchesByAudioLink`.
- Add Android instrumentation tests under `presentation/src/androidTest/java/`
  when device/framework behavior is required; neither data nor domain currently
  contains discoverable unit-test source sets.
- Run `./gradlew presentation:test` after changing presentation/domain models or
  playback behavior, and `./gradlew test` for cross-module changes.

## Dependency and release conventions

- Prefer version-catalog aliases (`libs.retrofit`, `libs.room.runtime`,
  `libs.hilt.android`) instead of adding literal versions to module build files.
- Shared Android SDK values live in `build.gradle`; compile SDK is 37, minimum
  SDK is 24, and target SDK is 37.
- Release builds enable R8 and resource shrinking in
  `presentation/build.gradle`. Update `presentation/proguard-rules.pro` and test
  release behavior when a reflection, Hilt, Retrofit, Room, Glide, or Media3
  change needs keep rules.
- Firebase plugins and configuration are part of the presentation module,
  including Analytics, Crashlytics, Performance, Messaging, and
  `google-services.json`.
- Codemagic (`codemagic.yaml`) runs `./gradlew bundleRelease` for pushes to
  `master` and publishes
  `presentation/build/outputs/bundle/release/presentation-release.aab` to Google
  Play production.

## Lyrics & Content Source of Truth

- [https://github.com/Turskyi/sensilence/blob/main/data/songs.json](https://github.com/Turskyi/sensilence/blob/main/data/songs.json)
  is the source of truth for all lyrics and song metadata. Do not sync lyrics or
  song data from the Android version anymore.
- All fallback data must be in sync with
  `/Users/dmytro/development/web/nextjs/sensilence/data/songs.json`.

### File Maintenance & Guidelines Limit

- The `AGENTS.md` file must never exceed 200 lines, and this rule must always be
  placed at the very end of the file (and must not be placed below line 200). If
  a new rule needs to be added, concise existing content or remove less critical
  rules to remain strictly under the 200 line limit.