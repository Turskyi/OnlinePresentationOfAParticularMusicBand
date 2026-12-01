# Прямі посилання на аудіофайли треків без слів (Додаток: com.music.android.sensilence)

Цей документ містить інформацію про джерела та прямі посилання на аудіофайли для
пісень гурту «Відчуття.Тиші» та проєкту «Zigmund Afraid», які не мають текстів у
додатку.

## Таблиця треків

| № | Назва пісні (у додатку)    | Альбом         | Тривалість                                         | Пряме посилання на аудіо                                                                                                | Джерело в коді (файл і рядок)                                                                                                                                                                                                         | Статус перевірки                 |
|---|----------------------------|----------------|----------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------|
| 1 | ゾンビ                     | Зомбі          | Не вказано в коді (визначається динамічно плеєром) | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/v1h0lfbzh7oimb7/vidchuttia_tyshi_zombi_jap.mp3?dl=1)              | [`SongsRepositoryImpl.java:61`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L61) <br> (`strings.xml:107`) | Перевірено успішно (HTTP 200 OK) |
| 2 | До Астарти                 | Злочин         | Не вказано в коді (визначається динамічно плеєром) | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/efbpgqzlq5thjw5/vdchuttya_tsh_do_astart.mp3?dl=1)                 | [`SongsRepositoryImpl.java:65`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L65) <br> (`strings.xml:88`)  | Перевірено успішно (HTTP 200 OK) |
| 3 | angelscream                | Злочин         | Не вказано в коді (визначається динамічно плеєром) | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/w7lf917wx95p2sh/v_dchuttya_tish_angelscream.mp3?dl=1)             | [`SongsRepositoryImpl.java:66`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L66) <br> (`strings.xml:91`)  | Перевірено успішно (HTTP 200 OK) |
| 4 | Не хотів                   | Злочин         | Не вказано в коді (визначається динамічно плеєром) | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/iffhhdwy0pe8i61/vdchuttya_tsh_ne_khotv.mp3?dl=1)                  | [`SongsRepositoryImpl.java:68`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L68) <br> (`strings.xml:97`)  | Перевірено успішно (HTTP 200 OK) |
| 5 | Злочин                     | Злочин         | Не вказано в коді (визначається динамічно плеєром) | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/5n9pkv2zqwt8ezg/vdchuttya_tish_zlochin.mp3?dl=1)                  | [`SongsRepositoryImpl.java:69`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L69) <br> (`strings.xml:100`) | Перевірено успішно (HTTP 200 OK) |
| 6 | шепіт                      | Bonus Track    | Не вказано в коді (визначається динамічно плеєром) | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/2okcrty6yu12onu/sense_of_silence_whisper.mp3?dl=1)                | [`SongsRepositoryImpl.java:74`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L74) <br> (`strings.xml:118`) | Перевірено успішно (HTTP 200 OK) |
| 7 | Abroad                     | Zigmund Afraid | Не вказано в коді (визначається динамічно плеєром) | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/bx0vcz2ph8ntngu/zigmund_afraid_abroad.mp3?dl=1)                   | [`SongsRepositoryImpl.java:77`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L77) <br> (`strings.xml:85`)  | Перевірено успішно (HTTP 200 OK) |
| 8 | Abroad (Retroflex Encoded) | Zigmund Afraid | Не вказано в коді (визначається динамічно плеєром) | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/1a1ie7j56t0bp77/zigmund_afraid_abroad_retroflex_encoded.mp3?dl=1) | [`SongsRepositoryImpl.java:78`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L78) <br> (`strings.xml:124`) | Перевірено успішно (HTTP 200 OK) |

## Технічні деталі джерела

- **Джерело даних:** Всі аудіопосилання жорстко задекларовані у файлі
  локалізації [
  `strings.xml`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml)
  та завантажуються репозиторієм [
  `SongsRepositoryImpl.java`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java).
- **Хостинг файлів:** Dropbox (`dl.dropboxusercontent.com`) з параметром `dl=1`
  для прямих завантажень / потокового відтворення.
- **Авторизація:** Посилання є публічними та не потребують додаткової
  авторизації чи тимчасових токенів.
