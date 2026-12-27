package sts2regent.patches;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import sts2regent.RegentMod;
import sts2regent.character.RegentCharacter;
import sts2regent.util.Stars;

@SpirePatch(
    clz = EnergyPanel.class,
    method = "render"
)
public class StarsHudPatch {
    private static final Color STAR_TEXT_COLOR = new Color(0.78F, 0.93F, 1.0F, 1.0F);
    private static boolean logged = false;

    @SpirePostfixPatch
    public static void Postfix(EnergyPanel var0, SpriteBatch var1) {
        try {
            if (!(AbstractDungeon.player instanceof RegentCharacter)) {
                return;
            }

            if (AbstractDungeon.getCurrRoom() == null) {
                return;
            }

            if (AbstractDungeon.getCurrRoom().phase != RoomPhase.COMBAT) {
                return;
            }

            if (AbstractDungeon.isScreenUp) {
                return;
            }

            int var2 = Stars.amount();
            String var3 = String.valueOf(Math.max(0, var2));
            BitmapFont var4 = AbstractDungeon.player.getEnergyNumFont();
            var4.getData().setScale(1.0F);
            FontHelper.renderFontCentered(var1, var4, var3, var0.current_x + 100.0F * Settings.scale, var0.current_y + Settings.scale * 0.0F, STAR_TEXT_COLOR);
            if (!logged) {
                logged = true;
                RegentMod.logger
                    .info("[Regent] StarsHud drawn at " + (int)(var0.current_x + 100.0F * Settings.scale) + "," + (int)var0.current_y + " stars=" + var2);
            }
        } catch (Throwable var5) {
            if (!logged) {
                logged = true;
                RegentMod.logger.warn("[Regent] StarsHud render failed", var5);
            }
        }
    }

    public static void preload() {
    }
}
