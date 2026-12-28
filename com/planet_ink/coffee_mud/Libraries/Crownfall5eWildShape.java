package com.planet_ink.coffee_mud.Libraries;

import java.util.EnumSet;
import java.util.Enumeration;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.MOBS.StdMOB;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Environmental;
import com.planet_ink.coffee_mud.core.interfaces.Physical;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;

public final class Crownfall5eWildShape
{
    static final String POOL="Wild Shape";
    private static final String ID="Crownfall5eWildShape";
    private static final String KNOWN="CROWNFALL5E_WILD_FORM:", SWAP="CROWNFALL5E_WILD_SWAP:";

    /** CR in quarter units. These profiles expose the supported native movement and attack actions. */
    enum Form
    {
        RAT(0,3,11,9,10,20,0,0,1,1,0),
        CAT(0,3,15,10,12,40,0,0,4,1,2),
        SPIDER(0,2,14,8,12,20,0,0,4,1,2),
        DEER(0,11,16,11,13,50,0,0,2,1,0),
        RIDING_HORSE(1,16,10,12,10,60,0,0,5,4,3),
        WOLF(1,12,15,12,13,40,0,0,4,6,2),
        GIANT_BADGER(1,13,10,15,10,30,0,0,3,6,1),
        BLACK_BEAR(2,15,10,14,11,30,0,0,4,6,2),
        CROCODILE(2,15,10,13,12,20,0,30,4,10,2),
        GIANT_EAGLE(4,16,17,13,13,10,80,0,5,6,3);

        final int cr, str, dex, con, ac, land, fly, swim, attack, die, bonus;

        Form(final int cr, final int str, final int dex, final int con, final int ac, final int land,
             final int fly, final int swim, final int attack, final int die, final int bonus)
        {
            this.cr=cr; this.str=str; this.dex=dex; this.con=con; this.ac=ac; this.land=land;
            this.fly=fly; this.swim=swim; this.attack=attack; this.die=die; this.bonus=bonus;
        }

        String label() { return name().toLowerCase(Locale.ROOT).replace('_',' '); }
    }

    private static final class Shape extends StdAbility
    {
        final Form form;
        final long deadline;
        final Map<Item,Long> merged=new IdentityHashMap<>();

        Shape(final Form form, final int level)
        {
            this.form=form;
            deadline=System.currentTimeMillis()+hours(level)*3_600_000L;
        }

        @Override public String ID() { return ID; }
        @Override public String name() { return "Wild Shape"; }
        @Override public String displayText() { return "(Wild Shape: "+form.label()+")"; }

        @Override public void affectCharStats(final MOB mob, final CharStats stats)
        {
            stats.setStat(CharStats.STAT_STRENGTH,form.str);
            stats.setStat(CharStats.STAT_DEXTERITY,form.dex);
            stats.setStat(CharStats.STAT_CONSTITUTION,form.con);
        }

        @Override public void affectPhyStats(final Physical bearer, final PhyStats stats)
        {
            if(form.fly>0) stats.setDisposition(stats.disposition()|PhyStats.IS_FLYING);
            if(form.swim>0) stats.setDisposition(stats.disposition()|PhyStats.IS_SWIMMING);
        }

        @Override public boolean okMessage(final Environmental host, final CMMsg msg)
        {
            if(!super.okMessage(host,msg)) return false;
            if(msg.source()!=affecting() || msg.sourceMajor(CMMsg.MASK_ALWAYS)) return true;
            switch(msg.sourceMinor())
            {
            case CMMsg.TYP_WEAR: case CMMsg.TYP_HOLD: case CMMsg.TYP_WIELD: case CMMsg.TYP_GET:
            case CMMsg.TYP_GIVE: case CMMsg.TYP_DROP: case CMMsg.TYP_PUT: case CMMsg.TYP_REMOVE:
                msg.source().tell("Your beast form cannot handle equipment.");
                return false;
            default: return true;
            }
        }

        void merge(final MOB mob)
        {
            for(final Enumeration<Item> items=mob.items();items.hasMoreElements();)
            {
                final Item item=items.nextElement();
                if(!item.amWearingAt(Wearable.IN_INVENTORY))
                {
                    merged.put(item,Long.valueOf(item.rawWornCode()));
                    item.unWear();
                }
            }
            invalidateEquipment(mob);
        }

