package s2regents.spine42;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.FloatArray;
import java.util.Arrays;
import s2regents.spine42.attachments.Attachment;
import s2regents.spine42.attachments.PathAttachment;
import s2regents.spine42.utils.SpineUtils;

public class PathConstraint implements Updatable {
    static final int NONE = -1;
    static final int BEFORE = -2;
    static final int AFTER = -3;
    static final float epsilon = 1.0E-5F;
    final PathConstraintData data;
    final Array<Bone> bones;
    Slot target;
    float position;
    float spacing;
    float mixRotate;
    float mixX;
    float mixY;
    boolean active;
    private final FloatArray spaces = new FloatArray();
    private final FloatArray positions = new FloatArray();
    private final FloatArray world = new FloatArray();
    private final FloatArray curves = new FloatArray();
    private final FloatArray lengths = new FloatArray();
    private final float[] segments = new float[10];

    public PathConstraint(PathConstraintData var1, Skeleton var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("data cannot be null.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("skeleton cannot be null.");
        } else {
            this.data = var1;
            this.bones = new Array<>(var1.bones.size);

            for (BoneData var4 : var1.bones) {
                this.bones.add(var2.bones.get(var4.index));
            }

            this.target = var2.slots.get(var1.target.index);
            this.position = var1.position;
            this.spacing = var1.spacing;
            this.mixRotate = var1.mixRotate;
            this.mixX = var1.mixX;
            this.mixY = var1.mixY;
        }
    }

    public PathConstraint(PathConstraint var1, Skeleton var2) {
        this(var1.data, var2);
        this.position = var1.position;
        this.spacing = var1.spacing;
        this.mixRotate = var1.mixRotate;
        this.mixX = var1.mixX;
        this.mixY = var1.mixY;
    }

    public void setToSetupPose() {
        PathConstraintData var1 = this.data;
        this.position = var1.position;
        this.spacing = var1.spacing;
        this.mixRotate = var1.mixRotate;
        this.mixX = var1.mixX;
        this.mixY = var1.mixY;
    }

