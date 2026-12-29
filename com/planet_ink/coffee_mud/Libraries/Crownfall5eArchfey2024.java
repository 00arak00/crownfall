package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellSlots.CastResult;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.*;

public final class Crownfall5eArchfey2024
{
    public static final String MISTY="Spell_CrownfallMistyStep";
    public static final String PERSON="Spell_CrownfallDominatePerson";
    private static final String STEPS="CROWNFALL2024_ARCHFEY_STEPS:";
    private static final String BEGUILED="CROWNFALL2024_ARCHFEY_BEGUILED";
    private static final Map<MOB,Step> ESCAPE=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Step> BEWITCH=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<MOB> TELEPORTING=Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<>()));
    private static final Set<MOB> DEFEND=Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<>()));
    private static final Map<MOB,Long> NATIVE_REACTIONS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,UntilNextTurn> INVISIBLE=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,List<UntilNextTurn>> TAUNTED=Collections.synchronizedMap(new WeakHashMap<>());

    private enum Effect { NONE, REFRESH, TAUNT, VANISH, DREAD_LEAVE, DREAD_ARRIVE }
    private enum Payment { FREE, PACT, BEWITCH }

    private static final class UntilNextTurn
    {
        final WeakReference<MOB> source;
        final long deadline=System.nanoTime()+Crownfall5eActionTiming2024.ROUND_NANOS;
        final BooleanSupplier boundary;

        UntilNextTurn(final MOB source)
        {
            this.source=new WeakReference<>(source);
            this.boundary=Crownfall5eInitiative.masteryBoundary(source,false);
        }

        boolean active()
        {
            final MOB mob=source.get();
            if(mob==null || mob.amDead()) return false;
            if(boundary!=null && Crownfall5eInitiative.enrolled(mob)) return boundary.getAsBoolean();
            return System.nanoTime()-deadline<0;
        }
    }

    private static final class Step
    {
        final Payment payment;
        final int direction;
        final Effect effect;
        final String recipient;

        Step(final MOB mob, final Payment payment, final List<String> args)
        {
            if(args.isEmpty()) throw new IllegalArgumentException("Specify a direction for Misty Step.");
            this.payment=payment;
            direction=CMLib.directions().getGoodDirectionCode(args.get(0));
            if(direction<0) throw new IllegalArgumentException("Choose a valid direction for Misty Step.");
            try { effect=args.size()<2?Effect.NONE:Effect.valueOf(args.get(1).toUpperCase(Locale.ROOT)); }
            catch(final IllegalArgumentException invalid)
            { throw new IllegalArgumentException("Choose REFRESH, TAUNT, VANISH, DREAD_LEAVE, or DREAD_ARRIVE."); }
            if(level(mob)<6 && effect.ordinal()>=Effect.VANISH.ordinal())
                throw new IllegalArgumentException("Disappearing and Dreadful Step require Archfey Warlock level 6.");
            recipient=args.size()>2?String.join(" ",args.subList(2,args.size())):"";
            if(!recipient.isEmpty() && effect!=Effect.REFRESH)
                throw new IllegalArgumentException("Only Refreshing Step can specify a recipient.");
        }
    }

    private Crownfall5eArchfey2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null) || !"ARCHFEY".equals(Crownfall5eSubclasses.selected(mob))) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.WARLOCK && record.level>=3?record.level:0;
    }

    public static String nativeId(final String spellId) { return PERSON.equals(spellId)?"Spell_Charm":spellId; }

    public static boolean humanoid(final MOB target)
    {
        if(target==null) return false;
        switch(target.charStats().getMyRace().racialCategory().toUpperCase(Locale.ROOT))
        {
        case "HUMANOID": case "HUMAN": case "ELF": case "DWARF": case "HALFLING": case "GNOME":
        case "ORC": case "GOBLINOID": case "GIANT-KIN": return true;
        default: return false;
        }
    }

    private static int required(final String id)
    {
        switch(id)
        {
        case "Prayer_Calm": case "Spell_FaerieFire": case MISTY: case "Spell_Phantasm": case "Spell_Sleep": return 3;
        case "Spell_Blink": case "Chant_PlantConstriction": return 5;
        case "Chant_CharmAnimal": case "Spell_GreaterInvisibility": return 7;
        case PERSON: case "Spell_DisguiseOther": return 9;
        default: return Integer.MAX_VALUE;
        }
    }

    public static boolean prepared(final MOB mob, final String id)
    {
        final int minimum=required(id);
        return minimum!=Integer.MAX_VALUE && level(mob)>=minimum;
    }

    private static int spent(final MOB mob)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,STEPS);
        return tag==null?0:CMath.s_int(tag.getTattooName().substring(STEPS.length()));
    }

    public static int remaining(final MOB mob)
    {
        if(level(mob)==0) return 0;
        final int modifier=Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_CHARISMA));
        return Math.max(0,Math.max(1,modifier)-spent(mob));
    }

    private static void useStep(final MOB mob)
    {
        final int used=spent(mob);
        final Tattoo old=Crownfall5eCharacterData.findByName(mob,STEPS);
        if(old!=null) mob.delTattoo(old.getTattooName());
        mob.addTattoo(STEPS+(used+1));
    }

    static void rest(final MOB mob, final boolean longRest)
    {
        if(!longRest || level(mob)==0) return;
        synchronized(mob)
        {
            final Tattoo old=Crownfall5eCharacterData.findByName(mob,STEPS);
            if(old!=null) mob.delTattoo(old.getTattooName());
            mob.delTattoo(BEGUILED);
        }
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Archfey features require Warlock level 3 and the Archfey Patron.";
        final List<String> spells=new ArrayList<>();
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(prepared(mob,spell.id)) spells.add(spell.name+" ["+spell.id+"]");
        return "Archfey Spells: "+spells+". Steps of the Fey uses remaining: "+remaining(mob)+"."
            +(level>=6?" Misty Escape: "+(ESCAPE.containsKey(mob)?"readied":"off")+".":"")
            +(level>=10?" Beguiling Defenses: "+(mob.findTattoo(BEGUILED)!=null?"spent":DEFEND.contains(mob)?"readied":"available")+".":"")
            +(level>=14?" Bewitching Magic: "+(BEWITCH.containsKey(mob)?"readied":"off")+".":"");
    }

    public static String command(final MOB mob, final List<String> args)
    {
        if(args.isEmpty() || level(mob)==0) return status(mob);
        final String action=args.get(0).toUpperCase(Locale.ROOT);
        final String option=args.size()>1?args.get(1).toUpperCase(Locale.ROOT):"";
        if(action.equals("BEGUILE") && args.size()==2) return beguile(mob,option);
        if(action.equals("STEP") || action.equals("ESCAPE") || action.equals("BEWITCH"))
        {
            final boolean escape=action.equals("ESCAPE");
            final boolean bewitch=action.equals("BEWITCH");
            if(escape && level(mob)<6) return "Misty Escape requires Archfey Warlock level 6.";
            if(bewitch && level(mob)<14) return "Bewitching Magic requires Archfey Warlock level 14.";
            final Map<MOB,Step> ready=escape?ESCAPE:BEWITCH;
            if((escape || bewitch) && args.size()==2 && option.equals("OFF"))
            {
                ready.remove(mob);
                return action+" declaration cleared.";
            }
            if(bewitch || option.equals("FREE") || option.equals("PACT"))
            {
                try
                {
                    final Payment pay=bewitch?Payment.BEWITCH:Payment.valueOf(option);
                    final Step step=new Step(mob,pay,args.subList(bewitch?1:2,args.size()));
                    if(!escape && !bewitch) return cast(mob,step,false);
                    ready.put(mob,step);
                    return (escape?"Misty Escape":"Bewitching Magic")+" readied.";
                }
                catch(final IllegalArgumentException invalid) { return invalid.getMessage(); }
            }
        }
        return "Use 5E ARCHFEY [STEP <FREE|PACT> <direction> [effect]|ESCAPE <FREE|PACT> <direction> [effect]|BEGUILE <ON|OFF|RESTORE>|BEWITCH <direction> [effect]].";
    }

    public static String cast(final MOB mob, final String slot, final List<String> args)
    {
        final int level=level(mob);
        if(level==0) return "Misty Step is currently mapped for the Archfey Patron.";
        final boolean free=slot.equalsIgnoreCase("FREE");
        final int pact=Crownfall5eSpellSlots.warlockPactSlotLevel(level);
        if(!free && !slot.equals(Integer.toString(pact))) return "Use FREE or a level "+pact+" Pact Magic slot for Misty Step.";
        try { return cast(mob,new Step(mob,free?Payment.FREE:Payment.PACT,args),false); }
        catch(final IllegalArgumentException invalid) { return invalid.getMessage(); }
    }

    private static String cast(final MOB mob, final Step step, final boolean reaction)
    {
        if(!TELEPORTING.add(mob)) return null;
        try { return travel(mob,step,reaction); }
        finally { TELEPORTING.remove(mob); }
    }

    private static String travel(final MOB mob, final Step step, final boolean reaction)
    {
        final int level=level(mob);
        if(level==0 || Crownfall5eConditions.incapacitated(mob) || !CMLib.flags().isAliveAwakeMobile(mob,true)
            || Crownfall5eConcentration.isCastingRitual(mob)) return "You cannot cast Misty Step right now.";
        final Cost cost=reaction?Cost.REACTION:Cost.BONUS;
        final boolean bewitch=step.payment==Payment.BEWITCH;
        try(final Use use=bewitch?null:Crownfall5eInitiative.reserve(mob,cost,!reaction))
        {
            if(!bewitch && (use==null || (reaction && !reactionAvailable(mob,use)))) return null;
            if(!bewitch && !reaction && !Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
            if(step.payment==Payment.FREE && remaining(mob)==0) return "Steps of the Fey has no uses left until a long rest.";
            final Travel travel=new Travel(mob,step);
            if(travel.error!=null) return travel.error;
            final long turn=Crownfall5eInitiative.encounterTurn(mob);
            final boolean usedBonus=Crownfall5eInitiative.spentBonus(mob)
                || (!bewitch && !reaction && use.managed());
            final BooleanSupplier move=()->reaction?Crownfall5eInitiative.invokeReactionSpell(mob,travel::teleport)
                :Crownfall5eInitiative.invokeSpell(mob,travel::teleport);
            final int slot=Crownfall5eSpellSlots.warlockPactSlotLevel(level);
            final CastResult result;
            if(step.payment==Payment.PACT)
                result=reaction?Crownfall5eSpellSlots.castReactionWithSlot(mob,"WARLOCK",level,slot,move)
                    :Crownfall5eSpellSlots.castWithSlot(mob,"WARLOCK",level,slot,move);
            else result=move.getAsBoolean()?CastResult.CAST:CastResult.INVOKE_FAILED;
            switch(result)
            {
            case NO_SLOT: return "You have no Pact Magic slots remaining.";
            case TURN_LIMIT: return "You can expend only one spell slot to cast a spell per turn.";
            case NOT_YOUR_TURN: return "Wait for your Crownfall turn.";
            case INVOKE_FAILED: return "Something blocks Misty Step.";
            default: break;
            }
            if(step.payment==Payment.FREE) synchronized(mob) { useStep(mob); }
            if(reaction)
            {
                ESCAPE.remove(mob,step);
                spendReaction(mob,use);
            }
            else if(bewitch) BEWITCH.remove(mob,step);
            else Crownfall5eClassSpell.spendBonus(mob,use);
            Crownfall5eSpellSlots.carrySlotCastToNativeWindow(mob,turn);
            if(usedBonus) synchronized(mob)
            {
                Crownfall5eActiveFeatures.timing(mob).spendBonus(Crownfall5eActiveFeatures.round());
            }
            Crownfall5eInitiative.leave(mob);
            travel.apply();
            if(result==CastResult.SPEND_FAILED) return "Misty Step succeeded, but the Pact Magic slot could not be recorded.";
            return "Misty Step carries you to "+travel.destination.displayText(mob)
                +(step.payment==Payment.PACT?". Pact Magic slot expended.":". No spell slot expended.");
        }
    }

    private static final class Travel
    {
        final MOB mob;
        final Step step;
        final Room origin, destination;
        final MOB recipient;
        final String error;
        final List<MOB> departure;

        Travel(final MOB mob, final Step step)
        {
            this.mob=mob;
            this.step=step;
            origin=mob.location();
            destination=origin==null?null:origin.getRoomInDir(step.direction);
            final com.planet_ink.coffee_mud.Exits.interfaces.Exit exit=origin==null?null:origin.getExitInDir(step.direction);
            final boolean accessible=destination!=null && destination!=origin && exit!=null && exit.isOpen()
                && CMLib.flags().canAccess(mob,destination) && CMLib.flags().canBeSeenBy(exit,mob)
                && CMLib.flags().canBeSeenBy(destination,mob);
            recipient=!accessible || step.recipient.isEmpty()?mob:destination.fetchInhabitant(step.recipient);
            error=!accessible?"Choose a visible destination through an open adjacent exit."
                :recipient==null || recipient.amDead() || (recipient!=mob && !CMLib.flags().canBeSeenBy(recipient,mob))
                    ?"Choose a visible Refreshing Step recipient at the destination.":null;
            departure=accessible && (step.effect==Effect.TAUNT || step.effect==Effect.DREAD_LEAVE)
                ?nearby(mob,origin):Collections.emptyList();
        }

        boolean teleport()
        {
            if(mob.location()!=origin) return false;
            final Ability tool=CMClass.getAbility("Spell_Teleport");
            final CMMsg cast=CMClass.getMsg(mob,null,tool,CMMsg.MSG_CAST_VERBAL_SPELL,"<S-NAME> cast(s) Misty Step.");
            final CMMsg leave=CMClass.getMsg(mob,origin,tool,CMMsg.MSG_LEAVE|CMMsg.MASK_MAGIC,"<S-NAME> vanish(es) in silver mist.");
            final CMMsg enter=CMClass.getMsg(mob,destination,tool,CMMsg.MSG_ENTER,"<S-NAME> emerge(s) from silver mist.");
            if(!origin.okMessage(mob,cast) || cast.value()>0 || !origin.okMessage(mob,leave)
                || !destination.okMessage(mob,enter) || enter.target()!=destination) return false;
            origin.send(mob,cast);
            breakInvisibility(mob);
            origin.send(mob,leave);
            destination.bringMobHere(mob,false);
            destination.send(mob,enter);
            return true;
        }

        void apply()
        {
            switch(step.effect)
            {
            case REFRESH:
                if(recipient.location()==destination && (recipient==mob || CMLib.flags().canBeSeenBy(recipient,mob)))
                {
                    final int range=Crownfall5eMobTopple2024.range(mob,recipient);
                    if(range>1) break;
                    final int amount=CMLib.dice().roll(1,10,0);
                    Crownfall5eConditions.offerTemporary(recipient,amount);
                    recipient.tell("Refreshing Step offers "+amount+" temporary HP.");
                }
                break;
            case TAUNT:
                for(final MOB target:departure)
                    if(target.location()==origin && failsSave(mob,target))
                    {
                        synchronized(TAUNTED)
                        {
                            final List<UntilNextTurn> marks=TAUNTED.computeIfAbsent(target,key->new ArrayList<>());
                            marks.removeIf(mark->mark.source.get()==mob || !mark.active());
                            marks.add(new UntilNextTurn(mob));
                        }
                        target.tell("Taunting Step imposes disadvantage on attacks against creatures other than "+mob.name()+".");
                    }
                break;
            case VANISH:
                INVISIBLE.put(mob,new UntilNextTurn(mob));
                mob.recoverPhyStats();
                mob.tell("Disappearing Step makes you invisible.");
                break;
            case DREAD_LEAVE: dreadful(origin,departure); break;
            case DREAD_ARRIVE: dreadful(destination,nearby(mob,destination)); break;
            default: break;
            }
        }

        private void dreadful(final Room room, final List<MOB> targets)
        {
            final int damage=CMLib.dice().roll(2,10,0);
            for(final MOB target:targets)
                if(target.location()==room && !target.amDead() && failsSave(mob,target))
                    psychic(mob,target,damage,"Dreadful Step");
        }
    }

    private static List<MOB> nearby(final MOB mob, final Room room)
    {
        final List<MOB> targets=new ArrayList<>();
        for(final Enumeration<MOB> all=room.inhabitants();all.hasMoreElements();)
        {
            final MOB target=all.nextElement();
            if(target==mob || target.amDead() || !mob.mayIFight(target)) continue;
            final int range=Crownfall5eMobTopple2024.range(mob,target);
            if(range<=0) targets.add(target);
        }
        return targets;
    }

    private static boolean failsSave(final MOB mob, final MOB target)
    {
        final int dc=Crownfall5eSpellcasting.spellSaveDC("WARLOCK",level(mob),mob.charStats().getStat(CharStats.STAT_CHARISMA));
        return Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.WISDOM,dc)<dc;
    }

    private static void psychic(final MOB mob, final MOB target, final int damage, final String name)
    {
        CMLib.combat().postDamage(mob,target,null,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_MIND,Weapon.TYPE_STULTIFYING,
            name+" <DAMAGES> <T-NAME>.");
    }

    private static boolean reactionAvailable(final MOB mob, final Use use)
    {
        return use.managed() || !Long.valueOf(Crownfall5eActiveFeatures.round()).equals(NATIVE_REACTIONS.get(mob));
    }

    private static void spendReaction(final MOB mob, final Use use)
    {
        use.spend();
        NATIVE_REACTIONS.put(mob,Crownfall5eActiveFeatures.round());
    }

    static void damaged(final MOB mob)
    {
        final Step step=ESCAPE.get(mob);
        if(step==null || level(mob)<6 || Crownfall5eConditions.incapacitated(mob)) return;
        final String result=cast(mob,step,true);
        if(result!=null) mob.tell(result);
    }

    private static String beguile(final MOB mob, final String option)
    {
        if(level(mob)<10) return "Beguiling Defenses requires Archfey Warlock level 10.";
        synchronized(mob)
        {
            if(option.equals("OFF"))
            {
                DEFEND.remove(mob);
                return "Beguiling Defenses declaration cleared.";
            }
            if(option.equals("RESTORE"))
            {
                if(mob.findTattoo(BEGUILED)==null) return "Beguiling Defenses is already available.";
                if(!Crownfall5eSpellSlots.spendPactSlot(mob,"WARLOCK",level(mob))) return "You need a Pact Magic slot to restore Beguiling Defenses.";
                mob.delTattoo(BEGUILED);
                return "One Pact Magic slot restores Beguiling Defenses.";
            }
            if(!option.equals("ON")) return "Choose ON, OFF, or RESTORE.";
            if(mob.findTattoo(BEGUILED)!=null) return "Restore Beguiling Defenses with a Pact Magic slot or a long rest.";
            DEFEND.add(mob);
            return "Beguiling Defenses readied.";
        }
    }

    public static boolean charmImmune(final MOB mob) { return level(mob)>=10; }

    static boolean defend(final MOB mob, final MOB attacker)
    {
        if(!DEFEND.contains(mob) || level(mob)<10 || mob==attacker || attacker.location()!=mob.location()
            || !CMLib.flags().canBeSeenBy(attacker,mob) || Crownfall5eConditions.incapacitated(mob)) return false;
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.REACTION,false))
        {
            if(use==null) return false;
            synchronized(mob)
            {
                if(!reactionAvailable(mob,use) || mob.findTattoo(BEGUILED)!=null || !DEFEND.remove(mob)) return false;
                mob.addTattoo(BEGUILED);
                spendReaction(mob,use);
            }
        }
        mob.tell("Beguiling Defenses halves the attack damage.");
        return true;
    }

    static void retaliate(final MOB defender, final MOB attacker, final int damage)
    {
        if(damage>0 && !attacker.amDead() && failsSave(defender,attacker))
            psychic(defender,attacker,damage,"Beguiling Defenses");
    }

    public static void onSlottedAction(final MOB mob, final Spell spell, final Ability ability)
    {
        final Step step=BEWITCH.get(mob);
        if(step==null || level(mob)<14) return;
        if(!spell.castingTime.equals("Action") && !spell.castingTime.equals("Action or ritual")) return;
        final int domain=ability==null?0:ability.classificationCode()&Ability.ALL_DOMAINS;
        if(spell.id.equals("Spell_FaerieFire") || (!spell.illusion && domain!=Ability.DOMAIN_ILLUSION
            && domain!=Ability.DOMAIN_ENCHANTMENT && !spell.id.equals("Prayer_Calm")
            && !spell.id.equals("Chant_CharmAnimal") && !spell.id.equals(PERSON))) return;
        final String result=cast(mob,step,false);
        if(result!=null) mob.tell(result);
    }

    public static boolean invisible(final MOB mob)
    {
        final UntilNextTurn effect=INVISIBLE.get(mob);
        return effect!=null && effect.active();
    }

    public static boolean unseen(final MOB mob, final MOB observer)
    {
        return invisible(mob) && !CMLib.flags().canSeeInvisible(observer);
    }

    public static void breakInvisibility(final MOB mob)
    {
        if(INVISIBLE.remove(mob)!=null) mob.recoverPhyStats();
    }

    static boolean taunted(final MOB attacker, final MOB target)
    {
        synchronized(TAUNTED)
        {
            final List<UntilNextTurn> marks=TAUNTED.get(attacker);
            if(marks==null) return false;
            marks.removeIf(mark->!mark.active());
            if(marks.isEmpty()) TAUNTED.remove(attacker);
            return marks.stream().anyMatch(mark->mark.source.get()!=target);
        }
    }

    static void tick(final MOB mob)
    {
        final UntilNextTurn effect=INVISIBLE.get(mob);
        if(effect!=null && !effect.active() && INVISIBLE.remove(mob,effect)) mob.recoverPhyStats();
    }
}
