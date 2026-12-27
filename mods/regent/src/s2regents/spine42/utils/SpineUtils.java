package s2regents.spine42.utils;

import java.lang.reflect.Array;

public class SpineUtils {
    public static final float PI = (float) Math.PI;
    public static final float PI2 = (float) (Math.PI * 2);
    public static final float invPI2 = 0.15915494F;
    public static final float radiansToDegrees = 180.0F / (float)Math.PI;
    public static final float radDeg = 180.0F / (float)Math.PI;
    public static final float degreesToRadians = (float) (Math.PI / 180.0);
    public static final float degRad = (float) (Math.PI / 180.0);

    public static float cosDeg(float var0) {
        return (float)Math.cos(var0 * (float) (Math.PI / 180.0));
    }

    public static float sinDeg(float var0) {
        return (float)Math.sin(var0 * (float) (Math.PI / 180.0));
    }

    public static float cos(float var0) {
        return (float)Math.cos(var0);
    }

    public static float sin(float var0) {
        return (float)Math.sin(var0);
    }

    public static float atan2Deg(float var0, float var1) {
        return (float)Math.atan2(var0, var1) * (180.0F / (float)Math.PI);
    }

    public static float atan2(float var0, float var1) {
        return (float)Math.atan2(var0, var1);
    }

    public static void arraycopy(Object var0, int var1, Object var2, int var3, int var4) {
        if (var0 == null) {
            throw new IllegalArgumentException("src cannot be null.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("dest cannot be null.");
        } else {
            try {
                System.arraycopy(var0, var1, var2, var3, var4);
            } catch (ArrayIndexOutOfBoundsException var6) {
                throw new ArrayIndexOutOfBoundsException(
                    "Src: " + Array.getLength(var0) + ", " + var1 + ", dest: " + Array.getLength(var2) + ", " + var3 + ", count: " + var4
                );
            }
        }
    }
}
