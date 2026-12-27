package sts2regent.cards;

import basemod.abstracts.CustomCard;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DescriptionLine;
import com.megacrit.cardcrawl.cards.AbstractCard.CardColor;
import com.megacrit.cardcrawl.cards.AbstractCard.CardRarity;
import com.megacrit.cardcrawl.cards.AbstractCard.CardTarget;
import com.megacrit.cardcrawl.cards.AbstractCard.CardType;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.core.Settings.GameLanguage;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import sts2regent.RegentMod;
import sts2regent.character.RegentCharacter;
import sts2regent.patches.CardDescColorPatch;
import sts2regent.powers.RegentPowers;
import sts2regent.util.L;
import sts2regent.util.StarCards;
import sts2regent.util.Stars;

public abstract class RegentCard extends CustomCard implements GreenTextCard {
    protected String origDesc = "";
    protected boolean starFreeThisPlay = false;
    protected boolean greenRetain;
    protected boolean greenInnate;
    protected boolean greenEthereal;
    protected boolean greenExhaust;
    public boolean titleForcedUpgrade = false;
    public String titleSavedName = null;
    public boolean titleSavedUpgraded = false;
    protected ArrayList<String> upgradeGreenMarks = null;
    protected ArrayList<String> greenMarks = null;
    protected ArrayList<String> greenLines = null;
    protected ArrayList<String> extraGreenLines = null;
    private static Texture orbDescTex = null;
    private static AtlasRegion orbDesc = null;
    private static boolean orbDescTried = false;
    private static boolean orbDescLogged = false;
    private static Texture starIconTex = null;
    private static AtlasRegion starIcon = null;
    private static boolean starIconTried = false;
    public static final String GREEN_ON = "[#7fff00]";
    public static final String GREEN_OFF = "[]";
    private static Field fLineTokens = null;
    public int upDamage = 0;
    public int upBlock = 0;
    public int upMagic = 0;
    public int upCost = Integer.MIN_VALUE;
    private static boolean buildingPreview = false;

    public RegentCard(String var1, int var2, CardType var3, CardTarget var4, CardRarity var5, String var6) {
        this(var1, RegentCharacter.Meta.CARD_COLOR, var2, var3, var4, var5, var6);
    }

    public RegentCard(String var1, CardColor var2, int var3, CardType var4, CardTarget var5, CardRarity var6, String var7) {
        super(full(var1), nameOf(full(var1)), RegentMod.cardImage(var7), var3, descOf(full(var1)), var4, var2, var6, var5);
        this.origDesc = descOf(full(var1));
        String var8 = RegentMod.characterPath("cardback/orb_none.png");
        this.setOrbTexture(var8, var8);
        this.syncKeywords();
    }

    protected static String markUpgradedNumbers(String var0, int var1, int var2, List<String> var3) {
        if (var0 != null && !var0.isEmpty() && var1 > 0 && var2 != var1) {
            Matcher var4 = Pattern.compile("(?<![0-9])" + var1 + "(?![0-9])").matcher(var0);
            if (!var4.find()) {
                return var0;
            } else {
                if (var3 != null) {
                    var3.add(Integer.toString(var2));
                }

                return var0.substring(0, var4.start()) + var2 + var0.substring(var4.end());
            }
        } else {
            return var0;
        }
    }

    protected static String markGreenFirst(String var0, int var1, List<String> var2) {
        if (var0 != null && !var0.isEmpty() && var1 > 0) {
            Matcher var3 = Pattern.compile("(?<![0-9])" + var1 + "(?![0-9])").matcher(var0);
            if (!var3.find()) {
                return var0;
            } else {
                if (var2 != null) {
                    var2.add(Integer.toString(var1));
                }

                return var0;
            }
        } else {
            return var0;
        }
    }

    protected static String markUpgrade(String var0, boolean var1, int var2, int var3, int var4, int var5, int var6, int var7, List<String> var8) {
        if (var1) {
            if (var3 != var2) {
                var0 = markGreenFirst(var0, var3, var8);
            }

            if (var5 != var4) {
                var0 = markGreenFirst(var0, var5, var8);
            }

            if (var7 != var6) {
                var0 = markGreenFirst(var0, var7, var8);
            }

            return var0;
        } else {
            var0 = markUpgradedNumbers(var0, var2, var3, var8);
            var0 = markUpgradedNumbers(var0, var4, var5, var8);
            return markUpgradedNumbers(var0, var6, var7, var8);
        }
    }

