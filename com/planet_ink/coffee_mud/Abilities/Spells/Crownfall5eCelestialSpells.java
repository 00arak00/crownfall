package com.planet_ink.coffee_mud.Abilities.Spells;

import java.util.*;
import java.util.concurrent.TimeUnit;
import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Items.interfaces.*;
import com.planet_ink.coffee_mud.Libraries.*;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.*;
import com.planet_ink.coffee_mud.core.interfaces.*;

public final class Crownfall5eCelestialSpells extends Spell
{
    private final String id, title;

    private Crownfall5eCelestialSpells(final String id, final String title)
    {
        this.id=id;
        this.title=title;
        setProficiency(100);
    }

    public static Crownfall5eCelestialSpells create(final String id)
    {
        switch(id)
        {
        case Crownfall5eCelestial2024.BOLT: return new Crownfall5eCelestialSpells(id,"Guiding Bolt");
        case Crownfall5eCelestial2024.DAYLIGHT: return new Crownfall5eCelestialSpells(id,"Daylight");
        case Crownfall5eCelestial2024.GUARD: return new Crownfall5eCelestialSpells(id,"Guardian of Faith");
        default: return null;
        }
    }

    @Override public String ID() { return id; }
    @Override public String name() { return title; }
    @Override public int classificationCode()
    {
        return Ability.ACODE_SPELL|(id.equals(Crownfall5eCelestial2024.GUARD)?Ability.DOMAIN_CONJURATION:Ability.DOMAIN_EVOCATION);
    }

    public boolean cast(final MOB mob, final List<String> args, final int slot, final int dc, final int attack)
    {
        final Room room=mob.location();
        if(room==null) return false;
        if(id.equals(Crownfall5eCelestial2024.BOLT)) return bolt(mob,room,args,slot,attack);
        if(!args.isEmpty())
        {
            mob.tell(name()+" fills your current room. Cast without a target.");
            return false;
        }
        if(room.fetchEffect(id)!=null)
        {
            mob.tell(name()+" already affects this room.");
            return false;
        }
        final CMMsg cast=CMClass.getMsg(mob,null,this,CMMsg.MSG_CAST_VERBAL_SPELL,"<S-NAME> cast(s) "+title+".");
        if(!room.okMessage(mob,cast)) return false;
        room.send(mob,cast);
        final Zone zone=new Zone(id,title,dc);
        zone.setSavable(false);
        zone.startTickDown(mob,room,(int)((zone.duration+CMProps.getTickMillis()-1)/CMProps.getTickMillis()));
        room.recoverRoomStats();
        return room.fetchEffect(id)==zone;
    }

    private boolean bolt(final MOB caster, final Room room, final List<String> args, final int slot, final int attack)
    {
        final MOB target=args.isEmpty()?caster.getVictim():room.fetchInhabitant(String.join(" ",args));
        if(!Crownfall5eSpellcasting.inSpellRange(caster,target,24) || !caster.mayIFight(target)
            || !CMLib.flags().canBeSeenBy(target,caster))
        {
            caster.tell("Choose a visible foe within 120 feet for Guiding Bolt.");
            return false;
        }
        return Crownfall5eSpellcasting.withResolvedCombat(this,()->{
            final CMMsg cast=CMClass.getMsg(caster,target,this,CMMsg.MSG_CAST_ATTACK_VERBAL_SPELL,
                "<S-NAME> launch(es) a Guiding Bolt toward <T-NAMESELF>.");
            if(!room.okMessage(caster,cast)) return false;
            room.send(caster,cast);
            if(com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellThief.negates(caster,target)) return true;
            final int ac=Crownfall5eCombat.armorClass(target);
            final Crownfall5eWildMagic2024.Roll roll=Crownfall5eSpellcasting.attackRoll(caster,target,true,attack,ac);
            if(!Crownfall5eSpellcasting.attackLands(caster,target,roll.natural,attack+roll.modifier,ac))
            {
                caster.tell("Guiding Bolt misses "+target.name(caster)+".");
                return true;
            }
            final boolean critical=roll.natural==20;
            final int dice=(3+slot)*(critical?2:1);
            final int damage=CMLib.dice().roll(dice,6,0);
            if(CMLib.combat() instanceof MUDFight)
                ((MUDFight)CMLib.combat()).postSpellAttackDamage(caster,target,this,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_LASER,
                    Weapon.TYPE_LASERING,"Guiding Bolt <DAMAGES> <T-NAME>.",critical);
            else CMLib.combat().postDamage(caster,target,this,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_LASER,
                Weapon.TYPE_LASERING,"Guiding Bolt <DAMAGES> <T-NAME>.");
            if(!target.amDead()) Crownfall5eCelestial2024.guide(caster,target);
            return true;
        });
    }

