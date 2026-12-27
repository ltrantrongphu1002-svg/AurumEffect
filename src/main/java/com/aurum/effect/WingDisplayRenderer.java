package com.aurum.effect;

import com.aurum.AurumEffects;
import com.aurum.armor.ArmorSet;
import com.aurum.config.EffectConfig;
import com.aurum.config.SelfWingMode;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Renders textured 3D wings with vanilla ItemDisplay entities.
 * Entities are hidden by default and shown only to viewers who can see the
 * wearer and have successfully loaded the Aurum resource pack.
 */
final class WingDisplayRenderer {
    private static final float FULL_SCALE = 1.12f;
    private static final float REDUCED_SELF_SCALE = 0.68f;

    private final AurumEffects plugin;
    private final Map<UUID, WingBundle> bundles = new HashMap<>();

    WingDisplayRenderer(AurumEffects plugin) {
        this.plugin = plugin;
    }

    void render(Player wearer, ArmorSet set, long tick, EffectConfig config,
                SelfWingMode selfMode) {
        if (!EffectVisibility.eligibleWearer(wearer) || wearer.isGliding()
                || wearer.isSleeping() || wearer.isInsideVehicle()) {
            remove(wearer.getUniqueId());
            return;
        }

        List<Player> publicViewers = new ArrayList<>();
        for (Player viewer : EffectVisibility.viewers(wearer, config.viewDistance())) {
            if (!viewer.equals(wearer) && viewer.hasResourcePack()) {
                publicViewers.add(viewer);
            }
        }

        boolean selfVisible = wearer.hasResourcePack() && selfMode != SelfWingMode.HIDDEN;
        if (publicViewers.isEmpty() && !selfVisible) {
            remove(wearer.getUniqueId());
            return;
        }

        WingBundle bundle = bundles.computeIfAbsent(wearer.getUniqueId(),
                ignored -> createBundle(wearer, set));
        if (bundle.set != set) {
            bundle.set = set;
            updateItem(bundle.publicLeft, modelId(set, "left"));
            updateItem(bundle.publicRight, modelId(set, "right"));
            updateItem(bundle.selfLeft, modelId(set, "left"));
            updateItem(bundle.selfRight, modelId(set, "right"));
        }

        Location body = wearer.getLocation();
        double yawRadians = Math.toRadians(body.getYaw());
        Vector forward = new Vector(-Math.sin(yawRadians), 0, Math.cos(yawRadians));
        Vector back = forward.multiply(-1);
        double shoulderHeight = 1.30;
        if (wearer.isSneaking()) shoulderHeight = 1.13;
        if (wearer.isSwimming()) shoulderHeight = 1.02;

        Location anchor = body.clone().add(back.multiply(0.24)).add(0, shoulderHeight, 0);
        anchor.setPitch(0.0f);

        boolean sprinting = wearer.isSprinting();
        double speed = sprinting ? config.runFlapSpeed() : config.idleFlapSpeed();
        double amplitude = sprinting ? 0.34 : 0.21;
        float flap = (float) (Math.sin(tick * speed) * amplitude);

        move(bundle.publicLeft, anchor, -flap, FULL_SCALE);
        move(bundle.publicRight, anchor, flap, FULL_SCALE);

        float selfScale = switch (selfMode) {
            case FULL -> FULL_SCALE;
            case REDUCED -> REDUCED_SELF_SCALE;
            case HIDDEN -> 0.0f;
        };
        if (selfVisible) {
            move(bundle.selfLeft, anchor, -flap, selfScale);
            move(bundle.selfRight, anchor, flap, selfScale);
        }

        syncVisibility(bundle.publicLeft, publicViewers);
        syncVisibility(bundle.publicRight, publicViewers);
        List<Player> selfViewers = selfVisible ? List.of(wearer) : List.of();
        syncVisibility(bundle.selfLeft, selfViewers);
        syncVisibility(bundle.selfRight, selfViewers);
    }

    void remove(UUID wearerId) {
        WingBundle bundle = bundles.remove(wearerId);
        if (bundle == null) return;
        removeDisplay(bundle.publicLeft);
        removeDisplay(bundle.publicRight);
        removeDisplay(bundle.selfLeft);
        removeDisplay(bundle.selfRight);
    }

    void removeMissing(Set<UUID> activeWearers) {
        for (UUID id : new HashSet<>(bundles.keySet())) {
            if (!activeWearers.contains(id)) remove(id);
        }
    }

    void removeAll() {
        for (UUID id : new HashSet<>(bundles.keySet())) remove(id);
    }

