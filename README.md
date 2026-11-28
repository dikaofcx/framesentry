# FrameSentry — Fabric FPS Booster 0.4.2

FrameSentry is an automatic client-side performance tuner for Minecraft Java **1.21.1**. Put the JAR in `mods`; tuning starts when a world opens. It has no chat commands.

## What it changes

When FPS stays below its target, FrameSentry lowers enabled vanilla quality controls one step at a time. When FPS recovers, it restores them gradually. Controls cover render and simulation distance, entity distance, particle quality, clouds, graphics mode, ambient occlusion, global entity shadows, and biome blend.

The default optimization target is **500 FPS**. It is a threshold for adaptive tuning, not an FPS cap or a guarantee: actual FPS depends on the device, game scene, mods, shaders, and display settings. FrameSentry never changes the game's FPS cap or VSync.

When FPS remains low, extra render-only gates can skip distant mob models, block-entity renderers, particle geometry, and entity shadows. The block-entity gate starts reducing its radius from the vanilla reference distance, steps down by 8 blocks, and stops at the configured minimum (32 blocks by default). A block entity under the crosshair is kept visible. These gates do not stop entity or block-entity ticking or change their world behavior; they only skip selected render work. On sustained recovery their ranges expand back to vanilla rendering. The actual benefit depends on the scene and has not been benchmarked as a universal FPS gain.

The particle gate caches the camera position and squared culling radius once per particle render pass rather than rebuilding them for every particle. FrameSentry remembers settings active when a world session begins. A setting changed manually during play becomes its new restore point; leaving the world restores settings still owned by FrameSentry.

## In-game configuration

Install **Mod Menu 11.0.3** for Minecraft 1.21–1.21.1 to open FrameSentry's settings from the Mods screen. The config screen is split into controller, quality, render-gate, and limit sections. Change values with the controls, then choose **Apply** to save `config/framesentry.properties` and activate the new configuration immediately. **Close** discards edits that were not applied.

Mod Menu is optional: without it, FrameSentry still loads and tunes automatically using the config file. Edit `config/framesentry.properties` before launch if you do not install Mod Menu. The optional API dependency is not bundled into the FrameSentry JAR and is not a startup requirement.

The Fabric mod metadata includes the FrameSentry icon, author, MIT license, and links to the project, source, and issue tracker. The logo is original artwork created for this mod.

## Configuration file

On first launch, FrameSentry creates `config/framesentry.properties`. Set `enabled=false` to pause tuning. Each `optimize_*` option can be disabled independently. The in-game screen exposes runtime tuning controls, optimization toggles, minimum quality levels, and render-gate distances/steps.

- `target_fps=500`: default fixed optimization target. Set `0` to follow the game's active cap, or display refresh rate when VSync is enabled.
- `auto_headroom_percent=0`: margin below the cap when `target_fps=0`.
- `sample_ticks`, `low_fps_samples`, `recovery_samples`: tune response and recovery speed.
- `optimize_block_entity_render_distance=true`: enable distant block-entity render culling while FPS is low.
- `min_block_entity_render_distance=32`, `block_entity_render_distance_step=8`: configure that gate's minimum radius and per-step change.
- `optimize_entity_shadow_distance=true`: enable the distant entity-shadow render gate.
- `optimize_entity_shadows=false`: leave Minecraft's global shadow toggle untouched; set `true` to opt into reducing all entity shadows.
- `min_entity_shadow_distance=24`, `entity_shadow_distance_step=8`: configure the entity-shadow gate.
- `min_render_distance`, `min_simulation_distance`, `min_entity_distance`, `entity_distance_step`, `min_biome_blend`: choose vanilla quality floors and adjustment size.
- `min_entity_render_distance`, `entity_render_distance_step`, `min_particle_render_distance`, `particle_render_distance_step`: configure the mob and particle render gates.

On launch, an existing config with `target_fps=0` is migrated to the default of `500`; any explicitly configured positive target is preserved. After migration, you can still set `target_fps=0` manually to follow the active cap or VSync refresh rate.

## Install

