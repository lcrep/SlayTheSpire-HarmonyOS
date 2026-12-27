package sts2regent.util;

import basemod.interfaces.OnCardUseSubscriber;
import basemod.interfaces.OnStartBattleSubscriber;
import basemod.interfaces.PreMonsterTurnSubscriber;
import com.esotericsoftware.spine.AnimationState;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.AbstractCard.CardRarity;
import com.megacrit.cardcrawl.cards.AbstractCard.CardTarget;
import com.megacrit.cardcrawl.cards.AbstractCard.CardType;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import sts2regent.cards.MoreCardsA;
import sts2regent.character.RegentCharacter;

public class BattleHooks implements OnStartBattleSubscriber, PreMonsterTurnSubscriber, OnCardUseSubscriber {
    @Override
    public void receiveOnBattleStart(AbstractRoom var1) {
        BladeState.resetCombat();
        Forge.resetCombat();
        BattleHooks.CardsMadeThisCombat.count = 0;
        BattleHooks.CardsMadeThisCombat.turnCount = 0;
        BattleHooks.StarsGainedThisTurn.count = 0;
        BattleHooks.SkillsPlayedThisTurn.count = 0;
        BattleHooks.HitCounts.reset();
    }

    @Override
    public boolean receivePreMonsterTurn(AbstractMonster var1) {
        BladeState.resetTurn();
        BattleHooks.CardsMadeThisCombat.turnCount = 0;
        BattleHooks.StarsGainedThisTurn.count = 0;
        BattleHooks.SkillsPlayedThisTurn.count = 0;
        BattleHooks.HitCounts.reset();
        return true;
    }

    private static void playCastAnimation(AbstractCard var0) {
        if (var0 != null) {
            AbstractPlayer var1 = AbstractDungeon.player;
            if (var1 instanceof RegentCharacter) {
                AnimationState var2 = var1.state;
                if (var2 != null) {
                    String var3;
                    switch (var0.type) {
                        case ATTACK:
                            boolean var4 = var0.target == CardTarget.ALL_ENEMY
                                || var0.target == CardTarget.ALL
                                || var0.rarity == CardRarity.RARE
                                || var0.baseDamage >= 15;
                            var3 = var4 ? "AttackSovereign" : "Attack";
                            break;
                        case SKILL:
                        case POWER:
                            var3 = "Skill";
                            break;
                        default:
                            return;
                    }

                    var2.setAnimation(0, var3, false);
                    var2.addAnimation(0, "Idle", true, 0.0F);
                }
            }
        }
    }

    @Override
    public void receiveCardUsed(AbstractCard var1) {
        playCastAnimation(var1);
        if (var1 != null && var1.type == CardType.SKILL) {
            BattleHooks.SkillsPlayedThisTurn.count++;
            if (BattleHooks.SkillsPlayedThisTurn.count % 3 == 0) {
                AbstractPlayer var2 = AbstractDungeon.player;
                if (var2 != null) {
                    ArrayList<AbstractCard> var3 = new ArrayList<>();

                    for (AbstractCard var5 : var2.discardPile.group) {
                        if (var5 instanceof MoreCardsA.MakeItSo) {
                            var3.add(var5);
                        }
                    }

                    for (AbstractCard var9 : var2.drawPile.group) {
                        if (var9 instanceof MoreCardsA.MakeItSo) {
                            var3.add(var9);
                        }
                    }

                    for (AbstractCard var10 : var2.exhaustPile.group) {
                        if (var10 instanceof MoreCardsA.MakeItSo) {
                            var3.add(var10);
                        }
                    }

                    for (AbstractCard var11 : var3) {
                        var11.unfadeOut();
                        if (var2.discardPile.group.contains(var11)) {
                            var2.discardPile.moveToHand(var11);
                        } else if (var2.drawPile.group.contains(var11)) {
                            var2.drawPile.moveToHand(var11);
                        } else if (var2.exhaustPile.group.contains(var11)) {
                            var2.exhaustPile.moveToHand(var11);
                        }
                    }
                }
            }
        }
    }

    public static class CardsMadeThisCombat {
        public static int count = 0;
        public static int turnCount = 0;

        public static void add() {
            count++;
            turnCount++;

            try {
                AbstractPlayer var0 = AbstractDungeon.player;
                if (var0 != null) {
                    for (AbstractCard var2 : var0.hand.group) {
                        var2.applyPowers();
                    }
                }
            } catch (Throwable var3) {
            }
        }
    }

    public static class HitCounts {
        private static final IdentityHashMap<AbstractMonster, Integer> MAP = new IdentityHashMap<>();

        public static int get(AbstractMonster var0) {
            if (var0 == null) {
                return 0;
            } else {
                purge();
                Integer var1 = MAP.get(var0);
                return var1 == null ? 0 : var1;
            }
        }

        public static int max() {
            purge();
            int var0 = 0;

            for (Integer var2 : MAP.values()) {
                if (var2 != null && var2 > var0) {
                    var0 = var2;
                }
            }

            return var0;
        }

        public static void inc(AbstractMonster var0) {
            if (var0 != null) {
                MAP.put(var0, get(var0) + 1);
            }
        }

        public static void reset() {
            MAP.clear();
        }

        private static void purge() {
            Iterator var0 = MAP.entrySet().iterator();

            while (var0.hasNext()) {
                AbstractMonster var1 = (AbstractMonster)((Entry)var0.next()).getKey();
                if (var1 == null || var1.isDeadOrEscaped() || var1.currentHealth <= 0) {
                    var0.remove();
                }
            }
        }
    }

    public static class SkillsPlayedThisTurn {
        public static int count = 0;
    }

    public static class StarsGainedThisTurn {
        public static int count = 0;
    }
}
