# FrameSentry — Fabric FPS Booster 0.4.0

FrameSentry is an automatic client-side performance tuner for Minecraft Java **1.21.1**. Put the JAR in `mods`; tuning starts when a world opens. It has no chat commands or setup screen.

## What it changes

When FPS stays below its target, FrameSentry lowers enabled quality controls one step at a time. When FPS recovers, it restores them gradually. Existing controls cover render/simulation distance, entity distance, particles, clouds, graphics mode, ambient occlusion, entity shadows, and biome blend.

FrameSentry 0.4.0 adds an internal render-path optimization: during sustained low FPS, it skips **only the shadow draw pass for distant entities**. The entities themselves still render and keep their normal behavior; nearby shadows remain. The culling radius starts at 56 blocks, steps down by 8, and stops at the configured minimum (24 blocks by default). After sustained recovery the radius expands again, and vanilla shadow rendering is fully restored. This is separate from Minecraft's global entity-shadow option and does not reimplement vanilla frustum culling.

This can reduce shadow geometry work in scenes with many visible entities, especially distant ones. A scene without such entities may see little or no benefit; there is no universal FPS guarantee. While the optimizer is active, distant shadows can disappear temporarily.

By default, the target follows Minecraft's active FPS cap, or display refresh rate when VSync is enabled. `target_fps` can set a fixed target; `auto_headroom_percent` can leave room below the automatic target. FrameSentry never changes the FPS cap or VSync itself.

FrameSentry remembers settings active when a world session begins. A setting changed manually during play becomes its new restore point. Leaving the world restores settings still owned by FrameSentry.

## Configuration

On first launch, FrameSentry creates `config/framesentry.properties`. Edit it and restart Minecraft to apply changes. Set `enabled=false` to pause tuning. Each `optimize_*` option can be disabled independently.

Useful settings:

- `target_fps=0`: follow the game's active cap/refresh policy; use a positive number for a fixed target.
- `auto_headroom_percent=0`: leave a margin below the automatic target.
- `sample_ticks`, `low_fps_samples`, `recovery_samples`: tune response and recovery speed.
- `optimize_entity_shadow_distance=true`: enable the internal distant-shadow render gate.
- `optimize_entity_shadows=false`: keep Minecraft's global shadow toggle untouched so nearby shadows stay visible; setting this to `true` opts into the older all-shadow reduction.
- `min_entity_shadow_distance=24`: lowest shadow culling radius in blocks (8–63).
- `entity_shadow_distance_step=8`: radius change on each adaptive step (1–32).
- `min_render_distance`, `min_simulation_distance`, `min_entity_distance`, `entity_distance_step`, `min_biome_blend`: choose quality floors and adjustment size.

## Install

1. Install Fabric Loader and a compatible Fabric API for Minecraft **1.21.1**.
2. Put `framesentry-0.4.0.jar` in the instance's `mods` folder.
3. Launch the Fabric profile. FrameSentry activates automatically in a world and creates its config file.

Requirements: Minecraft Java 1.21.1, Java 21+, Fabric Loader 0.16+, and Fabric API. The mod is pure Java and contains no OS-specific native binaries.

## Build and test

```sh
./gradlew clean build
./gradlew test
```

The installable JAR is written to `build/libs/framesentry-0.4.0.jar`.

## License

FrameSentry is distributed under the MIT License. See [LICENSE](LICENSE).

---

# FrameSentry — FPS Booster Fabric 0.4.0

FrameSentry adalah tuner performa otomatis di sisi client untuk Minecraft Java **1.21.1**. Taruh JAR di folder `mods`; tuning mulai otomatis saat masuk dunia. Tidak ada chat command atau layar setup.

## Yang dilakukan

Kalau FPS terus di bawah target, FrameSentry menurunkan opsi kualitas yang aktif satu tingkat demi satu tingkat. Saat FPS pulih, pengaturan dikembalikan bertahap. Kontrol yang sudah ada mencakup jarak render/simulasi, jarak entity, partikel, awan, mode grafis, ambient occlusion, shadow entity, dan biome blend.

FrameSentry 0.4.0 menambahkan optimasi internal di jalur render: saat FPS rendah terus-menerus, mod melewati **hanya proses gambar shadow untuk entity yang jauh**. Entity-nya tetap dirender dan perilaku normalnya tidak berubah; shadow entity dekat tetap ada. Radius mulai dari 56 blok, turun per 8 blok, dan berhenti di batas konfigurasi (default 24 blok). Setelah FPS pulih cukup lama, radius naik lagi sampai rendering shadow vanilla kembali sepenuhnya. Ini terpisah dari opsi global entity shadow Minecraft dan tidak mengulang frustum culling bawaan.

Fitur ini bisa mengurangi kerja geometri shadow di scene dengan banyak entity yang terlihat, terutama yang jauh. Di scene yang tidak punya entity seperti itu, dampaknya bisa kecil atau tidak ada; tidak ada jaminan jumlah FPS universal. Shadow jauh bisa hilang sementara saat optimasi aktif.

Secara default, target mengikuti cap FPS aktif Minecraft, atau refresh rate layar saat VSync menyala. `target_fps` bisa menetapkan target tetap; `auto_headroom_percent` memberi jarak aman di bawah target otomatis. FrameSentry tidak mengubah cap FPS atau VSync.

Nilai yang aktif saat sesi dunia dimulai disimpan sebagai acuan. Kalau pemain mengubah setting manual saat bermain, nilai baru menjadi acuan pemulihan. Saat keluar dunia, FrameSentry mengembalikan opsi yang masih dikendalikannya.

## Konfigurasi

Pada peluncuran pertama, FrameSentry membuat `config/framesentry.properties`. Edit file lalu restart Minecraft untuk menerapkan perubahan. Isi `enabled=false` untuk menjeda tuning. Setiap opsi `optimize_*` bisa dimatikan sendiri.

Pengaturan baru dan penting:

- `target_fps=0`: ikuti kebijakan target cap/refresh game; isi angka positif untuk target tetap.
- `auto_headroom_percent=0`: beri jarak aman di bawah target otomatis.
- `sample_ticks`, `low_fps_samples`, `recovery_samples`: atur kecepatan respons dan pemulihan.
- `optimize_entity_shadow_distance=true`: aktifkan gate render shadow entity jauh.
- `optimize_entity_shadows=false`: biarkan toggle shadow global Minecraft tetap seperti semula agar shadow dekat tetap terlihat; isi `true` untuk memilih pengurangan semua shadow seperti mode lama.
- `min_entity_shadow_distance=24`: radius culling shadow terendah dalam blok (8–63).
- `entity_shadow_distance_step=8`: perubahan radius tiap langkah adaptif (1–32).
- `min_render_distance`, `min_simulation_distance`, `min_entity_distance`, `entity_distance_step`, `min_biome_blend`: atur batas kualitas dan besar langkah.

## Instalasi

1. Pasang Fabric Loader dan Fabric API yang cocok untuk Minecraft **1.21.1**.
2. Salin `framesentry-0.4.0.jar` ke folder `mods` instance.
3. Jalankan profil Fabric. FrameSentry aktif otomatis saat masuk dunia dan membuat file config.

Syarat: Minecraft Java 1.21.1, Java 21+, Fabric Loader 0.16+, dan Fabric API. Mod ini Java murni tanpa binary khusus OS.

## Build dan tes

```sh
./gradlew clean build
./gradlew test
```

JAR install tersedia di `build/libs/framesentry-0.4.0.jar`.

## Lisensi

FrameSentry dibagikan dengan lisensi MIT. Lihat [LICENSE](LICENSE).
