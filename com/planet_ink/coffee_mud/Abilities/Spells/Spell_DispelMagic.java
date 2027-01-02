package com.planet_ink.coffee_mud.Abilities.Spells;
import com.planet_ink.coffee_mud.core.interfaces.*;
import com.planet_ink.coffee_mud.core.*;
import com.planet_ink.coffee_mud.core.collections.*;
import com.planet_ink.coffee_mud.Abilities.interfaces.*;
import com.planet_ink.coffee_mud.Areas.interfaces.*;
import com.planet_ink.coffee_mud.Behaviors.interfaces.*;
import com.planet_ink.coffee_mud.CharClasses.interfaces.*;
import com.planet_ink.coffee_mud.Commands.interfaces.*;
import com.planet_ink.coffee_mud.Common.interfaces.*;
import com.planet_ink.coffee_mud.Exits.interfaces.*;
import com.planet_ink.coffee_mud.Items.interfaces.*;
import com.planet_ink.coffee_mud.Libraries.interfaces.*;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eAbjurer2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDiviner2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellcasting;
import com.planet_ink.coffee_mud.Locales.interfaces.*;
import com.planet_ink.coffee_mud.MOBS.interfaces.*;
import com.planet_ink.coffee_mud.Races.interfaces.*;

import java.util.*;