        @Override public boolean tick(final Tickable ticking, final int tickID)
        {
            final MOB mob=(MOB)affecting();
            if(mob==null || mob.amDestroyed() || System.currentTimeMillis()>=deadline || Crownfall5eConditions.incapacitated(mob))
            {
                unInvoke();
                return false;
            }
            return true;
        }

        @Override public void unInvoke()
        {
            final MOB mob=(MOB)affecting();
            if(mob==null) return;
            synchronized(mob)
            {
                super.unInvoke();
                for(final Map.Entry<Item,Long> entry:merged.entrySet())
                {
                    final Item item=entry.getKey();
                    if(item.owner()==mob && !item.amDestroyed() && item.amWearingAt(Wearable.IN_INVENTORY))
                        item.wearAt(entry.getValue().longValue());
                }
                merged.clear();
                invalidateEquipment(mob);
                mob.recoverCharStats();
                mob.recoverPhyStats();
                mob.recoverMaxState();
            }
        }
    }

    private Crownfall5eWildShape() {}

    private static void invalidateEquipment(final MOB mob)
    {
        if(mob instanceof StdMOB) ((StdMOB)mob).invalidateEquipmentCache();
    }

    static int capacity(final int level) { return level>=8?8:level>=4?6:level>=2?4:0; }
    static int hours(final int level) { return level/2; }
    static boolean eligible(final int level, final Form form)
    {
        return level>=2 && form!=null && form.cr<=(level>=8?4:level>=4?2:1) && (level>=8 || form.fly==0);
    }

    private static Form parse(final String name)
    {
        try { return Form.valueOf(name.trim().toUpperCase(Locale.ROOT).replace(' ','_')); }
        catch(final IllegalArgumentException invalid) { return null; }
    }

    private static EnumSet<Form> known(final MOB mob)
    {
        final EnumSet<Form> forms=EnumSet.noneOf(Form.class);
        for(final Form form:Form.values())
            if(mob.findTattoo(KNOWN+form.name())!=null) forms.add(form);
        return forms;
    }

    public static String status(final MOB mob)
    {
        final int level=Crownfall5eDruid2024.level(mob);
        if(level<2) return "Wild Shape requires Druid level 2.";
        final EnumSet<Form> allowed=EnumSet.noneOf(Form.class);
        for(final Form form:Form.values())
            if(eligible(level,form)) allowed.add(form);
        final Shape active=shape(mob);
        return "Wild Shape "+Crownfall5eDruid2024.current(mob,level)+"/"+Crownfall5eDruid2024.maximum(level)
            +". Known ("+capacity(level)+" max): "+known(mob)+". Eligible: "+allowed+"."
            +(active==null?"":" Current form: "+active.form.label()+".");
    }

    public static String learn(final MOB mob, final String name)
    {
        final int level=Crownfall5eDruid2024.level(mob);
        final Form form=parse(name);
        if(!eligible(level,form)) return "That form is not eligible at your Druid level.";
        synchronized(mob)
        {
            final EnumSet<Form> known=known(mob);
            if(known.contains(form)) return "You already know "+form.label()+".";
            if(known.size()>=capacity(level)) return "Your repertoire is full. Queue a form swap for your next long rest.";
            mob.addTattoo(KNOWN+form.name());
            return "You learn the "+form.label()+" form.";
        }
    }

    public static String queueSwap(final MOB mob, final String first, final String second)
    {
        final int level=Crownfall5eDruid2024.level(mob);
        final Form old=parse(first), next=parse(second);
        synchronized(mob)
        {
            final EnumSet<Form> known=known(mob);
            if(!eligible(level,next) || !known.contains(old) || known.contains(next))
                return "Choose one known form and a different eligible form. Use underscores in multiword form IDs.";
            final Tattoo queued=Crownfall5eCharacterData.findByName(mob,SWAP);
            if(queued!=null) mob.delTattoo(queued.getTattooName());
            mob.addTattoo(SWAP+old.name()+":"+next.name());
            return "Wild Shape will replace "+old.label()+" with "+next.label()+" after your next completed long rest.";
        }
    }

    static void onLongRest(final MOB mob, final int level)
    {
        final Tattoo queued=Crownfall5eCharacterData.findByName(mob,SWAP);
        if(queued==null) return;
        final String[] pair=queued.getTattooName().substring(SWAP.length()).split(":");
        mob.delTattoo(queued.getTattooName());
        if(pair.length!=2) return;
        final Form old=parse(pair[0]), next=parse(pair[1]);
        if(old!=null && eligible(level,next) && mob.findTattoo(KNOWN+next.name())==null && mob.delTattoo(KNOWN+old.name()))
        {
            mob.addTattoo(KNOWN+next.name());
            mob.tell("Wild Shape repertoire now includes "+next.label()+".");
        }
    }