    @Override
    public void update(Skeleton.Physics var1) {
        Attachment var2 = this.target.attachment;
        if (var2 instanceof PathAttachment) {
            float var3 = this.mixRotate;
            float var4 = this.mixX;
            float var5 = this.mixY;
            if (var3 != 0.0F || var4 != 0.0F || var5 != 0.0F) {
                PathConstraintData var6 = this.data;
                boolean var7 = var6.rotateMode == PathConstraintData.RotateMode.tangent;
                boolean var8 = var6.rotateMode == PathConstraintData.RotateMode.chainScale;
                int var9 = this.bones.size;
                int var10 = var7 ? var9 : var9 + 1;
                Object[] var11 = this.bones.items;
                float[] var12 = this.spaces.setSize(var10);
                float[] var13 = var8 ? this.lengths.setSize(var9) : null;
                float var14 = this.spacing;
                switch (var6.spacingMode) {
                    case percent:
                        if (var8) {
                            int var36 = 0;

                            for (int var38 = var10 - 1; var36 < var38; var36++) {
                                Bone var40 = (Bone)var11[var36];
                                float var44 = var40.data.length;
                                float var47 = var44 * var40.a;
                                float var50 = var44 * var40.c;
                                var13[var36] = (float)Math.sqrt(var47 * var47 + var50 * var50);
                            }
                        }

                        Arrays.fill(var12, 1, var10, var14);
                        break;
                    case proportional:
                        float var15 = 0.0F;
                        int var16 = 0;
                        int var17 = var10 - 1;

                        while (var16 < var17) {
                            Bone var42 = (Bone)var11[var16];
                            float var46 = var42.data.length;
                            if (var46 < 1.0E-5F) {
                                if (var8) {
                                    var13[var16] = 0.0F;
                                }

                                var12[++var16] = var14;
                            } else {
                                float var49 = var46 * var42.a;
                                float var53 = var46 * var42.c;
                                float var55 = (float)Math.sqrt(var49 * var49 + var53 * var53);
                                if (var8) {
                                    var13[var16] = var55;
                                }

                                var12[++var16] = var55;
                                var15 += var55;
                            }
                        }

                        if (!(var15 > 0.0F)) {
                            break;
                        }

                        var15 = var10 / var15 * var14;

                        for (int var43 = 1; var43 < var10; var43++) {
                            var12[var43] *= var15;
                        }
                        break;
                    default:
                        boolean var18 = var6.spacingMode == PathConstraintData.SpacingMode.length;
                        int var19 = 0;
                        int var20 = var10 - 1;

                        while (var19 < var20) {
                            Bone var21 = (Bone)var11[var19];
                            float var22 = var21.data.length;
                            if (var22 < 1.0E-5F) {
                                if (var8) {
                                    var13[var19] = 0.0F;
                                }

                                var12[++var19] = var14;
                            } else {
                                float var23 = var22 * var21.a;
                                float var24 = var22 * var21.c;
                                float var25 = (float)Math.sqrt(var23 * var23 + var24 * var24);
                                if (var8) {
                                    var13[var19] = var25;
                                }

                                var12[++var19] = (var18 ? var22 + var14 : var14) * var25 / var22;
                            }
                        }
                }

                float[] var37 = this.computeWorldPositions((PathAttachment)var2, var10, var7);
                float var39 = var37[0];
                float var41 = var37[1];
                float var45 = var6.offsetRotation;
                boolean var48;
                if (var45 == 0.0F) {
                    var48 = var6.rotateMode == PathConstraintData.RotateMode.chain;
                } else {
                    var48 = false;
                    Bone var51 = this.target.bone;
                    var45 *= var51.a * var51.d - var51.b * var51.c > 0.0F ? (float) (Math.PI / 180.0) : (float) (-Math.PI / 180.0);
                }

                int var52 = 0;

                for (int var54 = 3; var52 < var9; var54 += 3) {
                    Bone var56 = (Bone)var11[var52];
                    var56.worldX = var56.worldX + (var39 - var56.worldX) * var4;
                    var56.worldY = var56.worldY + (var41 - var56.worldY) * var5;
                    float var57 = var37[var54];
                    float var58 = var37[var54 + 1];
                    float var59 = var57 - var39;
                    float var26 = var58 - var41;
                    if (var8) {
                        float var27 = var13[var52];
                        if (var27 >= 1.0E-5F) {
                            float var28 = ((float)Math.sqrt(var59 * var59 + var26 * var26) / var27 - 1.0F) * var3 + 1.0F;
                            var56.a *= var28;
                            var56.c *= var28;
                        }
                    }

                    var39 = var57;
                    var41 = var58;
                    if (var3 > 0.0F) {
                        float var60 = var56.a;
                        float var61 = var56.b;
                        float var29 = var56.c;
                        float var30 = var56.d;
                        float var31;
                        if (var7) {
                            var31 = var37[var54 - 1];
                        } else if (var12[var52 + 1] < 1.0E-5F) {
                            var31 = var37[var54 + 2];
                        } else {
                            var31 = SpineUtils.atan2(var26, var59);
                        }

                        var31 -= SpineUtils.atan2(var29, var60);
                        if (var48) {
                            float var32 = SpineUtils.cos(var31);
                            float var33 = SpineUtils.sin(var31);
                            float var34 = var56.data.length;
                            var39 = var57 + (var34 * (var32 * var60 - var33 * var29) - var59) * var3;
                            var41 = var58 + (var34 * (var33 * var60 + var32 * var29) - var26) * var3;
                        } else {
                            var31 += var45;
                        }

                        if (var31 > (float) Math.PI) {
                            var31 -= (float) (Math.PI * 2);
                        } else if (var31 < (float) -Math.PI) {
                            var31 += (float) (Math.PI * 2);
                        }

                        var31 *= var3;
                        float var64 = SpineUtils.cos(var31);
                        float var65 = SpineUtils.sin(var31);
                        var56.a = var64 * var60 - var65 * var29;
                        var56.b = var64 * var61 - var65 * var30;
                        var56.c = var65 * var60 + var64 * var29;
                        var56.d = var65 * var61 + var64 * var30;
                    }

                    var56.updateAppliedTransform();
                    var52++;
                }
            }
        }
    }

