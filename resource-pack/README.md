# AurumEffects resource pack — Visual Redesign V3

Target: Minecraft Java 1.21.4, resource pack format 46.

The companion ZIP is delivered separately as `AurumEffects-ResourcePack-v3.zip`.
SHA-1: `237e1e1fc8fdf5beb299d9733fe451649bc5aafe`

## Visual design

- **Overworld:** midnight alloy shadows, pearl/steel plates, antique-gold bevels and cyan crystal sockets.
- **Nether:** obsidian shadows, deep crimson armor, molten-orange seams and soul-cyan crystal accents.
- The humanoid and leggings equipment textures retain the existing 64×32 UV dimensions.
- Four mirrored 3D wing models use eight primary feathers, four shoulder coverts, a central quill, a shoulder crystal and an outer shard on each side.
- CMD values, equipment asset identifiers and item model identifiers remain unchanged.

For automatic server delivery, host this exact ZIP at a direct HTTPS URL and configure `resource-pack.enabled`, `resource-pack.url` and `resource-pack.sha1` in `plugins/AurumEffects/config.yml`.

The wing animation is driven by the plugin rather than texture frames. The plugin applies a slow idle breath, movement-aware flap, stronger sprint cycle, subtle secondary pitch/yaw sway, and folded crouch/swim poses.

The design takes cues from the supplied Triple Realm Artisan kit (obsidian/magma, astral crystal and alloy panel motifs); no original Blockbench project files are modified or included.
