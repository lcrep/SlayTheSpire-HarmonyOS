package s2regents.spine42.attachments;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import s2regents.spine42.Bone;
import s2regents.spine42.Slot;
import s2regents.spine42.utils.SpineUtils;

public class RegionAttachment extends Attachment implements HasTextureRegion {
    public static final int BLX = 0;
    public static final int BLY = 1;
    public static final int ULX = 2;
    public static final int ULY = 3;
    public static final int URX = 4;
    public static final int URY = 5;
    public static final int BRX = 6;
    public static final int BRY = 7;
    private TextureRegion region;
    private String path;
    private float x;
    private float y;
    private float scaleX = 1.0F;
    private float scaleY = 1.0F;
    private float rotation;
    private float width;
    private float height;
    private final float[] uvs = new float[8];
    private final float[] offset = new float[8];
    private final Color color = new Color(1.0F, 1.0F, 1.0F, 1.0F);
    private Sequence sequence;

    public RegionAttachment(String var1) {
        super(var1);
    }

    protected RegionAttachment(RegionAttachment var1) {
        super(var1);
        this.region = var1.region;
        this.path = var1.path;
        this.x = var1.x;
        this.y = var1.y;
        this.scaleX = var1.scaleX;
        this.scaleY = var1.scaleY;
        this.rotation = var1.rotation;
        this.width = var1.width;
        this.height = var1.height;
        SpineUtils.arraycopy(var1.uvs, 0, this.uvs, 0, 8);
        SpineUtils.arraycopy(var1.offset, 0, this.offset, 0, 8);
        this.color.set(var1.color);
        this.sequence = var1.sequence != null ? new Sequence(var1.sequence) : null;
    }

    @Override
    public void updateRegion() {
        if (this.region == null) {
            this.uvs[0] = 0.0F;
            this.uvs[1] = 0.0F;
            this.uvs[2] = 0.0F;
            this.uvs[3] = 1.0F;
            this.uvs[4] = 1.0F;
            this.uvs[5] = 1.0F;
            this.uvs[6] = 1.0F;
            this.uvs[7] = 0.0F;
        } else {
            float var1 = this.getWidth();
            float var2 = this.getHeight();
            float var3 = var1 / 2.0F;
            float var4 = var2 / 2.0F;
            float var5 = -var3;
            float var6 = -var4;
            boolean var7 = false;
            if (this.region instanceof AtlasRegion) {
                AtlasRegion var8 = (AtlasRegion)this.region;
                var5 += var8.offsetX / var8.originalWidth * var1;
                var6 += var8.offsetY / var8.originalHeight * var2;
                if (var8.rotate) {
                    var7 = true;
                    var3 -= (var8.originalWidth - var8.offsetX - var8.packedHeight) / var8.originalWidth * var1;
                    var4 -= (var8.originalHeight - var8.offsetY - var8.packedWidth) / var8.originalHeight * var2;
                } else {
                    var3 -= (var8.originalWidth - var8.offsetX - var8.packedWidth) / var8.originalWidth * var1;
                    var4 -= (var8.originalHeight - var8.offsetY - var8.packedHeight) / var8.originalHeight * var2;
                }
            }

            float var29 = this.getScaleX();
            float var9 = this.getScaleY();
            var5 *= var29;
            var6 *= var9;
            var3 *= var29;
            var4 *= var9;
            float var10 = this.getRotation() * (float) (Math.PI / 180.0);
            float var11 = SpineUtils.cos(var10);
            float var12 = SpineUtils.sin(var10);
            float var13 = this.getX();
            float var14 = this.getY();
            float var15 = var5 * var11 + var13;
            float var16 = var5 * var12;
            float var17 = var6 * var11 + var14;
            float var18 = var6 * var12;
            float var19 = var3 * var11 + var13;
            float var20 = var3 * var12;
            float var21 = var4 * var11 + var14;
            float var22 = var4 * var12;
            float[] var23 = this.offset;
            var23[0] = var15 - var18;
            var23[1] = var17 + var16;
            var23[2] = var15 - var22;
            var23[3] = var21 + var16;
            var23[4] = var19 - var22;
            var23[5] = var21 + var20;
            var23[6] = var19 - var18;
            var23[7] = var17 + var20;
            float[] var24 = this.uvs;
            if (var7) {
                var24[0] = this.region.getU2();
                var24[1] = this.region.getV();
                var24[2] = this.region.getU2();
                var24[3] = this.region.getV2();
                var24[4] = this.region.getU();
                var24[5] = this.region.getV2();
                var24[6] = this.region.getU();
                var24[7] = this.region.getV();
            } else {
                var24[0] = this.region.getU2();
                var24[1] = this.region.getV2();
                var24[2] = this.region.getU();
                var24[3] = this.region.getV2();
                var24[4] = this.region.getU();
                var24[5] = this.region.getV();
                var24[6] = this.region.getU2();
                var24[7] = this.region.getV();
            }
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

    public void computeWorldVertices(Slot var1, float[] var2, int var3, int var4) {
        if (this.sequence != null) {
            this.sequence.apply(var1, this);
        }

        float[] var5 = this.offset;
        Bone var6 = var1.getBone();
        float var7 = var6.getWorldX();
        float var8 = var6.getWorldY();
        float var9 = var6.getA();
        float var10 = var6.getB();
        float var11 = var6.getC();
        float var12 = var6.getD();
        float var13 = var5[6];
        float var14 = var5[7];
        var2[var3] = var13 * var9 + var14 * var10 + var7;
        var2[var3 + 1] = var13 * var11 + var14 * var12 + var8;
        var3 += var4;
        var13 = var5[0];
        var14 = var5[1];
        var2[var3] = var13 * var9 + var14 * var10 + var7;
        var2[var3 + 1] = var13 * var11 + var14 * var12 + var8;
        var3 += var4;
        var13 = var5[2];
        var14 = var5[3];
        var2[var3] = var13 * var9 + var14 * var10 + var7;
        var2[var3 + 1] = var13 * var11 + var14 * var12 + var8;
        var3 += var4;
        var13 = var5[4];
        var14 = var5[5];
        var2[var3] = var13 * var9 + var14 * var10 + var7;
        var2[var3 + 1] = var13 * var11 + var14 * var12 + var8;
    }

    public float[] getOffset() {
        return this.offset;
    }

    public float[] getUVs() {
        return this.uvs;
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

    public float getRotation() {
        return this.rotation;
    }

    public void setRotation(float var1) {
        this.rotation = var1;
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

    @Override
    public Sequence getSequence() {
        return this.sequence;
    }

    @Override
    public void setSequence(Sequence var1) {
        this.sequence = var1;
    }

    public RegionAttachment copy() {
        return new RegionAttachment(this);
    }
}
