# FrameSentry — Fabric FPS Booster

FrameSentry is an **automatic FPS booster** for Minecraft Java **1.21.1**. Install the JAR in `mods` and launch the Fabric profile: it starts tuning automatically when a world is open. It monitors the active FPS target and adjusts real Minecraft performance options together, one step at a time, to reduce rendering and simulation work.

## Performance features

When FPS stays below its target for the configured number of samples, FrameSentry lowers every enabled option by one step. It repeats this as needed, then restores options gradually after FPS returns to target:

- Render distance and simulation distance
- Entity render distance
- Particle amount and cloud quality
- Graphics mode and ambient occlusion
- Entity shadows and biome blend radius

At default settings, the target follows the Minecraft frame cap, or the display refresh rate when VSync is on; the default headroom is zero, so it aims for the full cap. A fixed target and a headroom margin are configurable. FrameSentry never changes the FPS cap or VSync itself.

It remembers the values active when a world session begins. A setting changed manually during play becomes its new restore point. Leaving the world restores settings still owned by FrameSentry. The mod has no chat commands and requires no setup screen.

## Configuration

On first launch, FrameSentry creates `config/framesentry.properties`. Edit the file and restart Minecraft to apply changes. Set `enabled=false` to pause automatic tuning. Each `optimize_*` setting can be turned off independently; for example, set `optimize_simulation_distance=false` if the mod should not adjust simulation distance.

Important settings:

- `target_fps=0`: follow the game's cap/display refresh; use a positive number for a fixed target.
- `auto_headroom_percent=0`: leave a margin below the automatic target when desired.
- `sample_ticks`, `low_fps_samples`, `recovery_samples`: tune how quickly the mod reacts.
- `min_render_distance`, `min_simulation_distance`, `min_entity_distance`, `entity_distance_step`, `min_biome_blend`: choose quality floors and adjustment size.

## Install

1. Install Fabric Loader and a compatible Fabric API for Minecraft **1.21.1**.
2. Put `framesentry-0.3.0.jar` in the instance's `mods` folder.
3. Launch the Fabric profile. The booster activates automatically in a world and creates its config file.

Requirements: Minecraft Java 1.21.1, Java 21+, Fabric Loader 0.16+, and Fabric API. The mod is pure Java, with no OS-specific native binaries, so it follows the platforms supported by the Minecraft/Fabric Java runtime.

## Build and test

```sh
./gradlew clean build
./gradlew test
```

The installable JAR is written to `build/libs/framesentry-0.3.0.jar`.

## License

FrameSentry is distributed under the MIT License. See [LICENSE](LICENSE).

---

# FrameSentry — FPS Booster Fabric

FrameSentry adalah **FPS booster otomatis** untuk Minecraft Java **1.21.1**. Taruh JAR di folder `mods`, jalankan profil Fabric, dan mod langsung aktif saat masuk dunia. Mod memantau target FPS lalu menyesuaikan opsi performa Minecraft sungguhan secara bersamaan dan bertahap untuk mengurangi beban render serta simulasi.

## Fitur peningkatan FPS

Kalau FPS terus di bawah target selama jumlah sampel yang ditentukan, FrameSentry menurunkan setiap opsi aktif satu tingkat. Proses berulang sesuai kebutuhan, lalu opsi dipulihkan bertahap saat FPS kembali ke target:

- Jarak render dan jarak simulasi
- Jarak render entity
- Jumlah partikel dan kualitas awan
- Mode grafis dan ambient occlusion
- Bayangan entity dan radius blend biome

Secara default target mengikuti cap FPS Minecraft, atau refresh rate layar saat VSync aktif. Headroom default nol, jadi targetnya cap penuh. Target tetap dan jarak aman bisa diatur. FrameSentry tidak mengubah cap FPS atau VSync.

Nilai yang aktif saat sesi dunia dimulai disimpan sebagai acuan. Kalau pemain mengubah setting manual, nilai baru menjadi acuan pemulihan. Saat keluar dunia, mod mengembalikan opsi yang masih dikendalikannya. Tidak ada command chat atau layar setup.

## Konfigurasi

Pada peluncuran pertama, FrameSentry membuat `config/framesentry.properties`. Edit file lalu restart Minecraft untuk menerapkan perubahan. Isi `enabled=false` untuk mematikan tuning otomatis. Setiap opsi `optimize_*` bisa dinonaktifkan sendiri; misalnya set `optimize_simulation_distance=false` kalau jarak simulasi tidak boleh diubah.

Pengaturan utama:

- `target_fps=0`: ikuti cap game/refresh rate; isi angka positif untuk target tetap.
- `auto_headroom_percent=0`: beri jarak aman di bawah target otomatis jika diinginkan.
- `sample_ticks`, `low_fps_samples`, `recovery_samples`: atur kecepatan respons mod.
- `min_render_distance`, `min_simulation_distance`, `min_entity_distance`, `entity_distance_step`, `min_biome_blend`: atur batas kualitas dan besar langkah.

## Instalasi

1. Pasang Fabric Loader dan Fabric API yang cocok untuk Minecraft **1.21.1**.
2. Salin `framesentry-0.3.0.jar` ke folder `mods` instance.
3. Jalankan profil Fabric. Booster otomatis aktif saat masuk dunia dan membuat file config.

Syarat: Minecraft Java 1.21.1, Java 21+, Fabric Loader 0.16+, dan Fabric API. Mod ini Java murni tanpa binary khusus OS, mengikuti platform yang didukung runtime Java Minecraft/Fabric.

## Build dan tes

```sh
./gradlew clean build
./gradlew test
```

JAR install tersedia di `build/libs/framesentry-0.3.0.jar`.

## Lisensi

FrameSentry dibagikan dengan lisensi MIT. Lihat [LICENSE](LICENSE).
