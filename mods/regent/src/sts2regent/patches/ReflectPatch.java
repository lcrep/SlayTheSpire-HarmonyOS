package sts2regent.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.DamageInfo.DamageType;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import sts2regent.powers.RegentPowers;

@SpirePatch(
    clz = AbstractPlayer.class,
    method = "damage"
)
public class ReflectPatch {
    @SpirePrefixPatch
    public static void Prefix(AbstractPlayer var0, DamageInfo var1) {
        if (var1 != null && var1.owner != null && var1.owner != var0) {
            if (var1.type == DamageType.NORMAL) {
                if (var0.currentBlock > 0) {
                    if (var0.hasPower(RegentPowers.ReflectPower.POWER_ID)) {
                        int var2 = Math.min(Math.max(0, var1.output), var0.currentBlock);
                        if (var2 > 0) {
                            AbstractPower var3 = var0.getPower(RegentPowers.ReflectPower.POWER_ID);
                            if (var3 != null) {
                                var3.flash();
                            }

                            AbstractDungeon.actionManager
                                .addToTop(new DamageAction(var1.owner, new DamageInfo(var0, var2, DamageType.THORNS), AttackEffect.SHIELD));
                            System.out.println("[Regent] reflect -> " + var2);
                        }
                    }
                }
            }
        }
    }
}
