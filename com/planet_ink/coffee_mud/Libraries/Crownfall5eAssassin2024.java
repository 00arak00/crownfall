package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMStrings;

/** The 2024 Assassin's opening attack, kit, and infiltration features. */
public final class Crownfall5eAssassin2024
{
    private static final String KITS="CROWNFALL2024_ASSASSIN_KITS";
    private static final String SAMPLE="CROWNFALL2024_ASSASSIN_SAMPLE:";
    private static final Map<MOB,Study> STUDIES=new WeakHashMap<>();
    private enum Medium { SPEECH, WRITING, BOTH }

    private static final class Study
    {
        final WeakReference<MOB> subject;
        final WeakReference<Room> room;
        final String name;
        final Medium medium;
        final long started;

        Study(final MOB subject, final Medium medium)
        {
            this.subject=new WeakReference<>(subject);
            room=new WeakReference<>(subject.location());
            name=CMStrings.removeColors(subject.Name());
            this.medium=medium;
            started=System.nanoTime();
        }
    }

    private Crownfall5eAssassin2024() {}

    static int level(final MOB mob)
    {
        if(mob==null || !"ASSASSIN".equals(Crownfall5eSubclasses.selected(mob))) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.ROGUE && record.level>=3?record.level:0;
    }

    static boolean initiativeAdvantage(final MOB mob) { return level(mob)>=3; }

    static boolean attackAdvantage(final MOB attacker, final MOB target)
    {
        return level(attacker)>=3 && Crownfall5eInitiative.beforeFirstTurn(attacker,target);
    }

    static int openingBonus(final int level, final boolean opening)
    {
        return opening && level>=3?level:0;
    }

    static boolean deathStrike(final MOB source, final MOB target, final int level, final boolean opening)
    {
        if(!opening || level<17) return false;
        final int dc=8+Crownfall5eCombat.abilityModifier(source.charStats().getStat(CharStats.STAT_DEXTERITY))
            +Crownfall5eCombat.proficiencyBonus(level);
        return Crownfall5eSpellcasting.rollSpellSave(target,SavingThrow.CONSTITUTION,dc)<dc;
    }

    static Consumer<MOB> poisonFailure(final MOB source)
    {
        if(level(source)<13 || !(CMLib.combat() instanceof MUDFight)) return null;
        final WeakReference<MOB> assassin=new WeakReference<>(source);
        return target->{
            if(target.amDead() || target.amDestroyed()) return;
            final MOB actor=assassin.get();
            ((MUDFight)CMLib.combat()).envenomDamage(actor==null || actor.amDestroyed()?target:actor,target,CMLib.dice().roll(2,6,0));
        };
    }

    public static void grantTools(final MOB mob)
    {
        if(level(mob)<3) return;
        synchronized(mob)
        {
            if(mob.findTattoo(KITS)!=null) return;
            final Item disguise=kit("a disguise kit");
            final Item poison=kit("a poisoner's kit");
            if(disguise==null || poison==null) return;
            mob.addItem(disguise);
            mob.addItem(poison);
            mob.addTattoo(KITS);
            mob.tell("Assassin's Tools grants you a disguise kit and a poisoner's kit.");
        }
    }

    private static Item kit(final String name)
    {
        final Item item=CMClass.getBasicItem("GenItem");
        if(item==null) return null;
        item.setName(name);
        item.setDisplayText(name+" lies here.");
        item.basePhyStats().setWeight(2);
        item.recoverPhyStats();
        return item;
    }

    private static String tag(final Medium medium, final String name)
    {
        return SAMPLE+medium.name()+":"+name.trim().toUpperCase(Locale.ROOT);
    }

    static boolean studyComplete(final long elapsed) { return elapsed>=TimeUnit.HOURS.toNanos(1); }

    public static void tick(final MOB mob)
    {
        final Study study;
        synchronized(STUDIES) { study=STUDIES.get(mob); }
        if(study==null) return;
        final Room room=study.room.get();
        final MOB subject=study.subject.get();
        final boolean valid=room!=null && subject!=null && subject.location()==room && mob.location()==room
            && !subject.amDead() && !subject.amDestroyed() && !mob.isInCombat()
            && CMLib.flags().isAliveAwakeMobile(mob,true) && !Crownfall5eConditions.incapacitated(mob);
        if(valid && !studyComplete(System.nanoTime()-study.started)) return;
        synchronized(STUDIES)
        {
            if(!STUDIES.remove(mob,study)) return;
        }
        if(!valid)
        {
            mob.tell("Your study for Masterful Mimicry was interrupted.");
            return;
        }
        if(study.medium!=Medium.WRITING) mob.addTattoo(tag(Medium.SPEECH,study.name));
        if(study.medium!=Medium.SPEECH) mob.addTattoo(tag(Medium.WRITING,study.name));
        mob.tell("Masterful Mimicry records "+study.name+"'s "+study.medium.name().toLowerCase(Locale.ROOT)+".");
    }

