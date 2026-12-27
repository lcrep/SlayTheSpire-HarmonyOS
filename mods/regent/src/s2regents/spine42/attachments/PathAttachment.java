package s2regents.spine42.attachments;

import com.badlogic.gdx.graphics.Color;
import s2regents.spine42.utils.SpineUtils;

public class PathAttachment extends VertexAttachment {
    float[] lengths;
    boolean closed;
    boolean constantSpeed;
    final Color color = new Color(1.0F, 0.5F, 0.0F, 1.0F);

    public PathAttachment(String var1) {
        super(var1);
    }

    protected PathAttachment(PathAttachment var1) {
        super(var1);
        this.lengths = new float[var1.lengths.length];
        SpineUtils.arraycopy(var1.lengths, 0, this.lengths, 0, this.lengths.length);
        this.closed = var1.closed;
        this.constantSpeed = var1.constantSpeed;
        this.color.set(var1.color);
    }

    public boolean getClosed() {
        return this.closed;
    }

    public void setClosed(boolean var1) {
        this.closed = var1;
    }

    public boolean getConstantSpeed() {
        return this.constantSpeed;
    }

    public void setConstantSpeed(boolean var1) {
        this.constantSpeed = var1;
    }

    public float[] getLengths() {
        return this.lengths;
    }

    public void setLengths(float[] var1) {
        this.lengths = var1;
    }

    public Color getColor() {
        return this.color;
    }

    public PathAttachment copy() {
        return new PathAttachment(this);
    }
}
