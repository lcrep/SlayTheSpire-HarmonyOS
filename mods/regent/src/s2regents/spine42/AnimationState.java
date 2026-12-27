package s2regents.spine42;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.ObjectSet;
import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.utils.SnapshotArray;
import com.badlogic.gdx.utils.Pool.Poolable;

public class AnimationState {
    static final Animation emptyAnimation = new Animation("<empty>", new Array<>(0), 0.0F);
    private static final int SUBSEQUENT = 0;
    private static final int FIRST = 1;
    private static final int HOLD_SUBSEQUENT = 2;
    private static final int HOLD_FIRST = 3;
    private static final int HOLD_MIX = 4;
    private static final int SETUP = 1;
    private static final int CURRENT = 2;
    private AnimationStateData data;
    final Array<AnimationState.TrackEntry> tracks = new Array<>();
    private final Array<Event> events = new Array<>();
    final SnapshotArray<AnimationState.AnimationStateListener> listeners = new SnapshotArray<>();
    private final AnimationState.EventQueue queue = new AnimationState.EventQueue();
    private final ObjectSet<String> propertyIds = new ObjectSet<>();
    boolean animationsChanged;
    private float timeScale = 1.0F;
    private int unkeyedState;
    final Pool<AnimationState.TrackEntry> trackEntryPool = new Pool() {
        @Override
        protected Object newObject() {
            return new AnimationState.TrackEntry();
        }
    };

    public AnimationState() {
    }

