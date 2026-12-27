package s2regents.spine42.attachments;

public enum AttachmentType {
    region,
    boundingbox,
    mesh,
    linkedmesh,
    path,
    point,
    clipping,
    sequence;

    public static final AttachmentType[] values = values();
}
