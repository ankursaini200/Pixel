# PIXEL Phase 10 — JVM Profiling Findings (JFR)

**Recording:** `/tmp/pixel-phase10.jfr` (`settings=profile`, `6 s` duration across `Phase10DatabasePerformanceTest` + `Phase10PerformanceAndStabilityTest`)  
**Tools:** `jfr summary`, `jfr print --events jdk.ObjectAllocationSample`, `jfr print --events jdk.GarbageCollection`

---

## 1. Top JFR Allocation Classes (`jdk.ObjectAllocationSample`)

| Samples | Class | Source / Explanation |
|---:|---|---|
| 428 | `byte[]` | String/SQLite/Lanterna backing buffers |
| 134 | `java.lang.Object[]` | `ArrayList` backing arrays & Spring/Hibernate startup |
| 94 | `java.lang.String` | Clipping, HUD labels, SQL/JPA logging |
| 42 | `java.util.ArrayList$Itr` | Collection iteration |
| 40 | `java.text.StringCharacterIterator` | Lanterna `TextGraphics.putString(...)` internal iterator |
| 37 | `com.pixel.games.tictactoe.Move` | `TicTacToeBoard.getAvailableMoves()` during Hard AI Minimax |
| 33 | `java.util.ArrayList` | `TicTacToeBoard.getAvailableMoves()` & entity lists |
| 33 | `java.util.RegularEnumSet` | `EnumSet` in state checks |
| 31 | `com.googlecode.lanterna.TextCharacter` | Lanterna `TerminalScreen` back-buffer cells |
| 20 | `java.util.HashMap$Node[]` | Spring/Hibernate metadata maps |

**Key Verification:**
- **Zero** `TextColor.RGB` allocations appeared in top JFR samples (confirming `LanternaGameRenderer.colorCache` eliminated per-frame color object churn).
- **Zero** `TextGraphics` allocations appeared in top JFR samples (confirming per-frame `frameGraphics` reuse).

---

## 2. Garbage Collection Activity (`jdk.GarbageCollection`)

- Observed **3** short GC pauses during the 6 s profiled test + Spring Boot startup window:
  - `gcId=1` (`G1New`, Evacuation Pause): **3.23 ms**
  - `gcId=2` (`G1New`, Metadata GC Threshold): **4.47 ms**
  - `gcId=3` (`G1Old`, Metadata GC Threshold): **6.57 ms** (longest single pause `1.77 ms`)
- During steady-state 36,000-tick gameplay and 100 launch/shutdown cycles, net heap delta after `System.gc()` was **0 KB** (31 KB–52 KB on earlier runs).
