package sts2regent.powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.AbstractPower.PowerType;
import sts2regent.RegentMod;
import sts2regent.util.L;
import sts2regent.util.Stars;

public class StarsPower extends AbstractPower {
    public static final String POWER_ID = RegentMod.makeID("Stars");
    private static final PowerStrings STRINGS = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);

    public StarsPower(AbstractCreature var1, int var2) {
        this.name = L.s("辉星", "Stars");
        this.ID = POWER_ID;
        this.owner = var1;
        this.amount = Math.max(0, var2);
        this.type = PowerType.BUFF;
        this.isTurnBased = false;
        this.priority = 100;
        Texture var3 = ImageMaster.loadImage(RegentMod.powerImage("stars"));
        if (var3 != null) {
            this.region48 = new AtlasRegion(var3, 0, 0, 32, 32);
        }

        Texture var4 = ImageMaster.loadImage(RegentMod.powerImage("stars_large"));
        if (var4 != null) {
            this.region128 = new AtlasRegion(var4, 0, 0, 128, 128);
        }

        this.updateDescription();
    }

    @Override
    public void updateDescription() {
        this.description = L.s("你拥有 " + this.amount + " 点辉星。", "You have " + this.amount + " Stars.");
    }

    @Override
    public void stackPower(int var1) {
        if (var1 > 0) {
            this.amount += var1;
            this.flash();
            this.updateDescription();
        }
    }

    @Override
    public void atEndOfRound() {
        this.updateDescription();
    }

    public static int drain(int var0) {
        StarsPower var1 = Stars.find();
        if (var1 == null) {
            return 0;
        } else {
            int var2 = Math.min(var0, var1.amount);
            var1.amount -= var2;
            var1.flash();
            var1.updateDescription();
            return var2;
        }
    }
}
