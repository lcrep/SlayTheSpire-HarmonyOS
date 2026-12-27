package s2regents.spine42.attachments;

import s2regents.spine42.Skeleton;

public class SkeletonAttachment extends Attachment {
    private Skeleton skeleton;

    public SkeletonAttachment(String var1) {
        super(var1);
    }

    protected SkeletonAttachment(SkeletonAttachment var1) {
        super(var1);
        this.skeleton = var1.skeleton;
    }

    public Skeleton getSkeleton() {
        return this.skeleton;
    }

    public void setSkeleton(Skeleton var1) {
        this.skeleton = var1;
    }

    public SkeletonAttachment copy() {
        return new SkeletonAttachment(this);
    }
}
