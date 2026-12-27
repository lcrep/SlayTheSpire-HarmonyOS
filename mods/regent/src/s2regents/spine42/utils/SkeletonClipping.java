package s2regents.spine42.utils;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.ShortArray;
import s2regents.spine42.Slot;
import s2regents.spine42.attachments.ClippingAttachment;

public class SkeletonClipping {
    private final Triangulator triangulator = new Triangulator();
    private final FloatArray clippingPolygon = new FloatArray();
    private final FloatArray clipOutput = new FloatArray(128);
    private final FloatArray clippedVertices = new FloatArray(128);
    private final FloatArray clippedUvs = new FloatArray(128);
    private final ShortArray clippedTriangles = new ShortArray(128);
    private final FloatArray scratch = new FloatArray();
    private ClippingAttachment clipAttachment;
    private Array<FloatArray> clippingPolygons;

    public void clipStart(Slot var1, ClippingAttachment var2) {
        if (this.clipAttachment == null) {
            int var3 = var2.getWorldVerticesLength();
            if (var3 >= 6) {
                this.clipAttachment = var2;
                float[] var4 = this.clippingPolygon.setSize(var3);
                var2.computeWorldVertices(var1, 0, var3, var4, 0, 2);
                makeClockwise(this.clippingPolygon);
                ShortArray var5 = this.triangulator.triangulate(this.clippingPolygon);
                this.clippingPolygons = this.triangulator.decompose(this.clippingPolygon, var5);

                for (FloatArray var7 : this.clippingPolygons) {
                    makeClockwise(var7);
                    var7.add(var7.items[0]);
                    var7.add(var7.items[1]);
                }
            }
        }
    }

    public void clipEnd(Slot var1) {
        if (this.clipAttachment != null && this.clipAttachment.getEndSlot() == var1.getData()) {
            this.clipEnd();
        }
    }

    public void clipEnd() {
        if (this.clipAttachment != null) {
            this.clipAttachment = null;
            this.clippingPolygons = null;
            this.clippedVertices.clear();
            this.clippedUvs.clear();
            this.clippedTriangles.clear();
            this.clippingPolygon.clear();
        }
    }

    public boolean isClipping() {
        return this.clipAttachment != null;
    }

    public void clipTriangles(float[] var1, short[] var2, int var3) {
        FloatArray var4 = this.clipOutput;
        FloatArray var5 = this.clippedVertices;
        ShortArray var6 = this.clippedTriangles;
        Object[] var7 = this.clippingPolygons.items;
        int var8 = this.clippingPolygons.size;
        short var9 = 0;
        var5.clear();
        this.clippedUvs.clear();
        var6.clear();

        for (int var10 = 0; var10 < var3; var10 += 3) {
            int var11 = var2[var10] << 1;
            float var12 = var1[var11];
            float var13 = var1[var11 + 1];
            var11 = var2[var10 + 1] << 1;
            float var14 = var1[var11];
            float var15 = var1[var11 + 1];
            var11 = var2[var10 + 2] << 1;
            float var16 = var1[var11];
            float var17 = var1[var11 + 1];

            for (int var18 = 0; var18 < var8; var18++) {
                int var19 = var5.size;
                if (!this.clip(var12, var13, var14, var15, var16, var17, (FloatArray)var7[var18], var4)) {
                    float[] var31 = var5.setSize(var19 + 6);
                    var31[var19] = var12;
                    var31[var19 + 1] = var13;
                    var31[var19 + 2] = var14;
                    var31[var19 + 3] = var15;
                    var31[var19 + 4] = var16;
                    var31[var19 + 5] = var17;
                    var19 = var6.size;
                    short[] var33 = var6.setSize(var19 + 3);
                    var33[var19] = var9;
                    var33[var19 + 1] = (short)(var9 + 1);
                    var33[var19 + 2] = (short)(var9 + 2);
                    var9 = (short)(var9 + 3);
                    break;
                }

                int var20 = var4.size;
                if (var20 != 0) {
                    int var21 = var20 >> 1;
                    float[] var22 = var4.items;
                    float[] var23 = var5.setSize(var19 + var21 * 2);

                    for (int var24 = 0; var24 < var20; var19 += 2) {
                        float var25 = var22[var24];
                        float var26 = var22[var24 + 1];
                        var23[var19] = var25;
                        var23[var19 + 1] = var26;
                        var24 += 2;
                    }

                    var19 = var6.size;
                    short[] var34 = var6.setSize(var19 + 3 * (var21 - 2));
                    var21--;

                    for (int var35 = 1; var35 < var21; var19 += 3) {
                        var34[var19] = var9;
                        var34[var19 + 1] = (short)(var9 + var35);
                        var34[var19 + 2] = (short)(var9 + var35 + 1);
                        var35++;
                    }

                    var9 = (short)(var9 + var21 + 1);
                }
            }
        }
    }

