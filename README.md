# FrameSentry — Fabric FPS Booster 0.4.4

FrameSentry is an automatic client-side performance tuner for Minecraft Java **1.21.1**. Put the JAR in `mods`; tuning starts when a world opens. It has no chat commands.

## What it changes

When FPS stays below its target, FrameSentry lowers enabled vanilla quality controls one step at a time. When FPS recovers, it restores them gradually. Controls cover render and simulation distance, entity distance, particle quality, clouds, graphics mode, ambient occlusion, global entity shadows, and biome blend.

By default, `target_fps=0` auto-detects the highest usable runtime limit: with VSync it uses the lower of the detected display refresh and a finite game cap; without VSync it uses a finite game cap, or the display refresh when Minecraft is set to Unlimited (`260`). If neither limit can be detected, adaptive tuning waits instead of inventing a target. Set a positive value for a manual threshold. This is not an FPS cap or a performance guarantee, and FrameSentry never changes the game's FPS cap or VSync.

When FPS remains low, extra render-only gates can skip distant mob models, block-entity renderers, particle geometry, and entity shadows. The block-entity gate is opt-in by default; when enabled, it starts reducing its radius from the vanilla reference distance, steps down by 8 blocks, and stops at the configured minimum (32 blocks by default). A block entity under the crosshair is kept visible. These gates do not stop entity or block-entity ticking or change their world behavior; they only skip selected render work. On sustained recovery their ranges expand back to vanilla rendering. The actual benefit depends on the scene and has not been benchmarked as a universal FPS gain.

The particle gate caches the camera position and squared culling radius once per particle render pass rather than rebuilding them for every particle. FrameSentry remembers settings active when a world session begins. A setting changed manually during play becomes its new restore point; leaving the world restores settings still owned by FrameSentry.

## Ownership with RustPerf

RustPerf versions before 1.11.0 use the legacy `governor` setting: `governor=false` lets FrameSentry adjust render distance; `true`, missing, or unreadable config makes FrameSentry yield that setting to avoid competing writers. For RustPerf 1.11.0 and later, ownership is handed off per setting: RustPerf yields settings enabled in FrameSentry's config, and can control the remaining shared settings. FrameSentry never edits RustPerf's config. The Mod Menu compatibility pages show the detected owner for each setting and render hook. RustPerf keeps its chunk-builder, mipmap, FPS-cap, chunk-meshing, and entity-frustum hooks; FrameSentry adds no chunk-meshing or entity `shouldRender` hook. Entity distance gates can still compound visually, so if mobs disappear, disable one of the two entity-culling settings first.

## In-game configuration

Install **Mod Menu 11.0.3** for Minecraft 1.21–1.21.1 to open FrameSentry's settings from the Mods screen. The config screen includes controller, quality, render-gate, limit, and three compatibility pages that show current per-domain ownership. Render-distance and simulation-distance floors cannot be set below 8 and 6 chunks. Choose **Apply** to save `config/framesentry.properties` and activate the new configuration immediately. **Close** discards edits that were not applied.

Mod Menu is optional: without it, FrameSentry still loads and tunes automatically using the config file. Edit `config/framesentry.properties` before launch if you do not install Mod Menu. The optional API dependency is not bundled into the FrameSentry JAR and is not a startup requirement.

The Fabric mod metadata includes the FrameSentry icon, author, MIT license, and links to the project, source, and issue tracker. The logo is original artwork created for this mod.

## Configuration file

On first launch, FrameSentry creates `config/framesentry.properties`. Set `enabled=false` to pause tuning. Each `optimize_*` option can be disabled independently. The in-game screen exposes runtime tuning controls, optimization toggles, minimum quality levels, and render-gate distances/steps.

- `target_fps=0`: default automatic target from the active game cap/display refresh. Use a positive value for a fixed target.
- `auto_headroom_percent=0`: margin below the detected limit when `target_fps=0`.
- `sample_ticks`, `low_fps_samples`, `recovery_samples`: tune response and recovery speed.
- `optimize_block_entity_render_distance=false`: block-entity render culling is opt-in; enable it to skip distant block entities while FPS is low.
- `min_block_entity_render_distance=32`, `block_entity_render_distance_step=8`: configure that gate's minimum radius and per-step change.
- `optimize_entity_shadow_distance=true`: enable the distant entity-shadow render gate.
- `optimize_entity_shadows=false`: leave Minecraft's global shadow toggle untouched; set `true` to opt into reducing all entity shadows.
- `min_entity_shadow_distance=32`, `entity_shadow_distance_step=8`: configure the entity-shadow gate.
- `min_render_distance` (minimum 8), `min_simulation_distance` (minimum 6), `min_entity_distance`, `entity_distance_step`, `min_biome_blend`: choose vanilla quality floors and adjustment size.
- `min_entity_render_distance`, `entity_render_distance_step`, `min_particle_render_distance`, `particle_render_distance_step`: configure the mob and particle render gates.

