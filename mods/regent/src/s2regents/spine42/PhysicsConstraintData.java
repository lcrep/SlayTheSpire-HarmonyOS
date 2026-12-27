package s2regents.spine42;

public class PhysicsConstraintData extends ConstraintData {
    BoneData bone;
    float x;
    float y;
    float rotate;
    float scaleX;
    float shearX;
    float limit;
    float step;
    float inertia;
    float strength;
    float damping;
    float massInverse;
    float wind;
    float gravity;
    float mix;
    boolean inertiaGlobal;
    boolean strengthGlobal;
    boolean dampingGlobal;
    boolean massGlobal;
    boolean windGlobal;
    boolean gravityGlobal;
    boolean mixGlobal;

    public PhysicsConstraintData(String var1) {
        super(var1);
    }

    public BoneData getBone() {
        return this.bone;
    }

    public void setBone(BoneData var1) {
        this.bone = var1;
    }

    public float getStep() {
        return this.step;
    }

    public void setStep(float var1) {
        this.step = var1;
    }

    public float getX() {
        return this.x;
    }

    public void setX(float var1) {
        this.x = var1;
    }

    public float getY() {
        return this.y;
    }

    public void setY(float var1) {
        this.y = var1;
    }

    public float getRotate() {
        return this.rotate;
    }

    public void setRotate(float var1) {
        this.rotate = var1;
    }

    public float getScaleX() {
        return this.scaleX;
    }

    public void setScaleX(float var1) {
        this.scaleX = var1;
    }

    public float getShearX() {
        return this.shearX;
    }

    public void setShearX(float var1) {
        this.shearX = var1;
    }

    public float getLimit() {
        return this.limit;
    }

    public void setLimit(float var1) {
        this.limit = var1;
    }

    public float getInertia() {
        return this.inertia;
    }

    public void setInertia(float var1) {
        this.inertia = var1;
    }

    public float getStrength() {
        return this.strength;
    }

    public void setStrength(float var1) {
        this.strength = var1;
    }

    public float getDamping() {
        return this.damping;
    }

    public void setDamping(float var1) {
        this.damping = var1;
    }

    public float getMassInverse() {
        return this.massInverse;
    }

    public void setMassInverse(float var1) {
        this.massInverse = var1;
    }

    public float getWind() {
        return this.wind;
    }

    public void setWind(float var1) {
        this.wind = var1;
    }

    public float getGravity() {
        return this.gravity;
    }

    public void setGravity(float var1) {
        this.gravity = var1;
    }

    public float getMix() {
        return this.mix;
    }

    public void setMix(float var1) {
        this.mix = var1;
    }

    public boolean getInertiaGlobal() {
        return this.inertiaGlobal;
    }

    public void setInertiaGlobal(boolean var1) {
        this.inertiaGlobal = var1;
    }

    public boolean getStrengthGlobal() {
        return this.strengthGlobal;
    }

    public void setStrengthGlobal(boolean var1) {
        this.strengthGlobal = var1;
    }

    public boolean getDampingGlobal() {
        return this.dampingGlobal;
    }

    public void setDampingGlobal(boolean var1) {
        this.dampingGlobal = var1;
    }

    public boolean getMassGlobal() {
        return this.massGlobal;
    }

    public void setMassGlobal(boolean var1) {
        this.massGlobal = var1;
    }

    public boolean getWindGlobal() {
        return this.windGlobal;
    }

    public void setWindGlobal(boolean var1) {
        this.windGlobal = var1;
    }

    public boolean getGravityGlobal() {
        return this.gravityGlobal;
    }

    public void setGravityGlobal(boolean var1) {
        this.gravityGlobal = var1;
    }

    public boolean getMixGlobal() {
        return this.mixGlobal;
    }

    public void setMixGlobal(boolean var1) {
        this.mixGlobal = var1;
    }
}
