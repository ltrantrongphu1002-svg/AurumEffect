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

/** Renders layered, textured 3D wings with two vanilla ItemDisplay entities per wearer. */
final class WingDisplayRenderer {
    private static final float BASE_SCALE = 2.35f;
    private static final int INTERPOLATION_TICKS = 2;

    private final AurumEffects plugin;
    private final Map<UUID, WingBundle> bundles = new HashMap<>();

    WingDisplayRenderer(AurumEffects plugin) {
        this.plugin = plugin;
    }

    void render(Player wearer, ArmorSet set, long tick, EffectConfig config,
                SelfWingMode selfMode, boolean resourcePackEnabled) {
        if (!resourcePackEnabled || !EffectVisibility.eligibleWearer(wearer)
                || wearer.isGliding() || wearer.isSleeping() || wearer.isInsideVehicle()) {
            remove(wearer.getUniqueId());
            return;
        }

        List<Player> viewers = new ArrayList<>();
        for (Player viewer : EffectVisibility.viewers(wearer, config.viewDistance())) {
            if (!viewer.hasResourcePack()) continue;
            if (viewer.equals(wearer) && selfMode == SelfWingMode.HIDDEN) continue;
            viewers.add(viewer);
        }
        if (viewers.isEmpty()) {
            remove(wearer.getUniqueId());
            return;
        }

        UUID wearerId = wearer.getUniqueId();
        WingBundle bundle = bundles.get(wearerId);
        if (bundle != null && (!bundle.worldId.equals(wearer.getWorld().getUID()) || !bundle.isValid())) {
            remove(wearerId);
            bundle = null;
        }
        if (bundle == null) {
            bundle = createBundle(wearer, set);
            bundles.put(wearerId, bundle);
        } else if (bundle.set != set) {
            bundle.set = set;
            updateItem(bundle.left, modelId(set, "left"));
            updateItem(bundle.right, modelId(set, "right"));
        }

        Location body = wearer.getLocation();
        double yaw = Math.toRadians(body.getYaw());
        Vector forward = new Vector(-Math.sin(yaw), 0.0, Math.cos(yaw));
        Vector back = forward.clone().multiply(-1.0);

        double shoulderHeight = 1.32;
        double poseScale = 1.0;
        double fold = 0.0;
        if (wearer.isSneaking()) {
            shoulderHeight = 1.16;
            poseScale = 0.94;
            fold = 0.20;
        }
        if (wearer.isSwimming()) {
            shoulderHeight = 1.04;
            poseScale = 0.84;
            fold = 0.34;
        }

        Location anchor = body.clone().add(back.multiply(0.19)).add(0.0, shoulderHeight, 0.0);
        anchor.setPitch(0.0f);

        Vector velocity = wearer.getVelocity();
        double horizontalSpeed = Math.sqrt(velocity.getX() * velocity.getX()
                + velocity.getZ() * velocity.getZ());
        boolean sprinting = wearer.isSprinting();
        boolean moving = horizontalSpeed > 0.045;
        double speed = sprinting ? config.runFlapSpeed()
                : config.idleFlapSpeed() * (moving ? 1.30 : 0.58);
        double amplitude = sprinting ? 0.52 : moving ? 0.25 : 0.105;
        if (wearer.isSwimming()) amplitude = 0.045;

        double phase = tick * speed;
        float primary = (float) Math.sin(phase);
        float secondary = (float) Math.sin(phase * 2.0 + 0.72);
        float flap = primary * (float) amplitude + secondary * 0.035f;
        float featherSway = secondary * 0.065f;
        float bodyLift = (float) Math.sin(phase * 0.5) * (sprinting ? 0.022f : 0.012f);
        float scalePulse = 1.0f + (float) Math.sin(phase * 0.5 + 0.35) * 0.012f;
        float scale = BASE_SCALE * (float) config.wingScale() * (float) poseScale * scalePulse;
        float forwardTilt = sprinting ? 0.10f : moving ? 0.045f : 0.015f;
        float yawSway = secondary * (sprinting ? 0.075f : 0.035f);

        move(bundle.left, anchor, -flap - (float) fold - featherSway,
                forwardTilt, yawSway, scale, bodyLift);
        move(bundle.right, anchor, flap + (float) fold + featherSway,
                -forwardTilt, -yawSway, scale, bodyLift);
        syncVisibility(bundle.left, viewers);
        syncVisibility(bundle.right, viewers);
    }

    void remove(UUID wearerId) {
        WingBundle bundle = bundles.remove(wearerId);
        if (bundle == null) return;
        removeDisplay(bundle.left);
        removeDisplay(bundle.right);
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
        ModelDisplay left = spawn(wearer.getWorld(), location, modelId(set, "left"));
        ModelDisplay right = spawn(wearer.getWorld(), location, modelId(set, "right"));
        return new WingBundle(set, wearer.getWorld().getUID(), left, right);
    }

    private ModelDisplay spawn(World world, Location location, String itemModel) {
        ItemDisplay entity = world.spawn(location, ItemDisplay.class, display -> {
            display.setItemStack(modelItem(itemModel));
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
            display.setInterpolationDuration(INTERPOLATION_TICKS);
            display.setTransformation(transformation(0.0f, 0.0f, 0.0f, BASE_SCALE, 0.0f));
        });
        return new ModelDisplay(entity);
    }

    private void move(ModelDisplay model, Location anchor, float angle, float pitch,
                      float yaw, float scale, float lift) {
        if (model.entity == null || !model.entity.isValid()) return;
        model.entity.setInterpolationDuration(INTERPOLATION_TICKS);
        model.entity.setTransformation(transformation(angle, pitch, yaw, scale, lift));
        model.entity.teleport(anchor);
    }

    private Transformation transformation(float angle, float pitch, float yaw,
                                           float scale, float lift) {
        Quaternionf rotation = new Quaternionf()
                .rotationZ(angle)
                .mul(new Quaternionf().rotationX(pitch))
                .mul(new Quaternionf().rotationY(yaw));
        return new Transformation(
                new Vector3f(0.0f, lift, 0.0f),
                rotation,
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
            if (model.visibleTo.add(id)) viewer.showEntity(plugin, model.entity);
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
            if (viewer != null && model.entity != null) viewer.hideEntity(plugin, model.entity);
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
        private final UUID worldId;
        private final ModelDisplay left;
        private final ModelDisplay right;

        private WingBundle(ArmorSet set, UUID worldId, ModelDisplay left, ModelDisplay right) {
            this.set = set;
            this.worldId = worldId;
            this.left = left;
            this.right = right;
        }

        private boolean isValid() {
            return left.entity != null && left.entity.isValid()
                    && right.entity != null && right.entity.isValid();
        }
    }
}
