package com.planet_ink.coffee_mud.Abilities.Spells;

import java.lang.ref.WeakReference;
import java.util.*;
import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.RawMaterial;
import com.planet_ink.coffee_mud.Libraries.*;
import com.planet_ink.coffee_mud.Libraries.interfaces.TrackingLibrary.TrackingFlag;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.*;
import com.planet_ink.coffee_mud.core.interfaces.*;

public final class Crownfall5eWildRitual extends StdAbility
{
    private enum Fact { SETTLEMENTS, PORTALS, CREATURE, PLANT, MINERAL, BEAST, WATER }
    private final String id;

    private Crownfall5eWildRitual(final String id) { this.id=id; setSavable(false); }

    public static Ability create(final String id) { return new Crownfall5eWildRitual(id); }
    @Override public String ID() { return id; }
    @Override public String name() { return ID().equals(Crownfall5eWildHeart2024.BEAST)?"Beast Sense":"Commune with Nature"; }
    @Override public int classificationCode() { return Ability.ACODE_SPELL|Ability.DOMAIN_DIVINATION; }

    private static boolean beast(final MOB target)
    {
        return CMLib.flags().isAnAnimal(target) || target.findTattoo("CROWNFALL5E_TYPE:BEAST")!=null;
    }

    private static MOB subject(final MOB mob, final List<String> args)
    {
        final Room room=mob.location();
        if(room==null || args.isEmpty()) return null;
        final MOB target=room.fetchInhabitant(String.join(" ",args));
        return target!=null && target!=mob && !target.amDead() && !target.amDestroyed() && beast(target)
            && Crownfall5eMobTopple2024.range(mob,target)<=0 && CMLib.flags().canBeSeenBy(target,mob)
            && (target.amFollowing()==mob || mob.getGroupMembers(new HashSet<MOB>()).contains(target))?target:null;
    }

    private static boolean cave(final Room room) { return room.domainType()==Room.DOMAIN_INDOORS_CAVE; }

    private static boolean natural(final Room room)
    {
        return room!=null && (cave(room) || ((room.domainType()&Room.INDOORS)==0 && room.domainType()!=Room.DOMAIN_OUTDOORS_CITY));
    }

    private static List<Fact> facts(final List<String> args)
    {
        if(args.isEmpty()) return Arrays.asList(Fact.SETTLEMENTS,Fact.WATER,Fact.BEAST);
        final Set<Fact> selected=new LinkedHashSet<>();
        for(final String arg:String.join(" ",args).split("[+ ,]+"))
        {
            try { selected.add(Fact.valueOf(arg.toUpperCase(Locale.ROOT))); }
            catch(final IllegalArgumentException invalid) { return Collections.emptyList(); }
        }
        if(selected.size()!=3) return Collections.emptyList();
        int common=0;
        for(final Fact fact:selected) if(fact==Fact.PLANT || fact==Fact.MINERAL || fact==Fact.BEAST) common++;
        return common<=1?new ArrayList<>(selected):Collections.emptyList();
    }

    public static String validate(final MOB mob, final String id, final List<String> args)
    {
        if(id.equals(Crownfall5eWildHeart2024.BEAST) && subject(mob,args)==null)
            return "Beast Sense needs an adjacent, willing beast following you or in your group.";
        if(id.equals(Crownfall5eWildHeart2024.NATURE))
        {
            if(!natural(mob.location())) return "Commune with Nature requires wilderness or a natural cave.";
            if(facts(args).isEmpty())
                return "Choose three facts: SETTLEMENTS, PORTALS, CREATURE, WATER, and at most one of PLANT, MINERAL, or BEAST.";
        }
        return null;
    }

