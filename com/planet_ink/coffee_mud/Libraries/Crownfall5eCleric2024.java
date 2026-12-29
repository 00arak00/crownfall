package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.Directions;

public final class Crownfall5eCleric2024
{
    public static final String FLAME="Spell_CrownfallSacredFlame";
    private static final String PROTECTOR="CROWNFALL5E_PROTECTOR", THAUMATURGE="CROWNFALL5E_THAUMATURGE:";
    private static final String STRIKES="CROWNFALL5E_BLESSED_STRIKES:";
    private static final Map<MOB,Long> STRIKE_TURNS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final String POOL="Channel Divinity";
    private static final Map<MOB,Turn> TURNED=Collections.synchronizedMap(new WeakHashMap<>());

    private static final class Turn
    {
        final WeakReference<MOB> source;
        final long expiry=System.currentTimeMillis()+60_000L;

        Turn(final MOB cleric) { source=new WeakReference<>(cleric); }
    }

    private Crownfall5eCleric2024() {}

    static int level(final MOB mob)
    {
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return r.characterClass==Crownfall5eCombat.CoreClass.CLERIC?r.level:0;
    }

    private static int wisdom(final MOB mob) { return mob.charStats().getStat(CharStats.STAT_WISDOM); }

    public static String order(final MOB mob, final String name, final String cantrip)
    {
        if(level(mob)<1) return "Divine Order requires a Cleric.";
        synchronized(mob)
        {
            if(mob.findTattoo(PROTECTOR)!=null || Crownfall5eCharacterData.findByName(mob,THAUMATURGE)!=null)
                return "Your Divine Order is already selected.";
            if(name.equalsIgnoreCase("PROTECTOR") && cantrip==null)
            {
                mob.addTattoo(PROTECTOR);
                return "Divine Order: Protector. You gain Martial weapon proficiency and Heavy armor training.";
            }
            if(name.equalsIgnoreCase("THAUMATURGE"))
            {
                final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(cantrip);
                if(spell==null || spell.level!=0 || !spell.availableTo("CLERIC"))
                    return "Choose a mapped Cleric cantrip such as Spell_Light or "+FLAME+".";
                mob.addTattoo(THAUMATURGE+spell.id);
                return "Divine Order: Thaumaturge. You gain "+spell.name+" and a Wisdom bonus to Arcana and Religion checks.";
            }
            return "Use 5E CLERIC ORDER PROTECTOR or ORDER THAUMATURGE <cantrip ID>.";
        }
    }

    private static boolean protector(final MOB mob) { return mob.findTattoo(PROTECTOR)!=null; }

    public static boolean heavyArmorBlocksSpells(final MOB mob)
    {
        return level(mob)>0 && !protector(mob) && Crownfall5eActiveFeatures.isWearingHeavyArmor(mob);
    }

    static boolean weaponProficiency(final MOB mob, final Weapon weapon)
    {
        return protector(mob) || !martialWeapon(weapon);
    }

    static boolean martialWeapon(final Weapon weapon)
    {
        if(weapon==null || Crownfall5eCombat.weaponProfileForID(weapon.ID())==null) return false;
        switch(weapon.ID().toLowerCase(Locale.ROOT))
        {
        case "shortsword": case "scimitar": case "rapier": case "longsword": case "sabre": case "sword":
        case "katana": case "battleaxe": case "warhammer": case "trident": case "greatsword": case "twohandedsword":
        case "claymore": case "greataxe": case "glaive": case "halberd": case "stdbow":
            return true;
        default: return false;
        }
    }

    public static int thaumaturgeBonus(final MOB mob, final Crownfall5eCombat.Skill skill)
    {
        if((skill!=Crownfall5eCombat.Skill.ARCANA && skill!=Crownfall5eCombat.Skill.RELIGION) || level(mob)==0
        || Crownfall5eCharacterData.findByName(mob,THAUMATURGE)==null) return 0;
        return Math.max(1,Crownfall5eCombat.abilityModifier(wisdom(mob)));
    }

    public static boolean grantsCantrip(final MOB mob, final String id)
    {
        return level(mob)>0 && mob.findTattoo(THAUMATURGE+id)!=null;
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "This feature requires a Cleric.";
        if(level<2) return "Channel Divinity unlocks at Cleric level 2.";
        for(final Crownfall5eFeatureData.Entry entry:Crownfall5eFeatureData.load(mob,"CLERIC",level,0))
            if(POOL.equals(entry.name)) return POOL+" "+entry.current+"/"+entry.maximum+".";
        return "Channel Divinity is unavailable.";
    }

