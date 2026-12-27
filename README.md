# AurumEffects

Paper plugin for **Paper 1.21.4 / Java 21**. AurumEffects renders animated particle wings for complete four-piece Aurum armor sets and subtle alternating footsteps.

## Compatibility

Existing armor items remain supported without migration. All Custom Model Data values are unchanged:

| Set | Helmet | Chestplate | Leggings | Boots |
|---|---:|---:|---:|---:|
| Overworld | 8001 | 8002 | 8003 | 8004 |
| Nether | 8011 | 8012 | 8013 | 8014 |

Tool CMD values 8005–8009 and 8015–8019 remain declared in `AurumCMD` and are not used for armor detection.

## Effects

- **Overworld wings:** curved mirrored skeleton, multiple feather layers, pale-to-gold dust transitions and small END_ROD accents.
- **Nether wings:** dark-red and ember-orange dust transitions with sparse soul-fire highlights.
- **Animation:** sinusoidal flap; slower at rest and faster while sprinting. Orientation uses entity/body yaw, not eye location.
- **Pose handling:** wings are lowered and folded inward while sneaking/swimming, and hidden while gliding, sleeping or riding.
- **Footsteps:** alternating left/right dust marks; sprinting has a stronger mark and a high landing gets a short impact puff.
- No foot/hand rings and no hit particles are generated.

Particles are sent only to online viewers who can see the wearer and are within the configured distance. Spectators, dead and invisible wearers are skipped. Common vanish metadata is recognized; per-viewer `canSee()` is the final visibility filter. No Bukkit API is called asynchronously.

## Commands and permissions

| Command | Permission | Description |
|---|---|---|
| `/aurum toggle wings` | `aurum.use` | Toggle your own wing effect for all viewers. |
| `/aurum toggle trail` | `aurum.use` | Toggle your own footsteps. |
| `/aurum selfwings` | `aurum.use` | Cycle FULL → REDUCED → HIDDEN for your own view. |
| `/aurum selfwings full` | `aurum.use` | Show all of your own wing particles. |
| `/aurum selfwings reduced` | `aurum.use` | Reduce wing particles sent back to you. |
| `/aurum selfwings hidden` | `aurum.use` | Hide your own wing particles from yourself; other viewers still see them. |
| `/aurum reload` | `aurum.admin` | Reload config.yml and restart the wing task. |

Player settings are saved in `plugins/AurumEffects/players.yml` and survive restarts.

## Configuration

The generated `config.yml` contains per-effect enable flags, wing update interval, particle cap, view distance, wing size/density, flap speeds, self-view density, trail cooldown, and RGB hex colors.

Validated ranges:
- Update interval: 1–20 ticks
- Particle cap: 8–100 per wearer per render
- Visibility distance: 8–96 blocks
- Wing size: 0.5–1.8
- Feather density: 0.35–1.5
- Idle flap speed: 0.01–0.2
- Sprint flap speed: 0.05–0.4
- Self-view density: 0–1
- Trail cooldown: 2–30 ticks

Invalid values are replaced with defaults and logged as warnings. Configuration and player preferences are read/written on the server thread.

## Build

Requirements: JDK 21 and Maven.

```bash
mvn -B clean package
```

Output: `target/AurumEffects.jar`. Copy it to the server's `plugins/` folder.

The project intentionally adds no runtime libraries. Unit checks are dependency-free Java assertions and are run by CI after test compilation:

Linux/macOS:
```bash
java -ea -cp target/classes:target/test-classes com.aurum.AllTests
```

Windows:
```powershell
java -ea -cp "target/classes;target/test-classes" com.aurum.AllTests
```

## In-game validation checklist

- [ ] Full Overworld set (8001–8004): mirrored wings, gold transition, body-yaw alignment.
- [ ] Full Nether set (8011–8014): red/orange feathers and soul-fire accents.
- [ ] Partial/mixed armor sets: no wings or trail.
- [ ] Standing still, walking, sprinting, crouching and swimming.
- [ ] Elytra gliding, riding and sleeping: wings stay hidden.
- [ ] First-person self view: FULL / REDUCED / HIDDEN; other players still see the wearer.
- [ ] Invisible, dead, spectator and vanished players; viewer permissions and configured range.
- [ ] Left/right trail alternation, sprint trail, high-jump landing and teleport/knockback suppression.
- [ ] `/aurum toggle wings`, `/aurum toggle trail`, preferences after restart.
- [ ] `/aurum reload` with valid and invalid configuration values.
- [ ] 50 players wearing complete sets; inspect timings and particle load on the target server.

The <2 ms/tick objective is a measurement target, not a guarantee: profile on the actual server with representative player counts and view distances.
