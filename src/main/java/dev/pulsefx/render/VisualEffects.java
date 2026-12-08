package dev.pulsefx.render;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.friends.FriendsManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.EntityHitResult;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Animated client-side visual effects. All effects are cosmetic and local to this client. */
public final class VisualEffects {
    private static final Random RANDOM = new Random();
    private static final List<JumpRing> JUMP_RINGS = new ArrayList<>();
    private static boolean wasOnGround = true;
    private static int tick;
    private static int lastWorldParticleTick;
    private static int lastTrailTick;
    private static int lastTargetTick;
    private static int lastHatTick;
    private static String activeTarget = "";

    private VisualEffects() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(VisualEffects::tick);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!world.isClient() || player != mc.player) return ActionResult.PASS;
            Feature f = get("Attack Particle");
            if (f != null && f.enabled()) burst(entity, f);
            return ActionResult.PASS;
        });
    }

    private static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) {
            wasOnGround = true;
            activeTarget = "";
            JUMP_RINGS.clear();
            return;
        }
        tick++;
        var player = mc.player;

        // Expanding jump rings are animated over several ticks rather than appearing as one static burst.
        Feature jump = get("Jump Circle");
        if (jump != null && jump.enabled() && !wasOnGround && player.isOnGround()) {
            JUMP_RINGS.add(new JumpRing(player.getX(), player.getY() + 0.045, player.getZ(),
                    Math.max(0.35, jump.size() * 1.45), 32));
        }
        wasOnGround = player.isOnGround();
        updateJumpRings(mc);

        Feature world = get("World Particle");
        if (world != null && world.enabled()
                && tick - lastWorldParticleTick >= interval(world, 8)) {
            lastWorldParticleTick = tick;
            int count = Math.max(1, Math.min(35, (int) (world.amount() / 7.0)));
            for (int i = 0; i < count; i++) {
                double a = RANDOM.nextDouble() * Math.PI * 2.0;
                double r = 1.0 + RANDOM.nextDouble() * 4.5 * world.size();
                double x = player.getX() + Math.cos(a) * r;
                double y = player.getY() + 0.35 + RANDOM.nextDouble() * 2.2 * world.size();
                double z = player.getZ() + Math.sin(a) * r;
                double drift = 0.008 * world.speed();
                spawnStyle(mc, world, x, y, z,
                        (RANDOM.nextDouble() - .5) * drift, drift * .7,
                        (RANDOM.nextDouble() - .5) * drift);
            }
        }

        Feature trails = get("Trails");
        if (trails != null && trails.enabled()
                && tick - lastTrailTick >= interval(trails, 3)) {
            lastTrailTick = tick;
            if (player.getVelocity().horizontalLengthSquared() > 0.0015) {
                int count = Math.max(1, Math.min(5, (int) Math.ceil(trails.amount() / 20.0)));
                for (int i = 0; i < count; i++) {
                    double spread = 0.10 * trails.size();
                    double x = player.getX() + (RANDOM.nextDouble() - .5) * spread;
                    double y = player.getY() + 0.12 + RANDOM.nextDouble() * spread;
                    double z = player.getZ() + (RANDOM.nextDouble() - .5) * spread;
                    ParticleEffect p = (i % 2 == 0) ? ParticleTypes.END_ROD : ParticleTypes.CRIT;
                    mc.world.addParticleClient(p, x, y, z, 0, 0.008 * trails.speed(), 0);
                }
            }
        }

        updateTargetEsp(mc);
        updateChinaHat(mc, player);
    }

    private static double jumpLifetimeTicks() {
        Feature jump = get("Jump Circle");
        return jump == null ? 60.0 : jump.amount() * 20.0;
    }

    private static void updateJumpRings(MinecraftClient mc) {
        Iterator<JumpRing> iterator = JUMP_RINGS.iterator();
        while (iterator.hasNext()) {
            JumpRing ring = iterator.next();
            ring.age++;
            double progress = ring.age / Math.max(40.0, Math.min(100.0, jumpLifetimeTicks()));
            if (progress >= 1.0) {
                iterator.remove();
                continue;
            }
            double radius = 0.12 + ring.maxRadius * progress;
            int points = ring.points;
            for (int i = 0; i < points; i++) {
                double a = i * Math.PI * 2.0 / points;
                double x = ring.x + Math.cos(a) * radius;
                double z = ring.z + Math.sin(a) * radius;
                ParticleEffect p = (i % 3 == 0) ? ParticleTypes.FLAME : ParticleTypes.LAVA;
                mc.world.addParticleClient(p, x, ring.y + progress * 0.025, z,
                        Math.cos(a) * 0.006, 0.002, Math.sin(a) * 0.006);
            }
        }
    }

    private static void updateTargetEsp(MinecraftClient mc) {
        Feature esp = get("Target ESP");
        activeTarget = "";
        if (esp == null || !esp.enabled() || !(mc.crosshairTarget instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (target == mc.player || !target.isAlive()) return;
        activeTarget = target.getName().getString();
        if (tick - lastTargetTick < interval(esp, 3)) return;
        lastTargetTick = tick;

        int points = Math.max(10, Math.min(50, (int) (esp.amount() * 8)));
        double radius = Math.max(0.25, esp.size() * 0.72);
        double phase = tick * 0.075 * esp.speed();
        ParticleEffect main = esp.mode().equalsIgnoreCase("souls") ? ParticleTypes.SOUL : ParticleTypes.END_ROD;
        for (int i = 0; i < points; i++) {
            double a = phase + i * Math.PI * 2.0 / points;
            double yOffset = 0.42 + Math.sin(phase + i * 0.24) * 0.12;
            mc.world.addParticleClient(main,
                    target.getX() + Math.cos(a) * radius,
                    target.getY() + target.getHeight() * yOffset,
                    target.getZ() + Math.sin(a) * radius,
                    0, 0.008, 0);
            if (i % 3 == 0) {
                mc.world.addParticleClient(esp.mode().equalsIgnoreCase("souls") ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.END_ROD,
                        target.getX() + Math.cos(a) * radius * 0.72,
                        target.getY() + target.getHeight() * 0.88,
                        target.getZ() + Math.sin(a) * radius * 0.72,
                        0, 0.004, 0);
            }
        }
    }

    /** Three rotating particle rings form a much more readable tapered hat above each friend. */
    private static void updateChinaHat(MinecraftClient mc, PlayerEntity localPlayer) {
        Feature hat = get("China Hat");
        if (hat == null || !hat.enabled() || tick - lastHatTick < interval(hat, 3)) return;
        lastHatTick = tick;
        int points = Math.max(12, Math.min(48, (int) hat.amount()));
        double baseRadius = Math.max(0.25, 0.72 * hat.size());
        double rotation = tick * 0.035 * hat.speed();
        for (PlayerEntity friend : mc.world.getPlayers()) {
            if (friend == localPlayer || !FriendsManager.isFriend(friend.getName().getString())) continue;
            double baseY = friend.getY() + friend.getHeight() + 0.08;
            for (int layer = 0; layer < 4; layer++) {
                double fraction = layer / 4.0;
                double radius = baseRadius * (1.0 - fraction);
                double y = baseY + fraction * 0.34 * hat.thickness();
                int layerPoints = Math.max(5, points - layer * 3);
                for (int i = 0; i < layerPoints; i++) {
                    double a = rotation + i * Math.PI * 2.0 / layerPoints;
                    double x = friend.getX() + Math.cos(a) * radius;
                    double z = friend.getZ() + Math.sin(a) * radius;
                    mc.world.addParticleClient(layer % 2 == 0 ? ParticleTypes.BUBBLE : ParticleTypes.SPLASH,
                            x, y, z, 0, 0.003, 0);
                }
            }
        }
    }

    private static void burst(Entity entity, Feature feature) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        int count = Math.max(1, Math.min(100, (int) feature.amount()));
        double scale = feature.size() * feature.speed();
        for (int i = 0; i < count; i++) {
            double vx = (RANDOM.nextDouble() - .5) * .22 * scale;
            double vy = (RANDOM.nextDouble() - .2) * .22 * scale;
            double vz = (RANDOM.nextDouble() - .5) * .22 * scale;
            double x = entity.getX() + (RANDOM.nextDouble() - .5) * entity.getWidth() * .65;
            double y = entity.getY() + entity.getHeight() * (0.35 + RANDOM.nextDouble() * .4);
            double z = entity.getZ() + (RANDOM.nextDouble() - .5) * entity.getWidth() * .65;
            spawnStyle(mc, feature, x, y, z, vx, vy, vz);
        }
    }

    private static void spawnStyle(MinecraftClient mc, Feature feature, double x, double y, double z,
                                   double vx, double vy, double vz) {
        if (feature.mode().equalsIgnoreCase("snow")) {
            mc.world.addParticleClient(ParticleTypes.SNOWFLAKE, x, y, z, vx * .35, Math.abs(vy) * .25, vz * .35);
        } else if (feature.mode().equalsIgnoreCase("bubble")) {
            mc.world.addParticleClient(ParticleTypes.BUBBLE, x, y, z, vx * .25, Math.abs(vy) * .6, vz * .25);
        } else {
            // A small two-particle sparkle reads more like a star than a single generic particle.
            mc.world.addParticleClient(ParticleTypes.END_ROD, x, y, z, vx * .55, vy * .55, vz * .55);
            if (RANDOM.nextBoolean()) mc.world.addParticleClient(ParticleTypes.CRIT, x, y, z, vx, vy, vz);
        }
    }

    private static int interval(Feature feature, int base) {
        return Math.max(1, (int) Math.round(base / feature.speed()));
    }

    private static Feature get(String name) { return FeatureManager.find(name).orElse(null); }
    public static String activeTarget() { return activeTarget; }

    private static final class JumpRing {
        private final double x, y, z, maxRadius;
        private final int points;
        private int age;
        private JumpRing(double x, double y, double z, double maxRadius, int points) {
            this.x = x; this.y = y; this.z = z; this.maxRadius = maxRadius; this.points = points;
        }
    }
}
