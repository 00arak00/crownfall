package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

/** 2024 Wizard Abjurer resources and declared reactions. */
public final class Crownfall5eAbjurer2024
{
    private static final String WARD="CROWNFALL2024_ARCANE_WARD:";
    public static final String DISPEL="Spell_DispelMagic";
    public static final String COUNTER="Spell_Counterspell";
    private static final Map<MOB,WeakReference<MOB>> PROJECTIONS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,WeakReference<MOB>> COUNTERS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Long> NATIVE_REACTIONS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Long> NATIVE_BONUSES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Ability,Integer> EFFECT_LEVELS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final ThreadLocal<Cast> CURRENT=new ThreadLocal<>();

    public static final class Cast
    {
        private final MOB caster;
        private final Spell spell;
        private final int slot;
        private final boolean slotted;
        private boolean checked, interrupted, failedDispel;
        private Ability ability;

        private Cast(final MOB caster, final Spell spell, final int slot, final boolean slotted)
        {
            this.caster=caster;
            this.spell=spell;
            this.slot=slot;
            this.slotted=slotted;
        }

        public boolean invoke(final Ability ability, final BooleanSupplier body)
        {
            final Cast prior=CURRENT.get();
            this.ability=ability;
            CURRENT.set(this);
            try
            {
                final boolean result=body.getAsBoolean();
                return result && !retainedSlot();
            }
            finally
            {
                if(prior==null) CURRENT.remove();
                else CURRENT.set(prior);
            }
        }

        public boolean retainedSlot() { return interrupted || (slotted && failedDispel && spellBreaker(caster)); }
        public boolean interrupted() { return interrupted; }
    }

    private Crownfall5eAbjurer2024() {}

    public static int level(final MOB mob)
    {
        final int level=Crownfall5eWizard2024.level(mob);
        return level>=3 && "ABJURATION".equalsIgnoreCase(Crownfall5eSubclasses.selected(mob))?level:0;
    }

    public static boolean spellBreaker(final MOB mob) { return level(mob)>=10; }

    public static boolean alwaysPrepared(final MOB mob, final String id)
    {
        return (COUNTER.equalsIgnoreCase(id) || DISPEL.equalsIgnoreCase(id)) && spellBreaker(mob);
    }

    static int capacity(final int level, final int intelligence)
    {
        return Math.max(0,2*level+Crownfall5eCombat.abilityModifier(intelligence));
    }

    private static int maximum(final MOB mob, final int level)
    {
        return capacity(level,mob.charStats().getStat(CharStats.STAT_INTELLIGENCE));
    }

    private static Tattoo ward(final MOB mob) { return Crownfall5eCharacterData.findByName(mob,WARD); }

    private static int points(final Tattoo tag, final int maximum)
    {
        if(tag==null) return 0;
        try { return Math.max(0,Math.min(maximum,Integer.parseInt(tag.getTattooName().substring(WARD.length())))); }
        catch(final NumberFormatException malformed) { return 0; }
    }

    private static void save(final MOB mob, final Tattoo previous, final int points)
    {
        if(previous!=null) mob.delTattoo(previous.getTattooName());
        mob.addTattoo(WARD+points);
    }

    static void onLongRest(final MOB mob)
    {
        final Tattoo previous=ward(mob);
        if(previous!=null) mob.delTattoo(previous.getTattooName());
    }

    public static void onSlotCast(final MOB mob, final Spell spell, final int slot)
    {
        if(slot<1 || !spell.abjuration) return;
        synchronized(mob)
        {
            final int level=level(mob);
            if(level<3) return;
            final int maximum=maximum(mob,level);
            final Tattoo previous=ward(mob);
            final int before=points(previous,maximum);
            final int after=previous==null?maximum:Math.min(maximum,before+2*slot);
            if(previous==null || after!=before)
            {
                save(mob,previous,after);
                mob.tell(previous==null?"Arcane Ward forms with "+after+" HP."
                    :"Arcane Ward regains "+(after-before)+" HP ("+after+"/"+maximum+").");
            }
        }
    }

