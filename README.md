# Space Invaders Android

Joc Space Invaders pentru Android, scris în Java cu SurfaceView/Canvas — fără librării externe.

## Caracteristici

- **3 tipuri de extratereștri** cu animații și puncte diferite (10 / 20 / 30 pt)
- **Nivele progresive** — viteza și frecvența atacului cresc cu fiecare nivel
- **Efecte vizuale** — explozii, stele animate, glow pe proiectile
- **Controale touch** — butoane Left / Right / Fire pe ecran, multi-touch
- **HUD complet** — scor, record (salvat local), nivel, vieți rămase
- **Ecran plin** (fullscreen portrait)

## Structura proiectului

```
app/src/main/java/com/example/spaceinvaders/
├── MainActivity.java   — Activity, lifecycle pause/resume
├── GameView.java       — SurfaceView, game loop 60 FPS, input touch
├── Player.java         — Nava jucătorului
├── Invader.java        — Extratereștri (3 tipuri vizuale)
├── Bullet.java         — Proiectile jucător & inamici
└── Explosion.java      — Efect explozie cu fade-out
```

## Cum se compilează

### Cerințe
- Android Studio (Hedgehog+) sau Gradle 8.2+
- JDK 8+
- Android SDK 34, min SDK 21 (Android 5.0+)

### Build
```bash
./gradlew assembleDebug
# APK-ul va fi la: app/build/outputs/apk/debug/app-debug.apk
```

### Instalare directă pe dispozitiv
```bash
./gradlew installDebug
```

## Controale

| Buton | Acțiune |
|-------|---------|
| `<`   | Mișcă stânga |
| `>`   | Mișcă dreapta |
| `FIRE`| Trage |

Atinge orice parte a ecranului pentru a trece prin meniuri.
