package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

public final class Crownfall5eDraconic2024
{
    public static final String ORB="Spell_CrownfallChromaticOrb", BREATH="Spell_CrownfallDragonsBreath";
    public static final String DRAGON="Spell_CrownfallSummonDragon";
    private static final String AFFINITY="CROWNFALL2024_DRACONIC_AFFINITY:";
    private static final String WINGS="CROWNFALL2024_DRAGON_WINGS_UNTIL:";
    private static final String WINGS_USED="CROWNFALL2024_DRAGON_WINGS_USED";
    private static final String DRAGON_USED="CROWNFALL2024_DRAGON_COMPANION_USED";
    private static final ThreadLocal<Cast> CAST=new ThreadLocal<>();

    public enum Element
    {
        ACID(CMMsg.TYP_ACID,Weapon.TYPE_MELTING), COLD(CMMsg.TYP_COLD,Weapon.TYPE_FROSTING),
        FIRE(CMMsg.TYP_FIRE,Weapon.TYPE_BURNING), LIGHTNING(CMMsg.TYP_ELECTRIC,Weapon.TYPE_STRIKING),
        POISON(CMMsg.TYP_POISON,Weapon.TYPE_GASSING), THUNDER(CMMsg.TYP_SONIC,Weapon.TYPE_SONICING);

        public final int message, weapon;
        Element(final int message, final int weapon) { this.message=message; this.weapon=weapon; }
        public boolean basic() { return ordinal()<=POISON.ordinal(); }
        boolean matches(final int type, final int messageType)
        {
            return weapon==type || (message==messageType && (basic() || this==THUNDER));
        }

        public static Element parse(final String name)
        {
            try { return valueOf(name.toUpperCase(Locale.ROOT)); }
            catch(final IllegalArgumentException invalid) { return null; }
        }
    }

