package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.PhyStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.RawMaterial;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDraconic2024.Element;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog.Spell;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;
import com.planet_ink.coffee_mud.core.interfaces.Environmental;
import com.planet_ink.coffee_mud.core.interfaces.Physical;
import com.planet_ink.coffee_mud.core.interfaces.Rideable;
import com.planet_ink.coffee_mud.core.interfaces.Tickable;

public final class Crownfall5eIllusionist2024
{
    public static final String MINOR="Spell_MinorImage", SILENT="Spell_CrownfallSilentImage";
    public static final String BEAST="Spell_CrownfallSummonBeast", FEY="Spell_CrownfallSummonFey";
    private static final String SELF="CROWNFALL2024_ILLUSORY_SELF_SPENT";
    private static final String READY="CROWNFALL2024_ILLUSORY_SELF_READY";
    private static final String FREE="CROWNFALL2024_PHANTASM_SPENT:";
    private static final String CANTRIP="CROWNFALL2024_ILLUSION_CANTRIP:";
    private static final ThreadLocal<MOB> SILENT_CAST=new ThreadLocal<>();
    private static final Map<MOB,Long> NATIVE_REACTION=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,WeakReference<Manifestation>> IMAGES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<MOB,WeakReference<Manifestation>> SPIRITS=Collections.synchronizedMap(new WeakHashMap<>());

    private enum Prop { BENCH, TABLE, SCREEN, STATUE, BRIDGE }

    private Crownfall5eIllusionist2024() {}

    public static int level(final MOB mob)
    {
        if(mob==null || mob.isMonster()) return 0;
        final int level=Crownfall5eWizard2024.level(mob);
        return level>=3 && "ILLUSION".equals(Crownfall5eSubclasses.selected(mob))?level:0;
    }

    public static boolean summon(final String id) { return BEAST.equals(id) || FEY.equals(id) || Crownfall5eDraconic2024.DRAGON.equals(id) || Crownfall5eCelestial2024.SUMMON.equals(id); }

    public static boolean alwaysPrepared(final MOB mob, final String id)
    {
        return (BEAST.equals(id) || FEY.equals(id)) && level(mob)>=6;
    }

    public static boolean grantsCantrip(final MOB mob, final String id)
    {
        if(level(mob)==0) return false;
        if(MINOR.equals(id)) return true;
        final Tattoo selected=Crownfall5eCharacterData.findByName(mob,CANTRIP);
        return selected!=null && selected.getTattooName().equalsIgnoreCase(CANTRIP+id)
            && Crownfall5eWizardSpellbook.knowsCantrip(mob,MINOR);
    }

    public static String bonusCantrip(final MOB mob, final String id)
    {
        synchronized(mob)
        {
            if(level(mob)==0 || !Crownfall5eWizardSpellbook.knowsCantrip(mob,MINOR))
                return "A bonus cantrip is available if Minor Illusion is already on your ordinary Wizard cantrip list.";
            if(Crownfall5eCharacterData.findByName(mob,CANTRIP)!=null) return "Your bonus cantrip is already selected.";
            final Spell spell=Crownfall5eSpellCatalog.find(id);
            if(spell==null || spell.level!=0 || !spell.availableTo("WIZARD") || grantsCantrip(mob,spell.id)
                || Crownfall5eWizardSpellbook.knowsCantrip(mob,spell.id))
                return "Choose a Wizard cantrip you do not already know.";
            mob.addTattoo(CANTRIP+spell.id);
            return "Improved Illusions grants "+spell.name+" as a bonus cantrip.";
        }
    }

    private static int award(final MOB mob, final int level, final Spell spell)
    {
        if(!spell.illusion || !Crownfall5eWizardSpellbook.canCopy(mob,level,spell.id)) return 0;
        return Crownfall5eEvoker2024.savantAward(Crownfall5eSpellSlots.maximumSlots("WIZARD",level).length,
            spell.level,i->Crownfall5eWizardSpellbook.savantUsed(mob,i));
    }

    public static String savant(final MOB mob, final String id)
    {
        if(mob.isInCombat() || Crownfall5eInitiative.enrolled(mob)) return "Claim Savant spells outside combat.";
        synchronized(mob)
        {
            final int level=level(mob);
            if(level==0) return "Illusion Savant requires an Illusionist.";
            final Spell spell=Crownfall5eSpellCatalog.find(id);
            final int award=spell==null?0:award(mob,level,spell);
            if(award==0) return "Choose an eligible Illusion spell shown by 5E ILLUSIONIST.";
            return Crownfall5eWizardSpellbook.addSavant(mob,spell,award)
                ?"Illusion Savant adds "+spell.name+" to your Wizard spellbook.":"The Savant choice could not be recorded.";
        }
    }

    public static boolean verbalOmitted(final MOB mob) { return SILENT_CAST.get()==mob; }

    static int rangeFeet(final int base, final boolean improved)
    {
        return improved && base>=10?base+60:base;
    }

