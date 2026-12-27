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
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import sts2regent.cards.GreenTextCard;
import sts2regent.cards.RegentCard;

public class CardDescColorPatch {
    public static final Color GREEN = new Color(2147418367);
    private static Field fGl;
    private static Field fTextColor;
    private static Field fGoldColor;
    private static Field fEnergyWidth;
    private static Field fDescOffsetY;
    private static Field fDescBoxWidth;
    private static Field fRenderColor;
    private static Method mGetDescFont;
    private static Method mGetDynamic;
    private static boolean ready = false;

    public static boolean isReady() {
        return ready;
    }

    private static void render(AbstractCard var0, SpriteBatch var1) throws Exception {
        if (var0.isSeen && !var0.isLocked) {
            BitmapFont var2 = (BitmapFont)mGetDescFont.invoke(var0);
            Color var3 = (Color)fTextColor.get(var0);
            Color var4 = (Color)fGoldColor.get(var0);
            GlyphLayout var5 = (GlyphLayout)fGl.get(null);
            float var6 = fEnergyWidth.getFloat(null);
            float var7 = fDescOffsetY.getFloat(null);
            float var8 = fDescBoxWidth.getFloat(null);
            ArrayList var9 = new ArrayList();
            ArrayList var10 = new ArrayList();
            if (var0 instanceof GreenTextCard) {
                GreenTextCard var11 = (GreenTextCard)var0;
                List var12 = var11.greenLineTexts();
                if (var12 != null) {
                    var9.addAll(var12);
                }

                List var13 = var11.greenInlineTexts();
                if (var13 != null) {
                    var10.addAll(var13);
                }
            }

            float var25 = var0.current_y - AbstractCard.IMG_HEIGHT * var0.drawScale / 2.0F + var7 * var0.drawScale;
            var25 += var0.description.size() * var2.getCapHeight() * 0.775F - var2.getCapHeight() * 0.375F;
            float var27 = 1.45F * -var2.getCapHeight() / Settings.scale / var0.drawScale;

            for (int var28 = 0; var28 < var0.description.size(); var28++) {
                DescriptionLine var14 = var0.description.get(var28);
                float var15 = Settings.leftAlignCards
                    ? var0.current_x - var8 * var0.drawScale / 2.0F + 2.0F * Settings.scale
                    : var0.current_x - var14.width * var0.drawScale / 2.0F - 14.0F * Settings.scale;
                boolean var16 = isGreenLine(var14.text, var9);
                Color var17 = var16 ? GREEN : var3;

                for (String var21 : var14.getCachedTokenizedTextCN()) {
                    for (int var22 = 0; var22 < 2; var22++) {
                        for (int var23 = 0; var23 < var21.length(); var23++) {
                            char var24 = var21.charAt(var23);
                            if (var24 == 'D' || var24 == 'B' && !var21.contains("[B]") || var24 == 'M') {
                                var21 = var21.substring(0, var23) + mGetDynamic.invoke(var0, var24) + var21.substring(var23 + 1);
                                break;
                            }
                        }
                    }

                    if (var21.length() > 1 && var21.charAt(0) == '*') {
                        String var30 = var21.substring(1);
                        String var31 = "";
                        if (var30.length() > 1 && var30.charAt(var30.length() - 2) != '+' && !Character.isLetter(var30.charAt(var30.length() - 2))) {
                            var31 = String.valueOf(var30.charAt(var30.length() - 2));
                            var30 = var30.substring(0, var30.length() - 2);
                            var31 = var31 + ' ';
                        }

                        var5.setText(var2, var30);
                        FontHelper.renderRotatedText(
                            var1,
                            var2,
                            var30,
                            var0.current_x,
                            var0.current_y,
                            var15 - var0.current_x + var5.width / 2.0F,
                            var28 * 1.45F * -var2.getCapHeight() + var25 - var0.current_y + -6.0F,
                            var0.angle,
                            true,
                            var16 ? GREEN : var4
                        );
                        var15 = Math.round(var15 + var5.width);
                        if (!var31.isEmpty()) {
                            var5.setText(var2, var31);
                            FontHelper.renderRotatedText(
                                var1,
                                var2,
                                var31,
                                var0.current_x,
                                var0.current_y,
                                var15 - var0.current_x + var5.width / 2.0F,
                                var28 * 1.45F * -var2.getCapHeight() + var25 - var0.current_y + -6.0F,
                                var0.angle,
                                true,
                                var3
                            );
                            var15 += var5.width;
                        }
                    } else {
                        AtlasRegion var29 = null;
                        if (var21.equals("[R]")) {
                            var29 = AbstractCard.orb_red;
                        } else if (var21.equals("[G]")) {
                            var29 = AbstractCard.orb_green;
                        } else if (var21.equals("[B]")) {
                            var29 = AbstractCard.orb_blue;
                        } else if (var21.equals("[W]")) {
                            var29 = RegentCard.orbRegion();
                            if (var29 == null) {
                                var29 = AbstractCard.orb_purple;
                            }
                        } else if (var21.equals("[S]")) {
                            var29 = RegentCard.starRegion();
                        }

                        if (var29 != null) {
                            var5.width = var6 * var0.drawScale;
                            drawInlineOrb(var1, var0, var29, var15, var25, var28, var2, var5.width);
                            var15 += var5.width;
                        } else if (var21.contains("[#")) {
                            var15 = drawColoredMixed(var1, var0, var2, var5, var21, var15, var25, var28, var17, var10);
                        } else {
                            var15 = drawMixed(var1, var0, var2, var5, var21, var15, var25, var28, var17, var10);
                        }
                    }
                }
            }

            var2.getData().setScale(1.0F);
        } else {
            FontHelper.menuBannerFont.getData().setScale(var0.drawScale * 1.25F);
            FontHelper.renderRotatedText(
                var1,
                FontHelper.menuBannerFont,
                "? ? ?",
                var0.current_x,
                var0.current_y,
                0.0F,
                -200.0F * Settings.scale * var0.drawScale / 2.0F,
                var0.angle,
                true,
                (Color)fTextColor.get(var0)
            );
            FontHelper.menuBannerFont.getData().setScale(1.0F);
        }
    }

