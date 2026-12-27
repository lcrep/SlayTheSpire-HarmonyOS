package s2regents.spine42;

import s2regents.spine42.utils.SpineUtils;

public class PhysicsConstraint implements Updatable {
    final PhysicsConstraintData data;
    public Bone bone;
    float inertia;
    float strength;
    float damping;
    float massInverse;
    float wind;
    float gravity;
    float mix;
    boolean reset = true;
    float ux;
    float uy;
    float cx;
    float cy;
    float tx;
    float ty;
    float xOffset;
    float xVelocity;
    float yOffset;
    float yVelocity;
    float rotateOffset;
    float rotateVelocity;
    float scaleOffset;
    float scaleVelocity;
    boolean active;
    final Skeleton skeleton;
    float remaining;
    float lastTime;

    public PhysicsConstraint(PhysicsConstraintData var1, Skeleton var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("data cannot be null.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("skeleton cannot be null.");
        } else {
            this.data = var1;
            this.skeleton = var2;
            this.bone = var2.bones.get(var1.bone.index);
            this.inertia = var1.inertia;
            this.strength = var1.strength;
            this.damping = var1.damping;
            this.massInverse = var1.massInverse;
            this.wind = var1.wind;
            this.gravity = var1.gravity;
            this.mix = var1.mix;
        }
    }

    public PhysicsConstraint(PhysicsConstraint var1, Skeleton var2) {
        this(var1.data, var2);
        this.inertia = var1.inertia;
        this.strength = var1.strength;
        this.damping = var1.damping;
        this.massInverse = var1.massInverse;
        this.wind = var1.wind;
        this.gravity = var1.gravity;
        this.mix = var1.mix;
    }

    public void reset() {
        this.remaining = 0.0F;
        this.lastTime = this.skeleton.time;
        this.reset = true;
        this.xOffset = 0.0F;
        this.xVelocity = 0.0F;
        this.yOffset = 0.0F;
        this.yVelocity = 0.0F;
        this.rotateOffset = 0.0F;
        this.rotateVelocity = 0.0F;
        this.scaleOffset = 0.0F;
        this.scaleVelocity = 0.0F;
    }

    public void setToSetupPose() {
        PhysicsConstraintData var1 = this.data;
        this.inertia = var1.inertia;
        this.strength = var1.strength;
        this.damping = var1.damping;
        this.massInverse = var1.massInverse;
        this.wind = var1.wind;
        this.gravity = var1.gravity;
        this.mix = var1.mix;
    }

    public void translate(float var1, float var2) {
        this.ux -= var1;
        this.uy -= var2;
        this.cx -= var1;
        this.cy -= var2;
    }

    public void rotate(float var1, float var2, float var3) {
        float var4 = var3 * (float) (Math.PI / 180.0);
        float var5 = SpineUtils.cos(var4);
        float var6 = SpineUtils.sin(var4);
        float var7 = this.cx - var1;
        float var8 = this.cy - var2;
        this.translate(var7 * var5 - var8 * var6 - var7, var7 * var6 + var8 * var5 - var8);
    }

