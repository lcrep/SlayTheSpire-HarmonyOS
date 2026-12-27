package s2regents.spine42;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import s2regents.spine42.utils.SpineUtils;

public class TransformConstraint implements Updatable {
    final TransformConstraintData data;
    final Array<Bone> bones;
    Bone target;
    float mixRotate;
    float mixX;
    float mixY;
    float mixScaleX;
    float mixScaleY;
    float mixShearY;
    boolean active;
    final Vector2 temp = new Vector2();

    public TransformConstraint(TransformConstraintData var1, Skeleton var2) {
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
            this.mixRotate = var1.mixRotate;
            this.mixX = var1.mixX;
            this.mixY = var1.mixY;
            this.mixScaleX = var1.mixScaleX;
            this.mixScaleY = var1.mixScaleY;
            this.mixShearY = var1.mixShearY;
        }
    }

    public TransformConstraint(TransformConstraint var1, Skeleton var2) {
        this(var1.data, var2);
        this.mixRotate = var1.mixRotate;
        this.mixX = var1.mixX;
        this.mixY = var1.mixY;
        this.mixScaleX = var1.mixScaleX;
        this.mixScaleY = var1.mixScaleY;
        this.mixShearY = var1.mixShearY;
    }

    public void setToSetupPose() {
        TransformConstraintData var1 = this.data;
        this.mixRotate = var1.mixRotate;
        this.mixX = var1.mixX;
        this.mixY = var1.mixY;
        this.mixScaleX = var1.mixScaleX;
        this.mixScaleY = var1.mixScaleY;
        this.mixShearY = var1.mixShearY;
    }

    @Override
    public void update(Skeleton.Physics var1) {
        if (this.mixRotate != 0.0F || this.mixX != 0.0F || this.mixY != 0.0F || this.mixScaleX != 0.0F || this.mixScaleY != 0.0F || this.mixShearY != 0.0F) {
            if (this.data.local) {
                if (this.data.relative) {
                    this.applyRelativeLocal();
                } else {
                    this.applyAbsoluteLocal();
                }
            } else if (this.data.relative) {
                this.applyRelativeWorld();
            } else {
                this.applyAbsoluteWorld();
            }
        }
    }

    private void applyAbsoluteWorld() {
        float var1 = this.mixRotate;
        float var2 = this.mixX;
        float var3 = this.mixY;
        float var4 = this.mixScaleX;
        float var5 = this.mixScaleY;
        float var6 = this.mixShearY;
        boolean var7 = var2 != 0.0F || var3 != 0.0F;
        Bone var8 = this.target;
        float var9 = var8.a;
        float var10 = var8.b;
        float var11 = var8.c;
        float var12 = var8.d;
        float var13 = var9 * var12 - var10 * var11 > 0.0F ? (float) (Math.PI / 180.0) : (float) (-Math.PI / 180.0);
        float var14 = this.data.offsetRotation * var13;
        float var15 = this.data.offsetShearY * var13;
        Object[] var16 = this.bones.items;
        int var17 = 0;

        for (int var18 = this.bones.size; var17 < var18; var17++) {
            Bone var19 = (Bone)var16[var17];
            if (var1 != 0.0F) {
                float var20 = var19.a;
                float var21 = var19.b;
                float var22 = var19.c;
                float var23 = var19.d;
                float var24 = SpineUtils.atan2(var11, var9) - SpineUtils.atan2(var22, var20) + var14;
                if (var24 > (float) Math.PI) {
                    var24 -= (float) (Math.PI * 2);
                } else if (var24 < (float) -Math.PI) {
                    var24 += (float) (Math.PI * 2);
                }

                var24 *= var1;
                float var25 = SpineUtils.cos(var24);
                float var26 = SpineUtils.sin(var24);
                var19.a = var25 * var20 - var26 * var22;
                var19.b = var25 * var21 - var26 * var23;
                var19.c = var26 * var20 + var25 * var22;
                var19.d = var26 * var21 + var25 * var23;
            }

            if (var7) {
                Vector2 var27 = this.temp;
                var8.localToWorld(var27.set(this.data.offsetX, this.data.offsetY));
                var19.worldX = var19.worldX + (var27.x - var19.worldX) * var2;
                var19.worldY = var19.worldY + (var27.y - var19.worldY) * var3;
            }

            if (var4 != 0.0F) {
                float var28 = (float)Math.sqrt(var19.a * var19.a + var19.c * var19.c);
                if (var28 != 0.0F) {
                    var28 = (var28 + ((float)Math.sqrt(var9 * var9 + var11 * var11) - var28 + this.data.offsetScaleX) * var4) / var28;
                }

                var19.a *= var28;
                var19.c *= var28;
            }

            if (var5 != 0.0F) {
                float var29 = (float)Math.sqrt(var19.b * var19.b + var19.d * var19.d);
                if (var29 != 0.0F) {
                    var29 = (var29 + ((float)Math.sqrt(var10 * var10 + var12 * var12) - var29 + this.data.offsetScaleY) * var5) / var29;
                }

                var19.b *= var29;
                var19.d *= var29;
            }

            if (var6 > 0.0F) {
                float var30 = var19.b;
                float var31 = var19.d;
                float var32 = SpineUtils.atan2(var31, var30);
                float var33 = SpineUtils.atan2(var12, var10) - SpineUtils.atan2(var11, var9) - (var32 - SpineUtils.atan2(var19.c, var19.a));
                if (var33 > (float) Math.PI) {
                    var33 -= (float) (Math.PI * 2);
                } else if (var33 < (float) -Math.PI) {
                    var33 += (float) (Math.PI * 2);
                }

                var33 = var32 + (var33 + var15) * var6;
                float var36 = (float)Math.sqrt(var30 * var30 + var31 * var31);
                var19.b = SpineUtils.cos(var33) * var36;
                var19.d = SpineUtils.sin(var33) * var36;
            }

            var19.updateAppliedTransform();
        }
    }

    private void applyRelativeWorld() {
        float var1 = this.mixRotate;
        float var2 = this.mixX;
        float var3 = this.mixY;
        float var4 = this.mixScaleX;
        float var5 = this.mixScaleY;
        float var6 = this.mixShearY;
        boolean var7 = var2 != 0.0F || var3 != 0.0F;
        Bone var8 = this.target;
        float var9 = var8.a;
        float var10 = var8.b;
        float var11 = var8.c;
        float var12 = var8.d;
        float var13 = var9 * var12 - var10 * var11 > 0.0F ? (float) (Math.PI / 180.0) : (float) (-Math.PI / 180.0);
        float var14 = this.data.offsetRotation * var13;
        float var15 = this.data.offsetShearY * var13;
        Object[] var16 = this.bones.items;
        int var17 = 0;

        for (int var18 = this.bones.size; var17 < var18; var17++) {
            Bone var19 = (Bone)var16[var17];
            if (var1 != 0.0F) {
                float var20 = var19.a;
                float var21 = var19.b;
                float var22 = var19.c;
                float var23 = var19.d;
                float var24 = SpineUtils.atan2(var11, var9) + var14;
                if (var24 > (float) Math.PI) {
                    var24 -= (float) (Math.PI * 2);
                } else if (var24 < (float) -Math.PI) {
                    var24 += (float) (Math.PI * 2);
                }

                var24 *= var1;
                float var25 = SpineUtils.cos(var24);
                float var26 = SpineUtils.sin(var24);
                var19.a = var25 * var20 - var26 * var22;
                var19.b = var25 * var21 - var26 * var23;
                var19.c = var26 * var20 + var25 * var22;
                var19.d = var26 * var21 + var25 * var23;
            }

            if (var7) {
                Vector2 var27 = this.temp;
                var8.localToWorld(var27.set(this.data.offsetX, this.data.offsetY));
                var19.worldX = var19.worldX + var27.x * var2;
                var19.worldY = var19.worldY + var27.y * var3;
            }

            if (var4 != 0.0F) {
                float var28 = ((float)Math.sqrt(var9 * var9 + var11 * var11) - 1.0F + this.data.offsetScaleX) * var4 + 1.0F;
                var19.a *= var28;
                var19.c *= var28;
            }

            if (var5 != 0.0F) {
                float var29 = ((float)Math.sqrt(var10 * var10 + var12 * var12) - 1.0F + this.data.offsetScaleY) * var5 + 1.0F;
                var19.b *= var29;
                var19.d *= var29;
            }

            if (var6 > 0.0F) {
                float var30 = SpineUtils.atan2(var12, var10) - SpineUtils.atan2(var11, var9);
                if (var30 > (float) Math.PI) {
                    var30 -= (float) (Math.PI * 2);
                } else if (var30 < (float) -Math.PI) {
                    var30 += (float) (Math.PI * 2);
                }

                float var32 = var19.b;
                float var33 = var19.d;
                var30 = SpineUtils.atan2(var33, var32) + (var30 - (float) (Math.PI / 2) + var15) * var6;
                float var34 = (float)Math.sqrt(var32 * var32 + var33 * var33);
                var19.b = SpineUtils.cos(var30) * var34;
                var19.d = SpineUtils.sin(var30) * var34;
            }

            var19.updateAppliedTransform();
        }
    }

    private void applyAbsoluteLocal() {
        float var1 = this.mixRotate;
        float var2 = this.mixX;
        float var3 = this.mixY;
        float var4 = this.mixScaleX;
        float var5 = this.mixScaleY;
        float var6 = this.mixShearY;
        Bone var7 = this.target;
        Object[] var8 = this.bones.items;
        int var9 = 0;

        for (int var10 = this.bones.size; var9 < var10; var9++) {
            Bone var11 = (Bone)var8[var9];
            float var12 = var11.arotation;
            if (var1 != 0.0F) {
                var12 += (var7.arotation - var12 + this.data.offsetRotation) * var1;
            }

            float var13 = var11.ax;
            float var14 = var11.ay;
            var13 += (var7.ax - var13 + this.data.offsetX) * var2;
            var14 += (var7.ay - var14 + this.data.offsetY) * var3;
            float var15 = var11.ascaleX;
            float var16 = var11.ascaleY;
            if (var4 != 0.0F && var15 != 0.0F) {
                var15 = (var15 + (var7.ascaleX - var15 + this.data.offsetScaleX) * var4) / var15;
            }

            if (var5 != 0.0F && var16 != 0.0F) {
                var16 = (var16 + (var7.ascaleY - var16 + this.data.offsetScaleY) * var5) / var16;
            }

            float var17 = var11.ashearY;
            if (var6 != 0.0F) {
                var17 += (var7.ashearY - var17 + this.data.offsetShearY) * var6;
            }

            var11.updateWorldTransform(var13, var14, var12, var15, var16, var11.ashearX, var17);
        }
    }

    private void applyRelativeLocal() {
        float var1 = this.mixRotate;
        float var2 = this.mixX;
        float var3 = this.mixY;
        float var4 = this.mixScaleX;
        float var5 = this.mixScaleY;
        float var6 = this.mixShearY;
        Bone var7 = this.target;
        Object[] var8 = this.bones.items;
        int var9 = 0;

        for (int var10 = this.bones.size; var9 < var10; var9++) {
            Bone var11 = (Bone)var8[var9];
            float var12 = var11.arotation + (var7.arotation + this.data.offsetRotation) * var1;
            float var13 = var11.ax + (var7.ax + this.data.offsetX) * var2;
            float var14 = var11.ay + (var7.ay + this.data.offsetY) * var3;
            float var15 = var11.ascaleX * ((var7.ascaleX - 1.0F + this.data.offsetScaleX) * var4 + 1.0F);
            float var16 = var11.ascaleY * ((var7.ascaleY - 1.0F + this.data.offsetScaleY) * var5 + 1.0F);
            float var17 = var11.ashearY + (var7.ashearY + this.data.offsetShearY) * var6;
            var11.updateWorldTransform(var13, var14, var12, var15, var16, var11.ashearX, var17);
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

    public float getMixScaleX() {
        return this.mixScaleX;
    }

    public void setMixScaleX(float var1) {
        this.mixScaleX = var1;
    }

    public float getMixScaleY() {
        return this.mixScaleY;
    }

    public void setMixScaleY(float var1) {
        this.mixScaleY = var1;
    }

    public float getMixShearY() {
        return this.mixShearY;
    }

    public void setMixShearY(float var1) {
        this.mixShearY = var1;
    }

    @Override
    public boolean isActive() {
        return this.active;
    }

    public TransformConstraintData getData() {
        return this.data;
    }

    @Override
    public String toString() {
        return this.data.name;
    }
}
