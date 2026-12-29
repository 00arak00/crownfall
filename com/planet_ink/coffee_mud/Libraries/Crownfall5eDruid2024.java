package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.Items.interfaces.Armor;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Races.interfaces.Race;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Environmental;
import com.planet_ink.coffee_mud.core.interfaces.Physical;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;

public final class Crownfall5eDruid2024
{
    public static final String WISP="Spell_CrownfallStarryWisp";
    private static final String WARDEN="CROWNFALL5E_WARDEN", MAGICIAN="CROWNFALL5E_MAGICIAN:";
    private static final String FURY="CROWNFALL5E_ELEMENTAL_FURY:";
    private static final String WISP_LIGHT="Crownfall5eWispLight";
    private static final Map<MOB,Long> RECHARGED=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Long> STRIKES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,WeakReference<MOB>> COMPANIONS=Collections.synchronizedMap(new WeakHashMap<>());

    private Crownfall5eDruid2024() {}

    static int level(final MOB mob)
    {
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.DRUID?record.level:0;
    }

    static int maximum(final int level) { return level>=17?4:level>=6?3:level>=2?2:0; }

    static int current(final MOB mob, final int level)
    {
        for(final Crownfall5eFeatureData.Entry entry:Crownfall5eFeatureData.load(mob,"DRUID",level,0))
            if(Crownfall5eWildShape.POOL.equals(entry.name)) return entry.current;
        return 0;
    }

    static boolean spend(final MOB mob, final int level, final int amount)
    {
        return Crownfall5eFeatureData.spend(mob,"DRUID",level,0,Crownfall5eWildShape.POOL,amount);
    }

    static int recover(final MOB mob, final int level)
    {
        return Crownfall5eFeatureData.restore(mob,"DRUID",level,0,Crownfall5eWildShape.POOL,1);
    }

    public static void learnDruidic(final MOB mob)
    {
        if(level(mob)==0 || mob.fetchAbility("Druidic")!=null) return;
        final Ability language=CMClass.getAbility("Druidic");
        if(language!=null)
        {
            language.setProficiency(100);
            mob.addAbility(language);
        }
    }

    public static String order(final MOB mob, final String choice, final String cantrip)
    {
        if(level(mob)==0) return "Primal Order requires a Druid.";
        synchronized(mob)
        {
            if(mob.findTattoo(WARDEN)!=null || Crownfall5eCharacterData.findByName(mob,MAGICIAN)!=null)
                return "Your Primal Order is already selected.";
            if(choice.equalsIgnoreCase("WARDEN") && cantrip==null)
            {
                mob.addTattoo(WARDEN);
                learnDruidic(mob);
                return "Primal Order: Warden. You gain Medium armor training and Martial weapon proficiency.";
            }
            if(choice.equalsIgnoreCase("MAGICIAN"))
            {
                final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(cantrip);
                if(spell==null || spell.level!=0 || !spell.availableTo("DRUID"))
                    return "Choose a mapped Druid cantrip such as Spell_ProduceFlame or "+WISP+".";
                mob.addTattoo(MAGICIAN+spell.id);
                learnDruidic(mob);
                return "Primal Order: Magician. You gain "+spell.name+" and a Wisdom bonus to Arcana and Nature checks.";
            }
            return "Use 5E DRUID ORDER WARDEN or ORDER MAGICIAN <cantrip ID>.";
        }
    }

    public static boolean grantsCantrip(final MOB mob, final String id)
    {
        return level(mob)>0 && mob.findTattoo(MAGICIAN+id)!=null;
    }

    public static int magicianBonus(final MOB mob, final Crownfall5eCombat.Skill skill)
    {
        return (skill==Crownfall5eCombat.Skill.ARCANA || skill==Crownfall5eCombat.Skill.NATURE) && level(mob)>0
            && Crownfall5eCharacterData.findByName(mob,MAGICIAN)!=null ? Math.max(1,wisdom(mob)) : 0;
    }

