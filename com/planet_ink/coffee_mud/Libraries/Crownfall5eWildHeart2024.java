package com.planet_ink.coffee_mud.Libraries;

import java.util.*;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Abilities.Spells.Crownfall5eWildRitual;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Items.interfaces.*;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.*;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

public final class Crownfall5eWildHeart2024
{
    public static final String SPEAK="Chant_SpeakWithAnimals", BEAST="Spell_CrownfallBeastSense", NATURE="Spell_CrownfallCommuneNature";
    private static final String ASPECT="CROWNFALL2024_WILD_HEART_ASPECT:", NEXT="CROWNFALL2024_WILD_HEART_ASPECT_NEXT:";
    private enum Wild { BEAR, EAGLE, WOLF }
    private enum Power { FALCON, LION, RAM }
    private enum Aspect { OWL, PANTHER, SALMON }
    private static final Map<MOB,RageForm> RAGES=Collections.synchronizedMap(new WeakHashMap<>());

    static final class RageForm
    {
        final Wild wild;
        final Power power;
        volatile boolean flying;
        volatile boolean ramEnabled=true;

        RageForm(final Wild wild, final Power power) { this.wild=wild; this.power=power; }
    }

    private Crownfall5eWildHeart2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null) || !"WILD_HEART".equals(Crownfall5eSubclasses.selected(mob))) return 0;
        final int level=Crownfall5eBarbarian2024.level(mob);
        return level>=3?level:0;
    }

    public static boolean ritual(final MOB mob, final String id)
    {
        final int level=level(mob);
        return level>=3 && (SPEAK.equals(id) || BEAST.equals(id) || (level>=10 && NATURE.equals(id)));
    }

    static Ability ritualAbility(final MOB mob, final String id)
    {
        if(!ritual(mob,id)) return null;
        if(!SPEAK.equals(id)) return Crownfall5eWildRitual.create(id);
        final Ability ability=CMClass.getAbility(id);
        if(ability!=null) ability.setProficiency(100);
        return ability;
    }

    public static String rage(final MOB mob, final List<String> args)
    {
        final int level=level(mob);
        if(level==0) return status(mob);
        if(args.isEmpty() || args.size()>2) return "Choose RAGE <BEAR|EAGLE|WOLF> [FALCON|LION|RAM].";
        if(args.size()==2 && level<14) return "Power of the Wilds requires Wild Heart Barbarian level 14.";
        final RageForm form;
        try
        {
            form=new RageForm(Wild.valueOf(args.get(0).toUpperCase(Locale.ROOT)),
                level<14?null:args.size()==1?Power.FALCON:Power.valueOf(args.get(1).toUpperCase(Locale.ROOT)));
        }
        catch(final IllegalArgumentException invalid) { return "Choose BEAR, EAGLE, or WOLF, and at level 14 FALCON, LION, or RAM."; }
        return Crownfall5eActiveFeatures.activateRage(mob,form);
    }

    static void beginRage(final MOB mob, final RageForm chosen)
    {
        final int level=level(mob);
        if(level==0) return;
        final RageForm form=chosen==null?new RageForm(Wild.BEAR,level>=14?Power.FALCON:null):chosen;
        RAGES.put(mob,form);
        mob.tell("Rage of the Wilds: "+form.wild+(form.power==null?".":" with "+form.power+"."));
        if(form.wild==Wild.EAGLE && Crownfall5eMovement.dashAndDisengage(mob))
            mob.tell("Eagle lets you Dash and Disengage as you enter Rage.");
        if(form.power==Power.FALCON) mob.recoverPhyStats();
    }

    static void endRage(final MOB mob)
    {
        final RageForm form=RAGES.remove(mob);
        if(form!=null && form.flying) mob.recoverPhyStats();
    }

    private static RageForm form(final MOB mob)
    {
        final RageForm form=RAGES.get(mob);
        return form!=null && Crownfall5eActiveFeatures.isRaging(mob)?form:null;
    }

    public static String eagle(final MOB mob)
    {
        final RageForm rage=form(mob);
        if(rage==null || rage.wild!=Wild.EAGLE) return "Dash and Disengage together with an active Eagle Rage.";
        if(!Crownfall5eInitiative.enrolled(mob)) return "Join initiative to use the Eagle movement allowance.";
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(mob,use) || !Crownfall5eMovement.dashAndDisengage(mob)) return null;
            Crownfall5eClassSpell.spendBonus(mob,use);
            return "Eagle lets you Dash and Disengage. "+Crownfall5eMovement.status(mob);
        }
    }

    static boolean bearType(final int type, final int code, final boolean force)
    {
        if(force || type==Weapon.TYPE_BURSTING || type==Weapon.TYPE_CORRUPTING || code==CMMsg.TYP_UNDEAD
            || Crownfall5eGreatOldOne2024.psychicDamage(type,code) || Crownfall5eCelestial2024.radiant(type,code)) return false;
        return type>=0 || code==CMMsg.TYP_FIRE || code==CMMsg.TYP_COLD || code==CMMsg.TYP_ACID
            || code==CMMsg.TYP_ELECTRIC || code==CMMsg.TYP_POISON || code==CMMsg.TYP_GAS || code==CMMsg.TYP_SONIC;
    }

    static boolean bearResistance(final MOB mob, final int type, final int code, final boolean force)
    {
        if(!bearType(type,code,force)) return false;
        final RageForm rage=form(mob);
        return rage!=null && rage.wild==Wild.BEAR;
    }

    static boolean wolf(final MOB actor, final MOB target)
    {
        if(RAGES.isEmpty() || actor.location()==null || actor.location()!=target.location()) return false;
        final Set<MOB> allies=actor.getGroupMembers(new HashSet<MOB>());
        for(final MOB ally:allies)
        {
            if(ally==actor || allies.contains(target) || Crownfall5eMobTopple2024.range(ally,target)!=0 || !ally.mayIFight(target)) continue;
            final RageForm rage=form(ally);
            if(rage!=null && rage.wild==Wild.WOLF) return true;
        }
        return false;
    }

    static boolean lion(final MOB attacker, final MOB target)
    {
        final Room room=attacker.location();
        if(RAGES.isEmpty() || room==null || room!=target.location()) return false;
        final RageForm protectedForm=form(target);
        if(protectedForm!=null && protectedForm.power==Power.LION) return false;
        final Set<MOB> allies=attacker.getGroupMembers(new HashSet<MOB>());
        for(final Enumeration<MOB> all=room.inhabitants();all.hasMoreElements();)
        {
            final MOB foe=all.nextElement();
            if(foe==target || allies.contains(foe) || Crownfall5eMobTopple2024.range(foe,attacker)!=0 || !foe.mayIFight(attacker)) continue;
            final RageForm rage=form(foe);
            if(rage!=null && rage.power==Power.LION) return true;
        }
        return false;
    }

    static boolean ramSize(final String size, final int height, final boolean knownRace)
    {
        return size!=null?Crownfall5eMovementMastery2024.eligibleSize(size):knownRace || (height>0 && height<=120);
    }

    static void ram(final MOB source, final MOB target, final Weapon weapon)
    {
        if(weapon==null || !Crownfall5eMovement.melee(weapon) || (source.getVictim()==target && source.rangeToTarget()>Crownfall5eMovement.reach(weapon))) return;
        final RageForm rage=form(source);
        if(rage==null || rage.power!=Power.RAM || !rage.ramEnabled) return;
        final Tattoo size=Crownfall5eCharacterData.findByName(target,"CROWNFALL5E_SIZE:");
        if(ramSize(size==null?null:size.getTattooName().substring("CROWNFALL5E_SIZE:".length()),target.phyStats().height(),
            Crownfall5eMobMovementMastery2024.sizeEligible(target)))
            Crownfall5eMobTopple2024.fall(source,target,weapon,"<S-NAME> knock(s) <T-NAMESELF> prone with Ram.");
    }

    public static String ramMode(final MOB mob, final boolean enabled)
    {
        final RageForm rage=form(mob);
        if(rage==null || rage.power!=Power.RAM) return "Choose Ram when entering Rage first.";
        rage.ramEnabled=enabled;
        return "Ram knockdown is "+(enabled?"on.":"off.");
    }

    private static String read(final MOB mob, final String prefix)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,prefix);
        return tag==null?"":tag.getTattooName().substring(prefix.length());
    }

    private static void write(final MOB mob, final String prefix, final String value)
    {
        final Tattoo old=Crownfall5eCharacterData.findByName(mob,prefix);
        if(old!=null) mob.delTattoo(old.getTattooName());
        if(!value.isEmpty()) mob.addTattoo(prefix+value);
    }

    private static boolean aspect(final MOB mob, final Aspect aspect)
    {
        return level(mob)>=6 && aspect.name().equals(read(mob,ASPECT));
    }

    public static String selectAspect(final MOB mob, final String value)
    {
        if(level(mob)<6) return "Aspect of the Wilds requires Wild Heart Barbarian level 6.";
        synchronized(mob)
        {
            if(value.equalsIgnoreCase("OFF"))
            {
                write(mob,NEXT,"");
                return "Queued Aspect of the Wilds change cleared.";
            }
            final Aspect next;
            try { next=Aspect.valueOf(value.toUpperCase(Locale.ROOT)); }
            catch(final IllegalArgumentException invalid) { return "Choose OWL, PANTHER, or SALMON."; }
            if(read(mob,ASPECT).isEmpty())
            {
                write(mob,ASPECT,next.name());
                mob.recoverPhyStats();
                return "Aspect of the Wilds: "+next+".";
            }
            write(mob,NEXT,next.name());
            return "Aspect of the Wilds will change to "+next+" when you finish a long rest.";
        }
    }

    static void rest(final MOB mob, final boolean longRest)
    {
        if(!longRest || level(mob)<6) return;
        synchronized(mob)
        {
            final String queued=read(mob,NEXT);
            if(queued.isEmpty()) return;
            write(mob,ASPECT,queued);
            write(mob,NEXT,"");
            mob.recoverPhyStats();
            mob.tell("Aspect of the Wilds changes to "+queued+".");
        }
    }

    public static boolean darkvision(final MOB mob, final Physical seen)
    {
        if(!aspect(mob,Aspect.OWL)) return false;
        if(seen instanceof Room) return seen==mob.location();
        if(!(seen instanceof MOB) || seen==mob) return true;
        return ((MOB)seen).location()==mob.location() && Crownfall5eMobTopple2024.range(mob,(MOB)seen)<12;
    }

    private static boolean wearsArmor(final MOB mob)
    {
        for(final Enumeration<Item> items=mob.items();items.hasMoreElements();)
        {
            final Item item=items.nextElement();
            if(item instanceof Armor && !item.amWearingAt(Wearable.IN_INVENTORY)
                && (item.amWearingAt(Wearable.WORN_TORSO) || Crownfall5eCombat.armorProfileForID(item.ID())!=null)) return true;
        }
        return false;
    }

    public static void locomotion(final MOB mob, final PhyStats stats)
    {
        int flags=stats.disposition();
        if(aspect(mob,Aspect.PANTHER)) flags|=PhyStats.IS_CLIMBING;
        if(aspect(mob,Aspect.SALMON)) flags|=PhyStats.IS_SWIMMING;
        final RageForm rage=form(mob);
        if(rage!=null && rage.power==Power.FALCON)
        {
            rage.flying=!wearsArmor(mob);
            if(rage.flying) flags|=PhyStats.IS_FLYING;
        }
        stats.setDisposition(flags);
    }

    static void tick(final MOB mob)
    {
        final RageForm rage=RAGES.get(mob);
        if(rage!=null && !Crownfall5eActiveFeatures.isRaging(mob)) endRage(mob);
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Wild Heart requires Barbarian level 3 and Path of the Wild Heart.";
        final RageForm rage=form(mob);
        final String aspect=read(mob,ASPECT), next=read(mob,NEXT);
        return "Wild Heart rituals (Wisdom): Beast Sense, Speak with Animals"+(level>=10?", Commune with Nature":"")+". "
            +(rage==null?"Wild Heart Rage: inactive.":"Wild Heart Rage: "+rage.wild+(rage.power==null?".":" with "+rage.power+"."))
            +(level>=6?" Aspect: "+(aspect.isEmpty()?"choose OWL, PANTHER, or SALMON":aspect)+".":"")
            +(next.isEmpty()?"":" After a long rest: "+next+".");
    }
}
