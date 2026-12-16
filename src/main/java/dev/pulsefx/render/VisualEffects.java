package dev.pulsefx.render;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.friends.FriendsManager;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.EntityHitResult;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

// ФУНКЦИЯ VISUAL EFFECTS:
// Управляет визуальными эффектами PulseFX: частицами, кольцами и ESP.
public final class VisualEffects {

    private static final Random RANDOM = new Random();
    private static final List<JumpRing> JUMP_RINGS = new ArrayList<>();

    private static boolean wasOnGround = true;

    private static int tick;
    private static int lastWorldParticleTick;
    private static int lastTargetTick;
    private static int lastItemEspTick;
    private static int lastTrailTick;

    private static double lastPlayerX;
    private static double lastPlayerY;
    private static double lastPlayerZ;
    private static boolean hasLastPlayerPosition;

    private VisualEffects() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(VisualEffects::tick);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            MinecraftClient mc = MinecraftClient.getInstance();

            if (!world.isClient() || player != mc.player) {
                return ActionResult.PASS;
            }

            Feature f = get("Attack Particle");

            if (f != null && f.enabled()) {
                burst(entity, f);
            }

            return ActionResult.PASS;
        });
    }

    private static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) {
            wasOnGround = true;
            JUMP_RINGS.clear();
            hasLastPlayerPosition = false;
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
                    Math.max(0.35, jump.size() * 1.45),
                    32
            ));
        }

        wasOnGround = player.isOnGround();
        updateJumpRings(mc);

        Feature world = get("World Particle");

        if (world != null && world.enabled()
                && tick - lastWorldParticleTick >= interval(world, 8)) {

            lastWorldParticleTick = tick;

            int count = Math.max(1, Math.min(35,
                    (int) (world.amount() / 7.0)));

            for (int i = 0; i < count; i++) {
                double a = RANDOM.nextDouble() * Math.PI * 2.0;
                double r = 1.0 + RANDOM.nextDouble() * 4.5 * world.size();

                double x = player.getX() + Math.cos(a) * r;
                double y = player.getY() + 0.35
                        + RANDOM.nextDouble() * 2.2 * world.size();
                double z = player.getZ() + Math.sin(a) * r;

                double drift = 0.008;

                spawnStyle(mc, world, x, y, z,
                        (RANDOM.nextDouble() - .5) * drift,
                        drift * .7,
                        (RANDOM.nextDouble() - .5) * drift);
            }
        }

        updateTargetEsp(mc);
        updateChinaHat(mc);
        updateItemEsp(mc);
        updateTrails(mc);
    }

    private static double jumpLifetimeTicks() {
        Feature jump = get("Jump Circle");
        return jump == null ? 60.0 : jump.amount() * 20.0;
    }

    private static void updateJumpRings(MinecraftClient mc) {
        Feature jump = get("Jump Circle");
        Iterator<JumpRing> iterator = JUMP_RINGS.iterator();

        while (iterator.hasNext()) {
            JumpRing ring = iterator.next();
            ring.age++;

            double progress = ring.age
                    / Math.max(40.0, Math.min(100.0, jumpLifetimeTicks()));

            if (progress >= 1.0) {
                iterator.remove();
                continue;
            }

            double radius = 0.12 + ring.maxRadius * progress;

            for (int i = 0; i < ring.points; i++) {
                double a = i * Math.PI * 2.0 / ring.points;

                double x = ring.x + Math.cos(a) * radius;
                double z = ring.z + Math.sin(a) * radius;

                double particleSpeed = jump == null ? 1.0 : jump.speed();

                mc.world.addParticleClient(
                        ParticleTypes.SNOWFLAKE,
                        x,
                        ring.y + progress * 0.025,
                        z,
                        Math.cos(a) * 0.006 * particleSpeed,
                        0.002 * particleSpeed,
                        Math.sin(a) * 0.006 * particleSpeed
                );
            }
        }
    }

    private static void updateTargetEsp(MinecraftClient mc) {
        Feature esp = get("Target ESP");

        if (esp == null || !esp.enabled()
                || !(mc.crosshairTarget instanceof EntityHitResult hit)) {
            return;
        }

        Entity target = hit.getEntity();

        if (target == mc.player || !target.isAlive()) return;
        if (tick - lastTargetTick < 3) return;

        lastTargetTick = tick;

        double phase = tick * 0.075;

        int points = Math.max(10,
                Math.min(50, (int) (esp.amount() * 8)));

        double radius = Math.max(0.25, esp.size() * 0.72);

        for (int i = 0; i < points; i++) {
            double a = phase + i * Math.PI * 2.0 / points;
            double yOffset = 0.42 + Math.sin(phase + i * 0.24) * 0.12;

            mc.world.addParticleClient(
                    ParticleTypes.SOUL,
                    target.getX() + Math.cos(a) * radius,
                    target.getY() + target.getHeight() * yOffset,
                    target.getZ() + Math.sin(a) * radius,
                    0, 0.008, 0
            );

            if (i % 3 == 0) {
                mc.world.addParticleClient(
                        ParticleTypes.SOUL_FIRE_FLAME,
                        target.getX() + Math.cos(a) * radius * 0.72,
                        target.getY() + target.getHeight() * 0.88,
                        target.getZ() + Math.sin(a) * radius * 0.72,
                        0, 0.004, 0
                );
            }
        }
    }

    private static void updateChinaHat(MinecraftClient mc) {
        Feature hat = get("China Hat");

        if (hat == null || !hat.enabled() || tick % 2 != 0) return;

        for (var player : mc.world.getPlayers()) {
            if (player != mc.player
                    && !FriendsManager.isFriend(player.getName().getString())) {
                continue;
            }

            double radius = Math.max(0.35, hat.size() * 0.62);
            double y = player.getY() + player.getHeight() + hat.speed();

            int points = Math.max(10,
                    Math.min(40, (int) Math.round(hat.amount())));

            for (int i = 0; i < points; i++) {
                double a = i * Math.PI * 2.0 / points + tick * 0.025;

                mc.world.addParticleClient(
                        ParticleTypes.SNOWFLAKE,
                        player.getX() + Math.cos(a) * radius,
                        y,
                        player.getZ() + Math.sin(a) * radius,
                        0, 0.002, 0
                );
            }
        }
    }

    // ITEM ESP: отображение выброшенных предметов выбранным режимом.
    private static void updateItemEsp(MinecraftClient mc) {
        Feature esp = get("Item ESP");

        if (esp == null || !esp.enabled()) return;
        if (tick - lastItemEspTick < 4) return;

        lastItemEspTick = tick;

        double range = 32.0;
        double scale = Math.max(0.35, Math.min(2.5, esp.size() * 0.45));
        double thickness = Math.max(0.5, Math.min(5.0, esp.thickness()));
        String mode = esp.mode() == null ? "box"
                : esp.mode().toLowerCase(java.util.Locale.ROOT);

        for (ItemEntity item : mc.world.getEntitiesByClass(
                ItemEntity.class,
                mc.player.getBoundingBox().expand(range),
                Entity::isAlive
        )) {
            double halfWidth = Math.max(0.16, item.getWidth() * 0.75) * scale;
            double minX = item.getX() - halfWidth;
            double maxX = item.getX() + halfWidth;
            double minY = item.getY();
            double maxY = item.getY() + item.getHeight() + 0.18 * scale;
            double minZ = item.getZ() - halfWidth;
            double maxZ = item.getZ() + halfWidth;

            switch (mode) {
                case "glow" -> spawnItemGlow(mc, item, halfWidth, maxY, thickness);
                case "outline" -> spawnItemOutline(mc, minX, maxX, maxY,
                        minZ, maxZ, thickness);
                default -> spawnItemBox(mc, minX, maxX, minY, maxY,
                        minZ, maxZ, thickness);
            }
        }
    }

    // ITEM ESP — BOX: частицы по всем рёбрам объёмной рамки.
    private static void spawnItemBox(
            MinecraftClient mc,
            double minX, double maxX, double minY, double maxY,
            double minZ, double maxZ,
            double thickness
    ) {
        int steps = Math.max(3, Math.min(10, (int) Math.ceil(3 + thickness * 1.4)));
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            double x = minX + (maxX - minX) * t;
            double z = minZ + (maxZ - minZ) * t;

            addEspParticle(mc, x, minY, minZ);
            addEspParticle(mc, x, minY, maxZ);
            addEspParticle(mc, x, maxY, minZ);
            addEspParticle(mc, x, maxY, maxZ);
            addEspParticle(mc, minX, minY + (maxY - minY) * t, minZ);
            addEspParticle(mc, minX, minY + (maxY - minY) * t, maxZ);
            addEspParticle(mc, maxX, minY + (maxY - minY) * t, minZ);
            addEspParticle(mc, maxX, minY + (maxY - minY) * t, maxZ);
            addEspParticle(mc, minX, minY, z);
            addEspParticle(mc, maxX, minY, z);
            addEspParticle(mc, minX, maxY, z);
            addEspParticle(mc, maxX, maxY, z);
        }
    }

    // ITEM ESP — OUTLINE: верхний контур и вертикальные углы.
    private static void spawnItemOutline(
            MinecraftClient mc,
            double minX, double maxX, double y,
            double minZ, double maxZ,
            double thickness
    ) {
        int steps = Math.max(4, Math.min(14, (int) Math.ceil(4 + thickness * 2)));
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            double x = minX + (maxX - minX) * t;
            double z = minZ + (maxZ - minZ) * t;
            addEspParticle(mc, x, y, minZ);
            addEspParticle(mc, x, y, maxZ);
            addEspParticle(mc, minX, y, z);
            addEspParticle(mc, maxX, y, z);
        }
        addEspParticle(mc, minX, y - 0.25, minZ);
        addEspParticle(mc, minX, y - 0.25, maxZ);
        addEspParticle(mc, maxX, y - 0.25, minZ);
        addEspParticle(mc, maxX, y - 0.25, maxZ);
    }

    // ITEM ESP — GLOW: облако частиц вокруг предмета.
    private static void spawnItemGlow(
            MinecraftClient mc, ItemEntity item,
            double radius, double topY, double thickness
    ) {
        int count = Math.max(8, Math.min(36, (int) Math.round(8 + thickness * 5)));
        for (int i = 0; i < count; i++) {
            double angle = RANDOM.nextDouble() * Math.PI * 2.0;
            double distance = RANDOM.nextDouble() * radius * 1.8;
            double x = item.getX() + Math.cos(angle) * distance;
            double y = item.getY() + RANDOM.nextDouble() * Math.max(0.2, topY - item.getY());
            double z = item.getZ() + Math.sin(angle) * distance;
            mc.world.addParticleClient(ParticleTypes.HAPPY_VILLAGER,
                    x, y, z, 0.0, 0.006, 0.0);
        }
    }

    private static void addEspParticle(MinecraftClient mc, double x, double y, double z) {
        mc.world.addParticleClient(ParticleTypes.END_ROD,
                x, y, z, 0.0, 0.004, 0.0);
    }
        // ФУНКЦИЯ TRAILS:
    // Создаёт частицы, линию или ленту между предыдущей и текущей позицией.
    private static void updateTrails(MinecraftClient mc) {
        Feature trails = get("Trails");

        if (trails == null || !trails.enabled()) {
            hasLastPlayerPosition = false;
            return;
        }

        if (tick - lastTrailTick < 2) return;
        lastTrailTick = tick;

        double x = mc.player.getX();
        double y = mc.player.getY() + 0.15;
        double z = mc.player.getZ();

        if (!hasLastPlayerPosition) {
            lastPlayerX = x;
            lastPlayerY = y;
            lastPlayerZ = z;
            hasLastPlayerPosition = true;
            return;
        }

        double dx = x - lastPlayerX;
        double dy = y - lastPlayerY;
        double dz = z - lastPlayerZ;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (distance > 0.025 && distance < 3.0) {
            int count = Math.max(2, Math.min(24,
                    (int) Math.round(trails.amount() / 3.0)));
            double width = Math.max(0.025, Math.min(0.35,
                    trails.thickness() * 0.055));
            String mode = trails.mode() == null ? "particles"
                    : trails.mode().toLowerCase(java.util.Locale.ROOT);

            switch (mode) {
                case "line" -> spawnTrailLine(mc, count, dx, dy, dz, distance, trails.speed());
                case "ribbon" -> spawnTrailRibbon(mc, count, dx, dy, dz,
                        distance, width, trails.speed());
                default -> spawnTrailParticles(mc, count, dx, dy, dz, distance, width, trails.speed());
            }
        }

        lastPlayerX = x;
        lastPlayerY = y;
        lastPlayerZ = z;
    }

    // TRAILS — PARTICLES: рассеянные частицы по пройденному отрезку.
    private static void spawnTrailParticles(
            MinecraftClient mc, int count,
            double dx, double dy, double dz, double distance, double width, double speed
    ) {
        for (int i = 0; i < count; i++) {
            double t = (double) i / count;
            double spread = width * 2.2;
            mc.world.addParticleClient(ParticleTypes.END_ROD,
                    lastPlayerX + dx * t + (RANDOM.nextDouble() - 0.5) * spread,
                    lastPlayerY + dy * t + RANDOM.nextDouble() * spread,
                    lastPlayerZ + dz * t + (RANDOM.nextDouble() - 0.5) * spread,
                    0.0, 0.012 * speed, 0.0);
        }
    }

    // TRAILS — LINE: ровная центральная линия за игроком.
    private static void spawnTrailLine(
            MinecraftClient mc, int count,
            double dx, double dy, double dz, double distance, double speed
    ) {
        int points = Math.max(count, (int) Math.ceil(distance * 18));
        points = Math.min(36, points);
        for (int i = 0; i <= points; i++) {
            double t = (double) i / points;
            mc.world.addParticleClient(ParticleTypes.END_ROD,
                    lastPlayerX + dx * t,
                    lastPlayerY + dy * t,
                    lastPlayerZ + dz * t,
                    0.0, 0.006 * speed, 0.0);
        }
    }

    // TRAILS — RIBBON: две параллельные полосы частиц по сторонам движения.
    private static void spawnTrailRibbon(
            MinecraftClient mc, int count,
            double dx, double dy, double dz, double distance, double width, double speed
    ) {
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double sideX = horizontal > 1.0E-5 ? -dz / horizontal : 1.0;
        double sideZ = horizontal > 1.0E-5 ? dx / horizontal : 0.0;
        int points = Math.max(count, (int) Math.ceil(distance * 12));
        points = Math.min(30, points);

        for (int i = 0; i <= points; i++) {
            double t = (double) i / points;
            double centerX = lastPlayerX + dx * t;
            double centerY = lastPlayerY + dy * t;
            double centerZ = lastPlayerZ + dz * t;

            for (int side = -1; side <= 1; side += 2) {
                mc.world.addParticleClient(ParticleTypes.END_ROD,
                        centerX + sideX * width * side,
                        centerY,
                        centerZ + sideZ * width * side,
                        0.0, 0.008 * speed, 0.0);
            }
        }
    }

    // ФУНКЦИЯ ATTACK PARTICLE:
    // Создаёт всплеск частиц вокруг атакованной сущности.
    private static void burst(Entity entity, Feature feature) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world == null) return;

        int count = Math.max(1,
                Math.min(100, (int) feature.amount()));

        double spread = feature.size();
        double particleSpeed = feature.speed();

        for (int i = 0; i < count; i++) {
            double vx = (RANDOM.nextDouble() - .5) * .22 * particleSpeed;
            double vy = (RANDOM.nextDouble() - .2) * .22 * particleSpeed;
            double vz = (RANDOM.nextDouble() - .5) * .22 * particleSpeed;

            double x = entity.getX()
                    + (RANDOM.nextDouble() - .5)
                    * entity.getWidth() * .65 * spread;

            double y = entity.getY()
                    + entity.getHeight()
                    * (0.35 + RANDOM.nextDouble() * .4);

            double z = entity.getZ()
                    + (RANDOM.nextDouble() - .5)
                    * entity.getWidth() * .65 * spread;

            spawnStyle(mc, feature, x, y, z, vx, vy, vz);
        }
    }

    // ФУНКЦИЯ VISUAL EFFECTS:
    // Создаёт снежинку с заданной скоростью движения.
    private static void spawnStyle(
            MinecraftClient mc,
            Feature feature,
            double x, double y, double z,
            double vx, double vy, double vz
    ) {
        mc.world.addParticleClient(
                ParticleTypes.SNOWFLAKE,
                x, y, z,
                vx * .35,
                Math.abs(vy) * .25,
                vz * .35
        );
    }

    // ФУНКЦИЯ WORLD PARTICLE:
    // Рассчитывает интервал появления частиц с учётом скорости настройки.
    private static int interval(Feature feature, int base) {
        return Math.max(1, (int) Math.round(base / feature.speed()));
    }

    // ОБЩАЯ ФУНКЦИЯ:
    // Получает настройку функции по её названию.
    private static Feature get(String name) {
        return FeatureManager.find(name).orElse(null);
    }

    // ФУНКЦИЯ JUMP CIRCLE:
    // Хранит координаты, радиус, количество точек и возраст кольца.
    private static final class JumpRing {
        private final double x, y, z, maxRadius;
        private final int points;
        private int age;

        private JumpRing(
                double x,
                double y,
                double z,
                double maxRadius,
                int points
        ) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.maxRadius = maxRadius;
            this.points = points;
        }
    }
}