    public static String recharge(final MOB mob, final int slot)
    {
        synchronized(mob)
        {
            final int level=level(mob);
            if(level==0) return "Arcane Ward requires an Abjurer at Wizard level 3.";
            final Tattoo previous=ward(mob);
            if(previous==null) return "Form your Arcane Ward by casting an Abjuration spell with a slot first.";
            final int maximum=maximum(mob,level);
            final int before=points(previous,maximum);
            if(before==maximum) return "Arcane Ward is already full.";
            try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
            {
                if(!bonusAvailable(mob,use)) return null;
                if(!Crownfall5eSpellSlots.spend(mob,"WIZARD",level,slot)) return "Choose an available Wizard spell slot to recharge the ward.";
                spendBonus(mob,use);
                final int after=Math.min(maximum,before+2*slot);
                save(mob,previous,after);
                return "Arcane Ward regains "+(after-before)+" HP ("+after+"/"+maximum+") using a level "+slot+" slot.";
            }
        }
    }

    public static boolean bonusAvailable(final MOB mob, final Use use)
    {
        if(use==null) return false;
        if(use.managed() || !Long.valueOf(Crownfall5eActiveFeatures.round()).equals(NATIVE_BONUSES.get(mob))) return true;
        mob.tell("You already used your Abjurer bonus action this window.");
        return false;
    }

    public static void spendBonus(final MOB mob, final Use use)
    {
        use.spend();
        if(!use.managed()) NATIVE_BONUSES.put(mob,Crownfall5eActiveFeatures.round());
    }

    public static String declare(final MOB mob, final MOB target, final boolean counter, final boolean off)
    {
        final int required=counter?5:6;
        final boolean knight=counter && Crownfall5eEldritchKnight2024.knows(mob,Crownfall5eSpellCatalog.find(COUNTER));
        final boolean trickster=counter && Crownfall5eSpellThief.prepared(mob,Crownfall5eSpellCatalog.find(COUNTER));
        if(!knight && !trickster && level(mob)<required) return (counter?"Counterspell readiness":"Projected Ward")+" requires an Abjurer of level "+required+".";
        final Map<MOB,WeakReference<MOB>> choices=counter?COUNTERS:PROJECTIONS;
        if(off)
        {
            choices.remove(mob);
            return counter?"Counterspell readiness is off.":"Projected Ward is off.";
        }
        if(!visible(mob,target,counter?12:6)) return "Choose another visible creature in range.";
        choices.put(mob,new WeakReference<>(target));
        return (counter?"Counterspell":"Projected Ward")+" is readied for "+target.name()+".";
    }

    private static boolean visible(final MOB owner, final MOB target, final int range)
    {
        return Crownfall5eSpellcasting.inSpellRange(owner,target,range) && CMLib.flags().canBeSeenBy(target,owner);
    }

    private static List<MOB> watchers(final MOB target, final Map<MOB,WeakReference<MOB>> choices, final int range)
    {
        if(choices.isEmpty() || target.location()==null) return Collections.emptyList();
        final List<MOB> owners=new ArrayList<>();
        for(final java.util.Enumeration<MOB> all=target.location().inhabitants();all.hasMoreElements();)
        {
            final MOB owner=all.nextElement();
            final WeakReference<MOB> watched=choices.get(owner);
            if(watched!=null && watched.get()==target && visible(owner,target,range)
                && !owner.amDead() && !owner.amDestroyed() && !Crownfall5eConditions.incapacitated(owner))
                owners.add(owner);
        }
        return owners;
    }

    private static int absorb(final MOB owner, final MOB target, final int amount, final boolean projected)
    {
        synchronized(owner)
        {
            final Tattoo previous=ward(owner);
            if(previous==null) return amount;
            final int level=level(owner);
            if(level<(projected?6:3)) return amount;
            final int before=points(previous,maximum(owner,level));
            final int absorbed=Math.min(before,amount);
            if(absorbed<=0) return amount;
            if(projected)
            {
                try(final Use use=Crownfall5eInitiative.reserve(owner,Cost.REACTION,false))
                {
                    if(use==null || !reactionReady(owner,use)) return amount;
                    spendReaction(owner,use);
                    save(owner,previous,before-absorbed);
                }
            }
            else save(owner,previous,before-absorbed);
            owner.tell((projected?"Projected Ward":"Arcane Ward")+" absorbs "+absorbed+" damage ("+(before-absorbed)+" HP left).");
            if(projected) target.tell(owner.name()+" projects Arcane Ward and absorbs "+absorbed+" damage.");
            return amount-absorbed;
        }
    }

