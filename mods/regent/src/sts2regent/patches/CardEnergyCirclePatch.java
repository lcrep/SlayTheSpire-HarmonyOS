package sts2regent.patches;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.screens.SingleCardViewPopup;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import sts2regent.RegentMod;
import sts2regent.character.RegentCharacter;
import sts2regent.util.StarCards;

public class CardEnergyCirclePatch {
    private static Texture tex;
    private static Texture texBig;
    private static Texture texStar;
    private static Texture texStarBig;
    private static boolean tried = false;
    private static boolean triedBig = false;
    private static boolean triedStar = false;
    private static boolean triedStarBig = false;
    private static boolean logged = false;
    private static final GlyphLayout GL = new GlyphLayout();
    private static Field fCard;

    public static void preload() {
        load();
        loadBig();
        loadStar();
        loadStarBig();
    }

    private static void loadStar() {
        if (!triedStar) {
            triedStar = true;
            texStar = loadTex("star_orb_1.png", "card_star_orb.png");
            if (texStar != null) {
                RegentMod.logger.info("[Regent] card star orb ready " + texStar.getWidth() + "x" + texStar.getHeight());
            }
        }
    }

    private static void loadStarBig() {
        if (!triedStarBig) {
            triedStarBig = true;
            texStarBig = loadTex("star_orb_1.png", "card_star_orb_big.png");
            if (texStarBig == null) {
                texStarBig = texStar;
            }
        }
    }

    private static void loadBig() {
        if (!triedBig) {
            triedBig = true;
            texBig = loadTex("energy_orb_p.png", "card_energy_orb_p.png");
            if (texBig != null) {
                RegentMod.logger.info("[Regent] card energy orb (big) ready " + texBig.getWidth() + "x" + texBig.getHeight());
            }
        }
    }

    private static Texture loadTex(String var0, String var1) {
        try {
            InputStream var2 = CardEnergyCirclePatch.class.getResourceAsStream("/sts2_regent/images/character/cardback/" + var0);
            if (var2 == null) {
                RegentMod.logger.warn("[Regent] card energy orb image missing: " + var0);
                return null;
            } else {
                File var3 = new File(System.getProperty("java.io.tmpdir"), "sts1regent_rig");
                if (!var3.isDirectory()) {
                    var3.mkdirs();
                }

                File var4 = new File(var3, var1);
                FileOutputStream var5 = new FileOutputStream(var4);
                byte[] var6 = new byte[8192];

                int var7;
                while ((var7 = var2.read(var6)) > 0) {
                    var5.write(var6, 0, var7);
                }

                var5.close();
                var2.close();
                return new Texture(Gdx.files.absolute(var4.getAbsolutePath()));
            }
        } catch (Throwable var8) {
            RegentMod.logger.warn("[Regent] card energy orb load failed (" + var0 + "): " + var8);
            return null;
        }
    }

    private static void load() {
        if (!tried) {
            tried = true;
            tex = loadTex("energy_orb.png", "card_energy_orb.png");
            if (tex != null) {
                RegentMod.logger.info("[Regent] card energy orb ready " + tex.getWidth() + "x" + tex.getHeight());
            }
        }
    }

    private static void drawStarOrb(
        SpriteBatch var0, Texture var1, float var2, float var3, float var4, float var5, float var6, int var7, float var8, float var9
    ) {
        var0.setColor(Color.WHITE);
        var0.draw(
            var1,
            var2 + var4 - var6 / 2.0F,
            var3 + var5 - var6 / 2.0F,
            var6 / 2.0F - var4,
            var6 / 2.0F - var5,
            var6,
            var6,
            1.0F,
            1.0F,
            var9,
            0,
            0,
            var1.getWidth(),
            var1.getHeight(),
            false,
            false
        );
        var0.setColor(Color.WHITE);
        String var10 = var7 == 0 ? "X" : String.valueOf(var7);
        BitmapFont var11 = FontHelper.cardEnergyFont_L;
        float var12 = var11.getData().scaleX;
        var11.getData().setScale(var8);
        FontHelper.renderRotatedText(var0, var11, var10, var2, var3, var4, var5, var9, false, Color.WHITE);
        var11.getData().setScale(var12);
    }

    static {
        try {
            fCard = SingleCardViewPopup.class.getDeclaredField("card");
            fCard.setAccessible(true);
        } catch (Throwable var1) {
            fCard = null;
        }
    }

