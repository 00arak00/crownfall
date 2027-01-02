package com.planet_ink.coffee_mud.Libraries;

import java.util.Enumeration;
import java.util.Locale;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.Directions;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Physical;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;

public final class Crownfall5eRanger2024
{
    public static final String MARK="Spell_CrownfallHuntersMark";
    private static final String FAVORED="Favored Enemy", TIRELESS="Tireless", VEIL="Natures Veil", CLASS="Ranger";
    private static final String EXPERTISE="CROWNFALL5E_RANGER_EXPERTISE:";
    private static final String PROFICIENCY="CROWNFALL5E_RANGER_SKILL:";
    private static final java.util.EnumSet<Crownfall5eCombat.Skill> CLASS_SKILLS=java.util.EnumSet.of(
        Crownfall5eCombat.Skill.ANIMAL_HANDLING,Crownfall5eCombat.Skill.ATHLETICS,Crownfall5eCombat.Skill.INSIGHT,
        Crownfall5eCombat.Skill.INVESTIGATION,Crownfall5eCombat.Skill.NATURE,Crownfall5eCombat.Skill.PERCEPTION,
        Crownfall5eCombat.Skill.STEALTH,Crownfall5eCombat.Skill.SURVIVAL);
    private static final String LANGUAGE="CROWNFALL5E_RANGER_LANGUAGE:";
    private static final String VEIL_ID="Crownfall5eNaturesVeil";
    private Crownfall5eRanger2024() {}

    public static int level(final MOB mob)
    {
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(mob);
        return r.characterClass==Crownfall5eCombat.CoreClass.RANGER?r.level:0;
    }

    static int markSeconds(final int slot)
    {
        return slot>=5?86400:slot>=3?28800:3600;
    }

    static int markDie(final int level) { return level>=20?10:6; }

    private static final class Mark extends StdAbility
    {
        volatile MOB quarry;
        Mark(final MOB target) { quarry=target; }
        @Override public String ID() { return MARK; }
        @Override public String name() { return "Hunter's Mark"; }
        @Override public String displayText()
        {
            final MOB target=quarry;
            return target==null?"(Hunter's Mark)":"(Hunter's Mark: "+target.Name()+")";
        }
    }

    private static Mark mark(final MOB ranger)
    {
        final Ability effect=ranger.fetchEffect(MARK);
        return effect instanceof Mark?(Mark)effect:null;
    }

    public static boolean marked(final MOB ranger, final MOB target)
    {
        if(target==null) return false;
        final Mark mark=mark(ranger);
        if(mark==null || mark.quarry!=target) return false;
        Crownfall5eConcentration.refresh(ranger);
        return ranger.fetchEffect(MARK)==mark && mark.quarry==target;
    }

    static boolean precise(final MOB ranger, final MOB target) { return level(ranger)>=17 && marked(ranger,target); }

    static int extraDamage(final MOB ranger, final MOB target, final boolean critical)
    {
        if(!marked(ranger,target)) return 0;
        final int level=level(ranger);
        if(level==0) return 0;
        final int die=markDie(level);
        final int dice=critical?2:1;
        final int damage=CMLib.dice().roll(dice,die,0);
        ranger.tell("Hunter's Mark adds "+damage+" Force damage ("+dice+"d"+die+").");
        return damage;
    }

