package com.planet_ink.coffee_mud.Abilities.Spells;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eConditions;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eEvoker2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDraconic2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMetamagic;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMonkDefense;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMobTopple2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellcasting;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellThief;
import com.planet_ink.coffee_mud.Libraries.MUDFight;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;

/** Native casting authorization with explicit Crownfall spell attacks, saves, and damage rolls. */
public abstract class Crownfall5eCombatSpell extends Spell
{
    protected final boolean resolvedCasting(final MOB caster, final List<String> args, final List<MOB> targets,
                                            final List<MOB> unprotected)
    {
        final Room room=caster.location();
        if(room==null || targets.isEmpty()) return false;
        final List<CMMsg> messages=new ArrayList<>();
        final String castMessage=Crownfall5eMetamagic.subtle(caster)?null:"<S-NAME> cast(s) "+name()+".";
        for(final MOB target:unprotected)
        {
            if(!caster.mayIFight(target)) return false;
            final CMMsg message=CMClass.getMsg(caster,target,this,Crownfall5eMetamagic.castCode(caster,somaticCastCode(caster,target,false)),
                messages.isEmpty()?castMessage:null);
            if(!room.okMessage(caster,message)) return false;
            messages.add(message);
        }
        if(messages.isEmpty())
        {
            final CMMsg message=CMClass.getMsg(caster,null,this,Crownfall5eMetamagic.castCode(caster,CMMsg.MSG_CAST_SOMANTIC_SPELL),castMessage);
            if(!room.okMessage(caster,message)) return false;
            messages.add(message);
        }
        final MOB first=targets.get(0);
        if(!super.invoke(caster,args,first,false,0)) return false;
        if(!proficiencyCheck(caster,0,false))
            return maliciousFizzle(caster,first,"<S-NAME> fail(s) to finish the spell.");
        invoker=caster;
        Crownfall5eEvoker2024.reportProtection(caster);
        for(final CMMsg msg:messages)
            if(caster.location()==room && (msg.target()==null || ((MOB)msg.target()).location()==room))
                room.send(caster,msg);
        return true;
    }

    protected final List<MOB> namedTargets(final MOB caster, final List<String> args, final int range, final int radius)
    {
        final String names=String.join(" ",args).trim();
        final List<MOB> targets=new ArrayList<>();
        if(names.isEmpty())
            targets.add(getTarget(caster,args,null));
        else
            for(final String name:names.split("\\+",-1))
                targets.add(name.trim().isEmpty()?null:getTarget(caster,java.util.Collections.singletonList(name.trim()),null));
        final MOB center=targets.get(0);
        for(final MOB target:targets)
        {
            final int distance=radius>=0?Crownfall5eMobTopple2024.range(center,target):-1;
            if(!Crownfall5eSpellcasting.inSpellRange(caster,target,range+((target!=center && radius>=0)?radius:0))
                || !CMLib.flags().canBeSeenBy(target,caster) || distance>radius)
            {
                caster.tell("Choose visible creatures within the spell's area, separated by +.");
                return java.util.Collections.emptyList();
            }
        }
        return targets;
    }

    protected final boolean castArea(final MOB caster, final List<String> args, final int range, final int radius,
                                     final int dice, final int sides, final SavingThrow savingThrow, final int dc,
                                     final boolean half, final int code, final int damageType,
                                     final Predicate<MOB> disadvantage, final Consumer<MOB> failedSave)
    {
        return Crownfall5eSpellcasting.withResolvedCombat(this,()->{
            final Room room=caster.location();
            final List<MOB> targets=new ArrayList<>(new LinkedHashSet<>(namedTargets(caster,args,range,radius)));
            if(targets.isEmpty() || !Crownfall5eEvoker2024.selectTargets(caster,targets)
                || !Crownfall5eMetamagic.selectSaveTargets(caster,targets)) return false;
            final List<MOB> unprotected=new ArrayList<>();
            for(final MOB target:targets)
                if(!Crownfall5eEvoker2024.protectedTarget(caster,target)) unprotected.add(target);
            if(!resolvedCasting(caster,args,targets,unprotected)) return false;
            if(unprotected.isEmpty()) return true;
            final int raw=Crownfall5eEvoker2024.damage(caster,dice,sides,Crownfall5eDraconic2024.damageBonus(caster,damageType));
            for(final MOB target:unprotected)
            {
                if(!present(caster,target,room) || Crownfall5eSpellThief.negates(caster,target)) continue;
                final int save=Crownfall5eSpellcasting.rollSaveAgainstSpell(target,savingThrow,dc,false,
                    com.planet_ink.coffee_mud.Libraries.Crownfall5eWildSurges.disadvantage(caster) || Crownfall5eMetamagic.heightened(target) || (disadvantage!=null && disadvantage.test(target)));
                final boolean saved=save>=dc;
                final boolean evasion=half && savingThrow==SavingThrow.DEXTERITY && save!=Integer.MIN_VALUE
                    && Crownfall5eMonkDefense.hasEvasion(target) && !Crownfall5eConditions.incapacitated(target)
                    && CMLib.flags().isAliveAwakeMobile(target,true);
                final boolean potent=!half && saved && Crownfall5eEvoker2024.potent(caster);
                final int amount=half?Crownfall5eSpellcasting.dexterityHalfDamage(raw,saved,evasion)
                    :saved?(potent?raw/2:0):raw;
                if(potent) caster.tell("Potent Cantrip deals half damage to "+target.name()+" on a successful save.");
                caster.tell(name()+": "+target.name()+(saved?" saves":" fails the save")
                    +" vs DC "+dc+". "+amount+" damage before defenses.");
                if(amount>0) deal(caster,target,amount,code,damageType,false,false);
                if(!saved && failedSave!=null && present(caster,target,room)) failedSave.accept(target);
            }
            return true;
        });
    }

