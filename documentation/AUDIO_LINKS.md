# Прямі посилання на аудіофайли всіх треків застосунку «відчуття.тиші»

Цей документ містить повний зведений перелік усіх аудіопосилань треків гурту
«відчуття.тиші» та проєкту «Zigmund Afraid» із застосунку, розділений на треки,
для яких інструментальні версії вже створені, та треки, які потребують створення
інструменталів (караоке-версій).

## 🛠 Технічні деталі та перевірка посилань

- **Джерело даних:** Всі аудіопосилання жорстко задекларовані у файлі
  локалізації [
  `strings.xml`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml)
  та завантажуються репозиторієм [
  `SongsRepositoryImpl.java`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java).
- **Хостинг файлів:** Dropbox (`dl.dropboxusercontent.com`) з параметром `dl=1`
  для прямих завантажень / потокового відтворення.
- **Статус і безпека:** Посилання є публічними, статичними (не тимчасовими, без
  токенів з терміном дії). Усі 29 посилань успішно пройшли перевірку та
  повертають статус **HTTP 200** із типом вмісту **audio/mpeg**.

---

## 1. Треки, для яких інструментальні версії вже зроблені / не потрібні (9 треків)

| № | Назва пісні                | Альбом         | Причина виключення             | Пряме посилання на аудіо                                                                                                | Джерело в коді                                                                                                                                                                                                                        |
|---|----------------------------|----------------|--------------------------------|-------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 1 | ゾンビ (Japanese Zombie)   | Зомбі          | Інструментал уже зроблено      | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/v1h0lfbzh7oimb7/vidchuttia_tyshi_zombi_jap.mp3?dl=1)              | [`SongsRepositoryImpl.java:60`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L60) <br> (`strings.xml:128`) |
| 2 | Зомбі (instrumental)       | Зомбі          | Вже є інструментальною версією | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/pn3bdn4erq4u1xs/vidchuttia_tyshi_zombi_instrumental.mp3?dl=1)     | [`SongsRepositoryImpl.java:61`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L61) <br> (`strings.xml:131`) |
| 3 | До Астарти                 | Злочин         | Інструментал уже зроблено      | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/efbpgqzlq5thjw5/vdchuttya_tsh_do_astart.mp3?dl=1)                 | [`SongsRepositoryImpl.java:63`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L63) <br> (`strings.xml:65`)  |
| 4 | angelscream                | Злочин         | Інструментал уже зроблено      | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/w7lf917wx95p2sh/v_dchuttya_tish_angelscream.mp3?dl=1)             | [`SongsRepositoryImpl.java:64`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L64) <br> (`strings.xml:68`)  |
| 5 | Не хотів                   | Злочин         | Інструментал уже зроблено      | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/iffhhdwy0pe8i61/vdchuttya_tish_ne_khotv.mp3?dl=1)                 | [`SongsRepositoryImpl.java:66`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L66) <br> (`strings.xml:74`)  |
| 6 | Злочин                     | Злочин         | Інструментал уже зроблено      | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/5n9pkv2zqwt8ezg/vdchuttya_tish_zlochin.mp3?dl=1)                  | [`SongsRepositoryImpl.java:67`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L67) <br> (`strings.xml:77`)  |
| 7 | шепіт                      | Bonus Track    | Інструментал уже зроблено      | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/2okcrty6yu12onu/sense_of_silence_whisper.mp3?dl=1)                | [`SongsRepositoryImpl.java:71`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L71) <br> (`strings.xml:138`) |
| 8 | Abroad                     | Zigmund Afraid | Інструментал уже зроблено      | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/bx0vcz2ph8ntngu/zigmund_afraid_abroad.mp3?dl=1)                   | [`SongsRepositoryImpl.java:74`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L74) <br> (`strings.xml:62`)  |
| 9 | Abroad (Retroflex Encoded) | Zigmund Afraid | Інструментал уже зроблено      | [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/1a1ie7j56t0bp77/zigmund_afraid_abroad_retroflex_encoded.mp3?dl=1) | [`SongsRepositoryImpl.java:75`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L75) <br> (`strings.xml:146`) |

---

## 2. Треки, що потребують створення інструменталів (20 треків)

### Альбом: Відчуття.Тиші LP

1. **Зима**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/rejj8j70vfrqkhx/vidchuttjatishi_zima.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:44`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L44), [
    `strings.xml:83`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L83)
    (`audio_winter`)

2. **Noli Respicere**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/21fq52yct8doqcs/vidchuttjatishi_noli_respicere.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:45`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L45), [
    `strings.xml:86`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L86)
    (`audio_noli_respicere`)

