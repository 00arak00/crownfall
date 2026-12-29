package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;

/** Persistent Eldritch Invocation choices and the mapped slot-free casts they grant. */
public final class Crownfall5eInvocations
{
    static final String BLAST="Spell_CrownfallEldritchBlast";
    private static final String CHOICE="CROWNFALL2024_INVOCATION:";
    private static final String REPLACED="CROWNFALL2024_INVOCATIONS_REPLACED:";
    private static final String TOME="CROWNFALL2024_TOME:";
    private static final String QUEUE="CROWNFALL2024_TOME_PENDING:";

    enum Option
    {
        AGONIZING_BLAST(2,true), ARMOR_OF_SHADOWS(1,"Spell_MageArmor",true),
        ASCENDANT_STEP(5,"Spell_Levitate",true), DEVILS_SIGHT(2),
        ELDRITCH_MIND(1), ELDRITCH_SPEAR(2,true), FIENDISH_VIGOR(2),
        PACT_OF_THE_BLADE(1), PACT_OF_THE_CHAIN(1,"Spell_FindFamiliar",false), PACT_OF_THE_TOME(1),
        ELDRITCH_SMITE(5,PACT_OF_THE_BLADE), THIRSTING_BLADE(5,PACT_OF_THE_BLADE),
        DEVOURING_BLADE(12,THIRSTING_BLADE), LIFEDRINKER(9,PACT_OF_THE_BLADE),
        GIFT_OF_THE_DEPTHS(5,"Spell_WaterBreathing",false), MASK_OF_MANY_FACES(2,"Spell_DisguiseSelf",false),
        MISTY_VISIONS(2,"Spell_LesserImage",false), ONE_WITH_SHADOWS(5,"Spell_Invisibility",true),
        REPELLING_BLAST(2,true), WHISPERS_OF_THE_GRAVE(7,"Prayer_SpeakWithDead",false), WITCH_SIGHT(15);

        final int level;
        final String spell;
        final boolean self;
        final boolean cantrip;
        final Option prerequisite;

        Option(final int level) { this(level,null,false,false,null); }
        Option(final int level, final boolean cantrip) { this(level,null,false,cantrip,null); }
        Option(final int level, final Option prerequisite) { this(level,null,false,false,prerequisite); }
        Option(final int level, final String spell, final boolean self) { this(level,spell,self,false,null); }

        Option(final int level, final String spell, final boolean self, final boolean cantrip, final Option prerequisite)
        {
            this.level=level;
            this.spell=spell;
            this.self=self;
            this.cantrip=cantrip;
            this.prerequisite=prerequisite;
        }
    }

    private Crownfall5eInvocations() {}

    static int capacity(final int level)
    {
        if(level<1 || level>20) return 0;
        if(level>=18) return 10;
        if(level>=15) return 9;
        if(level>=12) return 8;
        if(level>=9) return 7;
        if(level>=7) return 6;
        if(level>=5) return 5;
        return level>=2 ? 3 : 1;
    }

    private static String choice(final String input)
    {
        final String[] parts=input.trim().split(":",2);
        final Option option=Option.valueOf(parts[0].replace(' ','_').replace("'","").toUpperCase(Locale.ROOT));
        if(option.cantrip)
        {
            if(parts.length==1 || parts[1].equalsIgnoreCase(BLAST)) return option.name()+":"+BLAST;
            throw new IllegalArgumentException("Choose a mapped eligible Warlock cantrip. Eldritch Blast is supported.");
        }
        if(parts.length!=1) throw new IllegalArgumentException("This invocation takes no spell choice.");
        return option.name();
    }

    private static Option option(final String key)
    {
        return Option.valueOf(key.split(":",2)[0]);
    }

    private static Map<String,Tattoo> selections(final MOB mob)
    {
        final Map<String,Tattoo> result=new LinkedHashMap<>();
        for(final java.util.Enumeration<Tattoo> e=mob.tattoos();e.hasMoreElements();)
        {
            final Tattoo tattoo=e.nextElement();
            final String name=tattoo.getTattooName();
            if(!name.regionMatches(true,0,CHOICE,0,CHOICE.length())) continue;
            try { result.put(choice(name.substring(CHOICE.length())),tattoo); }
            catch(final IllegalArgumentException ignored) { }
        }
        return result;
    }

    private static boolean eligible(final MOB mob, final int level, final String key, final Set<String> options)
    {
        final Option option=option(key);
        return level>=option.level && (option.prerequisite==null
            || (options.contains(option.prerequisite.name()) && eligible(mob,level,option.prerequisite.name(),options)))
            && (!option.cantrip || Crownfall5eKnownSpells.knows(mob,BLAST) || tomeGrants(mob,BLAST,options));
    }

