package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.interfaces.DiceLibrary;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

public final class Crownfall5eMetamagic
{
    private enum Option
    {
        CAREFUL(1), DISTANT(1), EMPOWERED(1), EXTENDED(1), HEIGHTENED(2),
        QUICKENED(2), SEEKING(1), SUBTLE(1), TRANSMUTED(1), TWINNED(1);

        final int cost;
        Option(final int cost) { this.cost=cost; }
        boolean canCombine() { return this==EMPOWERED || this==SEEKING; }
    }

    private static final String LEARNED="CROWNFALL5E_METAMAGIC:", REPLACED="CROWNFALL5E_METAMAGIC_REPLACED:";
    private static final ThreadLocal<Plan> ACTIVE=new ThreadLocal<>();
    private Crownfall5eMetamagic() {}

    static int capacity(final int level) { return level>=17?6:level>=10?4:level>=2?2:0; }

    private static Option option(final String name)
    {
        try { return Option.valueOf(name.toUpperCase(Locale.ROOT)); }
        catch(final IllegalArgumentException invalid) { return null; }
    }

    private static Set<Option> known(final MOB mob)
    {
        final Set<Option> options=EnumSet.noneOf(Option.class);
        for(final Option option:Option.values())
            if(mob.findTattoo(LEARNED+option.name())!=null) options.add(option);
        return options;
    }

    public static String status(final MOB mob)
    {
        final int level=Crownfall5eSorcerer2024.level(mob);
        if(level<2) return "Metamagic requires Sorcerer level 2.";
        return "Metamagic "+known(mob)+" ("+capacity(level)+" choices). Options: "+Arrays.toString(Option.values())+".";
    }

    public static String choose(final MOB mob, final String choice, final String replacing)
    {
        final int level=Crownfall5eSorcerer2024.level(mob);
        if(level<2) return "Metamagic requires Sorcerer level 2.";
        final Option next=option(choice), old=replacing==null?null:option(replacing);
        if(next==null || (replacing!=null && old==null)) return "Choose a listed Metamagic option.";
        synchronized(mob)
        {
            final Set<Option> known=known(mob);
            if(known.contains(next)) return "You already know "+next+".";
            if(old==null && known.size()>=capacity(level)) return "All Metamagic choices are assigned.";
            if(old!=null)
            {
                if(!known.contains(old)) return "Choose an option you currently know.";
                if(mob.findTattoo(REPLACED+level)!=null) return "You already replaced a Metamagic option at this level.";
                if(!mob.delTattoo(LEARNED+old.name())) return "The original option could not be replaced.";
                mob.addTattoo(REPLACED+level);
            }
            mob.addTattoo(LEARNED+next.name());
            return "You learn "+next+" Metamagic.";
        }
    }

    private static boolean supports(final Crownfall5eSpellCatalog.Spell spell, final Option option)
    {
        final boolean hands=spell.id.equals("Spell_BurningHands"), grasp=spell.id.equals("Spell_ShockingGrasp");
        switch(option)
        {
        case CAREFUL: case HEIGHTENED: return hands;
        case DISTANT: case SEEKING: return grasp;
        case EMPOWERED: case SUBTLE: case TRANSMUTED: return hands || grasp;
        case EXTENDED: return spell.concentrationSeconds>=60;
        case QUICKENED: return spell.castingTime.startsWith("Action");
        case TWINNED: return spell.id.equals("Spell_Invisibility");
        default: return false;
        }
    }

    public static Plan plan(final MOB mob, final Crownfall5eSpellCatalog.Spell spell, final String requested)
    {
        final int level=Crownfall5eSorcerer2024.level(mob);
        final Plan plan=new Plan(mob,level,spell);
        if(requested==null) return plan;
        if(level<2) throw new IllegalArgumentException("Metamagic requires Sorcerer level 2.");
        final Set<Option> known=known(mob);
        for(final String token:requested.split("\\+",-1))
        {
            final String[] pieces=token.split(":",2);
            final Option next=option(pieces[0]);
            if(next==null || !known.contains(next)) throw new IllegalArgumentException("Choose Metamagic you know.");
            if(!supports(spell,next)) throw new IllegalArgumentException(next+" is not mapped for "+spell.name+".");
            if(plan.requested.containsKey(next)) throw new IllegalArgumentException("Choose distinct Metamagic options.");
            final String arg=pieces.length==2?pieces[1]:null;
            if((next==Option.CAREFUL || next==Option.TRANSMUTED) && (arg==null || arg.trim().isEmpty()))
                throw new IllegalArgumentException(next+" needs a target or damage type after the colon.");
            if(arg!=null && next!=Option.CAREFUL && next!=Option.TRANSMUTED && next!=Option.HEIGHTENED)
                throw new IllegalArgumentException(next+" does not take an argument.");
            if(next==Option.TRANSMUTED && damageType(arg)==-1)
                throw new IllegalArgumentException("Choose ACID, COLD, FIRE, LIGHTNING, POISON, or THUNDER.");
            plan.requested.put(next,arg);
        }
        final long normal=plan.requested.keySet().stream().filter(o->!o.canCombine()).count();
        if(normal>(level>=7 && Crownfall5eSorcerer2024.active(mob)?2:1))
            throw new IllegalArgumentException("Only Sorcery Incarnate allows two ordinary Metamagic options while Innate Sorcery is active.");
        return plan;
    }