    protected String extraDescription() {
        return "";
    }

    public void setBaseDescription(String var1) {
        this.origDesc = var1 == null ? "" : var1;
    }

    private static String full(String var0) {
        if (var0 == null) {
            return RegentMod.makeID("Unknown");
        } else {
            return var0.startsWith("sts2_regent:") ? var0 : RegentMod.makeID(var0);
        }
    }

    private static String nameOf(String var0) {
        CardStrings var1 = CardCrawlGame.languagePack.getCardStrings(var0);
        if (var1 != null && var1.NAME != null && !var1.NAME.isEmpty() && !"[MISSING_TITLE]".equals(var1.NAME)) {
            return var1.NAME;
        } else {
            return var0.contains(":") ? var0.substring(var0.indexOf(58) + 1) : var0;
        }
    }

    private static String descOf(String var0) {
        CardStrings var1 = CardCrawlGame.languagePack.getCardStrings(var0);
        return var1 != null && var1.DESCRIPTION != null ? var1.DESCRIPTION : "";
    }

    @Override
    public void render(SpriteBatch var1) {
        boolean var2 = !this.upgraded && !this.isLocked && this.isSeen && this.name != null && this.name.endsWith("+");
        if (var2) {
            this.upgraded = true;
        }

        try {
            super.render(var1);
        } finally {
            if (var2) {
                this.upgraded = false;
            }
        }
    }

    @Override
    public void renderSmallEnergy(SpriteBatch var1, AtlasRegion var2, float var3, float var4) {
        if (var2 == AbstractCard.orb_purple) {
            AtlasRegion var5 = regentOrb();
            if (!orbDescLogged) {
                orbDescLogged = true;
                RegentMod.logger.info("[Regent] renderSmallEnergy hit orb_purple, custom=" + (var5 != null));
            }

            if (var5 != null) {
                var2 = var5;
            }
        } else if (!orbDescLogged) {
            orbDescLogged = true;
            RegentMod.logger.info("[Regent] renderSmallEnergy region NOT orb_purple: " + (var2 == null ? "null" : var2.name));
        }

        super.renderSmallEnergy(var1, var2, var3, var4);
    }

    public static void preload() {
        regentOrb();
    }

    public static AtlasRegion orbRegion() {
        return regentOrb();
    }

    public static AtlasRegion starRegion() {
        if (starIcon == null && !starIconTried) {
            starIconTried = true;

            try {
                File var0 = new File(System.getProperty("java.io.tmpdir"), "sts1regent_rig");
                if (!var0.isDirectory()) {
                    var0.mkdirs();
                }

                File var1 = new File(var0, "star_icon.png");
                InputStream var2 = RegentCard.class.getResourceAsStream("/sts2_regent/images/character/cardback/star_orb_1.png");
                if (var2 != null) {
                    FileOutputStream var3 = new FileOutputStream(var1);
                    byte[] var4 = new byte[4096];

                    int var5;
                    while ((var5 = var2.read(var4)) > 0) {
                        var3.write(var4, 0, var5);
                    }

                    var3.close();
                    var2.close();
                }

                if (!var1.isFile() || var1.length() == 0L) {
                    RegentMod.logger.warn("[Regent] star_icon missing");
                    return null;
                }

                Pixmap var7 = new Pixmap(new FileHandle(var1));
                starIconTex = new Texture(var7);
                var7.dispose();
                starIconTex.setFilter(TextureFilter.Linear, TextureFilter.Linear);
                starIcon = new AtlasRegion(starIconTex, 0, 0, starIconTex.getWidth(), starIconTex.getHeight());
                float var8 = 24.0F;
                starIcon.packedWidth = (int)var8;
                starIcon.packedHeight = (int)(var8 * ((float)starIconTex.getHeight() / starIconTex.getWidth()));
                RegentMod.logger.info("[Regent] star icon ready " + starIconTex.getWidth() + "x" + starIconTex.getHeight());
            } catch (Throwable var6) {
                RegentMod.logger.warn("[Regent] star icon load FAILED", var6);
                starIcon = null;
            }

            return starIcon;
        } else {
            return starIcon;
        }
    }

