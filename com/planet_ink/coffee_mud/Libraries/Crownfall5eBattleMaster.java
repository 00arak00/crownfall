package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.Skill;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;

public final class Crownfall5eBattleMaster
{
    private static final String PREFIX="CROWNFALL2024_BATTLE_MASTER:";
    private static final String SPENT=PREFIX+"SPENT:", KNOWN=PREFIX+"KNOWN:", SWAPS=PREFIX+"SWAPS:";
    private static final String ENEMY=PREFIX+"KNOW_ENEMY", SKILL=PREFIX+"SKILL:", TOOL=PREFIX+"TOOL:", DEX=PREFIX+"DEX";
    private static final String LEGACY_DICE="CROWNFALL5E_SUPERIORITY:", LEGACY_READY="CROWNFALL5E_MANEUVER_READY:PRECISION";
    private static final Map<MOB,State> STATES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,List<Mark>> MARKS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final ThreadLocal<Strike> STRIKE=new ThreadLocal<>();
    private static final ThreadLocal<SpellAttack> SPELL_ATTACK=new ThreadLocal<>();
    private static final Set<Skill> SKILLS=EnumSet.of(Skill.ACROBATICS,Skill.ANIMAL_HANDLING,Skill.ATHLETICS,
        Skill.HISTORY,Skill.INSIGHT,Skill.INTIMIDATION,Skill.PERCEPTION,Skill.PERSUASION,Skill.SURVIVAL);
    private static final List<String> TOOLS=Arrays.asList("ALCHEMIST","BREWER","CALLIGRAPHER","CARPENTER",
        "CARTOGRAPHER","COBBLER","COOK","GLASSBLOWER","JEWELER","LEATHERWORKER","MASON","PAINTER",
        "POTTER","SMITH","TINKER","WEAVER","WOODCARVER");

    public enum Maneuver
    {
        AMBUSH, BAIT_AND_SWITCH, COMMANDERS_STRIKE, COMMANDING_PRESENCE, DISARMING_ATTACK, DISTRACTING_STRIKE,
        EVASIVE_FOOTWORK, FEINTING_ATTACK, GOADING_ATTACK, LUNGING_ATTACK, MANEUVERING_ATTACK, MENACING_ATTACK,
        PARRY, PRECISION_ATTACK, PUSHING_ATTACK, RALLY, RIPOSTE, SWEEPING_ATTACK, TACTICAL_ASSESSMENT, TRIP_ATTACK;

        static Maneuver parse(final String name)
        {
            final String key=name.trim().toUpperCase(Locale.ROOT).replace("'","").replace(' ','_').replace('-','_');
            if(key.equals("PRECISION")) return PRECISION_ATTACK;
            try { return valueOf(key); }
            catch(final IllegalArgumentException invalid) { return null; }
        }

        String label() { return name().replace('_',' '); }
    }

    private static final class State
    {
        volatile Choice attack, check;
        volatile Maneuver reaction;
        volatile Paid paid;
        volatile boolean willing, relentless=true;
        long freeTurn;
        volatile long reactionTurn;
    }

    private static final class Choice
    {
        final Maneuver type;
        final WeakReference<MOB> target;
        final String option;

        Choice(final Maneuver type, final MOB target, final String option)
        {
            this.type=type;
            this.target=new WeakReference<>(target);
            this.option=option;
        }
    }

    static final class Hit
    {
        final Choice choice;
        final Maneuver type;
        final int die, sides;

        Hit(final Choice choice, final int die, final int sides)
        {
            this.choice=choice;
            this.type=choice==null?null:choice.type;
            this.die=die;
            this.sides=sides;
        }

        int damage(final boolean critical)
        {
            return type==Maneuver.SWEEPING_ATTACK?0:die+(critical?CMLib.dice().roll(1,sides,0):0);
        }
    }

    private static final class Paid
    {
        final Hit hit;
        final long turn;
        volatile boolean moved;

        Paid(final Hit hit, final long turn) { this.hit=hit; this.turn=turn; }
    }

    private static final class Mark
    {
        final Maneuver type;
        final WeakReference<MOB> source;
        final BooleanSupplier active;
        final int value;

        Mark(final MOB source, final Maneuver type, final int value, final BooleanSupplier active)
        {
            this.type=type;
            this.source=new WeakReference<>(source);
            this.value=value;
            this.active=active;
        }
    }

    private static final class Strike
    {
        final CMMsg message;
        Hit hit;

        Strike(final CMMsg message) { this.message=message; }
    }

