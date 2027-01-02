package com.planet_ink.coffee_mud.Libraries;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eFeatures.RestType;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;
import com.planet_ink.coffee_mud.core.interfaces.CMObject;

/** The active or suspended rest is saved alongside spell slots and class resources. */
public final class Crownfall5eRest
{
    private static final String PREFIX="CROWNFALL5E_REST_V1:";
    private static final String COOLDOWN="CROWNFALL5E_NEXT_LONG_REST:";
    private static final String DICE_USED="CROWNFALL5E_HIT_DICE_USED:";

    static final class Choices
    {
        final List<String> swaps, recovery, cantrip, mastery;

        Choices(final List<String> swaps, final List<String> recovery,
                       final List<String> cantrip, final List<String> mastery)
        {
            this.swaps=immutable(swaps);
            this.recovery=immutable(recovery);
            this.cantrip=immutable(cantrip);
            this.mastery=immutable(mastery);
        }

        private static List<String> immutable(final List<String> values)
        {
            return Collections.unmodifiableList(new java.util.ArrayList<>(values));
        }

        static Choices swaps(final List<String> swaps)
        {
            final List<String> none=Collections.emptyList();
            return new Choices(swaps,none,none,none);
        }

        String encode()
        {
            final String base=String.join(",",swaps);
            if(recovery.isEmpty() && cantrip.isEmpty() && mastery.isEmpty()) return base;
            return String.join("/",base,String.join(",",recovery),String.join(",",cantrip),String.join(",",mastery));
        }

        static Choices decode(final String value)
        {
            final String[] groups=value.split("/",-1);
            if(groups.length==1) return swaps(tokens(value));
            if(groups.length!=4) throw new IllegalArgumentException("Invalid rest choices.");
            return new Choices(tokens(groups[0]),tokens(groups[1]),tokens(groups[2]),tokens(groups[3]));
        }

        private static List<String> tokens(final String csv)
        {
            return csv.isEmpty()?Collections.<String>emptyList():Arrays.asList(csv.split(",",-1));
        }
    }

    static final class Plan
    {
        final RestType type;
        final boolean paused;
        final long due, shortAt;
        final int credit, dice;
        final List<String> swaps;
        final Choices choices;
        final String room;

        Plan(final RestType type, final boolean paused, final long due, final long shortAt,
             final int credit, final int dice, final List<String> swaps, final String room)
        {
            this(type,paused,due,shortAt,credit,dice,Choices.swaps(swaps),room);
        }

        Plan(final RestType type, final boolean paused, final long due, final long shortAt,
             final int credit, final int dice, final Choices choices, final String room)
        {
            this.type=type;
            this.paused=paused;
            this.due=due;
            this.shortAt=shortAt;
            this.credit=credit;
            this.dice=dice;
            this.choices=choices;
            this.swaps=choices.swaps;
            this.room=room;
        }

        Plan interrupt(final long now, final long hour)
        {
            return new Plan(type,true,Math.max(0,due-now)+hour,Math.max(0,shortAt-now),
                credit==0 && now>=shortAt?1:credit,dice,choices,room);
        }

        Plan resume(final long now, final String roomID)
        {
            return new Plan(type,false,now+due,now+shortAt,credit,dice,choices,roomID);
        }

        Plan credited()
        {
            return new Plan(type,paused,due,shortAt,2,dice,choices,room);
        }

        String encode()
        {
            return type+":"+(paused?1:0)+":"+due+":"+shortAt+":"+credit+":"+dice+":"+choices.encode()+":"+room;
        }

        static Plan decode(final String data)
        {
            final String[] parts=data.split(":",8);
            if(parts.length!=8) return null;
            try
            {
                final RestType type=RestType.valueOf(parts[0]);
                final long due=Long.parseLong(parts[2]), shortAt=Long.parseLong(parts[3]);
                final int credit=Integer.parseInt(parts[4]), dice=Integer.parseInt(parts[5]);
                if(due<=0 || shortAt<0 || credit<0 || credit>2 || dice<0 || parts[7].isEmpty()) return null;
                return new Plan(type,"1".equals(parts[1]),due,shortAt,credit,dice,
                    Choices.decode(parts[6]),parts[7]);
            }
            catch(final IllegalArgumentException badData) { return null; }
        }
    }

    private Crownfall5eRest() {}