    @Override public boolean invoke(final MOB mob, final List<String> args, final Physical ignored, final boolean auto, final int asLevel)
    {
        final String error=validate(mob,id,args);
        if(error!=null)
        {
            mob.tell(error);
            return false;
        }
        final Room room=mob.location();
        final MOB target=id.equals(Crownfall5eWildHeart2024.BEAST)?subject(mob,args):null;
        if(room==null || (id.equals(Crownfall5eWildHeart2024.BEAST) && target==null)) return false;
        final CMMsg magic=CMClass.getMsg(mob,target,this,CMMsg.MSG_CAST_SOMANTIC_SPELL,"<S-NAME> complete(s) a "+name()+" ritual.");
        if(!room.okMessage(mob,magic)) return false;
        room.send(mob,magic);
        if(target==null)
        {
            commune(mob,room,facts(args));
            return true;
        }
        final Link link=new Link(target);
        final int ticks=(int)((3600000L+CMProps.getTickMillis()-1)/CMProps.getTickMillis());
        link.startTickDown(mob,mob,ticks);
        if(mob.fetchEffect(id)!=link) return false;
        final Relay relay=new Relay(mob,link);
        relay.startTickDown(mob,target,ticks);
        link.relay=relay;
        mob.tell("Beast Sense links you to "+target.name(mob)+". Use 5E WILDHEART SENSE for a view.");
        return true;
    }

    public static String sense(final MOB caster)
    {
        Crownfall5eConcentration.refresh(caster);
        final Ability active=caster.fetchEffect(Crownfall5eWildHeart2024.BEAST);
        if(!(active instanceof Link)) return "You have no active Beast Sense link.";
        final Link link=(Link)active;
        final MOB beast=link.beast.get();
        if(beast==null || beast.amDead() || beast.amDestroyed() || beast.location()==null)
        {
            link.unInvoke();
            return "Your Beast Sense link ends.";
        }
        final Room room=beast.location();
        if(!CMLib.flags().canAccess(caster,room) || !CMLib.flags().canBeSeenBy(room,beast))
            return "Your beast cannot see its surroundings.";
        final List<String> visible=new ArrayList<>();
        for(final Enumeration<MOB> all=room.inhabitants();all.hasMoreElements();)
        {
            final MOB other=all.nextElement();
            if(other!=beast && CMLib.flags().canBeSeenBy(other,beast)) visible.add(other.name(beast));
        }
        return "Through "+beast.name(caster)+" you see "+room.displayText(beast)+"."
            +(visible.isEmpty()?"":" Creatures in view: "+String.join(", ",visible)+".");
    }

    private static final class Link extends StdAbility
    {
        final WeakReference<MOB> beast;
        Relay relay;

        Link(final MOB beast)
        {
            this.beast=new WeakReference<>(beast);
            setSavable(false);
        }

        @Override public String ID() { return Crownfall5eWildHeart2024.BEAST; }
        @Override public String name() { return "Beast Sense"; }
        @Override public String displayText() { return "(Beast Sense)"; }
        @Override public int classificationCode() { return Ability.ACODE_SPELL|Ability.DOMAIN_DIVINATION; }

        @Override public void unInvoke()
        {
            super.unInvoke();
            if(relay!=null) relay.unInvoke();
        }
    }

    private static final class Relay extends StdAbility
    {
        final String id;
        final WeakReference<MOB> caster;
        final WeakReference<Link> link;

        Relay(final MOB caster, final Link link)
        {
            id="CrownfallBeastSenseRelay:"+caster.Name();
            this.caster=new WeakReference<>(caster);
            this.link=new WeakReference<>(link);
            setSavable(false);
        }

        @Override public String ID() { return id; }

        @Override public void executeMsg(final Environmental host, final CMMsg msg)
        {
            super.executeMsg(host,msg);
            final MOB viewer=caster.get();
            final Link active=link.get();
            if(viewer==null || active==null || !(affecting() instanceof MOB) || viewer.fetchEffect(active.ID())!=active
                || msg.othersMessage()==null || !msg.othersMajor(CMMsg.MASK_SOUND)) return;
            final MOB beast=(MOB)affecting();
            if(beast.location()==null || viewer.location()==beast.location() || !CMLib.flags().canAccess(viewer,beast.location())
                || msg.source().location()!=beast.location()) return;
            final boolean audible=msg.sourceMinor()==CMMsg.TYP_SPEAK?CMLib.flags().canBeHeardSpeakingBy(msg.source(),beast)
                :CMLib.flags().canBeHeardMovingBy(msg.source(),beast);
            if(audible)
                viewer.tell("Through Beast Sense you hear: "+CMLib.coffeeFilter().fullOutFilter(viewer.session(),beast,
                    msg.source(),msg.target(),msg.tool(),msg.othersMessage(),false));
        }
    }

