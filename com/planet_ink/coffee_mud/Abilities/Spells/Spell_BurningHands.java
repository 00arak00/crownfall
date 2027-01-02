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
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMonkDefense;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eConditions;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellcasting;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eEvoker2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMetamagic;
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
public class Spell_BurningHands extends Spell
{
	private static final int CROWNfall_CONE_RANGE=3;

	@Override
	public String ID()
	{
		return "Spell_BurningHands";
	}

	private final static String localizedName = CMLib.lang().L("Burning Hands");

	@Override
	public String name()
	{
		return localizedName;
	}

	private final static String localizedStaticDisplay = CMLib.lang().L("(Burning Hands spell)");

	@Override
	public String displayText()
	{
		return localizedStaticDisplay;
	}

	@Override
	public int abstractQuality()
	{
		return Ability.QUALITY_MALICIOUS;
	}

	@Override
	public int classificationCode()
	{
		return Ability.ACODE_SPELL|Ability.DOMAIN_ALTERATION;
	}

	@Override
	public long flags()
	{
		return Ability.FLAG_FIREBASED;
	}

	public boolean invokeCrownfall(final MOB mob, final List<String> commands, final int slotLevel, final int saveDC)
	{
		return Crownfall5eSpellcasting.withResolvedCombat(this,()->invokeCone(mob,commands,slotLevel,saveDC));
	}

	@Override
	public int maxRange()
	{
		return Crownfall5eSpellcasting.resolvesCombat(this) ? CROWNfall_CONE_RANGE : super.maxRange();
	}

