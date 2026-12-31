package com.planet_ink.coffee_mud.Libraries;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import com.planet_ink.coffee_mud.Abilities.StdAbility;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Commands.interfaces.Command;
import com.planet_ink.coffee_mud.Common.interfaces.CMMsg;
import com.planet_ink.coffee_mud.Exits.interfaces.Exit;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Light;
import com.planet_ink.coffee_mud.Items.interfaces.RawMaterial;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;
import com.planet_ink.coffee_mud.core.interfaces.Drink;

final class Crownfall5eElementalism
{
    static final String SPELL="Spell_CrownfallElementalism";
    private enum Mode { AIR, EARTH, FIRE, WATER, SCULPT }
    private enum Material { DIRT, SAND, FIRE, SMOKE, MIST, WATER }

    private Crownfall5eElementalism() {}

    static String cast(final MOB monk, final List<String> args)
    {
        if(!Crownfall5eClassSpell.canCast(monk)) return null;
        final Mode mode;
        try { mode=Mode.valueOf(args.isEmpty()?"":args.get(0).toUpperCase(Locale.ROOT)); }
        catch(final IllegalArgumentException invalid)
        {
            return "Use 5E ELEMENTS ELEMENTALISM AIR [direction], EARTH [word], FIRE [light|SMOKE description], WATER [CUP], or SCULPT <element> <shape>.";
        }
        final Room room=monk.location();
        if(room==null) return "You need a place to cast Elementalism.";
        final String value=String.join(" ",args.subList(1,args.size())).trim();
        if(!value.isEmpty() && !value.matches("[\\p{L}\\p{N} ,.!?'()-]{1,70}")) return "Use a short description without markup.";
        final int direction=mode==Mode.AIR && !value.isEmpty()?CMLib.directions().getGoodDirectionCode(value):-1;
        final Exit exit=direction<0?null:room.getExitInDir(direction);
        final boolean smoke=mode==Mode.FIRE && value.toUpperCase(Locale.ROOT).startsWith("SMOKE ");
        final Item light=mode==Mode.FIRE && !value.isEmpty() && !smoke?room.findItem(value):null;
        switch(mode)
        {
        case AIR:
            if(!value.isEmpty() && (exit==null || !exit.hasADoor() || !exit.isOpen()
                || !CMLib.flags().canBeSeenBy(exit,monk))) return "Choose an open door you can see.";
            break;
        case EARTH:
            if(!value.isEmpty() && !value.matches("[\\p{L}]{1,24}")) return "Choose a single word to mark in the dust.";
            break;
        case FIRE:
            if(!value.isEmpty() && !smoke && (!(light instanceof Light) || !CMLib.flags().canBeSeenBy(light,monk)))
                return "Choose a visible lamp, candle or torch.";
            break;
        case WATER:
            if(!value.isEmpty() && !value.equalsIgnoreCase("CUP")) return "Use WATER for mist or WATER CUP for drinking water.";
            break;
        case SCULPT:
            if(args.size()<3 || material(args.get(1))==null) return "Choose DIRT, SAND, FIRE, SMOKE, MIST or WATER and a small shape.";
            break;
        default: break;
        }
        try(final Use action=Crownfall5eInitiative.reserve(monk,Cost.MAGIC,true))
        {
            if(action==null) return null;
            final Ability spell=new Cantrip();
            final CMMsg message=CMClass.getMsg(monk,room,spell,CMMsg.MSG_CAST_VERBAL_SPELL,"<S-NAME> cast(s) Elementalism.");
            final boolean invoked=Crownfall5eInitiative.invokeSpell(monk,()->{
                if(!room.okMessage(monk,message) || monk.location()!=room || message.sourceMinor()!=CMMsg.TYP_CAST_SPELL)
                    return false;
                room.send(monk,message);
                return true;
            });
            if(!invoked) return "Something blocks Elementalism.";
            action.spend();
            switch(mode)
            {
            case AIR:
                if(exit!=null) close(monk,exit,direction);
                else room.showHappens(CMMsg.MSG_OK_VISUAL,"A light gust swirls through the area.");
                break;
            case EARTH:
                room.showHappens(CMMsg.MSG_OK_VISUAL,value.isEmpty()?"A thin layer of dust coats nearby surfaces."
                    :"The word '"+value+"' appears in the dust.");
                break;
            case FIRE:
                if(light!=null)
                {
                    final CMMsg ignition=CMClass.getMsg(monk,light,spell,CMMsg.MSG_OK_VISUAL,
                        "Harmless embers ignite <T-NAME>.");
                    if(light.owner()==room && room.okMessage(monk,ignition))
                    {
                        ((Light)light).light(true);
                        light.recoverPhyStats();
                        room.recoverRoomStats();
                        room.send(monk,ignition);
                    }
                }
                else if(smoke) temporary(monk,room,"a cloud of "+value.substring(6)+" smoke",60,false);
                else room.showHappens(CMMsg.MSG_OK_VISUAL,"Harmless embers drift in a thin cloud of smoke.");
                break;
            case WATER:
                if(value.equalsIgnoreCase("CUP")) temporary(monk,room,"a cupful of conjured water",60,true);
                else room.showHappens(CMMsg.MSG_OK_VISUAL,"A spray of cool mist dampens the area.");
                break;
            case SCULPT:
                temporary(monk,room,"a small "+args.get(1).toLowerCase(Locale.ROOT)+" sculpture of "
                    +String.join(" ",args.subList(2,args.size())),3600,false);
                break;
            default: break;
            }
            return "Elementalism beckons "+mode.name().toLowerCase(Locale.ROOT)+".";
        }
    }

