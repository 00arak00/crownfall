package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.Locales.interfaces.Room;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.core.CMLib;

public final class Crownfall5eBardFeatures
{
    private static final String ENCOUNTER="CROWNFALL5E_BARD_INITIATIVE";
    private static final String POOL="Bardic Inspiration", DIE="CROWNfall5E_BARDIC_INSP:";
    private static final String COUNTERCHARM="CROWNFALL5E_COUNTERCHARM";
    private static final long HOUR=3_600_000L;

    private Crownfall5eBardFeatures() {}

    public static boolean hasSuperiorInspiration(final String classID, final int level)
    {
        return "BARD".equalsIgnoreCase(classID) && level>=18;
    }

    public static int superiorInspirationRecoveryAmount(final int current, final int maximum)
    {
        if(current<0 || maximum<0) throw new IllegalArgumentException("Uses cannot be negative.");
        return Math.max(0,Math.min(2,maximum)-current);
    }

    private static int charisma(final MOB bard) { return bard.charStats().getStat(CharStats.STAT_CHARISMA); }

    private static int level(final MOB bard)
    {
        final Crownfall5eCharacterData.Record r=Crownfall5eCharacterData.load(bard);
        return r.characterClass==Crownfall5eCombat.CoreClass.BARD?r.level:0;
    }

    private static int current(final MOB bard, final int level)
    {
        for(final Crownfall5eFeatureData.Entry entry:Crownfall5eFeatureData.load(bard,"BARD",level,charisma(bard)))
            if(POOL.equals(entry.name)) return entry.current;
        return 0;
    }

    static void onInitiative(final MOB bard)
    {
        final int level=level(bard);
        if(level<18) return;
        synchronized(bard)
        {
            final int amount=superiorInspirationRecoveryAmount(current(bard,level),Crownfall5eFeatures.bardicUses(charisma(bard)));
            if(amount>0 && Crownfall5eFeatureData.restore(bard,"BARD",level,charisma(bard),POOL,amount)>0)
                bard.tell("Superior Inspiration restores "+amount+" Bardic Inspiration use(s).");
        }
    }

    public static void onCombatStarted(final MOB bard)
    {
        if(bard==null || bard.playerStats()==null || Crownfall5eInitiative.enrolled(bard) || level(bard)<18) return;
        synchronized(bard)
        {
            if(bard.findTattoo(ENCOUNTER)!=null) return;
            bard.addTattoo(ENCOUNTER);
            onInitiative(bard);
        }
    }

    public static void clearEncounterIfOutOfCombat(final MOB bard)
    {
        if(bard!=null && !bard.isInCombat() && bard.findTattoo(ENCOUNTER)!=null) bard.delTattoo(ENCOUNTER);
    }

    public static String status(final MOB bard)
    {
        final int level=level(bard);
        if(level<1) return "This feature requires a Bard.";
        return "Bardic Inspiration "+current(bard,level)+"/"+Crownfall5eFeatures.bardicUses(charisma(bard))
            +" ("+Crownfall5eFeatures.bardicDie(level)+").";
    }

    public static String font(final MOB bard, final int slot)
    {
        final int level=level(bard);
        if(level<5) return "Font of Inspiration requires Bard level 5.";
        synchronized(bard)
        {
            if(current(bard,level)>=Crownfall5eFeatures.bardicUses(charisma(bard))) return "Bardic Inspiration is already full.";
            if(!Crownfall5eSpellSlots.spend(bard,"BARD",level,slot)) return "No available spell slot of that level.";
            Crownfall5eFeatureData.restore(bard,"BARD",level,charisma(bard),POOL,1);
            return "Font of Inspiration restores one use for a level "+slot+" slot.";
        }
    }

    private static Tattoo activeDie(final MOB mob)
    {
        final Tattoo tattoo=Crownfall5eCharacterData.findByName(mob,DIE);
        if(tattoo==null) return null;
        final String[] data=tattoo.getTattooName().substring(DIE.length()).split(":");
        try { if(data.length==2 && data[0].matches("(?i)1d(6|8|10|12)") && Long.parseLong(data[1])>System.currentTimeMillis()) return tattoo; }
        catch(final NumberFormatException ignored) { /* Old or invalid records cannot establish an expiry. */ }
        mob.delTattoo(tattoo.getTattooName());
        return null;
    }

