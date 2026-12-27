package s2regents.spine42;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.NumberUtils;
import com.badlogic.gdx.utils.ShortArray;
import s2regents.spine42.attachments.Attachment;
import s2regents.spine42.attachments.ClippingAttachment;
import s2regents.spine42.attachments.MeshAttachment;
import s2regents.spine42.attachments.RegionAttachment;
import s2regents.spine42.attachments.SkeletonAttachment;
import s2regents.spine42.utils.SkeletonClipping;

public class SkeletonRenderer {
    private static final short[] quadTriangles = new short[]{0, 1, 2, 2, 3, 0};
    private boolean pmaColors;
    private boolean pmaBlendModes;
    private final FloatArray vertices = new FloatArray(32);
    private final SkeletonClipping clipper = new SkeletonClipping();

    public void draw(Batch var1, Skeleton var2) {
        if (var1 instanceof PolygonSpriteBatch) {
            this.draw((PolygonSpriteBatch)var1, var2);
        } else {
            if (var1 == null) {
                throw new IllegalArgumentException("batch cannot be null.");
            }

            if (var2 == null) {
                throw new IllegalArgumentException("skeleton cannot be null.");
            }

            boolean var3 = this.pmaColors;
            boolean var4 = this.pmaBlendModes;
            BlendMode var5 = null;
            float[] var6 = this.vertices.items;
            Color var7 = var2.color;
            float var8 = var7.r;
            float var9 = var7.g;
            float var10 = var7.b;
            float var11 = var7.a;
            Object[] var12 = var2.drawOrder.items;
            int var13 = 0;

            for (int var14 = var2.drawOrder.size; var13 < var14; var13++) {
                Slot var15 = (Slot)var12[var13];
                if (var15.bone.active) {
                    Attachment var16 = var15.attachment;
                    if (!(var16 instanceof RegionAttachment)) {
                        if (var16 instanceof ClippingAttachment) {
                            throw new RuntimeException(
                                var1.getClass().getSimpleName() + " cannot perform clipping, PolygonSpriteBatch or TwoColorPolygonBatch is required."
                            );
                        }

                        if (var16 instanceof MeshAttachment) {
                            throw new RuntimeException(
                                var1.getClass().getSimpleName() + " cannot render meshes, PolygonSpriteBatch or TwoColorPolygonBatch is required."
                            );
                        }

                        if (var16 instanceof SkeletonAttachment) {
                            Skeleton var27 = ((SkeletonAttachment)var16).getSkeleton();
                            if (var27 != null) {
                                this.draw(var1, var27);
                            }
                        }
                    } else {
                        RegionAttachment var17 = (RegionAttachment)var16;
                        var17.computeWorldVertices(var15, var6, 0, 5);
                        Color var18 = var17.getColor();
                        Color var19 = var15.getColor();
                        float var20 = var11 * var19.a * var18.a * 255.0F;
                        float var21 = var3 ? var20 : 255.0F;
                        BlendMode var22 = var15.data.getBlendMode();
                        if (var22 != var5) {
                            if (var22 == BlendMode.additive && var3) {
                                var22 = BlendMode.normal;
                                var20 = 0.0F;
                            }

                            var5 = var22;
                            var22.apply(var1, var4);
                        }

                        float var23 = NumberUtils.intToFloatColor(
                            (int)var20 << 24
                                | (int)(var10 * var19.b * var18.b * var21) << 16
                                | (int)(var9 * var19.g * var18.g * var21) << 8
                                | (int)(var8 * var19.r * var18.r * var21)
                        );
                        float[] var24 = var17.getUVs();
                        int var25 = 0;

                        for (int var26 = 2; var25 < 8; var26 += 5) {
                            var6[var26] = var23;
                            var6[var26 + 1] = var24[var25];
                            var6[var26 + 2] = var24[var25 + 1];
                            var25 += 2;
                        }

                        var1.draw(var17.getRegion().getTexture(), var6, 0, 20);
                    }
                }
            }
        }
    }

