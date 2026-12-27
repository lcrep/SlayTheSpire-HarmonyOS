package sts2regent.relics;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic.LandingSound;
import com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;
import sts2regent.RegentMod;

public class DustyTome extends RegentRelic {
    public static final String ID = RegentMod.makeID("DustyTome");

    public DustyTome() {
        super(ID, "dusty_tome", RelicTier.BOSS, LandingSound.MAGICAL);
    }

    @Override
    public void onEquip() {
        AbstractCard var1 = CardLibrary.getCard(RegentMod.makeID("TheSealedThrone"));
        if (var1 != null) {
            AbstractCard var2 = var1.makeCopy();
            var2.upgrade();
            var2.current_x = Settings.WIDTH / 2.0F;
            var2.current_y = Settings.HEIGHT / 2.0F;
            AbstractDungeon.topLevelEffects.add(new ShowCardAndObtainEffect(var2, Settings.WIDTH / 2.0F, Settings.HEIGHT / 2.0F));
            this.flash();
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new DustyTome();
    }
}