    public static String castMark(final MOB ranger, final MOB target, final int slot, final boolean move)
    {
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(MARK);
        final boolean borrowed=Crownfall5eSpellThief.prepared(ranger,spell);
        final int level=borrowed?Crownfall5eArcaneTrickster2024.level(ranger):level(ranger);
        final String cls=borrowed?Crownfall5eArcaneTrickster2024.CLASS:CLASS;
        if(level==0) return "Hunter's Mark requires a Ranger or an Arcane Trickster who stole the spell.";
        if(slot<0 || slot>5 || (borrowed && slot==0 && !move)) return "Choose an available spell slot for Hunter's Mark.";
        if(!Crownfall5eClassSpell.canCast(ranger) || (!move && !Crownfall5eSpellThief.allowCasting(ranger,MARK))) return null;
        if(!Crownfall5eSpellcasting.inSpellRange(ranger,target,18)
        || (!CMLib.flags().canBeSeenBy(target,ranger) && !seesWithFeralSenses(ranger,target)) || !ranger.mayIFight(target))
            return "Choose a visible foe within 90 feet.";
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(ranger,Crownfall5eInitiative.Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(ranger,use)) return null;
            if(move)
            {
                synchronized(ranger)
                {
                    Crownfall5eConcentration.refresh(ranger);
                    final Mark prior=mark(ranger);
                    final MOB quarry=prior==null?null:prior.quarry;
                    if(quarry==null || (!quarry.amDead() && quarry.curState().getHitPoints()>0))
                        return "Hunter's Mark can move only after its target drops to 0 HP.";
                    prior.quarry=target;
                    Crownfall5eClassSpell.spendBonus(ranger,use);
                }
                return "Hunter's Mark moves to "+target.name()+".";
            }
            final Crownfall5eSpellSlots.CastResult result=Crownfall5eClassSpell.resolve(ranger,cls,level,slot,FAVORED,()->{
                if(Crownfall5eSpellThief.negates(ranger,target,spell,slot)) return true;
                return Crownfall5eConcentration.invokeTimed(ranger,spell,markSeconds(slot),()->{
                    final Mark effect=new Mark(target);
                    effect.setInvoker(ranger);
                    effect.setSavable(false);
                    ranger.addEffect(effect);
                    if(ranger.fetchEffect(MARK)!=effect) return false;
                    ranger.tell("You mark "+target.name()+" with Hunter's Mark.");
                    return true;
                });
            });
            if(Crownfall5eClassSpell.occurred(result))
            {
                Crownfall5eClassSpell.spendBonus(ranger,use);
                Crownfall5eRest.cast(ranger,null);
            }
            return Crownfall5eClassSpell.feedback(result,slot,"Hunter's Mark");
        }
    }

    public static int speedBonus(final MOB ranger)
    {
        return level(ranger)>=6 && !Crownfall5eActiveFeatures.isWearingHeavyArmor(ranger)?10:0;
    }

    public static boolean seesWithFeralSenses(final MOB ranger, final MOB target)
    {
        final int range=Crownfall5eMobTopple2024.range(ranger,target);
        return range>=0 && range<=6 && level(ranger)>=18;
    }

    public static boolean tracksQuarry(final MOB mob, final Crownfall5eCombat.Skill skill)
    {
        if(skill!=Crownfall5eCombat.Skill.PERCEPTION && skill!=Crownfall5eCombat.Skill.SURVIVAL) return false;
        final Mark mark=mark(mob);
        if(mark==null) return false;
        final MOB quarry=mark.quarry;
        return quarry!=null && !quarry.amDead() && marked(mob,quarry);
    }

    public static String rove(final MOB mob, final boolean swim, final String direction)
    {
        if(level(mob)<6) return "Roving requires Ranger level 6.";
        final int dir=CMLib.directions().getGoodDirectionCode(direction);
        final Room room=mob.location();
        final Room next=room==null || dir<0?null:room.getRoomInDir(dir);
        if(next==null || room.getExitInDir(dir)==null || !room.getExitInDir(dir).isOpen()) return "Choose an open exit.";
        if(swim ? !CMLib.flags().isWateryRoom(room) && !CMLib.flags().isWateryRoom(next)
                : dir!=Directions.UP && dir!=Directions.DOWN)
            return swim?"Choose a water exit to swim.":"Choose a vertical exit to climb.";
        if(Crownfall5eConditions.incapacitated(mob) || !Crownfall5eMovement.canStep(mob)
        || Crownfall5eMobTopple2024.prone(mob) || mob.riding()!=null) return "You cannot move that way.";
        final Ability movement=CMClass.getAbility(swim?"Skill_Swim":"Skill_Climb");
        if(movement==null) return "The native movement ability is unavailable.";
        final boolean temporary=mob.fetchEffect(movement.ID())==null;
        if(temporary)
        {
            movement.setSavable(false);
            mob.addEffect(movement);
            mob.recoverPhyStats();
        }
        try
        {
            return CMLib.tracking().walk(mob,dir,false,false)?"You move using Roving.":"The exit blocks your movement.";
        }
        finally
        {
            if(temporary) mob.delEffect(movement);
            mob.recoverPhyStats();
        }
    }

    public static String chooseLanguage(final MOB mob, final String id)
    {
        if(level(mob)<2) return "Deft Explorer requires Ranger level 2.";
        final Ability language=CMClass.getAbility(id);
        if(language==null || (language.classificationCode()&Ability.ALL_ACODES)!=Ability.ACODE_LANGUAGE)
            return "Choose a mapped CoffeeMud language ability ID.";
        synchronized(mob)
        {
            if(mob.fetchAbility(language.ID())!=null) return "You already know "+language.name()+".";
            if(count(mob,LANGUAGE)>=2) return "Both Deft Explorer languages are assigned.";
            language.setProficiency(100);
            mob.addAbility(language);
            mob.addTattoo(LANGUAGE+language.ID());
            return "Deft Explorer teaches you "+language.name()+".";
        }
    }

    static void updateVeil(final MOB mob)
    {
        if(level(mob)<14) return;
        final Ability effect=mob.fetchEffect(VEIL_ID);
        if(effect instanceof Veil && !((Veil)effect).active()) effect.unInvoke();
    }

    static boolean unseenInCombat(final MOB actor, final MOB observer)
    {
        final com.planet_ink.coffee_mud.Libraries.interfaces.CMFlagLibrary flags=CMLib.flags();
        return flags!=null && (veiled(actor) || flags.isInvisible(actor))
            && !seesWithFeralSenses(observer,actor) && !flags.canBeSeenBy(actor,observer);
    }

    private static boolean veiled(final MOB mob)
    {
        final Ability effect=mob.fetchEffect(VEIL_ID);
        return effect instanceof Veil && ((Veil)effect).active();
    }

    private static final class Veil extends StdAbility
    {
        final BooleanSupplier expiry;
        Veil(final BooleanSupplier expiry) { this.expiry=expiry; }
        boolean active() { return expiry.getAsBoolean(); }
        @Override public String ID() { return VEIL_ID; }
        @Override public String name() { return "Nature's Veil"; }
        @Override public String displayText() { return active()?"(Nature's Veil)":""; }
        @Override public void affectPhyStats(final Physical host, final PhyStats stats)
        {
            if(active()) stats.setDisposition(stats.disposition()|PhyStats.IS_INVISIBLE);
        }
        @Override public void unInvoke()
        {
            final Physical bearer=affecting();
            super.unInvoke();
            if(bearer!=null) bearer.recoverPhyStats();
        }
        @Override public boolean tick(final Tickable ticking, final int tickID)
        {
            if(active()) return true;
            unInvoke();
            return false;
        }
    }

    public static String defensiveFeature(final MOB ranger, final boolean veil)
    {
        final int level=level(ranger);
        if(level<(veil?14:10)) return veil?"Nature's Veil requires Ranger level 14.":"Tireless requires Ranger level 10.";
        final String resource=veil?VEIL:TIRELESS;
        if(Crownfall5eConditions.incapacitated(ranger)) return "You are incapacitated.";
        synchronized(ranger)
        {
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(ranger,
                veil?Crownfall5eInitiative.Cost.BONUS:Crownfall5eInitiative.Cost.MAGIC,true))
            {
                if(veil?!Crownfall5eClassSpell.bonusAvailable(ranger,use):use==null) return null;
                if(!Crownfall5eResourceLedger2024.spend(ranger,CLASS,resource,level,1)) return "No uses remain until a long rest.";
                if(!veil)
                {
                    final int wis=Crownfall5eMonk2024.modifier(ranger,CharStats.STAT_WISDOM);
                    final int hp=Math.max(1,CMLib.dice().roll(1,8,wis));
                    Crownfall5eConditions.offerTemporary(ranger,hp);
                    use.spend();
                    return "Tireless offers "+hp+" temporary HP.";
                }
                final Ability old=ranger.fetchEffect(VEIL_ID);
                if(old!=null) old.unInvoke();
                final BooleanSupplier boundary=Crownfall5eInitiative.masteryBoundary(ranger,true);
                final long until=Crownfall5eActiveFeatures.round()+1;
                final Veil effect=new Veil(boundary==null?()->Crownfall5eActiveFeatures.round()<=until:boundary);
                effect.setSavable(false);
                ranger.addEffect(effect);
                ranger.recoverPhyStats();
                Crownfall5eClassSpell.spendBonus(ranger,use);
                return "Nature's Veil makes you Invisible until the end of your next turn.";
            }
        }
    }

    public static boolean proficient(final MOB mob, final Crownfall5eCombat.Skill skill)
    {
        return skill!=null && mob.findTattoo(PROFICIENCY+skill.name())!=null && level(mob)>=1;
    }

    private static Crownfall5eCombat.Skill skill(final String option)
    {
        try { return Crownfall5eCombat.Skill.valueOf(option.toUpperCase(Locale.ROOT).replace(' ','_')); }
        catch(final IllegalArgumentException invalid) { return null; }
    }

    public static String chooseProficiency(final MOB mob, final String option)
    {
        if(level(mob)<1) return "This skill selection requires a Ranger.";
        final Crownfall5eCombat.Skill skill=skill(option);
        if(skill==null || !CLASS_SKILLS.contains(skill)) return "Choose a Ranger class skill from "+CLASS_SKILLS+".";
        synchronized(mob)
        {
            if(proficient(mob,skill)) return "You already have proficiency in "+skill+".";
            if(count(mob,PROFICIENCY)>=3) return "All three Ranger skill proficiencies are assigned.";
            mob.addTattoo(PROFICIENCY+skill.name());
            return "Ranger proficiency assigned to "+skill+".";
        }
    }

    private static int count(final MOB mob, final String prefix)
    {
        int count=0;
        for(final Enumeration<com.planet_ink.coffee_mud.Common.interfaces.Tattoo> e=mob.tattoos();e.hasMoreElements();)
            if(e.nextElement().getTattooName().startsWith(prefix)) count++;
        return count;
    }

    public static boolean expertise(final MOB mob, final Crownfall5eCombat.Skill skill)
    {
        return skill!=null && mob.findTattoo(EXPERTISE+skill.name())!=null && level(mob)>=2;
    }

    public static String chooseExpertise(final MOB mob, final String option)
    {
        final int level=level(mob);
        if(level<2) return "Deft Explorer requires Ranger level 2.";
        final Crownfall5eCombat.Skill skill=skill(option);
        if(!proficient(mob,skill)) return "Choose one of your Ranger proficiencies. Use 5E RANGER PROFICIENCY <skill> to record one.";
        synchronized(mob)
        {
            if(expertise(mob,skill)) return "You already have Ranger Expertise in "+skill+".";
            if(count(mob,EXPERTISE)>=(level>=9?3:1)) return "All available Ranger Expertise choices are assigned.";
            mob.addTattoo(EXPERTISE+skill.name());
            return "Ranger Expertise assigned to "+skill+".";
        }
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "These features require a Ranger.";
        final StringBuilder text=new StringBuilder();
        for(final String resource:new String[]{FAVORED,TIRELESS,VEIL})
        {
            final int max=Crownfall5eResourceLedger2024.maximum(mob,CLASS,resource,level);
            if(max>0) text.append(resource).append(' ').append(Crownfall5eResourceLedger2024.current(mob,CLASS,resource,level)).append('/').append(max).append(". ");
        }
        final Mark mark=mark(mob);
        if(mark!=null) text.append(mark.displayText());
        return text.toString().trim();
    }

    static void rest(final MOB mob, final int level, final Crownfall5eResources2024.Rest rest)
    {
        if(rest==Crownfall5eResources2024.Rest.LONG)
            for(final String pool:new String[]{FAVORED,TIRELESS,VEIL})
                Crownfall5eResourceLedger2024.rest(mob,CLASS,pool,level,rest);
    }
}