    private static AtlasRegion regentOrb() {
        if (orbDesc == null && !orbDescTried) {
            orbDescTried = true;

            try {
                File var0 = new File(System.getProperty("java.io.tmpdir"), "sts1regent_rig");
                if (!var0.isDirectory()) {
                    var0.mkdirs();
                }

                File var1 = new File(var0, "orb_desc.png");
                InputStream var2 = RegentCard.class.getResourceAsStream("/sts2_regent/images/character/cardback/orb_desc.png");
                if (var2 != null) {
                    FileOutputStream var3 = new FileOutputStream(var1);
                    byte[] var4 = new byte[4096];

                    int var5;
                    while ((var5 = var2.read(var4)) > 0) {
                        var3.write(var4, 0, var5);
                    }

                    var3.close();
                    var2.close();
                }

                RegentMod.logger
                    .info("[Regent] orb_desc path=" + var1.getAbsolutePath() + " hasStream=" + (var2 != null) + " len=" + (var1.isFile() ? var1.length() : -1L));
                if (!var1.isFile() || var1.length() == 0L) {
                    RegentMod.logger.warn("[Regent] orb_desc file missing, fallback to vanilla orb");
                    return null;
                }

                Pixmap var7 = new Pixmap(new FileHandle(var1));
                orbDescTex = new Texture(var7);
                var7.dispose();
                orbDescTex.setFilter(TextureFilter.Linear, TextureFilter.Linear);
                orbDesc = new AtlasRegion(orbDescTex, 0, 0, orbDescTex.getWidth(), orbDescTex.getHeight());
                RegentMod.logger.info("[Regent] orb_desc texture ready " + orbDescTex.getWidth() + "x" + orbDescTex.getHeight());
            } catch (Throwable var6) {
                RegentMod.logger.warn("[Regent] orb_desc load FAILED", var6);
                orbDesc = null;
            }

            return orbDesc;
        } else {
            return orbDesc;
        }
    }

    public static boolean isZh() {
        return L.zh();
    }

    public void syncKeywords() {
        GameLanguage var1 = Settings.language;
        boolean var2 = var1 == null || var1 == GameLanguage.ZHS;
        ArrayList<String> var3 = new ArrayList<>(5);
        if (this.exhaust) {
            var3.add(var2 ? "消耗" : "Exhaust");
        }

        if (this.isEthereal) {
            var3.add(var2 ? "虚无" : "Ethereal");
        }

        if (this.isInnate) {
            var3.add(var2 ? "固有" : "Innate");
        }

        if (this.selfRetain) {
            var3.add(var2 ? "保留" : "Retain");
        }

        if (this.cost == -2) {
            var3.add(var2 ? "无法打出" : "Unplayable");
        }

        for (String var5 : var3) {
            if (!this.keywords.contains(var5)) {
                this.keywords.add(var5);
            }
        }

        Iterator var6 = this.keywords.iterator();

        while (var6.hasNext()) {
            String var7 = (String)var6.next();
            if (!var3.contains(var7)
                && (
                    "消耗".equals(var7)
                        || "虚无".equals(var7)
                        || "固有".equals(var7)
                        || "保留".equals(var7)
                        || "无法打出".equals(var7)
                        || "Exhaust".equals(var7)
                        || "Ethereal".equals(var7)
                        || "Innate".equals(var7)
                        || "Retain".equals(var7)
                        || "Unplayable".equals(var7)
                )) {
                var6.remove();
            }
        }
    }

