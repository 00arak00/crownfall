package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

public class Crownfall5eWizardSpellbookTest
{
    public static void main(final String[] args)
    {
        final FakeMob f=new FakeMob();
        check(Crownfall5eWizardSpellbook.bookCapacity(1)==6,"level 1 spellbook capacity is six");
        check(Crownfall5eWizardSpellbook.bookCapacity(5)==14,"two additional entries per level");
        check(Crownfall5eWizardSpellbook.canLearn(f.mob,1,"Spell_MagicMissile"),"Wizard can learn level 1 spell");
        check(!Crownfall5eWizardSpellbook.canLearn(f.mob,1,"Spell_Fireball"),"cannot learn unavailable spell level");
        check(!Crownfall5eWizardSpellbook.canLearn(f.mob,1,"Spell_Light"),"cantrips are not spellbook entries");
        check(!Crownfall5eWizardSpellbook.canLearn(f.mob,1,"Prayer_Bless"),"cannot learn non-Wizard spell");
        check(Crownfall5eWizardSpellbook.learn(f.mob,1,"Spell_MagicMissile"),"learn awarded spell");
        check(Crownfall5eWizardSpellbook.knows(f.mob,"spell_magicmissile"),"book lookup is case-insensitive");
        check(!Crownfall5eWizardSpellbook.learn(f.mob,1,"Spell_MagicMissile"),"duplicate learning rejected");
        check(Crownfall5ePreparedSpells.isPreparedCaster("WIZARD"),"Wizard uses prepared spells");
        check(Crownfall5ePreparedSpells.prepare(f.mob,"WIZARD",1,"Spell_MagicMissile"),"Wizard prepares a book spell");
        check(!Crownfall5ePreparedSpells.prepare(f.mob,"WIZARD",1,"Spell_Shield"),"Wizard cannot prepare a spell absent from book");
        for(final String id:new String[]{"Spell_Shield","Spell_BurningHands","Spell_FeatherFall"})
        {
            check(Crownfall5eWizardSpellbook.learn(f.mob,1,id),"record "+id+" in spellbook");
            check(Crownfall5ePreparedSpells.prepare(f.mob,"WIZARD",1,id),"prepare "+id+" from spellbook");
        }
        check(Crownfall5eWizardSpellbook.learn(f.mob,1,"Spell_Sleep"),"record a fifth spellbook entry");
        check(!Crownfall5ePreparedSpells.prepare(f.mob,"WIZARD",1,"Spell_Sleep"),"four prepared spells exhaust level 1 capacity");
        check(Crownfall5ePreparedSpells.unprepare(f.mob,"Spell_Shield"),"unprepare to free a selection");
        check(Crownfall5ePreparedSpells.prepare(f.mob,"WIZARD",1,"Spell_Sleep"),"prepare another spell after freeing a selection");
        System.out.println("PASS: Wizard spellbook learning, class/level gates, persistence, and preparation integration.");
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
            if(n.equals("isMonster")) return Boolean.FALSE;
            if(n.equals("toString")) return "FakeWizard";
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