    private static boolean water(final int domain)
    {
        return domain==Room.DOMAIN_OUTDOORS_WATERSURFACE || domain==Room.DOMAIN_INDOORS_WATERSURFACE
            || domain==Room.DOMAIN_OUTDOORS_UNDERWATER || domain==Room.DOMAIN_INDOORS_UNDERWATER;
    }

    private static boolean portal(final Room room)
    {
        for(int direction=0;direction<room.rawDoors().length;direction++)
            if(room.getExitInDir(direction)!=null && room.getExitInDir(direction).ID().toLowerCase(Locale.ROOT).contains("portal")) return true;
        for(int i=0;i<room.numItems();i++)
        {
            final Item item=room.getItem(i);
            if(item!=null && item.ID().toLowerCase(Locale.ROOT).contains("portal")) return true;
        }
        return false;
    }

    private static boolean unusual(final MOB mob)
    {
        if(mob.phyStats().level()<10 || mob.amDead()) return false;
        if(CMLib.flags().isUndead(mob)) return true;
        final String category=mob.charStats().getMyRace().racialCategory().toUpperCase(Locale.ROOT);
        switch(category)
        {
        case "CELESTIAL": case "ELEMENTAL": case "FEY": case "FAERIE": case "FIEND": case "DEMON": case "DEVIL": return true;
        default:
            for(final String type:new String[]{"CELESTIAL","ELEMENTAL","FEY","FIEND"})
                if(mob.findTattoo("CROWNFALL5E_TYPE:"+type)!=null) return true;
            return false;
        }
    }

    private static String report(final MOB caster, final List<Room> rooms, final Fact fact)
    {
        final Set<String> locations=new LinkedHashSet<>();
        final Map<String,Integer> prevalence=new LinkedHashMap<>();
        for(final Room room:rooms)
        {
            final int domain=room.domainType();
            switch(fact)
            {
            case SETTLEMENTS:
                if(domain==Room.DOMAIN_OUTDOORS_CITY) locations.add(room.displayText(caster));
                break;
            case WATER:
                if(water(domain)) locations.add(room.displayText(caster));
                break;
            case PORTALS:
                if(portal(room)) locations.add(room.displayText(caster));
                break;
            case CREATURE: case BEAST:
                for(final Enumeration<MOB> all=room.inhabitants();all.hasMoreElements();)
                {
                    final MOB creature=all.nextElement();
                    if(fact==Fact.CREATURE && unusual(creature)) return "a powerful creature at "+room.displayText(caster);
                    if(fact==Fact.BEAST && !creature.amDead() && beast(creature))
                        prevalence.merge(creature.charStats().getMyRace().name(),1,Integer::sum);
                }
                break;
            case PLANT: case MINERAL:
                final int material=room.myResource()&RawMaterial.MATERIAL_MASK;
                if(fact==Fact.PLANT?material==RawMaterial.MATERIAL_VEGETATION
                    :material==RawMaterial.MATERIAL_ROCK || material==RawMaterial.MATERIAL_METAL || material==RawMaterial.MATERIAL_MITHRIL)
                    prevalence.merge(RawMaterial.CODES.NAME(room.myResource()),1,Integer::sum);
                break;
            default: break;
            }
            if(locations.size()>=5) break;
        }
        if(!locations.isEmpty()) return String.join("; ",locations);
        if(!prevalence.isEmpty()) return Collections.max(prevalence.entrySet(),Map.Entry.comparingByValue()).getKey();
        return "none sensed in the mapped area";
    }

    private static void commune(final MOB caster, final Room origin, final List<Fact> facts)
    {
        final List<Room> rooms=new ArrayList<>(CMLib.tracking().getRadiantRooms(origin,
            CMLib.tracking().newFlags().plus(TrackingFlag.AREAONLY),cave(origin)?12:30));
        rooms.removeIf(room->!CMLib.flags().canAccess(caster,room));
        for(final Fact fact:facts) caster.tell("Nature reveals "+fact.name().toLowerCase(Locale.ROOT)+": "+report(caster,rooms,fact)+".");
    }
}
