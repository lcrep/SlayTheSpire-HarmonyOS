package s2regents.spine42;

public abstract class ConstraintData {
    final String name;
    int order;
    boolean skinRequired;

    public ConstraintData(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("name cannot be null.");
        } else {
            this.name = var1;
        }
    }

    public String getName() {
        return this.name;
    }

    public int getOrder() {
        return this.order;
    }

    public void setOrder(int var1) {
        this.order = var1;
    }

    public boolean getSkinRequired() {
        return this.skinRequired;
    }

    public void setSkinRequired(boolean var1) {
        this.skinRequired = var1;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
