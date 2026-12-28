package com.planet_ink.coffee_mud.Abilities.Prayers;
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
public class Prayer_CureLight extends Prayer implements MendingSkill
{
	@Override
	public String ID()
	{
		return "Prayer_CureLight";
	}

	private final static String localizedName = CMLib.lang().L("Cure Light Wounds");

	@Override
	public String name()
	{
		return localizedName;
	}

	@Override
	public int abstractQuality()
	{
		return Ability.QUALITY_BENEFICIAL_OTHERS;
	}

	@Override
	public int classificationCode()
	{
		return Ability.ACODE_PRAYER|Ability.DOMAIN_HEALING;
	}

	@Override
	public long flags()
	{
		return Ability.FLAG_HOLY|Ability.FLAG_HEALINGMAGIC;
	}

	@Override
	protected long minCastWaitTime()
	{
		return CMProps.getTickMillis()/2;
	}

	@Override
	public boolean supportsMending(final Physical item)
	{
		return (item instanceof MOB)
				&&((((MOB)item).curState()).getHitPoints()<(((MOB)item).maxState()).getHitPoints());
	}

	@Override
	public void executeMsg(final Environmental myHost, final CMMsg msg)
	{
		if(((msg.targetMinor()==CMMsg.TYP_EAT)
			||(msg.targetMinor()==CMMsg.TYP_DRINK))
		&&(msg.target() == affected)
		&&(affected instanceof Item)
		&&(!(affected instanceof MiscMagic)))
			invoke(anInvoker(msg.source()),new XVector<String>(),msg.source(),true,0);
	}

	@Override
	public int castingQuality(final MOB mob, final Physical target)
	{
		if(mob!=null)
		{
			if(target instanceof MOB)
			{
				if(!supportsMending(target))
					return Ability.QUALITY_INDIFFERENT;
				if(CMLib.flags().isUndead((MOB)target))
					return Ability.QUALITY_MALICIOUS;
			}
		}
		return super.castingQuality(mob,target);
	}

	@Override
	public boolean invoke(final MOB mob, final List<String> commands, final Physical givenTarget, final boolean auto, final int asLevel)
	{
		return invokeHealing(mob,commands,givenTarget,auto,asLevel,0,0);
	}

	/** The Crownfall bridge supplies its slot level separately from CoffeeMud's native caster level. */
	public boolean invokeCrownfall(final MOB mob, final List<String> commands, final int slotLevel, final int abilityScore)
	{
        return invokeCrownfall(mob,commands,slotLevel,abilityScore,false);
    }

    public boolean invokeCrownfall(final MOB mob, final List<String> commands, final int slotLevel,
                                   final int abilityScore, final boolean intervention)
    {
		if(slotLevel<1 || slotLevel>9 || mob.location()==null)
			return false;
		return invokeHealing(mob,commands,commands.isEmpty()?mob:null,intervention,0,slotLevel,abilityScore);
	}

	private boolean invokeHealing(final MOB mob, final List<String> commands, final Physical givenTarget,
								  final boolean auto, final int asLevel, final int slotLevel, final int abilityScore)
	{
		final MOB target=this.getTarget(mob,commands,givenTarget);
		if(target==null)
			return false;
		final boolean crownfall=slotLevel>0;
		if(crownfall && (target.amDead() || target.location()!=mob.location()
			|| (target!=mob && ((mob.getVictim()==target && mob.rangeToTarget()>0)
							 || (target.getVictim()==mob && target.rangeToTarget()>0)))))
		{
			mob.tell(L("Cure Wounds requires a target within touch range that isn't dead."));
			return false;
		}
		final boolean undead=!crownfall && CMLib.flags().isUndead(target);

		if(!super.invoke(mob,commands,givenTarget,auto,asLevel))
			return false;

		final boolean success=proficiencyCheck(mob,0,auto);

		if(success)
		{
			final int castCode=crownfall ? modifyCastCode(CMMsg.MSG_CAST_VERBAL_SPELL,mob,target,auto)
				: (!undead?0:CMMsg.MASK_MALICIOUS)|verbalCastCode(mob,target,auto);
			final CMMsg msg=CMClass.getMsg(mob,target,this,castCode,auto?L("A faint white glow surrounds <T-NAME>."):L("^S<S-NAME> @x1, delivering a light healing touch to <T-NAMESELF>.^?",prayWord(mob)));
			final Room room=mob.location();
			if(room.okMessage(mob,msg))
			{
				room.send(mob,msg);
				final int healing=crownfall ? Crownfall5eSpellcasting.cureWoundsHealing(slotLevel,abilityScore,CMLib.dice())
					: CMLib.dice().roll(2,adjustedLevel(mob,asLevel),4);
				final int oldHP=target.curState().getHitPoints();
				final boolean delivered=CMLib.combat().postHealing(mob,target,this,healing,CMMsg.MASK_ALWAYS|CMMsg.TYP_CAST_SPELL,null);
				if(crownfall && !delivered)
					return false;
				if(crownfall)
					mob.tell(L("Cure Wounds restores @x1 HP.",Integer.toString(Math.max(0,target.curState().getHitPoints()-oldHP))));
				else if(target.curState().getHitPoints()>oldHP)
					target.tell(L("You feel a little better!"));
				lastCastHelp=System.currentTimeMillis();
			}
			else if(crownfall)
				return false;
		}
		else
			beneficialWordsFizzle(mob,target,auto?"":L("<S-NAME> @x1 for <T-NAMESELF>, but nothing happens.",prayWord(mob)));

		// return whether it worked
		return success;
	}
}
