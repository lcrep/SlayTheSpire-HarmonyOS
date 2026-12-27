package s2regents.spine42;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.FloatArray;
import s2regents.spine42.attachments.Attachment;
import s2regents.spine42.attachments.ClippingAttachment;
import s2regents.spine42.attachments.MeshAttachment;
import s2regents.spine42.attachments.PathAttachment;
import s2regents.spine42.attachments.RegionAttachment;
import s2regents.spine42.utils.SkeletonClipping;
import s2regents.spine42.utils.SpineUtils;

public class Skeleton {
    private static final short[] quadTriangles = new short[]{0, 1, 2, 2, 3, 0};
    final SkeletonData data;
    final Array<Bone> bones;
    final Array<Slot> slots;
    Array<Slot> drawOrder;
    final Array<IkConstraint> ikConstraints;
    final Array<TransformConstraint> transformConstraints;
    final Array<PathConstraint> pathConstraints;
    final Array<PhysicsConstraint> physicsConstraints;
    final Array<Updatable> updateCache = new Array<>();
    Skin skin;
    final Color color;
    float x;
    float y;
    float scaleX = 1.0F;
    float scaleY = 1.0F;
    float time;

    public Skeleton(SkeletonData var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("data cannot be null.");
        } else {
            this.data = var1;
            this.bones = new Array<>(var1.bones.size);
            Object[] var2 = this.bones.items;

            for (BoneData var4 : var1.bones) {
                Bone var5;
                if (var4.parent == null) {
                    var5 = new Bone(var4, this, null);
                } else {
                    Bone var6 = (Bone)var2[var4.parent.index];
                    var5 = new Bone(var4, this, var6);
                    var6.children.add(var5);
                }

                this.bones.add(var5);
            }

            this.slots = new Array<>(var1.slots.size);
            this.drawOrder = new Array<>(var1.slots.size);

            for (SlotData var12 : var1.slots) {
                Bone var17 = (Bone)var2[var12.boneData.index];
                Slot var18 = new Slot(var12, var17);
                this.slots.add(var18);
                this.drawOrder.add(var18);
            }

            this.ikConstraints = new Array<>(var1.ikConstraints.size);

            for (IkConstraintData var13 : var1.ikConstraints) {
                this.ikConstraints.add(new IkConstraint(var13, this));
            }

            this.transformConstraints = new Array<>(var1.transformConstraints.size);

            for (TransformConstraintData var14 : var1.transformConstraints) {
                this.transformConstraints.add(new TransformConstraint(var14, this));
            }

            this.pathConstraints = new Array<>(var1.pathConstraints.size);

            for (PathConstraintData var15 : var1.pathConstraints) {
                this.pathConstraints.add(new PathConstraint(var15, this));
            }

            this.physicsConstraints = new Array<>(var1.physicsConstraints.size);

            for (PhysicsConstraintData var16 : var1.physicsConstraints) {
                this.physicsConstraints.add(new PhysicsConstraint(var16, this));
            }

            this.color = new Color(1.0F, 1.0F, 1.0F, 1.0F);
            this.updateCache();
        }
    }

    public Skeleton(Skeleton var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("skeleton cannot be null.");
        } else {
            this.data = var1.data;
            this.bones = new Array<>(var1.bones.size);

            for (Bone var3 : var1.bones) {
                Bone var4;
                if (var3.parent == null) {
                    var4 = new Bone(var3, this, null);
                } else {
                    Bone var5 = this.bones.get(var3.parent.data.index);
                    var4 = new Bone(var3, this, var5);
                    var5.children.add(var4);
                }

                this.bones.add(var4);
            }

            this.slots = new Array<>(var1.slots.size);

            for (Slot var12 : var1.slots) {
                Bone var18 = this.bones.get(var12.bone.data.index);
                this.slots.add(new Slot(var12, var18));
            }

            this.drawOrder = new Array<>(this.slots.size);

            for (Slot var13 : var1.drawOrder) {
                this.drawOrder.add(this.slots.get(var13.data.index));
            }

            this.ikConstraints = new Array<>(var1.ikConstraints.size);

            for (IkConstraint var14 : var1.ikConstraints) {
                this.ikConstraints.add(new IkConstraint(var14, var1));
            }

            this.transformConstraints = new Array<>(var1.transformConstraints.size);

            for (TransformConstraint var15 : var1.transformConstraints) {
                this.transformConstraints.add(new TransformConstraint(var15, var1));
            }

            this.pathConstraints = new Array<>(var1.pathConstraints.size);

            for (PathConstraint var16 : var1.pathConstraints) {
                this.pathConstraints.add(new PathConstraint(var16, var1));
            }

            this.physicsConstraints = new Array<>(var1.physicsConstraints.size);

            for (PhysicsConstraint var17 : var1.physicsConstraints) {
                this.physicsConstraints.add(new PhysicsConstraint(var17, var1));
            }

            this.skin = var1.skin;
            this.color = new Color(var1.color);
            this.x = var1.x;
            this.y = var1.y;
            this.scaleX = var1.scaleX;
            this.scaleY = var1.scaleY;
            this.time = var1.time;
            this.updateCache();
        }
    }

    public void updateCache() {
        Array var1 = this.updateCache;
        var1.clear();
        int var2 = this.bones.size;
        Object[] var3 = this.bones.items;

        for (int var4 = 0; var4 < var2; var4++) {
            Bone var5 = (Bone)var3[var4];
            var5.sorted = var5.data.skinRequired;
            var5.active = !var5.sorted;
        }

        if (this.skin != null) {
            Object[] var16 = this.skin.bones.items;
            int var18 = 0;

            for (int var6 = this.skin.bones.size; var18 < var6; var18++) {
                Bone var7 = (Bone)var3[((BoneData)var16[var18]).index];

                do {
                    var7.sorted = false;
                    var7.active = true;
                    var7 = var7.parent;
                } while (var7 != null);
            }
        }

        int var17 = this.ikConstraints.size;
        int var19 = this.transformConstraints.size;
        int var20 = this.pathConstraints.size;
        int var21 = this.physicsConstraints.size;
        Object[] var8 = this.ikConstraints.items;
        Object[] var9 = this.transformConstraints.items;
        Object[] var10 = this.pathConstraints.items;
        Object[] var11 = this.physicsConstraints.items;
        int var12 = var17 + var19 + var20 + var21;

        label79:
        for (int var13 = 0; var13 < var12; var13++) {
            for (int var14 = 0; var14 < var17; var14++) {
                IkConstraint var15 = (IkConstraint)var8[var14];
                if (var15.data.order == var13) {
                    this.sortIkConstraint(var15);
                    continue label79;
                }
            }

            for (int var23 = 0; var23 < var19; var23++) {
                TransformConstraint var26 = (TransformConstraint)var9[var23];
                if (var26.data.order == var13) {
                    this.sortTransformConstraint(var26);
                    continue label79;
                }
            }

            for (int var24 = 0; var24 < var20; var24++) {
                PathConstraint var27 = (PathConstraint)var10[var24];
                if (var27.data.order == var13) {
                    this.sortPathConstraint(var27);
                    continue label79;
                }
            }

            for (int var25 = 0; var25 < var21; var25++) {
                PhysicsConstraint var28 = (PhysicsConstraint)var11[var25];
                if (var28.data.order == var13) {
                    this.sortPhysicsConstraint(var28);
                    break;
                }
            }
        }

        for (int var22 = 0; var22 < var2; var22++) {
            this.sortBone((Bone)var3[var22]);
        }
    }

    private void sortIkConstraint(IkConstraint var1) {
        var1.active = var1.target.active && (!var1.data.skinRequired || this.skin != null && this.skin.constraints.contains(var1.data, true));
        if (var1.active) {
            Bone var2 = var1.target;
            this.sortBone(var2);
            Array var3 = var1.bones;
            Bone var4 = (Bone)var3.first();
            this.sortBone(var4);
            if (var3.size == 1) {
                this.updateCache.add(var1);
                this.sortReset(var4.children);
            } else {
                Bone var5 = (Bone)var3.peek();
                this.sortBone(var5);
                this.updateCache.add(var1);
                this.sortReset(var4.children);
                var5.sorted = true;
            }
        }
    }

    private void sortTransformConstraint(TransformConstraint var1) {
        var1.active = var1.target.active && (!var1.data.skinRequired || this.skin != null && this.skin.constraints.contains(var1.data, true));
        if (var1.active) {
            this.sortBone(var1.target);
            Object[] var2 = var1.bones.items;
            int var3 = var1.bones.size;
            if (var1.data.local) {
                for (int var6 = 0; var6 < var3; var6++) {
                    Bone var5 = (Bone)var2[var6];
                    this.sortBone(var5.parent);
                    this.sortBone(var5);
                }
            } else {
                for (int var4 = 0; var4 < var3; var4++) {
                    this.sortBone((Bone)var2[var4]);
                }
            }

            this.updateCache.add(var1);

            for (int var7 = 0; var7 < var3; var7++) {
                this.sortReset(((Bone)var2[var7]).children);
            }

            for (int var8 = 0; var8 < var3; var8++) {
                ((Bone)var2[var8]).sorted = true;
            }
        }
    }

    private void sortPathConstraint(PathConstraint var1) {
        var1.active = var1.target.bone.active && (!var1.data.skinRequired || this.skin != null && this.skin.constraints.contains(var1.data, true));
        if (var1.active) {
            Slot var2 = var1.target;
            int var3 = var2.getData().index;
            Bone var4 = var2.bone;
            if (this.skin != null) {
                this.sortPathConstraintAttachment(this.skin, var3, var4);
            }

            if (this.data.defaultSkin != null && this.data.defaultSkin != this.skin) {
                this.sortPathConstraintAttachment(this.data.defaultSkin, var3, var4);
            }

            Attachment var5 = var2.attachment;
            if (var5 instanceof PathAttachment) {
                this.sortPathConstraintAttachment(var5, var4);
            }

            Object[] var6 = var1.bones.items;
            int var7 = var1.bones.size;

            for (int var8 = 0; var8 < var7; var8++) {
                this.sortBone((Bone)var6[var8]);
            }

            this.updateCache.add(var1);

            for (int var9 = 0; var9 < var7; var9++) {
                this.sortReset(((Bone)var6[var9]).children);
            }

            for (int var10 = 0; var10 < var7; var10++) {
                ((Bone)var6[var10]).sorted = true;
            }
        }
    }

    private void sortPathConstraintAttachment(Skin var1, int var2, Bone var3) {
        Object[] var4 = var1.attachments.orderedItems().items;
        int var5 = 0;

        for (int var6 = var1.attachments.size; var5 < var6; var5++) {
            Skin.SkinEntry var7 = (Skin.SkinEntry)var4[var5];
            if (var7.slotIndex == var2) {
                this.sortPathConstraintAttachment(var7.attachment, var3);
            }
        }
    }

    private void sortPathConstraintAttachment(Attachment var1, Bone var2) {
        if (var1 instanceof PathAttachment) {
            int[] var3 = ((PathAttachment)var1).getBones();
            if (var3 == null) {
                this.sortBone(var2);
            } else {
                Object[] var4 = this.bones.items;
                int var5 = 0;
                int var6 = var3.length;

                while (var5 < var6) {
                    int var7 = var3[var5++];
                    var7 += var5;

                    while (var5 < var7) {
                        this.sortBone((Bone)var4[var3[var5++]]);
                    }
                }
            }
        }
    }

    private void sortPhysicsConstraint(PhysicsConstraint var1) {
        Bone var2 = var1.bone;
        var1.active = var2.active && (!var1.data.skinRequired || this.skin != null && this.skin.constraints.contains(var1.data, true));
        if (var1.active) {
            this.sortBone(var2);
            this.updateCache.add(var1);
            this.sortReset(var2.children);
            var2.sorted = true;
        }
    }

    private void sortBone(Bone var1) {
        if (!var1.sorted) {
            Bone var2 = var1.parent;
            if (var2 != null) {
                this.sortBone(var2);
            }

            var1.sorted = true;
            this.updateCache.add(var1);
        }
    }

    private void sortReset(Array<Bone> var1) {
        Object[] var2 = var1.items;
        int var3 = 0;

        for (int var4 = var1.size; var3 < var4; var3++) {
            Bone var5 = (Bone)var2[var3];
            if (var5.active) {
                if (var5.sorted) {
                    this.sortReset(var5.children);
                }

                var5.sorted = false;
            }
        }
    }

    public void updateWorldTransform(Skeleton.Physics var1) {
        Object[] var2 = this.bones.items;
        int var3 = 0;

        for (int var4 = this.bones.size; var3 < var4; var3++) {
            Bone var5 = (Bone)var2[var3];
            var5.ax = var5.x;
            var5.ay = var5.y;
            var5.arotation = var5.rotation;
            var5.ascaleX = var5.scaleX;
            var5.ascaleY = var5.scaleY;
            var5.ashearX = var5.shearX;
            var5.ashearY = var5.shearY;
        }

        Object[] var7 = this.updateCache.items;
        int var8 = 0;

        for (int var6 = this.updateCache.size; var8 < var6; var8++) {
            ((Updatable)var7[var8]).update(var1);
        }
    }

    public void updateWorldTransform(Skeleton.Physics var1, Bone var2) {
        if (var2 == null) {
            throw new IllegalArgumentException("parent cannot be null.");
        } else {
            Object[] var3 = this.bones.items;
            int var4 = 1;

            for (int var5 = this.bones.size; var4 < var5; var4++) {
                Bone var6 = (Bone)var3[var4];
                var6.ax = var6.x;
                var6.ay = var6.y;
                var6.arotation = var6.rotation;
                var6.ascaleX = var6.scaleX;
                var6.ascaleY = var6.scaleY;
                var6.ashearX = var6.shearX;
                var6.ashearY = var6.shearY;
            }

            Bone var20 = this.getRootBone();
            float var21 = var2.a;
            float var7 = var2.b;
            float var8 = var2.c;
            float var9 = var2.d;
            var20.worldX = var21 * this.x + var7 * this.y + var2.worldX;
            var20.worldY = var8 * this.x + var9 * this.y + var2.worldY;
            float var10 = (var20.rotation + var20.shearX) * (float) (Math.PI / 180.0);
            float var11 = (var20.rotation + 90.0F + var20.shearY) * (float) (Math.PI / 180.0);
            float var12 = SpineUtils.cos(var10) * var20.scaleX;
            float var13 = SpineUtils.cos(var11) * var20.scaleY;
            float var14 = SpineUtils.sin(var10) * var20.scaleX;
            float var15 = SpineUtils.sin(var11) * var20.scaleY;
            var20.a = (var21 * var12 + var7 * var14) * this.scaleX;
            var20.b = (var21 * var13 + var7 * var15) * this.scaleX;
            var20.c = (var8 * var12 + var9 * var14) * this.scaleY;
            var20.d = (var8 * var13 + var9 * var15) * this.scaleY;
            Object[] var16 = this.updateCache.items;
            int var17 = 0;

            for (int var18 = this.updateCache.size; var17 < var18; var17++) {
                Updatable var19 = (Updatable)var16[var17];
                if (var19 != var20) {
                    var19.update(var1);
                }
            }
        }
    }

    public void setToSetupPose() {
        this.setBonesToSetupPose();
        this.setSlotsToSetupPose();
    }

    public void setBonesToSetupPose() {
        Object[] var1 = this.bones.items;
        int var2 = 0;

        for (int var3 = this.bones.size; var2 < var3; var2++) {
            ((Bone)var1[var2]).setToSetupPose();
        }

        Object[] var12 = this.ikConstraints.items;
        int var4 = 0;

        for (int var5 = this.ikConstraints.size; var4 < var5; var4++) {
            ((IkConstraint)var12[var4]).setToSetupPose();
        }

        Object[] var13 = this.transformConstraints.items;
        int var6 = 0;

        for (int var7 = this.transformConstraints.size; var6 < var7; var6++) {
            ((TransformConstraint)var13[var6]).setToSetupPose();
        }

        Object[] var14 = this.pathConstraints.items;
        int var8 = 0;

        for (int var9 = this.pathConstraints.size; var8 < var9; var8++) {
            ((PathConstraint)var14[var8]).setToSetupPose();
        }

        Object[] var15 = this.physicsConstraints.items;
        int var10 = 0;

        for (int var11 = this.physicsConstraints.size; var10 < var11; var10++) {
            ((PhysicsConstraint)var15[var10]).setToSetupPose();
        }
    }

    public void setSlotsToSetupPose() {
        Object[] var1 = this.slots.items;
        int var2 = this.slots.size;
        SpineUtils.arraycopy(var1, 0, this.drawOrder.items, 0, var2);

        for (int var3 = 0; var3 < var2; var3++) {
            ((Slot)var1[var3]).setToSetupPose();
        }
    }

    public SkeletonData getData() {
        return this.data;
    }

    public Array<Bone> getBones() {
        return this.bones;
    }

    public Array<Updatable> getUpdateCache() {
        return this.updateCache;
    }

    public Bone getRootBone() {
        return this.bones.size == 0 ? null : this.bones.first();
    }

    public Bone findBone(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("boneName cannot be null.");
        } else {
            Object[] var2 = this.bones.items;
            int var3 = 0;

            for (int var4 = this.bones.size; var3 < var4; var3++) {
                Bone var5 = (Bone)var2[var3];
                if (var5.data.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public Array<Slot> getSlots() {
        return this.slots;
    }

    public Slot findSlot(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("slotName cannot be null.");
        } else {
            Object[] var2 = this.slots.items;
            int var3 = 0;

            for (int var4 = this.slots.size; var3 < var4; var3++) {
                Slot var5 = (Slot)var2[var3];
                if (var5.data.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public Array<Slot> getDrawOrder() {
        return this.drawOrder;
    }

    public void setDrawOrder(Array<Slot> var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("drawOrder cannot be null.");
        } else {
            this.drawOrder = var1;
        }
    }

    public Skin getSkin() {
        return this.skin;
    }

    public void setSkin(String var1) {
        Skin var2 = this.data.findSkin(var1);
        if (var2 == null) {
            throw new IllegalArgumentException("Skin not found: " + var1);
        } else {
            this.setSkin(var2);
        }
    }

    public void setSkin(Skin var1) {
        if (var1 != this.skin) {
            if (var1 != null) {
                if (this.skin != null) {
                    var1.attachAll(this, this.skin);
                } else {
                    Object[] var2 = this.slots.items;
                    int var3 = 0;

                    for (int var4 = this.slots.size; var3 < var4; var3++) {
                        Slot var5 = (Slot)var2[var3];
                        String var6 = var5.data.attachmentName;
                        if (var6 != null) {
                            Attachment var7 = var1.getAttachment(var3, var6);
                            if (var7 != null) {
                                var5.setAttachment(var7);
                            }
                        }
                    }
                }
            }

            this.skin = var1;
            this.updateCache();
        }
    }

    public Attachment getAttachment(String var1, String var2) {
        SlotData var3 = this.data.findSlot(var1);
        if (var3 == null) {
            throw new IllegalArgumentException("Slot not found: " + var1);
        } else {
            return this.getAttachment(var3.getIndex(), var2);
        }
    }

    public Attachment getAttachment(int var1, String var2) {
        if (var2 == null) {
            throw new IllegalArgumentException("attachmentName cannot be null.");
        } else {
            if (this.skin != null) {
                Attachment var3 = this.skin.getAttachment(var1, var2);
                if (var3 != null) {
                    return var3;
                }
            }

            return this.data.defaultSkin != null ? this.data.defaultSkin.getAttachment(var1, var2) : null;
        }
    }

    public void setAttachment(String var1, String var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("slotName cannot be null.");
        } else {
            Slot var3 = this.findSlot(var1);
            if (var3 == null) {
                throw new IllegalArgumentException("Slot not found: " + var1);
            } else {
                Attachment var4 = null;
                if (var2 != null) {
                    var4 = this.getAttachment(var3.data.index, var2);
                    if (var4 == null) {
                        throw new IllegalArgumentException("Attachment not found: " + var2 + ", for slot: " + var1);
                    }
                }

                var3.setAttachment(var4);
            }
        }
    }

    public Array<IkConstraint> getIkConstraints() {
        return this.ikConstraints;
    }

    public IkConstraint findIkConstraint(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("constraintName cannot be null.");
        } else {
            Object[] var2 = this.ikConstraints.items;
            int var3 = 0;

            for (int var4 = this.ikConstraints.size; var3 < var4; var3++) {
                IkConstraint var5 = (IkConstraint)var2[var3];
                if (var5.data.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public Array<TransformConstraint> getTransformConstraints() {
        return this.transformConstraints;
    }

    public TransformConstraint findTransformConstraint(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("constraintName cannot be null.");
        } else {
            Object[] var2 = this.transformConstraints.items;
            int var3 = 0;

            for (int var4 = this.transformConstraints.size; var3 < var4; var3++) {
                TransformConstraint var5 = (TransformConstraint)var2[var3];
                if (var5.data.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public Array<PathConstraint> getPathConstraints() {
        return this.pathConstraints;
    }

    public PathConstraint findPathConstraint(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("constraintName cannot be null.");
        } else {
            Object[] var2 = this.pathConstraints.items;
            int var3 = 0;

            for (int var4 = this.pathConstraints.size; var3 < var4; var3++) {
                PathConstraint var5 = (PathConstraint)var2[var3];
                if (var5.data.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public Array<PhysicsConstraint> getPhysicsConstraints() {
        return this.physicsConstraints;
    }

    public PhysicsConstraint findPhysicsConstraint(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("constraintName cannot be null.");
        } else {
            Object[] var2 = this.physicsConstraints.items;
            int var3 = 0;

            for (int var4 = this.physicsConstraints.size; var3 < var4; var3++) {
                PhysicsConstraint var5 = (PhysicsConstraint)var2[var3];
                if (var5.data.name.equals(var1)) {
                    return var5;
                }
            }

            return null;
        }
    }

    public void getBounds(Vector2 var1, Vector2 var2, FloatArray var3) {
        this.getBounds(var1, var2, var3, null);
    }

    public void getBounds(Vector2 var1, Vector2 var2, FloatArray var3, SkeletonClipping var4) {
        if (var1 == null) {
            throw new IllegalArgumentException("offset cannot be null.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("size cannot be null.");
        } else if (var3 == null) {
            throw new IllegalArgumentException("temp cannot be null.");
        } else {
            Object[] var5 = this.drawOrder.items;
            float var6 = 2.1474836E9F;
            float var7 = 2.1474836E9F;
            float var8 = -2.1474836E9F;
            float var9 = -2.1474836E9F;
            int var10 = 0;

            for (int var11 = this.drawOrder.size; var10 < var11; var10++) {
                Slot var12 = (Slot)var5[var10];
                if (var12.bone.active) {
                    int var13 = 0;
                    float[] var14 = null;
                    short[] var15 = null;
                    Attachment var16 = var12.attachment;
                    if (var16 instanceof RegionAttachment) {
                        RegionAttachment var17 = (RegionAttachment)var16;
                        var13 = 8;
                        var14 = var3.setSize(8);
                        var17.computeWorldVertices(var12, var14, 0, 2);
                        var15 = quadTriangles;
                    } else if (var16 instanceof MeshAttachment) {
                        MeshAttachment var20 = (MeshAttachment)var16;
                        var13 = var20.getWorldVerticesLength();
                        var14 = var3.setSize(var13);
                        var20.computeWorldVertices(var12, 0, var13, var14, 0, 2);
                        var15 = var20.getTriangles();
                    } else if (var16 instanceof ClippingAttachment && var4 != null) {
                        ClippingAttachment var22 = (ClippingAttachment)var16;
                        var4.clipStart(var12, var22);
                        continue;
                    }

                    if (var14 != null) {
                        if (var4 != null && var4.isClipping()) {
                            var4.clipTriangles(var14, var15, var15.length);
                            var14 = var4.getClippedVertices().items;
                            var13 = var4.getClippedVertices().size;
                        }

                        for (int var21 = 0; var21 < var13; var21 += 2) {
                            float var18 = var14[var21];
                            float var19 = var14[var21 + 1];
                            var6 = Math.min(var6, var18);
                            var7 = Math.min(var7, var19);
                            var8 = Math.max(var8, var18);
                            var9 = Math.max(var9, var19);
                        }
                    }

                    if (var4 != null) {
                        var4.clipEnd(var12);
                    }
                }
            }

            if (var4 != null) {
                var4.clipEnd();
            }

            var1.set(var6, var7);
            var2.set(var8 - var6, var9 - var7);
        }
    }

    public Color getColor() {
        return this.color;
    }

    public void setColor(Color var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("color cannot be null.");
        } else {
            this.color.set(var1);
        }
    }

    public void setColor(float var1, float var2, float var3, float var4) {
        this.color.set(var1, var2, var3, var4);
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

    public void physicsTranslate(float var1, float var2) {
        Object[] var3 = this.physicsConstraints.items;
        int var4 = 0;

        for (int var5 = this.physicsConstraints.size; var4 < var5; var4++) {
            ((PhysicsConstraint)var3[var4]).translate(var1, var2);
        }
    }

    public void physicsRotate(float var1, float var2, float var3) {
        Object[] var4 = this.physicsConstraints.items;
        int var5 = 0;

        for (int var6 = this.physicsConstraints.size; var5 < var6; var5++) {
            ((PhysicsConstraint)var4[var5]).rotate(var1, var2, var3);
        }
    }

    public float getTime() {
        return this.time;
    }

    public void setTime(float var1) {
        this.time = var1;
    }

    public void update(float var1) {
        this.time += var1;
    }

    @Override
    public String toString() {
        return this.data.name != null ? this.data.name : super.toString();
    }

    public static enum Physics {
        none,
        reset,
        update,
        pose;
    }
}