    private static void drawInlineOrb(SpriteBatch var0, AbstractCard var1, AtlasRegion var2, float var3, float var4, int var5, BitmapFont var6, float var7) {
        if (var2 != null && !(var7 <= 0.0F)) {
            int var8 = var2.getRegionWidth();
            int var9 = var2.getRegionHeight();
            if (var8 > 0 && var9 > 0) {
                float var10 = var7 * ((float)var9 / var8);
                float var11 = var3 + var7 / 2.0F - var1.current_x;
                float var12 = var5 * 1.45F * -var6.getCapHeight() + var4 - var1.current_y - 6.0F - var6.getCapHeight() * 0.3F;
                double var13 = var1.angle * Math.PI / 180.0;
                float var15 = (float)Math.cos(var13);
                float var16 = (float)Math.sin(var13);
                float var17 = var1.current_x + var11 * var15 - var12 * var16;
                float var18 = var1.current_y + var11 * var16 + var12 * var15;
                var0.setColor(renderColorOf(var1));
                var0.draw(
                    var2.getTexture(),
                    var17 - var7 / 2.0F,
                    var18 - var10 / 2.0F,
                    var7 / 2.0F,
                    var10 / 2.0F,
                    var7,
                    var10,
                    1.0F,
                    1.0F,
                    var1.angle,
                    var2.getRegionX(),
                    var2.getRegionY(),
                    var8,
                    var9,
                    false,
                    false
                );
                var0.setColor(Color.WHITE);
            }
        }
    }

    private static Color renderColorOf(AbstractCard var0) {
        if (fRenderColor == null) {
            return Color.WHITE;
        } else {
            try {
                Color var1 = (Color)fRenderColor.get(var0);
                return var1 == null ? Color.WHITE : var1;
            } catch (Throwable var2) {
                return Color.WHITE;
            }
        }
    }

    public static boolean isGreenLine(String var0, List<String> var1) {
        String var2 = RegentCard.normLine(var0);
        if (var2.isEmpty()) {
            return false;
        } else {
            for (String var4 : var1) {
                String var5 = RegentCard.normLine(var4);
                if (!var5.isEmpty() && (var2.equals(var5) || var2.startsWith(var5))) {
                    return true;
                }
            }

            return false;
        }
    }

