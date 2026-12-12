
package dev.pulsefx.render;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.entity.Entity;

// ФУНКЦИЯ DAMAGE INDICATOR:
// Хранение и обновление величины последнего нанесённого урона.
public final class DamageIndicator {

    // Последняя атакованная сущность.
    private static Entity target;

    // Здоровье цели до атаки.
    private static float previousHealth;

    // Последняя подтверждённая величина урона.
    private static float lastDamage;

    // Время последнего подтверждённого урона.
    private static long lastDamageTime;

    // Сколько миллисекунд показывать последний урон.
    private static final long DISPLAY_TIME = 60_000L;

    private DamageIndicator() {}

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Регистрация обновления данных каждый игровой тик.
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
    }

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Запоминает цель и её здоровье перед атакой.
    public static void beginAttack(Entity entity) {
        if (entity == null || !entity.isAlive()) {
            return;
        }

        target = entity;
        previousHealth = entity.getHealth();
    }

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Проверяет, уменьшилось ли здоровье атакованной цели.
    private static void tick() {
        if (target != null) {
            if (!target.isAlive()) {
                target = null;
            } else {
                float currentHealth = target.getHealth();
                float damage = previousHealth - currentHealth;

                if (damage > 0.0f) {
                    lastDamage = damage;
                    lastDamageTime = System.currentTimeMillis();
                    previousHealth = currentHealth;
                    target = null;
                }
            }
        }

        // ФУНКЦИЯ DAMAGE INDICATOR:
        // Скрывает урон по истечении 60 секунд.
        if (lastDamageTime != 0L
                && System.currentTimeMillis() - lastDamageTime >= DISPLAY_TIME) {
            lastDamage = 0.0f;
            lastDamageTime = 0L;
        }
    }

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Возвращает последний урон, если срок отображения не истёк.
    public static float getLastDamage() {
        return lastDamage;
    }

    // ФУНКЦИЯ DAMAGE INDICATOR:
    // Проверяет, есть ли урон для отображения.
    public static boolean hasDamage() {
        return lastDamage > 0.0f
                && lastDamageTime != 0L
                && System.currentTimeMillis() - lastDamageTime < DISPLAY_TIME;
    }
}
