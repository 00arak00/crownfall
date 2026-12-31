package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import com.planet_ink.coffee_mud.Commands.interfaces.Command;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;

/** Live 2024 Monk actions; no pending strike tattoos or second Ki balance. */
public final class Crownfall5eMonkFocus2024 {
    private static final String USED="CROWNFALL2024_UNCANNY_USED";
    private static final String POOL="Focus Points";
    private static final Map<MOB,State> states=new WeakHashMap<>();
    private static final class State {
        final Crownfall5eMonkRules2024.Defense defense=new Crownfall5eMonkRules2024.Defense();
        boolean inCombat;
        volatile boolean uncanny;
    }
    private Crownfall5eMonkFocus2024() {}
    private static synchronized State state(MOB mob,boolean create) {
        return create?states.computeIfAbsent(mob,k->new State()):states.get(mob);
    }
    private static int level(MOB mob) {
        if(mob==null) return 0;
        Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return r.characterClass==Crownfall5eCombat.CoreClass.MONK?r.level:0;
    }
    public static String status(MOB mob,int lv) {
        int points=Crownfall5eResourceLedger2024.current(mob,"Monk",POOL,lv);
        State s=state(mob,false);
        return "Focus Points "+points+"/"+(lv>=2?lv:0)+"; Martial Arts 1d"+Crownfall5eMonkRules2024.die(lv)
            +"; temporary HP "+Crownfall5eConditions.temporary(mob)
            +(lv<2?"":("; Uncanny Metabolism "+(mob.findTattoo(USED)!=null?"spent":s!=null&&s.uncanny?"readied":"available")));
    }
    static boolean monkWeapon(Weapon weapon) {
        if(weapon==null || weapon.weaponClassification()==Weapon.CLASS_RANGED) return false;
        if(weapon.weaponClassification()==Weapon.CLASS_NATURAL) return true;
        switch(weapon.ID().toLowerCase(Locale.ROOT)) {
        case "dagger": case "dirk": case "stiletto": case "smalldagger": case "shortsword":
        case "scimitar": case "spear": case "javelin": case "handaxe": case "mace":
        case "quarterstaff": case "staff": case "smallmace": case "sickle": case "smallhammer":
        case "lighthammer": case "club": return true;
        default: return false;
        }
    }
    static boolean martialArts(MOB mob) {
        if(!Crownfall5eMonk2024.unarmored(mob)) return false;
        for(Enumeration<Item> e=mob.items();e.hasMoreElements();) {
            Item item=e.nextElement();
            if(item instanceof Weapon && (item.amWearingAt(Wearable.WORN_WIELD)||item.amWearingAt(Wearable.WORN_HELD))) {
                if(!monkWeapon((Weapon)item)) return false;
            }
        }
        return true;
    }
    static int martialLevel(MOB actor,Weapon weapon) {
        if(!monkWeapon(weapon)) return 0;
        int lv=level(actor);
        return lv>0 && martialArts(actor)?lv:0;
    }
    static int strikeAbility(MOB mob) {
        CharStats stats=mob.charStats();
        int dex=stats.getStat(CharStats.STAT_DEXTERITY);
        return Crownfall5eMonkRules2024.ability(stats.getStat(CharStats.STAT_STRENGTH),dex)==dex
            ?CharStats.STAT_DEXTERITY:CharStats.STAT_STRENGTH;
    }
    static int strikeDamage(MOB mob,boolean critical) {
        int modifier=Crownfall5eCombat.abilityModifier(mob.charStats().getStat(strikeAbility(mob)));
        int roll=CMLib.dice().roll(critical?2:1,Crownfall5eMonkRules2024.die(level(mob)),0);
        return Crownfall5eMonkRules2024.damage(roll,modifier);
    }
    static boolean canStrike(MOB source,MOB target) {
        return source!=null && target!=null && target!=source && source.isInCombat() && source.getVictim()==target
            && source.location()!=null && source.location()==target.location()
            && source.rangeToTarget()>=0 && source.rangeToTarget()<=Crownfall5eElements2024.reachBonus(source,null)
            && !source.amDead() && !source.amDestroyed() && !target.amDead()
            && !target.amDestroyed() && source.riding()==null && source.mayPhysicallyAttack(target)
            && CMLib.flags().isAliveAwakeMobile(source,true) && martialArts(source);
    }

