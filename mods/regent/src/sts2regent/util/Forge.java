package sts2regent.util;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import java.util.ArrayList;
import sts2regent.cards.SovereignBlade;
import sts2regent.relics.RelicHooks;

public class Forge {
    private static SovereignBlade pendingBlade = null;

    public static void resetCombat() {
        pendingBlade = null;
    }

    public static void forge(int amount) {
        if (amount > 0) {
            AbstractPlayer player = AbstractDungeon.player;
            if (player != null) {
                ArrayList<SovereignBlade> blades = BladeState.allBlades(true);
                if (pendingBlade != null && !blades.contains(pendingBlade)) {
                    blades.add(pendingBlade);
                }

                if (blades.isEmpty()) {
                    SovereignBlade created = new SovereignBlade();
                    created.forgeBy(amount);
                    pendingBlade = created;
                    AbstractDungeon.actionManager.addToBottom(new MakeTempCardInHandAction(created, 1));
                    AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
                        @Override
                        public void update() {
                            Forge.pendingBlade = null;
                            this.isDone = true;
                        }
                    });
                    RelicHooks.onCardGenerated();
                } else {
                    for (SovereignBlade blade : blades) {
                        blade.forgeBy(amount);
                    }
                }
            }
        }
    }

    public static void doubleBladeThisTurn() {
        BladeState.doubleThisTurn = true;

        for (SovereignBlade blade : BladeState.allBlades(true)) {
            blade.flash();
        }
    }
}
