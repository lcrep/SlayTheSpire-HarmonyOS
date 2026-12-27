package s2regents.spine42.attachments;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import s2regents.spine42.Slot;
import s2regents.spine42.utils.SpineUtils;

public class MeshAttachment extends VertexAttachment implements HasTextureRegion {
    private TextureRegion region;
    private String path;
    private float[] regionUVs;
    private float[] uvs;
    private short[] triangles;
    private final Color color = new Color(1.0F, 1.0F, 1.0F, 1.0F);
    private int hullLength;
    private MeshAttachment parentMesh;
    private Sequence sequence;
    private short[] edges;
    private float width;
    private float height;

    public MeshAttachment(String var1) {
        super(var1);
    }

    protected MeshAttachment(MeshAttachment var1) {
        super(var1);
        if (this.parentMesh != null) {
            throw new IllegalArgumentException("Use newLinkedMesh to copy a linked mesh.");
        } else {
            this.region = var1.region;
            this.path = var1.path;
            this.color.set(var1.color);
            this.regionUVs = new float[var1.regionUVs.length];
            SpineUtils.arraycopy(var1.regionUVs, 0, this.regionUVs, 0, this.regionUVs.length);
            this.uvs = new float[var1.uvs.length];
            SpineUtils.arraycopy(var1.uvs, 0, this.uvs, 0, this.uvs.length);
            this.triangles = new short[var1.triangles.length];
            SpineUtils.arraycopy(var1.triangles, 0, this.triangles, 0, this.triangles.length);
            this.hullLength = var1.hullLength;
            this.sequence = var1.sequence != null ? new Sequence(var1.sequence) : null;
            if (var1.edges != null) {
                this.edges = new short[var1.edges.length];
                SpineUtils.arraycopy(var1.edges, 0, this.edges, 0, this.edges.length);
            }

            this.width = var1.width;
            this.height = var1.height;
        }
    }

