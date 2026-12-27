# AurumEffects

Paper plugin for **Paper 1.21.4 / Java 21**. AurumEffects adds custom wearable armor skins, textured 3D wings and subtle alternating footsteps.

## Compatibility

Existing armor items remain supported without migration. All Custom Model Data values are unchanged:

| Set | Helmet | Chestplate | Leggings | Boots |
|---|---:|---:|---:|---:|
| Overworld | 8001 | 8002 | 8003 | 8004 |
| Nether | 8011 | 8012 | 8013 | 8014 |

Tool CMD values 8005–8009 and 8015–8019 remain declared in AurumCMD and are not used for armor detection.

## Custom skin pack

The companion resource pack is for Java 1.21.4 (resource pack format 46) and is supplied separately as `AurumEffects-ResourcePack.zip`. Its SHA-1 is `3ce3c96f43b01505145c5ea6e21fb129ae733e8d`.

- Overworld armor: pearl/navy plates, gold trim and cyan crystal accents.
- Nether armor: obsidian plates, crimson seams, ember-orange highlights and soul-cyan details.
- Armor textures are real player equipment textures, not inventory-only icons. The plugin assigns the correct equipment asset to each matching armor piece while preserving its original material and CMD.
- The wing models are 3D cuboid meshes with custom pixel textures. Paper ItemDisplay entities animate the mirrored wings; no client mod, OptiFine, NMS or runtime dependency is required.
- The resource pack is optional. Players must load it from the server's pack prompt or server pack configuration to see custom armor and 3D wings. Players without it continue to receive the particle-wing fallback.

### Automatic server delivery

The plugin can send the pack itself, but it is disabled by default because a server owner must host the ZIP at a stable HTTPS URL. After uploading it, set:

```yaml
resource-pack:
  enabled: true
  required: false
  url: "https://your-host.example/AurumEffects-ResourcePack.zip"
  sha1: "3ce3c96f43b01505145c5ea6e21fb129ae733e8d"
```

The URL must be direct-download HTTPS and the SHA-1 must match the exact uploaded ZIP. The plugin will ask online and newly joining players to load the pack. Keep `required: false` while testing; set it to true only when every player must use the custom look.

## Effects

- **Overworld wings:** mirrored 3D feather meshes with a pale-gold and cyan-crystal palette, plus a light particle shimmer.
- **Nether wings:** 3D obsidian/crimson feathers with ember-orange and soul-cyan highlights.
- **Animation:** sinusoidal flap; slower at rest and faster while sprinting. Orientation uses entity/body yaw, not eye location.
- **Pose handling:** wings are lowered while sneaking/swimming, and hidden while gliding, sleeping or riding.
- **Footsteps:** alternating left/right dust marks; sprinting has a stronger mark and a high landing gets a short impact puff.
- No foot/hand rings and no hit particles are generated.

Particles are sent only to online viewers who can see the wearer and are within the configured distance. Spectators, dead and invisible wearers are skipped. Common vanish metadata is recognized; per-viewer `canSee()` is the final visibility filter. Model entities are hidden by default and explicitly shown only to eligible resource-pack viewers. No Bukkit API is called asynchronously.

## Commands and permissions

| Command | Permission | Description |
|---|---|---|
| `/aurum toggle wings` | `aurum.use` | Toggle your own wing effect for all viewers. |
| `/aurum toggle trail` | `aurum.use` | Toggle your own footsteps. |
| `/aurum selfwings` | `aurum.use` | Cycle FULL → REDUCED → HIDDEN for your own view. |
| `/aurum selfwings full` | `aurum.use` | Show the full self-view. |
| `/aurum selfwings reduced` | `aurum.use` | Show a smaller self-view. |
| `/aurum selfwings hidden` | `aurum.use` | Hide your own wing effect; other viewers still see the wearer. |
| `/aurum reload` | `aurum.admin` | Reload config.yml and restart the wing task. |

Player settings are saved in `plugins/AurumEffects/players.yml` and survive restarts.

## Configuration

`config.yml` includes resource-pack enable/required flags, HTTPS URL and lowercase SHA-1, plus per-effect enable flags, wing update interval, particle cap, view distance, wing size/density, flap speeds, self-view density, trail cooldown and RGB hex colors.

Validated effect ranges:
- Update interval: 1–20 ticks
- Particle cap: 8–100 per wearer per render
- Visibility distance: 8–96 blocks
- Wing size: 0.5–1.8
- Feather density: 0.35–1.5
- Idle flap speed: 0.01–0.2
- Sprint flap speed: 0.05–0.4
- Self-view density: 0–1
- Trail cooldown: 2–30 ticks

Invalid effect values are replaced with defaults and logged as warnings. Configuration and player preferences are read/written on the server thread.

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

- [ ] Full Overworld set (8001–8004): armor texture, 3D wings, gold and crystal accents.
- [ ] Full Nether set (8011–8014): armor texture, obsidian/crimson wings and soul-cyan accents.
- [ ] Partial armor: matching individual pieces receive their skin; wings require a complete matching set.
- [ ] Standing, walking, sprinting, crouching and swimming.
- [ ] Elytra gliding, riding and sleeping: wings stay hidden.
- [ ] First-person self view: FULL / REDUCED / HIDDEN; other viewers still see the wearer.
- [ ] Players who accept, decline or disable the server resource pack.
- [ ] Invisible, dead, spectator and vanished players; viewer permissions and configured range.
- [ ] Left/right trail alternation, sprint trail, high-jump landing and teleport/knockback suppression.
- [ ] `/aurum toggle wings`, `/aurum toggle trail`, preferences after restart.
- [ ] `/aurum reload` with valid and invalid configuration values.
- [ ] 50 players wearing complete sets; inspect timings and entity/particle load on the target server.

The <2 ms/tick objective is a measurement target, not a guarantee: profile on the actual server with representative player counts and view distances.
