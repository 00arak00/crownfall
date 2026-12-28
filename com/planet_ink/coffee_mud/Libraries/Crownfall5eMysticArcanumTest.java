package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

public class Crownfall5eMysticArcanumTest
{
    public static void main(final String[] args)
    {
        check(Crownfall5eMysticArcanum.requiredCharacterLevel(6)==11,"6th-level unlock");
        check(Crownfall5eMysticArcanum.requiredCharacterLevel(7)==13,"7th-level unlock");
        check(Crownfall5eMysticArcanum.requiredCharacterLevel(8)==15,"8th-level unlock");
        check(Crownfall5eMysticArcanum.requiredCharacterLevel(9)==17,"9th-level unlock");
        check(!Crownfall5eMysticArcanum.unlocked(10,6),"cannot unlock early");
        check(!Crownfall5eMysticArcanum.unlocked(16,9),"cannot unlock 9th-level arcanum early");
        final FakeMob f=new FakeMob();
        check(Crownfall5eMysticArcanum.learn(f.mob,11,6,"Spell_TestSix"),"learn level-six arcanum");
        check(!Crownfall5eMysticArcanum.learn(f.mob,11,6,"Spell_Replacement"),"do not silently replace selection");
        check(!Crownfall5eMysticArcanum.canCast(f.mob,11,6,"Spell_Wrong"),"must cast selected spell");
        check(Crownfall5eMysticArcanum.canCast(f.mob,11,6,"Spell_TestSix"),"selected arcanum initially available");
        check(Crownfall5eMysticArcanum.markUsed(f.mob,11,6,"Spell_TestSix"),"spend arcanum use");
        check(!Crownfall5eMysticArcanum.canCast(f.mob,11,6,"Spell_TestSix"),"cannot reuse before long rest");
        Crownfall5eMysticArcanum.restoreLongRest(f.mob);
        check(Crownfall5eMysticArcanum.canCast(f.mob,11,6,"Spell_TestSix"),"long rest restores use");
        check(Crownfall5eMysticArcanum.learn(f.mob,13,7,"Prayer_TestSeven"),"learn level-seven arcanum at 13");
        check(Crownfall5eMysticArcanum.learn(f.mob,15,8,"Chant_TestEight"),"learn level-eight arcanum at 15");
        check(Crownfall5eMysticArcanum.learn(f.mob,17,9,"Spell_TestNine"),"learn level-nine arcanum at 17");
        check(!Crownfall5eMysticArcanum.learn(f.mob,10,6,"Spell_Early"),"cannot record before unlock");
        check(!Crownfall5eMysticArcanum.learn(f.mob,20,5,"Spell_Invalid"),"only levels 6-9 are valid");
        check(!Crownfall5eMysticArcanum.learn(f.mob,20,6,"Bad:ID"),"reject malformed ability ID");
        check(!Crownfall5eMysticArcanum.replace(f.mob,11,6,"Spell_Replacement"),"replacement requires gaining another Warlock level");
        check(Crownfall5eMysticArcanum.markUsed(f.mob,17,6,"Spell_TestSix"),"spend arcanum before replacement");
        check(Crownfall5eMysticArcanum.replace(f.mob,17,6,"Spell_Replacement"),"replace a selected arcanum at level-up");
        check(Crownfall5eMysticArcanum.isUsed(f.mob,6) && !Crownfall5eMysticArcanum.canCast(f.mob,17,6,"Spell_Replacement"),
            "replacing an arcanum does not refund the use");
        check(!Crownfall5eMysticArcanum.replace(f.mob,17,7,"Spell_SecondReplacement"),"limit replacement to one per Warlock level");
        Crownfall5eMysticArcanum.restoreLongRest(f.mob);
        check(Crownfall5eMysticArcanum.canCast(f.mob,17,6,"Spell_Replacement"),"long rest readies the replacement");
        System.out.println("PASS: Warlock Mystic Arcanum unlocks, persistent selections, once-per-long-rest use, and recovery.");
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
            if(n.equals("toString")) return "FakeMysticArcanum";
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
