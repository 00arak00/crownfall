package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import com.planet_ink.coffee_mud.Common.DefaultTattoo;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.Libraries.interfaces.DiceLibrary;
import com.planet_ink.coffee_mud.core.CMProps;

/** Integration test: real roll resolver with scripted dice and minimal engine actors. */
public final class Crownfall5eBrutalCombat2024Test {
    private static final class ScriptedDice {
        int[] results;
        int index;
        void source(int... values) { results=values;index=0; }
        int roll(int number,int die,int mod) {
            if(die==10 && number==4 && mod==0) return 24;
            if(number!=1||die!=20||index>=results.length) throw new AssertionError("Unexpected roll");
            return results[index++]+mod;
        }
    }
    private static final Room arena=actor(Room.class,"Arena",0);
    private static <T> T actor(Class<T> type,String id,int score) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(self,method,args)->{
            switch(method.getName()) {
            case "equals": return self==args[0];
            case "hashCode": return System.identityHashCode(self);
            case "ID": return id;
            case "location": return arena;
            case "getStat": return id.equals("BARBARIAN") && (Integer)args[0]==CharStats.STAT_DEXTERITY?score+2:score;
            case "weaponClassification": return Weapon.CLASS_SWORD;
            case "items": return Collections.enumeration(Collections.emptyList());
            case "charStats": return actor(CharStats.class,id,score);
            case "tattoos":
                return Collections.enumeration(Arrays.asList(
                    new DefaultTattoo().set("CROWNFALL5E_CLASS:"+id),
                    new DefaultTattoo().set("CROWNFALL5E_XP:355000")));
            case "findTattooStartsWith": return null; // Stock prefix lookup compares the ID.
            default:
                if(method.getReturnType()==boolean.class) return false;
                if(method.getReturnType()==int.class) return 0;
                return null;
            }
        }));
    }
    private static void check(boolean ok,String reason){if(!ok)throw new AssertionError(reason);}
    private static void exercise() {
        new CMProps();
        CMLib.initialize();
        ScriptedDice dice=new ScriptedDice();
        CMLib.registerLibrary((DiceLibrary)Proxy.newProxyInstance(DiceLibrary.class.getClassLoader(),
            new Class<?>[]{DiceLibrary.class},(self,method,args)->{
                if(!method.getName().equals("roll")) throw new AssertionError(method.getName());
                return dice.roll((Integer)args[0],(Integer)args[1],(Integer)args[2]);
            }));
        MOB barb=actor(MOB.class,"BARBARIAN",10);
        MOB enemy=actor(MOB.class,"FIGHTER",20);
        MOB ally=actor(MOB.class,"FIGHTER",10);
        Weapon sword=actor(Weapon.class,"Sword",10);
        Weapon dagger=actor(Weapon.class,"Dagger",10);
        List<String> choice=Arrays.asList("SUNDERING","STAGGERING");
        check(Crownfall5eCharacterData.load(barb).level==20,"CoffeeMud uppercase class and XP tattoos");
        check(Crownfall5eRecklessAttack.brutal(barb,choice).contains("readied"),"command");
        dice.source(2);
        Crownfall5eCombat.AttackResult first=Crownfall5eCombat.resolveAttack(barb,enemy,dagger,true);
        check(!first.hit&&first.strike==null,"Dex attack ignores Brutal Strike");
        dice.source(20);
        Crownfall5eCombat.AttackResult hit=Crownfall5eCombat.resolveAttack(barb,enemy,sword,true);
        check(hit.hit&&hit.critical&&hit.strike!=null&&hit.strike.dice(true)==4,"critical strike");
        check(hit.brutalDamage()==24,"critical gets four d10");
        dice.source(1,20);
        check(Crownfall5eCombat.resolveAttack(barb,enemy,sword,true).hit&&dice.index==2,"later advantage");
        dice.source(1,20);
        check(Crownfall5eCombat.resolveAttack(enemy,barb,sword,true).hit&&dice.index==2,"incoming advantage");
        Crownfall5eRecklessAttack.delivered(barb,enemy,hit.strike,hit.window);
        check(Crownfall5eRecklessAttack.staggeredSave(enemy)&&!Crownfall5eRecklessAttack.staggeredSave(enemy),"next save");
        dice.source(5);
        check(Crownfall5eCombat.resolveAttack(ally,enemy,sword,true).hit,"5 + 6 proficiency + 5 Sundering beats AC 15");
        dice.source(5);
        check(!Crownfall5eCombat.resolveAttack(ally,enemy,sword,true).hit,"Sundering spent");
        MOB other=actor(MOB.class,"BARBARIAN",10);
        Crownfall5eRecklessAttack.brutal(other,choice);
        dice.source(1);
        Crownfall5eCombat.AttackResult miss=Crownfall5eCombat.resolveAttack(other,enemy,sword,true);
        check(!miss.hit&&miss.strike!=null&&!miss.critical,"miss does not inherit previous critical");
        check(miss.brutalDamage()==0,"miss does not add damage");
        dice.source(1,20);
        check(Crownfall5eCombat.resolveAttack(other,enemy,sword,true).strike==null,"miss consumes selection");
        dice.source(1,20);
        check(Crownfall5eCombat.resolveAttack(ally,enemy,sword,true).hit && dice.index==2,
            "Studied Attacks gives advantage against the creature the Fighter just missed");
        dice.source(1);
        check(!Crownfall5eCombat.resolveAttack(ally,enemy,sword,true).hit && dice.index==1,
            "the next roll consumes Studied Attacks");
        System.out.println("Stage 93 combat adapter: 12 checks passed.");
    }
    public static void main(String[] args) throws InterruptedException {
        final Throwable[] failure=new Throwable[1];
        Thread test=new Thread(new ThreadGroup("0-Crownfall-test"),()->{
            try { exercise(); }catch(Throwable ex) { failure[0]=ex; }
        });
        test.start();
        test.join();
        if(failure[0]!=null) throw new AssertionError(failure[0]);
    }
}
