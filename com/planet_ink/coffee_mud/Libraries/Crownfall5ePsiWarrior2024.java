package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.TimeUnit;

import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

public final class Crownfall5ePsiWarrior2024
{
    private static final String PREFIX="CROWNFALL2024_PSI_WARRIOR:";
    static final String ENERGY="Psionic Energy";
    private static final Map<MOB,State> STATES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,List<Bulwark>> COVER=Collections.synchronizedMap(new WeakHashMap<>());

    enum Power
    {
        MOVEMENT(3,true), LEAP(7,true), BULWARK(15,false), MASTER(18,false);

        final int level;
        final boolean shortRest;

        Power(final int level, final boolean shortRest) { this.level=level; this.shortRest=shortRest; }
        String tattoo() { return PREFIX+name(); }
    }

    private static final class State
    {
        volatile WeakReference<MOB> field;
        String strike="OFF";
        boolean guarded;
        long usedStrike, started;
        long nativeReaction=-1;
        volatile long flight;
        volatile Bulwark bulwark;
    }

    private static final class Bulwark
    {
        final WeakReference<MOB> source;
        final long expiry=System.nanoTime()+TimeUnit.MINUTES.toNanos(1);
        volatile boolean ended;

        Bulwark(final MOB source) { this.source=new WeakReference<>(source); }

        boolean active()
        {
            final MOB actor=source.get();
            if(actor==null || System.nanoTime()-expiry>=0 || Crownfall5eConditions.incapacitated(actor)) ended=true;
            return !ended;
        }
    }

    private Crownfall5ePsiWarrior2024() {}

