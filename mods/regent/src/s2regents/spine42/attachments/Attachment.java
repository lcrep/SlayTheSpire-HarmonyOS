package s2regents.spine42.attachments;

public abstract class Attachment {
    final String name;

    public Attachment(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("name cannot be null.");
        } else {
            this.name = var1;
        }
    }

    protected Attachment(Attachment var1) {
        this.name = var1.name;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public abstract Attachment copy();
}
