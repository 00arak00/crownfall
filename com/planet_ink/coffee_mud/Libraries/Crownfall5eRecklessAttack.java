package com.planet_ink.coffee_mud.Libraries;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eBrutalStrike2024.*;

/** Transient 2024 Barbarian choices. No persistent readiness or exposure tattoos. */
public final class Crownfall5eRecklessAttack {
    private static final Map<MOB,Turn> turns=new WeakHashMap<>();
    private static final Map<MOB,Turn> initiativeTurns=new WeakHashMap<>();
    private static final Effects<MOB> effects=new Effects<>();
    private Crownfall5eRecklessAttack() {}

    private static synchronized Turn turn(MOB mob) {
        final Map<MOB,Turn> states=Crownfall5eInitiative.enrolled(mob)?initiativeTurns:turns;
        return states.computeIfAbsent(mob,k->new Turn());
    }
    private static long choiceTurn(final MOB mob) {
        final long owned=Crownfall5eInitiative.ownedTurn(mob);
        return owned==0?Crownfall5eActiveFeatures.round():owned;
    }
    private static int level(MOB mob) {
        if(mob==null) return 0;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return r.characterClass==Crownfall5eCombat.CoreClass.BARBARIAN?r.level:0;
    }
    public static boolean eligible(MOB mob) { return level(mob)>=2; }
    public static String ready(MOB mob) {
        if(!eligible(mob)) return "Reckless Attack requires Barbarian level 2.";
        if(!turn(mob).arm(choiceTurn(mob),null))
            return "Choose Reckless Attack before your first attack roll on your turn.";
        return "Reckless Attack readied. Strength attacks gain advantage on your turn. Enemies gain advantage against you until your next turn.";
    }
    public static String cancel(MOB mob) {
        if(mob==null) return "No character.";
        turn(mob).cancel();
        return "Pending Reckless Attack and Brutal Strike cleared. Existing exposure lasts until your next turn.";
    }
    public static String brutal(MOB mob, List<String> args) {
        final int lv=level(mob);
        if(lv<9) return "Brutal Strike requires Barbarian level 9.";
        if(args.size()==1 && args.get(0).equalsIgnoreCase("OFF")) return cancel(mob);
        final String usage="5E BRUTAL FORCEFUL[:0-3] or HAMSTRING; STAGGERING and SUNDERING at 13, two different blows at 17. 5E BRUTAL OFF cancels readiness.";
        if(args.size()<1 || args.size()>2) return usage;
        final Choice selected;
        try {
            final Blow[] options=new Blow[2];
            int steps=0;
            for(int i=0;i<args.size();i++) {
                String[] parts=args.get(i).toUpperCase(Locale.ROOT).split(":",-1);
                options[i]=Blow.valueOf(parts[0]);
                if(parts.length>1) {
                    if(parts.length!=2 || options[i]!=Blow.FORCEFUL || !parts[1].matches("[0-3]")) return usage;
                    steps=Integer.parseInt(parts[1]);
                }
            }
            selected=new Choice(lv,options[0],options[1],steps);
        } catch(IllegalArgumentException ex) { return usage; }
        if(!turn(mob).arm(choiceTurn(mob),selected))
            return "Choose Brutal Strike on your turn before committing the attack.";
        return "Reckless Attack and Brutal Strike readied: "+selected.first
            +(selected.second==null?"":" + "+selected.second)
            +(selected.followSteps==0?"":"; follow up to "+selected.followSteps*5+" feet")
            +". Your next eligible Strength attack gives up advantage.";
    }
    static Roll attack(MOB source, int level, boolean strength, boolean eligible, boolean disadvantage, long now) {
        final long owned=Crownfall5eInitiative.ownedTurn(source);
        return turn(source).attack(owned==0?now:owned,level,strength,eligible,disadvantage);
    }
    static synchronized boolean exposed(MOB defender,long now) {
        final boolean managed=Crownfall5eInitiative.enrolled(defender);
        final Turn state=(managed?initiativeTurns:turns).get(defender);
        return state!=null && state.exposed(managed?Crownfall5eInitiative.lastOwnedTurn(defender):now);
    }
    static int sundering(MOB attacker,MOB defender,long now) {
        return effects.attackBonus(attacker,defender,now);
    }
    public static boolean staggeredSave(MOB defender) { return effects.nextSave(defender); }
    public static boolean blocksOpportunity(MOB defender) {
        return effects.blocksOpportunity(defender,Crownfall5eActiveFeatures.round());
    }
    static void delivered(MOB source, MOB target, Choice choice, long now) {
        if(choice==null || source.amDead() || target.amDead() || source.amDestroyed() || target.amDestroyed()
               || source.location()==null || source.location()!=target.location()) return;
        effects.hit(source,target,choice,now,Crownfall5eInitiative.masteryBoundary(source,false));
        if(choice.has(Blow.HAMSTRING)) Crownfall5eMobMovementMastery2024.hamstring(source,target,now);
        if(choice.has(Blow.FORCEFUL)) Crownfall5eMobMovementMastery2024.forceful(source,target,choice.followSteps);
        if(choice.has(Blow.STAGGERING)) {
            Crownfall5eInitiative.suppressOpportunity(target,source);
            target.tell("Staggering Blow: your next saving throw has disadvantage.");
        }
        if(choice.has(Blow.SUNDERING)) target.tell("Sundering Blow: the next attack against you by another creature gains +5 before the Barbarian's next turn.");
    }
    public static int advantage(int first,int second) {
        return Math.max(Math.max(1,Math.min(20,first)),Math.max(1,Math.min(20,second)));
    }
}
