package s2regents.spine42;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.DataInput;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.SerializationException;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import s2regents.spine42.attachments.Attachment;
import s2regents.spine42.attachments.AttachmentLoader;
import s2regents.spine42.attachments.AttachmentType;
import s2regents.spine42.attachments.BoundingBoxAttachment;
import s2regents.spine42.attachments.ClippingAttachment;
import s2regents.spine42.attachments.MeshAttachment;
import s2regents.spine42.attachments.PathAttachment;
import s2regents.spine42.attachments.PointAttachment;
import s2regents.spine42.attachments.RegionAttachment;
import s2regents.spine42.attachments.Sequence;
import s2regents.spine42.attachments.VertexAttachment;

public class SkeletonBinary extends SkeletonLoader {
    public static final int BONE_ROTATE = 0;
    public static final int BONE_TRANSLATE = 1;
    public static final int BONE_TRANSLATEX = 2;
    public static final int BONE_TRANSLATEY = 3;
    public static final int BONE_SCALE = 4;
    public static final int BONE_SCALEX = 5;
    public static final int BONE_SCALEY = 6;
    public static final int BONE_SHEAR = 7;
    public static final int BONE_SHEARX = 8;
    public static final int BONE_SHEARY = 9;
    public static final int BONE_INHERIT = 10;
    public static final int SLOT_ATTACHMENT = 0;
    public static final int SLOT_RGBA = 1;
    public static final int SLOT_RGB = 2;
    public static final int SLOT_RGBA2 = 3;
    public static final int SLOT_RGB2 = 4;
    public static final int SLOT_ALPHA = 5;
    public static final int ATTACHMENT_DEFORM = 0;
    public static final int ATTACHMENT_SEQUENCE = 1;
    public static final int PATH_POSITION = 0;
    public static final int PATH_SPACING = 1;
    public static final int PATH_MIX = 2;
    public static final int PHYSICS_INERTIA = 0;
    public static final int PHYSICS_STRENGTH = 1;
    public static final int PHYSICS_DAMPING = 2;
    public static final int PHYSICS_MASS = 4;
    public static final int PHYSICS_WIND = 5;
    public static final int PHYSICS_GRAVITY = 6;
    public static final int PHYSICS_MIX = 7;
    public static final int PHYSICS_RESET = 8;
    public static final int CURVE_LINEAR = 0;
    public static final int CURVE_STEPPED = 1;
    public static final int CURVE_BEZIER = 2;
    private final Array<SkeletonBinary.LinkedMesh> linkedMeshes = new Array<>();

    public SkeletonBinary(AttachmentLoader var1) {
        super(var1);
    }

    public SkeletonBinary(TextureAtlas var1) {
        super(var1);
    }

