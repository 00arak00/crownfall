package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.*;
import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;
import com.planet_ink.coffee_mud.core.CMath;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

public final class Crownfall5eClockwork2024
{
    public static final String AID="Spell_CrownfallAid";
    private static final String BALANCE="CROWNFALL2024_CLOCKWORK_BALANCE:";
    private static final String TRANCE="CROWNFALL2024_CLOCKWORK_TRANCE";
    private static final String CAVALCADE="CROWNFALL2024_CLOCKWORK_CAVALCADE";
    private static final String MANIFEST="CROWNFALL2024_CLOCKWORK_MANIFEST:";
    private static final Map<MOB,State> STATES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Ward> WARDS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Integer> ABSORB=Collections.synchronizedMap(new WeakHashMap<>());
    private static final String[] SIGNS={"Spectral gears orbit the caster.","Clock hands turn in the caster's eyes.",
        "A bronze sheen crosses the caster's skin.","Geometric figures shimmer around the caster.",
        "The caster's focus briefly becomes clockwork.","A quiet ticking accompanies the spell."};

    private static final class State
    {
        volatile WeakReference<MOB> balance;
        volatile long trance;
        long reaction=Long.MIN_VALUE;
    }

    private static final class Ward
    {
        final WeakReference<MOB> owner;
        int dice;
        Ward(final MOB owner, final int dice) { this.owner=new WeakReference<>(owner); this.dice=dice; }
    }

