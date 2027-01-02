package com.planet_ink.coffee_mud.Abilities.Spells;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eConditions;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDraconic2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDraconic2024.Element;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMetamagic;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellcasting;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;

public final class Crownfall5eDraconicSpells extends Crownfall5eCombatSpell
{
    private final boolean breath;

    public Crownfall5eDraconicSpells(final boolean breath)
    {
        this.breath=breath;
        setProficiency(100);
    }

    @Override public String ID() { return breath?Crownfall5eDraconic2024.BREATH:Crownfall5eDraconic2024.ORB; }
    @Override public String name() { return breath?"Dragon's Breath":"Chromatic Orb"; }
    @Override public int classificationCode() { return Ability.ACODE_SPELL|(breath?Ability.DOMAIN_TRANSMUTATION:Ability.DOMAIN_EVOCATION); }
    @Override public int abstractQuality() { return breath?Ability.QUALITY_BENEFICIAL_OTHERS:Ability.QUALITY_MALICIOUS; }

    private static Element element(final List<String> args)
    {
        return args.isEmpty()?null:Element.parse(args.get(0));
    }

    public boolean orb(final MOB caster, final List<String> args, final int slot, final int bonus)
    {
        final Element element=element(args);
        if(element==null || !(element.basic() || element==Element.THUNDER) || args.size()<2)
        { caster.tell("Use Chromatic Orb with ACID, COLD, FIRE, LIGHTNING, POISON, or THUNDER followed by a target."); return false; }
        return Crownfall5eSpellcasting.withResolvedCombat(this,()->{
            final List<MOB> targets=namedTargets(caster,args.subList(1,args.size()),18,6);
            if(targets.isEmpty()) return false;
            final MOB first=targets.get(0);
            if(!resolvedCasting(caster,args,Collections.singletonList(first),Collections.singletonList(first))) return false;
            final Set<MOB> seen=new HashSet<>();
            MOB last=first;
            for(final MOB target:targets)
            {
                if(seen.size()>slot || !Crownfall5eSpellcasting.inSpellRange(last,target,6) && target!=first
                    || !seen.add(target) || !caster.mayIFight(target) || target.location()!=caster.location()) break;
                if(com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellThief.negates(caster,target)) break;
                final int ac=Crownfall5eCombat.armorClass(target);
                final com.planet_ink.coffee_mud.Libraries.Crownfall5eWildMagic2024.Roll rolled=Crownfall5eSpellcasting.attackRoll(caster,target,true,bonus,ac);
                final int die=rolled.natural;
                if(!Crownfall5eSpellcasting.attackLands(caster,target,die,bonus+rolled.modifier,ac))
                { caster.tell("Chromatic Orb misses "+target.name()+"."); break; }
                final int[] dice=new int[(slot+2)*(die==20?2:1)];
                int damage=Crownfall5eDraconic2024.damageBonus(caster,element.weapon);
                final boolean maximize=com.planet_ink.coffee_mud.Libraries.Crownfall5eWildSurges.maximize(caster);
                for(int i=0;i<dice.length;i++)
                {
                    dice[i]=maximize?8:CMLib.dice().roll(1,8,0);
                    damage+=dice[i];
                }
                caster.tell("Chromatic Orb hits "+target.name()+" for "+damage+" damage before defenses.");
                CMLib.combat().postDamage(caster,target,this,damage,CMMsg.MASK_ALWAYS|element.message,
                    element.weapon,"The orb <DAMAGES> <T-NAME>.");
                if(!canBounce(dice)) break;
                last=target;
            }
            return true;
        });
    }

    public static boolean canBounce(final int[] dice)
    {
        final int[] sorted=dice.clone();
        Arrays.sort(sorted);
        for(int i=1;i<sorted.length;i++) if(sorted[i]==sorted[i-1]) return true;
        return false;
    }