    /** Called after target/exit checks. Never spend a point if the bonus action is already used. */
    static String pay(MOB mob,int lv,boolean paid,boolean dodge) {
        synchronized(mob) {
            if(level(mob)!=lv || lv<1 || (lv<2 && (paid||dodge))) return "Monk feature unavailable.";
            long now=Crownfall5eActiveFeatures.round();
            Crownfall5eActionTiming2024.State timing=Crownfall5eActiveFeatures.timing(mob);
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(use==null) return "Monk feature was not used.";
                if(!use.managed() && !timing.bonusAvailable(now)) return "You already used your bonus action this window.";
                if(paid && !Crownfall5eResourceLedger2024.spend(mob,"Monk",POOL,lv,1)) return "No Focus Points remaining.";
                final int temporary=dodge && lv>=10?CMLib.dice().roll(2,Crownfall5eMonkRules2024.die(lv),0):0;
                if(use.managed())
                {
                    if(dodge)
                    {
                        Crownfall5eInitiative.activateDodge(mob);
                        Crownfall5eMovement.addAction(mob,false);
                    }
                }
                else timing.spendBonus(now);
                if(dodge) state(mob,true).defense.activate(now,0);
                Crownfall5eConditions.offerTemporary(mob,temporary);
                use.spend();
            }
            return null;
        }
    }
    public static boolean dodgeActive(MOB defender) {
        return dodging(defender,Crownfall5eActiveFeatures.round());
    }
    static boolean dodging(MOB defender,long window) {
        State s=state(defender,false);
        final boolean active=Crownfall5eInitiative.enrolled(defender) ? Crownfall5eInitiative.dodging(defender)
            : s!=null && s.defense.dodging(window);
        return active && !defender.amDead() && !defender.amDestroyed()
            && CMLib.flags().isAliveAwakeMobile(defender,true)
            && com.planet_ink.coffee_mud.Abilities.Misc.Crownfall5eSlowEffect2024.speed(defender)>0;
    }
    public static void rest(MOB mob,boolean longRest) {
        synchronized(mob) {
            int lv=level(mob);
            if(lv<2) return;
            Crownfall5eResourceLedger2024.rest(mob,"Monk",POOL,lv,longRest
                ?Crownfall5eResources2024.Rest.LONG:Crownfall5eResources2024.Rest.SHORT);
            State s=state(mob,false);
            if(s!=null) {s.defense.clear(longRest);s.uncanny=false;if(!mob.isInCombat())s.inCombat=false;}
            if(longRest && mob.findTattoo(USED)!=null) mob.delTattoo(USED);
            if(longRest && Crownfall5eMercy2024.level(mob)>=11) Crownfall5eMercy2024.rest(mob,lv);
            if(longRest && lv>=6 && Crownfall5eOpenHand2024.level(mob)>=6)
                Crownfall5eResourceLedger2024.rest(mob,"Monk",Crownfall5eOpenHand2024.HEALING,lv,Crownfall5eResources2024.Rest.LONG);
        }
    }
    static void death(MOB mob) {
        synchronized(mob) { synchronized(Crownfall5eMonkFocus2024.class) {states.remove(mob);} }
    }
    static void leftCombat(MOB mob) {
        if(mob==null || mob.isInCombat()) return;
        synchronized(mob) {
            State s=state(mob,false);
            if(s!=null) s.inCombat=false;
        }
    }
    static void combatStart(MOB mob) {
        int lv=level(mob);
        if(lv<2 || mob.amDead() || mob.amDestroyed() || !mob.isInCombat()) return;
        synchronized(mob) {
            State s=state(mob,true);
            if(s.inCombat) return;
            s.inCombat=true;
            if(!s.uncanny && lv<15) return;
            if(s.uncanny && mob.findTattoo(USED)==null) {
                s.uncanny=false;
                mob.addTattoo(USED);
                Crownfall5eResourceLedger2024.rest(mob,"Monk",POOL,lv,Crownfall5eResources2024.Rest.SHORT);
                int before=mob.curState().getHitPoints();
                mob.curState().adjHitPoints(lv+CMLib.dice().roll(1,Crownfall5eMonkRules2024.die(lv),0),mob.maxState());
                mob.tell("Uncanny Metabolism restores your Focus and "+(mob.curState().getHitPoints()-before)+" HP.");
            } else {
                int now=Crownfall5eResourceLedger2024.current(mob,"Monk",POOL,lv);
                int gain=Crownfall5eMonkRules2024.perfectRecovery(lv,now);
                if(gain>0) {
                    Crownfall5eResourceLedger2024.restore(mob,"Monk",POOL,lv,gain);
                    mob.tell("Perfect Focus restores "+gain+" Focus Points.");
                }
            }
        }
    }
    private static String arm(MOB mob,boolean ready) {
        synchronized(mob) {
            if(mob.isInCombat()) return "Choose Uncanny Metabolism before entering combat.";
            if(ready && mob.findTattoo(USED)!=null) return "Uncanny Metabolism requires a long rest.";
            State s=state(mob,true);
            s.inCombat=false;
            s.uncanny=ready;
            return ready?"Uncanny Metabolism readied for your next combat.":"Uncanny Metabolism cancelled.";
        }
    }
    public static String command(MOB mob,List<String> args,boolean legacy,int flags) {
        int lv=level(mob);
        if(lv<1) return "This command requires a Monk.";
        if(args.isEmpty()) return status(mob,lv)+(lv<2?" | STRIKE":" | STRIKE, FLURRY, PATIENT, STEP, UNCANNY. See 5E HELP.");
        String action=args.get(0).toUpperCase(Locale.ROOT);
        if(action.equals("STRIKE") || action.equals("FLURRY")) {
            boolean flurry=action.equals("FLURRY");
            if(args.size()!=1) return "Use 5E FOCUS "+action+" against your current opponent.";
            if(flurry && lv<2) return "Flurry requires Monk level 2.";
            MOB target=mob.getVictim();
            if(!canStrike(mob,target)) return "You need an opponent within unarmed reach, freedom to act, and Martial Arts equipment.";
            if(!(CMLib.combat() instanceof MUDFight)) return "The active combat library does not support Monk strikes.";
            return ((MUDFight)CMLib.combat()).monkStrikes(mob,target,lv,flurry);
        }
        if(lv<2) return "Monk's Focus requires level 2.";
        if(action.equals("UNCANNY") && (args.size()==1 || (args.size()==2 && args.get(1).equalsIgnoreCase("OFF"))))
            return arm(mob,args.size()==1);
        if(action.equals("PATIENT") || action.equals("DEFENSE")) {
            boolean dodge=legacy || action.equals("DEFENSE") || (args.size()>1 && args.get(1).equalsIgnoreCase("DODGE"));
            int pos=args.size()>1 && args.get(1).equalsIgnoreCase("DODGE")?2:1;
            if(Crownfall5eInitiative.enrolled(mob) && args.size()==pos) {
                if(!dodge) return Crownfall5eMovement.action(mob,false,true);
                final String error=pay(mob,lv,true,true);
                return error==null?"Patient Defense: you Disengage and Dodge.":error;
            }
            if(args.size()>pos+1 || (!dodge && args.size()==1)) return "Use 5E FOCUS PATIENT <direction> or PATIENT DODGE [direction].";
            return move(mob,lv,args.size()>pos?args.get(pos):null,false,dodge,flags);
        }
        if(action.equals("STEP") && Crownfall5eInitiative.enrolled(mob)
            && (args.size()==1 || (args.size()==2 && args.get(1).equalsIgnoreCase("DISENGAGE")))) {
            final boolean paid=args.size()==2;
            final String error=pay(mob,lv,paid,false);
            if(error!=null) return error;
            Crownfall5eInitiative.usedStepOfTheWind(mob);
            Crownfall5eElements2024.stepOfTheWind(mob);
            Crownfall5eMovement.addAction(mob,true);
            if(paid) Crownfall5eMovement.addAction(mob,false);
            return (paid?"Step of the Wind: you Dash and Disengage. ":"Step of the Wind: you Dash. ")
                +Crownfall5eMovement.status(mob);
        }
        if(action.equals("STEP") && (args.size()==2 || (args.size()==3 && args.get(2).equalsIgnoreCase("DISENGAGE"))))
            return move(mob,lv,args.get(1),true,args.size()==3,flags);
        return "Use 5E FOCUS [STRIKE|FLURRY|PATIENT <dir>|PATIENT DODGE [dir]|STEP <dir> [DISENGAGE]|UNCANNY [OFF]].";
    }

    private static boolean open(Room r,int dir) {
        return r!=null && dir>=0 && r.getRoomInDir(dir)!=null && r.getExitInDir(dir)!=null && r.getExitInDir(dir).isOpen();
    }
    private static String move(MOB mob,int lv,String direction,boolean dash,boolean paid,int flags) {
        if(mob.amDead() || mob.amDestroyed() || !CMLib.flags().isAliveAwakeMobile(mob,true)
            || mob.riding()!=null || Crownfall5eMobTopple2024.prone(mob))
            return "You need to be awake, mobile, unmounted and standing.";
        boolean combat=mob.isInCombat();
        if(direction==null) {
            if(!combat) return "Patient Defense requires combat.";
            String error=pay(mob,lv,true,true);
            return error==null?"Patient Defense: Dodge active for this window. "+status(mob,lv):error;
        }
        if(!combat && (!dash || paid)) return "Disengaging requires combat. Use 5E FOCUS STEP <direction> to dash.";
        if(combat && dash && !paid) return "Use STEP <direction> DISENGAGE to withdraw, or PATIENT <direction> for free.";
        if(direction.trim().isEmpty()) return "Choose a direction with an open exit.";
        int dir=CMLib.directions().getGoodDirectionCode(direction);
        if(!open(mob.location(),dir)) return "Choose a direction with an open exit.";
        Command first=CMClass.getCommand(combat?"Flee":"Run");
        Command second=dash?CMClass.getCommand("Run"):null;
        if(first==null || (dash && second==null) || !first.securityCheck(mob) || (dash && !second.securityCheck(mob)))
            return "The native movement command is unavailable.";
        String error=pay(mob,lv,paid,!dash&&paid);
        if(error!=null) return error;
        if(dash) Crownfall5eElements2024.stepOfTheWind(mob);
        if(Crownfall5eInitiative.enrolled(mob)) {
            if(dash)
            {
                Crownfall5eInitiative.usedStepOfTheWind(mob);
                Crownfall5eMovement.addAction(mob,true);
            }
            if(!dash || paid) Crownfall5eMovement.addAction(mob,false);
        }
        int moved=0;
        try {
            Room from=mob.location();
            first.execute(mob,new ArrayList<>(Arrays.asList(combat?"FLEE":"RUN",direction)),flags);
            if(mob.location()!=from && mob.location()!=null) {
                moved++;
                from=mob.location();
                if(dash && !mob.isInCombat() && !mob.amDead() && !mob.amDestroyed() && open(from,dir)) {
                    second.execute(mob,new ArrayList<>(Arrays.asList("RUN",direction)),flags);
                    if(mob.location()!=from && mob.location()!=null) moved++;
                }
            }
        } catch(java.io.IOException ex) { return "Movement interrupted. "+status(mob,lv); }
        return (dash?"Step of the Wind":"Patient Defense")+": "+moved+" room movement(s) completed. "+status(mob,lv);
    }
}
