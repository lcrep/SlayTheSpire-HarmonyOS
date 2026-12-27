package sts2regent.patches;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DescriptionLine;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.screens.SingleCardViewPopup;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import sts2regent.cards.GreenTextCard;
import sts2regent.cards.RegentCard;

public class CardDescColorPatchPopup {
    private static Field fCard;
    private static Field fCurX;
    private static Field fCurY;
    private static Field fDrawScale;
    private static Field fEnergyW;
    private static Method mSmallEnergy;
    private static Method mDynamic;
    private static boolean ready = false;

    private static void render(SingleCardViewPopup var0, AbstractCard var1, SpriteBatch var2) throws Exception {
        if (!var1.isLocked && var1.isSeen) {
            BitmapFont var3 = FontHelper.SCP_cardDescFont;
            float var4 = fCurX.getFloat(var0);
            float var5 = fCurY.getFloat(var0);
            float var6 = fDrawScale.getFloat(var0);
            float var7 = fEnergyW.getFloat(var0);
            float var8 = var5 + 100.0F * Settings.scale;
            var8 += var1.description.size() * var3.getCapHeight() * 0.775F - var3.getCapHeight() * 0.375F;
            float var9 = 1.53F * -var3.getCapHeight() / Settings.scale / var6;
            GlyphLayout var10 = new GlyphLayout();
            ArrayList var11 = new ArrayList();
            ArrayList var12 = new ArrayList();
            GreenTextCard var13 = (GreenTextCard)var1;
            List var14 = var13.greenLineTexts();
            if (var14 != null) {
                var11.addAll(var14);
            }

            List var15 = var13.greenInlineTexts();
            if (var15 != null) {
                var12.addAll(var15);
            }

            for (int var16 = 0; var16 < var1.description.size(); var16++) {
                DescriptionLine var17 = var1.description.get(var16);
                float var18 = Settings.leftAlignCards ? var4 - 214.0F * Settings.scale : var4 - var17.width * var6 / 2.0F - 20.0F * Settings.scale;
                boolean var19 = CardDescColorPatch.isGreenLine(var17.text, var11);
                Color var20 = var19 ? CardDescColorPatch.GREEN : Settings.CREAM_COLOR;

                for (String var24 : var17.getCachedTokenizedTextCN()) {
                    var24 = dyn(var0, var24);
                    if (!var24.isEmpty() && var24.charAt(0) == '*') {
                        String var30 = var24.substring(1);
                        String var26 = "";
                        if (var30.length() > 1 && var30.charAt(var30.length() - 2) != '+' && !Character.isLetter(var30.charAt(var30.length() - 2))) {
                            var26 = String.valueOf(var30.charAt(var30.length() - 2));
                            var30 = var30.substring(0, var30.length() - 2);
                            var26 = var26 + ' ';
                        }

                        var10.setText(var3, var30);
                        FontHelper.renderRotatedText(
                            var2,
                            var3,
                            var30,
                            var4,
                            var5,
                            var18 - var4 + var10.width / 2.0F,
                            var16 * 1.53F * -var3.getCapHeight() + var8 - var5 + -12.0F,
                            0.0F,
                            true,
                            var19 ? CardDescColorPatch.GREEN : Settings.GOLD_COLOR
                        );
                        var18 = Math.round(var18 + var10.width);
                        var10.setText(var3, var26);
                        FontHelper.renderRotatedText(
                            var2,
                            var3,
                            var26,
                            var4,
                            var5,
                            var18 - var4 + var10.width / 2.0F,
                            var16 * 1.53F * -var3.getCapHeight() + var8 - var5 + -12.0F,
                            0.0F,
                            true,
                            Settings.CREAM_COLOR
                        );
                        var18 += var10.width;
                    } else {
                        AtlasRegion var25 = null;
                        if (var24.equals("[R]")) {
                            var25 = AbstractCard.orb_red;
                        } else if (var24.equals("[G]")) {
                            var25 = AbstractCard.orb_green;
                        } else if (var24.equals("[B]")) {
                            var25 = AbstractCard.orb_blue;
                        } else if (var24.equals("[W]")) {
                            var25 = RegentCard.orbRegion();
                            if (var25 == null) {
                                var25 = AbstractCard.orb_purple;
                            }
                        } else if (var24.equals("[S]")) {
                            var25 = RegentCard.starRegion();
                        }

                        if (var25 != null) {
                            var10.width = var7 * var6;
                            drawOrb(var2, var25, var3, var18, var5 + (var16 * 1.53F * -var3.getCapHeight() + var8 - var5 - 12.0F), var6, var7 * var6);
                            var18 += var10.width;
                        } else if (var24.contains("[#")) {
                            var18 = drawColoredMixed(var2, var3, var10, var24, var18, var8, var16, var4, var5, var20, var12);
                        } else {
                            var18 = drawMixed(var2, var3, var10, var24, var18, var8, var16, var4, var5, var20, var12);
                        }
                    }
                }
            }

            var3.getData().setScale(1.0F);
        } else {
            FontHelper.renderFontCentered(
                var2, FontHelper.largeCardFont, "? ? ?", Settings.WIDTH / 2.0F, Settings.HEIGHT / 2.0F - 195.0F * Settings.scale, Settings.CREAM_COLOR
            );
        }
    }