    public static String chooseStrikes(final MOB cleric, final String requested)
    {
        if(level(cleric)<7) return "Blessed Strikes requires Cleric level 7.";
        final String option=requested.toUpperCase(Locale.ROOT);
        if(!option.equals("POTENT") && !option.equals("RADIANT") && !option.equals("NECROTIC"))
            return "Choose POTENT, RADIANT, or NECROTIC.";
        synchronized(cleric)
        {
            if(Crownfall5eCharacterData.findByName(cleric,STRIKES)!=null) return "Your Blessed Strikes choice is already recorded.";
            cleric.addTattoo(STRIKES+option);
            return "Blessed Strikes: "+option+".";
        }
    }

    static boolean necroticStrike(final MOB mob)
    {
        return mob.findTattoo(STRIKES+"NECROTIC")!=null;
    }

    static int divineStrike(final MOB cleric, final boolean critical)
    {
        final int level=level(cleric);
        if(level<7 || !(cleric.findTattoo(STRIKES+"RADIANT")!=null || necroticStrike(cleric))) return 0;
        final long turn=Crownfall5eInitiative.ownedTurn(cleric);
        if(turn<0) return 0;
        final long key=turn==0 ? -1-Crownfall5eActiveFeatures.round() : turn;
        synchronized(STRIKE_TURNS)
        {
            if(Long.valueOf(key).equals(STRIKE_TURNS.get(cleric))) return 0;
            STRIKE_TURNS.put(cleric,key);
        }
        final int amount=CMLib.dice().roll((level>=14?2:1)*(critical?2:1),8,0);
        cleric.tell("Divine Strike adds "+amount+(necroticStrike(cleric)?" necrotic damage.":" radiant damage."));
        return amount;
    }

    static int sparkDice(final int level) { return level>=18?4:level>=13?3:level>=7?2:1; }

    private static void energy(final MOB cleric, final MOB target, final int damage, final boolean necrotic, final String effect)
    {
        CMLib.combat().postDamage(cleric,target,null,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_JUSTICE,
            necrotic?Weapon.TYPE_CORRUPTING:Weapon.TYPE_LASERING,effect+" <DAMAGES> <T-NAME>.");
    }

