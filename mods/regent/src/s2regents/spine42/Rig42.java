package s2regents.spine42;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.FloatArray;
import s2regents.spine42.attachments.AtlasAttachmentLoader;
import s2regents.spine42.attachments.ClippingAttachment;

public class Rig42 {
    private TextureAtlas atlas;
    private SkeletonRenderer renderer;
    private final Matrix4 transform = new Matrix4();
    public Skeleton skeleton;
    public AnimationState state;
    public AnimationStateData stateData;
    public SkeletonData data;
    public String idle;
    public String hurt;
    public String die;
    public boolean dead;
    public String skinName = "default";
    public int skinFilled = -1;
    private boolean stripClip = false;
    private final Color color = new Color(Color.WHITE);
    private String[] hidePrefix;
    private float hideFarR = 0.0F;
    private String[] keepPrefix;
    private final Vector2 bOff = new Vector2();
    private final Vector2 bSize = new Vector2();
    private final FloatArray bTmp = new FloatArray();
    private static final Matrix4 IDENTITY = new Matrix4();

    private Rig42() {
    }

    public static Rig42 load(String var0) {
        Rig42 var1 = new Rig42();

        try {
            var1.atlas = new TextureAtlas(Gdx.files.internal(var0 + "monster.atlas"));
            Texture var2 = var1.atlas.getTextures().first();
            var2.setFilter(TextureFilter.Linear, TextureFilter.Linear);
            var1.renderer = new SkeletonRenderer();
            var1.renderer.setPremultipliedAlpha(false);
            SkeletonBinary var3 = new SkeletonBinary(new AtlasAttachmentLoader(var1.atlas));
            var1.data = var3.readSkeletonData(Gdx.files.internal(var0 + "monster.skel"));
            var1.skeleton = new Skeleton(var1.data);
            var1.pickBestSkin();
            if (var0.contains("phantasmal_gardener")) {
                var1.stripClip = true;
            }

            var1.skeleton.setToSetupPose();
            var1.stateData = new AnimationStateData(var1.data);
            var1.stateData.setDefaultMix(0.08F);
            var1.state = new AnimationState(var1.stateData);
            var1.idle = pick(var1.data, "idle_loop", "idle", "Idle");
            if (var1.idle == null) {
                var1.idle = pick(var1.data, "idle_loop1", "idle1", "idle_loop_1", "sleep_loop", "intro_loop", "body/idle_loop", "left/idle_loop");
            }

            var1.hurt = pick(var1.data, "hurt", "hurt_extended", "Hit");
            if (var1.hurt == null) {
                var1.hurt = pick(var1.data, "hurt1", "hurt_sleeping", "hurt_intangible", "reactions/hurt_left", "left/hurt");
            }

            var1.die = pick(var1.data, "die", "death", "Dead", "wither");
            if (var1.die == null) {
                var1.die = pick(var1.data, "die_intangible", "body/die", "left/die");
            }

            if (var1.idle != null) {
                var1.state.setAnimation(0, var1.idle, true);
            }

            var1.state.update(0.0F);
            var1.state.apply(var1.skeleton);
            var1.skeleton.updateWorldTransform(Skeleton.Physics.update);
            return var1;
        } catch (Throwable var4) {
            System.out.println("[Sts2Elite] spine42 load failed: " + var0 + " " + var4);
            if (var1.atlas != null) {
                var1.atlas.dispose();
            }

            return null;
        }
    }

    private void pickBestSkin() {
        try {
            Array var1 = this.data.getSkins();
            int var2 = -1;
            int var3 = -1;

            for (int var4 = 0; var4 < var1.size; var4++) {
                Skeleton var5 = new Skeleton(this.data);
                var5.setSkin((Skin)var1.get(var4));
                var5.setToSetupPose();
                int var6 = 0;

                for (int var7 = 0; var7 < var5.getSlots().size; var7++) {
                    if (var5.getSlots().get(var7).getAttachment() != null) {
                        var6++;
                    }
                }

                if (var6 > var3) {
                    var3 = var6;
                    var2 = var4;
                }
            }

            if (var2 >= 0) {
                this.skeleton.setSkin((Skin)var1.get(var2));
                this.skinName = ((Skin)var1.get(var2)).getName();
            }

            this.skinFilled = var3;
        } catch (Throwable var8) {
        }
    }

    private void stripClips() {
        try {
            for (int var1 = 0; var1 < this.skeleton.getSlots().size; var1++) {
                Slot var2 = this.skeleton.getSlots().get(var1);
                if (var2.getAttachment() instanceof ClippingAttachment) {
                    var2.setAttachment(null);
                }
            }
        } catch (Throwable var3) {
        }
    }

    private static String pick(SkeletonData var0, String... var1) {
        for (String var5 : var1) {
            if (var0.findAnimation(var5) != null) {
                return var5;
            }
        }

        return null;
    }