    private static String study(final MOB mob, final List<String> args)
    {
        if(args.size()<3) return "Use 5E ASSASSIN STUDY <SPEECH|WRITING|BOTH> <creature>.";
        final Medium medium;
        try { medium=Medium.valueOf(args.get(1).toUpperCase(Locale.ROOT)); }
        catch(final IllegalArgumentException invalid) { return "Choose SPEECH, WRITING, or BOTH."; }
        final Room room=mob.location();
        if(room==null || mob.isInCombat()) return "Study a visible creature outside combat.";
        final MOB model=room.fetchInhabitant(String.join(" ",args.subList(2,args.size())));
        if(model==null || model==mob || model.amDead() || !CMLib.flags().canBeSeenBy(model,mob))
            return "Choose another living creature in the room.";
        synchronized(STUDIES) { STUDIES.put(mob,new Study(model,medium)); }
        return "You begin one hour of study for Masterful Mimicry.";
    }

    private static String mimic(final MOB mob, final Medium medium, final String arguments)
    {
        final String[] parts=arguments.split("\\|",2);
        final String name=parts[0].trim();
        final String line=parts.length<2?"":parts[1].trim();
        if(!name.matches("[\\p{L}\\p{N} .'-]{1,80}") || !line.matches("[\\p{L}\\p{N} ,.!?'():-]{1,160}"))
            return "Use 5E ASSASSIN "+(medium==Medium.SPEECH?"SAY":"WRITE")+" <studied name> | <text without markup>.";
        if(mob.findTattoo(tag(medium,name))==null) return "Finish studying that person's "+medium.name().toLowerCase(Locale.ROOT)+" first.";
        final Room room=mob.location();
        if(room==null) return "You need a place to use Masterful Mimicry.";
        if(medium==Medium.SPEECH)
        {
            final CMMsg message=CMClass.getMsg(mob,null,null,CMMsg.MSG_SPEAK,"In "+name+"'s voice, <S-NAME> say(s) '"+line+"'");
            if(!room.okMessage(mob,message)) return "You cannot speak here.";
            room.send(mob,message);
            return null;
        }
        final Item note=CMClass.getBasicItem("GenPaper");
        if(note==null) return "Writing supplies are unavailable.";
        final CMMsg message=CMClass.getMsg(mob,null,note,CMMsg.MSG_DELICATE_HANDS_ACT,"<S-NAME> write(s) a note.");
        if(!room.okMessage(mob,message)) return "You cannot write here.";
        note.setName("a handwritten note");
        note.setDisplayText("A handwritten note lies here.");
        note.setDescription("The handwriting matches "+name+"'s.");
        note.setReadableText(line);
        CMLib.flags().setReadable(note,true);
        note.recoverPhyStats();
        mob.addItem(note);
        room.send(mob,message);
        return "You write a note in "+name+"'s handwriting.";
    }

    private static String disguise(final MOB mob, final List<String> args)
    {
        if(mob.isInCombat()) return "Use your disguise kit outside combat.";
        boolean kit=false;
        for(final Item item:java.util.Collections.list(mob.items()))
            if(item.Name().equalsIgnoreCase("a disguise kit") || item.Name().equalsIgnoreCase("disguise kit")) kit=true;
        if(!kit) return "You need a disguise kit.";

        final Ability ability=CMClass.getAbility("Skill_Disguise");
        if(ability==null) return "Native Disguise is unavailable.";
        ability.setProficiency(50+5*Crownfall5eCombat.proficiencyBonus(level(mob)));
        if(args.isEmpty()) return "Use 5E ASSASSIN DISGUISE <trait> <value> or DISGUISE OFF.";
        final List<String> disguiseArgs=new ArrayList<>(args);
        if(disguiseArgs.size()==1 && "OFF".equalsIgnoreCase(disguiseArgs.get(0))) disguiseArgs.clear();
        ability.invoke(mob,disguiseArgs,null,false,0);
        return null;
    }

    public static String command(final MOB mob, final List<String> args)
    {
        final int level=level(mob);
        if(level<3) return "This command requires an Assassin Rogue.";
        grantTools(mob);
        tick(mob);
        if(args.isEmpty()) return "Assassinate and Assassin's Tools are active. Use 5E ASSASSIN DISGUISE or STUDY, SAY and WRITE at level 9.";
        if(Crownfall5eConditions.incapacitated(mob) || !CMLib.flags().isAliveAwakeMobile(mob,true))
            return "You cannot use Assassin techniques while incapacitated.";
        final String mode=args.get(0).toUpperCase(Locale.ROOT);
        if(mode.equals("DISGUISE")) return disguise(mob,args.subList(1,args.size()));
        if(level<9) return "Masterful Mimicry requires Rogue level 9.";
        if(mode.equals("STUDY")) return study(mob,args);
        if(mode.equals("CANCEL"))
        {
            synchronized(STUDIES) { STUDIES.remove(mob); }
            return "Masterful Mimicry study canceled.";
        }
        if(mode.equals("SAY") || mode.equals("WRITE"))
            return mimic(mob,mode.equals("SAY")?Medium.SPEECH:Medium.WRITING,String.join(" ",args.subList(1,args.size())));
        return "Use 5E ASSASSIN DISGUISE, STUDY, CANCEL, SAY, or WRITE.";
    }
}
