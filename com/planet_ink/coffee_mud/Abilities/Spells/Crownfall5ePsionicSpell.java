package com.planet_ink.coffee_mud.Abilities.Spells;

import java.util.List;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eAberrant2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat.SavingThrow;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMovement;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;

public abstract class Crownfall5ePsionicSpell extends Crownfall5eCombatSpell
{
    private final String id, title;

    private Crownfall5ePsionicSpell(final String id, final String title)
    {
        this.id=id;
        this.title=title;
        setProficiency(100);
    }

    public static Crownfall5ePsionicSpell create(final String id, final String title)
    {
        return new Crownfall5ePsionicSpell(id,title) { };
    }

    public static boolean mapped(final String id)
    {
        return Crownfall5eAberrant2024.MIND.equals(id) || Crownfall5eAberrant2024.ARMS.equals(id)
            || Crownfall5eAberrant2024.WHISPERS.equals(id) || Crownfall5eAberrant2024.SENDING.equals(id);
    }

    @Override public String ID() { return id; }
    @Override public String name() { return title; }
    @Override public int abstractQuality()
    {
        return Crownfall5eAberrant2024.SENDING.equals(ID())?Ability.QUALITY_INDIFFERENT:Ability.QUALITY_MALICIOUS;
    }

    public boolean invokeCrownfall(final MOB caster, final List<String> args, final int slot, final int level, final int dc)
    {
        if(Crownfall5eAberrant2024.SENDING.equals(ID())) return send(caster,args);
        if(Crownfall5eAberrant2024.ARMS.equals(ID()))
            return castArea(caster,args,2,2,slot+1,6,SavingThrow.STRENGTH,dc,true,CMMsg.TYP_UNDEAD,
                Weapon.TYPE_CORRUPTING,null,Crownfall5eAberrant2024::noReactions);
        final boolean sliver=Crownfall5eAberrant2024.MIND.equals(ID());
        if(String.join(" ",args).contains("+"))
        {
            caster.tell(name()+" takes one target.");
            return false;
        }
        final int dice=sliver?(level>=17?4:level>=11?3:level>=5?2:1):slot+2;
        return castArea(caster,args,12,-1,dice,6,sliver?SavingThrow.INTELLIGENCE:SavingThrow.WISDOM,
            dc,!sliver,CMMsg.TYP_MIND,Weapon.TYPE_STULTIFYING,null,sliver?Crownfall5eAberrant2024::sliver:
                target->Crownfall5eMovement.changeRange(target,true,1));
    }

    private boolean send(final MOB caster, final List<String> args)
    {
        if(args.size()<2 || args.size()>26 || caster.location()==null)
        {
            caster.tell("Use Sending with an online creature's name and a message of up to 25 words.");
            return false;
        }
        MOB peer=caster.location().fetchInhabitant(args.get(0));
        if(peer==null) peer=CMLib.players().getPlayer(args.get(0));
        if(peer==null || peer.session()==null || peer==caster)
        {
            caster.tell("Choose another online creature for Sending.");
            return false;
        }
        final Room room=caster.location();
        final int code=verbalCastCode(caster,null,false);
        final CMMsg message=CMClass.getMsg(caster,null,this,code,null);
        if(!room.okMessage(caster,message) || !super.invoke(caster,args,null,false,0) || !proficiencyCheck(caster,0,false))
            return false;
        room.send(caster,message);
        if(com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellThief.negates(caster,peer)) return true;
        peer.tell("Sending from "+caster.name()+": "+String.join(" ",args.subList(1,args.size())));
        caster.tell("Your Sending reaches "+peer.name()+".");
        return true;
    }
}