    public static String ready(final MOB mob, final boolean enabled)
    {
        if(level(mob)<10) return "Illusory Self requires Illusionist level 10.";
        synchronized(mob)
        {
            if(enabled) mob.addTattoo(READY);
            else mob.delTattoo(READY);
        }
        return "Illusory Self is "+(enabled?"readied for the next hit.":"off.");
    }

    public static boolean deflect(final MOB attacker, final MOB target)
    {
        if(attacker==target || target==null || target.findTattoo(READY)==null || target.findTattoo(SELF)!=null
            || level(target)<10 || Crownfall5eConditions.incapacitated(target)) return false;
        try(final Use use=Crownfall5eInitiative.reserve(target,Cost.REACTION,false))
        {
            if(use==null) return false;
            synchronized(target)
            {
                if(target.findTattoo(READY)==null || target.findTattoo(SELF)!=null) return false;
                final long round=Crownfall5eActiveFeatures.round();
                if(!use.managed() && Long.valueOf(round).equals(NATIVE_REACTION.get(target))) return false;
                target.addTattoo(SELF);
                if(!use.managed()) NATIVE_REACTION.put(target,round);
                use.spend();
            }
        }
        target.tell("Illusory Self intercepts the hit. The attack misses you.");
        attacker.tell("Your hit strikes an illusion. The attack misses.");
        return true;
    }

    public static String recharge(final MOB mob, final int slot)
    {
        final int level=level(mob);
        if(level<10) return "Illusory Self requires Illusionist level 10.";
        synchronized(mob)
        {
            if(mob.findTattoo(SELF)==null) return "Illusory Self is already available.";
            if(slot<2 || !Crownfall5eSpellSlots.spend(mob,"WIZARD",level,slot)) return "Choose an available spell slot of level 2 or higher.";
            mob.delTattoo(SELF);
            return "Illusory Self is restored using a level-"+slot+" spell slot.";
        }
    }

    static void rest(final MOB mob, final boolean longRest)
    {
        if(level(mob)==0) return;
        mob.delTattoo(SELF);
        if(longRest)
        {
            mob.delTattoo(FREE+BEAST);
            mob.delTattoo(FREE+FEY);
        }
    }

    public static final class Cast
    {
        private final MOB caster;
        private final Spell spell;
        private final int slot;
        private final boolean free, spectral, improved, bonus, custom, brief;
        private final Element dragonElement, dragonBreath;
        private final Prop prop;
        private final String sound, form, anchor;
        private Manifestation image;

        Cast(final MOB caster, final Spell spell, final int slot, final boolean free, final boolean brief, final List<String> args)
        {
            this.caster=caster;
            this.spell=spell;
            this.slot=slot;
            this.free=free;
            this.brief=brief;
            final boolean dragon=Crownfall5eDraconic2024.DRAGON.equals(spell.id);
            final int level=level(caster);
            final boolean minor=MINOR.equals(spell.id);
            bonus=minor && level>0 && (args.isEmpty() || !args.get(0).equalsIgnoreCase("ACTION"));
            if(minor && level>0 && !bonus) args.remove(0);
            final boolean summoning=summon(spell.id);
            final boolean celestial=Crownfall5eCelestial2024.SUMMON.equals(spell.id);
            spectral=summoning && !dragon && !celestial && level>=6 && (free || (!args.isEmpty() && args.get(0).equalsIgnoreCase("ILLUSION")));
            if(summoning && !dragon && !celestial && !args.isEmpty() && args.get(0).equalsIgnoreCase("ILLUSION")) args.remove(0);
            improved=level>0 && (spell.illusion || spectral);
            if(free && caster.findTattoo(FREE+spell.id)!=null)
                throw new IllegalArgumentException("That free phantasmal casting returns after a long rest.");
            final String mode=args.isEmpty()?"":args.get(0).toUpperCase(Locale.ROOT);
            custom=summoning || SILENT.equals(spell.id) || (minor && ("IMAGE".equals(mode) || "BOTH".equals(mode) || "SOUND".equals(mode)));
            final int count=args.size();
            if(custom && count>1 && args.get(count-1).startsWith("@")) anchor=args.remove(count-1).substring(1);
            else anchor="";
            dragonElement=dragon?(args.isEmpty()?Element.FIRE:Element.parse(mode)):null;
            dragonBreath=dragon && args.size()>1?Element.parse(args.get(1)):dragonElement;
            if(dragon)
            {
                if(dragonElement==null || !dragonElement.basic() || dragonBreath==null || !dragonBreath.basic() || args.size()>2)
                    throw new IllegalArgumentException("Choose ACID, COLD, FIRE, LIGHTNING, or POISON as shared resistance and optional breath type.");
                form=dragonElement.name();
                prop=null;
                sound="";
            }
            else if(celestial)
            {
                form=args.isEmpty()?"AVENGER":mode;
                if(args.size()>1 || !("AVENGER".equals(form) || "DEFENDER".equals(form)))
                    throw new IllegalArgumentException("Choose AVENGER or DEFENDER for Summon Celestial.");
                prop=null;
                sound="";
            }
            else if(summoning)
            {
                form=args.isEmpty()?(BEAST.equals(spell.id)?"LAND":"FUMING"):mode;
                if(args.size()>1 || !(BEAST.equals(spell.id)?("LAND".equals(form)||"AIR".equals(form)||"WATER".equals(form))
                    :("FUMING".equals(form)||"MIRTHFUL".equals(form)||"TRICKSY".equals(form))))
                    throw new IllegalArgumentException("Choose "+(BEAST.equals(spell.id)?"LAND, AIR, or WATER.":"FUMING, MIRTHFUL, or TRICKSY."));
                prop=null;
                sound="";
            }
            else if(custom)
            {
                form="";
                final boolean both="BOTH".equals(mode), soundOnly="SOUND".equals(mode);
                if(both && !improved) throw new IllegalArgumentException("Only an Illusionist can make both a sound and an image with Minor Illusion.");
                final int index=minor?1:0;
                prop=soundOnly?null:parseProp(args,index);
                if(both || soundOnly)
                {
                    final int start=both?index+1:index;
                    sound=String.join(" ",args.subList(start,args.size()));
                    if(!sound.matches("[\\p{L}\\p{N} ,.!?'()-]{1,100}"))
                        throw new IllegalArgumentException("Describe a sound in up to 100 characters without markup.");
                }
                else
                {
                    if(args.size()!=index+1) throw new IllegalArgumentException("Choose one image object.");
                    sound="";
                }
            }
            else { prop=null; sound=""; form=""; }
        }