	private boolean invokeCone(final MOB mob, final List<String> commands, final int slotLevel, final int saveDC)
	{
		final Room room=mob.location();
		if(room==null || slotLevel<1 || slotLevel>9) return false;
		final Set<MOB> targets=new LinkedHashSet<MOB>();
		int start=0;
		for(int i=0;i<=commands.size();i++)
		{
			if(i<commands.size() && !commands.get(i).equals("+")) continue;
			if(i==start && !commands.isEmpty())
			{
				mob.tell(L("Separate named Burning Hands targets with +."));
				return false;
			}
			final MOB target=getTarget(mob,commands.subList(start,i),null);
			if(target==null) return false;
			if(!Crownfall5eSpellcasting.inSpellRange(mob,target,CROWNfall_CONE_RANGE))
			{
				mob.tell(L("Choose Burning Hands targets within 15 feet."));
				return false;
			}
			targets.add(target);
			start=i+1;
		}
        if(!Crownfall5eMetamagic.selectSaveTargets(mob,targets) || !Crownfall5eEvoker2024.selectTargets(mob,targets)) return false;
		final List<CMMsg> casts=new ArrayList<CMMsg>();
		for(final MOB target:targets)
		{
			if(Crownfall5eEvoker2024.protectedTarget(mob,target)) continue;
			final CMMsg cast=CMClass.getMsg(mob,target,this,Crownfall5eMetamagic.castCode(mob,CMMsg.MASK_HANDS|somaticCastCode(mob,target,false)),
                casts.isEmpty() ? Crownfall5eMetamagic.subtle(mob)?L("A fan of magic erupts!") :
                    L("^S<S-NAME> incant(s), and a fan of magic erupts!^?")+CMLib.protocol().msp("fireball.wav",40) : null);
			if(!room.okMessage(mob,cast)) return false;
			casts.add(cast);
		}
		if(casts.isEmpty())
		{
			final CMMsg visual=CMClass.getMsg(mob,null,this,CMMsg.MSG_CAST_SOMANTIC_SPELL,"<S-NAME> cast(s) Burning Hands.");
			if(!room.okMessage(mob,visual)) return false;
			casts.add(visual);
		}
		final MOB first=targets.iterator().next();
		if(!super.invoke(mob,commands,first,false,0)) return false;
		if(!proficiencyCheck(mob,0,false))
			return maliciousFizzle(mob,first,L("<S-NAME> incant(s), but flub(s) the spell."));

		invoker=mob;
		Crownfall5eEvoker2024.reportProtection(mob);
		final int damage=Crownfall5eEvoker2024.damage(mob,slotLevel+2,6,com.planet_ink.coffee_mud.Libraries.Crownfall5eDraconic2024.damageBonus(mob,Weapon.TYPE_BURNING));
        final int damageType=Crownfall5eMetamagic.damageType(mob,Weapon.TYPE_BURNING);
        final String damageName=damageType==Weapon.TYPE_BURNING?"fire":"transmuted";
		for(final CMMsg cast:casts)
		{
			if(!(cast.target() instanceof MOB)) { if(mob.location()==room) room.send(mob,cast); continue; }
			final MOB target=(MOB)cast.target();
			if(mob.location()!=room || target.location()!=room || target.amDead() || target.amDestroyed()) continue;
			room.send(mob,cast);
			if(mob.location()!=room || target.location()!=room || target.amDead() || target.amDestroyed()) continue;
			if(Crownfall5eMetamagic.careful(mob,target))
            {
                mob.tell("Careful Spell protects "+target.name()+" from Burning Hands.");
                continue;
            }
			if(com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellThief.negates(mob,target)) continue;
			final int save=Crownfall5eSpellcasting.rollSaveAgainstSpell(target,SavingThrow.DEXTERITY,saveDC,false,
                com.planet_ink.coffee_mud.Libraries.Crownfall5eWildSurges.disadvantage(mob) || Crownfall5eMetamagic.heightened(target));
			final boolean evasion=Crownfall5eMonkDefense.hasEvasion(target) && !Crownfall5eConditions.incapacitated(target) && save!=Integer.MIN_VALUE
				&& CMLib.flags().isAliveAwakeMobile(target,true);
			final int resolved=Crownfall5eSpellcasting.dexterityHalfDamage(damage,save>=saveDC,evasion);
			if(save==Integer.MIN_VALUE)
				mob.tell(L("Burning Hands: @x1 automatically fails the Dexterity save. @x2 @x3 damage before defenses.",
					target.name(mob),Integer.toString(resolved),damageName));
			else
				mob.tell(L("Burning Hands: @x1 rolls @x2 vs Dexterity DC @x3. @x4 @x5 damage before defenses.",
					target.name(mob),Integer.toString(save),Integer.toString(saveDC),Integer.toString(resolved),damageName));
			if(resolved>0)
				CMLib.combat().postDamage(mob,target,this,resolved,CMMsg.MASK_ALWAYS|(damageType==Weapon.TYPE_BURNING?CMMsg.TYP_FIRE:CMMsg.TYP_DAMAGE),
                    damageType,L("Burning Hands <DAMAGES> <T-NAME>!"));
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

		// now see if it worked
		final boolean success=proficiencyCheck(mob,0,auto);

		if(success)
		{
			final CMMsg msg=CMClass.getMsg(mob,target,this,CMMsg.MASK_HANDS|somaticCastCode(mob,target,auto),
					(auto?L("A fan of flames erupts!^?"):
						L("^S<S-NAME> incant(s) and reach(es) for <T-NAMESELF>. A fan of flames erupts!^?"))
					+CMLib.protocol().msp("fireball.wav",40));
			final CMMsg msg2=CMClass.getMsg(mob,target,this,CMMsg.MSK_CAST_MALICIOUS_SOMANTIC|CMMsg.TYP_FIRE|(auto?CMMsg.MASK_ALWAYS:0),null);
			if((mob.location().okMessage(mob,msg))&&(mob.location().okMessage(mob,msg2)))
			{
				mob.location().send(mob,msg);
				invoker=mob;
				mob.location().send(mob,msg2);
				int damage = 0;
				final int maxDie =  (adjustedLevel(mob,asLevel)+(2*super.getX1Level(mob))/2);
				damage += CMLib.dice().roll(1,maxDie,15);
				if((msg2.value()>0)||(msg.value()>0))
					damage = (int)Math.round(CMath.div(damage,2.0));
				if(target.location()==mob.location())
					CMLib.combat().postDamage(mob,target,this,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_FIRE,Weapon.TYPE_BURNING,L("The flaming hands <DAMAGE> <T-NAME>!"));
			}
		}
		else
			return maliciousFizzle(mob,target,L("<S-NAME> incant(s) and reach(es) for <T-NAMESELF>, but flub(s) the spell."));

		// return whether it worked
		return success;
	}
}
