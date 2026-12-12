
package dev.pulsefx.render;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import dev.pulsefx.friends.FriendsManager;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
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

    // ОБЩИЕ НАСТРОЙКИ:
    // Генератор случайных чисел для распределения частиц.
    private static final Random RANDOM = new Random();

    // ФУНКЦИЯ JUMP CIRCLE:
    // Список активных колец, появившихся после приземления игрока.
    private static final List<JumpRing> JUMP_RINGS = new ArrayList<>();

    // ФУНКЦИЯ JUMP CIRCLE:
    // Отслеживает состояние игрока на земле.
    private static boolean wasOnGround = true;

    // ОБЩИЕ НАСТРОЙКИ:
    // Счётчик игровых тиков и время последнего появления эффектов.
    private static int tick;
    private static int lastWorldParticleTick;
    private static int lastTargetTick;

    // Запрещает создание экземпляров класса.
    private VisualEffects() {}

    // ФУНКЦИЯ VISUAL EFFECTS:
    // Регистрирует обработчики игровых тиков и атак.
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(VisualEffects::tick);

        // ФУНКЦИЯ ATTACK PARTICLE:
        // Создаёт частицы при атаке сущности локальным игроком.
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

    // ФУНКЦИЯ VISUAL EFFECTS:
    // Обновляет эффекты каждый игровой тик.
    private static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) {
            wasOnGround = true;
            JUMP_RINGS.clear();
            return;
        }

        tick++;
        var player = mc.player;

        // ФУНКЦИЯ JUMP CIRCLE:
        // Создаёт кольцо частиц при приземлении игрока.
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

        // ФУНКЦИЯ WORLD PARTICLE:
        // Создаёт частицы вокруг игрока через заданный интервал.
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

        // ФУНКЦИИ TARGET ESP И CHINA HAT:
        // Обновляют визуальные эффекты вокруг цели и игроков.
        updateTargetEsp(mc);
        updateChinaHat(mc);
    }

    // ФУНКЦИЯ JUMP CIRCLE:
    // Рассчитывает продолжительность жизни кольца в игровых тиках.
    private static double jumpLifetimeTicks() {
        Feature jump = get("Jump Circle");
        return jump == null ? 60.0 : jump.amount() * 20.0;
    }

    // ФУНКЦИЯ JUMP CIRCLE:
    // Обновляет положение, размер и время жизни колец приземления.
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

            // ФУНКЦИЯ JUMP CIRCLE:
            // Распределяет снежинки по окружности кольца.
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

    // ФУНКЦИЯ TARGET ESP:
    // Создаёт визуальный эффект вокруг сущности, на которую смотрит игрок.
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

        // ФУНКЦИЯ TARGET ESP:
        // Распределяет частицы Soul вокруг цели.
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

            // ФУНКЦИЯ TARGET ESP:
            // Добавляет огонь душ для дополнительного визуального эффекта.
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

    // ФУНКЦИЯ CHINA HAT:
    // Создаёт кольцо частиц над головой игрока и его друзей.
    private static void updateChinaHat(MinecraftClient mc) {
        Feature hat = get("China Hat");

        if (hat == null || !hat.enabled() || tick % 2 != 0) return;

        for (var player : mc.world.getPlayers()) {
            // ФУНКЦИЯ CHINA HAT:
            // Проверяет, является ли игрок локальным игроком или другом.
            if (player != mc.player
                    && !FriendsManager.isFriend(player.getName().getString())) {
                continue;
            }

            double radius = Math.max(0.35, hat.size() * 0.62);
            double y = player.getY() + player.getHeight() + hat.speed();

            int points = Math.max(10,
                    Math.min(40, (int) Math.round(hat.amount())));

            // ФУНКЦИЯ CHINA HAT:
            // Распределяет снежинки по окружности над головой.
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

    // ФУНКЦИЯ ATTACK PARTICLE:
    // Создаёт всплеск частиц вокруг атакованной сущности.
    private static void burst(Entity entity, Feature feature) {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world == null) return;

        // Количество частиц ограничено диапазоном от 1 до 100.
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
