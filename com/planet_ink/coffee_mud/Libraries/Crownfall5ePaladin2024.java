package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Abilities.Paladin.Paladin_SummonMount;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Rideable;

public final class Crownfall5ePaladin2024
{
    static final String CLASS="Paladin", CHANNEL="Channel Divinity", SMITE="Paladins Smite", STEED="Faithful Steed";
    public static final String SMITE_SPELL="Spell_CrownfallDivineSmite", STEED_SPELL="Spell_CrownfallFindSteed";
    private static final Map<MOB,Fear> AFRAID=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Sense> SENSE=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,WeakReference<MOB>> STEEDS=Collections.synchronizedMap(new WeakHashMap<>());

    private static final class Fear
    {
        final WeakReference<MOB> source;
        final long expires=System.currentTimeMillis()+60_000L;
        Fear(final MOB source) { this.source=new WeakReference<>(source); }
    }

    private static final class Sense
    {
        final Set<String> reported=new HashSet<>();
        final long expires=System.currentTimeMillis()+600_000L;
    }

    enum Condition { POISONED, BLINDED, CHARMED, DEAFENED, FRIGHTENED, PARALYZED, STUNNED }
    private Crownfall5ePaladin2024() {}

    static int level(final MOB mob)
    {
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return r.characterClass==Crownfall5eCombat.CoreClass.PALADIN?r.level:0;
    }