    public static AttackEffect fx(AbstractCard var0) {
        if (var0.target != CardTarget.ALL_ENEMY && var0.target != CardTarget.ALL) {
            int var2 = var0.baseDamage > 0 ? var0.baseDamage : var0.damage;
            AttackEffect var1;
            if (var2 >= 24) {
                var1 = AttackEffect.BLUNT_HEAVY;
            } else if (var2 >= 14) {
                var1 = AttackEffect.SLASH_HEAVY;
            } else if (var2 >= 9) {
                var1 = AttackEffect.SLASH_VERTICAL;
            } else if (var2 >= 5) {
                var1 = AttackEffect.SLASH_DIAGONAL;
            } else {
                var1 = AttackEffect.BLUNT_LIGHT;
            }

            return var1;
        } else {
            return AttackEffect.SLASH_HORIZONTAL;
        }
    }

    private String wrapGreenWords(String var1) {
        if (var1 != null && !var1.isEmpty() && isZh()) {
            String var2 = var1;
            if (this.greenRetain) {
                var2 = wrapWord(var1, "保留");
            }

            if (this.greenEthereal) {
                var2 = wrapWord(var2, "虚无");
            }

            if (this.greenInnate) {
                var2 = wrapWord(var2, "固有");
            }

            if (this.greenExhaust) {
                var2 = wrapWord(var2, "消耗");
            }

            return var2;
        } else {
            return var1;
        }
    }

    private static String wrapWord(String var0, String var1) {
        Pattern var2 = Pattern.compile("(^|NL\\s*)\\s*" + var1 + "\\s*。");
        Matcher var3 = var2.matcher(var0);
        return var3.replaceAll("$1[#7fff00]" + var1 + "。" + "[]");
    }

    @Override
    public void initializeDescription() {
        if (this.upgradeGreenMarks == null) {
            this.upgradeGreenMarks = new ArrayList<>();
        }

        if (this.greenMarks == null) {
            this.greenMarks = new ArrayList<>();
        }

        if (this.greenLines == null) {
            this.greenLines = new ArrayList<>();
        }

        this.greenMarks.clear();
        this.greenLines.clear();
        if (this.upgradeGreenMarks != null) {
            this.greenMarks.addAll(this.upgradeGreenMarks);
        }

        String var1 = this.origDesc != null && !this.origDesc.isEmpty() ? this.origDesc : (this.rawDescription == null ? "" : this.rawDescription);
        boolean var2 = isZh();
        boolean var3 = var2 && CardDescColorPatch.isReady();
        var1 = var1.replaceFirst(var2 ? "^消耗 (?:\\d+|X) 点辉星。 ?NL ?" : "^Costs? (?:\\d+|X) #yStars?\\. ?NL ?", "");
        if (var3) {
            var1 = this.wrapGreenWords(var1);
        }

        StringBuilder var4 = new StringBuilder();
        if (this.isInnate && !hasKeywordLine(var1, var2 ? "固有" : "Innate")) {
            var4.append(this.greenInnate && var3 ? "[#7fff00]固有。[]" : (var2 ? "固有 。" : "Innate.")).append(" NL ");
            if (this.greenInnate) {
                this.greenLines.add(var2 ? "固有" : "Innate");
            }
        }

        if (this.isEthereal && !hasKeywordLine(var1, var2 ? "虚无" : "Ethereal")) {
            var4.append(this.greenEthereal && var3 ? "[#7fff00]虚无。[]" : (var2 ? "虚无 。" : "Ethereal.")).append(" NL ");
            if (this.greenEthereal) {
                this.greenLines.add(var2 ? "虚无" : "Ethereal");
            }
        }

        if (this.selfRetain && !hasKeywordLine(var1, var2 ? "保留" : "Retain")) {
            var4.append(this.greenRetain && var3 ? "[#7fff00]保留。[]" : (var2 ? "保留 。" : "Retain.")).append(" NL ");
            if (this.greenRetain) {
                this.greenLines.add(var2 ? "保留" : "Retain");
            }
        }

        var4.append(var1);
        if (this.cost == -2 && !var1.contains(var2 ? "无法打出" : "Unplayable")) {
            var4.append(var2 ? " NL 无法打出 。" : " NL Unplayable.");
        }

        String var5;

        try {
            var5 = this.extraDescription();
        } catch (Throwable var7) {
            var5 = null;
        }

        if (var5 != null && !var5.isEmpty()) {
            var4.append(var5);
        }

        if (this.exhaust && !hasKeywordLine(var1, var2 ? "消耗" : "Exhaust")) {
            var4.append(var3 && this.greenExhaust ? " NL [#7fff00]消耗。[]" : (var2 ? " NL 消耗 。" : " NL Exhaust."));
            if (this.greenExhaust) {
                this.greenLines.add(var2 ? "消耗" : "Exhaust");
            }
        }

        this.rawDescription = var4.toString();
        if (this.name != null && this.name.trim().endsWith("+")) {
            this.upgraded = true;
        }

        super.initializeDescription();
        this.syncKeywords();
        this.autoPreview();
    }

