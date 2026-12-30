package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import com.planet_ink.coffee_mud.Commands.Crownfall5e;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellSlots.CastResult;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;

public final class Crownfall5eEldritchKnight2024
{
    public static final String CLASS="ELDRITCH_KNIGHT";
    private static final String CANTRIP="CROWNFALL2024_KNIGHT_CANTRIP:";
    private static final String SPELL_SWAP="CROWNFALL2024_KNIGHT_SPELL_SWAP:";
    private static final String CANTRIP_SWAP="CROWNFALL2024_KNIGHT_CANTRIP_SWAP:";
    private static final String SHIELD_READY="CROWNFALL2024_KNIGHT_SHIELD_READY";
    private static final int[] PREPARED={0,0,0,3,4,4,4,5,6,6,7,8,8,9,10,10,11,11,11,12,13};
    private static final Map<MOB,Map<MOB,BooleanSupplier>> STRIKES=new WeakHashMap<>();
    private static final Map<MOB,WarMagic> READY=Collections.synchronizedMap(new WeakHashMap<>());
    private static final ThreadLocal<MOB> CASTING=new ThreadLocal<>();
    private static final ThreadLocal<MOB> REPLACING_ATTACK=new ThreadLocal<>();
    private static final Map<MOB,Long> CHARGE=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Long> NATIVE_SURGE=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,BooleanSupplier> SHIELD=Collections.synchronizedMap(new WeakHashMap<>());

    private static final class WarMagic
    {
        final int slot, attacks;
        final Spell spell;
        final List<String> args;
        final boolean after;

        WarMagic(final int slot, final int attacks, final Spell spell, final List<String> args)
        {
            this.slot=slot;
            this.attacks=attacks;
            this.spell=spell;
            after=!args.isEmpty() && args.get(0).equalsIgnoreCase("AFTER");
            this.args=new ArrayList<>(args.subList(after?1:0,args.size()));
        }
    }

