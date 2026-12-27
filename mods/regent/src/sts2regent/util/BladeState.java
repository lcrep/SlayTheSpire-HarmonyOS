package sts2regent.util;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.AbstractCard.CardTarget;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import java.util.ArrayList;
import sts2regent.cards.SovereignBlade;

public class BladeState {
    public static boolean seekingEdge = false;
    public static int parry = 0;
    public static int replay = 0;
    public static boolean doubleThisTurn = false;

    public static void resetCombat() {
        seekingEdge = false;
        parry = 0;
        replay = 0;
        doubleThisTurn = false;
    }

    public static void resetTurn() {
        doubleThisTurn = false;
    }

    public static void refreshAllBlades() {
        for (SovereignBlade blade : allBlades(true)) {
            try {
                blade.refreshParryText();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void retargetBlades(boolean targetAll) {
        for (SovereignBlade blade : allBlades(true)) {
            try {
                blade.target = targetAll ? CardTarget.ALL_ENEMY : CardTarget.ENEMY;
            } catch (Throwable ignored) {
            }
        }
    }

    public static ArrayList<SovereignBlade> allBlades(boolean includeExhaust) {
        ArrayList<SovereignBlade> blades = new ArrayList<>();
        AbstractPlayer player = AbstractDungeon.player;
        if (player == null) {
            return blades;
        } else {
            collect(blades, player.hand.group, true);
            collect(blades, player.drawPile.group, true);
            collect(blades, player.discardPile.group, true);
            collect(blades, player.limbo.group, true);
            if (includeExhaust) {
                collect(blades, player.exhaustPile.group, true);
            }

            return blades;
        }
    }

    private static void collect(ArrayList<SovereignBlade> blades, ArrayList<AbstractCard> cards, boolean unused) {
        for (AbstractCard card : cards) {
            if (card instanceof SovereignBlade) {
                blades.add((SovereignBlade)card);
            }
        }
    }
}