    protected final boolean castProjectiles(final MOB caster, final List<String> args, final int count,
                                            final int range, final int dice, final int sides, final int flat,
                                            final int attackBonus, final boolean automatic, final int code, final int type)
    {
        return Crownfall5eSpellcasting.withResolvedCombat(this,()->{
            final Room room=caster.location();
            final List<MOB> targets=namedTargets(caster,args,range,-1);
            if(targets.isEmpty()) return false;
            if(targets.size()!=1 && targets.size()!=count)
            {
                caster.tell("Name one target for all projectiles, or one target per projectile ("+count+").");
                return false;
            }
            if(!resolvedCasting(caster,args,targets,new ArrayList<>(new LinkedHashSet<>(targets)))) return false;
            if(targets.size()==1) while(targets.size()<count) targets.add(targets.get(0));
            for(final MOB target:targets)
            {
                if(!present(caster,target,room) || Crownfall5eSpellThief.negates(caster,target)) continue;
                if(automatic)
                {
                    if(target.fetchEffect("Spell_Shield")!=null)
                    { caster.tell("Shield blocks "+name()+" against "+target.name()+"."); continue; }
                    deal(caster,target,Crownfall5eEvoker2024.damage(caster,dice,sides,flat+Crownfall5eDraconic2024.damageBonus(caster,type)),code,type,false,false);
                }
                else
                    rangedHit(caster,target,dice,sides,attackBonus,code,type);
            }
            return true;
        });
    }

    protected final boolean rangedHit(final MOB caster, final MOB target, final int dice, final int sides,
                                      final int attackBonus, final int code, final int type)
    {
        final int armor=Crownfall5eCombat.armorClass(target);
        final com.planet_ink.coffee_mud.Libraries.Crownfall5eWildMagic2024.Roll rolled=Crownfall5eSpellcasting.attackRoll(caster,target,true,attackBonus,armor);
        final int die=rolled.natural;
        final boolean hit=Crownfall5eSpellcasting.attackLands(caster,target,die,attackBonus+rolled.modifier,armor);
        final boolean critical=hit && (die==20 || (Crownfall5eConditions.downed(target)
            && Crownfall5eSpellcasting.inSpellRange(caster,target,0)));
        caster.tell(name()+": d20 "+die+", total "+(rolled.total()+attackBonus)+" vs AC "+armor+". "+(hit?"Hit.":"Miss."));
        if(hit || Crownfall5eEvoker2024.potent(caster))
        {
            final int raw=Crownfall5eEvoker2024.damage(caster,dice*(critical?2:1),sides,Crownfall5eDraconic2024.damageBonus(caster,type));
            if(!hit) caster.tell("Potent Cantrip deals half damage to "+target.name()+" on a miss.");
            deal(caster,target,hit?raw:raw/2,code,type,hit,critical);
            if(hit) com.planet_ink.coffee_mud.Libraries.Crownfall5eFiend2024.hit(caster,target);
        }
        return hit;
    }

    protected final boolean present(final MOB caster, final MOB target, final Room room)
    {
        return room!=null && caster.location()==room && target.location()==room && !target.amDead() && !target.amDestroyed()
            && !com.planet_ink.coffee_mud.Libraries.Crownfall5eFiend2024.banished(target);
    }

    private void deal(final MOB caster, final MOB target, final int damage, final int code,
                      final int type, final boolean attack, final boolean critical)
    {
        if(damage<=0) return;
        final String message=name()+" <DAMAGES> <T-NAME>.";
        if(attack && CMLib.combat() instanceof MUDFight)
            ((MUDFight)CMLib.combat()).postSpellAttackDamage(caster,target,this,damage,CMMsg.MASK_ALWAYS|code,type,message,critical);
        else
            CMLib.combat().postDamage(caster,target,this,damage,CMMsg.MASK_ALWAYS|code,type,message);
    }
}
