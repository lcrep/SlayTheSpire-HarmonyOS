package sts2regent.character;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.PolygonSpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import s2regents.spine42.AnimationState;
import s2regents.spine42.AnimationStateData;
import s2regents.spine42.Skeleton;
import s2regents.spine42.SkeletonBinary;
import s2regents.spine42.SkeletonData;
import s2regents.spine42.SkeletonRenderer;
import s2regents.spine42.attachments.AtlasAttachmentLoader;

public final class RegentRig {
    public final TextureAtlas atlas;
    public final SkeletonData data;
    public final Skeleton skeleton;
    public final AnimationState state;
    public final AnimationStateData stateData;
    private final SkeletonRenderer renderer;
    private final Color tint = new Color(1.0F, 1.0F, 1.0F, 1.0F);
    private String idleName;
    private String hurtName;
    private String dieName;
    private String attackName;
    private static boolean extracted = false;

    public RegentRig(String var1) {
        File var2 = materialize(var1);
        this.atlas = new TextureAtlas(new FileHandle(new File(var2, "monster.atlas")));
        SkeletonBinary var3 = new SkeletonBinary(new AtlasAttachmentLoader(this.atlas));
        this.data = var3.readSkeletonData(new FileHandle(new File(var2, "monster.skel")));
        this.skeleton = new Skeleton(this.data);
        this.stateData = new AnimationStateData(this.data);
        this.state = new AnimationState(this.stateData);
        this.renderer = new SkeletonRenderer();
        this.renderer.setPremultipliedAlpha(false);
        this.idleName = this.pick("Idle", "idle_loop", "idle");
        this.hurtName = this.pick("Hit", "hurt", "hurt_loop");
        this.dieName = this.pick("Die", "die");
        this.attackName = this.pick("Attack", "attack");
        if (this.idleName != null) {
            this.state.setAnimation(0, this.idleName, true);
        }

        this.skeleton.setToSetupPose();
        this.skeleton.updateWorldTransform(Skeleton.Physics.update);
    }

    public String pick(String... var1) {
        for (int var2 = 0; var2 < var1.length; var2++) {
            String var3 = var1[var2];
            if (var3 != null) {
                for (int var4 = 0; var4 < this.data.getAnimations().size; var4++) {
                    if (var3.equals(this.data.getAnimations().get(var4).getName())) {
                        return var3;
                    }
                }
            }
        }

        return null;
    }

    public void play(String var1, boolean var2) {
        String var3 = this.pick(var1);
        if (var3 != null) {
            this.state.setAnimation(0, var3, var2);
        }
    }

    public void playIdle() {
        if (this.idleName != null) {
            this.state.setAnimation(0, this.idleName, true);
        }
    }

    public void playHurt() {
        if (this.hurtName != null) {
            this.state.setAnimation(0, this.hurtName, false);
            this.state.addAnimation(0, this.idleName, true, 0.0F);
        }
    }

    public void playDeath() {
        if (this.dieName != null) {
            this.state.setAnimation(0, this.dieName, false);
        }
    }

    public void playAttack() {
        if (this.attackName != null) {
            this.state.setAnimation(0, this.attackName, false);
            this.state.addAnimation(0, this.idleName, true, 0.0F);
        }
    }

    public float nativeHeight() {
        return this.data.getHeight();
    }

    public void update(float var1) {
        this.state.update(var1);
        this.state.apply(this.skeleton);
        this.skeleton.updateWorldTransform(Skeleton.Physics.update);
    }

    public void draw(PolygonSpriteBatch var1, float var2, float var3, float var4, boolean var5) {
        this.skeleton.setPosition(var2, var3);
        this.skeleton.setScale(var4, var4);
        this.skeleton.setColor(this.tint);
        this.skeleton.updateWorldTransform(Skeleton.Physics.update);
        this.renderer.draw(var1, this.skeleton);
    }

    private static File materialize(String var0) {
        File var1 = new File(System.getProperty("java.io.tmpdir"), "sts1regent_rig");
        String[] var2 = new String[]{"monster.atlas", "monster.skel", "monster1.png"};
        if (extracted && var1.isDirectory()) {
            return var1;
        } else if (!var1.isDirectory() && !var1.mkdirs()) {
            throw new RuntimeException("cannot create " + var1);
        } else {
            for (int var3 = 0; var3 < var2.length; var3++) {
                String var4 = "/" + var0 + var2[var3];
                InputStream var5 = RegentRig.class.getResourceAsStream(var4);
                if (var5 == null) {
                    throw new RuntimeException("missing resource " + var4);
                }

                FileOutputStream var6 = null;

                try {
                    var6 = new FileOutputStream(new File(var1, var2[var3]));
                    byte[] var7 = new byte[8192];

                    int var8;
                    while ((var8 = var5.read(var7)) > 0) {
                        var6.write(var7, 0, var8);
                    }
                } catch (Exception var19) {
                    throw new RuntimeException("extract failed " + var4, var19);
                } finally {
                    try {
                        var5.close();
                    } catch (Exception var18) {
                    }

                    if (var6 != null) {
                        try {
                            var6.close();
                        } catch (Exception var17) {
                        }
                    }
                }
            }

            extracted = true;
            return var1;
        }
    }
}