    private static long hour() { return Math.max(1000L,CMProps.getMillisPerMudHour()); }

    private static String room(final Room room)
    {
        return room==null?"":CMLib.map().getExtendedRoomID(room);
    }

    private static String saved(final MOB mob, final String prefix)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,prefix);
        return tag==null?"":tag.getTattooName().substring(prefix.length());
    }

    private static void write(final MOB mob, final String prefix, final String value)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,prefix);
        if(tag!=null && !mob.delTattoo(tag.getTattooName())) throw new IllegalStateException("Could not update rest metadata.");
        if(value!=null) mob.addTattoo(prefix+value);
    }

    private static long number(final MOB mob, final String prefix)
    {
        try { return Math.max(0,Long.parseLong(saved(mob,prefix))); }
        catch(final NumberFormatException ignored) { return 0; }
    }

    private static void save(final MOB mob)
    {
        Crownfall5eConditions.checkpoint(mob,false);
    }

    public static boolean isResting(final MOB mob)
    {
        final Plan plan=Plan.decode(saved(mob,PREFIX));
        return plan!=null && !plan.paused;
    }

    static void spendHealingDie(final MOB mob)
    {
        synchronized(mob)
        {
            final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
            final int available=availableDice(mob,record.level);
            if(available==0 || mob.curState().getHitPoints()>=mob.maxState().getHitPoints()) return;
            final int constitution=Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_CONSTITUTION));
            final int amount=Math.max(1,CMLib.dice().roll(1,record.characterClass.hitDie,constitution));
            write(mob,DICE_USED,Integer.toString(record.level-available+1));
            Crownfall5eConditions.heal(mob,amount);
            mob.tell("Lifedrinker spends a Hit Point Die to heal you.");
        }
    }

    private static boolean restingAllowed(final MOB mob)
    {
        return mob.playerStats()!=null && !mob.amDead() && !mob.amDestroyed() && mob.curState().getHitPoints()>0
            && !mob.isInCombat() && !Crownfall5eInitiative.enrolled(mob) && !Crownfall5eConcentration.isCastingRitual(mob);
    }

    public static String start(final MOB mob, final RestType type, final int dice, final List<String> swaps)
    {
        return start(mob,type,dice,Choices.swaps(swaps));
    }

    public static String start(final MOB mob, final RestType type, final int dice, final List<String> swaps,
                               final List<String> recovery, final List<String> cantrip, final List<String> mastery)
    {
        return start(mob,type,dice,new Choices(swaps,recovery,cantrip,mastery));
    }

    private static String start(final MOB mob, final RestType type, final int dice, final Choices choices)
    {
        synchronized(mob)
        {
            if(Plan.decode(saved(mob,PREFIX))!=null) return "A rest is already recorded. Use 5E REST STATUS, RESUME, or CANCEL.";
            final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
            if(record.characterClass==null) return "Choose your Crownfall class before resting.";
            if(!restingAllowed(mob)) return "You need to be conscious, out of combat, and free to rest.";
            final String location=room(mob.location());
            if(location.isEmpty() || location.contains(";") || location.contains("<") || location.contains("&"))
                return "Find a permanent room before resting.";
            final long now=System.currentTimeMillis();
            if(type==RestType.LONG && now<number(mob,COOLDOWN))
                return "You can start another long rest in "+seconds(number(mob,COOLDOWN)-now)+".";
            if(dice<0 || dice>availableDice(mob,record.level) || (dice>0 && type!=RestType.SHORT))
                return "Choose a short rest and a number within your available Hit Point Dice.";
            if(!choices.swaps.isEmpty())
                Crownfall5eRestSpellSwaps.validate(mob,record.characterClass.name(),record.level,type,choices.swaps);
            if(!choices.recovery.isEmpty())
            {
                if(type!=RestType.SHORT) throw new IllegalArgumentException("Arcane Recovery requires a short rest.");
                Crownfall5eWizard2024.validateRecovery(mob,record.characterClass,record.level,choices.recovery);
            }
            if(!choices.cantrip.isEmpty())
                Crownfall5eWizardSpellbook.validateCantripSwap(mob,record.characterClass,record.level,type,choices.cantrip);
            if(!choices.mastery.isEmpty())
            {
                if(type!=RestType.LONG || record.characterClass!=Crownfall5eCombat.CoreClass.WIZARD)
                    throw new IllegalArgumentException("Spell Mastery replacement requires a Wizard's long rest.");
                Crownfall5eWizardCapstones.validateSwap(mob,record.level,choices.mastery);
                for(final String id:choices.swaps)
                    if(id.equalsIgnoreCase(choices.mastery.get(1)))
                        throw new IllegalArgumentException("Choose separate spells for prepared and mastery replacements.");
            }
            final long hour=hour();
            final Plan plan=new Plan(type,false,now+(type==RestType.SHORT?hour:8*hour),now+hour,0,dice,choices,location);
            Crownfall5eWarlock2024.interrupt(mob);
            Crownfall5eWizardTranscription.interrupt(mob);
            Crownfall5eDiviner2024.startRest(mob);
            write(mob,PREFIX,plan.encode());
            save(mob);
            return "You begin a "+label(type)+" rest. "+seconds(plan.due-now)+" remaining.";
        }
    }

    public static String control(final MOB mob, final String request)
    {
        synchronized(mob)
        {
            final Plan plan=Plan.decode(saved(mob,PREFIX));
            final long now=System.currentTimeMillis();
            if(request.equals("STATUS"))
            {
                final String current=plan==null?"You have no rest in progress."
                    : (plan.paused?"Long rest paused. ":"Your "+label(plan.type)+" rest is in progress. ")
                        +seconds(plan.paused?plan.due:plan.due-now)+" remaining.";
                final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
                return current+" Hit Point Dice: "+availableDice(mob,record.level)+"/"+record.level+".";
            }
            if(plan==null) return "You have no rest in progress.";
            if(request.equals("CANCEL"))
            {
                write(mob,PREFIX,null);
                save(mob);
                return "You cancel your rest.";
            }
            if(!plan.paused) return "Your rest is already in progress.";
            if(!restingAllowed(mob)) return "You need to be conscious, out of combat, and free to rest.";
            final String room=room(mob.location());
            if(room.isEmpty() || room.contains(";") || room.contains("<") || room.contains("&"))
                return "Find a permanent room before resting.";
            Crownfall5eDiviner2024.startRest(mob);
            write(mob,PREFIX,plan.resume(now,room).encode());
            save(mob);
            return "You resume your long rest. "+seconds(plan.due)+" remaining.";
        }
    }

    private static String seconds(final long millis)
    {
        return Math.max(0,(millis+999)/1000)+" seconds";
    }

    private static String label(final RestType type) { return type.name().toLowerCase(Locale.ROOT); }

    public static void interrupt(final MOB mob, final String reason)
    {
        if(mob==null || mob.playerStats()==null) return;
        synchronized(mob)
        {
            final Plan plan=Plan.decode(saved(mob,PREFIX));
            if(plan==null || plan.paused) return;
            if(plan.type==RestType.SHORT)
            {
                write(mob,PREFIX,null);
                mob.tell("Your short rest is interrupted by "+reason+".");
            }
            else
            {
                write(mob,PREFIX,plan.interrupt(System.currentTimeMillis(),hour()).encode());
                mob.tell("Your long rest is interrupted by "+reason+". Use 5E REST RESUME when safe.");
            }
        }
    }

    public static void moved(final MOB mob, final Room from, final Room to)
    {
        if(mob.playerStats()!=null && mob.session()!=null && from!=null && to!=null && from!=to)
            interrupt(mob,"leaving the room");
    }

    static void combat(final MOB mob) { interrupt(mob,"combat"); }

    public static void cast(final MOB mob, final CMObject tool)
    {
        final Crownfall5eSpellCatalog.Spell spell=tool==null?null:Crownfall5eSpellCatalog.find(tool.ID());
        if(spell==null || spell.level>0) interrupt(mob,"casting a spell");
    }

    static void death(final MOB mob)
    {
        Crownfall5eDruid2024.leaveWorld(mob);
        Crownfall5eSorcerer2024.endInnate(mob);
        if(mob.playerStats()==null) return;
        synchronized(mob) { write(mob,PREFIX,null); }
    }

    public static void tick(final MOB mob)
    {
        if(mob.playerStats()==null || mob.session()==null || mob.session().isStopped() || mob.amDead() || mob.location()==null
        || Crownfall5eConditions.awaitingLoginRestore(mob)) return;
        synchronized(mob)
        {
            Plan plan=Plan.decode(saved(mob,PREFIX));
            if(plan==null) return;
            if(!plan.paused && (!restingAllowed(mob) || !plan.room.equalsIgnoreCase(room(mob.location()))))
            {
                interrupt(mob,"leaving the resting place or entering combat");
                plan=Plan.decode(saved(mob,PREFIX));
                if(plan==null) return;
            }
            if(Crownfall5eActiveFeatures.timing(mob).slotCastPending() || mob.curState().getHitPoints()<=0) return;
            if(plan.credit==1)
            {
                recover(mob,RestType.SHORT,0,Choices.swaps(Collections.<String>emptyList()));
                plan=plan.credited();
                write(mob,PREFIX,plan.encode());
                save(mob);
            }
            if(plan.paused || System.currentTimeMillis()<plan.due) return;
            recover(mob,plan.type,plan.dice,plan.choices);
            write(mob,PREFIX,null);
            if(plan.type==RestType.LONG) write(mob,COOLDOWN,Long.toString(System.currentTimeMillis()+16*hour()));
            save(mob);
        }
    }

    private static int availableDice(final MOB mob, final int level)
    {
        return level-(int)Math.min(level,number(mob,DICE_USED));
    }

    private static void healWithDice(final MOB mob, final Crownfall5eCharacterData.Record record, final int wanted)
    {
        final int available=availableDice(mob,record.level);
        final int modifier=Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_CONSTITUTION));
        int used=0, healed=0;
        while(used<Math.min(available,wanted) && mob.curState().getHitPoints()<mob.maxState().getHitPoints())
        {
            final int before=mob.curState().getHitPoints();
            Crownfall5eConditions.heal(mob,Math.max(1,CMLib.dice().roll(1,record.characterClass.hitDie,modifier)));
            healed+=mob.curState().getHitPoints()-before;
            used++;
        }
        if(used>0)
        {
            write(mob,DICE_USED,Integer.toString(record.level-available+used));
            mob.tell("You spend "+used+" Hit Point Dice and recover "+healed+" HP.");
        }
    }

    private static void recover(final MOB mob, final RestType type, final int dice, final Choices choices)
    {
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        if(r.characterClass==null) return;
        int spellsSwapped=0;
        if(!choices.swaps.isEmpty())
        {
            try { spellsSwapped=Crownfall5eRestSpellSwaps.apply(mob,r.characterClass.name(),r.level,type,choices.swaps); }
            catch(final IllegalArgumentException | IllegalStateException invalid)
            { mob.tell("Your queued spell swaps were skipped. "+invalid.getMessage()); }
        }
        // Existing class and spell recovery ledgers are shared by timed and partial rests.
        final String className=r.characterClass.name();
        if(r.characterClass==Crownfall5eCombat.CoreClass.MONK)
            Crownfall5eMonkFocus2024.rest(mob,type==RestType.LONG);
        else
            Crownfall5eFeatureData.rest(mob,className,r.level,mob.charStats().getStat(CharStats.STAT_CHARISMA),type);
        final Crownfall5eResources2024.Rest ledgerRest=type==RestType.SHORT?Crownfall5eResources2024.Rest.SHORT:Crownfall5eResources2024.Rest.LONG;
        if(r.characterClass==Crownfall5eCombat.CoreClass.BARBARIAN)
        {
            Crownfall5eResourceLedger2024.rest(mob,"Barbarian","Rage",r.level,ledgerRest);
            Crownfall5eBarbarian2024.rest(mob,type==RestType.LONG);
            Crownfall5eBerserker2024.rest(mob,type==RestType.LONG);
            Crownfall5eWildHeart2024.rest(mob,type==RestType.LONG);
            Crownfall5eZealot2024.rest(mob,type==RestType.LONG);
        }
        if(r.characterClass==Crownfall5eCombat.CoreClass.FIGHTER)
            Crownfall5eResourceLedger2024.rest(mob,"Fighter","Second Wind",r.level,ledgerRest);
        if(r.characterClass==Crownfall5eCombat.CoreClass.PALADIN)
            Crownfall5ePaladin2024.rest(mob,r.level,ledgerRest);
        if(r.characterClass==Crownfall5eCombat.CoreClass.RANGER)
            Crownfall5eRanger2024.rest(mob,r.level,ledgerRest);
        Crownfall5eActiveFeatures.clearRage(mob);
        Crownfall5eBattleMaster.restoreOnRest(mob,type==RestType.LONG);
        Crownfall5ePsiWarrior2024.rest(mob,type==RestType.LONG);
        Crownfall5eThiefItems.rest(mob);
        Crownfall5eStrokeOfLuck.restoreOnRest(mob);
        Crownfall5eWizardCapstones.restoreOnRest(mob);
        Crownfall5eDiviner2024.rest(mob,type==RestType.LONG);
        Crownfall5eIllusionist2024.rest(mob,type==RestType.LONG);
        Crownfall5eFiend2024.rest(mob,type==RestType.LONG);
        Crownfall5eArchfey2024.rest(mob,type==RestType.LONG);
        Crownfall5eGreatOldOne2024.rest(mob);
        if(type==RestType.SHORT)
        {
            Crownfall5eSpellSlots.restoreShortRest(mob,className,r.level);
            if(!choices.recovery.isEmpty())
            {
                try
                {
                    Crownfall5eWizard2024.recover(mob,r.characterClass,r.level,choices.recovery);
                    mob.tell("Arcane Recovery restored spell slots of levels "+String.join(", ",choices.recovery)+".");
                }
                catch(final IllegalArgumentException | IllegalStateException invalid)
                { mob.tell("Arcane Recovery was skipped. "+invalid.getMessage()); }
            }
            final int sorcery=Crownfall5eSorcerousRestoration.onShortRest(mob);
            if(sorcery>0) mob.tell("Sorcerous Restoration returns "+sorcery+" Sorcery Point(s).");
            healWithDice(mob,r,dice);
        }
        else
        {
            if(r.characterClass==Crownfall5eCombat.CoreClass.DRUID) Crownfall5eDruid2024.onLongRest(mob,r.level);
            if(r.characterClass==Crownfall5eCombat.CoreClass.SORCERER) Crownfall5eSorcerer2024.onLongRest(mob,r.level);
            if(r.characterClass==Crownfall5eCombat.CoreClass.WARLOCK) Crownfall5eWarlock2024.onLongRest(mob,r.level);
            Crownfall5eMobMastery2024.onLongRest(mob);
            Crownfall5eMonkFeatures.clearTemporaryEffects(mob);
            Crownfall5eSpellSlots.restoreLongRest(mob);
            Crownfall5eSpellThief.onLongRest(mob);
            if(r.characterClass==Crownfall5eCombat.CoreClass.WIZARD)
            {
                Crownfall5eWizard2024.onLongRest(mob,r.level);
                Crownfall5eEvoker2024.onLongRest(mob);
                Crownfall5eAbjurer2024.onLongRest(mob);
            }
            if(!choices.cantrip.isEmpty())
            {
                try { mob.tell(Crownfall5eWizardSpellbook.swapCantrip(mob,r.characterClass,r.level,choices.cantrip)); }
                catch(final IllegalArgumentException invalid) { mob.tell("Your cantrip swap was skipped. "+invalid.getMessage()); }
            }
            if(!choices.mastery.isEmpty() && r.characterClass==Crownfall5eCombat.CoreClass.WIZARD)
            {
                try { mob.tell(Crownfall5eWizardCapstones.swap(mob,r.level,choices.mastery)); }
                catch(final IllegalArgumentException invalid) { mob.tell("Your mastery swap was skipped. "+invalid.getMessage()); }
            }
            Crownfall5eConditions.longRest(mob);
            Crownfall5eWarlockSpells.clearArmor(mob);
            Crownfall5eMysticArcanum.restoreLongRest(mob);
            Crownfall5eDivineIntervention.onLongRest(mob);
            Crownfall5eConditions.heal(mob,mob.maxState().getHitPoints()-mob.curState().getHitPoints());
            write(mob,DICE_USED,null);
        }
        if(r.characterClass==Crownfall5eCombat.CoreClass.WARLOCK)
        {
            Crownfall5eInvocations.completeTome(mob);
            Crownfall5eCelestial2024.rest(mob,ledgerRest);
        }
        mob.tell("Your "+label(type)+" rest recovery is complete.");
        if(spellsSwapped>0) mob.tell("Prepared spell replacements applied: "+spellsSwapped+".");
    }
}
