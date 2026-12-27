package s2regents.spine42;

import com.badlogic.gdx.utils.ObjectFloatMap;

public class AnimationStateData {
    final SkeletonData skeletonData;
    final ObjectFloatMap<AnimationStateData.Key> animationToMixTime = new ObjectFloatMap<>(51, 0.8F);
    final AnimationStateData.Key tempKey = new AnimationStateData.Key();
    float defaultMix;

    public AnimationStateData(SkeletonData var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("skeletonData cannot be null.");
        } else {
            this.skeletonData = var1;
        }
    }

    public SkeletonData getSkeletonData() {
        return this.skeletonData;
    }

    public void setMix(String var1, String var2, float var3) {
        Animation var4 = this.skeletonData.findAnimation(var1);
        if (var4 == null) {
            throw new IllegalArgumentException("Animation not found: " + var1);
        } else {
            Animation var5 = this.skeletonData.findAnimation(var2);
            if (var5 == null) {
                throw new IllegalArgumentException("Animation not found: " + var2);
            } else {
                this.setMix(var4, var5, var3);
            }
        }
    }

    public void setMix(Animation var1, Animation var2, float var3) {
        if (var1 == null) {
            throw new IllegalArgumentException("from cannot be null.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("to cannot be null.");
        } else {
            AnimationStateData.Key var4 = new AnimationStateData.Key();
            var4.a1 = var1;
            var4.a2 = var2;
            this.animationToMixTime.put(var4, var3);
        }
    }

    public float getMix(Animation var1, Animation var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("from cannot be null.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("to cannot be null.");
        } else {
            this.tempKey.a1 = var1;
            this.tempKey.a2 = var2;
            return this.animationToMixTime.get(this.tempKey, this.defaultMix);
        }
    }

    public float getDefaultMix() {
        return this.defaultMix;
    }

    public void setDefaultMix(float var1) {
        this.defaultMix = var1;
    }

    static class Key {
        Animation a1;
        Animation a2;

        @Override
        public int hashCode() {
            return 31 * (31 + this.a1.hashCode()) + this.a2.hashCode();
        }

        @Override
        public boolean equals(Object var1) {
            if (this == var1) {
                return true;
            } else if (var1 == null) {
                return false;
            } else {
                AnimationStateData.Key var2 = (AnimationStateData.Key)var1;
                if (this.a1 == null) {
                    if (var2.a1 != null) {
                        return false;
                    }
                } else if (!this.a1.equals(var2.a1)) {
                    return false;
                }

                if (this.a2 == null) {
                    if (var2.a2 != null) {
                        return false;
                    }
                } else if (!this.a2.equals(var2.a2)) {
                    return false;
                }

                return true;
            }
        }

        @Override
        public String toString() {
            return this.a1.name + "->" + this.a2.name;
        }
    }
}
