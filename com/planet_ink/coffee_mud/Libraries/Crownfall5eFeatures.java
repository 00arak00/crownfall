package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Crownfall 5e class-feature progression and resource rules.
 * Legacy feature display with incremental 2024 updates; see Crownfall5eProgression2024 for the full progression.
 * This class is deliberately engine-neutral so it can be tested without a live MUD.
 */
public final class Crownfall5eFeatures
{
    public enum RestType { SHORT, LONG }

    public static final class Feature
    {
        public final int level;
        public final String name;
        public final String note;
        Feature(final int l, final String n, final String d)
        { level=l; name=n; note=d; }
        @Override public String toString() { return "Level "+level+": "+name+(note.length()==0?"":" — "+note); }
    }

    public static final class ResourceProfile
    {
        public final String name;
        public final int maximum;
        public final RestType refresh;
        public ResourceProfile(final String n, final int m, final RestType r)
        { name=n; maximum=Math.max(0,m); refresh=r; }
    }

    /** Mutable resource ledger. Persist current values in MOB tattoos in the integration layer. */
    public static final class ResourceLedger
    {
        private final List<ResourceProfile> profiles;
        private final int[] remaining;
        public ResourceLedger(final List<ResourceProfile> p)
        {
            profiles=new ArrayList<ResourceProfile>(p);
            remaining=new int[profiles.size()];
            for(int i=0;i<remaining.length;i++) remaining[i]=profiles.get(i).maximum;
        }
        public int size() { return profiles.size(); }
        public ResourceProfile profile(final int i) { return profiles.get(i); }
        public int remaining(final int i) { return remaining[i]; }
        public int spend(final String resource, final int amount)
        {
            if(amount<=0) throw new IllegalArgumentException("Spend amount must be positive");
            final int i=indexOf(resource);
            if(i<0) throw new IllegalArgumentException("Unknown resource: "+resource);
            if(remaining[i]<amount) return 0;
            remaining[i]-=amount;
            return amount;
        }
        public void restore(final String resource, final int amount)
        {
            if(amount<0) throw new IllegalArgumentException("Restore amount cannot be negative");
            final int i=indexOf(resource);
            if(i<0) throw new IllegalArgumentException("Unknown resource: "+resource);
            remaining[i]=Math.min(profiles.get(i).maximum,remaining[i]+amount);
        }
        public void rest(final RestType type)
        {
            for(int i=0;i<profiles.size();i++)
                if((type==RestType.LONG)||(profiles.get(i).refresh==RestType.SHORT))
                    remaining[i]=profiles.get(i).maximum;
        }
        public int indexOf(final String resource)
        {
            for(int i=0;i<profiles.size();i++)
                if(profiles.get(i).name.equalsIgnoreCase(resource)) return i;
            return -1;
        }
        public String summary()
        {
            final StringBuilder b=new StringBuilder();
            for(int i=0;i<profiles.size();i++)
            {
                if(i>0)b.append("; ");
                b.append(profiles.get(i).name).append(" ").append(remaining[i]).append("/").append(profiles.get(i).maximum)
                 .append(" (long rest")
                 .append(profiles.get(i).refresh==RestType.SHORT?" or short rest":"").append(")");
            }
            return b.toString();
        }
    }

    private Crownfall5eFeatures() {}

    private static Feature f(final int l, final String n) { return new Feature(l,n,""); }
    private static Feature f(final int l, final String n, final String d) { return new Feature(l,n,d); }