    static boolean has(final MOB mob, final Option option)
    {
        final String key=option.cantrip?option.name()+":"+BLAST:option.name();
        if(mob==null || mob.findTattoo(CHOICE+key)==null) return false;
        final int level=Crownfall5eWarlock2024.level(mob);
        if(level<option.level) return false;
        return eligible(mob,level,key,selections(mob).keySet());
    }

    static boolean protectsCantrip(final MOB mob, final String id)
    {
        return BLAST.equalsIgnoreCase(id) && (has(mob,Option.AGONIZING_BLAST) || has(mob,Option.ELDRITCH_SPEAR) || has(mob,Option.REPELLING_BLAST));
    }

    public static String status(final MOB mob, final int level)
    {
        final Set<String> selected=selections(mob).keySet();
        final List<String> choices=new ArrayList<>();
        for(final Option option : Option.values()) choices.add(option.name()+" ("+option.level+")");
        return "Eldritch Invocations "+selected.size()+"/"+capacity(level)+": "+selected
            +".\nAvailable adapters (minimum Warlock level): "+String.join(", ",choices)+".";
    }

    public static String select(final MOB mob, final String previous, final String next)
    {
        synchronized(mob)
        {
            final int level=Crownfall5eWarlock2024.level(mob);
            if(level<1) return "Eldritch Invocations require a Warlock character.";
            if(mob.isInCombat() || Crownfall5eInitiative.enrolled(mob)) return "Choose invocations outside combat.";
            final Map<String,Tattoo> selected=selections(mob);
            final String key;
            final String old;
            try
            {
                key=choice(next);
                old=previous==null?null:choice(previous);
            }
            catch(final IllegalArgumentException invalid) { return "Choose a listed invocation and any eligible spell for it."; }
            if(selected.containsKey(key)) return "You already selected that invocation.";
            if(old==null && selected.size()>=capacity(level)) return "Your invocation choices are full.";
            final Tattoo marker=Crownfall5eCharacterData.findByName(mob,REPLACED);
            if(old!=null && (level<2 || !selected.containsKey(old)
               || (marker!=null && marker.getTattooName().equalsIgnoreCase(REPLACED+level))))
                return "You can replace one selected invocation when you gain a Warlock level.";
            final Set<String> updated=new LinkedHashSet<>(selected.keySet());
            updated.remove(old);
            updated.add(key);
            if(!eligible(mob,level,key,updated)) return "You do not meet that invocation's prerequisites.";
            for(final String retained : updated)
                if(eligible(mob,level,retained,selected.keySet()) && !eligible(mob,level,retained,updated))
                    return "Keep that invocation because "+option(retained)+" depends on it.";
            if(old!=null)
            {
                mob.delTattoo(selected.get(old).getTattooName());
                save(mob,REPLACED,Integer.toString(level));
                if(option(old)==Option.PACT_OF_THE_BLADE) Crownfall5ePactBlade.end(mob);
                if(option(old)==Option.PACT_OF_THE_TOME) clearTome(mob);
            }
            mob.addTattoo(CHOICE+key);
            mob.recoverPhyStats();
            mob.recoverCharStats();
            return "You "+(old==null?"learn ":"replace "+old+" with ")+key+".";
        }
    }

    private static void save(final MOB mob, final String prefix, final String value)
    {
        final Tattoo old=Crownfall5eCharacterData.findByName(mob,prefix);
        if(old!=null) mob.delTattoo(old.getTattooName());
        if(value!=null) mob.addTattoo(prefix+value);
    }

    public static String queueTome(final MOB mob, final List<String> spells)
    {
        synchronized(mob)
        {
            if(!has(mob,Option.PACT_OF_THE_TOME)) return "Learn PACT_OF_THE_TOME first.";
            if(Crownfall5eRest.isResting(mob) || mob.isInCombat() || Crownfall5eInitiative.enrolled(mob))
                return "Choose your Tome spells before starting a rest, outside combat.";
            final Set<String> selected=new LinkedHashSet<>();
            int cantrips=0;
            int rituals=0;
            for(final String name : spells)
            {
                final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(name);
                if(spell==null || Crownfall5eKnownSpells.knows(mob,spell.id) || !selected.add(spell.id))
                    return "Choose distinct mapped spells you do not already prepare.";
                if(spell.level==0) cantrips++;
                else if(spell.level==1 && spell.ritual) rituals++;
                else return "Choose three cantrips and two level-1 rituals.";
            }
            if(cantrips!=3 || rituals!=2) return "Choose three cantrips and two level-1 rituals.";
            if(protectsCantrip(mob,BLAST) && !Crownfall5eKnownSpells.knows(mob,BLAST) && !selected.contains(BLAST))
                return "An invocation depends on Eldritch Blast in your Book of Shadows.";
            save(mob,QUEUE,String.join(",",selected));
            return "Book of Shadows choices queued for your next completed short or long rest.";
        }
    }

