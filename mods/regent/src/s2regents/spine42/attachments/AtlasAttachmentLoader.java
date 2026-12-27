package s2regents.spine42.attachments;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import s2regents.spine42.Skin;

public class AtlasAttachmentLoader implements AttachmentLoader {
    private TextureAtlas atlas;

    public AtlasAttachmentLoader(TextureAtlas var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("atlas cannot be null.");
        } else {
            this.atlas = var1;
        }
    }

    private void loadSequence(String var1, String var2, Sequence var3) {
        TextureRegion[] var4 = var3.getRegions();
        int var5 = 0;

        for (int var6 = var4.length; var5 < var6; var5++) {
            String var7 = var3.getPath(var2, var5);
            var4[var5] = this.atlas.findRegion(var7);
            if (var4[var5] == null) {
                throw new RuntimeException("Region not found in atlas: " + var7 + " (sequence: " + var1 + ")");
            }
        }
    }

    @Override
    public RegionAttachment newRegionAttachment(Skin var1, String var2, String var3, Sequence var4) {
        RegionAttachment var5 = new RegionAttachment(var2);
        if (var4 != null) {
            this.loadSequence(var2, var3, var4);
        } else {
            AtlasRegion var6 = this.atlas.findRegion(var3);
            if (var6 == null) {
                throw new RuntimeException("Region not found in atlas: " + var3 + " (region attachment: " + var2 + ")");
            }

            var5.setRegion(var6);
        }

        return var5;
    }

    @Override
    public MeshAttachment newMeshAttachment(Skin var1, String var2, String var3, Sequence var4) {
        MeshAttachment var5 = new MeshAttachment(var2);
        if (var4 != null) {
            this.loadSequence(var2, var3, var4);
        } else {
            AtlasRegion var6 = this.atlas.findRegion(var3);
            if (var6 == null) {
                throw new RuntimeException("Region not found in atlas: " + var3 + " (mesh attachment: " + var2 + ")");
            }

            var5.setRegion(var6);
        }

        return var5;
    }

    @Override
    public BoundingBoxAttachment newBoundingBoxAttachment(Skin var1, String var2) {
        return new BoundingBoxAttachment(var2);
    }

    @Override
    public ClippingAttachment newClippingAttachment(Skin var1, String var2) {
        return new ClippingAttachment(var2);
    }

    @Override
    public PathAttachment newPathAttachment(Skin var1, String var2) {
        return new PathAttachment(var2);
    }

    @Override
    public PointAttachment newPointAttachment(Skin var1, String var2) {
        return new PointAttachment(var2);
    }
}
