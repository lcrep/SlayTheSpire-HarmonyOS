package s2regents.spine42;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.FloatArray;
import s2regents.spine42.attachments.Attachment;
import s2regents.spine42.attachments.VertexAttachment;

public class Slot {
    final SlotData data;
    final Bone bone;
    Color color = new Color();
    final Color darkColor;
    Attachment attachment;
    int sequenceIndex;
    FloatArray deform = new FloatArray();
    int attachmentState;

    public Slot(SlotData var1, Bone var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("data cannot be null.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("bone cannot be null.");
        } else {
            this.data = var1;
            this.bone = var2;
            this.darkColor = var1.darkColor == null ? null : new Color();
            this.setToSetupPose();
        }
    }

    public Slot(Slot var1, Bone var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("slot cannot be null.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("bone cannot be null.");
        } else {
            this.data = var1.data;
            this.bone = var2;
            this.color.set(var1.color);
            this.darkColor = var1.darkColor == null ? null : new Color(var1.darkColor);
            this.attachment = var1.attachment;
            this.sequenceIndex = var1.sequenceIndex;
            this.deform.addAll(var1.deform);
        }
    }

    public SlotData getData() {
        return this.data;
    }

    public Bone getBone() {
        return this.bone;
    }

    public Skeleton getSkeleton() {
        return this.bone.skeleton;
    }

    public Color getColor() {
        return this.color;
    }

    public void setColor(Color var1) {
        this.color = var1;
    }

    public Color getDarkColor() {
        return this.darkColor;
    }

    public Attachment getAttachment() {
        return this.attachment;
    }

    public void setAttachment(Attachment var1) {
        if (this.attachment != var1) {
            if (!(var1 instanceof VertexAttachment)
                || !(this.attachment instanceof VertexAttachment)
                || ((VertexAttachment)var1).getTimelineAttachment() != ((VertexAttachment)this.attachment).getTimelineAttachment()) {
                this.deform.clear();
            }

            this.attachment = var1;
            this.sequenceIndex = -1;
        }
    }

    public int getSequenceIndex() {
        return this.sequenceIndex;
    }

    public void setSequenceIndex(int var1) {
        this.sequenceIndex = var1;
    }

    public FloatArray getDeform() {
        return this.deform;
    }

    public void setDeform(FloatArray var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("deform cannot be null.");
        } else {
            this.deform = var1;
        }
    }

    public void setToSetupPose() {
        this.color.set(this.data.color);
        if (this.darkColor != null) {
            this.darkColor.set(this.data.darkColor);
        }

        if (this.data.attachmentName == null) {
            this.setAttachment(null);
        } else {
            this.attachment = null;
            this.setAttachment(this.bone.skeleton.getAttachment(this.data.index, this.data.attachmentName));
        }
    }

    @Override
    public String toString() {
        return this.data.name;
    }
}