    @Override
    public void update(Skeleton.Physics var1) {
        float var2 = this.mix;
        if (var2 != 0.0F) {
            boolean var3 = this.data.x > 0.0F;
            boolean var4 = this.data.y > 0.0F;
            boolean var5 = this.data.rotate > 0.0F || this.data.shearX > 0.0F;
            boolean var6 = this.data.scaleX > 0.0F;
            Bone var7 = this.bone;
            float var8 = var7.data.length;
            switch (var1) {
                case none:
                    return;
                case reset:
                    this.reset();
                case update:
                    Skeleton var9 = this.skeleton;
                    float var10 = Math.max(var9.time - this.lastTime, 0.0F);
                    this.remaining += var10;
                    this.lastTime = var9.time;
                    float var11 = var7.worldX;
                    float var12 = var7.worldY;
                    if (this.reset) {
                        this.reset = false;
                        this.ux = var11;
                        this.uy = var12;
                    } else {
                        float var13 = this.remaining;
                        float var14 = this.inertia;
                        float var15 = this.data.step;
                        float var16 = var9.data.referenceScale;
                        float var17 = -1.0F;
                        float var18 = this.data.limit * var10;
                        float var19 = var18 * Math.abs(var9.scaleY);
                        var18 *= Math.abs(var9.scaleX);
                        if (var3 || var4) {
                            if (var3) {
                                float var20 = (this.ux - var11) * var14;
                                this.xOffset += var20 > var18 ? var18 : (var20 < -var18 ? -var18 : var20);
                                this.ux = var11;
                            }

                            if (var4) {
                                float var48 = (this.uy - var12) * var14;
                                this.yOffset += var48 > var19 ? var19 : (var48 < -var19 ? -var19 : var48);
                                this.uy = var12;
                            }

                            if (var13 >= var15) {
                                var17 = (float)Math.pow(this.damping, 60.0F * var15);
                                float var49 = this.massInverse * var15;
                                float var21 = this.strength;
                                float var22 = this.wind * var16 * var9.scaleX;
                                float var23 = this.gravity * var16 * var9.scaleY;

                                do {
                                    if (var3) {
                                        this.xVelocity = this.xVelocity + (var22 - this.xOffset * var21) * var49;
                                        this.xOffset = this.xOffset + this.xVelocity * var15;
                                        this.xVelocity *= var17;
                                    }

                                    if (var4) {
                                        this.yVelocity = this.yVelocity - (var23 + this.yOffset * var21) * var49;
                                        this.yOffset = this.yOffset + this.yVelocity * var15;
                                        this.yVelocity *= var17;
                                    }

                                    var13 -= var15;
                                } while (var13 >= var15);
                            }

                            if (var3) {
                                var7.worldX = var7.worldX + this.xOffset * var2 * this.data.x;
                            }

                            if (var4) {
                                var7.worldY = var7.worldY + this.yOffset * var2 * this.data.y;
                            }
                        }

                        if (var5 || var6) {
                            float var50 = SpineUtils.atan2(var7.c, var7.a);
                            float var51 = 0.0F;
                            float var52 = this.cx - var7.worldX;
                            float var53 = this.cy - var7.worldY;
                            if (var52 > var18) {
                                var52 = var18;
                            } else if (var52 < -var18) {
                                var52 = -var18;
                            }

                            if (var53 > var19) {
                                var53 = var19;
                            } else if (var53 < -var19) {
                                var53 = -var19;
                            }

                            float var24;
                            float var25;
                            if (var5) {
                                var51 = (this.data.rotate + this.data.shearX) * var2;
                                float var26 = SpineUtils.atan2(var53 + this.ty, var52 + this.tx) - var50 - this.rotateOffset * var51;
                                this.rotateOffset = this.rotateOffset + (var26 - (float)Math.ceil(var26 * 0.15915494F - 0.5F) * (float) (Math.PI * 2)) * var14;
                                var26 = this.rotateOffset * var51 + var50;
                                var24 = SpineUtils.cos(var26);
                                var25 = SpineUtils.sin(var26);
                                if (var6) {
                                    var26 = var8 * var7.getWorldScaleX();
                                    if (var26 > 0.0F) {
                                        this.scaleOffset += (var52 * var24 + var53 * var25) * var14 / var26;
                                    }
                                }
                            } else {
                                var24 = SpineUtils.cos(var50);
                                var25 = SpineUtils.sin(var50);
                                float var56 = var8 * var7.getWorldScaleX();
                                if (var56 > 0.0F) {
                                    this.scaleOffset += (var52 * var24 + var53 * var25) * var14 / var56;
                                }
                            }

                            var13 = this.remaining;
                            if (var13 >= var15) {
                                if (var17 == -1.0F) {
                                    var17 = (float)Math.pow(this.damping, 60.0F * var15);
                                }

                                float var57 = this.massInverse * var15;
                                float var27 = this.strength;
                                float var28 = this.wind;
                                float var29 = this.gravity;
                                float var30 = var8 / var16;

                                while (true) {
                                    var13 -= var15;
                                    if (var6) {
                                        this.scaleVelocity = this.scaleVelocity + (var28 * var24 - var29 * var25 - this.scaleOffset * var27) * var57;
                                        this.scaleOffset = this.scaleOffset + this.scaleVelocity * var15;
                                        this.scaleVelocity *= var17;
                                    }

                                    if (var5) {
                                        this.rotateVelocity = this.rotateVelocity
                                            - ((var28 * var25 + var29 * var24) * var30 + this.rotateOffset * var27) * var57;
                                        this.rotateOffset = this.rotateOffset + this.rotateVelocity * var15;
                                        this.rotateVelocity *= var17;
                                        if (var13 < var15) {
                                            break;
                                        }

                                        float var31 = this.rotateOffset * var51 + var50;
                                        var24 = SpineUtils.cos(var31);
                                        var25 = SpineUtils.sin(var31);
                                    } else if (var13 < var15) {
                                        break;
                                    }
                                }
                            }
                        }

                        this.remaining = var13;
                    }

                    this.cx = var7.worldX;
                    this.cy = var7.worldY;
                    break;
                case pose:
                    if (var3) {
                        var7.worldX = var7.worldX + this.xOffset * var2 * this.data.x;
                    }

                    if (var4) {
                        var7.worldY = var7.worldY + this.yOffset * var2 * this.data.y;
                    }
            }

            if (var5) {
                float var32 = this.rotateOffset * var2;
                if (this.data.shearX > 0.0F) {
                    float var35 = 0.0F;
                    if (this.data.rotate > 0.0F) {
                        var35 = var32 * this.data.rotate;
                        float var38 = SpineUtils.sin(var35);
                        float var41 = SpineUtils.cos(var35);
                        float var45 = var7.b;
                        var7.b = var41 * var45 - var38 * var7.d;
                        var7.d = var38 * var45 + var41 * var7.d;
                    }

                    var35 += var32 * this.data.shearX;
                    float var39 = SpineUtils.sin(var35);
                    float var42 = SpineUtils.cos(var35);
                    float var46 = var7.a;
                    var7.a = var42 * var46 - var39 * var7.c;
                    var7.c = var39 * var46 + var42 * var7.c;
                } else {
                    var32 *= this.data.rotate;
                    float var37 = SpineUtils.sin(var32);
                    float var40 = SpineUtils.cos(var32);
                    float var43 = var7.a;
                    var7.a = var40 * var43 - var37 * var7.c;
                    var7.c = var37 * var43 + var40 * var7.c;
                    var43 = var7.b;
                    var7.b = var40 * var43 - var37 * var7.d;
                    var7.d = var37 * var43 + var40 * var7.d;
                }
            }

            if (var6) {
                float var34 = 1.0F + this.scaleOffset * var2 * this.data.scaleX;
                var7.a *= var34;
                var7.c *= var34;
            }

            if (var1 != Skeleton.Physics.pose) {
                this.tx = var8 * var7.a;
                this.ty = var8 * var7.c;
            }

            var7.updateAppliedTransform();
        }
    }

    public Bone getBone() {
        return this.bone;
    }

    public void setBone(Bone var1) {
        this.bone = var1;
    }

    public float getInertia() {
        return this.inertia;
    }

    public void setInertia(float var1) {
        this.inertia = var1;
    }

    public float getStrength() {
        return this.strength;
    }

    public void setStrength(float var1) {
        this.strength = var1;
    }

    public float getDamping() {
        return this.damping;
    }

    public void setDamping(float var1) {
        this.damping = var1;
    }

    public float getMassInverse() {
        return this.massInverse;
    }

    public void setMassInverse(float var1) {
        this.massInverse = var1;
    }

    public float getWind() {
        return this.wind;
    }

    public void setWind(float var1) {
        this.wind = var1;
    }

    public float getGravity() {
        return this.gravity;
    }

    public void setGravity(float var1) {
        this.gravity = var1;
    }

    public float getMix() {
        return this.mix;
    }

    public void setMix(float var1) {
        this.mix = var1;
    }

    @Override
    public boolean isActive() {
        return this.active;
    }

    public PhysicsConstraintData getData() {
        return this.data;
    }

    @Override
    public String toString() {
        return this.data.name;
    }
}
