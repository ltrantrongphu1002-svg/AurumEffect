# AurumEffects

Paper plugin for Paper 1.21.4 / Java 21. AurumEffects adds custom wearable armor skins, textured 3D wings and subtle alternating footsteps.

## Compatibility

Existing armor items remain supported without migration. All Custom Model Data values are unchanged:

| Set | Helmet | Chestplate | Leggings | Boots |
|---|---:|---:|---:|---:|
| Overworld | 8001 | 8002 | 8003 | 8004 |
| Nether | 8011 | 8012 | 8013 | 8014 |

Tool CMD values 8005–8009 and 8015–8019 remain declared in AurumCMD and are not used for armor detection.

## Custom skin pack

The companion resource pack is for Minecraft Java 1.21.4 (resource pack format 46). It is delivered separately as AurumEffects-ResourcePack.zip. SHA-1:

fd4b7a9546f98fcb6d4b7f7f8e8ac54b7a3492bf

- Overworld armor: pearl/navy segmented plates, gold trim and cyan crystal accents.
- Nether armor: obsidian plates, crimson seams, ember-orange highlights and soul-cyan details.
- Armor uses real player equipment textures and equipment assets, not inventory-only icons. The plugin assigns matching equipment assets to legacy Aurum armor CMD while preserving material, enchantments and attributes.
- Each wing is a 3D cuboid assembly with five individually angled feather parts and a raised shoulder socket. Paper ItemDisplay entities interpolate the mirrored wings.
- The art direction takes cues from the supplied SMRPG pack: Nether magma/basalt tones, astral crystal highlights and Space-style alloy paneling.

### Resource-pack delivery

Automatic server delivery is disabled by default because the server owner must host the exact ZIP at a direct HTTPS URL. Upload it to a stable HTTPS host, then configure:

~~~yaml
resource-pack:
  enabled: true
  required: false
  url: "https://your-host.example/AurumEffects-ResourcePack.zip"
  sha1: "fd4b7a9546f98fcb6d4b7f7f8e8ac54b7a3492bf"
~~~

Set required: true only when you want to disconnect clients who decline the pack. To prevent missing armor textures for non-accepting viewers, the plugin enables custom armor equipment assets only when all online players have successfully loaded the pack. Until then the original vanilla armor rendering remains active. The 3D wings are sent only to viewers whose client has loaded the pack; others receive the particle-wing fallback.

For manual testing, players can install the companion ZIP as a client resource pack. Server-side custom armor activation still requires automatic pack delivery so the plugin can verify load status.

## Effects

- Overworld wings: pearl/gold/cyan feather models and a light particle shimmer.
- Nether wings: obsidian/crimson models with ember-orange and soul-cyan accents.
- Animation: sinusoidal flap; faster while sprinting. Orientation uses entity/body yaw, not eye location.
- Pose handling: wings fold inward while sneaking/swimming and stay hidden while gliding, sleeping or riding.
- Footsteps: alternating left/right dust marks; sprinting has a stronger mark and high jumps have a short landing puff.
- No foot/hand rings and no hit particles are generated.

Particles are sent only to online viewers who can see the wearer and are within the configured distance. Spectators, dead and invisible wearers are skipped. Common vanish metadata is recognized; per-viewer canSee() is the final visibility filter. Model entities are invisible by default and explicitly shown to eligible viewers. No Bukkit API is called asynchronously.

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

Player settings are saved in plugins/AurumEffects/players.yml and survive restarts.

## Build

Requirements: JDK 21 and Maven.

~~~bash
mvn -B clean package
~~~

Output: target/AurumEffects.jar. Copy it to the server's plugins/ folder.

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
- [ ] Standing, walking, sprinting, crouching and swimming.
- [ ] Elytra gliding, riding and sleeping: wings stay hidden.
- [ ] First-person self view: FULL / REDUCED / HIDDEN particles; other viewers still see the 3D wings.
- [ ] Players who accept, decline or disable the server resource pack.
- [ ] Invisible, dead, spectator and vanished players; viewer permissions and configured range.
- [ ] Left/right trail alternation, sprint trail, high-jump landing and teleport/knockback suppression.
- [ ] /aurum toggle wings, /aurum toggle trail, preferences after restart.
- [ ] /aurum reload with valid and invalid configuration values.
- [ ] 50 players wearing complete sets; inspect timings and entity/particle load on the target server.

The <2 ms/tick objective is a measurement target, not a guarantee: profile on the actual server with representative player counts and view distances.
