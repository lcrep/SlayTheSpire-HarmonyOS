package s2regents.spine42;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.ObjectSet;
import s2regents.spine42.attachments.Attachment;
import s2regents.spine42.attachments.HasTextureRegion;
import s2regents.spine42.attachments.Sequence;
import s2regents.spine42.attachments.VertexAttachment;
import s2regents.spine42.utils.SpineUtils;

public class Animation {
    final String name;
    Array<Animation.Timeline> timelines;
    final ObjectSet<String> timelineIds;
    float duration;

    public Animation(String var1, Array<Animation.Timeline> var2, float var3) {
        if (var1 == null) {
            throw new IllegalArgumentException("name cannot be null.");
        } else {
            this.name = var1;
            this.duration = var3;
            this.timelineIds = new ObjectSet<>(var2.size);
            this.setTimelines(var2);
        }
    }

    public Array<Animation.Timeline> getTimelines() {
        return this.timelines;
    }

    public void setTimelines(Array<Animation.Timeline> var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("timelines cannot be null.");
        } else {
            this.timelines = var1;
            int var2 = var1.size;
            this.timelineIds.clear(var2);
            Object[] var3 = var1.items;

            for (int var4 = 0; var4 < var2; var4++) {
                this.timelineIds.addAll(((Animation.Timeline)var3[var4]).getPropertyIds());
            }
        }
    }

    public boolean hasTimeline(String[] var1) {
        for (String var5 : var1) {
            if (this.timelineIds.contains(var5)) {
                return true;
            }
        }

        return false;
    }

    public float getDuration() {
        return this.duration;
    }

    public void setDuration(float var1) {
        this.duration = var1;
    }

    public void apply(Skeleton var1, float var2, float var3, boolean var4, Array<Event> var5, float var6, Animation.MixBlend var7, Animation.MixDirection var8) {
        if (var1 == null) {
            throw new IllegalArgumentException("skeleton cannot be null.");
        } else {
            if (var4 && this.duration != 0.0F) {
                var3 %= this.duration;
                if (var2 > 0.0F) {
                    var2 %= this.duration;
                }
            }

            Object[] var9 = this.timelines.items;
            int var10 = 0;

            for (int var11 = this.timelines.size; var10 < var11; var10++) {
                ((Animation.Timeline)var9[var10]).apply(var1, var2, var3, var5, var6, var7, var8);
            }
        }
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public static class AlphaTimeline extends Animation.CurveTimeline1 implements Animation.SlotTimeline {
        final int slotIndex;

        public AlphaTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.alpha.ordinal() + "|" + var3);
            this.slotIndex = var3;
        }

        @Override
        public int getSlotIndex() {
            return this.slotIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Slot var8 = var1.slots.get(this.slotIndex);
            if (var8.bone.active) {
                float[] var9 = this.frames;
                Color var10 = var8.color;
                if (var3 < var9[0]) {
                    Color var11 = var8.data.color;
                    switch (var6) {
                        case setup:
                            var10.a = var11.a;
                            return;
                        case first:
                            var10.a = var10.a + (var11.a - var10.a) * var5;
                    }
                } else {
                    float var12 = this.getCurveValue(var3);
                    if (var5 == 1.0F) {
                        var10.a = var12;
                    } else {
                        if (var6 == Animation.MixBlend.setup) {
                            var10.a = var8.data.color.a;
                        }

                        var10.a = var10.a + (var12 - var10.a) * var5;
                    }
                }
            }
        }
    }

    public static class AttachmentTimeline extends Animation.Timeline implements Animation.SlotTimeline {
        final int slotIndex;
        final String[] attachmentNames;

        public AttachmentTimeline(int var1, int var2) {
            super(var1, Animation.Property.attachment.ordinal() + "|" + var2);
            this.slotIndex = var2;
            this.attachmentNames = new String[var1];
        }

        @Override
        public int getFrameCount() {
            return this.frames.length;
        }

        @Override
        public int getSlotIndex() {
            return this.slotIndex;
        }

        public String[] getAttachmentNames() {
            return this.attachmentNames;
        }

        public void setFrame(int var1, float var2, String var3) {
            this.frames[var1] = var2;
            this.attachmentNames[var1] = var3;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Slot var8 = var1.slots.get(this.slotIndex);
            if (var8.bone.active) {
                if (var7 == Animation.MixDirection.out) {
                    if (var6 == Animation.MixBlend.setup) {
                        this.setAttachment(var1, var8, var8.data.attachmentName);
                    }
                } else if (!(var3 < this.frames[0])) {
                    this.setAttachment(var1, var8, this.attachmentNames[search(this.frames, var3)]);
                } else if (var6 == Animation.MixBlend.setup || var6 == Animation.MixBlend.first) {
                    this.setAttachment(var1, var8, var8.data.attachmentName);
                }
            }
        }

        private void setAttachment(Skeleton var1, Slot var2, String var3) {
            var2.setAttachment(var3 == null ? null : var1.getAttachment(this.slotIndex, var3));
        }
    }

    public interface BoneTimeline {
        int getBoneIndex();
    }

    public abstract static class CurveTimeline extends Animation.Timeline {
        public static final int LINEAR = 0;
        public static final int STEPPED = 1;
        public static final int BEZIER = 2;
        public static final int BEZIER_SIZE = 18;
        float[] curves;

        public CurveTimeline(int var1, int var2, String... var3) {
            super(var1, var3);
            this.curves = new float[var1 + var2 * 18];
            this.curves[var1 - 1] = 1.0F;
        }

        public void setLinear(int var1) {
            this.curves[var1] = 0.0F;
        }

        public void setStepped(int var1) {
            this.curves[var1] = 1.0F;
        }

        public int getCurveType(int var1) {
            return (int)this.curves[var1];
        }

        public void shrink(int var1) {
            int var2 = this.getFrameCount() + var1 * 18;
            if (this.curves.length > var2) {
                float[] var3 = new float[var2];
                SpineUtils.arraycopy(this.curves, 0, var3, 0, var2);
                this.curves = var3;
            }
        }

        public void setBezier(int var1, int var2, int var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11) {
            float[] var12 = this.curves;
            int var13 = this.getFrameCount() + var1 * 18;
            if (var3 == 0) {
                var12[var2] = 2 + var13;
            }

            float var14 = (var4 - var6 * 2.0F + var8) * 0.03F;
            float var15 = (var5 - var7 * 2.0F + var9) * 0.03F;
            float var16 = ((var6 - var8) * 3.0F - var4 + var10) * 0.006F;
            float var17 = ((var7 - var9) * 3.0F - var5 + var11) * 0.006F;
            float var18 = var14 * 2.0F + var16;
            float var19 = var15 * 2.0F + var17;
            float var20 = (var6 - var4) * 0.3F + var14 + var16 * 0.16666667F;
            float var21 = (var7 - var5) * 0.3F + var15 + var17 * 0.16666667F;
            float var22 = var4 + var20;
            float var23 = var5 + var21;

            for (int var24 = var13 + 18; var13 < var24; var13 += 2) {
                var12[var13] = var22;
                var12[var13 + 1] = var23;
                var20 += var18;
                var21 += var19;
                var18 += var16;
                var19 += var17;
                var22 += var20;
                var23 += var21;
            }
        }

        public float getBezierValue(float var1, int var2, int var3, int var4) {
            float[] var5 = this.curves;
            if (var5[var4] > var1) {
                float var11 = this.frames[var2];
                float var13 = this.frames[var2 + var3];
                return var13 + (var1 - var11) / (var5[var4] - var11) * (var5[var4 + 1] - var13);
            } else {
                int var6 = var4 + 18;

                for (int var7 = var4 + 2; var7 < var6; var7 += 2) {
                    if (var5[var7] >= var1) {
                        float var8 = var5[var7 - 2];
                        float var9 = var5[var7 - 1];
                        return var9 + (var1 - var8) / (var5[var7] - var8) * (var5[var7 + 1] - var9);
                    }
                }

                var2 += this.getFrameEntries();
                float var12 = var5[var6 - 2];
                float var14 = var5[var6 - 1];
                return var14 + (var1 - var12) / (this.frames[var2] - var12) * (this.frames[var2 + var3] - var14);
            }
        }
    }

    public abstract static class CurveTimeline1 extends Animation.CurveTimeline {
        public static final int ENTRIES = 2;
        static final int VALUE = 1;

        public CurveTimeline1(int var1, int var2, String var3) {
            super(var1, var2, var3);
        }

        @Override
        public int getFrameEntries() {
            return 2;
        }

        public void setFrame(int var1, float var2, float var3) {
            var1 <<= 1;
            this.frames[var1] = var2;
            this.frames[var1 + 1] = var3;
        }

        public float getCurveValue(float var1) {
            float[] var2 = this.frames;
            int var3 = var2.length - 2;

            for (int var4 = 2; var4 <= var3; var4 += 2) {
                if (var2[var4] > var1) {
                    var3 = var4 - 2;
                    break;
                }
            }

            int var7 = (int)this.curves[var3 >> 1];
            switch (var7) {
                case 0:
                    float var5 = var2[var3];
                    float var6 = var2[var3 + 1];
                    return var6 + (var1 - var5) / (var2[var3 + 2] - var5) * (var2[var3 + 2 + 1] - var6);
                case 1:
                    return var2[var3 + 1];
                default:
                    return this.getBezierValue(var1, var3, 1, var7 - 2);
            }
        }

        public float getRelativeValue(float var1, float var2, Animation.MixBlend var3, float var4, float var5) {
            if (var1 < this.frames[0]) {
                switch (var3) {
                    case setup:
                        return var5;
                    case first:
                        return var4 + (var5 - var4) * var2;
                    default:
                        return var4;
                }
            } else {
                float var6 = this.getCurveValue(var1);
                switch (var3) {
                    case setup:
                        return var5 + var6 * var2;
                    case first:
                    case replace:
                        var6 += var5 - var4;
                    default:
                        return var4 + var6 * var2;
                }
            }
        }

        public float getAbsoluteValue(float var1, float var2, Animation.MixBlend var3, float var4, float var5) {
            if (var1 < this.frames[0]) {
                switch (var3) {
                    case setup:
                        return var5;
                    case first:
                        return var4 + (var5 - var4) * var2;
                    default:
                        return var4;
                }
            } else {
                float var6 = this.getCurveValue(var1);
                return var3 == Animation.MixBlend.setup ? var5 + (var6 - var5) * var2 : var4 + (var6 - var4) * var2;
            }
        }

        public float getAbsoluteValue(float var1, float var2, Animation.MixBlend var3, float var4, float var5, float var6) {
            if (var1 < this.frames[0]) {
                switch (var3) {
                    case setup:
                        return var5;
                    case first:
                        return var4 + (var5 - var4) * var2;
                    default:
                        return var4;
                }
            } else {
                return var3 == Animation.MixBlend.setup ? var5 + (var6 - var5) * var2 : var4 + (var6 - var4) * var2;
            }
        }

        public float getScaleValue(float var1, float var2, Animation.MixBlend var3, Animation.MixDirection var4, float var5, float var6) {
            float[] var7 = this.frames;
            if (var1 < var7[0]) {
                switch (var3) {
                    case setup:
                        return var6;
                    case first:
                        return var5 + (var6 - var5) * var2;
                    default:
                        return var5;
                }
            } else {
                float var8 = this.getCurveValue(var1) * var6;
                if (var2 == 1.0F) {
                    return var3 == Animation.MixBlend.add ? var5 + var8 - var6 : var8;
                } else {
                    if (var4 == Animation.MixDirection.out) {
                        switch (var3) {
                            case setup:
                                return var6 + (Math.abs(var8) * Math.signum(var6) - var6) * var2;
                            case first:
                            case replace:
                                return var5 + (Math.abs(var8) * Math.signum(var5) - var5) * var2;
                        }
                    } else {
                        switch (var3) {
                            case setup:
                                float var9 = Math.abs(var6) * Math.signum(var8);
                                return var9 + (var8 - var9) * var2;
                            case first:
                            case replace:
                                float var10 = Math.abs(var5) * Math.signum(var8);
                                return var10 + (var8 - var10) * var2;
                        }
                    }

                    return var5 + (var8 - var6) * var2;
                }
            }
        }
    }

    public abstract static class CurveTimeline2 extends Animation.CurveTimeline {
        public static final int ENTRIES = 3;
        static final int VALUE1 = 1;
        static final int VALUE2 = 2;

        public CurveTimeline2(int var1, int var2, String var3, String var4) {
            super(var1, var2, var3, var4);
        }

        @Override
        public int getFrameEntries() {
            return 3;
        }

        public void setFrame(int var1, float var2, float var3, float var4) {
            var1 *= 3;
            this.frames[var1] = var2;
            this.frames[var1 + 1] = var3;
            this.frames[var1 + 2] = var4;
        }
    }

    public static class DeformTimeline extends Animation.CurveTimeline implements Animation.SlotTimeline {
        final int slotIndex;
        final VertexAttachment attachment;
        private final float[][] vertices;

        public DeformTimeline(int var1, int var2, int var3, VertexAttachment var4) {
            super(var1, var2, Animation.Property.deform.ordinal() + "|" + var3 + "|" + var4.getId());
            this.slotIndex = var3;
            this.attachment = var4;
            this.vertices = new float[var1][];
        }

        @Override
        public int getFrameCount() {
            return this.frames.length;
        }

        @Override
        public int getSlotIndex() {
            return this.slotIndex;
        }

        public VertexAttachment getAttachment() {
            return this.attachment;
        }

        public float[][] getVertices() {
            return this.vertices;
        }

        public void setFrame(int var1, float var2, float[] var3) {
            this.frames[var1] = var2;
            this.vertices[var1] = var3;
        }

        @Override
        public void setBezier(int var1, int var2, int var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11) {
            float[] var12 = this.curves;
            int var13 = this.getFrameCount() + var1 * 18;
            if (var3 == 0) {
                var12[var2] = 2 + var13;
            }

            float var14 = (var4 - var6 * 2.0F + var8) * 0.03F;
            float var15 = var9 * 0.03F - var7 * 0.06F;
            float var16 = ((var6 - var8) * 3.0F - var4 + var10) * 0.006F;
            float var17 = (var7 - var9 + 0.33333334F) * 0.018F;
            float var18 = var14 * 2.0F + var16;
            float var19 = var15 * 2.0F + var17;
            float var20 = (var6 - var4) * 0.3F + var14 + var16 * 0.16666667F;
            float var21 = var7 * 0.3F + var15 + var17 * 0.16666667F;
            float var22 = var4 + var20;
            float var23 = var21;

            for (int var24 = var13 + 18; var13 < var24; var13 += 2) {
                var12[var13] = var22;
                var12[var13 + 1] = var23;
                var20 += var18;
                var21 += var19;
                var18 += var16;
                var19 += var17;
                var22 += var20;
                var23 += var21;
            }
        }

        private float getCurvePercent(float var1, int var2) {
            float[] var3 = this.curves;
            int var4 = (int)var3[var2];
            switch (var4) {
                case 0:
                    float var5 = this.frames[var2];
                    return (var1 - var5) / (this.frames[var2 + this.getFrameEntries()] - var5);
                case 1:
                    return 0.0F;
                default:
                    var4 -= 2;
                    if (var3[var4] > var1) {
                        float var11 = this.frames[var2];
                        return var3[var4 + 1] * (var1 - var11) / (var3[var4] - var11);
                    } else {
                        int var6 = var4 + 18;

                        for (int var7 = var4 + 2; var7 < var6; var7 += 2) {
                            if (var3[var7] >= var1) {
                                float var8 = var3[var7 - 2];
                                float var9 = var3[var7 - 1];
                                return var9 + (var1 - var8) / (var3[var7] - var8) * (var3[var7 + 1] - var9);
                            }
                        }

                        float var12 = var3[var6 - 2];
                        float var13 = var3[var6 - 1];
                        return var13 + (1.0F - var13) * (var1 - var12) / (this.frames[var2 + this.getFrameEntries()] - var12);
                    }
            }
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Slot var8 = var1.slots.get(this.slotIndex);
            if (var8.bone.active) {
                Attachment var9 = var8.attachment;
                if (var9 instanceof VertexAttachment && ((VertexAttachment)var9).getTimelineAttachment() == this.attachment) {
                    FloatArray var10 = var8.deform;
                    if (var10.size == 0) {
                        var6 = Animation.MixBlend.setup;
                    }

                    float[][] var11 = this.vertices;
                    int var12 = var11[0].length;
                    float[] var13 = this.frames;
                    if (var3 < var13[0]) {
                        switch (var6) {
                            case setup:
                                var10.clear();
                                return;
                            case first:
                                if (var5 == 1.0F) {
                                    var10.clear();
                                    return;
                                }

                                float[] var14 = var10.setSize(var12);
                                VertexAttachment var15 = (VertexAttachment)var9;
                                if (var15.getBones() == null) {
                                    float[] var16 = var15.getVertices();

                                    for (int var17 = 0; var17 < var12; var17++) {
                                        var14[var17] += (var16[var17] - var14[var17]) * var5;
                                    }
                                } else {
                                    var5 = 1.0F - var5;

                                    for (int var28 = 0; var28 < var12; var28++) {
                                        var14[var28] *= var5;
                                    }
                                }
                        }
                    } else {
                        float[] var25 = var10.setSize(var12);
                        if (var3 >= var13[var13.length - 1]) {
                            float[] var26 = var11[var13.length - 1];
                            if (var5 == 1.0F) {
                                if (var6 == Animation.MixBlend.add) {
                                    VertexAttachment var29 = (VertexAttachment)var9;
                                    if (var29.getBones() == null) {
                                        float[] var32 = var29.getVertices();

                                        for (int var18 = 0; var18 < var12; var18++) {
                                            var25[var18] += var26[var18] - var32[var18];
                                        }
                                    } else {
                                        for (int var33 = 0; var33 < var12; var33++) {
                                            var25[var33] += var26[var33];
                                        }
                                    }
                                } else {
                                    SpineUtils.arraycopy(var26, 0, var25, 0, var12);
                                }
                            } else {
                                switch (var6) {
                                    case setup:
                                        VertexAttachment var30 = (VertexAttachment)var9;
                                        if (var30.getBones() == null) {
                                            float[] var36 = var30.getVertices();

                                            for (int var41 = 0; var41 < var12; var41++) {
                                                float var43 = var36[var41];
                                                var25[var41] = var43 + (var26[var41] - var43) * var5;
                                            }
                                        } else {
                                            for (int var37 = 0; var37 < var12; var37++) {
                                                var25[var37] = var26[var37] * var5;
                                            }
                                        }
                                        break;
                                    case first:
                                    case replace:
                                        for (int var35 = 0; var35 < var12; var35++) {
                                            var25[var35] += (var26[var35] - var25[var35]) * var5;
                                        }
                                        break;
                                    case add:
                                        VertexAttachment var34 = (VertexAttachment)var9;
                                        if (var34.getBones() == null) {
                                            float[] var39 = var34.getVertices();

                                            for (int var19 = 0; var19 < var12; var19++) {
                                                var25[var19] += (var26[var19] - var39[var19]) * var5;
                                            }
                                        } else {
                                            for (int var40 = 0; var40 < var12; var40++) {
                                                var25[var40] += var26[var40] * var5;
                                            }
                                        }
                                }
                            }
                        } else {
                            int var27 = search(var13, var3);
                            float var31 = this.getCurvePercent(var3, var27);
                            float[] var38 = var11[var27];
                            float[] var42 = var11[var27 + 1];
                            if (var5 == 1.0F) {
                                if (var6 == Animation.MixBlend.add) {
                                    VertexAttachment var44 = (VertexAttachment)var9;
                                    if (var44.getBones() == null) {
                                        float[] var20 = var44.getVertices();

                                        for (int var21 = 0; var21 < var12; var21++) {
                                            float var22 = var38[var21];
                                            var25[var21] += var22 + (var42[var21] - var22) * var31 - var20[var21];
                                        }
                                    } else {
                                        for (int var47 = 0; var47 < var12; var47++) {
                                            float var53 = var38[var47];
                                            var25[var47] += var53 + (var42[var47] - var53) * var31;
                                        }
                                    }
                                } else {
                                    for (int var45 = 0; var45 < var12; var45++) {
                                        float var48 = var38[var45];
                                        var25[var45] = var48 + (var42[var45] - var48) * var31;
                                    }
                                }
                            } else {
                                switch (var6) {
                                    case setup:
                                        VertexAttachment var46 = (VertexAttachment)var9;
                                        if (var46.getBones() == null) {
                                            float[] var51 = var46.getVertices();

                                            for (int var57 = 0; var57 < var12; var57++) {
                                                float var61 = var38[var57];
                                                float var62 = var51[var57];
                                                var25[var57] = var62 + (var61 + (var42[var57] - var61) * var31 - var62) * var5;
                                            }
                                        } else {
                                            for (int var52 = 0; var52 < var12; var52++) {
                                                float var58 = var38[var52];
                                                var25[var52] = (var58 + (var42[var52] - var58) * var31) * var5;
                                            }
                                        }
                                        break;
                                    case first:
                                    case replace:
                                        for (int var50 = 0; var50 < var12; var50++) {
                                            float var56 = var38[var50];
                                            var25[var50] += (var56 + (var42[var50] - var56) * var31 - var25[var50]) * var5;
                                        }
                                        break;
                                    case add:
                                        VertexAttachment var49 = (VertexAttachment)var9;
                                        if (var49.getBones() == null) {
                                            float[] var54 = var49.getVertices();

                                            for (int var59 = 0; var59 < var12; var59++) {
                                                float var23 = var38[var59];
                                                var25[var59] += (var23 + (var42[var59] - var23) * var31 - var54[var59]) * var5;
                                            }
                                        } else {
                                            for (int var55 = 0; var55 < var12; var55++) {
                                                float var60 = var38[var55];
                                                var25[var55] += (var60 + (var42[var55] - var60) * var31) * var5;
                                            }
                                        }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static class DrawOrderTimeline extends Animation.Timeline {
        private static final String[] propertyIds = new String[]{Integer.toString(Animation.Property.drawOrder.ordinal())};
        private final int[][] drawOrders;

        public DrawOrderTimeline(int var1) {
            super(var1, propertyIds);
            this.drawOrders = new int[var1][];
        }

        @Override
        public int getFrameCount() {
            return this.frames.length;
        }

        public int[][] getDrawOrders() {
            return this.drawOrders;
        }

        public void setFrame(int var1, float var2, int[] var3) {
            this.frames[var1] = var2;
            this.drawOrders[var1] = var3;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            if (var7 == Animation.MixDirection.out) {
                if (var6 == Animation.MixBlend.setup) {
                    SpineUtils.arraycopy(var1.slots.items, 0, var1.drawOrder.items, 0, var1.slots.size);
                }
            } else if (var3 < this.frames[0]) {
                if (var6 == Animation.MixBlend.setup || var6 == Animation.MixBlend.first) {
                    SpineUtils.arraycopy(var1.slots.items, 0, var1.drawOrder.items, 0, var1.slots.size);
                }
            } else {
                int[] var8 = this.drawOrders[search(this.frames, var3)];
                if (var8 == null) {
                    SpineUtils.arraycopy(var1.slots.items, 0, var1.drawOrder.items, 0, var1.slots.size);
                } else {
                    Object[] var9 = var1.slots.items;
                    Object[] var10 = var1.drawOrder.items;
                    int var11 = 0;

                    for (int var12 = var8.length; var11 < var12; var11++) {
                        var10[var11] = var9[var8[var11]];
                    }
                }
            }
        }
    }

    public static class EventTimeline extends Animation.Timeline {
        private static final String[] propertyIds = new String[]{Integer.toString(Animation.Property.event.ordinal())};
        private final Event[] events;

        public EventTimeline(int var1) {
            super(var1, propertyIds);
            this.events = new Event[var1];
        }

        @Override
        public int getFrameCount() {
            return this.frames.length;
        }

        public Event[] getEvents() {
            return this.events;
        }

        public void setFrame(int var1, Event var2) {
            this.frames[var1] = var2.time;
            this.events[var1] = var2;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            if (var4 != null) {
                float[] var8 = this.frames;
                int var9 = var8.length;
                if (var2 > var3) {
                    this.apply(var1, var2, 2.1474836E9F, var4, var5, var6, var7);
                    var2 = -1.0F;
                } else if (var2 >= var8[var9 - 1]) {
                    return;
                }

                if (!(var3 < var8[0])) {
                    int var10;
                    if (var2 < var8[0]) {
                        var10 = 0;
                    } else {
                        var10 = search(var8, var2) + 1;
                        float var11 = var8[var10];

                        while (var10 > 0 && var8[var10 - 1] == var11) {
                            var10--;
                        }
                    }

                    while (var10 < var9 && var3 >= var8[var10]) {
                        var4.add(this.events[var10]);
                        var10++;
                    }
                }
            }
        }
    }

    public static class IkConstraintTimeline extends Animation.CurveTimeline {
        public static final int ENTRIES = 6;
        private static final int MIX = 1;
        private static final int SOFTNESS = 2;
        private static final int BEND_DIRECTION = 3;
        private static final int COMPRESS = 4;
        private static final int STRETCH = 5;
        final int constraintIndex;

        public IkConstraintTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.ikConstraint.ordinal() + "|" + var3);
            this.constraintIndex = var3;
        }

        @Override
        public int getFrameEntries() {
            return 6;
        }

        public int getIkConstraintIndex() {
            return this.constraintIndex;
        }

        public void setFrame(int var1, float var2, float var3, float var4, int var5, boolean var6, boolean var7) {
            var1 *= 6;
            this.frames[var1] = var2;
            this.frames[var1 + 1] = var3;
            this.frames[var1 + 2] = var4;
            this.frames[var1 + 3] = var5;
            this.frames[var1 + 4] = var6 ? 1 : 0;
            this.frames[var1 + 5] = var7 ? 1 : 0;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            IkConstraint var8 = var1.ikConstraints.get(this.constraintIndex);
            if (var8.active) {
                float[] var9 = this.frames;
                if (var3 < var9[0]) {
                    switch (var6) {
                        case setup:
                            var8.mix = var8.data.mix;
                            var8.softness = var8.data.softness;
                            var8.bendDirection = var8.data.bendDirection;
                            var8.compress = var8.data.compress;
                            var8.stretch = var8.data.stretch;
                            return;
                        case first:
                            var8.mix = var8.mix + (var8.data.mix - var8.mix) * var5;
                            var8.softness = var8.softness + (var8.data.softness - var8.softness) * var5;
                            var8.bendDirection = var8.data.bendDirection;
                            var8.compress = var8.data.compress;
                            var8.stretch = var8.data.stretch;
                    }
                } else {
                    int var10 = search(var9, var3, 6);
                    int var11 = (int)this.curves[var10 / 6];
                    float var12;
                    float var13;
                    switch (var11) {
                        case 0:
                            float var14 = var9[var10];
                            var12 = var9[var10 + 1];
                            var13 = var9[var10 + 2];
                            float var15 = (var3 - var14) / (var9[var10 + 6] - var14);
                            var12 += (var9[var10 + 6 + 1] - var12) * var15;
                            var13 += (var9[var10 + 6 + 2] - var13) * var15;
                            break;
                        case 1:
                            var12 = var9[var10 + 1];
                            var13 = var9[var10 + 2];
                            break;
                        default:
                            var12 = this.getBezierValue(var3, var10, 1, var11 - 2);
                            var13 = this.getBezierValue(var3, var10, 2, var11 + 18 - 2);
                    }

                    if (var6 == Animation.MixBlend.setup) {
                        var8.mix = var8.data.mix + (var12 - var8.data.mix) * var5;
                        var8.softness = var8.data.softness + (var13 - var8.data.softness) * var5;
                        if (var7 == Animation.MixDirection.out) {
                            var8.bendDirection = var8.data.bendDirection;
                            var8.compress = var8.data.compress;
                            var8.stretch = var8.data.stretch;
                        } else {
                            var8.bendDirection = (int)var9[var10 + 3];
                            var8.compress = var9[var10 + 4] != 0.0F;
                            var8.stretch = var9[var10 + 5] != 0.0F;
                        }
                    } else {
                        var8.mix = var8.mix + (var12 - var8.mix) * var5;
                        var8.softness = var8.softness + (var13 - var8.softness) * var5;
                        if (var7 == Animation.MixDirection.in) {
                            var8.bendDirection = (int)var9[var10 + 3];
                            var8.compress = var9[var10 + 4] != 0.0F;
                            var8.stretch = var9[var10 + 5] != 0.0F;
                        }
                    }
                }
            }
        }
    }

    public static class InheritTimeline extends Animation.Timeline implements Animation.BoneTimeline {
        public static final int ENTRIES = 2;
        private static final int INHERIT = 1;
        final int boneIndex;

        public InheritTimeline(int var1, int var2) {
            super(var1, Animation.Property.inherit.ordinal() + "|" + var2);
            this.boneIndex = var2;
        }

        @Override
        public int getBoneIndex() {
            return this.boneIndex;
        }

        @Override
        public int getFrameEntries() {
            return 2;
        }

        public void setFrame(int var1, float var2, BoneData.Inherit var3) {
            var1 *= 2;
            this.frames[var1] = var2;
            this.frames[var1 + 1] = var3.ordinal();
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Bone var8 = var1.bones.get(this.boneIndex);
            if (var8.active) {
                if (var7 == Animation.MixDirection.out) {
                    if (var6 == Animation.MixBlend.setup) {
                        var8.inherit = var8.data.inherit;
                    }
                } else {
                    float[] var9 = this.frames;
                    if (!(var3 < var9[0])) {
                        var8.inherit = BoneData.Inherit.values[(int)var9[search(var9, var3, 2) + 1]];
                    } else if (var6 == Animation.MixBlend.setup || var6 == Animation.MixBlend.first) {
                        var8.inherit = var8.data.inherit;
                    }
                }
            }
        }
    }

    public static enum MixBlend {
        setup,
        first,
        replace,
        add;
    }

    public static enum MixDirection {
        in,
        out;
    }

    public static class PathConstraintMixTimeline extends Animation.CurveTimeline {
        public static final int ENTRIES = 4;
        private static final int ROTATE = 1;
        private static final int X = 2;
        private static final int Y = 3;
        final int constraintIndex;

        public PathConstraintMixTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.pathConstraintMix.ordinal() + "|" + var3);
            this.constraintIndex = var3;
        }

        @Override
        public int getFrameEntries() {
            return 4;
        }

        public int getPathConstraintIndex() {
            return this.constraintIndex;
        }

        public void setFrame(int var1, float var2, float var3, float var4, float var5) {
            var1 <<= 2;
            this.frames[var1] = var2;
            this.frames[var1 + 1] = var3;
            this.frames[var1 + 2] = var4;
            this.frames[var1 + 3] = var5;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            PathConstraint var8 = var1.pathConstraints.get(this.constraintIndex);
            if (var8.active) {
                float[] var9 = this.frames;
                if (var3 < var9[0]) {
                    PathConstraintData var10 = var8.data;
                    switch (var6) {
                        case setup:
                            var8.mixRotate = var10.mixRotate;
                            var8.mixX = var10.mixX;
                            var8.mixY = var10.mixY;
                            return;
                        case first:
                            var8.mixRotate = var8.mixRotate + (var10.mixRotate - var8.mixRotate) * var5;
                            var8.mixX = var8.mixX + (var10.mixX - var8.mixX) * var5;
                            var8.mixY = var8.mixY + (var10.mixY - var8.mixY) * var5;
                    }
                } else {
                    int var17 = search(var9, var3, 4);
                    int var11 = (int)this.curves[var17 >> 2];
                    float var12;
                    float var13;
                    float var14;
                    switch (var11) {
                        case 0:
                            float var15 = var9[var17];
                            var12 = var9[var17 + 1];
                            var13 = var9[var17 + 2];
                            var14 = var9[var17 + 3];
                            float var16 = (var3 - var15) / (var9[var17 + 4] - var15);
                            var12 += (var9[var17 + 4 + 1] - var12) * var16;
                            var13 += (var9[var17 + 4 + 2] - var13) * var16;
                            var14 += (var9[var17 + 4 + 3] - var14) * var16;
                            break;
                        case 1:
                            var12 = var9[var17 + 1];
                            var13 = var9[var17 + 2];
                            var14 = var9[var17 + 3];
                            break;
                        default:
                            var12 = this.getBezierValue(var3, var17, 1, var11 - 2);
                            var13 = this.getBezierValue(var3, var17, 2, var11 + 18 - 2);
                            var14 = this.getBezierValue(var3, var17, 3, var11 + 36 - 2);
                    }

                    if (var6 == Animation.MixBlend.setup) {
                        PathConstraintData var21 = var8.data;
                        var8.mixRotate = var21.mixRotate + (var12 - var21.mixRotate) * var5;
                        var8.mixX = var21.mixX + (var13 - var21.mixX) * var5;
                        var8.mixY = var21.mixY + (var14 - var21.mixY) * var5;
                    } else {
                        var8.mixRotate = var8.mixRotate + (var12 - var8.mixRotate) * var5;
                        var8.mixX = var8.mixX + (var13 - var8.mixX) * var5;
                        var8.mixY = var8.mixY + (var14 - var8.mixY) * var5;
                    }
                }
            }
        }
    }

    public static class PathConstraintPositionTimeline extends Animation.CurveTimeline1 {
        final int constraintIndex;

        public PathConstraintPositionTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.pathConstraintPosition.ordinal() + "|" + var3);
            this.constraintIndex = var3;
        }

        public int getPathConstraintIndex() {
            return this.constraintIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            PathConstraint var8 = var1.pathConstraints.get(this.constraintIndex);
            if (var8.active) {
                var8.position = this.getAbsoluteValue(var3, var5, var6, var8.position, var8.data.position);
            }
        }
    }

    public static class PathConstraintSpacingTimeline extends Animation.CurveTimeline1 {
        final int constraintIndex;

        public PathConstraintSpacingTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.pathConstraintSpacing.ordinal() + "|" + var3);
            this.constraintIndex = var3;
        }

        public int getPathConstraintIndex() {
            return this.constraintIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            PathConstraint var8 = var1.pathConstraints.get(this.constraintIndex);
            if (var8.active) {
                var8.spacing = this.getAbsoluteValue(var3, var5, var6, var8.spacing, var8.data.spacing);
            }
        }
    }

    public static class PhysicsConstraintDampingTimeline extends Animation.PhysicsConstraintTimeline {
        public PhysicsConstraintDampingTimeline(int var1, int var2, int var3) {
            super(var1, var2, var3, Animation.Property.physicsConstraintDamping);
        }

        @Override
        protected float setup(PhysicsConstraint var1) {
            return var1.data.damping;
        }

        @Override
        protected float get(PhysicsConstraint var1) {
            return var1.damping;
        }

        @Override
        protected void set(PhysicsConstraint var1, float var2) {
            var1.damping = var2;
        }

        @Override
        protected boolean global(PhysicsConstraintData var1) {
            return var1.dampingGlobal;
        }
    }

    public static class PhysicsConstraintGravityTimeline extends Animation.PhysicsConstraintTimeline {
        public PhysicsConstraintGravityTimeline(int var1, int var2, int var3) {
            super(var1, var2, var3, Animation.Property.physicsConstraintGravity);
        }

        @Override
        protected float setup(PhysicsConstraint var1) {
            return var1.data.gravity;
        }

        @Override
        protected float get(PhysicsConstraint var1) {
            return var1.gravity;
        }

        @Override
        protected void set(PhysicsConstraint var1, float var2) {
            var1.gravity = var2;
        }

        @Override
        protected boolean global(PhysicsConstraintData var1) {
            return var1.gravityGlobal;
        }
    }

    public static class PhysicsConstraintInertiaTimeline extends Animation.PhysicsConstraintTimeline {
        public PhysicsConstraintInertiaTimeline(int var1, int var2, int var3) {
            super(var1, var2, var3, Animation.Property.physicsConstraintInertia);
        }

        @Override
        protected float setup(PhysicsConstraint var1) {
            return var1.data.inertia;
        }

        @Override
        protected float get(PhysicsConstraint var1) {
            return var1.inertia;
        }

        @Override
        protected void set(PhysicsConstraint var1, float var2) {
            var1.inertia = var2;
        }

        @Override
        protected boolean global(PhysicsConstraintData var1) {
            return var1.inertiaGlobal;
        }
    }

    public static class PhysicsConstraintMassTimeline extends Animation.PhysicsConstraintTimeline {
        public PhysicsConstraintMassTimeline(int var1, int var2, int var3) {
            super(var1, var2, var3, Animation.Property.physicsConstraintMass);
        }

        @Override
        protected float setup(PhysicsConstraint var1) {
            return 1.0F / var1.data.massInverse;
        }

        @Override
        protected float get(PhysicsConstraint var1) {
            return 1.0F / var1.massInverse;
        }

        @Override
        protected void set(PhysicsConstraint var1, float var2) {
            var1.massInverse = 1.0F / var2;
        }

        @Override
        protected boolean global(PhysicsConstraintData var1) {
            return var1.massGlobal;
        }
    }

    public static class PhysicsConstraintMixTimeline extends Animation.PhysicsConstraintTimeline {
        public PhysicsConstraintMixTimeline(int var1, int var2, int var3) {
            super(var1, var2, var3, Animation.Property.physicsConstraintMix);
        }

        @Override
        protected float setup(PhysicsConstraint var1) {
            return var1.data.mix;
        }

        @Override
        protected float get(PhysicsConstraint var1) {
            return var1.mix;
        }

        @Override
        protected void set(PhysicsConstraint var1, float var2) {
            var1.mix = var2;
        }

        @Override
        protected boolean global(PhysicsConstraintData var1) {
            return var1.mixGlobal;
        }
    }

    public static class PhysicsConstraintResetTimeline extends Animation.Timeline {
        private static final String[] propertyIds = new String[]{Integer.toString(Animation.Property.physicsConstraintReset.ordinal())};
        final int constraintIndex;

        public PhysicsConstraintResetTimeline(int var1, int var2) {
            super(var1, propertyIds);
            this.constraintIndex = var2;
        }

        public int getPhysicsConstraintIndex() {
            return this.constraintIndex;
        }

        @Override
        public int getFrameCount() {
            return this.frames.length;
        }

        public void setFrame(int var1, float var2) {
            this.frames[var1] = var2;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            PhysicsConstraint var8 = null;
            if (this.constraintIndex != -1) {
                var8 = var1.physicsConstraints.get(this.constraintIndex);
                if (!var8.active) {
                    return;
                }
            }

            float[] var9 = this.frames;
            if (var2 > var3) {
                this.apply(var1, var2, 2.1474836E9F, null, var5, var6, var7);
                var2 = -1.0F;
            } else if (var2 >= var9[var9.length - 1]) {
                return;
            }

            if (!(var3 < var9[0]) && (var2 < var9[0] || var3 >= var9[search(var9, var2) + 1])) {
                if (var8 != null) {
                    var8.reset();
                } else {
                    Object[] var10 = var1.physicsConstraints.items;
                    int var11 = 0;

                    for (int var12 = var1.physicsConstraints.size; var11 < var12; var11++) {
                        var8 = (PhysicsConstraint)var10[var11];
                        if (var8.active) {
                            var8.reset();
                        }
                    }
                }
            }
        }
    }

    public static class PhysicsConstraintStrengthTimeline extends Animation.PhysicsConstraintTimeline {
        public PhysicsConstraintStrengthTimeline(int var1, int var2, int var3) {
            super(var1, var2, var3, Animation.Property.physicsConstraintStrength);
        }

        @Override
        protected float setup(PhysicsConstraint var1) {
            return var1.data.strength;
        }

        @Override
        protected float get(PhysicsConstraint var1) {
            return var1.strength;
        }

        @Override
        protected void set(PhysicsConstraint var1, float var2) {
            var1.strength = var2;
        }

        @Override
        protected boolean global(PhysicsConstraintData var1) {
            return var1.strengthGlobal;
        }
    }

    public abstract static class PhysicsConstraintTimeline extends Animation.CurveTimeline1 {
        final int constraintIndex;

        public PhysicsConstraintTimeline(int var1, int var2, int var3, Animation.Property var4) {
            super(var1, var2, var4.ordinal() + "|" + var3);
            this.constraintIndex = var3;
        }

        public int getPhysicsConstraintIndex() {
            return this.constraintIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            if (this.constraintIndex == -1) {
                float var8 = var3 >= this.frames[0] ? this.getCurveValue(var3) : 0.0F;
                Object[] var9 = var1.physicsConstraints.items;
                int var10 = 0;

                for (int var11 = var1.physicsConstraints.size; var10 < var11; var10++) {
                    PhysicsConstraint var12 = (PhysicsConstraint)var9[var10];
                    if (var12.active && this.global(var12.data)) {
                        this.set(var12, this.getAbsoluteValue(var3, var5, var6, this.get(var12), this.setup(var12), var8));
                    }
                }
            } else {
                PhysicsConstraint var13 = var1.physicsConstraints.get(this.constraintIndex);
                if (var13.active) {
                    this.set(var13, this.getAbsoluteValue(var3, var5, var6, this.get(var13), this.setup(var13)));
                }
            }
        }

        protected abstract float setup(PhysicsConstraint var1);

        protected abstract float get(PhysicsConstraint var1);

        protected abstract void set(PhysicsConstraint var1, float var2);

        protected abstract boolean global(PhysicsConstraintData var1);
    }

    public static class PhysicsConstraintWindTimeline extends Animation.PhysicsConstraintTimeline {
        public PhysicsConstraintWindTimeline(int var1, int var2, int var3) {
            super(var1, var2, var3, Animation.Property.physicsConstraintWind);
        }

        @Override
        protected float setup(PhysicsConstraint var1) {
            return var1.data.wind;
        }

        @Override
        protected float get(PhysicsConstraint var1) {
            return var1.wind;
        }

        @Override
        protected void set(PhysicsConstraint var1, float var2) {
            var1.wind = var2;
        }

        @Override
        protected boolean global(PhysicsConstraintData var1) {
            return var1.windGlobal;
        }
    }

    private static enum Property {
        rotate,
        x,
        y,
        scaleX,
        scaleY,
        shearX,
        shearY,
        inherit,
        rgb,
        alpha,
        rgb2,
        attachment,
        deform,
        event,
        drawOrder,
        ikConstraint,
        transformConstraint,
        pathConstraintPosition,
        pathConstraintSpacing,
        pathConstraintMix,
        physicsConstraintInertia,
        physicsConstraintStrength,
        physicsConstraintDamping,
        physicsConstraintMass,
        physicsConstraintWind,
        physicsConstraintGravity,
        physicsConstraintMix,
        physicsConstraintReset,
        sequence;
    }

    public static class RGB2Timeline extends Animation.CurveTimeline implements Animation.SlotTimeline {
        public static final int ENTRIES = 7;
        private static final int R = 1;
        private static final int G = 2;
        private static final int B = 3;
        private static final int R2 = 4;
        private static final int G2 = 5;
        private static final int B2 = 6;
        final int slotIndex;

        public RGB2Timeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.rgb.ordinal() + "|" + var3, Animation.Property.rgb2.ordinal() + "|" + var3);
            this.slotIndex = var3;
        }

        @Override
        public int getFrameEntries() {
            return 7;
        }

        @Override
        public int getSlotIndex() {
            return this.slotIndex;
        }

        public void setFrame(int var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
            var1 *= 7;
            this.frames[var1] = var2;
            this.frames[var1 + 1] = var3;
            this.frames[var1 + 2] = var4;
            this.frames[var1 + 3] = var5;
            this.frames[var1 + 4] = var6;
            this.frames[var1 + 5] = var7;
            this.frames[var1 + 6] = var8;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Slot var8 = var1.slots.get(this.slotIndex);
            if (var8.bone.active) {
                float[] var9 = this.frames;
                Color var10 = var8.color;
                Color var11 = var8.darkColor;
                if (var3 < var9[0]) {
                    Color var12 = var8.data.color;
                    Color var13 = var8.data.darkColor;
                    switch (var6) {
                        case setup:
                            var10.r = var12.r;
                            var10.g = var12.g;
                            var10.b = var12.b;
                            var11.r = var13.r;
                            var11.g = var13.g;
                            var11.b = var13.b;
                            return;
                        case first:
                            var10.r = var10.r + (var12.r - var10.r) * var5;
                            var10.g = var10.g + (var12.g - var10.g) * var5;
                            var10.b = var10.b + (var12.b - var10.b) * var5;
                            var11.r = var11.r + (var13.r - var11.r) * var5;
                            var11.g = var11.g + (var13.g - var11.g) * var5;
                            var11.b = var11.b + (var13.b - var11.b) * var5;
                    }
                } else {
                    int var22 = search(var9, var3, 7);
                    int var23 = (int)this.curves[var22 / 7];
                    float var14;
                    float var15;
                    float var16;
                    float var17;
                    float var18;
                    float var19;
                    switch (var23) {
                        case 0:
                            float var20 = var9[var22];
                            var14 = var9[var22 + 1];
                            var15 = var9[var22 + 2];
                            var16 = var9[var22 + 3];
                            var17 = var9[var22 + 4];
                            var18 = var9[var22 + 5];
                            var19 = var9[var22 + 6];
                            float var21 = (var3 - var20) / (var9[var22 + 7] - var20);
                            var14 += (var9[var22 + 7 + 1] - var14) * var21;
                            var15 += (var9[var22 + 7 + 2] - var15) * var21;
                            var16 += (var9[var22 + 7 + 3] - var16) * var21;
                            var17 += (var9[var22 + 7 + 4] - var17) * var21;
                            var18 += (var9[var22 + 7 + 5] - var18) * var21;
                            var19 += (var9[var22 + 7 + 6] - var19) * var21;
                            break;
                        case 1:
                            var14 = var9[var22 + 1];
                            var15 = var9[var22 + 2];
                            var16 = var9[var22 + 3];
                            var17 = var9[var22 + 4];
                            var18 = var9[var22 + 5];
                            var19 = var9[var22 + 6];
                            break;
                        default:
                            var14 = this.getBezierValue(var3, var22, 1, var23 - 2);
                            var15 = this.getBezierValue(var3, var22, 2, var23 + 18 - 2);
                            var16 = this.getBezierValue(var3, var22, 3, var23 + 36 - 2);
                            var17 = this.getBezierValue(var3, var22, 4, var23 + 54 - 2);
                            var18 = this.getBezierValue(var3, var22, 5, var23 + 72 - 2);
                            var19 = this.getBezierValue(var3, var22, 6, var23 + 90 - 2);
                    }

                    if (var5 == 1.0F) {
                        var10.r = var14;
                        var10.g = var15;
                        var10.b = var16;
                        var11.r = var17;
                        var11.g = var18;
                        var11.b = var19;
                    } else {
                        if (var6 == Animation.MixBlend.setup) {
                            Color var30 = var8.data.color;
                            Color var31 = var8.data.darkColor;
                            var10.r = var30.r;
                            var10.g = var30.g;
                            var10.b = var30.b;
                            var11.r = var31.r;
                            var11.g = var31.g;
                            var11.b = var31.b;
                        }

                        var10.r = var10.r + (var14 - var10.r) * var5;
                        var10.g = var10.g + (var15 - var10.g) * var5;
                        var10.b = var10.b + (var16 - var10.b) * var5;
                        var11.r = var11.r + (var17 - var11.r) * var5;
                        var11.g = var11.g + (var18 - var11.g) * var5;
                        var11.b = var11.b + (var19 - var11.b) * var5;
                    }
                }
            }
        }
    }

    public static class RGBA2Timeline extends Animation.CurveTimeline implements Animation.SlotTimeline {
        public static final int ENTRIES = 8;
        private static final int R = 1;
        private static final int G = 2;
        private static final int B = 3;
        private static final int A = 4;
        private static final int R2 = 5;
        private static final int G2 = 6;
        private static final int B2 = 7;
        final int slotIndex;

        public RGBA2Timeline(int var1, int var2, int var3) {
            super(
                var1,
                var2,
                Animation.Property.rgb.ordinal() + "|" + var3,
                Animation.Property.alpha.ordinal() + "|" + var3,
                Animation.Property.rgb2.ordinal() + "|" + var3
            );
            this.slotIndex = var3;
        }

        @Override
        public int getFrameEntries() {
            return 8;
        }

        @Override
        public int getSlotIndex() {
            return this.slotIndex;
        }

        public void setFrame(int var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
            var1 <<= 3;
            this.frames[var1] = var2;
            this.frames[var1 + 1] = var3;
            this.frames[var1 + 2] = var4;
            this.frames[var1 + 3] = var5;
            this.frames[var1 + 4] = var6;
            this.frames[var1 + 5] = var7;
            this.frames[var1 + 6] = var8;
            this.frames[var1 + 7] = var9;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Slot var8 = var1.slots.get(this.slotIndex);
            if (var8.bone.active) {
                float[] var9 = this.frames;
                Color var10 = var8.color;
                Color var11 = var8.darkColor;
                if (var3 < var9[0]) {
                    Color var12 = var8.data.color;
                    Color var13 = var8.data.darkColor;
                    switch (var6) {
                        case setup:
                            var10.set(var12);
                            var11.r = var13.r;
                            var11.g = var13.g;
                            var11.b = var13.b;
                            return;
                        case first:
                            var10.add((var12.r - var10.r) * var5, (var12.g - var10.g) * var5, (var12.b - var10.b) * var5, (var12.a - var10.a) * var5);
                            var11.r = var11.r + (var13.r - var11.r) * var5;
                            var11.g = var11.g + (var13.g - var11.g) * var5;
                            var11.b = var11.b + (var13.b - var11.b) * var5;
                    }
                } else {
                    int var23 = search(var9, var3, 8);
                    int var24 = (int)this.curves[var23 >> 3];
                    float var14;
                    float var15;
                    float var16;
                    float var17;
                    float var18;
                    float var19;
                    float var20;
                    switch (var24) {
                        case 0:
                            float var21 = var9[var23];
                            var14 = var9[var23 + 1];
                            var15 = var9[var23 + 2];
                            var16 = var9[var23 + 3];
                            var17 = var9[var23 + 4];
                            var18 = var9[var23 + 5];
                            var19 = var9[var23 + 6];
                            var20 = var9[var23 + 7];
                            float var22 = (var3 - var21) / (var9[var23 + 8] - var21);
                            var14 += (var9[var23 + 8 + 1] - var14) * var22;
                            var15 += (var9[var23 + 8 + 2] - var15) * var22;
                            var16 += (var9[var23 + 8 + 3] - var16) * var22;
                            var17 += (var9[var23 + 8 + 4] - var17) * var22;
                            var18 += (var9[var23 + 8 + 5] - var18) * var22;
                            var19 += (var9[var23 + 8 + 6] - var19) * var22;
                            var20 += (var9[var23 + 8 + 7] - var20) * var22;
                            break;
                        case 1:
                            var14 = var9[var23 + 1];
                            var15 = var9[var23 + 2];
                            var16 = var9[var23 + 3];
                            var17 = var9[var23 + 4];
                            var18 = var9[var23 + 5];
                            var19 = var9[var23 + 6];
                            var20 = var9[var23 + 7];
                            break;
                        default:
                            var14 = this.getBezierValue(var3, var23, 1, var24 - 2);
                            var15 = this.getBezierValue(var3, var23, 2, var24 + 18 - 2);
                            var16 = this.getBezierValue(var3, var23, 3, var24 + 36 - 2);
                            var17 = this.getBezierValue(var3, var23, 4, var24 + 54 - 2);
                            var18 = this.getBezierValue(var3, var23, 5, var24 + 72 - 2);
                            var19 = this.getBezierValue(var3, var23, 6, var24 + 90 - 2);
                            var20 = this.getBezierValue(var3, var23, 7, var24 + 108 - 2);
                    }

                    if (var5 == 1.0F) {
                        var10.set(var14, var15, var16, var17);
                        var11.r = var18;
                        var11.g = var19;
                        var11.b = var20;
                    } else {
                        if (var6 == Animation.MixBlend.setup) {
                            var10.set(var8.data.color);
                            Color var32 = var8.data.darkColor;
                            var11.r = var32.r;
                            var11.g = var32.g;
                            var11.b = var32.b;
                        }

                        var10.add((var14 - var10.r) * var5, (var15 - var10.g) * var5, (var16 - var10.b) * var5, (var17 - var10.a) * var5);
                        var11.r = var11.r + (var18 - var11.r) * var5;
                        var11.g = var11.g + (var19 - var11.g) * var5;
                        var11.b = var11.b + (var20 - var11.b) * var5;
                    }
                }
            }
        }
    }

    public static class RGBATimeline extends Animation.CurveTimeline implements Animation.SlotTimeline {
        public static final int ENTRIES = 5;
        private static final int R = 1;
        private static final int G = 2;
        private static final int B = 3;
        private static final int A = 4;
        final int slotIndex;

        public RGBATimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.rgb.ordinal() + "|" + var3, Animation.Property.alpha.ordinal() + "|" + var3);
            this.slotIndex = var3;
        }

        @Override
        public int getFrameEntries() {
            return 5;
        }

        @Override
        public int getSlotIndex() {
            return this.slotIndex;
        }

        public void setFrame(int var1, float var2, float var3, float var4, float var5, float var6) {
            var1 *= 5;
            this.frames[var1] = var2;
            this.frames[var1 + 1] = var3;
            this.frames[var1 + 2] = var4;
            this.frames[var1 + 3] = var5;
            this.frames[var1 + 4] = var6;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Slot var8 = var1.slots.get(this.slotIndex);
            if (var8.bone.active) {
                float[] var9 = this.frames;
                Color var10 = var8.color;
                if (var3 < var9[0]) {
                    Color var11 = var8.data.color;
                    switch (var6) {
                        case setup:
                            var10.set(var11);
                            return;
                        case first:
                            var10.add((var11.r - var10.r) * var5, (var11.g - var10.g) * var5, (var11.b - var10.b) * var5, (var11.a - var10.a) * var5);
                    }
                } else {
                    int var19 = search(var9, var3, 5);
                    int var12 = (int)this.curves[var19 / 5];
                    float var13;
                    float var14;
                    float var15;
                    float var16;
                    switch (var12) {
                        case 0:
                            float var17 = var9[var19];
                            var13 = var9[var19 + 1];
                            var14 = var9[var19 + 2];
                            var15 = var9[var19 + 3];
                            var16 = var9[var19 + 4];
                            float var18 = (var3 - var17) / (var9[var19 + 5] - var17);
                            var13 += (var9[var19 + 5 + 1] - var13) * var18;
                            var14 += (var9[var19 + 5 + 2] - var14) * var18;
                            var15 += (var9[var19 + 5 + 3] - var15) * var18;
                            var16 += (var9[var19 + 5 + 4] - var16) * var18;
                            break;
                        case 1:
                            var13 = var9[var19 + 1];
                            var14 = var9[var19 + 2];
                            var15 = var9[var19 + 3];
                            var16 = var9[var19 + 4];
                            break;
                        default:
                            var13 = this.getBezierValue(var3, var19, 1, var12 - 2);
                            var14 = this.getBezierValue(var3, var19, 2, var12 + 18 - 2);
                            var15 = this.getBezierValue(var3, var19, 3, var12 + 36 - 2);
                            var16 = this.getBezierValue(var3, var19, 4, var12 + 54 - 2);
                    }

                    if (var5 == 1.0F) {
                        var10.set(var13, var14, var15, var16);
                    } else {
                        if (var6 == Animation.MixBlend.setup) {
                            var10.set(var8.data.color);
                        }

                        var10.add((var13 - var10.r) * var5, (var14 - var10.g) * var5, (var15 - var10.b) * var5, (var16 - var10.a) * var5);
                    }
                }
            }
        }
    }

    public static class RGBTimeline extends Animation.CurveTimeline implements Animation.SlotTimeline {
        public static final int ENTRIES = 4;
        private static final int R = 1;
        private static final int G = 2;
        private static final int B = 3;
        final int slotIndex;

        public RGBTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.rgb.ordinal() + "|" + var3);
            this.slotIndex = var3;
        }

        @Override
        public int getFrameEntries() {
            return 4;
        }

        @Override
        public int getSlotIndex() {
            return this.slotIndex;
        }

        public void setFrame(int var1, float var2, float var3, float var4, float var5) {
            var1 <<= 2;
            this.frames[var1] = var2;
            this.frames[var1 + 1] = var3;
            this.frames[var1 + 2] = var4;
            this.frames[var1 + 3] = var5;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Slot var8 = var1.slots.get(this.slotIndex);
            if (var8.bone.active) {
                float[] var9 = this.frames;
                Color var10 = var8.color;
                if (var3 < var9[0]) {
                    Color var11 = var8.data.color;
                    switch (var6) {
                        case setup:
                            var10.r = var11.r;
                            var10.g = var11.g;
                            var10.b = var11.b;
                            return;
                        case first:
                            var10.r = var10.r + (var11.r - var10.r) * var5;
                            var10.g = var10.g + (var11.g - var10.g) * var5;
                            var10.b = var10.b + (var11.b - var10.b) * var5;
                    }
                } else {
                    int var18 = search(var9, var3, 4);
                    int var12 = (int)this.curves[var18 >> 2];
                    float var13;
                    float var14;
                    float var15;
                    switch (var12) {
                        case 0:
                            float var16 = var9[var18];
                            var13 = var9[var18 + 1];
                            var14 = var9[var18 + 2];
                            var15 = var9[var18 + 3];
                            float var17 = (var3 - var16) / (var9[var18 + 4] - var16);
                            var13 += (var9[var18 + 4 + 1] - var13) * var17;
                            var14 += (var9[var18 + 4 + 2] - var14) * var17;
                            var15 += (var9[var18 + 4 + 3] - var15) * var17;
                            break;
                        case 1:
                            var13 = var9[var18 + 1];
                            var14 = var9[var18 + 2];
                            var15 = var9[var18 + 3];
                            break;
                        default:
                            var13 = this.getBezierValue(var3, var18, 1, var12 - 2);
                            var14 = this.getBezierValue(var3, var18, 2, var12 + 18 - 2);
                            var15 = this.getBezierValue(var3, var18, 3, var12 + 36 - 2);
                    }

                    if (var5 == 1.0F) {
                        var10.r = var13;
                        var10.g = var14;
                        var10.b = var15;
                    } else {
                        if (var6 == Animation.MixBlend.setup) {
                            Color var22 = var8.data.color;
                            var10.r = var22.r;
                            var10.g = var22.g;
                            var10.b = var22.b;
                        }

                        var10.r = var10.r + (var13 - var10.r) * var5;
                        var10.g = var10.g + (var14 - var10.g) * var5;
                        var10.b = var10.b + (var15 - var10.b) * var5;
                    }
                }
            }
        }
    }

    public static class RotateTimeline extends Animation.CurveTimeline1 implements Animation.BoneTimeline {
        final int boneIndex;

        public RotateTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.rotate.ordinal() + "|" + var3);
            this.boneIndex = var3;
        }

        @Override
        public int getBoneIndex() {
            return this.boneIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Bone var8 = var1.bones.get(this.boneIndex);
            if (var8.active) {
                var8.rotation = this.getRelativeValue(var3, var5, var6, var8.rotation, var8.data.rotation);
            }
        }
    }

    public static class ScaleTimeline extends Animation.CurveTimeline2 implements Animation.BoneTimeline {
        final int boneIndex;

        public ScaleTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.scaleX.ordinal() + "|" + var3, Animation.Property.scaleY.ordinal() + "|" + var3);
            this.boneIndex = var3;
        }

        @Override
        public int getBoneIndex() {
            return this.boneIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Bone var8 = var1.bones.get(this.boneIndex);
            if (var8.active) {
                float[] var9 = this.frames;
                if (var3 < var9[0]) {
                    switch (var6) {
                        case setup:
                            var8.scaleX = var8.data.scaleX;
                            var8.scaleY = var8.data.scaleY;
                            return;
                        case first:
                            var8.scaleX = var8.scaleX + (var8.data.scaleX - var8.scaleX) * var5;
                            var8.scaleY = var8.scaleY + (var8.data.scaleY - var8.scaleY) * var5;
                    }
                } else {
                    int var10 = search(var9, var3, 3);
                    int var11 = (int)this.curves[var10 / 3];
                    float var12;
                    float var13;
                    switch (var11) {
                        case 0:
                            float var14 = var9[var10];
                            var12 = var9[var10 + 1];
                            var13 = var9[var10 + 2];
                            float var15 = (var3 - var14) / (var9[var10 + 3] - var14);
                            var12 += (var9[var10 + 3 + 1] - var12) * var15;
                            var13 += (var9[var10 + 3 + 2] - var13) * var15;
                            break;
                        case 1:
                            var12 = var9[var10 + 1];
                            var13 = var9[var10 + 2];
                            break;
                        default:
                            var12 = this.getBezierValue(var3, var10, 1, var11 - 2);
                            var13 = this.getBezierValue(var3, var10, 2, var11 + 18 - 2);
                    }

                    var12 *= var8.data.scaleX;
                    var13 *= var8.data.scaleY;
                    if (var5 == 1.0F) {
                        if (var6 == Animation.MixBlend.add) {
                            var8.scaleX = var8.scaleX + (var12 - var8.data.scaleX);
                            var8.scaleY = var8.scaleY + (var13 - var8.data.scaleY);
                        } else {
                            var8.scaleX = var12;
                            var8.scaleY = var13;
                        }
                    } else if (var7 == Animation.MixDirection.out) {
                        switch (var6) {
                            case setup:
                                float var22 = var8.data.scaleX;
                                float var24 = var8.data.scaleY;
                                var8.scaleX = var22 + (Math.abs(var12) * Math.signum(var22) - var22) * var5;
                                var8.scaleY = var24 + (Math.abs(var13) * Math.signum(var24) - var24) * var5;
                                break;
                            case first:
                            case replace:
                                float var16 = var8.scaleX;
                                float var17 = var8.scaleY;
                                var8.scaleX = var16 + (Math.abs(var12) * Math.signum(var16) - var16) * var5;
                                var8.scaleY = var17 + (Math.abs(var13) * Math.signum(var17) - var17) * var5;
                                break;
                            case add:
                                var8.scaleX = var8.scaleX + (var12 - var8.data.scaleX) * var5;
                                var8.scaleY = var8.scaleY + (var13 - var8.data.scaleY) * var5;
                        }
                    } else {
                        switch (var6) {
                            case setup:
                                float var23 = Math.abs(var8.data.scaleX) * Math.signum(var12);
                                float var25 = Math.abs(var8.data.scaleY) * Math.signum(var13);
                                var8.scaleX = var23 + (var12 - var23) * var5;
                                var8.scaleY = var25 + (var13 - var25) * var5;
                                break;
                            case first:
                            case replace:
                                float var26 = Math.abs(var8.scaleX) * Math.signum(var12);
                                float var27 = Math.abs(var8.scaleY) * Math.signum(var13);
                                var8.scaleX = var26 + (var12 - var26) * var5;
                                var8.scaleY = var27 + (var13 - var27) * var5;
                                break;
                            case add:
                                var8.scaleX = var8.scaleX + (var12 - var8.data.scaleX) * var5;
                                var8.scaleY = var8.scaleY + (var13 - var8.data.scaleY) * var5;
                        }
                    }
                }
            }
        }
    }

    public static class ScaleXTimeline extends Animation.CurveTimeline1 implements Animation.BoneTimeline {
        final int boneIndex;

        public ScaleXTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.scaleX.ordinal() + "|" + var3);
            this.boneIndex = var3;
        }

        @Override
        public int getBoneIndex() {
            return this.boneIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Bone var8 = var1.bones.get(this.boneIndex);
            if (var8.active) {
                var8.scaleX = this.getScaleValue(var3, var5, var6, var7, var8.scaleX, var8.data.scaleX);
            }
        }
    }

    public static class ScaleYTimeline extends Animation.CurveTimeline1 implements Animation.BoneTimeline {
        final int boneIndex;

        public ScaleYTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.scaleY.ordinal() + "|" + var3);
            this.boneIndex = var3;
        }

        @Override
        public int getBoneIndex() {
            return this.boneIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Bone var8 = var1.bones.get(this.boneIndex);
            if (var8.active) {
                var8.scaleY = this.getScaleValue(var3, var5, var6, var7, var8.scaleY, var8.data.scaleY);
            }
        }
    }

    public static class SequenceTimeline extends Animation.Timeline implements Animation.SlotTimeline {
        public static final int ENTRIES = 3;
        private static final int MODE = 1;
        private static final int DELAY = 2;
        final int slotIndex;
        final HasTextureRegion attachment;

        public SequenceTimeline(int var1, int var2, Attachment var3) {
            super(var1, Animation.Property.sequence.ordinal() + "|" + var2 + "|" + ((HasTextureRegion)var3).getSequence().getId());
            this.slotIndex = var2;
            this.attachment = (HasTextureRegion)var3;
        }

        @Override
        public int getFrameEntries() {
            return 3;
        }

        @Override
        public int getSlotIndex() {
            return this.slotIndex;
        }

        public Attachment getAttachment() {
            return (Attachment)this.attachment;
        }

        public void setFrame(int var1, float var2, Sequence.SequenceMode var3, int var4, float var5) {
            var1 *= 3;
            this.frames[var1] = var2;
            this.frames[var1 + 1] = var3.ordinal() | var4 << 4;
            this.frames[var1 + 2] = var5;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Slot var8 = var1.slots.get(this.slotIndex);
            if (var8.bone.active) {
                Attachment var9 = var8.attachment;
                if (var9 == this.attachment || var9 instanceof VertexAttachment && ((VertexAttachment)var9).getTimelineAttachment() == this.attachment) {
                    Sequence var10 = ((HasTextureRegion)var9).getSequence();
                    if (var10 != null) {
                        if (var7 == Animation.MixDirection.out) {
                            if (var6 == Animation.MixBlend.setup) {
                                var8.setSequenceIndex(-1);
                            }
                        } else {
                            float[] var11 = this.frames;
                            if (!(var3 < var11[0])) {
                                int var12 = search(var11, var3, 3);
                                float var13 = var11[var12];
                                int var14 = (int)var11[var12 + 1];
                                float var15 = var11[var12 + 2];
                                int var16 = var14 >> 4;
                                int var17 = var10.getRegions().length;
                                Sequence.SequenceMode var18 = Sequence.SequenceMode.values[var14 & 15];
                                if (var18 != Sequence.SequenceMode.hold) {
                                    var16 = (int)(var16 + (var3 - var13) / var15 + 1.0E-4F);
                                    switch (var18) {
                                        case once:
                                            var16 = Math.min(var17 - 1, var16);
                                            break;
                                        case loop:
                                            var16 %= var17;
                                            break;
                                        case pingpong:
                                            int var19 = (var17 << 1) - 2;
                                            var16 = var19 == 0 ? 0 : var16 % var19;
                                            if (var16 >= var17) {
                                                var16 = var19 - var16;
                                            }
                                            break;
                                        case onceReverse:
                                            var16 = Math.max(var17 - 1 - var16, 0);
                                            break;
                                        case loopReverse:
                                            var16 = var17 - 1 - var16 % var17;
                                            break;
                                        case pingpongReverse:
                                            int var20 = (var17 << 1) - 2;
                                            var16 = var20 == 0 ? 0 : (var16 + var17 - 1) % var20;
                                            if (var16 >= var17) {
                                                var16 = var20 - var16;
                                            }
                                    }
                                }

                                var8.setSequenceIndex(var16);
                            } else if (var6 == Animation.MixBlend.setup || var6 == Animation.MixBlend.first) {
                                var8.setSequenceIndex(-1);
                            }
                        }
                    }
                }
            }
        }
    }

    public static class ShearTimeline extends Animation.CurveTimeline2 implements Animation.BoneTimeline {
        final int boneIndex;

        public ShearTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.shearX.ordinal() + "|" + var3, Animation.Property.shearY.ordinal() + "|" + var3);
            this.boneIndex = var3;
        }

        @Override
        public int getBoneIndex() {
            return this.boneIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Bone var8 = var1.bones.get(this.boneIndex);
            if (var8.active) {
                float[] var9 = this.frames;
                if (var3 < var9[0]) {
                    switch (var6) {
                        case setup:
                            var8.shearX = var8.data.shearX;
                            var8.shearY = var8.data.shearY;
                            return;
                        case first:
                            var8.shearX = var8.shearX + (var8.data.shearX - var8.shearX) * var5;
                            var8.shearY = var8.shearY + (var8.data.shearY - var8.shearY) * var5;
                    }
                } else {
                    int var10 = search(var9, var3, 3);
                    int var11 = (int)this.curves[var10 / 3];
                    float var12;
                    float var13;
                    switch (var11) {
                        case 0:
                            float var14 = var9[var10];
                            var12 = var9[var10 + 1];
                            var13 = var9[var10 + 2];
                            float var15 = (var3 - var14) / (var9[var10 + 3] - var14);
                            var12 += (var9[var10 + 3 + 1] - var12) * var15;
                            var13 += (var9[var10 + 3 + 2] - var13) * var15;
                            break;
                        case 1:
                            var12 = var9[var10 + 1];
                            var13 = var9[var10 + 2];
                            break;
                        default:
                            var12 = this.getBezierValue(var3, var10, 1, var11 - 2);
                            var13 = this.getBezierValue(var3, var10, 2, var11 + 18 - 2);
                    }

                    switch (var6) {
                        case setup:
                            var8.shearX = var8.data.shearX + var12 * var5;
                            var8.shearY = var8.data.shearY + var13 * var5;
                            break;
                        case first:
                        case replace:
                            var8.shearX = var8.shearX + (var8.data.shearX + var12 - var8.shearX) * var5;
                            var8.shearY = var8.shearY + (var8.data.shearY + var13 - var8.shearY) * var5;
                            break;
                        case add:
                            var8.shearX += var12 * var5;
                            var8.shearY += var13 * var5;
                    }
                }
            }
        }
    }

    public static class ShearXTimeline extends Animation.CurveTimeline1 implements Animation.BoneTimeline {
        final int boneIndex;

        public ShearXTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.shearX.ordinal() + "|" + var3);
            this.boneIndex = var3;
        }

        @Override
        public int getBoneIndex() {
            return this.boneIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Bone var8 = var1.bones.get(this.boneIndex);
            if (var8.active) {
                var8.shearX = this.getRelativeValue(var3, var5, var6, var8.shearX, var8.data.shearX);
            }
        }
    }

    public static class ShearYTimeline extends Animation.CurveTimeline1 implements Animation.BoneTimeline {
        final int boneIndex;

        public ShearYTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.shearY.ordinal() + "|" + var3);
            this.boneIndex = var3;
        }

        @Override
        public int getBoneIndex() {
            return this.boneIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Bone var8 = var1.bones.get(this.boneIndex);
            if (var8.active) {
                var8.shearY = this.getRelativeValue(var3, var5, var6, var8.shearY, var8.data.shearY);
            }
        }
    }

    public interface SlotTimeline {
        int getSlotIndex();
    }

    public abstract static class Timeline {
        private final String[] propertyIds;
        final float[] frames;

        public Timeline(int var1, String... var2) {
            if (var2 == null) {
                throw new IllegalArgumentException("propertyIds cannot be null.");
            } else {
                this.propertyIds = var2;
                this.frames = new float[var1 * this.getFrameEntries()];
            }
        }

        public String[] getPropertyIds() {
            return this.propertyIds;
        }

        public float[] getFrames() {
            return this.frames;
        }

        public int getFrameEntries() {
            return 1;
        }

        public int getFrameCount() {
            return this.frames.length / this.getFrameEntries();
        }

        public float getDuration() {
            return this.frames[this.frames.length - this.getFrameEntries()];
        }

        public abstract void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7);

        static int search(float[] var0, float var1) {
            int var2 = var0.length;

            for (int var3 = 1; var3 < var2; var3++) {
                if (var0[var3] > var1) {
                    return var3 - 1;
                }
            }

            return var2 - 1;
        }

        static int search(float[] var0, float var1, int var2) {
            int var3 = var0.length;

            for (int var4 = var2; var4 < var3; var4 += var2) {
                if (var0[var4] > var1) {
                    return var4 - var2;
                }
            }

            return var3 - var2;
        }
    }

    public static class TransformConstraintTimeline extends Animation.CurveTimeline {
        public static final int ENTRIES = 7;
        private static final int ROTATE = 1;
        private static final int X = 2;
        private static final int Y = 3;
        private static final int SCALEX = 4;
        private static final int SCALEY = 5;
        private static final int SHEARY = 6;
        final int constraintIndex;

        public TransformConstraintTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.transformConstraint.ordinal() + "|" + var3);
            this.constraintIndex = var3;
        }

        @Override
        public int getFrameEntries() {
            return 7;
        }

        public int getTransformConstraintIndex() {
            return this.constraintIndex;
        }

        public void setFrame(int var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
            var1 *= 7;
            this.frames[var1] = var2;
            this.frames[var1 + 1] = var3;
            this.frames[var1 + 2] = var4;
            this.frames[var1 + 3] = var5;
            this.frames[var1 + 4] = var6;
            this.frames[var1 + 5] = var7;
            this.frames[var1 + 6] = var8;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            TransformConstraint var8 = var1.transformConstraints.get(this.constraintIndex);
            if (var8.active) {
                float[] var9 = this.frames;
                if (var3 < var9[0]) {
                    TransformConstraintData var10 = var8.data;
                    switch (var6) {
                        case setup:
                            var8.mixRotate = var10.mixRotate;
                            var8.mixX = var10.mixX;
                            var8.mixY = var10.mixY;
                            var8.mixScaleX = var10.mixScaleX;
                            var8.mixScaleY = var10.mixScaleY;
                            var8.mixShearY = var10.mixShearY;
                            return;
                        case first:
                            var8.mixRotate = var8.mixRotate + (var10.mixRotate - var8.mixRotate) * var5;
                            var8.mixX = var8.mixX + (var10.mixX - var8.mixX) * var5;
                            var8.mixY = var8.mixY + (var10.mixY - var8.mixY) * var5;
                            var8.mixScaleX = var8.mixScaleX + (var10.mixScaleX - var8.mixScaleX) * var5;
                            var8.mixScaleY = var8.mixScaleY + (var10.mixScaleY - var8.mixScaleY) * var5;
                            var8.mixShearY = var8.mixShearY + (var10.mixShearY - var8.mixShearY) * var5;
                    }
                } else {
                    int var20 = search(var9, var3, 7);
                    int var11 = (int)this.curves[var20 / 7];
                    float var12;
                    float var13;
                    float var14;
                    float var15;
                    float var16;
                    float var17;
                    switch (var11) {
                        case 0:
                            float var18 = var9[var20];
                            var12 = var9[var20 + 1];
                            var13 = var9[var20 + 2];
                            var14 = var9[var20 + 3];
                            var15 = var9[var20 + 4];
                            var16 = var9[var20 + 5];
                            var17 = var9[var20 + 6];
                            float var19 = (var3 - var18) / (var9[var20 + 7] - var18);
                            var12 += (var9[var20 + 7 + 1] - var12) * var19;
                            var13 += (var9[var20 + 7 + 2] - var13) * var19;
                            var14 += (var9[var20 + 7 + 3] - var14) * var19;
                            var15 += (var9[var20 + 7 + 4] - var15) * var19;
                            var16 += (var9[var20 + 7 + 5] - var16) * var19;
                            var17 += (var9[var20 + 7 + 6] - var17) * var19;
                            break;
                        case 1:
                            var12 = var9[var20 + 1];
                            var13 = var9[var20 + 2];
                            var14 = var9[var20 + 3];
                            var15 = var9[var20 + 4];
                            var16 = var9[var20 + 5];
                            var17 = var9[var20 + 6];
                            break;
                        default:
                            var12 = this.getBezierValue(var3, var20, 1, var11 - 2);
                            var13 = this.getBezierValue(var3, var20, 2, var11 + 18 - 2);
                            var14 = this.getBezierValue(var3, var20, 3, var11 + 36 - 2);
                            var15 = this.getBezierValue(var3, var20, 4, var11 + 54 - 2);
                            var16 = this.getBezierValue(var3, var20, 5, var11 + 72 - 2);
                            var17 = this.getBezierValue(var3, var20, 6, var11 + 90 - 2);
                    }

                    if (var6 == Animation.MixBlend.setup) {
                        TransformConstraintData var27 = var8.data;
                        var8.mixRotate = var27.mixRotate + (var12 - var27.mixRotate) * var5;
                        var8.mixX = var27.mixX + (var13 - var27.mixX) * var5;
                        var8.mixY = var27.mixY + (var14 - var27.mixY) * var5;
                        var8.mixScaleX = var27.mixScaleX + (var15 - var27.mixScaleX) * var5;
                        var8.mixScaleY = var27.mixScaleY + (var16 - var27.mixScaleY) * var5;
                        var8.mixShearY = var27.mixShearY + (var17 - var27.mixShearY) * var5;
                    } else {
                        var8.mixRotate = var8.mixRotate + (var12 - var8.mixRotate) * var5;
                        var8.mixX = var8.mixX + (var13 - var8.mixX) * var5;
                        var8.mixY = var8.mixY + (var14 - var8.mixY) * var5;
                        var8.mixScaleX = var8.mixScaleX + (var15 - var8.mixScaleX) * var5;
                        var8.mixScaleY = var8.mixScaleY + (var16 - var8.mixScaleY) * var5;
                        var8.mixShearY = var8.mixShearY + (var17 - var8.mixShearY) * var5;
                    }
                }
            }
        }
    }

    public static class TranslateTimeline extends Animation.CurveTimeline2 implements Animation.BoneTimeline {
        final int boneIndex;

        public TranslateTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.x.ordinal() + "|" + var3, Animation.Property.y.ordinal() + "|" + var3);
            this.boneIndex = var3;
        }

        @Override
        public int getBoneIndex() {
            return this.boneIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Bone var8 = var1.bones.get(this.boneIndex);
            if (var8.active) {
                float[] var9 = this.frames;
                if (var3 < var9[0]) {
                    switch (var6) {
                        case setup:
                            var8.x = var8.data.x;
                            var8.y = var8.data.y;
                            return;
                        case first:
                            var8.x = var8.x + (var8.data.x - var8.x) * var5;
                            var8.y = var8.y + (var8.data.y - var8.y) * var5;
                    }
                } else {
                    int var10 = search(var9, var3, 3);
                    int var11 = (int)this.curves[var10 / 3];
                    float var12;
                    float var13;
                    switch (var11) {
                        case 0:
                            float var14 = var9[var10];
                            var12 = var9[var10 + 1];
                            var13 = var9[var10 + 2];
                            float var15 = (var3 - var14) / (var9[var10 + 3] - var14);
                            var12 += (var9[var10 + 3 + 1] - var12) * var15;
                            var13 += (var9[var10 + 3 + 2] - var13) * var15;
                            break;
                        case 1:
                            var12 = var9[var10 + 1];
                            var13 = var9[var10 + 2];
                            break;
                        default:
                            var12 = this.getBezierValue(var3, var10, 1, var11 - 2);
                            var13 = this.getBezierValue(var3, var10, 2, var11 + 18 - 2);
                    }

                    switch (var6) {
                        case setup:
                            var8.x = var8.data.x + var12 * var5;
                            var8.y = var8.data.y + var13 * var5;
                            break;
                        case first:
                        case replace:
                            var8.x = var8.x + (var8.data.x + var12 - var8.x) * var5;
                            var8.y = var8.y + (var8.data.y + var13 - var8.y) * var5;
                            break;
                        case add:
                            var8.x += var12 * var5;
                            var8.y += var13 * var5;
                    }
                }
            }
        }
    }

    public static class TranslateXTimeline extends Animation.CurveTimeline1 implements Animation.BoneTimeline {
        final int boneIndex;

        public TranslateXTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.x.ordinal() + "|" + var3);
            this.boneIndex = var3;
        }

        @Override
        public int getBoneIndex() {
            return this.boneIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Bone var8 = var1.bones.get(this.boneIndex);
            if (var8.active) {
                var8.x = this.getRelativeValue(var3, var5, var6, var8.x, var8.data.x);
            }
        }
    }

    public static class TranslateYTimeline extends Animation.CurveTimeline1 implements Animation.BoneTimeline {
        final int boneIndex;

        public TranslateYTimeline(int var1, int var2, int var3) {
            super(var1, var2, Animation.Property.y.ordinal() + "|" + var3);
            this.boneIndex = var3;
        }

        @Override
        public int getBoneIndex() {
            return this.boneIndex;
        }

        @Override
        public void apply(Skeleton var1, float var2, float var3, Array<Event> var4, float var5, Animation.MixBlend var6, Animation.MixDirection var7) {
            Bone var8 = var1.bones.get(this.boneIndex);
            if (var8.active) {
                var8.y = this.getRelativeValue(var3, var5, var6, var8.y, var8.data.y);
            }
        }
    }
}
