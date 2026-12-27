package s2regents.spine42;

import com.badlogic.gdx.utils.Array;

public class SkeletonData {
    String name;
    final Array<BoneData> bones = new Array<>();
    final Array<SlotData> slots = new Array<>();
    final Array<Skin> skins = new Array<>();
    Skin defaultSkin;
    final Array<EventData> events = new Array<>();
    final Array<Animation> animations = new Array<>();
    final Array<IkConstraintData> ikConstraints = new Array<>();
    final Array<TransformConstraintData> transformConstraints = new Array<>();
    final Array<PathConstraintData> pathConstraints = new Array<>();
    final Array<PhysicsConstraintData> physicsConstraints = new Array<>();
    float x;
    float y;
    float width;
    float height;
    float referenceScale = 100.0F;
    String version;
    String hash;
    float fps = 30.0F;
    String imagesPath;
    String audioPath;

    public Array<BoneData> getBones() {
        return this.bones;
    }

    public BoneData findBone(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("boneName cannot be null.");
        } else {
            Object[] var2 = this.bones.items;
            int var3 = 0;

            for (int var4 = this.bones.size; var3 < var4; var3++) {
                BoneData var5 = (BoneData)var2[var3];
                if (var5.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public Array<SlotData> getSlots() {
        return this.slots;
    }

    public SlotData findSlot(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("slotName cannot be null.");
        } else {
            Object[] var2 = this.slots.items;
            int var3 = 0;

            for (int var4 = this.slots.size; var3 < var4; var3++) {
                SlotData var5 = (SlotData)var2[var3];
                if (var5.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public Skin getDefaultSkin() {
        return this.defaultSkin;
    }

    public void setDefaultSkin(Skin var1) {
        this.defaultSkin = var1;
    }

    public Skin findSkin(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("skinName cannot be null.");
        } else {
            for (Skin var3 : this.skins) {
                if (var3.name.equals(var1)) {
                    return var3;
                }
            }

            return null;
        }
    }

    public Array<Skin> getSkins() {
        return this.skins;
    }

    public EventData findEvent(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("eventDataName cannot be null.");
        } else {
            for (EventData var3 : this.events) {
                if (var3.name.equals(var1)) {
                    return var3;
                }
            }

            return null;
        }
    }

    public Array<EventData> getEvents() {
        return this.events;
    }

    public Array<Animation> getAnimations() {
        return this.animations;
    }

    public Animation findAnimation(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("animationName cannot be null.");
        } else {
            Object[] var2 = this.animations.items;
            int var3 = 0;

            for (int var4 = this.animations.size; var3 < var4; var3++) {
                Animation var5 = (Animation)var2[var3];
                if (var5.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public Array<IkConstraintData> getIkConstraints() {
        return this.ikConstraints;
    }

    public IkConstraintData findIkConstraint(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("constraintName cannot be null.");
        } else {
            Object[] var2 = this.ikConstraints.items;
            int var3 = 0;

            for (int var4 = this.ikConstraints.size; var3 < var4; var3++) {
                IkConstraintData var5 = (IkConstraintData)var2[var3];
                if (var5.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public Array<TransformConstraintData> getTransformConstraints() {
        return this.transformConstraints;
    }

    public TransformConstraintData findTransformConstraint(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("constraintName cannot be null.");
        } else {
            Object[] var2 = this.transformConstraints.items;
            int var3 = 0;

            for (int var4 = this.transformConstraints.size; var3 < var4; var3++) {
                TransformConstraintData var5 = (TransformConstraintData)var2[var3];
                if (var5.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public Array<PathConstraintData> getPathConstraints() {
        return this.pathConstraints;
    }

    public PathConstraintData findPathConstraint(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("constraintName cannot be null.");
        } else {
            Object[] var2 = this.pathConstraints.items;
            int var3 = 0;

            for (int var4 = this.pathConstraints.size; var3 < var4; var3++) {
                PathConstraintData var5 = (PathConstraintData)var2[var3];
                if (var5.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public Array<PhysicsConstraintData> getPhysicsConstraints() {
        return this.physicsConstraints;
    }

    public PhysicsConstraintData findPhysicsConstraint(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("constraintName cannot be null.");
        } else {
            Object[] var2 = this.physicsConstraints.items;
            int var3 = 0;

            for (int var4 = this.physicsConstraints.size; var3 < var4; var3++) {
                PhysicsConstraintData var5 = (PhysicsConstraintData)var2[var3];
                if (var5.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public String getName() {
        return this.name;
    }

    public void setName(String var1) {
        this.name = var1;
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

    public float getWidth() {
        return this.width;
    }

    public void setWidth(float var1) {
        this.width = var1;
    }

    public float getHeight() {
        return this.height;
    }

    public void setHeight(float var1) {
        this.height = var1;
    }

    public float getReferenceScale() {
        return this.referenceScale;
    }

    public void setReferenceScale(float var1) {
        this.referenceScale = var1;
    }

    public String getVersion() {
        return this.version;
    }

    public void setVersion(String var1) {
        this.version = var1;
    }

    public String getHash() {
        return this.hash;
    }

    public void setHash(String var1) {
        this.hash = var1;
    }

    public String getImagesPath() {
        return this.imagesPath;
    }

    public void setImagesPath(String var1) {
        this.imagesPath = var1;
    }

    public String getAudioPath() {
        return this.audioPath;
    }

    public void setAudioPath(String var1) {
        this.audioPath = var1;
    }

    public float getFps() {
        return this.fps;
    }

    public void setFps(float var1) {
        this.fps = var1;
    }

    @Override
    public String toString() {
        return this.name != null ? this.name : super.toString();
    }
}
