package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.Proxy;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Budget;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

public final class Crownfall5eInitiativeTest
{
    private static void check(final boolean result, final String message)
    {
        if(!result) throw new AssertionError(message);
    }

    private static Room room()
    {
        return (Room)Proxy.newProxyInstance(Room.class.getClassLoader(),new Class<?>[]{Room.class},
            (proxy,method,args)->null);
    }

    private static MOB combatant(final Room room, final String name, final int dexterity)
    {
        final CharStats stats=(CharStats)Proxy.newProxyInstance(CharStats.class.getClassLoader(),
            new Class<?>[]{CharStats.class},(proxy,method,args)->dexterity);
        return (MOB)Proxy.newProxyInstance(MOB.class.getClassLoader(),new Class<?>[]{MOB.class},
            (proxy,method,args)->{
                switch(method.getName())
                {
                case "hashCode": return System.identityHashCode(proxy);
                case "equals": return proxy==args[0];
                case "Name": return name;
                case "location": return room;
                case "charStats": return stats;
                case "tattoos": return java.util.Collections.enumeration(java.util.Collections.emptyList());
                case "isMonster":
                case "amDead":
                case "amDestroyed": return false;
                case "findTattooStartsWith":
                case "tell": return null;
                default: throw new AssertionError(method.getName());
                }
            });
    }