/*
   Copyright 2001-2025 Bo Zimmerman

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

	   http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
public class Spell_DispelMagic extends Spell
{

	@Override
	public String ID()
	{
		return "Spell_DispelMagic";
	}

	private final static String localizedName = CMLib.lang().L("Dispel Magic");

	@Override
	public String name()
	{
		return localizedName;
	}

	@Override
	protected int canTargetCode()
	{
		return CAN_ITEMS|CAN_MOBS|CAN_EXITS|CAN_ROOMS;
	}

	@Override
	public int abstractQuality()
	{
		return Ability.QUALITY_MALICIOUS;
	}

	@Override
	public int classificationCode()
	{
		return Ability.ACODE_SPELL|Ability.DOMAIN_EVOCATION;
	}

	@Override
	public int maxRange()
	{
		return Crownfall5eSpellcasting.resolvesCombat(this)?24:super.maxRange();
	}

	public boolean invokeCrownfall(final MOB mob, final List<String> args, final int slot, final int level, final int intelligence)
	{
		return Crownfall5eSpellcasting.withResolvedCombat(this,()->dispelMapped(mob,args,slot,level,intelligence));
	}

	private boolean dispelMapped(final MOB mob, final List<String> args, final int slot, final int level, final int intelligence)
	{
		final Physical target=getAnyTarget(mob,args,null,Wearable.FILTER_ANY);
		final Room room=mob.location();
		if(target==null || room==null || CMLib.map().roomLocation(target)!=room
		|| (target instanceof MOB && target!=mob && !Crownfall5eSpellcasting.inSpellRange(mob,(MOB)target,24)))
			return false;
		if(!super.invoke(mob,args,target,false,0)) return false;
		final CMMsg message=CMClass.getMsg(mob,target,this,CMMsg.MSG_CAST_VERBAL_SPELL,
			L("<S-NAME> cast(s) Dispel Magic on <T-NAMESELF>."));
		if(!room.okMessage(mob,message)) return false;
		room.send(mob,message);
		if(mob.location()!=room || CMLib.map().roomLocation(target)!=room) return false;
		if(target instanceof MOB && com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellThief.negates(mob,(MOB)target)) return true;
		final List<Ability> active=Collections.list(target.effects());
		int ended=0;
		for(final Ability effect:active)
		{
			if(!effect.canBeUninvoked() || target.fetchEffect(effect.ID())!=effect) continue;
			final int spellLevel=Crownfall5eAbjurer2024.effectLevel(effect);
			if(spellLevel<0) continue;
			if(spellLevel>Math.max(3,slot))
			{
				final int bonus=Crownfall5eCombat.abilityModifier(intelligence)
					+(Crownfall5eAbjurer2024.spellBreaker(mob)?Crownfall5eCombat.proficiencyBonus(level):0);
				final int dc=10+spellLevel;
				final int result=Crownfall5eDiviner2024.roll(mob,Crownfall5eDiviner2024.Test.CHECK,false,false)+bonus;
				mob.tell("Dispel Magic checks "+effect.name()+": "+result+" vs DC "+dc+".");
				if(result<dc) continue;
			}
			effect.unInvoke();
			if(target.fetchEffect(effect.ID())!=effect)
			{
				mob.tell("Dispel Magic ends "+effect.name()+".");
				ended++;
			}
		}
		if(ended==0)
		{
			Crownfall5eAbjurer2024.markDispelFailure(mob);
			mob.tell("Dispel Magic did not end an ongoing mapped spell.");
		}
		return true;
	}

	protected boolean basicQualifyingAbility(final Ability A)
	{
		if((A!=null)
		&&(A.canBeUninvoked())
		&&((A.classificationCode()&Ability.ALL_DOMAINS)!=Ability.DOMAIN_CURSING)
		&&(((A.classificationCode()&Ability.ALL_ACODES)==Ability.ACODE_SPELL)
		   ||((A.classificationCode()&Ability.ALL_ACODES)==Ability.ACODE_SONG)
		   ||((A.classificationCode()&Ability.ALL_ACODES)==Ability.ACODE_PRAYER)
		   ||((A.classificationCode()&Ability.ALL_ACODES)==Ability.ACODE_SONG)
		   ||((A.classificationCode()&Ability.ALL_ACODES)==Ability.ACODE_CHANT)))
			return true;
		return false;
	}

	@Override
	public int castingQuality(final MOB mob, final Physical target)
	{
		if(mob!=null)
		{
			Ability A=null;
			if(target==mob)
			{
				for(final Enumeration<Ability> a=mob.effects();a.hasMoreElements();)
				{
					A=a.nextElement();
					if((basicQualifyingAbility(A))
					&&(A.abstractQuality()==Ability.QUALITY_MALICIOUS)
					&&((A.invoker()==mob)
						||(A.invoker().phyStats().level()<=mob.phyStats().level()+CMProps.getIntVar(CMProps.Int.EXPRATE))))
						return super.castingQuality(mob, target,Ability.QUALITY_BENEFICIAL_SELF);
				}
			}
			else
			if(target instanceof MOB)
			{
				for(final Enumeration<Ability> a=((MOB)target).personalEffects();a.hasMoreElements();)
				{
					A=a.nextElement();
					if(basicQualifyingAbility(A))
					{
						if(((A.abstractQuality()==Ability.QUALITY_BENEFICIAL_OTHERS)
							||(A.abstractQuality()==Ability.QUALITY_BENEFICIAL_SELF))
						&&(A.invoker()==((MOB)target))
						&&(A.invoker().phyStats().level()<=mob.phyStats().level()+CMProps.getIntVar(CMProps.Int.EXPRATE)))
							return super.castingQuality(mob, target,Ability.QUALITY_MALICIOUS);
						if((A.abstractQuality()==Ability.QUALITY_MALICIOUS)
						&&((A.invoker()==mob)
							||(A.invoker()==null)
							||(A.invoker().phyStats().level()<=mob.phyStats().level()+CMProps.getIntVar(CMProps.Int.EXPRATE))))
							return super.castingQuality(mob, target,Ability.QUALITY_BENEFICIAL_SELF);
					}
				}
			}
			if((mob.isMonster())&&(mob.isInCombat()))
				return Ability.QUALITY_INDIFFERENT;
		}
		return super.castingQuality(mob,target);
	}

	@Override
	public boolean invoke(final MOB mob, final List<String> commands, final Physical givenTarget, final boolean auto, final int asLevel)
	{
		final Physical target=getAnyTarget(mob,commands,givenTarget,Wearable.FILTER_ANY);
		if(target==null)
			return false;

		Ability revokeThis=null;
		boolean foundSomethingAtLeast=false;
		final boolean admin=CMSecurity.isASysOp(mob);
		for(int a=0;a<target.numEffects();a++)
		{
			final Ability A=target.fetchEffect(a);
			if(this.basicQualifyingAbility(A))
			{
				foundSomethingAtLeast=true;
				if((A.invoker()!=null)
				&&(A.canBeUninvoked())
				&&((A.invoker()==mob)
					||(A.invoker().phyStats().level()<=mob.phyStats().level()+CMProps.getIntVar(CMProps.Int.EXPRATE))
					||admin))
					revokeThis=A;
				/*
				else
				if((A.invoker()==null)
				&&((adjustedLevel(mob,0)>=100)||admin))
					revokeThis=A;
				*/
			}
		}

		if(revokeThis==null)
		{
			if(foundSomethingAtLeast)
				mob.tell(mob,target,null,L("The magic on <T-NAME> appears too powerful to dispel."));
			else
			if(auto)
				mob.tell(L("Nothing seems to be happening."));
			else
				mob.tell(mob,target,null,L("<T-NAME> do(es) not appear to be affected by anything you can dispel."));
			return false;
		}

		if(!super.invoke(mob,commands,givenTarget,auto,asLevel))
			return false;

		int diff=revokeThis.invoker().phyStats().level()-mob.phyStats().level();
		if(diff<0)
			diff=0;
		else
			diff=diff*-20;

		final boolean success=proficiencyCheck(mob,diff,auto);
		if(success)
		{
			int affectType=verbalCastCode(mob,target,auto);
			if(((!mob.isMonster())&&(target instanceof MOB)&&(!((MOB)target).isMonster()))
			||(mob==target)
			||(revokeThis.abstractQuality() == Ability.QUALITY_MALICIOUS)
			||(mob.getGroupMembers(new HashSet<MOB>()).contains(target)))
				affectType=CMMsg.MSG_CAST_VERBAL_SPELL;
			if(auto)
				affectType=affectType|CMMsg.MASK_ALWAYS;

			final CMMsg msg=CMClass.getMsg(mob,target,this,affectType,auto?L("@x1 is dispelled from <T-NAME>.",revokeThis.name()):L("^S<S-NAME> dispel(s) @x1 from <T-NAMESELF>.^?",revokeThis.name()));
			if(mob.location().okMessage(mob,msg))
			{
				/*
				if((!revokeThis.canBeUninvoked())
				&&(!revokeThis.isAutoInvoked())
				&&(!revokeThis.isNowAnAutoEffect())
				&&((adjustedLevel(mob,0)>=100)||admin))
					revokeThis.setStat("CANUNINVOKE", "true");
				*/
				revokeThis.unInvoke();
				if(target.fetchEffect(revokeThis.ID())==null)
					mob.location().send(mob,msg);
				else
					beneficialWordsFizzle(mob,target,L("<S-NAME> attempt(s) to dispel @x1 from <T-NAMESELF>, but nothing happens.",revokeThis.name()));
			}
		}
		else
			beneficialWordsFizzle(mob,target,L("<S-NAME> attempt(s) to dispel @x1 from <T-NAMESELF>, but flub(s) it.",revokeThis.name()));

		// return whether it worked
		return success;
	}
}
