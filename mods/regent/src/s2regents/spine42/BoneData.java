package s2regents.spine42;

import com.badlogic.gdx.graphics.Color;

public class BoneData {
    final int index;
    final String name;
    final BoneData parent;
    float length;
    float x;
    float y;
    float rotation;
    float scaleX = 1.0F;
    float scaleY = 1.0F;
    float shearX;
    float shearY;
    BoneData.Inherit inherit = BoneData.Inherit.normal;
    boolean skinRequired;
    final Color color = new Color(0.61F, 0.61F, 0.61F, 1.0F);
    String icon;
    boolean visible;

    public BoneData(int var1, String var2, BoneData var3) {
        if (var1 < 0) {
            throw new IllegalArgumentException("index must be >= 0.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("name cannot be null.");
        } else {
            this.index = var1;
            this.name = var2;
            this.parent = var3;
        }
    }

    public BoneData(BoneData var1, BoneData var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("bone cannot be null.");
        } else {
            this.index = var1.index;
            this.name = var1.name;
            this.parent = var2;
            this.length = var1.length;
            this.x = var1.x;
            this.y = var1.y;
            this.rotation = var1.rotation;
            this.scaleX = var1.scaleX;
            this.scaleY = var1.scaleY;
            this.shearX = var1.shearX;
            this.shearY = var1.shearY;
        }
    }

    public int getIndex() {
        return this.index;
    }

    public String getName() {
        return this.name;
    }

    public BoneData getParent() {
        return this.parent;
    }

    public float getLength() {
        return this.length;
    }

    public void setLength(float var1) {
        this.length = var1;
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

    public float getRotation() {
        return this.rotation;
    }

    public void setRotation(float var1) {
        this.rotation = var1;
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

    public float getShearX() {
        return this.shearX;
    }

    public void setShearX(float var1) {
        this.shearX = var1;
    }

    public float getShearY() {
        return this.shearY;
    }

    public void setShearY(float var1) {
        this.shearY = var1;
    }

    public BoneData.Inherit getInherit() {
        return this.inherit;
    }

    public void setInherit(BoneData.Inherit var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("inherit cannot be null.");
        } else {
            this.inherit = var1;
        }
    }

    public boolean getSkinRequired() {
        return this.skinRequired;
    }

    public void setSkinRequired(boolean var1) {
        this.skinRequired = var1;
    }

    public Color getColor() {
        return this.color;
    }

    public String getIcon() {
        return this.icon;
    }

    public void setIcon(String var1) {
        this.icon = var1;
    }

    public boolean getVisible() {
        return this.visible;
    }

    public void setVisible(boolean var1) {
        this.visible = var1;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public static enum Inherit {
        normal,
        onlyTranslation,
        noRotationOrReflection,
        noScale,
        noScaleOrReflection;

        public static final BoneData.Inherit[] values = values();
    }
}
