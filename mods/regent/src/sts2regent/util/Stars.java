package sts2regent.util;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import java.util.ArrayList;
import java.util.List;
import sts2regent.powers.StarsPower;

public class Stars {
    public static int amount() {
        StarsPower var0 = find();
        return var0 == null ? 0 : var0.amount;
    }

    public static StarsPower find() {
        AbstractPlayer var0 = AbstractDungeon.player;
        if (var0 == null) {
            return null;
        } else {
            for (AbstractPower var2 : var0.powers) {
                if (var2 instanceof StarsPower) {
                    return (StarsPower)var2;
                }
            }

            return null;
        }
    }

    public static void gain(int var0) {
        if (var0 > 0) {
            AbstractPlayer var1 = AbstractDungeon.player;
            if (var1 != null) {
                StarsPower var2 = find();
                if (var2 == null) {
                    StarsPower var3 = new StarsPower(var1, var0);
                    var1.addPower(var3);
                    var3.flash();
                } else {
                    var2.amount += var0;
                    var2.flash();
                    var2.updateDescription();
                }

                BattleHooks.StarsGainedThisTurn.count += var0;

                for (Stars.Listener var4 : listeners()) {
                    var4.onStarsGained(var0);
                }
            }
        }
    }

    public static boolean spend(int var0) {
        if (var0 <= 0) {
            return true;
        } else {
            int var1 = StarsPower.drain(var0);
            if (var1 <= 0) {
                return false;
            } else {
                for (Stars.Listener var3 : listeners()) {
                    var3.onStarsSpent(var1);
                }

                return true;
            }
        }
    }

    private static List<Stars.Listener> listeners() {
        ArrayList var0 = new ArrayList();
        AbstractPlayer var1 = AbstractDungeon.player;
        if (var1 == null) {
            return var0;
        } else {
            for (AbstractPower var3 : var1.powers) {
                if (var3 instanceof Stars.Listener) {
                    var0.add((Stars.Listener)var3);
                }
            }

            for (AbstractRelic var5 : var1.relics) {
                if (var5 instanceof Stars.Listener) {
                    var0.add((Stars.Listener)var5);
                }
            }

            return var0;
        }
    }

    public interface Listener {
        void onStarsSpent(int var1);

        void onStarsGained(int var1);
    }
}