    static String grant(final MOB bard, final MOB target)
    {
        final int level=level(bard);
        if(level==0) return "Bardic Inspiration requires a Bard.";
        if(target==null || target==bard || bard.location()==null || bard.location()!=target.location()
        || target.amDead() || target.amDestroyed() || Crownfall5eMobTopple2024.range(bard,target)>12
        || !(CMLib.flags().canBeSeenBy(bard,target) || CMLib.flags().canBeHeardSpeakingBy(bard,target)))
            return "Choose another nearby creature that can see or hear you.";
        if(Crownfall5eConditions.incapacitated(bard)) return "You are incapacitated.";
        synchronized(bard)
        {
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(bard,Crownfall5eInitiative.Cost.BONUS,true))
            {
                if(!Crownfall5eClassSpell.bonusAvailable(bard,use)) return null;
                final String die=Crownfall5eFeatures.bardicDie(level);
                synchronized(Crownfall5eBardFeatures.class)
                {
                    if(activeDie(target)!=null) return target.name()+" already has a Bardic Inspiration die.";
                    if(!Crownfall5eFeatureData.spend(bard,"BARD",level,charisma(bard),POOL,1))
                        return "You have no Bardic Inspiration uses remaining.";
                    target.addTattoo(DIE+die+":"+(System.currentTimeMillis()+HOUR));
                }
                Crownfall5eClassSpell.spendBonus(bard,use);
                target.tell("You receive Bardic Inspiration "+die+" for your next failed mapped d20 test within an hour.");
                return "You grant "+target.name()+" Bardic Inspiration ("+die+").";
            }
        }
    }

    static synchronized int consume(final MOB mob)
    {
        final Tattoo tattoo=activeDie(mob);
        if(tattoo==null) return 0;
        final String die=tattoo.getTattooName().substring(DIE.length()).split(":")[0];
        if(!mob.delTattoo(tattoo.getTattooName())) return 0;
        final int sides=Integer.parseInt(die.substring(2));
        final int value=CMLib.dice().roll(1,sides,0);
        mob.tell("Bardic Inspiration adds "+value+" ("+die+").");
        return value;
    }

    public static String countercharm(final MOB bard, final boolean ready)
    {
        if(level(bard)<7) return "Countercharm requires Bard level 7.";
        if(ready && bard.findTattoo(COUNTERCHARM)==null) bard.addTattoo(COUNTERCHARM);
        if(!ready && bard.findTattoo(COUNTERCHARM)!=null) bard.delTattoo(COUNTERCHARM);
        return "Countercharm is "+(ready?"ready":"off")+".";
    }

    static int countercharm(final MOB target, final int total, final int dc, final int modifier, final boolean disadvantage)
    {
        if(total>=dc) return total;
        final Room room=target.location();
        if(room==null) return total;
        for(int i=0;i<room.numInhabitants();i++)
        {
            final MOB bard=room.fetchInhabitant(i);
            if(bard==null || bard.findTattoo(COUNTERCHARM)==null || level(bard)<7 || Crownfall5eConditions.incapacitated(bard)
            || Crownfall5eMobTopple2024.range(bard,target)>6) continue;
            try(final Crownfall5eInitiative.Use use=Crownfall5eInitiative.reserve(bard,Crownfall5eInitiative.Cost.REACTION,false))
            {
                if(use==null || !use.managed()) continue;
                use.spend();
                target.tell("Countercharm lets you reroll the failed saving throw.");
                return Crownfall5eCombat.rollD20(true,disadvantage)+modifier;
            }
        }
        return total;
    }

    public static boolean spellList(final String cls, final int level, final Crownfall5eSpellCatalog.Spell spell)
    {
        return spell.availableTo(cls) || ("BARD".equalsIgnoreCase(cls) && level>=10 && spell.level>0
            && (spell.availableTo("CLERIC") || spell.availableTo("DRUID") || spell.availableTo("WIZARD")));
    }
}