3. **Востаннє**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/rkyxorqro17mmpg/vidchuttjatishi_vostann.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:46`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L46), [
    `strings.xml:89`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L89)
    (`audio_last_time`)

4. **Смак Мого Забуття**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/qr89gp2hbz625r8/v_dchuttya_tish_smak_mogo_zabuttya.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:47`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L47), [
    `strings.xml:92`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L92)
    (`audio_taste_of_my_oblivion`)

5. **Промені**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/km6ghrarkxtmh8d/v_dchuttya_tish_promen.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:48`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L48), [
    `strings.xml:95`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L95)
    (`audio_rays`)

6. **Безодня**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/lomxsrjdwwu9nx1/v_dchuttya_tish_bezodnya.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:49`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L49), [
    `strings.xml:98`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L98)
    (`audio_abyss`)

7. **Не край**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/9aotpzh7bih21sz/v_dchuttya_tish_ne_kraj.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:50`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L50), [
    `strings.xml:101`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L101)
    (`audio_not_the_end`)

8. **Знову Страх**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/q8fajbsf4mei35s/v_dchuttya_tish_znovu_strah.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:51`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L51), [
    `strings.xml:104`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L104)
    (`audio_fear_again`)

9. **Навпіл**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/vdks9vbgxpagu3l/vidchuttjatishi_navpil.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:52`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L52), [
    `strings.xml:107`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L107)
    (`audio_in_half`)

10. **Зап'ястя**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/10z7nl8nrs31cx0/v_dchuttya_tish_zapyastya.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:53`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L53), [
    `strings.xml:110`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L110)
    (`audio_wrist`)

11. **Падаю**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/uwm86lkgg7yhiae/vidchuttjatishi_padaju.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:54`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L54), [
    `strings.xml:113`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L113)
    (`audio_falling`)

12. **Навесні**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/ws2eqsqpz0k9c4g/vidchuttjatishi_navesni.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:55`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L55), [
    `strings.xml:116`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L116)
    (`audio_in_the_spring`)

13. **Алєся (Пєсняри cover)**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/euvixrmvq1mz298/v_dchuttya_tish_alesya.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:56`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L56), [
    `strings.xml:119`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L119)
    (`audio_alesia`)

### Альбом: Зомбі

14. **Зомбі**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/nruud0f79562bbd/vdchuttya_tish_zomb.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:58`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L58), [
    `strings.xml:122`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L122)
    (`audio_zombi`)

15. **Зомбі (aContrari Post-Apocalyptic Dubstep Mix)**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/ujmilm6ag09nmy9/vdchuttya_tish_zomb_acontrari_post_apocalyptic_dubstep_mix.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:59`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L59), [
    `strings.xml:125`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L125)
    (`audio_zombi_dubstep`)

### Альбом: Злочин

16. **Зомбі (album version)**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/lnd6w3j6ii3hbe5/vdchuttya_tish_zomb.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:65`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L65), [
    `strings.xml:71`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L71)
    (`audio_zombi_album_version`)

### Альбом: Bonus Track

17. **Noli Respicere (Culturno rmx)**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/858ck6l24awaehp/v_dchuttya_tish_noli_respicere_culturno_rmx_dub_step_ukraine.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:69`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L69), [
    `strings.xml:80`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L80)
    (`audio_noli_respicere_rmx`)

18. **Відлітай (demo)**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/uekwyrwmdlbyxxs/sense_of_silence_fly_away.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:70`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L70), [
    `strings.xml:134`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L134)
    (`audio_fly_away`)

19. **Число ненависті**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/6chfkej0hugac0z/sense_of_silence_hate_number.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:72`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L72), [
    `strings.xml:142`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L142)
    (`audio_hate_number`)

### Альбом: Zigmund Afraid

20. **Pleasure was mine (∞)**
  - **Пряме посилання на
    аудіо**: [🔗 Відкрити MP3](https://dl.dropboxusercontent.com/s/5960o0g06ejai9m/zigmund_afraid_pleasure_was_mine.mp3?dl=1)
  - **Джерело в коді**: [
    `SongsRepositoryImpl.java:76`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/java/io/github/turskyi/data/repository/SongsRepositoryImpl.java#L76), [
    `strings.xml:149`](file:///Users/dmytro/development/Android/Java/personal/production_projects/SenseOfSilence/data/src/main/res/values/strings.xml#L149)
    (`audio_pleasure_was_mine`)
