package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** The 2024 Evoker's spellbook rewards and per-cast damage and save adjustments. */
public final class Crownfall5eEvoker2024
{
    private static final String OVERCHANNEL="CROWNFALL2024_EVOKER_OVERCHANNEL:";
    private static final ThreadLocal<Cast> CURRENT=new ThreadLocal<>();

    public static final class Cast
    {
        private final MOB caster;
        private final boolean potent, overchannel;
        private final int bonus,slot;
        private final Set<String> sculpt;
        private final Set<MOB> protectedTargets=new LinkedHashSet<>();
        private boolean appliedBonus;

        private Cast(final MOB caster, final boolean potent, final int bonus, final boolean overchannel,
                     final int slot, final Set<String> sculpt)
        {
            this.caster=caster;
            this.potent=potent;
            this.bonus=bonus;
            this.overchannel=overchannel;
            this.slot=slot;
            this.sculpt=sculpt;
        }

        public boolean overchannel() { return overchannel; }

        public boolean invoke(final BooleanSupplier resolve)
        {
            final Cast previous=CURRENT.get();
            CURRENT.set(this);
            try { return resolve.getAsBoolean(); }
            finally
            {
                if(previous==null) CURRENT.remove();
                else CURRENT.set(previous);
            }
        }

        public void complete()
        {
            if(!overchannel) return;
            final int prior;
            synchronized(caster)
            {
                final Tattoo previous=Crownfall5eCharacterData.findByName(caster,OVERCHANNEL);
                prior=uses(caster);
                if(previous!=null) caster.delTattoo(previous.getTattooName());
                caster.addTattoo(OVERCHANNEL+Math.min(1_000_000,prior+1));
            }
            final int dice=recoilDice(prior,slot);
            if(dice==0) caster.tell("Overchannel maximizes your spell damage. Your first use deals no backlash.");
            else
            {
                final int damage=CMLib.dice().roll(dice,12,0);
                caster.tell("Overchannel backlash: "+damage+" necrotic damage ("+dice+"d12).");
                if(CMLib.combat() instanceof MUDFight) ((MUDFight)CMLib.combat()).overchannelDamage(caster,damage);
            }
        }
    }

    private Crownfall5eEvoker2024() {}

    public static int level(final MOB mob)
    {
        final int level=Crownfall5eWizard2024.level(mob);
        return level>=3 && "EVOCATION".equalsIgnoreCase(Crownfall5eSubclasses.selected(mob))?level:0;
    }

    static int recoilDice(final int previousUses, final int slot)
    {
        return previousUses==0?0:(previousUses+1)*slot;
    }