    public void setHidePrefix(String... var1) {
        this.hidePrefix = var1;
        this.hideSlots();
    }

    public void setKeepPrefix(String... var1) {
        this.keepPrefix = var1;
        this.hideSlots();
    }

    public void setHideFarRadius(float var1) {
        this.hideFarR = var1;
        this.hideSlots();
    }

    private void hideSlots() {
        try {
            for (int var1 = 0; var1 < this.skeleton.getSlots().size; var1++) {
                Slot var2 = this.skeleton.getSlots().get(var1);
                String var3 = var2.getData().getName();
                boolean var4 = false;
                if (this.keepPrefix != null) {
                    var4 = true;

                    for (String var8 : this.keepPrefix) {
                        if (var3.startsWith(var8)) {
                            var4 = false;
                            break;
                        }
                    }
                }

                if (!var4 && this.hidePrefix != null) {
                    for (String var16 : this.hidePrefix) {
                        if (var3.startsWith(var16)) {
                            var4 = true;
                            break;
                        }
                    }
                }

                if (!var4) {
                    String var11 = var3.toLowerCase();
                    if (var11.contains("target") || var11.contains("freezeframe")) {
                        var4 = true;
                    } else if (this.hideFarR > 0.0F && var2.getAttachment() != null) {
                        float var13 = var2.getBone().getWorldX();
                        float var15 = var2.getBone().getWorldY();
                        if (Math.abs(var13) > this.hideFarR || Math.abs(var15) > this.hideFarR) {
                            var4 = true;
                        }
                    }
                }

                if (var4) {
                    var2.setAttachment(null);
                }
            }
        } catch (Throwable var9) {
        }
    }

    public void update(float var1) {
        this.state.update(var1);
        this.state.apply(this.skeleton);
        if (this.stripClip) {
            this.stripClips();
        }

        this.hideSlots();
        this.skeleton.updateWorldTransform(Skeleton.Physics.update);
    }

    public void playOnce(String var1) {
        if (var1 != null && this.state != null && this.data != null && this.data.findAnimation(var1) != null) {
            this.dead = false;
            this.state.setAnimation(0, var1, false);
            if (this.idle != null) {
                this.state.addAnimation(0, this.idle, true, 0.1F);
            }
        }
    }

    public void playLoop(String var1) {
        if (var1 != null && this.state != null && this.data != null && this.data.findAnimation(var1) != null) {
            this.dead = false;
            this.state.setAnimation(0, var1, true);
        }
    }

    public void setHurt(String var1) {
        if (this.data != null && this.state != null && var1 != null && this.data.findAnimation(var1) != null) {
            this.hurt = var1;
        }
    }

    public void forceAnims(String var1, String var2, String var3) {
        if (this.data != null && this.state != null) {
            if (var1 != null && this.data.findAnimation(var1) != null) {
                this.idle = var1;
            }

            if (var2 != null && this.data.findAnimation(var2) != null) {
                this.hurt = var2;
            }

            if (var3 != null && this.data.findAnimation(var3) != null) {
                this.die = var3;
            }

            if (this.idle != null) {
                this.state.setAnimation(0, this.idle, true);
            }
        }
    }

    public void playHurt() {
        if (!this.dead && this.hurt != null) {
            this.state.setAnimation(0, this.hurt, false);
            if (this.idle != null) {
                this.state.addAnimation(0, this.idle, true, 0.05F);
            }
        }
    }

    public void playDie() {
        if (!this.dead) {
            this.dead = true;
            if (this.die != null) {
                this.state.setAnimation(0, this.die, false);
            }
        }
    }

    public void reset() {
        this.dead = false;
        if (this.idle != null) {
            this.state.setAnimation(0, this.idle, true);
        }
    }

    public float width() {
        return this.data.getWidth();
    }

    public void liveBounds(Vector2 var1, Vector2 var2) {
        try {
            this.skeleton.getBounds(this.bOff, this.bSize, this.bTmp);
        } catch (Throwable var4) {
            this.bOff.set(this.data.getX(), this.data.getY());
            this.bSize.set(this.data.getWidth(), this.data.getHeight());
        }

        var1.set(this.bOff);
        var2.set(this.bSize);
    }

    public float height() {
        return this.data.getHeight() > 1.0F ? this.data.getHeight() : 1.0F;
    }

    public void draw(PolygonSpriteBatch var1, float var2, float var3, float var4, Color var5) {
        this.color.set(var5);
        this.skeleton.setColor(this.color);
        this.transform.idt();
        this.transform.translate(var2, var3, 0.0F);
        this.transform.scale(var4, var4, 1.0F);
        var1.setTransformMatrix(this.transform);
        this.renderer.draw(var1, this.skeleton);
    }

    public static void restore(PolygonSpriteBatch var0) {
        var0.setTransformMatrix(IDENTITY);
    }

    public void dispose() {
        if (this.atlas != null) {
            this.atlas.dispose();
            this.atlas = null;
        }
    }
}
