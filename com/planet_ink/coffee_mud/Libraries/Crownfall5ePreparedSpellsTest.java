package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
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
        System.out.println("PASS: prepared spell eligibility, class capacity, limits, and tattoo persistence.");
    }
    private static void check(final boolean ok, final String label) { if(!ok) throw new RuntimeException("FAIL: "+label); }

    private static final class FakeMob implements InvocationHandler
    {
        final Set<String> tattoos=new HashSet<String>();
        final MOB mob=(MOB)Proxy.newProxyInstance(MOB.class.getClassLoader(),new Class<?>[]{MOB.class},this);
        public Object invoke(final Object proxy, final Method method, final Object[] args)
        {
            final String n=method.getName();
            if(n.equals("addTattoo")) { tattoos.add((String)args[0]); return Boolean.TRUE; }
            if(n.equals("delTattoo")) { tattoos.remove((String)args[0]); return Boolean.TRUE; }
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
