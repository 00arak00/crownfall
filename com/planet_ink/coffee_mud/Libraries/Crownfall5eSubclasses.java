package com.planet_ink.coffee_mud.Libraries;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import com.planet_ink.coffee_mud.Common.interfaces.Tattoo;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;

/**
 * Subclass selection registry for all twelve Crownfall core classes.
 * Selection and milestone display are implemented here; subclass feature effects
 * are deliberately not implied unless a separate combat adapter implements them.
 */
public final class Crownfall5eSubclasses
{
    private static final String PREFIX="CROWNfall5E_SUBCLASS:";
    private static final Map<String,List<String>> OPTIONS;
    private static final Map<String,Integer> CHOICE_LEVEL;
    private static final Map<String,int[]> MILESTONES;
    static
    {
        final Map<String,List<String>> o=new LinkedHashMap<String,List<String>>();
        o.put("BARBARIAN",list("BERSERKER","WILD_HEART","WORLD_TREE","ZEALOT"));
        o.put("BARD",list("LORE","VALOR"));
        o.put("CLERIC",list("KNOWLEDGE","LIFE","LIGHT","NATURE","TEMPEST","TRICKERY","WAR"));
        o.put("DRUID",list("LAND","MOON"));
        o.put("FIGHTER",list("CHAMPION","BATTLE_MASTER","ELDRITCH_KNIGHT","PSI_WARRIOR"));
        o.put("MONK",list("OPEN_HAND","SHADOW","FOUR_ELEMENTS","MERCY"));
        o.put("PALADIN",list("DEVOTION","ANCIENTS","VENGEANCE"));
        o.put("RANGER",list("HUNTER","BEAST_MASTER"));
        o.put("ROGUE",list("THIEF","ASSASSIN","ARCANE_TRICKSTER"));
        o.put("SORCERER",list("DRACONIC_BLOODLINE","WILD_MAGIC","ABERRANT","CLOCKWORK"));
        o.put("WARLOCK",list("ARCHFEY","CELESTIAL","FIEND","GREAT_OLD_ONE"));
        o.put("WIZARD",list("ABJURATION","CONJURATION","DIVINATION","ENCHANTMENT","EVOCATION","ILLUSION","NECROMANCY","TRANSMUTATION"));
        OPTIONS=Collections.unmodifiableMap(o);
        final Map<String,Integer> c=new LinkedHashMap<String,Integer>();
        c.put("BARBARIAN",3); c.put("BARD",3); c.put("CLERIC",1); c.put("DRUID",2);
        c.put("FIGHTER",3); c.put("MONK",3); c.put("PALADIN",3); c.put("RANGER",3);
        c.put("ROGUE",3); c.put("SORCERER",3); c.put("WARLOCK",3); c.put("WIZARD",3);
        CHOICE_LEVEL=Collections.unmodifiableMap(c);
        final Map<String,int[]> m=new LinkedHashMap<String,int[]>();
        m.put("BARBARIAN",new int[]{3,6,10,14}); m.put("BARD",new int[]{3,6,14});
        m.put("CLERIC",new int[]{1,2,6,8,17}); m.put("DRUID",new int[]{2,6,10,14});
        m.put("FIGHTER",new int[]{3,7,10,15,18}); m.put("MONK",new int[]{3,6,11,17});
        m.put("PALADIN",new int[]{3,7,15,20}); m.put("RANGER",new int[]{3,7,11,15});
        m.put("ROGUE",new int[]{3,9,13,17}); m.put("SORCERER",new int[]{3,6,14,18});
        m.put("WARLOCK",new int[]{3,6,10,14}); m.put("WIZARD",new int[]{3,6,10,14});
        MILESTONES=Collections.unmodifiableMap(m);
    }
    private Crownfall5eSubclasses() {}
    private static List<String> list(final String... values) { return Collections.unmodifiableList(Arrays.asList(values)); }
    public static String normalize(final String s)
    { return s==null?"":s.trim().replace(" ","").replace("-","").replace("_","").toUpperCase(Locale.ROOT); }
    private static String canonical(final String s)
    {
        final String n=normalize(s);
        for(final Map.Entry<String,List<String>> e:OPTIONS.entrySet())
            for(final String v:e.getValue()) if(normalize(v).equals(n)) return v;
        return "";
    }
    public static int choiceLevel(final String className)
    { final Integer v=CHOICE_LEVEL.get(normalize(className)); return v==null?99:v.intValue(); }
    public static List<String> options(final String className)
    { final List<String> v=OPTIONS.get(normalize(className)); return v==null?Collections.<String>emptyList():v; }
    private static String canonicalChoice(final String className, final String subclass)
    {
        if("ROGUE".equals(normalize(className)) && "THIEFARCHETYPE".equals(normalize(subclass))) return "THIEF";
        if("MONK".equals(normalize(className)) && ("WARRIOROFMERCY".equals(normalize(subclass))
            || "WAYOFMERCY".equals(normalize(subclass)))) return "MERCY";
        if("MONK".equals(normalize(className)) && ("WARRIOROFTHEELEMENTS".equals(normalize(subclass))
            || "ELEMENTS".equals(normalize(subclass)))) return "FOUR_ELEMENTS";
        if("MONK".equals(normalize(className)) && "WARRIOROFSHADOW".equals(normalize(subclass))) return "SHADOW";
        if("MONK".equals(normalize(className)) && "WARRIOROFTHEOPENHAND".equals(normalize(subclass))) return "OPEN_HAND";
        if("BARBARIAN".equals(normalize(className)) && "PATHOFTHEZEALOT".equals(normalize(subclass))) return "ZEALOT";
        if("BARBARIAN".equals(normalize(className)) && "PATHOFTHEWORLDTREE".equals(normalize(subclass))) return "WORLD_TREE";
        if("BARBARIAN".equals(normalize(className)) && ("PATHOFTHEWILDHEART".equals(normalize(subclass))
            || "TOTEMWARRIOR".equals(normalize(subclass)))) return "WILD_HEART";
        if("BARBARIAN".equals(normalize(className)) && "PATHOFTHEBERSERKER".equals(normalize(subclass))) return "BERSERKER";
        if("WARLOCK".equals(normalize(className)) && "CELESTIALPATRON".equals(normalize(subclass))) return "CELESTIAL";
        if("WARLOCK".equals(normalize(className)) && "GREATOLDONEPATRON".equals(normalize(subclass))) return "GREAT_OLD_ONE";
        if("WARLOCK".equals(normalize(className)) && "ARCHFEYPATRON".equals(normalize(subclass))) return "ARCHFEY";
        if("WARLOCK".equals(normalize(className)) && "FIENDPATRON".equals(normalize(subclass))) return "FIEND";
        if("SORCERER".equals(normalize(className)) && ("CLOCKWORKSORCERY".equals(normalize(subclass))
            || "CLOCKWORKSOUL".equals(normalize(subclass)))) return "CLOCKWORK";
        if("SORCERER".equals(normalize(className)) && ("ABERRANTSORCERY".equals(normalize(subclass))
            || "ABERRANTMIND".equals(normalize(subclass)))) return "ABERRANT";
        if("SORCERER".equals(normalize(className)) && "WILDMAGICSORCERY".equals(normalize(subclass))) return "WILD_MAGIC";
        if("SORCERER".equals(normalize(className)) && ("DRACONIC".equals(normalize(subclass))
            || "DRACONICSORCERY".equals(normalize(subclass)))) return "DRACONIC_BLOODLINE";
        if("WIZARD".equals(normalize(className)))
        {
            if("EVOKER".equals(normalize(subclass))) return "EVOCATION";
            if("ABJURER".equals(normalize(subclass))) return "ABJURATION";
            if("DIVINER".equals(normalize(subclass))) return "DIVINATION";
            if("ILLUSIONIST".equals(normalize(subclass))) return "ILLUSION";
        }
        return canonical(subclass);
    }

