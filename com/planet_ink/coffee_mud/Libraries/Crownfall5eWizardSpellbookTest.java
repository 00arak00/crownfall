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
        check(Crownfall5eWizardSpellbook.learn(f.mob,1,"Spell_MageArmor"),"fill the level-1 research allowance");
        check(!Crownfall5eWizardSpellbook.canLearn(f.mob,1,"Spell_DetectMagic"),"research allowance is bounded");
        check(Crownfall5eWizardSpellbook.copy(f.mob,1,"Spell_DetectMagic"),"copied entries can exceed research allowance");
        check(Crownfall5eWizardSpellbook.knows(f.mob,"Spell_DetectMagic"),"copied spell is available from the book");
        check(!Crownfall5eWizardSpellbook.canLearn(f.mob,1,"Spell_ComprehendLangs"),"transcriptions preserve research allowance");
        check(Crownfall5eWizardSpellbook.learnCantrip(f.mob,1,"Spell_Light")
            && Crownfall5eWizardSpellbook.learnCantrip(f.mob,1,"Spell_Prestidigitation")
            && Crownfall5eWizardSpellbook.learnCantrip(f.mob,1,"Spell_ShockingGrasp"),"Wizard level 1 gets three cantrips");
        check(!Crownfall5eWizardSpellbook.learnCantrip(f.mob,1,"Spell_MinorImage"),"cantrips have a separate capacity");
        Crownfall5eWizardSpellbook.swapCantrip(f.mob,Crownfall5eCombat.CoreClass.WIZARD,1,
            java.util.Arrays.asList("Spell_Light","Spell_MinorImage"));
        check(!Crownfall5eWizardSpellbook.knowsCantrip(f.mob,"Spell_Light")
            && Crownfall5eWizardSpellbook.knowsCantrip(f.mob,"Spell_MinorImage"),"long-rest cantrip swap changes the known list");
        check(Crownfall5eWizardSpellbook.learn(f.mob,18,"Spell_MirrorImage"),"record a level-2 mastery candidate");
        f.mob.addTattoo("CROWNfall5E_MASTERY:Spell_Shield");
        check(!Crownfall5eWizardCapstones.alwaysPrepared(f.mob,"WIZARD",18,"Spell_Shield"),"legacy reaction selection no longer gives free casts");
        check(Crownfall5eWizardCapstones.setMastery(f.mob,18,"Spell_MagicMissile","Spell_MirrorImage"),"choose a legal mastery pair");
        check(!Crownfall5eWizardCapstones.setMastery(f.mob,18,"Spell_Sleep","Spell_MirrorImage"),"existing mastery requires a rest for replacement");
        check(!Crownfall5ePreparedSpells.isPrepared(f.mob,"Spell_MagicMissile"),"mastery frees the ordinary prep selection");
        Crownfall5eWizardCapstones.swap(f.mob,18,java.util.Arrays.asList("Spell_MagicMissile","Spell_Sleep"));
        check(Crownfall5eWizardCapstones.isFreeCast(f.mob,"Spell_Sleep",1,"WIZARD",18),"one same-level mastery choice changes");
        check(Crownfall5eWizardSpellbook.learn(f.mob,20,"Spell_Fireball")
            && Crownfall5eWizardSpellbook.learn(f.mob,20,"Spell_Fly"),"record two signature candidates");
        check(Crownfall5eWizardCapstones.setSignatures(f.mob,20,"Spell_Fireball","Spell_Fly"),"select signatures once");
        check(!Crownfall5eWizardCapstones.castSignature(f.mob,"Spell_Fireball",()->false)
            && Crownfall5eWizardCapstones.isFreeCast(f.mob,"Spell_Fireball",3,"WIZARD",20),"failed cast leaves signature ready");
        check(Crownfall5eWizardCapstones.castSignature(f.mob,"Spell_Fireball",()->true)
            && !Crownfall5eWizardCapstones.setSignatures(f.mob,20,"Spell_Fireball","Spell_Fly")
            && !Crownfall5eWizardCapstones.isFreeCast(f.mob,"Spell_Fireball",3,"WIZARD",20),"reselecting signatures cannot refill the use");
        Crownfall5eWizardCapstones.restoreOnRest(f.mob);
        check(Crownfall5eWizardCapstones.isFreeCast(f.mob,"Spell_Fireball",3,"WIZARD",20),"rest refills signature");
        check(Crownfall5eEvoker2024.savantAward(2,1,i->false)==1,"first level-3 award can add a level-1 Evocation spell");
        check(Crownfall5eEvoker2024.savantAward(2,2,i->i==1)==2,"second level-3 award can add a level-2 Evocation spell");
        check(Crownfall5eEvoker2024.savantAward(2,3,i->false)==0,"level-3 awards cannot add a level-3 spell");
        check(Crownfall5eEvoker2024.savantAward(3,1,i->i<3)==3,"new slot tier can award a lower-level spell");
        check(Crownfall5eWizardSpellbook.addSavant(f.mob,Crownfall5eSpellCatalog.find("Spell_CrownfallThunderwave"),1)
            && Crownfall5eWizardSpellbook.knows(f.mob,"Spell_CrownfallThunderwave"),"Savant entry goes in the Wizard book");
        check(!Crownfall5eWizardSpellbook.addSavant(f.mob,Crownfall5eSpellCatalog.find("Spell_CrownfallShatter"),1),
            "a Savant award cannot be reused");
        System.out.println("PASS: Wizard spellbook, cantrips, Savant awards, transcription allowance, preparation, and capstone state.");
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
            if(n.equals("tattoos"))
            {
                final java.util.List<Tattoo> all=new java.util.ArrayList<>();
                for(final String tag:tattoos) all.add(tattoo(tag));
                return java.util.Collections.enumeration(all);
            }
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