    /** All core-class features represented in the base class progression (subclasses excluded). */
    public static List<Feature> features(final String className, final int level)
    {
        final String c=normalize(className); final int lv=Math.max(1,Math.min(20,level));
        final List<Feature> all=new ArrayList<Feature>();
        if(c.equals("BARBARIAN")) add(all,
            f(1,"Rage","2 uses; +2 rage damage"),f(1,"Unarmored Defense"),f(1,"Weapon Mastery"),f(2,"Reckless Attack"),f(2,"Danger Sense"),
            f(3,"Primal Path","subclass feature"),f(3,"Primal Knowledge"),f(5,"Extra Attack"),f(5,"Fast Movement"),f(7,"Feral Instinct"),f(7,"Instinctive Pounce"),
            f(9,"Brutal Strike","5E BRUTAL: 1d10, Forceful or Hamstring"),f(11,"Relentless Rage"),
            f(13,"Improved Brutal Strike","Staggering and Sundering"),f(15,"Persistent Rage"),
            f(17,"Improved Brutal Strike","2d10 and up to two different blows"),
            f(18,"Indomitable Might"),f(20,"Primal Champion"));
        else if(c.equals("BARD")) add(all,
            f(1,"Spellcasting"),f(1,"Bardic Inspiration","d6; uses equal to CHA modifier, minimum 1"),
            f(2,"Jack of All Trades"),f(2,"Song of Rest"),f(3,"Bard College","subclass feature"),f(3,"Expertise"),
            f(5,"Font of Inspiration"),f(6,"Countercharm"),f(10,"Magical Secrets"),f(10,"Expertise"),
            f(14,"Magical Secrets"),f(18,"Magical Secrets"),f(20,"Superior Inspiration"));
        else if(c.equals("CLERIC")) add(all,
            f(1,"Spellcasting"),f(1,"Divine Domain","subclass feature"),f(2,"Channel Divinity","1 use"),
            f(5,"Destroy Undead","CR 1/2"),f(6,"Channel Divinity Improvement","2 uses"),f(8,"Destroy Undead","CR 1"),
            f(10,"Divine Intervention"),f(11,"Destroy Undead","CR 2"),f(14,"Destroy Undead","CR 3"),
            f(17,"Destroy Undead","CR 4"),f(18,"Channel Divinity Improvement","3 uses"),f(20,"Divine Intervention Improvement"));
        else if(c.equals("DRUID")) add(all,
            f(1,"Druidic"),f(1,"Spellcasting"),f(2,"Wild Shape","2 uses"),f(2,"Druid Circle","subclass feature"),
            f(4,"Wild Shape Improvement"),f(8,"Wild Shape Improvement"),f(18,"Timeless Body"),f(18,"Beast Spells"),f(20,"Archdruid"));
        else if(c.equals("FIGHTER")) add(all,
            f(1,"Fighting Style"),f(1,"Second Wind","2 uses"),f(1,"Weapon Mastery"),f(2,"Action Surge","1 use"),f(2,"Tactical Mind"),f(3,"Martial Archetype","subclass feature"),
            f(5,"Extra Attack","2 attacks"),f(5,"Tactical Shift"),f(9,"Indomitable","1 use"),f(9,"Tactical Master"),
            f(11,"Two Extra Attacks","3 attacks"),f(13,"Indomitable","2 uses"),f(13,"Studied Attacks"),
            f(17,"Action Surge Improvement","2 uses"),f(17,"Indomitable","3 uses"),f(20,"Three Extra Attacks","4 attacks"));
        else if(c.equals("MONK")) {
            for(Crownfall5eProgression2024.Entry e:Crownfall5eProgression2024.throughLevel(c,lv))
                all.add(f(e.level,e.feature,e.level==1 && e.feature.equals("Martial Arts")?martialArtsDie(lv):""));
        }
        else if(c.equals("PALADIN")) add(all,
            f(1,"Divine Sense","5 uses per long rest"),f(1,"Lay on Hands","5 HP pool per level"),f(2,"Fighting Style"),
            f(2,"Spellcasting"),f(2,"Divine Smite"),f(3,"Sacred Oath","subclass feature"),f(5,"Extra Attack"),
            f(6,"Aura of Protection"),f(10,"Aura of Courage"),f(11,"Improved Divine Smite"),f(14,"Cleansing Touch"));
        else if(c.equals("RANGER")) add(all,
            f(1,"Favored Enemy"),f(1,"Natural Explorer"),f(2,"Fighting Style"),f(2,"Spellcasting"),
            f(3,"Ranger Archetype","subclass feature"),f(5,"Extra Attack"),f(8,"Land's Stride"),f(10,"Hide in Plain Sight"),
            f(14,"Vanish"),f(18,"Feral Senses"),f(20,"Foe Slayer"));
        else if(c.equals("ROGUE")) add(all,
            f(1,"Expertise"),f(1,"Sneak Attack","1d6"),f(1,"Thieves' Cant"),f(2,"Cunning Action"),
            f(3,"Roguish Archetype","subclass feature"),f(5,"Uncanny Dodge"),f(7,"Evasion"),f(11,"Reliable Talent"),
            f(14,"Blindsense"),f(15,"Slippery Mind"),f(18,"Elusive"),f(20,"Stroke of Luck"));
        else if(c.equals("SORCERER")) add(all,
            f(1,"Spellcasting"),f(1,"Sorcerous Origin","subclass feature"),f(2,"Font of Magic"),
            f(3,"Metamagic","2 options"),f(10,"Metamagic Improvement","3 options"),f(17,"Metamagic Improvement","4 options"),
            f(20,"Sorcerous Restoration"));
        else if(c.equals("WARLOCK")) add(all,
            f(1,"Pact Magic"),f(1,"Eldritch Invocations","1 choice"),f(2,"Magical Cunning"),
            f(2,"Eldritch Invocations Improvement","3 choices"),f(3,"Warlock Subclass"),
            f(5,"Eldritch Invocations Improvement","5 choices"),f(7,"Eldritch Invocations Improvement","6 choices"),
            f(9,"Contact Patron"),f(9,"Eldritch Invocations Improvement","7 choices"),
            f(11,"Mystic Arcanum","6th-level spell"),f(12,"Eldritch Invocations Improvement","8 choices"),
            f(13,"Mystic Arcanum","7th-level spell"),f(15,"Mystic Arcanum","8th-level spell"),
            f(15,"Eldritch Invocations Improvement","9 choices"),f(17,"Mystic Arcanum","9th-level spell"),
            f(18,"Eldritch Invocations Improvement","10 choices"),f(19,"Epic Boon"),f(20,"Eldritch Master"));
        else if(c.equals("WIZARD")) add(all,
            f(1,"Spellcasting"),f(1,"Ritual Adept"),f(1,"Arcane Recovery"),f(2,"Scholar"),
            f(3,"Wizard Subclass"),f(5,"Memorize Spell"),f(18,"Spell Mastery"),f(19,"Epic Boon"),f(20,"Signature Spells"));
        else return Collections.emptyList();
        final List<Feature> earned=new ArrayList<Feature>();
        for(final Feature feature:all) if(feature.level<=lv) earned.add(feature);
        return Collections.unmodifiableList(earned);
    }

