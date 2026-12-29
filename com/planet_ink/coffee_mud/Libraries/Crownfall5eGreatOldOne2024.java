package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.*;
import com.planet_ink.coffee_mud.core.interfaces.Environmental;

public final class Crownfall5eGreatOldOne2024
{
    public static final String SUMMON="Spell_SummonMonster";
    private static final String CLAIRVOYANT="CROWNFALL2024_GOO_CLAIRVOYANT_SPENT";
    private static final String PERMISSION="CROWNFALL2024_GOO_THOUGHTS_OPEN";
    private static final Map<MOB,Bond> BONDS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Ability,Boolean> CONVERTED=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Summon> SUMMONS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final ThreadLocal<Cast> CASTING=new ThreadLocal<>();

    private static final class Bond
    {
        final WeakReference<MOB> peer;
        final long ends;
        final boolean readCombat;

        Bond(final MOB peer, final int level, final boolean readCombat)
        {
            this.peer=new WeakReference<>(peer);
            this.ends=System.nanoTime()+TimeUnit.MINUTES.toNanos(level);
            this.readCombat=readCombat;
        }

        boolean active()
        {
            final MOB target=peer.get();
            return target!=null && !target.amDead() && !target.amDestroyed() && System.nanoTime()-ends<0;
        }
    }

    private static final class Summon
    {
        final WeakReference<MOB> caster;
        final int slot;
        long lastTurn=Long.MIN_VALUE;

        Summon(final MOB caster, final int slot)
        {
            this.caster=new WeakReference<>(caster);
            this.slot=slot;
        }
    }

