package sts2regent.character;

import basemod.abstracts.CustomEnergyOrb;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import sts2regent.RegentMod;
import sts2regent.util.Stars;

public class RegentEnergyOrb extends CustomEnergyOrb {
    public static final float X_OFFSET = 100.0F;
    public static final float ORB_SCALE = 0.72F;
    private static Texture star1;
    private static Texture star2;
    private static Texture star3;
    private static boolean tried = false;
    private static float ang2 = 0.0F;
    private static float ang3 = 0.0F;

    public RegentEnergyOrb(String[] var1, String var2, float[] var3) {
        super(var1, var2, var3);
    }

    public static void preload() {
        load();
    }

    @Override
    public void updateOrb(int var1) {
        super.updateOrb(var1);
        float var2 = Gdx.graphics.getDeltaTime();
        float var3 = var1 > 0 ? 1.0F : 0.25F;
        ang2 += var2 * 22.0F * var3;
        ang3 -= var2 * 34.0F * var3;
    }

    @Override
    public void renderOrb(SpriteBatch var1, boolean var2, float var3, float var4) {
        try {
            load();
            if (star1 != null) {
                float var5 = 0.72F * Settings.scale;
                float var6 = 128.0F * var5;
                float var7 = 128.0F * var5;
                float var8 = var3 + 100.0F * Settings.scale;
                boolean var10 = Stars.amount() > 0;
                if (var10) {
                    var1.setColor(Color.WHITE);
                } else {
                    var1.setColor(0.55F, 0.62F, 0.72F, 0.75F);
                }

                draw(var1, star1, var8, var4, var6, var7, 0.0F);
                if (star2 != null) {
                    draw(var1, star2, var8, var4, var6, var7, ang2);
                }

                if (star3 != null) {
                    draw(var1, star3, var8, var4, var6, var7, ang3);
                }

                var1.setColor(Color.WHITE);
            }
        } catch (Throwable var11) {
        }

        super.renderOrb(var1, var2, var3, var4);
    }

    private static void draw(SpriteBatch var0, Texture var1, float var2, float var3, float var4, float var5, float var6) {
        var0.draw(
            var1,
            var2 - var4 / 2.0F,
            var3 - var5 / 2.0F,
            var4 / 2.0F,
            var5 / 2.0F,
            var4,
            var5,
            1.0F,
            1.0F,
            var6,
            0,
            0,
            var1.getWidth(),
            var1.getHeight(),
            false,
            false
        );
    }

    private static void load() {
        if (!tried) {
            tried = true;
            star1 = tex("star_orb_1.png");
            star2 = tex("star_orb_2.png");
            star3 = tex("star_orb_3.png");
            RegentMod.logger.info("[Regent] second orb (StS2 energy_star) ready=" + (star1 != null));
        }
    }

    private static Texture tex(String var0) {
        try {
            File var1 = new File(System.getProperty("java.io.tmpdir"), "sts1regent_rig");
            if (!var1.isDirectory()) {
                var1.mkdirs();
            }

            File var2 = new File(var1, var0);
            InputStream var3 = RegentEnergyOrb.class.getResourceAsStream("/sts2_regent/images/character/cardback/" + var0);
            if (var3 == null) {
                return null;
            } else {
                FileOutputStream var4 = new FileOutputStream(var2);
                byte[] var5 = new byte[4096];

                int var6;
                while ((var6 = var3.read(var5)) > 0) {
                    var4.write(var5, 0, var6);
                }

                var4.close();
                var3.close();
                Pixmap var7 = new Pixmap(new FileHandle(var2));
                Texture var8 = new Texture(var7);
                var7.dispose();
                var8.setFilter(TextureFilter.Linear, TextureFilter.Linear);
                return var8;
            }
        } catch (Throwable var9) {
            RegentMod.logger.warn("[Regent] star orb texture fail: " + var0, var9);
            return null;
        }
    }
}
