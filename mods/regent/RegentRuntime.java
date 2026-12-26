package com.stsvita.backend;

import basemod.BaseMod;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.screens.charSelect.CharacterOption;
import com.megacrit.cardcrawl.screens.charSelect.CharacterSelectScreen;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import sts2regent.RegentMod;
import sts2regent.character.RegentCharacter;
import sts2regent.potions.RegentPotions;
import sts2regent.util.BattleHooks;

/** Static bindings for the pinned Workshop build. No JAR discovery or class loading on device. */
public final class RegentRuntime {
    public static boolean enabled;
    public static boolean skipVanillaUnlocks(AbstractPlayer.PlayerClass playerClass) {
        return enabled && playerClass==RegentCharacter.Meta.REGENT;
    }
    public static BattleHooks battle;
    private static final LinkedHashMap<String,AbstractRelic> relics=new LinkedHashMap<>();
    private static final AtlasRegion[] backgrounds=new AtlasRegion[6];
    private static final AtlasRegion[] orbs=new AtlasRegion[2];

    public static AtlasRegion orb(boolean star) {
        int index=star ? 1 : 0;
        if (orbs[index]==null) {
            String file=star ? "star_orb_1.png" : "orb_desc.png";
            var image=ImageMaster.loadImage(RegentMod.characterPath("cardback/"+file));
            var region=new AtlasRegion(image,0,0,image.getWidth(),image.getHeight());
            if (star) region.packedWidth=region.packedHeight=24;
            orbs[index]=region;
        }
        return orbs[index];
    }

    public static AtlasRegion background(AbstractCard card,boolean large) {
        int type=card.type==AbstractCard.CardType.ATTACK ? 0 : card.type==AbstractCard.CardType.POWER ? 1 : 2;
        int index=type+(large ? 3 : 0);
        if (backgrounds[index]==null) {
            String name=type==0 ? "attack" : type==1 ? "power" : "skill";
            var image=ImageMaster.loadImage(RegentMod.characterPath("cardback/bg_"+name+(large ? "_p.png" : ".png")));
            backgrounds[index]=new AtlasRegion(image,0,0,image.getWidth(),image.getHeight());
        }
        return backgrounds[index];
    }

    public static void start() {
        var prefs=CardCrawlGame.saveSlotPref;
        // The pinned dependencies follow the character. Ignore legacy per-library switches.
        if (prefs==null || !prefs.getBoolean("HARMONY_MOD_sts2_regent",false)) return;
        BaseMod.initialize();
        com.evacipated.cardcrawl.mod.stslib.StSLib.initialize();
        RegentMod.initialize();
        battle=new BattleHooks();
        enabled=true;
        VitaNatives.log("[Mods] Regent static bindings enabled");
    }

    public static String strings(String path,String original) {
        if (!enabled) return original;
        String kind;
        if (path.endsWith("/characters.json")) kind="Character";
        else if (path.endsWith("/cards.json")) kind="Card";
        else if (path.endsWith("/relics.json")) kind="Relic";
        else if (path.endsWith("/potions.json")) kind="Potion";
        else if (path.endsWith("/powers.json")) kind="Power";
        else if (path.endsWith("/ui.json")) kind="UI";
        else return original;
        String lang=Settings.language.name();
        String dir=lang.equals("ZHS") || lang.equals("ZHT") ? "zhs" : "eng";
        String json=Gdx.files.internal("sts2_regent/localization/"+dir+"/"+kind+"Strings.json").readString("UTF-8");
        if (kind.equals("Card")) json=cardTokens(json);
        // The game's own typed Gson registrations deserialize both sets of entries together.
        return original.substring(0,original.lastIndexOf('}'))+","+json.substring(json.indexOf('{')+1);
    }

    // This mod uses [W] for energy and has no blue energy tokens. Reuse the
    // vanilla parser's [B] layout slot for stars in its own descriptions only.
    static String cardTokens(String json) {
        return json.replace("[S]","[B]");
    }

    public static InputStream stream(Class<?> owner,String path) {
        var handle=Gdx.files.internal(path.startsWith("/") ? path.substring(1) : path);
        return handle.exists() ? handle.read() : null;
    }

    public static void registerCard(AbstractCard card) {
        CardLibrary.cards.put(card.cardID,card);
    }

    public static void registerRelic(AbstractRelic relic) { relics.put(relic.relicId,relic); }
    public static AbstractRelic relic(String id) { return relics.get(id); }
    public static void pool(ArrayList<String> ids,AbstractRelic.RelicTier tier,AbstractPlayer.PlayerClass type) {
        if (!enabled || type!=RegentCharacter.Meta.REGENT) return;
        for (var relic:relics.values()) if (relic.tier==tier && !ids.contains(relic.relicId)) ids.add(relic.relicId);
    }

    public static void potions(ArrayList<String> ids,AbstractPlayer.PlayerClass type) {
        if (!enabled || type!=RegentCharacter.Meta.REGENT) return;
        ids.add(RegentPotions.KingsCourage.POTION_ID);
        ids.add(RegentPotions.StarPotion.POTION_ID);
    }

    public static AbstractPotion potion(String id) {
        if (enabled && RegentPotions.KingsCourage.POTION_ID.equals(id)) return new RegentPotions.KingsCourage();
        if (enabled && RegentPotions.StarPotion.POTION_ID.equals(id)) return new RegentPotions.StarPotion();
        return null;
    }

    public static void addCharacter(ArrayList<AbstractPlayer> players) {
        var hero=new RegentCharacter();
        hero.loadPrefs();
        players.add(hero);
        VitaNatives.log("[Mods] Regent registered with "+relics.size()+" relics");
    }

    public static void addOption(CharacterSelectScreen screen) {
        if (!enabled) return;
        var hero=CardCrawlGame.characterManager.recreateCharacter(RegentCharacter.Meta.REGENT);
        screen.options.add(new CharacterOption(hero.getLocalizedCharacterName(),hero,
            ImageMaster.loadImage(RegentMod.characterPath("select/button.png")),
            ImageMaster.loadImage(RegentMod.characterPath("select/portrait.png"))));
    }
}
