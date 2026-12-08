# EveriaLeaf (er/26.2)

Repositori Resmi: https://github.com/Everia-MC/EveriaLeaf

**EveriaLeaf** adalah fork khusus dari [LeafMC (`Winds-Studio/Leaf`)](https://github.com/Winds-Studio/Leaf) berbasis Paper/Gale/Purpur/Pufferfish untuk **Minecraft 26.2**, yang dirancang dengan prinsip **Stability-First** untuk server RPG/Survival ber-plugin padat (60+ plugin seperti `Iris`, `Nexo`/`ItemsAdder`, `Citizens`, `WorldGuard`, `ProtocolLib`, `PacketEvents`, `LevelledMobs`, `AuraSkills`) pada arsitektur VPS 4â€“8 Core.

---

## Ringkasan Hardening & Optimisasi EveriaLeaf

### 1. Hardened Async & Thread-Safety Guards
- **Crash-Isolated Async Pathfinding (`AsyncPathProcessor` + `AsyncPathfinding`)**:
  - Aktif secara bawaan dengan *thread sizing* konservatif (`Math.clamp(cpus / 3, 1, 4)` -> **2 thread** pada VPS 8-vCPU) agar tidak berebut CPU dengan *Main Tick*, *Moonrise Chunk System*, *Netty*, *Velocity Proxy*, maupun *MariaDB*.
  - `keepalive` diset ke `60s` (mencegah *thread churn* `0s`).
  - Kebijakan *queue overflow* dikunci secara default ke **`CALLER_RUNS`** (menggantikan `FLUSH_ALL` yang dapat membekukan *main thread* ratusan milidetik saat terjadi gelombang mob/boss).
  - Isolasi `try-catch (Throwable)` per-task serta fallback aman saat `Executor` null/shutdown sehingga bug navigasi NPC/custom mob tidak pernah mematikan thread worker atau server.
- **Perlindungan Kompatibilitas Plugin Penuh**:
  - Fitur eksperimental berisiko tinggi (`async-entity-tracker`, `parallel-world-ticking`, dan `OptimizeNonFlushPacketSending` yang bentrok dengan `ProtocolLib`) dijaga tetap **`false`** secara bawaan.
  - Ditambahkan *Tick-Loop Crash Guard* pada `AsyncTracker.handle()` agar `ExecutionException` pada slice tracker dicatat ke log dan diisolasi tanpa melempar `RuntimeException` yang mematikan *server tick loop*.
- **Proteksi Custom World Generator (`Iris`)**:
  - `faster-structure-gen-future-sequencing` dinonaktifkan secara default (`false`) untuk mencegah *race condition* urutan `CompletableFuture` saat membangkitkan struktur custom dengan `Iris`.

### 2. Optimisasi TPS, Anti-Memory-Leak & Jaringan (8-Core RPG Profile)
- **Perbaikan Memory Leak Boss/RPG (`MCBugFix`)**:
  - Mengaktifkan perbaikan `MC-301114` (`CombatTracker` memory leak pada mob/boss ber-HP besar yang menerima ribuan serangan beruntun, dibatasi ke `512` entri) serta `MC-270656`.
- **Anti-Lag-Spike Chunk (`PreventMoveIntoWeakLoadedChunks`)**:
  - Mencegah entitas cepat dan proyektil (`projectiles = true`) memicu pemuatan *weak-loaded chunk* secara sinkron di *main thread*.
- **RPG-Safe Dynamic Activation of Brain (`DAB`)**:
  - Aktif pada radius aman `16.0` blok dengan proteksi air (`dont-enable-if-in-water = true`).
  - Mengecualikan entitas sensitif plugin secara bawaan: `armor_stand`, `interaction`, `item_display`, `block_display`, `text_display`, `villager`, `iron_golem`, `allay`, `axolotl`, `hoglin`, `zombified_piglin`, `goat` â€” sehingga NPC `Citizens`, hologram `FancyHolograms`, serta furnitur/model `Nexo`/`ItemsAdder` tidak pernah membeku.
- **Efisiensi Packet, BlockEntity & JDK 25 Virtual Threads**:
  - `reduce-entity-move-packets` & `reduce-entity-motion-packets` aktif untuk memangkas paket *zero-delta* melewati `ProtocolLib`/`PacketEvents` & Velocity.
  - `sleeping-block-entity` & `throttle-mob-spawning` aktif secara default.
  - **JDK 25 Virtual Threads** diaktifkan untuk `bukkit-async-scheduler`, `async-chat-executor`, dan `download-pool` agar task async dari 60+ plugin tidak mengalami antrean thread OS.

---

## Cara Build & Deploy ke Calagopus Panel

### Otomatis via GitHub Actions
Setiap `git push` ke branch `ver/26.2` (atau tombol **Run workflow** di tab **Actions -> Build EveriaLeaf 26.2**) otomatis mem-build dan menerbitkan file:
`everialeaf-26.2-<build>.jar` pada halaman **GitHub Releases**.

### Build Manual Lokal (JDK 25)
```bash
./gradlew applyAllPatches
./gradlew createLeafclipJar
# Output JAR berada di: leaf-server/build/libs/leaf-leafclip-26.2-*.jar
```

### Rekomendasi Flag Startup JVM (JDK 25 di Calagopus)
```bash
java -Xms10G -Xmx10G -XX:+UseZGC -XX:+ZGenerational -XX:+AlwaysPreTouch -XX:+DisableExplicitGC --add-modules=jdk.incubator.vector -Dpaper.playerconnection.keepalive=60 -jar server.jar --nogui
```