    public static boolean supports(final String className, final String subclass)
    { return options(className).contains(canonicalChoice(className,subclass)); }
    public static String selected(final MOB mob)
    {
        if(mob==null) return "";
        final Tattoo first=mob.findTattooStartsWith(PREFIX);
        final Tattoo t=first==null?Crownfall5eCharacterData.findByName(mob,PREFIX):first;
        if(t==null) return "";
        final String saved=t.getTattooName().substring(PREFIX.length());
        return "TOTEMWARRIOR".equals(normalize(saved))?"WILD_HEART":saved;
    }
    public static boolean canChoose(final MOB mob, final String className, final int level, final String subclass)
    { return mob!=null && level>=choiceLevel(className) && supports(className,subclass) && selected(mob).length()==0; }
    public static boolean choose(final MOB mob, final String className, final int level, final String subclass)
    {
        if(!canChoose(mob,className,level,subclass)) return false;
        mob.addTattoo(PREFIX+canonicalChoice(className,subclass));
        return true;
    }
    public static int criticalThreshold(final String className, final int level, final String subclass)
    {
        if(normalize(className).equals("FIGHTER") && canonical(subclass).equals("CHAMPION") && level>=15) return 18;
        if(normalize(className).equals("FIGHTER") && canonical(subclass).equals("CHAMPION") && level>=3) return 19;
        return 20;
    }
    public static String milestones(final String className, final int level)
    {
        final int[] levels=MILESTONES.get(normalize(className));
        if(levels==null) return "No subclass milestones are defined.";
        final StringBuilder b=new StringBuilder();
        for(final int l:levels) if(l<=level) { if(b.length()>0)b.append(", "); b.append(l); }
        return b.length()==0?"None yet (subclass choice level "+choiceLevel(className)+")":"Subclass feature levels reached: "+b;
    }
    public static String summary(final String className, final int level, final String subclass)
    {
        final String c=normalize(className);
        final List<String> choices=options(c);
        if(choices.isEmpty()) return "Unknown 5e class.";
        if(subclass==null || subclass.length()==0)
            return c+" subclass choice is available at level "+choiceLevel(c)+". Options: "+join(choices)+". "+milestones(c,level)+". Selection records the archetype; most subclass abilities are not yet mechanically implemented.";
        if(!supports(c,subclass)) return "The recorded subclass does not belong to "+c+".";
        final String chosen=canonicalChoice(c,subclass);
        if(c.equals("BARBARIAN") && chosen.equals("ZEALOT"))
            return "Barbarian / Path of the Zealot (level "+level+"). Level 3: Divine Fury and Warrior of the Gods. "
                +"Level 6: Fanatical Focus. Level 10: Zealous Presence. Level 14: Rage of the Gods. Use 5E ZEALOT.";
        if(c.equals("BARBARIAN") && chosen.equals("WORLD_TREE"))
            return "Barbarian / Path of the World Tree (level "+level+"). Level 3: Vitality of the Tree. "
                +"Level 6: Branches of the Tree. Level 10: Battering Roots. Level 14: Travel along the Tree. Use 5E WORLDTREE.";
        if(c.equals("BARBARIAN") && chosen.equals("WILD_HEART"))
            return "Barbarian / Path of the Wild Heart (level "+level+"). Level 3: Animal Speaker and Rage of the Wilds. "
                +"Level 6: Aspect of the Wilds. Level 10: Nature Speaker. Level 14: Power of the Wilds. Use 5E WILDHEART.";
        if(c.equals("BARBARIAN") && chosen.equals("BERSERKER"))
            return "Barbarian / Path of the Berserker (level "+level+"). Level 3: Frenzy. Level 6: Mindless Rage. "
                +"Level 10: Retaliation. Level 14: Intimidating Presence. Use 5E BERSERKER.";
        if(c.equals("WARLOCK") && chosen.equals("CELESTIAL"))
            return "Warlock / Celestial Patron (level "+level+"). Level 3: Celestial Spells and Healing Light. "
                +"Level 6: Radiant Soul. Level 10: Celestial Resilience. Level 14: Searing Vengeance. Use 5E CELESTIAL.";
        if(c.equals("WARLOCK") && chosen.equals("GREAT_OLD_ONE"))
            return "Warlock / Great Old One Patron (level "+level+"). Level 3: Awakened Mind, patron spells, and Psychic Spells. "
                +"Level 6: Clairvoyant Combatant. Level 10: Eldritch Hex and Thought Shield. Level 14: Create Thrall. Use 5E GOO.";
        if(c.equals("WARLOCK") && chosen.equals("ARCHFEY"))
            return "Warlock / Archfey Patron (level "+level+"). Level 3: Archfey Spells and Steps of the Fey. "
                +"Level 6: Misty Escape. Level 10: Beguiling Defenses. Level 14: Bewitching Magic. Use 5E ARCHFEY.";
        if(c.equals("WARLOCK") && chosen.equals("FIEND"))
            return "Warlock / Fiend Patron (level "+level+"). Level 3: Dark One's Blessing and Fiend Spells. "
                +"Level 6: Dark One's Own Luck. Level 10: Fiendish Resilience. Level 14: Hurl Through Hell.";
        if(c.equals("SORCERER") && chosen.equals("CLOCKWORK"))
            return "Sorcerer / Clockwork Sorcery (level "+level+"). Level 3: Restore Balance. Level 6: Bastion of Law. "
                +"Level 14: Trance of Order. Level 18: Clockwork Cavalcade. Use 5E CLOCKWORK.";
        if(c.equals("SORCERER") && chosen.equals("ABERRANT"))
            return "Sorcerer / Aberrant Sorcery (level "+level+"). Level 3: Telepathic Speech and Psionic Spells. "
                +"Level 6: Psionic Sorcery and Psychic Defenses. Level 14: Revelation in Flesh. Level 18: Warping Implosion.";
        if(c.equals("SORCERER") && chosen.equals("WILD_MAGIC"))
            return "Sorcerer / Wild Magic (level "+level+"). Level 3: Wild Magic Surge and Tides of Chaos. "
                +"Level 6: Bend Luck. Level 14: Controlled Chaos. Level 18: Tamed Surge. Use 5E WILD.";
        if(c.equals("SORCERER") && chosen.equals("DRACONIC_BLOODLINE"))
            return "Sorcerer / Draconic Sorcery (level "+level+"). Level 3: Draconic Resilience and Draconic Spells. "
                +"Level 6: Elemental Affinity. Level 14: Dragon Wings. Level 18: Dragon Companion. Use 5E DRACONIC.";
        if(c.equals("WIZARD") && chosen.equals("ILLUSION"))
            return "Wizard / Illusionist (level "+level+"). Level 3: Illusion Savant and Improved Illusions. "
                +"Level 6: Phantasmal Creatures. Level 10: Illusory Self. Level 14: Illusory Reality. Use 5E ILLUSIONIST.";
        if(c.equals("WIZARD") && chosen.equals("DIVINATION"))
            return "Wizard / Diviner (level "+level+"). Level 3: Divination Savant and Portent. Level 6: Expert Divination. "
                +"Level 10: The Third Eye. Level 14: Greater Portent. Use 5E DIVINER for current feature status.";
        if(c.equals("WIZARD") && chosen.equals("ABJURATION"))
            return "Wizard / Abjurer (level "+level+"). Level 3: Abjuration Savant and Arcane Ward. Level 6: Projected Ward. "
                +"Level 10: Spell Breaker. Level 14: Spell Resistance. Use 5E ABJURER for current feature status.";
        if(c.equals("WIZARD") && chosen.equals("EVOCATION"))
            return "Wizard / Evoker (level "+level+"). Level 3: Evocation Savant and Potent Cantrip. Level 6: Sculpt Spells. "
                +"Level 10: Empowered Evocation. Level 14: Overchannel. Use 5E EVOKER for current feature status.";
        if(c.equals("ROGUE") && chosen.equals(Crownfall5eArcaneTrickster2024.CLASS))
            return "Rogue / Arcane Trickster (level "+level+"). Intelligence spellcasting, Mage Hand Legerdemain, Magical Ambush, Versatile Trickster and Spell Thief.";
        if(c.equals("ROGUE") && chosen.equals("ASSASSIN"))
            return "Rogue / Assassin (level "+level+"). Assassinate, Assassin's Tools, Infiltration Expertise, Envenom Weapons and Death Strike. Use 5E ASSASSIN.";
        if(c.equals("ROGUE") && chosen.equals("THIEF"))
            return "Rogue / Thief (level "+level+"). Fast Hands, Second-Story Work, Supreme Sneak, Use Magic Device and Thief's Reflexes. Use 5E THIEF.";
        if(c.equals("MONK") && chosen.equals("MERCY"))
            return "Monk / Warrior of Mercy (level "+level+"). Hand of Healing, Hand of Harm, Implements of Mercy, Physician's Touch, Flurry of Healing and Harm and Hand of Ultimate Mercy. Use 5E MERCY.";
        if(c.equals("MONK") && chosen.equals("FOUR_ELEMENTS"))
            return "Monk / Warrior of the Elements (level "+level+"). Elemental Attunement, Elementalism, Elemental Burst, Stride of the Elements and Elemental Epitome. Use 5E ELEMENTS.";
        if(c.equals("MONK") && chosen.equals("SHADOW"))
            return "Monk / Warrior of Shadow (level "+level+"). Shadow Arts, Shadow Step, Improved Shadow Step and Cloak of Shadows. Use 5E SHADOW.";
        if(c.equals("MONK") && chosen.equals("OPEN_HAND"))
            return "Monk / Warrior of the Open Hand (level "+level+"). Open Hand Technique, Wholeness of Body, Fleet Step and Quivering Palm. Use 5E OPENHAND.";
        if(c.equals("FIGHTER") && chosen.equals("PSI_WARRIOR"))
            return "Fighter / Psi Warrior (level "+level+"). Psionic Power, Telekinetic Adept, Guarded Mind, Bulwark of Force and Telekinetic Master. Use 5E PSI.";
        if(c.equals("FIGHTER") && chosen.equals("ELDRITCH_KNIGHT"))
            return "Fighter / Eldritch Knight (level "+level+"). Spellcasting, War Bond, War Magic, Eldritch Strike and Arcane Charge. Use 5E KNIGHT.";
        if(c.equals("FIGHTER") && chosen.equals("BATTLE_MASTER"))
            return "Fighter / Battle Master (level "+level+"). Combat Superiority, Student of War, Know Your Enemy and Relentless. Use 5E MANEUVER.";
        if(c.equals("FIGHTER") && chosen.equals("CHAMPION"))
            return "Fighter / Champion (level "+level+"). Level 3: Improved Critical and Remarkable Athlete. "
                +"Level 7: Additional Fighting Style. Level 10: Heroic Warrior. Level 15: Superior Critical. Level 18: Survivor. Use 5E CHAMPION.";
        return c+" / "+chosen+" (level "+level+"). "+milestones(c,level)+". Archetype selection is persistent; its listed feature effects are not yet all mechanically implemented.";
    }
    private static String join(final List<String> values)
    { final StringBuilder b=new StringBuilder(); for(final String v:values){if(b.length()>0)b.append(", ");b.append(v);} return b.toString(); }
}
