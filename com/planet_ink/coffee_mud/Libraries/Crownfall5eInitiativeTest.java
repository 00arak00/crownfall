package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.Proxy;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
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
                case "Name": return name;
                case "location": return room;
                case "charStats": return stats;
                case "isMonster":
                case "amDead":
                case "amDestroyed": return false;
                case "tell": return null;
                default: throw new AssertionError(method.getName());
                }
            });
    }

    public static void main(final String[] args)
    {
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
        final long firstTurn=Crownfall5eInitiative.ownedTurn(first);
        check(firstTurn>0 && Crownfall5eInitiative.ownedTurn(second)<0,"only the current combatant owns the turn");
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
        check(!timing.beginSlotCast(10,Crownfall5eInitiative.ownedTurn(first)),"off-turn casts remain blocked");
        check(Crownfall5eInitiative.endTurn(second).contains("Round 2. Turn: Late"),"round wraps to highest initiative");
        check(Crownfall5eInitiative.leave(late) && Crownfall5eInitiative.ownedTurn(first)>firstTurn,
            "removing the active combatant advances to the next valid entry");
        check(timing.beginSlotCast(1,Crownfall5eInitiative.ownedTurn(first)),
            "a new explicit turn reopens slotted casting in the same wall-clock window");
        Crownfall5eInitiative.leave(second);
        check(Crownfall5eInitiative.ownedTurn(first)==0,"initiative closes when fewer than two combatants remain");
        System.out.println("Crownfall5eInitiativeTest passed");
    }
}