    public void clipTriangles(float[] var1, short[] var2, int var3, float[] var4, float var5, float var6, boolean var7) {
        FloatArray var8 = this.clipOutput;
        FloatArray var9 = this.clippedVertices;
        ShortArray var10 = this.clippedTriangles;
        Object[] var11 = this.clippingPolygons.items;
        int var12 = this.clippingPolygons.size;
        int var13 = var7 ? 6 : 5;
        short var14 = 0;
        var9.clear();
        this.clippedUvs.clear();
        var10.clear();

        for (int var15 = 0; var15 < var3; var15 += 3) {
            int var16 = var2[var15] << 1;
            float var17 = var1[var16];
            float var18 = var1[var16 + 1];
            float var19 = var4[var16];
            float var20 = var4[var16 + 1];
            var16 = var2[var15 + 1] << 1;
            float var21 = var1[var16];
            float var22 = var1[var16 + 1];
            float var23 = var4[var16];
            float var24 = var4[var16 + 1];
            var16 = var2[var15 + 2] << 1;
            float var25 = var1[var16];
            float var26 = var1[var16 + 1];
            float var27 = var4[var16];
            float var28 = var4[var16 + 1];

            for (int var29 = 0; var29 < var12; var29++) {
                int var30 = var9.size;
                if (!this.clip(var17, var18, var21, var22, var25, var26, (FloatArray)var11[var29], var8)) {
                    float[] var53 = var9.setSize(var30 + 3 * var13);
                    var53[var30] = var17;
                    var53[var30 + 1] = var18;
                    var53[var30 + 2] = var5;
                    if (!var7) {
                        var53[var30 + 3] = var19;
                        var53[var30 + 4] = var20;
                        var53[var30 + 5] = var21;
                        var53[var30 + 6] = var22;
                        var53[var30 + 7] = var5;
                        var53[var30 + 8] = var23;
                        var53[var30 + 9] = var24;
                        var53[var30 + 10] = var25;
                        var53[var30 + 11] = var26;
                        var53[var30 + 12] = var5;
                        var53[var30 + 13] = var27;
                        var53[var30 + 14] = var28;
                    } else {
                        var53[var30 + 3] = var6;
                        var53[var30 + 4] = var19;
                        var53[var30 + 5] = var20;
                        var53[var30 + 6] = var21;
                        var53[var30 + 7] = var22;
                        var53[var30 + 8] = var5;
                        var53[var30 + 9] = var6;
                        var53[var30 + 10] = var23;
                        var53[var30 + 11] = var24;
                        var53[var30 + 12] = var25;
                        var53[var30 + 13] = var26;
                        var53[var30 + 14] = var5;
                        var53[var30 + 15] = var6;
                        var53[var30 + 16] = var27;
                        var53[var30 + 17] = var28;
                    }

                    var30 = var10.size;
                    short[] var54 = var10.setSize(var30 + 3);
                    var54[var30] = var14;
                    var54[var30 + 1] = (short)(var14 + 1);
                    var54[var30 + 2] = (short)(var14 + 2);
                    var14 = (short)(var14 + 3);
                    break;
                }

                int var31 = var8.size;
                if (var31 != 0) {
                    float var32 = var22 - var26;
                    float var33 = var25 - var21;
                    float var34 = var17 - var25;
                    float var35 = var26 - var18;
                    float var36 = 1.0F / (var32 * var34 + var33 * (var18 - var26));
                    int var37 = var31 >> 1;
                    float[] var38 = var8.items;
                    float[] var39 = var9.setSize(var30 + var37 * var13);
                    int var40 = 0;

                    while (var40 < var31) {
                        float var41 = var38[var40];
                        float var42 = var38[var40 + 1];
                        var39[var30] = var41;
                        var39[var30 + 1] = var42;
                        var39[var30 + 2] = var5;
                        if (var7) {
                            var39[var30 + 3] = var6;
                            var30 += 4;
                        } else {
                            var30 += 3;
                        }

                        float var43 = var41 - var25;
                        float var44 = var42 - var26;
                        float var45 = (var32 * var43 + var33 * var44) * var36;
                        float var46 = (var35 * var43 + var34 * var44) * var36;
                        float var47 = 1.0F - var45 - var46;
                        var39[var30] = var19 * var45 + var23 * var46 + var27 * var47;
                        var39[var30 + 1] = var20 * var45 + var24 * var46 + var28 * var47;
                        var40 += 2;
                        var30 += 2;
                    }

                    var30 = var10.size;
                    short[] var56 = var10.setSize(var30 + 3 * (var37 - 2));
                    var37--;

                    for (int var57 = 1; var57 < var37; var30 += 3) {
                        var56[var30] = var14;
                        var56[var30 + 1] = (short)(var14 + var57);
                        var56[var30 + 2] = (short)(var14 + var57 + 1);
                        var57++;
                    }

                    var14 = (short)(var14 + var37 + 1);
                }
            }
        }
    }

