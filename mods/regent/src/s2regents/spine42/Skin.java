package s2regents.spine42;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.OrderedSet;
import s2regents.spine42.attachments.Attachment;
import s2regents.spine42.attachments.MeshAttachment;

public class Skin {
    final String name;
    final OrderedSet<Skin.SkinEntry> attachments = new OrderedSet<>();
    final Array<BoneData> bones = new Array<>(0);
    final Array<ConstraintData> constraints = new Array<>(0);
    private final Skin.SkinEntry lookup = new Skin.SkinEntry(0, "", null);
    private final ObjectMap<String, Skin.SkinEntry> index = new ObjectMap<>();
    final Color color = new Color(0.99607843F, 0.61960787F, 0.30980393F, 1.0F);

    private static String key(int var0, String var1) {
        return var0 + "|" + var1;
    }

    public Skin(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("name cannot be null.");
        } else {
            this.name = var1;
            this.attachments.orderedItems().ordered = false;
        }
    }

    public void setAttachment(int var1, String var2, Attachment var3) {
        if (var3 == null) {
            throw new IllegalArgumentException("attachment cannot be null.");
        } else {
            Skin.SkinEntry var4 = new Skin.SkinEntry(var1, var2, var3);
            Skin.SkinEntry var5 = this.index.get(key(var1, var2));
            if (var5 != null) {
                var5.attachment = var3;
            } else {
                this.attachments.add(var4);
                this.index.put(key(var1, var2), var4);
            }
        }
    }

    public void addSkin(Skin var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("skin cannot be null.");
        } else {
            for (BoneData var3 : var1.bones) {
                if (!this.bones.contains(var3, true)) {
                    this.bones.add(var3);
                }
            }

            for (ConstraintData var6 : var1.constraints) {
                if (!this.constraints.contains(var6, true)) {
                    this.constraints.add(var6);
                }
            }

            for (Skin.SkinEntry var7 : var1.attachments.orderedItems()) {
                this.setAttachment(var7.slotIndex, var7.name, var7.attachment);
            }
        }
    }

    public void copySkin(Skin var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("skin cannot be null.");
        } else {
            for (BoneData var3 : var1.bones) {
                if (!this.bones.contains(var3, true)) {
                    this.bones.add(var3);
                }
            }

            for (ConstraintData var6 : var1.constraints) {
                if (!this.constraints.contains(var6, true)) {
                    this.constraints.add(var6);
                }
            }

            for (Skin.SkinEntry var7 : var1.attachments.orderedItems()) {
                if (var7.attachment instanceof MeshAttachment) {
                    this.setAttachment(var7.slotIndex, var7.name, ((MeshAttachment)var7.attachment).newLinkedMesh());
                } else {
                    this.setAttachment(var7.slotIndex, var7.name, var7.attachment != null ? var7.attachment.copy() : null);
                }
            }
        }
    }

    public Attachment getAttachment(int var1, String var2) {
        this.lookup.set(var1, var2);
        Skin.SkinEntry var3 = this.index.get(key(var1, var2));
        return var3 != null ? var3.attachment : null;
    }

    public void removeAttachment(int var1, String var2) {
        Skin.SkinEntry var3 = this.index.remove(key(var1, var2));
        if (var3 != null) {
            this.attachments.remove(var3);
        }
    }

    public Array<Skin.SkinEntry> getAttachments() {
        return this.attachments.orderedItems();
    }

    public void getAttachments(int var1, Array<Skin.SkinEntry> var2) {
        if (var1 < 0) {
            throw new IllegalArgumentException("slotIndex must be >= 0.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("attachments cannot be null.");
        } else {
            for (Skin.SkinEntry var4 : this.attachments.orderedItems()) {
                if (var4.slotIndex == var1) {
                    var2.add(var4);
                }
            }
        }
    }

    public void clear() {
        this.attachments.clear(1024);
        this.bones.clear();
        this.constraints.clear();
    }

    public Array<BoneData> getBones() {
        return this.bones;
    }

    public Array<ConstraintData> getConstraints() {
        return this.constraints;
    }

    public String getName() {
        return this.name;
    }

    public Color getColor() {
        return this.color;
    }

    @Override
    public String toString() {
        return this.name;
    }

    void attachAll(Skeleton var1, Skin var2) {
        Object[] var3 = var1.slots.items;

        for (Skin.SkinEntry var5 : var2.attachments.orderedItems()) {
            int var6 = var5.slotIndex;
            Slot var7 = (Slot)var3[var6];
            if (var7.attachment == var5.attachment) {
                Attachment var8 = this.getAttachment(var6, var5.name);
                if (var8 != null) {
                    var7.setAttachment(var8);
                }
            }
        }
    }

    public static class SkinEntry {
        int slotIndex;
        String name;
        Attachment attachment;
        private int hashCode;

        SkinEntry(int var1, String var2, Attachment var3) {
            this.set(var1, var2);
            this.attachment = var3;
        }

        void set(int var1, String var2) {
            if (var1 < 0) {
                throw new IllegalArgumentException("slotIndex must be >= 0.");
            } else if (var2 == null) {
                throw new IllegalArgumentException("name cannot be null.");
            } else {
                this.slotIndex = var1;
                this.name = var2;
                this.hashCode = var2.hashCode() + var1 * 37;
            }
        }

        public int getSlotIndex() {
            return this.slotIndex;
        }

        public String getName() {
            return this.name;
        }

        public Attachment getAttachment() {
            return this.attachment;
        }

        @Override
        public int hashCode() {
            return this.hashCode;
        }

        @Override
        public boolean equals(Object var1) {
            if (var1 == null) {
                return false;
            } else {
                Skin.SkinEntry var2 = (Skin.SkinEntry)var1;
                return this.slotIndex != var2.slotIndex ? false : this.name.equals(var2.name);
            }
        }

        @Override
        public String toString() {
            return this.slotIndex + ":" + this.name;
        }
    }
}