    float[] computeWorldPositions(PathAttachment var1, int var2, boolean var3) {
        Slot var4 = this.target;
        float var5 = this.position;
        float[] var6 = this.spaces.items;
        float[] var7 = this.positions.setSize(var2 * 3 + 2);
        boolean var8 = var1.getClosed();
        int var9 = var1.getWorldVerticesLength();
        int var10 = var9 / 6;
        int var11 = -1;
        if (!var1.getConstantSpeed()) {
            float[] var46 = var1.getLengths();
            var10 -= var8 ? 1 : 2;
            float var47 = var46[var10];
            if (this.data.positionMode == PathConstraintData.PositionMode.percent) {
                var5 *= var47;
            }

            float var48;
            switch (this.data.spacingMode) {
                case percent:
                    var48 = var47;
                    break;
                case proportional:
                    var48 = var47 / var2;
                    break;
                default:
                    var48 = 1.0F;
            }

            float[] var49 = this.world.setSize(8);
            int var50 = 0;
            int var51 = 0;

            for (int var52 = 0; var50 < var2; var51 += 3) {
                label211: {
                    float var53 = var6[var50] * var48;
                    var5 += var53;
                    float var54 = var5;
                    if (var8) {
                        var54 = var5 % var47;
                        if (var54 < 0.0F) {
                            var54 += var47;
                        }

                        var52 = 0;
                    } else {
                        if (var5 < 0.0F) {
                            if (var11 != -2) {
                                var11 = -2;
                                var1.computeWorldVertices(var4, 2, 4, var49, 0, 2);
                            }

                            this.addBeforePosition(var5, var49, 0, var7, var51);
                            break label211;
                        }

                        if (var5 > var47) {
                            if (var11 != -3) {
                                var11 = -3;
                                var1.computeWorldVertices(var4, var9 - 6, 4, var49, 0, 2);
                            }

                            this.addAfterPosition(var5 - var47, var49, 0, var7, var51);
                            break label211;
                        }
                    }

                    while (true) {
                        float var56 = var46[var52];
                        if (!(var54 > var56)) {
                            if (var52 == 0) {
                                var54 /= var56;
                            } else {
                                float var57 = var46[var52 - 1];
                                var54 = (var54 - var57) / (var56 - var57);
                            }

                            if (var52 != var11) {
                                var11 = var52;
                                if (var8 && var52 == var10) {
                                    var1.computeWorldVertices(var4, var9 - 4, 4, var49, 0, 2);
                                    var1.computeWorldVertices(var4, 0, 4, var49, 4, 2);
                                } else {
                                    var1.computeWorldVertices(var4, var52 * 6 + 2, 8, var49, 0, 2);
                                }
                            }

                            this.addCurvePosition(
                                var54,
                                var49[0],
                                var49[1],
                                var49[2],
                                var49[3],
                                var49[4],
                                var49[5],
                                var49[6],
                                var49[7],
                                var7,
                                var51,
                                var3 || var50 > 0 && var53 < 1.0E-5F
                            );
                            break;
                        }

                        var52++;
                    }
                }

                var50++;
            }

            return var7;
        } else {
            float[] var12;
            if (var8) {
                var9 += 2;
                var12 = this.world.setSize(var9);
                var1.computeWorldVertices(var4, 2, var9 - 4, var12, 0, 2);
                var1.computeWorldVertices(var4, 0, 2, var12, var9 - 4, 2);
                var12[var9 - 2] = var12[0];
                var12[var9 - 1] = var12[1];
            } else {
                var10--;
                var9 -= 4;
                var12 = this.world.setSize(var9);
                var1.computeWorldVertices(var4, 2, var9, var12, 0, 2);
            }

            float[] var13 = this.curves.setSize(var10);
            float var14 = 0.0F;
            float var15 = var12[0];
            float var16 = var12[1];
            float var17 = 0.0F;
            float var18 = 0.0F;
            float var19 = 0.0F;
            float var20 = 0.0F;
            float var21 = 0.0F;
            float var22 = 0.0F;
            int var23 = 0;

            for (int var24 = 2; var23 < var10; var24 += 6) {
                var17 = var12[var24];
                var18 = var12[var24 + 1];
                var19 = var12[var24 + 2];
                var20 = var12[var24 + 3];
                var21 = var12[var24 + 4];
                var22 = var12[var24 + 5];
                float var25 = (var15 - var17 * 2.0F + var19) * 0.1875F;
                float var26 = (var16 - var18 * 2.0F + var20) * 0.1875F;
                float var27 = ((var17 - var19) * 3.0F - var15 + var21) * 0.09375F;
                float var28 = ((var18 - var20) * 3.0F - var16 + var22) * 0.09375F;
                float var29 = var25 * 2.0F + var27;
                float var30 = var26 * 2.0F + var28;
                float var31 = (var17 - var15) * 0.75F + var25 + var27 * 0.16666667F;
                float var32 = (var18 - var16) * 0.75F + var26 + var28 * 0.16666667F;
                float var33 = var14 + (float)Math.sqrt(var31 * var31 + var32 * var32);
                var31 += var29;
                var32 += var30;
                var29 += var27;
                var30 += var28;
                float var34 = var33 + (float)Math.sqrt(var31 * var31 + var32 * var32);
                var31 += var29;
                var32 += var30;
                float var35 = var34 + (float)Math.sqrt(var31 * var31 + var32 * var32);
                var31 += var29 + var27;
                var32 += var30 + var28;
                var14 = var35 + (float)Math.sqrt(var31 * var31 + var32 * var32);
                var13[var23] = var14;
                var15 = var21;
                var16 = var22;
                var23++;
            }

            if (this.data.positionMode == PathConstraintData.PositionMode.percent) {
                var5 *= var14;
            }

            float var58;
            switch (this.data.spacingMode) {
                case percent:
                    var58 = var14;
                    break;
                case proportional:
                    var58 = var14 / var2;
                    break;
                default:
                    var58 = 1.0F;
            }

            float[] var59 = this.segments;
            float var60 = 0.0F;
            int var62 = 0;
            int var63 = 0;
            int var65 = 0;

            for (int var67 = 0; var62 < var2; var63 += 3) {
                label212: {
                    float var71 = var6[var62] * var58;
                    var5 += var71;
                    float var75 = var5;
                    if (var8) {
                        var75 = var5 % var14;
                        if (var75 < 0.0F) {
                            var75 += var14;
                        }

                        var65 = 0;
                    } else {
                        if (var5 < 0.0F) {
                            this.addBeforePosition(var5, var12, 0, var7, var63);
                            break label212;
                        }

                        if (var5 > var14) {
                            this.addAfterPosition(var5 - var14, var12, var9 - 4, var7, var63);
                            break label212;
                        }
                    }

                    label184:
                    while (true) {
                        float var79 = var13[var65];
                        if (!(var75 > var79)) {
                            if (var65 == 0) {
                                var75 /= var79;
                            } else {
                                float var81 = var13[var65 - 1];
                                var75 = (var75 - var81) / (var79 - var81);
                            }

                            if (var65 != var11) {
                                var11 = var65;
                                int var82 = var65 * 6;
                                var15 = var12[var82];
                                var16 = var12[var82 + 1];
                                var17 = var12[var82 + 2];
                                var18 = var12[var82 + 3];
                                var19 = var12[var82 + 4];
                                var20 = var12[var82 + 5];
                                var21 = var12[var82 + 6];
                                var22 = var12[var82 + 7];
                                float var84 = (var15 - var17 * 2.0F + var19) * 0.03F;
                                float var36 = (var16 - var18 * 2.0F + var20) * 0.03F;
                                float var37 = ((var17 - var19) * 3.0F - var15 + var21) * 0.006F;
                                float var38 = ((var18 - var20) * 3.0F - var16 + var22) * 0.006F;
                                float var39 = var84 * 2.0F + var37;
                                float var40 = var36 * 2.0F + var38;
                                float var41 = (var17 - var15) * 0.3F + var84 + var37 * 0.16666667F;
                                float var42 = (var18 - var16) * 0.3F + var36 + var38 * 0.16666667F;
                                var60 = (float)Math.sqrt(var41 * var41 + var42 * var42);
                                var59[0] = var60;

                                for (int var43 = 1; var43 < 8; var43++) {
                                    var41 += var39;
                                    var42 += var40;
                                    var39 += var37;
                                    var40 += var38;
                                    var60 += (float)Math.sqrt(var41 * var41 + var42 * var42);
                                    var59[var43] = var60;
                                }

                                var41 += var39;
                                var42 += var40;
                                float var89 = var60 + (float)Math.sqrt(var41 * var41 + var42 * var42);
                                var59[8] = var89;
                                var41 += var39 + var37;
                                var42 += var40 + var38;
                                var60 = var89 + (float)Math.sqrt(var41 * var41 + var42 * var42);
                                var59[9] = var60;
                                var67 = 0;
                            }

                            var75 *= var60;

                            while (true) {
                                var79 = var59[var67];
                                if (!(var75 > var79)) {
                                    if (var67 == 0) {
                                        var75 /= var79;
                                    } else {
                                        float var83 = var59[var67 - 1];
                                        var75 = var67 + (var75 - var83) / (var79 - var83);
                                    }

                                    this.addCurvePosition(
                                        var75 * 0.1F, var15, var16, var17, var18, var19, var20, var21, var22, var7, var63, var3 || var62 > 0 && var71 < 1.0E-5F
                                    );
                                    break label184;
                                }

                                var67++;
                            }
                        }

                        var65++;
                    }
                }

                var62++;
            }

            return var7;
        }
    }

