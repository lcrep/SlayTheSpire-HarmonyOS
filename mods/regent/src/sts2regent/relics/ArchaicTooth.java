package sts2regent.relics;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic.LandingSound;
import com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier;
import java.util.ArrayList;
import sts2regent.RegentMod;

public class ArchaicTooth extends RegentRelic {
    public static final String ID = RegentMod.makeID("ArchaicTooth");

    public ArchaicTooth() {
        super(ID, "archaic_tooth", RelicTier.BOSS, LandingSound.FLAT);
    }

    @Override
    public void onEquip() {
        ArrayList var1 = AbstractDungeon.player.masterDeck.group;
        String var2 = RegentMod.makeID("FallingStar");
        String var3 = RegentMod.makeID("MeteorShower");
        boolean var4 = false;

        for (int var5 = 0; var5 < var1.size(); var5++) {
            AbstractCard var6 = (AbstractCard)var1.get(var5);
            if (var2.equals(var6.cardID)) {
                AbstractCard var7 = CardLibrary.getCard(var3);
                if (var7 != null) {
                    AbstractCard var8 = var7.makeCopy();
                    if (var6.upgraded) {
                        var8.upgrade();
                    }

                    var1.set(var5, var8);
                    var4 = true;
                }
            }
        }

        if (var4) {
            this.flash();
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new ArchaicTooth();
    }
}
