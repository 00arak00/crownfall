package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.*;

public final class Crownfall5eCelestial2024
{
    public static final String BOLT="Spell_CrownfallGuidingBolt", DAYLIGHT="Spell_CrownfallDaylight";
    public static final String GUARD="Spell_CrownfallGuardianOfFaith", SUMMON="Spell_CrownfallSummonCelestial";
    public static final String REVIVIFY="Prayer_Resurrect";
    private static final String LIGHT="Healing Light", VENGEANCE="Searing Vengeance", WARLOCK="WARLOCK";
    private static final Map<MOB,WeakReference<MOB>> RADIANT_TARGETS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Long> RADIANT_TURNS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,List<WeakReference<MOB>>> BLESS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,List<WeakReference<MOB>>> SPLASH=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Rescue> RESCUES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,BooleanSupplier> GUIDED=Collections.synchronizedMap(new WeakHashMap<>());

    private static final class Rescue
    {
        final WeakReference<MOB> target;
        final boolean any;

        Rescue(final MOB target, final boolean any)
        {
            this.target=new WeakReference<>(target);
            this.any=any;
        }

        boolean matches(final MOB patient) { return any || target.get()==patient; }
    }

    private Crownfall5eCelestial2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null) || !"CELESTIAL".equals(Crownfall5eSubclasses.selected(mob))) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.WARLOCK && record.level>=3?record.level:0;
    }

    private static int required(final String id)
    {
        switch(id)
        {
        case Crownfall5eClockwork2024.AID: case "Prayer_CureLight": case BOLT: case "Prayer_RemovePoison":
        case "Spell_Light": case Crownfall5eCleric2024.FLAME: return 3;
        case DAYLIGHT: case REVIVIFY: return 5;
        case GUARD: case "Spell_WallOfFire": return 7;
        case "Prayer_Restoration": case SUMMON: return 9;
        default: return Integer.MAX_VALUE;
        }
    }

    public static boolean prepared(final MOB mob, final String id)
    {
        final int min=required(id);
        return min!=Integer.MAX_VALUE && level(mob)>=min;
    }

    static int charisma(final MOB mob)
    {
        return Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_CHARISMA));
    }

    static int maxHealingDice(final MOB mob) { return Math.max(1,charisma(mob)); }

    public static int lightDice(final MOB mob)
    {
        final int level=level(mob);
        return level==0?0:Crownfall5eResourceLedger2024.current(mob,WARLOCK,LIGHT,level);
    }

    public static String heal(final MOB mob, final MOB target, final int dice)
    {
        final int level=level(mob);
        if(level==0) return "Healing Light requires Celestial Warlock level 3.";
        if(dice<1 || dice>maxHealingDice(mob)) return "Spend 1 to "+maxHealingDice(mob)+" dice on Healing Light.";
        if(!validPatient(mob,target)) return "Choose yourself or a visible living creature within 60 feet.";
        if(Crownfall5eConditions.incapacitated(mob) || !CMLib.flags().isAliveAwakeMobile(mob,true))
            return "You cannot use Healing Light while incapacitated.";
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
            final Room room=mob.location();
            if(room==null) return "Healing Light cannot reach that creature.";
            final CMMsg light=CMClass.getMsg(mob,target,null,CMMsg.MSG_OK_VISUAL,"<S-NAME> channel(s) Healing Light toward <T-NAMESELF>.");
            if(!room.okMessage(mob,light) || light.target()!=target || !validPatient(mob,target))
                return "Healing Light cannot reach that creature.";
            if(!Crownfall5eResourceLedger2024.spend(mob,WARLOCK,LIGHT,level,dice))
                return "Only "+lightDice(mob)+" Healing Light dice remain until a long rest.";
            Crownfall5eClassSpell.spendBonus(mob,use);
            room.send(mob,light);
            final int restored=Crownfall5eConditions.healAmount(target,CMLib.dice().roll(dice,6,0));
            return "Healing Light restores "+restored+" HP to "+target.name(mob)+". Dice remaining: "+lightDice(mob)+".";
        }
    }

    private static boolean validPatient(final MOB caster, final MOB target)
    {
        return target!=null && caster.location()!=null && !target.amDead() && !target.amDestroyed()
            && (target==caster || (Crownfall5eSpellcasting.inSpellRange(caster,target,12) && CMLib.flags().canBeSeenBy(target,caster)));
    }

    static boolean radiant(final int type, final int code)
    {
        return type==Weapon.TYPE_DISRUPTING || type==Weapon.TYPE_LASERING || code==CMMsg.TYP_LASER;
    }

    static boolean resistsRadiant(final MOB target, final int type, final int code)
    {
        return radiant(type,code) && (level(target)>=6 || celestialSpirit(target));
    }

    public static boolean celestialSpirit(final MOB mob) { return mob.fetchEffect(SUMMON)!=null; }

    public static String radiantTarget(final MOB mob, final MOB target, final String name)
    {
        if(level(mob)<6) return "Radiant Soul requires Celestial Warlock level 6.";
        if(name.equalsIgnoreCase("AUTO"))
        {
            RADIANT_TARGETS.remove(mob);
            return "Radiant Soul will enhance the first eligible target each turn.";
        }
        if(name.equalsIgnoreCase("OFF"))
        {
            RADIANT_TARGETS.put(mob,new WeakReference<>(null));
            return "Radiant Soul's damage bonus is off.";
        }
        if(target==null || target.amDead() || !CMLib.flags().canBeSeenBy(target,mob))
            return "Choose a visible target, AUTO, or OFF for Radiant Soul.";
        RADIANT_TARGETS.put(mob,new WeakReference<>(target));
        return "Radiant Soul will enhance spell damage against "+target.name(mob)+".";
    }

    /** Called only for damage from a spell, including subsequent ticks of damaging effects. */
    static int radiantSoul(final MOB mob, final MOB target, final int type, final int code)
    {
        if(!(radiant(type,code) || type==Weapon.TYPE_BURNING || code==CMMsg.TYP_FIRE) || level(mob)<6) return 0;
        final WeakReference<MOB> choice=RADIANT_TARGETS.get(mob);
        if(choice!=null && choice.get()!=target) return 0;
        final int bonus=charisma(mob);
        if(bonus<=0) return 0;
        final long turn=Crownfall5eInitiative.encounterTurn(mob);
        final long window=turn>0?turn:-1-Crownfall5eActiveFeatures.round();
        synchronized(RADIANT_TURNS)
        {
            if(Long.valueOf(window).equals(RADIANT_TURNS.get(mob))) return 0;
            RADIANT_TURNS.put(mob,window);
        }
        return bonus;
    }

    static int selfTemporary(final int level, final int charisma) { return Math.max(0,level+charisma); }
    static int otherTemporary(final int level, final int charisma) { return Math.max(0,level/2+charisma); }

    static void resilience(final MOB mob)
    {
        final int level=level(mob);
        if(level<10) return;
        final int charisma=charisma(mob);
        final int own=selfTemporary(level,charisma);
        Crownfall5eConditions.offerTemporary(mob,own);
        mob.tell("Celestial Resilience offers "+own+" temporary HP.");
        final List<WeakReference<MOB>> chosen=BLESS.get(mob);
        if(chosen==null || mob.location()==null) return;
        for(final WeakReference<MOB> ref:chosen)
        {
            final MOB target=ref.get();
            if(target==null || target.amDead() || target.amDestroyed() || target.location()!=mob.location()
                || !CMLib.flags().canBeSeenBy(target,mob)) continue;
            final int amount=otherTemporary(level,charisma);
            Crownfall5eConditions.offerTemporary(target,amount);
            target.tell("Celestial Resilience offers "+amount+" temporary HP.");
        }
    }

    static void rest(final MOB mob, final Crownfall5eResources2024.Rest type)
    {
        final int level=level(mob);
        if(level==0) return;
        if(type==Crownfall5eResources2024.Rest.LONG)
        {
            Crownfall5eResourceLedger2024.rest(mob,WARLOCK,LIGHT,level,type);
            Crownfall5eResourceLedger2024.rest(mob,WARLOCK,VENGEANCE,level,type);
        }
        resilience(mob);
    }

    private static List<WeakReference<MOB>> choose(final MOB mob, final String names, final int max, final boolean hostile)
    {
        final Room room=mob.location();
        final Set<MOB> targets=new LinkedHashSet<>();
        for(final String name:names.split("\\+",-1))
        {
            final MOB target=room==null || name.trim().isEmpty()?null:room.fetchInhabitant(name.trim());
            if(target==null || target==mob || target.amDead() || !CMLib.flags().canBeSeenBy(target,mob)
                || (hostile && !mob.mayIFight(target))) return null;
            targets.add(target);
        }
        if(targets.size()>max) return null;
        final List<WeakReference<MOB>> result=new ArrayList<>();
        for(final MOB target:targets) result.add(new WeakReference<>(target));
        return result;
    }

    public static String bless(final MOB mob, final String names)
    {
        if(level(mob)<10) return "Celestial Resilience requires Celestial Warlock level 10.";
        if(names.equalsIgnoreCase("OFF"))
        {
            BLESS.remove(mob);
            return "Celestial Resilience recipients cleared.";
        }
        final List<WeakReference<MOB>> chosen=choose(mob,names,5,false);
        if(chosen==null) return "Choose up to five other visible creatures with names separated by +.";
        BLESS.put(mob,chosen);
        return "Celestial Resilience will offer temporary HP to "+chosen.size()+" chosen creature(s).";
    }

    private static boolean ally(final MOB mob, final MOB target)
    {
        return target==mob || mob.getGroupMembers(new HashSet<MOB>()).contains(target);
    }

    public static String sear(final MOB mob, final MOB target, final String option)
    {
        if(level(mob)<14) return "Searing Vengeance requires Celestial Warlock level 14.";
        if(option.equalsIgnoreCase("OFF"))
        {
            RESCUES.remove(mob);
            return "Searing Vengeance declaration cleared.";
        }
        final boolean any=option.equalsIgnoreCase("ANY");
        if(!any && (target==null || !ally(mob,target))) return "Choose SELF, ANY, OFF, or an ally in your group.";
        if(Crownfall5eResourceLedger2024.current(mob,WARLOCK,VENGEANCE,level(mob))==0)
            return "Searing Vengeance refreshes after a long rest.";
        RESCUES.put(mob,new Rescue(target,any));
        return "Searing Vengeance readied for "+(any?"you or a nearby ally":target.name(mob))+".";
    }

    public static String splash(final MOB mob, final String names)
    {
        if(level(mob)<14) return "Searing Vengeance requires Celestial Warlock level 14.";
        if(names.equalsIgnoreCase("NONE"))
        {
            SPLASH.remove(mob);
            return "Searing Vengeance will spare nearby creatures.";
        }
        final List<WeakReference<MOB>> chosen=choose(mob,names,Integer.MAX_VALUE,true);
        if(chosen==null) return "Choose visible foes with names separated by +, or NONE.";
        SPLASH.put(mob,chosen);
        return "Searing Vengeance will also strike "+chosen.size()+" chosen creature(s) in range.";
    }

    static boolean interceptDeathSave(final MOB target)
    {
        if(rescue(target,target)) return true;
        final Room room=target.location();
        if(room==null) return false;
        for(final Enumeration<MOB> all=room.inhabitants();all.hasMoreElements();)
        {
            final MOB owner=all.nextElement();
            if(owner!=target && rescue(owner,target)) return true;
        }
        return false;
    }

    private static boolean rescue(final MOB owner, final MOB patient)
    {
        final Rescue plan=RESCUES.get(owner);
        if(plan==null || !plan.matches(patient) || level(owner)<14 || !ally(owner,patient)
            || (owner!=patient && (!Crownfall5eSpellcasting.inSpellRange(owner,patient,12)
                || Crownfall5eConditions.incapacitated(owner)))) return false;
        final int level=level(owner);
        final int hp=Math.max(1,patient.maxState().getHitPoints()/2);
        synchronized(owner)
        {
            if(RESCUES.get(owner)!=plan || !Crownfall5eResourceLedger2024.spend(owner,WARLOCK,VENGEANCE,level,1)) return false;
            if(!Crownfall5eConditions.searingRecovery(patient,hp))
            {
                Crownfall5eResourceLedger2024.restore(owner,WARLOCK,VENGEANCE,level,1);
                return false;
            }
            RESCUES.remove(owner,plan);
        }
        Crownfall5eMobTopple2024.clearProne(patient);
        owner.tell("Searing Vengeance restores "+hp+" HP to "+patient.name(owner)+".");
        if(owner!=patient) patient.tell(owner.name(patient)+" saves you with Searing Vengeance.");
        final List<WeakReference<MOB>> foes=SPLASH.get(owner);
        if(foes!=null)
        {
            final long turn=Crownfall5eInitiative.encounterTurn(patient);
            final long deadline=System.nanoTime()+Crownfall5eActionTiming2024.ROUND_NANOS;
            final int damage=CMLib.dice().roll(2,8,charisma(owner));
            final BooleanSupplier until=()->turn>0?Crownfall5eInitiative.encounterTurn(patient)==turn:System.nanoTime()-deadline<0;
            for(final WeakReference<MOB> ref:foes)
            {
                final MOB foe=ref.get();
                if(!Crownfall5eSpellcasting.inSpellRange(patient,foe,6) || foe==owner || !owner.mayIFight(foe)) continue;
                if(damage>0) CMLib.combat().postDamage(owner,foe,null,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_LASER,
                    Weapon.TYPE_LASERING,"Searing Vengeance <DAMAGES> <T-NAME>.");
                if(!foe.amDead()) Crownfall5eMartialConditions.apply(foe,Crownfall5eMartialConditions.Kind.BLINDED,until,0);
            }
        }
        return true;
    }

    public static boolean guardianEnemy(final MOB caster, final MOB target)
    {
        final Set<MOB> group=caster.getGroupMembers(new HashSet<MOB>());
        return !group.contains(target) && (target.getVictim()==caster || caster.getVictim()==target
            || Crownfall5eInitiative.opponentsInRoom(caster).contains(target) || group.contains(target.getVictim()));
    }

    public static long guardianTurn(final MOB target, final long ownedTurn)
    {
        if(ownedTurn>0) return ownedTurn;
        if(ownedTurn<0) return Crownfall5eInitiative.encounterTurn(target);
        return -1-Crownfall5eActiveFeatures.round();
    }

    public static void guide(final MOB caster, final MOB target)
    {
        final BooleanSupplier boundary=Crownfall5eInitiative.throughUpcomingTurn(caster);
        final long until=System.nanoTime()+2*Crownfall5eActionTiming2024.ROUND_NANOS;
        GUIDED.put(target,boundary!=null?boundary:()->System.nanoTime()-until<0);
    }

    static boolean takeGuidance(final MOB target)
    {
        final BooleanSupplier boundary=GUIDED.remove(target);
        return boundary!=null && boundary.getAsBoolean();
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Celestial features require Warlock level 3 and the Celestial Patron.";
        final List<String> spells=new ArrayList<>();
        for(final Crownfall5eSpellCatalog.Spell spell:Crownfall5eSpellCatalog.all())
            if(prepared(mob,spell.id)) spells.add(spell.name+" ["+spell.id+"]");
        return "Celestial Spells: "+spells+". Healing Light dice remaining: "+lightDice(mob)+"/"+(level+1)
            +". Up to "+maxHealingDice(mob)+" dice per use."
            +(level>=14?" Searing Vengeance: "+(Crownfall5eResourceLedger2024.current(mob,WARLOCK,VENGEANCE,level)==0
                ?"spent":RESCUES.containsKey(mob)?"readied":"available")+".":"");
    }
}
