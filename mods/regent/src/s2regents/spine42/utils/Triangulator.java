package s2regents.spine42.utils;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.BooleanArray;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.utils.ShortArray;

class Triangulator {
    private final Array<FloatArray> convexPolygons = new Array<>(false, 16);
    private final Array<ShortArray> convexPolygonsIndices = new Array<>(false, 16);
    private final ShortArray indicesArray = new ShortArray();
    private final BooleanArray isConcaveArray = new BooleanArray();
    private final ShortArray triangles = new ShortArray();
    private final Pool<FloatArray> polygonPool = new Pool() {
        protected FloatArray newObject() {
            return new FloatArray(16);
        }
    };
    private final Pool<ShortArray> polygonIndicesPool = new Pool() {
        protected ShortArray newObject() {
            return new ShortArray(16);
        }
    };

    public ShortArray triangulate(FloatArray var1) {
        float[] var2 = var1.items;
        int var3 = var1.size >> 1;
        ShortArray var4 = this.indicesArray;
        var4.clear();
        short[] var5 = var4.setSize(var3);
        short var6 = 0;

        while (var6 < var3) {
            var5[var6] = var6++;
        }

        BooleanArray var7 = this.isConcaveArray;
        boolean[] var8 = var7.setSize(var3);
        int var9 = 0;

        for (int var10 = var3; var9 < var10; var9++) {
            var8[var9] = isConcave(var9, var3, var2, var5);
        }

        ShortArray var27 = this.triangles;
        var27.clear();
        var27.ensureCapacity(Math.max(0, var3 - 2) << 2);

        while (var3 > 3) {
            int var11 = var3 - 1;
            int var12 = 0;
            int var13 = 1;

            label61:
            while (true) {
                if (!var8[var12]) {
                    int var14 = var5[var11] << 1;
                    int var15 = var5[var12] << 1;
                    int var16 = var5[var13] << 1;
                    float var17 = var2[var14];
                    float var18 = var2[var14 + 1];
                    float var19 = var2[var15];
                    float var20 = var2[var15 + 1];
                    float var21 = var2[var16];
                    float var22 = var2[var16 + 1];
                    int var23 = (var13 + 1) % var3;

                    while (true) {
                        if (var23 == var11) {
                            break label61;
                        }

                        if (var8[var23]) {
                            int var24 = var5[var23] << 1;
                            float var25 = var2[var24];
                            float var26 = var2[var24 + 1];
                            if (positiveArea(var21, var22, var17, var18, var25, var26)
                                && positiveArea(var17, var18, var19, var20, var25, var26)
                                && positiveArea(var19, var20, var21, var22, var25, var26)) {
                                break;
                            }
                        }

                        var23 = (var23 + 1) % var3;
                    }
                }

                if (var13 == 0) {
                    while (true) {
                        if (!var8[var12] || --var12 <= 0) {
                            break label61;
                        }
                    }
                }

                var11 = var12;
                var12 = var13;
                var13 = (var13 + 1) % var3;
            }

            var27.add(var5[(var3 + var12 - 1) % var3]);
            var27.add(var5[var12]);
            var27.add(var5[(var12 + 1) % var3]);
            var4.removeIndex(var12);
            var7.removeIndex(var12);
            int var28 = (var3 + var12 - 1) % --var3;
            int var29 = var12 == var3 ? 0 : var12;
            var8[var28] = isConcave(var28, var3, var2, var5);
            var8[var29] = isConcave(var29, var3, var2, var5);
        }

        if (var3 == 3) {
            var27.add(var5[2]);
            var27.add(var5[0]);
            var27.add(var5[1]);
        }

        return var27;
    }

