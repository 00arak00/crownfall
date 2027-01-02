package com.planet_ink.coffee_mud.Libraries;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** Per-cast protection and persisted eight-hour Spell Thief access and lockouts. */
public final class Crownfall5eSpellThief
{
    private static final String PREFIX="CROWNFALL2024_SPELL_THIEF:";
    private static final String READY=PREFIX+"READY", SPENT=PREFIX+"SPENT";
    private static final String PREPARED=PREFIX+"PREPARED:", LOCKED=PREFIX+"LOCKED:";
    private static final long DURATION=TimeUnit.HOURS.toMillis(8);
    private static final ThreadLocal<Cast> CURRENT=new ThreadLocal<>();

    private static final class Cast
    {
        final MOB caster;
        final Spell spell;
        final int level;
        final Ability ability;
        final Map<MOB,Boolean> protectedTargets=new IdentityHashMap<>();
        boolean vetoed;

        Cast(final MOB caster, final Spell spell, final int level, final Ability ability)
        {
            this.caster=caster;
            this.spell=spell;
            this.level=Math.max(spell.level,level);
            this.ability=ability;
        }
    }

    private Crownfall5eSpellThief() {}

    private static String key(final String prefix, final String id) { return prefix+id+":"; }

    private static long expiration(final Tattoo tag)
    {
        if(tag==null) return 0;
        final String value=tag.getTattooName();
        try { return Long.parseLong(value.substring(value.lastIndexOf(':')+1)); }
        catch(final NumberFormatException invalid) { return 0; }
    }

    static boolean active(final long until, final long now) { return until>now; }

    private static void remember(final MOB mob, final String prefix, final String id, final long until)
    {
        final String key=key(prefix,id);
        final Tattoo old=Crownfall5eCharacterData.findByName(mob,key);
        if(expiration(old)>=until) return;
        if(old!=null) mob.delTattoo(old.getTattooName());
        mob.addTattoo(key+until);
    }

    private static boolean present(final MOB mob, final String prefix, final String id)
    {
        return active(expiration(Crownfall5eCharacterData.findByName(mob,key(prefix,id))),System.currentTimeMillis());
    }

    public static boolean prepared(final MOB mob, final Spell spell)
    {
        return spell!=null && Crownfall5eArcaneTrickster2024.level(mob)>=17 && present(mob,PREPARED,spell.id);
    }

    public static boolean allowCasting(final MOB mob, final String spellId)
    {
        if(!present(mob,LOCKED,spellId)) return true;
        final Spell spell=Crownfall5eSpellCatalog.find(spellId);
        mob.tell("Spell Thief prevents you from casting "+(spell==null?spellId:spell.name)+" for eight hours after the theft.");
        return false;
    }

    public static boolean allowNativeCasting(final MOB caster, final Ability ability)
    {
        final Cast cast=CURRENT.get();
        return (cast!=null && cast.caster==caster && cast.ability==ability) || allowCasting(caster,ability.ID());
    }

    public static void onLongRest(final MOB mob) { mob.delTattoo(SPENT); }

    static String preparedSummary(final MOB mob)
    {
        final StringBuilder list=new StringBuilder();
        for(final Tattoo mark:Collections.list(mob.tattoos()))
        {
            final String text=mark.getTattooName();
            if(!text.startsWith(PREPARED) || !active(expiration(mark),System.currentTimeMillis())) continue;
            final Spell spell=Crownfall5eSpellCatalog.find(text.substring(PREPARED.length(),text.lastIndexOf(':')));
            if(spell!=null) list.append("\nSpell Thief temporarily prepares ").append(spell.name).append(" (").append(spell.id).append(").");
        }
        return list.toString();
    }

    public static String command(final MOB mob, final String option)
    {
        if(Crownfall5eArcaneTrickster2024.level(mob)<17) return "Spell Thief requires Arcane Trickster level 17.";
        if(option.equalsIgnoreCase("ON")) mob.addTattoo(READY);
        else if(option.equalsIgnoreCase("OFF")) mob.delTattoo(READY);
        else if(!option.isEmpty() && !option.equalsIgnoreCase("STATUS")) return "Use 5E SPELLTHIEF [ON|OFF|STATUS].";
        return "Spell Thief is "+(mob.findTattoo(READY)==null?"off":"readied")
            +(mob.findTattoo(SPENT)==null?".":" and needs a long rest.")+preparedSummary(mob);
    }

    public static boolean invoke(final MOB caster, final Spell spell, final int level,
                                 final Ability ability, final BooleanSupplier body)
    {
        if(!allowCasting(caster,spell.id)) return false;
        final Cast previous=CURRENT.get();
        final Cast cast=new Cast(caster,spell,level,ability);
        CURRENT.set(cast);
        try
        {
            return body.getAsBoolean() || cast.vetoed;
        }
        finally
        {
            if(previous==null) CURRENT.remove();
            else CURRENT.set(previous);
        }
    }

