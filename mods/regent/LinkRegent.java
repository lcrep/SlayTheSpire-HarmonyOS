import javassist.*;
import javassist.expr.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.JarFile;

/** Host-side only. Read the local pinned class files without running the desktop launcher. */
public final class LinkRegent {
    static final String ROOT="com.megacrit.cardcrawl.";
    static final String RT="com.stsvita.backend.RegentRuntime";
    static final String ON="if ("+RT+".enabled) ";
    static final String PATCH="sts2regent.patches.";
    final ClassPool pool=new ClassPool(true);
    final Map<String,CtClass> changed=new LinkedHashMap<>();

    CtClass edit(String name) throws Exception {
        if (name.startsWith(".")) name=ROOT+name.substring(1);
        var c=pool.get(name);
        changed.put(name,c);
        return c;
    }

    CtMethod method(String owner,String name,int nargs) throws Exception {
        CtMethod result=null;
        for (var m:edit(owner).getDeclaredMethods()) {
            if (!m.getName().equals(name) || m.getParameterTypes().length!=nargs) continue;
            if (result!=null) throw new IllegalStateException("Ambiguous "+owner+"."+name);
            result=m;
        }
        if (result==null) throw new IllegalStateException("Missing "+owner+"."+name);
        return result;
    }

    void appendEnum(String owner,String name,String binding) throws Exception {
        CtClass c=edit(owner);
        String type=c.getName();
        CtField f=new CtField(c,name,c);
        f.setModifiers(Modifier.PUBLIC|Modifier.STATIC|Modifier.FINAL|0x4000);
        c.addField(f);
        c.getClassInitializer().insertAfter("{ int n=$VALUES.length; "+name+"=new "+type+
            "(\""+name+"\",n); "+type+"[] all=new "+type+"[n+1];"+
            "java.lang.System.arraycopy($VALUES,0,all,0,n); all[n]="+name+"; $VALUES=all; }");
        edit("sts2regent.character.RegentCharacter$Meta").makeClassInitializer()
            .insertAfter(binding+"="+type+"."+name+";");
    }

    void framework() throws Exception {
        appendEnum(".characters.AbstractPlayer$PlayerClass","REGENT","REGENT");
        appendEnum(".cards.AbstractCard$CardColor","REGENT_ORANGE","CARD_COLOR");
        appendEnum(".helpers.CardLibrary$LibraryType","REGENT_ORANGE","LIBRARY_COLOR");
        // Only initialize registries used by this mod. The desktop console, config UI and
        // classpath-based power discovery cannot run on the TeaVM C backend.
        method("basemod.BaseMod","initialize",0).setBody("""
            { initializeSubscriptions(); initializeCardLists(); initializeCharacterMap();
              initializeColorMap(); initializeRelicPool(); initializeUnlocks();
              initializePotionMap(); initializePotionList(); }
            """);
        method("basemod.BaseMod","addCard",1).setBody("{"+RT+".registerCard($1);}");
        method("basemod.BaseMod","addRelicToCustomPool",2).setBody("{"+RT+".registerRelic($1);}");
        method(".core.CardCrawlGame","create",0).instrument(new ExprEditor(){
            public void edit(MethodCall call) throws CannotCompileException {
                if (call.getClassName().equals(ROOT+"core.Settings") && call.getMethodName().equals("initialize"))
                    call.replace("{ $proceed($$); "+RT+".start(); }");
            }
        });
    }

