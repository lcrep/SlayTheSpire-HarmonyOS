package s2regents.spine42;

import com.badlogic.gdx.math.Matrix3;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import s2regents.spine42.utils.SpineUtils;

public class Bone implements Updatable {
    final BoneData data;
    final Skeleton skeleton;
    final Bone parent;
    final Array<Bone> children = new Array<>();
    float x;
    float y;
    float rotation;
    float scaleX;
    float scaleY;
    float shearX;
    float shearY;
    float ax;
    float ay;
    float arotation;
    float ascaleX;
    float ascaleY;
    float ashearX;
    float ashearY;
    float a;
    float b;
    float worldX;
    float c;
    float d;
    float worldY;
    BoneData.Inherit inherit;
    boolean sorted;
    boolean active;

    public Bone(BoneData var1, Skeleton var2, Bone var3) {
        if (var1 == null) {
            throw new IllegalArgumentException("data cannot be null.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("skeleton cannot be null.");
        } else {
            this.data = var1;
            this.skeleton = var2;
            this.parent = var3;
            this.setToSetupPose();
        }
    }

    public Bone(Bone var1, Skeleton var2, Bone var3) {
        if (var1 == null) {
            throw new IllegalArgumentException("bone cannot be null.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("skeleton cannot be null.");
        } else {
            this.skeleton = var2;
            this.parent = var3;
            this.data = var1.data;
            this.x = var1.x;
            this.y = var1.y;
            this.rotation = var1.rotation;
            this.scaleX = var1.scaleX;
            this.scaleY = var1.scaleY;
            this.shearX = var1.shearX;
            this.shearY = var1.shearY;
            this.inherit = var1.inherit;
        }
    }

    @Override
    public void update(Skeleton.Physics var1) {
        this.updateWorldTransform(this.ax, this.ay, this.arotation, this.ascaleX, this.ascaleY, this.ashearX, this.ashearY);
    }

    public void updateWorldTransform() {
        this.updateWorldTransform(this.x, this.y, this.rotation, this.scaleX, this.scaleY, this.shearX, this.shearY);
    }

    public void updateWorldTransform(float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.ax = var1;
        this.ay = var2;
        this.arotation = var3;
        this.ascaleX = var4;
        this.ascaleY = var5;
        this.ashearX = var6;
        this.ashearY = var7;
        Bone var8 = this.parent;
        if (var8 == null) {
            Skeleton var9 = this.skeleton;
            float var10 = var9.scaleX;
            float var11 = var9.scaleY;
            float var12 = (var3 + var6) * (float) (Math.PI / 180.0);
            float var13 = (var3 + 90.0F + var7) * (float) (Math.PI / 180.0);
            this.a = SpineUtils.cos(var12) * var4 * var10;
            this.b = SpineUtils.cos(var13) * var5 * var10;
            this.c = SpineUtils.sin(var12) * var4 * var11;
            this.d = SpineUtils.sin(var13) * var5 * var11;
            this.worldX = var1 * var10 + var9.x;
            this.worldY = var2 * var11 + var9.y;
        } else {
            float var46 = var8.a;
            float var48 = var8.b;
            float var49 = var8.c;
            float var51 = var8.d;
            this.worldX = var46 * var1 + var48 * var2 + var8.worldX;
            this.worldY = var49 * var1 + var51 * var2 + var8.worldY;
            switch (this.inherit) {
                case normal:
                    float var52 = (var3 + var6) * (float) (Math.PI / 180.0);
                    float var14 = (var3 + 90.0F + var7) * (float) (Math.PI / 180.0);
                    float var15 = SpineUtils.cos(var52) * var4;
                    float var16 = SpineUtils.cos(var14) * var5;
                    float var17 = SpineUtils.sin(var52) * var4;
                    float var18 = SpineUtils.sin(var14) * var5;
                    this.a = var46 * var15 + var48 * var17;
                    this.b = var46 * var16 + var48 * var18;
                    this.c = var49 * var15 + var51 * var17;
                    this.d = var49 * var16 + var51 * var18;
                    return;
                case onlyTranslation:
                    float var19 = (var3 + var6) * (float) (Math.PI / 180.0);
                    float var20 = (var3 + 90.0F + var7) * (float) (Math.PI / 180.0);
                    this.a = SpineUtils.cos(var19) * var4;
                    this.b = SpineUtils.cos(var20) * var5;
                    this.c = SpineUtils.sin(var19) * var4;
                    this.d = SpineUtils.sin(var20) * var5;
                    break;
                case noRotationOrReflection:
                    float var21 = 1.0F / this.skeleton.scaleX;
                    float var22 = 1.0F / this.skeleton.scaleY;
                    var46 *= var21;
                    var49 *= var22;
                    float var23 = var46 * var46 + var49 * var49;
                    float var24;
                    if (var23 > 1.0E-4F) {
                        var23 = Math.abs(var46 * var51 * var22 - var48 * var21 * var49) / var23;
                        var48 = var49 * var23;
                        var51 = var46 * var23;
                        var24 = SpineUtils.atan2Deg(var49, var46);
                    } else {
                        var46 = 0.0F;
                        var49 = 0.0F;
                        var24 = 90.0F - SpineUtils.atan2Deg(var51, var48);
                    }

                    float var25 = (var3 + var6 - var24) * (float) (Math.PI / 180.0);
                    float var26 = (var3 + var7 - var24 + 90.0F) * (float) (Math.PI / 180.0);
                    float var27 = SpineUtils.cos(var25) * var4;
                    float var28 = SpineUtils.cos(var26) * var5;
                    float var29 = SpineUtils.sin(var25) * var4;
                    float var30 = SpineUtils.sin(var26) * var5;
                    this.a = var46 * var27 - var48 * var29;
                    this.b = var46 * var28 - var48 * var30;
                    this.c = var49 * var27 + var51 * var29;
                    this.d = var49 * var28 + var51 * var30;
                    break;
                case noScale:
                case noScaleOrReflection:
                    var3 *= (float) (Math.PI / 180.0);
                    float var31 = SpineUtils.cos(var3);
                    float var32 = SpineUtils.sin(var3);
                    float var33 = (var46 * var31 + var48 * var32) / this.skeleton.scaleX;
                    float var34 = (var49 * var31 + var51 * var32) / this.skeleton.scaleY;
                    float var35 = (float)Math.sqrt(var33 * var33 + var34 * var34);
                    if (var35 > 1.0E-5F) {
                        var35 = 1.0F / var35;
                    }

                    var33 *= var35;
                    var34 *= var35;
                    var35 = (float)Math.sqrt(var33 * var33 + var34 * var34);
                    if (this.inherit == BoneData.Inherit.noScale
                        && var46 * var51 - var48 * var49 < 0.0F != (this.skeleton.scaleX < 0.0F ^ this.skeleton.scaleY < 0.0F)) {
                        var35 = -var35;
                    }

                    var3 = (float) (Math.PI / 2) + SpineUtils.atan2(var34, var33);
                    float var36 = SpineUtils.cos(var3) * var35;
                    float var37 = SpineUtils.sin(var3) * var35;
                    var6 *= (float) (Math.PI / 180.0);
                    var7 = (90.0F + var7) * (float) (Math.PI / 180.0);
                    float var38 = SpineUtils.cos(var6) * var4;
                    float var39 = SpineUtils.cos(var7) * var5;
                    float var40 = SpineUtils.sin(var6) * var4;
                    float var41 = SpineUtils.sin(var7) * var5;
                    this.a = var33 * var38 + var36 * var40;
                    this.b = var33 * var39 + var36 * var41;
                    this.c = var34 * var38 + var37 * var40;
                    this.d = var34 * var39 + var37 * var41;
            }

            this.a = this.a * this.skeleton.scaleX;
            this.b = this.b * this.skeleton.scaleX;
            this.c = this.c * this.skeleton.scaleY;
            this.d = this.d * this.skeleton.scaleY;
        }
    }

    public void setToSetupPose() {
        BoneData var1 = this.data;
        this.x = var1.x;
        this.y = var1.y;
        this.rotation = var1.rotation;
        this.scaleX = var1.scaleX;
        this.scaleY = var1.scaleY;
        this.shearX = var1.shearX;
        this.shearY = var1.shearY;
        this.inherit = var1.inherit;
    }

    public BoneData getData() {
        return this.data;
    }

    public Skeleton getSkeleton() {
        return this.skeleton;
    }

    public Bone getParent() {
        return this.parent;
    }

    public Array<Bone> getChildren() {
        return this.children;
    }

    @Override
    public boolean isActive() {
        return this.active;
    }

    public float getX() {
        return this.x;
    }

    public void setX(float var1) {
        this.x = var1;
    }

    public float getY() {
        return this.y;
    }

    public void setY(float var1) {
        this.y = var1;
    }

    public void setPosition(float var1, float var2) {
        this.x = var1;
        this.y = var2;
    }

    public float getRotation() {
        return this.rotation;
    }

    public void setRotation(float var1) {
        this.rotation = var1;
    }

    public float getScaleX() {
        return this.scaleX;
    }

    public void setScaleX(float var1) {
        this.scaleX = var1;
    }

    public float getScaleY() {
        return this.scaleY;
    }

    public void setScaleY(float var1) {
        this.scaleY = var1;
    }

    public void setScale(float var1, float var2) {
        this.scaleX = var1;
        this.scaleY = var2;
    }

    public void setScale(float var1) {
        this.scaleX = var1;
        this.scaleY = var1;
    }

    public float getShearX() {
        return this.shearX;
    }

    public void setShearX(float var1) {
        this.shearX = var1;
    }

    public float getShearY() {
        return this.shearY;
    }

    public void setShearY(float var1) {
        this.shearY = var1;
    }

    public BoneData.Inherit getInherit() {
        return this.inherit;
    }

    public void setInherit(BoneData.Inherit var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("inherit cannot be null.");
        } else {
            this.inherit = var1;
        }
    }

    public float getAX() {
        return this.ax;
    }

    public void setAX(float var1) {
        this.ax = var1;
    }

    public float getAY() {
        return this.ay;
    }

    public void setAY(float var1) {
        this.ay = var1;
    }

    public float getARotation() {
        return this.arotation;
    }

    public void setARotation(float var1) {
        this.arotation = var1;
    }

    public float getAScaleX() {
        return this.ascaleX;
    }

    public void setAScaleX(float var1) {
        this.ascaleX = var1;
    }

    public float getAScaleY() {
        return this.ascaleY;
    }

    public void setAScaleY(float var1) {
        this.ascaleY = var1;
    }

    public float getAShearX() {
        return this.ashearX;
    }

    public void setAShearX(float var1) {
        this.ashearX = var1;
    }

    public float getAShearY() {
        return this.ashearY;
    }

    public void setAShearY(float var1) {
        this.ashearY = var1;
    }

    public void updateAppliedTransform() {
        Bone var1 = this.parent;
        if (var1 == null) {
            this.ax = this.worldX - this.skeleton.x;
            this.ay = this.worldY - this.skeleton.y;
            float var2 = this.a;
            float var3 = this.b;
            float var4 = this.c;
            float var5 = this.d;
            this.arotation = SpineUtils.atan2Deg(var4, var2);
            this.ascaleX = (float)Math.sqrt(var2 * var2 + var4 * var4);
            this.ascaleY = (float)Math.sqrt(var3 * var3 + var5 * var5);
            this.ashearX = 0.0F;
            this.ashearY = SpineUtils.atan2Deg(var2 * var3 + var4 * var5, var2 * var5 - var3 * var4);
        } else {
            float var22 = var1.a;
            float var25 = var1.b;
            float var28 = var1.c;
            float var31 = var1.d;
            float var6 = 1.0F / (var22 * var31 - var25 * var28);
            float var7 = var31 * var6;
            float var8 = var25 * var6;
            float var9 = var28 * var6;
            float var10 = var22 * var6;
            float var11 = this.worldX - var1.worldX;
            float var12 = this.worldY - var1.worldY;
            this.ax = var11 * var7 - var12 * var8;
            this.ay = var12 * var10 - var11 * var9;
            float var13;
            float var14;
            float var15;
            float var16;
            if (this.inherit == BoneData.Inherit.onlyTranslation) {
                var13 = this.a;
                var14 = this.b;
                var15 = this.c;
                var16 = this.d;
            } else {
                switch (this.inherit) {
                    case noRotationOrReflection:
                        float var17 = Math.abs(var22 * var31 - var25 * var28) / (var22 * var22 + var28 * var28);
                        var25 = -var28 * this.skeleton.scaleX * var17 / this.skeleton.scaleY;
                        var31 = var22 * this.skeleton.scaleY * var17 / this.skeleton.scaleX;
                        var6 = 1.0F / (var22 * var31 - var25 * var28);
                        var7 = var31 * var6;
                        var8 = var25 * var6;
                        break;
                    case noScale:
                    case noScaleOrReflection:
                        float var18 = this.rotation * (float) (Math.PI / 180.0);
                        float var19 = SpineUtils.cos(var18);
                        float var20 = SpineUtils.sin(var18);
                        var22 = (var22 * var19 + var25 * var20) / this.skeleton.scaleX;
                        var28 = (var28 * var19 + var31 * var20) / this.skeleton.scaleY;
                        float var21 = (float)Math.sqrt(var22 * var22 + var28 * var28);
                        if (var21 > 1.0E-5F) {
                            var21 = 1.0F / var21;
                        }

                        var22 *= var21;
                        var28 *= var21;
                        var21 = (float)Math.sqrt(var22 * var22 + var28 * var28);
                        if (this.inherit == BoneData.Inherit.noScale && var6 < 0.0F != (this.skeleton.scaleX < 0.0F ^ this.skeleton.scaleY < 0.0F)) {
                            var21 = -var21;
                        }

                        var18 = (float) (Math.PI / 2) + SpineUtils.atan2(var28, var22);
                        var25 = SpineUtils.cos(var18) * var21;
                        var31 = SpineUtils.sin(var18) * var21;
                        var6 = 1.0F / (var22 * var31 - var25 * var28);
                        var7 = var31 * var6;
                        var8 = var25 * var6;
                        var9 = var28 * var6;
                        var10 = var22 * var6;
                }

                var13 = var7 * this.a - var8 * this.c;
                var14 = var7 * this.b - var8 * this.d;
                var15 = var10 * this.c - var9 * this.a;
                var16 = var10 * this.d - var9 * this.b;
            }

            this.ashearX = 0.0F;
            this.ascaleX = (float)Math.sqrt(var13 * var13 + var15 * var15);
            if (this.ascaleX > 1.0E-4F) {
                float var36 = var13 * var16 - var14 * var15;
                this.ascaleY = var36 / this.ascaleX;
                this.ashearY = -SpineUtils.atan2Deg(var13 * var14 + var15 * var16, var36);
                this.arotation = SpineUtils.atan2Deg(var15, var13);
            } else {
                this.ascaleX = 0.0F;
                this.ascaleY = (float)Math.sqrt(var14 * var14 + var16 * var16);
                this.ashearY = 0.0F;
                this.arotation = 90.0F - SpineUtils.atan2Deg(var16, var14);
            }
        }
    }

    public float getA() {
        return this.a;
    }

    public void setA(float var1) {
        this.a = var1;
    }

    public float getB() {
        return this.b;
    }

    public void setB(float var1) {
        this.b = var1;
    }

    public float getC() {
        return this.c;
    }

    public void setC(float var1) {
        this.c = var1;
    }

    public float getD() {
        return this.d;
    }

    public void setD(float var1) {
        this.d = var1;
    }

    public float getWorldX() {
        return this.worldX;
    }

    public void setWorldX(float var1) {
        this.worldX = var1;
    }

    public float getWorldY() {
        return this.worldY;
    }

    public void setWorldY(float var1) {
        this.worldY = var1;
    }

    public float getWorldRotationX() {
        return SpineUtils.atan2Deg(this.c, this.a);
    }

    public float getWorldRotationY() {
        return SpineUtils.atan2Deg(this.d, this.b);
    }

    public float getWorldScaleX() {
        return (float)Math.sqrt(this.a * this.a + this.c * this.c);
    }

    public float getWorldScaleY() {
        return (float)Math.sqrt(this.b * this.b + this.d * this.d);
    }

    public Matrix3 getWorldTransform(Matrix3 var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("worldTransform cannot be null.");
        } else {
            float[] var2 = var1.val;
            var2[0] = this.a;
            var2[3] = this.b;
            var2[1] = this.c;
            var2[4] = this.d;
            var2[6] = this.worldX;
            var2[7] = this.worldY;
            var2[2] = 0.0F;
            var2[5] = 0.0F;
            var2[8] = 1.0F;
            return var1;
        }
    }

