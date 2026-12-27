package s2regents.spine42.attachments;

import com.badlogic.gdx.utils.FloatArray;
import s2regents.spine42.Bone;
import s2regents.spine42.Slot;
import s2regents.spine42.utils.SpineUtils;

public abstract class VertexAttachment extends Attachment {
    private static int nextID;
    private final int id = nextID();
    Attachment timelineAttachment = this;
    int[] bones;
    float[] vertices;
    int worldVerticesLength;

    public VertexAttachment(String var1) {
        super(var1);
    }

    public VertexAttachment(VertexAttachment var1) {
        super(var1);
        this.timelineAttachment = var1.timelineAttachment;
        if (var1.bones != null) {
            this.bones = new int[var1.bones.length];
            SpineUtils.arraycopy(var1.bones, 0, this.bones, 0, this.bones.length);
        } else {
            this.bones = null;
        }

        if (var1.vertices != null) {
            this.vertices = new float[var1.vertices.length];
            SpineUtils.arraycopy(var1.vertices, 0, this.vertices, 0, this.vertices.length);
        } else {
            this.vertices = null;
        }

        this.worldVerticesLength = var1.worldVerticesLength;
    }

    public void computeWorldVertices(Slot var1, int var2, int var3, float[] var4, int var5, int var6) {
        var3 = var5 + (var3 >> 1) * var6;
        FloatArray var7 = var1.getDeform();
        float[] var8 = this.vertices;
        int[] var9 = this.bones;
        if (var9 == null) {
            if (var7.size > 0) {
                var8 = var7.items;
            }

            Bone var10 = var1.getBone();
            float var11 = var10.getWorldX();
            float var12 = var10.getWorldY();
            float var13 = var10.getA();
            float var14 = var10.getB();
            float var15 = var10.getC();
            float var16 = var10.getD();
            int var17 = var2;

            for (int var18 = var5; var18 < var3; var18 += var6) {
                float var19 = var8[var17];
                float var20 = var8[var17 + 1];
                var4[var18] = var19 * var13 + var20 * var14 + var11;
                var4[var18 + 1] = var19 * var15 + var20 * var16 + var12;
                var17 += 2;
            }
        } else {
            int var26 = 0;
            int var27 = 0;

            for (int var28 = 0; var28 < var2; var28 += 2) {
                int var30 = var9[var26];
                var26 += var30 + 1;
                var27 += var30;
            }

            Object[] var29 = var1.getSkeleton().getBones().items;
            if (var7.size == 0) {
                int var31 = var5;

                for (int var33 = var27 * 3; var31 < var3; var31 += var6) {
                    float var35 = 0.0F;
                    float var37 = 0.0F;
                    int var39 = var9[var26++];

                    for (int var41 = var39 + var26; var26 < var41; var33 += 3) {
                        Bone var43 = (Bone)var29[var9[var26]];
                        float var45 = var8[var33];
                        float var21 = var8[var33 + 1];
                        float var22 = var8[var33 + 2];
                        var35 += (var45 * var43.getA() + var21 * var43.getB() + var43.getWorldX()) * var22;
                        var37 += (var45 * var43.getC() + var21 * var43.getD() + var43.getWorldY()) * var22;
                        var26++;
                    }

                    var4[var31] = var35;
                    var4[var31 + 1] = var37;
                }
            } else {
                float[] var32 = var7.items;
                int var34 = var5;
                int var36 = var27 * 3;

                for (int var38 = var27 << 1; var34 < var3; var34 += var6) {
                    float var40 = 0.0F;
                    float var42 = 0.0F;
                    int var44 = var9[var26++];

                    for (int var46 = var44 + var26; var26 < var46; var38 += 2) {
                        Bone var47 = (Bone)var29[var9[var26]];
                        float var48 = var8[var36] + var32[var38];
                        float var23 = var8[var36 + 1] + var32[var38 + 1];
                        float var24 = var8[var36 + 2];
                        var40 += (var48 * var47.getA() + var23 * var47.getB() + var47.getWorldX()) * var24;
                        var42 += (var48 * var47.getC() + var23 * var47.getD() + var47.getWorldY()) * var24;
                        var26++;
                        var36 += 3;
                    }

                    var4[var34] = var40;
                    var4[var34 + 1] = var42;
                }
            }
        }
    }

    public int[] getBones() {
        return this.bones;
    }

    public void setBones(int[] var1) {
        this.bones = var1;
    }

    public float[] getVertices() {
        return this.vertices;
    }

    public void setVertices(float[] var1) {
        this.vertices = var1;
    }

    public int getWorldVerticesLength() {
        return this.worldVerticesLength;
    }

    public void setWorldVerticesLength(int var1) {
        this.worldVerticesLength = var1;
    }

    public Attachment getTimelineAttachment() {
        return this.timelineAttachment;
    }

    public void setTimelineAttachment(Attachment var1) {
        this.timelineAttachment = var1;
    }

    public int getId() {
        return this.id;
    }

    private static synchronized int nextID() {
        return nextID++;
    }
}
