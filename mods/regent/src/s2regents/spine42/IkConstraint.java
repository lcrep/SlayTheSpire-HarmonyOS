package s2regents.spine42;

import com.badlogic.gdx.utils.Array;
import s2regents.spine42.utils.SpineUtils;

public class IkConstraint implements Updatable {
    final IkConstraintData data;
    final Array<Bone> bones;
    Bone target;
    int bendDirection;
    boolean compress;
    boolean stretch;
    float mix = 1.0F;
    float softness;
    boolean active;

    public IkConstraint(IkConstraintData var1, Skeleton var2) {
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

            this.target = var2.bones.get(var1.target.index);
            this.mix = var1.mix;
            this.softness = var1.softness;
            this.bendDirection = var1.bendDirection;
            this.compress = var1.compress;
            this.stretch = var1.stretch;
        }
    }

    public IkConstraint(IkConstraint var1, Skeleton var2) {
        this(var1.data, var2);
        this.mix = var1.mix;
        this.softness = var1.softness;
        this.bendDirection = var1.bendDirection;
        this.compress = var1.compress;
        this.stretch = var1.stretch;
    }

    public void setToSetupPose() {
        IkConstraintData var1 = this.data;
        this.mix = var1.mix;
        this.softness = var1.softness;
        this.bendDirection = var1.bendDirection;
        this.compress = var1.compress;
        this.stretch = var1.stretch;
    }

    @Override
    public void update(Skeleton.Physics var1) {
        if (this.mix != 0.0F) {
            Bone var2 = this.target;
            Object[] var3 = this.bones.items;
            switch (this.bones.size) {
                case 1:
                    apply((Bone)var3[0], var2.worldX, var2.worldY, this.compress, this.stretch, this.data.uniform, this.mix);
                    break;
                case 2:
                    apply((Bone)var3[0], (Bone)var3[1], var2.worldX, var2.worldY, this.bendDirection, this.stretch, this.data.uniform, this.softness, this.mix);
            }
        }
    }

    public Array<Bone> getBones() {
        return this.bones;
    }

    public Bone getTarget() {
        return this.target;
    }

    public void setTarget(Bone var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("target cannot be null.");
        } else {
            this.target = var1;
        }
    }

    public float getMix() {
        return this.mix;
    }

    public void setMix(float var1) {
        this.mix = var1;
    }

    public float getSoftness() {
        return this.softness;
    }

    public void setSoftness(float var1) {
        this.softness = var1;
    }

    public int getBendDirection() {
        return this.bendDirection;
    }

    public void setBendDirection(int var1) {
        this.bendDirection = var1;
    }

    public boolean getCompress() {
        return this.compress;
    }

    public void setCompress(boolean var1) {
        this.compress = var1;
    }

    public boolean getStretch() {
        return this.stretch;
    }

    public void setStretch(boolean var1) {
        this.stretch = var1;
    }

    @Override
    public boolean isActive() {
        return this.active;
    }

    public IkConstraintData getData() {
        return this.data;
    }

    @Override
    public String toString() {
        return this.data.name;
    }

    public static void apply(Bone var0, float var1, float var2, boolean var3, boolean var4, boolean var5, float var6) {
        if (var0 == null) {
            throw new IllegalArgumentException("bone cannot be null.");
        } else {
            Bone var7 = var0.parent;
            float var8 = var7.a;
            float var9 = var7.b;
            float var10 = var7.c;
            float var11 = var7.d;
            float var12 = -var0.ashearX - var0.arotation;
            float var13;
            float var14;
            switch (var0.inherit) {
                case onlyTranslation:
                    var13 = (var1 - var0.worldX) * Math.signum(var0.skeleton.scaleX);
                    var14 = (var2 - var0.worldY) * Math.signum(var0.skeleton.scaleY);
                    break;
                case noRotationOrReflection:
                    float var15 = Math.abs(var8 * var11 - var9 * var10) / Math.max(1.0E-4F, var8 * var8 + var10 * var10);
                    float var16 = var8 / var0.skeleton.scaleX;
                    float var17 = var10 / var0.skeleton.scaleY;
                    var9 = -var17 * var15 * var0.skeleton.scaleX;
                    var11 = var16 * var15 * var0.skeleton.scaleY;
                    var12 += SpineUtils.atan2Deg(var17, var16);
                default:
                    float var18 = var1 - var7.worldX;
                    float var19 = var2 - var7.worldY;
                    float var20 = var8 * var11 - var9 * var10;
                    if (Math.abs(var20) <= 1.0E-4F) {
                        var13 = 0.0F;
                        var14 = 0.0F;
                    } else {
                        var13 = (var18 * var11 - var19 * var9) / var20 - var0.ax;
                        var14 = (var19 * var8 - var18 * var10) / var20 - var0.ay;
                    }
            }

            var12 += SpineUtils.atan2Deg(var14, var13);
            if (var0.ascaleX < 0.0F) {
                var12 += 180.0F;
            }

            if (var12 > 180.0F) {
                var12 -= 360.0F;
            } else if (var12 < -180.0F) {
                var12 += 360.0F;
            }

            float var22 = var0.ascaleX;
            float var23 = var0.ascaleY;
            if (var3 || var4) {
                switch (var0.inherit) {
                    case noScale:
                    case noScaleOrReflection:
                        var13 = var1 - var0.worldX;
                        var14 = var2 - var0.worldY;
                }

                float var24 = var0.data.length * var22;
                if (var24 > 1.0E-4F) {
                    float var25 = var13 * var13 + var14 * var14;
                    if (var3 && var25 < var24 * var24 || var4 && var25 > var24 * var24) {
                        float var26 = ((float)Math.sqrt(var25) / var24 - 1.0F) * var6 + 1.0F;
                        var22 *= var26;
                        if (var5) {
                            var23 *= var26;
                        }
                    }
                }
            }

            var0.updateWorldTransform(var0.ax, var0.ay, var0.arotation + var12 * var6, var22, var23, var0.ashearX, var0.ashearY);
        }
    }

    public static void apply(Bone var0, Bone var1, float var2, float var3, int var4, boolean var5, boolean var6, float var7, float var8) {
        if (var0 == null) {
            throw new IllegalArgumentException("parent cannot be null.");
        } else if (var1 == null) {
            throw new IllegalArgumentException("child cannot be null.");
        } else {
            if (var0.inherit == BoneData.Inherit.normal && var1.inherit == BoneData.Inherit.normal) {
                float var9 = var0.ax;
                float var10 = var0.ay;
                float var11 = var0.ascaleX;
                float var12 = var0.ascaleY;
                float var13 = var11;
                float var14 = var12;
                float var15 = var1.ascaleX;
                short var16;
                int var17;
                if (var11 < 0.0F) {
                    var11 = -var11;
                    var16 = 180;
                    var17 = -1;
                } else {
                    var16 = 0;
                    var17 = 1;
                }

                if (var12 < 0.0F) {
                    var12 = -var12;
                    var17 = -var17;
                }

                short var18;
                if (var15 < 0.0F) {
                    var15 = -var15;
                    var18 = 180;
                } else {
                    var18 = 0;
                }

                float var19 = var1.ax;
                float var20 = var0.a;
                float var21 = var0.b;
                float var22 = var0.c;
                float var23 = var0.d;
                boolean var24 = Math.abs(var11 - var12) <= 1.0E-4F;
                float var25;
                float var26;
                float var27;
                if (var24 && !var5) {
                    var25 = var1.ay;
                    var26 = var20 * var19 + var21 * var25 + var0.worldX;
                    var27 = var22 * var19 + var23 * var25 + var0.worldY;
                } else {
                    var25 = 0.0F;
                    var26 = var20 * var19 + var0.worldX;
                    var27 = var22 * var19 + var0.worldY;
                }

                Bone var28 = var0.parent;
                var20 = var28.a;
                var21 = var28.b;
                var22 = var28.c;
                var23 = var28.d;
                float var29 = var20 * var23 - var21 * var22;
                float var30 = var26 - var28.worldX;
                float var31 = var27 - var28.worldY;
                var29 = Math.abs(var29) <= 1.0E-4F ? 0.0F : 1.0F / var29;
                float var32 = (var30 * var23 - var31 * var21) * var29 - var9;
                float var33 = (var31 * var20 - var30 * var22) * var29 - var10;
                float var34 = (float)Math.sqrt(var32 * var32 + var33 * var33);
                float var35 = var1.data.length * var15;
                if (var34 < 1.0E-4F) {
                    apply(var0, var2, var3, false, var5, false, var8);
                    var1.updateWorldTransform(var19, var25, 0.0F, var1.ascaleX, var1.ascaleY, var1.ashearX, var1.ashearY);
                } else {
                    var30 = var2 - var28.worldX;
                    var31 = var3 - var28.worldY;
                    float var36 = (var30 * var23 - var31 * var21) * var29 - var9;
                    float var37 = (var31 * var20 - var30 * var22) * var29 - var10;
                    float var38 = var36 * var36 + var37 * var37;
                    if (var7 != 0.0F) {
                        var7 *= var11 * (var15 + 1.0F) * 0.5F;
                        float var39 = (float)Math.sqrt(var38);
                        float var40 = var39 - var34 - var35 * var11 + var7;
                        if (var40 > 0.0F) {
                            float var41 = Math.min(1.0F, var40 / (var7 * 2.0F)) - 1.0F;
                            var41 = (var40 - var7 * (1.0F - var41 * var41)) / var39;
                            var36 -= var41 * var36;
                            var37 -= var41 * var37;
                            var38 = var36 * var36 + var37 * var37;
                        }
                    }

                    float var76;
                    float var78;
                    if (var24) {
                        var35 *= var11;
                        float var82 = (var38 - var34 * var34 - var35 * var35) / (2.0F * var34 * var35);
                        if (var82 < -1.0F) {
                            var82 = -1.0F;
                            var78 = (float) Math.PI * var4;
                        } else if (var82 > 1.0F) {
                            var82 = 1.0F;
                            var78 = 0.0F;
                            if (var5) {
                                var20 = ((float)Math.sqrt(var38) / (var34 + var35) - 1.0F) * var8 + 1.0F;
                                var13 *= var20;
                                if (var6) {
                                    var14 *= var20;
                                }
                            }
                        } else {
                            var78 = (float)Math.acos(var82) * var4;
                        }

                        var20 = var34 + var35 * var82;
                        var21 = var35 * SpineUtils.sin(var78);
                        var76 = SpineUtils.atan2(var37 * var20 - var36 * var21, var36 * var20 + var37 * var21);
                    } else {
                        label132: {
                            var20 = var11 * var35;
                            var21 = var12 * var35;
                            float var81 = var20 * var20;
                            float var42 = var21 * var21;
                            float var43 = SpineUtils.atan2(var37, var36);
                            var22 = var42 * var34 * var34 + var81 * var38 - var81 * var42;
                            float var44 = -2.0F * var42 * var34;
                            float var45 = var42 - var81;
                            var23 = var44 * var44 - 4.0F * var45 * var22;
                            if (var23 >= 0.0F) {
                                float var46 = (float)Math.sqrt(var23);
                                if (var44 < 0.0F) {
                                    var46 = -var46;
                                }

                                var46 = -(var44 + var46) * 0.5F;
                                float var47 = var46 / var45;
                                float var48 = var22 / var46;
                                float var49 = Math.abs(var47) < Math.abs(var48) ? var47 : var48;
                                var47 = var38 - var49 * var49;
                                if (var47 >= 0.0F) {
                                    var31 = (float)Math.sqrt(var47) * var4;
                                    var76 = var43 - SpineUtils.atan2(var31, var49);
                                    var78 = SpineUtils.atan2(var31 / var12, (var49 - var34) / var11);
                                    break label132;
                                }
                            }

                            float var87 = (float) Math.PI;
                            float var89 = var34 - var20;
                            float var90 = var89 * var89;
                            float var91 = 0.0F;
                            float var50 = 0.0F;
                            float var51 = var34 + var20;
                            float var52 = var51 * var51;
                            float var53 = 0.0F;
                            var22 = -var20 * var34 / (var81 - var42);
                            if (var22 >= -1.0F && var22 <= 1.0F) {
                                var22 = (float)Math.acos(var22);
                                var30 = var20 * SpineUtils.cos(var22) + var34;
                                var31 = var21 * SpineUtils.sin(var22);
                                var23 = var30 * var30 + var31 * var31;
                                if (var23 < var90) {
                                    var87 = var22;
                                    var90 = var23;
                                    var89 = var30;
                                    var91 = var31;
                                }

                                if (var23 > var52) {
                                    var50 = var22;
                                    var52 = var23;
                                    var51 = var30;
                                    var53 = var31;
                                }
                            }

                            if (var38 <= (var90 + var52) * 0.5F) {
                                var76 = var43 - SpineUtils.atan2(var91 * var4, var89);
                                var78 = var87 * var4;
                            } else {
                                var76 = var43 - SpineUtils.atan2(var53 * var4, var51);
                                var78 = var50 * var4;
                            }
                        }
                    }

                    float var83 = SpineUtils.atan2(var25, var19) * var17;
                    float var84 = var0.arotation;
                    var76 = (var76 - var83) * (180.0F / (float)Math.PI) + var16 - var84;
                    if (var76 > 180.0F) {
                        var76 -= 360.0F;
                    } else if (var76 < -180.0F) {
                        var76 += 360.0F;
                    }

                    var0.updateWorldTransform(var9, var10, var84 + var76 * var8, var13, var14, 0.0F, 0.0F);
                    var84 = var1.arotation;
                    var78 = ((var78 + var83) * (180.0F / (float)Math.PI) - var1.ashearX) * var17 + var18 - var84;
                    if (var78 > 180.0F) {
                        var78 -= 360.0F;
                    } else if (var78 < -180.0F) {
                        var78 += 360.0F;
                    }

                    var1.updateWorldTransform(var19, var25, var84 + var78 * var8, var1.ascaleX, var1.ascaleY, var1.ashearX, var1.ashearY);
                }
            }
        }
    }
}
