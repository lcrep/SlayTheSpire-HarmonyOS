package s2regents.spine42;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import java.io.InputStream;
import s2regents.spine42.attachments.AtlasAttachmentLoader;
import s2regents.spine42.attachments.AttachmentLoader;

public abstract class SkeletonLoader {
    final AttachmentLoader attachmentLoader;
    float scale = 1.0F;

    public SkeletonLoader(TextureAtlas var1) {
        this.attachmentLoader = new AtlasAttachmentLoader(var1);
    }

    public SkeletonLoader(AttachmentLoader var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("attachmentLoader cannot be null.");
        } else {
            this.attachmentLoader = var1;
        }
    }

    public float getScale() {
        return this.scale;
    }

    public void setScale(float var1) {
        if (var1 == 0.0F) {
            throw new IllegalArgumentException("scale cannot be 0.");
        } else {
            this.scale = var1;
        }
    }

    public abstract SkeletonData readSkeletonData(FileHandle var1);

    public abstract SkeletonData readSkeletonData(InputStream var1);
}
