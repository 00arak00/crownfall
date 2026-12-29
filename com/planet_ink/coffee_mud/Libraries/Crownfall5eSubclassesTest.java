package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

public class Crownfall5eSubclassesTest
{
    private static void check(final boolean ok, final String message)
    { if(!ok) throw new RuntimeException("FAIL: "+message); }
    public static void main(final String[] args)
    {
        final String[][] classes={
            {"BARBARIAN","BERSERKER","TOTEM_WARRIOR"},{"BARD","LORE","VALOR"},
            {"CLERIC","LIFE","WAR"},{"DRUID","LAND","MOON"},
            {"FIGHTER","CHAMPION","BATTLE_MASTER"},{"MONK","OPEN_HAND","SHADOW"},
            {"PALADIN","DEVOTION","VENGEANCE"},{"RANGER","HUNTER","BEAST_MASTER"},
            {"ROGUE","THIEF","ASSASSIN"},{"SORCERER","DRACONIC_BLOODLINE","WILD_MAGIC"},
            {"WARLOCK","ARCHFEY","FIEND"},{"WIZARD","ABJURATION","EVOCATION"}};
        for(final String[] row:classes)
        {
            check(Crownfall5eSubclasses.options(row[0]).size()>=2,row[0]+" has subclass options");
            check(Crownfall5eSubclasses.supports(row[0],row[1]),row[0]+" supports first option");
            check(Crownfall5eSubclasses.supports(row[0],row[2]),row[0]+" supports second option");
            check(Crownfall5eSubclasses.choiceLevel(row[0])==1||Crownfall5eSubclasses.choiceLevel(row[0])==2||Crownfall5eSubclasses.choiceLevel(row[0])==3,row[0]+" has valid subclass choice level");
        }
        check(Crownfall5eSubclasses.choiceLevel("CLERIC")==1,"Cleric domain at level 1");
        check(Crownfall5eSubclasses.choiceLevel("SORCERER")==3,"2024 Sorcerer subclass at level 3");
        check(Crownfall5eSubclasses.choiceLevel("WARLOCK")==3,"2024 Otherworldly Patron at level 3");
        check(Crownfall5eSubclasses.choiceLevel("DRUID")==2,"Druid Circle at level 2");
        check(Crownfall5eSubclasses.choiceLevel("WIZARD")==3,"Wizard subclass at level 3");
        check(Crownfall5eSubclasses.choiceLevel("FIGHTER")==3,"Fighter archetype at level 3");
        check(Crownfall5eSubclasses.criticalThreshold("FIGHTER",2,"CHAMPION")==20,"no Champion feature before level 3");
        check(Crownfall5eSubclasses.criticalThreshold("FIGHTER",3,"CHAMPION")==19,"Improved Critical at level 3");
        check(Crownfall5eSubclasses.criticalThreshold("FIGHTER",15,"CHAMPION")==18,"Superior Critical at level 15");
        check(Crownfall5eSubclasses.criticalThreshold("ROGUE",20,"CHAMPION")==20,"Champion is Fighter-only");
        final FakeMob cleric=new FakeMob();
        check(!Crownfall5eSubclasses.choose(cleric.mob,"CLERIC",0,"LIFE"),"cannot choose Cleric domain below level 1");
        check(Crownfall5eSubclasses.choose(cleric.mob,"CLERIC",1,"LIFE"),"Cleric can choose domain at level 1");
        check("LIFE".equals(Crownfall5eSubclasses.selected(cleric.mob)),"subclass persists in tattoo");
        check(!Crownfall5eSubclasses.choose(cleric.mob,"CLERIC",5,"WAR"),"cannot choose a second subclass");
        final FakeMob fighter=new FakeMob();
        check(!Crownfall5eSubclasses.choose(fighter.mob,"FIGHTER",2,"CHAMPION"),"Fighter cannot choose before level 3");
        check(Crownfall5eSubclasses.choose(fighter.mob,"FIGHTER",3,"BATTLE MASTER"),"subclass names accept spaces");
        check("BATTLE_MASTER".equals(Crownfall5eSubclasses.selected(fighter.mob)),"canonical subclass stored");
        final FakeMob wizard=new FakeMob();
        check(!Crownfall5eSubclasses.choose(wizard.mob,"WIZARD",2,"Evoker"),"Evoker unlocks at level 3");
        check(Crownfall5eSubclasses.choose(wizard.mob,"WIZARD",3,"Evoker"),"2024 Evoker name accepted");
        check("EVOCATION".equals(Crownfall5eSubclasses.selected(wizard.mob)),"Evoker uses the existing persistent subclass ID");
        check(Crownfall5eSubclasses.summary("WIZARD",14,"EVOCATION").contains("Overchannel"),"Evocation shows the Evoker milestones");
        System.out.println("PASS: subclass choices, unlock levels, persistence, and implemented feature milestones.");
    }
    private static final class FakeMob implements InvocationHandler
    {
        final Set<String> tattoos=new HashSet<String>();
        final MOB mob=(MOB)Proxy.newProxyInstance(MOB.class.getClassLoader(),new Class<?>[]{MOB.class},this);
        public Object invoke(final Object proxy, final Method method, final Object[] args)
        {
            final String n=method.getName();
            if(n.equals("addTattoo")){tattoos.add((String)args[0]);return Boolean.TRUE;}
            if(n.equals("findTattooStartsWith")){for(final String t:tattoos)if(t.startsWith((String)args[0]))return tattoo(t);return null;}
            if(n.equals("findTattoo"))return tattoos.contains((String)args[0])?tattoo((String)args[0]):null;
            if(n.equals("tattoos"))
            {
                final java.util.List<Tattoo> tags=new java.util.ArrayList<>();
                for(final String name:tattoos) tags.add(tattoo(name));
                return java.util.Collections.enumeration(tags);
            }
            if(n.equals("isMonster"))return Boolean.FALSE;
            if(n.equals("toString"))return "FakeSubclassMob";
            if(n.equals("hashCode"))return Integer.valueOf(System.identityHashCode(proxy));
            if(n.equals("equals"))return Boolean.valueOf(proxy==args[0]);
            final Class<?> r=method.getReturnType();
            if(r==Boolean.TYPE)return Boolean.FALSE;
            if(r==Integer.TYPE)return Integer.valueOf(0);
            if(r==Long.TYPE)return Long.valueOf(0L);
            return null;
        }
        private Tattoo tattoo(final String name)
        {
            return (Tattoo)Proxy.newProxyInstance(Tattoo.class.getClassLoader(),new Class<?>[]{Tattoo.class},new InvocationHandler(){
                public Object invoke(final Object p,final Method m,final Object[] a){if(m.getName().equals("getTattooName"))return name;if(m.getName().equals("toString"))return name;return null;}
            });
        }
    }
}
