package s2regents.spine42;

import com.badlogic.gdx.utils.Array;

public class PathConstraintData extends ConstraintData {
    final Array<BoneData> bones = new Array<>();
    SlotData target;
    PathConstraintData.PositionMode positionMode;
    PathConstraintData.SpacingMode spacingMode;
    PathConstraintData.RotateMode rotateMode;
    float offsetRotation;
    float position;
    float spacing;
    float mixRotate;
    float mixX;
    float mixY;

    public PathConstraintData(String var1) {
        super(var1);
    }

    public Array<BoneData> getBones() {
        return this.bones;
    }

    public SlotData getTarget() {
        return this.target;
    }

    public void setTarget(SlotData var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("target cannot be null.");
        } else {
            this.target = var1;
        }
    }

    public PathConstraintData.PositionMode getPositionMode() {
        return this.positionMode;
    }

    public void setPositionMode(PathConstraintData.PositionMode var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("positionMode cannot be null.");
        } else {
            this.positionMode = var1;
        }
    }

    public PathConstraintData.SpacingMode getSpacingMode() {
        return this.spacingMode;
    }

    public void setSpacingMode(PathConstraintData.SpacingMode var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("spacingMode cannot be null.");
        } else {
            this.spacingMode = var1;
        }
    }

    public PathConstraintData.RotateMode getRotateMode() {
        return this.rotateMode;
    }

    public void setRotateMode(PathConstraintData.RotateMode var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("rotateMode cannot be null.");
        } else {
            this.rotateMode = var1;
        }
    }

    public float getOffsetRotation() {
        return this.offsetRotation;
    }

    public void setOffsetRotation(float var1) {
        this.offsetRotation = var1;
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

    public static enum PositionMode {
        fixed,
        percent;

        public static final PathConstraintData.PositionMode[] values = values();
    }

    public static enum RotateMode {
        tangent,
        chain,
        chainScale;

        public static final PathConstraintData.RotateMode[] values = values();
    }

    public static enum SpacingMode {
        length,
        fixed,
        percent,
        proportional;

        public static final PathConstraintData.SpacingMode[] values = values();
    }
}
