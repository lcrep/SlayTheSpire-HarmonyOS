package sts2regent.relics;

import basemod.abstracts.CustomRelic;
import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.GameDictionary;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.helpers.TipHelper;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.relics.AbstractRelic.LandingSound;
import com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier;
import java.util.Scanner;
import sts2regent.RegentMod;

public abstract class RegentRelic extends CustomRelic {
    protected final String relicKey;

    public RegentRelic(String var1, String var2, RelicTier var3, LandingSound var4) {
        super(var1, RegentMod.relicImage(var2), var3, var4);
        this.relicKey = var1;
        this.img = ImageMaster.loadImage(RegentMod.relicImage(var2));
        Texture var5 = ImageMaster.loadImage(RegentMod.relicImage(var2 + "_outline"));
        if (var5 != null) {
            this.outlineImg = var5;
        }
    }

    @Override
    public String getUpdatedDescription() {
        if (this.DESCRIPTIONS != null && this.DESCRIPTIONS.length > 0) {
            return this.DESCRIPTIONS[0];
        } else {
            RelicStrings var1 = CardCrawlGame.languagePack.getRelicStrings(this.relicId);
            return var1 != null && var1.DESCRIPTIONS != null && var1.DESCRIPTIONS.length > 0 ? var1.DESCRIPTIONS[0] : "";
        }
    }

    @Override
    protected void initializeTips() {
        try {
            Scanner var1 = new Scanner(this.description == null ? "" : this.description);

            while (true) {
                String var2;
                while (true) {
                    if (!var1.hasNext()) {
                        var1.close();
                        return;
                    }

                    var2 = var1.next();
                    if (var2.isEmpty() || var2.charAt(0) != '#') {
                        break;
                    }

                    if (var2.length() > 2) {
                        var2 = var2.substring(2);
                        break;
                    }
                }

                var2 = var2.replace(',', ' ').replace('.', ' ').trim().toLowerCase();
                if (!var2.isEmpty() && GameDictionary.keywords.containsKey(var2)) {
                    String var3 = GameDictionary.parentWord.get(var2);
                    if (var3 == null) {
                        var3 = var2;
                    }

                    boolean var4 = false;

                    for (PowerTip var6 : this.tips) {
                        if (var6.header != null && var6.header.toLowerCase().equals(var3)) {
                            var4 = true;
                            break;
                        }
                    }

                    if (!var4) {
                        String var9 = GameDictionary.keywords.get(var2);
                        if (var9 != null) {
                            this.tips.add(new PowerTip(TipHelper.capitalize(var3), var9));
                        }
                    }
                }
            }
        } catch (Throwable var7) {
            RegentMod.logger.warn("[Regent] initializeTips 兜底失败", var7);
        }
    }
}
