package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** Crownfall spell effects used by the Warlock's Pact Magic bridge. */
public final class Crownfall5eWarlockSpells
{
    public static final String HEX="Spell_CrownfallHex";
    public static final String AGATHYS="Spell_CrownfallArmorOfAgathys";

    private static final Map<MOB,Frost> ARMOR=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,WeakReference<MOB>> HEX_SOURCES=Collections.synchronizedMap(new WeakHashMap<>());

    private static final class Frost
    {
        final int points;
        final boolean psychic;
        final long expires=System.nanoTime()+TimeUnit.HOURS.toNanos(1);
        Frost(final int points, final boolean psychic) { this.points=points; this.psychic=psychic; }
    }

    private static final class Curse extends StdAbility
    {
        private volatile WeakReference<MOB> target;
        final String ability;
        final boolean psychic;

        Curse(final MOB target, final String ability, final boolean psychic)
        {
            this.target=new WeakReference<>(target);
            this.ability=ability;
            this.psychic=psychic;
        }
        @Override public String ID() { return HEX; }
        @Override public String name() { return "Hex"; }
        @Override public String displayText() { return "(Hex)"; }
    }

    private Crownfall5eWarlockSpells() {}

    public static boolean isMapped(final String spell)
    {
        return HEX.equals(spell) || AGATHYS.equals(spell);
    }

    private static boolean enemy(final MOB caster, final MOB target)
    {
        return Crownfall5eSpellcasting.inSpellRange(caster,target,18) && caster.mayIFight(target)
            && CMLib.flags().canBeSeenBy(target,caster);
    }

    private static Curse curse(final MOB caster)
    {
        if(caster==null) return null;
        final Ability effect=caster.fetchEffect(HEX);
        if(!(effect instanceof Curse)) return null;
        Crownfall5eConcentration.refresh(caster);
        return caster.fetchEffect(HEX)==effect?(Curse)effect:null;
    }

    public static boolean applyHex(final MOB caster, final MOB target, final int slot, final String stat)
    {
        final String ability=stat.toUpperCase(Locale.ROOT);
        if(!ability.matches("STR|DEX|CON|INT|WIS|CHA") || !enemy(caster,target))
        {
            caster.tell("Use 5E CAST <Pact slot level> "+HEX+" <STR|DEX|CON|INT|WIS|CHA> <visible foe within 90 feet>.");
            return false;
        }
        if(Crownfall5eSpellThief.negates(caster,target)) return true;
        final int duration=slot>=5?86400:slot>=3?28800:3600;
        return Crownfall5eConcentration.invokeTimed(caster,Crownfall5eSpellCatalog.find(HEX),duration,()->{
            final Curse effect=new Curse(target,ability,Crownfall5eGreatOldOne2024.psychic(caster));
            effect.setInvoker(caster);
            effect.setSavable(false);
            caster.addEffect(effect);
            if(caster.fetchEffect(HEX)!=effect) return false;
            HEX_SOURCES.put(caster,new WeakReference<>(target));
            caster.tell("Hex curses "+target.name()+" and imposes disadvantage on "+ability+" checks"
                +(Crownfall5eGreatOldOne2024.level(caster)>=10?" and saving throws.":"."));
            return true;
        });
    }

    public static String moveHex(final MOB caster, final MOB target)
    {
        final Curse curse=curse(caster);
        final MOB old=curse==null?null:curse.target.get();
        if(curse==null || (old!=null && !old.amDead() && !old.amDestroyed() && old.curState().getHitPoints()>0))
            return "Hex can move after the cursed creature drops to 0 HP.";
        if(!enemy(caster,target)) return "Choose a visible foe within 90 feet.";
        try(final Use use=Crownfall5eInitiative.reserve(caster,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(caster,use)) return null;
            curse.target=new WeakReference<>(target);
            HEX_SOURCES.put(caster,new WeakReference<>(target));
            Crownfall5eClassSpell.spendBonus(caster,use);
            return "Hex moves to "+target.name()+".";
        }
    }

