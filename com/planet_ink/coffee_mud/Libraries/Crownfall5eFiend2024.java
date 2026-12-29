package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDiviner2024.Test;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMath;

public final class Crownfall5eFiend2024
{
    public static final String CLOUD="Spell_CrownfallFiendCloud";
    private static final String LUCK="CROWNFALL2024_FIEND_LUCK:";
    private static final String RESIST="CROWNFALL2024_FIEND_RESIST:";
    private static final String NEXT="CROWNFALL2024_FIEND_RESIST_NEXT:";
    private static final String HURL="CROWNFALL2024_FIEND_HURL_SPENT";
    private static final Map<MOB,Test> LUCK_READY=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,WeakReference<MOB>> HURL_READY=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Long> HURL_TURNS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Banishment> BANISHED=Collections.synchronizedMap(new WeakHashMap<>());

    private enum Damage
    {
        ACID(Weapon.TYPE_MELTING,CMMsg.TYP_ACID), BLUDGEONING(Weapon.TYPE_BASHING,-1),
        COLD(Weapon.TYPE_FROSTING,CMMsg.TYP_COLD), FIRE(Weapon.TYPE_BURNING,CMMsg.TYP_FIRE),
        LIGHTNING(Weapon.TYPE_STRIKING,CMMsg.TYP_ELECTRIC), NECROTIC(Weapon.TYPE_CORRUPTING,CMMsg.TYP_UNDEAD),
        PIERCING(Weapon.TYPE_PIERCING,-1), POISON(Weapon.TYPE_GASSING,CMMsg.TYP_POISON),
        PSYCHIC(Weapon.TYPE_STULTIFYING,CMMsg.TYP_MIND), RADIANT(Weapon.TYPE_DISRUPTING,-1),
        SLASHING(Weapon.TYPE_SLASHING,-1), THUNDER(Weapon.TYPE_SONICING,CMMsg.TYP_SONIC);

        final int weapon, message;
        Damage(final int weapon, final int message) { this.weapon=weapon; this.message=message; }
    }

    private static final class Banishment
    {
        final BooleanSupplier boundary;
        final long until;
        Banishment(final MOB source)
        {
            boundary=Crownfall5eInitiative.throughUpcomingTurn(source);
            until=System.nanoTime()+12_000_000_000L;
        }

        boolean active() { return boundary!=null?boundary.getAsBoolean():System.nanoTime()-until<0; }
    }

