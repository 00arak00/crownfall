package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Armor;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.Collections;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;

/** First live 5e class-feature adapters: Barbarian Rage and resource-backed healing. */
public final class Crownfall5eActiveFeatures
{
    // Legacy tattoo was an unlimited duration marker. Do not treat it as active in 2024.
    private static final String RAGE="CROWNfall5E_RAGE:ACTIVE";
    private static final long ROUND_ORIGIN=System.nanoTime();
    private static final Map<MOB,Crownfall5eActionTiming2024.State> TIMING=
        Collections.synchronizedMap(new WeakHashMap<MOB,Crownfall5eActionTiming2024.State>());
    private Crownfall5eActiveFeatures() {}

    public static long round() {
        return (System.nanoTime()-ROUND_ORIGIN)/Crownfall5eActionTiming2024.ROUND_NANOS;
    }
    /** Called while holding the MOB monitor. The state is not persisted across restart. */
    static Crownfall5eActionTiming2024.State timing(final MOB mob) {
        Crownfall5eActionTiming2024.State s=TIMING.get(mob);
        if(s==null) { s=new Crownfall5eActionTiming2024.State(); TIMING.put(mob,s); }
        return s;
    }
    private static boolean canAct(final MOB mob) {
        return mob!=null && !Crownfall5eConditions.incapacitated(mob)
            && CMLib.flags().isAliveAwakeMobile(mob,true);
    }
    private static boolean checkRage(final MOB mob, final Crownfall5eActionTiming2024.State s, final long now) {
        if(!s.raging(now)) { s.endRage(); return false; }
        if(Crownfall5eCharacterData.load(mob).characterClass!=Crownfall5eCombat.CoreClass.BARBARIAN) { s.endRage(); return false; }
        final boolean unconscious=mob.amDead() || mob.amDestroyed() || Crownfall5eConditions.downed(mob) || CMLib.flags().isSleeping(mob);
        if(!s.checkRage(now,isWearingHeavyArmor(mob),!canAct(mob),unconscious)) return false;
        if(!s.usesInitiativeRage() && !s.persistent()) bindRage(mob,s);
        return true;
    }
    private static void bindRage(final MOB mob, final Crownfall5eActionTiming2024.State state) {
        final long turn=Crownfall5eInitiative.ownedTurn(mob);
        if(turn>0) state.bindRage(turn,Crownfall5eInitiative.masteryBoundary(mob,true));
    }
    public static boolean isRaging(final MOB mob) {
        if(mob==null) return false;
        synchronized(mob) {
            final Crownfall5eActionTiming2024.State s=TIMING.get(mob);
            return s!=null && checkRage(mob,s,round());
        }
    }

    public static boolean isWearingHeavyArmor(final MOB mob)
    {
        if(mob==null) return false;
        for(final Enumeration<Item> e=mob.items();e.hasMoreElements();)
        {
            final Item item=e.nextElement();
            if((item instanceof Armor)&&item.amWearingAt(Wearable.WORN_TORSO))
            {
                final Crownfall5eCombat.ArmorProfile profile=Crownfall5eCombat.armorProfileForID(item.ID());
                if((profile!=null)&&(profile.dexterityRule==Crownfall5eCombat.ArmorDexterityRule.HEAVY)) return true;
            }
        }
        return false;
    }