    private static int wisdom(final MOB mob)
    {
        return Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_WISDOM));
    }

    static boolean weaponProficiency(final MOB mob, final Weapon weapon)
    {
        return mob.findTattoo(WARDEN)!=null || !Crownfall5eCleric2024.martialWeapon(weapon);
    }

    public static boolean armorBlocksSpells(final MOB mob)
    {
        if(level(mob)==0) return false;
        final boolean warden=mob.findTattoo(WARDEN)!=null;
        for(final Enumeration<Item> items=mob.items();items.hasMoreElements();)
        {
            final Item item=items.nextElement();
            if(!(item instanceof Armor) || !item.amWearingAt(Wearable.WORN_TORSO)) continue;
            final Crownfall5eCombat.ArmorProfile armor=Crownfall5eCombat.armorProfileForID(item.ID());
            if(armor!=null && (armor.dexterityRule==Crownfall5eCombat.ArmorDexterityRule.HEAVY
                || (armor.dexterityRule==Crownfall5eCombat.ArmorDexterityRule.MEDIUM && !warden))) return true;
        }
        return false;
    }

    public static boolean canCastShaped(final MOB mob, final Crownfall5eSpellCatalog.Spell spell)
    {
        if(!Crownfall5eWildShape.active(mob)) return true;
        // The mapped Druid spells have no priced or consumed material components.
        return spell!=null && spell.availableTo("DRUID") && Crownfall5eBeastSpells.mayCastInWildShape(
            "DRUID",level(mob),true,false,false,false);
    }

    private static long turn(final MOB mob)
    {
        final long managed=Crownfall5eInitiative.ownedTurn(mob);
        return managed==0?Long.MIN_VALUE+Crownfall5eActiveFeatures.round():managed;
    }

    public static String resurgence(final MOB mob, final int slot, final boolean toSlot)
    {
        final int level=level(mob);
        if(level<5) return "Wild Resurgence requires Druid level 5.";
        if(!Crownfall5eInitiative.allowAction(mob) || Crownfall5eConditions.incapacitated(mob)) return null;
        synchronized(mob)
        {
            if(toSlot)
            {
                if(current(mob,level)<1) return "No Wild Shape use is available.";
                if(!Crownfall5eSpellSlots.createResurgenceSlot(mob,level)) return "The level-1 slot exchange returns after a long rest.";
                spend(mob,level,1);
                return "Wild Resurgence creates one level-1 spell slot.";
            }
            if(current(mob,level)>0) return "You can regain a use this way only when Wild Shape is empty.";
            final long key=turn(mob);
            if(Long.valueOf(key).equals(RECHARGED.get(mob))) return "You already used this exchange on this turn.";
            if(!Crownfall5eSpellSlots.spend(mob,"DRUID",level,slot)) return "Choose an available spell slot.";
            recover(mob,level);
            RECHARGED.put(mob,Long.valueOf(key));
            return "Wild Resurgence restores one Wild Shape use.";
        }
    }

    public static String natureMagician(final MOB mob, final int uses)
    {
        final int level=level(mob);
        if(level<20) return "Nature Magician requires Druid level 20.";
        if(!Crownfall5eInitiative.allowAction(mob) || Crownfall5eConditions.incapacitated(mob)) return null;
        synchronized(mob)
        {
            if(uses<1 || uses>maximum(level) || current(mob,level)<uses) return "Choose from one to four available Wild Shape uses.";
            if(!Crownfall5eSpellSlots.createNatureSlot(mob,level,2*uses)) return "Nature Magician returns after a long rest.";
            spend(mob,level,uses);
            return "Nature Magician creates one level-"+(2*uses)+" spell slot.";
        }
    }

    static void onLongRest(final MOB mob, final int level)
    {
        Crownfall5eWildShape.onLongRest(mob,level);
        dismiss(mob);
    }

    static void dismiss(final MOB mob)
    {
        final WeakReference<MOB> reference=COMPANIONS.remove(mob);
        final MOB companion=reference==null?null:reference.get();
        if(companion!=null && !companion.amDestroyed()) companion.destroy();
    }

    public static void leaveWorld(final MOB mob)
    {
        Crownfall5eWildShape.end(mob);
        dismiss(mob);
    }

    public static String companion(final MOB mob, final int slot)
    {
        final int level=level(mob);
        if(level<2) return "Wild Companion requires Druid level 2.";
        if(slot<0) return "Choose SHAPE or an available spell slot.";
        if(!Crownfall5eClassSpell.canCast(mob)) return null;
        if(Crownfall5eWildShape.active(mob) && level<18) return "Wild Companion needs Beast Spells in Wild Shape.";
        final BooleanSupplier summon=()->summon(mob);
        synchronized(mob)
        {
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.MAGIC,true))
            {
                if(use==null) return null;
                if(slot==0)
                {
                    if(current(mob,level)<1) return "No Wild Shape use remains.";
                    if(!summon.getAsBoolean()) return "Your companion could not arrive.";
                    spend(mob,level,1);
                    use.spend();
                    Crownfall5eRest.cast(mob,null);
                    return "You summon a fey Wild Companion using one Wild Shape use.";
                }
                final Crownfall5eSpellSlots.CastResult result=Crownfall5eSpellSlots.castWithSlot(mob,"DRUID",level,slot,summon);
                if(Crownfall5eClassSpell.occurred(result))
                {
                    use.spend();
                    Crownfall5eRest.cast(mob,null);
                    mob.tell("You summon a fey Wild Companion.");
                }
                return Crownfall5eClassSpell.feedback(result,slot,"Wild Companion");
            }
        }
    }

    private static boolean summon(final MOB mob)
    {
        final Room room=mob.location();
        final Race cat=CMClass.getRace("Cat");
        if(room==null || cat==null) return false;
        final CMMsg msg=CMClass.getMsg(mob,null,null,CMMsg.MSG_OK_VISUAL,"A fey companion appears beside <S-NAME>.");
        if(!room.okMessage(mob,msg)) return false;
        final MOB pet=CMClass.getMOB("GenMob");
        if(pet==null) return false;
        pet.setName("a fey cat");
        pet.setDisplayText("A fey cat waits here.");
        pet.baseCharStats().setMyRace(cat);
        cat.startRacing(pet,false);
        pet.baseState().setHitPoints(2);
        pet.basePhyStats().setRejuv(PhyStats.NO_REJUV);
        pet.setSavable(false);
        pet.addTattoo("SYSTEM_SUMMONED");
        pet.addTattoo("CROWNFALL5E_CREATURE_TYPE:FEY");
        final Ability guard=new StdAbility()
        {
            @Override public String ID() { return "Crownfall5eFeyCompanion"; }

            @Override public boolean okMessage(final Environmental host, final CMMsg message)
            {
                return message.source()!=affecting() || (message.targetMinor()!=CMMsg.TYP_WEAPONATTACK
                    && !message.targetMajor(CMMsg.MASK_MALICIOUS));
            }
        };
        guard.makeNonUninvokable();
        guard.setSavable(false);
        pet.addEffect(guard);
        pet.recoverCharStats();
        pet.recoverPhyStats();
        pet.recoverMaxState();
        pet.resetToMaxState();
        pet.bringToLife(room,true);
        pet.setStartRoom(null);
        CMLib.commands().postFollow(pet,mob,true);
        if(pet.amFollowing()!=mob)
        {
            pet.destroy();
            return false;
        }
        dismiss(mob);
        COMPANIONS.put(mob,new WeakReference<>(pet));
        room.send(mob,msg);
        return true;
    }

    public static String fury(final MOB mob, final String choice)
    {
        if(level(mob)<7) return "Elemental Fury requires Druid level 7.";
        final String option=choice.toUpperCase(Locale.ROOT);
        if(!option.matches("POTENT|COLD|FIRE|LIGHTNING|THUNDER")) return "Use POTENT, COLD, FIRE, LIGHTNING, or THUNDER.";
        synchronized(mob)
        {
            final com.planet_ink.coffee_mud.Common.interfaces.Tattoo current=Crownfall5eCharacterData.findByName(mob,FURY);
            if(current!=null)
            {
                final boolean priorPotent=current.getTattooName().endsWith(":POTENT");
                if(priorPotent!=option.equals("POTENT")) return "Your Elemental Fury option is already selected.";
                mob.delTattoo(current.getTattooName());
            }
            mob.addTattoo(FURY+option);
            return "Elemental Fury: "+option+".";
        }
    }

    static int strikeType(final MOB mob)
    {
        if(mob.findTattoo(FURY+"COLD")!=null) return Weapon.TYPE_FROSTING;
        if(mob.findTattoo(FURY+"FIRE")!=null) return Weapon.TYPE_BURNING;
        if(mob.findTattoo(FURY+"LIGHTNING")!=null) return Weapon.TYPE_STRIKING;
        if(mob.findTattoo(FURY+"THUNDER")!=null) return Weapon.TYPE_SONICING;
        return -1;
    }

    static int primalStrike(final MOB mob, final boolean critical)
    {
        final int type=strikeType(mob);
        if(type<0) return 0;
        final int level=level(mob);
        if(level<7 || Crownfall5eInitiative.ownedTurn(mob)<0) return 0;
        final long key=turn(mob);
        synchronized(STRIKES)
        {
            if(Long.valueOf(key).equals(STRIKES.get(mob))) return 0;
            STRIKES.put(mob,Long.valueOf(key));
        }
        final int damage=CMLib.dice().roll((level>=15?2:1)*(critical?2:1),8,0);
        mob.tell("Primal Strike adds "+damage+" elemental damage.");
        return damage;
    }

    private static final class WispLight extends StdAbility
    {
        final BooleanSupplier active;
        WispLight(final BooleanSupplier active) { this.active=active; }
        @Override public String ID() { return WISP_LIGHT; }
        @Override public String name() { return "Starry Wisp light"; }
        @Override public void affectPhyStats(final Physical host, final PhyStats stats)
        {
            if(active.getAsBoolean())
                stats.setDisposition((stats.disposition()&~PhyStats.IS_INVISIBLE)|PhyStats.IS_LIGHTSOURCE);
        }
        @Override public boolean tick(final Tickable ticking, final int tickID)
        {
            if(active.getAsBoolean()) return true;
            unInvoke();
            return false;
        }
        @Override public void unInvoke()
        {
            final Physical host=affecting();
            super.unInvoke();
            if(host!=null) host.recoverPhyStats();
        }
    }

    public static boolean starryWisp(final MOB caster, final MOB target, final String cls, final int level)
    {
        final boolean potent="DRUID".equals(cls) && level>=7 && caster.findTattoo(FURY+"POTENT")!=null;
        final int range=potent && level>=15?72:12;
        if(!Crownfall5eSpellcasting.inSpellRange(caster,target,range) || !CMLib.flags().canBeSeenBy(target,caster)
        || !caster.mayIFight(target))
        {
            caster.tell("Starry Wisp needs a visible creature within range.");
            return false;
        }
        final Room room=caster.location();
        final CMMsg msg=CMClass.getMsg(caster,target,null,CMMsg.MSG_OK_VISUAL,"<S-NAME> launch(es) a mote of light at <T-NAMESELF>.");
        if(!room.okMessage(caster,msg)) return false;
        room.send(caster,msg);
        final int score=caster.charStats().getStat(Crownfall5eSpellcasting.abilityStat(cls));
        final boolean advantage=(Crownfall5eZealot2024.inspired(caster) || Crownfall5eRanger2024.unseenInCombat(caster,target) || Crownfall5eFeyStep2024.obscures(target,caster))
            && !Crownfall5eRogueFeatures.suppressesAttackAdvantage(target) && !Crownfall5eClockwork2024.inTrance(target);
        final boolean disadvantage=Crownfall5eFeyStep2024.obscures(caster,target) || Crownfall5eMobTopple2024.range(caster,target)==0
            || Crownfall5eMartialConditions.attacksHaveDisadvantage(caster) || Crownfall5eMobTopple2024.prone(caster)
            || Crownfall5eRanger2024.unseenInCombat(target,caster);
        final Crownfall5eWildMagic2024.Roll rolled=Crownfall5eWildMagic2024.roll(caster,Crownfall5eDiviner2024.Test.ATTACK,advantage,disadvantage,null);
        final int roll=rolled.natural;
        int bonus=Crownfall5eSpellcasting.spellAttackBonus(cls,level,score)+rolled.modifier;
        final int ac=Crownfall5eCombat.armorClass(target);
        if(roll!=1 && !Crownfall5eSpellcasting.spellAttackHits(roll,bonus,ac))
            bonus+=Crownfall5eActiveFeatures.consumeBardicInspirationBonus(caster);
        if(!Crownfall5eSpellcasting.attackLands(caster,target,roll,bonus,ac))
        {
            caster.tell("Starry Wisp misses.");
            return true;
        }
        final int dice=level>=17?4:level>=11?3:level>=5?2:1;
        final int damage=Math.max(0,CMLib.dice().roll(dice*(roll==20?2:1),8,potent?wisdom(caster):0));
        final Ability light=target.fetchEffect(WISP_LIGHT);
        if(light!=null) light.unInvoke();
        final BooleanSupplier boundary=Crownfall5eInitiative.masteryBoundary(caster,true);
        final long window=Crownfall5eActiveFeatures.round()+1;
        final Ability glow=new WispLight(boundary==null?()->Crownfall5eActiveFeatures.round()<=window:boundary);
        glow.setSavable(false);
        target.addEffect(glow);
        target.recoverPhyStats();
        CMLib.combat().postDamage(caster,target,null,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_JUSTICE,
            Weapon.TYPE_LASERING,"Starry Wisp <DAMAGES> <T-NAME>.");
        return true;
    }
}