    public static final class Plan
    {
        private final MOB mob;
        private final int level;
        private final Crownfall5eSpellCatalog.Spell spell;
        private final EnumMap<Option,String> requested=new EnumMap<>(Option.class);
        private final Set<Option> applied=EnumSet.noneOf(Option.class);
        private final List<MOB> protectedTargets=new ArrayList<>();
        private MOB heightenedTarget;

        private Plan(final MOB mob, final int level, final Crownfall5eSpellCatalog.Spell spell)
        {
            this.mob=mob;
            this.level=level;
            this.spell=spell;
        }

        public boolean quickened() { return requested.containsKey(Option.QUICKENED); }

        public boolean actionAvailable(final Crownfall5eInitiative.Use use)
        {
            return use!=null && (!quickened() || Crownfall5eClassSpell.bonusAvailable(mob,use));
        }

        public void spendAction(final Crownfall5eInitiative.Use use)
        {
            if(quickened()) Crownfall5eClassSpell.spendBonus(mob,use);
            else use.spend();
        }

        public boolean invoke(final BooleanSupplier invoke)
        {
            if(level==0) return invoke.getAsBoolean();
            final Crownfall5eSorcerer2024.State state;
            final long turn;
            final boolean free;
            synchronized(mob)
            {
                state=Crownfall5eSorcerer2024.state(mob);
                if(state.casting) { mob.tell("Wait for the current spell to resolve."); return false; }
                turn=Crownfall5eSorcerer2024.turn(mob);
                if((quickened() && state.lastLeveled==turn) || (spell.level>0 && state.quickened==turn))
                {
                    mob.tell("Quickened Spell cannot share a turn with another level 1+ spell.");
                    return false;
                }
                free=level>=20 && Crownfall5eSorcerer2024.active(mob) && state.freeOption!=turn;
                if(cost(requested.keySet(),free)>Crownfall5eSorcerer2024.points(mob,level))
                {
                    mob.tell("You do not have enough Sorcery Points.");
                    return false;
                }
                state.casting=true;
            }
            final Plan outer=ACTIVE.get();
            boolean performed=false;
            try
            {
                applied.addAll(requested.keySet());
                applied.remove(Option.SEEKING);
                applied.remove(Option.EMPOWERED);
                ACTIVE.set(this);
                performed=invoke.getAsBoolean();
                return performed;
            }
            finally
            {
                if(outer==null) ACTIVE.remove();
                else ACTIVE.set(outer);
                synchronized(mob)
                {
                    state.casting=false;
                    if(performed)
                    {
                        if(spell.level>0) state.lastLeveled=turn;
                        if(quickened()) state.quickened=turn;
                        if(!applied.isEmpty())
                        {
                            final int amount=cost(applied,free);
                            if(Crownfall5eSorcerer2024.spend(mob,level,amount))
                            {
                                if(free) state.freeOption=turn;
                                mob.tell("Metamagic "+applied+": "+amount+" Sorcery Point(s) spent"+(free?" (Arcane Apotheosis applied)":"")+".");
                            }
                        }
                    }
                }
            }
        }
    }

    private static int cost(final Set<Option> options, final boolean free)
    {
        int total=0, maximum=0;
        for(final Option option:options)
        {
            total+=option.cost;
            maximum=Math.max(maximum,option.cost);
        }
        return total-(free?maximum:0);
    }

    private static Plan active(final MOB mob)
    {
        final Plan plan=ACTIVE.get();
        return plan!=null && plan.mob==mob?plan:null;
    }