    public void clipTrianglesUnpacked(float[] var1, int var2, short[] var3, int var4, float[] var5) {
        FloatArray var6 = this.clipOutput;
        FloatArray var7 = this.clippedVertices;
        FloatArray var8 = this.clippedUvs;
        ShortArray var9 = this.clippedTriangles;
        Object[] var10 = this.clippingPolygons.items;
        int var11 = this.clippingPolygons.size;
        int var12 = 2;
        short var13 = 0;
        var7.clear();
        var8.clear();
        var9.clear();

        for (int var14 = 0; var14 < var4; var14 += 3) {
            int var15 = var3[var14] << 1;
            float var16 = var1[var2 + var15];
            float var17 = var1[var2 + var15 + 1];
            float var18 = var5[var15];
            float var19 = var5[var15 + 1];
            var15 = var3[var14 + 1] << 1;
            float var20 = var1[var2 + var15];
            float var21 = var1[var2 + var15 + 1];
            float var22 = var5[var15];
            float var23 = var5[var15 + 1];
            var15 = var3[var14 + 2] << 1;
            float var24 = var1[var2 + var15];
            float var25 = var1[var2 + var15 + 1];
            float var26 = var5[var15];
            float var27 = var5[var15 + 1];

            for (int var28 = 0; var28 < var11; var28++) {
                int var29 = var7.size;
                if (!this.clip(var16, var17, var20, var21, var24, var25, (FloatArray)var10[var28], var6)) {
                    float[] var52 = var7.setSize(var29 + 3 * var12);
                    float[] var53 = var8.setSize(var29 + 3 * var12);
                    var52[var29] = var16;
                    var52[var29 + 1] = var17;
                    var52[var29 + 2] = var20;
                    var52[var29 + 3] = var21;
                    var52[var29 + 4] = var24;
                    var52[var29 + 5] = var25;
                    var53[var29] = var18;
                    var53[var29 + 1] = var19;
                    var53[var29 + 2] = var22;
                    var53[var29 + 3] = var23;
                    var53[var29 + 4] = var26;
                    var53[var29 + 5] = var27;
                    var29 = var9.size;
                    short[] var54 = var9.setSize(var29 + 3);
                    var54[var29] = var13;
                    var54[var29 + 1] = (short)(var13 + 1);
                    var54[var29 + 2] = (short)(var13 + 2);
                    var13 = (short)(var13 + 3);
                    break;
                }

                int var30 = var6.size;
                if (var30 != 0) {
                    float var31 = var21 - var25;
                    float var32 = var24 - var20;
                    float var33 = var16 - var24;
                    float var34 = var25 - var17;
                    float var35 = 1.0F / (var31 * var33 + var32 * (var17 - var25));
                    int var36 = var30 >> 1;
                    float[] var37 = var6.items;
                    float[] var38 = var7.setSize(var29 + var36 * var12);
                    float[] var39 = var8.setSize(var29 + var36 * var12);

                    for (int var40 = 0; var40 < var30; var29 += 2) {
                        float var41 = var37[var40];
                        float var42 = var37[var40 + 1];
                        var38[var29] = var41;
                        var38[var29 + 1] = var42;
                        float var43 = var41 - var24;
                        float var44 = var42 - var25;
                        float var45 = (var31 * var43 + var32 * var44) * var35;
                        float var46 = (var34 * var43 + var33 * var44) * var35;
                        float var47 = 1.0F - var45 - var46;
                        var39[var29] = var18 * var45 + var22 * var46 + var26 * var47;
                        var39[var29 + 1] = var19 * var45 + var23 * var46 + var27 * var47;
                        var40 += 2;
                    }

                    var29 = var9.size;
                    short[] var56 = var9.setSize(var29 + 3 * (var36 - 2));
                    var36--;

                    for (int var57 = 1; var57 < var36; var29 += 3) {
                        var56[var29] = var13;
                        var56[var29 + 1] = (short)(var13 + var57);
                        var56[var29 + 2] = (short)(var13 + var57 + 1);
                        var57++;
                    }

                    var13 = (short)(var13 + var36 + 1);
                }
            }
        }
    }