    private WingBundle createBundle(Player wearer, ArmorSet set) {
        Location location = wearer.getLocation();
        ModelDisplay publicLeft = spawn(wearer.getWorld(), location, modelId(set, "left"));
        ModelDisplay publicRight = spawn(wearer.getWorld(), location, modelId(set, "right"));
        ModelDisplay selfLeft = spawn(wearer.getWorld(), location, modelId(set, "left"));
        ModelDisplay selfRight = spawn(wearer.getWorld(), location, modelId(set, "right"));
        return new WingBundle(set, publicLeft, publicRight, selfLeft, selfRight);
    }

    private ModelDisplay spawn(World world, Location location, String itemModel) {
        ItemStack stack = modelItem(itemModel);
        ItemDisplay entity = world.spawn(location, ItemDisplay.class, display -> {
            display.setItemStack(stack);
            display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            display.setBillboard(Display.Billboard.FIXED);
            display.setVisibleByDefault(false);
            display.setPersistent(false);
            display.setGravity(false);
            display.setInvulnerable(true);
            display.setSilent(true);
            display.setShadowRadius(0.0f);
            display.setShadowStrength(0.0f);
            display.setViewRange(1.0f);
            display.setInterpolationDuration(3);
            display.setTransformation(transformation(0.0f, FULL_SCALE));
        });
        return new ModelDisplay(entity);
    }

    private void move(ModelDisplay model, Location anchor, double angle, float scale) {
        if (model.entity == null || !model.entity.isValid()) return;
        model.entity.setInterpolationDuration(3);
        model.entity.setTransformation(transformation((float) angle, scale));
        model.entity.teleport(anchor);
    }

    private Transformation transformation(float angle, float scale) {
        return new Transformation(
                new Vector3f(0.0f, 0.0f, 0.0f),
                new Quaternionf().rotationZ(angle),
                new Vector3f(scale, scale, scale),
                new Quaternionf()
        );
    }

    private void syncVisibility(ModelDisplay model, List<Player> viewers) {
        if (model.entity == null || !model.entity.isValid()) return;

        Set<UUID> desired = new HashSet<>();
        for (Player viewer : viewers) {
            if (viewer.isOnline()) desired.add(viewer.getUniqueId());
        }

        for (UUID previous : new HashSet<>(model.visibleTo)) {
            if (desired.contains(previous)) continue;
            Player viewer = Bukkit.getPlayer(previous);
            if (viewer != null) viewer.hideEntity(plugin, model.entity);
            model.visibleTo.remove(previous);
        }

        for (Player viewer : viewers) {
            UUID id = viewer.getUniqueId();
            if (model.visibleTo.add(id)) {
                viewer.showEntity(plugin, model.entity);
            }
        }
    }

    private void updateItem(ModelDisplay model, String itemModel) {
        if (model.entity == null || !model.entity.isValid()) return;
        model.entity.setItemStack(modelItem(itemModel));
    }

    private ItemStack modelItem(String itemModel) {
        ItemStack stack = new ItemStack(Material.PAPER);
        ItemMeta meta = stack.getItemMeta();
        meta.setItemModel(new NamespacedKey("aurum", itemModel));
        stack.setItemMeta(meta);
        return stack;
    }

    private String modelId(ArmorSet set, String side) {
        String realm = set == ArmorSet.OVERWORLD ? "overworld" : "nether";
        return "wing_" + realm + "_" + side;
    }

    private void removeDisplay(ModelDisplay model) {
        for (UUID viewerId : new HashSet<>(model.visibleTo)) {
            Player viewer = Bukkit.getPlayer(viewerId);
            if (viewer != null && model.entity != null) {
                viewer.hideEntity(plugin, model.entity);
            }
        }
        model.visibleTo.clear();
        if (model.entity != null && model.entity.isValid()) model.entity.remove();
    }

    private static final class ModelDisplay {
        private final ItemDisplay entity;
        private final Set<UUID> visibleTo = new HashSet<>();

        private ModelDisplay(ItemDisplay entity) {
            this.entity = entity;
        }
    }

    private static final class WingBundle {
        private ArmorSet set;
        private final ModelDisplay publicLeft;
        private final ModelDisplay publicRight;
        private final ModelDisplay selfLeft;
        private final ModelDisplay selfRight;

        private WingBundle(ArmorSet set, ModelDisplay publicLeft, ModelDisplay publicRight,
                           ModelDisplay selfLeft, ModelDisplay selfRight) {
            this.set = set;
            this.publicLeft = publicLeft;
            this.publicRight = publicRight;
            this.selfLeft = selfLeft;
            this.selfRight = selfRight;
        }
    }
}
