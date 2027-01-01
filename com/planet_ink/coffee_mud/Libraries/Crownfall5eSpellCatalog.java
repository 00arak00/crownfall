package com.planet_ink.coffee_mud.Libraries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** 2024 base-class spell reference for the mapped CoffeeMud spell catalog. */
public final class Crownfall5eSpellCatalog
{
    public static final class Spell
    {
        public final String id;
        public final String name;
        public final int level;
        public final String classes;
        public final int concentrationSeconds;
        public final boolean ritual;
        public final boolean evocation, abjuration, divination, illusion, resolvedDamage, sculptable;
        public final String castingTime;
        public final String range;
        public final String duration;
        public final String implementation;

        private Spell(final String id, final String name, final int level, final String classes,
                      final String castingTime, final String range, final String duration, final String implementation)
        {
            this(id,name,level,classes,castingTime,range,duration,implementation,0,false);
        }

        private Spell(final String id, final String name, final int level, final String classes,
                      final String castingTime, final String range, final String duration, final String implementation,
                      final int concentrationSeconds, final boolean ritual)
        {
            this(id,name,level,classes,castingTime,range,duration,implementation,concentrationSeconds,ritual,false,false,false);
        }

        private Spell(final String id, final String name, final int level, final String classes,
                      final String castingTime, final String range, final String duration, final String implementation,
                      final boolean evocation, final boolean resolvedDamage, final boolean sculptable)
        {
            this(id,name,level,classes,castingTime,range,duration,implementation,0,false,evocation,resolvedDamage,sculptable);
        }

        private Spell(final String id, final String name, final int level, final String classes,
                      final String castingTime, final String range, final String duration, final String implementation,
                      final int concentrationSeconds, final boolean ritual,
                      final boolean evocation, final boolean resolvedDamage, final boolean sculptable)
        {
            this.id=id;
            this.name=name;
            this.level=level;
            this.classes=classes;
            this.castingTime=castingTime;
            this.range=range;
            this.duration=duration;
            this.implementation=implementation;
            this.concentrationSeconds=concentrationSeconds;
            this.ritual=ritual;
            this.evocation=evocation;
            this.illusion=id.equals(Crownfall5eIllusionist2024.MINOR) || id.equals(Crownfall5eIllusionist2024.SILENT)
                || id.equals("Spell_Invisibility") || id.equals("Spell_MirrorImage") || id.equals("Spell_Blur");
            this.divination=id.equals("Spell_DetectMagic") || id.equals("Spell_ComprehendLangs")
                || id.equals("Spell_IdentifyObject") || id.equals("Spell_DetectInvisible");
            this.abjuration=id.equals("Spell_MageArmor") || id.equals("Spell_Shield") || id.equals("Spell_Alarm")
                || id.equals("Spell_WizardLock") || id.equals("Spell_Counterspell") || id.equals("Spell_DispelMagic");
            this.resolvedDamage=resolvedDamage;
            this.sculptable=sculptable;
        }

        public boolean availableTo(final String className)
        {
            if(className==null) return false;
            final String c="|"+className.toUpperCase(Locale.ROOT)+"|";
            return ("|"+classes+"|").contains(c);
        }
    }

