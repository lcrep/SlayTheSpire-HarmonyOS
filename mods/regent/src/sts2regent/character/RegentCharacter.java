package sts2regent.character;

import basemod.BaseMod;
import basemod.abstracts.CustomPlayer;
import basemod.animations.SpineAnimation;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.esotericsoftware.spine.AnimationState.TrackEntry;
import com.evacipated.cardcrawl.modthespire.lib.SpireEnum;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.AbstractCard.CardColor;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.characters.AbstractPlayer.PlayerClass;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.EnergyManager;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.CardLibrary.LibraryType;
import com.megacrit.cardcrawl.helpers.ScreenShake.ShakeDur;
import com.megacrit.cardcrawl.helpers.ScreenShake.ShakeIntensity;
import com.megacrit.cardcrawl.screens.CharSelectInfo;
import java.util.ArrayList;
import sts2regent.RegentMod;
import sts2regent.cards.CardRegistry;

public class RegentCharacter extends CustomPlayer {
    public static final int ENERGY_PER_TURN = 3;
    public static final int STARTING_HP = 75;
    public static final int STARTING_GOLD = 99;
    public static final String CHAR_ID = RegentMod.makeID("Regent");
    private static final String SHOULDER_1 = RegentMod.characterPath("shoulder.png");
    private static final String SHOULDER_2 = RegentMod.characterPath("shoulder2.png");
    private static final String CORPSE = RegentMod.characterPath("corpse.png");
    private static final String ATLAS = RegentMod.characterPath("animation/regent.atlas");
    private static final String JSON = RegentMod.characterPath("animation/regent.json");
    private static final String RIG_DIR = RegentMod.characterPath("rig/");
    private static final float RIG_TARGET_HEIGHT = 352.0F;
    private RegentRig rig;
    private static final String[] ORB_TEXTURES = new String[]{
        RegentMod.characterPath("energyorb/layer1.png"),
        RegentMod.characterPath("energyorb/layer2.png"),
        RegentMod.characterPath("energyorb/layer3.png"),
        RegentMod.characterPath("energyorb/layer4.png"),
        RegentMod.characterPath("energyorb/layer5.png"),
        RegentMod.characterPath("energyorb/cover.png"),
        RegentMod.characterPath("energyorb/layer1d.png"),
        RegentMod.characterPath("energyorb/layer2d.png"),
        RegentMod.characterPath("energyorb/layer3d.png"),
        RegentMod.characterPath("energyorb/layer4d.png"),
        RegentMod.characterPath("energyorb/layer5d.png")
    };
    private static final float[] LAYER_SPEEDS = new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F};
    private final Color cardRenderColor = new Color(0.95F, 0.58F, 0.16F, 1.0F);
    private final Color cardTrailColor = new Color(0.95F, 0.58F, 0.16F, 1.0F);
    private final Color slashAttackColor = new Color(0.95F, 0.58F, 0.16F, 1.0F);

    private static String[] names() {
        return CardCrawlGame.languagePack.getCharacterString(CHAR_ID).NAMES;
    }

    private static String[] text() {
        return CardCrawlGame.languagePack.getCharacterString(CHAR_ID).TEXT;
    }

    public RegentCharacter() {
        super(
            names()[0],
            RegentCharacter.Meta.REGENT,
            new RegentEnergyOrb(ORB_TEXTURES, RegentMod.characterPath("energyorb/vfx.png"), LAYER_SPEEDS),
            new SpineAnimation(ATLAS, JSON, 1.0F)
        );
        this.initializeClass(null, SHOULDER_2, SHOULDER_1, CORPSE, this.getLoadout(), 0.0F, 0.0F, 200.0F, 250.0F, new EnergyManager(3));
        this.loadAnimation(ATLAS, JSON, 1.0F);

        try {
            TrackEntry var1 = this.state.setAnimation(0, "Idle", true);
            this.stateData.setMix("Hit", "Idle", 0.1F);
            this.stateData.setMix("Attack", "Idle", 0.12F);
            this.stateData.setMix("AttackSovereign", "Idle", 0.12F);
            this.stateData.setMix("Skill", "Idle", 0.15F);
            this.stateData.setMix("Idle", "Attack", 0.08F);
            this.stateData.setMix("Idle", "AttackSovereign", 0.08F);
            this.stateData.setMix("Idle", "Skill", 0.1F);
            var1.setTimeScale(0.9F);
        } catch (Exception var3) {
            RegentMod.logger.warn("idle animation missing", (Throwable)var3);
        }

        try {
            this.rig = new RegentRig(RIG_DIR);
            RegentMod.logger
                .info(
                    "regent rig loaded: height="
                        + this.rig.nativeHeight()
                        + " scale="
                        + RIG_TARGET_HEIGHT / this.rig.nativeHeight()
                        + " idle="
                        + this.rig.pick("Idle", "idle_loop")
                );
        } catch (Throwable var2) {
            RegentMod.logger.error("regent rig load failed", var2);
            this.rig = null;
        }

        this.dialogX = this.drawX + 0.0F * Settings.scale;
        this.dialogY = this.drawY + 220.0F * Settings.scale;
    }

    @Override
    public void update() {
        super.update();
        if (this.rig != null) {
            this.rig.update(Gdx.graphics.getDeltaTime());
        }
    }

    @Override
    public void renderPlayerImage(SpriteBatch var1) {
        if (this.rig == null) {
            super.renderPlayerImage(var1);
        } else {
            var1.end();

            try {
                CardCrawlGame.psb.begin();
                CardCrawlGame.psb.setProjectionMatrix(var1.getProjectionMatrix());
                this.rig.draw(CardCrawlGame.psb, this.drawX + this.animX, this.drawY + this.animY,
                    RIG_TARGET_HEIGHT / this.rig.nativeHeight(), this.flipHorizontal);
                CardCrawlGame.psb.end();
            } catch (Throwable var6) {
                RegentMod.logger.error("regent rig draw failed", var6);
            } finally {
                var1.begin();
            }
        }
    }

    @Override
    public ArrayList<String> getStartingDeck() {
        ArrayList var1 = new ArrayList();

        for (int var2 = 0; var2 < 4; var2++) {
            var1.add(RegentMod.makeID("StrikeRegent"));
        }

        for (int var3 = 0; var3 < 4; var3++) {
            var1.add(RegentMod.makeID("DefendRegent"));
        }

        var1.add(RegentMod.makeID("Venerate"));
        var1.add(RegentMod.makeID("FallingStar"));
        return var1;
    }

    @Override
    public ArrayList<String> getStartingRelics() {
        ArrayList var1 = new ArrayList();
        var1.add(RegentMod.makeID("DivineRight"));
        return var1;
    }

    @Override
    public AbstractCard getStartCardForEvent() {
        return CardRegistry.newVenerate();
    }

    @Override
    public int getAscensionMaxHPLoss() {
        return 5;
    }

    @Override
    public AttackEffect[] getSpireHeartSlashEffect() {
        return new AttackEffect[]{AttackEffect.SLASH_HEAVY, AttackEffect.FIRE, AttackEffect.SLASH_DIAGONAL};
    }

    @Override
    public Color getCardRenderColor() {
        return this.cardRenderColor;
    }

    @Override
    public Color getCardTrailColor() {
        return this.cardTrailColor;
    }

    @Override
    public Color getSlashAttackColor() {
        return this.slashAttackColor;
    }

    @Override
    public BitmapFont getEnergyNumFont() {
        return FontHelper.energyNumFontRed;
    }

    @Override
    public void doCharSelectScreenSelectEffect() {
        CardCrawlGame.sound.playA("ATTACK_FIRE", MathUtils.random(-0.2F, 0.2F));
        CardCrawlGame.screenShake.shake(ShakeIntensity.MED, ShakeDur.SHORT, false);
    }

    @Override
    public String getCustomModeCharacterButtonSoundKey() {
        return "ATTACK_FIRE";
    }

    @Override
    public String getLocalizedCharacterName() {
        return names()[0];
    }

    @Override
    public String getTitle(PlayerClass var1) {
        return names()[1];
    }

    @Override
    public String getSpireHeartText() {
        return text()[1];
    }

    @Override
    public String getVampireText() {
        return text()[2];
    }

    @Override
    public CharSelectInfo getLoadout() {
        return new CharSelectInfo(names()[0], text()[0], 75, 75, 0, 99, 5, this, this.getStartingRelics(), this.getStartingDeck(), false);
    }

    @Override
    public CardColor getCardColor() {
        return RegentCharacter.Meta.CARD_COLOR;
    }

    @Override
    public AbstractPlayer newInstance() {
        return new RegentCharacter();
    }

    @Override
    public String getAchievementKey() {
        return "REGENT_ORANGE";
    }

    @Override
    public String getLeaderboardCharacterName() {
        return "TheRegent";
    }

    public static class Meta {
        @SpireEnum
        public static PlayerClass REGENT;
        @SpireEnum(
            name = "REGENT_ORANGE"
        )
        public static CardColor CARD_COLOR;
        @SpireEnum(
            name = "REGENT_ORANGE"
        )
        public static LibraryType LIBRARY_COLOR;

        public static void registerColor() {
            BaseMod.addColor(
                CARD_COLOR,
                new Color(0.95F, 0.58F, 0.16F, 1.0F),
                RegentMod.characterPath("cardback/bg_attack.png"),
                RegentMod.characterPath("cardback/bg_skill.png"),
                RegentMod.characterPath("cardback/bg_power.png"),
                RegentMod.characterPath("cardback/energy_orb.png"),
                RegentMod.characterPath("cardback/bg_attack_p.png"),
                RegentMod.characterPath("cardback/bg_skill_p.png"),
                RegentMod.characterPath("cardback/bg_power_p.png"),
                RegentMod.characterPath("cardback/energy_orb_p.png"),
                null
            );
        }

        public static void registerCharacter() {
            BaseMod.addCharacter(new RegentCharacter(), RegentMod.characterPath("select/button.png"), RegentMod.characterPath("select/portrait.png"), REGENT);
        }
    }
}