    static void completeTome(final MOB mob)
    {
        final Tattoo pending=Crownfall5eCharacterData.findByName(mob,QUEUE);
        if(pending==null || !has(mob,Option.PACT_OF_THE_TOME)) return;
        final String picks=pending.getTattooName().substring(QUEUE.length());
        for(final String id : picks.split(","))
            if(Crownfall5eKnownSpells.knows(mob,id))
            {
                mob.delTattoo(pending.getTattooName());
                mob.tell("Choose new Tome spells. A queued spell is already prepared.");
                return;
            }
        save(mob,TOME,picks);
        mob.delTattoo(pending.getTattooName());
        mob.tell("Your Book of Shadows appears and grants: "+picks+".");
    }

    static void clearTome(final MOB mob)
    {
        save(mob,TOME,null);
        save(mob,QUEUE,null);
    }

    private static boolean tomeGrants(final MOB mob, final String id, final Set<String> selections)
    {
        if(!selections.contains(Option.PACT_OF_THE_TOME.name())) return false;
        final Tattoo tome=Crownfall5eCharacterData.findByName(mob,TOME);
        if(tome!=null)
            for(final String spell : tome.getTattooName().substring(TOME.length()).split(","))
                if(spell.equalsIgnoreCase(id)) return true;
        return false;
    }

    public static boolean tomeGrants(final MOB mob, final String id)
    {
        return Crownfall5eWarlock2024.level(mob)>0 && tomeGrants(mob,id,selections(mob).keySet());
    }

    public static String tomeStatus(final MOB mob)
    {
        final Tattoo tome=Crownfall5eCharacterData.findByName(mob,TOME);
        return tome!=null && has(mob,Option.PACT_OF_THE_TOME)
            ? "Book of Shadows grants: "+tome.getTattooName().substring(TOME.length())+"."
            : "You have no active Book of Shadows.";
    }

    static Ability grantedAbility(final String id)
    {
        final Ability ability=CMClass.getAbility(id);
        if(ability!=null) ability.setProficiency(100);
        return ability;
    }

    public static Ability tomeAbility(final MOB mob, final String id)
    {
        return tomeGrants(mob,id)?grantedAbility(id):null;
    }

    public static boolean eldritchMind(final MOB mob) { return has(mob,Option.ELDRITCH_MIND); }

    public static void senses(final MOB mob, final PhyStats stats)
    {
        if(has(mob,Option.DEVILS_SIGHT)) stats.setSensesMask(stats.sensesMask()|PhyStats.CAN_SEE_DARK);
        if(has(mob,Option.WITCH_SIGHT))
            stats.setSensesMask(stats.sensesMask()|PhyStats.CAN_SEE_DARK|PhyStats.CAN_SEE_INVISIBLE|PhyStats.CAN_SEE_HIDDEN|PhyStats.CAN_SEE_SNEAKERS);
    }

    public static void breathing(final MOB mob, final CharStats stats)
    {
        if(!has(mob,Option.GIFT_OF_THE_DEPTHS)) return;
        final int[] previous=stats.getBreathables();
        final int water=com.planet_ink.coffee_mud.Items.interfaces.RawMaterial.RESOURCE_FRESHWATER;
        final int salt=com.planet_ink.coffee_mud.Items.interfaces.RawMaterial.RESOURCE_SALTWATER;
        if(previous.length==0) return;
        final int[] breathable=java.util.Arrays.copyOf(previous,previous.length+2);
        breathable[previous.length]=water;
        breathable[previous.length+1]=salt;
        java.util.Arrays.sort(breathable);
        stats.setBreathables(breathable);
    }

    public static int blastRange(final MOB mob, final int level)
    {
        return 24+(has(mob,Option.ELDRITCH_SPEAR)?6*level:0);
    }