    public static String normLine(String var0) {
        return var0 == null ? "" : var0.replace("*", "").replace(" ", "").replace("　", "").trim();
    }

    public static boolean hasKeywordLine(String var0, String var1) {
        return var0 != null && !var0.isEmpty() && var1 != null && !var1.isEmpty()
            ? Pattern.compile("(^|NL\\s*)\\s*" + Pattern.quote(var1) + "\\s*[。.]").matcher(var0).find()
            : false;
    }

    @Override
    public List<String> greenLineTexts() {
        ArrayList var1 = new ArrayList();
        if (this.greenRetain) {
            var1.add("保留");
        }

        if (this.greenEthereal) {
            var1.add("虚无");
        }

        if (this.greenInnate) {
            var1.add("固有");
        }

        if (this.greenExhaust) {
            var1.add("消耗");
        }

        if (this.extraGreenLines != null) {
            for (String var3 : this.extraGreenLines) {
                if (var3 != null && !var3.isEmpty() && !var1.contains(var3)) {
                    var1.add(var3);
                }
            }
        }

        return var1;
    }

    @Override
    public List<String> greenInlineTexts() {
        ArrayList var1 = new ArrayList();
        if (this.greenMarks != null) {
            for (String var3 : this.greenMarks) {
                if (var3 != null && !var3.isEmpty() && !var1.contains(var3)) {
                    var1.add(var3);
                }
            }
        }

        if (this.upgradeGreenMarks != null) {
            for (String var5 : this.upgradeGreenMarks) {
                if (var5 != null && !var5.isEmpty() && !var1.contains(var5)) {
                    var1.add(var5);
                }
            }
        }

        return var1;
    }

    @Override
    public void initializeDescriptionCN() {
        super.initializeDescriptionCN();
    }

    private void clearLineTokenCache() {
        try {
            if (fLineTokens == null) {
                Field var1 = DescriptionLine.class.getDeclaredField("cachedTokenizedTextCN");
                var1.setAccessible(true);
                fLineTokens = var1;
            }

            for (DescriptionLine var2 : this.description) {
                if (var2 != null) {
                    fLineTokens.set(var2, null);
                }
            }
        } catch (Throwable var3) {
        }
    }

    private static int wholeIndexOf(String var0, String var1) {
        try {
            Matcher var2 = Pattern.compile("(?<![0-9])" + Pattern.quote(var1) + "(?![0-9])").matcher(var0);
            return var2.find() ? var2.start() : -1;
        } catch (Throwable var3) {
            return var0.indexOf(var1);
        }
    }

    @Override
    public void applyPowers() {
        super.applyPowers();
        this.syncKeywords();
    }

    protected void setDamage(int var1, int var2) {
        this.baseDamage = this.damage = var1;
        this.upDamage = var2;
    }

    protected void setBlock(int var1, int var2) {
        this.baseBlock = this.block = var1;
        this.upBlock = var2;
    }

    protected void setMagic(int var1, int var2) {
        this.baseMagicNumber = this.magicNumber = var1;
        this.upMagic = var2;
    }