    public static void drawOrb(SpriteBatch var0, AtlasRegion var1, BitmapFont var2, float var3, float var4, float var5, float var6) {
        if (var1 != null) {
            float var7 = var1.packedWidth <= 0 ? var6 : var1.packedWidth;
            float var8 = var1.packedHeight <= 0 ? var6 : var1.packedHeight;
            float var9 = var6 / var7;
            float var10 = var8 * var9;
            float var11 = var4 + var2.getCapHeight() * 0.3F - var10 / 2.0F;
            var0.setColor(Color.WHITE);
            var0.draw(
                var1.getTexture(),
                var3,
                var11,
                0.0F,
                0.0F,
                var7,
                var8,
                var9,
                var9,
                0.0F,
                var1.getRegionX(),
                var1.getRegionY(),
                var1.getRegionWidth(),
                var1.getRegionHeight(),
                false,
                false
            );
            var0.setColor(Color.WHITE);
        }
    }

    private static String dyn(Object var0, String var1) throws Exception {
        for (int var2 = 0; var2 < 2; var2++) {
            String var3 = null;

            for (int var4 = 0; var4 < var1.length(); var4++) {
                char var5 = var1.charAt(var4);
                if (var5 == 'D' || var5 == 'B' && !var1.contains("[B]") || var5 == 'M') {
                    var3 = var1.substring(0, var4) + mDynamic.invoke(var0, var5) + var1.substring(var4 + 1);
                    break;
                }
            }

            if (var3 != null) {
                var1 = var3;
            }
        }

        return var1;
    }

    private static float drawColoredMixed(
        SpriteBatch var0,
        BitmapFont var1,
        GlyphLayout var2,
        String var3,
        float var4,
        float var5,
        int var6,
        float var7,
        float var8,
        Color var9,
        List<String> var10
    ) {
        String var11 = var3;

        while (true) {
            int var12 = var11.indexOf("[#");
            if (var12 < 0) {
                return drawMixed(var0, var1, var2, var11, var4, var5, var6, var7, var8, var9, var10);
            }

            if (var12 > 0) {
                var4 = drawMixed(var0, var1, var2, var11.substring(0, var12), var4, var5, var6, var7, var8, var9, var10);
            }

            int var13 = var11.indexOf(93, var12);
            int var14 = var13 < 0 ? -1 : var11.indexOf("[]", var13);
            if (var14 < 0) {
                return drawColored(var0, var1, var2, var11.substring(var12), var4, var5, var6, var7, var8, var9);
            }

            var4 = drawColored(var0, var1, var2, var11.substring(var12, var14 + 2), var4, var5, var6, var7, var8, var9);
            var11 = var11.substring(var14 + 2);
        }
    }

    private static float drawMixed(
        SpriteBatch var0,
        BitmapFont var1,
        GlyphLayout var2,
        String var3,
        float var4,
        float var5,
        int var6,
        float var7,
        float var8,
        Color var9,
        List<String> var10
    ) {
        if (var3 != null && !var3.isEmpty()) {
            String var11 = var3;

            while (!var11.isEmpty()) {
                int var12 = -1;
                String var13 = null;

                for (String var15 : var10) {
                    if (var15 != null && !var15.isEmpty()) {
                        int var16 = var11.indexOf(var15);
                        if (var16 >= 0 && (var12 < 0 || var16 < var12)) {
                            var12 = var16;
                            var13 = var15;
                        }
                    }
                }

                if (var12 < 0 || var13 == null) {
                    return draw(var0, var1, var2, var11, var4, var5, var6, var7, var8, var9);
                }

                if (var12 > 0) {
                    var4 = draw(var0, var1, var2, var11.substring(0, var12), var4, var5, var6, var7, var8, var9);
                }

                var4 = draw(var0, var1, var2, var13, var4, var5, var6, var7, var8, CardDescColorPatch.GREEN);
                var11 = var11.substring(var12 + var13.length());
            }

            return var4;
        } else {
            return var4;
        }
    }