    private static Shape shape(final MOB mob)
    {
        final Ability effect=mob.fetchEffect(ID);
        return effect instanceof Shape?(Shape)effect:null;
    }

    public static boolean active(final MOB mob) { return shape(mob)!=null; }

    public static void end(final MOB mob)
    {
        final Shape shape=shape(mob);
        if(shape!=null) shape.unInvoke();
    }

    public static String transform(final MOB mob, final String name)
    {
        final int level=Crownfall5eDruid2024.level(mob);
        final boolean revert=name.equalsIgnoreCase("REVERT");
        final Form form=revert?null:parse(name);
        if(level<2) return "Wild Shape requires Druid level 2.";
        if(Crownfall5eConditions.incapacitated(mob) || mob.riding()!=null) return "You cannot change form right now.";
        if(!revert && (!eligible(level,form) || mob.findTattoo(KNOWN+form.name())==null))
            return "Choose an eligible form you know. Use 5E WILDSHAPE LEARN <form>.";
        synchronized(mob)
        {
            if(revert && !active(mob)) return "You are already in your normal form.";
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                if(!revert && !Crownfall5eDruid2024.spend(mob,level,1)) return "No Wild Shape uses remain.";
                end(mob);
                Crownfall5eClassSpell.spendBonus(mob,use);
                if(revert) return "You return to your normal form.";
                final Shape next=new Shape(form,level);
                next.setSavable(false);
                next.merge(mob);
                mob.addEffect(next);
                mob.recoverCharStats();
                mob.recoverPhyStats();
                mob.recoverMaxState();
                Crownfall5eConditions.offerTemporary(mob,level);
                return "You assume "+form.label()+" form and gain up to "+level+" temporary HP.";
            }
        }
    }

    public static int speed(final MOB mob, final int fallback)
    {
        final Shape shape=shape(mob);
        if(shape==null) return fallback;
        if(shape.form.fly>0) return shape.form.fly;
        if(shape.form.swim>0 && mob.location()!=null && CMLib.flags().isWateryRoom(mob.location())) return shape.form.swim;
        return shape.form.land;
    }

    static boolean packTactics(final MOB actor, final MOB target)
    {
        final Shape shape=shape(actor);
        return shape!=null && shape.form==Form.WOLF && actor.location()!=null
            && Crownfall5eRogue2024.adjacentAlly(actor,target,actor.location());
    }

    static void hit(final MOB actor, final MOB target, final com.planet_ink.coffee_mud.Items.interfaces.Weapon weapon)
    {
        final Shape shape=shape(actor);
        if(shape==null || shape.form!=Form.WOLF) return;
        final Tattoo size=Crownfall5eCharacterData.findByName(target,"CROWNFALL5E_SIZE:");
        if(size!=null && size.getTattooName().toUpperCase(Locale.ROOT).endsWith(":LARGE")) return;
        if(Crownfall5eMobMovementMastery2024.sizeEligible(target))
            Crownfall5eMobTopple2024.fall(actor,target,weapon,"<S-NAME> knock(s) <T-NAMESELF> prone with a wolf bite.");
    }

    static int damageType(final MOB actor, final int fallback)
    {
        final Shape shape=shape(actor);
        if(shape==null) return fallback;
        switch(shape.form)
        {
        case RIDING_HORSE: case DEER: return com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_BASHING;
        case BLACK_BEAR: case CAT: case GIANT_BADGER: case GIANT_EAGLE:
            return com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_SLASHING;
        default: return com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_PIERCING;
        }
    }

    static int armor(final MOB mob) { final Shape s=shape(mob); return s==null?-1:s.form.ac; }
    static int attack(final MOB mob) { final Shape s=shape(mob); return s==null?Integer.MIN_VALUE:s.form.attack; }

    static int damage(final MOB mob, final boolean critical)
    {
        final Shape shape=shape(mob);
        if(shape==null) return -1;
        final Form form=shape.form;
        return form.die==1 ? 1 : CMLib.dice().roll(critical?2:1,form.die,form.bonus);
    }
}
