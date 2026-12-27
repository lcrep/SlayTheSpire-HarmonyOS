package s2regents.spine42.attachments;

import s2regents.spine42.Skin;

public interface AttachmentLoader {
    RegionAttachment newRegionAttachment(Skin var1, String var2, String var3, Sequence var4);

    MeshAttachment newMeshAttachment(Skin var1, String var2, String var3, Sequence var4);

    BoundingBoxAttachment newBoundingBoxAttachment(Skin var1, String var2);

    ClippingAttachment newClippingAttachment(Skin var1, String var2);

    PathAttachment newPathAttachment(Skin var1, String var2);

    PointAttachment newPointAttachment(Skin var1, String var2);
}