    void content() throws Exception {
        edit("basemod.BaseMod").replaceClassName("java.util.Scanner","com.stsvita.compat.WordScanner");
        edit("sts2regent.relics.RegentRelic").replaceClassName("java.util.Scanner","com.stsvita.compat.WordScanner");
        method(".localization.LocalizedStrings","loadJson",1).insertAfter("$_="+RT+".strings($1,$_);");
        method(".helpers.CardLibrary","initialize",0).insertAfter(ON+"sts2regent.cards.CardRegistry.register();");
        method(".helpers.RelicLibrary","initialize",0).insertAfter(ON+"sts2regent.relics.RelicRegistry.register();");
        method(".helpers.RelicLibrary","getRelic",1).insertBefore("if ("+RT+".relic($1)!=null) return "+RT+".relic($1);");
        method(".helpers.RelicLibrary","isARelic",1).insertBefore("if ("+RT+".relic($1)!=null) return true;");
        method(".helpers.RelicLibrary","populateRelicPool",3).insertAfter(RT+".pool($$);");
        method(".helpers.PotionHelper","getPotions",2).insertAfter(RT+".potions($_,$1);");
        method(".helpers.PotionHelper","getPotion",1).insertBefore("{"+ROOT+"potions.AbstractPotion p="+RT+".potion($1); if(p!=null) return p;}");
        edit(".characters.CharacterManager").getDeclaredConstructor(new CtClass[0])
            .insertAfter(ON+RT+".addCharacter(masterCharacterList);");
        method(".screens.charSelect.CharacterSelectScreen","initialize",0).instrument(new ExprEditor(){
            public void edit(MethodCall call) throws CannotCompileException {
                if (call.getMethodName().equals("positionButtons"))
                    call.replace("{"+RT+".addOption(this); $proceed($$);}");
            }
        });
        method("sts2regent.RegentMod","hasAsset",1).setBody("{return com.badlogic.gdx.Gdx.files.internal($1).exists();}");
        method("sts2regent.character.RegentRig","materialize",1).setBody(
            "{return com.badlogic.gdx.Gdx.files.internal($1).file();}");
        // TeaVM's FileInputStream.read() sign-extends bytes above 127. Spine reads
        // individual unsigned bytes and otherwise mistakes these for end-of-file.
        edit("s2regents.spine42.SkeletonBinary").getDeclaredMethod("readSkeletonData",
            new CtClass[]{pool.get("com.badlogic.gdx.files.FileHandle")}).setBody(
            "{return readSkeletonData(new java.io.ByteArrayInputStream($1.readBytes()));}");
        String texture="{return "+ROOT+"helpers.ImageMaster.loadImage(sts2regent.RegentMod.characterPath(\"cardback/\"+$1));}";
        method("sts2regent.character.RegentEnergyOrb","tex",1).setBody(texture);
        method(PATCH+"CardEnergyCirclePatch","loadTex",2).setBody(texture);
        method("sts2regent.cards.RegentCard","starRegion",0).setBody("{return "+RT+".orb(true);}");
        method("sts2regent.cards.RegentCard","regentOrb",0).setBody("{return "+RT+".orb(false);}");
        // Draw the mod's star in its reserved token slot without changing the
        // shared orb atlas used by vanilla cards (including the Defect).
        String star="if ($2=="+ROOT+"cards.AbstractCard.orb_blue) $2="+RT+".orb(true);";
        method("sts2regent.cards.RegentCard","renderSmallEnergy",4).insertBefore(star);
        method(".screens.SingleCardViewPopup","renderSmallEnergy",4).insertBefore(
            "if (card instanceof sts2regent.cards.RegentCard) {"+star+"}");
    }

    static List<String> classPaths(Path input) throws Exception {
        if (Files.isDirectory(input)) {
            try (var files=Files.walk(input.resolve("sts2regent"))) {
                return files.map(p->input.relativize(p).toString().replace('\\','/')).sorted().toList();
            }
        }
        try (var jar=new JarFile(input.toFile())) {
            return jar.stream().map(e->e.getName()).toList();
        }
    }