    @Override
    public SkeletonData readSkeletonData(FileHandle var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("file cannot be null.");
        } else {
            SkeletonData var2 = this.readSkeletonData(var1.read());
            var2.name = var1.nameWithoutExtension();
            return var2;
        }
    }

    @Override
    public SkeletonData readSkeletonData(InputStream var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("dataInput cannot be null.");
        } else {
            float var2 = this.scale;
            SkeletonBinary.SkeletonInput var3 = new SkeletonBinary.SkeletonInput(var1);
            SkeletonData var4 = new SkeletonData();

            try {
                long var5 = var3.readLong();
                var4.hash = var5 == 0L ? null : Long.toString(var5);
                var4.version = var3.readString();
                if (var4.version.isEmpty()) {
                    var4.version = null;
                }

                var4.x = var3.readFloat();
                var4.y = var3.readFloat();
                var4.width = var3.readFloat();
                var4.height = var3.readFloat();
                var4.referenceScale = var3.readFloat() * var2;
                boolean var7 = var3.readBoolean();
                if (var7) {
                    var4.fps = var3.readFloat();
                    var4.imagesPath = var3.readString();
                    if (var4.imagesPath.isEmpty()) {
                        var4.imagesPath = null;
                    }

                    var4.audioPath = var3.readString();
                    if (var4.audioPath.isEmpty()) {
                        var4.audioPath = null;
                    }
                }

                int var8;
                String[] var9 = var3.strings = new String[var8 = var3.readInt(true)];

                for (int var10 = 0; var10 < var8; var10++) {
                    var9[var10] = var3.readString();
                }

                Object[] var42 = var4.bones.setSize(var8 = var3.readInt(true));

                for (int var11 = 0; var11 < var8; var11++) {
                    String var12 = var3.readString();
                    BoneData var13 = var11 == 0 ? null : (BoneData)var42[var3.readInt(true)];
                    BoneData var14 = new BoneData(var11, var12, var13);
                    var14.rotation = var3.readFloat();
                    var14.x = var3.readFloat() * var2;
                    var14.y = var3.readFloat() * var2;
                    var14.scaleX = var3.readFloat();
                    var14.scaleY = var3.readFloat();
                    var14.shearX = var3.readFloat();
                    var14.shearY = var3.readFloat();
                    var14.length = var3.readFloat() * var2;
                    var14.inherit = BoneData.Inherit.values[var3.readByte()];
                    var14.skinRequired = var3.readBoolean();
                    if (var7) {
                        Color.rgba8888ToColor(var14.color, var3.readInt());
                        var14.icon = var3.readString();
                        var14.visible = var3.readBoolean();
                    }

                    var42[var11] = var14;
                }

                Object[] var43 = var4.slots.setSize(var8 = var3.readInt(true));

                for (int var44 = 0; var44 < var8; var44++) {
                    String var46 = var3.readString();
                    BoneData var49 = (BoneData)var42[var3.readInt(true)];
                    SlotData var15 = new SlotData(var44, var46, var49);
                    Color.rgba8888ToColor(var15.color, var3.readInt());
                    int var16 = var3.readInt();
                    if (var16 != -1) {
                        Color.rgb888ToColor(var15.darkColor = new Color(), var16);
                    }

                    var15.attachmentName = var3.readStringRef();
                    var15.blendMode = BlendMode.values[var3.readInt(true)];
                    if (var7) {
                        var15.visible = var3.readBoolean();
                    }

                    var43[var44] = var15;
                }

                Object[] var45 = var4.ikConstraints.setSize(var8 = var3.readInt(true));

                for (int var47 = 0; var47 < var8; var47++) {
                    IkConstraintData var50 = new IkConstraintData(var3.readString());
                    var50.order = var3.readInt(true);
                    int var53;
                    Object[] var57 = var50.bones.setSize(var53 = var3.readInt(true));

                    for (int var17 = 0; var17 < var53; var17++) {
                        var57[var17] = var42[var3.readInt(true)];
                    }

                    var50.target = (BoneData)var42[var3.readInt(true)];
                    int var62 = var3.read();
                    var50.skinRequired = (var62 & 1) != 0;
                    var50.bendDirection = (var62 & 2) != 0 ? 1 : -1;
                    var50.compress = (var62 & 4) != 0;
                    var50.stretch = (var62 & 8) != 0;
                    var50.uniform = (var62 & 16) != 0;
                    if ((var62 & 32) != 0) {
                        var50.mix = (var62 & 64) != 0 ? var3.readFloat() : 1.0F;
                    }

                    if ((var62 & 128) != 0) {
                        var50.softness = var3.readFloat() * var2;
                    }

                    var45[var47] = var50;
                }

                Object[] var48 = var4.transformConstraints.setSize(var8 = var3.readInt(true));

                for (int var51 = 0; var51 < var8; var51++) {
                    TransformConstraintData var54 = new TransformConstraintData(var3.readString());
                    var54.order = var3.readInt(true);
                    int var58;
                    Object[] var63 = var54.bones.setSize(var58 = var3.readInt(true));

                    for (int var18 = 0; var18 < var58; var18++) {
                        var63[var18] = var42[var3.readInt(true)];
                    }

                    var54.target = (BoneData)var42[var3.readInt(true)];
                    int var67 = var3.read();
                    var54.skinRequired = (var67 & 1) != 0;
                    var54.local = (var67 & 2) != 0;
                    var54.relative = (var67 & 4) != 0;
                    if ((var67 & 8) != 0) {
                        var54.offsetRotation = var3.readFloat();
                    }

                    if ((var67 & 16) != 0) {
                        var54.offsetX = var3.readFloat() * var2;
                    }

                    if ((var67 & 32) != 0) {
                        var54.offsetY = var3.readFloat() * var2;
                    }

                    if ((var67 & 64) != 0) {
                        var54.offsetScaleX = var3.readFloat();
                    }

                    if ((var67 & 128) != 0) {
                        var54.offsetScaleY = var3.readFloat();
                    }

                    var67 = var3.read();
                    if ((var67 & 1) != 0) {
                        var54.offsetShearY = var3.readFloat();
                    }

                    if ((var67 & 2) != 0) {
                        var54.mixRotate = var3.readFloat();
                    }

                    if ((var67 & 4) != 0) {
                        var54.mixX = var3.readFloat();
                    }

                    if ((var67 & 8) != 0) {
                        var54.mixY = var3.readFloat();
                    }

                    if ((var67 & 16) != 0) {
                        var54.mixScaleX = var3.readFloat();
                    }

                    if ((var67 & 32) != 0) {
                        var54.mixScaleY = var3.readFloat();
                    }

                    if ((var67 & 64) != 0) {
                        var54.mixShearY = var3.readFloat();
                    }

                    var48[var51] = var54;
                }

                Object[] var52 = var4.pathConstraints.setSize(var8 = var3.readInt(true));

                for (int var55 = 0; var55 < var8; var55++) {
                    PathConstraintData var59 = new PathConstraintData(var3.readString());
                    var59.order = var3.readInt(true);
                    var59.skinRequired = var3.readBoolean();
                    int var64;
                    Object[] var69 = var59.bones.setSize(var64 = var3.readInt(true));

                    for (int var19 = 0; var19 < var64; var19++) {
                        var69[var19] = var42[var3.readInt(true)];
                    }

                    var59.target = (SlotData)var43[var3.readInt(true)];
                    int var74 = var3.read();
                    var59.positionMode = PathConstraintData.PositionMode.values[var74 & 1];
                    var59.spacingMode = PathConstraintData.SpacingMode.values[var74 >> 1 & 3];
                    var59.rotateMode = PathConstraintData.RotateMode.values[var74 >> 3 & 3];
                    if ((var74 & 128) != 0) {
                        var59.offsetRotation = var3.readFloat();
                    }

                    var59.position = var3.readFloat();
                    if (var59.positionMode == PathConstraintData.PositionMode.fixed) {
                        var59.position *= var2;
                    }

                    var59.spacing = var3.readFloat();
                    if (var59.spacingMode == PathConstraintData.SpacingMode.length || var59.spacingMode == PathConstraintData.SpacingMode.fixed) {
                        var59.spacing *= var2;
                    }

                    var59.mixRotate = var3.readFloat();
                    var59.mixX = var3.readFloat();
                    var59.mixY = var3.readFloat();
                    var52[var55] = var59;
                }

                Object[] var56 = var4.physicsConstraints.setSize(var8 = var3.readInt(true));

                for (int var60 = 0; var60 < var8; var60++) {
                    PhysicsConstraintData var65 = new PhysicsConstraintData(var3.readString());
                    var65.order = var3.readInt(true);
                    var65.bone = (BoneData)var42[var3.readInt(true)];
                    int var70 = var3.read();
                    var65.skinRequired = (var70 & 1) != 0;
                    if ((var70 & 2) != 0) {
                        var65.x = var3.readFloat();
                    }

                    if ((var70 & 4) != 0) {
                        var65.y = var3.readFloat();
                    }

                    if ((var70 & 8) != 0) {
                        var65.rotate = var3.readFloat();
                    }

                    if ((var70 & 16) != 0) {
                        var65.scaleX = var3.readFloat();
                    }

                    if ((var70 & 32) != 0) {
                        var65.shearX = var3.readFloat();
                    }

                    var65.limit = ((var70 & 64) != 0 ? var3.readFloat() : 5000.0F) * var2;
                    var65.step = 1.0F / var3.readUnsignedByte();
                    var65.inertia = var3.readFloat();
                    var65.strength = var3.readFloat();
                    var65.damping = var3.readFloat();
                    var65.massInverse = (var70 & 128) != 0 ? var3.readFloat() : 1.0F;
                    var65.wind = var3.readFloat();
                    var65.gravity = var3.readFloat();
                    var70 = var3.read();
                    if ((var70 & 1) != 0) {
                        var65.inertiaGlobal = true;
                    }

                    if ((var70 & 2) != 0) {
                        var65.strengthGlobal = true;
                    }

                    if ((var70 & 4) != 0) {
                        var65.dampingGlobal = true;
                    }

                    if ((var70 & 8) != 0) {
                        var65.massGlobal = true;
                    }

                    if ((var70 & 16) != 0) {
                        var65.windGlobal = true;
                    }

                    if ((var70 & 32) != 0) {
                        var65.gravityGlobal = true;
                    }

                    if ((var70 & 64) != 0) {
                        var65.mixGlobal = true;
                    }

                    var65.mix = (var70 & 128) != 0 ? var3.readFloat() : 1.0F;
                    var56[var60] = var65;
                }

                Skin var61 = this.readSkin(var3, var4, true, var7);
                if (var61 != null) {
                    var4.defaultSkin = var61;
                    var4.skins.add(var61);
                }

                int var66 = var4.skins.size;

                for (Object[] var72 = var4.skins.setSize(var8 = var66 + var3.readInt(true)); var66 < var8; var66++) {
                    var72[var66] = this.readSkin(var3, var4, false, var7);
                }

                var8 = this.linkedMeshes.size;
                Object[] var73 = this.linkedMeshes.items;

                for (int var75 = 0; var75 < var8; var75++) {
                    SkeletonBinary.LinkedMesh var20 = (SkeletonBinary.LinkedMesh)var73[var75];
                    Skin var21 = var4.skins.get(var20.skinIndex);
                    Attachment var22 = var21.getAttachment(var20.slotIndex, var20.parent);
                    if (var22 == null) {
                        throw new SerializationException("Parent mesh not found: " + var20.parent);
                    }

                    var20.mesh.setTimelineAttachment((Attachment)(var20.inheritTimelines ? (VertexAttachment)var22 : var20.mesh));
                    var20.mesh.setParentMesh((MeshAttachment)var22);
                    if (var20.mesh.getSequence() == null) {
                        var20.mesh.updateRegion();
                    }
                }

                this.linkedMeshes.clear();
                Object[] var76 = var4.events.setSize(var8 = var3.readInt(true));

                for (int var77 = 0; var77 < var8; var77++) {
                    EventData var79 = new EventData(var3.readString());
                    var79.intValue = var3.readInt(false);
                    var79.floatValue = var3.readFloat();
                    var79.stringValue = var3.readString();
                    var79.audioPath = var3.readString();
                    if (var79.audioPath != null) {
                        var79.volume = var3.readFloat();
                        var79.balance = var3.readFloat();
                    }

                    var76[var77] = var79;
                }

                Object[] var78 = var4.animations.setSize(var8 = var3.readInt(true));

                for (int var80 = 0; var80 < var8; var80++) {
                    var78[var80] = this.readAnimation(var3, var3.readString(), var4);
                }
            } catch (IOException var30) {
                throw new SerializationException("Error reading skeleton file.", var30);
            } finally {
                try {
                    var3.close();
                } catch (IOException var29) {
                }
            }

            return var4;
        }
    }

    private Skin readSkin(SkeletonBinary.SkeletonInput var1, SkeletonData var2, boolean var3, boolean var4) throws IOException {
        Skin var5;
        int var6;
        if (var3) {
            var6 = var1.readInt(true);
            if (var6 == 0) {
                return null;
            }

            var5 = new Skin("default");
        } else {
            var5 = new Skin(var1.readString());
            if (var4) {
                Color.rgba8888ToColor(var5.color, var1.readInt());
            }

            Object[] var7 = var5.bones.setSize(var1.readInt(true));
            Object[] var8 = var2.bones.items;
            int var9 = 0;

            for (int var10 = var5.bones.size; var9 < var10; var9++) {
                var7[var9] = var8[var1.readInt(true)];
            }

            var8 = var2.ikConstraints.items;
            var9 = 0;

            for (int var24 = var1.readInt(true); var9 < var24; var9++) {
                var5.constraints.add((ConstraintData)var8[var1.readInt(true)]);
            }

            var8 = var2.transformConstraints.items;
            var9 = 0;

            for (int var25 = var1.readInt(true); var9 < var25; var9++) {
                var5.constraints.add((ConstraintData)var8[var1.readInt(true)]);
            }

            var8 = var2.pathConstraints.items;
            var9 = 0;

            for (int var26 = var1.readInt(true); var9 < var26; var9++) {
                var5.constraints.add((ConstraintData)var8[var1.readInt(true)]);
            }

            var8 = var2.physicsConstraints.items;
            var9 = 0;

            for (int var27 = var1.readInt(true); var9 < var27; var9++) {
                var5.constraints.add((ConstraintData)var8[var1.readInt(true)]);
            }

            var5.constraints.shrink();
            var6 = var1.readInt(true);
        }

        for (int var13 = 0; var13 < var6; var13++) {
            int var18 = var1.readInt(true);
            int var23 = 0;

            for (int var28 = var1.readInt(true); var23 < var28; var23++) {
                String var11 = var1.readStringRef();
                Attachment var12 = this.readAttachment(var1, var2, var5, var18, var11, var4);
                if (var12 != null) {
                    var5.setAttachment(var18, var11, var12);
                }
            }
        }

        return var5;
    }

    private Attachment readAttachment(SkeletonBinary.SkeletonInput var1, SkeletonData var2, Skin var3, int var4, String var5, boolean var6) throws IOException {
        float var7 = this.scale;
        byte var8 = var1.readByte();
        String var9 = (var8 & 8) != 0 ? var1.readStringRef() : var5;
        switch (AttachmentType.values[var8 & 7]) {
            case region:
                String var10 = (var8 & 16) != 0 ? var1.readStringRef() : null;
                int var11 = (var8 & 32) != 0 ? var1.readInt() : -1;
                Sequence var12 = (var8 & 64) != 0 ? this.readSequence(var1) : null;
                float var13 = (var8 & 128) != 0 ? var1.readFloat() : 0.0F;
                float var14 = var1.readFloat();
                float var15 = var1.readFloat();
                float var16 = var1.readFloat();
                float var17 = var1.readFloat();
                float var18 = var1.readFloat();
                float var19 = var1.readFloat();
                if (var10 == null) {
                    var10 = var9;
                }

                RegionAttachment var20 = this.attachmentLoader.newRegionAttachment(var3, var9, var10, var12);
                if (var20 == null) {
                    return null;
                }

                var20.setPath(var10);
                var20.setX(var14 * var7);
                var20.setY(var15 * var7);
                var20.setScaleX(var16);
                var20.setScaleY(var17);
                var20.setRotation(var13);
                var20.setWidth(var18 * var7);
                var20.setHeight(var19 * var7);
                Color.rgba8888ToColor(var20.getColor(), var11);
                var20.setSequence(var12);
                if (var12 == null) {
                    var20.updateRegion();
                }

                return var20;
            case boundingbox:
                SkeletonBinary.Vertices var21 = this.readVertices(var1, (var8 & 16) != 0);
                int var22 = var6 ? var1.readInt() : 0;
                BoundingBoxAttachment var23 = this.attachmentLoader.newBoundingBoxAttachment(var3, var9);
                if (var23 == null) {
                    return null;
                }

                var23.setWorldVerticesLength(var21.length);
                var23.setVertices(var21.vertices);
                var23.setBones(var21.bones);
                if (var6) {
                    Color.rgba8888ToColor(var23.getColor(), var22);
                }

                return var23;
            case mesh:
                String var24 = (var8 & 16) != 0 ? var1.readStringRef() : var9;
                int var25 = (var8 & 32) != 0 ? var1.readInt() : -1;
                Sequence var26 = (var8 & 64) != 0 ? this.readSequence(var1) : null;
                int var27 = var1.readInt(true);
                SkeletonBinary.Vertices var28 = this.readVertices(var1, (var8 & 128) != 0);
                float[] var29 = this.readFloatArray(var1, var28.length, 1.0F);
                short[] var30 = this.readShortArray(var1, (var28.length - var27 - 2) * 3);
                short[] var31 = null;
                float var32 = 0.0F;
                float var33 = 0.0F;
                if (var6) {
                    var31 = this.readShortArray(var1, var1.readInt(true));
                    var32 = var1.readFloat();
                    var33 = var1.readFloat();
                }

                MeshAttachment var34 = this.attachmentLoader.newMeshAttachment(var3, var9, var24, var26);
                if (var34 == null) {
                    return null;
                }

                var34.setPath(var24);
                Color.rgba8888ToColor(var34.getColor(), var25);
                var34.setBones(var28.bones);
                var34.setVertices(var28.vertices);
                var34.setWorldVerticesLength(var28.length);
                var34.setTriangles(var30);
                var34.setRegionUVs(var29);
                if (var26 == null) {
                    var34.updateRegion();
                }

                var34.setHullLength(var27 << 1);
                var34.setSequence(var26);
                if (var6) {
                    var34.setEdges(var31);
                    var34.setWidth(var32 * var7);
                    var34.setHeight(var33 * var7);
                }

                return var34;
            case linkedmesh:
                String var35 = (var8 & 16) != 0 ? var1.readStringRef() : var9;
                int var36 = (var8 & 32) != 0 ? var1.readInt() : -1;
                Sequence var37 = (var8 & 64) != 0 ? this.readSequence(var1) : null;
                boolean var38 = (var8 & 128) != 0;
                int var39 = var1.readInt(true);
                String var40 = var1.readStringRef();
                float var41 = 0.0F;
                float var42 = 0.0F;
                if (var6) {
                    var41 = var1.readFloat();
                    var42 = var1.readFloat();
                }

                MeshAttachment var43 = this.attachmentLoader.newMeshAttachment(var3, var9, var35, var37);
                if (var43 == null) {
                    return null;
                }

                var43.setPath(var35);
                Color.rgba8888ToColor(var43.getColor(), var36);
                var43.setSequence(var37);
                if (var6) {
                    var43.setWidth(var41 * var7);
                    var43.setHeight(var42 * var7);
                }

                this.linkedMeshes.add(new SkeletonBinary.LinkedMesh(var43, var39, var4, var40, var38));
                return var43;
            case path:
                boolean var44 = (var8 & 16) != 0;
                boolean var45 = (var8 & 32) != 0;
                SkeletonBinary.Vertices var46 = this.readVertices(var1, (var8 & 64) != 0);
                float[] var47 = new float[var46.length / 6];
                int var48 = 0;

                for (int var49 = var47.length; var48 < var49; var48++) {
                    var47[var48] = var1.readFloat() * var7;
                }

                var48 = var6 ? var1.readInt() : 0;
                PathAttachment var60 = this.attachmentLoader.newPathAttachment(var3, var9);
                if (var60 == null) {
                    return null;
                } else {
                    var60.setClosed(var44);
                    var60.setConstantSpeed(var45);
                    var60.setWorldVerticesLength(var46.length);
                    var60.setVertices(var46.vertices);
                    var60.setBones(var46.bones);
                    var60.setLengths(var47);
                    if (var6) {
                        Color.rgba8888ToColor(var60.getColor(), var48);
                    }

                    return var60;
                }
            case point:
                float var50 = var1.readFloat();
                float var51 = var1.readFloat();
                float var52 = var1.readFloat();
                int var53 = var6 ? var1.readInt() : 0;
                PointAttachment var54 = this.attachmentLoader.newPointAttachment(var3, var9);
                if (var54 == null) {
                    return null;
                }

                var54.setX(var51 * var7);
                var54.setY(var52 * var7);
                var54.setRotation(var50);
                if (var6) {
                    Color.rgba8888ToColor(var54.getColor(), var53);
                }

                return var54;
            case clipping:
                int var55 = var1.readInt(true);
                SkeletonBinary.Vertices var56 = this.readVertices(var1, (var8 & 16) != 0);
                int var57 = var6 ? var1.readInt() : 0;
                ClippingAttachment var58 = this.attachmentLoader.newClippingAttachment(var3, var9);
                if (var58 == null) {
                    return null;
                }

                var58.setEndSlot(var2.slots.get(var55));
                var58.setWorldVerticesLength(var56.length);
                var58.setVertices(var56.vertices);
                var58.setBones(var56.bones);
                if (var6) {
                    Color.rgba8888ToColor(var58.getColor(), var57);
                }

                return var58;
            default:
                return null;
        }
    }

    private Sequence readSequence(SkeletonBinary.SkeletonInput var1) throws IOException {
        Sequence var2 = new Sequence(var1.readInt(true));
        var2.setStart(var1.readInt(true));
        var2.setDigits(var1.readInt(true));
        var2.setSetupIndex(var1.readInt(true));
        return var2;
    }

    private SkeletonBinary.Vertices readVertices(SkeletonBinary.SkeletonInput var1, boolean var2) throws IOException {
        float var3 = this.scale;
        int var4 = var1.readInt(true);
        SkeletonBinary.Vertices var5 = new SkeletonBinary.Vertices();
        var5.length = var4 << 1;
        if (!var2) {
            var5.vertices = this.readFloatArray(var1, var5.length, var3);
            return var5;
        } else {
            FloatArray var6 = new FloatArray(var5.length * 3 * 3);
            IntArray var7 = new IntArray(var5.length * 3);

            for (int var8 = 0; var8 < var4; var8++) {
                int var9 = var1.readInt(true);
                var7.add(var9);

                for (int var10 = 0; var10 < var9; var10++) {
                    var7.add(var1.readInt(true));
                    var6.add(var1.readFloat() * var3);
                    var6.add(var1.readFloat() * var3);
                    var6.add(var1.readFloat());
                }
            }

            var5.vertices = var6.toArray();
            var5.bones = var7.toArray();
            return var5;
        }
    }

    private float[] readFloatArray(SkeletonBinary.SkeletonInput var1, int var2, float var3) throws IOException {
        float[] var4 = new float[var2];
        if (var3 == 1.0F) {
            for (int var5 = 0; var5 < var2; var5++) {
                var4[var5] = var1.readFloat();
            }
        } else {
            for (int var6 = 0; var6 < var2; var6++) {
                var4[var6] = var1.readFloat() * var3;
            }
        }

        return var4;
    }

    private short[] readShortArray(SkeletonBinary.SkeletonInput var1, int var2) throws IOException {
        short[] var3 = new short[var2];

        for (int var4 = 0; var4 < var2; var4++) {
            var3[var4] = (short)var1.readInt(true);
        }

        return var3;
    }

    private Animation readAnimation(SkeletonBinary.SkeletonInput var1, String var2, SkeletonData var3) throws IOException {
        Array var4 = new Array(var1.readInt(true));
        float var5 = this.scale;
        int var6 = 0;

        for (int var7 = var1.readInt(true); var6 < var7; var6++) {
            int var8 = var1.readInt(true);
            int var9 = 0;

            label541:
            for (int var10 = var1.readInt(true); var9 < var10; var9++) {
                byte var11 = var1.readByte();
                int var12 = var1.readInt(true);
                int var13 = var12 - 1;
                switch (var11) {
                    case 0:
                        Animation.AttachmentTimeline var14 = new Animation.AttachmentTimeline(var12, var8);

                        for (int var134 = 0; var134 < var12; var134++) {
                            var14.setFrame(var134, var1.readFloat(), var1.readStringRef());
                        }

                        var4.add(var14);
                        break;
                    case 1:
                        Animation.RGBATimeline var15 = new Animation.RGBATimeline(var12, var1.readInt(true), var8);
                        float var16 = var1.readFloat();
                        float var17 = var1.read() / 255.0F;
                        float var18 = var1.read() / 255.0F;
                        float var19 = var1.read() / 255.0F;
                        float var20 = var1.read() / 255.0F;
                        int var21 = 0;
                        int var22 = 0;

                        while (true) {
                            var15.setFrame(var21, var16, var17, var18, var19, var20);
                            if (var21 == var13) {
                                var4.add(var15);
                                continue label541;
                            }

                            float var180 = var1.readFloat();
                            float var184 = var1.read() / 255.0F;
                            float var188 = var1.read() / 255.0F;
                            float var192 = var1.read() / 255.0F;
                            float var196 = var1.read() / 255.0F;
                            switch (var1.readByte()) {
                                case 1:
                                    var15.setStepped(var21);
                                    break;
                                case 2:
                                    this.setBezier(var1, var15, var22++, var21, 0, var16, var180, var17, var184, 1.0F);
                                    this.setBezier(var1, var15, var22++, var21, 1, var16, var180, var18, var188, 1.0F);
                                    this.setBezier(var1, var15, var22++, var21, 2, var16, var180, var19, var192, 1.0F);
                                    this.setBezier(var1, var15, var22++, var21, 3, var16, var180, var20, var196, 1.0F);
                            }

                            var16 = var180;
                            var17 = var184;
                            var18 = var188;
                            var19 = var192;
                            var20 = var196;
                            var21++;
                        }
                    case 2:
                        Animation.RGBTimeline var23 = new Animation.RGBTimeline(var12, var1.readInt(true), var8);
                        float var24 = var1.readFloat();
                        float var25 = var1.read() / 255.0F;
                        float var26 = var1.read() / 255.0F;
                        float var27 = var1.read() / 255.0F;
                        int var28 = 0;
                        int var29 = 0;

                        while (true) {
                            var23.setFrame(var28, var24, var25, var26, var27);
                            if (var28 == var13) {
                                var4.add(var23);
                                continue label541;
                            }

                            float var208 = var1.readFloat();
                            float var213 = var1.read() / 255.0F;
                            float var215 = var1.read() / 255.0F;
                            float var216 = var1.read() / 255.0F;
                            switch (var1.readByte()) {
                                case 1:
                                    var23.setStepped(var28);
                                    break;
                                case 2:
                                    this.setBezier(var1, var23, var29++, var28, 0, var24, var208, var25, var213, 1.0F);
                                    this.setBezier(var1, var23, var29++, var28, 1, var24, var208, var26, var215, 1.0F);
                                    this.setBezier(var1, var23, var29++, var28, 2, var24, var208, var27, var216, 1.0F);
                            }

                            var24 = var208;
                            var25 = var213;
                            var26 = var215;
                            var27 = var216;
                            var28++;
                        }
                    case 3:
                        Animation.RGBA2Timeline var30 = new Animation.RGBA2Timeline(var12, var1.readInt(true), var8);
                        float var31 = var1.readFloat();
                        float var32 = var1.read() / 255.0F;
                        float var33 = var1.read() / 255.0F;
                        float var34 = var1.read() / 255.0F;
                        float var35 = var1.read() / 255.0F;
                        float var36 = var1.read() / 255.0F;
                        float var37 = var1.read() / 255.0F;
                        float var38 = var1.read() / 255.0F;
                        int var39 = 0;
                        int var40 = 0;

                        while (true) {
                            var30.setFrame(var39, var31, var32, var33, var34, var35, var36, var37, var38);
                            if (var39 == var13) {
                                var4.add(var30);
                                continue label541;
                            }

                            float var223 = var1.readFloat();
                            float var224 = var1.read() / 255.0F;
                            float var225 = var1.read() / 255.0F;
                            float var226 = var1.read() / 255.0F;
                            float var227 = var1.read() / 255.0F;
                            float var228 = var1.read() / 255.0F;
                            float var229 = var1.read() / 255.0F;
                            float var230 = var1.read() / 255.0F;
                            switch (var1.readByte()) {
                                case 1:
                                    var30.setStepped(var39);
                                    break;
                                case 2:
                                    this.setBezier(var1, var30, var40++, var39, 0, var31, var223, var32, var224, 1.0F);
                                    this.setBezier(var1, var30, var40++, var39, 1, var31, var223, var33, var225, 1.0F);
                                    this.setBezier(var1, var30, var40++, var39, 2, var31, var223, var34, var226, 1.0F);
                                    this.setBezier(var1, var30, var40++, var39, 3, var31, var223, var35, var227, 1.0F);
                                    this.setBezier(var1, var30, var40++, var39, 4, var31, var223, var36, var228, 1.0F);
                                    this.setBezier(var1, var30, var40++, var39, 5, var31, var223, var37, var229, 1.0F);
                                    this.setBezier(var1, var30, var40++, var39, 6, var31, var223, var38, var230, 1.0F);
                            }

                            var31 = var223;
                            var32 = var224;
                            var33 = var225;
                            var34 = var226;
                            var35 = var227;
                            var36 = var228;
                            var37 = var229;
                            var38 = var230;
                            var39++;
                        }
                    case 4:
                        Animation.RGB2Timeline var41 = new Animation.RGB2Timeline(var12, var1.readInt(true), var8);
                        float var42 = var1.readFloat();
                        float var43 = var1.read() / 255.0F;
                        float var44 = var1.read() / 255.0F;
                        float var45 = var1.read() / 255.0F;
                        float var46 = var1.read() / 255.0F;
                        float var47 = var1.read() / 255.0F;
                        float var48 = var1.read() / 255.0F;
                        int var49 = 0;
                        int var50 = 0;

                        while (true) {
                            var41.setFrame(var49, var42, var43, var44, var45, var46, var47, var48);
                            if (var49 == var13) {
                                var4.add(var41);
                                continue label541;
                            }

                            float var236 = var1.readFloat();
                            float var237 = var1.read() / 255.0F;
                            float var238 = var1.read() / 255.0F;
                            float var239 = var1.read() / 255.0F;
                            float var240 = var1.read() / 255.0F;
                            float var241 = var1.read() / 255.0F;
                            float var242 = var1.read() / 255.0F;
                            switch (var1.readByte()) {
                                case 1:
                                    var41.setStepped(var49);
                                    break;
                                case 2:
                                    this.setBezier(var1, var41, var50++, var49, 0, var42, var236, var43, var237, 1.0F);
                                    this.setBezier(var1, var41, var50++, var49, 1, var42, var236, var44, var238, 1.0F);
                                    this.setBezier(var1, var41, var50++, var49, 2, var42, var236, var45, var239, 1.0F);
                                    this.setBezier(var1, var41, var50++, var49, 3, var42, var236, var46, var240, 1.0F);
                                    this.setBezier(var1, var41, var50++, var49, 4, var42, var236, var47, var241, 1.0F);
                                    this.setBezier(var1, var41, var50++, var49, 5, var42, var236, var48, var242, 1.0F);
                            }

                            var42 = var236;
                            var43 = var237;
                            var44 = var238;
                            var45 = var239;
                            var46 = var240;
                            var47 = var241;
                            var48 = var242;
                            var49++;
                        }
                    case 5:
                        Animation.AlphaTimeline var51 = new Animation.AlphaTimeline(var12, var1.readInt(true), var8);
                        float var52 = var1.readFloat();
                        float var53 = var1.read() / 255.0F;
                        int var54 = 0;
                        int var55 = 0;

                        while (true) {
                            var51.setFrame(var54, var52, var53);
                            if (var54 == var13) {
                                var4.add(var51);
                                break;
                            }

                            float var56 = var1.readFloat();
                            float var57 = var1.read() / 255.0F;
                            switch (var1.readByte()) {
                                case 1:
                                    var51.setStepped(var54);
                                    break;
                                case 2:
                                    this.setBezier(var1, var51, var55++, var54, 0, var52, var56, var53, var57, 1.0F);
                            }

                            var52 = var56;
                            var53 = var57;
                            var54++;
                        }
                }
            }
        }

        var6 = 0;

        for (int var65 = var1.readInt(true); var6 < var65; var6++) {
            int var73 = var1.readInt(true);
            int var82 = 0;

            for (int var91 = var1.readInt(true); var82 < var91; var82++) {
                byte var100 = var1.readByte();
                int var109 = var1.readInt(true);
                if (var100 != 10) {
                    int var118 = var1.readInt(true);
                    switch (var100) {
                        case 0:
                            this.readTimeline(var1, var4, new Animation.RotateTimeline(var109, var118, var73), 1.0F);
                            break;
                        case 1:
                            this.readTimeline(var1, var4, new Animation.TranslateTimeline(var109, var118, var73), var5);
                            break;
                        case 2:
                            this.readTimeline(var1, var4, new Animation.TranslateXTimeline(var109, var118, var73), var5);
                            break;
                        case 3:
                            this.readTimeline(var1, var4, new Animation.TranslateYTimeline(var109, var118, var73), var5);
                            break;
                        case 4:
                            this.readTimeline(var1, var4, new Animation.ScaleTimeline(var109, var118, var73), 1.0F);
                            break;
                        case 5:
                            this.readTimeline(var1, var4, new Animation.ScaleXTimeline(var109, var118, var73), 1.0F);
                            break;
                        case 6:
                            this.readTimeline(var1, var4, new Animation.ScaleYTimeline(var109, var118, var73), 1.0F);
                            break;
                        case 7:
                            this.readTimeline(var1, var4, new Animation.ShearTimeline(var109, var118, var73), 1.0F);
                            break;
                        case 8:
                            this.readTimeline(var1, var4, new Animation.ShearXTimeline(var109, var118, var73), 1.0F);
                            break;
                        case 9:
                            this.readTimeline(var1, var4, new Animation.ShearYTimeline(var109, var118, var73), 1.0F);
                    }
                } else {
                    Animation.InheritTimeline var117 = new Animation.InheritTimeline(var109, var73);

                    for (int var127 = 0; var127 < var109; var127++) {
                        var117.setFrame(var127, var1.readFloat(), BoneData.Inherit.values[var1.readByte()]);
                    }

                    var4.add(var117);
                }
            }
        }

        var6 = 0;

        for (int var66 = var1.readInt(true); var6 < var66; var6++) {
            int var74 = var1.readInt(true);
            int var83 = var1.readInt(true);
            int var92 = var83 - 1;
            Animation.IkConstraintTimeline var101 = new Animation.IkConstraintTimeline(var83, var1.readInt(true), var74);
            int var110 = var1.read();
            float var119 = var1.readFloat();
            float var128 = (var110 & 1) != 0 ? ((var110 & 2) != 0 ? var1.readFloat() : 1.0F) : 0.0F;
            float var135 = (var110 & 4) != 0 ? var1.readFloat() * var5 : 0.0F;
            int var140 = 0;
            int var146 = 0;

            while (true) {
                var101.setFrame(var140, var119, var128, var135, (var110 & 8) != 0 ? 1 : -1, (var110 & 16) != 0, (var110 & 32) != 0);
                if (var140 == var92) {
                    var4.add(var101);
                    break;
                }

                var110 = var1.read();
                float var152 = var1.readFloat();
                float var156 = (var110 & 1) != 0 ? ((var110 & 2) != 0 ? var1.readFloat() : 1.0F) : 0.0F;
                float var160 = (var110 & 4) != 0 ? var1.readFloat() * var5 : 0.0F;
                if ((var110 & 64) != 0) {
                    var101.setStepped(var140);
                } else if ((var110 & 128) != 0) {
                    this.setBezier(var1, var101, var146++, var140, 0, var119, var152, var128, var156, 1.0F);
                    this.setBezier(var1, var101, var146++, var140, 1, var119, var152, var135, var160, var5);
                }

                var119 = var152;
                var128 = var156;
                var135 = var160;
                var140++;
            }
        }

        var6 = 0;

        for (int var67 = var1.readInt(true); var6 < var67; var6++) {
            int var75 = var1.readInt(true);
            int var84 = var1.readInt(true);
            int var93 = var84 - 1;
            Animation.TransformConstraintTimeline var102 = new Animation.TransformConstraintTimeline(var84, var1.readInt(true), var75);
            float var111 = var1.readFloat();
            float var120 = var1.readFloat();
            float var129 = var1.readFloat();
            float var136 = var1.readFloat();
            float var141 = var1.readFloat();
            float var148 = var1.readFloat();
            float var153 = var1.readFloat();
            int var157 = 0;
            int var161 = 0;

            while (true) {
                var102.setFrame(var157, var111, var120, var129, var136, var141, var148, var153);
                if (var157 == var93) {
                    var4.add(var102);
                    break;
                }

                float var169 = var1.readFloat();
                float var177 = var1.readFloat();
                float var181 = var1.readFloat();
                float var185 = var1.readFloat();
                float var189 = var1.readFloat();
                float var193 = var1.readFloat();
                float var197 = var1.readFloat();
                switch (var1.readByte()) {
                    case 1:
                        var102.setStepped(var157);
                        break;
                    case 2:
                        this.setBezier(var1, var102, var161++, var157, 0, var111, var169, var120, var177, 1.0F);
                        this.setBezier(var1, var102, var161++, var157, 1, var111, var169, var129, var181, 1.0F);
                        this.setBezier(var1, var102, var161++, var157, 2, var111, var169, var136, var185, 1.0F);
                        this.setBezier(var1, var102, var161++, var157, 3, var111, var169, var141, var189, 1.0F);
                        this.setBezier(var1, var102, var161++, var157, 4, var111, var169, var148, var193, 1.0F);
                        this.setBezier(var1, var102, var161++, var157, 5, var111, var169, var153, var197, 1.0F);
                }

                var111 = var169;
                var120 = var177;
                var129 = var181;
                var136 = var185;
                var141 = var189;
                var148 = var193;
                var153 = var197;
                var157++;
            }
        }

        var6 = 0;

        for (int var68 = var1.readInt(true); var6 < var68; var6++) {
            int var76 = var1.readInt(true);
            PathConstraintData var85 = var3.pathConstraints.get(var76);
            int var94 = 0;

            for (int var103 = var1.readInt(true); var94 < var103; var94++) {
                byte var112 = var1.readByte();
                int var121 = var1.readInt(true);
                int var130 = var1.readInt(true);
                switch (var112) {
                    case 0:
                        this.readTimeline(
                            var1,
                            var4,
                            new Animation.PathConstraintPositionTimeline(var121, var130, var76),
                            var85.positionMode == PathConstraintData.PositionMode.fixed ? var5 : 1.0F
                        );
                        break;
                    case 1:
                        this.readTimeline(
                            var1,
                            var4,
                            new Animation.PathConstraintSpacingTimeline(var121, var130, var76),
                            var85.spacingMode != PathConstraintData.SpacingMode.length && var85.spacingMode != PathConstraintData.SpacingMode.fixed
                                ? 1.0F
                                : var5
                        );
                        break;
                    case 2:
                        Animation.PathConstraintMixTimeline var137 = new Animation.PathConstraintMixTimeline(var121, var130, var76);
                        float var142 = var1.readFloat();
                        float var149 = var1.readFloat();
                        float var154 = var1.readFloat();
                        float var158 = var1.readFloat();
                        int var167 = 0;
                        int var170 = 0;
                        int var178 = var137.getFrameCount() - 1;

                        while (true) {
                            var137.setFrame(var167, var142, var149, var154, var158);
                            if (var167 == var178) {
                                var4.add(var137);
                                break;
                            }

                            float var182 = var1.readFloat();
                            float var186 = var1.readFloat();
                            float var190 = var1.readFloat();
                            float var194 = var1.readFloat();
                            switch (var1.readByte()) {
                                case 1:
                                    var137.setStepped(var167);
                                    break;
                                case 2:
                                    this.setBezier(var1, var137, var170++, var167, 0, var142, var182, var149, var186, 1.0F);
                                    this.setBezier(var1, var137, var170++, var167, 1, var142, var182, var154, var190, 1.0F);
                                    this.setBezier(var1, var137, var170++, var167, 2, var142, var182, var158, var194, 1.0F);
                            }

                            var142 = var182;
                            var149 = var186;
                            var154 = var190;
                            var158 = var194;
                            var167++;
                        }
                }
            }
        }

        var6 = 0;

        for (int var69 = var1.readInt(true); var6 < var69; var6++) {
            int var77 = var1.readInt(true) - 1;
            int var86 = 0;

            for (int var95 = var1.readInt(true); var86 < var95; var86++) {
                byte var104 = var1.readByte();
                int var113 = var1.readInt(true);
                if (var104 != 8) {
                    int var123 = var1.readInt(true);
                    switch (var104) {
                        case 0:
                            this.readTimeline(var1, var4, new Animation.PhysicsConstraintInertiaTimeline(var113, var123, var77), 1.0F);
                            break;
                        case 1:
                            this.readTimeline(var1, var4, new Animation.PhysicsConstraintStrengthTimeline(var113, var123, var77), 1.0F);
                            break;
                        case 2:
                            this.readTimeline(var1, var4, new Animation.PhysicsConstraintDampingTimeline(var113, var123, var77), 1.0F);
                        case 3:
                        default:
                            break;
                        case 4:
                            this.readTimeline(var1, var4, new Animation.PhysicsConstraintMassTimeline(var113, var123, var77), 1.0F);
                            break;
                        case 5:
                            this.readTimeline(var1, var4, new Animation.PhysicsConstraintWindTimeline(var113, var123, var77), 1.0F);
                            break;
                        case 6:
                            this.readTimeline(var1, var4, new Animation.PhysicsConstraintGravityTimeline(var113, var123, var77), 1.0F);
                            break;
                        case 7:
                            this.readTimeline(var1, var4, new Animation.PhysicsConstraintMixTimeline(var113, var123, var77), 1.0F);
                    }
                } else {
                    Animation.PhysicsConstraintResetTimeline var122 = new Animation.PhysicsConstraintResetTimeline(var113, var77);

                    for (int var131 = 0; var131 < var113; var131++) {
                        var122.setFrame(var131, var1.readFloat());
                    }

                    var4.add(var122);
                }
            }
        }

        var6 = 0;

        for (int var70 = var1.readInt(true); var6 < var70; var6++) {
            Skin var78 = var3.skins.get(var1.readInt(true));
            int var87 = 0;

            for (int var96 = var1.readInt(true); var87 < var96; var87++) {
                int var105 = var1.readInt(true);
                int var114 = 0;

                label400:
                for (int var124 = var1.readInt(true); var114 < var124; var114++) {
                    String var132 = var1.readStringRef();
                    Attachment var138 = var78.getAttachment(var105, var132);
                    if (var138 == null) {
                        throw new SerializationException("Timeline attachment not found: " + var132);
                    }

                    byte var143 = var1.readByte();
                    int var150 = var1.readInt(true);
                    int var155 = var150 - 1;
                    switch (var143) {
                        case 0:
                            VertexAttachment var159 = (VertexAttachment)var138;
                            boolean var168 = var159.getBones() != null;
                            float[] var173 = var159.getVertices();
                            int var179 = var168 ? var173.length / 3 << 1 : var173.length;
                            Animation.DeformTimeline var183 = new Animation.DeformTimeline(var150, var1.readInt(true), var105, var159);
                            float var187 = var1.readFloat();
                            int var191 = 0;
                            int var195 = 0;

                            while (true) {
                                int var199 = var1.readInt(true);
                                float[] var202;
                                if (var199 == 0) {
                                    var202 = var168 ? new float[var179] : var173;
                                } else {
                                    var202 = new float[var179];
                                    int var206 = var1.readInt(true);
                                    var199 += var206;
                                    if (var5 == 1.0F) {
                                        for (int var210 = var206; var210 < var199; var210++) {
                                            var202[var210] = var1.readFloat();
                                        }
                                    } else {
                                        for (int var211 = var206; var211 < var199; var211++) {
                                            var202[var211] = var1.readFloat() * var5;
                                        }
                                    }

                                    if (!var168) {
                                        int var212 = 0;

                                        for (int var214 = var202.length; var212 < var214; var212++) {
                                            var202[var212] += var173[var212];
                                        }
                                    }
                                }

                                var183.setFrame(var191, var187, var202);
                                if (var191 == var155) {
                                    var4.add(var183);
                                    continue label400;
                                }

                                float var207 = var1.readFloat();
                                switch (var1.readByte()) {
                                    case 1:
                                        var183.setStepped(var191);
                                        break;
                                    case 2:
                                        this.setBezier(var1, var183, var195++, var191, 0, var187, var207, 0.0F, 1.0F, 1.0F);
                                }

                                var187 = var207;
                                var191++;
                            }
                        case 1:
                            Animation.SequenceTimeline var198 = new Animation.SequenceTimeline(var150, var105, var138);

                            for (int var201 = 0; var201 < var150; var201++) {
                                float var205 = var1.readFloat();
                                int var209 = var1.readInt();
                                var198.setFrame(var201, var205, Sequence.SequenceMode.values[var209 & 15], var209 >> 4, var1.readFloat());
                            }

                            var4.add(var198);
                    }
                }
            }
        }

        var6 = var1.readInt(true);
        if (var6 > 0) {
            Animation.DrawOrderTimeline var71 = new Animation.DrawOrderTimeline(var6);
            int var79 = var3.slots.size;

            for (int var88 = 0; var88 < var6; var88++) {
                float var97 = var1.readFloat();
                int var106 = var1.readInt(true);
                int[] var115 = new int[var79];

                for (int var125 = var79 - 1; var125 >= 0; var125--) {
                    var115[var125] = -1;
                }

                int[] var126 = new int[var79 - var106];
                int var133 = 0;
                int var139 = 0;

                for (int var144 = 0; var144 < var106; var144++) {
                    int var151 = var1.readInt(true);

                    while (var133 != var151) {
                        var126[var139++] = var133++;
                    }

                    var115[var133 + var1.readInt(true)] = var133++;
                }

                while (var133 < var79) {
                    var126[var139++] = var133++;
                }

                for (int var145 = var79 - 1; var145 >= 0; var145--) {
                    if (var115[var145] == -1) {
                        var115[var145] = var126[--var139];
                    }
                }

                var71.setFrame(var88, var97, var115);
            }

            var4.add(var71);
        }

        int var72 = var1.readInt(true);
        if (var72 > 0) {
            Animation.EventTimeline var80 = new Animation.EventTimeline(var72);

            for (int var89 = 0; var89 < var72; var89++) {
                float var98 = var1.readFloat();
                EventData var107 = var3.events.get(var1.readInt(true));
                Event var116 = new Event(var98, var107);
                var116.intValue = var1.readInt(false);
                var116.floatValue = var1.readFloat();
                var116.stringValue = var1.readString();
                if (var116.stringValue == null) {
                    var116.stringValue = var107.stringValue;
                }

                if (var116.getData().audioPath != null) {
                    var116.volume = var1.readFloat();
                    var116.balance = var1.readFloat();
                }

                var80.setFrame(var89, var116);
            }

            var4.add(var80);
        }

        float var81 = 0.0F;
        Object[] var90 = var4.items;
        int var99 = 0;

        for (int var108 = var4.size; var99 < var108; var99++) {
            var81 = Math.max(var81, ((Animation.Timeline)var90[var99]).getDuration());
        }

        return new Animation(var2, var4, var81);
    }

    private void readTimeline(SkeletonBinary.SkeletonInput var1, Array<Animation.Timeline> var2, Animation.CurveTimeline1 var3, float var4) throws IOException {
        float var5 = var1.readFloat();
        float var6 = var1.readFloat() * var4;
        int var7 = 0;
        int var8 = 0;
        int var9 = var3.getFrameCount() - 1;

        while (true) {
            var3.setFrame(var7, var5, var6);
            if (var7 == var9) {
                var2.add(var3);
                return;
            }

            float var10 = var1.readFloat();
            float var11 = var1.readFloat() * var4;
            switch (var1.readByte()) {
                case 1:
                    var3.setStepped(var7);
                    break;
                case 2:
                    this.setBezier(var1, var3, var8++, var7, 0, var5, var10, var6, var11, var4);
            }

            var5 = var10;
            var6 = var11;
            var7++;
        }
    }

    private void readTimeline(SkeletonBinary.SkeletonInput var1, Array<Animation.Timeline> var2, Animation.CurveTimeline2 var3, float var4) throws IOException {
        float var5 = var1.readFloat();
        float var6 = var1.readFloat() * var4;
        float var7 = var1.readFloat() * var4;
        int var8 = 0;
        int var9 = 0;
        int var10 = var3.getFrameCount() - 1;

        while (true) {
            var3.setFrame(var8, var5, var6, var7);
            if (var8 == var10) {
                var2.add(var3);
                return;
            }

            float var11 = var1.readFloat();
            float var12 = var1.readFloat() * var4;
            float var13 = var1.readFloat() * var4;
            switch (var1.readByte()) {
                case 1:
                    var3.setStepped(var8);
                    break;
                case 2:
                    this.setBezier(var1, var3, var9++, var8, 0, var5, var11, var6, var12, var4);
                    this.setBezier(var1, var3, var9++, var8, 1, var5, var11, var7, var13, var4);
            }

            var5 = var11;
            var6 = var12;
            var7 = var13;
            var8++;
        }
    }

    void setBezier(
        SkeletonBinary.SkeletonInput var1,
        Animation.CurveTimeline var2,
        int var3,
        int var4,
        int var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10
    ) throws IOException {
        var2.setBezier(var3, var4, var5, var6, var8, var1.readFloat(), var1.readFloat() * var10, var1.readFloat(), var1.readFloat() * var10, var7, var9);
    }

    static class LinkedMesh {
        String parent;
        int skinIndex;
        int slotIndex;
        MeshAttachment mesh;
        boolean inheritTimelines;

        public LinkedMesh(MeshAttachment var1, int var2, int var3, String var4, boolean var5) {
            this.mesh = var1;
            this.skinIndex = var2;
            this.slotIndex = var3;
            this.parent = var4;
            this.inheritTimelines = var5;
        }
    }

    static class SkeletonInput extends DataInput {
        private char[] chars = new char[32];
        String[] strings;

        public SkeletonInput(InputStream var1) {
            super(var1);
        }

        public SkeletonInput(FileHandle var1) {
            super(var1.read(512));
        }

        public String readStringRef() throws IOException {
            int var1 = this.readInt(true);
            return var1 == 0 ? null : this.strings[var1 - 1];
        }

        @Override
        public String readString() throws IOException {
            int var1 = this.readInt(true);
            switch (var1) {
                case 0:
                    return null;
                case 1:
                    return "";
                default:
                    if (this.chars.length < --var1) {
                        this.chars = new char[var1];
                    }

                    char[] var2 = this.chars;
                    int var3 = 0;
                    int var4 = 0;

                    while (var4 < var1) {
                        int var5 = this.read();
                        switch (var5 >> 4) {
                            case -1:
                                throw new EOFException();
                            case 12:
                            case 13:
                                var2[var3++] = (char)((var5 & 31) << 6 | this.read() & 63);
                                var4 += 2;
                                break;
                            case 14:
                                var2[var3++] = (char)((var5 & 15) << 12 | (this.read() & 63) << 6 | this.read() & 63);
                                var4 += 3;
                                break;
                            default:
                                var2[var3++] = (char)var5;
                                var4++;
                        }
                    }

                    return new String(var2, 0, var3);
            }
        }
    }

    static class Vertices {
        int length;
        int[] bones;
        float[] vertices;
    }
}
