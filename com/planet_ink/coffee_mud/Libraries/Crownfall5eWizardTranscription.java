package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Scroll;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.Skill;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;

/** A continuous study session using a carried native spell scroll and Crownfall's spellbook. */
public final class Crownfall5eWizardTranscription
{
    private static final String GOLD="GOLD";
    private static final Map<MOB,Study> STUDY=Collections.synchronizedMap(new WeakHashMap<>());

    private static final class Study
    {
        final Room room;
        final Spell spell;
        final WeakReference<Scroll> scroll;
        final long due;
        final int cost;

        Study(final Room room, final Spell spell, final Scroll scroll, final long now, final long hour)
        {
            this.room=room;
            this.spell=spell;
            this.scroll=new WeakReference<>(scroll);
            due=now+hour*2*spell.level;
            cost=50*spell.level;
        }
    }

    private Crownfall5eWizardTranscription() {}

    public static String start(final MOB mob, final String id, final String scrollName)
    {
        synchronized(mob)
        {
            final int level=Crownfall5eWizard2024.level(mob);
            if(level<1) return "Transcription requires a Wizard.";
            if(STUDY.containsKey(mob)) return status(mob);
            if(!canStudy(mob)) return "Begin transcription while alert, outside combat, rests, and rituals.";
            final Spell spell=Crownfall5eSpellCatalog.find(id);
            if(!Crownfall5eWizardSpellbook.canCopy(mob,level,id))
                return "Choose an eligible mapped leveled Wizard spell you have yet to record.";
            final Item item=mob.fetchItem(null,Wearable.FILTER_ANY,scrollName);
            if(!(item instanceof Scroll) || !contains((Scroll)item,spell.id))
                return "Carry a charged spell scroll containing "+spell.name+".";
            final Study study=new Study(mob.location(),spell,(Scroll)item,System.currentTimeMillis(),
                Math.max(1000L,CMProps.getMillisPerMudHour()));
            if(CMLib.beanCounter().getTotalAbsoluteValue(mob,GOLD)<study.cost)
                return "Transcribing "+spell.name+" costs "+study.cost+" GP.";
            STUDY.put(mob,study);
            return "You start transcribing "+spell.name+". Remain here for "+(2*spell.level)+" mud hours with the scroll and "+study.cost+" GP.";
        }
    }

    private static boolean canStudy(final MOB mob)
    {
        return mob.location()!=null && CMLib.flags().isAliveAwakeMobile(mob,true)
            && !Crownfall5eConditions.incapacitated(mob) && !mob.isInCombat() && !Crownfall5eInitiative.enrolled(mob)
            && !Crownfall5eRest.isResting(mob) && !Crownfall5eConcentration.isCastingRitual(mob);
    }

    private static boolean contains(final Scroll item, final String id)
    {
        if(item.amDestroyed() || item.usesRemaining()<=0) return false;
        for(final Ability spell:item.getSpells()) if(spell.ID().equalsIgnoreCase(id)) return true;
        return false;
    }

    public static String status(final MOB mob)
    {
        final Study study=STUDY.get(mob);
        return study==null?"No spell transcription in progress.":("Transcribing "+study.spell.name+". "
            +Math.max(0,(study.due-System.currentTimeMillis()+999)/1000)+" seconds remaining.");
    }

    public static void cancel(final MOB mob)
    {
        if(!interrupt(mob)) mob.tell("No spell transcription in progress.");
    }

    public static boolean interrupt(final MOB mob)
    {
        if(STUDY.remove(mob)==null) return false;
        mob.tell("Your spell transcription was interrupted.");
        return true;
    }

    public static void tick(final MOB mob)
    {
        if(!STUDY.containsKey(mob)) return;
        synchronized(mob)
        {
            final Study study=STUDY.get(mob);
            if(study==null) return;
            final int level=Crownfall5eWizard2024.level(mob);
            final Scroll scroll=study.scroll.get();
            if(mob.session()==null || mob.session().isStopped() || study.room!=mob.location() || !canStudy(mob)
                || !Crownfall5eWizardSpellbook.canCopy(mob,level,study.spell.id)
                || scroll==null || scroll.owner()!=mob || scroll.container()!=null || !contains(scroll,study.spell.id))
            {
                interrupt(mob);
                return;
            }
            if(System.currentTimeMillis()<study.due || !STUDY.remove(mob,study)) return;
            if(CMLib.beanCounter().getTotalAbsoluteValue(mob,GOLD)<study.cost)
            {
                mob.tell("You need "+study.cost+" GP to complete that spell transcription.");
                return;
            }
            final int dc=10+study.spell.level;
            final int bonus=Crownfall5eCombat.skillCheckBonus(mob.charStats().getStat(CharStats.STAT_INTELLIGENCE),level,
                Crownfall5eWizard2024.proficient(mob,Skill.ARCANA),Crownfall5eWizard2024.expertise(mob,Skill.ARCANA));
            final int total=Crownfall5eDiviner2024.roll(mob,Crownfall5eDiviner2024.Test.CHECK,false,Crownfall5eWarlockSpells.hexDisadvantage(mob,CharStats.STAT_INTELLIGENCE))+bonus;
            CMLib.beanCounter().subtractMoney(mob,GOLD,study.cost);
            if(scroll.usesRemaining()==1) scroll.destroy();
            else scroll.setUsesRemaining(scroll.usesRemaining()-1);
            if(total>=dc && Crownfall5eWizardSpellbook.copy(mob,level,study.spell.id))
                mob.tell("You transcribe "+study.spell.name+" into your spellbook (Arcana "+total+" vs. DC "+dc+").");
            else
                mob.tell("The scroll's magic fades before you transcribe "+study.spell.name+" (Arcana "+total+" vs. DC "+dc+").");
        }
    }
}
