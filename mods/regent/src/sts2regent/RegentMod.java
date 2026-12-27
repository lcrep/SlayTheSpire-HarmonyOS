package sts2regent;

import basemod.BaseMod;
import basemod.interfaces.EditCardsSubscriber;
import basemod.interfaces.EditCharactersSubscriber;
import basemod.interfaces.EditRelicsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import com.badlogic.gdx.graphics.Color;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.GameDictionary;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import sts2regent.cards.CardRegistry;
import sts2regent.cards.RegentCard;
import sts2regent.character.RegentCharacter;
import sts2regent.character.RegentEnergyOrb;
import sts2regent.patches.StarsHudPatch;
import sts2regent.potions.RegentPotions;
import sts2regent.powers.RegentPowers;
import sts2regent.relics.RelicRegistry;
import sts2regent.util.BattleHooks;

@SpireInitializer
public class RegentMod implements EditCharactersSubscriber, EditCardsSubscriber, EditRelicsSubscriber, EditStringsSubscriber, PostInitializeSubscriber {
    public static final String MOD_ID = "sts2_regent";
    public static final Logger logger = LogManager.getLogger("sts2_regent");

    public static String makeID(String var0) {
        return "sts2_regent:" + var0;
    }

    public static String assetPath(String var0) {
        return "sts2_regent/images/" + var0;
    }

    public static boolean hasAsset(String var0) {
        ClassLoader var1 = RegentMod.class.getClassLoader();
        return var1 != null && var1.getResource(var0) != null;
    }

    private static String safeAsset(String var0, String var1) {
        if (hasAsset(var0)) {
            return var0;
        } else {
            logger.warn("缺少图片资源，回退占位图: " + var0);
            return assetPath(var1);
        }
    }

    public static String cardImage(String var0) {
        return safeAsset(assetPath("cards/" + var0 + ".png"), "cards/strike_regent.png");
    }

    public static String powerImage(String var0) {
        return safeAsset(assetPath("powers/" + var0 + ".png"), "powers/stars.png");
    }

    public static String relicImage(String var0) {
        return safeAsset(assetPath("relics/" + var0 + ".png"), "relics/divine_right.png");
    }

    public static String characterPath(String var0) {
        return assetPath("character/" + var0);
    }

    public static String locPath(String var0, String var1) {
        return "sts2_regent/localization/" + var0 + "/" + var1;
    }

    public static void initialize() {
        BaseMod.subscribe(new RegentMod());
        BaseMod.subscribe(new BattleHooks());
        RegentCharacter.Meta.registerColor();
    }

    public RegentMod() {
        logger.info("sts2_regent created.");
    }

    private static String lang() {
        String var0 = Settings.language.name().toLowerCase();
        return !"zhs".equals(var0) && !"zht".equals(var0) ? "eng" : "zhs";
    }

    @Override
    public void receiveEditCharacters() {
        RegentCharacter.Meta.registerCharacter();
    }

    @Override
    public void receiveEditStrings() {
        String var1 = lang();
        BaseMod.loadCustomStringsFile(CharacterStrings.class, locPath(var1, "CharacterStrings.json"));
        BaseMod.loadCustomStringsFile(CardStrings.class, locPath(var1, "CardStrings.json"));
        BaseMod.loadCustomStringsFile(PowerStrings.class, locPath(var1, "PowerStrings.json"));
        BaseMod.loadCustomStringsFile(PotionStrings.class, locPath(var1, "PotionStrings.json"));
        BaseMod.loadCustomStringsFile(RelicStrings.class, locPath(var1, "RelicStrings.json"));
        BaseMod.loadCustomStringsFile(UIStrings.class, locPath(var1, "UIStrings.json"));
    }

    @Override
    public void receiveEditCards() {
        CardRegistry.register();
    }

    @Override
    public void receiveEditRelics() {
        RelicRegistry.register();
        this.registerPotions();
    }