    static int uses(final MOB mob)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,OVERCHANNEL);
        if(tag==null) return 0;
        try { return Math.max(0,Math.min(1_000_000,Integer.parseInt(tag.getTattooName().substring(OVERCHANNEL.length())))); }
        catch(final NumberFormatException invalid) { return 0; }
    }

    static void onLongRest(final MOB mob)
    {
        final Tattoo tag=Crownfall5eCharacterData.findByName(mob,OVERCHANNEL);
        if(tag!=null) mob.delTattoo(tag.getTattooName());
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Evoker features require the Evoker Wizard subclass at level 3.";
        final int available=availableSavant(mob,level);
        final List<String> choices=new ArrayList<>();
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(spell.evocation && Crownfall5eWizardSpellbook.canCopy(mob,level,spell.id)
                && savantAward(highestTier(level),spell.level,i->Crownfall5eWizardSpellbook.savantUsed(mob,i))>0)
                choices.add(spell.id);
        return "Evoker level "+level+". Evocation Savant grants "+available
            +" unclaimed book "+(available==1?"choice":"choices")+". Eligible mapped spells: "+choices+". Use 5E EVOKER SAVANT <spell ID>."
            +"\nPotent Cantrip is active. Sculpt Spells "+(level>=6?"is active":"unlocks at level 6")
            +". Empowered Evocation "+(level>=10?"is active":"unlocks at level 10")+"."
            +(level>=14?"\nOverchannel uses since your last long rest: "+uses(mob)+".":"\nOverchannel unlocks at level 14.");
    }

    private static int highestTier(final int level)
    {
        return Crownfall5eSpellSlots.maximumSlots("WIZARD",level).length;
    }

    private static int availableSavant(final MOB mob, final int level)
    {
        int remaining=0;
        for(int award=1;award<=highestTier(level);award++)
            if(!Crownfall5eWizardSpellbook.savantUsed(mob,award)) remaining++;
        return remaining;
    }

    static int savantAward(final int highestTier, final int spellLevel, final java.util.function.IntPredicate used)
    {
        if(spellLevel<1 || spellLevel>highestTier) return 0;
        for(int award=1;award<=highestTier;award++)
            if(spellLevel<=Math.max(award,2) && !used.test(award)) return award;
        return 0;
    }

    public static String savant(final MOB mob, final String id)
    {
        synchronized(mob)
        {
            final int level=level(mob);
            if(level==0) return "Evocation Savant requires an Evoker at Wizard level 3.";
            if(mob.isInCombat() || Crownfall5eInitiative.enrolled(mob)) return "Claim Savant spells outside combat.";
            final Spell spell=Crownfall5eSpellCatalog.find(id);
            if(spell==null || !spell.evocation || !Crownfall5eWizardSpellbook.canCopy(mob,level,id))
                return "Choose an eligible leveled Evocation spell absent from your Wizard book.";
            final int award=savantAward(highestTier(level),spell.level,i->Crownfall5eWizardSpellbook.savantUsed(mob,i));
            if(award==0) return "You have no unclaimed Savant choice for that spell level.";
            if(!Crownfall5eWizardSpellbook.addSavant(mob,spell,award)) return "The Savant choice could not be recorded.";
            return "Evocation Savant adds "+spell.name+" to your Wizard spellbook.";
        }
    }

    /** Removes leading Evoker options from the arguments before resolving spell targets. */
    public static Cast cast(final MOB mob, final Spell spell, final int slot, final List<String> args)
    {
        final Set<String> sculpt=new LinkedHashSet<>();
        boolean overchannel=false, skipEmpowerment=false;
        int index=0;
        while(index<args.size())
        {
            final String option=args.get(index);
            if(option.equalsIgnoreCase("OVERCHANNEL"))
            {
                if(overchannel) throw new IllegalArgumentException("Choose Overchannel only once per cast.");
                overchannel=true;
            }
            else if(option.equalsIgnoreCase("NOEMPOWER"))
            {
                if(skipEmpowerment) throw new IllegalArgumentException("Choose NOEMPOWER only once per cast.");
                skipEmpowerment=true;
            }
            else if(option.regionMatches(true,0,"SCULPT:",0,7))
            {
                if(!sculpt.isEmpty()) throw new IllegalArgumentException("Supply one SCULPT:<name>/<name> option.");
                for(final String name:option.substring(7).split("/",-1))
                    if(name.trim().isEmpty() || !sculpt.add(name.trim().toUpperCase(Locale.ROOT)))
                        throw new IllegalArgumentException("Choose distinct creatures for Sculpt Spells.");
            }
            else break;
            index++;
        }
        final int level=level(mob);
        if(overchannel && (level<14 || slot<1 || slot>5 || !spell.resolvedDamage || !spell.availableTo("WIZARD")))
            throw new IllegalArgumentException("Overchannel requires a level-14 Evoker and a mapped damaging Wizard spell cast with a level 1–5 slot.");
        if(!sculpt.isEmpty() && (level<6 || !spell.sculptable || !spell.availableTo("WIZARD")))
            throw new IllegalArgumentException("Sculpt Spells requires a level-6 Evoker and a mapped Evocation spell with an area saving throw.");
        if(skipEmpowerment && (level<10 || !spell.evocation || !spell.resolvedDamage))
            throw new IllegalArgumentException("NOEMPOWER requires an Evoker with Empowered Evocation casting a damaging Evocation spell.");
        if(sculpt.size()>slot+1) throw new IllegalArgumentException("This cast can protect up to "+(slot+1)+" creatures.");
        args.subList(0,index).clear();
        final int bonus=!skipEmpowerment && level>=10 && spell.evocation && spell.availableTo("WIZARD")
            ? Math.max(0,Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_INTELLIGENCE))) : 0;
        return new Cast(mob,level>=3 && spell.level==0 && spell.availableTo("WIZARD"),bonus,overchannel,slot,sculpt);
    }

    private static Cast active(final MOB mob)
    {
        final Cast cast=CURRENT.get();
        return cast!=null && cast.caster==mob?cast:null;
    }

    public static boolean selectTargets(final MOB caster, final Collection<MOB> targets)
    {
        final Cast cast=active(caster);
        if(cast==null || cast.sculpt.isEmpty()) return true;
        for(final String name:cast.sculpt)
        {
            final MOB target=caster.location().fetchInhabitant("$"+name+"$");
            if(target==null || target==caster || !targets.contains(target) || !CMLib.flags().canBeSeenBy(target,caster)
                || !cast.protectedTargets.add(target))
            {
                caster.tell("Choose different visible creatures from the spell's target list for Sculpt Spells.");
                return false;
            }
        }
        return true;
    }

    public static boolean protectedTarget(final MOB caster, final MOB target)
    {
        final Cast cast=active(caster);
        return cast!=null && cast.protectedTargets.contains(target);
    }

    public static void reportProtection(final MOB caster)
    {
        final Cast cast=active(caster);
        if(cast!=null)
            for(final MOB target:cast.protectedTargets) caster.tell("Sculpt Spells protects "+target.name()+".");
    }

    public static boolean potent(final MOB caster)
    {
        final Cast cast=active(caster);
        return cast!=null && cast.potent;
    }

    public static int damage(final MOB caster, final int count, final int sides, final int flat)
    {
        final Cast cast=active(caster);
        final int rolled=(cast!=null && cast.overchannel) || Crownfall5eWildSurges.maximize(caster)?count*sides:Crownfall5eMetamagic.damage(caster,CMLib.dice(),count,sides);
        if(cast==null || cast.bonus==0 || cast.appliedBonus) return Math.max(0,rolled+flat);
        cast.appliedBonus=true;
        caster.tell("Empowered Evocation adds "+cast.bonus+" damage to one roll.");
        return Math.max(0,rolled+flat+cast.bonus);
    }
}