    public AnimationState(AnimationStateData var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("data cannot be null.");
        } else {
            this.data = var1;
        }
    }

    public void update(float var1) {
        var1 *= this.timeScale;
        Object[] var2 = this.tracks.items;
        int var3 = 0;

        for (int var4 = this.tracks.size; var3 < var4; var3++) {
            AnimationState.TrackEntry var5 = (AnimationState.TrackEntry)var2[var3];
            if (var5 != null) {
                var5.animationLast = var5.nextAnimationLast;
                var5.trackLast = var5.nextTrackLast;
                float var6 = var1 * var5.timeScale;
                if (var5.delay > 0.0F) {
                    var5.delay -= var6;
                    if (var5.delay > 0.0F) {
                        continue;
                    }

                    var6 = -var5.delay;
                    var5.delay = 0.0F;
                }

                AnimationState.TrackEntry var7 = var5.next;
                if (var7 != null) {
                    float var8 = var5.trackLast - var7.delay;
                    if (var8 >= 0.0F) {
                        var7.delay = 0.0F;
                        var7.trackTime = var7.trackTime + (var5.timeScale == 0.0F ? 0.0F : (var8 / var5.timeScale + var1) * var7.timeScale);
                        var5.trackTime += var6;
                        this.setCurrent(var3, var7, true);

                        while (var7.mixingFrom != null) {
                            var7.mixTime += var1;
                            var7 = var7.mixingFrom;
                        }
                        continue;
                    }
                } else if (var5.trackLast >= var5.trackEnd && var5.mixingFrom == null) {
                    var2[var3] = null;
                    this.queue.end(var5);
                    this.clearNext(var5);
                    continue;
                }

                if (var5.mixingFrom != null && this.updateMixingFrom(var5, var1)) {
                    AnimationState.TrackEntry var10 = var5.mixingFrom;
                    var5.mixingFrom = null;
                    if (var10 != null) {
                        var10.mixingTo = null;
                    }

                    while (var10 != null) {
                        this.queue.end(var10);
                        var10 = var10.mixingFrom;
                    }
                }

                var5.trackTime += var6;
            }
        }

        this.queue.drain();
    }

    private boolean updateMixingFrom(AnimationState.TrackEntry var1, float var2) {
        AnimationState.TrackEntry var3 = var1.mixingFrom;
        if (var3 == null) {
            return true;
        } else {
            boolean var4 = this.updateMixingFrom(var3, var2);
            var3.animationLast = var3.nextAnimationLast;
            var3.trackLast = var3.nextTrackLast;
            if (var1.nextTrackLast != -1.0F && var1.mixTime >= var1.mixDuration) {
                if (var3.totalAlpha == 0.0F || var1.mixDuration == 0.0F) {
                    var1.mixingFrom = var3.mixingFrom;
                    if (var3.mixingFrom != null) {
                        var3.mixingFrom.mixingTo = var1;
                    }

                    var1.interruptAlpha = var3.interruptAlpha;
                    this.queue.end(var3);
                }

                return var4;
            } else {
                var3.trackTime = var3.trackTime + var2 * var3.timeScale;
                var1.mixTime += var2;
                return false;
            }
        }
    }

    public boolean apply(Skeleton var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("skeleton cannot be null.");
        } else {
            if (this.animationsChanged) {
                this.animationsChanged();
            }

            Array var2 = this.events;
            boolean var3 = false;
            Object[] var4 = this.tracks.items;
            int var5 = 0;

            for (int var6 = this.tracks.size; var5 < var6; var5++) {
                AnimationState.TrackEntry var7 = (AnimationState.TrackEntry)var4[var5];
                if (var7 != null && !(var7.delay > 0.0F)) {
                    var3 = true;
                    Animation.MixBlend var8 = var5 == 0 ? Animation.MixBlend.first : var7.mixBlend;
                    float var9 = var7.alpha;
                    if (var7.mixingFrom != null) {
                        var9 *= this.applyMixingFrom(var7, var1, var8);
                    } else if (var7.trackTime >= var7.trackEnd && var7.next == null) {
                        var9 = 0.0F;
                    }

                    boolean var10 = var9 >= var7.alphaAttachmentThreshold;
                    float var11 = var7.animationLast;
                    float var12 = var7.getAnimationTime();
                    float var13 = var12;
                    Array var14 = var2;
                    if (var7.reverse) {
                        var13 = var7.animation.duration - var12;
                        var14 = null;
                    }

                    int var15 = var7.animation.timelines.size;
                    Object[] var16 = var7.animation.timelines.items;
                    if ((var5 != 0 || var9 != 1.0F) && var8 != Animation.MixBlend.add) {
                        int[] var30 = var7.timelineMode.items;
                        boolean var31 = var7.shortestRotation;
                        boolean var19 = !var31 && var7.timelinesRotation.size != var15 << 1;
                        if (var19) {
                            var7.timelinesRotation.setSize(var15 << 1);
                        }

                        float[] var20 = var7.timelinesRotation.items;

                        for (int var21 = 0; var21 < var15; var21++) {
                            Animation.Timeline var22 = (Animation.Timeline)var16[var21];
                            Animation.MixBlend var23 = var30[var21] == 0 ? var8 : Animation.MixBlend.setup;
                            if (!var31 && var22 instanceof Animation.RotateTimeline) {
                                this.applyRotateTimeline((Animation.RotateTimeline)var22, var1, var13, var9, var23, var20, var21 << 1, var19);
                            } else if (var22 instanceof Animation.AttachmentTimeline) {
                                this.applyAttachmentTimeline((Animation.AttachmentTimeline)var22, var1, var13, var8, var10);
                            } else {
                                var22.apply(var1, var11, var13, var14, var9, var23, Animation.MixDirection.in);
                            }
                        }
                    } else {
                        if (var5 == 0) {
                            var10 = true;
                        }

                        for (int var17 = 0; var17 < var15; var17++) {
                            Object var18 = var16[var17];
                            if (var18 instanceof Animation.AttachmentTimeline) {
                                this.applyAttachmentTimeline((Animation.AttachmentTimeline)var18, var1, var13, var8, var10);
                            } else {
                                ((Animation.Timeline)var18).apply(var1, var11, var13, var14, var9, var8, Animation.MixDirection.in);
                            }
                        }
                    }

                    this.queueEvents(var7, var12);
                    var2.clear();
                    var7.nextAnimationLast = var12;
                    var7.nextTrackLast = var7.trackTime;
                }
            }

            var5 = this.unkeyedState + 1;
            Object[] var25 = var1.slots.items;
            int var26 = 0;

            for (int var27 = var1.slots.size; var26 < var27; var26++) {
                Slot var28 = (Slot)var25[var26];
                if (var28.attachmentState == var5) {
                    String var29 = var28.data.attachmentName;
                    var28.setAttachment(var29 == null ? null : var1.getAttachment(var28.data.index, var29));
                }
            }

            this.unkeyedState += 2;
            this.queue.drain();
            return var3;
        }
    }

    private float applyMixingFrom(AnimationState.TrackEntry var1, Skeleton var2, Animation.MixBlend var3) {
        AnimationState.TrackEntry var4 = var1.mixingFrom;
        if (var4.mixingFrom != null) {
            this.applyMixingFrom(var4, var2, var3);
        }

        float var5;
        if (var1.mixDuration == 0.0F) {
            var5 = 1.0F;
            if (var3 == Animation.MixBlend.first) {
                var3 = Animation.MixBlend.setup;
            }
        } else {
            var5 = var1.mixTime / var1.mixDuration;
            if (var5 > 1.0F) {
                var5 = 1.0F;
            }

            if (var3 != Animation.MixBlend.first) {
                var3 = var4.mixBlend;
            }
        }

        boolean var6 = var5 < var4.mixAttachmentThreshold;
        boolean var7 = var5 < var4.mixDrawOrderThreshold;
        int var8 = var4.animation.timelines.size;
        Object[] var9 = var4.animation.timelines.items;
        float var10 = var4.alpha * var1.interruptAlpha;
        float var11 = var10 * (1.0F - var5);
        float var12 = var4.animationLast;
        float var13 = var4.getAnimationTime();
        float var14 = var13;
        Array var15 = null;
        if (var4.reverse) {
            var14 = var4.animation.duration - var13;
        } else if (var5 < var4.eventThreshold) {
            var15 = this.events;
        }

        if (var3 == Animation.MixBlend.add) {
            for (int var16 = 0; var16 < var8; var16++) {
                ((Animation.Timeline)var9[var16]).apply(var2, var12, var14, var15, var11, var3, Animation.MixDirection.out);
            }
        } else {
            int[] var27 = var4.timelineMode.items;
            Object[] var17 = var4.timelineHoldMix.items;
            boolean var18 = var4.shortestRotation;
            boolean var19 = !var18 && var4.timelinesRotation.size != var8 << 1;
            if (var19) {
                var4.timelinesRotation.setSize(var8 << 1);
            }

            float[] var20 = var4.timelinesRotation.items;
            var4.totalAlpha = 0.0F;

            for (int var21 = 0; var21 < var8; var21++) {
                Animation.Timeline var22 = (Animation.Timeline)var9[var21];
                Animation.MixDirection var23 = Animation.MixDirection.out;
                Animation.MixBlend var24;
                float var25;
                switch (var27[var21]) {
                    case 0:
                        if (!var7 && var22 instanceof Animation.DrawOrderTimeline) {
                            continue;
                        }

                        var24 = var3;
                        var25 = var11;
                        break;
                    case 1:
                        var24 = Animation.MixBlend.setup;
                        var25 = var11;
                        break;
                    case 2:
                        var24 = var3;
                        var25 = var10;
                        break;
                    case 3:
                        var24 = Animation.MixBlend.setup;
                        var25 = var10;
                        break;
                    default:
                        var24 = Animation.MixBlend.setup;
                        AnimationState.TrackEntry var26 = (AnimationState.TrackEntry)var17[var21];
                        var25 = var10 * Math.max(0.0F, 1.0F - var26.mixTime / var26.mixDuration);
                }

                var4.totalAlpha += var25;
                if (!var18 && var22 instanceof Animation.RotateTimeline) {
                    this.applyRotateTimeline((Animation.RotateTimeline)var22, var2, var14, var25, var24, var20, var21 << 1, var19);
                } else if (var22 instanceof Animation.AttachmentTimeline) {
                    this.applyAttachmentTimeline((Animation.AttachmentTimeline)var22, var2, var14, var24, var6 && var25 >= var4.alphaAttachmentThreshold);
                } else {
                    if (var7 && var22 instanceof Animation.DrawOrderTimeline && var24 == Animation.MixBlend.setup) {
                        var23 = Animation.MixDirection.in;
                    }

                    var22.apply(var2, var12, var14, var15, var25, var24, var23);
                }
            }
        }

        if (var1.mixDuration > 0.0F) {
            this.queueEvents(var4, var13);
        }

        this.events.clear();
        var4.nextAnimationLast = var13;
        var4.nextTrackLast = var4.trackTime;
        return var5;
    }

    private void applyAttachmentTimeline(Animation.AttachmentTimeline var1, Skeleton var2, float var3, Animation.MixBlend var4, boolean var5) {
        Slot var6 = var2.slots.get(var1.slotIndex);
        if (var6.bone.active) {
            if (var3 < var1.frames[0]) {
                if (var4 == Animation.MixBlend.setup || var4 == Animation.MixBlend.first) {
                    this.setAttachment(var2, var6, var6.data.attachmentName, var5);
                }
            } else {
                this.setAttachment(var2, var6, var1.attachmentNames[Animation.Timeline.search(var1.frames, var3)], var5);
            }

            if (var6.attachmentState <= this.unkeyedState) {
                var6.attachmentState = this.unkeyedState + 1;
            }
        }
    }

    private void setAttachment(Skeleton var1, Slot var2, String var3, boolean var4) {
        var2.setAttachment(var3 == null ? null : var1.getAttachment(var2.data.index, var3));
        if (var4) {
            var2.attachmentState = this.unkeyedState + 2;
        }
    }

    private void applyRotateTimeline(
        Animation.RotateTimeline var1, Skeleton var2, float var3, float var4, Animation.MixBlend var5, float[] var6, int var7, boolean var8
    ) {
        if (var8) {
            var6[var7] = 0.0F;
        }

        if (var4 == 1.0F) {
            var1.apply(var2, 0.0F, var3, null, 1.0F, var5, Animation.MixDirection.in);
        } else {
            Bone var9 = var2.bones.get(var1.boneIndex);
            if (var9.active) {
                float[] var10 = var1.frames;
                float var11;
                float var12;
                if (var3 < var10[0]) {
                    switch (var5) {
                        case setup:
                            var9.rotation = var9.data.rotation;
                        default:
                            return;
                        case first:
                            var11 = var9.rotation;
                            var12 = var9.data.rotation;
                    }
                } else {
                    var11 = var5 == Animation.MixBlend.setup ? var9.data.rotation : var9.rotation;
                    var12 = var9.data.rotation + var1.getCurveValue(var3);
                }

                float var13 = var12 - var11;
                var13 -= (float)Math.ceil(var13 / 360.0F - 0.5F) * 360.0F;
                float var14;
                if (var13 == 0.0F) {
                    var14 = var6[var7];
                } else {
                    float var15;
                    float var16;
                    if (var8) {
                        var15 = 0.0F;
                        var16 = var13;
                    } else {
                        var15 = var6[var7];
                        var16 = var6[var7 + 1];
                    }

                    float var17 = var15 - var15 % 360.0F;
                    var14 = var13 + var17;
                    boolean var18 = var13 >= 0.0F;
                    boolean var19 = var15 >= 0.0F;
                    if (Math.abs(var16) <= 90.0F && Math.signum(var16) != Math.signum(var13)) {
                        if (Math.abs(var15 - var17) > 180.0F) {
                            var14 += 360.0F * Math.signum(var15);
                            var19 = var18;
                        } else if (var17 != 0.0F) {
                            var14 -= 360.0F * Math.signum(var15);
                        } else {
                            var19 = var18;
                        }
                    }

                    if (var19 != var18) {
                        var14 += 360.0F * Math.signum(var15);
                    }

                    var6[var7] = var14;
                }

                var6[var7 + 1] = var13;
                var9.rotation = var11 + var14 * var4;
            }
        }
    }

    private void queueEvents(AnimationState.TrackEntry var1, float var2) {
        float var3 = var1.animationStart;
        float var4 = var1.animationEnd;
        float var5 = var4 - var3;
        float var6 = var1.trackLast % var5;
        Object[] var7 = this.events.items;
        int var8 = 0;

        int var9;
        for (var9 = this.events.size; var8 < var9; var8++) {
            Event var10 = (Event)var7[var8];
            if (var10.time < var6) {
                break;
            }

            if (!(var10.time > var4)) {
                this.queue.event(var1, var10);
            }
        }

        boolean var12;
        if (var1.loop) {
            if (var5 == 0.0F) {
                var12 = true;
            } else {
                int var11 = (int)(var1.trackTime / var5);
                var12 = var11 > 0 && var11 > (int)(var1.trackLast / var5);
            }
        } else {
            var12 = var2 >= var4 && var1.animationLast < var4;
        }

        if (var12) {
            this.queue.complete(var1);
        }

        for (; var8 < var9; var8++) {
            Event var13 = (Event)var7[var8];
            if (!(var13.time < var3)) {
                this.queue.event(var1, var13);
            }
        }
    }

    public void clearTracks() {
        boolean var1 = this.queue.drainDisabled;
        this.queue.drainDisabled = true;
        int var2 = 0;

        for (int var3 = this.tracks.size; var2 < var3; var2++) {
            this.clearTrack(var2);
        }

        this.tracks.clear();
        this.queue.drainDisabled = var1;
        this.queue.drain();
    }

    public void clearTrack(int var1) {
        if (var1 < 0) {
            throw new IllegalArgumentException("trackIndex must be >= 0.");
        } else {
            if (var1 < this.tracks.size) {
                AnimationState.TrackEntry var2 = this.tracks.get(var1);
                if (var2 != null) {
                    this.queue.end(var2);
                    this.clearNext(var2);
                    AnimationState.TrackEntry var3 = var2;

                    while (true) {
                        AnimationState.TrackEntry var4 = var3.mixingFrom;
                        if (var4 == null) {
                            this.tracks.set(var2.trackIndex, null);
                            this.queue.drain();
                            return;
                        }

                        this.queue.end(var4);
                        var3.mixingFrom = null;
                        var3.mixingTo = null;
                        var3 = var4;
                    }
                }
            }
        }
    }

    private void setCurrent(int var1, AnimationState.TrackEntry var2, boolean var3) {
        AnimationState.TrackEntry var4 = this.expandToIndex(var1);
        this.tracks.set(var1, var2);
        var2.previous = null;
        if (var4 != null) {
            if (var3) {
                this.queue.interrupt(var4);
            }

            var2.mixingFrom = var4;
            var4.mixingTo = var2;
            var2.mixTime = 0.0F;
            if (var4.mixingFrom != null && var4.mixDuration > 0.0F) {
                var2.interruptAlpha = var2.interruptAlpha * Math.min(1.0F, var4.mixTime / var4.mixDuration);
            }

            var4.timelinesRotation.clear();
        }

        this.queue.start(var2);
    }

    public AnimationState.TrackEntry setAnimation(int var1, String var2, boolean var3) {
        Animation var4 = this.data.skeletonData.findAnimation(var2);
        if (var4 == null) {
            throw new IllegalArgumentException("Animation not found: " + var2);
        } else {
            return this.setAnimation(var1, var4, var3);
        }
    }

    public AnimationState.TrackEntry setAnimation(int var1, Animation var2, boolean var3) {
        if (var1 < 0) {
            throw new IllegalArgumentException("trackIndex must be >= 0.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("animation cannot be null.");
        } else {
            boolean var4 = true;
            AnimationState.TrackEntry var5 = this.expandToIndex(var1);
            if (var5 != null) {
                if (var5.nextTrackLast == -1.0F) {
                    this.tracks.set(var1, var5.mixingFrom);
                    this.queue.interrupt(var5);
                    this.queue.end(var5);
                    this.clearNext(var5);
                    var5 = var5.mixingFrom;
                    var4 = false;
                } else {
                    this.clearNext(var5);
                }
            }

            AnimationState.TrackEntry var6 = this.trackEntry(var1, var2, var3, var5);
            this.setCurrent(var1, var6, var4);
            this.queue.drain();
            return var6;
        }
    }

    public AnimationState.TrackEntry addAnimation(int var1, String var2, boolean var3, float var4) {
        Animation var5 = this.data.skeletonData.findAnimation(var2);
        if (var5 == null) {
            throw new IllegalArgumentException("Animation not found: " + var2);
        } else {
            return this.addAnimation(var1, var5, var3, var4);
        }
    }

    public AnimationState.TrackEntry addAnimation(int var1, Animation var2, boolean var3, float var4) {
        if (var1 < 0) {
            throw new IllegalArgumentException("trackIndex must be >= 0.");
        } else if (var2 == null) {
            throw new IllegalArgumentException("animation cannot be null.");
        } else {
            AnimationState.TrackEntry var5 = this.expandToIndex(var1);
            if (var5 != null) {
                while (var5.next != null) {
                    var5 = var5.next;
                }
            }

            AnimationState.TrackEntry var6 = this.trackEntry(var1, var2, var3, var5);
            if (var5 == null) {
                this.setCurrent(var1, var6, true);
                this.queue.drain();
                if (var4 < 0.0F) {
                    var4 = 0.0F;
                }
            } else {
                var5.next = var6;
                var6.previous = var5;
                if (var4 <= 0.0F) {
                    var4 = Math.max(var4 + var5.getTrackComplete() - var6.mixDuration, 0.0F);
                }
            }

            var6.delay = var4;
            return var6;
        }
    }

    public AnimationState.TrackEntry setEmptyAnimation(int var1, float var2) {
        AnimationState.TrackEntry var3 = this.setAnimation(var1, emptyAnimation, false);
        var3.mixDuration = var2;
        var3.trackEnd = var2;
        return var3;
    }

    public AnimationState.TrackEntry addEmptyAnimation(int var1, float var2, float var3) {
        AnimationState.TrackEntry var4 = this.addAnimation(var1, emptyAnimation, false, var3);
        if (var3 <= 0.0F) {
            var4.delay = Math.max(var4.delay + var4.mixDuration - var2, 0.0F);
        }

        var4.mixDuration = var2;
        var4.trackEnd = var2;
        return var4;
    }

    public void setEmptyAnimations(float var1) {
        boolean var2 = this.queue.drainDisabled;
        this.queue.drainDisabled = true;
        Object[] var3 = this.tracks.items;
        int var4 = 0;

        for (int var5 = this.tracks.size; var4 < var5; var4++) {
            AnimationState.TrackEntry var6 = (AnimationState.TrackEntry)var3[var4];
            if (var6 != null) {
                this.setEmptyAnimation(var6.trackIndex, var1);
            }
        }

        this.queue.drainDisabled = var2;
        this.queue.drain();
    }

    private AnimationState.TrackEntry expandToIndex(int var1) {
        if (var1 < this.tracks.size) {
            return this.tracks.get(var1);
        } else {
            this.tracks.ensureCapacity(var1 - this.tracks.size + 1);
            this.tracks.size = var1 + 1;
            return null;
        }
    }

    private AnimationState.TrackEntry trackEntry(int var1, Animation var2, boolean var3, AnimationState.TrackEntry var4) {
        AnimationState.TrackEntry var5 = this.trackEntryPool.obtain();
        var5.trackIndex = var1;
        var5.animation = var2;
        var5.loop = var3;
        var5.holdPrevious = false;
        var5.reverse = false;
        var5.shortestRotation = false;
        var5.eventThreshold = 0.0F;
        var5.alphaAttachmentThreshold = 0.0F;
        var5.mixAttachmentThreshold = 0.0F;
        var5.mixDrawOrderThreshold = 0.0F;
        var5.animationStart = 0.0F;
        var5.animationEnd = var2.getDuration();
        var5.animationLast = -1.0F;
        var5.nextAnimationLast = -1.0F;
        var5.delay = 0.0F;
        var5.trackTime = 0.0F;
        var5.trackLast = -1.0F;
        var5.nextTrackLast = -1.0F;
        var5.trackEnd = Float.MAX_VALUE;
        var5.timeScale = 1.0F;
        var5.alpha = 1.0F;
        var5.mixTime = 0.0F;
        var5.mixDuration = var4 == null ? 0.0F : this.data.getMix(var4.animation, var2);
        var5.interruptAlpha = 1.0F;
        var5.totalAlpha = 0.0F;
        var5.mixBlend = Animation.MixBlend.replace;
        return var5;
    }

    public void clearNext(AnimationState.TrackEntry var1) {
        for (AnimationState.TrackEntry var2 = var1.next; var2 != null; var2 = var2.next) {
            this.queue.dispose(var2);
        }

        var1.next = null;
    }

    void animationsChanged() {
        this.animationsChanged = false;
        this.propertyIds.clear(2048);
        int var1 = this.tracks.size;
        Object[] var2 = this.tracks.items;

        for (int var3 = 0; var3 < var1; var3++) {
            AnimationState.TrackEntry var4 = (AnimationState.TrackEntry)var2[var3];
            if (var4 != null) {
                while (var4.mixingFrom != null) {
                    var4 = var4.mixingFrom;
                }

                while (true) {
                    if (var4.mixingTo == null || var4.mixBlend != Animation.MixBlend.add) {
                        this.computeHold(var4);
                    }

                    var4 = var4.mixingTo;
                    if (var4 == null) {
                        break;
                    }
                }
            }
        }
    }

    private void computeHold(AnimationState.TrackEntry var1) {
        AnimationState.TrackEntry var2 = var1.mixingTo;
        Object[] var3 = var1.animation.timelines.items;
        int var4 = var1.animation.timelines.size;
        int[] var5 = var1.timelineMode.setSize(var4);
        var1.timelineHoldMix.clear();
        Object[] var6 = var1.timelineHoldMix.setSize(var4);
        ObjectSet var7 = this.propertyIds;
        if (var2 != null && var2.holdPrevious) {
            for (int var12 = 0; var12 < var4; var12++) {
                var5[var12] = addAll(var7, ((Animation.Timeline)var3[var12]).getPropertyIds()) ? 3 : 2;
            }
        } else {
            label56:
            for (int var8 = 0; var8 < var4; var8++) {
                Animation.Timeline var9 = (Animation.Timeline)var3[var8];
                String[] var10 = var9.getPropertyIds();
                if (!addAll(var7, var10)) {
                    var5[var8] = 0;
                } else if (var2 != null
                    && !(var9 instanceof Animation.AttachmentTimeline)
                    && !(var9 instanceof Animation.DrawOrderTimeline)
                    && !(var9 instanceof Animation.EventTimeline)
                    && var2.animation.hasTimeline(var10)) {
                    for (AnimationState.TrackEntry var11 = var2.mixingTo; var11 != null; var11 = var11.mixingTo) {
                        if (!var11.animation.hasTimeline(var10)) {
                            if (var11.mixDuration > 0.0F) {
                                var5[var8] = 4;
                                var6[var8] = var11;
                                continue label56;
                            }
                            break;
                        }
                    }

                    var5[var8] = 3;
                } else {
                    var5[var8] = 1;
                }
            }
        }
    }

    public AnimationState.TrackEntry getCurrent(int var1) {
        if (var1 < 0) {
            throw new IllegalArgumentException("trackIndex must be >= 0.");
        } else {
            return var1 >= this.tracks.size ? null : this.tracks.get(var1);
        }
    }

    public void addListener(AnimationState.AnimationStateListener var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("listener cannot be null.");
        } else {
            this.listeners.add(var1);
        }
    }

    public void removeListener(AnimationState.AnimationStateListener var1) {
        this.listeners.removeValue(var1, true);
    }

    public void clearListeners() {
        this.listeners.clear();
    }

    public void clearListenerNotifications() {
        this.queue.clear();
    }

    public float getTimeScale() {
        return this.timeScale;
    }

    public void setTimeScale(float var1) {
        this.timeScale = var1;
    }

    public AnimationStateData getData() {
        return this.data;
    }

    public void setData(AnimationStateData var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("data cannot be null.");
        } else {
            this.data = var1;
        }
    }

    public Array<AnimationState.TrackEntry> getTracks() {
        return this.tracks;
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder(64);
        Object[] var2 = this.tracks.items;
        int var3 = 0;

        for (int var4 = this.tracks.size; var3 < var4; var3++) {
            AnimationState.TrackEntry var5 = (AnimationState.TrackEntry)var2[var3];
            if (var5 != null) {
                if (var1.length() > 0) {
                    var1.append(", ");
                }

                var1.append(var5.toString());
            }
        }

        return var1.length() == 0 ? "<none>" : var1.toString();
    }

    private static boolean addAll(ObjectSet<String> var0, String[] var1) {
        boolean var2 = false;

        for (int var3 = 0; var3 < var1.length; var3++) {
            if (var0.add(var1[var3])) {
                var2 = true;
            }
        }

        return var2;
    }

    public abstract static class AnimationStateAdapter implements AnimationState.AnimationStateListener {
        @Override
        public void start(AnimationState.TrackEntry var1) {
        }

        @Override
        public void interrupt(AnimationState.TrackEntry var1) {
        }

        @Override
        public void end(AnimationState.TrackEntry var1) {
        }

        @Override
        public void dispose(AnimationState.TrackEntry var1) {
        }

        @Override
        public void complete(AnimationState.TrackEntry var1) {
        }

        @Override
        public void event(AnimationState.TrackEntry var1, Event var2) {
        }
    }

    public interface AnimationStateListener {
        void start(AnimationState.TrackEntry var1);

        void interrupt(AnimationState.TrackEntry var1);

        void end(AnimationState.TrackEntry var1);

        void dispose(AnimationState.TrackEntry var1);

        void complete(AnimationState.TrackEntry var1);

        void event(AnimationState.TrackEntry var1, Event var2);
    }

    class EventQueue {
        private final Array objects = new Array();
        boolean drainDisabled;

        void start(AnimationState.TrackEntry var1) {
            this.objects.add(AnimationState.EventType.start);
            this.objects.add(var1);
            AnimationState.this.animationsChanged = true;
        }

        void interrupt(AnimationState.TrackEntry var1) {
            this.objects.add(AnimationState.EventType.interrupt);
            this.objects.add(var1);
        }

        void end(AnimationState.TrackEntry var1) {
            this.objects.add(AnimationState.EventType.end);
            this.objects.add(var1);
            AnimationState.this.animationsChanged = true;
        }

        void dispose(AnimationState.TrackEntry var1) {
            this.objects.add(AnimationState.EventType.dispose);
            this.objects.add(var1);
        }

        void complete(AnimationState.TrackEntry var1) {
            this.objects.add(AnimationState.EventType.complete);
            this.objects.add(var1);
        }

        void event(AnimationState.TrackEntry var1, Event var2) {
            this.objects.add(AnimationState.EventType.event);
            this.objects.add(var1);
            this.objects.add(var2);
        }

        void drain() {
            if (!this.drainDisabled) {
                this.drainDisabled = true;
                SnapshotArray var1 = AnimationState.this.listeners;

                for (int var2 = 0; var2 < this.objects.size; var2 += 2) {
                    AnimationState.EventType var3 = (AnimationState.EventType)this.objects.get(var2);
                    AnimationState.TrackEntry var4 = (AnimationState.TrackEntry)this.objects.get(var2 + 1);
                    int var5 = var1.size;
                    Object[] var6 = var1.begin();
                    switch (var3) {
                        case start:
                            if (var4.listener != null) {
                                var4.listener.start(var4);
                            }

                            for (int var13 = 0; var13 < var5; var13++) {
                                ((AnimationState.AnimationStateListener)var6[var13]).start(var4);
                            }
                            break;
                        case interrupt:
                            if (var4.listener != null) {
                                var4.listener.interrupt(var4);
                            }

                            for (int var12 = 0; var12 < var5; var12++) {
                                ((AnimationState.AnimationStateListener)var6[var12]).interrupt(var4);
                            }
                            break;
                        case end:
                            if (var4.listener != null) {
                                var4.listener.end(var4);
                            }

                            for (int var10 = 0; var10 < var5; var10++) {
                                ((AnimationState.AnimationStateListener)var6[var10]).end(var4);
                            }
                        case dispose:
                            if (var4.listener != null) {
                                var4.listener.dispose(var4);
                            }

                            for (int var11 = 0; var11 < var5; var11++) {
                                ((AnimationState.AnimationStateListener)var6[var11]).dispose(var4);
                            }

                            AnimationState.this.trackEntryPool.free(var4);
                            break;
                        case complete:
                            if (var4.listener != null) {
                                var4.listener.complete(var4);
                            }

                            for (int var9 = 0; var9 < var5; var9++) {
                                ((AnimationState.AnimationStateListener)var6[var9]).complete(var4);
                            }
                            break;
                        case event:
                            Event var7 = (Event)this.objects.get(var2++ + 2);
                            if (var4.listener != null) {
                                var4.listener.event(var4, var7);
                            }

                            for (int var8 = 0; var8 < var5; var8++) {
                                ((AnimationState.AnimationStateListener)var6[var8]).event(var4, var7);
                            }
                    }

                    var1.end();
                }

                this.clear();
                this.drainDisabled = false;
            }
        }

        void clear() {
            this.objects.clear();
        }
    }

    private static enum EventType {
        start,
        interrupt,
        end,
        dispose,
        complete,
        event;
    }

    public static class TrackEntry implements Poolable {
        Animation animation;
        AnimationState.TrackEntry previous;
        AnimationState.TrackEntry next;
        AnimationState.TrackEntry mixingFrom;
        AnimationState.TrackEntry mixingTo;
        AnimationState.AnimationStateListener listener;
        int trackIndex;
        boolean loop;
        boolean holdPrevious;
        boolean reverse;
        boolean shortestRotation;
        float eventThreshold;
        float mixAttachmentThreshold;
        float alphaAttachmentThreshold;
        float mixDrawOrderThreshold;
        float animationStart;
        float animationEnd;
        float animationLast;
        float nextAnimationLast;
        float delay;
        float trackTime;
        float trackLast;
        float nextTrackLast;
        float trackEnd;
        float timeScale;
        float alpha;
        float mixTime;
        float mixDuration;
        float interruptAlpha;
        float totalAlpha;
        Animation.MixBlend mixBlend = Animation.MixBlend.replace;
        final IntArray timelineMode = new IntArray();
        final Array<AnimationState.TrackEntry> timelineHoldMix = new Array<>();
        final FloatArray timelinesRotation = new FloatArray();

        @Override
        public void reset() {
            this.previous = null;
            this.next = null;
            this.mixingFrom = null;
            this.mixingTo = null;
            this.animation = null;
            this.listener = null;
            this.timelineMode.clear();
            this.timelineHoldMix.clear();
            this.timelinesRotation.clear();
        }

        public int getTrackIndex() {
            return this.trackIndex;
        }

        public Animation getAnimation() {
            return this.animation;
        }

        public void setAnimation(Animation var1) {
            if (var1 == null) {
                throw new IllegalArgumentException("animation cannot be null.");
            } else {
                this.animation = var1;
            }
        }

        public boolean getLoop() {
            return this.loop;
        }

        public void setLoop(boolean var1) {
            this.loop = var1;
        }

        public float getDelay() {
            return this.delay;
        }

        public void setDelay(float var1) {
            if (var1 < 0.0F) {
                throw new IllegalArgumentException("delay must be >= 0.");
            } else {
                this.delay = var1;
            }
        }

        public float getTrackTime() {
            return this.trackTime;
        }

        public void setTrackTime(float var1) {
            this.trackTime = var1;
        }

        public float getTrackEnd() {
            return this.trackEnd;
        }

        public void setTrackEnd(float var1) {
            this.trackEnd = var1;
        }

        public float getTrackComplete() {
            float var1 = this.animationEnd - this.animationStart;
            if (var1 != 0.0F) {
                if (this.loop) {
                    return var1 * (1 + (int)(this.trackTime / var1));
                }

                if (this.trackTime < var1) {
                    return var1;
                }
            }

            return this.trackTime;
        }

        public float getAnimationStart() {
            return this.animationStart;
        }

        public void setAnimationStart(float var1) {
            this.animationStart = var1;
        }

        public float getAnimationEnd() {
            return this.animationEnd;
        }

        public void setAnimationEnd(float var1) {
            this.animationEnd = var1;
        }

        public float getAnimationLast() {
            return this.animationLast;
        }

        public void setAnimationLast(float var1) {
            this.animationLast = var1;
            this.nextAnimationLast = var1;
        }

        public float getAnimationTime() {
            if (this.loop) {
                float var2 = this.animationEnd - this.animationStart;
                return var2 == 0.0F ? this.animationStart : this.trackTime % var2 + this.animationStart;
            } else {
                float var1 = this.trackTime + this.animationStart;
                return this.animationEnd >= this.animation.duration ? var1 : Math.min(var1, this.animationEnd);
            }
        }

        public float getTimeScale() {
            return this.timeScale;
        }

        public void setTimeScale(float var1) {
            this.timeScale = var1;
        }

        public AnimationState.AnimationStateListener getListener() {
            return this.listener;
        }

        public void setListener(AnimationState.AnimationStateListener var1) {
            this.listener = var1;
        }

        public float getAlpha() {
            return this.alpha;
        }

        public void setAlpha(float var1) {
            this.alpha = var1;
        }

        public float getEventThreshold() {
            return this.eventThreshold;
        }

        public void setEventThreshold(float var1) {
            this.eventThreshold = var1;
        }

        public float getAlphaAttachmentThreshold() {
            return this.alphaAttachmentThreshold;
        }

        public void setAlphaAttachmentThreshold(float var1) {
            this.alphaAttachmentThreshold = var1;
        }

        public float getMixAttachmentThreshold() {
            return this.mixAttachmentThreshold;
        }

        public void setMixAttachmentThreshold(float var1) {
            this.mixAttachmentThreshold = var1;
        }

        public float getMixDrawOrderThreshold() {
            return this.mixDrawOrderThreshold;
        }

        public void setMixDrawOrderThreshold(float var1) {
            this.mixDrawOrderThreshold = var1;
        }

        public AnimationState.TrackEntry getNext() {
            return this.next;
        }

        public AnimationState.TrackEntry getPrevious() {
            return this.previous;
        }

        public boolean wasApplied() {
            return this.nextTrackLast != -1.0F;
        }

        public boolean isNextReady() {
            return this.next != null && this.nextTrackLast - this.next.delay >= 0.0F;
        }

        public boolean isComplete() {
            return this.trackTime >= this.animationEnd - this.animationStart;
        }

        public float getMixTime() {
            return this.mixTime;
        }

        public void setMixTime(float var1) {
            this.mixTime = var1;
        }

        public float getMixDuration() {
            return this.mixDuration;
        }

        public void setMixDuration(float var1) {
            this.mixDuration = var1;
        }

        public void setMixDuration(float var1, float var2) {
            this.mixDuration = var1;
            if (var2 <= 0.0F) {
                if (this.previous != null) {
                    var2 = Math.max(var2 + this.previous.getTrackComplete() - var1, 0.0F);
                } else {
                    var2 = 0.0F;
                }
            }

            this.delay = var2;
        }

        public Animation.MixBlend getMixBlend() {
            return this.mixBlend;
        }

        public void setMixBlend(Animation.MixBlend var1) {
            if (var1 == null) {
                throw new IllegalArgumentException("mixBlend cannot be null.");
            } else {
                this.mixBlend = var1;
            }
        }

        public AnimationState.TrackEntry getMixingFrom() {
            return this.mixingFrom;
        }

        public AnimationState.TrackEntry getMixingTo() {
            return this.mixingTo;
        }

        public void setHoldPrevious(boolean var1) {
            this.holdPrevious = var1;
        }

        public boolean getHoldPrevious() {
            return this.holdPrevious;
        }

        public void setShortestRotation(boolean var1) {
            this.shortestRotation = var1;
        }

        public boolean getShortestRotation() {
            return this.shortestRotation;
        }

        public void resetRotationDirections() {
            this.timelinesRotation.clear();
        }

        public void setReverse(boolean var1) {
            this.reverse = var1;
        }

        public boolean getReverse() {
            return this.reverse;
        }

        public boolean isEmptyAnimation() {
            return this.animation == AnimationState.emptyAnimation;
        }

        @Override
        public String toString() {
            return this.animation == null ? "<none>" : this.animation.name;
        }
    }
}
