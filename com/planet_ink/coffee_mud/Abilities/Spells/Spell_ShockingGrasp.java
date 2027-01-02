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
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eConditions;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellcasting;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eEvoker2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMetamagic;
import com.planet_ink.coffee_mud.Libraries.MUDFight;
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
public class Spell_ShockingGrasp extends Spell
{

	@Override
	public String ID()
	{
		return "Spell_ShockingGrasp";
	}

	private final static String localizedName = CMLib.lang().L("Shocking Grasp");

	@Override
	public String name()
	{
		return localizedName;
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
	public long flags()
	{
		return Ability.FLAG_ELECTRICBASED;
	}

    @Override
    public int maxRange()
    {
        return Crownfall5eSpellcasting.resolvesCombat(this)?Crownfall5eMetamagic.touchRange():super.maxRange();
    }

	public boolean invokeCrownfall(final MOB mob, final List<String> commands, final int level, final int attackBonus)
	{
		return Crownfall5eSpellcasting.withResolvedCombat(this,()->invokeSpellAttack(mob,commands,level,attackBonus));
	}

	private boolean invokeSpellAttack(final MOB mob, final List<String> commands, final int level, final int attackBonus)
	{
		final MOB target=getTarget(mob,commands,null);
		if(target==null) return false;
		if(!Crownfall5eSpellcasting.inSpellRange(mob,target,Crownfall5eMetamagic.touchRange(mob)))
		{
			mob.tell(L("Shocking Grasp requires a target within the spell’s range."));
			return false;
		}
		final Room room=mob.location();
		final CMMsg cast=CMClass.getMsg(mob,target,this,Crownfall5eMetamagic.castCode(mob,CMMsg.MASK_HANDS|verbalCastCode(mob,target,false)),
            Crownfall5eMetamagic.subtle(mob)?null:L("^S<S-NAME> reach(es) toward <T-NAMESELF>.^?")+CMLib.protocol().msp("shock.wav",40));
		if(!room.okMessage(mob,cast) || !super.invoke(mob,commands,target,false,0)) return false;
		if(!proficiencyCheck(mob,0,false))
			return maliciousFizzle(mob,target,L("<S-NAME> grab(s) at <T-NAMESELF>, but fizzle(s) the spell."));
		room.send(mob,cast);
		if(mob.location()!=room || target.location()!=room || target.amDead() || target.amDestroyed()
		|| com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellThief.negates(mob,target)) return true;

		final int armorClass=Crownfall5eCombat.armorClass(target);
        final com.planet_ink.coffee_mud.Libraries.Crownfall5eWildMagic2024.Roll rolled=Crownfall5eSpellcasting.attackRoll(mob,target,false,attackBonus,armorClass);
        final int natural=rolled.natural;
		final boolean hit=Crownfall5eSpellcasting.attackLands(mob,target,natural,attackBonus+rolled.modifier,armorClass);
		final boolean critical=hit && (natural==20 || (Crownfall5eConditions.downed(target) && Crownfall5eSpellcasting.inSpellRange(mob,target,0)));
		mob.tell(L("Shocking Grasp: d20 @x1, total @x2 vs AC @x3. @x4",
			Integer.toString(natural),Integer.toString(natural+attackBonus),Integer.toString(armorClass),
			hit?(critical?L("Critical hit."):L("Hit.")):L("Miss.")));
		if(hit || Crownfall5eEvoker2024.potent(mob))
		{
			if(hit) com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.suppressOpportunity(target);
			invoker=mob;
			final int dice=level>=17?4:level>=11?3:level>=5?2:1;
            final int raw=Crownfall5eEvoker2024.damage(mob,dice*(critical?2:1),8,com.planet_ink.coffee_mud.Libraries.Crownfall5eDraconic2024.damageBonus(mob,Weapon.TYPE_STRIKING));
            final int damage=hit?raw:raw/2;
            if(!hit) mob.tell("Potent Cantrip deals half damage to "+target.name()+" on a miss.");
            final int type=Crownfall5eMetamagic.damageType(mob,Weapon.TYPE_STRIKING);
            final int code=CMMsg.MASK_ALWAYS|(type==Weapon.TYPE_STRIKING?CMMsg.TYP_ELECTRIC:CMMsg.TYP_DAMAGE);
			final CombatLibrary combat=CMLib.combat();
			final String effect=L("The shocking grasp <DAMAGES> <T-NAME>!");
			if(hit && combat instanceof MUDFight)
				((MUDFight)combat).postSpellAttackDamage(mob,target,this,damage,code,type,effect,critical);
			else combat.postDamage(mob,target,this,damage,code,type,effect);
            if(hit) com.planet_ink.coffee_mud.Libraries.Crownfall5eFiend2024.hit(mob,target);
		}
		return true;
	}

	@Override
	public boolean invoke(final MOB mob, final List<String> commands, final Physical givenTarget, final boolean auto, final int asLevel)
	{
		final MOB target=this.getTarget(mob,commands,givenTarget);
		if(target==null)
			return false;

		if(!super.invoke(mob,commands,givenTarget,auto,asLevel))
			return false;

		final boolean success=proficiencyCheck(mob,0,auto);

		if(success)
		{
			final CMMsg msg=CMClass.getMsg(mob,target,this,CMMsg.MASK_HANDS|verbalCastCode(mob,target,auto),
					(auto?"":L("^S<S-NAME> grab(s) at <T-NAMESELF>.^?"))
					+CMLib.protocol().msp("shock.wav",40));
			final CMMsg msg2=CMClass.getMsg(mob,target,this,CMMsg.MSK_CAST_MALICIOUS_VERBAL|CMMsg.TYP_ELECTRIC|(auto?CMMsg.MASK_ALWAYS:0),null);
			if((target.location().okMessage(mob,msg))&&((target.location().okMessage(mob,msg2))))
			{
				target.location().send(mob,msg);
				if(msg.value()<=0)
				{
					target.location().send(mob,msg2);
					if(msg2.value()<=0)
					{
						invoker=mob;
						final int damage = CMLib.dice().roll(1,8,(adjustedLevel(mob,asLevel)+(2*super.getX1Level(mob)))/2);
						CMLib.combat().postDamage(mob,target,this,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_ELECTRIC,Weapon.TYPE_STRIKING,auto?L("<T-NAME> gasp(s) in shock and pain!"):L("The shocking grasp <DAMAGES> <T-NAME>!"));
					}
				}
			}
		}
		else
			return maliciousFizzle(mob,target,L("<S-NAME> grab(s) at <T-NAMESELF>, but fizzle(s) the spell."));

		// return whether it worked
		return success;
	}
}
