package s2regents.spine42.attachments;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public interface HasTextureRegion {
    String getPath();

    void setPath(String var1);

    TextureRegion getRegion();

    void setRegion(TextureRegion var1);

    void updateRegion();

    Color getColor();

    Sequence getSequence();

    void setSequence(Sequence var1);
}
