package sts2regent.powers;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.AbstractPower.PowerType;
import sts2regent.RegentMod;
import sts2regent.util.L;

public class PlatingPower extends AbstractPower {
    public static final String POWER_ID = RegentMod.makeID("Plating");

    public PlatingPower(AbstractCreature var1, int var2) {
        this.name = L.s("覆甲", "Plating");
        this.ID = POWER_ID;
        this.owner = var1;
        this.amount = var2;
        this.type = PowerType.BUFF;
        this.isTurnBased = false;
        Texture var3 = ImageMaster.loadImage(RegentMod.powerImage("plating"));
        if (var3 != null) {
            this.region48 = new AtlasRegion(var3, 0, 0, 32, 32);
        }

        Texture var4 = ImageMaster.loadImage(RegentMod.powerImage("plating_large"));
        if (var4 != null) {
            this.region128 = new AtlasRegion(var4, 0, 0, 128, 128);
        }

        this.updateDescription();
    }

    @Override
    public void updateDescription() {
        this.description = L.s(
            "在你的回合结束时，获得 " + this.amount + " 点 格挡 。随后减少 1 层。", "At the end of your turn, gain " + this.amount + " Block, then lose 1 Plating."
        );
    }

    @Override
    public void atEndOfTurnPreEndTurnCards(boolean var1) {
        if (var1) {
            this.flash();
            this.addToBot(new GainBlockAction(this.owner, this.owner, this.amount));
        }
    }

    @Override
    public void atStartOfTurn() {
        this.amount--;
        if (this.amount <= 0) {
            this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
        } else {
            this.updateDescription();
        }
    }
}
