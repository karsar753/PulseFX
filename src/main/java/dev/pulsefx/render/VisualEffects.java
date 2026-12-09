package dev.pulsefx.render;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.EntityHitResult;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public final class VisualEffects {
    private static final Random RANDOM = new Random();
    private static final List<JumpRing> JUMP_RINGS = new ArrayList<>();

    private static boolean wasOnGround = true;
    private static int tick;
    private static int lastWorldParticleTick;
    private static int lastTargetTick;
    private static Entity targetEntity;

    private static final ParticleEffect BLOOD_DUST =
            new DustParticleEffect(new Vector3f(0.78f, 0.015f, 0.035f), 1.0f);

    private VisualEffects() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(VisualEffects::tick);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            MinecraftClient mc = MinecraftClient.getInstance();

            if (!world.isClient() || player != mc.player) {
                return ActionResult.PASS;
            }

            Feature feature = get("Attack Particle");

            if (feature != null && feature.enabled()) {
                burst(entity, feature);
            }

            return ActionResult.PASS;
        });
    }

    private static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) {
            wasOnGround = true;
            targetEntity = null;
            JUMP_RINGS.clear();
            return;
        }

        tick++;

        var player = mc.player;

        Feature jump = get("Jump Circle");

        if (jump != null && jump.enabled()
                && !wasOnGround && player.isOnGround()) {
            JUMP_RINGS.add(new JumpRing(
                    player.getX(),
                    player.getY() + 0.045,
                    player.getZ(),
                    Math.max(0.35, jump.size() * 1.25),
                    20
            ));
        }

        wasOnGround = player.isOnGround();

        updateJumpRings(mc, jump);

        Feature world = get("World Particle");

        if (world != null && world.enabled()
                && tick - lastWorldParticleTick >= interval(world, 8)) {

            lastWorldParticleTick = tick;

            int count = Math.max(1,
                    Math.min(12, (int) (world.amount() / 18.0)));

            for (int i = 0; i < count; i++) {
                double angle = RANDOM.nextDouble() * Math.PI * 2.0;
                double radius = 1.0 + RANDOM.nextDouble() * 4.0 * world.size();

                double x = player.getX() + Math.cos(angle) * radius;
                double y = player.getY() + 0.35
                        + RANDOM.nextDouble() * 2.0 * world.size();
                double z = player.getZ() + Math.sin(angle) * radius;

                double drift = 0.008 * world.speed();

                ParticleEffect effect = world.mode().equalsIgnoreCase("snow")
                        ? ParticleTypes.SNOWFLAKE
                        : ParticleTypes.END_ROD;

                mc.world.addParticleClient(
                        effect,
                        x, y, z,
                        (RANDOM.nextDouble() - 0.5) * drift,
                        drift * 0.7,
                        (RANDOM.nextDouble() - 0.5) * drift
                );
            }
        }

        updateTargetEsp(mc);
    }

    private static void updateJumpRings(MinecraftClient mc, Feature jump) {
        Iterator<JumpRing> iterator = JUMP_RINGS.iterator();

        while (iterator.hasNext()) {
            JumpRing ring = iterator.next();
            ring.age++;

            double lifetime = jump == null
                    ? 36.0
                    : Math.max(24.0, Math.min(100.0, jump.amount() * 20.0));

            double progress = ring.age / lifetime;

            if (progress >= 1.0) {
                iterator.remove();
                continue;
            }

            double radius = 0.12 + ring.maxRadius * progress;

            for (int i = 0; i < ring.points; i++) {
                double angle = i * Math.PI * 2.0 / ring.points;

                double x = ring.x + Math.cos(angle) * radius;
                double z = ring.z + Math.sin(angle) * radius;

                mc.world.addParticleClient(
                        ParticleTypes.END_ROD,
                        x,
                        ring.y + progress * 0.02,
                        z,
                        Math.cos(angle) * 0.002,
                        0.001,
                        Math.sin(angle) * 0.002
                );
            }
        }
    }

    private static void updateTargetEsp(MinecraftClient mc) {
        Feature esp = get("Target ESP");
        targetEntity = null;

        if (esp == null || !esp.enabled()
                || !(mc.crosshairTarget instanceof EntityHitResult hit)) {
            return;
        }

        Entity target = hit.getEntity();

        if (target == mc.player || !target.isAlive()) {
            return;
        }

        targetEntity = target;

        if (tick - lastTargetTick < interval(esp, 3)) {
            return;
        }

        lastTargetTick = tick;

        int points = 18;
        double radius = Math.max(0.25, esp.size() * 0.72);
        double phase = tick * 0.075 * esp.speed();

        ParticleEffect main = esp.mode().equalsIgnoreCase("souls")
                ? ParticleTypes.SOUL
                : ParticleTypes.END_ROD;

        for (int i = 0; i < points; i++) {
            double angle = phase + i * Math.PI * 2.0 / points;

            mc.world.addParticleClient(
                    main,
                    target.getX() + Math.cos(angle) * radius,
                    target.getY() + target.getHeight()
                            * (0.42 + Math.sin(phase + i * 0.24) * 0.12),
                    target.getZ() + Math.sin(angle) * radius,
                    0,
                    0.006,
                    0
            );
        }
    }

    private static void burst(Entity entity, Feature feature) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world == null) {
            return;
        }

        int count = Math.max(1, Math.min(45, (int) feature.amount()));
        double scale = feature.size() * feature.speed();

        for (int i = 0; i < count; i++) {
            double vx = (RANDOM.nextDouble() - 0.5) * 0.18 * scale;
            double vy = (RANDOM.nextDouble() - 0.2) * 0.18 * scale;
            double vz = (RANDOM.nextDouble() - 0.5) * 0.18 * scale;

            double x = entity.getX()
                    + (RANDOM.nextDouble() - 0.5) * entity.getWidth() * 0.65;

            double y = entity.getY()
                    + entity.getHeight() * (0.35 + RANDOM.nextDouble() * 0.4);

            double z = entity.getZ()
                    + (RANDOM.nextDouble() - 0.5) * entity.getWidth() * 0.65;

            if (feature.mode().equalsIgnoreCase("blood")) {
                mc.world.addParticleClient(
                        BLOOD_DUST, x, y, z,
                        vx * 0.5,
                        Math.abs(vy) * 0.45,
                        vz * 0.5
                );
            } else {
                mc.world.addParticleClient(
                        ParticleTypes.SNOWFLAKE, x, y, z,
                        vx * 0.3,
                        Math.abs(vy) * 0.3,
                        vz * 0.3
                );
            }
        }
    }

    private static int interval(Feature feature, int base) {
        return Math.max(1,
                (int) Math.round(base / feature.speed()));
    }

    private static Feature get(String name) {
        return FeatureManager.find(name).orElse(null);
    }

    public static String activeTarget() {
        return targetEntity == null
                ? ""
                : targetEntity.getName().getString();
    }

    public static Entity targetEntity() {
        return targetEntity;
    }

    private static final class JumpRing {
        private final double x;
        private final double y;
        private final double z;
        private final double maxRadius;
        private final int points;
        private int age;

        private JumpRing(double x, double y, double z,
                         double maxRadius, int points) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.maxRadius = maxRadius;
            this.points = points;
        }
    }
}
