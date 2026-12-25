package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

/** Tracks the native MOB effects created by one mapped concentration cast per caster. */
public final class Crownfall5eConcentration
{
    private static final Map<MOB,Cast> ACTIVE=Collections.synchronizedMap(new WeakHashMap<MOB,Cast>());
    private static final ThreadLocal<Cast> INVOKING=new ThreadLocal<Cast>();

    private static final class Cast
    {
        final Crownfall5eSpellCatalog.Spell spell;
        final long deadline;
        final WeakReference<MOB> caster;
        final List<WeakReference<Ability>> effects=new ArrayList<WeakReference<Ability>>();
        boolean complete;
        boolean ended;

        Cast(final MOB mob, final Crownfall5eSpellCatalog.Spell spell)
        {
            this.caster=new WeakReference<MOB>(mob);
            this.spell=spell;
            deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(spell.concentrationSeconds);
        }
    }

    private Crownfall5eConcentration() {}

    public static int damageSaveDC(final int damage)
    {
        return Math.min(30,Math.max(10,damage/2));
    }

    public static boolean invoke(final MOB caster, final Crownfall5eSpellCatalog.Spell spell,
                                 final BooleanSupplier nativeCast)
    {
        if(spell==null || spell.concentrationSeconds==0) return nativeCast.getAsBoolean();
        final Cast cast=new Cast(caster,spell);
        final Cast previous=ACTIVE.put(caster,cast);
        final Cast outer=INVOKING.get();
        boolean invoked=false;
        try
        {
            endEffects(previous);
            INVOKING.set(cast);
            invoked=nativeCast.getAsBoolean();
            return invoked;
        }
        finally
        {
            if(outer==null) INVOKING.remove();
            else INVOKING.set(outer);
            synchronized(cast) { cast.complete=true; }
            if(invoked) refresh(caster,cast);
            else end(caster,cast);
        }
    }

    /** Called only after the native effect has actually been attached. */
    public static void effectAttached(final Ability effect)
    {
        final Cast cast=INVOKING.get();
        if(cast==null || !cast.spell.id.equalsIgnoreCase(effect.ID())
            || cast.caster.get()!=effect.invoker()) return;
        synchronized(cast)
        {
            if(!cast.ended)
            {
                cast.effects.add(new WeakReference<Ability>(effect));
                return;
            }
        }
        removeEffect(effect);
    }

    private static boolean attached(final Ability effect)
    {
        if(effect==null) return false;
        final Physical target=effect.affecting();
        return target!=null && target.fetchEffect(effect.ID())==effect;
    }

    private static void removeEffect(final Ability effect)
    {
        if(attached(effect)) effect.unInvoke();
    }

    private static void endEffects(final Cast cast)
    {
        if(cast==null) return;
        final List<WeakReference<Ability>> effects;
        synchronized(cast)
        {
            cast.ended=true;
            effects=new ArrayList<WeakReference<Ability>>(cast.effects);
            cast.effects.clear();
        }
        for(final WeakReference<Ability> effect:effects) removeEffect(effect.get());
    }

    private static boolean end(final MOB caster, final Cast cast)
    {
        if(cast==null || !ACTIVE.remove(caster,cast)) return false;
        endEffects(cast);
        return true;
    }

    public static boolean end(final MOB caster)
    {
        return end(caster,ACTIVE.get(caster));
    }

    public static void refresh(final MOB caster)
    {
        refresh(caster,ACTIVE.get(caster));
    }

    private static boolean refresh(final MOB caster, final Cast cast)
    {
        if(cast==null) return false;
        final boolean hasEffects;
        synchronized(cast)
        {
            if(cast.ended) return false;
            cast.effects.removeIf(effect->!attached(effect.get()));
            hasEffects=!cast.complete || !cast.effects.isEmpty();
        }
        if(hasEffects && !caster.amDead() && !caster.amDestroyed()
            && (caster.phyStats().disposition()&PhyStats.IS_SLEEPING)==0
            && (caster.phyStats().sensesMask()&PhyStats.CAN_NOT_MOVE)==0
            && System.nanoTime()-cast.deadline<0)
            return true;
        end(caster,cast);
        return false;
    }

    public static String status(final MOB caster)
    {
        final Cast cast=ACTIVE.get(caster);
        return refresh(caster,cast) ? "You are concentrating on "+cast.spell.name+"." : "You are not concentrating.";
    }

    public static void onDamage(final MOB caster, final int damage)
    {
        final Cast cast=ACTIVE.get(caster);
        if(damage<=0 || !refresh(caster,cast)) return;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(caster);
        final boolean proficient=record.characterClass!=null && Crownfall5eCombat.classSavingThrowProficient(
            record.characterClass.name(),Crownfall5eCombat.SavingThrow.CONSTITUTION);
        final int bonus=Crownfall5eCombat.savingThrowBonus(caster.charStats().getStat(CharStats.STAT_CONSTITUTION),
            record.level,proficient)+Crownfall5eAuraOfProtection.bonusFor(caster);
        final int total=CMLib.dice().roll(1,20,0)+bonus;
        final int dc=damageSaveDC(damage);
        if(total>=dc)
            caster.tell("Concentration maintained ("+total+" vs. DC "+dc+").");
        else if(end(caster,cast))
            caster.tell("Concentration on "+cast.spell.name+" ended ("+total+" vs. DC "+dc+").");
    }
}