    private void addBeforePosition(float var1, float[] var2, int var3, float[] var4, int var5) {
        float var6 = var2[var3];
        float var7 = var2[var3 + 1];
        float var8 = var2[var3 + 2] - var6;
        float var9 = var2[var3 + 3] - var7;
        float var10 = SpineUtils.atan2(var9, var8);
        var4[var5] = var6 + var1 * SpineUtils.cos(var10);
        var4[var5 + 1] = var7 + var1 * SpineUtils.sin(var10);
        var4[var5 + 2] = var10;
    }

    private void addAfterPosition(float var1, float[] var2, int var3, float[] var4, int var5) {
        float var6 = var2[var3 + 2];
        float var7 = var2[var3 + 3];
        float var8 = var6 - var2[var3];
        float var9 = var7 - var2[var3 + 1];
        float var10 = SpineUtils.atan2(var9, var8);
        var4[var5] = var6 + var1 * SpineUtils.cos(var10);
        var4[var5 + 1] = var7 + var1 * SpineUtils.sin(var10);
        var4[var5 + 2] = var10;
    }

    private void addCurvePosition(
        float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float[] var10, int var11, boolean var12
    ) {
        if (!(var1 < 1.0E-5F) && !Float.isNaN(var1)) {
            float var13 = var1 * var1;
            float var14 = var13 * var1;
            float var15 = 1.0F - var1;
            float var16 = var15 * var15;
            float var17 = var16 * var15;
            float var18 = var15 * var1;
            float var19 = var18 * 3.0F;
            float var20 = var15 * var19;
            float var21 = var19 * var1;
            float var22 = var2 * var17 + var4 * var20 + var6 * var21 + var8 * var14;
            float var23 = var3 * var17 + var5 * var20 + var7 * var21 + var9 * var14;
            var10[var11] = var22;
            var10[var11 + 1] = var23;
            if (var12) {
                if (var1 < 0.001F) {
                    var10[var11 + 2] = SpineUtils.atan2(var5 - var3, var4 - var2);
                } else {
                    var10[var11 + 2] = SpineUtils.atan2(
                        var23 - (var3 * var16 + var5 * var18 * 2.0F + var7 * var13), var22 - (var2 * var16 + var4 * var18 * 2.0F + var6 * var13)
                    );
                }
            }
        } else {
            var10[var11] = var2;
            var10[var11 + 1] = var3;
            var10[var11 + 2] = SpineUtils.atan2(var5 - var3, var4 - var2);
        }
    }

    public float getPosition() {
        return this.position;
    }

    public void setPosition(float var1) {
        this.position = var1;
    }

    public float getSpacing() {
        return this.spacing;
    }

    public void setSpacing(float var1) {
        this.spacing = var1;
    }

    public float getMixRotate() {
        return this.mixRotate;
    }

    public void setMixRotate(float var1) {
        this.mixRotate = var1;
    }

    public float getMixX() {
        return this.mixX;
    }

    public void setMixX(float var1) {
        this.mixX = var1;
    }

    public float getMixY() {
        return this.mixY;
    }

    public void setMixY(float var1) {
        this.mixY = var1;
    }

    public Array<Bone> getBones() {
        return this.bones;
    }

    public Slot getTarget() {
        return this.target;
    }

    public void setTarget(Slot var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("target cannot be null.");
        } else {
            this.target = var1;
        }
    }

    @Override
    public boolean isActive() {
        return this.active;
    }

    public PathConstraintData getData() {
        return this.data;
    }

    @Override
    public String toString() {
        return this.data.name;
    }
}
