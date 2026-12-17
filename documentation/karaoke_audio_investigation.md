# Investigation Report: Karaoke vs Original Audio Storage & Playback

## 1. Current Model

### A. Number of Audio URLs & Naming Conventions

- **Android App:** Each song has up to two audio references:
    1. **Original audio:** Declarative links (`audioLink`), hosted on Dropbox
       (`https://dl.dropboxusercontent.com/s/...`).
    2. **Karaoke audio:** Instrumental links (`instrumentalUrl`), constructed
       via constant `KARAOKE_BASE_URL`
       (`https://raw.githubusercontent.com/Turskyi/sensilence/main/public/audio/karaoke/`)
       and localized filenames (e.g., `zima-instrumental.mp3`,
       `abroad-instrumental.mp3`).
- **Website / Backend (Next.js & Prisma):** Each song record in the database has
  **two separate explicit URL fields**:
    - `audioUrl`: Original streaming URL.
    - `karaokeAudioUrl`: Karaoke / instrumental URL (`null` if unavailable).

---

### B. Exact Field Names & Example Song

- **Android (`Song.java`):**
    - `audioLink` (getter: `getAudioLink()`)
    - `instrumentalUrl` (getter: `getInstrumentalUrl()`)
- **Website Prisma Schema (`schema.prisma`):**
    - `audioUrl`
    - `karaokeAudioUrl`
- **Real Example Song (`Зима` / Winter):**
    - **Title:** `Зима`
    - **Original Audio URL (`audioLink` / `audioUrl`):**
      `https://dl.dropboxusercontent.com/s/rejj8j70vfrqkhx/vidchuttjatishi_zima.mp3?dl=1`
    - **Karaoke Audio URL (`instrumentalUrl` / `karaokeAudioUrl`):**
      `https://raw.githubusercontent.com/Turskyi/sensilence/main/public/audio/karaoke/zima-instrumental.mp3`

---

### C. Website Prisma Schema & Seed DB

- **Prisma Schema (`prisma/schema.prisma`):**
  ```prisma
  model Song {
    id              String  @id @default(cuid())
    title           String
    trackNumber     Int     @default(1)
    coverUrl        String?
    audioUrl        String?
    karaokeAudioUrl String?
    lyrics          String?
    band            Band    @default(SENSE_OF_SILENCE)
    albumId         String
    album           Album   @relation(fields: [albumId], references: [id], onDelete: Cascade)
    ...
  }
  ```
- **Karaoke field status:** `Song` **already has** `karaokeAudioUrl` alongside
  `audioUrl`.

---

### D. Karaoke Toggle & Position Preservation Behavior

- **Android (`PlaybackController.java#L302-350`):**
    - Retrieves current playback position in milliseconds:
      `long positionMs = Math.max(0L, controller.getCurrentPosition());`
    - Toggles the media item between original and karaoke via
      `toMediaItem(song, enableKaraoke)`.
    - Re-sets the queue/items with
      `controller.setMediaItems(updatedItems, currentIndex, positionMs); controller.prepare();`
      and calls `controller.play()` if it was playing. ExoPlayer handles
      seamless repositioning and buffering.
- **Website (`SongItem.tsx#L112-132`):**
    - Captures current time:
      `const position = pendingSwitch?.position ?? audio?.currentTime ?? playbackPosition;`
    - Pauses current playback, updates `activeTrack` state (which switches
      `currentAudioUrl`).
    - In `onLoadedMetadata` of the new `<audio>` element, sets
      `audio.currentTime = nextPosition;` and resumes playback (`audio.play()`).

---

### E. Audio Hosting & Base URLs

- **Originals:** Dropbox (`https://dl.dropboxusercontent.com/s/...` with
  `dl=1`).
- **Karaoke Files:** GitHub Raw
  (`https://raw.githubusercontent.com/Turskyi/sensilence/main/public/audio/karaoke/`).
- **Storage:** They are hosted in **different locations** (Dropbox for
  originals, GitHub repository for karaoke instruments).

---

### F. Zigmund Afraid (English Side Project)

- Uses the **same** audio/song model (`Song.java` / `Song` Prisma model).
- Contains **both** original and karaoke versions for some tracks (e.g.,
  `Abroad` and `Abroad (Retroflex Encoded)` / `Pleasure was mine`), while some
  tracks have original audio only (`karaokeAudioUrl = null`).

---

### G. What is Missing for iOS?

To support seamless same-moment karaoke switching on iOS, the following are
needed:

1. **Backend API Endpoint:** An HTTP API (e.g., `GET /api/songs` or
   `GET /api/albums`) returning JSON with `audioUrl` and `karaokeAudioUrl` for
   each song.
2. **iOS Data Model (`Song` struct):**
    - Properties: `id`, `title`, `trackNumber`, `coverUrl`, `audioUrl`,
      `karaokeAudioUrl`, `lyrics`, `albumId`.
3. **iOS Player Controller (`AVPlayer` / `AVQueuePlayer`):**
    - Track `isKaraokeEnabled: Bool` state.
    - When toggling karaoke:
        - Capture current time: `let currentTime = player.currentTime()`
        - Swap source URL (`AVPlayerItem(url: newURL)`)
        - Seek to exact time:
          `player.seek(to: currentTime, toleranceBefore: .zero, toleranceAfter: .zero)`
        - Resume playback: `player.play()`

---

## 2. Evidence (Files & Lines)

- [
  `SongsRepositoryImpl.java`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L21-L89):
  Defines `KARAOKE_BASE_URL` and maps original `audioLink` and karaoke urls.
- [
  `AUDIO_LINKS.md`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/AUDIO_LINKS.md#L1-L210):
  Full inventory and documentation of audio links and hosting.
- [
  `Song.java`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/domain/src/main/java/io/github/turskyi/domain/entities/pojo/Song.java#L30-L70):
  Android domain entity fields `audioLink` and `instrumentalUrl`.
- [
  `PlaybackController.java`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/presentation/src/main/java/com/music/android/sensilence/player/PlaybackController.java#L302-L350):
  Android ExoPlayer karaoke toggle and position preservation logic.
- [
  `schema.prisma`](file:///Users/dmytro/development/web/nextjs/sensilence/prisma/schema.prisma#L45-L63):
  Prisma `Song` model with `audioUrl` and `karaokeAudioUrl`.
- [
  `seed.mjs`](file:///Users/dmytro/development/web/nextjs/sensilence/prisma/seed.mjs#L1-L150):
  Database seed data containing songs with original and karaoke audio paths.
- [
  `SongItem.tsx`](file:///Users/dmytro/development/web/nextjs/sensilence/app/[lang]/ (main)/songs/SongItem.tsx#L45-L135):
  Web React component handling `activeTrack`, `currentAudioUrl`, position
  preservation, and `audio.currentTime` seeking on track switch.

---

## 3. Recommended Model for iOS (JSON Shape)

```json
{
  "id": "cmx2sgg2u00037kn17eufmur4",
  "title": "Зима",
  "trackNumber": 1,
  "coverUrl": "https://dl.dropboxusercontent.com/s/gc2kdydcrt9c9um/logo_black.webp?dl=1",
  "audioUrl": "https://dl.dropboxusercontent.com/s/rejj8j70vfrqkhx/vidchuttjatishi_zima.mp3?dl=1",
  "karaokeAudioUrl": "https://raw.githubusercontent.com/Turskyi/sensilence/main/public/audio/karaoke/zima-instrumental.mp3",
  "lyrics": "...",
  "band": "SENSE_OF_SILENCE"
}
```
