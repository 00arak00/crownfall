package com.planet_ink.coffee_mud.Libraries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.planet_ink.coffee_mud.Abilities.Prayers.Prayer_CureLight;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_BurningHands;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_ShockingGrasp;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.MiscMagic;
import com.planet_ink.coffee_mud.Items.interfaces.Potion;
import com.planet_ink.coffee_mud.Items.interfaces.Scroll;
import com.planet_ink.coffee_mud.Items.interfaces.Wand;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;

public final class Crownfall5eThiefItems
{
    private static final String BOND="Prop_CrownfallAttunement";
    private static final ThreadLocal<Ability> ITEM_SPELL=new ThreadLocal<>();

    public static boolean itemCasting(final Ability spell)
    {
        return ITEM_SPELL.get()==spell;
    }
    private static final Map<MOB,BondRequest> PENDING=Collections.synchronizedMap(new WeakHashMap<>());

    private static final class BondRequest
    {
        final WeakReference<Item> item;
        final boolean bind;
        BondRequest(final Item item, final boolean bind) { this.item=new WeakReference<>(item); this.bind=bind; }
    }

    private Crownfall5eThiefItems() {}

    public static boolean usable(final MOB actor, final Item item)
    {
        final Ability bond=item.fetchEffect(BOND);
        return bond==null || (actor.isMine(item) && bond.text().equalsIgnoreCase(actor.Name()));
    }

    public static boolean keepsCharge(final MOB actor)
    {
        if(Crownfall5eThief2024.level(actor)<13 || CMLib.dice().roll(1,6,0)!=6) return false;
        actor.tell("Use Magic Device preserves the charge.");
        return true;
    }

    private static Item owned(final MOB actor, final String name)
    {
        if(name.isEmpty()) return null;
        final Item item=actor.findItem(name);
        return item!=null && actor.isMine(item) && !item.amDestroyed()?item:null;
    }

    static String attune(final MOB actor, final int level, final String name, final boolean bind)
    {
        if(level<13) return "Use Magic Device requires Thief level 13.";
        final Item item=owned(actor,name);
        if(item==null || !(item instanceof MiscMagic) || item instanceof Potion || item instanceof Scroll)
            return "Choose a durable magic item you are carrying.";
        PENDING.put(actor,new BondRequest(item,bind));
        return "Finish a short or long rest to "+(bind?"attune to ":"end your attunement to ")+item.name(actor)+".";
    }

    static void rest(final MOB actor)
    {
        final BondRequest request=PENDING.remove(actor);
        final Item item=request==null?null:request.item.get();
        if(item==null || item.amDestroyed() || !actor.isMine(item) || Crownfall5eThief2024.level(actor)<13) return;
        synchronized(actor)
        {
            Ability bond=item.fetchEffect(BOND);
            if(!request.bind)
            {
                if(bond!=null && bond.text().equalsIgnoreCase(actor.Name()))
                {
                    bond.setMiscText("");
                    actor.tell("You end your attunement to "+item.name(actor)+".");
                }
                return;
            }
            if(bond!=null && bond.text().equalsIgnoreCase(actor.Name())) return;
            int count=0;
            for(final Item other:Collections.list(actor.items()))
            {
                final Ability binding=other.fetchEffect(BOND);
                if(binding!=null && binding.text().equalsIgnoreCase(actor.Name())) count++;
            }
            if(count>=4)
            {
                actor.tell("Use Magic Device allows four attuned magic items.");
                return;
            }
            if(bond==null)
            {
                bond=CMClass.getAbility(BOND);
                if(bond==null) return;
                bond.setMiscText(actor.Name());
                item.addNonUninvokableEffect(bond);
            }
            else bond.setMiscText(actor.Name());
            actor.tell("You attune to "+item.name(actor)+".");
        }
    }

    static String magic(final MOB actor, final String args)
    {
        final String[] parts=args.split("\\s+@\\s*",2);
        final Item item=owned(actor,parts[0]);
        if(!(item instanceof Wand) && !(item instanceof Potion)) return "Choose a carried wand or potion. Use SCROLL for a spell scroll.";
        if(!usable(actor,item)) return "You must attune to that item.";
        if(!Crownfall5eClassSpell.canCast(actor)) return null;
        final Room room=actor.location();
        if(room==null) return "You need a place to activate the item.";
        final String targetName=parts.length==2?parts[1].trim():"";
        final MOB target=targetName.isEmpty() || targetName.equalsIgnoreCase("SELF")?actor:room.fetchInhabitant(targetName);
        if(target==null || !CMLib.flags().canBeSeenBy(target,actor)) return "Choose a visible target.";
        final Wand wand=item instanceof Wand?(Wand)item:null;
        if(wand!=null && (wand.getCharges()<=0 || wand.getSpell()==null || item.amWearingAt(Wearable.IN_INVENTORY)))
            return "Wield or hold a wand with a spell and at least one charge.";
        if(wand==null && (target!=actor || ((Potion)item).isDrunk())) return "Choose a full potion to drink yourself.";
        try(final Use bonus=Crownfall5eInitiative.reserve(actor,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(actor,bonus)) return null;
            final CMMsg message=wand==null?CMClass.getMsg(actor,item,null,CMMsg.MSG_DRINK,"<S-NAME> drink(s) <T-NAMESELF>.")
                :CMClass.getMsg(actor,item,target,CMMsg.MSG_OK_VISUAL|CMMsg.MASK_MAGIC,"<S-NAME> activate(s) <T-NAMESELF>.");
            if(!room.okMessage(actor,message) || actor.location()!=room || !actor.isMine(item)) return "The item activation was blocked.";
            Crownfall5eClassSpell.spendBonus(actor,bonus);
            Crownfall5eInitiative.invokeSpell(actor,()->{
                room.send(actor,message);
                if(wand!=null && actor.isMine(item) && !item.amDestroyed())
                    wand.waveIfAble(actor,target,wand.magicWord());
                return true;
            });
            Crownfall5eRest.cast(actor,null);
            return "Fast Hands uses your bonus action to activate the item.";
        }
    }

