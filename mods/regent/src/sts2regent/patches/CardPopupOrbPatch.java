package sts2regent.patches;

import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.screens.SingleCardViewPopup;
import java.lang.reflect.Field;
import sts2regent.RegentMod;
import sts2regent.cards.RegentCard;

@SpirePatch(
    clz = SingleCardViewPopup.class,
    method = "render"
)
public class CardPopupOrbPatch {
    private static Field fCard;
    private static boolean init = false;
    private static boolean logged = false;
    private static AtlasRegion savedOrb = null;

    private static void init() {
        if (!init) {
            init = true;

            try {
                fCard = SingleCardViewPopup.class.getDeclaredField("card");
                fCard.setAccessible(true);
            } catch (Throwable var1) {
                RegentMod.logger.warn("[Regent] popup card field reflect failed", var1);
            }
        }
    }

    @SpirePrefixPatch
    public static void Prefix(SingleCardViewPopup var0) {
        savedOrb = null;

        try {
            init();
            if (fCard == null) {
                return;
            }

            Object var1 = fCard.get(var0);
            if (!(var1 instanceof RegentCard)) {
                return;
            }

            AtlasRegion var2 = RegentCard.orbRegion();
            if (var2 == null) {
                return;
            }

            savedOrb = AbstractCard.orb_purple;
            AbstractCard.orb_purple = var2;
            if (!logged) {
                logged = true;
                RegentMod.logger.info("[Regent] popup orb swapped for " + ((AbstractCard)var1).cardID);
            }
        } catch (Throwable var3) {
            savedOrb = null;
        }
    }

    @SpirePostfixPatch
    public static void Postfix(SingleCardViewPopup var0) {
        if (savedOrb != null) {
            AbstractCard.orb_purple = savedOrb;
            savedOrb = null;
        }
    }
}