    public Vector2 worldToLocal(Vector2 var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("world cannot be null.");
        } else {
            float var2 = this.a * this.d - this.b * this.c;
            float var3 = var1.x - this.worldX;
            float var4 = var1.y - this.worldY;
            var1.x = (var3 * this.d - var4 * this.b) / var2;
            var1.y = (var4 * this.a - var3 * this.c) / var2;
            return var1;
        }
    }

    public Vector2 localToWorld(Vector2 var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("local cannot be null.");
        } else {
            float var2 = var1.x;
            float var3 = var1.y;
            var1.x = var2 * this.a + var3 * this.b + this.worldX;
            var1.y = var2 * this.c + var3 * this.d + this.worldY;
            return var1;
        }
    }

    public Vector2 worldToParent(Vector2 var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("world cannot be null.");
        } else {
            return this.parent == null ? var1 : this.parent.worldToLocal(var1);
        }
    }

    public Vector2 parentToWorld(Vector2 var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("world cannot be null.");
        } else {
            return this.parent == null ? var1 : this.parent.localToWorld(var1);
        }
    }

    public float worldToLocalRotation(float var1) {
        var1 *= (float) (Math.PI / 180.0);
        float var2 = SpineUtils.sin(var1);
        float var3 = SpineUtils.cos(var1);
        return SpineUtils.atan2Deg(this.a * var2 - this.c * var3, this.d * var3 - this.b * var2) + this.rotation - this.shearX;
    }

    public float localToWorldRotation(float var1) {
        var1 = (var1 - this.rotation - this.shearX) * (float) (Math.PI / 180.0);
        float var2 = SpineUtils.sin(var1);
        float var3 = SpineUtils.cos(var1);
        return SpineUtils.atan2Deg(var3 * this.c + var2 * this.d, var3 * this.a + var2 * this.b);
    }

    public void rotateWorld(float var1) {
        var1 *= (float) (Math.PI / 180.0);
        float var2 = SpineUtils.sin(var1);
        float var3 = SpineUtils.cos(var1);
        float var4 = this.a;
        float var5 = this.b;
        this.a = var3 * var4 - var2 * this.c;
        this.b = var3 * var5 - var2 * this.d;
        this.c = var2 * var4 + var3 * this.c;
        this.d = var2 * var5 + var3 * this.d;
    }

    @Override
    public String toString() {
        return this.data.name;
    }
}
