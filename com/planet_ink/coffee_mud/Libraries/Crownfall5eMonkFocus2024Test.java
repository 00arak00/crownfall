package com.planet_ink.coffee_mud.Libraries;

import java.lang.reflect.Proxy;
import java.util.*;
import com.planet_ink.coffee_mud.Commands.Crownfall5e;
import com.planet_ink.coffee_mud.Common.DefaultCharState;
import com.planet_ink.coffee_mud.Common.DefaultMessage;
import com.planet_ink.coffee_mud.Common.DefaultTattoo;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Items.Weapons.Natural;
import com.planet_ink.coffee_mud.Libraries.interfaces.*;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.*;

public final class Crownfall5eMonkFocus2024Test {
    /** Message text normally relies on the server's external list files. */
    public static final class IsolatedCombat extends MUDFight {
        @Override public String ID(){return "CrownfallFocusTestCombat";}
        @Override public String replaceDamageTag(String str,int amount,int type,CMMsg.View view) {return str;}
        @Override public String standardMissString(int type,int classification,String name,boolean extended){return "Miss";}
    }
    private static int checks, sent, allowed;
    private static boolean stopAfterFirst, resolve;
    private static int damage, hits, misses;
    private static Room room;
    private static MOB target;
    private static void check(boolean ok,String detail) {
        if(!ok) throw new AssertionError(detail);
        checks++;
    }
    private static Object empty(Class<?> type) {
        if(type==boolean.class) return false;
        if(type==int.class) return 0;
        if(type==long.class) return 0L;
        return null;
    }
    private static MOB monk(int level) {
        Map<String,Tattoo> tags=new HashMap<>();
        CharState now=new DefaultCharState(),max=new DefaultCharState();
        now.setHitPoints(10);max.setHitPoints(80);
        CharStats stats=(CharStats)Proxy.newProxyInstance(CharStats.class.getClassLoader(),new Class<?>[]{CharStats.class},
            (self,method,args)->method.getName().equals("getStat")?Integer.valueOf((Integer)args[0]==CharStats.STAT_DEXTERITY?18:10):empty(method.getReturnType()));
        MOB mob=(MOB)Proxy.newProxyInstance(MOB.class.getClassLoader(),new Class<?>[]{MOB.class},(self,method,args)->{
            switch(method.getName()) {
            case "hashCode": return System.identityHashCode(self);
            case "equals": return self==args[0];
            case "addTattoo": Tattoo t=new DefaultTattoo().set((String)args[0]);tags.put(t.getTattooName(),t);return true;
            case "delTattoo": tags.remove(((String)args[0]).toUpperCase(Locale.ROOT));return true;
            case "findTattoo": return tags.get(((String)args[0]).toUpperCase(Locale.ROOT));
            case "tattoos": return Collections.enumeration(tags.values());
            case "findTattooStartsWith": return null; // Stock prefix lookup compares the ID.
            case "charStats": return stats;
            case "curState": return now;
            case "maxState": return max;
            case "location": return room;
            case "items": return Collections.enumeration(Collections.emptyList());
            case "getGroupMembers": return Collections.singleton(self);
            case "isInCombat": return target!=null;
            case "getVictim": return target;
            case "mayPhysicallyAttack": case "mayIFight": return true;
            default: return empty(method.getReturnType());
            }
        });
        Crownfall5eCharacterData.save(mob,Crownfall5eCombat.CoreClass.MONK,Crownfall5eCombat.xpForLevel(level));
        return mob;
    }
    private static int points(MOB mob,int level) {
        return Crownfall5eResourceLedger2024.current(mob,"Monk","Focus Points",level);
    }
    private static void run() throws Exception {
        new CMProps();
        CMLib.initialize();
        CMClass.initialize();
        new Directions();
        CMLib.registerLibrary((LanguageLibrary)Proxy.newProxyInstance(LanguageLibrary.class.getClassLoader(),new Class<?>[]{LanguageLibrary.class},
            (self,method,args)->method.getReturnType()==String.class?args[0]:method.getReturnType()==String[].class?args[0]:empty(method.getReturnType())));
        CMClass.addClass(CMClass.CMObjectType.COMMON,new DefaultMessage());
        CMClass.addClass(CMClass.CMObjectType.COMMON,new com.planet_ink.coffee_mud.Common.DefaultPhyStats());
        CMClass.addClass(CMClass.CMObjectType.WEAPON,new Natural());
        CMLib.registerLibrary(new IsolatedCombat());
        CMLib.registerLibrary((ColorLibrary)Proxy.newProxyInstance(ColorLibrary.class.getClassLoader(),new Class<?>[]{ColorLibrary.class},
            (self,method,args)->empty(method.getReturnType())));
        CMLib.registerLibrary((CMFlagLibrary)Proxy.newProxyInstance(CMFlagLibrary.class.getClassLoader(),new Class<?>[]{CMFlagLibrary.class},
            (self,method,args)->method.getReturnType()==boolean.class?(method.getName().equals("isAliveAwakeMobile")||method.getName().equals("canBeSeenBy")):empty(method.getReturnType())));
        CMLib.registerLibrary((DiceLibrary)Proxy.newProxyInstance(DiceLibrary.class.getClassLoader(),new Class<?>[]{DiceLibrary.class},
            (self,method,args)->{
                if(resolve && (Integer)args[1]==20) return sent==1?1:sent==2?20:15;
                return (Integer)args[0]*4+(Integer)args[2];
            }));
        room=(Room)Proxy.newProxyInstance(Room.class.getClassLoader(),new Class<?>[]{Room.class},(self,method,args)->{
            if(method.getName().equals("getRoomInDir")) return self;
            if(method.getName().equals("getExitInDir")) return Proxy.newProxyInstance(Room.class.getClassLoader(),
                new Class<?>[]{com.planet_ink.coffee_mud.Exits.interfaces.Exit.class},(exit,m,a)->empty(m.getReturnType()));
            if(method.getName().equals("okMessage")) return ((CMMsg)args[1]).targetMinor()!=CMMsg.TYP_WEAPONATTACK || sent<allowed;
            if(method.getName().equals("send")) {
                CMMsg msg=(CMMsg)args[1];
                if(msg.targetMinor()==CMMsg.TYP_DAMAGE) {hits++;damage+=msg.value();return null;}
                if(msg.targetMinor()==CMMsg.TYP_ATTACKMISS) {misses++;return null;}
                if(msg.targetMinor()!=CMMsg.TYP_WEAPONATTACK || !(msg.tool() instanceof Natural)) throw new AssertionError("Wrong attack");
                sent++;
                if(stopAfterFirst) target=null;
                if(resolve) CMLib.combat().handleBeingAssaulted(msg);
            }
            return empty(method.getReturnType());
        });
        target=monk(2);
        Crownfall5e cmd=new Crownfall5e();
        MOB m=monk(10);
        Crownfall5eCharacterData.setHitPointLevelApplied(m,9);
        Crownfall5eCharacterData.setPendingAbilityImprovements(m,2);
        Crownfall5eCharacterData.setExperience(m,Crownfall5eCombat.xpForLevel(10));
        Crownfall5eCharacterData.Record saved=Crownfall5eCharacterData.load(m);
        check(saved.level==10 && saved.hitPointLevelApplied==9 && saved.pendingAbilityImprovements==2
            && saved.characterClass==Crownfall5eCombat.CoreClass.MONK,"name-based class and progression lookup");
        cmd.execute(m,Arrays.asList("5E","FOCUS","FLURRY"),0);
        check(sent==0 && points(m,10)==10,"room veto before spending");
        allowed=3;
        cmd.execute(m,Arrays.asList("5E","KI","FLURRY"),0);
        check(sent==3 && points(m,10)==9,"three separate attacks, one point");
        cmd.execute(m,Arrays.asList("5E","FOCUS","PATIENT","DODGE"),0);
        check(points(m,10)==9&&!Crownfall5eMonkFocus2024.dodgeActive(m),"no second bonus action");
        sent=0;
        MOB base=monk(2);
        cmd.execute(base,Arrays.asList("5E","FOCUS","FLURRY"),0);
        check(sent==2&&points(base,2)==1,"two attacks at level 2");
        sent=0;
        MOB novice=monk(1);
        cmd.execute(novice,Arrays.asList("5E","FOCUS","FLURRY"),0);
        check(sent==0,"no early Flurry");
        cmd.execute(novice,Arrays.asList("5E","FOCUS","STRIKE"),0);
        check(sent==1&&points(novice,1)==0,"free level-one strike");
        sent=0;stopAfterFirst=true;
        cmd.execute(monk(12),Arrays.asList("5E","FOCUS","FLURRY"),0);
        check(sent==1,"stop when target leaves");
        stopAfterFirst=false;
        target=monk(3);
        MOB defender=monk(10);
        cmd.execute(defender,Arrays.asList("5E","FOCUS","PATIENT","DODGE"),0);
        check(points(defender,10)==9 && Crownfall5eMonkFocus2024.dodgeActive(defender),"Dodge");
        check(Crownfall5eConditions.applyDamage(defender,target,5,false).lostHP==0
            && Crownfall5eConditions.applyDamage(defender,target,6,false).lostHP==3,"2d8 temporary HP");
        Crownfall5eMonkFocus2024.rest(defender,false);
        check(points(defender,10)==10 && !Crownfall5eMonkFocus2024.dodgeActive(defender),"short rest");
        check(Crownfall5eMonkFocus2024.strikeDamage(defender,true)==12,"two dice plus Dexterity");
        MOB empty=monk(2);
        Crownfall5eResourceLedger2024.spend(empty,"Monk","Focus Points",2,2);
        sent=0;
        cmd.execute(empty,Arrays.asList("5E","FOCUS","FLURRY"),0);
        check(sent==0 && points(empty,2)==0,"empty pool");
        cmd.execute(empty,Arrays.asList("5E","FOCUS","STRIKE"),0);
        check(sent==1,"failed spend did not consume bonus action");
        MOB advanced=monk(15);
        Crownfall5eResourceLedger2024.spend(advanced,"Monk","Focus Points",15,13);
        Crownfall5eMonkFocus2024.combatStart(advanced);
        check(points(advanced,15)==4,"Perfect Focus raises to four");
        Crownfall5eResourceLedger2024.spend(advanced,"Monk","Focus Points",15,1);
        Crownfall5eMonkFocus2024.combatStart(advanced);
        check(points(advanced,15)==3,"once per encounter");
        target=null;
        Crownfall5eMonkFocus2024.leftCombat(advanced);
        cmd.execute(advanced,Arrays.asList("5E","FOCUS","UNCANNY"),0);
        target=monk(2);
        Crownfall5eMonkFocus2024.combatStart(advanced);
        check(points(advanced,15)==15 && advanced.curState().getHitPoints()==29,"Uncanny healing and refill");
        target=null;
        Crownfall5eMonkFocus2024.rest(advanced,false);
        check(Crownfall5eMonkFocus2024.status(advanced,15).contains("spent"),"short rest does not clear Uncanny");
        Crownfall5eMonkFocus2024.rest(advanced,true);
        check(Crownfall5eMonkFocus2024.status(advanced,15).contains("available"),"long rest clears Uncanny");
        target=monk(2);
        MOB survivor=monk(14);
        cmd.execute(survivor,Arrays.asList("5E","SAVE","WIS","1","SURVIVOR"),0);
        check(points(survivor,14)==14,"no charge on a successful save");
        cmd.execute(survivor,Arrays.asList("5E","SAVE","WIS","40","SURVIVOR"),0);
        check(points(survivor,14)==13,"one reroll on failure");
        MOB preflight=monk(5);
        cmd.execute(preflight,Arrays.asList("5E","FOCUS","STEP",""),0);
        check(points(preflight,5)==5,"blank direction rejected before payment");
        cmd.execute(preflight,Arrays.asList("5E","FOCUS","STEP","NORTH","DISENGAGE"),0);
        check(points(preflight,5)==5,"closed exit rejected before payment");
        cmd.execute(preflight,Arrays.asList("5E","FOCUS","PATIENT","DODGE"),0);
        check(points(preflight,5)==4,"failed movement leaves the bonus action available");
        com.planet_ink.coffee_mud.Items.interfaces.Weapon mace=(com.planet_ink.coffee_mud.Items.interfaces.Weapon)
            Proxy.newProxyInstance(MOB.class.getClassLoader(),new Class<?>[]{com.planet_ink.coffee_mud.Items.interfaces.Weapon.class},
            (self,method,args)->method.getName().equals("ID")?"Mace":empty(method.getReturnType()));
        check(Crownfall5eCombat.weaponAttackModifier(defender,mace)==4,"Monk weapon uses Dexterity");
        check(Crownfall5eCombat.weaponDamage(defender,mace,false)==8,"Monk weapon damage");
        sent=0;
        allowed=5;
        resolve=true;
        MOB striker=monk(10);
        cmd.execute(striker,Arrays.asList("5E","FOCUS","FLURRY"),0);
        check(sent==3 && misses==1 && hits==2,"independent misses and hits; no extra attack recursion");
        check(damage==20 && points(striker,10)==9,"one critical and one normal strike; one Focus");
        System.out.println("Stage 94 Focus adapter: "+checks+" checks passed.");
    }
    public static void main(String[] args) throws InterruptedException {
        Throwable[] failure=new Throwable[1];
        Thread test=new Thread(new ThreadGroup("0-Crownfall-test"),()->{
            try {run();} catch(Throwable ex) {failure[0]=ex;}
        });
        test.start();test.join();
        if(failure[0]!=null) throw new AssertionError(failure[0]);
    }
}