    public static void main(final String[] args)
    {
        final Crownfall5eMovement.Allowance movement=new Crownfall5eMovement.Allowance();
        check(movement.spend(30,15) && movement.spend(30,10) && !movement.spend(30,10),
            "standing and crawling share movement with other steps");
        movement.dash();
        check(movement.remaining(30)==35 && movement.remaining(20)==15,"Dash and current Speed share one allowance");
        movement.disengage();
        check(movement.disengaged() && !new Crownfall5eMovement.Allowance().disengaged(),"Disengage expires with the turn");
        check(Crownfall5eMovement.crossesReach(0,0,false) && !Crownfall5eMovement.crossesReach(1,0,false),
            "a normal melee threat provokes only when a step leaves its reach");
        check(!Crownfall5eMovement.crossesReach(0,1,false) && Crownfall5eMovement.crossesReach(1,1,false)
            && Crownfall5eMovement.crossesReach(0,1,true) && !Crownfall5eMovement.crossesReach(-1,1,true),
            "extended reach and room exits use the last known distance");

        final Budget budget=new Budget();
        check(budget.reserve(Cost.MAGIC)==Cost.ACTION && budget.reserve(Cost.ACTION)==null,
            "Magic and Attack reserve the same regular action");
        budget.finish(Cost.ACTION,false);
        check(budget.reserve(Cost.ACTION)==Cost.ACTION,"a blocked action releases its reservation");
        budget.finish(Cost.ACTION,true);
        check(budget.reserve(Cost.BONUS)==Cost.BONUS,"an action leaves the bonus action available");
        budget.finish(Cost.BONUS,true);
        check(budget.reserve(Cost.BONUS)==null,"bonus features share one budget");
        check(budget.reserve(Cost.SURGE)==Cost.SURGE,"Action Surge may grant an extra action");
        budget.finish(Cost.SURGE,true);
        check(budget.reserve(Cost.MAGIC)==null && budget.reserve(Cost.ACTION)==Cost.SURGE_ACTION,
            "the additional Action Surge action cannot be used for Magic");
        budget.finish(Cost.SURGE_ACTION,true);
        check(budget.reserve(Cost.SURGE)==null && budget.reserve(Cost.ACTION)==null,"Action Surge is once per turn");
        check(budget.reserve(Cost.REACTION)==Cost.REACTION,"reactions have an independent budget");
        budget.finish(Cost.REACTION,true);
        check(budget.reserve(Cost.REACTION)==null,"reactions are limited until the budget refreshes");

        final Room room=room();
        final MOB first=combatant(room,"First",16);
        final MOB second=combatant(room,"Second",10);
        final MOB late=combatant(room,"Late",18);
        final MOB outsider=combatant(room,"Outsider",10);
        final MOB remote=combatant(room(),"Remote",10);
        check(Crownfall5eInitiative.allowAttack(first,second),"native attacks are unaffected");
        Crownfall5eInitiative.enter(first,remote,3,20);
        check(!Crownfall5eInitiative.enrolled(first),"cannot enroll across rooms");

        final String opening=Crownfall5eInitiative.enter(first,second,10,13);
        check(opening.contains("Round 1. Turn: First") && opening.contains("First (13), Second (13)"),
            "Dexterity contributes to initiative and ties follow enrollment order");
        check(Crownfall5eInitiative.openingRound(first,second) && Crownfall5eInitiative.beforeFirstTurn(first,second),
            "Assassinate grants advantage before the target's first turn");
        final long firstTurn=Crownfall5eInitiative.ownedTurn(first);
        final BooleanSupplier untilStart=Crownfall5eInitiative.masteryBoundary(first,false);
        final BooleanSupplier untilEnd=Crownfall5eInitiative.masteryBoundary(first,true);
        check(Crownfall5eInitiative.claimMastery(first,Crownfall5eWeaponMastery2024.Mastery.NICK)
            && !Crownfall5eInitiative.claimMastery(first,Crownfall5eWeaponMastery2024.Mastery.NICK),
            "Nick can trigger only once in the owner's turn");
        check(firstTurn>0 && Crownfall5eInitiative.ownedTurn(second)<0,"only the current combatant owns the turn");
        Crownfall5eInitiative.activateDodge(first);
        check(Crownfall5eInitiative.allowAttack(first,second),"the current combatant can attack an enrolled target");
        check(!Crownfall5eInitiative.allowAttack(second,first),"off-turn attacks are blocked");
        check(!Crownfall5eInitiative.allowAttack(first,outsider),"managed attacks stay within the roster");
        check(!Crownfall5eInitiative.allowAttack(outsider,first),"outsiders cannot attack a participant");
        Crownfall5eInitiative.endTurn(second);
        check(Crownfall5eInitiative.ownedTurn(first)==firstTurn,"off-turn commands cannot advance combat");
        final String joined=Crownfall5eInitiative.enter(late,second,20,1);
        check(joined.contains("joins round 2") && Crownfall5eInitiative.ownedTurn(late)<0,
            "a late arrival joins the next round even when it rolls highest");

        final Crownfall5eActionTiming2024.State timing=new Crownfall5eActionTiming2024.State();
        check(timing.beginSlotCast(1,firstTurn),"the first owned turn allows a slotted cast");
        timing.finishSlotCast(1,firstTurn,true);
        check(!timing.beginSlotCast(10,firstTurn),"passing wall-clock time does not reopen the same turn");
        check(Crownfall5eInitiative.endTurn(first).contains("Round 1. Turn: Second"),"end turn advances within the round");
        check(Crownfall5eInitiative.openingRound(first,second) && !Crownfall5eInitiative.beforeFirstTurn(first,second),
            "the target's turn ends attack advantage while the first-round damage window stays open");
        check(Crownfall5eInitiative.dodging(first),"Dodge lasts through another combatant's turn");
        check(untilStart.getAsBoolean() && untilEnd.getAsBoolean(),"mastery tokens survive the source's current turn");
        check(!timing.beginSlotCast(10,Crownfall5eInitiative.ownedTurn(first)),"off-turn casts remain blocked");
        check(Crownfall5eInitiative.endTurn(second).contains("Round 2. Turn: Late"),"round wraps to highest initiative");
        check(!Crownfall5eInitiative.openingRound(first,second)
            && !Crownfall5eInitiative.beforeFirstTurn(first,second),"round two ends both Assassinate windows");
        check(Crownfall5eInitiative.leave(late) && Crownfall5eInitiative.ownedTurn(first)>firstTurn,
            "removing the active combatant advances to the next valid entry");
        check(!Crownfall5eInitiative.dodging(first),"Dodge expires at the start of the dodging creature's next turn");
        check(!untilStart.getAsBoolean() && untilEnd.getAsBoolean(),"Sap expires at the start and Vex lasts through the next turn");
        check(Crownfall5eInitiative.claimMastery(first,Crownfall5eWeaponMastery2024.Mastery.NICK),
            "Nick refreshes at the explicit turn boundary");
        check(timing.beginSlotCast(1,Crownfall5eInitiative.ownedTurn(first)),
            "a new explicit turn reopens slotted casting in the same wall-clock window");
        Crownfall5eInitiative.endTurn(first);
        check(!untilEnd.getAsBoolean(),"Vex expires at the end of the source's next turn");
        Crownfall5eInitiative.leave(second);
        check(Crownfall5eInitiative.ownedTurn(first)==0,"initiative closes when fewer than two combatants remain");
        check(Crownfall5eThief2024.jumpDistance(8,18,false)==9 && Crownfall5eThief2024.jumpDistance(18,10,true)==18,
            "Second-Story Work can use Dexterity and halves standing jump distance");
        check(Crownfall5eThiefItems.scrollDC(0)==0 && Crownfall5eThiefItems.scrollDC(1)==0
            && Crownfall5eThiefItems.scrollDC(6)==16,"Use Magic Device scroll thresholds");
        check(Crownfall5eAssassin2024.openingBonus(2,true)==0 && Crownfall5eAssassin2024.openingBonus(3,true)==3
            && Crownfall5eAssassin2024.openingBonus(17,true)==17 && Crownfall5eAssassin2024.openingBonus(17,false)==0,
            "Assassinate adds Rogue level to first-round Sneak Attack damage");
        final long hour=java.util.concurrent.TimeUnit.HOURS.toNanos(1);
        check(!Crownfall5eAssassin2024.studyComplete(hour-1) && Crownfall5eAssassin2024.studyComplete(hour),
            "Masterful Mimicry requires one full hour of study");
        System.out.println("Crownfall5eInitiativeTest passed");
    }
}
