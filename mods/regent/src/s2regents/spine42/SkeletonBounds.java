package s2regents.spine42;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.Pool;
import s2regents.spine42.attachments.Attachment;
import s2regents.spine42.attachments.BoundingBoxAttachment;

public class SkeletonBounds {
    private float minX;
    private float minY;
    private float maxX;
    private float maxY;
    private Array<BoundingBoxAttachment> boundingBoxes = new Array<>();
    private Array<FloatArray> polygons = new Array<>();
    private Pool<FloatArray> polygonPool = new Pool() {
        @Override
        protected Object newObject() {
            return new FloatArray();
        }
    };

    public void update(Skeleton var1, boolean var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("skeleton cannot be null.");
        } else {
            Array var3 = this.boundingBoxes;
            Array var4 = this.polygons;
            Object[] var5 = var1.slots.items;
            int var6 = var1.slots.size;
            var3.clear();
            this.polygonPool.freeAll(var4);
            var4.clear();

            for (int var7 = 0; var7 < var6; var7++) {
                Slot var8 = (Slot)var5[var7];
                if (var8.bone.active) {
                    Attachment var9 = var8.attachment;
                    if (var9 instanceof BoundingBoxAttachment) {
                        BoundingBoxAttachment var10 = (BoundingBoxAttachment)var9;
                        var3.add(var10);
                        FloatArray var11 = this.polygonPool.obtain();
                        var4.add(var11);
                        var10.computeWorldVertices(var8, 0, var10.getWorldVerticesLength(), var11.setSize(var10.getWorldVerticesLength()), 0, 2);
                    }
                }
            }

            if (var2) {
                this.aabbCompute();
            } else {
                this.minX = -2.1474836E9F;
                this.minY = -2.1474836E9F;
                this.maxX = 2.1474836E9F;
                this.maxY = 2.1474836E9F;
            }
        }
    }

    private void aabbCompute() {
        float var1 = 2.1474836E9F;
        float var2 = 2.1474836E9F;
        float var3 = -2.1474836E9F;
        float var4 = -2.1474836E9F;
        Object[] var5 = this.polygons.items;
        int var6 = 0;

        for (int var7 = this.polygons.size; var6 < var7; var6++) {
            FloatArray var8 = (FloatArray)var5[var6];
            float[] var9 = var8.items;
            int var10 = 0;

            for (int var11 = var8.size; var10 < var11; var10 += 2) {
                float var12 = var9[var10];
                float var13 = var9[var10 + 1];
                var1 = Math.min(var1, var12);
                var2 = Math.min(var2, var13);
                var3 = Math.max(var3, var12);
                var4 = Math.max(var4, var13);
            }
        }

        this.minX = var1;
        this.minY = var2;
        this.maxX = var3;
        this.maxY = var4;
    }

    public boolean aabbContainsPoint(float var1, float var2) {
        return var1 >= this.minX && var1 <= this.maxX && var2 >= this.minY && var2 <= this.maxY;
    }

    public boolean aabbIntersectsSegment(float var1, float var2, float var3, float var4) {
        float var5 = this.minX;
        float var6 = this.minY;
        float var7 = this.maxX;
        float var8 = this.maxY;
        if ((!(var1 <= var5) || !(var3 <= var5))
            && (!(var2 <= var6) || !(var4 <= var6))
            && (!(var1 >= var7) || !(var3 >= var7))
            && (!(var2 >= var8) || !(var4 >= var8))) {
            float var9 = (var4 - var2) / (var3 - var1);
            float var10 = var9 * (var5 - var1) + var2;
            if (var10 > var6 && var10 < var8) {
                return true;
            } else {
                var10 = var9 * (var7 - var1) + var2;
                if (var10 > var6 && var10 < var8) {
                    return true;
                } else {
                    float var11 = (var6 - var2) / var9 + var1;
                    if (var11 > var5 && var11 < var7) {
                        return true;
                    } else {
                        var11 = (var8 - var2) / var9 + var1;
                        return var11 > var5 && var11 < var7;
                    }
                }
            }
        } else {
            return false;
        }
    }

    public boolean aabbIntersectsSkeleton(SkeletonBounds var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("bounds cannot be null.");
        } else {
            return this.minX < var1.maxX && this.maxX > var1.minX && this.minY < var1.maxY && this.maxY > var1.minY;
        }
    }

    public BoundingBoxAttachment containsPoint(float var1, float var2) {
        Object[] var3 = this.polygons.items;
        int var4 = 0;

        for (int var5 = this.polygons.size; var4 < var5; var4++) {
            if (this.containsPoint((FloatArray)var3[var4], var1, var2)) {
                return this.boundingBoxes.get(var4);
            }
        }

        return null;
    }

    public boolean containsPoint(FloatArray var1, float var2, float var3) {
        if (var1 == null) {
            throw new IllegalArgumentException("polygon cannot be null.");
        } else {
            float[] var4 = var1.items;
            int var5 = var1.size;
            int var6 = var5 - 2;
            boolean var7 = false;

            for (int var8 = 0; var8 < var5; var8 += 2) {
                float var9 = var4[var8 + 1];
                float var10 = var4[var6 + 1];
                if (var9 < var3 && var10 >= var3 || var10 < var3 && var9 >= var3) {
                    float var11 = var4[var8];
                    if (var11 + (var3 - var9) / (var10 - var9) * (var4[var6] - var11) < var2) {
                        var7 = !var7;
                    }
                }

                var6 = var8;
            }

            return var7;
        }
    }

    public BoundingBoxAttachment intersectsSegment(float var1, float var2, float var3, float var4) {
        Object[] var5 = this.polygons.items;
        int var6 = 0;

        for (int var7 = this.polygons.size; var6 < var7; var6++) {
            if (this.intersectsSegment((FloatArray)var5[var6], var1, var2, var3, var4)) {
                return this.boundingBoxes.get(var6);
            }
        }

        return null;
    }

    public boolean intersectsSegment(FloatArray var1, float var2, float var3, float var4, float var5) {
        if (var1 == null) {
            throw new IllegalArgumentException("polygon cannot be null.");
        } else {
            float[] var6 = var1.items;
            int var7 = var1.size;
            float var8 = var2 - var4;
            float var9 = var3 - var5;
            float var10 = var2 * var5 - var3 * var4;
            float var11 = var6[var7 - 2];
            float var12 = var6[var7 - 1];

            for (int var13 = 0; var13 < var7; var13 += 2) {
                float var14 = var6[var13];
                float var15 = var6[var13 + 1];
                float var16 = var11 * var15 - var12 * var14;
                float var17 = var11 - var14;
                float var18 = var12 - var15;
                float var19 = var8 * var18 - var9 * var17;
                float var20 = (var10 * var17 - var8 * var16) / var19;
                if ((var20 >= var11 && var20 <= var14 || var20 >= var14 && var20 <= var11)
                    && (var20 >= var2 && var20 <= var4 || var20 >= var4 && var20 <= var2)) {
                    float var21 = (var10 * var18 - var9 * var16) / var19;
                    if ((var21 >= var12 && var21 <= var15 || var21 >= var15 && var21 <= var12)
                        && (var21 >= var3 && var21 <= var5 || var21 >= var5 && var21 <= var3)) {
                        return true;
                    }
                }

                var11 = var14;
                var12 = var15;
            }

            return false;
        }
    }

    public float getMinX() {
        return this.minX;
    }

    public float getMinY() {
        return this.minY;
    }

    public float getMaxX() {
        return this.maxX;
    }

    public float getMaxY() {
        return this.maxY;
    }

    public float getWidth() {
        return this.maxX - this.minX;
    }

    public float getHeight() {
        return this.maxY - this.minY;
    }

    public Array<BoundingBoxAttachment> getBoundingBoxes() {
        return this.boundingBoxes;
    }

    public Array<FloatArray> getPolygons() {
        return this.polygons;
    }

    public FloatArray getPolygon(BoundingBoxAttachment var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("boundingBox cannot be null.");
        } else {
            int var2 = this.boundingBoxes.indexOf(var1, true);
            return var2 == -1 ? null : this.polygons.get(var2);
        }
    }
}
