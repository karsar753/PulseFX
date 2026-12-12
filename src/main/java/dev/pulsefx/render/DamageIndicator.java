
package dev.pulsefx.render;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.entity.LivingEntity;

// ФУНКЦИЯ DAMAGE INDICATOR:
// Отслеживание последнего нанесённого урона и времени его отображения.
public final class DamageIndicator {

    // ФУНКЦИЯ DAMAGE INDICATOR: цель, по которой была совершена атака.
    private static LivingEntity target;

    // ФУНКЦИЯ DAMAGE INDICATOR: здоровье цели до атаки.
    private static float previousHealth;

    // ФУНКЦИЯ DAMAGE INDICATOR: количество тиков ожидания ответа сервера.
    private static int pendingTicks;

    // ФУНКЦИЯ DAMAGE INDICATOR: максимальное время ожидания подтверждения урона.
    private static final int MAX_PENDING_TICKS = 20;

    // ФУНКЦИЯ DAMAGE INDICATOR: последний подтверждённый урон.
    private static float lastDamage;

    // ФУНКЦИЯ DAMAGE INDICATOR: время последнего подтверждённого урона.
    private static long lastDamageTime;

    // ФУНКЦИЯ DAMAGE INDICATOR: время отображения урона — 60 секунд.
    private static final long DISPLAY_TIME = 60_000L;

    private DamageIndicator() {}

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Регистрация обновления отслеживания каждый игровой тик.
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
    }

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Запоминает цель и её здоровье перед атакой игрока.
    public static void beginAttack(net.minecraft.entity.Entity entity) {
        if (!(entity instanceof LivingEntity livingEntity)) {
            return;
        }

        if (livingEntity.isRemoved()) {
            return;
        }

        // ФУНКЦИЯ DAMAGE INDICATOR:
        // Повторная атака той же цели не сбрасывает исходное здоровье.
        if (target == livingEntity) {
            pendingTicks = 0;
            return;
        }

        target = livingEntity;
        previousHealth = livingEntity.getHealth();
        pendingTicks = 0;
    }

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Проверяет изменение здоровья цели после атаки.
    private static void tick() {
        if (target != null) {
            pendingTicks++;

            float currentHealth = target.getHealth();
            float damage = previousHealth - currentHealth;

            // ФУНКЦИЯ DAMAGE INDICATOR:
            // Фиксирует подтверждённое уменьшение здоровья.
            if (damage > 0.0f) {
                confirmDamage(damage);
                clearTarget();
            }

            // ФУНКЦИЯ DAMAGE INDICATOR:
            // Проверяет смертельный удар, даже если цель уже погибла.
            else if (!target.isAlive()) {
                if (previousHealth > 0.0f) {
                    confirmDamage(previousHealth);
                }

                clearTarget();
            }

            // ФУНКЦИЯ DAMAGE INDICATOR:
            // Прекращает ожидание, если сервер не подтвердил урон.
            else if (target.isRemoved()
                    || pendingTicks >= MAX_PENDING_TICKS) {
                clearTarget();
            }
        }

        // ФУНКЦИЯ DAMAGE INDICATOR:
        // Скрывает последний урон после 60 секунд без нового попадания.
        if (lastDamageTime != 0L
                && System.currentTimeMillis() - lastDamageTime >= DISPLAY_TIME) {
            lastDamage = 0.0f;
            lastDamageTime = 0L;
        }
    }

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Сохраняет подтверждённое значение урона и перезапускает таймер.
    private static void confirmDamage(float damage) {
        if (damage <= 0.0f) {
            return;
        }

        lastDamage = damage;
        lastDamageTime = System.currentTimeMillis();
    }

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Очищает данные цели после завершения отслеживания.
    private static void clearTarget() {
        target = null;
        previousHealth = 0.0f;
        pendingTicks = 0;
    }

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Возвращает последнее значение нанесённого урона.
    public static float getLastDamage() {
        return hasDamage() ? lastDamage : 0.0f;
    }

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Проверяет, не истекло ли время отображения урона.
    public static boolean hasDamage() {
        return lastDamage > 0.0f
                && lastDamageTime != 0L
                && System.currentTimeMillis() - lastDamageTime < DISPLAY_TIME;
    }
}