    static int wardDamage(final MOB target, final int amount, final boolean spell)
    {
        if(amount<=0) return amount;
        int remaining=spell && level(target)>=14?amount/2:amount;
        if(remaining==0) return 0;
        for(final MOB owner:watchers(target,PROJECTIONS,6))
        {
            final int result=absorb(owner,target,remaining,true);
            if(result!=remaining) { remaining=result; break; }
        }
        return remaining==0?0:absorb(target,target,remaining,false);
    }

    static boolean reactionReady(final MOB mob, final Use use)
    {
        return use.managed() || !Long.valueOf(Crownfall5eActiveFeatures.round()).equals(NATIVE_REACTIONS.get(mob));
    }

    static void spendReaction(final MOB mob, final Use use)
    {
        use.spend();
        if(!use.managed()) NATIVE_REACTIONS.put(mob,Crownfall5eActiveFeatures.round());
    }

    public static Cast cast(final MOB mob, final Spell spell, final int slot, final boolean slotted) { return new Cast(mob,spell,slot,slotted); }

    public static boolean allowCastMessage(final MOB caster, final Ability ability)
    {
        final Cast cast=CURRENT.get();
        if(cast==null || cast.caster!=caster || cast.ability!=ability) return true;
        if(cast.checked) return !cast.interrupted;
        cast.checked=true;
        if(Crownfall5eMetamagic.subtle(caster) || Crownfall5eAberrant2024.componentless(caster)) return true;
        for(final MOB owner:watchers(caster,COUNTERS,12))
            if(counterspell(owner,caster))
            {
                cast.interrupted=true;
                return false;
            }
        return true;
    }

    private static boolean counterspell(final MOB owner, final MOB caster)
    {
        final int fighter=Crownfall5eEldritchKnight2024.level(owner);
        final boolean knight=fighter>0;
        final Spell spell=Crownfall5eSpellCatalog.find(COUNTER);
        final boolean trickster=Crownfall5eSpellThief.prepared(owner,spell);
        final int level=knight?fighter:trickster?Crownfall5eArcaneTrickster2024.level(owner):level(owner);
        final String cls=knight?Crownfall5eEldritchKnight2024.CLASS:trickster?Crownfall5eArcaneTrickster2024.CLASS:"WIZARD";
        if(Crownfall5eConcentration.isCastingRitual(owner) || !Crownfall5eSpellThief.allowCasting(owner,COUNTER)) return false;
        if(knight)
        {
            if(!Crownfall5eEldritchKnight2024.knows(owner,Crownfall5eSpellCatalog.find(COUNTER))) return false;
        }
        else if(!trickster && (level<5 || Crownfall5eWizard2024.armorBlocksSpells(owner)
            || (!spellBreaker(owner) && (!Crownfall5eWizardSpellbook.knows(owner,COUNTER)
                || !Crownfall5ePreparedSpells.isPrepared(owner,COUNTER))))) return false;
        final int slot=3;
        final boolean[] stopped={false};
        try(final Use use=Crownfall5eInitiative.reserve(owner,Cost.REACTION,false))
        {
            if(use==null || !reactionReady(owner,use)) return false;
            final Crownfall5eSpellSlots.CastResult cost=Crownfall5eSpellSlots.castReactionWithSlot(owner,cls,level,slot,()->{
                synchronized(owner)
                {
                    if(!reactionReady(owner,use)) return false;
                    spendReaction(owner,use);
                }
                if(Crownfall5eSpellThief.negates(owner,caster,spell,slot)) return true;
                final int dc=Crownfall5eSpellcasting.spellSaveDC(cls,level,owner.charStats().getStat(CharStats.STAT_INTELLIGENCE));
                final int save=Crownfall5eEldritchKnight2024.withCaster(owner,()->Crownfall5eSpellcasting.rollSaveAgainstSpell(
                    caster,Crownfall5eCombat.SavingThrow.CONSTITUTION,dc,false,false));
                stopped[0]=save<dc;
                owner.tell("Counterspell: "+caster.name()+" rolls "+save+" vs DC "+dc+". "+(stopped[0]?"Spell stopped.":"Spell continues."));
                if(!stopped[0] && spellBreaker(owner)) owner.tell("Spell Breaker preserves your Counterspell slot.");
                return stopped[0] || !spellBreaker(owner);
            });
            if(cost==Crownfall5eSpellSlots.CastResult.CAST)
                onSlotCast(owner,Crownfall5eSpellCatalog.find(COUNTER),slot);
        }
        return stopped[0];
    }