    public static boolean borrowedCasting(final MOB caster, final Ability ability)
    {
        final Cast cast=CURRENT.get();
        return cast!=null && cast.caster==caster && cast.ability==ability && prepared(caster,cast.spell);
    }

    /** Resolved spells call this after casting succeeds, before applying an individual target's effects. */
    public static boolean negates(final MOB caster, final MOB target)
    {
        final Cast cast=CURRENT.get();
        return cast!=null && cast.caster==caster && negates(cast,target);
    }

    /** Native targeted spells perform their per-target validation in the room before delivering their effects. */
    public static boolean allowCastMessage(final CMMsg msg, final Ability ability)
    {
        final Cast cast=CURRENT.get();
        final MOB caster=msg.source();
        final boolean mapped=cast!=null && cast.caster==caster && cast.ability==ability;
        if(!mapped && !allowCasting(caster,ability.ID())) return false;
        if(!(msg.target() instanceof MOB) || Crownfall5eSpellcasting.resolvesCombat(ability)
            || (msg.sourceMajor(CMMsg.MASK_ALWAYS) && !mapped)) return true;
        final MOB target=(MOB)msg.target();
        if(mapped)
        {
            if(!negates(cast,target)) return true;
            cast.vetoed=true;
            return false;
        }
        final Spell spell=Crownfall5eSpellCatalog.find(ability.ID());
        return spell==null || !react(caster,target,spell,spell.level);
    }

    static boolean negates(final MOB caster, final MOB target, final Spell spell, final int slot)
    {
        final Cast cast=CURRENT.get();
        if(cast!=null && cast.caster==caster && cast.spell==spell) return negates(cast,target);
        return react(caster,target,spell,Math.max(spell.level,slot));
    }

    private static boolean negates(final Cast cast, final MOB target)
    {
        final Boolean known=cast.protectedTargets.get(target);
        if(known!=null) return known.booleanValue();
        final boolean stopped=react(cast.caster,target,cast.spell,cast.level);
        cast.protectedTargets.put(target,Boolean.valueOf(stopped));
        return stopped;
    }

    static boolean canSteal(final int rogueLevel, final int spellLevel, final int castLevel)
    {
        final int[] slots=Crownfall5eSpellSlots.maximumSlots(Crownfall5eArcaneTrickster2024.CLASS,rogueLevel);
        return rogueLevel>=17 && spellLevel>=1 && castLevel>=spellLevel
            && castLevel<=slots.length && slots[castLevel-1]>0;
    }

    private static boolean react(final MOB caster, final MOB target, final Spell spell, final int castLevel)
    {
        if(target==caster || target==null || target.findTattoo(READY)==null || target.findTattoo(SPENT)!=null
            || target.location()==null || target.location()!=caster.location()
            || !CMLib.flags().isAliveAwakeMobile(target,true)) return false;
        final int level=Crownfall5eArcaneTrickster2024.level(target);
        if(level<17) return false;
        try(final Use use=Crownfall5eInitiative.reserve(target,Cost.REACTION,false))
        {
            if(use==null) return false;
            synchronized(target)
            {
                if(target.findTattoo(SPENT)!=null || !Crownfall5eAbjurer2024.reactionReady(target,use)) return false;
                Crownfall5eAbjurer2024.spendReaction(target,use);
            }
            final int dc=Crownfall5eSpellcasting.spellSaveDC(Crownfall5eArcaneTrickster2024.CLASS,level,
                target.charStats().getStat(CharStats.STAT_INTELLIGENCE));
            final int save=Crownfall5eSpellcasting.rollSpellSave(caster,SavingThrow.INTELLIGENCE,dc);
            if(save>=dc)
            {
                target.tell("Spell Thief: "+caster.name()+" succeeds on the Intelligence save against DC "+dc+".");
                return false;
            }
            target.tell("Spell Thief negates "+spell.name+" against you.");
            if(canSteal(level,spell.level,castLevel))
            {
                final long until=System.currentTimeMillis()+DURATION;
                synchronized(target)
                {
                    remember(target,PREPARED,spell.id,until);
                    target.addTattoo(SPENT);
                }
                synchronized(caster) { remember(caster,LOCKED,spell.id,until); }
                target.tell("You steal "+spell.name+" for eight hours. Use 5E CAST with a spell slot.");
                caster.tell(target.name()+" steals "+spell.name+". You cannot cast it for eight hours.");
            }
            return true;
        }
    }
}
