package s2regents.spine42;

import com.badlogic.gdx.graphics.Color;

public class SlotData {
    final int index;
    final String name;
    final BoneData boneData;
    final Color color = new Color(1.0F, 1.0F, 1.0F, 1.0F);
    Color darkColor;
    String attachmentName;
    BlendMode blendMode;
    boolean visible = true;

    public SlotData(int var1, String var2, BoneData var3) {
        if (var1 < 0) {
            throw new IllegalArgumentException("index must be >= 0.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("name cannot be null.");
        } else if (var3 == null) {
            throw new IllegalArgumentException("boneData cannot be null.");
        } else {
            this.index = var1;
            this.name = var2;
            this.boneData = var3;
        }
    }

    public int getIndex() {
        return this.index;
    }

    public String getName() {
        return this.name;
    }

    public BoneData getBoneData() {
        return this.boneData;
    }

    public Color getColor() {
        return this.color;
    }

    public Color getDarkColor() {
        return this.darkColor;
    }

    public void setDarkColor(Color var1) {
        this.darkColor = var1;
    }

    public void setAttachmentName(String var1) {
        this.attachmentName = var1;
    }

    public String getAttachmentName() {
        return this.attachmentName;
    }

    public BlendMode getBlendMode() {
        return this.blendMode;
    }

    public void setBlendMode(BlendMode var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("blendMode cannot be null.");
        } else {
            this.blendMode = var1;
        }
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
}