    private Crownfall5eDraconic2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || mob.isMonster()) return 0;
        final int level=Crownfall5eSorcerer2024.level(mob);
        return level>=3 && "DRACONIC_BLOODLINE".equals(Crownfall5eSubclasses.selected(mob))?level:0;
    }

    public static int bonusHP(final MOB mob) { return level(mob); }

    public static int armorBonus(final MOB mob)
    {
        return level(mob)>0?Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_CHARISMA)):0;
    }

    private static int requiredLevel(final String id)
    {
        switch(id)
        {
        case "Spell_DisguiseSelf": case ORB: case "Spell_Command": case BREATH: return 3;
        case "Spell_Fear": case "Spell_Fly": return 5;
        case "Spell_Farsight": case "Spell_Charm": return 7;
        case "Spell_KnowOrigin": case DRAGON: return 9;
        default: return Integer.MAX_VALUE;
        }
    }

    public static boolean alwaysPrepared(final MOB mob, final String id)
    {
        final int required=requiredLevel(id);
        return required<Integer.MAX_VALUE && level(mob)>=required;
    }

    public static List<String> available(final MOB mob)
    {
        final int level=level(mob);
        final List<String> names=new ArrayList<>();
        if(level>0)
            for(final Spell spell:Crownfall5eSpellCatalog.all())
                if(level>=requiredLevel(spell.id)) names.add(spell.name+" ["+spell.id+"]");
        return names;
    }

    private static String read(final MOB mob, final String prefix)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,prefix);
        return tag==null?"":tag.getTattooName().substring(prefix.length());
    }

    private static void clear(final MOB mob, final String prefix)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,prefix);
        if(tag!=null) mob.delTattoo(tag.getTattooName());
    }

    static Element element(final MOB mob) { return level(mob)<6?null:Element.parse(read(mob,AFFINITY)); }

    public static String choose(final MOB mob, final String choice)
    {
        if(level(mob)<6) return "Elemental Affinity requires Draconic Sorcerer level 6.";
        final Element element=Element.parse(choice);
        if(element==null || !element.basic()) return "Choose ACID, COLD, FIRE, LIGHTNING, or POISON.";
        synchronized(mob)
        {
            if(element(mob)!=null) return "Your Elemental Affinity has already been chosen.";
            mob.addTattoo(AFFINITY+element.name());
        }
        return "Elemental Affinity chosen: "+element+".";
    }

    public static int resist(final MOB mob, final int type, final int code, final int damage)
    {
        if(damage<=0) return damage;
        final Element affinity=element(mob);
        if((affinity!=null && affinity.matches(type,code)) || Crownfall5eIllusionist2024.dragonResistance(mob,type,code))
            return damage/2;
        return damage;
    }

    public static int damageBonus(final MOB caster, final int type)
    {
        final Cast cast=CAST.get();
        return cast!=null && cast.mob==caster?cast.damageBonus(type):0;
    }

    public static int nativeBonus(final MOB caster, final Ability ability, final int type)
    {
        final Cast cast=CAST.get();
        return cast!=null && cast.mob==caster && cast.spell.id.equalsIgnoreCase(ability.ID())?cast.damageBonus(type):0;
    }

    public static final class Cast
    {
        private final MOB mob;
        private final Spell spell;
        private final Element affinity;
        private boolean added;
        public final boolean freeDragon, brief;

        private Cast(final MOB mob, final Spell spell, final boolean freeDragon, final boolean brief)
        {
            this.mob=mob;
            this.spell=spell;
            this.freeDragon=freeDragon;
            this.brief=brief;
            affinity=element(mob);
        }

        private int damageBonus(final int type)
        {
            if(added || affinity==null || affinity.weapon!=type) return 0;
            added=true;
            final int bonus=Math.max(0,Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_CHARISMA)));
            if(bonus>0 && !BREATH.equals(spell.id))
                mob.tell("Elemental Affinity adds "+bonus+" "+affinity.name().toLowerCase(Locale.ROOT)+" damage to one roll.");
            return bonus;
        }

        public boolean invoke(final BooleanSupplier cast)
        {
            if(affinity==null && !freeDragon) return cast.getAsBoolean();
            final Cast previous=CAST.get();
            CAST.set(this);
            try
            {
                if(!freeDragon) return cast.getAsBoolean();
                synchronized(mob)
                {
                    if(mob.findTattoo(DRAGON_USED)!=null || !cast.getAsBoolean()) return false;
                    mob.addTattoo(DRAGON_USED);
                    return true;
                }
            }
            finally
            {
                if(previous==null) CAST.remove();
                else CAST.set(previous);
            }
        }
    }

    public static Cast cast(final MOB mob, final Spell spell, final boolean free, final List<String> args)
    {
        final boolean brief=DRAGON.equals(spell.id) && !args.isEmpty() && args.get(0).equalsIgnoreCase("BRIEF");
        if(brief)
        {
            if(level(mob)<18) throw new IllegalArgumentException("Concentration-free Summon Dragon requires Draconic Sorcerer level 18.");
            args.remove(0);
        }
        if(free && mob.findTattoo(DRAGON_USED)!=null)
            throw new IllegalArgumentException("Your free Dragon Companion returns after a long rest.");
        if("Spell_Command".equals(spell.id))
        {
            if(args.size()!=2 || !(args.get(1).equalsIgnoreCase("SIT") || args.get(1).equalsIgnoreCase("FLEE")
                || args.get(1).equalsIgnoreCase("STAND")))
                throw new IllegalArgumentException("Use Command with a target followed by SIT, FLEE, or STAND.");
        }
        return new Cast(mob,spell,free,brief);
    }

    private static long wingDeadline(final MOB mob)
    {
        final String expiry=read(mob,WINGS);
        if(expiry.isEmpty()) return 0;
        try { return Long.parseLong(expiry); }
        catch(final NumberFormatException invalid) { return 0; }
    }

    public static boolean flying(final MOB mob)
    {
        return level(mob)>=14 && wingDeadline(mob)>System.currentTimeMillis();
    }

    public static void tick(final MOB mob)
    {
        if(level(mob)<14) return;
        final long until=wingDeadline(mob);
        if(until==0 || until>System.currentTimeMillis()) return;
        synchronized(mob)
        {
            if(wingDeadline(mob)!=until) return;
            clear(mob,WINGS);
            mob.recoverPhyStats();
        }
        mob.tell("Your draconic wings disappear.");
    }

    public static boolean bonusAvailable(final MOB mob, final Use use) { return Crownfall5eClassSpell.bonusAvailable(mob,use); }
    public static void spendBonus(final MOB mob, final Use use) { Crownfall5eClassSpell.spendBonus(mob,use); }

    public static String wings(final MOB mob, final String action)
    {
        final int level=level(mob);
        if(level<14) return "Dragon Wings requires Draconic Sorcerer level 14.";
        synchronized(mob)
        {
            if(action.equalsIgnoreCase("OFF"))
            {
                if(!flying(mob)) return "Your Dragon Wings are already dismissed.";
                clear(mob,WINGS);
                mob.recoverPhyStats();
                return "You dismiss your draconic wings.";
            }
            if(action.equalsIgnoreCase("RESTORE"))
            {
                if(mob.findTattoo(WINGS_USED)==null) return "Dragon Wings is already available.";
                if(!Crownfall5eSorcerer2024.spend(mob,level,3)) return "You need 3 Sorcery Points to restore Dragon Wings.";
                mob.delTattoo(WINGS_USED);
                return "You spend 3 Sorcery Points to restore Dragon Wings.";
            }
            if(flying(mob)) return "Your draconic wings are already active.";
            if(mob.findTattoo(WINGS_USED)!=null) return "Restore Dragon Wings with 3 Sorcery Points or a long rest.";
            if(Crownfall5eConditions.incapacitated(mob) || !Crownfall5eInitiative.allowAction(mob)) return null;
            try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                clear(mob,WINGS);
                mob.addTattoo(WINGS+(System.currentTimeMillis()+3600000L));
                mob.addTattoo(WINGS_USED);
                Crownfall5eClassSpell.spendBonus(mob,use);
                mob.recoverPhyStats();
                return "Dragon Wings grant a 60-foot flying speed for one hour.";
            }
        }
    }

    static void rest(final MOB mob)
    {
        if(level(mob)==0) return;
        mob.delTattoo(WINGS_USED);
        mob.delTattoo(DRAGON_USED);
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Draconic Sorcery requires Sorcerer level 3 and the Draconic subclass.";
        return "Draconic Resilience: +"+level+" maximum HP and Charisma for unarmored AC.\nDraconic Spells: "+available(mob)+"."
            +(level>=6?"\nElemental Affinity: "+(element(mob)==null?"choose a type":element(mob))+".":"")
            +(level>=14?"\nDragon Wings: "+(flying(mob)?"active":mob.findTattoo(WINGS_USED)==null?"ready":"spent")+".":"")
            +(level>=18?"\nFree Dragon Companion: "+(mob.findTattoo(DRAGON_USED)==null?"ready":"spent")+".":"");
    }
}
