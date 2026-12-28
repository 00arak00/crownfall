package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMath;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

public final class Crownfall5eDiviner2024
{
    public static final String SEE_INVISIBILITY="Spell_DetectInvisible";
    private static final String PORTENT="CROWNFALL2024_PORTENT:";
    private static final String EYE="CROWNFALL2024_THIRD_EYE:";
    private static final Map<MOB,Portent> portents=new WeakHashMap<>();

    public enum Test { ATTACK, CHECK, SAVE, ANY }
    private enum Eye { DARKVISION, COMPREHENSION, SIGHT, SPENT }

    private static final class Portent
    {
        WeakReference<MOB> target;
        int index;
        Test test;
        long turn=Long.MIN_VALUE;
    }

    private Crownfall5eDiviner2024() {}

    private static int level(final MOB mob)
    {
        if(mob==null || mob.isMonster()) return 0;
        final int level=Crownfall5eWizard2024.level(mob);
        return level>=3 && "DIVINATION".equals(Crownfall5eSubclasses.selected(mob))?level:0;
    }

    private static String read(final MOB mob, final String prefix)
    {
        final Tattoo tattoo=Crownfall5eCharacterData.findByName(mob,prefix);
        return tattoo==null?"":tattoo.getTattooName().substring(prefix.length());
    }

    private static void write(final MOB mob, final String prefix, final String value)
    {
        final Tattoo previous=Crownfall5eCharacterData.findByName(mob,prefix);
        if(previous!=null) mob.delTattoo(previous.getTattooName());
        if(!value.isEmpty()) mob.addTattoo(prefix+value);
    }

    private static String[] dice(final MOB mob)
    {
        final String saved=read(mob,PORTENT);
        return saved.isEmpty()?new String[0]:saved.split(",");
    }

    private static int die(final String[] dice, final int index)
    {
        if(index<1 || index>dice.length) return 0;
        final int value=CMath.s_int(dice[index-1]);
        return value>=1 && value<=20?value:0;
    }

    public static void rest(final MOB mob, final boolean longRest)
    {
        final int level=level(mob);
        if(level==0) return;
        write(mob,EYE,"");
        if(!longRest) return;
        synchronized(portents)
        {
            final List<String> values=new ArrayList<>();
            for(int i=0;i<(level>=14?3:2);i++) values.add(Integer.toString(CMLib.dice().roll(1,20,0)));
            write(mob,PORTENT,String.join(",",values));
            final Portent pending=portents.get(mob);
            if(pending!=null) pending.target=null;
        }
        mob.tell("Portent records new dice. Use 5E DIVINER to see them.");
    }

    private static boolean sees(final MOB owner, final MOB target)
    {
        return owner==target || (owner.location()!=null && owner.location()==target.location()
            && CMLib.flags().canBeSeenBy(target,owner));
    }

    public static String ready(final MOB mob, final int index, final String kind, final MOB target)
    {
        if(level(mob)==0) return "Portent requires a Diviner.";
        final Test test;
        try { test=Test.valueOf(kind.toUpperCase(Locale.ROOT)); }
        catch(final IllegalArgumentException invalid) { return "Choose ATTACK, CHECK, SAVE, or ANY."; }
        if(Crownfall5eConditions.incapacitated(mob)) return "You cannot ready Portent while incapacitated.";
        if(target==null || !sees(mob,target)) return "Choose yourself or a creature you can see in this room.";
        synchronized(portents)
        {
            if(die(dice(mob),index)==0) return "Choose an unused Portent die shown by 5E DIVINER.";
            final Portent pending=portents.computeIfAbsent(mob,key->new Portent());
            pending.index=index;
            pending.test=test;
            pending.target=new WeakReference<>(target);
        }
        return "Portent die "+index+" readied for "+target.name()+" ("+test+").";
    }

    public static String cancel(final MOB mob)
    {
        synchronized(portents)
        {
            final Portent pending=portents.get(mob);
            if(pending!=null) pending.target=null;
        }
        return "Portent declaration cleared.";
    }

    private static int take(final MOB owner, final MOB roller, final Test test, final long rollerTurn)
    {
        synchronized(portents)
        {
            final Portent pending=portents.get(owner);
            if(pending==null || pending.target==null || pending.target.get()!=roller
                || (pending.test!=Test.ANY && pending.test!=test)) return 0;
        }
        if(level(owner)==0 || Crownfall5eConditions.incapacitated(owner) || !sees(owner,roller)) return 0;
        final long ownerTurn=rollerTurn>0?rollerTurn:Crownfall5eInitiative.encounterTurn(owner);
        final long turn=ownerTurn>0?ownerTurn:-1-Crownfall5eActiveFeatures.round();
        final int value;
        synchronized(portents)
        {
            final Portent pending=portents.get(owner);
            if(pending==null || pending.target==null || pending.target.get()!=roller || pending.turn==turn
                || (pending.test!=Test.ANY && pending.test!=test)) return 0;
            final String[] saved=dice(owner);
            value=die(saved,pending.index);
            if(value==0) return 0;
            saved[pending.index-1]="0";
            write(owner,PORTENT,String.join(",",saved));
            pending.target=null;
            pending.turn=turn;
        }
        owner.tell("Portent replaces "+roller.name()+"'s "+test.name().toLowerCase(Locale.ROOT)+" roll with "+value+".");
        if(owner!=roller) roller.tell(owner.name()+" uses Portent to replace your roll with "+value+".");
        return value;
    }