    public static boolean revivify(final MOB mob, final Ability ability, final List<String> args, final boolean intervention)
    {
        final Room room=mob.location();
        final Item body=room==null || args.isEmpty()?null:room.findItem(String.join(" ",args));
        if(!(body instanceof DeadBody) || !CMLib.flags().canBeSeenBy(body,mob))
        {
            mob.tell("Choose the visible body of a creature that died within the last minute.");
            return false;
        }
        final long age=System.currentTimeMillis()-((DeadBody)body).getTimeOfDeath();
        if(age<0 || age>60000L)
        {
            mob.tell("Revivify must be cast within one minute of death.");
            return false;
        }
        return ability.invoke(mob,args,body,intervention,0);
    }

    public static void tickGuardian(final MOB target, final long ownedTurn)
    {
        if(ownedTurn<0 || target.location()==null) return;
        final Ability effect=target.location().fetchEffect(Crownfall5eCelestial2024.GUARD);
        if(effect instanceof Zone) ((Zone)effect).strike(target,ownedTurn);
    }

    private static final class Zone extends StdAbility
    {
        final String id, title;
        final int dc;
        final long duration, expires;
        final Map<MOB,Long> hitTurns=new WeakHashMap<>();
        private int remaining=60;

        Zone(final String id, final String title, final int dc)
        {
            this.id=id;
            this.title=title;
            this.dc=dc;
            duration=TimeUnit.HOURS.toMillis(guardian()?8:1);
            expires=System.currentTimeMillis()+duration;
        }

        @Override public String ID() { return id; }
        @Override public String name() { return title; }
        @Override public String displayText() { return "("+title+")"; }
        @Override public int classificationCode() { return Ability.ACODE_SPELL|Ability.DOMAIN_EVOCATION; }
        private boolean guardian() { return Crownfall5eCelestial2024.GUARD.equals(id); }

        @Override public void affectPhyStats(final Physical host, final PhyStats stats)
        {
            if(!guardian()) stats.setDisposition((stats.disposition()&~PhyStats.IS_DARK)|PhyStats.IS_LIGHTSOURCE);
        }

        @Override public void executeMsg(final Environmental host, final CMMsg msg)
        {
            super.executeMsg(host,msg);
            if(!guardian() || msg.source()==null) return;
            final int code=msg.sourceMinor();
            if(code==CMMsg.TYP_ENTER || code==CMMsg.TYP_ADVANCE || code==CMMsg.TYP_RETREAT)
                strike(msg.source(),Crownfall5eInitiative.ownedTurn(msg.source()));
        }

        void strike(final MOB target, final long ownedTurn)
        {
            final MOB owner=invoker();
            if(owner==null || target==owner || target.amDead() || target.amDestroyed() || target.location()!=affecting()
                || System.currentTimeMillis()>=expires || !owner.mayIFight(target)
                || !Crownfall5eCelestial2024.guardianEnemy(owner,target) || Crownfall5eMobTopple2024.range(owner,target)>1) return;
            final long turn=Crownfall5eCelestial2024.guardianTurn(target,ownedTurn);
            synchronized(this)
            {
                if(remaining<=0 || Long.valueOf(turn).equals(hitTurns.get(target))) return;
                hitTurns.put(target,turn);
            }
            final boolean saved=Crownfall5eSpellcasting.rollSaveAgainstSpell(target,SavingThrow.DEXTERITY,dc,false,false)>=dc;
            final int amount;
            synchronized(this)
            {
                amount=Math.min(remaining,saved?10:20);
                remaining-=amount;
            }
            if(amount>0)
                Crownfall5eSpellcasting.withResolvedCombat(this,()->{
                    CMLib.combat().postDamage(owner,target,this,amount,CMMsg.MASK_ALWAYS|CMMsg.TYP_LASER,Weapon.TYPE_LASERING,
                        "Guardian of Faith <DAMAGES> <T-NAME>.");
                    return true;
                });
            if(remaining<=0) unInvoke();
        }

        @Override public void unInvoke()
        {
            final Physical physical=affecting();
            super.unInvoke();
            if(physical instanceof Room) ((Room)physical).recoverRoomStats();
        }
    }
}
