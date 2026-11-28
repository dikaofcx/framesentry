# FrameSentry — Fabric FPS Booster 0.4.1 test build

This is an unreleased main-branch test build. The latest stable release and tag remain **v0.4.0**; no release or tag was created for this build.

FrameSentry is an automatic client-side performance tuner for Minecraft Java **1.21.1**. Put the JAR in `mods`; tuning starts when a world opens. It has no chat commands or setup screen.

## What it changes

When FPS stays below its target, FrameSentry lowers enabled quality controls one step at a time. When FPS recovers, it restores them gradually. Controls cover render/simulation distance, entity distance, particles, clouds, graphics mode, ambient occlusion, entity shadows, and biome blend.

The default optimization target is **500 FPS**. It is a threshold for adaptive tuning, not an FPS cap or a guarantee: actual FPS depends on the device, game scene, mods, shaders, and display settings. FrameSentry never changes the game's FPS cap or VSync.

FrameSentry also skips only the shadow draw pass for distant entities when FPS remains low. The entities themselves still render and keep their normal behavior; nearby shadows remain. The radius starts at 56 blocks, steps down by 8, and stops at the configured minimum (24 blocks by default). After sustained recovery it expands again until vanilla shadow rendering is fully restored. This is separate from Minecraft's global entity-shadow option and does not replace vanilla frustum culling.

The particle render gate now caches the camera position and squared culling radius once per particle render pass, instead of looking them up and rebuilding the threshold for every particle. Particles outside the active radius still skip geometry generation. This removes repeated per-particle work; the benefit will vary with particle count and has not been measured as a universal FPS gain.

FrameSentry remembers settings active when a world session begins. A setting changed manually during play becomes its new restore point. Leaving the world restores settings still owned by FrameSentry.

## Configuration

On first launch, FrameSentry creates `config/framesentry.properties`. Edit it and restart Minecraft to apply changes. Set `enabled=false` to pause tuning. Each `optimize_*` option can be disabled independently.

- `target_fps=500`: default fixed optimization target. Set to `0` to follow the game's active cap, or display refresh rate when VSync is enabled.
- `auto_headroom_percent=0`: margin below the cap when `target_fps=0`.
- `sample_ticks`, `low_fps_samples`, `recovery_samples`: tune response and recovery speed.
- `optimize_entity_shadow_distance=true`: enable the internal distant-shadow render gate.
- `optimize_entity_shadows=false`: leave Minecraft's global shadow toggle untouched; setting this to `true` opts into the older all-shadow reduction.
- `min_entity_shadow_distance=24`: lowest shadow culling radius in blocks (8–63).
- `entity_shadow_distance_step=8`: radius change on each adaptive step (1–32).
- `min_render_distance`, `min_simulation_distance`, `min_entity_distance`, `entity_distance_step`, `min_biome_blend`: choose quality floors and adjustment size.

On launch, an existing config with `target_fps=0` is migrated to the new default of `500`; any explicitly configured positive target is preserved. After migration, you can still set `target_fps=0` manually to follow the game's active cap or VSync refresh rate.

## Install and test this build

1. Install Fabric Loader and a compatible Fabric API for Minecraft **1.21.1**.
2. Download `framesentry-0.4.1.jar` from the successful **Build and test** GitHub Actions run's artifact, then put it in the instance's `mods` folder.
3. Launch the Fabric profile. FrameSentry activates automatically in a world.

Requirements: Minecraft Java 1.21.1, Java 21+, Fabric Loader 0.16+, and Fabric API. The mod is pure Java and contains no OS-specific native binaries.

## Build and test

```sh
./gradlew clean build
./gradlew test
```

The installable JAR is written to `build/libs/framesentry-0.4.1.jar`.

## License

FrameSentry is distributed under the MIT License. See [LICENSE](LICENSE).

---

# FrameSentry — FPS Booster Fabric 0.4.1 (build test)

Ini build test dari branch utama yang belum dirilis. Rilis stabil dan tag terbaru tetap **v0.4.0**; build ini tidak membuat rilis atau tag baru.

FrameSentry adalah tuner performa otomatis di sisi client untuk Minecraft Java **1.21.1**. Taruh JAR di folder `mods`; tuning mulai otomatis saat masuk dunia. Tidak ada chat command atau layar setup.

## Yang dilakukan