    public Array<FloatArray> decompose(FloatArray var1, ShortArray var2) {
        float[] var3 = var1.items;
        Array var4 = this.convexPolygons;
        this.polygonPool.freeAll(var4);
        var4.clear();
        Array var5 = this.convexPolygonsIndices;
        this.polygonIndicesPool.freeAll(var5);
        var5.clear();
        ShortArray var6 = this.polygonIndicesPool.obtain();
        var6.clear();
        FloatArray var7 = this.polygonPool.obtain();
        var7.clear();
        int var8 = -1;
        int var9 = 0;
        short[] var10 = var2.items;
        int var11 = 0;

        for (int var12 = var2.size; var11 < var12; var11 += 3) {
            int var13 = var10[var11] << 1;
            int var14 = var10[var11 + 1] << 1;
            int var15 = var10[var11 + 2] << 1;
            float var16 = var3[var13];
            float var17 = var3[var13 + 1];
            float var18 = var3[var14];
            float var19 = var3[var14 + 1];
            float var20 = var3[var15];
            float var21 = var3[var15 + 1];
            boolean var22 = false;
            if (var8 == var13) {
                int var23 = var7.size - 4;
                float[] var24 = var7.items;
                int var25 = winding(var24[var23], var24[var23 + 1], var24[var23 + 2], var24[var23 + 3], var20, var21);
                int var26 = winding(var20, var21, var24[0], var24[1], var24[2], var24[3]);
                if (var25 == var9 && var26 == var9) {
                    var7.add(var20);
                    var7.add(var21);
                    var6.add(var15);
                    var22 = true;
                }
            }

            if (!var22) {
                if (var7.size > 0) {
                    var4.add(var7);
                    var5.add(var6);
                    var7 = this.polygonPool.obtain();
                    var6 = this.polygonIndicesPool.obtain();
                }

                var7.clear();
                var7.add(var16);
                var7.add(var17);
                var7.add(var18);
                var7.add(var19);
                var7.add(var20);
                var7.add(var21);
                var6.clear();
                var6.add(var13);
                var6.add(var14);
                var6.add(var15);
                var9 = winding(var16, var17, var18, var19, var20, var21);
                var8 = var13;
            }
        }

        if (var7.size > 0) {
            var4.add(var7);
            var5.add(var6);
        }

        Object[] var43 = var5.items;
        Object[] var44 = var4.items;
        int var45 = 0;

        for (int var46 = var4.size; var45 < var46; var45++) {
            var6 = (ShortArray)var43[var45];
            if (var6.size != 0) {
                short var48 = var6.first();
                short var49 = var6.get(var6.size - 1);
                var7 = (FloatArray)var44[var45];
                int var50 = var7.size - 4;
                float[] var51 = var7.items;
                float var52 = var51[var50];
                float var53 = var51[var50 + 1];
                float var54 = var51[var50 + 2];
                float var55 = var51[var50 + 3];
                float var56 = var51[0];
                float var57 = var51[1];
                float var58 = var51[2];
                float var27 = var51[3];
                int var28 = winding(var52, var53, var54, var55, var56, var57);

                for (int var29 = 0; var29 < var46; var29++) {
                    if (var29 != var45) {
                        ShortArray var30 = (ShortArray)var43[var29];
                        if (var30.size == 3) {
                            short var31 = var30.first();
                            short var32 = var30.get(1);
                            short var33 = var30.get(2);
                            FloatArray var34 = (FloatArray)var44[var29];
                            float var35 = var34.get(var34.size - 2);
                            float var36 = var34.get(var34.size - 1);
                            if (var31 == var48 && var32 == var49) {
                                int var37 = winding(var52, var53, var54, var55, var35, var36);
                                int var38 = winding(var35, var36, var56, var57, var58, var27);
                                if (var37 == var28 && var38 == var28) {
                                    var34.clear();
                                    var30.clear();
                                    var7.add(var35);
                                    var7.add(var36);
                                    var6.add(var33);
                                    var52 = var54;
                                    var53 = var55;
                                    var54 = var35;
                                    var55 = var36;
                                    var29 = 0;
                                }
                            }
                        }
                    }
                }
            }
        }

        for (int var47 = var4.size - 1; var47 >= 0; var47--) {
            var7 = (FloatArray)var44[var47];
            if (var7.size == 0) {
                var4.removeIndex(var47);
                this.polygonPool.free(var7);
                var6 = (ShortArray)var5.removeIndex(var47);
                this.polygonIndicesPool.free(var6);
            }
        }

        return var4;
    }

    private static boolean isConcave(int var0, int var1, float[] var2, short[] var3) {
        int var4 = var3[(var1 + var0 - 1) % var1] << 1;
        int var5 = var3[var0] << 1;
        int var6 = var3[(var0 + 1) % var1] << 1;
        return !positiveArea(var2[var4], var2[var4 + 1], var2[var5], var2[var5 + 1], var2[var6], var2[var6 + 1]);
    }

    private static boolean positiveArea(float var0, float var1, float var2, float var3, float var4, float var5) {
        return var0 * (var5 - var3) + var2 * (var1 - var5) + var4 * (var3 - var1) >= 0.0F;
    }

    private static int winding(float var0, float var1, float var2, float var3, float var4, float var5) {
        float var6 = var2 - var0;
        float var7 = var3 - var1;
        return var4 * var7 - var5 * var6 + var6 * var1 - var0 * var7 >= 0.0F ? 1 : -1;
    }
}