    protected void setCostUp(int var1) {
        this.upCost = var1;
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            boolean var1 = this.selfRetain;
            boolean var2 = this.isInnate;
            boolean var3 = this.isEthereal;
            boolean var4 = this.exhaust;
            int var5 = this.baseDamage;
            int var6 = this.baseBlock;
            int var7 = this.baseMagicNumber;
            this.upgradeName();
            if (this.upCost != Integer.MIN_VALUE) {
                this.upgradeBaseCost(this.upCost);
            }

            if (this.upDamage != 0) {
                this.upgradeDamage(this.upDamage);
            }

            if (this.upBlock != 0) {
                this.upgradeBlock(this.upBlock);
            }

            if (this.upMagic != 0) {
                this.upgradeMagicNumber(this.upMagic);
            }

            this.greenRetain = !var1 && this.selfRetain;
            this.greenInnate = !var2 && this.isInnate;
            this.greenEthereal = !var3 && this.isEthereal;
            this.greenExhaust = !var4 && this.exhaust;
            CardStrings var8 = CardCrawlGame.languagePack.getCardStrings(this.cardID);
            String var9 = this.origDesc;
            boolean var10 = false;
            if (var8 != null && var8.UPGRADE_DESCRIPTION != null && !var8.UPGRADE_DESCRIPTION.isEmpty()) {
                var9 = var8.UPGRADE_DESCRIPTION;
                var10 = true;
            }

            if (this.upgradeGreenMarks == null) {
                this.upgradeGreenMarks = new ArrayList<>();
            }

            this.upgradeGreenMarks.clear();
            var9 = markUpgrade(var9, var10, var5, this.baseDamage, var6, this.baseBlock, var7, this.baseMagicNumber, this.upgradeGreenMarks);
            if (this.cardID != null && this.cardID.endsWith("Quasar")) {
                this.upgradeGreenMarks.add(isZh() ? "升级过的" : "upgraded");
            }

            this.origDesc = var9;
            this.rawDescription = var9;
            this.initializeDescription();
            this.displayUpgrades();
            this.syncKeywords();
        }
    }

    private void autoPreview() {
        if (!buildingPreview) {
            if (!(this instanceof SovereignBlade) && !(this instanceof Tokens.Debris)) {
                if (this.cardsToPreview == null) {
                    String var1 = this.origDesc == null ? "" : this.origDesc;
                    boolean var2 = isZh();
                    if (var1.contains(var2 ? "铸造" : "Forge") || var1.contains(var2 ? "君王之剑" : "Sovereign Blade")) {
                        buildingPreview = true;

                        try {
                            this.cardsToPreview = new SovereignBlade();
                        } catch (Throwable var16) {
                        } finally {
                            buildingPreview = false;
                        }
                    } else if (var1.contains(var2 ? "碎屑" : "Debris")) {
                        buildingPreview = true;

                        try {
                            this.cardsToPreview = new Tokens.Debris();
                        } catch (Throwable var14) {
                        } finally {
                            buildingPreview = false;
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean canUse(AbstractPlayer var1, AbstractMonster var2) {
        this.starFreeThisPlay = false;
        if (!super.canUse(var1, var2)) {
            return false;
        } else {
            this.starFreeThisPlay = this.isStarFree(var1);
            if (this.starFreeThisPlay) {
                return true;
            } else {
                int var3 = StarCards.costOf(this);
                if (var3 > 0 && Stars.amount() < var3) {
                    this.cantUseMessage = isZh() ? "需要 " + var3 + " 点辉星。" : "You need " + var3 + " #yStars.";
                    return false;
                } else {
                    return true;
                }
            }
        }
    }

    public boolean isStarFree(AbstractPlayer var1) {
        if (this.freeToPlayOnce || this.isInAutoplay) {
            return true;
        } else if (this.costForTurn == 0 && this.cost > 0) {
            return true;
        } else {
            return StarCards.costOf(this) == 0 ? false : RegentPowers.VoidFormPower.freeFor(var1);
        }
    }

    protected void payStarCost() {
        AbstractPlayer var1 = AbstractDungeon.player;
        if (!this.starFreeThisPlay && !this.isStarFree(var1)) {
            StarCards.pay(this);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        try {
            AbstractCard var1 = (AbstractCard)this.getClass().getDeclaredConstructor().newInstance();
            if (this.upgraded) {
                var1.upgrade();
            } else if (var1 instanceof RegentCard) {
                ((RegentCard)var1).syncKeywords();
            }

            return var1;
        } catch (Exception var2) {
            return null;
        }
    }
}
