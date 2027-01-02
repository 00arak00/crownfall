package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

/** Tracks one active concentration spell or unfinished ritual per caster. */
public final class Crownfall5eConcentration
{
    private static final Map<MOB,Cast> ACTIVE=Collections.synchronizedMap(new WeakHashMap<MOB,Cast>());
    private static final ThreadLocal<Cast> INVOKING=new ThreadLocal<Cast>();
    static final int RITUAL_SECONDS=60;
    private static final long RITUAL_NANOS=TimeUnit.SECONDS.toNanos(RITUAL_SECONDS);

    private static final class Cast
    {
        final Crownfall5eSpellCatalog.Spell spell;
        final long deadline;
        final boolean extended;
        final WeakReference<MOB> caster;
        final List<String> ritualArgs;
        final WeakReference<Room> ritualRoom;
        final List<WeakReference<Ability>> effects=new ArrayList<WeakReference<Ability>>();
        boolean complete;
        boolean ended;

        Cast(final MOB mob, final Crownfall5eSpellCatalog.Spell spell, final List<String> ritualArgs, final long now, final int seconds)
        {
            this.caster=new WeakReference<MOB>(mob);
            this.spell=spell;
            this.extended=Crownfall5eMetamagic.extended(mob);
            this.ritualArgs=ritualArgs;
            ritualRoom=ritualArgs==null ? null : new WeakReference<Room>(mob.location());
            deadline=now+(ritualArgs==null ? TimeUnit.SECONDS.toNanos(seconds) : RITUAL_NANOS);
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
        return invokeTimed(caster,spell,spell.concentrationSeconds,nativeCast);
    }

    static boolean invokeTimed(final MOB caster, final Crownfall5eSpellCatalog.Spell spell, final int seconds,
                               final BooleanSupplier nativeCast)
    {
        final int duration=Crownfall5eMetamagic.extended(caster)?(int)Math.min(86400L,2L*seconds):seconds;
        final Cast cast=new Cast(caster,spell,null,System.nanoTime(),duration);
        return invoke(caster,cast,ACTIVE.put(caster,cast),nativeCast);
    }