    private static int charisma(final MOB mob) { return mob.charStats().getStat(CharStats.STAT_CHARISMA); }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "These features require a Paladin.";
        final StringBuilder text=new StringBuilder();
        for(final String pool:new String[]{CHANNEL,SMITE,STEED})
        {
            final int max=Crownfall5eResourceLedger2024.maximum(mob,CLASS,pool,level);
            if(max>0) text.append(pool).append(' ').append(Crownfall5eResourceLedger2024.current(mob,CLASS,pool,level))
                .append('/').append(max).append(". ");
        }
        return text.toString().trim();
    }

    static void rest(final MOB mob, final int level, final Crownfall5eResources2024.Rest rest)
    {
        for(final String pool:new String[]{CHANNEL,SMITE,STEED})
            Crownfall5eResourceLedger2024.rest(mob,CLASS,pool,level,rest);
    }

    public static String divineSense(final MOB mob)
    {
        final int level=level(mob);
        if(level<3) return "Divine Sense requires Paladin level 3.";
        if(Crownfall5eConditions.incapacitated(mob)) return "You are incapacitated.";
        synchronized(mob)
        {
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                if(!Crownfall5eResourceLedger2024.spend(mob,CLASS,CHANNEL,level,1)) return "No Channel Divinity uses remain.";
                SENSE.put(mob,new Sense());
                Crownfall5eClassSpell.spendBonus(mob,use);
                senseTick(mob);
                return "Divine Sense is active for up to 10 minutes.";
            }
        }
    }

    private static String creatureType(final MOB creature)
    {
        if(CMLib.flags().isUndead(creature)) return "Undead";
        if(Crownfall5eDivineSmite.isFiend(creature)) return "Fiend";
        final String race=creature.charStats().getMyRace().racialCategory();
        if("Celestial".equalsIgnoreCase(race) || "Angel".equalsIgnoreCase(race)) return "Celestial";
        return null;
    }

    static void senseTick(final MOB mob)
    {
        final Sense sense=SENSE.get(mob);
        if(sense==null) return;
        if(sense.expires<=System.currentTimeMillis() || Crownfall5eConditions.incapacitated(mob))
        {
            SENSE.remove(mob,sense);
            return;
        }
        final Room room=mob.location();
        if(room==null) return;
        final Set<String> here=new HashSet<>();
        for(int i=0;i<room.numInhabitants();i++)
        {
            final MOB other=room.fetchInhabitant(i);
            if(other==null || other==mob || other.amDead()) continue;
            final int range=Crownfall5eMobTopple2024.range(mob,other);
            final String type=range>12?null:creatureType(other);
            if(type!=null) here.add("Divine Sense locates "+other.name()+" ("+type+").");
        }
        if(room.fetchEffect("Prayer_ConsecrateLand")!=null)
            here.add("Divine Sense detects a consecrated place here.");
        synchronized(sense)
        {
            for(final String notice:here)
                if(!sense.reported.contains(notice)) mob.tell(notice);
            sense.reported.retainAll(here);
            sense.reported.addAll(here);
        }
    }

    public static String abjure(final MOB mob, final List<String> names)
    {
        final int level=level(mob), cha=charisma(mob);
        if(level<9) return "Abjure Foes requires Paladin level 9.";
        if(Crownfall5eConditions.incapacitated(mob)) return "You are incapacitated.";
        if(names.isEmpty() || names.size()>Math.max(1,Crownfall5eCombat.abilityModifier(cha)) || mob.location()==null)
            return "Choose from one up to your Charisma modifier in foes, separated with +.";
        final Set<MOB> foes=new java.util.LinkedHashSet<>();
        for(final String name:names)
        {
            final MOB foe=mob.location().fetchInhabitant(name.trim());
            if(!Crownfall5eSpellcasting.inSpellRange(mob,foe,12) || !CMLib.flags().canBeSeenBy(foe,mob) || !mob.mayIFight(foe))
                return "Choose visible foes in range.";
            foes.add(foe);
        }
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.MAGIC,true))
        {
            if(use==null) return null;
            if(!Crownfall5eResourceLedger2024.spend(mob,CLASS,CHANNEL,level,1)) return "No Channel Divinity uses remain.";
            use.spend();
            final int dc=Crownfall5eSpellcasting.spellSaveDC(CLASS,level,cha);
            int frightened=0;
            for(final MOB foe:foes)
            {
                if(Crownfall5eBerserker2024.immuneToFear(foe)
                || Crownfall5eSpellcasting.rollSpellSave(foe,Crownfall5eCombat.SavingThrow.WISDOM,dc,true)>=dc) continue;
                AFRAID.put(foe,new Fear(mob));
                foe.tell("You are Frightened by Abjure Foes.");
                frightened++;
            }
            return "Abjure Foes frightens "+frightened+" of "+foes.size()+" targets (Wisdom DC "+dc+").";
        }
    }

    private static Fear fear(final MOB target)
    {
        final Fear fear=AFRAID.get(target);
        if(fear==null || fear.expires>System.currentTimeMillis()) return fear;
        AFRAID.remove(target,fear);
        return null;
    }

    static boolean abjured(final MOB target)
    {
        return fear(target)!=null && !Crownfall5eAuraOfProtection.fearImmunity(target);
    }

    public static boolean seesFearSource(final MOB target)
    {
        final Fear fear=fear(target);
        final MOB source=fear==null?null:fear.source.get();
        return source!=null && source.location()==target.location() && !Crownfall5eAuraOfProtection.fearImmunity(target)
            && CMLib.flags().canBeSeenBy(source,target);
    }

    static boolean cannotApproach(final MOB target, final MOB opponent)
    {
        final Fear fear=fear(target);
        return fear!=null && fear.source.get()==opponent && abjured(target);
    }

    static void damaged(final MOB target) { AFRAID.remove(target); }

    static boolean canTouch(final MOB source, final MOB target)
    {
        return target!=null && !target.amDead() && !target.amDestroyed() && source.location()!=null
            && source.location()==target.location() && (source==target || Crownfall5eMobTopple2024.range(source,target)<=0);
    }

    public static String restorativeHands(final MOB paladin, final MOB target, final int heal, final List<String> options)
    {
        final int level=level(paladin);
        if(level<1) return "Lay on Hands requires a Paladin.";
        if(!canTouch(paladin,target)) return "Lay on Hands requires a creature you can touch.";
        if(Crownfall5eConditions.incapacitated(paladin)) return "You are incapacitated.";
        final EnumSet<Condition> conditions=EnumSet.noneOf(Condition.class);
        try
        {
            for(final String option:options) conditions.add(Condition.valueOf(option.toUpperCase(Locale.ROOT)));
        }
        catch(final IllegalArgumentException invalid)
        {
            return "Choose POISONED, BLINDED, CHARMED, DEAFENED, FRIGHTENED, PARALYZED, or STUNNED.";
        }
        if(level<14 && (conditions.size()!=1 || !conditions.contains(Condition.POISONED)))
            return "Restoring Touch requires Paladin level 14. Lay on Hands can remove Poisoned at level 1.";
        if(heal<0 || heal>Math.max(0,target.maxState().getHitPoints()-target.curState().getHitPoints()))
            return "Choose a healing amount from zero up to the target's missing HP.";
        synchronized(paladin)
        {
            final List<Ability> remove=new ArrayList<>();
            final EnumSet<Condition> available=EnumSet.noneOf(Condition.class);
            for(final Condition condition:conditions)
            {
                if(condition==Condition.FRIGHTENED && (fear(target)!=null || Crownfall5eBerserker2024.frightened(target))) available.add(condition);
                final Crownfall5eMartialConditions.Kind kind=martial(condition);
                if(kind!=null && Crownfall5eMartialConditions.active(target,kind)) available.add(condition);
                for(final Enumeration<Ability> e=target.effects();e.hasMoreElements();)
                {
                    final Ability ability=e.nextElement();
                    if(ability!=null && ability.canBeUninvoked() && matches(ability,condition))
                    {
                        available.add(condition);
                        if(!remove.contains(ability)) remove.add(ability);
                    }
                }
            }
            if(!available.containsAll(conditions) || conditions.isEmpty())
                return "The target does not have every selected removable condition.";
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(paladin,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(paladin,use)) return null;
                final int cost=heal+5*conditions.size();
                if(!Crownfall5eFeatureData.spend(paladin,CLASS,level,charisma(paladin),"Lay on Hands",cost))
                    return "The Lay on Hands pool cannot pay "+cost+" points.";
                for(final Condition condition:conditions)
                {
                    if(condition==Condition.FRIGHTENED)
            {
                AFRAID.remove(target);
                Crownfall5eBerserker2024.clearFear(target);
            }
                    final Crownfall5eMartialConditions.Kind kind=martial(condition);
                    if(kind!=null) Crownfall5eMartialConditions.clear(target,kind);
                }
                for(final Ability ability:remove) ability.unInvoke();
                if(heal>0) Crownfall5eConditions.heal(target,heal);
                Crownfall5eClassSpell.spendBonus(paladin,use);
                return "Lay on Hands spends "+cost+" points to remove "+conditions+" and restore "+heal+" HP.";
            }
        }
    }

    private static Crownfall5eMartialConditions.Kind martial(final Condition condition)
    {
        switch(condition)
        {
        case BLINDED: return Crownfall5eMartialConditions.Kind.BLINDED;
        case STUNNED: return Crownfall5eMartialConditions.Kind.STUNNED;
        case POISONED: return Crownfall5eMartialConditions.Kind.POISONED;
        default: return null;
        }
    }

    private static boolean matches(final Ability effect, final Condition condition)
    {
        final String id=effect.ID().toUpperCase(Locale.ROOT);
        switch(condition)
        {
        case POISONED: return (effect.classificationCode()&Ability.ALL_ACODES)==Ability.ACODE_POISON;
        case CHARMED: return (effect.flags()&Ability.FLAG_CHARMING)!=0;
        case FRIGHTENED: return (effect.flags()&Ability.FLAG_FEARING)!=0;
        case PARALYZED: return (effect.flags()&Ability.FLAG_PARALYZING)!=0;
        case BLINDED: return id.endsWith("_BLINDNESS") || id.equals("PRAYER_MASSBLINDNESS");
        case DEAFENED: return id.endsWith("_DEAFNESS") || id.equals("PRAYER_MASSDEAFNESS");
        case STUNNED: return id.equals("SKILL_STUN") || id.equals("FIGHTER_STUN");
        default: return false;
        }
    }

    public static String findSteed(final MOB mob, final int slot)
    {
        final int level=level(mob);
        if(level<5) return "Faithful Steed requires Paladin level 5.";
        if(slot!=0 && (slot<2 || slot>5)) return "Find Steed requires FREE or a level 2 to 5 slot.";
        if(!Crownfall5eClassSpell.canCast(mob) || mob.location()==null) return null;
        synchronized(mob)
        {
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.MAGIC,true))
            {
                if(use==null) return null;
                final Crownfall5eSpellSlots.CastResult result=Crownfall5eClassSpell.resolve(mob,CLASS,level,slot,STEED,
                    ()->summon(mob,Math.max(2,slot)));
                if(Crownfall5eClassSpell.occurred(result))
                {
                    use.spend();
                    Crownfall5eRest.cast(mob,null);
                }
                return Crownfall5eClassSpell.feedback(result,slot,"Find Steed");
            }
        }
    }

    private static boolean summon(final MOB mob, final int slot)
    {
        final Room room=mob.location();
        final Ability builder=CMClass.getAbility("Paladin_SummonMount");
        if(room==null || !(builder instanceof Paladin_SummonMount)) return false;
        final CMMsg message=CMClass.getMsg(mob,null,null,CMMsg.MSG_OK_VISUAL,"<S-NAME> call(s) forth an otherworldly steed.");
        if(!room.okMessage(mob,message)) return false;
        final MOB mount=((Paladin_SummonMount)builder).determineMonster(mob,slot);
        mount.baseState().setHitPoints(5+10*slot);
        mount.basePhyStats().setRejuv(com.planet_ink.coffee_mud.Common.interfaces.PhyStats.NO_REJUV);
        mount.setSavable(false);
        if(mount instanceof Rideable) ((Rideable)mount).setRiderCapacity(1);
        mount.recoverMaxState();
        mount.resetToMaxState();
        final WeakReference<MOB> oldRef=STEEDS.put(mob,new WeakReference<>(mount));
        final MOB old=oldRef==null?null:oldRef.get();
        if(old!=null && !old.amDestroyed()) old.destroy();
        mount.bringToLife(room,true);
        CMLib.commands().postFollow(mount,mob,true);
        room.send(mob,message);
        mob.tell("Your otherworldly steed arrives with "+mount.maxState().getHitPoints()+" maximum HP.");
        return true;
    }
}