    public boolean breathe(final MOB caster, final List<String> args, final int slot, final int dc)
    {
        final Element element=element(args);
        final Room room=caster.location();
        if(element==null || !element.basic() || room==null)
        { caster.tell("Choose ACID, COLD, FIRE, LIGHTNING, or POISON for Dragon's Breath."); return false; }
        final String name=String.join(" ",args.subList(1,args.size()));
        final MOB target=name.isEmpty() || name.equalsIgnoreCase("SELF")?caster:room.fetchInhabitant(name);
        if(target==null || !CMLib.flags().canBeSeenBy(target,caster)
            || (target!=caster && !Crownfall5eSpellcasting.inSpellRange(caster,target,0))
            || target.fetchEffect(ID())!=null)
        { caster.tell("Choose a visible creature within reach without an active Dragon's Breath."); return false; }
        final CMMsg msg=CMClass.getMsg(caster,target,this,Crownfall5eMetamagic.castCode(caster,verbalCastCode(caster,target,false)),
            "<S-NAME> grant(s) Dragon's Breath to <T-NAME>.");
        if(!room.okMessage(caster,msg) || !super.invoke(caster,args,target,false,0) || !proficiencyCheck(caster,0,false)) return false;
        room.send(caster,msg);
        final Breath effect=new Breath(element,slot,dc,Crownfall5eDraconic2024.damageBonus(caster,element.weapon));
        effect.startTickDown(caster,target,(int)Math.ceil(60000.0/CMProps.getTickMillis())+1);
        return target.fetchEffect(ID())==effect;
    }

    public static String exhale(final MOB mob, final String names)
    {
        if(Crownfall5eConditions.incapacitated(mob)) return "You cannot exhale Dragon's Breath while incapacitated.";
        final Ability effect=mob.fetchEffect(Crownfall5eDraconic2024.BREATH);
        if(!(effect instanceof Breath)) return "You need an active Dragon's Breath spell.";
        if(mob.location()==null) return "Choose nearby targets for Dragon's Breath.";
        final Breath power=(Breath)effect;
        final Room room=mob.location();
        final Set<MOB> targets=new java.util.LinkedHashSet<>();
        for(final String name:names.split("\\+",-1))
        {
            final MOB target=room.fetchInhabitant(name.trim());
            if(target==null || !Crownfall5eSpellcasting.inSpellRange(mob,target,3) || !mob.mayIFight(target)
                || !CMLib.flags().canBeSeenBy(target,mob)) return "Name visible foes within 15 feet, separated by +.";
            targets.add(target);
        }
        try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(mob,Crownfall5eInitiative.Cost.MAGIC,true))
        {
            if(use==null) return null;
            final CMMsg msg=CMClass.getMsg(mob,null,power,CMMsg.MSG_OK_VISUAL,"<S-NAME> exhale(s) draconic energy.");
            if(!room.okMessage(mob,msg)) return null;
            room.send(mob,msg);
            use.spend();
            final int raw=CMLib.dice().roll(power.slot+1,6,power.takeBonus());
            for(final MOB target:targets)
            {
                if(target.location()!=room || target.amDead()) continue;
                final int save=Crownfall5eSpellcasting.rollSaveAgainstSpell(target,Crownfall5eCombat.SavingThrow.DEXTERITY,power.dc,false,false);
                Crownfall5eSpellcasting.withResolvedCombat(power,()->{
                    CMLib.combat().postDamage(mob,target,power,save>=power.dc?raw/2:raw,CMMsg.MASK_ALWAYS|power.element.message,
                        power.element.weapon,"The draconic breath <DAMAGES> <T-NAME>.");
                    return true;
                });
            }
            return "Dragon's Breath resolves against "+targets.size()+" target(s).";
        }
    }

    private static final class Breath extends StdAbility
    {
        final Element element;
        final int slot, dc;
        private int bonus;

        Breath(final Element element, final int slot, final int dc, final int bonus)
        {
            this.element=element;
            this.slot=slot;
            this.dc=dc;
            this.bonus=bonus;
        }

        synchronized int takeBonus()
        {
            final int amount=bonus;
            bonus=0;
            return amount;
        }

        @Override public String ID() { return Crownfall5eDraconic2024.BREATH; }
        @Override public String name() { return "Dragon's Breath"; }
        @Override public String displayText() { return "(Dragon's Breath)"; }
        @Override public int classificationCode() { return Ability.ACODE_SPELL|Ability.DOMAIN_TRANSMUTATION; }
    }
}