    @SpirePatch(
        clz = AbstractCard.class,
        method = "renderEnergy"
    )
    public static class Patch {
        @SpirePrefixPatch
        public static void Prefix(AbstractCard var0, SpriteBatch var1) {
            try {
                CardEnergyCirclePatch.load();
                CardEnergyCirclePatch.loadStar();
                if (var0 == null || CardEnergyCirclePatch.tex == null) {
                    return;
                }

                if (var0.color != RegentCharacter.Meta.CARD_COLOR) {
                    return;
                }

                if (var0.isLocked) {
                    return;
                }

                if (var0.cost == -2) {
                    return;
                }

                float var2 = var0.drawScale * Settings.scale;
                AtlasRegion var3 = ImageMaster.CARD_RED_ORB;
                if (var3 == null) {
                    return;
                }

                float var4 = var3.originalWidth;
                float var5 = var3.originalHeight;
                float var6 = var3.offsetX;
                float var7 = var3.offsetY;
                float var8 = var3.packedWidth;
                float var9 = var3.packedHeight;
                if (var4 <= 0.0F || var5 <= 0.0F || var8 <= 0.0F || var9 <= 0.0F) {
                    return;
                }

                var1.setColor(Color.WHITE);
                var1.draw(
                    CardEnergyCirclePatch.tex,
                    var0.current_x + var6 - var4 / 2.0F,
                    var0.current_y + var7 - var5 / 2.0F,
                    var4 / 2.0F - var6,
                    var5 / 2.0F - var7,
                    var8,
                    var9,
                    var2,
                    var2,
                    var0.angle,
                    0,
                    0,
                    CardEnergyCirclePatch.tex.getWidth(),
                    CardEnergyCirclePatch.tex.getHeight(),
                    false,
                    false
                );
                var1.setColor(Color.WHITE);
                if (!CardEnergyCirclePatch.logged) {
                    CardEnergyCirclePatch.logged = true;
                    RegentMod.logger.info("[Regent] card orb geom orig=" + var4 + "x" + var5 + " packed=" + var8 + "x" + var9 + " offset=" + var6 + "," + var7);
                }

                int var10 = StarCards.costOf(var0);
                if (var10 >= 0 && CardEnergyCirclePatch.texStar != null) {
                    float var11 = var8 * var2;
                    float var12 = var9 * var2;
                    float var13 = var0.current_x + var6 - var4 / 2.0F + (var4 / 2.0F - var6) * (1.0F - var2) + var11 / 2.0F;
                    float var14 = var0.current_y + var7 - var5 / 2.0F + (var5 / 2.0F - var7) * (1.0F - var2) + var12 / 2.0F;
                    float var15 = var13 - var0.current_x - 0.3F * var11;
                    float var16 = var14 - var0.current_y - 0.52F * var12;
                    CardEnergyCirclePatch.drawStarOrb(
                        var1,
                        CardEnergyCirclePatch.texStar,
                        var0.current_x,
                        var0.current_y,
                        var15,
                        var16,
                        0.6F * var11,
                        var10,
                        var0.drawScale * 0.58F,
                        var0.angle
                    );
                }
            } catch (Throwable var17) {
            }
        }
    }

    @SpirePatch(
        clz = SingleCardViewPopup.class,
        method = "renderCost"
    )
    public static class PopupPatch {
        @SpirePrefixPatch
        public static void Prefix(SingleCardViewPopup var0, SpriteBatch var1) {
            try {
                CardEnergyCirclePatch.loadBig();
                CardEnergyCirclePatch.loadStarBig();
                if (CardEnergyCirclePatch.texBig == null) {
                    return;
                }

                AbstractCard var2 = (AbstractCard)CardEnergyCirclePatch.fCard.get(var0);
                if (var2 == null || var2.color != RegentCharacter.Meta.CARD_COLOR) {
                    return;
                }

                if (var2.cost == -2) {
                    return;
                }

                AtlasRegion var3 = ImageMaster.CARD_RED_ORB_L;
                if (var3 == null) {
                    return;
                }

                float var4 = var3.originalWidth;
                float var5 = var3.originalHeight;
                float var6 = var3.offsetX;
                float var7 = var3.offsetY;
                float var8 = var3.packedWidth;
                float var9 = var3.packedHeight;
                if (var4 <= 0.0F || var5 <= 0.0F || var8 <= 0.0F || var9 <= 0.0F) {
                    return;
                }

                float var10 = Settings.WIDTH / 2.0F - 270.0F * Settings.scale;
                float var11 = Settings.HEIGHT / 2.0F + 380.0F * Settings.scale;
                var1.setColor(Color.WHITE);
                var1.draw(
                    CardEnergyCirclePatch.texBig,
                    var10 + var6 - var4 / 2.0F,
                    var11 + var7 - var5 / 2.0F,
                    var4 / 2.0F - var6,
                    var5 / 2.0F - var7,
                    var8,
                    var9,
                    Settings.scale,
                    Settings.scale,
                    0.0F,
                    0,
                    0,
                    CardEnergyCirclePatch.texBig.getWidth(),
                    CardEnergyCirclePatch.texBig.getHeight(),
                    false,
                    false
                );
                var1.setColor(Color.WHITE);
                int var12 = StarCards.costOf(var2);
                if (var12 >= 0 && CardEnergyCirclePatch.texStarBig != null) {
                    float var13 = var8 * Settings.scale;
                    float var14 = var9 * Settings.scale;
                    float var15 = var10 + var6 - var4 / 2.0F + var13 / 2.0F;
                    float var16 = var11 + var7 - var5 / 2.0F + var14 / 2.0F;
                    CardEnergyCirclePatch.drawStarOrb(
                        var1, CardEnergyCirclePatch.texStarBig, var15, var16, -0.3F * var13, -0.52F * var14, 0.6F * var13, var12, Settings.scale * 0.62F, 0.0F
                    );
                }
            } catch (Throwable var17) {
            }
        }
    }
}