Kalau FPS terus di bawah target, FrameSentry menurunkan opsi kualitas yang aktif satu tingkat demi satu tingkat. Saat FPS pulih, pengaturan dikembalikan bertahap. Kontrolnya mencakup jarak render/simulasi, jarak entity, partikel, awan, mode grafis, ambient occlusion, shadow entity, dan biome blend.

Target optimasi default-nya **500 FPS**. Ini ambang untuk tuning adaptif, bukan pembatas FPS atau jaminan hasil: FPS nyata tergantung perangkat, kondisi dunia, mod lain, shader, dan setting layar. FrameSentry tidak mengubah cap FPS atau VSync game.

Saat FPS rendah terus-menerus, FrameSentry juga melewati hanya proses gambar shadow untuk entity yang jauh. Entity-nya tetap dirender dan perilaku normalnya tidak berubah; shadow dekat tetap ada. Radius mulai dari 56 blok, turun per 8 blok, dan berhenti di batas konfigurasi (default 24 blok). Setelah FPS pulih cukup lama, radius naik lagi sampai rendering shadow vanilla kembali sepenuhnya. Ini terpisah dari opsi global entity shadow Minecraft dan tidak menggantikan frustum culling bawaan.

Gate render partikel kini menyimpan posisi kamera dan radius culling kuadrat sekali per proses render partikel, bukan mengambilnya dan menghitung ambang ulang untuk setiap partikel. Partikel di luar radius aktif tetap dilewatkan dari pembuatan geometri. Ini mengurangi kerja berulang di hot path; manfaatnya bergantung pada jumlah partikel dan belum diukur sebagai kenaikan FPS universal.

FrameSentry menyimpan setting saat sesi dunia dimulai. Kalau setting diubah manual saat bermain, nilai baru jadi acuan pemulihan. Saat keluar dunia, FrameSentry mengembalikan opsi yang masih dikendalikannya.

## Konfigurasi

Pada peluncuran pertama, FrameSentry membuat `config/framesentry.properties`. Edit file lalu restart Minecraft untuk menerapkan perubahan. Isi `enabled=false` untuk menjeda tuning. Setiap opsi `optimize_*` bisa dimatikan sendiri.

- `target_fps=500`: target optimasi tetap yang baru. Isi `0` untuk mengikuti cap FPS game, atau refresh rate layar saat VSync menyala.
- `auto_headroom_percent=0`: jarak aman di bawah cap saat `target_fps=0`.
- `sample_ticks`, `low_fps_samples`, `recovery_samples`: atur kecepatan respons dan pemulihan.
- `optimize_entity_shadow_distance=true`: aktifkan gate render shadow entity jauh.
- `optimize_entity_shadows=false`: biarkan toggle shadow global Minecraft tetap seperti semula; isi `true` untuk memilih pengurangan semua shadow seperti mode lama.
- `min_entity_shadow_distance=24`: radius culling shadow terendah dalam blok (8–63).
- `entity_shadow_distance_step=8`: perubahan radius tiap langkah adaptif (1–32).
- `min_render_distance`, `min_simulation_distance`, `min_entity_distance`, `entity_distance_step`, `min_biome_blend`: atur batas kualitas dan besar langkah.

Saat diluncurkan, config lama dengan `target_fps=0` otomatis dimigrasikan ke default baru `500`; target positif yang diatur sendiri tetap dipertahankan. Setelah migrasi, kamu tetap bisa mengatur `target_fps=0` secara manual untuk mengikuti cap game atau refresh rate VSync.

## Instalasi dan tes build ini

1. Pasang Fabric Loader dan Fabric API yang cocok untuk Minecraft **1.21.1**.
2. Unduh `framesentry-0.4.1.jar` dari artifact pada run GitHub Actions **Build and test** yang berhasil, lalu salin ke folder `mods` instance.
3. Jalankan profil Fabric. FrameSentry aktif otomatis saat masuk dunia.

Syarat: Minecraft Java 1.21.1, Java 21+, Fabric Loader 0.16+, dan Fabric API. Mod ini Java murni tanpa binary khusus OS.

## Build dan tes

```sh
./gradlew clean build
./gradlew test
```

JAR install tersedia di `build/libs/framesentry-0.4.1.jar`.

## Lisensi

FrameSentry dibagikan dengan lisensi MIT. Lihat [LICENSE](LICENSE).
