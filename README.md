# KempusBell

Jadual kuliah, peringatan kelas dan penjejak tugasan untuk pelajar universiti, dengan reka bentuk
**Liquid Glass** dan sync dua hala dengan **Google Calendar**.

> Status: penulisan semula sedang berjalan. Lihat [Pelan](#pelan) di bawah.

## Ciri

- Jadual kelas mingguan (kuliah, makmal, tutorial, seminar, studio)
- Tugasan, kuiz dan peperiksaan dengan tarikh akhir
- Peringatan automatik sebelum kelas dan tarikh akhir, kekal selepas reboot
- 4 widget skrin utama
- Pop-up "Dynamic Island" (pilihan)
- Sync dua hala dengan Google Calendar (pilihan, app berfungsi penuh tanpa log masuk)
- Bahasa Melayu dan English, tema cerah/gelap, tiga gaya kaca (Liquid, Frosted, Solid)

## Seni bina

Offline-first, MVVM + aliran data satu hala, dipecahkan kepada modul:

```
app/                    Application, MainActivity, navigasi peringkat atas
core/model              Model domain (ClassSession, StudyTask, UserPreferences)
core/common             Dispatcher, Clock, skop aplikasi
core/database           Room: entiti, DAO, migrasi
core/datastore          DataStore: tetapan pengguna
core/data               Repository (satu-satunya pintu ke data untuk UI)
core/designsystem       Tema, komponen Liquid Glass, ikon
core/notifications      Alarm, notifikasi, Dynamic Island
core/sync               Log masuk Google dan sync Google Calendar (WorkManager)
feature/today           Skrin "Hari ini"
feature/timetable       Jadual mingguan
feature/tasks           Tugasan dan peperiksaan
feature/settings        Tetapan
feature/onboarding      Persediaan kali pertama
widget/                 Widget skrin utama (Jetpack Glance)
build-logic/            Convention plugin Gradle
```

Stack: Kotlin, Jetpack Compose, Material 3, Hilt, Room, DataStore, WorkManager, Navigation
Compose (type-safe), Glance, kotlinx.serialization.

## Build

Perlu JDK 17+ dan Android SDK (platform 37).

```bash
./gradlew :app:assembleDebug        # APK debug
./gradlew testDebugUnitTest         # unit test
```

## Kredit

- Liquid Glass: [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) (Apache 2.0)
- Ikon: [Lucide](https://lucide.dev) (ISC), [Ionicons](https://ionic.io/ionicons) (MIT),
  [Material Symbols](https://github.com/google/material-design-icons) (Apache 2.0)

## Pelan

| Fasa | Skop | Status |
|---|---|---|
| A | Scaffold projek modular, CI | Siap |
| B | Design system: tema, komponen Liquid Glass, ikon | |
| C | Data: Room, DataStore, repository | |
| D | Skrin: Hari ini, Jadual, Tugasan, Tetapan, Onboarding | |
| E | Alarm, notifikasi, Dynamic Island | |
| F | Widget (Glance) | |
| G | Sync Google Calendar | |
| H | Polish, aksesibiliti, release | |