    private static float drawColoredMixed(
        SpriteBatch var0, AbstractCard var1, BitmapFont var2, GlyphLayout var3, String var4, float var5, float var6, int var7, Color var8, List<String> var9
    ) {
        String var10 = var4;

        while (true) {
            int var11 = var10.indexOf("[#");
            if (var11 < 0) {
                return drawMixed(var0, var1, var2, var3, var10, var5, var6, var7, var8, var9);
            }

            if (var11 > 0) {
                var5 = drawMixed(var0, var1, var2, var3, var10.substring(0, var11), var5, var6, var7, var8, var9);
            }

            int var12 = var10.indexOf(93, var11);
            int var13 = var12 < 0 ? -1 : var10.indexOf("[]", var12);
            if (var13 < 0) {
                return drawColored(var0, var1, var2, var3, var10.substring(var11), var5, var6, var7, var8);
            }

            var5 = drawColored(var0, var1, var2, var3, var10.substring(var11, var13 + 2), var5, var6, var7, var8);
            var10 = var10.substring(var13 + 2);
        }
    }

    private static float drawMixed(
        SpriteBatch var0, AbstractCard var1, BitmapFont var2, GlyphLayout var3, String var4, float var5, float var6, int var7, Color var8, List<String> var9
    ) {
        if (var4 != null && !var4.isEmpty()) {
            String var10 = var4;
            Color var11 = var8;

            while (!var10.isEmpty()) {
                int var12 = -1;
                String var13 = null;

                for (String var15 : var9) {
                    if (var15 != null && !var15.isEmpty()) {
                        int var16 = var10.indexOf(var15);
                        if (var16 >= 0 && (var12 < 0 || var16 < var12)) {
                            var12 = var16;
                            var13 = var15;
                        }
                    }
                }

                if (var12 < 0 || var13 == null) {
                    var5 = draw(var0, var1, var2, var3, var10, var5, var6, var7, var11);
                    break;
                }

                if (var12 > 0) {
                    var5 = draw(var0, var1, var2, var3, var10.substring(0, var12), var5, var6, var7, var11);
                }

                if (var8 == GREEN) {
                    var5 = draw(var0, var1, var2, var3, var13, var5, var6, var7, GREEN);
                } else {
                    var5 = draw(var0, var1, var2, var3, var13, var5, var6, var7, GREEN);
                }

                var10 = var10.substring(var12 + var13.length());
            }

            return var5;
        } else {
            return var5;
        }
    }

    private static float drawColored(
        SpriteBatch var0, AbstractCard var1, BitmapFont var2, GlyphLayout var3, String var4, float var5, float var6, int var7, Color var8
    ) {
        int var9 = 0;

        for (Color var10 = var8; var9 < var4.length(); var10 = var8) {
            int var11 = var4.indexOf("[#", var9);
            if (var11 < 0) {
                var5 = draw(var0, var1, var2, var3, var4.substring(var9), var5, var6, var7, var10);
                break;
            }

            if (var11 > var9) {
                var5 = draw(var0, var1, var2, var3, var4.substring(var9, var11), var5, var6, var7, var10);
            }

            int var12 = var4.indexOf(93, var11);
            if (var12 < 0) {
                var5 = draw(var0, var1, var2, var3, var4.substring(var11), var5, var6, var7, var10);
                break;
            }

            Color var13 = parseColor(var4.substring(var11 + 2, var12));
            if (var13 != null) {
                var10 = var13;
            }

            var9 = var12 + 1;
            int var14 = var4.indexOf("[]", var9);
            String var15;
            if (var14 < 0) {
                var15 = var4.substring(var9);
                var9 = var4.length();
            } else {
                var15 = var4.substring(var9, var14);
                var9 = var14 + 2;
            }

            if (!var15.isEmpty()) {
                var5 = draw(var0, var1, var2, var3, var15, var5, var6, var7, var10);
            }
        }

        return var5;
    }