    boolean clip(float var1, float var2, float var3, float var4, float var5, float var6, FloatArray var7, FloatArray var8) {
        FloatArray var9 = var8;
        boolean var10 = false;
        FloatArray var11 = null;
        if (var7.size % 4 >= 2) {
            var11 = var8;
            var8 = this.scratch;
        } else {
            var11 = this.scratch;
        }

        var11.clear();
        var11.add(var1);
        var11.add(var2);
        var11.add(var3);
        var11.add(var4);
        var11.add(var5);
        var11.add(var6);
        var11.add(var1);
        var11.add(var2);
        var8.clear();
        int var12 = var7.size - 4;
        float[] var13 = var7.items;
        int var14 = 0;

        while (true) {
            float var15 = var13[var14];
            float var16 = var13[var14 + 1];
            float var17 = var15 - var13[var14 + 2];
            float var18 = var16 - var13[var14 + 3];
            int var19 = var8.size;
            float[] var20 = var11.items;
            int var21 = 0;
            int var22 = var11.size - 2;

            while (var21 < var22) {
                float var23 = var20[var21];
                float var24 = var20[var21 + 1];
                var21 += 2;
                float var25 = var20[var21];
                float var26 = var20[var21 + 1];
                boolean var27 = var18 * (var15 - var25) > var17 * (var16 - var26);
                float var28 = var18 * (var15 - var23) - var17 * (var16 - var24);
                if (var28 > 0.0F) {
                    if (var27) {
                        var8.add(var25);
                        var8.add(var26);
                        continue;
                    }

                    float var29 = var25 - var23;
                    float var30 = var26 - var24;
                    float var31 = var28 / (var29 * var18 - var30 * var17);
                    if (!(var31 >= 0.0F) || !(var31 <= 1.0F)) {
                        var8.add(var25);
                        var8.add(var26);
                        continue;
                    }

                    var8.add(var23 + var29 * var31);
                    var8.add(var24 + var30 * var31);
                } else if (var27) {
                    float var34 = var25 - var23;
                    float var35 = var26 - var24;
                    float var36 = var28 / (var34 * var18 - var35 * var17);
                    if (!(var36 >= 0.0F) || !(var36 <= 1.0F)) {
                        var8.add(var25);
                        var8.add(var26);
                        continue;
                    }

                    var8.add(var23 + var34 * var36);
                    var8.add(var24 + var35 * var36);
                    var8.add(var25);
                    var8.add(var26);
                }

                var10 = true;
            }

            if (var19 == var8.size) {
                var9.clear();
                return true;
            }

            var8.add(var8.items[0]);
            var8.add(var8.items[1]);
            if (var14 == var12) {
                if (var9 != var8) {
                    var9.clear();
                    var9.addAll(var8.items, 0, var8.size - 2);
                } else {
                    var9.setSize(var9.size - 2);
                }

                return var10;
            }

            FloatArray var33 = var8;
            var8 = var11;
            var11.clear();
            var11 = var33;
            var14 += 2;
        }
    }

    public FloatArray getClippedVertices() {
        return this.clippedVertices;
    }

    public FloatArray getClippedUvs() {
        return this.clippedUvs;
    }

    public ShortArray getClippedTriangles() {
        return this.clippedTriangles;
    }

    static void makeClockwise(FloatArray var0) {
        float[] var1 = var0.items;
        int var2 = var0.size;
        float var3 = var1[var2 - 2] * var1[1] - var1[0] * var1[var2 - 1];
        int var4 = 0;

        for (int var5 = var2 - 3; var4 < var5; var4 += 2) {
            float var6 = var1[var4];
            float var7 = var1[var4 + 1];
            float var8 = var1[var4 + 2];
            float var9 = var1[var4 + 3];
            var3 += var6 * var9 - var8 * var7;
        }

        if (!(var3 < 0.0F)) {
            var4 = 0;
            int var11 = var2 - 2;

            for (int var12 = var2 >> 1; var4 < var12; var4 += 2) {
                float var13 = var1[var4];
                float var14 = var1[var4 + 1];
                int var15 = var11 - var4;
                var1[var4] = var1[var15];
                var1[var4 + 1] = var1[var15 + 1];
                var1[var15] = var13;
                var1[var15 + 1] = var14;
            }
        }
    }
}