    public static void markDispelFailure(final MOB caster)
    {
        final Cast cast=CURRENT.get();
        if(cast!=null && cast.caster==caster && DISPEL.equals(cast.spell.id)) cast.failedDispel=true;
    }

    public static void effectAttached(final Ability effect)
    {
        final Cast cast=CURRENT.get();
        if(cast!=null && cast.caster==effect.invoker() && cast.spell.id.equalsIgnoreCase(effect.ID()))
            EFFECT_LEVELS.put(effect,Math.max(cast.spell.level,cast.slot));
    }

    public static int effectLevel(final Ability effect)
    {
        final Integer actual=EFFECT_LEVELS.get(effect);
        if(actual!=null) return actual;
        final Spell spell=Crownfall5eSpellCatalog.find(effect.ID());
        return spell==null?-1:spell.level;
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Abjurer features require Wizard level 3 and the Abjurer subclass.";
        final int highest=Crownfall5eSpellSlots.maximumSlots("WIZARD",level).length;
        final List<String> eligible=new ArrayList<>();
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(spell.abjuration && Crownfall5eWizardSpellbook.canCopy(mob,level,spell.id)
                && Crownfall5eEvoker2024.savantAward(highest,spell.level,i->Crownfall5eWizardSpellbook.savantUsed(mob,i))>0)
                eligible.add(spell.id);
        final int maximum=maximum(mob,level);
        final Tattoo ward=ward(mob);
        return (ward==null?"Arcane Ward has not formed.":"Arcane Ward: "+points(ward,maximum)+"/"+maximum+" HP.")
            +"\nAbjuration Savant options: "+eligible+". Use 5E ABJURER SAVANT <spell ID>."
            +(level>=6?"\nProjected Ward is available.":"")+(level>=10?"\nSpell Breaker always prepares Counterspell and Dispel Magic.":"")
            +(level>=14?"\nSpell Resistance is active.":"");
    }

    public static String savant(final MOB mob, final String id)
    {
        synchronized(mob)
        {
            final int level=level(mob);
            if(level==0) return "Abjuration Savant requires an Abjurer.";
            if(mob.isInCombat() || Crownfall5eInitiative.enrolled(mob)) return "Claim Savant spells outside combat.";
            final Spell spell=Crownfall5eSpellCatalog.find(id);
            if(spell==null || !spell.abjuration || !Crownfall5eWizardSpellbook.canCopy(mob,level,id))
                return "Choose a mapped leveled Abjuration spell absent from your Wizard book.";
            final int highest=Crownfall5eSpellSlots.maximumSlots("WIZARD",level).length;
            final int award=Crownfall5eEvoker2024.savantAward(highest,spell.level,i->Crownfall5eWizardSpellbook.savantUsed(mob,i));
            if(award==0) return "You have no unclaimed Savant choice for that spell level.";
            if(!Crownfall5eWizardSpellbook.addSavant(mob,spell,award)) return "The Savant choice could not be recorded.";
            return "Abjuration Savant adds "+spell.name+" to your Wizard spellbook.";
        }
    }
}
