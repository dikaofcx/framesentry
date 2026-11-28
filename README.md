# FrameSentry

FrameSentry is a client-side Fabric mod for Minecraft Java 1.21.1. It automatically adjusts render distance when the game's frame rate is low, then gradually restores it when performance recovers. It does not replace the renderer or guarantee higher FPS: reducing render distance can help when rendering the visible world is a bottleneck, but results depend on hardware, shaders, other mods, and the scene.

## What it does

- Activates automatically when the Fabric client starts; there are no chat commands or extra setup screens.
- Samples the current FPS every 40 client ticks. Below **45 FPS**, it lowers render distance by **2 chunks** per sample. At **58 FPS or higher**, it restores **1 chunk** per sample.
- Never lowers render distance below **4 chunks**. The initial render distance is the recovery ceiling. A manual change made in-game becomes the new ceiling when detected.
- Restores the initial distance on shutdown if FrameSentry still owns the current value.
- Runs on the client only; it does not change server settings or world data.

The controller is reactive and changes settings in discrete steps. It may not help when the bottleneck is unrelated to render distance.

## Install

1. Install Fabric Loader for Minecraft **1.21.1** and a compatible Fabric API.
2. Put the `FrameSentry-0.2.0.jar` release asset in the instance's `mods` folder.
3. Launch the Fabric profile. FrameSentry starts automatically.

Requirements: Minecraft Java 1.21.1, Java 21+, Fabric Loader 0.16+, and Fabric API.

## Native helper and fallback

The release JAR includes the optional Rust JNI helper for **Linux x86_64**. On Windows, macOS, or an unsupported platform/architecture, the same distance policy runs through the Java fallback. Rust is only needed to build the native helper; it is not a runtime dependency for the fallback.

## Build and test

Build with JDK 21+:

```sh
./gradlew build
```

Skip the optional native helper and build a Java-fallback JAR:

```sh
./gradlew build -PskipRust
```

Run the Java policy tests and Rust JNI helper tests:

```sh
./gradlew test
cargo test --manifest-path rust/Cargo.toml
```

The installable JAR is written to `build/libs/framesentry-0.2.0.jar`.

## License

FrameSentry is distributed under the MIT License. See [LICENSE](LICENSE).

---

# FrameSentry (Bahasa Indonesia)

FrameSentry adalah mod Fabric sisi-klien untuk Minecraft Java 1.21.1. Mod ini menyesuaikan jarak render secara otomatis saat FPS rendah, lalu memulihkannya bertahap ketika performa membaik. Mod ini bukan pengganti renderer dan **tidak menjamin FPS akan naik**: pengurangan jarak render bisa membantu jika beban render dunia menjadi hambatan, tetapi hasilnya bergantung pada perangkat, shader, mod lain, dan kondisi permainan.

- Aktif otomatis saat klien Fabric dijalankan; tidak ada command chat atau layar pengaturan tambahan.
- FPS diperiksa setiap 40 tick klien. Di bawah **45 FPS**, jarak render turun **2 chunk** per sampel. Pada **58 FPS atau lebih**, jarak pulih **1 chunk** per sampel.
- Jarak render minimum **4 chunk**. Jarak awal menjadi batas pemulihan; perubahan manual saat bermain menjadi batas baru setelah terdeteksi.
- Jarak awal dipulihkan saat game ditutup jika nilainya masih dikendalikan FrameSentry.
- Hanya berjalan di sisi klien; tidak mengubah pengaturan server atau data dunia.

## Instalasi

Pasang Fabric Loader untuk Minecraft **1.21.1** dan Fabric API yang sesuai, lalu salin file rilis `FrameSentry-0.2.0.jar` ke folder `mods` dan jalankan profil Fabric. FrameSentry langsung aktif.

## Native dan build

JAR rilis menyertakan helper Rust JNI opsional untuk **Linux x86_64**. Di Windows, macOS, atau platform/arsitektur yang tidak didukung, algoritma yang sama berjalan lewat fallback Java. JDK 21+ diperlukan untuk build; Rust/Cargo hanya diperlukan untuk helper native. Instruksi build dan tes ada di bagian bahasa Inggris di atas.