        private int investigationDC;

        public boolean bonus() { return bonus; }
        public boolean bonusAvailable(final Use use) { return !bonus || Crownfall5eClassSpell.bonusAvailable(caster,use); }
        public void spendBonus(final Use use) { Crownfall5eClassSpell.spendBonus(caster,use); }
        public boolean custom() { return custom; }

        public boolean invoke(final BooleanSupplier call)
        {
            if(!improved) return call.getAsBoolean();
            final MOB previous=SILENT_CAST.get();
            SILENT_CAST.set(caster);
            try
            {
                if(!free) return call.getAsBoolean();
                synchronized(caster)
                {
                    if(caster.findTattoo(FREE+spell.id)!=null || !call.getAsBoolean()) return false;
                    caster.addTattoo(FREE+spell.id);
                    return true;
                }
            }
            finally
            {
                if(previous==null) SILENT_CAST.remove();
                else SILENT_CAST.set(previous);
            }
        }

        public Ability castingAbility()
        {
            return new Manifestation(spell.id,spell.name,0,false,null,0,0,"");
        }

        public boolean create(final Ability ability)
        {
            final Room room=caster.location();
            if(room==null) return false;
            final MOB placement=anchor.isEmpty()?caster:room.fetchInhabitant(anchor);
            if(!anchor.isEmpty())
            {
                final MOB target=placement;
                final int feet=rangeFeet(summon(spell.id) && !Crownfall5eDraconic2024.DRAGON.equals(spell.id)?90:(spell.level==0?30:60),improved);
                if(target==null || !CMLib.flags().canBeSeenBy(target,caster)
                    || !Crownfall5eSpellcasting.inSpellRange(caster,target,feet/5))
                {
                    caster.tell("Choose an anchor you can see within "+feet+" feet in this room.");
                    return false;
                }
            }
            final boolean noVerbal=improved || MINOR.equals(spell.id);
            final int code=noVerbal?CMMsg.MSG_CAST_SOMANTIC_SPELL:CMMsg.MSG_CAST_VERBAL_SPELL;
            final CMMsg message=CMClass.getMsg(caster,null,ability,code,"<S-NAME> cast(s) "+spell.name+".");
            if(!room.okMessage(caster,message)) return false;
            room.send(caster,message);
            if(summon(spell.id)) return createSpirit(room,placement);
            if(prop!=null)
            {
                final Item item=object(room,prop,false);
                image=new Manifestation(spell.id,spell.name,spell.level==0?60:600,false,prop,0,0,"");
                image.investigationDC=investigationDC;
                image.attach(caster,item);
                if(spell.level>0)
                {
                    Crownfall5eConcentration.effectAttached(image);
                    IMAGES.put(caster,new WeakReference<>(image));
                }
                room.show(caster,item,CMMsg.MSG_OK_VISUAL,"<T-NAME> appears.");
            }
            if(!sound.isEmpty()) room.show(caster,null,CMMsg.MSG_NOISE,"An illusory sound: "+sound);
            return true;
        }

        public void complete(final boolean paid)
        {
            if(paid && image!=null && SILENT.equals(spell.id)) image.paid=true;
        }