    public static boolean bonusAvailable(final MOB mob, final Use use)
    {
        return Crownfall5eClassSpell.bonusAvailable(mob,use);
    }

    public static void spendBonus(final MOB mob, final Use use)
    {
        Crownfall5eClassSpell.spendBonus(mob,use);
    }

    public static boolean hexDisadvantage(final MOB target, final int stat)
    {
        return hexDisadvantage(target,stat,false);
    }

    public static boolean eldritchHexDisadvantage(final MOB target, final int stat)
    {
        return hexDisadvantage(target,stat,true);
    }

    private static boolean hexDisadvantage(final MOB target, final int stat, final boolean save)
    {
        final String ability;
        switch(stat)
        {
        case com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_STRENGTH: ability="STR"; break;
        case com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_DEXTERITY: ability="DEX"; break;
        case com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CONSTITUTION: ability="CON"; break;
        case com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_INTELLIGENCE: ability="INT"; break;
        case com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_WISDOM: ability="WIS"; break;
        default: ability="CHA"; break;
        }
        final java.util.List<MOB> casters=new java.util.ArrayList<>();
        synchronized(HEX_SOURCES)
        {
            for(final Map.Entry<MOB,WeakReference<MOB>> entry : HEX_SOURCES.entrySet())
                if(entry.getValue().get()==target) casters.add(entry.getKey());
        }
        for(final MOB caster : casters)
        {
            if(save && Crownfall5eGreatOldOne2024.level(caster)<10) continue;
            final Curse curse=curse(caster);
            if(curse!=null && curse.target.get()==target && curse.ability.equalsIgnoreCase(ability)) return true;
        }
        return false;
    }

    static boolean hexes(final MOB caster, final MOB target)
    {
        final Curse curse=curse(caster);
        return curse!=null && curse.target.get()==target;
    }

    static void hexHit(final MOB source, final MOB target, final boolean critical)
    {
        if(target.amDead() || target.amDestroyed() || source.location()!=target.location()) return;
        final Curse curse=curse(source);
        if(curse!=null && curse.target.get()==target)
        {
            final int amount=CMLib.dice().roll(critical?2:1,6,0);
            if(curse.psychic) Crownfall5eGreatOldOne2024.psychicDamage(source,target,amount,"Hex");
            else CMLib.combat().postDamage(source,target,null,amount,CMMsg.MASK_ALWAYS|CMMsg.TYP_UNDEAD,
                Weapon.TYPE_CORRUPTING,"Hex <DAMAGES> <T-NAME>.");
        }
    }

    public static boolean armor(final MOB caster, final int slot)
    {
        final int hp=5*slot;
        Crownfall5eConditions.offerTemporary(caster,hp);
        ARMOR.put(caster,new Frost(hp,Crownfall5eGreatOldOne2024.psychic(caster)));
        caster.tell("Armor of Agathys offers "+hp+" temporary Hit Points and retaliates against melee hits.");
        return true;
    }

    static int retaliation(final MOB target)
    {
        final Frost frost=ARMOR.get(target);
        if(frost==null) return 0;
        if(System.nanoTime()-frost.expires>=0 || Crownfall5eConditions.temporary(target)==0)
        {
            ARMOR.remove(target,frost);
            return 0;
        }
        return frost.points;
    }

    static void retaliate(final MOB wearer, final MOB attacker, final int damage)
    {
        if(attacker.amDead() || attacker.amDestroyed() || wearer.location()!=attacker.location()) return;
        final Frost frost=ARMOR.get(wearer);
        if(frost!=null && frost.psychic) Crownfall5eGreatOldOne2024.psychicDamage(wearer,attacker,damage,"Armor of Agathys");
        else CMLib.combat().postDamage(wearer,attacker,null,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_COLD,
            Weapon.TYPE_FROSTING,"Armor of Agathys <DAMAGES> <T-NAME>.");
    }

    static void clearArmor(final MOB target) { ARMOR.remove(target); }
}