    private Crownfall5eClockwork2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null)) return 0;
        final int level=Crownfall5eSorcerer2024.level(mob);
        return level>=3 && "CLOCKWORK".equals(Crownfall5eSubclasses.selected(mob))?level:0;
    }

    private static int required(final String id)
    {
        switch(id)
        {
        case AID: case "Spell_Alarm": case "Prayer_RemovePoison": case "Prayer_Sanctuary": return 3;
        case "Spell_DispelMagic": case "Spell_ResistFire": return 5;
        case "Spell_FreeMovement": case "Chant_SummonRockGolem": return 7;
        case "Prayer_Restoration": case "Spell_WallOfForce": return 9;
        default: return Integer.MAX_VALUE;
        }
    }

    public static boolean prepared(final MOB mob, final String id)
    {
        final int min=required(id);
        return min<Integer.MAX_VALUE && level(mob)>=min;
    }

    private static State state(final MOB mob) { return STATES.computeIfAbsent(mob,key->new State()); }

    private static void clear(final MOB mob, final String prefix)
    {
        final Tattoo old=Crownfall5eCharacterData.findByName(mob,prefix);
        if(old!=null) mob.delTattoo(old.getTattooName());
    }

    private static int value(final MOB mob, final String prefix)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,prefix);
        return tag==null?0:CMath.s_int(tag.getTattooName().substring(prefix.length()));
    }

    private static int remaining(final MOB mob)
    {
        return Math.max(0,Math.max(1,Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_CHARISMA)))
            -value(mob,BALANCE));
    }

    private static boolean visible(final MOB mob, final MOB target, final int range)
    {
        return mob==target || (Crownfall5eSpellcasting.inSpellRange(mob,target,range) && CMLib.flags().canBeSeenBy(target,mob));
    }

    public static String ready(final MOB mob, final MOB target, final boolean off)
    {
        if(level(mob)==0) return "Restore Balance requires Clockwork Sorcery.";
        synchronized(mob)
        {
            if(off) { state(mob).balance=null; return "Restore Balance declaration cleared."; }
            if(!visible(mob,target,12)) return "Choose yourself or a visible creature within 60 feet.";
            if(remaining(mob)==0) return "Restore Balance refreshes after a long rest.";
            state(mob).balance=new WeakReference<>(target);
        }
        return "Restore Balance is readied for "+target.name()+".";
    }

    public static boolean balance(final MOB target, final boolean advantage, final boolean disadvantage)
    {
        if(advantage==disadvantage || target==null || STATES.isEmpty()) return false;
        final List<MOB> owners;
        synchronized(STATES) { owners=new ArrayList<>(STATES.keySet()); }
        for(final MOB owner:owners)
        {
            final State state=STATES.get(owner);
            final WeakReference<MOB> pending=state==null?null:state.balance;
            if(pending==null || pending.get()!=target || level(owner)==0
                || Crownfall5eConditions.incapacitated(owner) || !visible(owner,target,12)) continue;
            try(final Use use=Crownfall5eInitiative.reserve(owner,Cost.REACTION,false))
            {
                if(use==null) continue;
                synchronized(owner)
                {
                    final long round=Crownfall5eActiveFeatures.round();
                    if(state.balance!=pending || remaining(owner)==0 || (!use.managed() && state.reaction==round)) continue;
                    final int used=value(owner,BALANCE);
                    clear(owner,BALANCE);
                    owner.addTattoo(BALANCE+(used+1));
                    if(!use.managed()) state.reaction=round;
                    state.balance=null;
                    use.spend();
                }
                owner.tell("Restore Balance removes advantage or disadvantage from "+target.name()+"'s roll.");
                return true;
            }
        }
        return false;
    }

    public static String ward(final MOB owner, final MOB target, final int dice)
    {
        final int level=level(owner);
        if(level<6) return "Bastion of Law requires Clockwork Sorcerer level 6.";
        if(dice<1 || dice>5 || !visible(owner,target,6)) return "Choose one to five dice and a visible creature within 30 feet.";
        if(Crownfall5eConditions.incapacitated(owner)) return "You cannot raise a ward while incapacitated.";
        try(final Use use=Crownfall5eInitiative.reserve(owner,Cost.MAGIC,true))
        {
            if(use==null) return null;
            synchronized(owner)
            {
                if(!Crownfall5eSorcerer2024.spend(owner,level,dice)) return "You need "+dice+" Sorcery Points.";
                synchronized(WARDS)
                {
                    WARDS.values().removeIf(ward->ward.owner.get()==owner);
                    WARDS.put(target,new Ward(owner,dice));
                }
                use.spend();
            }
        }
        return "Bastion of Law wards "+target.name()+" with "+dice+" d8.";
    }

    public static String absorb(final MOB mob, final int dice)
    {
        if(dice<0 || dice>5) return "Choose zero to five Bastion dice per hit.";
        ABSORB.put(mob,dice);
        return "Bastion of Law will spend up to "+dice+" dice per hit.";
    }

    static int reduce(final MOB mob, final int damage)
    {
        if(damage<=0) return damage;
        final int spent;
        synchronized(WARDS)
        {
            final Ward ward=WARDS.get(mob);
            if(ward==null || ward.owner.get()==null) return damage;
            spent=Math.min(ward.dice,ABSORB.getOrDefault(mob,1));
            if(spent==0) return damage;
            ward.dice-=spent;
            if(ward.dice==0) WARDS.remove(mob);
        }
        final int prevented=Math.min(damage,CMLib.dice().roll(spent,8,0));
        mob.tell("Bastion of Law absorbs "+prevented+" damage.");
        return damage-prevented;
    }

    public static boolean inTrance(final MOB mob)
    {
        final State state=STATES.get(mob);
        return state!=null && state.trance!=0 && System.nanoTime()-state.trance<0;
    }

    public static int floor(final MOB mob, final int die) { return inTrance(mob)?Math.max(10,die):die; }

    private static String recharge(final MOB mob, final String flag, final int cost, final String name)
    {
        synchronized(mob)
        {
            if(mob.findTattoo(flag)==null) return name+" is already available.";
            if(!Crownfall5eSorcerer2024.spend(mob,level(mob),cost)) return "You need "+cost+" Sorcery Points.";
            mob.delTattoo(flag);
            return name+" restored for "+cost+" Sorcery Points.";
        }
    }

    public static String trance(final MOB mob, final boolean restore)
    {
        if(level(mob)<14) return "Trance of Order requires Clockwork Sorcerer level 14.";
        if(restore) return recharge(mob,TRANCE,5,"Trance of Order");
        if(Crownfall5eConditions.incapacitated(mob)) return "You cannot enter the trance while incapacitated.";
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            synchronized(mob)
            {
                if(inTrance(mob)) return "Trance of Order is already active.";
                if(mob.findTattoo(TRANCE)!=null) return "Restore Trance of Order with five Sorcery Points or a long rest.";
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                state(mob).trance=System.nanoTime()+60_000_000_000L;
                mob.addTattoo(TRANCE);
                Crownfall5eClassSpell.spendBonus(mob,use);
            }
        }
        return "Trance of Order lasts one minute.";
    }

    public static String cavalcade(final MOB mob, final String text)
    {
        if(level(mob)<18) return "Clockwork Cavalcade requires Clockwork Sorcerer level 18.";
        if(text.equalsIgnoreCase("RESTORE")) return recharge(mob,CAVALCADE,7,"Clockwork Cavalcade");
        if(Crownfall5eConditions.incapacitated(mob) || mob.location()==null) return "You cannot summon the cavalcade here.";
        final Map<MOB,Integer> heals=new LinkedHashMap<>();
        final List<Item> objects=new ArrayList<>();
        int total=0;
        for(final String entry:(text.isEmpty()?"SELF=100":text).split("\\+",-1))
        {
            final String[] pair=entry.trim().split("=",-1);
            final String name=pair[0].trim();
            final MOB target=name.equalsIgnoreCase("SELF")?mob:mob.location().fetchInhabitant(name);
            if(target==null)
            {
                final Item item=name.isEmpty()?null:mob.location().findItem(name);
                if(pair.length!=1 || item==null || !CMLib.flags().canBeSeenBy(item,mob)) return "Choose creatures or visible room objects.";
                objects.add(item);
                continue;
            }
            final int amount=pair.length==2?CMath.s_int(pair[1].trim()):0;
            if(pair.length>2 || amount<0 || amount>100 || !visible(mob,target,6)
                || (target!=mob && !mob.getGroupMembers(new HashSet<>()).contains(target) && !mob.mayIFight(target))
                || heals.put(target,amount)!=null)
                return "Choose distinct targets within 30 feet and up to 100 total healing.";
            total+=amount;
            if(total>100) return "Cavalcade can distribute up to 100 HP.";
        }
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.MAGIC,true))
        {
            if(use==null) return null;
            synchronized(mob)
            {
                if(mob.findTattoo(CAVALCADE)!=null) return "Restore Clockwork Cavalcade with seven Sorcery Points or a long rest.";
                mob.addTattoo(CAVALCADE);
                use.spend();
            }
        }
        for(final Map.Entry<MOB,Integer> entry:heals.entrySet())
        {
            dispel(entry.getKey());
            if(entry.getValue()>0) Crownfall5eConditions.heal(entry.getKey(),entry.getValue());
        }
        for(final Item item:objects) dispel(item);
        for(final Enumeration<Item> all=mob.location().items();all.hasMoreElements();)
        {
            final Item item=all.nextElement();
            if(item.subjectToWearAndTear() && item.usesRemaining()<100) item.setUsesRemaining(100);
        }
        return "Clockwork Cavalcade restores order.";
    }

    private static void dispel(final Physical target)
    {
        for(final Ability effect:Collections.list(target.effects()))
        {
            final int level=Crownfall5eAbjurer2024.effectLevel(effect);
            if(effect.canBeUninvoked() && Crownfall5eSpellcasting.isSpellAbility(effect) && level>=0 && level<=6)
                effect.unInvoke();
        }
    }

    public static String manifest(final MOB mob, final int choice)
    {
        if(level(mob)==0 || choice<0 || choice>SIGNS.length) return "Choose a manifestation from 1 to 6, or 0 for random.";
        clear(mob,MANIFEST);
        if(choice>0) mob.addTattoo(MANIFEST+choice);
        return choice==0?"Your next manifestation will be random.":SIGNS[choice-1];
    }

    public static void onCast(final MOB mob)
    {
        if(level(mob)==0 || mob.location()==null) return;
        final int choice=value(mob,MANIFEST);
        mob.location().showHappens(CMMsg.MSG_OK_VISUAL,SIGNS[(choice>=1 && choice<=SIGNS.length?choice:CMLib.dice().roll(1,SIGNS.length,0))-1]);
    }

    public static Ability aidTool(final int slot) { return new Aid(5*(slot-1)); }

    public static boolean aid(final MOB caster, final Ability tool, final List<String> args, final int slot)
    {
        if(caster.location()==null) return false;
        final Set<MOB> targets=new LinkedHashSet<>();
        final String names=String.join(" ",args).trim();
        for(final String name:(names.isEmpty()?"SELF":names).split("\\+",-1))
        {
            final MOB target=name.trim().equalsIgnoreCase("SELF")?caster:caster.location().fetchInhabitant(name.trim());
            if(!visible(caster,target,6) || target.fetchEffect(AID)!=null) return false;
            targets.add(target);
        }
        if(targets.isEmpty() || targets.size()>3) return false;
        final CMMsg msg=CMClass.getMsg(caster,null,tool,CMMsg.MSG_CAST_VERBAL_SPELL,"<S-NAME> cast(s) Aid.");
        if(!caster.location().okMessage(caster,msg)) return false;
        caster.location().send(caster,msg);
        final int bonus=5*(slot-1);
        for(final MOB target:targets)
        {
            final Aid effect=new Aid(bonus);
            effect.startTickDown(caster,target,(int)Math.ceil(28800000.0/CMProps.getTickMillis())+1);
            if(target.fetchEffect(AID)==effect)
            {
                target.recoverMaxState();
                Crownfall5eConditions.heal(target,bonus);
            }
        }
        return true;
    }

    private static final class Aid extends StdAbility
    {
        final int bonus;
        Aid(final int bonus) { this.bonus=bonus; }
        @Override public String ID() { return AID; }
        @Override public String name() { return "Aid"; }
        @Override public int classificationCode() { return Ability.ACODE_SPELL|Ability.DOMAIN_ABJURATION; }
        @Override public void affectCharState(final MOB mob, final CharState state)
        { state.setHitPoints(state.getHitPoints()+bonus); }
        @Override public void unInvoke()
        {
            final MOB mob=(MOB)affecting();
            super.unInvoke();
            if(mob!=null)
            {
                mob.recoverMaxState();
                if(mob.curState().getHitPoints()>mob.maxState().getHitPoints())
                    mob.curState().setHitPoints(mob.maxState().getHitPoints());
            }
        }
    }

    public static String status(final MOB mob)
    {
        if(level(mob)==0) return "Clockwork Sorcery requires Sorcerer level 3 and the Clockwork subclass.";
        final List<String> spells=new ArrayList<>();
        for(final Crownfall5eSpellCatalog.Spell spell:Crownfall5eSpellCatalog.all())
            if(prepared(mob,spell.id)) spells.add(spell.name+" ["+spell.id+"]");
        return "Clockwork Spells: "+spells+". Restore Balance uses remaining: "+remaining(mob)+".";
    }

    static void rest(final MOB mob)
    {
        if(level(mob)==0) return;
        clear(mob,BALANCE);
        mob.delTattoo(TRANCE);
        mob.delTattoo(CAVALCADE);
        synchronized(WARDS) { WARDS.values().removeIf(ward->ward.owner.get()==mob); }
    }
}
