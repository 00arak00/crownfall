package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eFeatures.RestType;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

public class Crownfall5ePreparedSpellsTest
{
    public static void main(final String[] args)
    {
        check(Crownfall5ePreparedSpells.capacity("CLERIC",1)==4,"Cleric prepares four spells at level 1");
        check(Crownfall5ePreparedSpells.capacity("DRUID",5)==9,"Druid prepares nine spells at level 5");
        check(Crownfall5ePreparedSpells.capacity("PALADIN",1)==2,"Paladin prepares two spells at level 1");
        check(Crownfall5ePreparedSpells.capacity("PALADIN",20)==15,"Paladin prepares fifteen spells at level 20");
        check(Crownfall5ePreparedSpells.capacity("WIZARD",14)==18,"Wizard progression diverges at level 14");
        check(Crownfall5ePreparedSpells.capacity("WIZARD",20)==25,"Wizard prepares twenty-five spells at level 20");
        check(Crownfall5ePreparedSpells.capacity("RANGER",1)==0,"Ranger uses the known-spell command");
        check(Crownfall5ePreparedSpells.canPrepare("CLERIC",1,"Prayer_Bless"),"Cleric can prepare first-level Bless");
        check(!Crownfall5ePreparedSpells.canPrepare("CLERIC",1,"Spell_Fireball"),"Cleric cannot prepare unlisted Fireball");
        check(!Crownfall5ePreparedSpells.canPrepare("DRUID",1,"Chant_Barkskin"),"Druid cannot prepare a second-level spell without slots");
        check(Crownfall5ePreparedSpells.canPrepare("DRUID",3,"Chant_Barkskin"),"Druid can prepare second-level Barkskin at level 3");
        check(!Crownfall5ePreparedSpells.canPrepare("RANGER",5,"Chant_Goodberry"),"Ranger uses known spells, not this prepared list");
        check(Crownfall5ePreparedSpells.canPrepare("PALADIN",1,"Prayer_Bless"),"Paladin can prepare first-level Bless");
        final FakeMob fake=new FakeMob();
        check(Crownfall5ePreparedSpells.prepare(fake.mob,"PALADIN",1,"Prayer_Bless"),"prepare level-1 Bless");
        check(Crownfall5ePreparedSpells.isPrepared(fake.mob,"prayer_bless"),"prepared lookup is case-insensitive");
        check(!Crownfall5ePreparedSpells.prepare(fake.mob,"PALADIN",1,"Prayer_Bless"),"duplicate preparation rejected");
        check(Crownfall5ePreparedSpells.prepare(fake.mob,"PALADIN",1,"Prayer_CureLight"),"level-1 Paladin can prepare both mapped spells");
        check(Crownfall5ePreparedSpells.summary(fake.mob,"PALADIN",1).contains("Prepared spells (2/2)"),"display uses the same capacity");
        check(Crownfall5ePreparedSpells.unprepare(fake.mob,"Prayer_Bless"),"unprepare spell");
        check(!Crownfall5ePreparedSpells.isPrepared(fake.mob,"Prayer_Bless"),"unprepare removes persistent marker");
        check(Crownfall5ePreparedSpells.count(fake.mob)==1,"other saved selection remains");
        testLongRestSwaps();
        testWizardSwaps();
        testRangerSwaps();
        System.out.println("PASS: prepared spell capacity, long-rest swaps, Wizard Memorize Spell, and rejected swap rollback.");
    }