An existing config with the old generated-default comment is migrated from the shipped 500-FPS target and unsafe shipped values to the new automatic/safe defaults. Values that differ from those old defaults are preserved; a positive target differing from the old 500 default remains unchanged.

## Install

1. Install Fabric Loader and a compatible Fabric API for Minecraft **1.21.1**. Mod Menu 11.0.3 is optional and only needed for the in-game settings button.
2. Download the compatible JAR from the [project releases page](https://github.com/dikaofcx/framesentry/releases) and put it in the instance's `mods` folder. A locally built 0.4.4 JAR is available at `build/libs/framesentry-0.4.4.jar`.
3. Launch the Fabric profile. FrameSentry activates automatically when you enter a world.

Requirements: Minecraft Java 1.21.1, Java 21+, Fabric Loader 0.16+, and Fabric API. The mod is pure Java and contains no OS-specific native binaries.

## Build and test

```sh
./gradlew clean build
./gradlew test
```

The installable JAR is written to `build/libs/framesentry-0.4.4.jar`.

## Project links

- [GitHub repository and source](https://github.com/dikaofcx/framesentry)
- [Issues and bug reports](https://github.com/dikaofcx/framesentry/issues)
- [MIT License](LICENSE)

## License

FrameSentry is distributed under the MIT License. See [LICENSE](LICENSE).

---

# FrameSentry — Fabric FPS Booster 0.4.4

FrameSentry adalah tuner performa otomatis di sisi client untuk Minecraft Java **1.21.1**. Taruh JAR di folder `mods`; tuning mulai otomatis saat masuk dunia. Tidak ada chat command.

## Yang dilakukan

Kalau FPS terus di bawah target, FrameSentry menurunkan opsi kualitas vanilla yang aktif satu tingkat demi satu tingkat. Saat FPS pulih, pengaturan dikembalikan bertahap. Kontrolnya mencakup jarak render dan simulasi, jarak entity, kualitas partikel, awan, mode grafis, ambient occlusion, shadow entity global, dan biome blend.

Default `target_fps=0` akan mendeteksi batas runtime tertinggi yang masuk akal: saat VSync aktif, gunakan nilai terendah antara refresh layar dan cap game yang terbatas; saat VSync mati, gunakan cap game terbatas, atau refresh layar jika Minecraft disetel Unlimited (`260`). Kalau keduanya tidak terdeteksi, tuning menunggu alih-alih menebak target. Isi angka positif untuk target manual. Ini bukan pembatas FPS atau jaminan performa, dan FrameSentry tidak mengubah cap FPS maupun VSync game.

Saat FPS rendah terus-menerus, gate render tambahan dapat melewati gambar model mob jauh, renderer block entity, geometri partikel, dan shadow entity. Gate block entity nonaktif secara default; jika diaktifkan, radius mengecil dari acuan vanilla, turun per 8 blok, dan berhenti di batas konfigurasi (default 32 blok). Block entity yang sedang ditarget tetap dirender. Gate ini tidak menghentikan tick entity/block entity atau mengubah perilaku dunia; yang dilewati hanya sebagian kerja render. Setelah FPS pulih cukup lama, jaraknya naik lagi sampai rendering vanilla kembali. Dampak FPS sebenarnya tergantung adegan dan belum diukur sebagai kenaikan universal.

Gate partikel menyimpan posisi kamera dan radius culling kuadrat sekali per proses render partikel, bukan menghitung ulang untuk setiap partikel. FrameSentry mengingat setting saat sesi dunia dimulai. Kalau setting diubah manual saat bermain, nilai baru jadi acuan pemulihan; saat keluar dunia, opsi yang masih dikendalikan FrameSentry dikembalikan.

## Pembagian ownership dengan RustPerf

RustPerf sebelum 1.11.0 masih memakai `governor`: `governor=false` memberi FrameSentry hak mengatur jarak render; jika `true`, file hilang, atau tidak terbaca, FrameSentry mengalah agar tidak ada dua penulis. Mulai RustPerf 1.11.0, ownership ditentukan per pengaturan: RustPerf mengalah pada opsi yang diaktifkan di config FrameSentry dan bisa mengurus sisanya. FrameSentry tidak mengubah config RustPerf. Tiga halaman kompatibilitas di Mod Menu memperlihatkan owner yang terdeteksi untuk tiap pengaturan dan hook render. Chunk builder, mipmap, cap FPS, chunk meshing, dan hook frustum entity tetap milik RustPerf; FrameSentry tidak memasang hook chunk meshing atau entity `shouldRender`. Gate jarak entity bisa tetap menumpuk secara visual; kalau mob menghilang, matikan salah satu opsi culling entity.

## Pengaturan di dalam game

Pasang **Mod Menu 11.0.3** untuk Minecraft 1.21–1.21.1 agar bisa membuka pengaturan FrameSentry dari layar Mods. Layar konfigurasi berisi controller, quality, render gate, batas, dan tiga halaman kompatibilitas untuk melihat ownership per domain. Floor jarak render dan simulasi tidak bisa diturunkan di bawah 8 dan 6 chunk. Pilih **Terapkan** untuk menyimpan ke `config/framesentry.properties` dan langsung mengaktifkan konfigurasi baru; **Tutup** membuang perubahan yang belum diterapkan.

Mod Menu opsional: tanpa Mod Menu, FrameSentry tetap aktif otomatis memakai file konfigurasi. Kalau tidak memasang Mod Menu, edit `config/framesentry.properties` sebelum meluncurkan game. API Mod Menu tidak ikut dibundel ke JAR FrameSentry dan bukan syarat startup.

Metadata Fabric FrameSentry menyertakan ikon, author, lisensi MIT, serta link ke proyek, source, dan pelacak issue. Logonya adalah artwork original yang dibuat untuk mod ini.

## File konfigurasi

Saat pertama kali diluncurkan, FrameSentry membuat `config/framesentry.properties`. Isi `enabled=false` untuk menjeda tuning. Setiap opsi `optimize_*` bisa dimatikan sendiri. Layar dalam game menyediakan kontrol tuning runtime, toggle optimasi, batas kualitas minimum, serta jarak/langkah render gate.

- `target_fps=0`: target otomatis dari cap game atau refresh layar. Isi angka positif untuk target tetap.
- `auto_headroom_percent=0`: jarak aman di bawah batas terdeteksi saat `target_fps=0`.
- `sample_ticks`, `low_fps_samples`, `recovery_samples`: atur kecepatan respons dan pemulihan.
- `optimize_block_entity_render_distance=false`: culling block entity opsional; aktifkan untuk melewati render block entity jauh saat FPS rendah.
- `min_block_entity_render_distance=32`, `block_entity_render_distance_step=8`: atur radius minimum dan besar langkah gate tersebut.
- `optimize_entity_shadow_distance=true`: aktifkan gate render shadow entity jauh.
- `optimize_entity_shadows=false`: biarkan toggle shadow global Minecraft tetap seperti semula; isi `true` jika ingin mengurangi semua shadow entity.
- `min_entity_shadow_distance=32`, `entity_shadow_distance_step=8`: atur gate shadow entity.
- `min_render_distance` (minimum 8), `min_simulation_distance` (minimum 6), `min_entity_distance`, `entity_distance_step`, `min_biome_blend`: atur batas kualitas vanilla dan besar langkah.
- `min_entity_render_distance`, `entity_render_distance_step`, `min_particle_render_distance`, `particle_render_distance_step`: atur gate render mob dan partikel.

Config dari default versi lama yang masih memiliki komentar default bawaan akan dimigrasikan dari target 500 FPS dan nilai bawaan yang berisiko ke target otomatis serta batas baru yang lebih aman. Nilai yang berbeda dari default lama dipertahankan; target positif selain default lama 500 tetap dipertahankan.

## Instalasi

1. Pasang Fabric Loader dan Fabric API yang cocok untuk Minecraft **1.21.1**. Mod Menu 11.0.3 opsional dan hanya diperlukan untuk membuka tombol pengaturan di game.
2. Unduh JAR yang cocok dari [halaman rilis proyek](https://github.com/dikaofcx/framesentry/releases), lalu salin ke folder `mods` instance. Build lokal 0.4.4 tersedia di `build/libs/framesentry-0.4.4.jar`.
3. Jalankan profil Fabric. FrameSentry aktif otomatis saat masuk dunia.

Syarat: Minecraft Java 1.21.1, Java 21+, Fabric Loader 0.16+, dan Fabric API. Mod ini Java murni tanpa binary khusus OS.

## Build dan tes

```sh
./gradlew clean build
./gradlew test
```

JAR install tersedia di `build/libs/framesentry-0.4.4.jar`.

## Tautan proyek

- [Repository dan source GitHub](https://github.com/dikaofcx/framesentry)
- [Issues dan laporan bug](https://github.com/dikaofcx/framesentry/issues)
- [Lisensi MIT](LICENSE)

## Lisensi

FrameSentry dibagikan dengan lisensi MIT. Lihat [LICENSE](LICENSE).