    private static State state(final MOB mob) { return STATES.computeIfAbsent(mob,key->new State()); }

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null)
            || !"PSI_WARRIOR".equals(Crownfall5eSubclasses.selected(mob))) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.FIGHTER && record.level>=3?record.level:0;
    }

    static int maxDice(final int level)
    { return level>=17?12:level>=13?10:level>=9?8:level>=5?6:level>=3?4:0; }

    static int sides(final int level)
    { return level>=17?12:level>=11?10:level>=5?8:level>=3?6:0; }

    static int intelligence(final MOB mob)
    { return Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_INTELLIGENCE)); }

    static int dc(final int level, final int intelligence)
    { return 8+Crownfall5eCombat.proficiencyBonus(level)+intelligence; }

    static int dice(final MOB mob, final int level)
    { return Crownfall5eResourceLedger2024.current(mob,"FIGHTER",ENERGY,level); }

    private static boolean spend(final MOB mob, final int level)
    { return Crownfall5eResourceLedger2024.spend(mob,"FIGHTER",ENERGY,level,1); }

    static boolean canAct(final MOB mob)
    { return !Crownfall5eConditions.incapacitated(mob) && CMLib.flags().isAliveAwakeMobile(mob,true); }

    static boolean inRange(final MOB mob, final MOB target, final int steps)
    {
        return target==mob || (Crownfall5eSpellcasting.inSpellRange(mob,target,steps)
            && CMLib.flags().canBeSeenBy(target,mob));
    }

    static long turn(final MOB mob)
    {
        final long owned=Crownfall5eInitiative.ownedTurn(mob);
        return owned>0?owned:owned<0?0:-1-Crownfall5eActiveFeatures.round();
    }

    static boolean available(final MOB mob, final Power power)
    { return mob.findTattoo(power.tattoo())==null; }

    static void use(final MOB mob, final Power power) { mob.addTattoo(power.tattoo()); }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Psionic powers require Fighter level 3 and the Psi Warrior subclass.";
        final StringJoiner powers=new StringJoiner(", ");
        for(final Power power:Power.values())
            if(level>=power.level) powers.add(power.name()+" "+(available(mob,power)?"available":"spent"));
        return "Psionic Energy Dice: "+dice(mob,level)+"/"+maxDice(level)+" d"+sides(level)+". "+powers+".";
    }

    public static String recharge(final MOB mob, final String name)
    {
        final Power power;
        try { power=Power.valueOf(name); }
        catch(final IllegalArgumentException invalid) { return "Choose MOVEMENT, LEAP, BULWARK, or MASTER."; }
        final int level=level(mob);
        if(level<power.level) return "That power requires Psi Warrior level "+power.level+".";
        synchronized(mob)
        {
            if(available(mob,power)) return "That power is already available.";
            if(!spend(mob,level)) return "You have no Psionic Energy Dice remaining.";
            mob.delTattoo(power.tattoo());
            return "One Psionic Energy Die restores "+power.name()+".";
        }
    }

    static void rest(final MOB mob, final boolean longRest)
    {
        final int level=level(mob);
        if(level==0) return;
        synchronized(mob)
        {
            Crownfall5eResourceLedger2024.rest(mob,"FIGHTER",ENERGY,level,
                longRest?Crownfall5eResources2024.Rest.LONG:Crownfall5eResources2024.Rest.SHORT);
            for(final Power power:Power.values())
                if(longRest || power.shortRest) mob.delTattoo(power.tattoo());
        }
    }

    public static String field(final MOB mob, final MOB target, final boolean off)
    {
        if(level(mob)==0) return status(mob);
        if(!off && !inRange(mob,target,6)) return "Choose SELF or a visible creature within 30 feet.";
        state(mob).field=off?null:new WeakReference<>(target);
        return off?"Protective Field is off.":"Protective Field is readied for "+target.name(mob)+".";
    }

    private static int protect(final MOB owner, final MOB patient, final int amount)
    {
        final State state=STATES.get(owner);
        final WeakReference<MOB> ward=state==null?null:state.field;
        if(ward==null || ward.get()!=patient || !inRange(owner,patient,6) || !canAct(owner)) return 0;
        final int level=level(owner);
        if(level==0) return 0;
        try(final Use reaction=Crownfall5eInitiative.reserve(owner,Cost.REACTION,false))
        {
            synchronized(owner)
            {
                final long round=Crownfall5eActiveFeatures.round();
                if(reaction==null || (!reaction.managed() && state.nativeReaction==round)) return 0;
                if(!spend(owner,level)) return 0;
                if(!reaction.managed()) state.nativeReaction=round;
                reaction.spend();
                final int reduction=Math.min(amount,Math.max(1,CMLib.dice().roll(1,sides(level),intelligence(owner))));
                owner.tell("Protective Field prevents "+reduction+" damage to "+patient.name(owner)+".");
                if(patient!=owner) patient.tell(owner.name(patient)+" protects you with Protective Field.");
                return reduction;
            }
        }
    }

    static int protect(final MOB patient, final int amount)
    {
        final Room room=patient.location();
        if(amount<=0 || room==null || STATES.isEmpty()) return amount;
        final int self=protect(patient,patient,amount);
        if(self>0) return amount-self;
        for(final Enumeration<MOB> inhabitants=room.inhabitants();inhabitants.hasMoreElements();)
        {
            final MOB owner=inhabitants.nextElement();
            if(owner==patient) continue;
            final int reduction=protect(owner,patient,amount);
            if(reduction>0) return amount-reduction;
        }
        return amount;
    }

    public static String strikeMode(final MOB mob, final String mode)
    {
        final int level=level(mob);
        if(level==0) return status(mob);
        if(!mode.equals("OFF") && !mode.equals("ON") && level<7) return "Telekinetic Thrust requires Psi Warrior level 7.";
        synchronized(mob) { state(mob).strike=mode; }
        return "Psionic Strike is "+(mode.equals("OFF")?"off.":mode.equals("ON")?"readied.":"readied with "+mode+".");
    }

    static void strike(final MOB source, final MOB target, final Weapon weapon, final int delivered)
    {
        final State state=STATES.get(source);
        if(state==null || delivered<=0 || weapon.weaponClassification()==Weapon.CLASS_NATURAL
            || !Crownfall5eSpellcasting.inSpellRange(source,target,6) || !canAct(source) || !source.mayIFight(target)) return;
        final int level=level(source);
        if(level==0) return;
        final String mode;
        final int damage;
        synchronized(source)
        {
            final long turn=turn(source);
            mode=state.strike;
            if(mode.equals("OFF") || turn==0 || state.usedStrike==turn || Crownfall5eMovement.isOpportunity(source,target)
                || Crownfall5eBattleMaster.reactionStrike(source,target) || !spend(source,level)) return;
            state.usedStrike=turn;
            damage=Math.max(0,CMLib.dice().roll(1,sides(level),intelligence(source)));
        }
        source.tell("Psionic Strike deals "+damage+" Force damage.");
        if(!(CMLib.combat() instanceof MUDFight) || !((MUDFight)CMLib.combat()).psiStrike(source,target,damage)) return;
        if(level<7 || mode.equals("ON") || !Crownfall5eSpellcasting.inSpellRange(source,target,6)
            || Crownfall5eSpellcasting.rollSpellSave(target,SavingThrow.STRENGTH,dc(level,intelligence(source)))>=dc(level,intelligence(source))) return;
        if(mode.equals("PRONE"))
            Crownfall5eMobTopple2024.fall(source,target,weapon,"<S-NAME> knock(s) <T-NAMESELF> prone with Telekinetic Thrust.");
        else Crownfall5ePsiMotion.shift(source,target,mode.equals("PULL")?-2:2,6,"Telekinetic Thrust");
    }

    public static String leap(final MOB mob)
    {
        if(level(mob)<7) return "Psi-Powered Leap requires Psi Warrior level 7.";
        if(!canAct(mob)) return "You cannot leap while incapacitated.";
        synchronized(mob)
        {
            if(!available(mob,Power.LEAP)) return "Psi-Powered Leap is spent. Rest or use 5E PSI RECHARGE LEAP.";
            try(final Use bonus=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,bonus)) return null;
                use(mob,Power.LEAP);
                Crownfall5eClassSpell.spendBonus(mob,bonus);
                state(mob).flight=turn(mob);
            }
        }
        mob.recoverPhyStats();
        return "Psi-Powered Leap grants flight at twice your speed until the end of this turn.";
    }

    public static boolean flying(final MOB mob)
    {
        final State state=STATES.get(mob);
        return state!=null && state.flight!=0 && state.flight==turn(mob) && !Crownfall5eConditions.incapacitated(mob);
    }

    static void tickFlight(final MOB mob)
    {
        final State state=STATES.get(mob);
        if(state!=null && state.flight!=0 && !flying(mob)) endFlight(mob);
    }

    static void endFlight(final MOB mob)
    {
        final State state=STATES.get(mob);
        if(state==null || state.flight==0) return;
        state.flight=0;
        mob.recoverPhyStats();
    }

    public static String guard(final MOB mob, final boolean enabled)
    {
        if(level(mob)<10) return "Guarded Mind requires Psi Warrior level 10.";
        synchronized(mob) { state(mob).guarded=enabled; }
        return "Guarded Mind automatic cleansing is "+(enabled?"on.":"off.");
    }

    static void startTurn(final MOB mob, final long owned)
    {
        if(owned<0 || mob==null || mob.amDead() || mob.location()==null
            || (owned>0 && Crownfall5eInitiative.ownedTurn(mob)!=owned)) return;
        final State state=STATES.get(mob);
        if(state==null || level(mob)<10) return;
        synchronized(mob)
        {
            final long turn=turn(mob);
            if(turn==0 || state.started==turn) return;
            state.started=turn;
            if(!state.guarded) return;
            final List<Ability> effects=new ArrayList<>();
            for(final Enumeration<Ability> existing=mob.effects();existing.hasMoreElements();)
            {
                final Ability effect=existing.nextElement();
                if(effect.canBeUninvoked() && (effect.flags()&(Ability.FLAG_CHARMING|Ability.FLAG_FEARING))!=0) effects.add(effect);
            }
            if(effects.isEmpty() && !Crownfall5eBerserker2024.frightened(mob) && !Crownfall5ePaladin2024.abjured(mob)
                && !Crownfall5eWildSurges.hasFear(mob)) return;
            if(!spend(mob,level(mob))) return;
            for(final Ability effect:effects)
            {
                effect.unInvoke();
                if(mob.fetchEffect(effect.ID())==effect) mob.delEffect(effect);
            }
            Crownfall5eBerserker2024.clearFear(mob);
            Crownfall5ePaladin2024.damaged(mob);
            Crownfall5eWildSurges.clearFear(mob);
            mob.tell("Guarded Mind expends one Psionic Energy Die to end charm and fear.");
        }
    }

    static boolean psychicResistance(final MOB mob)
    { return level(mob)>=10; }

    public static String bulwark(final MOB mob, final String names)
    {
        if(level(mob)<15) return "Bulwark of Force requires Psi Warrior level 15.";
        final Room room=mob.location();
        if(room==null || !canAct(mob)) return "You cannot raise Bulwark of Force now.";
        final Set<MOB> targets=new LinkedHashSet<>();
        for(final String raw:names.split("\\+",-1))
        {
            final String name=raw.trim();
            final MOB target=name.equalsIgnoreCase("SELF")?mob:name.isEmpty()?null:room.fetchInhabitant(name);
            if(target!=mob && !Crownfall5eSpellcasting.inSpellRange(mob,target,6)) return "Choose yourself or creatures within 30 feet.";
            targets.add(target);
        }
        final int limit=Math.max(1,intelligence(mob));
        if(targets.size()>limit) return "Choose up to "+limit+" creatures for Bulwark of Force.";
        synchronized(mob)
        {
            if(!available(mob,Power.BULWARK)) return "Bulwark of Force is spent. Long rest or use 5E PSI RECHARGE BULWARK.";
            try(final Use bonus=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,bonus)) return null;
                use(mob,Power.BULWARK);
                Crownfall5eClassSpell.spendBonus(mob,bonus);
                endBulwark(mob);
                final Bulwark barrier=new Bulwark(mob);
                state(mob).bulwark=barrier;
                synchronized(COVER)
                {
                    for(final MOB target:targets)
                    {
                        final List<Bulwark> marks=COVER.computeIfAbsent(target,key->new ArrayList<>());
                        marks.removeIf(mark->!mark.active());
                        marks.add(barrier);
                    }
                }
            }
        }
        return "Bulwark of Force grants half cover to "+targets.size()+" creature(s) for up to one minute.";
    }

    public static int cover(final MOB mob)
    {
        synchronized(COVER)
        {
            final List<Bulwark> marks=COVER.get(mob);
            if(marks==null) return 0;
            marks.removeIf(mark->!mark.active());
            if(!marks.isEmpty()) return 2;
            COVER.remove(mob);
            return 0;
        }
    }

    static void endBulwark(final MOB mob)
    {
        final State state=STATES.get(mob);
        final Bulwark barrier=state==null?null:state.bulwark;
        if(barrier!=null) barrier.ended=true;
    }
}
