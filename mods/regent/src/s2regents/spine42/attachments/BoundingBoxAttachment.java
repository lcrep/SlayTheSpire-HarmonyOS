package s2regents.spine42.attachments;

import com.badlogic.gdx.graphics.Color;

public class BoundingBoxAttachment extends VertexAttachment {
    final Color color = new Color(0.38F, 0.94F, 0.0F, 1.0F);

    public BoundingBoxAttachment(String var1) {
        super(var1);
    }

    protected BoundingBoxAttachment(BoundingBoxAttachment var1) {
        super(var1);
        this.color.set(var1.color);
    }

    public Color getColor() {
        return this.color;
    }

    public BoundingBoxAttachment copy() {
        return new BoundingBoxAttachment(this);
    }
}