    private static float drawColored(
        SpriteBatch var0, BitmapFont var1, GlyphLayout var2, String var3, float var4, float var5, int var6, float var7, float var8, Color var9
    ) {
        int var10 = 0;

        for (Color var11 = var9; var10 < var3.length(); var11 = var9) {
            int var12 = var3.indexOf("[#", var10);
            if (var12 < 0) {
                return draw(var0, var1, var2, var3.substring(var10), var4, var5, var6, var7, var8, var11);
            }

            if (var12 > var10) {
                var4 = draw(var0, var1, var2, var3.substring(var10, var12), var4, var5, var6, var7, var8, var11);
            }

            int var13 = var3.indexOf(93, var12);
            if (var13 < 0) {
                return draw(var0, var1, var2, var3.substring(var12), var4, var5, var6, var7, var8, var11);
            }

            Color var14 = CardDescColorPatch.parseColor(var3.substring(var12 + 2, var13));
            if (var14 != null) {
                var11 = var14;
            }

            var10 = var13 + 1;
            int var15 = var3.indexOf("[]", var10);
            String var16;
            if (var15 < 0) {
                var16 = var3.substring(var10);
                var10 = var3.length();
            } else {
                var16 = var3.substring(var10, var15);
                var10 = var15 + 2;
            }

            if (!var16.isEmpty()) {
                var4 = draw(var0, var1, var2, var16, var4, var5, var6, var7, var8, var11);
            }
        }

        return var4;
    }

    private static float draw(
        SpriteBatch var0, BitmapFont var1, GlyphLayout var2, String var3, float var4, float var5, int var6, float var7, float var8, Color var9
    ) {
        if (var3 != null && !var3.isEmpty()) {
            var2.setText(var1, var3);
            FontHelper.renderRotatedText(
                var0, var1, var3, var7, var8, var4 - var7 + var2.width / 2.0F, var6 * 1.53F * -var1.getCapHeight() + var5 - var8 + -12.0F, 0.0F, true, var9
            );
            return var4 + var2.width;
        } else {
            return var4;
        }
    }

    static {
        try {
            fCard = SingleCardViewPopup.class.getDeclaredField("card");
            fCurX = SingleCardViewPopup.class.getDeclaredField("current_x");
            fCurY = SingleCardViewPopup.class.getDeclaredField("current_y");
            fDrawScale = SingleCardViewPopup.class.getDeclaredField("drawScale");
            fEnergyW = SingleCardViewPopup.class.getDeclaredField("card_energy_w");

            for (Field var3 : new Field[]{fCard, fCurX, fCurY, fDrawScale, fEnergyW}) {
                var3.setAccessible(true);
            }

            for (Method var8 : SingleCardViewPopup.class.getDeclaredMethods()) {
                if ("renderSmallEnergy".equals(var8.getName()) && var8.getParameterCount() == 4) {
                    mSmallEnergy = var8;
                } else if ("getDynamicValue".equals(var8.getName()) && var8.getParameterCount() == 1) {
                    mDynamic = var8;
                }
            }

            if (mSmallEnergy != null) {
                mSmallEnergy.setAccessible(true);
            }

            if (mDynamic != null) {
                mDynamic.setAccessible(true);
            }

            ready = fCard != null && mSmallEnergy != null && mDynamic != null;
            System.out.println("[sts2regent] CardDescColorPatchPopup ready=" + ready + " energy=" + (mSmallEnergy != null) + " dyn=" + (mDynamic != null));
        } catch (Throwable var4) {
            System.out.println("[sts2regent] popup desc patch init failed: " + var4);
            ready = false;
        }
    }

    @SpirePatch(
        clz = SingleCardViewPopup.class,
        method = "renderDescriptionCN",
        paramtypes = {"com.badlogic.gdx.graphics.g2d.SpriteBatch"}
    )
    public static class Patch {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(SingleCardViewPopup var0, SpriteBatch var1) {
            if (CardDescColorPatchPopup.ready && var0 != null) {
                AbstractCard var2;
                try {
                    var2 = (AbstractCard)CardDescColorPatchPopup.fCard.get(var0);
                } catch (Throwable var5) {
                    return SpireReturn.Continue();
                }

                if (!(var2 instanceof GreenTextCard)) {
                    return SpireReturn.Continue();
                } else if (var2.description == null) {
                    return SpireReturn.Continue();
                } else {
                    try {
                        CardDescColorPatchPopup.render(var0, var2, var1);
                        return SpireReturn.Return(null);
                    } catch (Throwable var4) {
                        System.out.println("[sts2regent] popup desc render fallback: " + var4);
                        return SpireReturn.Continue();
                    }
                }
            } else {
                return SpireReturn.Continue();
            }
        }
    }
}