1. Install Fabric Loader and a compatible Fabric API for Minecraft **1.21.1**. Mod Menu 11.0.3 is optional and only needed for the in-game settings button.
2. Download [`framesentry-0.4.2.jar`](https://github.com/dikaofcx/framesentry/releases/download/v0.4.2/framesentry-0.4.2.jar) and put it in the instance's `mods` folder.
3. Launch the Fabric profile. FrameSentry activates automatically when you enter a world.

Requirements: Minecraft Java 1.21.1, Java 21+, Fabric Loader 0.16+, and Fabric API. The mod is pure Java and contains no OS-specific native binaries.

## Build and test

```sh
./gradlew clean build
./gradlew test
```

The installable JAR is written to `build/libs/framesentry-0.4.2.jar`.

## Project links

- [GitHub repository and source](https://github.com/dikaofcx/framesentry)
- [Issues and bug reports](https://github.com/dikaofcx/framesentry/issues)
- [MIT License](LICENSE)

## License

FrameSentry is distributed under the MIT License. See [LICENSE](LICENSE).

---

# FrameSentry — Fabric FPS Booster 0.4.2

FrameSentry adalah tuner performa otomatis di sisi client untuk Minecraft Java **1.21.1**. Taruh JAR di folder `mods`; tuning mulai otomatis saat masuk dunia. Tidak ada chat command.

## Yang dilakukan

Kalau FPS terus di bawah target, FrameSentry menurunkan opsi kualitas vanilla yang aktif satu tingkat demi satu tingkat. Saat FPS pulih, pengaturan dikembalikan bertahap. Kontrolnya mencakup jarak render dan simulasi, jarak entity, kualitas partikel, awan, mode grafis, ambient occlusion, shadow entity global, dan biome blend.

Target optimasi default-nya **500 FPS**. Ini ambang untuk tuning adaptif, bukan pembatas FPS atau jaminan hasil: FPS nyata tergantung perangkat, kondisi dunia, mod lain, shader, dan setting layar. FrameSentry tidak mengubah cap FPS atau VSync game.

Saat FPS rendah terus-menerus, gate render tambahan dapat melewati gambar model mob jauh, renderer block entity, geometri partikel, dan shadow entity. Gate block entity mengecilkan radius dari acuan vanilla, turun per 8 blok, dan berhenti di batas konfigurasi (default 32 blok). Block entity yang sedang ditarget tetap dirender. Gate ini tidak menghentikan tick entity/block entity atau mengubah perilaku dunia; yang dilewati hanya sebagian kerja render. Setelah FPS pulih cukup lama, jaraknya naik lagi sampai rendering vanilla kembali. Dampak FPS sebenarnya tergantung adegan dan belum diukur sebagai kenaikan universal.

Gate partikel menyimpan posisi kamera dan radius culling kuadrat sekali per proses render partikel, bukan menghitung ulang untuk setiap partikel. FrameSentry mengingat setting saat sesi dunia dimulai. Kalau setting diubah manual saat bermain, nilai baru jadi acuan pemulihan; saat keluar dunia, opsi yang masih dikendalikan FrameSentry dikembalikan.

## Pengaturan di dalam game

Pasang **Mod Menu 11.0.3** untuk Minecraft 1.21–1.21.1 agar bisa membuka pengaturan FrameSentry dari layar Mods. Layar konfigurasi dibagi ke bagian controller, quality, render gate, dan batas. Ubah nilai lewat kontrolnya, lalu pilih **Terapkan** untuk menyimpan ke `config/framesentry.properties` dan langsung mengaktifkan konfigurasi baru. Tombol **Tutup** membuang perubahan yang belum diterapkan.

Mod Menu opsional: tanpa Mod Menu, FrameSentry tetap aktif otomatis memakai file konfigurasi. Kalau tidak memasang Mod Menu, edit `config/framesentry.properties` sebelum meluncurkan game. API Mod Menu tidak ikut dibundel ke JAR FrameSentry dan bukan syarat startup.

Metadata Fabric FrameSentry menyertakan ikon, author, lisensi MIT, serta link ke proyek, source, dan pelacak issue. Logonya adalah artwork original yang dibuat untuk mod ini.

## File konfigurasi

Saat pertama kali diluncurkan, FrameSentry membuat `config/framesentry.properties`. Isi `enabled=false` untuk menjeda tuning. Setiap opsi `optimize_*` bisa dimatikan sendiri. Layar dalam game menyediakan kontrol tuning runtime, toggle optimasi, batas kualitas minimum, serta jarak/langkah render gate.

- `target_fps=500`: target optimasi tetap. Isi `0` untuk mengikuti cap FPS game atau refresh rate layar saat VSync menyala.
- `auto_headroom_percent=0`: jarak aman di bawah cap saat `target_fps=0`.
- `sample_ticks`, `low_fps_samples`, `recovery_samples`: atur kecepatan respons dan pemulihan.
- `optimize_block_entity_render_distance=true`: aktifkan culling render block entity jauh saat FPS rendah.
- `min_block_entity_render_distance=32`, `block_entity_render_distance_step=8`: atur radius minimum dan besar langkah gate tersebut.
- `optimize_entity_shadow_distance=true`: aktifkan gate render shadow entity jauh.
- `optimize_entity_shadows=false`: biarkan toggle shadow global Minecraft tetap seperti semula; isi `true` jika ingin mengurangi semua shadow entity.
- `min_entity_shadow_distance=24`, `entity_shadow_distance_step=8`: atur gate shadow entity.
- `min_render_distance`, `min_simulation_distance`, `min_entity_distance`, `entity_distance_step`, `min_biome_blend`: atur batas kualitas vanilla dan besar langkah.
- `min_entity_render_distance`, `entity_render_distance_step`, `min_particle_render_distance`, `particle_render_distance_step`: atur gate render mob dan partikel.

Saat diluncurkan, config lama dengan `target_fps=0` otomatis dimigrasikan ke default `500`; target positif yang diatur sendiri tetap dipertahankan. Setelah migrasi, kamu tetap bisa mengatur `target_fps=0` manual untuk mengikuti cap game atau refresh rate VSync.

## Instalasi

1. Pasang Fabric Loader dan Fabric API yang cocok untuk Minecraft **1.21.1**. Mod Menu 11.0.3 opsional dan hanya diperlukan untuk membuka tombol pengaturan di game.
2. Unduh [`framesentry-0.4.2.jar`](https://github.com/dikaofcx/framesentry/releases/download/v0.4.2/framesentry-0.4.2.jar), lalu salin ke folder `mods` instance.
3. Jalankan profil Fabric. FrameSentry aktif otomatis saat masuk dunia.

Syarat: Minecraft Java 1.21.1, Java 21+, Fabric Loader 0.16+, dan Fabric API. Mod ini Java murni tanpa binary khusus OS.

## Build dan tes

```sh
./gradlew clean build
./gradlew test
```

JAR install tersedia di `build/libs/framesentry-0.4.2.jar`.

## Tautan proyek

- [Repository dan source GitHub](https://github.com/dikaofcx/framesentry)
- [Issues dan laporan bug](https://github.com/dikaofcx/framesentry/issues)
- [Lisensi MIT](LICENSE)

## Lisensi

FrameSentry dibagikan dengan lisensi MIT. Lihat [LICENSE](LICENSE).
