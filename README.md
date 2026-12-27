# AurumEffects

Paper plugin for Paper 1.21.4 / Java 21. AurumEffects adds custom wearable armor skins, textured 3D wings and subtle alternating footsteps.

## Compatibility

Existing armor items remain supported without migration. All Custom Model Data values are unchanged:

| Set | Helmet | Chestplate | Leggings | Boots |
|---|---:|---:|---:|---:|
| Overworld | 8001 | 8002 | 8003 | 8004 |
| Nether | 8011 | 8012 | 8013 | 8014 |

Tool CMD values 8005–8009 and 8015–8019 remain declared in AurumCMD and are not used for armor detection.

## Custom skin pack — Visual Redesign V3

The companion ZIP is `AurumEffects-ResourcePack-v3.zip` for Minecraft Java 1.21.4 (resource pack format 46).

SHA-1: `237e1e1fc8fdf5beb299d9733fe451649bc5aafe`

- Overworld: midnight alloy shadows, pearl/steel armor plates, antique-gold bevels and cyan crystal accents.
- Nether: obsidian shadows, deep crimson plates, molten-orange seams and soul-cyan crystal accents.
- Original armor UV dimensions, CMD values and equipment asset IDs are preserved.
- Each wing has a broad layered silhouette: eight primary feathers, four shoulder coverts, a central quill, crystal socket and outer shard.
- The 3D models remain standard vanilla item models; the plugin still uses two ItemDisplay entities per wearer.

### Resource-pack delivery

Automatic server delivery remains disabled by default because the server owner must host the exact ZIP at a direct HTTPS URL. Configure:

~~~yaml
resource-pack:
  enabled: true
  required: false
  url: "https://your-host.example/AurumEffects-ResourcePack-v3.zip"
  sha1: "237e1e1fc8fdf5beb299d9733fe451649bc5aafe"
~~~

The plugin only activates custom armor equipment assets when every online player has loaded the pack. Viewers who have not loaded it keep the fallback particle wings; players who have loaded it see the textured 3D wings.

## Effects and animation

- Slow idle breathing, more active walking flap, and a stronger sprint flap.
- Secondary pitch/yaw sway and subtle scale/bob motion prevent the wings from looking like rigid rotating boards.
- Wings fold inward while sneaking/swimming and stay hidden while gliding, sleeping or riding.
- Overworld particles use cyan/gold highlights; Nether particles use ember and soul-cyan accents.
- Footsteps retain their alternating left/right pattern and sprint/landing cues.
- Particle visibility still respects view distance, player visibility, resource-pack state and self-view preference.

## Commands and permissions

| Command | Permission | Description |
|---|---|---|
| /aurum toggle wings | aurum.use | Toggle your own wing effect for all viewers. |
| /aurum toggle trail | aurum.use | Toggle your own footsteps. |
| /aurum selfwings | aurum.use | Cycle FULL → REDUCED → HIDDEN for your own particle view. |
| /aurum selfwings full | aurum.use | Show all of your own particle effects. |
| /aurum selfwings reduced | aurum.use | Reduce particles sent back to you. |
| /aurum selfwings hidden | aurum.use | Hide your own particle effect; other viewers still see the wearer. |
| /aurum reload | aurum.admin | Reload config.yml and restart the effects task. |

Player settings are saved in `plugins/AurumEffects/players.yml` and survive restarts.

## Build

Requirements: JDK 21 and Maven.

~~~bash
mvn -B clean package
~~~

Output: `target/AurumEffects.jar`. Copy it to the server's `plugins/` folder.

The project intentionally adds no runtime libraries. Unit checks are dependency-free Java assertions and are run by CI after test compilation:

Linux/macOS:
~~~bash
java -ea -cp target/classes:target/test-classes com.aurum.AllTests
~~~

Windows:
~~~powershell
java -ea -cp "target/classes;target/test-classes" com.aurum.AllTests
~~~

## In-game validation checklist

- [ ] Full Overworld set (8001–8004): armor texture, 3D wings, gold and crystal accents.
- [ ] Full Nether set (8011–8014): armor texture, obsidian/crimson wings and soul-cyan accents.
- [ ] Partial armor: matching individual pieces receive their skin; wings require a complete matching set.
- [ ] Standing, walking, sprinting, crouching and swimming; inspect transition smoothness and wing attachment.
- [ ] Elytra gliding, riding and sleeping: wings stay hidden.
- [ ] First-person self view: FULL / REDUCED / HIDDEN particles; other viewers still see the 3D wings.
- [ ] Players who accept, decline or disable the server resource pack.
- [ ] Invisible, dead, spectator and vanished players; viewer permissions and configured range.
- [ ] Left/right trail alternation, sprint trail, high-jump landing and teleport/knockback suppression.
- [ ] /aurum toggle wings, /aurum toggle trail, preferences after restart.
- [ ] /aurum reload with valid and invalid configuration values.
- [ ] 50 players wearing complete sets; inspect timings and entity/particle load on the target server.

The <2 ms/tick objective is a measurement target, not a guarantee: profile on the actual server with representative player counts and view distances. A live Paper 1.21.4 client test is still required to verify the final model placement, armor UV appearance and animation feel.
