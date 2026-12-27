package s2regents.spine42.attachments;

import com.badlogic.gdx.graphics.Color;
import s2regents.spine42.SlotData;

public class ClippingAttachment extends VertexAttachment {
    SlotData endSlot;
    final Color color = new Color(0.2275F, 0.2275F, 0.8078F, 1.0F);

    public ClippingAttachment(String var1) {
        super(var1);
    }

    protected ClippingAttachment(ClippingAttachment var1) {
        super(var1);
        this.endSlot = var1.endSlot;
        this.color.set(var1.color);
    }

    public SlotData getEndSlot() {
        return this.endSlot;
    }

    public void setEndSlot(SlotData var1) {
        this.endSlot = var1;
    }

    public Color getColor() {
        return this.color;
    }

    public ClippingAttachment copy() {
        return new ClippingAttachment(this);
    }
}
