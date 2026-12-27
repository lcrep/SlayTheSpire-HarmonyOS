package sts2regent.cards;

import basemod.BaseMod;
import com.megacrit.cardcrawl.cards.AbstractCard;

public class CardRegistry {
    public static void register() {
        for (SpecCard.Spec var1 : CardSpecs.ALL) {
            BaseMod.addCard(new SpecCard(var1));
        }

        BaseMod.addCard(new SovereignBlade());
        BaseMod.addCard(new Tokens.Debris());
        BaseMod.addCard(new Tokens.MinionStrike());
        BaseMod.addCard(new Tokens.MinionDiveBomb());
        BaseMod.addCard(new Tokens.MinionSacrifice());
        BaseMod.addCard(new MoreCardsA.BeatIntoShape());
        BaseMod.addCard(new MoreCardsA.CrescentSpear());
        BaseMod.addCard(new MoreCardsA.HeavenlyDrill());
        BaseMod.addCard(new MoreCardsA.KinglyKick());
        BaseMod.addCard(new MoreCardsA.KinglyPunch());
        BaseMod.addCard(new MoreCardsA.KnockoutBlow());
        BaseMod.addCard(new MoreCardsA.MakeItSo());
        BaseMod.addCard(new MoreCardsA.Patter());
        BaseMod.addCard(new MoreCardsA.Terraforming());
        BaseMod.addCard(new MoreCardsA.CollisionCourse());
        BaseMod.addCard(new MoreCardsB.Arsenal());
        BaseMod.addCard(new MoreCardsB.BlackHole());
        BaseMod.addCard(new MoreCardsB.ChildOfTheStars());
        BaseMod.addCard(new MoreCardsB.Furnace());
        BaseMod.addCard(new MoreCardsB.Genesis());
        BaseMod.addCard(new MoreCardsB.MonarchsGaze());
        BaseMod.addCard(new MoreCardsB.NeutronAegis());
        BaseMod.addCard(new MoreCardsB.Orbit());
        BaseMod.addCard(new MoreCardsB.PaleBlueDot());
        BaseMod.addCard(new MoreCardsB.Parry());
        BaseMod.addCard(new MoreCardsB.PillarOfCreation());
        BaseMod.addCard(new MoreCardsB.Reflect());
        BaseMod.addCard(new MoreCardsB.Royalties());
        BaseMod.addCard(new MoreCardsB.SeekingEdge());
        BaseMod.addCard(new MoreCardsB.SpectrumShift());
        BaseMod.addCard(new MoreCardsB.SwordSage());
        BaseMod.addCard(new MoreCardsB.TheSealedThrone());
        BaseMod.addCard(new MoreCardsB.Tyranny());
        BaseMod.addCard(new MoreCardsB.VoidForm());
        BaseMod.addCard(new MoreCardsB.Bombardment());
        BaseMod.addCard(new MoreCardsB.IAmInvincible());
        BaseMod.addCard(new MoreCardsB.Monologue());
        BaseMod.addCard(new MoreCardsC.Begone());
        BaseMod.addCard(new MoreCardsC.Charge());
        BaseMod.addCard(new MoreCardsC.Guards());
        BaseMod.addCard(new MoreCardsC.CosmicIndifference());
        BaseMod.addCard(new MoreCardsC.CrashLanding());
        BaseMod.addCard(new MoreCardsC.DecisionsDecisions());
        BaseMod.addCard(new MoreCardsC.ForegoneConclusion());
        BaseMod.addCard(new MoreCardsC.Glimmer());
        BaseMod.addCard(new MoreCardsC.HeirloomHammer());
        BaseMod.addCard(new MoreCardsC.PhotonCut());
        BaseMod.addCard(new MoreCardsC.Quasar());
    }

    public static AbstractCard newVenerate() {
        for (SpecCard.Spec var1 : CardSpecs.ALL) {
            if ("Venerate".equals(var1.id)) {
                return new SpecCard(var1);
            }
        }

        return new SovereignBlade();
    }
}
