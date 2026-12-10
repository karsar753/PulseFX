package dev.pulsefx.gps;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class GpsManager {

    private static boolean hasTarget;

    private static double targetX;
    private static double targetY;
    private static double targetZ;

    private GpsManager() {}

    public static void setTarget(double x, double y, double z) {
        targetX = x;
        targetY = y;
        targetZ = z;
        hasTarget = true;
    }

    public static void setTargetHere() {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null) {
            return;
        }

        BlockPos pos = mc.player.getBlockPos();

        setTarget(
                pos.getX(),
                pos.getY(),
                pos.getZ()
        );
    }

    public static void clearTarget() {
        hasTarget = false;
    }

    public static boolean hasTarget() {
        return hasTarget;
    }

    public static double targetX() {
        return targetX;
    }

    public static double targetY() {
        return targetY;
    }

    public static double targetZ() {
        return targetZ;
    }

    public static void loadTarget(
            boolean present,
            double x,
            double y,
            double z
    ) {
        hasTarget = present;
        targetX = x;
        targetY = y;
        targetZ = z;
    }

    public static double distanceToTarget() {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null || !hasTarget) {
            return 0.0;
        }

        return mc.player.getEntityPos().distanceTo(
                new Vec3d(targetX, targetY, targetZ)
        );
    }

    public static String directionToTarget() {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null || !hasTarget) {
            return "—";
        }

        double dx = targetX - mc.player.getX();
        double dz = targetZ - mc.player.getZ();

        double bearing = Math.toDegrees(
                Math.atan2(dx, dz)
        );

        double relative = wrapDegrees(
                bearing - mc.player.getYaw()
        );

        String[] directions = {
                "Юг",
                "ЮЗ",
                "Запад",
                "СЗ",
                "Север",
                "СВ",
                "Восток",
                "ЮВ"
        };

        return directions[
                Math.floorMod(
                        (int) Math.round(relative / 45.0),
                        8
                )
        ];
    }

    public static String facingDirection(float yaw) {
        String[] directions = {
                "Юг",
                "ЮЗ",
                "Запад",
                "СЗ",
                "Север",
                "СВ",
                "Восток",
                "ЮВ"
        };

        return directions[
                Math.floorMod(
                        (int) Math.round(wrapDegrees(yaw) / 45.0),
                        8
                )
        ];
    }

    private static double wrapDegrees(double value) {
        value %= 360.0;

        if (value >= 180.0) {
            value -= 360.0;
        }

        if (value < -180.0) {
            value += 360.0;
        }

        return value;
    }
}