    private Crownfall5eGreatOldOne2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null)
            || !"GREAT_OLD_ONE".equals(Crownfall5eSubclasses.selected(mob))) return 0;
        final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(mob);
        return record.characterClass==Crownfall5eCombat.CoreClass.WARLOCK && record.level>=3?record.level:0;
    }

    private static int required(final String id)
    {
        switch(id)
        {
        case "Spell_HearThoughts": case Crownfall5eAberrant2024.WHISPERS: case "Spell_Phantasm": case "Spell_Laughter": return 3;
        case "Spell_Clairevoyance": case "Spell_StinkingCloud": return 5;
        case "Spell_Confusion": case SUMMON: return 7;
        case "Spell_Forget": case "Spell_ForcefulHand": return 9;
        case Crownfall5eWarlockSpells.HEX: return 10;
        default: return Integer.MAX_VALUE;
        }
    }

    public static boolean prepared(final MOB mob, final String id)
    {
        final int min=required(id);
        return min!=Integer.MAX_VALUE && level(mob)>=min;
    }

    private static boolean componentless(final String id, final Ability ability)
    {
        if(id.equals(Crownfall5eAberrant2024.MIND) || id.equals(Crownfall5eAberrant2024.WHISPERS)
            || id.equals(Crownfall5eWarlockSpells.HEX) || id.equals("Spell_Phantasm")) return true;
        if(id.equals(Crownfall5eIllusionist2024.FEY)) return false;
        final int domain=ability==null?0:ability.classificationCode()&Ability.ALL_DOMAINS;
        return domain==Ability.DOMAIN_ENCHANTMENT || domain==Ability.DOMAIN_ILLUSION;
    }

    public static final class Cast
    {
        final MOB caster;
        final Spell spell;
        final int slot;
        final boolean psychic, thrall;
        boolean silent;

        Cast(final MOB caster, final Spell spell, final int slot, final List<String> args)
        {
            this.caster=caster;
            this.spell=spell;
            this.slot=slot;
            final int level=level(caster);
            psychic=level>0 && !args.isEmpty() && args.get(0).equalsIgnoreCase("PSYCHIC");
            if(psychic) args.remove(0);
            thrall=spell.id.equals(SUMMON) && !args.isEmpty() && args.get(0).equalsIgnoreCase("THRALL");
            if(thrall)
            {
                if(level<14) throw new IllegalArgumentException("Create Thrall requires Great Old One Warlock level 14.");
                args.remove(0);
            }
        }

        public boolean invoke(final Ability ability, final BooleanSupplier invoke)
        {
            if(level(caster)==0) return invoke.getAsBoolean();
            silent=componentless(spell.id,ability);
            final Cast previous=CASTING.get();
            CASTING.set(this);
            try { return invoke.getAsBoolean(); }
            finally
            {
                if(previous==null) CASTING.remove();
                else CASTING.set(previous);
            }
        }
    }

    public static Cast plan(final MOB caster, final Spell spell, final int slot, final List<String> args)
    {
        return new Cast(caster,spell,slot,args);
    }

    private static Cast current(final MOB mob)
    {
        final Cast cast=CASTING.get();
        return cast!=null && cast.caster==mob?cast:null;
    }

    public static boolean omitsComponents(final MOB mob)
    {
        final Cast cast=current(mob);
        return cast!=null && cast.silent;
    }

    public static int castCode(final MOB mob, final int code)
    {
        return omitsComponents(mob)?code&~(CMMsg.MASK_HANDS|CMMsg.MASK_MOUTH|CMMsg.MASK_SOUND):code;
    }

    public static void omitComponents(final CMMsg msg)
    {
        final Cast cast=current(msg.source());
        if(cast==null || !cast.silent || !(msg.tool() instanceof Ability)
            || !cast.spell.id.equals(msg.tool().ID()) || msg.targetMinor()==CMMsg.TYP_DAMAGE) return;
        msg.setSourceCode(castCode(msg.source(),msg.sourceCode()));
        msg.setTargetCode(castCode(msg.source(),msg.targetCode()));
        msg.setOthersCode(castCode(msg.source(),msg.othersCode()));
        if(msg.sourceMinor()==CMMsg.TYP_CAST_SPELL && msg.othersMessage()!=null)
        {
            final String text="<S-NAME> cast(s) "+cast.spell.name+".";
            msg.setSourceMessage(text);
            msg.setTargetMessage(text);
            msg.setOthersMessage(text);
        }
    }

    static boolean psychic(final MOB caster)
    {
        final Cast cast=current(caster);
        return cast!=null && cast.psychic;
    }

    public static void effectAttached(final MOB invoker, final Ability effect)
    {
        final Cast cast=current(invoker);
        if(cast!=null && cast.psychic && cast.spell.id.equals(effect.ID())) CONVERTED.put(effect,Boolean.TRUE);
    }

    static boolean converts(final MOB caster, final Environmental tool)
    {
        if(!(tool instanceof Ability)) return false;
        final Ability ability=(Ability)tool;
        final Cast cast=current(caster);
        return (cast!=null && cast.psychic && cast.spell.id.equals(ability.ID()))
            || (ability.invoker()==caster && CONVERTED.containsKey(ability));
    }

    static boolean psychicDamage(final int type, final int code)
    {
        return type==Weapon.TYPE_STULTIFYING || (code&CMMsg.MINOR_MASK)==CMMsg.TYP_MIND;
    }

    static void psychicDamage(final MOB source, final MOB target, final int damage, final String label)
    {
        CMLib.combat().postDamage(source,target,null,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_MIND,
            Weapon.TYPE_STULTIFYING,label+" <DAMAGES> <T-NAME>.");
    }

    public static boolean thoughtShield(final MOB mob) { return level(mob)>=10; }
    public static boolean blocksReading(final MOB mob) { return thoughtShield(mob) && mob.findTattoo(PERMISSION)==null; }

    static void reflect(final MOB defender, final MOB attacker, final int damage)
    {
        if(defender!=attacker && damage>0 && !attacker.amDead() && thoughtShield(defender))
            psychicDamage(defender,attacker,damage,"Thought Shield");
    }

    public static String link(final MOB mob, final MOB target, final boolean contest)
    {
        final int level=level(mob);
        if(level==0) return "Awakened Mind requires the Great Old One Patron.";
        if(contest && level<6) return "Clairvoyant Combatant requires Great Old One Warlock level 6.";
        if(contest && mob.findTattoo(CLAIRVOYANT)!=null) return "Clairvoyant Combatant needs a rest or a Pact Magic recharge.";
        if(!Crownfall5eSpellcasting.inSpellRange(mob,target,6) || !CMLib.flags().canBeSeenBy(target,mob))
            return "Choose another visible creature within 30 feet.";
        if(Crownfall5eConditions.incapacitated(mob)) return "You cannot form a bond while incapacitated.";
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
            if(contest) synchronized(mob)
            {
                if(mob.findTattoo(CLAIRVOYANT)!=null) return "Clairvoyant Combatant is already spent.";
                mob.addTattoo(CLAIRVOYANT);
            }
            Crownfall5eClassSpell.spendBonus(mob,use);
            final int dc=Crownfall5eSpellcasting.spellSaveDC("WARLOCK",level,mob.charStats().getStat(CharStats.STAT_CHARISMA));
            final boolean exposed=contest && Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.WISDOM,dc)<dc;
            BONDS.put(mob,new Bond(target,level,exposed));
            target.tell(mob.name()+" opens an Awakened Mind bond. Reply with 5E GOO SPEAK <message>.");
            return "Awakened Mind links to "+target.name()+" for "+level+" minutes."
                +(contest?(exposed?" Clairvoyant Combatant reads their attacks.":" They resist Clairvoyant Combatant."):"");
        }
    }

    public static String reply(final MOB mob, final String message)
    {
        MOB peer=null;
        synchronized(BONDS)
        {
            BONDS.values().removeIf(bond->!bond.active());
            final Bond own=BONDS.get(mob);
            if(own!=null) peer=own.peer.get();
            else for(final Map.Entry<MOB,Bond> entry:BONDS.entrySet())
                if(entry.getValue().peer.get()==mob)
                {
                    if(peer!=null) return "More than one Awakened Mind has linked to you.";
                    peer=entry.getKey();
                }
        }
        if(peer==null || peer.amDead() || mob.location()==null || peer.location()==null
            || mob.location().getArea()!=peer.location().getArea())
            return "You have no Awakened Mind partner in range.";
        if(Crownfall5eConditions.downed(mob)) return "You cannot communicate while unconscious.";
        peer.tell(mob.name()+" says telepathically, '"+message+"'");
        return "You say telepathically to "+peer.name()+", '"+message+"'";
    }

    static boolean readsAttacks(final MOB reader, final MOB target)
    {
        final Bond bond=BONDS.get(reader);
        return bond!=null && bond.readCombat && bond.peer.get()==target && bond.active() && !reader.amDead() && level(reader)>=6;
    }

    static void rest(final MOB mob)
    {
        if(level(mob)>=6) mob.delTattoo(CLAIRVOYANT);
    }

    public static String option(final MOB mob, final String option)
    {
        final int level=level(mob);
        if(level==0) return status(mob);
        switch(option)
        {
        case "CLEAR": BONDS.remove(mob); return "Your Awakened Mind bond ends.";
        case "RESTORE":
            if(level<6) return "Clairvoyant Combatant requires Great Old One Warlock level 6.";
            synchronized(mob)
            {
                if(mob.findTattoo(CLAIRVOYANT)==null) return "Clairvoyant Combatant is already available.";
                if(!Crownfall5eSpellSlots.spendPactSlot(mob,"WARLOCK",level)) return "You need a Pact Magic slot to recharge Clairvoyant Combatant.";
                mob.delTattoo(CLAIRVOYANT);
            }
            return "One Pact Magic slot restores Clairvoyant Combatant.";
        case "OPEN": case "CLOSE":
            if(level<10) return "Thought Shield requires Great Old One Warlock level 10.";
            if(option.equals("OPEN")) { if(mob.findTattoo(PERMISSION)==null) mob.addTattoo(PERMISSION); }
            else mob.delTattoo(PERMISSION);
            return "Thought Shield "+(option.equals("OPEN")?"allows":"blocks")+" thought reading.";
        default: return "Use 5E GOO [LINK <creature>|CONTEST <creature>|SPEAK <message>|CLEAR|RESTORE|SHIELD <OPEN|CLOSE>].";
        }
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Great Old One features require Warlock level 3 and the Great Old One Patron.";
        final List<String> spells=new ArrayList<>();
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(prepared(mob,spell.id)) spells.add(spell.name+" ["+spell.id+"]");
        return "Great Old One Spells: "+spells+"."
            +(level>=6?" Clairvoyant Combatant: "+(mob.findTattoo(CLAIRVOYANT)==null?"available":"spent")+".":"")
            +(level>=10?" Thought Shield: "+(blocksReading(mob)?"closed":"open")+".":"");
    }

    public static boolean briefSummon(final MOB caster)
    {
        final Cast cast=current(caster);
        return cast!=null && cast.thrall;
    }

    public static MOB aberration(final MOB caster)
    {
        final Cast cast=current(caster);
        if(cast==null || !cast.spell.id.equals(SUMMON)) return null;
        final MOB spirit=CMClass.getMOB("GenMob");
        if(spirit==null) return null;
        spirit.setSavable(false);
        spirit.setName("an aberrant spirit");
        spirit.setDisplayText("An aberrant spirit waits here.");
        spirit.addTattoo("CROWNFALL5E_TYPE:ABERRATION");
        spirit.basePhyStats().setLevel(level(caster));
        spirit.basePhyStats().setDamage(4+cast.slot);
        spirit.basePhyStats().setSensesMask(PhyStats.CAN_SEE_DARK);
        spirit.baseCharStats().setStat(CharStats.STAT_STRENGTH,16);
        spirit.baseCharStats().setStat(CharStats.STAT_DEXTERITY,15);
        spirit.baseState().setHitPoints(40+Math.max(0,cast.slot-4)*10);
        return spirit;
    }

    public static void summoned(final MOB caster, final MOB spirit, final Ability effect)
    {
        final Cast cast=current(caster);
        if(cast==null || !cast.spell.id.equals(SUMMON)) return;
        SUMMONS.put(spirit,new Summon(caster,cast.slot));
        if(cast.thrall)
        {
            effect.setStat("TICKDOWN",Long.toString((60000L+CMProps.getTickMillis()-1)/CMProps.getTickMillis()));
            final int charisma=Crownfall5eCombat.abilityModifier(caster.charStats().getStat(CharStats.STAT_CHARISMA));
            final int hp=level(caster)+charisma;
            Crownfall5eConditions.offerTemporary(spirit,hp);
            caster.tell("Create Thrall summons an aberration for one minute with "+hp+" temporary HP and no concentration.");
        }
    }

    static int spiritArmor(final MOB spirit)
    {
        final Summon summon=SUMMONS.get(spirit);
        return summon==null?-1:11+summon.slot;
    }

    static void spiritHit(final MOB spirit, final MOB target, final boolean critical)
    {
        final Summon summon=SUMMONS.get(spirit);
        if(summon==null || target.amDead() || spirit.location()!=target.location()) return;
        final MOB caster=summon.caster.get();
        if(level(caster)<14 || !Crownfall5eWarlockSpells.hexes(caster,target)) return;
        final long managed=Crownfall5eInitiative.encounterTurn(spirit);
        final long turn=managed>0?managed:-1-Crownfall5eActiveFeatures.round();
        synchronized(summon)
        {
            if(summon.lastTurn==turn) return;
            summon.lastTurn=turn;
        }
        psychicDamage(spirit,target,CMLib.dice().roll(critical?2:1,6,0),"Create Thrall");
    }
}