    public static String spark(final MOB cleric, final MOB target, final String mode)
    {
        final int level=level(cleric);
        if(level<2) return "Divine Spark requires Cleric level 2.";
        final boolean heal=mode.equalsIgnoreCase("HEAL"), necrotic=mode.equalsIgnoreCase("NECROTIC");
        if(!heal && !necrotic && !mode.equalsIgnoreCase("RADIANT")) return "Choose HEAL, NECROTIC, or RADIANT.";
        if(!Crownfall5eSpellcasting.inSpellRange(cleric,target,6) || !CMLib.flags().canBeSeenBy(target,cleric)
        || (!heal && !cleric.mayIFight(target))) return "Choose another visible creature within 30 feet.";
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(cleric,Crownfall5eInitiative.Cost.MAGIC,true))
        {
            if(use==null || Crownfall5eConditions.incapacitated(cleric)) return null;
            synchronized(cleric)
            {
                if(!Crownfall5eFeatureData.spend(cleric,"CLERIC",level,0,POOL,1)) return "No Channel Divinity uses remain.";
            }
            use.spend();
            final int points=Math.max(0,CMLib.dice().roll(sparkDice(level),8,Crownfall5eCombat.abilityModifier(wisdom(cleric))));
            if(heal)
            {
                final int before=target.curState().getHitPoints();
                Crownfall5eConditions.heal(target,points);
                return "Divine Spark restores "+(target.curState().getHitPoints()-before)+" HP to "+target.name()+".";
            }
            final int dc=Crownfall5eSpellcasting.spellSaveDC("CLERIC",level,wisdom(cleric));
            final boolean save=Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.CONSTITUTION,dc)>=dc;
            energy(cleric,target,save?points/2:points,necrotic,"Divine Spark");
            return "Divine Spark resolves against "+target.name()+".";
        }
    }

    public static String turnUndead(final MOB cleric, final java.util.List<String> names)
    {
        final int level=level(cleric);
        if(level<2) return "Turn Undead requires Cleric level 2.";
        final Room room=cleric.location();
        if(room==null) return "Choose nearby Undead.";
        final java.util.Set<MOB> targets=new java.util.LinkedHashSet<>();
        if(names.isEmpty())
        {
            for(int i=0;i<room.numInhabitants();i++)
            {
                final MOB mob=room.fetchInhabitant(i);
                if(undeadTarget(cleric,mob)) targets.add(mob);
            }
        }
        else
        {
            for(final String name:names)
            {
                final MOB mob=room.fetchInhabitant(name.trim());
                if(!undeadTarget(cleric,mob)) return "Choose Undead within 30 feet, separated by +.";
                targets.add(mob);
            }
        }
        if(targets.isEmpty()) return "No eligible Undead within 30 feet.";
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(cleric,Crownfall5eInitiative.Cost.MAGIC,true))
        {
            if(use==null || Crownfall5eConditions.incapacitated(cleric)) return null;
            synchronized(cleric)
            {
                if(!Crownfall5eFeatureData.spend(cleric,"CLERIC",level,0,POOL,1)) return "No Channel Divinity uses remain.";
            }
            use.spend();
            final int dc=Crownfall5eSpellcasting.spellSaveDC("CLERIC",level,wisdom(cleric));
            final int sear=level>=5?CMLib.dice().roll(Math.max(1,Crownfall5eCombat.abilityModifier(wisdom(cleric))),8,0):0;
            int affected=0;
            for(final MOB target:targets)
            {
                if(Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.WISDOM,dc,true)>=dc) continue;
                if(sear>0) energy(cleric,target,sear,false,"Sear Undead");
                if(target.amDead() || target.amDestroyed()) continue;
                TURNED.put(target,new Turn(cleric));
                Crownfall5eConcentration.onIncapacitated(target);
                Crownfall5eRest.interrupt(target,"Turn Undead");
                target.tell("You are Frightened and Incapacitated by Turn Undead.");
                affected++;
            }
            return "Turn Undead affects "+affected+" of "+targets.size()+" targets.";
        }
    }

    private static boolean undeadTarget(final MOB cleric, final MOB target)
    {
        return Crownfall5eSpellcasting.inSpellRange(cleric,target,6) && CMLib.flags().isUndead(target) && cleric.mayIFight(target);
    }

    private static MOB turningSource(final MOB target)
    {
        final Turn turn=TURNED.get(target);
        if(turn==null) return null;
        final MOB cleric=turn.source.get();
        if(cleric==null || turn.expiry<=System.currentTimeMillis() || cleric.amDead() || cleric.amDestroyed()
        || Crownfall5eConditions.downed(cleric) || Crownfall5eMartialConditions.incapacitated(cleric)
        || TURNED.containsKey(cleric) || !CMLib.flags().isAliveAwakeMobile(cleric,true))
        {
            TURNED.remove(target,turn);
            return null;
        }
        return cleric;
    }

    public static boolean turned(final MOB target) { return turningSource(target)!=null; }
    static void damaged(final MOB target) { TURNED.remove(target); }

    static void fleeTurn(final MOB target)
    {
        final MOB cleric=turningSource(target);
        final Room room=target.location();
        if(cleric==null || room==null || cleric.location()!=room || target.riding()!=null
        || Crownfall5eAuraOfProtection.fearImmunity(target)) return;
        for(int dir=Directions.NUM_DIRECTIONS()-1;dir>=0;dir--)
        {
            if(room.getRoomInDir(dir)!=null && room.getExitInDir(dir)!=null && room.getExitInDir(dir).isOpen()
            && CMLib.tracking().walk(target,dir,true,false,true,true)) return;
        }
    }

    public static boolean sacredFlame(final MOB caster, final MOB target, final int level, final boolean cleric)
    {
        if(!Crownfall5eSpellcasting.inSpellRange(caster,target,12) || !CMLib.flags().canBeSeenBy(target,caster)
        || !caster.mayIFight(target))
        {
            caster.tell("Sacred Flame needs a visible foe within 60 feet.");
            return false;
        }
        final boolean celestial=!cleric && Crownfall5eCelestial2024.level(caster)>0;
        final String cls=cleric?"CLERIC":celestial?"WARLOCK":"BARD";
        final int score=caster.charStats().getStat(cleric?CharStats.STAT_WISDOM:CharStats.STAT_CHARISMA);
        final int dc=Crownfall5eSpellcasting.spellSaveDC(cls,level,score);
        final CMMsg message=CMClass.getMsg(caster,target,null,CMMsg.MSG_OK_VISUAL,"Sacred flame descends on <T-NAMESELF>.");
        if(!caster.location().okMessage(caster,message)) return false;
        caster.location().send(caster,message);
        if(Crownfall5eSpellcasting.rollSaveAgainstSpell(target,Crownfall5eCombat.SavingThrow.DEXTERITY,dc,false,false)<dc)
        {
            final boolean potent=cleric && level>=7 && caster.findTattoo(STRIKES+"POTENT")!=null;
            final int wisdom=potent?Crownfall5eCombat.abilityModifier(score):0;
            final int damage=Math.max(0,CMLib.dice().roll(level>=17?4:level>=11?3:level>=5?2:1,8,wisdom));
            if(damage>0)
            {
                final int hp=target.curState().getHitPoints();
                final int temporary=Crownfall5eConditions.temporary(target);
                energy(caster,target,damage+(celestial?Crownfall5eCelestial2024.radiantSoul(caster,target,Weapon.TYPE_LASERING,-1):0),false,"Sacred Flame");
                if(potent && level>=14 && wisdom>0 && (target.amDead() || target.curState().getHitPoints()<hp
                || Crownfall5eConditions.temporary(target)<temporary))
                    Crownfall5eConditions.offerTemporary(caster,2*wisdom);
            }
        }
        return true;
    }
}