    @Override
    public void setRegion(TextureRegion var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("region cannot be null.");
        } else {
            this.region = var1;
        }
    }

    @Override
    public TextureRegion getRegion() {
        return this.region;
    }

    @Override
    public void updateRegion() {
        float[] var1 = this.regionUVs;
        if (this.uvs == null || this.uvs.length != var1.length) {
            this.uvs = new float[var1.length];
        }

        float[] var2 = this.uvs;
        int var3 = var2.length;
        float var4;
        float var5;
        float var18;
        float var22;
        if (this.region instanceof AtlasRegion) {
            var18 = this.region.getU();
            var22 = this.region.getV();
            AtlasRegion var8 = (AtlasRegion)this.region;
            float var9 = var8.getTexture().getWidth();
            float var10 = var8.getTexture().getHeight();
            switch (var8.rotate ? 90 : 0) {
                case 90:
                    var18 -= (var8.originalHeight - var8.offsetY - var8.packedWidth) / var9;
                    var22 -= (var8.originalWidth - var8.offsetX - var8.packedHeight) / var10;
                    var4 = var8.originalHeight / var9;
                    var5 = var8.originalWidth / var10;

                    for (int var28 = 0; var28 < var3; var28 += 2) {
                        var2[var28] = var18 + var1[var28 + 1] * var4;
                        var2[var28 + 1] = var22 + (1.0F - var1[var28]) * var5;
                    }

                    return;
                case 180:
                    var18 -= (var8.originalWidth - var8.offsetX - var8.packedWidth) / var9;
                    var22 -= var8.offsetY / var10;
                    var4 = var8.originalWidth / var9;
                    var5 = var8.originalHeight / var10;

                    for (int var27 = 0; var27 < var3; var27 += 2) {
                        var2[var27] = var18 + (1.0F - var1[var27]) * var4;
                        var2[var27 + 1] = var22 + (1.0F - var1[var27 + 1]) * var5;
                    }

                    return;
                case 270:
                    var18 -= var8.offsetY / var9;
                    var22 -= var8.offsetX / var10;
                    var4 = var8.originalHeight / var9;
                    var5 = var8.originalWidth / var10;

                    for (int var11 = 0; var11 < var3; var11 += 2) {
                        var2[var11] = var18 + (1.0F - var1[var11 + 1]) * var4;
                        var2[var11 + 1] = var22 + var1[var11] * var5;
                    }

                    return;
                default:
                    var18 -= var8.offsetX / var9;
                    var22 -= (var8.originalHeight - var8.offsetY - var8.packedHeight) / var10;
                    var4 = var8.originalWidth / var9;
                    var5 = var8.originalHeight / var10;
            }
        } else if (this.region == null) {
            var22 = 0.0F;
            var18 = 0.0F;
            var5 = 1.0F;
            var4 = 1.0F;
        } else {
            var18 = this.region.getU();
            var22 = this.region.getV();
            var4 = this.region.getU2() - var18;
            var5 = this.region.getV2() - var22;
        }

        for (int var26 = 0; var26 < var3; var26 += 2) {
            var2[var26] = var18 + var1[var26] * var4;
            var2[var26 + 1] = var22 + var1[var26 + 1] * var5;
        }
    }

    @Override
    public void computeWorldVertices(Slot var1, int var2, int var3, float[] var4, int var5, int var6) {
        if (this.sequence != null) {
            this.sequence.apply(var1, this);
        }

        super.computeWorldVertices(var1, var2, var3, var4, var5, var6);
    }

    public short[] getTriangles() {
        return this.triangles;
    }

    public void setTriangles(short[] var1) {
        this.triangles = var1;
    }

    public float[] getRegionUVs() {
        return this.regionUVs;
    }

    public void setRegionUVs(float[] var1) {
        this.regionUVs = var1;
    }

    public float[] getUVs() {
        return this.uvs;
    }

    public void setUVs(float[] var1) {
        this.uvs = var1;
    }

    @Override
    public Color getColor() {
        return this.color;
    }

    @Override
    public String getPath() {
        return this.path;
    }

    @Override
    public void setPath(String var1) {
        this.path = var1;
    }

    public int getHullLength() {
        return this.hullLength;
    }

    public void setHullLength(int var1) {
        this.hullLength = var1;
    }

    public void setEdges(short[] var1) {
        this.edges = var1;
    }

    public short[] getEdges() {
        return this.edges;
    }

    public float getWidth() {
        return this.width;
    }

    public void setWidth(float var1) {
        this.width = var1;
    }

    public float getHeight() {
        return this.height;
    }

    public void setHeight(float var1) {
        this.height = var1;
    }

    @Override
    public Sequence getSequence() {
        return this.sequence;
    }

    @Override
    public void setSequence(Sequence var1) {
        this.sequence = var1;
    }

    public MeshAttachment getParentMesh() {
        return this.parentMesh;
    }

    public void setParentMesh(MeshAttachment var1) {
        this.parentMesh = var1;
        if (var1 != null) {
            this.bones = var1.bones;
            this.vertices = var1.vertices;
            this.regionUVs = var1.regionUVs;
            this.triangles = var1.triangles;
            this.hullLength = var1.hullLength;
            this.worldVerticesLength = var1.worldVerticesLength;
            this.edges = var1.edges;
            this.width = var1.width;
            this.height = var1.height;
        }
    }

    public MeshAttachment newLinkedMesh() {
        MeshAttachment var1 = new MeshAttachment(this.name);
        var1.timelineAttachment = this.timelineAttachment;
        var1.region = this.region;
        var1.path = this.path;
        var1.color.set(this.color);
        var1.setParentMesh(this.parentMesh != null ? this.parentMesh : this);
        if (var1.getRegion() != null) {
            var1.updateRegion();
        }

        return var1;
    }

    public MeshAttachment copy() {
        return this.parentMesh != null ? this.newLinkedMesh() : new MeshAttachment(this);
    }
}