    private void registerPotions() {
        BaseMod.addPotion(
            RegentPotions.KingsCourage.class,
            new Color(0.28F, 0.55F, 0.26F, 1.0F),
            null,
            null,
            RegentPotions.KingsCourage.POTION_ID,
            RegentCharacter.Meta.REGENT
        );
        BaseMod.addPotion(
            RegentPotions.StarPotion.class, new Color(0.88F, 0.45F, 0.66F, 1.0F), null, null, RegentPotions.StarPotion.POTION_ID, RegentCharacter.Meta.REGENT
        );
        logger.info("[Regent] 已注册储君专属药水 2 瓶");
    }

    @Override
    public void receivePostInitialize() {
        if ("zhs".equals(lang())) {
            Settings.lineBreakViaCharacter = true;
            Settings.manualLineBreak = false;
            Settings.manualAndAutoLineBreak = true;
        }

        this.registerKeywords();
        this.syncAllKeywords();
        this.auditCards();

        try {
            RegentCard.preload();
            RegentEnergyOrb.preload();
            StarsHudPatch.preload();
            RegentPowers.preload();
        } catch (Throwable var2) {
            logger.warn("[Regent] texture preload failed", var2);
        }
    }

    private void syncAllKeywords() {
        int var1 = 0;

        try {
            for (AbstractCard var3 : CardLibrary.getAllCards()) {
                if (var3 instanceof RegentCard) {
                    ((RegentCard)var3).syncKeywords();
                    var3.initializeDescription();
                    var1++;
                }
            }
        } catch (Throwable var4) {
            logger.warn("syncAllKeywords 失败", var4);
        }

        logger.info("[Regent] 已同步关键词的卡牌数 = " + var1);
    }

    private void auditCards() {
        int var1 = 0;
        int var2 = 0;

        try {
            for (AbstractCard var4 : CardLibrary.getAllCards()) {
                if (var4 instanceof RegentCard) {
                    var2++;
                    if (var4.name == null || var4.name.isEmpty() || var4.name.startsWith("[MISSING")) {
                        var1++;
                        logger.warn("[Regent] 缺文本的卡: " + var4.cardID);
                    }
                }
            }
        } catch (Throwable var5) {
            logger.warn("auditCards 失败", var5);
        }

        logger.info("[Regent] 卡牌文本自检: 共 " + var2 + " 张, 异常 " + var1 + " 张");
    }