    void cards(String input) throws Exception {
        // Vanilla only recognizes the original colors for frames and energy tokens.
        // RegentCard draws its own orb for the resulting [R] token. Keep the actual
        // card color untouched so reward pools still see REGENT_ORANGE.
        for (var name:List.of("createCardImage","initializeDescription","initializeDescriptionCN")) {
            method(".cards.AbstractCard",name,0).instrument(new ExprEditor(){
                public void edit(FieldAccess field) throws CannotCompileException {
                    if (field.isReader() && field.getFieldName().equals("color"))
                        field.replace("{ $_=$proceed(); if ($_=="+ROOT+"cards.AbstractCard$CardColor.REGENT_ORANGE) "+
                            "$_="+ROOT+"cards.AbstractCard$CardColor.RED; }");
                }
            });
        }
        // Use the mod's built-in fallback for descriptions without probing private
        // desktop renderer fields on every initialization.
        method("sts2regent.cards.RegentCard","initializeDescription",0).instrument(new ExprEditor(){
            public void edit(MethodCall call) throws CannotCompileException {
                if (call.getClassName().equals(PATCH+"CardDescColorPatch") && call.getMethodName().equals("isReady"))
                    call.replace("{ $_=false; }");
            }
        });
        for (var type:List.of("Attack","Skill","Power")) {
            method(".cards.AbstractCard","render"+type+"Bg",3).insertBefore(
                "if (this.color=="+ROOT+"cards.AbstractCard$CardColor.REGENT_ORANGE) {"+
                "renderHelper($1,renderColor,"+RT+".background(this,false),$2,$3); return; }");
        }
        method(".screens.SingleCardViewPopup","getCardBackAtlasRegion",0).insertBefore(
            "if (card.color=="+ROOT+"cards.AbstractCard$CardColor.REGENT_ORANGE) return "+RT+".background(card,true);");
        // Use the Workshop's full-size portrait. The popup disposes this texture
        // on close, so never share the thumbnail used by the deck.
        method(".screens.SingleCardViewPopup","loadPortraitImg",0).insertBefore(
            "if (card instanceof sts2regent.cards.RegentCard) {"+
            " portraitImg=basemod.abstracts.CustomCard.getPortraitImage((basemod.abstracts.CustomCard)card); return; }");
        var card=pool.get("sts2regent.cards.RegentCard");
        int factories=0;
        for (String path:classPaths(Path.of(input))) {
            if (!path.startsWith("sts2regent/") || !path.endsWith(".class")) continue;
            CtClass c=pool.get(path.substring(0,path.length()-6).replace('/','.'));
            c.instrument(new ExprEditor(){
                public void edit(MethodCall call) throws CannotCompileException {
                    if (call.getClassName().equals("java.lang.Class") && call.getMethodName().equals("getResourceAsStream")) {
                        call.replace("{ $_="+RT+".stream($0,$1); }");
                        changed.put(c.getName(),c);
                    }
                }
            });
            if (c==card || !c.subtypeOf(card) || Modifier.isAbstract(c.getModifiers())) continue;
            if (Arrays.stream(c.getDeclaredMethods()).anyMatch(m->m.getName().equals("makeCopy"))) continue;
            c.getDeclaredConstructor(new CtClass[0]);
            var copy=CtNewMethod.copy(card.getDeclaredMethod("makeCopy"),c,null);
            copy.setBody("{ "+c.getName()+" result=new "+c.getName()+"();"+
                " if(this.upgraded) result.upgrade(); result.syncKeywords(); return result; }");
            c.addMethod(copy);
            changed.put(c.getName(),c);
            factories++;
        }
        System.out.println("Direct card factories: "+factories);
    }

