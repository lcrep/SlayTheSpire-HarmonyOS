package sts2regent.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.random.Random;
import sts2regent.relics.RelicHooks;

@SpirePatch(
    clz = AbstractDungeon.class,
    method = "transformCard",
    paramtypez = {AbstractCard.class, boolean.class, Random.class}
)
public class TransformCountsAsGeneratedPatch {
    @SpirePostfixPatch
    public static void Postfix(AbstractCard var0, boolean var1, Random var2) {
        try {
            RelicHooks.onCardTransformed();
        } catch (Throwable var4) {
        }
    }
}
