package sts2regent.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.actions.common.TransformCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import sts2regent.relics.RelicHooks;

@SpirePatch(
    clz = TransformCardInHandAction.class,
    method = "<ctor>",
    paramtypez = {int.class, AbstractCard.class}
)
public class TransformHandPatch {
    @SpirePostfixPatch
    public static void Postfix(TransformCardInHandAction var0, int var1, AbstractCard var2) {
        try {
            RelicHooks.onTransformApplied();
        } catch (Throwable var4) {
        }
    }
}
