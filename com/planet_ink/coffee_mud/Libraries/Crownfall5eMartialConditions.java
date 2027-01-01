package com.planet_ink.coffee_mud.Libraries;

import java.util.EnumMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/** Temporary Monk and Rogue combat conditions. Each boundary belongs to the creature named by the rule. */
public final class Crownfall5eMartialConditions
{
    enum Kind { STUNNED, STAGGERED, POISONED, DAZED, UNCONSCIOUS, BLINDED, RESTRAINED }
    private static final long MINUTE=60_000L;
    private static final Map<MOB,EnumMap<Kind,Effect>> EFFECTS=new WeakHashMap<>();

    private static final class Effect
    {
        final BooleanSupplier boundary;
        final long until, appliedTurn;
        final int repeatDC;
        final Consumer<MOB> failedSave;
        boolean grantsAdvantage=true;
        Effect(final BooleanSupplier boundary, final long until, final long appliedTurn, final int repeatDC, final Consumer<MOB> failedSave)
        {
            this.boundary=boundary;
            this.until=until;
            this.appliedTurn=appliedTurn;
            this.repeatDC=repeatDC;
            this.failedSave=failedSave;
        }
    }

    private Crownfall5eMartialConditions() {}

    private static synchronized Effect get(final MOB mob, final Kind kind)
    {
        final Map<Kind,Effect> conditions=EFFECTS.get(mob);
        return conditions==null ? null : conditions.get(kind);
    }

    private static synchronized void remove(final MOB mob, final Kind kind, final Effect effect)
    {
        final Map<Kind,Effect> conditions=EFFECTS.get(mob);
        if(conditions!=null)
        {
            conditions.remove(kind,effect);
            if(conditions.isEmpty()) EFFECTS.remove(mob);
        }
    }

    private static Effect current(final MOB mob, final Kind kind)
    {
        final Effect effect=get(mob,kind);
        if(effect==null) return null;
        if(System.currentTimeMillis()<effect.until && (effect.boundary==null || effect.boundary.getAsBoolean()))
            return effect;
        remove(mob,kind,effect);
        return null;
    }

    static boolean active(final MOB mob, final Kind kind) { return current(mob,kind)!=null; }

    static boolean dazedThisTurn(final MOB mob)
    {
        final Effect effect=current(mob,Kind.DAZED);
        return effect!=null && Crownfall5eInitiative.ownedTurn(mob)>effect.appliedTurn;
    }

    public static boolean incapacitated(final MOB mob)
    {
        return active(mob,Kind.STUNNED) || active(mob,Kind.UNCONSCIOUS);
    }

    static boolean unconscious(final MOB mob)
    {
        return active(mob,Kind.UNCONSCIOUS);
    }

    static boolean unseen(final MOB attacker, final MOB defender)
    {
        return (attacker.fetchEffect("Thief_Hide")!=null && !com.planet_ink.coffee_mud.core.CMLib.flags().canBeSeenBy(attacker,defender))
            || Crownfall5eFeyStep2024.obscures(defender,attacker) || active(defender,Kind.BLINDED);
    }

    static boolean attacksHaveDisadvantage(final MOB mob)
    {
        return active(mob,Kind.BLINDED) || poisoned(mob) || restrained(mob);
    }

    public static boolean poisoned(final MOB mob)
    {
        return active(mob,Kind.POISONED) || Crownfall5eMercy2024.poisoned(mob);
    }

    public static boolean restrained(final MOB mob) { return active(mob,Kind.RESTRAINED); }

    public static int speed(final MOB mob, final int feet)
    {
        if(incapacitated(mob) || restrained(mob)) return 0;
        final int walking=active(mob,Kind.STAGGERED) ? feet/2 : feet;
        return Crownfall5ePsiWarrior2024.flying(mob)?walking*2:walking;
    }

    static boolean grantsAttackAdvantage(final MOB mob)
    {
        final Effect staggered=current(mob,Kind.STAGGERED);
        if(staggered!=null)
        {
            synchronized(staggered)
            {
                if(staggered.grantsAdvantage)
                {
                    staggered.grantsAdvantage=false;
                    return true;
                }
            }
        }
        return incapacitated(mob) || active(mob,Kind.BLINDED) || restrained(mob);
    }

    static void apply(final MOB target, final Kind kind, final BooleanSupplier boundary, final int repeatDC)
    {
        apply(target,kind,boundary,repeatDC,null);
    }

    static void apply(final MOB target, final Kind kind, final BooleanSupplier boundary, final int repeatDC,
                      final Consumer<MOB> failedSave)
    {
        if(Crownfall5eCharacterData.findByName(target,"CROWNFALL5E_IMMUNE:"+kind.name())!=null) return;
        final long until=boundary==null ? System.currentTimeMillis()+MINUTE : Long.MAX_VALUE;
        final Effect effect=new Effect(boundary,until,Crownfall5eInitiative.encounterTurn(target),repeatDC,failedSave);
        synchronized(Crownfall5eMartialConditions.class)
        {
            EFFECTS.computeIfAbsent(target,key->new EnumMap<>(Kind.class)).put(kind,effect);
        }
        if(incapacitated(target))
        {
            Crownfall5eConcentration.onIncapacitated(target);
            Crownfall5eRest.interrupt(target,"incapacitation");
            Crownfall5eMonk2024.endDefense(target);
        }
    }

    static void damaged(final MOB target)
    {
        clear(target,Kind.UNCONSCIOUS);
        Crownfall5ePaladin2024.damaged(target);
        Crownfall5eCleric2024.damaged(target);
    }

    static void clear(final MOB target, final Kind kind) { remove(target,kind,get(target,kind)); }

    static boolean endPoison(final MOB target)
    {
        final boolean mercy=Crownfall5eMercy2024.endPoison(target);
        final Effect effect=current(target,Kind.POISONED);
        if(effect!=null) remove(target,Kind.POISONED,effect);
        return mercy || effect!=null;
    }

    static void endTurn(final MOB mob)
    {
        Crownfall5eMonk2024.restore(mob);
        Crownfall5eRanger2024.updateVeil(mob);
        repeatSave(mob,Kind.POISONED);
        repeatSave(mob,Kind.UNCONSCIOUS);
    }

    private static void repeatSave(final MOB mob, final Kind kind)
    {
        final Effect effect=current(mob,kind);
        if(effect==null || effect.repeatDC<=0 || mob.amDead() || mob.amDestroyed()) return;
        if(Crownfall5eSpellcasting.rollSpellSave(mob,Crownfall5eCombat.SavingThrow.CONSTITUTION,effect.repeatDC)>=effect.repeatDC)
        {
            remove(mob,kind,effect);
            mob.tell("You shake off "+kind.name().toLowerCase(java.util.Locale.ROOT)+".");
        }
        else if(effect.failedSave!=null) effect.failedSave.accept(mob);
    }

    static void tick(final MOB mob, final long owned)
    {
        if(mob.amDead() || mob.amDestroyed())
        {
            synchronized(Crownfall5eMartialConditions.class) { EFFECTS.remove(mob); }
            return;
        }
        if(owned==0) endTurn(mob);
        if(Crownfall5eConditions.incapacitated(mob)) Crownfall5eMonk2024.endDefense(mob);
    }
}