    private void registerKeywords() {
        boolean var1 = "zhs".equals(lang());
        BaseMod.addKeyword(
            "sts2_regent".toLowerCase(),
            var1 ? "铸造" : "Forge",
            new String[]{var1 ? "铸造" : "forge", var1 ? "铸造" : "forged"},
            var1
                ? "将君王之剑的伤害提高等量数值。若你本场战斗还没有君王之剑，先将其加入手牌。"
                : "Increases the damage of Sovereign Blade. If you have no Sovereign Blade in this combat, add one to your hand."
        );
        BaseMod.addKeyword(
            "sts2_regent".toLowerCase(),
            var1 ? "辉星" : "Stars",
            new String[]{var1 ? "辉星" : "star", var1 ? "辉星" : "stars"},
            var1 ? "辉星是储君的专属资源，由卡牌获得并在之后消耗。" : "Stars are the Regent's resource, gained and then spent by cards."
        );
        BaseMod.addKeyword(
            "sts2_regent".toLowerCase(),
            var1 ? "君王之剑" : "Sovereign Blade",
            new String[]{var1 ? "君王之剑" : "sovereign blade", var1 ? "君王之剑" : "sovereign blades"},
            var1 ? "君王之剑是一张会停留在你手牌中的武器牌，铸造会永久提高它的伤害。" : "Sovereign Blade is a weapon card that stays in your hand. Forging permanently increases its damage."
        );
        BaseMod.addKeyword(
            "sts2_regent".toLowerCase(),
            var1 ? "仆从" : "Minion",
            new String[]{var1 ? "仆从" : "minion", var1 ? "仆从" : "minions"},
            var1 ? "名字带有“仆从”的衍生牌。" : "Generated cards whose name contains Minion."
        );
        BaseMod.addKeyword(
            "sts2_regent".toLowerCase(),
            var1 ? "覆甲" : "Plating",
            new String[]{var1 ? "覆甲" : "plating"},
            var1 ? "在你的回合结束时，获得等同层数的格挡，随后减少 1 层。" : "At the end of your turn, gain Block equal to this amount, then lose 1 stack."
        );

        try {
            injectWord(
                var1 ? "辉星" : "star",
                var1 ? "储君的专属资源，会跨回合保留。部分卡牌打出时需要消耗 NL 辉星 。" : "The Regent's resource. Persists between turns. Some cards cost Stars to play."
            );
            injectWord(
                var1 ? "铸造" : "forge",
                var1
                    ? "将 君王之剑 的伤害提高等量数值。若本场战斗还没有 君王之剑 ，先将其加入你的手牌。"
                    : "Increases the damage of Sovereign Blade. If you have none this combat, add one to your hand."
            );
            injectWord(
                var1 ? "君王之剑" : "sovereign blade",
                var1 ? "停留在你手牌中的武器牌。 铸造 会永久提高它的伤害。" : "A weapon that stays in your hand. Forging permanently increases its damage."
            );
            injectWord(var1 ? "仆从" : "minion", var1 ? "名字带有“仆从”的衍生牌。" : "Generated cards whose name contains Minion.");
            injectWord(
                var1 ? "覆甲" : "plating",
                var1 ? "在你的回合结束时，获得等同层数的 格挡 ，随后减少 1 层。" : "At the end of your turn, gain Block equal to this amount, then lose 1 stack."
            );
            injectWord(var1 ? "活力" : "vigor", var1 ? "活力会让下一张攻击牌额外造成等量伤害，随后消失。" : "Vigor adds damage to your next Attack, then wears off.");
            injectWord(var1 ? "重放" : "replay", var1 ? "重放 N 表示这张牌打出时额外结算 N 次。" : "Replay N: this card resolves N extra times.");
            injectWord(var1 ? "碎屑" : "debris", var1 ? "碎屑是 1 费、 消耗 的状态牌，会占住你的手牌。" : "Debris is a 1-cost Status card that Exhausts and clogs your hand.");
            if (!var1) {
                String var2 = "The Regent's resource. Persists between turns. Some cards cost Stars to play.";
                String var3 = "Increases the damage of Sovereign Blade. If you have none this combat, add one to your hand.";
                String var4 = "A weapon that stays in your hand. Forging permanently increases its damage.";
                String var5 = "Generated cards whose name contains Minion.";
                String var6 = "At the end of your turn, gain Block equal to this amount, then lose 1 stack.";
                String var7 = "Vigor adds damage to your next Attack, then wears off.";
                String var8 = "Replay N: this card resolves N extra times.";
                String var9 = "Debris is a 1-cost Status card that Exhausts and clogs your hand.";
                injectWord("stars", var2);
                injectWord("forges", var3);
                injectWord("forged", var3);
                injectWord("sovereign", var4);
                injectWord("blade", var4);
                injectWord("minions", var5);
                injectWord("vigors", var7);
                injectWord("debrises", var9);
                injectWord("platings", var6);
                injectWord("replays", var8);
            }

            logger.info("[Regent] GameDictionary keywords injected: " + GameDictionary.keywords.size());
        } catch (Throwable var10) {
            logger.warn("[Regent] GameDictionary keyword injection failed", var10);
        }
    }

    private static void injectWord(String var0, String var1) {
        GameDictionary.keywords.put(var0, var1);
        if (!GameDictionary.parentWord.containsKey(var0)) {
            GameDictionary.parentWord.put(var0, var0);
        }
    }
}
