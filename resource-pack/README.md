# AurumEffects resource pack — Visual Redesign V4

Target: Minecraft Java 1.21.4, resource pack format 46.

Companion ZIP: `AurumEffects-ResourcePack-v4.zip`
SHA-1: `ca86c59b00c0f0bc229ff675714ffcbe8c5bee10`

## Design direction

- **Overworld:** pearl-white armor plates over a midnight-blue underlayer, antique-gold bevels and astral-cyan crystal accents.
- **Nether:** obsidian-dark underlayer, deep crimson armor, molten-orange edges and soul-cyan energy details.
- Humanoid and leggings equipment textures retain the original 64×32 UV dimensions and equipment asset IDs.
- Each wing is built from 9 primary flight feathers, 6 secondary coverts, 5 mantle feathers, a central quill and a paired shoulder crystal clasp. Feather roots are staggered along the shoulder line to create a curved fan rather than a single-point starburst.
- Existing wing item-model IDs, equipment asset IDs and armor CMD mappings remain unchanged.

## Animation

The resource pack contains static geometry. AurumEffects drives the wings with interpolated idle breathing, walking flap, stronger sprint movement, secondary pitch/yaw sway, subtle body lift and folded crouch/swim poses. The V4 display scale has been enlarged to make the wing silhouette visible at normal third-person distance.

## Installation

Host this exact ZIP at a direct HTTPS URL and configure `resource-pack.enabled`, `resource-pack.url` and `resource-pack.sha1` in `plugins/AurumEffects/config.yml`.

The wings and armor continue to use vanilla Minecraft 1.21.4 item-model/equipment rendering. The resource pack customizes the 64×32 armor textures and 3D wing models; it does not replace the vanilla player-body armor geometry with modded geometry.