    private Crownfall5eFiend2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null)) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.WARLOCK && record.level>=3
            && "FIEND".equals(Crownfall5eSubclasses.selected(mob))?record.level:0;
    }

    private static int required(final String id)
    {
        switch(id)
        {
        case "Spell_BurningHands": case "Spell_Command": case "Spell_CrownfallScorchingRay": case "Spell_Enthrall": return 3;
        case "Spell_Fireball": case CLOUD: return 5;
        case "Spell_Flameshield": case "Spell_WallOfFire": return 7;
        case "Spell_Geas": case "Spell_InsectPlague": return 9;
        default: return Integer.MAX_VALUE;
        }
    }

    public static boolean prepared(final MOB mob, final String id)
    {
        final int min=required(id);
        return min<Integer.MAX_VALUE && level(mob)>=min;
    }

    private static String read(final MOB mob, final String key)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,key);
        return tag==null?"":tag.getTattooName().substring(key.length());
    }

    private static void write(final MOB mob, final String key, final String value)
    {
        final Tattoo old=Crownfall5eCharacterData.findByName(mob,key);
        if(old!=null) mob.delTattoo(old.getTattooName());
        if(!value.isEmpty()) mob.addTattoo(key+value);
    }

    private static int charisma(final MOB mob)
    {
        return Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_CHARISMA));
    }

    static int blessingHP(final int level, final int charisma) { return Math.max(1,level+charisma); }

    private static void bless(final MOB mob, final int level)
    {
        final int hp=blessingHP(level,charisma(mob));
        final int old=Crownfall5eConditions.temporary(mob);
        Crownfall5eConditions.offerTemporary(mob,hp);
        if(hp>old) mob.tell("Dark One's Blessing grants "+hp+" temporary HP.");
    }

    static List<MOB> defeatWitnesses(final MOB attacker, final MOB target)
    {
        final List<MOB> witnesses=new ArrayList<>();
        if(attacker==null || target==null || attacker==target) return witnesses;
        if(level(attacker)>0 && attacker.mayIFight(target)) witnesses.add(attacker);
        final Room room=target.location();
        if(room==null) return witnesses;
        for(final Enumeration<MOB> all=room.inhabitants();all.hasMoreElements();)
        {
            final MOB witness=all.nextElement();
            if(witness==attacker || witness==target) continue;
            final int rank=level(witness);
            if(rank==0) continue;
            final int range=Crownfall5eMobTopple2024.range(witness,target);
            if(range>=0 && range<=2 && witness.mayIFight(target)
                && (witness.getVictim()==target || target.getVictim()==witness
                    || Crownfall5eInitiative.opponentsInRoom(witness).contains(target))) witnesses.add(witness);
        }
        return witnesses;
    }

    static void defeated(final List<MOB> witnesses)
    {
        for(final MOB witness:witnesses)
        {
            final int rank=level(witness);
            if(rank>0) bless(witness,rank);
        }
    }

    public static String readyLuck(final MOB mob, final String option)
    {
        if(level(mob)<6) return "Dark One's Own Luck requires Fiend Warlock level 6.";
        if(option.equalsIgnoreCase("OFF"))
        {
            LUCK_READY.remove(mob);
            return "Dark One's Own Luck declaration cleared.";
        }
        final Test test;
        try { test=Test.valueOf(option.toUpperCase(Locale.ROOT)); }
        catch(final IllegalArgumentException invalid) { return "Choose CHECK, SAVE, ANY, or OFF."; }
        if(test==Test.ATTACK) return "Choose CHECK, SAVE, ANY, or OFF.";
        if(uses(mob)==0) return "Dark One's Own Luck refreshes after a long rest.";
        LUCK_READY.put(mob,test);
        return "Dark One's Own Luck readied for a failed "+test.name().toLowerCase(Locale.ROOT)+" test.";
    }

    private static int uses(final MOB mob)
    {
        return Math.max(0,Math.max(1,charisma(mob))-CMath.s_int(read(mob,LUCK)));
    }

    public static int luck(final MOB mob, final Test test, final int total, final int dc)
    {
        if(total>=dc || LUCK_READY.get(mob)==null || level(mob)<6) return 0;
        synchronized(mob)
        {
            final Test pending=LUCK_READY.get(mob);
            if((pending!=test && pending!=Test.ANY) || uses(mob)==0) return 0;
            write(mob,LUCK,Integer.toString(CMath.s_int(read(mob,LUCK))+1));
            LUCK_READY.remove(mob);
        }
        final int die=CMLib.dice().roll(1,10,0);
        mob.tell("Dark One's Own Luck adds "+die+" to your roll.");
        return die;
    }

    public static String resilience(final MOB mob, final String choice)
    {
        if(level(mob)<10) return "Fiendish Resilience requires Fiend Warlock level 10.";
        final Damage damage;
        try { damage=Damage.valueOf(choice.toUpperCase(Locale.ROOT)); }
        catch(final IllegalArgumentException invalid) { return "Choose ACID, BLUDGEONING, COLD, FIRE, LIGHTNING, NECROTIC, PIERCING, POISON, PSYCHIC, RADIANT, SLASHING, or THUNDER."; }
        synchronized(mob) { write(mob,NEXT,damage.name()); }
        return "Fiendish Resilience will choose "+damage+" when your next short or long rest completes.";
    }

    static boolean resists(final MOB mob, final int type, final int message, final boolean force)
    {
        if(force || level(mob)<10) return false;
        final String name=read(mob,RESIST);
        if(name.isEmpty()) return false;
        try
        {
            final Damage chosen=Damage.valueOf(name);
            return chosen.weapon==type || (chosen.message>=0 && chosen.message==message);
        }
        catch(final IllegalArgumentException invalid) { return false; }
    }

    static void rest(final MOB mob, final boolean longRest)
    {
        if(level(mob)==0) return;
        if(longRest)
        {
            write(mob,LUCK,"");
            mob.delTattoo(HURL);
        }
        if(level(mob)<10) return;
        final String queued=read(mob,NEXT);
        if(queued.isEmpty()) return;
        write(mob,RESIST,queued);
        write(mob,NEXT,"");
        mob.tell("Fiendish Resilience now resists "+queued+".");
    }

    public static String hurl(final MOB mob, final MOB target, final String option)
    {
        final int level=level(mob);
        if(level<14) return "Hurl Through Hell requires Fiend Warlock level 14.";
        synchronized(mob)
        {
            if(option.equalsIgnoreCase("OFF"))
            {
                HURL_READY.remove(mob);
                return "Hurl Through Hell declaration cleared.";
            }
            if(option.equalsIgnoreCase("RESTORE"))
            {
                if(mob.findTattoo(HURL)==null) return "Hurl Through Hell is already available.";
                if(!Crownfall5eSpellSlots.spendPactSlot(mob,"WARLOCK",level)) return "You need a Pact Magic slot to restore Hurl Through Hell.";
                mob.delTattoo(HURL);
                return "One Pact Magic slot restores Hurl Through Hell.";
            }
            if(mob.findTattoo(HURL)!=null) return "Restore Hurl Through Hell with a Pact Magic slot or a long rest.";
            if(target==null || target==mob || target.location()!=mob.location() || !CMLib.flags().canBeSeenBy(target,mob)
                || !mob.mayIFight(target)) return "Choose a visible foe to ready Hurl Through Hell.";
            HURL_READY.put(mob,new WeakReference<>(target));
        }
        return "Hurl Through Hell readied for "+target.name()+".";
    }

    public static void hit(final MOB mob, final MOB target)
    {
        final WeakReference<MOB> ready=HURL_READY.get(mob);
        if(ready==null || ready.get()!=target || target.amDead() || target.curState().getHitPoints()<=0
            || target.location()!=mob.location() || banished(target)) return;
        final int level=level(mob);
        if(level<14 || Crownfall5eConditions.incapacitated(mob)) return;
        final long managed=Crownfall5eInitiative.encounterTurn(mob);
        final long turn=managed>0?managed:-1-Crownfall5eActiveFeatures.round();
        synchronized(mob)
        {
            if(HURL_READY.get(mob)!=ready || mob.findTattoo(HURL)!=null || Long.valueOf(turn).equals(HURL_TURNS.get(mob))) return;
            HURL_READY.remove(mob);
            HURL_TURNS.put(mob,turn);
            mob.addTattoo(HURL);
        }
        final int dc=Crownfall5eSpellcasting.spellSaveDC("WARLOCK",level,mob.charStats().getStat(CharStats.STAT_CHARISMA));
        if(Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.CHARISMA,dc)>=dc)
        {
            mob.tell(target.name()+" resists Hurl Through Hell.");
            return;
        }
        if(!fiend(target))
            CMLib.combat().postDamage(mob,target,null,CMLib.dice().roll(8,10,0),CMMsg.MASK_ALWAYS|CMMsg.TYP_MIND,
                Weapon.TYPE_STULTIFYING,"The passage through the Lower Planes <DAMAGES> <T-NAME>.");
        if(target.amDead() || target.curState().getHitPoints()<=0) return;
        BANISHED.put(target,new Banishment(mob));
        target.recoverPhyStats();
        mob.tell(target.name()+" vanishes through the Lower Planes.");
    }

    private static boolean fiend(final MOB target)
    {
        final String category=target.charStats().getMyRace().racialCategory();
        return category.equalsIgnoreCase("Fiend") || category.equalsIgnoreCase("Demon")
            || category.equalsIgnoreCase("Devil") || target.findTattoo("CROWNFALL5E_TYPE:FIEND")!=null;
    }

    public static boolean banished(final MOB mob)
    {
        final Banishment effect=BANISHED.get(mob);
        return effect!=null && !mob.amDead() && effect.active();
    }

    public static void tick(final MOB mob)
    {
        final Banishment effect=BANISHED.get(mob);
        if(effect!=null && !effect.active() && BANISHED.remove(mob,effect))
        {
            mob.recoverPhyStats();
            mob.tell("You return from the Lower Planes.");
        }
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Fiend features require Warlock level 3 and the Fiend Patron.";
        final List<String> spells=new ArrayList<>();
        for(final Crownfall5eSpellCatalog.Spell spell:Crownfall5eSpellCatalog.all())
            if(prepared(mob,spell.id)) spells.add(spell.name+" ["+spell.id+"]");
        return "Fiend Spells: "+spells+"."
            +(level>=6?" Dark One's Own Luck uses remaining: "+uses(mob)+".":"")
            +(level>=10?" Fiendish Resilience: "+(read(mob,RESIST).isEmpty()?"unset":read(mob,RESIST))+".":"")
            +(level>=14?" Hurl Through Hell: "+(mob.findTattoo(HURL)==null?"ready":"spent")+".":"");
    }
}