    private static boolean invoke(final MOB caster, final Cast cast, final Cast previous,
                                  final BooleanSupplier nativeCast)
    {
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
        if(cast==null || !Crownfall5eArchfey2024.nativeId(cast.spell.id).equalsIgnoreCase(effect.ID())
            || cast.caster.get()!=effect.invoker()) return;
        synchronized(cast)
        {
            if(!cast.ended)
            {
                if(cast.extended)
                {
                    final int ticks=com.planet_ink.coffee_mud.core.CMath.s_int(effect.getStat("TICKDOWN"));
                    if(ticks>0 && ticks<Integer.MAX_VALUE)
                    {
                        final long tickMillis=Math.max(1,com.planet_ink.coffee_mud.core.CMProps.getTickMillis());
                        effect.setStat("TICKDOWN",Long.toString(Math.min(2L*ticks,86_400_000L/tickMillis)));
                    }
                }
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
        if(cast.ritualArgs!=null)
        {
            if(canConcentrate(caster) && !caster.isInCombat() && !Crownfall5eInitiative.enrolled(caster) && caster.location()!=null
                && caster.location()==cast.ritualRoom.get()) return true;
            if(end(caster,cast)) caster.tell("Your ritual was interrupted.");
            return false;
        }
        final boolean hasEffects;
        synchronized(cast)
        {
            if(cast.ended) return false;
            cast.effects.removeIf(effect->!attached(effect.get()));
            hasEffects=!cast.complete || !cast.effects.isEmpty();
        }
        if(!canConcentrate(caster))
        {
            if(end(caster,cast)) caster.tell("Your concentration ends because you are incapacitated.");
            return false;
        }
        if(hasEffects && System.nanoTime()-cast.deadline<0)
            return true;
        end(caster,cast);
        return false;
    }

    private static boolean canConcentrate(final MOB caster)
    {
        return !Crownfall5eConditions.incapacitated(caster) && !Crownfall5eActiveFeatures.isRaging(caster);
    }

    public static boolean isCastingRitual(final MOB caster)
    {
        final Cast cast=ACTIVE.get(caster);
        return cast!=null && cast.ritualArgs!=null && refresh(caster,cast);
    }

    public static void interruptRitual(final MOB caster)
    {
        final Cast cast=ACTIVE.get(caster);
        if(cast!=null && cast.ritualArgs!=null && end(caster,cast))
            caster.tell("Your ritual was interrupted.");
    }

    static boolean canCastRitual(final MOB caster, final Crownfall5eSpellCatalog.Spell spell)
    {
        if(spell==null || !spell.ritual || !Crownfall5eDruid2024.canCastShaped(caster,spell)
            || Crownfall5eWizard2024.armorBlocksSpells(caster)) return false;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(caster);
        if(record.characterClass==null) return false;
        if(Crownfall5eWildHeart2024.ritual(caster,spell.id)) return true;
        if(record.characterClass==Crownfall5eCombat.CoreClass.WARLOCK && Crownfall5eInvocations.tomeGrants(caster,spell.id)) return true;
        if(!spell.availableTo(record.characterClass.name())) return false;
        final String className=record.characterClass.name();
        if(record.characterClass==Crownfall5eCombat.CoreClass.WIZARD && Crownfall5eWizardSpellbook.knows(caster,spell.id))
            return true;
        if(Crownfall5ePreparedSpells.isPreparedCaster(className))
            return Crownfall5ePreparedSpells.isPrepared(caster,spell.id);
        return Crownfall5eKnownSpells.isKnownCaster(className) && Crownfall5eKnownSpells.knows(caster,spell.id);
    }

    private static Ability nativeAbility(final MOB caster, final String id)
    {
        if(Crownfall5eWildHeart2024.ritual(caster,id)) return Crownfall5eWildHeart2024.ritualAbility(caster,id);
        for(final Enumeration<Ability> abilities=caster.allAbilities();abilities.hasMoreElements();)
        {
            final Ability ability=abilities.nextElement();
            if(ability.ID().equalsIgnoreCase(id) && Crownfall5eSpellcasting.isSpellAbility(ability)) return ability;
        }
        if(Crownfall5eWizard2024.level(caster)>0 && Crownfall5eWizardSpellbook.knows(caster,id))
        {
            final Ability ability=com.planet_ink.coffee_mud.core.CMClass.getAbility(id);
            if(ability!=null) ability.setProficiency(100);
            return ability;
        }
        return Crownfall5eInvocations.tomeAbility(caster,id);
    }

    public static String startRitual(final MOB caster, final String id, final List<String> args)
    {
        return startRitual(caster,id,args,System.nanoTime());
    }

    static String startRitual(final MOB caster, final String id, final List<String> args, final long now)
    {
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(id);
        if(Crownfall5eWizard2024.armorBlocksSpells(caster)) return "Remove armor or your shield before casting a Wizard ritual.";
        if(!canCastRitual(caster,spell))
            return "Choose a mapped ritual from your prepared list, spellbook, or class features.";
        if(!Crownfall5eSpellThief.allowCasting(caster,spell.id)) return "You cannot begin that ritual.";
        if(Crownfall5eWildHeart2024.ritual(caster,spell.id))
        {
            final String problem=com.planet_ink.coffee_mud.Abilities.Spells.Crownfall5eWildRitual.validate(caster,spell.id,args);
            if(problem!=null) return problem;
        }
        if(nativeAbility(caster,spell.id)==null)
            return "You must also know the mapped CoffeeMud ability "+spell.id+".";
        if(!canConcentrate(caster) || caster.isInCombat() || Crownfall5eInitiative.enrolled(caster) || caster.location()==null)
            return "Start your ritual while able to concentrate and outside combat.";
        final Cast previous;
        synchronized(ACTIVE)
        {
            previous=ACTIVE.get(caster);
            if(previous!=null && previous.ritualArgs!=null) return "You are already casting a ritual.";
            ACTIVE.put(caster,new Cast(caster,spell,new ArrayList<String>(args),now,0));
        }
        endEffects(previous);
        Crownfall5eRest.interrupt(caster,"starting a ritual");
        Crownfall5eWarlock2024.interrupt(caster);
        Crownfall5eWizardTranscription.interrupt(caster);
        return "You began casting "+spell.name+" as a ritual. Remain here and concentrate for one minute.";
    }

    public static void tick(final MOB caster)
    {
        tick(caster,System.nanoTime());
    }

    static void tick(final MOB caster, final long now)
    {
        final Cast cast=ACTIVE.get(caster);
        if(!refresh(caster,cast) || cast.ritualArgs==null || now-cast.deadline<0) return;
        final Ability ability=nativeAbility(caster,cast.spell.id);
        if(ability==null || !canCastRitual(caster,cast.spell))
        {
            interruptRitual(caster);
            return;
        }
        final BooleanSupplier ritual=()->Crownfall5eSpellThief.invoke(caster,cast.spell,cast.spell.level,ability,
            ()->ability.invoke(caster,cast.ritualArgs,null,false,0));
        final boolean success;
        if(cast.spell.concentrationSeconds>0)
        {
            final Cast effect=new Cast(caster,cast.spell,null,System.nanoTime(),cast.spell.concentrationSeconds);
            if(!ACTIVE.replace(caster,cast,effect)) return;
            success=invoke(caster,effect,cast,ritual);
        }
        else
        {
            if(!end(caster,cast)) return;
            success=ritual.getAsBoolean();
        }
        if(success && Crownfall5eWildHeart2024.SPEAK.equals(cast.spell.id) && Crownfall5eWildHeart2024.ritual(caster,cast.spell.id))
        {
            final Ability effect=caster.fetchEffect(cast.spell.id);
            if(effect!=null)
            {
                final long tick=com.planet_ink.coffee_mud.core.CMProps.getTickMillis();
                effect.setStat("TICKDOWN",Long.toString((600000L+tick-1)/tick));
            }
        }
        caster.tell(success ? "You completed the ritual without spending a spell slot." : "The ritual failed to invoke.");
    }

    public static String status(final MOB caster)
    {
        final Cast cast=ACTIVE.get(caster);
        if(!refresh(caster,cast)) return "You are not concentrating.";
        if(cast.ritualArgs!=null)
            return "You are casting "+cast.spell.name+" as a ritual. "+
                Math.max(0L,TimeUnit.NANOSECONDS.toSeconds(cast.deadline-System.nanoTime()))+" seconds remaining.";
        return "You are concentrating on "+cast.spell.name+".";
    }

    public static void onDamage(final MOB caster, final int damage)
    {
        if(damage<=0) return;
        Crownfall5eWarlock2024.interrupt(caster);
        final Cast cast=ACTIVE.get(caster);
        if(!refresh(caster,cast)) return;
        if(cast.spell.id.equals(Crownfall5eRanger2024.MARK) && Crownfall5eRanger2024.level(caster)>=13) return;
        final int dc=damageSaveDC(damage);
        final int total=Crownfall5eSpellcasting.rollSpellSaveWithModifiers(caster,Crownfall5eCombat.SavingThrow.CONSTITUTION,dc,cast.extended || Crownfall5eInvocations.eldritchMind(caster),false);
        if(total>=dc)
            caster.tell("Concentration maintained ("+total+" vs. DC "+dc+").");
        else if(end(caster,cast))
            caster.tell("Concentration on "+cast.spell.name+" ended ("+total+" vs. DC "+dc+").");
    }

    static void onIncapacitated(final MOB caster)
    {
        Crownfall5ePsiWarrior2024.endBulwark(caster);
        Crownfall5eShadowMonk2024.incapacitated(caster);
        Crownfall5eElements2024.incapacitated(caster);
        Crownfall5ePsiWarrior2024.endFlight(caster);
        Crownfall5eWarlock2024.interrupt(caster);
        if(isCastingRitual(caster))
        {
            interruptRitual(caster);
            return;
        }
        if(end(caster)) caster.tell("Your concentration ends because you are incapacitated.");
    }

    static void onRage(final MOB caster)
    {
        if(end(caster)) caster.tell("Rage ends your concentration.");
    }
}