        private boolean createSpirit(final Room room, final MOB placement)
        {
            final boolean beast=BEAST.equals(spell.id);
            final boolean dragon=Crownfall5eDraconic2024.DRAGON.equals(spell.id);
            final boolean celestial=Crownfall5eCelestial2024.SUMMON.equals(spell.id);
            final MOB spirit=CMClass.getMOB("GenMob");
            if(spirit==null) return false;
            final String kind=dragon?"draconic":celestial?"celestial":beast?"bestial":"fey";
            final String name=(spectral?"a spectral ":"a ")+kind+" spirit";
            spirit.setName(name);
            spirit.setDisplayText(name+" waits here.");
            spirit.setDescription("A "+form.toLowerCase(Locale.ROOT)+" spirit called by "+caster.name()+".");
            spirit.setSavable(false);
            spirit.basePhyStats().setRejuv(PhyStats.NO_REJUV);
            final Crownfall5eCharacterData.Record record=Crownfall5eCharacterData.load(caster);
            final String cls=record.characterClass.name();
            spirit.basePhyStats().setLevel(record.level);
            if(dragon || celestial || "AIR".equals(form)) spirit.basePhyStats().setDisposition(PhyStats.IS_FLYING);
            if(dragon)
            {
                spirit.basePhyStats().setSensesMask(PhyStats.CAN_SEE_DARK);
                spirit.baseCharStats().setStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_STRENGTH,19);
                spirit.baseCharStats().setStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_DEXTERITY,14);
                spirit.baseCharStats().setStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CONSTITUTION,17);
                spirit.baseCharStats().setStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_WISDOM,14);
                spirit.baseCharStats().setStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_CHARISMA,14);
                for(final String condition:new String[]{"CHARMED","FRIGHTENED","POISONED"})
                    spirit.addTattoo("CROWNFALL5E_IMMUNE:"+condition);
            }
            if("WATER".equals(form)) spirit.basePhyStats().setDisposition(PhyStats.IS_SWIMMING);
            if(celestial)
            {
                spirit.basePhyStats().setSensesMask(PhyStats.CAN_SEE_DARK);
                spirit.addTattoo("CROWNFALL5E_TYPE:CELESTIAL");
                spirit.addTattoo("CROWNFALL5E_IMMUNE:CHARMED");
                spirit.addTattoo("CROWNFALL5E_IMMUNE:FRIGHTENED");
            }
            spirit.baseState().setHitPoints(dragon?dragonHP(slot):celestial?40+10*(slot-5):spiritHP(beast,form,slot,free));
            spirit.addTattoo("SYSTEM_SUMMONED");
            spirit.addTattoo("SUMMONED_BY:"+caster.Name());
            final Ability noXP=CMClass.getAbility("Prop_ModExperience","0");
            if(noXP!=null) spirit.addNonUninvokableEffect(noXP);
            spirit.recoverPhyStats();
            spirit.recoverCharStats();
            spirit.recoverMaxState();
            spirit.resetToMaxState();
            spirit.bringToLife(room,true);
            final int score=caster.charStats().getStat(Crownfall5eSpellcasting.abilityStat(cls));
            final int attack=Crownfall5eSpellcasting.spellAttackBonus(cls,record.level,score);
            final Manifestation effect=new Manifestation(spell.id,spell.name,brief?60:3600,false,null,slot,attack,form);
            effect.dragonElement=dragonElement;
            effect.dragonBreath=dragonBreath;
            effect.saveDC=Crownfall5eSpellcasting.spellSaveDC(cls,record.level,score);
            effect.position=new WeakReference<>(placement);
            effect.attach(caster,spirit);
            final WeakReference<Manifestation> previous=SPIRITS.put(caster,new WeakReference<>(effect));
            final Manifestation old=previous==null?null:previous.get();
            if(old!=null && old.alive()) old.unInvoke();
            if(!Crownfall5eInitiative.enrolled(caster)) CMLib.commands().postFollow(spirit,caster,true);
            caster.tell("Your "+(spectral?"spectral ":"")+kind+" spirit arrives with "+spirit.maxState().getHitPoints()+" maximum HP.");
            return true;
        }
    }

    public static Cast cast(final MOB mob, final Spell spell, final int slot, final boolean free, final List<String> args)
    {
        return cast(mob,spell,slot,free,false,args);
    }

    public static Cast cast(final MOB mob, final Spell spell, final int slot, final boolean free, final boolean brief, final List<String> args)
    {
        return new Cast(mob,spell,slot,free,brief,args);
    }

    static Cast shadowMinor(final MOB monk, final List<String> args, final int dc)
    {
        final Cast cast=cast(monk,Crownfall5eSpellCatalog.find(MINOR),0,false,args);
        cast.investigationDC=dc;
        return cast;
    }

    static int dragonHP(final int slot) { return 50+10*(slot-5); }

    static int spiritHP(final boolean beast, final String form, final int slot, final boolean free)
    {
        final int hp=beast?("AIR".equals(form)?20:30)+5*(slot-2):30+10*(slot-3);
        return free?hp/2:hp;
    }

    private static Prop parseProp(final List<String> args, final int index)
    {
        if(index<args.size())
        {
            try { return Prop.valueOf(args.get(index).toUpperCase(Locale.ROOT)); }
            catch(final IllegalArgumentException ignored) { }
        }
        throw new IllegalArgumentException("Choose BENCH, TABLE, SCREEN, STATUE, or BRIDGE.");
    }

    private static Item object(final Room room, final Prop prop, final boolean real)
    {
        final boolean seat=real && (prop==Prop.BENCH || prop==Prop.TABLE || prop==Prop.BRIDGE);
        final Item item=CMClass.getItem(seat?"GenRideable":"GenItem");
        final String noun=prop.name().toLowerCase(Locale.ROOT);
        item.setName(real?"a tangible "+noun:"an illusory "+noun);
        item.setDisplayText((real?"A tangible ":"An illusory ")+noun+" is here.");
        item.setDescription(real?"The solid object is held together by shadow magic.":"The image has no solid substance.");
        item.setMaterial(real?RawMaterial.RESOURCE_OAK:RawMaterial.RESOURCE_NOTHING);
        item.setBaseValue(0);
        item.setSavable(false);
        CMLib.flags().setGettable(item,false);
        if(seat)
        {
            final Rideable furniture=(Rideable)item;
            furniture.setRideBasis(prop==Prop.TABLE?Rideable.Basis.FURNITURE_TABLE:Rideable.Basis.FURNITURE_SIT);
            furniture.setRiderCapacity(4);
        }
        item.recoverPhyStats();
        room.addItem(item);
        return item;
    }

    public static String reality(final MOB mob, final String direction)
    {
        if(level(mob)<14) return "Illusory Reality requires Illusionist level 14.";
        if(Crownfall5eConditions.incapacitated(mob)) return "You cannot use Illusory Reality while incapacitated.";
        final WeakReference<Manifestation> ref=IMAGES.get(mob);
        final Manifestation image=ref==null?null:ref.get();
        synchronized(mob)
        {
            if(image==null || !image.paid || !image.alive() || !(image.affecting() instanceof Item)
                || ((Item)image.affecting()).owner()!=mob.location())
                return "Maintain a slotted Silent Image of an object in this room.";
            if(image.realized) return "This casting has already made an object real.";
            final int exit=direction.isEmpty()?-1:CMLib.directions().getGoodDirectionCode(direction);
            if(!direction.isEmpty() && (image.prop!=Prop.BRIDGE || exit<0 || mob.location().getRoomInDir(exit)==null
                || mob.location().getExitInDir(exit)==null || !mob.location().getExitInDir(exit).isOpen()))
                return "Choose an open adjacent direction for an illusory bridge.";
            try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(mob,use)) return null;
                final Item real=object(mob.location(),image.prop,true);
                new Manifestation("CrownfallIllusoryReality","Illusory Reality",60,true,image.prop,0,exit,"").attach(mob,real);
                image.realized=true;
                Crownfall5eClassSpell.spendBonus(mob,use);
                return "Illusory Reality makes "+real.name()+" real for one minute.";
            }
        }
    }

    public static String cross(final MOB mob)
    {
        final Room room=mob.location();
        if(room==null) return "There is no tangible bridge here.";
        for(int i=0;i<room.numItems();i++)
        {
            final Item item=room.getItem(i);
            final Ability ability=item==null?null:item.fetchEffect("CrownfallIllusoryReality");
            if(!(ability instanceof Manifestation)) continue;
            final Manifestation prop=(Manifestation)ability;
            if(prop.prop==Prop.BRIDGE && prop.attack>=0 && prop.alive())
                return CMLib.tracking().walk(mob,prop.attack,false,false)?"You cross the tangible bridge.":null;
        }
        return "There is no tangible bridge with a crossing here.";
    }

    private static Manifestation spirit(final MOB caster)
    {
        final WeakReference<Manifestation> ref=SPIRITS.get(caster);
        final Manifestation spirit=ref==null?null:ref.get();
        return spirit!=null && spirit.alive()?spirit:null;
    }

    static int spiritArmor(final MOB mob)
    {
        Ability ability=mob.fetchEffect(BEAST);
        if(ability==null) ability=mob.fetchEffect(FEY);
        if(ability==null) ability=mob.fetchEffect(Crownfall5eDraconic2024.DRAGON);
        if(ability==null) ability=mob.fetchEffect(Crownfall5eCelestial2024.SUMMON);
        if(!(ability instanceof Manifestation)) return -1;
        final Manifestation spirit=(Manifestation)ability;
        if(Crownfall5eCelestial2024.SUMMON.equals(spirit.id))
            return 11+spirit.slot+("DEFENDER".equals(spirit.form)?2:0);
        return (Crownfall5eDraconic2024.DRAGON.equals(spirit.id)?14:13)+spirit.slot;
    }

    static boolean dragonResistance(final MOB mob, final int type, final int code)
    {
        final Ability effect=mob.fetchEffect(Crownfall5eDraconic2024.DRAGON);
        if(effect instanceof Manifestation)
        {
            for(final Element option:Element.values())
                if(option.basic() && option.matches(type,code)) return true;
            return false;
        }
        final Manifestation companion=spirit(mob);
        return companion!=null && companion.dragonElement!=null && companion.dragonElement.matches(type,code);
    }

    public static String order(final MOB mob, final MOB target, final boolean clear)
    {
        final Manifestation effect=spirit(mob);
        if(effect==null) return "You have no active summoned spirit.";
        if(clear) { effect.target=null; return "Your spirit is no longer ordered to attack."; }
        final MOB spirit=(MOB)effect.affecting();
        if(target==null || target==spirit || target==mob || target.location()!=spirit.location()
            || !mob.mayIFight(target) || !CMLib.flags().canBeSeenBy(target,mob))
            return "Choose a visible foe in your spirit's room.";
        effect.target=new WeakReference<>(target);
        return "Your spirit is ordered to attack "+target.name()+".";
    }

    public static String celestialOrder(final MOB mob, final MOB target, final boolean clear)
    {
        final Manifestation effect=spirit(mob);
        return effect==null || !Crownfall5eCelestial2024.SUMMON.equals(effect.id)
            ?"You have no active celestial spirit.":order(mob,target,clear);
    }

    public static String celestialTouch(final MOB mob, final MOB target)
    {
        final Manifestation effect=spirit(mob);
        if(effect==null || !Crownfall5eCelestial2024.SUMMON.equals(effect.id)) return "You have no active celestial spirit.";
        final MOB spirit=(MOB)effect.affecting();
        if(target==null || target==spirit || target.amDead() || target.location()!=spirit.location()
            || effect.distance(spirit,target)>0 || !CMLib.flags().canBeSeenBy(target,spirit))
            return "Choose a nearby creature for the celestial's Healing Touch.";
        synchronized(effect)
        {
            if(effect.touchSpent) return "That celestial has used Healing Touch.";
            effect.touchTarget=new WeakReference<>(target);
        }
        return "Your celestial will use Healing Touch on "+target.name(mob)+" on its next turn.";
    }

    public static String step(final MOB owner, final MOB target, final MOB charm, final boolean here, final boolean clear)
    {
        final Manifestation effect=spirit(owner);
        if(effect==null || !FEY.equals(effect.id)) return "Summon a Fey Spirit before ordering Fey Step.";
        if(clear)
        {
            effect.queueStep(null);
            return "Fey Step order cleared.";
        }
        final MOB fey=(MOB)effect.affecting();
        if(!here && !effect.reachable(fey,target)) return "Choose a visible anchor within 30 feet of your fey.";
        if(charm!=null && !"MIRTHFUL".equals(effect.form)) return "The CHARM option requires a Mirthful fey.";
        final MOB subject=charm!=null?charm:target;
        final MOB destination=here?effect.position(fey):target;
        if("MIRTHFUL".equals(effect.form) && !effect.canCharm(fey,destination,subject))
            return "Choose a visible creature within 10 feet of the destination for Mirthful Fey Step.";
        effect.queueStep(new Step(target,subject,here));
        return "Fey Step is queued for your spirit's next turn.";
    }

    private static final class Step
    {
        final WeakReference<MOB> target, charm;
        final boolean here;

        Step(final MOB target, final MOB charm, final boolean here)
        {
            this.target=new WeakReference<>(target);
            this.charm=new WeakReference<>(charm);
            this.here=here;
        }
    }

    static void endTurn(final MOB caster, final long turn)
    {
        final Manifestation spirit=spirit(caster);
        if(spirit!=null) spirit.takeTurn(turn);
    }

    public static String status(final MOB mob)
    {
        final int level=level(mob);
        if(level==0) return "Illusionist features require Wizard level 3 and the Illusionist subclass.";
        final List<String> spells=new ArrayList<>();
        for(final Spell spell:Crownfall5eSpellCatalog.all())
            if(award(mob,level,spell)>0) spells.add(spell.id);
        return "Illusion Savant options: "+spells+".\nImproved Illusions grants Minor Illusion."
            +(level>=6?"\nFree spectral summons: Beast "+(mob.findTattoo(FREE+BEAST)==null?"ready":"spent")
                +", Fey "+(mob.findTattoo(FREE+FEY)==null?"ready":"spent")+".":"")
            +(level>=10?"\nIllusory Self: "+(mob.findTattoo(SELF)==null?"available":"spent")
                +(mob.findTattoo(READY)==null?".":" (readied)."):"")
            +(level>=14?"\nIllusory Reality can make one object from a slotted Silent Image real.":"");
    }

    private static final class Manifestation extends StdAbility
    {
        private final String id, name, form;
        private final long expires;
        private final int seconds, slot, attack;
        private final boolean real;
        private final Prop prop;
        private volatile boolean paid, realized;
        private volatile WeakReference<MOB> target;
        private volatile WeakReference<MOB> position;
        private Step pendingStep;
        private WeakReference<MOB> touchTarget;
        private boolean touchSpent;
        private int saveDC, investigationDC;
        private Element dragonElement, dragonBreath;
        private long lastTurn=Long.MIN_VALUE;

        Manifestation(final String id, final String name, final int seconds, final boolean real, final Prop prop,
                      final int slot, final int attack, final String form)
        {
            this.id=id;
            this.name=name;
            this.seconds=seconds;
            this.real=real;
            this.prop=prop;
            this.slot=slot;
            this.attack=attack;
            this.form=form;
            expires=System.nanoTime()+seconds*1_000_000_000L;
            setProficiency(100);
        }

        @Override public String ID() { return id; }
        @Override public String name() { return name; }
        @Override public int classificationCode() { return Ability.ACODE_SPELL|Ability.DOMAIN_ILLUSION; }

        void attach(final MOB owner, final Physical physical)
        {
            startTickDown(owner,physical,(int)Math.ceil(1000.0*seconds/CMProps.getTickMillis())+2);
        }

        boolean alive()
        {
            return affecting()!=null && !affecting().amDestroyed() && affecting().fetchEffect(id)==this
                && System.nanoTime()-expires<0;
        }

        @Override public void executeMsg(final Environmental host, final CMMsg msg)
        {
            super.executeMsg(host,msg);
            if(investigationDC<=0 || msg.target()!=affecting() || msg.targetMinor()!=CMMsg.TYP_EXAMINE) return;
            final MOB examiner=msg.source();
            try(final Use action=Crownfall5eInitiative.reserve(examiner,Crownfall5eInitiative.Cost.ACTION,false))
            {
                if(action==null) return;
                final int intelligence=examiner.charStats().getStat(com.planet_ink.coffee_mud.Common.interfaces.CharStats.STAT_INTELLIGENCE);
                final int result=CMLib.dice().roll(1,20,0)+Crownfall5eCombat.abilityModifier(intelligence);
                if(result>=investigationDC) examiner.tell("You discern that the object is a Minor Illusion.");
                action.spend();
            }
        }

        @Override public boolean okMessage(final Environmental host, final CMMsg msg)
        {
            if(affecting() instanceof MOB && msg.source()==affecting())
            {
                if(msg.sourceMinor()==CMMsg.TYP_WEAPONATTACK) return false;
                if(msg.sourceMinor()==CMMsg.TYP_DEATH)
                {
                    unInvoke();
                    return false;
                }
            }
            return super.okMessage(host,msg);
        }

        @Override public boolean tick(final Tickable ticking, final int tickID)
        {
            if(!alive() || (affecting() instanceof MOB && (((MOB)affecting()).amDead() || ((MOB)affecting()).curState().getHitPoints()<=0)))
            {
                unInvoke();
                return false;
            }
            if(affecting() instanceof MOB && invoker()!=null && !Crownfall5eInitiative.enrolled(invoker()))
                takeTurn(-1-Crownfall5eActiveFeatures.round());
            return super.tick(ticking,tickID);
        }

        private MOB position(final MOB fey)
        {
            final WeakReference<MOB> previous=position;
            final MOB anchor=previous==null?null:previous.get();
            final MOB owner=invoker();
            return anchor!=null && anchor.location()==fey.location()?anchor:
                (owner!=null && owner.location()==fey.location()?owner:fey);
        }

        private int distance(final MOB fey, final MOB target)
        {
            final MOB anchor=position(fey);
            return target==anchor?0:Crownfall5eMobTopple2024.range(anchor,target);
        }

        boolean reachable(final MOB fey, final MOB target)
        {
            return target!=null && !target.amDead() && !target.amDestroyed() && fey.location()!=null
                && target.location()==fey.location() && CMLib.flags().canBeSeenBy(target,fey)
                && Crownfall5eFeyStep2024.inStepRange(distance(fey,target));
        }

        boolean canCharm(final MOB fey, final MOB anchor, final MOB target)
        {
            final MOB owner=invoker();
            return owner!=null && target!=null && target!=owner && target!=fey && !target.amDead()
                && !target.amDestroyed() && target.location()==fey.location()
                && (target==anchor || Crownfall5eMobTopple2024.range(anchor,target)<=2)
                && owner.mayIFight(target) && CMLib.flags().canBeSeenBy(target,fey);
        }

        synchronized void queueStep(final Step order) { pendingStep=order; }

        void takeTurn(final long turn)
        {
            final MOB fey=(MOB)affecting();
            if(fey==null || !alive() || fey.amDead()) return;
            final Step order;
            synchronized(this)
            {
                if(lastTurn==turn) return;
                lastTurn=turn;
                order=pendingStep;
                pendingStep=null;
            }
            try
            {
                if(Crownfall5eConditions.incapacitated(fey)) return;
                final MOB owner=invoker();
                if(owner==null || fey.location()==null || owner.location()!=fey.location()) return;
                if(order!=null)
                {
                    final MOB anchor=order.here?position(fey):order.target.get();
                    if(order.here || reachable(fey,anchor))
                    {
                        position=new WeakReference<>(anchor);
                        owner.tell("Your fey teleports with Fey Step.");
                        if("MIRTHFUL".equals(form))
                        {
                            final MOB subject=order.charm.get();
                            if(canCharm(fey,anchor,subject)) Crownfall5eFeyStep2024.mirthful(owner,fey,subject,saveDC);
                            else owner.tell("The Mirthful target is no longer within reach.");
                        }
                        else if("TRICKSY".equals(form)) Crownfall5eFeyStep2024.tricksy(fey,anchor,turn);
                    }
                    else owner.tell("Your fey cannot reach the chosen Fey Step destination.");
                }
                if(!healCelestial(fey,owner)) attack(turn);
            }
            finally
            {
                if(FEY.equals(id)) Crownfall5eFeyStep2024.endTurn(fey,turn);
            }
        }

        private boolean healCelestial(final MOB spirit, final MOB owner)
        {
            final MOB target;
            synchronized(this)
            {
                if(touchTarget==null || touchSpent) return false;
                target=touchTarget.get();
                touchTarget=null;
                if(target==null || target.amDead() || target.location()!=spirit.location()
                    || distance(spirit,target)>0 || !CMLib.flags().canBeSeenBy(target,spirit)) return false;
                touchSpent=true;
            }
            final int hp=Crownfall5eConditions.healAmount(target,CMLib.dice().roll(2,8,slot));
            owner.tell("Your celestial's Healing Touch restores "+hp+" HP to "+target.name(owner)+".");
            return true;
        }

        private void attack(final long turn)
        {
            final WeakReference<MOB> aim=target;
            final MOB foe=aim==null?null:aim.get();
            final MOB spirit=(MOB)affecting();
            final MOB owner=invoker();
            if(!alive() || foe==null || spirit.amDead() || foe.amDead() || owner==null
                || spirit.location()==null || spirit.location()!=owner.location() || foe.location()!=spirit.location()
                || !owner.mayIFight(foe) || !spirit.mayIFight(foe)
                || distance(spirit,foe)>("AVENGER".equals(form)?119:dragonElement!=null?6:0)
                || (!CMLib.flags().canBeSeenBy(foe,spirit) && !Crownfall5eFeyStep2024.obscures(spirit,foe))
                || (turn>0 && !Crownfall5eInitiative.enrolled(foe))) return;
            final boolean beast=BEAST.equals(id);
            for(int strike=0;strike<slot/2 && !foe.amDead() && (dragonElement==null || distance(spirit,foe)<=2);strike++)
            {
                final boolean guided=Crownfall5eCelestial2024.takeGuidance(foe);
                final Crownfall5eWildMagic2024.Roll roll=Crownfall5eWildMagic2024.roll(spirit,Crownfall5eDiviner2024.Test.ATTACK,
                    !Crownfall5eClockwork2024.inTrance(foe) && (guided || Crownfall5eZealot2024.inspired(spirit) || Crownfall5eWildHeart2024.wolf(spirit,foe) || (strike==0 && "FUMING".equals(form)) || Crownfall5eFeyStep2024.obscures(foe,spirit)),
                    Crownfall5eFeyStep2024.obscures(spirit,foe) || Crownfall5eWildHeart2024.lion(spirit,foe),null);
                final int die=roll.natural;
                if(Crownfall5eSpellcasting.attackLands(spirit,foe,die,attack+roll.modifier,Crownfall5eCombat.armorClass(foe)))
                {
                    final boolean rend=dragonElement!=null;
                    if(Crownfall5eCelestial2024.SUMMON.equals(id))
                    {
                        final boolean defender="DEFENDER".equals(form);
                        final int damage=CMLib.dice().roll((defender?1:2)*(die==20?2:1),defender?10:6,(defender?3:2)+slot);
                        CMLib.combat().postDamage(spirit,foe,null,damage,CMMsg.MASK_ALWAYS|CMMsg.TYP_LASER,
                            Weapon.TYPE_LASERING,"<S-NAME> <DAMAGES> <T-NAME> with radiant energy.");
                        if(defender) Crownfall5eConditions.offerTemporary(spirit,CMLib.dice().roll(1,10,0));
                        continue;
                    }
                    final int dice=(beast || rend?1:2)*(die==20?2:1);
                    final int amount=CMLib.dice().roll(dice,beast?8:6,(beast || rend?4:3)+slot);
                    CMLib.combat().postDamage(spirit,foe,null,amount,CMMsg.MASK_ALWAYS|CMMsg.TYP_JUSTICE,
                        beast || rend?Weapon.TYPE_PIERCING:Weapon.TYPE_SLASHING,"<S-NAME> <DAMAGES> <T-NAME>.");
                }
                else owner.tell(spirit.name()+" misses "+foe.name()+".");
            }
            if(dragonElement!=null && !foe.amDead() && foe.location()==spirit.location())
            {
                final int raw=CMLib.dice().roll(2,6,0);
                final int save=Crownfall5eSpellcasting.rollSaveAgainstSpell(foe,Crownfall5eCombat.SavingThrow.DEXTERITY,saveDC,false,false);
                CMLib.combat().postDamage(spirit,foe,null,save>=saveDC?raw/2:raw,CMMsg.MASK_ALWAYS|dragonBreath.message,
                    dragonBreath.weapon,"The draconic breath <DAMAGES> <T-NAME>.");
            }
        }

        @Override public void unInvoke()
        {
            final Physical thing=affecting();
            if(FEY.equals(id) && thing instanceof MOB) Crownfall5eFeyStep2024.dismiss((MOB)thing);
            super.unInvoke();
            if(thing==null || thing.amDestroyed()) return;
            final Room room=CMLib.map().roomLocation(thing);
            if(thing instanceof Rideable)
            {
                for(final com.planet_ink.coffee_mud.core.interfaces.Rider rider:Collections.list(((Rideable)thing).riders()))
                    rider.setRiding(null);
            }
            if(room!=null && (real || prop!=null))
                room.showHappens(CMMsg.MSG_OK_VISUAL,thing.name()+" fades.");
            thing.destroy();
        }
    }
}
