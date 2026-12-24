package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;

/** Persistence regression test using a small dynamic MOB/Tattoo test double. */
public class Crownfall5eFeatureDataTest
{
    public static void main(String[] args)
    {
        final Map<String,String> tattoos=new HashMap<String,String>();
        final MOB mob=(MOB)Proxy.newProxyInstance(MOB.class.getClassLoader(),new Class<?>[]{MOB.class},new InvocationHandler()
        {
            public Object invoke(Object proxy,Method method,Object[] args)
            {
                final String n=method.getName();
                if(n.equals("addTattoo")) { tattoos.put((String)args[0],(String)args[0]); return Boolean.TRUE; }
                if(n.equals("delTattoo")) { tattoos.remove((String)args[0]); return Boolean.TRUE; }
                if(n.equals("tattoos")) {
                    java.util.List<Tattoo> values=new java.util.ArrayList<>();
                    for(String value:tattoos.keySet()) values.add(tattoo(value));
                    return java.util.Collections.enumeration(values);
                }
                if(n.equals("findTattooStartsWith"))
                {
                    final String prefix=(String)args[0];
                    for(final String value:tattoos.keySet()) if(value.startsWith(prefix)) return tattoo(value);
                    return null;
                }
                if(n.equals("toString")) return "TestMOB";
                if(n.equals("hashCode")) return Integer.valueOf(1);
                if(n.equals("equals")) return Boolean.valueOf(proxy==args[0]);
                return null;
            }
        });
        final java.util.List<Crownfall5eFeatureData.Entry> initial=Crownfall5eFeatureData.load(mob,"FIGHTER",9,10);
        check(initial.size()==3,"fighter pools at level 5");
        check(Crownfall5eFeatureData.spend(mob,"FIGHTER",9,10,"Second Wind",1),"spend second wind");
        check(Crownfall5eFeatureData.load(mob,"FIGHTER",9,10).get(0).current==0,"spent resource persisted");
        Crownfall5eFeatureData.rest(mob,"FIGHTER",9,10,Crownfall5eFeatures.RestType.SHORT);
        final java.util.List<Crownfall5eFeatureData.Entry> afterShort=Crownfall5eFeatureData.load(mob,"FIGHTER",9,10);
        check(afterShort.get(0).current==1,"short rest restores Second Wind");
        check(afterShort.get(1).current==1,"short rest restores Action Surge");
        check(afterShort.get(2).current==1,"short rest does not restore Indomitable");
        Crownfall5eFeatureData.spend(mob,"FIGHTER",9,10,"Indomitable",1);
        Crownfall5eFeatureData.rest(mob,"FIGHTER",9,10,Crownfall5eFeatures.RestType.LONG);
        check(Crownfall5eFeatureData.load(mob,"FIGHTER",9,10).get(2).current==1,"long rest restores Indomitable");
        check(Crownfall5eFeatureData.restore(mob,"FIGHTER",9,10,"Second Wind",1)==0,"restore does not exceed maximum");
        Crownfall5eFeatureData.spend(mob,"MONK",20,10,"Focus Points",20);
        check(Crownfall5eFeatureData.restore(mob,"MONK",20,10,"Focus Points",4)==4,"partial resource restoration returns actual amount");
        check(Crownfall5eFeatureData.load(mob,"MONK",20,10).get(0).current==4,"partial restoration persists");
        check(Crownfall5eFeatureData.restore(mob,"MONK",20,10,"Focus Points",99)==16,"restoration is capped at resource maximum");
        check(Crownfall5eFeatureData.load(mob,"MONK",20,10).get(0).current==20,"capped restoration persists");
        System.out.println("PASS: resource tattoos persist spends and apply short/long-rest recovery rules.");
    }
    private static Tattoo tattoo(final String name)
    {
        return (Tattoo)Proxy.newProxyInstance(Tattoo.class.getClassLoader(),new Class<?>[]{Tattoo.class},new InvocationHandler()
        {
            public Object invoke(Object proxy,Method method,Object[] args)
            {
                if(method.getName().equals("getTattooName")) return name;
                if(method.getName().equals("toString")) return name;
                return null;
            }
        });
    }
    private static void check(boolean ok,String message)
    { if(!ok) throw new RuntimeException("FAIL: "+message); }
}