    private static final Spell[] SPELLS = {
        new Spell(Crownfall5eArcaneTrickster2024.HAND,"Mage Hand",0,"BARD|SORCERER|WARLOCK|WIZARD","Action","30 feet","1 minute",
            "A spectral hand that can manipulate light objects. Arcane Tricksters can use bonus actions and perform Sleight of Hand."),
        new Spell(Crownfall5eWildHeart2024.BEAST,"Beast Sense",2,"","Ritual","Touch","Up to 1 hour",
            "Share a willing beast's senses.",3600,true),
        new Spell(Crownfall5eWildHeart2024.NATURE,"Commune with Nature",5,"","Ritual","Self","Instantaneous",
            "Learn up to three facts from nearby mapped rooms in wilderness or a natural cave.",0,true),
        new Spell(Crownfall5eCelestial2024.BOLT,"Guiding Bolt",1,"","Action","120 feet","1 round",
            "A ranged spell attack for radiant damage, scaled with the slot, followed by advantage on the next attack.",true,true,false),
        new Spell(Crownfall5eCelestial2024.DAYLIGHT,"Daylight",3,"","Action","60 feet","1 hour",
            "Illuminates the caster's room."),
        new Spell(Crownfall5eCelestial2024.REVIVIFY,"Revivify",3,"","Action","Touch","Instantaneous",
            "Uses native resurrection on a body less than one minute old."),
        new Spell(Crownfall5eCelestial2024.GUARD,"Guardian of Faith",4,"","Action","30 feet","8 hours",
            "Room guardian that deals radiant damage to nearby enemies, up to 60 damage."),
        new Spell(Crownfall5eCelestial2024.SUMMON,"Summon Celestial",5,"","Action","90 feet","Up to 1 hour",
            "Summons a celestial Avenger or Defender.",3600,false),
        new Spell("Spell_Laughter","Tasha's Hideous Laughter",1,"","Action","30 feet","Up to 1 minute",
            "Uses native laughter with Crownfall concentration.",60,false),
        new Spell("Spell_Clairevoyance","Clairvoyance",3,"","10 minutes","1 mile","Up to 10 minutes",
            "Uses CoffeeMud's native remote view.",600,false),
        new Spell("Spell_Confusion","Confusion",4,"","Action","90 feet","Up to 1 minute",
            "Uses native confusion with Crownfall concentration.",60,false),
        new Spell("Spell_Forget","Modify Memory",5,"","Action","30 feet","Up to 1 minute",
            "Uses native Forget with Crownfall concentration.",60,false),
        new Spell(Crownfall5eArchfey2024.MISTY,"Misty Step",2,"","Bonus action","Self","Instantaneous",
            "Archfey teleport to a visible adjacent room."),
        new Spell("Spell_FaerieFire","Faerie Fire",1,"","Action","60 feet","Up to 1 minute",
            "Native Faerie Fire with a Crownfall concentration cap.",60,false),
        new Spell("Spell_Phantasm","Phantasmal Force",2,"","Action","60 feet","Up to 1 minute",
            "Native phantasm with a Crownfall concentration cap.",60,false),
        new Spell("Spell_Blink","Blink",3,"","Action","Self","1 minute","Uses CoffeeMud's native Blink."),
        new Spell("Chant_PlantConstriction","Plant Growth",3,"","Action","150 feet","Instantaneous",
            "Uses native plant constriction for combat terrain."),
        new Spell("Chant_CharmAnimal","Dominate Beast",4,"","Action","60 feet","Up to 1 minute",
            "Uses native animal charm with a Crownfall concentration cap.",60,false),
        new Spell("Spell_GreaterInvisibility","Greater Invisibility",4,"","Action","Touch","Up to 1 minute",
            "Uses native Greater Invisibility with a Crownfall concentration cap.",60,false),
        new Spell(Crownfall5eArchfey2024.PERSON,"Dominate Person",5,"","Action","60 feet","Up to 1 minute",
            "Uses native charm restricted to humanoids, with a Crownfall concentration cap.",60,false),
        new Spell("Spell_DisguiseOther","Seeming",5,"","Action","30 feet","8 hours",
            "Uses native disguise on one creature."),
        new Spell("Spell_Alarm","Alarm",1,"RANGER|WIZARD","1 minute or ritual","Touch","8 hours",
            "Uses CoffeeMud's native item alarm effect.",0,true),
        new Spell("Spell_WizardLock","Arcane Lock",2,"WIZARD","Action","Touch","Until dispelled",
            "Uses CoffeeMud's native lock on an eligible door or container."),
        new Spell("Spell_Counterspell","Counterspell",3,"SORCERER|WARLOCK|WIZARD","Reaction","60 feet","Instantaneous",
            "Abjurers can ready this reaction with 5E ABJURER COUNTER <caster>. It interrupts a mapped spell on a failed Constitution save."),
        new Spell("Spell_CrownfallAcidSplash","Acid Splash",0,"SORCERER|WIZARD",
            "Action","60 feet (5-foot-radius sphere)","Instantaneous","Choose nearby targets separated by +. Crownfall resolves Dexterity saves and scaled acid damage.",true,true,true),
        new Spell("Spell_CrownfallThunderwave","Thunderwave",1,"BARD|DRUID|SORCERER|WIZARD",
            "Action","Self (15-foot cube)","Instantaneous","Choose nearby targets separated by +. Crownfall resolves Constitution saves, upcast damage, and a push on a failed save where native combat range can be moved.",true,true,true),
        new Spell("Spell_CrownfallScorchingRay","Scorching Ray",2,"SORCERER|WIZARD",
            "Action","120 feet","Instantaneous","Rolls separate attacks for three or more upcast rays. Name one target or separate individual ray targets with +.",true,true,false),
        new Spell("Spell_CrownfallShatter","Shatter",2,"BARD|SORCERER|WARLOCK|WIZARD",
            "Action","60 feet (10-foot-radius sphere)","Instantaneous","Choose nearby targets separated by +. Crownfall resolves Constitution saves and upcast thunder damage.",true,true,true),
        new Spell("Spell_CrownfallConeOfCold","Cone of Cold",5,"SORCERER|WIZARD",
            "Action","Self (60-foot cone)","Instantaneous","Choose nearby targets separated by +. Crownfall resolves Constitution saves and upcast cold damage.",true,true,true),
        new Spell(Crownfall5eInvocations.BLAST,"Eldritch Blast",0,"WARLOCK",
            "Action","120 feet","Instantaneous","Crownfall resolves individual ranged spell attacks and force damage. Separate beam targets with +."),
        new Spell(Crownfall5eWarlockSpells.HEX,"Hex",1,"WARLOCK",
            "Bonus action","90 feet","Up to 1 hour","Adds necrotic damage on hits and disadvantages one kind of ability check. Higher Pact slots extend concentration.",3600,false),
        new Spell(Crownfall5eWarlockSpells.AGATHYS,"Armor of Agathys",1,"WARLOCK",
            "Bonus action","Self","1 hour","Offers 5 temporary hit points and retaliates on melee hits for 5 cold damage per slot level."),
        new Spell(Crownfall5eIllusionist2024.SILENT,"Silent Image",1,"BARD|SORCERER|WIZARD",
            "Action","60 feet","Up to 10 minutes","Creates an illusory object. Use BENCH, TABLE, SCREEN, STATUE, or BRIDGE.",600,false),
        new Spell(Crownfall5eIllusionist2024.BEAST,"Summon Beast",2,"DRUID|RANGER",
            "Action","90 feet","Up to 1 hour","An Illusionist can summon a spectral spirit. Use LAND, AIR, or WATER.",3600,false),
        new Spell(Crownfall5eIllusionist2024.FEY,"Summon Fey",3,"DRUID|RANGER|WARLOCK|WIZARD",
            "Action","90 feet","Up to 1 hour","An Illusionist can summon a spectral spirit. Use FUMING, MIRTHFUL, or TRICKSY.",3600,false),
        new Spell("Spell_Blur","Blur",2,"SORCERER|WIZARD",
            "Action","Self","Up to 1 minute","Uses native blur with a Crownfall concentration cap.",60,false),
        new Spell(Crownfall5eElementalism.SPELL,"Elementalism",0,"",
            "Action","30 feet","Varies","Manipulate nearby elements with 5E ELEMENTS ELEMENTALISM."),
        new Spell(Crownfall5eShadowMonk2024.DARKNESS,"Darkness",2,"",
            "Action","60 feet","Up to 10 minutes","Shadow Arts casts and moves a field of magical darkness.",600,false),
        new Spell("Spell_MinorImage","Minor Illusion",0,"BARD|SORCERER|WARLOCK|WIZARD",
            "Action","30 feet","1 minute","Uses the native illusion effect and targeting."),
        new Spell("Spell_Levitate","Levitate",2,"SORCERER|WIZARD",
            "Action","60 feet","Up to 10 minutes","Native levitation with a Crownfall concentration cap.",600,false),
        new Spell("Spell_IdentifyObject","Identify",1,"BARD|WIZARD",
            "1 minute or ritual","Touch","Instantaneous","Uses native item identification.",0,true),
        new Spell("Spell_DetectInvisible","See Invisibility",2,"BARD|SORCERER|WIZARD",
            "Action","Self","1 hour","Uses native detection of invisible creatures and objects."),
        new Spell("Spell_ComprehendLangs","Comprehend Languages",1,"BARD|SORCERER|WARLOCK|WIZARD",
            "Action or ritual","Self","1 hour","Provides the native language-understanding effect.",0,true),
        new Spell("Chant_SpeakWithAnimals","Speak with Animals",1,"BARD|DRUID|RANGER|WARLOCK",
            "Action or ritual","Self","10 minutes","Provides the native animal-language effect.",0,true),
        new Spell("Spell_CrownfallStarryWisp","Starry Wisp",0,"BARD|DRUID",
            "Action","60 feet","Until the end of your next turn","Crownfall resolves a ranged spell attack and radiant damage; the target glows and loses invisibility."),
        new Spell("Spell_CrownfallSacredFlame","Sacred Flame",0,"CLERIC",
            "Action","60 feet","Instantaneous","Crownfall resolves a Dexterity save against scaling radiant damage."),
        new Spell("Spell_CrownfallHuntersMark","Hunter's Mark",1,"RANGER",
            "Bonus action","90 feet","Up to 1 hour","Favored Enemy always prepares this spell. Higher slots extend concentration.",3600,false),
        new Spell("Spell_CrownfallDivineSmite","Divine Smite",1,"PALADIN",
            "Bonus action","Self","Instantaneous","Use 5E SMITE to cast on the next qualifying hit."),
        new Spell("Spell_CrownfallFindSteed","Find Steed",2,"PALADIN",
            "Action","30 feet","Instantaneous","Faithful Steed always prepares this spell at Paladin level 5."),
        new Spell("Spell_Frost","Ray of Frost",0,"SORCERER|WIZARD",
            "Action","60 feet","Instantaneous","Crownfall resolves an attack, scaled cold damage, and a movement penalty on a hit.",true,true,false),
        new Spell("Spell_Mend","Mending",0,"BARD|CLERIC|DRUID|SORCERER|WIZARD",
            "1 minute","Touch","Instantaneous","Uses CoffeeMud's native item repair and casting time."),
        new Spell("Spell_Light", "Light", 0, "BARD|CLERIC|SORCERER|WIZARD",
            "Action", "Touch", "1 hour", "The native spell lights a creature for its native duration.",true,false,false),
        new Spell("Spell_Prestidigitation", "Prestidigitation", 0, "BARD|SORCERER|WARLOCK|WIZARD",
            "Action", "10 feet", "Up to 1 hour", "Uses CoffeeMud's native effects and commands."),
        new Spell("Spell_ShockingGrasp", "Shocking Grasp", 0, "SORCERER|WIZARD",
            "Action", "Touch", "Instantaneous", "Crownfall resolves the melee spell attack and scaled lightning damage. A hit blocks opportunity attacks until the target's next turn.",true,true,false),
        new Spell("Spell_ProduceFlame", "Produce Flame", 0, "DRUID",
            "Bonus action", "Self", "10 minutes", "Uses the native flame and attack effects. Casting uses a bonus action in initiative."),
        new Spell("Spell_DetectMagic", "Detect Magic", 1, "BARD|CLERIC|DRUID|PALADIN|RANGER|SORCERER|WARLOCK|WIZARD",
            "Action or ritual", "Self", "Up to 10 minutes", "Native detection with a Crownfall concentration cap.",600,true),
        new Spell("Spell_MagicMissile", "Magic Missile", 1, "SORCERER|WIZARD",
            "Action", "120 feet", "Instantaneous", "Crownfall resolves automatic force darts. Name one target or separate individual dart targets with +.",true,true,false),
        new Spell("Spell_Shield", "Shield", 1, "SORCERER|WIZARD",
            "Reaction", "Self", "1 round", "Manually cast native shield effect outside initiative. The hit and Magic Missile triggers are pending."),
        new Spell("Spell_BurningHands", "Burning Hands", 1, "SORCERER|WIZARD",
            "Action", "Self (15-foot cone)", "Instantaneous", "Separate nearby targets with + to approximate the cone. Crownfall resolves Dexterity saves and upcast fire damage.",true,true,true),
        new Spell("Spell_FeatherFall", "Feather Fall", 1, "BARD|SORCERER|WIZARD",
            "Reaction", "60 feet", "1 minute", "Manually cast native feather fall outside initiative. The fall trigger is pending."),
        new Spell("Spell_MageArmor", "Mage Armor", 1, "SORCERER|WIZARD",
            "Action", "Touch", "8 hours", "The native spell creates torso armor and uses its native duration."),
        new Spell("Spell_Sleep", "Sleep", 1, "BARD|SORCERER|WIZARD",
            "Action", "60 feet", "Up to 1 minute", "Native single-target sleep with a Crownfall concentration cap.",60,false),
        new Spell("Spell_Invisibility", "Invisibility", 2, "BARD|SORCERER|WARLOCK|WIZARD",
            "Action", "Touch", "Up to 1 hour", "Native invisibility with a Crownfall concentration cap. Higher slots do not add targets.",3600,false),
        new Spell("Spell_MirrorImage", "Mirror Image", 2, "BARD|SORCERER|WARLOCK|WIZARD",
            "Action", "Self", "1 minute", "Uses native image count, defense triggers, and duration."),
        new Spell("Spell_Fireball", "Fireball", 3, "SORCERER|WIZARD",
            "Action", "150 feet (20-foot-radius sphere)", "Instantaneous", "Choose targets separated by +. Crownfall resolves Dexterity saves and upcast fire damage.",true,true,true),
        new Spell("Spell_Enthrall","Suggestion",2,"BARD|SORCERER|WARLOCK|WIZARD",
            "Action","30 feet","Up to 8 hours","Uses the native enthrallment effect.",28800,false),
        new Spell(Crownfall5eFiend2024.CLOUD,"Stinking Cloud",3,"BARD|SORCERER|WIZARD",
            "Action","90 feet","Up to 1 minute","Uses the native stinking cloud effect.",60,false),
        new Spell("Spell_Flameshield","Fire Shield",4,"SORCERER|WIZARD",
            "Action","Self","10 minutes","Uses CoffeeMud's warm shield."),
        new Spell("Spell_WallOfFire","Wall of Fire",4,"DRUID|SORCERER|WIZARD",
            "Action","120 feet","Up to 1 minute","Uses the native fire barrier.",60,false),
        new Spell("Spell_Geas","Geas",5,"BARD|CLERIC|DRUID|PALADIN|WIZARD",
            "1 minute","60 feet","30 days","Uses CoffeeMud's native geas."),
        new Spell("Spell_InsectPlague","Insect Plague",5,"CLERIC|DRUID|SORCERER",
            "Action","300 feet","Up to 10 minutes","Uses the native plague effect.",600,false),
        new Spell(Crownfall5eClockwork2024.AID,"Aid",2,"BARD|CLERIC|PALADIN|RANGER",
            "Action","30 feet","8 hours","Increases current and maximum HP for up to three named creatures."),
        new Spell("Prayer_RemovePoison","Lesser Restoration",2,"CLERIC|PALADIN",
            "Bonus action","Touch","Instantaneous","Uses native poison removal."),
        new Spell("Prayer_Sanctuary","Protection from Evil and Good",1,"CLERIC",
            "Action","Touch","Up to 10 minutes","Uses native Sanctuary.",600,false),
        new Spell("Spell_ResistFire","Protection from Energy",3,"SORCERER|WIZARD",
            "Action","Touch","Up to 1 hour","Uses native fire protection.",3600,false),
        new Spell("Spell_FreeMovement","Freedom of Movement",4,"BARD|CLERIC|DRUID|RANGER",
            "Action","Touch","1 hour","Uses native freedom of movement."),
        new Spell("Chant_SummonRockGolem","Summon Construct",4,"WIZARD",
            "Action","90 feet","Up to 1 hour","Uses the native golem summon.",3600,false),
        new Spell("Prayer_Restoration","Greater Restoration",5,"CLERIC|DRUID",
            "Action","Touch","Instantaneous","Uses native restoration."),
        new Spell("Spell_WallOfForce","Wall of Force",5,"WIZARD",
            "Action","120 feet","Up to 10 minutes","Uses native room barrier.",600,false),
        new Spell(Crownfall5eAberrant2024.MIND,"Mind Sliver",0,"SORCERER|WARLOCK|WIZARD",
            "Action","60 feet","Instantaneous","Intelligence save, psychic damage, and a penalty to the next save.",false,true,false),
        new Spell(Crownfall5eAberrant2024.ARMS,"Arms of Hadar",1,"WARLOCK",
            "Action","Self","Instantaneous","Strength save against necrotic damage and loss of reactions.",false,true,false),
        new Spell(Crownfall5eAberrant2024.WHISPERS,"Dissonant Whispers",1,"BARD",
            "Action","60 feet","Instantaneous","Wisdom save against psychic damage and forced retreat.",false,true,false),
        new Spell("Prayer_Calm","Calm Emotions",2,"BARD|CLERIC",
            "Action","60 feet","Up to 1 minute","Uses CoffeeMud's native calming effect.",60,false),
        new Spell("Spell_HearThoughts","Detect Thoughts",2,"BARD|SORCERER|WIZARD",
            "Action","Self","Up to 1 minute","Uses CoffeeMud's native thought-reading effect.",60,false),
        new Spell("Spell_StinkingCloud","Hunger of Hadar",3,"WARLOCK",
            "Action","150 feet","Up to 1 minute","Uses a native cloud as a room hazard.",60,false),
        new Spell(Crownfall5eAberrant2024.SENDING,"Sending",3,"BARD|CLERIC|WIZARD",
            "Action","Special","Instantaneous","Sends a short message to an online creature."),
        new Spell("Spell_Grease","Black Tentacles",4,"WIZARD",
            "Action","90 feet","Up to 1 minute","Uses the native room hindrance.",60,false),
        new Spell("Spell_SummonMonster","Summon Aberration",4,"WARLOCK|WIZARD",
            "Action","90 feet","Up to 1 hour","Uses the native temporary summon.",3600,false),
        new Spell("Spell_Telepathy","Telepathic Bond",5,"WIZARD",
            "Action","30 feet","1 hour","Uses CoffeeMud's native telepathic effect."),
        new Spell(Crownfall5ePsiMotion.SPELL,"Telekinesis",5,"","Action","60 feet","Up to 10 minutes",
            "Telekinetic Master uses the Psi Warrior action and concentration rules.",600,false),
        new Spell("Spell_ForcefulHand","Telekinesis",5,"SORCERER|WIZARD",
            "Action","60 feet","Up to 10 minutes","Uses the native forceful hand effect.",600,false),
        new Spell(Crownfall5eDraconic2024.ORB,"Chromatic Orb",1,"SORCERER|WIZARD",
            "Action","90 feet","Instantaneous","Choose an element and targets separated by +. Repeated dice can bounce the orb.",false,true,false),
        new Spell(Crownfall5eDraconic2024.BREATH,"Dragon's Breath",2,"SORCERER|WIZARD",
            "Bonus action","Touch","Up to 1 minute","Choose an element and a willing recipient. Use 5E DRACONIC BREATH to exhale.",60,false),
        new Spell(Crownfall5eDraconic2024.DRAGON,"Summon Dragon",5,"DRUID|SORCERER|WIZARD",
            "Action","60 feet","Up to 1 hour","Summons a dragon spirit. Choose its damage type.",3600,false),
        new Spell("Spell_DisguiseSelf","Alter Self",2,"SORCERER|WIZARD",
            "Action","Self","Up to 1 hour","Uses native disguise for the appearance option.",3600,false),
        new Spell("Spell_Command","Command",1,"BARD|CLERIC|PALADIN",
            "Action","60 feet","1 round","Uses native Command against an NPC. Choose SIT, FLEE, or STAND."),
        new Spell("Spell_Fear","Fear",3,"BARD|SORCERER|WARLOCK|WIZARD",
            "Action","Self","Up to 1 minute","Uses native fear."),
        new Spell("Spell_Farsight","Arcane Eye",4,"WIZARD",
            "Action","30 feet","Up to 1 hour","Uses native remote viewing."),
        new Spell("Spell_Charm","Charm Monster",4,"BARD|DRUID|SORCERER|WARLOCK|WIZARD",
            "Action","30 feet","1 hour","Uses native charm behavior."),
        new Spell("Spell_KnowOrigin","Legend Lore",5,"BARD|CLERIC|WIZARD",
            "10 minutes","Self","Instantaneous","Uses native item provenance."),
        new Spell("Spell_Fly", "Fly", 3, "SORCERER|WARLOCK|WIZARD",
            "Action", "Touch", "Up to 10 minutes", "Native flight with a Crownfall concentration cap. Higher slots do not add targets.",600,false),
        new Spell("Spell_Haste", "Haste", 3, "SORCERER|WIZARD",
            "Action", "30 feet", "Up to 1 minute", "Native speed effect with a Crownfall concentration cap.",60,false),
        new Spell("Prayer_CureLight", "Cure Wounds", 1, "BARD|CLERIC|DRUID|PALADIN|RANGER",
            "Action", "Touch", "Instantaneous", "Crownfall resolves healing and upcasting using the caster's spellcasting ability."),
        new Spell("Prayer_Bless", "Bless", 1, "CLERIC|PALADIN",
            "Action", "30 feet", "Up to 1 minute", "Native single-target blessing with a Crownfall concentration cap. Higher slots do not add targets.",60,false),
        new Spell("Chant_Goodberry", "Goodberry", 1, "DRUID|RANGER",
            "Action", "Self", "24 hours", "The native chant enchants existing berries and uses native healing and item rules."),
        new Spell("Chant_Barkskin", "Barkskin", 2, "DRUID|RANGER",
            "Bonus action", "Touch", "1 hour", "Uses the native armor effect without a Crownfall concentration requirement. Casting uses a bonus action in initiative."),
        new Spell("Spell_DispelMagic", "Dispel Magic", 3, "BARD|CLERIC|DRUID|PALADIN|RANGER|SORCERER|WARLOCK|WIZARD",
            "Action", "120 feet", "Instantaneous", "Ends mapped spells up to the slot level and checks against higher-level effects.")
    };