    static final class SpellAttack
    {
        final WeakReference<MOB> source, target;
        final Hit paid;
        final boolean melee;
        boolean precision;

        SpellAttack(final MOB source, final MOB target, final Hit paid, final boolean melee)
        {
            this.source=new WeakReference<>(source);
            this.target=new WeakReference<>(target);
            this.paid=paid;
            this.melee=melee;
        }
    }

    private Crownfall5eBattleMaster() {}

    private static State state(final MOB mob) { return STATES.computeIfAbsent(mob,key->new State()); }

    static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null)
            || !"BATTLE_MASTER".equals(Crownfall5eSubclasses.selected(mob))) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.FIGHTER && record.level>=3?record.level:0;
    }

    public static int superiorityDieSize(final int level) { return level>=18?12:level>=10?10:level>=3?8:0; }
    public static int superiorityDiceMaximum(final int level) { return level>=15?6:level>=7?5:level>=3?4:0; }
    static int maneuverMaximum(final int level) { return level>=15?9:level>=10?7:level>=7?5:level>=3?3:0; }
    public static boolean shouldSpendPrecision(final int total, final int ac) { return total<ac; }
    public static int precisionTotal(final int total, final int roll) { return total+Math.max(0,roll); }
    static int dc(final int level, final int score)
    { return 8+Crownfall5eCombat.proficiencyBonus(level)+Crownfall5eCombat.abilityModifier(score); }

    private static String read(final MOB mob, final String prefix)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,prefix);
        return tag==null?"":tag.getTattooName().substring(prefix.length());
    }

    private static int number(final String value, final int otherwise)
    {
        try { return Integer.parseInt(value); }
        catch(final NumberFormatException invalid) { return otherwise; }
    }

    private static void write(final MOB mob, final String prefix, final String value)
    {
        final Tattoo old=Crownfall5eCharacterData.findByName(mob,prefix);
        if(old!=null && !mob.delTattoo(old.getTattooName())) throw new IllegalStateException("Cannot replace "+prefix);
        mob.addTattoo(prefix+value);
    }

    private static EnumSet<Maneuver> known(final MOB mob)
    {
        final EnumSet<Maneuver> result=EnumSet.noneOf(Maneuver.class);
        final String values=read(mob,KNOWN);
        for(final String value:values.split(","))
        {
            final Maneuver type=Maneuver.parse(value);
            if(type!=null) result.add(type);
        }
        if(values.isEmpty() && (!read(mob,LEGACY_DICE).isEmpty() || mob.findTattoo(LEGACY_READY)!=null))
            result.add(Maneuver.PRECISION_ATTACK);
        return result;
    }

    private static void saveKnown(final MOB mob, final Set<Maneuver> choices)
    {
        final StringJoiner list=new StringJoiner(",");
        for(final Maneuver type:choices) list.add(type.name());
        write(mob,KNOWN,list.toString());
    }

    static int legacySpent(final int maximum, final int remaining)
    { return maximum-Math.max(0,Math.min(maximum,remaining)); }

    private static int spent(final MOB mob, final int level)
    {
        final int max=superiorityDiceMaximum(level);
        return Math.max(0,number(read(mob,SPENT),legacySpent(max,number(read(mob,LEGACY_DICE),max))));
    }

    static int current(final MOB mob, final int level)
    {
        synchronized(mob) { return Math.max(0,superiorityDiceMaximum(level)-spent(mob,level)); }
    }

    private static void setSpent(final MOB mob, final int amount)
    {
        final Tattoo legacy=Crownfall5eCharacterData.findByName(mob,LEGACY_DICE);
        if(legacy!=null && read(mob,KNOWN).isEmpty()) saveKnown(mob,known(mob));
        write(mob,SPENT,Integer.toString(amount));
        if(legacy!=null) mob.delTattoo(legacy.getTattooName());
    }

    private static long turn(final MOB mob)
    {
        final long managed=Crownfall5eInitiative.encounterTurn(mob);
        return managed>0?managed:-1-Crownfall5eActiveFeatures.round();
    }

    private static boolean available(final MOB mob, final int level)
    {
        final State state=state(mob);
        return current(mob,level)>0 || (level>=15 && state.relentless && state.freeTurn!=turn(mob));
    }

    private static Hit spend(final MOB mob, final Choice choice)
    {
        synchronized(mob)
        {
            final int level=level(mob);
            if(level==0 || (choice!=null && !known(mob).contains(choice.type))) return null;
            final State state=state(mob);
            final long turn=turn(mob);
            int sides=superiorityDieSize(level);
            if(choice!=null && level>=15 && state.relentless && state.freeTurn!=turn)
            {
                state.freeTurn=turn;
                sides=8;
                mob.tell("Relentless uses a free d8.");
            }
            else
            {
                if(current(mob,level)==0) return null;
                setSpent(mob,spent(mob,level)+1);
            }
            return new Hit(choice,choice==null?0:CMLib.dice().roll(1,sides,0),sides);
        }
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Maneuvers require Fighter level 3 and the Battle Master subclass.";
        synchronized(mob)
        {
            final EnumSet<Maneuver> choices=known(mob);
            return "Superiority Dice: "+current(mob,level)+"/"+superiorityDiceMaximum(level)+" d"+superiorityDieSize(level)
                +". Maneuvers known ("+choices.size()+"/"+maneuverMaximum(level)+"): "+choices+"."
                +(level<7?"":" Know Your Enemy: "+(mob.findTattoo(ENEMY)==null?"available":"spent")+".")
                +(level<15?"":" Relentless: "+(state(mob).relentless?"on":"off")+".");
        }
    }

    public static String learn(final MOB mob, final String text)
    {
        final int level=level(mob);
        if(level==0) return status(mob);
        final Maneuver type=Maneuver.parse(text);
        if(type==null) return "Choose a maneuver from 5E MANEUVER LIST.";
        synchronized(mob)
        {
            final EnumSet<Maneuver> choices=known(mob);
            if(choices.contains(type)) return "You already know "+type.label()+".";
            if(choices.size()>=maneuverMaximum(level)) return "Your maneuver choices are full at this level.";
            choices.add(type);
            saveKnown(mob,choices);
            return "Maneuver learned: "+type.label()+".";
        }
    }

    public static String swap(final MOB mob, final String from, final String to)
    {
        final int level=level(mob);
        if(level<7) return "Maneuver replacement first unlocks at Fighter level 7.";
        final Maneuver old=Maneuver.parse(from), replacement=Maneuver.parse(to);
        final int tier=level>=15?4:level>=10?2:1;
        synchronized(mob)
        {
            final EnumSet<Maneuver> choices=known(mob);
            final int swaps=number(read(mob,SWAPS),0);
            if((swaps&tier)!=0) return "You already replaced a maneuver at this milestone.";
            if(old==null || replacement==null || !choices.contains(old) || choices.contains(replacement))
                return "Choose a known maneuver and an unlearned maneuver.";
            if(choices.size()<=maneuverMaximum(level>=15?14:level>=10?9:6))
                return "Learn a new maneuver from this milestone before replacing one.";
            choices.remove(old);
            choices.add(replacement);
            saveKnown(mob,choices);
            write(mob,SWAPS,Integer.toString(swaps|tier));
            cancelPrecision(mob);
            return "Maneuver replaced with "+replacement.label()+".";
        }
    }

    public static String student(final MOB mob, final String skillName, final String toolName)
    {
        if(level(mob)==0) return status(mob);
        synchronized(mob)
        {
            if(skillName.isEmpty() && toolName.isEmpty())
                return "Student of War: "+read(mob,SKILL)+" / "+read(mob,TOOL)+". Skills: "+SKILLS+". Tools: "+TOOLS+".";
            final Skill skill;
            try { skill=Skill.valueOf(skillName.toUpperCase(Locale.ROOT)); }
            catch(final IllegalArgumentException invalid) { return "Choose a Fighter skill from 5E MANEUVER STUDENT."; }
            final String tool=toolName.toUpperCase(Locale.ROOT);
            if(!SKILLS.contains(skill) || !TOOLS.contains(tool)) return "Choose a Fighter skill and artisan tool from 5E MANEUVER STUDENT.";
            if(!read(mob,SKILL).isEmpty() || !read(mob,TOOL).isEmpty()) return "Student of War proficiencies are already chosen.";
            write(mob,SKILL,skill.name());
            write(mob,TOOL,tool);
            return "Student of War grants "+skill+" and "+tool+" tools proficiency.";
        }
    }

    public static boolean proficient(final MOB mob, final Skill skill)
    { return skill!=null && level(mob)>0 && skill.name().equals(read(mob,SKILL)); }

    public static boolean toolProficient(final MOB mob)
    { return level(mob)>0 && !read(mob,TOOL).isEmpty(); }

    public static String mode(final MOB mob, final String option, final String value)
    {
        if(option.equals("WILLING"))
        {
            state(mob).willing=value.equals("ON");
            return "Battle Master ally maneuvers: "+(state(mob).willing?"accepted.":"declined.");
        }
        final int level=level(mob);
        if(level==0) return status(mob);
        if(option.equals("DC"))
        {
            if(value.equals("DEX")) mob.addTattoo(DEX);
            else mob.delTattoo(DEX);
            return "Maneuvers use "+value+".";
        }
        if(level<15) return "Relentless requires Fighter level 15.";
        synchronized(mob) { state(mob).relentless=value.equals("ON"); }
        return "Relentless is "+(state(mob).relentless?"on.":"off.");
    }

    private static int ability(final MOB mob)
    { return mob.charStats().getStat(mob.findTattoo(DEX)==null?CharStats.STAT_STRENGTH:CharStats.STAT_DEXTERITY); }

    private static boolean canAct(final MOB mob)
    { return !Crownfall5eConditions.incapacitated(mob) && CMLib.flags().isAliveAwakeMobile(mob,true); }

    private static boolean ally(final MOB source, final MOB target)
    {
        return target!=null && target!=source && target.location()==source.location() && !target.amDead()
            && source.getGroupMembers(new HashSet<MOB>()).contains(target);
    }

    private static boolean willing(final MOB source, final MOB target)
    {
        if(!ally(source,target) || !canAct(target)) return false;
        final State state=STATES.get(target);
        return target.isMonster() && target.playerStats()==null || (state!=null && state.willing);
    }

    private static boolean perceives(final MOB source, final MOB target)
    { return CMLib.flags().canBeSeenBy(source,target) || CMLib.flags().canBeHeardSpeakingBy(source,target); }

    private static boolean within(final MOB a, final MOB b, final int steps)
    { return Crownfall5eSpellcasting.inSpellRange(a,b,steps); }

    private static BooleanSupplier boundary(final MOB source, final boolean throughNext)
    {
        final BooleanSupplier managed=Crownfall5eInitiative.masteryBoundary(source,throughNext);
        final long ends=Crownfall5eActiveFeatures.round()+(throughNext?2:1);
        return managed!=null?managed:()->Crownfall5eActiveFeatures.round()<ends;
    }

    private static void mark(final MOB target, final MOB source, final Maneuver type, final int value, final boolean throughNext)
    {
        final Mark mark=new Mark(source,type,value,boundary(source,throughNext));
        synchronized(MARKS)
        {
            final List<Mark> list=MARKS.computeIfAbsent(target,key->new ArrayList<>());
            list.removeIf(old->old.source.get()==null || !old.active.getAsBoolean() || (old.type==type && old.source.get()==source));
            list.add(mark);
        }
    }

    private static List<Mark> marks(final MOB mob)
    {
        synchronized(MARKS)
        {
            final List<Mark> list=MARKS.get(mob);
            if(list==null) return Collections.emptyList();
            list.removeIf(mark->mark.source.get()==null || !mark.active.getAsBoolean());
            if(list.isEmpty()) MARKS.remove(mob);
            return new ArrayList<>(list);
        }
    }

    static int armor(final MOB mob)
    {
        int bait=0, evasive=0;
        for(final Mark mark:marks(mob))
        {
            if(mark.type==Maneuver.BAIT_AND_SWITCH) bait=Math.max(bait,mark.value);
            if(mark.type==Maneuver.EVASIVE_FOOTWORK) evasive=Math.max(evasive,mark.value);
        }
        return bait+evasive;
    }

    public static String prepare(final MOB mob, final String name, final MOB target, final String option)
    {
        final Maneuver type=Maneuver.parse(name);
        final int level=level(mob);
        if(level==0) return status(mob);
        if(type==null) return "Choose a maneuver from 5E MANEUVER LIST.";
        synchronized(mob)
        {
            if(!known(mob).contains(type)) return "Learn "+type.label()+" before using it.";
            if(!available(mob,level)) return "You have no Superiority Dice remaining.";
            final Choice choice=new Choice(type,target,option);
            switch(type)
            {
            case AMBUSH: case COMMANDING_PRESENCE: case TACTICAL_ASSESSMENT:
                state(mob).check=choice; break;
            case PARRY: case RIPOSTE:
                state(mob).reaction=type; break;
            case RALLY: case BAIT_AND_SWITCH: case FEINTING_ATTACK: case EVASIVE_FOOTWORK: case LUNGING_ATTACK:
                return immediate(mob,choice);
            case MANEUVERING_ATTACK: case COMMANDERS_STRIKE:
                if(!willing(mob,target) || !perceives(mob,target)) return "Choose a willing companion who can see or hear you.";
                armAttack(mob,choice); break;
            case SWEEPING_ATTACK:
                if(target==null || !mob.mayIFight(target)) return "Choose a second enemy for Sweeping Attack.";
                armAttack(mob,choice); break;
            default: armAttack(mob,choice); break;
            }
            return type.label()+" readied.";
        }
    }

    private static void armAttack(final MOB mob, final Choice choice)
    {
        if(mob.findTattoo(LEGACY_READY)!=null)
        {
            if(read(mob,KNOWN).isEmpty()) saveKnown(mob,known(mob));
            mob.delTattoo(LEGACY_READY);
        }
        state(mob).attack=choice;
    }

    public static String cancelPrecision(final MOB mob)
    {
        synchronized(mob)
        {
            final State state=STATES.get(mob);
            if(state!=null) { state.attack=null; state.check=null; state.reaction=null; state.paid=null; }
            mob.delTattoo(LEGACY_READY);
        }
        return "Maneuver readiness cleared.";
    }

    private static String immediate(final MOB mob, final Choice choice)
    {
        final MOB target=choice.target.get();
        if(!canAct(mob)) return "You cannot use a maneuver while incapacitated.";
        if(choice.type==Maneuver.BAIT_AND_SWITCH)
        {
            if(!willing(mob,target) || !Crownfall5eMovement.switchPlaces(mob,target))
                return "Choose a willing adjacent companion with room and movement to switch.";
            final Hit hit=spend(mob,choice);
            if(hit==null) return "You have no Superiority Dice remaining.";
            mark(choice.option.equalsIgnoreCase("ALLY")?target:mob,mob,choice.type,hit.die,false);
            return "Bait and Switch grants +"+hit.die+" AC.";
        }
        if(choice.type==Maneuver.RALLY && (!ally(mob,target) || !within(mob,target,6) || !perceives(mob,target)))
            return "Choose an ally within 30 feet who can see or hear you.";
        if(choice.type==Maneuver.FEINTING_ATTACK && (!within(mob,target,1) || !mob.mayIFight(target)))
            return "Choose an enemy within 5 feet.";
        final boolean movement=choice.type==Maneuver.EVASIVE_FOOTWORK || choice.type==Maneuver.LUNGING_ATTACK;
        if(movement && !Crownfall5eInitiative.enrolled(mob)) return "Join initiative for this movement maneuver.";
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
            final Hit hit=spend(mob,choice);
            if(hit==null) return "You have no Superiority Dice remaining.";
            Crownfall5eClassSpell.spendBonus(mob,use);
            if(movement) Crownfall5eMovement.addAction(mob,choice.type==Maneuver.LUNGING_ATTACK);
            switch(choice.type)
            {
            case RALLY:
                final int hp=hit.die+level(mob)/2;
                Crownfall5eConditions.offerTemporary(target,hp);
                return "Rally offers "+hp+" temporary HP to "+target.name(mob)+".";
            case EVASIVE_FOOTWORK:
                mark(mob,mob,choice.type,hit.die,false);
                return "Evasive Footwork: Disengage and +"+hit.die+" AC.";
            default:
                state(mob).paid=new Paid(hit,turn(mob));
                return choice.type.label()+" ready this turn.";
            }
        }
    }

    public static String knowEnemy(final MOB mob, final MOB target, final boolean restore)
    {
        if(level(mob)<7) return "Know Your Enemy requires Battle Master level 7.";
        synchronized(mob)
        {
            if(restore)
            {
                if(mob.findTattoo(ENEMY)==null) return "Know Your Enemy is already available.";
                if(spend(mob,null)==null) return "You need a Superiority Die to restore Know Your Enemy.";
                mob.delTattoo(ENEMY);
                return "A Superiority Die restores Know Your Enemy.";
            }
            if(mob.findTattoo(ENEMY)!=null) return "Know Your Enemy is spent until a long rest or restoration.";
            if(!within(mob,target,6) || !CMLib.flags().canBeSeenBy(target,mob)) return "Choose a visible creature within 30 feet.";
            if(!canAct(mob)) return "You cannot use Know Your Enemy while incapacitated.";
            try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                Crownfall5eClassSpell.spendBonus(mob,use);
                mob.addTattoo(ENEMY);
                return target.name(mob)+": "+MUDFight.crownfallDefenses(target);
            }
        }
    }

    static void restoreOnRest(final MOB mob, final boolean longRest)
    {
        final int level=level(mob);
        if(level==0) return;
        synchronized(mob)
        {
            if(spent(mob,level)>0) setSpent(mob,0);
            cancelPrecision(mob);
            if(longRest) mob.delTattoo(ENEMY);
        }
    }

    public static int checkBonus(final MOB mob, final Skill skill, final boolean initiative)
    {
        final State state=STATES.get(mob);
        final Choice choice=state==null?null:state.check;
        if(choice==null || !canAct(mob)) return 0;
        final boolean applies=choice.type==Maneuver.AMBUSH && (initiative || skill==Skill.STEALTH)
            || choice.type==Maneuver.COMMANDING_PRESENCE && (skill==Skill.INTIMIDATION || skill==Skill.PERFORMANCE || skill==Skill.PERSUASION)
            || choice.type==Maneuver.TACTICAL_ASSESSMENT && (skill==Skill.HISTORY || skill==Skill.INVESTIGATION || skill==Skill.INSIGHT);
        if(!applies) return 0;
        synchronized(mob)
        {
            if(state.check!=choice) return 0;
            final Hit hit=spend(mob,choice);
            if(hit==null) return 0;
            state.check=null;
            mob.tell(choice.type.label()+" adds "+hit.die+" to the roll.");
            return hit.die;
        }
    }

    public static int consumePrecisionBonus(final MOB mob, final int attackTotal, final int targetAC)
    {
        if(!shouldSpendPrecision(attackTotal,targetAC)) return 0;
        if(!STATES.containsKey(mob) && mob.findTattoo(LEGACY_READY)==null) return 0;
        synchronized(mob)
        {
            final State state=state(mob);
            final Choice choice=state.attack;
            final boolean legacy=choice==null && mob.findTattoo(LEGACY_READY)!=null;
            if(!legacy && (choice==null || choice.type!=Maneuver.PRECISION_ATTACK)) return 0;
            final Hit hit=spend(mob,legacy?new Choice(Maneuver.PRECISION_ATTACK,null,""):choice);
            if(hit==null) return 0;
            state.attack=null;
            mob.delTattoo(LEGACY_READY);
            mob.tell("Precision Attack adds "+hit.die+" to your attack roll.");
            return hit.die;
        }
    }

    static void moved(final MOB mob)
    {
        final State state=STATES.get(mob);
        final Paid paid=state==null?null:state.paid;
        if(paid!=null && paid.hit.type==Maneuver.LUNGING_ATTACK && paid.turn==turn(mob)) paid.moved=true;
    }

    static Hit beforeAttack(final MOB mob, final MOB target, final boolean melee, final boolean attackAction)
    {
        final Strike strike=STRIKE.get();
        if(strike!=null && strike.message.source()==mob && strike.message.target()==target) return strike.hit;
        final State state=STATES.get(mob);
        if(state==null) return null;
        synchronized(mob)
        {
            final Paid paid=state.paid;
            if(paid==null) return null;
            if(paid.turn!=turn(mob)) { state.paid=null; return null; }
            if(paid.hit.type==Maneuver.FEINTING_ATTACK && paid.hit.choice.target.get()!=target) return null;
            if(paid.hit.type==Maneuver.LUNGING_ATTACK && (!paid.moved || !melee || !attackAction))
            {
                paid.moved=false;
                return null;
            }
            state.paid=null;
            return paid.hit;
        }
    }

    static boolean startSpellAttack(final MOB source, final MOB target, final boolean melee)
    {
        final Hit paid=beforeAttack(source,target,melee,false);
        SPELL_ATTACK.set(new SpellAttack(source,target,paid,melee));
        return paid!=null && paid.type==Maneuver.FEINTING_ATTACK;
    }

    private static SpellAttack spellAttack(final MOB source, final MOB target)
    {
        final SpellAttack attack=SPELL_ATTACK.get();
        return attack!=null && attack.source.get()==source && attack.target.get()==target?attack:null;
    }

    static int spellPrecision(final MOB source, final MOB target, final int natural, final int total, final int ac)
    {
        final SpellAttack attack=spellAttack(source,target);
        if(natural<=1 || natural==20 || (attack!=null && (attack.paid!=null || attack.precision))) return 0;
        final int precision=consumePrecisionBonus(source,total,ac);
        if(attack!=null) attack.precision=precision!=0;
        return precision;
    }

    static SpellAttack takeSpellAttack(final MOB source, final MOB target)
    {
        final SpellAttack attack=spellAttack(source,target);
        if(attack!=null) SPELL_ATTACK.remove();
        return attack;
    }

    static void missedSpellAttack(final MOB source, final MOB target)
    {
        final SpellAttack attack=takeSpellAttack(source,target);
        if(attack!=null && attack.melee) riposte(target,source);
    }

    static boolean attackAdvantage(final MOB attacker, final MOB target)
    {
        for(final Mark mark:marks(target))
        {
            if(mark.type!=Maneuver.DISTRACTING_STRIKE || mark.source.get()==attacker) continue;
            synchronized(MARKS)
            {
                final List<Mark> list=MARKS.get(target);
                if(list!=null && list.remove(mark)) return true;
            }
        }
        return false;
    }

    static boolean goaded(final MOB attacker, final MOB target)
    {
        for(final Mark mark:marks(attacker))
            if(mark.type==Maneuver.GOADING_ATTACK && mark.source.get()!=target) return true;
        return false;
    }

    static Hit onHit(final MOB mob, final MOB target, final Weapon weapon, final boolean melee, final int natural, final int total)
    {
        final State state=STATES.get(mob);
        if(state==null) return null;
        synchronized(mob)
        {
            final Choice choice=state.attack;
            if(choice==null) return null;
            switch(choice.type)
            {
            case DISARMING_ATTACK: case DISTRACTING_STRIKE: case GOADING_ATTACK: case MENACING_ATTACK:
                break;
            case MANEUVERING_ATTACK:
                if(!willing(mob,choice.target.get()) || !perceives(mob,choice.target.get())) return null;
                break;
            case PUSHING_ATTACK: case TRIP_ATTACK:
                if(weapon==null) return null;
                break;
            case SWEEPING_ATTACK:
                final MOB other=choice.target.get();
                if(weapon==null || !melee || other==target || !within(target,other,1)
                    || !within(mob,other,Crownfall5eMovement.reach(mob,weapon)) || !mob.mayIFight(other)
                    || natural==1 || (natural!=20 && total<Crownfall5eCombat.armorClass(other))) return null;
                break;
            default: return null;
            }
            final Hit hit=spend(mob,choice);
            if(hit!=null) state.attack=null;
            return hit;
        }
    }

    static void delivered(final MOB source, final MOB target, final Weapon weapon, final Hit hit)
    {
        if(hit==null || source.location()==null) return;
        final Choice choice=hit.choice;
        if(hit.type==Maneuver.SWEEPING_ATTACK)
        {
            final MOB other=choice.target.get();
            if(within(source,other,Crownfall5eMovement.reach(source,weapon)))
                CMLib.combat().postDamage(source,other,null,hit.die,CMMsg.MASK_MALICIOUS|CMMsg.TYP_JUSTICE,
                    weapon.weaponDamageType(),"<S-NAME> <DAMAGE> <T-NAMESELF> with Sweeping Attack.");
            return;
        }
        if(hit.type==Maneuver.MANEUVERING_ATTACK)
        {
            final MOB ally=choice.target.get();
            if(willing(source,ally) && perceives(source,ally))
                try(final Use use=Crownfall5eInitiative.reserve(ally,Cost.REACTION,false))
                {
                    final State state=state(ally);
                    if(reactionReady(ally,state,use) && Crownfall5eMovement.maneuverShift(ally,target)>0)
                    {
                        state.reactionTurn=turn(ally);
                        use.spend();
                    }
                }
            return;
        }
        if(target.amDead() || target.amDestroyed() || target.location()!=source.location()) return;
        final int dc=dc(level(source),ability(source));
        switch(hit.type)
        {
        case DISARMING_ATTACK:
            final Item held=choice.option.isEmpty()?(target.fetchWieldedItem()==null?target.fetchHeldItem():target.fetchWieldedItem())
                :target.findItem(choice.option);
            if(held!=null && (held==target.fetchWieldedItem() || held==target.fetchHeldItem()) && !Crownfall5eWarBond.preventsDisarm(target,held) && fails(target,SavingThrow.STRENGTH,dc,false))
                CMLib.commands().postDrop(target,held,false,false,false);
            break;
        case DISTRACTING_STRIKE: mark(target,source,hit.type,0,false); break;
        case GOADING_ATTACK:
            if(fails(target,SavingThrow.WISDOM,dc,false)) mark(target,source,hit.type,0,true);
            break;
        case MENACING_ATTACK:
            if(!Crownfall5eBerserker2024.immuneToFear(target) && fails(target,SavingThrow.WISDOM,dc,true))
                Crownfall5eBerserker2024.maneuverFear(source,target,boundary(source,true));
            break;
        case PUSHING_ATTACK:
            if(Crownfall5eMobMovementMastery2024.sizeEligible(target) && fails(target,SavingThrow.STRENGTH,dc,false))
                Crownfall5eMobMovementMastery2024.battleMasterPush(source,target);
            break;
        case TRIP_ATTACK:
            if(Crownfall5eMobMovementMastery2024.sizeEligible(target) && fails(target,SavingThrow.STRENGTH,dc,false))
                Crownfall5eMobTopple2024.fall(source,target,weapon,"<S-NAME> knock(s) <T-NAMESELF> prone with Trip Attack.");
            break;
        default: break;
        }
    }

    private static boolean fails(final MOB target, final SavingThrow save, final int dc, final boolean fear)
    { return Crownfall5eSpellcasting.rollSpellSave(target,save,dc,fear)<dc; }

    private static boolean reactionReady(final MOB mob, final State state, final Use use)
    { return use!=null && (use.managed() || state.reactionTurn!=turn(mob)); }

    static int parry(final MOB defender, final int damage)
    {
        final State state=STATES.get(defender);
        if(damage<=0 || state==null || state.reaction!=Maneuver.PARRY || !canAct(defender)) return damage;
        try(final Use use=Crownfall5eInitiative.reserve(defender,Cost.REACTION,false))
        {
            synchronized(defender)
            {
                if(!reactionReady(defender,state,use)) return damage;
                final Hit hit=spend(defender,new Choice(Maneuver.PARRY,null,""));
                if(hit==null) return damage;
                state.reactionTurn=turn(defender);
                use.spend();
                final int reduction=Math.min(damage,Math.max(0,hit.die+Crownfall5eCombat.abilityModifier(ability(defender))));
                defender.tell("Parry prevents "+reduction+" damage.");
                return damage-reduction;
            }
        }
    }

    static void riposte(final MOB defender, final MOB attacker)
    {
        final State state=STATES.get(defender);
        if(state!=null && state.reaction==Maneuver.RIPOSTE)
            extraStrike(defender,defender,attacker,new Choice(Maneuver.RIPOSTE,null,""));
    }

    static boolean commanded(final MOB source, final MOB target)
    {
        final State state=STATES.get(source);
        final Choice choice=state==null?null:state.attack;
        final MOB ally=choice==null?null:choice.target.get();
        if(choice==null || choice.type!=Maneuver.COMMANDERS_STRIKE || !willing(source,ally) || !perceives(source,ally)) return false;
        if(!extraStrike(source,ally,target,choice)) return false;
        if(state.attack==choice) state.attack=null;
        return true;
    }

    private static boolean extraStrike(final MOB payer, final MOB actor, final MOB target, final Choice choice)
    {
        if(!canAct(actor) || !actor.mayPhysicallyAttack(target) || actor.location()!=target.location()) return false;
        final Item wielded=actor.fetchWieldedItem();
        final Weapon weapon=wielded instanceof Weapon && (choice.type!=Maneuver.RIPOSTE || Crownfall5eMovement.melee(wielded))
            ?(Weapon)wielded:actor.getNaturalWeapon();
        if(weapon==null || !within(actor,target,Crownfall5eMovement.melee(weapon)?Crownfall5eMovement.reach(actor,weapon):weapon.maxRange())) return false;
        final State state=state(actor);
        final Room room=actor.location();
        if(room==null) return false;
        try(final Use use=Crownfall5eInitiative.reserve(actor,Cost.REACTION,false))
        {
            if(!reactionReady(actor,state,use)) return false;
            final CMMsg msg=CMClass.getMsg(actor,target,weapon,CMMsg.MSG_WEAPONATTACK,null);
            final Strike previous=STRIKE.get(), strike=new Strike(msg);
            STRIKE.set(strike);
            try
            {
                if(!room.okMessage(actor,msg) || msg.target()!=target || msg.targetMinor()!=CMMsg.TYP_WEAPONATTACK
                    || actor.location()!=room || target.location()!=room) return false;
                strike.hit=spend(payer,choice);
                if(strike.hit==null) return false;
                state.reactionTurn=turn(actor);
                use.spend();
                payer.tell(choice.type.label()+": "+actor.name(payer)+" makes a reaction attack.");
                room.send(actor,msg);
                return true;
            }
            finally
            {
                if(previous==null) STRIKE.remove();
                else STRIKE.set(previous);
            }
        }
    }

    static boolean reactionStrike(final MOB source, final MOB target)
    {
        final Strike strike=STRIKE.get();
        return strike!=null && strike.message.source()==source && strike.message.target()==target;
    }
}
