package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.function.BooleanSupplier;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Items.interfaces.*;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMClass;

public final class Crownfall5eAberrant2024
{
    public static final String MIND="Spell_CrownfallMindSliver", ARMS="Spell_CrownfallArmsOfHadar";
    public static final String WHISPERS="Spell_CrownfallDissonantWhispers", SENDING="Spell_CrownfallSending";
    private static final String WARP="CROWNFALL2024_ABERRANT_WARP_SPENT";
    private static final ThreadLocal<MOB> PSIONIC=new ThreadLocal<>();
    private static final Map<MOB,Link> LINKS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Form> FORMS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Long> SLIVERS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Long> ARMS_REACTIONS=Collections.synchronizedMap(new WeakHashMap<>());
    private enum Mode { AQUATIC, FLIGHT, SIGHT, WORM }

    private static final class Link
    {
        final WeakReference<MOB> target;
        final long until;
        Link(final MOB target, final int minutes)
        {
            this.target=new WeakReference<>(target);
            until=System.nanoTime()+minutes*60_000_000_000L;
        }
    }

    private static final class Form
    {
        final EnumSet<Mode> modes;
        final long until=System.nanoTime()+600_000_000_000L;
        Form(final EnumSet<Mode> modes) { this.modes=modes; }
    }

    private Crownfall5eAberrant2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null)) return 0;
        final int level=Crownfall5eSorcerer2024.level(mob);
        return level>=3 && "ABERRANT".equals(Crownfall5eSubclasses.selected(mob))?level:0;
    }

    private static int required(final String id)
    {
        switch(id)
        {
        case MIND: case ARMS: case WHISPERS: case "Prayer_Calm": case "Spell_HearThoughts": return 3;
        case "Spell_StinkingCloud": case SENDING: return 5;
        case "Spell_Grease": case "Spell_SummonMonster": return 7;
        case "Spell_Telepathy": case "Spell_ForcefulHand": return 9;
        default: return Integer.MAX_VALUE;
        }
    }

    public static boolean alwaysPrepared(final MOB mob, final String id)
    {
        final int required=required(id);
        return required<Integer.MAX_VALUE && level(mob)>=required;
    }

    public static List<String> prepared(final MOB mob)
    {
        final int level=level(mob);
        final List<String> result=new ArrayList<>();
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(level>=required(spell.id)) result.add(spell.name+" ["+spell.id+"]");
        return result;
    }

    public static boolean eligible(final MOB mob, final Spell spell)
    {
        return spell!=null && spell.level>0 && level(mob)>=6 && alwaysPrepared(mob,spell.id);
    }

    public static boolean componentless(final MOB mob) { return mob!=null && PSIONIC.get()==mob; }

    public static int castCode(final MOB mob, final int code)
    {
        return componentless(mob)?code&~(CMMsg.MASK_HANDS|CMMsg.MASK_MOUTH|CMMsg.MASK_SOUND):Crownfall5eGreatOldOne2024.castCode(mob,code);
    }

    public static boolean cast(final MOB mob, final Spell spell, final BooleanSupplier invoke)
    {
        final int level=level(mob);
        synchronized(mob)
        {
            if(!eligible(mob,spell) || !Crownfall5eSorcerer2024.spend(mob,level,spell.level))
            {
                mob.tell("Psionic Sorcery requires "+spell.level+" available Sorcery Points.");
                return false;
            }
            final MOB previous=PSIONIC.get();
            boolean success=false;
            PSIONIC.set(mob);
            try
            {
                success=invoke.getAsBoolean();
                return success;
            }
            finally
            {
                if(previous==null) PSIONIC.remove();
                else PSIONIC.set(previous);
                if(!success) Crownfall5eSorcerer2024.restore(mob,level,spell.level);
            }
        }
    }

    public static void focusThoughts(final MOB mob)
    {
        final Thoughts effect=new Thoughts();
        effect.startTickDown(mob,mob,(int)Math.ceil(60000.0/com.planet_ink.coffee_mud.core.CMProps.getTickMillis())+1);
    }

    private static final class Thoughts extends com.planet_ink.coffee_mud.Abilities.StdAbility
    {
        @Override public String ID() { return "Spell_HearThoughts"; }
        @Override public String name() { return "Detect Thoughts"; }
        @Override public String displayText() { return "(Detecting thoughts)"; }
    }

    public static boolean psychicDefense(final MOB mob) { return level(mob)>=6; }
    public static void sliver(final MOB target) { SLIVERS.put(target,System.nanoTime()+6_000_000_000L); }

    public static int savePenalty(final MOB target)
    {
        final Long until=SLIVERS.remove(target);
        return until!=null && System.nanoTime()-until<0?CMLib.dice().roll(1,4,0):0;
    }

    public static void noReactions(final MOB target) { ARMS_REACTIONS.put(target,System.nanoTime()+6_000_000_000L); }

    static boolean reactionsBlocked(final MOB target)
    {
        final Long until=ARMS_REACTIONS.get(target);
        if(until==null) return false;
        if(System.nanoTime()-until<0) return true;
        ARMS_REACTIONS.remove(target,until);
        return false;
    }

    public static String link(final MOB mob, final MOB target, final boolean clear)
    {
        final int level=level(mob);
        if(level==0) return "Telepathic Speech requires Aberrant Sorcery.";
        if(clear) { LINKS.remove(mob); return "Your telepathic link ends."; }
        if(!Crownfall5eSpellcasting.inSpellRange(mob,target,6) || !CMLib.flags().canBeSeenBy(target,mob))
            return "Choose another visible creature within 30 feet.";
        if(Crownfall5eConditions.incapacitated(mob)) return "You cannot establish a link while incapacitated.";
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
            LINKS.put(mob,new Link(target,level));
            Crownfall5eClassSpell.spendBonus(mob,use);
        }
        target.tell(mob.name()+" opens a telepathic link. Reply with 5E ABERRANT SPEAK <message>.");
        return "Telepathic Speech links you to "+target.name()+" for "+level+" minutes.";
    }

    public static String speak(final MOB mob, final String message)
    {
        MOB peer=null;
        final long now=System.nanoTime();
        synchronized(LINKS)
        {
            LINKS.entrySet().removeIf(e->e.getValue().target.get()==null || now-e.getValue().until>=0);
            final Link own=LINKS.get(mob);
            if(own!=null) peer=own.target.get();
            else for(final Map.Entry<MOB,Link> entry:LINKS.entrySet())
                if(entry.getValue().target.get()==mob) { peer=entry.getKey(); break; }
        }
        if(peer==null || peer.amDead() || mob.location()==null || peer.location()==null
            || mob.location().getArea()!=peer.location().getArea()) return "You have no telepathic partner in range.";
        if(Crownfall5eConditions.downed(mob)) return "You cannot communicate while unconscious.";
        peer.tell(mob.name()+" says telepathically, '"+message+"'");
        return "You say telepathically to "+peer.name()+", '"+message+"'";
    }

    private static boolean adapted(final MOB mob, final Mode mode)
    {
        final Form form=FORMS.get(mob);
        return form!=null && System.nanoTime()-form.until<0 && form.modes.contains(mode);
    }

    public static boolean flying(final MOB mob) { return adapted(mob,Mode.FLIGHT); }
    public static boolean aquatic(final MOB mob) { return adapted(mob,Mode.AQUATIC); }
    public static boolean sight(final MOB mob, final MOB target)
    {
        return adapted(mob,Mode.SIGHT) && Crownfall5eSpellcasting.inSpellRange(mob,target,12);
    }

    public static void breathing(final MOB mob, final CharStats stats)
    {
        if(!aquatic(mob) || stats.getBreathables().length==0) return;
        final int[] prior=stats.getBreathables();
        final int[] water=Arrays.copyOf(prior,prior.length+2);
        water[prior.length]=RawMaterial.RESOURCE_FRESHWATER;
        water[prior.length+1]=RawMaterial.RESOURCE_SALTWATER;
        Arrays.sort(water);
        stats.setBreathables(water);
    }

    public static String reveal(final MOB mob, final List<String> choices)
    {
        final int level=level(mob);
        if(level<14) return "Revelation in Flesh requires Aberrant Sorcerer level 14.";
        final EnumSet<Mode> modes=EnumSet.noneOf(Mode.class);
        try
        {
            for(final String choice:choices)
                if(!modes.add(Mode.valueOf(choice.toUpperCase(Locale.ROOT)))) return "Choose each adaptation only once.";
        }
        catch(final IllegalArgumentException invalid) { return "Choose AQUATIC, FLIGHT, SIGHT, or WORM."; }
        if(modes.isEmpty()) return "Choose AQUATIC, FLIGHT, SIGHT, or WORM.";
        if(Crownfall5eConditions.incapacitated(mob)) return "You cannot transform while incapacitated.";
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
            if(!Crownfall5eSorcerer2024.spend(mob,level,modes.size())) return "You need one Sorcery Point per adaptation.";
            FORMS.put(mob,new Form(modes));
            Crownfall5eClassSpell.spendBonus(mob,use);
        }
        mob.recoverCharStats();
        mob.recoverPhyStats();
        return "Revelation in Flesh grants "+modes+" for ten minutes.";
    }

    public static String escape(final MOB mob)
    {
        if(!adapted(mob,Mode.WORM)) return "Wormlike Movement is not active.";
        final Ability hold=mob.fetchEffect("FighterGrappleSkill");
        if(hold==null || !hold.canBeUninvoked()) return "You have no supported nonmagical grapple to escape.";
        if(!Crownfall5eMovement.aberrantEscape(mob)) return "You need five feet of movement to escape.";
        hold.unInvoke();
        return "You slip free of the grapple.";
    }

    public static void tick(final MOB mob)
    {
        final Form form=FORMS.get(mob);
        if(form!=null && System.nanoTime()-form.until>=0 && FORMS.remove(mob,form))
        {
            mob.recoverCharStats();
            mob.recoverPhyStats();
        }
    }

    public static String warp(final MOB mob, final String direction)
    {
        final int level=level(mob);
        if(level<18) return "Warping Implosion requires Aberrant Sorcerer level 18.";
        if(direction.equalsIgnoreCase("RESTORE"))
        {
            synchronized(mob)
            {
                if(mob.findTattoo(WARP)==null) return "Warping Implosion is already available.";
                if(!Crownfall5eSorcerer2024.spend(mob,level,5)) return "You need five Sorcery Points.";
                mob.delTattoo(WARP);
                return "Warping Implosion is restored for five Sorcery Points.";
            }
        }
        if(mob.findTattoo(WARP)!=null) return "Warping Implosion refreshes on a long rest or with five Sorcery Points.";
        if(Crownfall5eConditions.incapacitated(mob)) return "You cannot warp while incapacitated.";
        final Room room=mob.location();
        final int exit=CMLib.directions().getGoodDirectionCode(direction);
        if(room==null || exit<0 || room.getRoomInDir(exit)==null || room.getExitInDir(exit)==null
            || !room.getExitInDir(exit).isOpen()) return "Choose a visible open adjacent exit.";
        final Room destination=room.getRoomInDir(exit);
        if(!CMLib.flags().canAccess(mob,destination) || !CMLib.flags().canBeSeenBy(destination,mob)) return "Choose a visible and reachable destination.";
        final List<MOB> targets=new ArrayList<>();
        for(final Enumeration<MOB> all=room.inhabitants();all.hasMoreElements();)
        {
            final MOB target=all.nextElement();
            if(Crownfall5eSpellcasting.inSpellRange(mob,target,6) && mob.mayIFight(target)) targets.add(target);
        }
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.MAGIC,true))
        {
            if(use==null) return null;
            final Ability transport=CMClass.getAbility("Spell_Teleport");
            final CMMsg leave=CMClass.getMsg(mob,room,transport,CMMsg.MSG_LEAVE|CMMsg.MASK_MAGIC,"<S-NAME> vanish(es) in a spatial collapse.");
            final CMMsg enter=CMClass.getMsg(mob,destination,transport,CMMsg.MSG_ENTER,"<S-NAME> emerge(s) from a spatial fold.");
            if(!room.okMessage(mob,leave) || !destination.okMessage(mob,enter) || enter.target()!=destination)
                return "Something blocks the teleport.";
            room.send(mob,leave);
            destination.bringMobHere(mob,false);
            destination.send(mob,enter);
            use.spend();
            Crownfall5eInitiative.leave(mob);
            mob.addTattoo(WARP);
        }
        final int dc=Crownfall5eSpellcasting.spellSaveDC("SORCERER",level,mob.charStats().getStat(CharStats.STAT_CHARISMA));
        final int damage=CMLib.dice().roll(3,10,0);
        for(final MOB target:targets)
        {
            if(target.location()!=room || target.amDead()) continue;
            final boolean saved=Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.STRENGTH,dc)>=dc;
            CMLib.combat().postDamage(mob,target,null,saved?damage/2:damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_JUSTICE,
                Weapon.TYPE_BURSTING,"The spatial collapse <DAMAGES> <T-NAME>.");
        }
        return "Warping Implosion collapses the space you left.";
    }

    static void rest(final MOB mob)
    {
        if(level(mob)>0) mob.delTattoo(WARP);
    }
}