    public static int replacement(final MOB roller, final Test test)
    {
        if(roller==null) return 0;
        synchronized(portents)
        {
            boolean declared=false;
            for(final Portent pending:portents.values())
            {
                if(pending.target!=null && pending.target.get()==roller && (pending.test==test || pending.test==Test.ANY))
                {
                    declared=true;
                    break;
                }
            }
            if(!declared) return 0;
        }
        final long turn=Crownfall5eInitiative.encounterTurn(roller);
        final int own=take(roller,roller,test,turn);
        if(own!=0) return own;
        final Room room=roller.location();
        if(room!=null)
        {
            for(int i=0;i<room.numInhabitants();i++)
            {
                final MOB owner=room.fetchInhabitant(i);
                if(owner==null || owner==roller) continue;
                final int other=take(owner,roller,test,turn);
                if(other!=0) return other;
            }
        }
        return 0;
    }

    public static int roll(final MOB roller, final Test test, final boolean advantage, final boolean disadvantage)
    {
        final int value=replacement(roller,test);
        return value==0?Crownfall5eCombat.rollD20(advantage,disadvantage):value;
    }

    private static int award(final MOB mob, final int level, final Spell spell)
    {
        if(!spell.divination || !Crownfall5eWizardSpellbook.canCopy(mob,level,spell.id)) return 0;
        final int highest=Crownfall5eSpellSlots.maximumSlots("WIZARD",level).length;
        return Crownfall5eEvoker2024.savantAward(highest,spell.level,i->Crownfall5eWizardSpellbook.savantUsed(mob,i));
    }

    public static String savant(final MOB mob, final String id)
    {
        if(mob.isInCombat() || Crownfall5eInitiative.enrolled(mob)) return "Claim Savant spells outside combat.";
        synchronized(mob)
        {
            final int level=level(mob);
            if(level==0) return "Divination Savant requires a Diviner.";
            final Spell spell=Crownfall5eSpellCatalog.find(id);
            final int award=spell==null?0:award(mob,level,spell);
            if(award==0) return "Choose an eligible Divination spell shown by 5E DIVINER.";
            if(!Crownfall5eWizardSpellbook.addSavant(mob,spell,award)) return "The Savant choice could not be recorded.";
            return "Divination Savant adds "+spell.name+" to your Wizard spellbook.";
        }
    }

    public static int recovery(final MOB mob, final Spell spell, final int paid, final int preferred)
    {
        final int level=level(mob);
        if(level<6 || !spell.divination || paid<2) return 0;
        int best=0;
        for(final Crownfall5eSpellSlots.Slot slot:Crownfall5eSpellSlots.load(mob,"WIZARD",level))
            if(slot.level<paid && slot.level<=5 && slot.current<slot.maximum
                && (preferred==0 || preferred==slot.level)) best=slot.level;
        return best;
    }

    public static void onSlotCast(final MOB mob, final Spell spell, final int paid, final int preferred)
    {
        final int slot=recovery(mob,spell,paid,preferred);
        if(slot==0) return;
        final int[] restored=new int[5];
        restored[slot-1]=1;
        if(Crownfall5eSpellSlots.recoverWizardSlots(mob,level(mob),restored))
            mob.tell("Expert Divination restores one level-"+slot+" spell slot.");
    }

    public static String activate(final MOB mob, final String choice)
    {
        final Eye mode;
        try { mode=Eye.valueOf(choice.toUpperCase(Locale.ROOT)); }
        catch(final IllegalArgumentException invalid) { return "Choose DARKVISION, COMPREHENSION, or SIGHT."; }
        if(mode==Eye.SPENT) return "Choose DARKVISION, COMPREHENSION, or SIGHT.";
        if(level(mob)<10) return "The Third Eye requires Diviner level 10.";
        if(Crownfall5eConditions.incapacitated(mob) || !Crownfall5eInitiative.allowAction(mob)) return null;
        synchronized(mob)
        {
            if(Crownfall5eRest.isResting(mob)) return "Finish your rest before activating The Third Eye.";
            if(!read(mob,EYE).isEmpty()) return "The Third Eye refreshes after a completed short or long rest.";
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                write(mob,EYE,mode.name());
                Crownfall5eClassSpell.spendBonus(mob,use);
                return "The Third Eye opens: "+mode+".";
            }
        }
    }

    static void startRest(final MOB mob)
    {
        if(level(mob)>=10 && !read(mob,EYE).isEmpty()) write(mob,EYE,Eye.SPENT.name());
    }

    private static boolean eye(final MOB mob, final Eye mode)
    {
        return mob!=null && mode.name().equals(read(mob,EYE)) && level(mob)>=10;
    }

    public static boolean readsAll(final MOB mob) { return eye(mob,Eye.COMPREHENSION); }
    public static boolean freeSight(final MOB mob, final String id) { return SEE_INVISIBILITY.equals(id) && eye(mob,Eye.SIGHT); }

    public static boolean darkvision(final MOB mob, final Physical seen)
    {
        if(!eye(mob,Eye.DARKVISION)) return false;
        if(seen instanceof Room) return seen==mob.location();
        if(!(seen instanceof MOB) || seen==mob) return true;
        final MOB target=(MOB)seen;
        if(target.location()!=mob.location()) return false;
        return Crownfall5eMobTopple2024.range(mob,target)<=24;
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Diviner features require Wizard level 3 and the Diviner subclass.";
        final List<String> available=new ArrayList<>();
        final List<String> savant=new ArrayList<>();
        final String[] saved=dice(mob);
        for(int i=1;i<=saved.length;i++)
            if(die(saved,i)>0) available.add(i+"="+die(saved,i));
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(award(mob,level,spell)>0) savant.add(spell.id);
        return "Portent dice: "+available+". Finish a long rest for new dice."
            +"\nDivination Savant options: "+savant+"."
            +(level>=6?"\nExpert Divination restores an expended lower-level slot after an eligible paid cast.":"")
            +(level>=10?"\nThe Third Eye: "+(read(mob,EYE).isEmpty()?"available":read(mob,EYE))+".":"");
    }
}
