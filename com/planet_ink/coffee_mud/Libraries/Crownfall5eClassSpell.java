package com.planet_ink.coffee_mud.Libraries;

import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellSlots.CastResult;

/** Shared action and resource handling for spells granted by a class feature. */
final class Crownfall5eClassSpell
{
    private Crownfall5eClassSpell() {}

    static boolean bonusAvailable(final MOB mob, final Crownfall5eInitiative.Use use)
    {
        if(use==null) return false;
        if(use.managed() || Crownfall5eActiveFeatures.timing(mob).bonusAvailable(Crownfall5eActiveFeatures.round())) return true;
        mob.tell("You already used your bonus action this window.");
        return false;
    }

    static void spendBonus(final MOB mob, final Crownfall5eInitiative.Use use)
    {
        if(!use.managed()) Crownfall5eActiveFeatures.timing(mob).spendBonus(Crownfall5eActiveFeatures.round());
        use.spend();
    }

    static boolean canCast(final MOB mob)
    {
        if(!Crownfall5eInitiative.allowAction(mob) || Crownfall5eConditions.incapacitated(mob)) return false;
        if(Crownfall5eConcentration.isCastingRitual(mob))
        {
            mob.tell("Finish or cancel your ritual before casting another spell.");
            return false;
        }
        return true;
    }

    static CastResult resolve(final MOB mob, final String cls, final int level, final int slot,
                              final String freePool, final BooleanSupplier invoke)
    {
        if(slot>0) return Crownfall5eSpellSlots.castWithSlot(mob,cls,level,slot,invoke);
        if(Crownfall5eResourceLedger2024.current(mob,cls,freePool,level)<1) return CastResult.NO_SLOT;
        if(!invoke.getAsBoolean()) return CastResult.INVOKE_FAILED;
        return Crownfall5eResourceLedger2024.spend(mob,cls,freePool,level,1)?CastResult.CAST:CastResult.SPEND_FAILED;
    }

    static boolean occurred(final CastResult result)
    {
        return result==CastResult.CAST || result==CastResult.SPEND_FAILED;
    }

    static String feedback(final CastResult result, final int slot, final String spell)
    {
        switch(result)
        {
        case CAST: return slot==0 ? spell+" was cast without expending a spell slot." : "5e level "+slot+" spell slot expended.";
        case TURN_LIMIT: return "You can expend only one spell slot to cast a spell per turn.";
        case NOT_YOUR_TURN: return "Wait for your Crownfall turn.";
        case NO_SLOT: return slot==0 ? "You have no free "+spell+" uses remaining until a long rest." : "You have no available level "+slot+" spell slot.";
        case SPEND_FAILED: return spell+" was cast, but its cost could not be recorded.";
        default: return spell+" did not take effect.";
        }
    }
}