    public static String activateRage(final MOB mob)
    {
        if(mob==null) return "No character.";
        synchronized(mob) {
            final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
            if((r.characterClass!=Crownfall5eCombat.CoreClass.BARBARIAN)||(r.level<1)||r.level>20)
                return "Rage is available only to Barbarian characters.";
            if(!canAct(mob)) return "You cannot act right now.";
            if(isWearingHeavyArmor(mob)) return "You cannot enter a Rage while wearing heavy armor.";
            final long now=round();
            final Crownfall5eActionTiming2024.State s=timing(mob);
            if(checkRage(mob,s,now)) return "You are already raging. Use 5E RAGE EXTEND if needed.";
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(use==null) return "Rage was not activated.";
                if(!use.managed() && !s.bonusAvailable(now)) return "You have already used your bonus action this round.";
                if(!Crownfall5eResourceLedger2024.spend(mob,"Barbarian","Rage",r.level,1))
                    return "You have no Rage uses remaining.";
                s.startRage(now,r.level,use.managed());
                bindRage(mob,s);
                use.spend();
            }
            Crownfall5eConcentration.onRage(mob);
            clearLegacyRage(mob);
            return "You enter a Rage. Strength-based weapon and unarmed attacks gain +"+Crownfall5eFeatures.rageDamage(r.level)
                +" damage. Maintain your Rage by attacking or using 5E RAGE EXTEND.";
        }
    }
    public static String extendRage(final MOB mob) {
        if(mob==null) return "No character.";
        synchronized(mob) {
            final long now=round();
            final Crownfall5eActionTiming2024.State s=TIMING.get(mob);
            if(s==null || !checkRage(mob,s,now)) return "You are not currently raging.";
            if(!canAct(mob)) return "You cannot act right now.";
            if(s.persistent()) return "Persistent Rage does not require extension.";
            final long turn=Crownfall5eInitiative.ownedTurn(mob);
            if(s.usesInitiativeRage()? !s.canExtendOnTurn(now,turn) : !s.canExtend(now))
                return "Rage cannot be extended again this turn.";
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(use==null) return "Rage was not extended.";
                if(s.usesInitiativeRage()) bindRage(mob,s);
                else if(!(use.managed()?s.extendByAttackOrSave(now):s.extendByBonus(now)))
                    return "You have already used your bonus action this round.";
                use.spend();
            }
            return "You extend your Rage for another round.";
        }
    }
    /** Called for a resolved hostile attack roll, including a miss. */
    public static void onRageAttackRoll(final MOB attacker, final MOB defender) {
        if(attacker==null || defender==null || attacker==defender || !attacker.mayIFight(defender)) return;
        synchronized(attacker) {
            final Crownfall5eActionTiming2024.State s=TIMING.get(attacker);
            final long now=round();
            if(s!=null && checkRage(attacker,s,now)) {
                if(s.usesInitiativeRage()) {
                    if(s.canExtendOnTurn(now,Crownfall5eInitiative.ownedTurn(attacker))) bindRage(attacker,s);
                } else s.extendByAttackOrSave(now);
            }
        }
    }
    public static String endRage(final MOB mob) {
        if(mob==null) return "No character.";
        synchronized(mob) {
            final boolean active=isRaging(mob);
            clearRage(mob);
            return active ? "Your Rage ends." : "You are not currently raging.";
        }
    }
    private static void clearLegacyRage(final MOB mob) {
        Tattoo t=mob.findTattoo(RAGE);
        while(t!=null) { mob.delTattoo(t.getTattooName()); t=mob.findTattoo(RAGE); }
    }
    public static void clearRage(final MOB mob) {
        if(mob==null) return;
        synchronized(mob) {
            final Crownfall5eActionTiming2024.State s=TIMING.get(mob);
            if(s!=null) s.endRage(); // Do not refund the bonus action.
            clearLegacyRage(mob);
        }
    }

    /** Applies to a Strength-based weapon attack or unarmed strike. */
    public static int rageDamageBonus(final MOB mob, final Weapon weapon)
    {
        if((mob==null)||(weapon==null)||(!isRaging(mob))) return 0;
        if(Crownfall5eCombat.attackAbilityCode(mob,weapon)!=com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_STRENGTH) return 0;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if(r.characterClass!=Crownfall5eCombat.CoreClass.BARBARIAN) return 0;
        return rageDamageBonusForAttack(true,r.level,true,true);
    }

    public static int rageDamageBonusForAttack(final boolean raging, final int barbarianLevel,
                                                final boolean melee, final boolean strengthBased)
    {
        if((!raging)||(!melee)||(!strengthBased)) return 0;
        return Crownfall5eFeatures.rageDamage(barbarianLevel);
    }

    public static int rageResistanceDamage(final boolean raging, final int damageType, final int damage)
    {
        if((damage<=0)||(!raging)) return damage;
        if((damageType==Weapon.TYPE_BASHING)||(damageType==Weapon.TYPE_PIERCING)||(damageType==Weapon.TYPE_SLASHING)||(damageType==Weapon.TYPE_SHOOT))
            return damage/2; // 5e resistance rounds down.
        return damage;
    }

    public static int resistRageDamage(final MOB defender, final int damageType, final int damage)
    {
        return rageResistanceDamage(isRaging(defender),damageType,damage);
    }


    /** 2014 Rogue Sneak Attack progression: one additional d6 every two Rogue levels. */
    public static int sneakAttackDice(final int rogueLevel)
    {
        if(rogueLevel<1) return 0;
        return (Math.min(20,rogueLevel)+1)/2;
    }

    /** Pure eligibility helper used by tests and the live combat adapter. */
    public static boolean sneakAttackEligible(final boolean isRogue, final boolean qualifyingWeapon,
                                               final boolean allyEngagingTarget, final boolean alreadyUsedThisTurn)
    {
        return isRogue && qualifyingWeapon && allyEngagingTarget && (!alreadyUsedThisTurn);
    }

    /**
     * Apply 2014 Sneak Attack damage when the Rogue uses a finesse or ranged weapon
     * and a conscious ally is engaged with the same target at melee range.
     * CoffeeMud does not expose a 5-foot grid; rangeToTarget()==0 is the conservative
     * melee-adjacency proxy. The once-per-turn guard is keyed to the attacker's
     * current MOB tick, the closest native combat-turn boundary available here.
     */
    public static int sneakAttackDamageBonus(final MOB attacker, final MOB target,
                                              final Weapon weapon, final boolean critical)
    {
        if((attacker==null)||(target==null)||(weapon==null)||(attacker.location()==null)
        ||(attacker.location()!=target.location())) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(attacker);
        if((record.characterClass!=Crownfall5eCombat.CoreClass.ROGUE)||(record.level<1)) return 0;
        final Crownfall5eCombat.WeaponProfile profile=Crownfall5eCombat.weaponProfileForID(weapon.ID());
        final boolean qualifyingWeapon=(weapon.weaponClassification()==Weapon.CLASS_RANGED)
            ||(weapon.weaponClassification()==Weapon.CLASS_THROWN)
            ||((profile!=null)&&profile.finesse);
        if(!qualifyingWeapon) return 0;

        boolean allyEngagingTarget=false;
        final Set<MOB> group=attacker.getGroupMembers(new HashSet<MOB>());
        final Room room=attacker.location();
        for(int i=0;i<room.numInhabitants();i++)
        {
            final MOB ally=room.fetchInhabitant(i);
            if((ally!=null)&&(ally!=attacker)&&(ally!=target)&&group.contains(ally)
            &&ally.isInCombat()&&(ally.getVictim()==target)&&(ally.rangeToTarget()==0)
            &&(!ally.amDead())&&(!ally.amDestroyed()))
            {
                allyEngagingTarget=true;
                break;
            }
        }

        final String tick=String.valueOf(attacker.lastTickedDateTime());
        final String prefix="CROWNfall5E_SNEAK_USED:";
        final Tattoo used=attacker.findTattooStartsWith(prefix);
        final boolean alreadyUsed=(used!=null)&&(used.getTattooName().substring(prefix.length()).equals(tick));
        if(!sneakAttackEligible(true,qualifyingWeapon,allyEngagingTarget,alreadyUsed)) return 0;

        Tattoo old=attacker.findTattooStartsWith(prefix);
        while(old!=null)
        {
            attacker.delTattoo(old.getTattooName());
            old=attacker.findTattooStartsWith(prefix);
        }
        attacker.addTattoo(prefix+tick);
        final int dice=sneakAttackDice(record.level)*(critical?2:1);
        return com.planet_ink.coffee_mud.core.CMLib.dice().roll(dice,6,0);
    }


    private static final String BARDIC_INSPIRATION="CROWNfall5E_BARDIC_INSP:";

    /**
     * Bard grants one inspiration die to another visible creature in the same
     * room. Same-room range is a conservative approximation of the 2014 60 ft
     * range because CoffeeMud does not model tactical distances in rooms.
     */
    public static String grantBardicInspiration(final MOB bard, final MOB target)
    {
        if((bard==null)||(target==null)||(bard.location()==null)||(bard.location()!=target.location()))
            return "Bardic Inspiration requires a target in the same room.";
        if(bard==target)
            return "Bardic Inspiration must be granted to another creature.";
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(bard);
        if((r.characterClass!=Crownfall5eCombat.CoreClass.BARD)||(r.level<1))
            return "Bardic Inspiration is available only to Bards.";
        if(target.amDead()||target.amDestroyed())
            return "You cannot inspire a defeated creature.";
        if(target.findTattooStartsWith(BARDIC_INSPIRATION)!=null)
            return target.name()+" already has an unused Bardic Inspiration die.";
        final int cha=bard.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CHARISMA);
        final String die=Crownfall5eFeatures.bardicDie(r.level);
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(bard,Crownfall5eInitiative.Cost.BONUS,true))
        {
            if(use==null) return "Bardic Inspiration was not granted.";
            if(!Crownfall5eFeatureData.spend(bard,r.characterClass.name(),r.level,cha,"Bardic Inspiration",1))
                return "You have no Bardic Inspiration uses remaining.";
            target.addTattoo(BARDIC_INSPIRATION+die);
            use.spend();
        }
        target.tell(bard.name()+" inspires you. Your next attack roll can add "+die+".");
        return "You grant "+target.name()+" Bardic Inspiration ("+die+"). It applies to their next attack roll.";
    }

    /** Consume the die on the next non-natural-1 attack roll; returns the rolled bonus. */
    public static int consumeBardicInspirationBonus(final MOB recipient)
    {
        if(recipient==null) return 0;
        final Tattoo t=recipient.findTattooStartsWith(BARDIC_INSPIRATION);
        if(t==null) return 0;
        final String name=t.getTattooName();
        recipient.delTattoo(name);
        final String die=name.substring(BARDIC_INSPIRATION.length()).toUpperCase(java.util.Locale.ROOT);
        int sides=0;
        if(die.equals("1D6")) sides=6;
        else if(die.equals("1D8")) sides=8;
        else if(die.equals("1D10")) sides=10;
        else if(die.equals("1D12")) sides=12;
        return (sides==0)?0:com.planet_ink.coffee_mud.core.CMLib.dice().roll(1,sides,0);
    }

    public static boolean shouldSpendBardicInspiration(final int baseAttackTotal, final int targetAC)
    {
        return baseAttackTotal<targetAC;
    }

    public static int bardicInspirationBonus(final int d20Roll, final int dieRoll)
    {
        if((d20Roll<=1)||(d20Roll>=20)) return 0;
        return Math.max(0,dieRoll);
    }

    public static boolean validBardicInspirationTarget(final boolean sameRoom, final boolean self,
                                                       final boolean targetAlive, final boolean alreadyInspired)
    {
        return sameRoom && (!self) && targetAlive && (!alreadyInspired);
    }

    /** 2024 Fighter Second Wind: level-scaled uses, healing 1d10 + fighter level. */
    public static int tacticalMind(final MOB mob,final int total,final int dc) {
        if(mob==null) return 0;
        synchronized(mob) {
            final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
            if(r.characterClass!=Crownfall5eCombat.CoreClass.FIGHTER || r.level<2 || r.level>20 || !canAct(mob)) return 0;
            if(!Crownfall5eFighterTactics2024.mindEligible(r.level,total,dc,Crownfall5eResourceLedger2024.current(mob,"Fighter","Second Wind",r.level))) return 0;
            final int die=CMLib.dice().roll(1,10,0);
            if(!Crownfall5eFighterTactics2024.mindSucceeds(total,dc,die)) return -die;
            return Crownfall5eResourceLedger2024.spend(mob,"Fighter","Second Wind",r.level,1)?die:0;
        }
    }
    public static int useSecondWind(final MOB mob) { return useSecondWind(mob,0); }
    public static int useSecondWind(final MOB mob,final int shiftSteps)
    {
        if(mob==null) return -1;
        synchronized(mob) {
            final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
            if(r.characterClass!=Crownfall5eCombat.CoreClass.FIGHTER || r.level<1 || r.level>20) return -1;
            if(!canAct(mob)) return -3;
            final int missing=Math.max(0,mob.maxState().getHitPoints()-mob.curState().getHitPoints());
            if(shiftSteps!=0 && !Crownfall5eMobMovementMastery2024.canShift(mob,r.level,shiftSteps)) return -4;
            final long now=round();
            final Crownfall5eActionTiming2024.State s=timing(mob);
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(use==null) return -6;
                if(!use.managed() && !s.bonusAvailable(now)) return -2;
                if(!Crownfall5eResourceLedger2024.spend(mob,"Fighter","Second Wind",r.level,1)) return 0;
                if(!use.managed()) s.spendBonus(now);
                use.spend();
            }
            final int roll=CMLib.dice().roll(1,10,0)+r.level;
            final int healed=Math.min(missing,roll);
            if(healed>0) mob.curState().adjHitPoints(healed,mob.maxState());
            if(shiftSteps!=0) Crownfall5eMobMovementMastery2024.shift(mob,r.level,shiftSteps);
            return healed==0?-5:healed;
        }
    }

    /** Paladin Lay on Hands: spend points to restore the same number of HP to a creature in the same room. */
    public static int useLayOnHands(final MOB paladin, final MOB target, final int amount)
    {
        if(amount<=0) return -2;
        if((paladin==null)||(target==null)||(paladin.location()==null)||(paladin.location()!=target.location())) return -4;
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(paladin);
        if(r.characterClass!=Crownfall5eCombat.CoreClass.PALADIN) return -1;
        final int missing=Math.max(0,target.maxState().getHitPoints()-target.curState().getHitPoints());
        if(missing<=0) return -5;
        if(amount>missing) return -3;
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(paladin,Crownfall5eInitiative.Cost.BONUS,true))
        {
            if(use==null) return -6;
            if(!Crownfall5eFeatureData.spend(paladin,r.characterClass.name(),r.level,
                    paladin.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CHARISMA),"Lay on Hands",amount)) return 0;
            Crownfall5eConditions.heal(target,amount);
            use.spend();
        }
        return amount;
    }

    /** Backward-compatible self-heal overload. */
    public static int useLayOnHands(final MOB mob, final int amount)
    {
        return useLayOnHands(mob,mob,amount);
    }

    /** Pure validation helper for the point-for-point Lay on Hands rule. */
    public static boolean validLayOnHandsAmount(final int amount, final int missingHP)
    {
        return (amount>0)&&(missingHP>0)&&(amount<=missingHP);
    }
}