    private Crownfall5eSpellCatalog() {}

    public static Spell find(final String abilityID)
    {
        if(abilityID==null) return null;
        for(final Spell s : SPELLS)
            if(s.id.equalsIgnoreCase(abilityID)) return s;
        return null;
    }

    public static List<Spell> all()
    {
        final List<Spell> result=new ArrayList<Spell>();
        for(final Spell s : SPELLS) result.add(s);
        return Collections.unmodifiableList(result);
    }

    public static boolean canCast(final String abilityID, final String className, final int slotLevel)
    {
        final Spell s=find(abilityID);
        return s!=null && s.availableTo(className) && slotLevel<=9 && (s.level==0 ? slotLevel==0 : slotLevel>=s.level && slotLevel>=1);
    }

    public static String info(final Spell spell)
    {
        final StringBuilder b=new StringBuilder(spell.name).append(" (").append(levelLabel(spell)).append(") - ")
            .append(spell.id).append('\n');
        b.append("2024 base classes: ").append(spell.classes.replace("|",", ")).append('\n');
        if(spell.evocation) b.append("School: Evocation\n");
        if(spell.abjuration) b.append("School: Abjuration\n");
        if(spell.divination) b.append("School: Divination\n");
        if(spell.illusion) b.append("School: Illusion\n");
        b.append("2024 casting time: ").append(spell.castingTime).append(" | Range: ").append(spell.range)
            .append(" | Duration: ").append(spell.duration);
        if(spell.concentrationSeconds>0) b.append(" (concentration)");
        b.append("\nCrownfall: ").append(spell.implementation);
        if(spell.ritual)
            b.append(" 5E RITUAL ").append(spell.id).append(" takes ")
                .append(Crownfall5eConcentration.RITUAL_SECONDS).append(" real-time seconds and spends no spell slot.");
        return b.toString();
    }

    private static String levelLabel(final Spell spell)
    {
        return spell.level==0 ? "Cantrip" : "Level "+spell.level;
    }

    public static String listFor(final String className)
    {
        final StringBuilder b=new StringBuilder("Crownfall 5e mapped spells for ").append(className).append(":\n");
        boolean any=false;
        for(final Spell s : SPELLS)
            if(Crownfall5eThirdCaster.isThirdCaster(className)?Crownfall5eEldritchKnight2024.wizardSpell(s):s.availableTo(className))
            {
                any=true;
                b.append("  ").append(s.name).append(" (").append(levelLabel(s))
                 .append(") - ").append(s.id).append(s.ritual?" [Ritual]":"")
                 .append(s.concentrationSeconds>0?" [Concentration]":"").append('\n');
            }
        if(!any) b.append("  No mapped spells for this class yet.\n");
        return b.toString();
    }
}
