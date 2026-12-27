package s2regents.spine42;

import com.badlogic.gdx.utils.Array;

public class IkConstraintData extends ConstraintData {
    final Array<BoneData> bones = new Array<>();
    BoneData target;
    int bendDirection;
    boolean compress;
    boolean stretch;
    boolean uniform;
    float mix;
    float softness;

    public IkConstraintData(String var1) {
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

    public boolean getUniform() {
        return this.uniform;
    }

    public void setUniform(boolean var1) {
        this.uniform = var1;
    }
}
