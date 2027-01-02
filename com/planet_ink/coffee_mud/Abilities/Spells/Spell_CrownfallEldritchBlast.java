package com.planet_ink.coffee_mud.Abilities.Spells;

import java.util.ArrayList;
import java.util.List;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInvocations;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellcasting;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.interfaces.Physical;

public class Spell_CrownfallEldritchBlast extends Spell
{
    @Override public String ID() { return "Spell_CrownfallEldritchBlast"; }
    @Override public String name() { return "Eldritch Blast"; }
    @Override public int classificationCode() { return ACODE_SPELL|DOMAIN_EVOCATION; }
    @Override public int abstractQuality() { return QUALITY_MALICIOUS; }
    @Override protected int canTargetCode() { return CAN_MOBS; }
    @Override protected int canAffectCode() { return 0; }

    @Override
    public boolean invoke(final MOB mob, final List<String> commands, final Physical givenTarget, final boolean auto, final int asLevel)
    {
        mob.tell("Cast Eldritch Blast using 5E CAST 0 "+ID()+".");
        return false;
    }

    public boolean invokeCrownfall(final MOB caster, final List<String> args, final int level, final int charisma)
    {
        final Room room=caster.location();
        if(room==null) return false;
        final int count=level>=17?4:level>=11?3:level>=5?2:1;
        final int range=Crownfall5eInvocations.blastRange(caster,level);
        final List<MOB> targets=new ArrayList<>();
        final String names=String.join(" ",args).trim();
        if(names.isEmpty())
            targets.add(caster.getVictim());
        else
            for(final String name : names.split("\\+",-1))
                targets.add(name.trim().isEmpty()?null:room.fetchInhabitant(name.trim()));
        if(targets.size()>count)
        {
            caster.tell("Choose up to "+count+" beam targets.");
            return false;
        }
        for(final MOB target : targets)
            if(!valid(caster,target,range))
            {
                caster.tell("Choose a visible hostile creature in range of Eldritch Blast.");
                return false;
            }
        if(targets.size()==1) while(targets.size()<count) targets.add(targets.get(0));
        return Crownfall5eSpellcasting.withResolvedCombat(this,()->{
            final CMMsg casting=CMClass.getMsg(caster,null,this,CMMsg.MSG_CAST_VERBAL_SPELL,
                "<S-NAME> conjure(s) "+targets.size()+" beam(s) of Eldritch Blast.");
            if(!room.okMessage(caster,casting)) return false;
            room.send(caster,casting);
            for(final MOB target : targets)
                if(caster.location()==room && valid(caster,target,range)
                    && !com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellThief.negates(caster,target))
                    Crownfall5eInvocations.fireBeam(caster,target,this,level,charisma);
            return true;
        });
    }

    private boolean valid(final MOB caster, final MOB target, final int range)
    {
        return Crownfall5eSpellcasting.inSpellRange(caster,target,range) && caster.mayIFight(target)
            && CMLib.flags().canBeSeenBy(target,caster);
    }
}