    public void draw(PolygonSpriteBatch var1, Skeleton var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("batch cannot be null.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("skeleton cannot be null.");
        } else {
            boolean var3 = this.pmaColors;
            boolean var4 = this.pmaBlendModes;
            BlendMode var5 = null;
            int var6 = 0;
            float[] var7 = null;
            float[] var8 = null;
            short[] var9 = null;
            Color var10 = null;
            Color var11 = var2.color;
            float var12 = var11.r;
            float var13 = var11.g;
            float var14 = var11.b;
            float var15 = var11.a;
            Object[] var16 = var2.drawOrder.items;
            int var17 = 0;

            for (int var18 = var2.drawOrder.size; var17 < var18; var17++) {
                Slot var19 = (Slot)var16[var17];
                if (!var19.bone.active) {
                    this.clipper.clipEnd(var19);
                } else {
                    Texture var20 = null;
                    int var21 = this.clipper.isClipping() ? 2 : 5;
                    Attachment var22 = var19.attachment;
                    if (var22 instanceof RegionAttachment) {
                        RegionAttachment var23 = (RegionAttachment)var22;
                        var6 = var21 << 2;
                        var7 = this.vertices.items;
                        var23.computeWorldVertices(var19, var7, 0, var21);
                        var9 = quadTriangles;
                        var20 = var23.getRegion().getTexture();
                        var8 = var23.getUVs();
                        var10 = var23.getColor();
                    } else if (var22 instanceof MeshAttachment) {
                        MeshAttachment var30 = (MeshAttachment)var22;
                        int var24 = var30.getWorldVerticesLength();
                        var6 = (var24 >> 1) * var21;
                        var7 = this.vertices.setSize(var6);
                        var30.computeWorldVertices(var19, 0, var24, var7, 0, var21);
                        var9 = var30.getTriangles();
                        var20 = var30.getRegion().getTexture();
                        var8 = var30.getUVs();
                        var10 = var30.getColor();
                    } else {
                        if (var22 instanceof ClippingAttachment) {
                            ClippingAttachment var33 = (ClippingAttachment)var22;
                            this.clipper.clipStart(var19, var33);
                            continue;
                        }

                        if (var22 instanceof SkeletonAttachment) {
                            Skeleton var31 = ((SkeletonAttachment)var22).getSkeleton();
                            if (var31 != null) {
                                this.draw(var1, var31);
                            }
                        }
                    }

                    if (var20 != null) {
                        Color var32 = var19.getColor();
                        float var34 = var15 * var32.a * var10.a * 255.0F;
                        float var25 = var3 ? var34 : 255.0F;
                        BlendMode var26 = var19.data.getBlendMode();
                        if (var26 != var5) {
                            if (var26 == BlendMode.additive && var3) {
                                var26 = BlendMode.normal;
                                var34 = 0.0F;
                            }

                            var5 = var26;
                            var26.apply(var1, var4);
                        }

                        float var27 = NumberUtils.intToFloatColor(
                            (int)var34 << 24
                                | (int)(var14 * var32.b * var10.b * var25) << 16
                                | (int)(var13 * var32.g * var10.g * var25) << 8
                                | (int)(var12 * var32.r * var10.r * var25)
                        );
                        if (this.clipper.isClipping()) {
                            this.clipper.clipTriangles(var7, var9, var9.length, var8, var27, 0.0F, false);
                            FloatArray var28 = this.clipper.getClippedVertices();
                            ShortArray var29 = this.clipper.getClippedTriangles();
                            var1.draw(var20, var28.items, 0, var28.size, var29.items, 0, var29.size);
                        } else {
                            int var35 = 2;

                            for (int var36 = 0; var35 < var6; var36 += 2) {
                                var7[var35] = var27;
                                var7[var35 + 1] = var8[var36];
                                var7[var35 + 2] = var8[var36 + 1];
                                var35 += 5;
                            }

                            var1.draw(var20, var7, 0, var6, var9, 0, var9.length);
                        }
                    }

                    this.clipper.clipEnd(var19);
                }
            }

            this.clipper.clipEnd();
        }
    }

    public boolean getPremultipliedAlphaColors() {
        return this.pmaColors;
    }

    public void setPremultipliedAlphaColors(boolean var1) {
        this.pmaColors = var1;
    }

    public boolean getPremultipliedAlphaBlendModes() {
        return this.pmaBlendModes;
    }

    public void setPremultipliedAlphaBlendModes(boolean var1) {
        this.pmaBlendModes = var1;
    }

    public void setPremultipliedAlpha(boolean var1) {
        this.pmaColors = var1;
        this.pmaBlendModes = var1;
    }

    public SkeletonClipping getSkeletonClipping() {
        return this.clipper;
    }
}