    static int scrollDC(final int spellLevel)
    {
        return spellLevel<=1?0:10+spellLevel;
    }

    private static int spellLevel(final Ability spell)
    {
        final Crownfall5eSpellCatalog.Spell mapped=Crownfall5eSpellCatalog.find(spell.ID());
        if(mapped!=null) return mapped.level;
        return Math.max(1,Math.min(9,(CMLib.ableMapper().lowestQualifyingLevel(spell.ID())+1)/2));
    }

    static String scroll(final MOB actor, final int level, final String args)
    {
        if(level<13) return "Using a spell scroll this way requires Thief level 13.";
        final String[] parts=args.split("\\|",3);
        final Item item=owned(actor,parts[0].trim());
        if(!(item instanceof Scroll) || item.usesRemaining()<=0 || parts.length<2)
            return "Use 5E THIEF SCROLL <carried scroll> | <spell> [| target].";
        if(!Crownfall5eClassSpell.canCast(actor)) return null;
        final List<Ability> abilities=((Scroll)item).getSpells();
        final String name=parts[1].trim();
        Ability found=null;
        for(final Ability spell:abilities)
        {
            final Crownfall5eSpellCatalog.Spell mapped=Crownfall5eSpellCatalog.find(spell.ID());
            if(Crownfall5eSpellcasting.isSpellAbility(spell) && (spell.ID().equalsIgnoreCase(name)
                || spell.name().equalsIgnoreCase(name) || (mapped!=null && mapped.name.equalsIgnoreCase(name))))
            {
                found=spell;
                break;
            }
        }
        if(found==null) return "That spell isn't written on this scroll.";
        final Ability spell=(Ability)found.copyOf();
        final int spellLevel=spellLevel(spell);
        final List<String> targets=parts.length==3 && !parts[2].trim().isEmpty()?Arrays.asList(parts[2].trim()):Collections.emptyList();
        final Room room=actor.location();
        if(room==null) return "You need a place to read the scroll.";
        try(final Use bonus=Crownfall5eInitiative.reserve(actor,Cost.BONUS,true))
        {
            if(!Crownfall5eClassSpell.bonusAvailable(actor,bonus)) return null;
            final CMMsg read=CMClass.getMsg(actor,item,spell,CMMsg.MSG_OK_VISUAL|CMMsg.MASK_MAGIC,
                "<S-NAME> decipher(s) a spell on <T-NAMESELF>.");
            if(!room.okMessage(actor,read) || actor.location()!=room || !actor.isMine(item) || item.usesRemaining()<=0)
                return "Reading the scroll was blocked.";
            Crownfall5eClassSpell.spendBonus(actor,bonus);
            item.setUsesRemaining(item.usesRemaining()-1);
            room.send(actor,read);
            if(scrollDC(spellLevel)>0 && Crownfall5eThief2024.check(actor,CharStats.STAT_INTELLIGENCE,level,
                actor.fetchAbility("Skill_Spellcraft")!=null)<scrollDC(spellLevel))
                return "Use Magic Device fails the Intelligence (Arcana) check. The scroll's spell fades.";
            final Crownfall5eSpellCatalog.Spell mapped=Crownfall5eSpellCatalog.find(spell.ID());
            final boolean invoked=Crownfall5eInitiative.invokeSpell(actor,()->Crownfall5eConcentration.invoke(actor,mapped,
                ()->invokeScroll(actor,spell,targets,level,spellLevel,item.phyStats().level())));
            Crownfall5eRest.cast(actor,spell);
            return invoked?"Use Magic Device casts "+spell.name()+" from the scroll.":"The scroll's spell could not take effect.";
        }
    }

    private static boolean invokeScroll(final MOB actor, final Ability spell, final List<String> targets,
                                        final int level, final int spellLevel, final int itemLevel)
    {
        final List<String> args=new ArrayList<>(targets);
        final int intelligence=actor.charStats().getStat(CharStats.STAT_INTELLIGENCE);
        final int attack=Crownfall5eCombat.proficiencyBonus(level)+Crownfall5eCombat.abilityModifier(intelligence);
        final Ability previous=ITEM_SPELL.get();
        ITEM_SPELL.set(spell);
        try
        {
            if(spell instanceof Spell_BurningHands) return ((Spell_BurningHands)spell).invokeCrownfall(actor,args,Math.max(1,spellLevel),8+attack);
            if(spell instanceof Spell_ShockingGrasp) return ((Spell_ShockingGrasp)spell).invokeCrownfall(actor,args,level,attack);
            if(spell instanceof Prayer_CureLight) return ((Prayer_CureLight)spell).invokeCrownfall(actor,args,Math.max(1,spellLevel),intelligence);
            return spell.invoke(actor,args,null,true,Math.max(itemLevel,CMLib.ableMapper().lowestQualifyingLevel(spell.ID())));
        }
        finally
        {
            if(previous==null) ITEM_SPELL.remove();
            else ITEM_SPELL.set(previous);
        }
    }
}