    private static float draw(SpriteBatch var0, AbstractCard var1, BitmapFont var2, GlyphLayout var3, String var4, float var5, float var6, int var7, Color var8) {
        if (var4 != null && !var4.isEmpty()) {
            var3.setText(var2, var4);
            FontHelper.renderRotatedText(
                var0,
                var2,
                var4,
                var1.current_x,
                var1.current_y,
                var5 - var1.current_x + var3.width / 2.0F,
                var7 * 1.45F * -var2.getCapHeight() + var6 - var1.current_y + -6.0F,
                var1.angle,
                true,
                var8
            );
            return var5 + var3.width;
        } else {
            return var5;
        }
    }

    public static Color parseColor(String var0) {
        try {
            String var1 = var0.trim();
            if (var1.length() == 8) {
                var1 = var1.substring(0, 6);
            }

            if (var1.length() != 6) {
                return null;
            } else {
                int var2 = Integer.parseInt(var1.substring(0, 2), 16);
                int var3 = Integer.parseInt(var1.substring(2, 4), 16);
                int var4 = Integer.parseInt(var1.substring(4, 6), 16);
                return new Color(var2 / 255.0F, var3 / 255.0F, var4 / 255.0F, 1.0F);
            }
        } catch (Throwable var5) {
            return null;
        }
    }

    static {
        try {
            fGl = AbstractCard.class.getDeclaredField("gl");
            fTextColor = AbstractCard.class.getDeclaredField("textColor");
            fGoldColor = AbstractCard.class.getDeclaredField("goldColor");
            fEnergyWidth = AbstractCard.class.getDeclaredField("CARD_ENERGY_IMG_WIDTH");
            fDescOffsetY = AbstractCard.class.getDeclaredField("DESC_OFFSET_Y");
            fDescBoxWidth = AbstractCard.class.getDeclaredField("DESC_BOX_WIDTH");
            fGl.setAccessible(true);
            fTextColor.setAccessible(true);
            fGoldColor.setAccessible(true);
            fEnergyWidth.setAccessible(true);
            fDescOffsetY.setAccessible(true);
            fDescBoxWidth.setAccessible(true);

            try {
                fRenderColor = AbstractCard.class.getDeclaredField("renderColor");
                fRenderColor.setAccessible(true);
            } catch (Throwable var1) {
                fRenderColor = null;
            }

            mGetDescFont = AbstractCard.class.getDeclaredMethod("getDescFont");
            mGetDescFont.setAccessible(true);
            mGetDynamic = AbstractCard.class.getDeclaredMethod("getDynamicValue", char.class);
            mGetDynamic.setAccessible(true);
            ready = true;
            System.out.println("[sts2regent] CardDescColorPatch ready");
        } catch (Throwable var2) {
            ready = false;
            System.out.println("[sts2regent] CardDescColorPatch init failed: " + var2);
        }
    }

    @SpirePatch(
        clz = AbstractCard.class,
        method = "renderDescriptionCN",
        paramtypes = {"com.badlogic.gdx.graphics.g2d.SpriteBatch"}
    )
    public static class Patch {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(AbstractCard var0, SpriteBatch var1) {
            if (CardDescColorPatch.ready && var0 != null && var0.description != null) {
                boolean var2 = var0 instanceof GreenTextCard;
                boolean var3 = false;
                if (!var2) {
                    for (DescriptionLine var5 : var0.description) {
                        if (var5 != null && var5.text != null && var5.text.contains("[#")) {
                            var3 = true;
                            break;
                        }
                    }

                    if (!var3) {
                        return SpireReturn.Continue();
                    }
                }

                try {
                    CardDescColorPatch.render(var0, var1);
                    return SpireReturn.Return(null);
                } catch (Throwable var7) {
                    System.out.println("[sts2regent] CardDescColorPatch fallback: " + var7);

                    try {
                        BitmapFont var8 = (BitmapFont)CardDescColorPatch.mGetDescFont.invoke(var0);
                        var8.getData().setScale(1.0F);
                    } catch (Throwable var6) {
                    }

                    return SpireReturn.Continue();
                }
            } else {
                return SpireReturn.Continue();
            }
        }
    }
}
