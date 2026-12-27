package s2regents.spine42;

import com.badlogic.gdx.utils.Array;

public class TransformConstraintData extends ConstraintData {
    final Array<BoneData> bones = new Array<>();
    BoneData target;
    float mixRotate;
    float mixX;
    float mixY;
    float mixScaleX;
    float mixScaleY;
    float mixShearY;
    float offsetRotation;
    float offsetX;
    float offsetY;
    float offsetScaleX;
    float offsetScaleY;
    float offsetShearY;
    boolean relative;
    boolean local;

    public TransformConstraintData(String var1) {
        super(var1);
    }

    public Array<BoneData> getBones() {
        return this.bones;
    }

    public BoneData getTarget() {
        return this.target;
    }

    public void setTarget(BoneData var1) {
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

    public float getOffsetRotation() {
        return this.offsetRotation;
    }

    public void setOffsetRotation(float var1) {
        this.offsetRotation = var1;
    }

    public float getOffsetX() {
        return this.offsetX;
    }

    public void setOffsetX(float var1) {
        this.offsetX = var1;
    }

    public float getOffsetY() {
        return this.offsetY;
    }

    public void setOffsetY(float var1) {
        this.offsetY = var1;
    }

    public float getOffsetScaleX() {
        return this.offsetScaleX;
    }

    public void setOffsetScaleX(float var1) {
        this.offsetScaleX = var1;
    }

    public float getOffsetScaleY() {
        return this.offsetScaleY;
    }

    public void setOffsetScaleY(float var1) {
        this.offsetScaleY = var1;
    }

    public float getOffsetShearY() {
        return this.offsetShearY;
    }

    public void setOffsetShearY(float var1) {
        this.offsetShearY = var1;
    }

    public boolean getRelative() {
        return this.relative;
    }

    public void setRelative(boolean var1) {
        this.relative = var1;
    }

    public boolean getLocal() {
        return this.local;
    }

    public void setLocal(boolean var1) {
        this.local = var1;
    }
}