    private static void add(final List<Feature> into, final Feature... features) { into.addAll(Arrays.asList(features)); }
    private static String normalize(final String s)
    { return s==null?"":s.replace(" ","").replace("-","").toUpperCase(Locale.ROOT); }

    public static int sneakAttackDice(final int rogueLevel) { return Math.max(0,Math.min(10,(Math.max(0,rogueLevel)+1)/2)); }
    public static int rageDamage(final int barbarianLevel)
    { return barbarianLevel>=16?4:(barbarianLevel>=9?3:(barbarianLevel>=1?2:0)); }
    public static int rageUses(final int barbarianLevel)
    { return barbarianLevel>=17?6:(barbarianLevel>=12?5:(barbarianLevel>=6?4:(barbarianLevel>=3?3:(barbarianLevel>=1?2:0)))); }
    public static String martialArtsDie(final int monkLevel)
    { return "1d"+Crownfall5eMonkRules2024.die(monkLevel); }
    public static String bardicDie(final int bardLevel)
    { return bardLevel>=15?"1d12":(bardLevel>=10?"1d10":(bardLevel>=5?"1d8":"1d6")); }
    public static int bardicUses(final int charismaScore) { return Math.max(1,(charismaScore-10)/2); }

    /** Class resources and maximum pools at a given level; subclasses are not assumed. */
    public static List<ResourceProfile> resources(final String className, final int level, final int charismaScore)
    {
        final String c=normalize(className); final int lv=Math.max(1,Math.min(20,level));
        final List<ResourceProfile> r=new ArrayList<ResourceProfile>();
        if(c.equals("BARBARIAN")) r.add(new ResourceProfile("Rage",rageUses(lv),RestType.LONG));
        else if(c.equals("BARD")) r.add(new ResourceProfile("Bardic Inspiration",bardicUses(charismaScore),lv>=5?RestType.SHORT:RestType.LONG));
        else if(c.equals("CLERIC") && lv>=2) r.add(new ResourceProfile("Channel Divinity",Crownfall5eResources2024.maximum(c,"Channel Divinity",lv),RestType.SHORT));
        else if(c.equals("DRUID") && lv>=2) r.add(new ResourceProfile(Crownfall5eWildShape.POOL,Crownfall5eDruid2024.maximum(lv),RestType.SHORT));
        else if(c.equals("FIGHTER"))
        { r.add(new ResourceProfile("Second Wind",1,RestType.SHORT)); r.add(new ResourceProfile("Action Surge",lv>=17?2:1,RestType.SHORT));
          if(lv>=9) r.add(new ResourceProfile("Indomitable",lv>=17?3:(lv>=13?2:1),RestType.LONG)); }
        else if(c.equals("MONK") && lv>=2) r.add(new ResourceProfile("Focus Points",lv,RestType.SHORT));
        else if(c.equals("PALADIN")) r.add(new ResourceProfile("Lay on Hands",5*lv,RestType.LONG));
        else if(c.equals("SORCERER") && lv>=2) r.add(new ResourceProfile("Sorcery Points",lv,RestType.LONG));
        else if(c.equals("WARLOCK")) r.add(new ResourceProfile("Pact Magic Slots",Crownfall5eSpellSlots.warlockPactSlotCount(lv),RestType.SHORT));
        return Collections.unmodifiableList(r);
    }
}