    private static void testLongRestSwaps()
    {
        final FakeMob cleric=new FakeMob();
        check(Crownfall5ePreparedSpells.prepare(cleric.mob,"CLERIC",5,"Prayer_Bless"),"Cleric prepares Bless");
        check(Crownfall5ePreparedSpells.prepare(cleric.mob,"CLERIC",5,"Prayer_CureLight"),"Cleric prepares Cure Wounds");
        rejectSwap(cleric,"CLERIC",5,RestType.SHORT,"Prayer_Bless","Spell_DetectMagic");
        rejectSwap(cleric,"CLERIC",5,RestType.LONG,"Prayer_Bless");
        rejectSwap(cleric,"CLERIC",5,RestType.LONG,"Prayer_Bless","Prayer_CureLight");
        rejectSwap(cleric,"CLERIC",5,RestType.LONG,"Prayer_Bless","Spell_DetectMagic","Prayer_CureLight","Spell_Light");
        rejectSwap(cleric,"CLERIC",5,RestType.LONG,"Prayer_Bless","Spell_DetectMagic","prayer_bless","Spell_DispelMagic");
        rejectSwap(cleric,"CLERIC",5,RestType.LONG,"Prayer_Bless","Spell_DetectMagic","Prayer_CureLight","spell_detectmagic");
        rejectSwap(cleric,"CLERIC",3,RestType.LONG,"Prayer_Bless","Spell_DispelMagic");
        rejectSwap(cleric,"CLERIC",5,RestType.LONG,"Prayer_Bless","Spell_Fireball");
        rejectSwap(cleric,"WARLOCK",5,RestType.LONG,"Prayer_Bless","Spell_DetectMagic");

        final Set<String> original=new HashSet<String>(cleric.tattoos);
        cleric.blockedDeletion=Crownfall5ePreparedSpells.PREFIX+"Prayer_CureLight";
        try
        {
            Crownfall5eRestSpellSwaps.apply(cleric.mob,"CLERIC",5,RestType.LONG,
                Arrays.asList("Prayer_Bless","Spell_DetectMagic","Prayer_CureLight","Spell_DispelMagic"));
            throw new AssertionError("Expected the second removal to fail");
        }
        catch(final IllegalStateException expected)
        {
            check(cleric.tattoos.equals(original),"write failure restores the full prior list");
        }
        cleric.blockedDeletion=null;
        check(Crownfall5eRestSpellSwaps.apply(cleric.mob,"CLERIC",5,RestType.LONG,
            Arrays.asList("prayer_bless","Spell_DetectMagic","Prayer_CureLight","Spell_DispelMagic"))==2,"Cleric swaps two spells");
        check(Crownfall5ePreparedSpells.count(cleric.mob)==2
            && Crownfall5ePreparedSpells.isPrepared(cleric.mob,"Spell_DetectMagic")
            && Crownfall5ePreparedSpells.isPrepared(cleric.mob,"Spell_DispelMagic"),"Cleric saved list contains only the replacements");

        final FakeMob paladin=new FakeMob();
        check(Crownfall5ePreparedSpells.prepare(paladin.mob,"PALADIN",9,"Prayer_Bless"),"Paladin prepares Bless");
        rejectSwap(paladin,"PALADIN",9,RestType.LONG,"Prayer_Bless","Prayer_CureLight","Prayer_Bless","Spell_DispelMagic");
        check(Crownfall5eRestSpellSwaps.apply(paladin.mob,"PALADIN",9,RestType.LONG,
            Arrays.asList("Prayer_Bless","Spell_DispelMagic"))==1,"Paladin swaps one spell");
        check(Crownfall5ePreparedSpells.isPrepared(paladin.mob,"Spell_DispelMagic"),"Paladin replacement is prepared");

        final FakeMob druid=new FakeMob();
        check(Crownfall5ePreparedSpells.prepare(druid.mob,"DRUID",3,"Chant_Goodberry"),"Druid prepares Goodberry");
        check(Crownfall5eRestSpellSwaps.apply(druid.mob,"DRUID",3,RestType.LONG,
            Arrays.asList("Chant_Goodberry","Chant_Barkskin"))==1,"Druid can swap on a long rest");
    }

    private static void testWizardSwaps()
    {
        final FakeMob wizard=new FakeMob();
        for(final String id:Arrays.asList("Spell_Shield","Spell_Sleep","Spell_MagicMissile","Spell_BurningHands"))
            check(Crownfall5eWizardSpellbook.learn(wizard.mob,1,id),"record Wizard book entry "+id);
        check(Crownfall5ePreparedSpells.prepare(wizard.mob,"WIZARD",1,"Spell_Shield"),"Wizard prepares Shield");
        check(Crownfall5ePreparedSpells.prepare(wizard.mob,"WIZARD",1,"Spell_Sleep"),"Wizard prepares Sleep");
        rejectSwap(wizard,"WIZARD",5,RestType.LONG,"Spell_Shield","Spell_FeatherFall");
        rejectSwap(wizard,"WIZARD",4,RestType.SHORT,"Spell_Shield","Spell_MagicMissile");
        rejectSwap(wizard,"WIZARD",5,RestType.SHORT,"Spell_Shield","Spell_MagicMissile","Spell_Sleep","Spell_BurningHands");
        check(Crownfall5eRestSpellSwaps.apply(wizard.mob,"WIZARD",5,RestType.SHORT,
            Arrays.asList("Spell_Shield","Spell_MagicMissile"))==1,"Memorize Spell swaps one book spell at level 5");
        check(Crownfall5eWizardSpellbook.knows(wizard.mob,"Spell_Shield"),"the old spell remains in the book");
        check(Crownfall5eRestSpellSwaps.apply(wizard.mob,"WIZARD",5,RestType.LONG,
            Arrays.asList("Spell_MagicMissile","Spell_Shield","Spell_Sleep","Spell_BurningHands"))==2,"Wizard swaps multiple book spells on a long rest");
    }