    private Crownfall5eEldritchKnight2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null)
            || !CLASS.equals(Crownfall5eSubclasses.selected(mob))) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.FIGHTER && record.level>=3?record.level:0;
    }

    public static String spellClass(final MOB mob, final Crownfall5eCharacterData.Record record)
    {
        if(record.characterClass==null) return "";
        return record.characterClass==Crownfall5eCombat.CoreClass.FIGHTER && level(mob)>0?CLASS:record.characterClass.name();
    }

    static int preparationLimit(final int level) { return level>=3 && level<=20?PREPARED[level]:0; }
    static int cantripLimit(final int level) { return level>=10?3:level>=3?2:0; }

    static boolean wizardSpell(final Spell spell)
    { return spell!=null && (spell.availableTo("WIZARD") || Crownfall5eArchfey2024.MISTY.equals(spell.id)); }

    private static boolean eligible(final int level, final Spell spell)
    {
        return level>=3 && wizardSpell(spell)
            && spell.level<=Crownfall5eSpellSlots.maximumSlots(CLASS,level).length;
    }

    private static boolean cantrip(final MOB mob, final Spell spell)
    { return spell!=null && spell.level==0 && mob.findTattoo(CANTRIP+spell.id)!=null; }

    public static boolean knows(final MOB mob, final Spell spell)
    {
        return eligible(level(mob),spell) && (spell.level==0?cantrip(mob,spell):Crownfall5ePreparedSpells.isPrepared(mob,spell.id));
    }

    public static String learn(final MOB mob, final String id)
    {
        final int level=level(mob);
        final Spell spell=Crownfall5eSpellCatalog.find(id);
        if(!eligible(level,spell)) return "Choose a mapped Wizard spell at an available spell level.";
        synchronized(mob)
        {
            if(spell.level>0)
                return Crownfall5ePreparedSpells.prepare(mob,CLASS,level,spell.id)?spell.name+" is now prepared."
                    :"Your prepared spell choices are full or the spell is already prepared.";
            if(cantrip(mob,spell) || cantrips(mob).size()>=cantripLimit(level)) return "Your cantrip choices are full or you already know that cantrip.";
            mob.addTattoo(CANTRIP+spell.id);
            return spell.name+" is now an Eldritch Knight cantrip.";
        }
    }

    public static String replace(final MOB mob, final String from, final String to)
    {
        final int level=level(mob);
        final Spell old=Crownfall5eSpellCatalog.find(from), spell=Crownfall5eSpellCatalog.find(to);
        if(!knows(mob,old) || !eligible(level,spell) || (old.level==0)!=(spell.level==0))
            return "Choose a selected spell and a replacement of the same kind (cantrip or leveled spell).";
        synchronized(mob)
        {
            final String prefix=spell.level==0?CANTRIP_SWAP:SPELL_SWAP;
            final com.planet_ink.coffee_mud.Common.interfaces.Tattoo used=Crownfall5eCharacterData.findByName(mob,prefix);
            if(!knows(mob,old) || knows(mob,spell)) return "Choose a spell you have not selected.";
            if(level<4 || (used!=null && used.getTattooName().equalsIgnoreCase(prefix+level)))
                return "You can replace one cantrip and one prepared spell per Fighter level gained after level 3.";
            final String key=spell.level==0?CANTRIP:Crownfall5ePreparedSpells.PREFIX;
            if(!mob.delTattoo(key+old.id)) return "The original spell could not be replaced.";
            mob.addTattoo(key+spell.id);
            if(used!=null) mob.delTattoo(used.getTattooName());
            mob.addTattoo(prefix+level);
            return old.name+" replaced with "+spell.name+".";
        }
    }

    private static List<String> cantrips(final MOB mob)
    {
        final List<String> names=new ArrayList<>();
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(cantrip(mob,spell)) names.add(spell.name+" ("+spell.id+")");
        return names;
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Eldritch Knight features require Fighter level 3 and the Eldritch Knight subclass.";
        final List<String> cantrips=cantrips(mob);
        return "Eldritch Knight cantrips ("+cantrips.size()+"/"+cantripLimit(level)+"): "+cantrips+".\n"
            +Crownfall5ePreparedSpells.summary(mob,CLASS,level)+"\n"+Crownfall5eWarBond.status(mob);
    }

    static int replacementCost(final int level, final int slot, final Spell spell)
    {
        if(!eligible(level,spell) || (!spell.castingTime.equalsIgnoreCase("Action") && !spell.castingTime.equalsIgnoreCase("Action or ritual"))) return 0;
        if(level>=7 && spell.level==0 && slot==0) return 1;
        return level>=18 && spell.level>=1 && spell.level<=2 && slot>=spell.level && slot<=2?2:0;
    }

    public static String ready(final MOB mob, final int slot, final String id, final List<String> args)
    {
        final Spell spell=Crownfall5eSpellCatalog.find(id);
        final int cost=replacementCost(level(mob),slot,spell);
        if(cost==0 || !knows(mob,spell)) return "Choose a known action cantrip at level 7+, or a prepared level 1 or 2 action spell at level 18+.";
        READY.put(mob,new WarMagic(slot,cost,spell,args));
        return "War Magic readied: "+spell.name+" will replace "+cost+" attack(s) on your next Attack action.";
    }

    public static String cancel(final MOB mob)
    { READY.remove(mob); return "War Magic declaration cleared."; }

    public static boolean replacing(final MOB mob) { return REPLACING_ATTACK.get()==mob; }

    static int replaceAttack(final MOB mob, final MOB target, final boolean after)
    {
        final WarMagic plan=READY.get(mob);
        if(plan==null || plan.after!=after || replacementCost(level(mob),plan.slot,plan.spell)!=plan.attacks || !READY.remove(mob,plan)) return 0;
        final com.planet_ink.coffee_mud.Commands.interfaces.Command registered=CMClass.getCommand("Crownfall5e");
        if(!(registered instanceof Crownfall5e)) return 0;
        final Crownfall5e command=(Crownfall5e)registered;
        final List<String> args=new ArrayList<>();
        Collections.addAll(args,"5E","CAST",Integer.toString(plan.slot),plan.spell.id);
        args.addAll(plan.args);
        if(plan.args.isEmpty() && plan.spell.resolvedDamage && target!=null) args.add(target.name(mob));
        final MOB previous=REPLACING_ATTACK.get();
        REPLACING_ATTACK.set(mob);
        try { return command.warMagicCast(mob,args)?plan.attacks:0; }
        finally
        {
            if(previous==null) REPLACING_ATTACK.remove();
            else REPLACING_ATTACK.set(previous);
        }
    }

    static void strike(final MOB source, final MOB target, final Weapon weapon)
    {
        if(weapon==null || weapon.weaponClassification()==Weapon.CLASS_NATURAL || level(source)<10
            || target.amDead() || target.location()!=source.location()) return;
        final BooleanSupplier managed=Crownfall5eInitiative.masteryBoundary(source,true);
        final long until=Crownfall5eActiveFeatures.round()+2;
        synchronized(STRIKES)
        {
            final Map<MOB,BooleanSupplier> marks=STRIKES.computeIfAbsent(source,key->new WeakHashMap<>());
            marks.values().removeIf(boundary->!boundary.getAsBoolean());
            marks.put(target,managed==null?()->Crownfall5eActiveFeatures.round()<until:managed);
        }
    }

    static boolean disadvantage(final MOB target)
    {
        final MOB caster=CASTING.get();
        if(caster==null) return false;
        synchronized(STRIKES)
        {
            final Map<MOB,BooleanSupplier> marks=STRIKES.get(caster);
            if(marks==null) return false;
            final BooleanSupplier boundary=marks.remove(target);
            if(boundary==null || !boundary.getAsBoolean()) return false;
        }
        target.tell("Eldritch Strike imposes disadvantage on your save.");
        return true;
    }

    static boolean disadvantage(final MOB source, final MOB target)
    { return CASTING.get()==source && disadvantage(target); }

    public static boolean invoke(final MOB mob, final BooleanSupplier cast)
    { return withCaster(mob,cast::getAsBoolean); }

    static <T> T withCaster(final MOB mob, final Supplier<T> cast)
    {
        final MOB outer=CASTING.get();
        if(level(mob)>=10) CASTING.set(mob);
        else CASTING.remove();
        try { return cast.get(); }
        finally
        {
            if(outer==null) CASTING.remove();
            else CASTING.set(outer);
        }
    }
    public static void nativeSurge(final MOB mob)
    {
        if(level(mob)>=15) NATIVE_SURGE.put(mob,Crownfall5eActiveFeatures.round());
    }

    private static long window(final MOB mob)
    {
        final long owned=Crownfall5eInitiative.ownedTurn(mob);
        return owned>0?owned:-1-Crownfall5eActiveFeatures.round();
    }

    public static synchronized String charge(final MOB mob, final int steps)
    {
        if(level(mob)<15) return "Arcane Charge requires Eldritch Knight level 15.";
        final long owned=Crownfall5eInitiative.ownedTurn(mob), window=window(mob);
        if(owned<0 || (owned>0?!Crownfall5eInitiative.surgeUsed(mob):!Long.valueOf(Crownfall5eActiveFeatures.round()).equals(NATIVE_SURGE.get(mob))))
            return "Use Action Surge this turn before Arcane Charge.";
        if(Long.valueOf(window).equals(CHARGE.get(mob))) return "You already used Arcane Charge with this Action Surge.";
        if(!shift(mob,steps)) return "Choose a visible combat position within 30 feet.";
        CHARGE.put(mob,window);
        return "Arcane Charge teleports you "+Math.abs(steps*5)+" feet.";
    }

    private static boolean shift(final MOB mob, final int steps)
    {
        if(steps==0 || steps< -6 || steps>6 || !canAct(mob)) return false;
        final Room room=mob.location();
        final MOB foe=mob.getVictim();
        if(room==null || foe==null || foe.location()!=room || !CMLib.flags().canBeSeenBy(foe,mob)) return false;
        final int from=Crownfall5eMobTopple2024.range(mob,foe);
        final int to=from+steps;
        if(from<0 || to<0 || to>room.maxRange()) return false;
        final CMMsg msg=CMClass.getMsg(mob,null,CMClass.getAbility("Spell_Teleport"),CMMsg.MSG_OK_VISUAL|CMMsg.MASK_MAGIC,
            "<S-NAME> teleport(s) to a new combat position.");
        if(!room.okMessage(mob,msg) || mob.location()!=room || foe.location()!=room || mob.getVictim()!=foe
            || Crownfall5eMobTopple2024.range(mob,foe)!=from || to>room.maxRange()) return false;
        mob.setRangeToTarget(to);
        if(foe.getVictim()==mob) foe.setRangeToTarget(to);
        mob.recoverPhyStats(); foe.recoverPhyStats();
        room.send(mob,msg);
        return true;
    }

    public static String mistyStep(final MOB mob, final int slot, final int steps)
    {
        if(!knows(mob,Crownfall5eSpellCatalog.find(Crownfall5eArchfey2024.MISTY)) || slot<2) return "Prepare Misty Step and choose a slot of level 2 or higher.";
        if(!canAct(mob)) return "You cannot cast Misty Step right now.";
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
            final CastResult result=Crownfall5eSpellSlots.castWithSlot(mob,CLASS,level(mob),slot,()->shift(mob,steps));
            if(result==CastResult.NO_SLOT) return "You have no level "+slot+" spell slots remaining.";
            if(result==CastResult.TURN_LIMIT) return "You can expend only one spell slot to cast a spell per turn.";
            if(result==CastResult.NOT_YOUR_TURN) return "Wait for your Crownfall turn.";
            if(result==CastResult.INVOKE_FAILED) return "Choose a visible combat position within 30 feet for Misty Step.";
            Crownfall5eClassSpell.spendBonus(mob,use);
            Crownfall5eRest.cast(mob,null);
            return "Misty Step teleports you "+Math.abs(steps*5)+" feet.";
        }
    }

    private static boolean canAct(final MOB mob)
    {
        return !Crownfall5eConditions.incapacitated(mob) && CMLib.flags().isAliveAwakeMobile(mob,true);
    }

    public static String shieldMode(final MOB mob, final boolean enabled)
    {
        if(!knows(mob,Crownfall5eSpellCatalog.find("Spell_Shield"))) return "Prepare Shield before readying its reaction.";
        if(enabled) mob.addTattoo(SHIELD_READY);
        else mob.delTattoo(SHIELD_READY);
        return "Shield reaction is "+(enabled?"readied.":"off.");
    }

    static int shieldArmor(final MOB mob)
    {
        final BooleanSupplier active=SHIELD.get(mob);
        if(active==null) return 0;
        if(active.getAsBoolean()) return 5;
        SHIELD.remove(mob,active);
        return 0;
    }

    static boolean blocksHit(final MOB mob, final int total, final int ac)
    {
        return total>=ac && total<ac+5 && shieldArmor(mob)==0 && shield(mob);
    }

    static boolean blocksMissile(final MOB mob, final Object tool)
    {
        return tool instanceof com.planet_ink.coffee_mud.Abilities.interfaces.Ability
            && ((com.planet_ink.coffee_mud.Abilities.interfaces.Ability)tool).ID().equals("Spell_MagicMissile")
            && (shieldArmor(mob)>0 || shield(mob));
    }

    private static boolean shield(final MOB mob)
    {
        if(mob.findTattoo(SHIELD_READY)==null || !knows(mob,Crownfall5eSpellCatalog.find("Spell_Shield"))
            || !canAct(mob) || Crownfall5eConcentration.isCastingRitual(mob)) return false;
        synchronized(mob)
        {
            final long round=Crownfall5eActiveFeatures.round();
            try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.REACTION,false))
            {
                if(use==null || !Crownfall5eAbjurer2024.reactionReady(mob,use)) return false;
                for(final Crownfall5eSpellSlots.Slot slot:Crownfall5eSpellSlots.load(mob,CLASS,level(mob)))
                {
                    if(slot.current==0) continue;
                    final CastResult result=Crownfall5eSpellSlots.castReactionWithSlot(mob,CLASS,level(mob),slot.level,()->{
                        final Room room=mob.location();
                        if(room==null) return false;
                        final CMMsg msg=CMClass.getMsg(mob,mob,CMClass.getAbility("Spell_Shield"),CMMsg.MSG_CAST_VERBAL_SPELL,null);
                        return Crownfall5eInitiative.invokeReactionSpell(mob,()->{
                            if(!room.okMessage(mob,msg) || msg.value()>0) return false;
                            room.send(mob,msg);
                            return true;
                        });
                    });
                    if(result!=CastResult.CAST && result!=CastResult.SPEND_FAILED) return false;
                    final BooleanSupplier active=Crownfall5eInitiative.masteryBoundary(mob,false);
                    SHIELD.put(mob,active!=null?active:()->Crownfall5eActiveFeatures.round()==round);
                    Crownfall5eAbjurer2024.spendReaction(mob,use);
                    mob.tell("Shield uses your reaction and a level "+slot.level+" slot.");
                    return true;
                }
            }
        }
        return false;
    }
}