    void combat() throws Exception {
        // Regent has no vanilla unlock bundles. NeowUnlockScreen.open reads element
        // zero even when UnlockTracker returned an empty list for a modded class.
        var settlement=method(".screens.GameOverScreen","calculateUnlockProgress",0);
        int[] patched={0};
        settlement.instrument(new ExprEditor(){
            public void edit(MethodCall call) throws CannotCompileException {
                if (call.getClassName().equals(ROOT+"unlock.UnlockTracker") &&
                        call.getMethodName().equals("getUnlockLevel")) {
                    call.replace("{ if ("+RT+".skipVanillaUnlocks($1)) $_=5; else $_=$proceed($$); }");
                    patched[0]++;
                }
            }
        });
        if (patched[0]!=1) throw new IllegalStateException("Unexpected settlement unlock calls: "+patched[0]);
        String fx="com.stsvita.backend.BladeVfx.";
        // The next room can render in COMBAT before the first pre-draw callback.
        // Clear only the visual here. Event fights can also reuse a map node.
        method(".dungeons.AbstractDungeon","setCurrMapNode",1).insertBefore(fx+"reset();");
        method(".characters.AbstractPlayer","preBattlePrep",0).insertBefore(fx+"reset();");
        method("sts2regent.util.Forge","resetCombat",0).insertAfter(ON+fx+"reset();");
        method("sts2regent.cards.SovereignBlade","forgeBy",1).insertAfter(ON+fx+"forge(this.baseDamage);");
        method("sts2regent.cards.SovereignBlade","use",2).insertBefore(ON+fx+"attack(this.baseDamage,$2);");
        method("sts2regent.character.RegentCharacter","renderPlayerImage",1)
            .insertAfter(ON+fx+"render(this,$1);");
        String player=".characters.AbstractPlayer";
        method(player,"applyStartOfCombatPreDrawLogic",0).insertBefore(ON+RT+".battle.receiveOnBattleStart("+ROOT+"dungeons.AbstractDungeon.getCurrRoom());");
        method(".monsters.MonsterGroup","applyPreTurnLogic",0).insertBefore(ON+RT+".battle.receivePreMonsterTurn(null);");
        method(player,"useCard",3).insertBefore(ON+RT+".battle.receiveCardUsed($1);");
        method(player,"useCard",3).insertAfter(ON+PATCH+"PlayedCardMovePatch$PostUseCard.Postfix(this,$$);");
        method(player,"damage",1).insertBefore(ON+PATCH+"ReflectPatch.Prefix(this,$1);");
        method(player,"applyStartOfTurnCards",0).insertAfter(ON+"sts2regent.util.BombardmentAutoPlay.Postfix(this);");
        method(".core.AbstractCreature","applyEndOfTurnTriggers",0).insertAfter(ON+PATCH+"IAmInvincibleEndTurnPatch.Postfix(this);");
        method(".dungeons.AbstractDungeon","transformCard",3).insertAfter(ON+PATCH+"TransformCountsAsGeneratedPatch.Postfix($$);");
        edit(".actions.common.TransformCardInHandAction").getDeclaredConstructor(new CtClass[]{
            CtClass.intType,pool.get(ROOT+"cards.AbstractCard")}).insertAfter(ON+PATCH+"TransformHandPatch.Postfix(this,$$);");
        method(".ui.panels.EnergyPanel","render",1).insertAfter(ON+PATCH+"StarsHudPatch.Postfix(this,$1);");
        String card=".cards.AbstractCard", popup=".screens.SingleCardViewPopup";
        method(card,"renderEnergy",1).insertBefore(ON+PATCH+"CardEnergyCirclePatch$Patch.Prefix(this,$1);");
        method(popup,"renderCost",1).insertBefore(ON+PATCH+"CardEnergyCirclePatch$PopupPatch.Prefix(this,$1);");
        method(popup,"render",1).insertBefore(ON+PATCH+"CardPopupOrbPatch.Prefix(this);");
        method(popup,"render",1).insertAfter(ON+PATCH+"CardPopupOrbPatch.Postfix(this);");
        // Keep the game's Chinese renderer. The Workshop color overrides invoke private
        // methods reflectively, which the C backend does not support.
    }

    public static void main(String[] args) throws Exception {
        var link=new LinkRegent();
        link.framework();
        link.content();
        link.cards(args[1]);
        link.combat();
        for (var c:link.changed.values()) c.writeFile(args[0]);
        System.out.println("Regent overlay classes: "+link.changed.size());
    }
}