    private static void testRangerSwaps()
    {
        final FakeMob ranger=new FakeMob();
        check(Crownfall5eKnownSpells.learn(ranger.mob,"RANGER",1,"Chant_Goodberry"),"Ranger records Goodberry");
        check(!Crownfall5eKnownSpells.replace(ranger.mob,"RANGER",5,"Chant_Goodberry","Chant_Barkskin"),
            "the level-up command cannot bypass the Ranger rest requirement");
        rejectSwap(ranger,"RANGER",1,RestType.LONG,"Chant_Goodberry","Chant_Barkskin");
        rejectSwap(ranger,"RANGER",5,RestType.LONG,"Chant_Goodberry","Chant_Barkskin","Chant_Goodberry","Prayer_CureLight");
        check(Crownfall5eRestSpellSwaps.apply(ranger.mob,"RANGER",5,RestType.LONG,
            Arrays.asList("Chant_Goodberry","Chant_Barkskin"))==1,"Ranger swaps one spell on a long rest");
        check(Crownfall5eKnownSpells.count(ranger.mob,false)==1 && Crownfall5eKnownSpells.knows(ranger.mob,"Chant_Barkskin"),
            "Ranger casting reads the updated selection");
    }

    private static void rejectSwap(final FakeMob fake, final String className, final int level,
                                   final RestType rest, final String... spellIDs)
    {
        final Set<String> original=new HashSet<String>(fake.tattoos);
        try
        {
            Crownfall5eRestSpellSwaps.apply(fake.mob,className,level,rest,Arrays.asList(spellIDs));
            throw new AssertionError("Accepted invalid swap for "+className+": "+Arrays.toString(spellIDs));
        }
        catch(final IllegalArgumentException expected)
        {
            check(fake.tattoos.equals(original),"invalid swap leaves the prior list intact");
        }
    }

    private static void check(final boolean ok, final String label) { if(!ok) throw new RuntimeException("FAIL: "+label); }

    private static final class FakeMob implements InvocationHandler
    {
        final Set<String> tattoos=new HashSet<String>();
        final MOB mob=(MOB)Proxy.newProxyInstance(MOB.class.getClassLoader(),new Class<?>[]{MOB.class},this);
        String blockedDeletion;
        public Object invoke(final Object proxy, final Method method, final Object[] args)
        {
            final String n=method.getName();
            if(n.equals("addTattoo")) { tattoos.add((String)args[0]); return Boolean.TRUE; }
            if(n.equals("delTattoo")) return !args[0].equals(blockedDeletion) && tattoos.remove((String)args[0]);
            if(n.equals("findTattoo")) return tattoos.contains((String)args[0])?tattoo((String)args[0]):null;
            if(n.equals("findTattooStartsWith"))
            { final String p=(String)args[0]; for(final String t:tattoos) if(t.startsWith(p)) return tattoo(t); return null; }
            if(n.equals("isMonster")) return Boolean.FALSE;
            if(n.equals("toString")) return "FakeMob";
            if(n.equals("hashCode")) return Integer.valueOf(System.identityHashCode(proxy));
            if(n.equals("equals")) return Boolean.valueOf(proxy==args[0]);
            final Class<?> r=method.getReturnType();
            if(r==Boolean.TYPE) return Boolean.FALSE;
            if(r==Integer.TYPE) return Integer.valueOf(0);
            if(r==Long.TYPE) return Long.valueOf(0);
            return null;
        }
        private Tattoo tattoo(final String name)
        {
            return (Tattoo)Proxy.newProxyInstance(Tattoo.class.getClassLoader(),new Class<?>[]{Tattoo.class},new InvocationHandler(){
                public Object invoke(final Object p, final Method m, final Object[] a)
                { if(m.getName().equals("getTattooName")) return name; if(m.getName().equals("toString")) return name; return null; }
            });
        }
    }
}