    public static void fireBeam(final MOB caster, final MOB target, final Ability spell, final int level, final int charisma)
    {
        final int bonus=Crownfall5eSpellcasting.spellAttackBonus("WARLOCK",level,charisma);
        final int ac=Crownfall5eCombat.armorClass(target);
        final Crownfall5eWildMagic2024.Roll roll=Crownfall5eSpellcasting.attackRoll(caster,target,true,bonus,ac);
        final int die=roll.natural;
        if(!Crownfall5eSpellcasting.attackLands(caster,target,die,bonus+roll.modifier,ac))
        {
            caster.tell("Eldritch Blast misses "+target.name()+" ("+(die+bonus)+" vs. AC "+ac+").");
            return;
        }
        final boolean critical=die==20;
        final int agonizing=has(caster,Option.AGONIZING_BLAST)?Crownfall5eCombat.abilityModifier(charisma):0;
        final int damage=Math.max(0,CMLib.dice().roll(critical?2:1,10,agonizing));
        if(CMLib.combat() instanceof MUDFight)
            ((MUDFight)CMLib.combat()).postEldritchDamage(caster,target,spell,damage,true,critical,"Eldritch Blast");
        else
            CMLib.combat().postDamage(caster,target,spell,damage,CMMsg.MASK_MALICIOUS|CMMsg.TYP_JUSTICE,
                com.planet_ink.coffee_mud.Items.interfaces.Weapon.TYPE_BURSTING,"Eldritch Blast <DAMAGES> <T-NAME>.");
        caster.tell("Eldritch Blast hits "+target.name()+" ("+(die+bonus)+" vs. AC "+ac+").");
        Crownfall5eWarlockSpells.hexHit(caster,target,critical);
        if(has(caster,Option.REPELLING_BLAST))
            Crownfall5eMobMovementMastery2024.repel(caster,target);
        Crownfall5eFiend2024.hit(caster,target);
    }

    public static String cast(final MOB mob, final String name, final List<String> args)
    {
        synchronized(mob)
        {
            final Option option;
            try { option=option(choice(name)); }
            catch(final IllegalArgumentException invalid) { return "Choose an invocation from 5E INVOCATION LIST."; }
            if(!has(mob,option)) return "You have not unlocked that invocation.";
            if(option.spell==null && option!=Option.FIENDISH_VIGOR) return "This invocation has no slot-free cast.";
            if(option.self && !args.isEmpty()) return "That invocation can only be cast on yourself.";
            if(option==Option.ONE_WITH_SHADOWS && (mob.location()==null || !CMLib.flags().isInDark(mob.location())))
                return "One with Shadows requires darkness in this room.";
            if(!Crownfall5eClassSpell.canCast(mob) || !CMLib.flags().isAliveAwakeMobile(mob,true)) return null;
            final int level=Crownfall5eWarlock2024.level(mob);
            if(option==Option.GIFT_OF_THE_DEPTHS && Crownfall5eWarlock2024.remaining(mob,Crownfall5eWarlock2024.DEPTHS,level)==0)
                return "Gift of the Depths can cast Water Breathing again after a long rest.";
            final Ability ability=option.spell==null?null:grantedAbility(option.spell);
            if(ability==null && option!=Option.FIENDISH_VIGOR) return "That invocation's ability is unavailable.";
            try(final Use action=Crownfall5eInitiative.reserve(mob,Cost.MAGIC,true))
            {
                if(action==null) return null;
                final boolean cast;
                if(option==Option.FIENDISH_VIGOR)
                {
                    Crownfall5eConditions.offerTemporary(mob,12);
                    cast=true;
                }
                else
                {
                    final List<String> nativeArgs=new ArrayList<>(args);
                    final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(option.spell);
                    cast=Crownfall5eInitiative.invokeSpell(mob,()->Crownfall5eConcentration.invoke(mob,spell,()->{
                        if(option==Option.PACT_OF_THE_CHAIN
                            && ability instanceof com.planet_ink.coffee_mud.Abilities.Spells.Spell_FindFamiliar)
                            return ((com.planet_ink.coffee_mud.Abilities.Spells.Spell_FindFamiliar)ability).invokePactFamiliar(mob,nativeArgs);
                        return ability.invoke(mob,nativeArgs,option.self?mob:null,false,0);
                    }));
                }
                if(!cast) return "The invocation spell failed to cast.";
                action.spend();
                if(option==Option.GIFT_OF_THE_DEPTHS)
                    Crownfall5eWarlock2024.spend(mob,Crownfall5eWarlock2024.DEPTHS,level);
            }
            Crownfall5eWarlock2024.interrupt(mob);
            Crownfall5eRest.interrupt(mob,"casting an invocation spell");
            return option==Option.FIENDISH_VIGOR ? "Fiendish Vigor offers 12 temporary Hit Points without spending a Pact Magic slot."
                : ability.name()+" was cast without spending a Pact Magic slot.";
        }
    }
}