    private static Material material(final String name)
    {
        try { return Material.valueOf(name.toUpperCase(Locale.ROOT)); }
        catch(final IllegalArgumentException invalid) { return null; }
    }

    private static void close(final MOB monk, final Exit exit, final int direction)
    {
        final Command command=CMClass.getCommand("Close");
        if(command==null || !command.securityCheck(monk)) return;
        try { command.executeInternal(monk,0,exit,exit.name(),Integer.valueOf(direction)); }
        catch(final IOException failed) { monk.tell("The breeze passes without closing the door."); }
    }

    private static void temporary(final MOB monk, final Room room, final String name, final int seconds, final boolean water)
    {
        final Item item=CMClass.getBasicItem(water?"GenDrink":"GenItem");
        if(item==null) return;
        item.setName(name);
        item.setDisplayText(name+" is here.");
        item.setBaseValue(0);
        item.setSavable(false);
        CMLib.flags().setGettable(item,false);
        if(water && item instanceof Drink)
        {
            final Drink drink=(Drink)item;
            drink.setLiquidType(RawMaterial.RESOURCE_FRESHWATER);
            drink.setLiquidHeld(1);
            drink.setLiquidRemaining(1);
            drink.setThirstQuenched(1);
        }
        item.recoverPhyStats();
        room.addItem(item);
        final Ability effect=new Evaporate();
        effect.startTickDown(monk,item,(int)Math.max(1,Math.ceil(seconds*1000.0/CMProps.getTickMillis())));
        room.show(monk,item,CMMsg.MSG_OK_VISUAL,"<T-NAME> appears.");
    }

    private static final class Cantrip extends StdAbility
    {
        @Override public String ID() { return SPELL; }
        @Override public String name() { return "Elementalism"; }
        @Override public int classificationCode() { return Ability.ACODE_SPELL|Ability.DOMAIN_TRANSMUTATION; }
    }

    private static final class Evaporate extends StdAbility
    {
        @Override public String ID() { return "CrownfallElementalismExpiry"; }
        @Override public void unInvoke()
        {
            final Item item=affecting() instanceof Item?(Item)affecting():null;
            super.unInvoke();
            if(item!=null) item.destroy();
        }
    }
}
