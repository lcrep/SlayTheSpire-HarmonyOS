package s2regents.spine42.attachments;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import s2regents.spine42.Bone;
import s2regents.spine42.utils.SpineUtils;

public class PointAttachment extends Attachment {
    float x;
    float y;
    float rotation;
    final Color color = new Color(0.9451F, 0.9451F, 0.0F, 1.0F);

    public PointAttachment(String var1) {
        super(var1);
    }

    protected PointAttachment(PointAttachment var1) {
        super(var1);
        this.x = var1.x;
        this.y = var1.y;
        this.rotation = var1.rotation;
        this.color.set(var1.color);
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

    public float getRotation() {
        return this.rotation;
    }

    public void setRotation(float var1) {
        this.rotation = var1;
    }

    public Color getColor() {
        return this.color;
    }

    public Vector2 computeWorldPosition(Bone var1, Vector2 var2) {
        var2.x = this.x * var1.getA() + this.y * var1.getB() + var1.getWorldX();
        var2.y = this.x * var1.getC() + this.y * var1.getD() + var1.getWorldY();
        return var2;
    }

    public float computeWorldRotation(Bone var1) {
        float var2 = this.rotation * (float) (Math.PI / 180.0);
        float var3 = SpineUtils.cos(var2);
        float var4 = SpineUtils.sin(var2);
        float var5 = var3 * var1.getA() + var4 * var1.getB();
        float var6 = var3 * var1.getC() + var4 * var1.getD();
        return SpineUtils.atan2Deg(var6, var5);
    }

    public PointAttachment copy() {
        return new PointAttachment(this);
    }
}