    private static boolean uses(final MOB mob, final Option option)
    {
        final Plan plan=active(mob);
        return plan!=null && plan.requested.containsKey(option);
    }

    public static boolean extended(final MOB mob) { return uses(mob,Option.EXTENDED); }
    public static boolean twinned(final MOB mob) { return uses(mob,Option.TWINNED); }
    public static boolean subtle(final MOB mob) { return uses(mob,Option.SUBTLE); }
    public static int touchRange(final MOB mob) { return uses(mob,Option.DISTANT)?6:0; }

    public static int touchRange()
    {
        final Plan plan=ACTIVE.get();
        return plan==null?0:touchRange(plan.mob);
    }
    public static int castCode(final MOB mob, final int code)
    {
        return subtle(mob)?code&~(CMMsg.MASK_HANDS|CMMsg.MASK_MOUTH|CMMsg.MASK_SOUND):Crownfall5eAberrant2024.castCode(mob,code);
    }

    public static boolean selectSaveTargets(final MOB mob, final Collection<MOB> targets)
    {
        final Plan plan=active(mob);
        if(plan==null) return true;
        if(plan.requested.containsKey(Option.HEIGHTENED))
        {
            final String name=plan.requested.get(Option.HEIGHTENED);
            final MOB selected=name==null?targets.iterator().next():mob.location().fetchInhabitant(name);
            if(!targets.contains(selected)) { mob.tell("Heightened Spell must name one of the spell targets."); return false; }
            plan.heightenedTarget=selected;
        }
        if(plan.requested.containsKey(Option.CAREFUL))
        {
            for(final String name:plan.requested.get(Option.CAREFUL).split("/",-1))
            {
                final MOB selected=mob.location().fetchInhabitant(name);
                if(!targets.contains(selected)) { mob.tell("Careful Spell must name spell targets."); return false; }
                if(!plan.protectedTargets.contains(selected)) plan.protectedTargets.add(selected);
            }
            if(plan.protectedTargets.size()>Crownfall5eSorcerer2024.charisma(mob))
            {
                mob.tell("Careful Spell can protect up to your Charisma modifier in creatures (minimum one).");
                return false;
            }
        }
        return true;
    }

    public static boolean careful(final MOB caster, final MOB target)
    {
        final Plan plan=active(caster);
        return plan!=null && plan.protectedTargets.contains(target);
    }

    public static boolean heightened(final MOB target)
    {
        final Plan plan=ACTIVE.get();
        return plan!=null && plan.heightenedTarget==target;
    }

    public static int seek(final MOB caster, final int natural, final int bonus, final int ac)
    {
        final Plan plan=active(caster);
        if(plan==null || !plan.requested.containsKey(Option.SEEKING)
        || Crownfall5eSpellcasting.spellAttackHits(natural,bonus,ac)) return natural;
        plan.applied.add(Option.SEEKING);
        final int reroll=Crownfall5eCombat.rollD20(false,false);
        caster.tell("Seeking Spell rerolls the missed attack.");
        return reroll;
    }

    public static int damage(final MOB caster, final DiceLibrary dice, final int count, final int sides)
    {
        final Plan plan=active(caster);
        if(plan==null || !plan.requested.containsKey(Option.EMPOWERED)) return dice.roll(count,sides,0);
        final int[] values=new int[count];
        for(int i=0;i<count;i++) values[i]=dice.roll(1,sides,0);
        Arrays.sort(values);
        for(int i=0;i<Math.min(count,Crownfall5eSorcerer2024.charisma(caster));i++)
            values[i]=dice.roll(1,sides,0);
        plan.applied.add(Option.EMPOWERED);
        return Arrays.stream(values).sum();
    }

    private static int damageType(final String name)
    {
        if(name==null) return -1;
        switch(name.toUpperCase(Locale.ROOT))
        {
        case "ACID": return Weapon.TYPE_MELTING;
        case "COLD": return Weapon.TYPE_FROSTING;
        case "FIRE": return Weapon.TYPE_BURNING;
        case "LIGHTNING": return Weapon.TYPE_STRIKING;
        case "POISON": return Weapon.TYPE_GASSING;
        case "THUNDER": return Weapon.TYPE_SONICING;
        default: return -1;
        }
    }

    public static int damageType(final MOB caster, final int original)
    {
        final Plan plan=active(caster);
        return plan!=null && plan.requested.containsKey(Option.TRANSMUTED)
            ?damageType(plan.requested.get(Option.TRANSMUTED)):original;
    }
}
