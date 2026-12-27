package sts2regent.potions;

import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.potions.AbstractPotion.PotionColor;
import com.megacrit.cardcrawl.potions.AbstractPotion.PotionRarity;
import com.megacrit.cardcrawl.potions.AbstractPotion.PotionSize;
import sts2regent.RegentMod;
import sts2regent.util.Forge;
import sts2regent.util.Stars;

public class RegentPotions {
    private RegentPotions() {
    }

    public static class KingsCourage extends AbstractPotion {
        public static final String POTION_ID = RegentMod.makeID("KingsCourage");
        private static final PotionStrings S = CardCrawlGame.languagePack.getPotionString(POTION_ID);

        public KingsCourage() {
            super(S.NAME, POTION_ID, PotionRarity.UNCOMMON, PotionSize.BOTTLE, PotionColor.GREEN);
            this.labOutlineColor = new Color(0.95F, 0.58F, 0.16F, 1.0F);
            this.isThrown = false;
        }

        @Override
        public void initializeData() {
            this.potency = this.getPotency();
            this.description = S.DESCRIPTIONS[0] + this.potency + S.DESCRIPTIONS[1];
            this.tips.clear();
            this.tips.add(new PowerTip(this.name, this.description));
        }

        @Override
        public void use(AbstractCreature var1) {
            Forge.forge(this.potency);
        }

        @Override
        public int getPotency(int var1) {
            return 15;
        }

        @Override
        public AbstractPotion makeCopy() {
            return new RegentPotions.KingsCourage();
        }
    }

    public static class StarPotion extends AbstractPotion {
        public static final String POTION_ID = RegentMod.makeID("StarPotion");
        private static final PotionStrings S = CardCrawlGame.languagePack.getPotionString(POTION_ID);

        public StarPotion() {
            super(S.NAME, POTION_ID, PotionRarity.COMMON, PotionSize.BOTTLE, PotionColor.FAIRY);
            this.labOutlineColor = new Color(0.95F, 0.58F, 0.16F, 1.0F);
            this.isThrown = false;
        }

        @Override
        public void initializeData() {
            this.potency = this.getPotency();
            this.description = S.DESCRIPTIONS[0] + this.potency + S.DESCRIPTIONS[1];
            this.tips.clear();
            this.tips.add(new PowerTip(this.name, this.description));
        }

        @Override
        public void use(AbstractCreature var1) {
            Stars.gain(this.potency);
        }

        @Override
        public int getPotency(int var1) {
            return 3;
        }

        @Override
        public AbstractPotion makeCopy() {
            return new RegentPotions.StarPotion();
        }
    }
}
