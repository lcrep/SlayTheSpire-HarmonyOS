package sts2regent.relics;

import basemod.BaseMod;
import sts2regent.character.RegentCharacter;

public class RelicRegistry {
    public static void register() {
        BaseMod.addRelicToCustomPool(new DivineRight(), RegentCharacter.Meta.CARD_COLOR);
        BaseMod.addRelicToCustomPool(new FencingManual(), RegentCharacter.Meta.CARD_COLOR);
        BaseMod.addRelicToCustomPool(new GalacticDust(), RegentCharacter.Meta.CARD_COLOR);
        BaseMod.addRelicToCustomPool(new LunarPastry(), RegentCharacter.Meta.CARD_COLOR);
        BaseMod.addRelicToCustomPool(new MiniRegent(), RegentCharacter.Meta.CARD_COLOR);
        BaseMod.addRelicToCustomPool(new OrangeDough(), RegentCharacter.Meta.CARD_COLOR);
        BaseMod.addRelicToCustomPool(new Regalite(), RegentCharacter.Meta.CARD_COLOR);
        BaseMod.addRelicToCustomPool(new VitruvianMinion(), RegentCharacter.Meta.CARD_COLOR);
        BaseMod.addRelicToCustomPool(new ArchaicTooth(), RegentCharacter.Meta.CARD_COLOR);
        BaseMod.addRelicToCustomPool(new DustyTome(), RegentCharacter.Meta.CARD_COLOR);
    }
}
