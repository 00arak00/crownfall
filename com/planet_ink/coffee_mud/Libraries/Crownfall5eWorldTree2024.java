package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.*;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Exits.interfaces.Exit;
import com.planet_ink.coffee_mud.Items.interfaces.*;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWeaponMastery2024.Mastery;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.*;
import com.planet_ink.coffee_mud.core.interfaces.Rideable;

public final class Crownfall5eWorldTree2024
{
    private static final Map<MOB,Rage> RAGES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,WeakReference<MOB>> GIFTS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Branch> BRANCHES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Mastery> ROOTS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,Long> STARTS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<MOB> WILLING=Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<>()));
    private static final Set<String> EXTENDED_WEAPONS=Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "BATTLEAXE","GLAIVE","GREATAXE","GREATSWORD","HALBERD","LANCE","LONGSWORD","MAUL","PIKE",
        "QUARTERSTAFF","SPEAR","TRIDENT","WAR PICK","WARHAMMER")));

    private static final class Rage
    {
        final Set<MOB> recipients=Collections.newSetFromMap(new WeakHashMap<>());
        boolean ended;
        volatile boolean farUsed;
    }

    private static final class Branch
    {
        final WeakReference<MOB> target;
        final boolean stop;

        Branch(final MOB target, final boolean stop)
        {
            this.target=new WeakReference<>(target);
            this.stop=stop;
        }
    }

    private Crownfall5eWorldTree2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || (mob.isMonster() && mob.playerStats()==null) || !"WORLD_TREE".equals(Crownfall5eSubclasses.selected(mob))) return 0;
        final int level=Crownfall5eBarbarian2024.level(mob);
        return level>=3?level:0;
    }

    static int vitality(final int level) { return level>=3?level:0; }
    static int giftDice(final int level) { return level>=3?Crownfall5eFeatures.rageDamage(level):0; }

    static int branchesDC(final int level, final int strength)
    {
        return 8+Crownfall5eCombat.proficiencyBonus(level)+Crownfall5eCombat.abilityModifier(strength);
    }

    static void beginRage(final MOB mob)
    {
        final int hp=vitality(level(mob));
        if(hp==0) return;
        endRage(mob);
        RAGES.put(mob,new Rage());
        final long owned=Crownfall5eInitiative.ownedTurn(mob);
        STARTS.put(mob,owned>0?owned:-1-Crownfall5eActiveFeatures.round());
        Crownfall5eConditions.offerTemporary(mob,hp);
        mob.tell("Vitality Surge offers "+hp+" temporary HP.");
    }

    public static void endRage(final MOB mob)
    {
        final Rage rage=RAGES.remove(mob);
        if(rage==null) return;
        final List<MOB> recipients;
        synchronized(rage)
        {
            rage.ended=true;
            recipients=new ArrayList<>(rage.recipients);
            rage.recipients.clear();
        }
        for(final MOB recipient:recipients) Crownfall5eConditions.clearTemporary(recipient,rage);
    }

    private static Rage active(final MOB mob)
    {
        final Rage rage=RAGES.get(mob);
        return rage!=null && Crownfall5eActiveFeatures.isRaging(mob)?rage:null;
    }

    static void tick(final MOB mob, final long ownedTurn)
    {
        if(RAGES.containsKey(mob) && active(mob)==null) endRage(mob);
        if(ownedTurn>=0) startTurn(mob,ownedTurn);
    }

    static void startTurn(final MOB mob, final long ownedTurn)
    {
        if(RAGES.isEmpty() || mob==null || mob.amDead() || mob.location()==null || ownedTurn<0
            || (ownedTurn>0 && Crownfall5eInitiative.ownedTurn(mob)!=ownedTurn)) return;
        final long turn=ownedTurn>0?ownedTurn:-1-Crownfall5eActiveFeatures.round();
        synchronized(STARTS)
        {
            if(Long.valueOf(turn).equals(STARTS.get(mob))) return;
            STARTS.put(mob,turn);
        }
        if(ownedTurn>0)
        {
            for(final MOB source:Crownfall5eInitiative.opponentsInRoom(mob)) tryBranches(source,mob);
        }
        final Rage rage=active(mob);
        final WeakReference<MOB> chosen=GIFTS.get(mob);
        final MOB target=chosen==null?null:chosen.get();
        if(rage==null || !nearby(mob,target,1) || Crownfall5eConditions.incapacitated(mob)
            || (ownedTurn>0 && Crownfall5eInitiative.ownedTurn(mob)!=ownedTurn)) return;
        final int dice=giftDice(level(mob));
        if(dice==0) return;
        final int hp=CMLib.dice().roll(dice,6,0);
        synchronized(rage)
        {
            if(rage.ended) return;
            if(Crownfall5eConditions.offerTemporary(target,hp,rage)) rage.recipients.add(target);
        }
        mob.tell("Life-Giving Force offers "+hp+" temporary HP to "+target.name(mob)+".");
    }

    private static boolean nearby(final MOB owner, final MOB target, final int range)
    {
        return target!=null && !target.amDestroyed() && Crownfall5eSpellcasting.inSpellRange(owner,target,range);
    }

    public static String gift(final MOB mob, final MOB target, final boolean clear)
    {
        if(level(mob)==0) return status(mob);
        if(clear)
        {
            GIFTS.remove(mob);
            return "Life-Giving Force recipient cleared.";
        }
        if(!nearby(mob,target,1)) return "Choose another creature within 10 feet for Life-Giving Force.";
        GIFTS.put(mob,new WeakReference<>(target));
        return "Life-Giving Force will offer temporary HP to "+target.name(mob)+" at the start of your Raging turns.";
    }

    public static String branches(final MOB mob, final MOB target, final String option)
    {
        if(level(mob)<6) return "Branches of the Tree requires World Tree Barbarian level 6.";
        if(option.equals("OFF"))
        {
            BRANCHES.remove(mob);
            return "Branches of the Tree declaration cleared.";
        }
        if(!nearby(mob,target,5) || !CMLib.flags().canBeSeenBy(target,mob)) return "Choose a visible creature within 30 feet.";
        BRANCHES.put(mob,new Branch(target,option.equals("HOLD")));
        return "Branches of the Tree readied for "+target.name(mob)+".";
    }

    private static void tryBranches(final MOB source, final MOB target)
    {
        final Branch plan=BRANCHES.get(source);
        if(plan==null || plan.target.get()!=target || active(source)==null || level(source)<6
            || !nearby(source,target,5) || !CMLib.flags().canBeSeenBy(target,source)
            || !Crownfall5eMobMovementMastery2024.canPullTogether(source,target)
            || Crownfall5eConditions.incapacitated(source)) return;
        try(final Use reaction=Crownfall5eInitiative.reserve(source,Cost.REACTION,false))
        {
            if(reaction==null || !reaction.managed() || !Crownfall5eInitiative.atTurnStart(target)) return;
            if(!BRANCHES.remove(source,plan)) return;
            reaction.spend();
            final int dc=branchesDC(level(source),source.charStats().getStat(CharStats.STAT_STRENGTH));
            if(Crownfall5eSpellcasting.rollSpellSave(target,Crownfall5eCombat.SavingThrow.STRENGTH,dc)>=dc)
            {
                source.tell(target.name(source)+" resists Branches of the Tree.");
                return;
            }
            if(Crownfall5eMobMovementMastery2024.pullTogether(source,target))
            {
                final Crownfall5eMovement.Allowance movement=plan.stop?Crownfall5eInitiative.movement(target):null;
                final boolean stopped=movement!=null && movement.lockSpeed();
                source.tell("Branches of the Tree teleport "+target.name(source)+" next to you"+(stopped?" and reduce their Speed to 0.":"."));
            }
        }
    }

    static boolean extendedWeapon(final String weapon)
    {
        return EXTENDED_WEAPONS.contains(Crownfall5eMasteryChoices2024.canonical(weapon));
    }

    public static int reachBonus(final MOB mob, final Item item)
    {
        return item instanceof Weapon && extendedWeapon(item.ID()) && level(mob)>=10 && Crownfall5eInitiative.ownedTurn(mob)>=0?2:0;
    }

    public static String roots(final MOB mob, final String option)
    {
        if(level(mob)<10) return "Battering Roots requires World Tree Barbarian level 10.";
        switch(option)
        {
        case "PUSH": case "TOPPLE":
            ROOTS.put(mob,Mastery.valueOf(option));
            return "Battering Roots will attempt "+option+" on eligible hits.";
        case "OFF":
            ROOTS.remove(mob);
            return "Battering Roots extra mastery is off.";
        default: return "Choose PUSH, TOPPLE, or OFF.";
        }
    }

    static void rootsHit(final MOB source, final MOB target, final Weapon weapon, final int modifier)
    {
        final Mastery extra=ROOTS.get(source);
        if(extra==null || reachBonus(source,weapon)==0 || extra==Crownfall5eMobMastery2024.selected(source,weapon)) return;
        if(extra==Mastery.PUSH) Crownfall5eMobMovementMastery2024.onHit(source,target,weapon,extra,true);
        else Crownfall5eMobTopple2024.onHit(source,target,weapon,modifier);
    }

    public static String willingly(final MOB mob, final boolean enabled)
    {
        if(enabled) WILLING.add(mob);
        else WILLING.remove(mob);
        return "Consent to Travel along the Tree is "+(enabled?"on.":"off.");
    }

    private static boolean riders(final MOB mob)
    {
        return mob.riding()!=null || (mob instanceof Rideable && ((Rideable)mob).numRiders()>0);
    }

    static int limit(final boolean far) { return far?150:60; }

    private static final class Trip
    {
        final Room origin, destination;
        final List<MOB> travellers=new ArrayList<>();
        final List<CMMsg> leaving=new ArrayList<>(), entering=new ArrayList<>();

        Trip(final MOB mob, final String direction, final boolean far, final String names)
        {
            origin=mob.location();
            final String[] route=direction.split(":",-1);
            final int dir=CMLib.directions().getGoodDirectionCode(route[0]);
            int steps=1;
            if(route.length==2)
            {
                try { steps=Integer.parseInt(route[1]); }
                catch(final NumberFormatException invalid) { steps=0; }
            }
            if(origin==null || dir<0 || route.length>2 || steps<1 || steps>30)
                throw new IllegalArgumentException("Choose a direction, optionally followed by :<number of rooms>.");
            int feet=0;
            Room room=origin;
            final Set<Room> visited=new HashSet<>();
            visited.add(origin);
            for(int i=0;i<steps;i++)
            {
                final Exit exit=room.getExitInDir(dir);
                final Room next=room.getRoomInDir(dir);
                feet+=Math.max(1,room.maxRange())*Crownfall5eMovementMastery2024.FEET_PER_STEP;
                if(feet>limit(far) || exit==null || next==null || !exit.isOpen() || !visited.add(next)
                    || !CMLib.flags().canBeSeenBy(exit,mob) || !CMLib.flags().canAccess(mob,next) || !CMLib.flags().canBeSeenBy(next,mob))
                    throw new IllegalArgumentException("Choose a visible destination through open exits within "+limit(far)+" feet.");
                room=next;
            }
            destination=room;
            travellers.add(mob);
            if(!names.isEmpty())
            {
                final Set<MOB> group=mob.getGroupMembers(new HashSet<MOB>());
                for(final String name:names.split("\\+",-1))
                {
                    final MOB ally=name.trim().isEmpty()?null:origin.fetchInhabitant(name.trim());
                    if(!far || !nearby(mob,ally,1) || !group.contains(ally)
                        || !(WILLING.contains(ally) || (ally.isMonster() && ally.amFollowing()==mob))
                        || !CMLib.flags().canAccess(ally,destination))
                        throw new IllegalArgumentException("Choose willing group members within 10 feet. Players can use 5E WORLDTREE FOLLOW ON.");
                    if(!travellers.contains(ally)) travellers.add(ally);
                }
            }
            if(travellers.size()>7) throw new IllegalArgumentException("Travel can bring up to six other creatures.");
            if(travellers.stream().anyMatch(Crownfall5eWorldTree2024::riders))
                throw new IllegalArgumentException("Dismount before travelling along the Tree.");
        }

        boolean approve()
        {
            for(final MOB traveller:travellers)
            {
                final CMMsg leave=CMClass.getMsg(traveller,origin,null,CMMsg.MSG_LEAVE|CMMsg.MASK_MAGIC,"<S-NAME> disappear(s) among spectral branches.");
                final CMMsg enter=CMClass.getMsg(traveller,destination,null,CMMsg.MSG_ENTER|CMMsg.MASK_MAGIC,"<S-NAME> emerge(s) from spectral branches.");
                if(!origin.okMessage(traveller,leave) || !destination.okMessage(traveller,enter) || enter.target()!=destination)
                    return false;
                leaving.add(leave);
                entering.add(enter);
            }
            return travellers.stream().allMatch(mob->!mob.amDead() && !mob.amDestroyed() && mob.location()==origin);
        }

        void move()
        {
            for(int i=0;i<travellers.size();i++)
            {
                final MOB mob=travellers.get(i);
                if(mob.location()!=origin || mob.amDead()) continue;
                if(RAGES.containsKey(mob)) STARTS.put(mob,-1-Crownfall5eActiveFeatures.round());
                Crownfall5eActiveFeatures.beforeTreeTravel(mob);
                origin.send(mob,leaving.get(i));
                destination.bringMobHere(mob,false);
                destination.send(mob,entering.get(i));
            }
        }
    }

    public static String travel(final MOB mob, final String direction, final boolean far, final String names, final boolean activate)
    {
        if(level(mob)<14) return "Travel along the Tree requires World Tree Barbarian level 14.";
        final boolean raging=Crownfall5eActiveFeatures.isRaging(mob);
        if(activate==raging) return activate?"You are already raging. Use 5E WORLDTREE TRAVEL.":"Enter Rage before travelling along the Tree.";
        if(Crownfall5eConditions.incapacitated(mob) || !CMLib.flags().isAliveAwakeMobile(mob,true))
            return "You cannot travel along the Tree while incapacitated.";
        final Trip trip;
        try { trip=new Trip(mob,direction,far,names); }
        catch(final IllegalArgumentException invalid) { return invalid.getMessage(); }
        if(activate)
        {
            final String entered=Crownfall5eActiveFeatures.activateRage(mob);
            if(!Crownfall5eActiveFeatures.isRaging(mob)) return entered;
            mob.tell(entered);
            return completeTravel(mob,trip,far);
        }
        try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
            final String result=completeTravel(mob,trip,far);
            if(mob.location()==trip.destination) Crownfall5eClassSpell.spendBonus(mob,use);
            return result;
        }
    }

    private static String completeTravel(final MOB mob, final Trip trip, final boolean far)
    {
        final Rage rage=active(mob);
        if(rage==null) return "Your Rage has ended.";
        if(far && rage.farUsed) return "Extended Travel along the Tree is available once per Rage.";
        if(!trip.approve()) return "Something blocks Travel along the Tree.";
        synchronized(rage)
        {
            if(rage.ended) return "Your Rage has ended.";
            if(far && rage.farUsed) return "Extended Travel along the Tree is available once per Rage.";
            if(far) rage.farUsed=true;
        }
        if(Crownfall5eInitiative.enrolled(mob))
            synchronized(mob) { Crownfall5eActiveFeatures.timing(mob).spendBonus(Crownfall5eActiveFeatures.round()); }
        trip.move();
        return "Travel along the Tree carries you to "+trip.destination.displayText(mob)+".";
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "World Tree features require Barbarian level 3 and Path of the World Tree.";
        final Rage rage=active(mob);
        final WeakReference<MOB> chosen=GIFTS.get(mob);
        final MOB target=chosen==null?null:chosen.get();
        return "Vitality Surge: "+vitality(level)+" temporary HP. Life-Giving Force: "+giftDice(level)+"d6"
            +(target==null?".":" for "+target.name(mob)+".")
            +(level>=6?" Branches of the Tree: "+(BRANCHES.containsKey(mob)?"readied":"off")+".":"")
            +(level>=10?" Battering Roots: "+(ROOTS.containsKey(mob)?ROOTS.get(mob):"extra mastery off")+".":"")
            +(level>=14?" Extended Travel: "+(rage==null?"requires Rage":rage.farUsed?"used":"available")+".":"");
    }
}
