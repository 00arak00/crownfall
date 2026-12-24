package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

public class Crownfall5eKnownSpellsTest
{
    public static void main(final String[] args)
    {
        check(Crownfall5eKnownSpells.leveledCapacity("BARD",1)==4,"Bard level 1 known spells");
        check(Crownfall5eKnownSpells.leveledCapacity("BARD",20)==22,"Bard level 20 known spells");
        check(Crownfall5eKnownSpells.leveledCapacity("SORCERER",1)==2,"Sorcerer level 1 known spells");
        check(Crownfall5eKnownSpells.leveledCapacity("SORCERER",20)==15,"Sorcerer level 20 known spells");
        check(Crownfall5eKnownSpells.leveledCapacity("RANGER",1)==0,"Ranger has no spells at level 1");
        check(Crownfall5eKnownSpells.leveledCapacity("RANGER",2)==2,"Ranger learns spells at level 2");
        check(Crownfall5eKnownSpells.leveledCapacity("RANGER",7)==5,"Ranger gains fifth known spell at level 7");
        check(Crownfall5eKnownSpells.leveledCapacity("RANGER",20)==11,"Ranger level 20 known spells");
        check(Crownfall5eKnownSpells.cantripCapacity("SORCERER",1)==4,"Sorcerer cantrip progression");
        check(Crownfall5eKnownSpells.cantripCapacity("SORCERER",10)==6,"Sorcerer level 10 cantrip progression");
        check(Crownfall5eKnownSpells.cantripCapacity("BARD",4)==3,"Bard level 4 cantrip progression");
        check(Crownfall5eKnownSpells.leveledCapacity("WARLOCK",1)==2,"Warlock level 1 known spells");
        check(Crownfall5eKnownSpells.leveledCapacity("WARLOCK",20)==15,"Warlock level 20 known spells");
        check(Crownfall5eKnownSpells.cantripCapacity("WARLOCK",1)==2,"Warlock starts with two cantrips");
        check(Crownfall5eKnownSpells.cantripCapacity("WARLOCK",10)==4,"Warlock gains fourth cantrip at level 10");
        final FakeMob f=new FakeMob();
        check(Crownfall5eKnownSpells.canLearn(f.mob,"BARD",1,"Spell_Prestidigitation"),"Bard can learn catalog cantrip");
        check(Crownfall5eKnownSpells.learn(f.mob,"BARD",1,"Spell_Prestidigitation"),"learn Bard cantrip");
        check(Crownfall5eKnownSpells.knows(f.mob,"spell_prestidigitation"),"cantrip tattoo lookup");
        check(Crownfall5eKnownSpells.canLearn(f.mob,"BARD",1,"Spell_FeatherFall"),"Bard can learn first-level spell");
        check(!Crownfall5eKnownSpells.canLearn(f.mob,"BARD",1,"Spell_Fireball"),"cannot learn spell above current slot level");
        check(!Crownfall5eKnownSpells.canLearn(f.mob,"RANGER",1,"Chant_Goodberry"),"Ranger cannot learn before spellcasting level");
        check(Crownfall5eKnownSpells.canLearn(f.mob,"RANGER",2,"Chant_Goodberry"),"Ranger can learn at level 2");
        final FakeMob warlock=new FakeMob();
        check(Crownfall5eKnownSpells.canLearn(warlock.mob,"WARLOCK",1,"Spell_Prestidigitation"),"Warlock can learn a class cantrip");
        check(Crownfall5eKnownSpells.learn(warlock.mob,"WARLOCK",1,"Spell_Prestidigitation"),"Warlock learns a cantrip");
        check(Crownfall5eKnownSpells.canLearn(warlock.mob,"WARLOCK",1,"Spell_DetectMagic"),"Warlock can learn first-level spell");
        check(!Crownfall5eKnownSpells.canLearn(warlock.mob,"WARLOCK",1,"Spell_DispelMagic"),"Warlock cannot learn third-level spell before Pact slot level 3");
        check(Crownfall5eKnownSpells.canLearn(warlock.mob,"WARLOCK",5,"Spell_DispelMagic"),"Warlock can learn third-level spell when Pact slots reach level 3");
        final FakeMob replacement=new FakeMob();
        check(Crownfall5eKnownSpells.learn(replacement.mob,"SORCERER",5,"Spell_MagicMissile"),"learn original Sorcerer spell");
        check(Crownfall5eKnownSpells.canReplace(replacement.mob,"SORCERER",6,"Spell_MagicMissile","Spell_Shield"),"can replace a known spell with a currently available class spell");
        check(Crownfall5eKnownSpells.replace(replacement.mob,"SORCERER",6,"Spell_MagicMissile","Spell_Shield"),"replace spell at level-up");
        check(!Crownfall5eKnownSpells.knows(replacement.mob,"Spell_MagicMissile"),"old spell removed");
        check(Crownfall5eKnownSpells.knows(replacement.mob,"Spell_Shield"),"new spell recorded");
        check(!Crownfall5eKnownSpells.canReplace(replacement.mob,"SORCERER",6,"Spell_Shield","Spell_MagicMissile"),"only one replacement at a given level");
        check(!Crownfall5eKnownSpells.canReplace(replacement.mob,"SORCERER",6,"Spell_Shield","Spell_Fireball"),"cannot replace into a spell above current slot level");
        System.out.println("PASS: Bard, Sorcerer, Ranger, and Warlock known-spell progression and level-up replacement gates.");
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
            if(n.equals("findTattooStartsWith")) { for(final String t:tattoos) if(t.startsWith((String)args[0])) return tattoo(t); return null; }
            if(n.equals("isMonster")) return Boolean.FALSE;
            if(n.equals("toString")) return "FakeKnownCaster";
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
