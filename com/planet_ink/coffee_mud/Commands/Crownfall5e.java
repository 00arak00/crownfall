package com.planet_ink.coffee_mud.Commands;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.ArrayList;
import java.util.Enumeration;

import com.planet_ink.coffee_mud.Commands.StdCommand;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCharacterData;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWizardCapstones;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWizard2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWizardTranscription;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMobMastery2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMobTopple2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eResourceLedger2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eResources2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCombat;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eFeatures;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eFeatureData;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eFeatureData.Entry;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eActiveFeatures;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eChampion2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eEldritchKnight2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eThirdCaster;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_CrownfallMageHand;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eArcaneTrickster2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellThief;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWarBond;
import com.planet_ink.coffee_mud.Libraries.Crownfall5ePsiWarrior2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5ePsiMotion;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eOpenHand2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eShadowMonk2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eElements2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMercy2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eThief2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eAssassin2024;
import com.planet_ink.coffee_mud.Items.interfaces.Item;
import com.planet_ink.coffee_mud.Items.interfaces.Weapon;
import com.planet_ink.coffee_mud.Items.interfaces.Wearable;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMonkFeatures;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMonk2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eRogue2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMonkFocus2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMonkDefense;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eRogueFeatures;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eStrokeOfLuck;
import com.planet_ink.coffee_mud.Libraries.Crownfall5ePrimalChampion;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDivineIntervention;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCleric2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eBardFeatures;
import com.planet_ink.coffee_mud.Libraries.Crownfall5ePaladin2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eRanger2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSorcerousRestoration;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSorcerer2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWarlock2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWarlockSpells;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInvocations;
import com.planet_ink.coffee_mud.Libraries.Crownfall5ePactBlade;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_CrownfallEldritchBlast;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMetamagic;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eArchdruid;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDruid2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWildShape;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellSlots;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellSlots.CastResult;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eConcentration;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eConditions;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eBarbarian2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eBerserker2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWildHeart2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWorldTree2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eZealot2024;
import com.planet_ink.coffee_mud.Abilities.Spells.Crownfall5eWildRitual;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eRest;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMovement;
import com.planet_ink.coffee_mud.core.CMath;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Cost;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eInitiative.Use;
import com.planet_ink.coffee_mud.Abilities.Prayers.Prayer_CureLight;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_BurningHands;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_ShockingGrasp;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eEvoker2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eAbjurer2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDiviner2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eIllusionist2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDraconic2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eAberrant2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eClockwork2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eFiend2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eArchfey2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eGreatOldOne2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCelestial2024;
import com.planet_ink.coffee_mud.Abilities.Spells.Crownfall5eCelestialSpells;
import com.planet_ink.coffee_mud.Abilities.Spells.Crownfall5ePsionicSpell;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWildMagic2024;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWildSurges;
import com.planet_ink.coffee_mud.Abilities.Spells.Crownfall5eDraconicSpells;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eFeyStep2024;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_DispelMagic;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_Fireball;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_Frost;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_MagicMissile;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_CrownfallAcidSplash;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_CrownfallThunderwave;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_CrownfallScorchingRay;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_CrownfallShatter;
import com.planet_ink.coffee_mud.Abilities.Spells.Spell_CrownfallConeOfCold;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eCharacterData.Record;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
import com.planet_ink.coffee_mud.Abilities.interfaces.Ability;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellcasting;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSpellCatalog;
import com.planet_ink.coffee_mud.Libraries.Crownfall5ePreparedSpells;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eWizardSpellbook;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eKnownSpells;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eMysticArcanum;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eSubclasses;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eFightingStyles;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eFighterFeatures;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eIndomitable;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eBattleMaster;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eRecklessAttack;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eDivineSmite;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eAuraOfProtection;
import com.planet_ink.coffee_mud.Common.interfaces.CharStats;
import com.planet_ink.coffee_mud.core.CMSecurity;
import com.planet_ink.coffee_mud.core.CMLib;
import com.planet_ink.coffee_mud.core.CMProps;
import com.planet_ink.coffee_mud.core.CMClass;

/** Player-facing command shell for the Crownfall 5e rules layer. */
public class Crownfall5e extends StdCommand
{
    private final String[] access = I(new String[] { "5E", "CROWN5E" });

    /** Read-only diagnostic: does not initialize, migrate, or spend resources. */
    private static void showResources2024(final MOB mob)
    {
        final Record r=Crownfall5eCharacterData.load(mob);
        if(r==null || r.characterClass==null || r.level<1 || r.level>20)
        {
            mob.tell("Choose a Crownfall class and level before inspecting 2024 resources.");
            return;
        }
        final String cls=r.characterClass.name();
        final String resource;
        if(cls.equalsIgnoreCase("Paladin")) { mob.tell(Crownfall5ePaladin2024.status(mob)); return; }
        if(cls.equalsIgnoreCase("Ranger")) { mob.tell(Crownfall5eRanger2024.status(mob)); return; }
        if(cls.equalsIgnoreCase("Barbarian")) resource="Rage";
        else if(cls.equalsIgnoreCase("Fighter")) resource="Second Wind";
        else if(cls.equalsIgnoreCase("Monk")) resource="Focus Points";
        else if(cls.equalsIgnoreCase("Sorcerer")) { mob.tell(Crownfall5eSorcerer2024.status(mob)); return; }
        else if(cls.equalsIgnoreCase("Cleric")) { mob.tell(Crownfall5eCleric2024.status(mob)); return; }
        else
        {
            mob.tell("No Stage 75 resource ledger policy exists yet for "+cls+". Legacy resources are unchanged.");
            return;
        }
        try
        {
            final int maximum=Crownfall5eResources2024.maximum(cls,resource,r.level);
            final int remaining=Crownfall5eResourceLedger2024.current(mob,cls,resource,r.level);
            mob.tell("2024 "+cls+" (level "+r.level+"): "+resource+" "+remaining+"/"+maximum
                +". Rage, Second Wind and Monk Focus use this ledger.");
        }
        catch(final RuntimeException e)
        {
            mob.tell("Unable to read 2024 resource ledger; no resource was modified.");
        }
    }



    @Override
    public String[] getAccessWords()
    {
        return access;
    }

    @Override
    public boolean execute(final MOB mob, final List<String> commands, final int metaFlags)
        throws IOException
    {
        if(mob == null)
            return false;
        if(mob.isMonster())
        {
            mob.tell("This command is for player characters.");
            return false;
        }

        final String sub = (commands.size() > 1) ? commands.get(1).toUpperCase() : "SHEET";
        final String primalUpdate=Crownfall5ePrimalChampion.applyIfEligible(mob);
        if(primalUpdate!=null) mob.tell(primalUpdate);
        if(sub.equals("HELP") || sub.equals("?"))
        {
            mob.tell("Crownfall 5e commands:\n"
                + "  5E SHEET              Show your 5e character sheet\n"
                + "  5E CLASS <class>      Choose your core 5e class (once)\n"
                + "  5E SUBCLASS [name|LIST] Choose or show a subclass for your class\n"
                + "  5E EVOKER [SAVANT <spell ID>] Show Evoker features or claim a Savant spell\n"
                + "  5E CELESTIAL [HEAL|RADIANT|BLESS|SEAR|SPLASH|ORDER|TOUCH]  Celestial Patron features\n"
                + "  5E GOO [LINK|CONTEST|SPEAK|RESTORE|SHIELD]  Great Old One Patron features\n"
                + "  5E ARCHFEY [STEP|ESCAPE|BEGUILE|BEWITCH]   Archfey Patron features\n"
                + "  5E WILD [TIDES|SURGE|BEND|PICK|TABLE|TAME|TARGET|BLINK]  Wild Magic features\n"
                + "  5E DRACONIC [AFFINITY <type>|WINGS [OFF|RESTORE]|BREATH <foes>|ORDER <foe|OFF>]\n"
                + "  5E ILLUSIONIST [SAVANT|CANTRIP|SELF|RECHARGE|REALITY|CROSS|ORDER|STEP]  Illusionist features\n"
                + "  5E DIVINER [SAVANT <spell ID>|PORTENT <die> <ATTACK|CHECK|SAVE|ANY> [creature]|EYE <mode>]  Diviner features\n"
                + "  5E ABJURER [SAVANT <spell ID>|RECHARGE <slot>|PROJECT <ally>|COUNTER <caster>]  Abjurer features\n"
                + "  5E STYLE [style]      Choose/show Fighting Style (Archery, Defense, Dueling)\n"
                + "  5E XP                 Show your 5e XP and level\n"
                + "  5E AWARD <amount>     Award 5e XP to yourself (SysOp only)\n"
                + "  5E FEATURES           List class features unlocked at your level\n"
                + "  5E RESOURCES           Show legacy class resource pools\n"
                + "  5E INITIATIVE [opponent|LEAVE]  Show, enter, or leave a managed combat\n"
                + "  5E END TURN            Hand off your current combat turn\n"
                + "  5E ACTIONS             Show your action, bonus action, and reaction\n"
                + "  5E CONDITIONS          Show temporary HP and any death saves\n"
                + "  5E STABILIZE <target>  Attempt first aid at 0 HP\n"
                + "  5E DODGE               Take the Dodge action during initiative\n"
                + "  5E MOVE [ADVANCE|RETREAT [steps]]  View or spend your initiative movement\n"
                + "  5E DASH / 5E DISENGAGE  Use an action to extend or protect your movement\n"
                + "  5E OPPORTUNITY [ON|OFF]  Automatically take opportunity attacks\n"
                + "  5E STAND             Stand from Crownfall Prone (costs movement)\n"
                + "  5E WEAPONMASTERY [LEARN weapon|SWAP old new|TACTICAL PUSH/SAP/SLOW/OFF]  Manage 2024 weapon choices (quote names with spaces)\n"
                + "  5E 2024 RESOURCES      Inspect the separate 2024 resource ledger (read-only)\n"
                + "  5E SPELLS              Show 5e spell-slot progression\n"
                + "  5E SLOT <level|PACT>   Spend one spell slot manually\n"
                + "  5E PACT                Show Warlock Pact Magic slots\n"
                + "  5E WARLOCK [CUNNING|CONTACT|CANCEL|TOME|BLADE]  Warlock class features\n"
                + "  5E INVOCATION [LEARN|REPLACE|CAST]  Eldritch Invocations\n"
                + "  5E ARCANUM [LEARN <6-9> <ability ID>|CAST <6-9> [target]|LIST]  Warlock Mystic Arcanum\n"
                + "  5E CAST <slot> <ability ID> [target]  Cast a mapped spell. One slotted cast per turn window.\n"
                + "  Burning Hands accepts multiple nearby targets separated by +.\n"
                + "  5E CONCENTRATION [END]  Show or voluntarily end your concentration\n"
                + "  5E RITUAL <ability ID|STATUS|CANCEL>  Cast a ritual without a spell slot\n"
                + "  5E SPELL STATS        Show your 5e spell save DC and spell attack bonus\n"
                + "  5E SAVE <STR|DEX|CON|INT|WIS|CHA> <DC> [ADV|DIS] [INDOMITABLE|SURVIVOR] [DAMAGE <amount>] Roll a save; resolve rerolls/Evasion\n"
                + "  5E CHECK <STR|DEX|CON|INT|WIS|CHA> <DC> [PROF] [EXPERTISE] [ADV|DIS] [STROKE|TACTICAL] Roll a 5e ability check; Reliable Talent at Rogue 7\n"
                + "  5E SPELL LIST         Show currently mapped 5e spells for your class\n"
                + "  5E SPELL INFO <ability ID>  Show 2024 spell details and Crownfall behavior\n"
                + "  5E SPELLBOOK           Show your Wizard spellbook\n"
                + "  5E LEARN <ability ID>  Record a DM-awarded known spell or Wizard spellbook entry\n"
                + "  5E KNOWN               Show Bard/Sorcerer/Ranger/Warlock known spells\n"
                + "  5E REPLACE <old ID> <new ID> Bard/Sorcerer/Warlock level-up replacement\n"
                + "  5E PREPARE <ability ID> Fill an open Cleric/Druid/Paladin/Wizard preparation\n"
                + "  5E UNPREPARE <ability ID> Remove a preparation when above your class limit\n"
                + "  5E PREPARED           Show your prepared spells\n"
                + "  5E SPEND <resource> [amount]  Spend a class resource\n"
                + "  5E SPELLTHIEF [ON|OFF|STATUS]  Ready the Arcane Trickster reaction\n"
                + "  5E MAGEHAND [MOVE|GET|PICK|DISARM|POCKET|TRIP]  Control a Mage Hand\n"
                + "  5E ASSASSIN [DISGUISE|STUDY|SAY|WRITE|CANCEL]  Assassin Rogue features\n"
                + "  5E THIEF [PICK|DISARM|POCKET|USE|MAGIC|SCROLL|ATTUNE|CLIMB|JUMP]  Thief Rogue features\n"
                + "  5E MERCY [HEAL|HARM|FLURRY|ULTIMATE|HERBALISM]  Warrior of Mercy features\n"
                + "  5E ELEMENTS [ATTUNE|STRIKE|BURST|RESIST|STRIDE|EMPOWER|ELEMENTALISM]  Warrior of the Elements features\n"
                + "  5E SHADOW [DARKNESS|MOVE|ILLUSION|STEP|CLOAK|PHASE]  Warrior of Shadow features\n"
                + "  5E OPENHAND [TECHNIQUE|HEAL|FLEET|PALM|RELEASE]  Warrior of the Open Hand features\n"
                + "  5E PSI [FIELD|STRIKE|MOVE|LEAP|GUARD|BULWARK|TELEKINESIS|ATTACK|RECHARGE]  Psi Warrior features\n"
                + "  5E KNIGHT [BOND|SUMMON|RELEASE|WARMAGIC|CHARGE|SHIELD]  Eldritch Knight features\n"
                + "  5E CHAMPION [SHIFT|INSPIRATION]  Champion Fighter features\n"
                + "  5E ZEALOT [FURY|HEAL|FOCUS|PRESENCE|RAGE|RESCUE]  Path of the Zealot features\n"
                + "  5E WORLDTREE [GIFT|BRANCH|ROOTS|RAGE|TRAVEL|FOLLOW]  Path of the World Tree features\n"
                + "  5E WILDHEART [RAGE|ASPECT|EAGLE|RAM|SENSE]  Path of the Wild Heart features\n"
                + "  5E BERSERKER [RETALIATE|PRESENCE]  Path of the Berserker features\n"
                + "  5E RAGE [OFF|EXTEND|RECOVERY]  Manage Barbarian Rage\n"
                + "  5E RAGE POUNCE <ADVANCE|RETREAT> <steps>  Move while entering Rage\n"
                + "  5E INSPIRE <target>   Grant a die for a failed d20 test\n"
                + "  5E SECONDWIND [SHIFT signed-steps] Fighter self-heal (1d10 + level)\n"
                + "  5E ACTIONSURGE       Fighter level 2+: gain an extra non-Magic action in initiative\n"
                + "  5E INDOMITABLE [ON|OFF]  Choose automatic rerolls for failed live saves\n"
                + "  5E PRIMALSKILL <skill>   Choose your Barbarian Primal Knowledge proficiency\n"
                + "  5E MANEUVER [LIST|LEARN|SWAP|STUDENT|KNOW|maneuver]  Battle Master features\n"
                + "  5E BRUTAL <blow> [second]  Barbarian 9+: FORCEFUL[:0-3], HAMSTRING; 13+: STAGGERING, SUNDERING; 17+: two blows, or OFF\n"
                + "  5E RECKLESS [OFF]       Barbarian level 2+: Reckless Attack\n"
                + "  5E SMITE <FREE|slot level|OFF> Paladin level 2+: ready Divine Smite for next melee hit\n"
                + "  5E LAYONHANDS <HP>    Heal yourself; or <target> <HP> to heal an adjacent creature\n"
                + "  5E SNEAKATTACK       Show Rogue Sneak Attack damage and conditions\n"
                + "  5E CUNNING DASH | DISENGAGE | HIDE  Rogue bonus action\n"
                + "  5E CUNNING AIM | STRIKE [options]  Steady Aim or configure Cunning Strike\n"
                + "  5E UNCANNY           Show Rogue level 5+ Uncanny Dodge status\n"
                + "  5E STROKE [ATTACK|OFF|STATUS] Rogue level 20: turn a miss into a hit\n"
                + "  5E PRIMAL             Show Barbarian level-20 Primal Champion status (auto-applied)\n"
                + "  5E SUPERIOR           Show Bard level-20 Superior Inspiration status (encounter-start recovery)\n"
                + "  5E SORCEROUS          Show Sorcerer level-20 Sorcerous Restoration status\n"
                + "  5E WILDSHAPE [LEARN <form>|SWAP <old> <new>|<form>|REVERT]   Druid forms\n"
                + "  5E DRUID [ORDER|COMPANION|RESURGENCE|FURY|NATURE]   2024 Druid features\n"
                + "  5E SORCERER [INNATE|FONT CREATE/SPEND <slot>]   Innate Sorcery and Font of Magic\n"
                + "  5E METAMAGIC [LEARN|REPLACE]   Learn options; use CAST <slot> <spell> META <options> [targets]\n"
                + "  5E ARCHDRUID         Show Evergreen Wild Shape and Nature Magician\n"
                + "  5E MASTERY <1st ID> <2nd ID>  Set Wizard level-18 Spell Mastery choices\n"
                + "  5E SIGNATURE <3rd ID> <3rd ID> Set Wizard level-20 Signature Spells\n"
                + "  5E WIZARD [FEATURES|SKILL <skill>|SCHOLAR <skill>|COPY <spell ID> <scroll>|CANCEL]  Wizard class features\n"
                + "  5E REST SHORT RECOVER <slot levels>  Use Arcane Recovery when the rest completes\n"
                + "  5E REST LONG CANTRIP|MASTERY <old ID> <new ID>  Change one choice of each kind\n"
                + "  5E DIVINE [WISH] <spell ID> [target]  Cleric Divine Intervention\n"
                + "  5E BARD [FONT <slot>|COUNTERCHARM ON/OFF]  Bard features\n"
                + "  5E CLERIC [ORDER|SPARK|TURN]  Divine Order and Channel Divinity\n"
                + "  5E PALADIN [SENSE|ABJURE foes|STEED FREE/slot]  Paladin resource and Channel Divinity commands\n"
                + "  5E CLEANSE <SELF|target> <conditions joined by +> [HP]  Lay on Hands conditions and optional healing\n"
                + "  5E RANGER [TIRELESS|VEIL|PROFICIENCY/EXPERTISE skill|LANGUAGE ID|CLIMB/SWIM dir]  Ranger features\n"
                + "  5E MARK <FREE|slot|MOVE> <target>  Cast or transfer Hunter's Mark\n"
                + "  5E FOCUS [STRIKE|FLURRY]  Monk: show points or attack your adjacent opponent (KI is an alias)\n"
                + "  5E FOCUS PATIENT <dir> | PATIENT DODGE [dir]  Withdraw or spend 1 point for Dodge\n"
                + "  5E FOCUS STEP <dir> [DISENGAGE]  Dash; spend 1 point to withdraw from combat\n"
                + "  5E FOCUS UNCANNY [OFF]  Ready Uncanny Metabolism for the next encounter\n"
                + "  5E DEFLECT [OFF|REDIRECT <target|ATTACKER>]  Ready Deflect Attacks\n"
                + "  5E FOCUS STUN | FORCE | SURVIVOR ON/OFF  Enable Monk hit and save options\n"
                + "  5E FOCUS SUPERIOR | BODY  Superior Defense or Body and Mind\n"
                + "  5E FOCUS ACROBATIC <direction>  Cross a vertical or water-surface exit\n"
                + "  5E EVASION           Show Rogue/Monk Evasion eligibility\n"
                + "  5E REST SHORT|LONG    Begin a timed rest\n"
                + "  5E REST STATUS|RESUME|CANCEL  Manage a rest\n"
                + "  5E REST SHORT DICE <number>  Spend Hit Point Dice on completion\n"
                + "  5E REST LONG SWAP <old ID> <new ID> [more pairs]  Replace prepared spells during a long rest\n"
                + "  5E REST SHORT SWAP <old ID> <new ID>  Memorize Spell (Wizard level 5+)\n"
                + "Classes: Barbarian, Bard, Cleric, Druid, Fighter, Monk, Paladin, Ranger, Rogue, Sorcerer, Warlock, Wizard.");
            return false;
        }
        if(sub.equals("CLASS"))
        {
            if(commands.size() < 3)
            {
                mob.tell("Choose a class: BARBARIAN, BARD, CLERIC, DRUID, FIGHTER, MONK, PALADIN, RANGER, ROGUE, SORCERER, WARLOCK, or WIZARD.");
                return false;
            }
            final Record current = Crownfall5eCharacterData.load(mob);
            if(current.characterClass != null)
            {
                mob.tell("Your 5e class is already " + current.characterClass.name() + ". Class changes are not enabled.");
                return false;
            }
            final Crownfall5eCombat.CoreClass chosen = Crownfall5eCombat.coreClass(commands.get(2));
            if(chosen == null)
            {
                mob.tell("Unknown 5e class. Use 5E HELP to see the twelve core classes.");
                return false;
            }
            Crownfall5eCharacterData.save(mob, chosen, 0L);
            if(chosen==Crownfall5eCombat.CoreClass.DRUID) Crownfall5eDruid2024.learnDruidic(mob);
            mob.tell("Your Crownfall 5e class is now " + chosen.name() + ". You are level 1 with 0 5e XP.");
            mob.tell("Your class choice is saved with your character. This does not change your native CoffeeMud class or level.");
            return false;
        }
        if(sub.equals("PRIMAL"))
        {
            mob.tell(Crownfall5ePrimalChampion.status(mob));
            return false;
        }
        if(sub.equals("PRIMALSKILL"))
        {
            mob.tell(Crownfall5eBarbarian2024.chooseSkill(mob,String.join(" ",commands.subList(2,commands.size()))));
            return false;
        }
        if(sub.equals("INDOMITABLE"))
        {
            final String mode=commands.size()>2?commands.get(2).toUpperCase(java.util.Locale.ROOT):"";
            if(commands.size()>3 || !(mode.isEmpty() || mode.equals("ON") || mode.equals("OFF")))
                mob.tell("Use 5E INDOMITABLE [ON|OFF].");
            else mob.tell(Crownfall5eIndomitable.configure(mob,mode.isEmpty()?null:Boolean.valueOf(mode.equals("ON"))));
            return false;
        }
        if(sub.equals("SUPERIOR"))
        {
            mob.tell(Crownfall5eBardFeatures.status(mob));
            return false;
        }
        if(sub.equals("ARCHDRUID"))
        {
            mob.tell(Crownfall5eArchdruid.status(mob));
            return false;
        }
        if(sub.equals("SORCERER") || sub.equals("METAMAGIC"))
        {
            sorcererFeatures(mob,sub,commands);
            return false;
        }
        if(sub.equals("WILDSHAPE") || sub.equals("DRUID"))
        {
            druidFeatures(mob,sub,commands);
            return false;
        }
        if(sub.equals("SORCEROUS"))
        {
            mob.tell(Crownfall5eSorcerousRestoration.status(mob));
            return false;
        }
        if(sub.equals("MASTERY") || sub.equals("SIGNATURE"))
        {
            final Record wr=Crownfall5eCharacterData.load(mob);
            if(wr.characterClass!=Crownfall5eCombat.CoreClass.WIZARD)
            { mob.tell("Only Wizards can select Wizard capstone spells."); return false; }
            if(commands.size()!=4)
            { mob.tell("Usage: 5E "+sub+" <first ability ID> <second ability ID>"); return false; }
            if(mob.isInCombat() || Crownfall5eInitiative.enrolled(mob) || Crownfall5eRest.isResting(mob))
            { mob.tell("Choose Wizard capstones outside combat and rest."); return false; }
            final boolean ok=sub.equals("MASTERY")
                ? Crownfall5eWizardCapstones.setMastery(mob,wr.level,commands.get(2),commands.get(3))
                : Crownfall5eWizardCapstones.setSignatures(mob,wr.level,commands.get(2),commands.get(3));
            mob.tell(ok ? (sub.equals("MASTERY") ? "Spell Mastery choices saved." : "Signature Spell choices saved.")
                : sub.equals("MASTERY") ? "Choose one level-1 and one level-2 action spell from your book at Wizard level 18. Use a long rest to replace an active mastery."
                    : "Choose two distinct level-3 book spells when you reach Wizard level 20. Signature choices are fixed.");
            return false;
        }
        if(sub.equals("WIZARD"))
        {
            final Record wr=requireCharacter(mob);
            if(wr.characterClass==null) return false;
            if(wr.characterClass!=Crownfall5eCombat.CoreClass.WIZARD)
            { mob.tell("This feature requires a Wizard."); return false; }
            final String action=commands.size()>2?commands.get(2).toUpperCase(java.util.Locale.ROOT):"FEATURES";
            if(action.equals("FEATURES") || action.equals("STATUS"))
            {
                mob.tell(Crownfall5eWizard2024.status(mob,wr.level));
                mob.tell(Crownfall5eWizardCapstones.status(mob,wr.level));
                mob.tell(Crownfall5eWizardTranscription.status(mob));
            }
            else if(commands.size()==4 && (action.equals("SKILL") || action.equals("SCHOLAR")))
                mob.tell(Crownfall5eWizard2024.chooseSkill(mob,commands.get(3),action.equals("SCHOLAR")));
            else if(action.equals("COPY") && commands.size()>4)
                mob.tell(Crownfall5eWizardTranscription.start(mob,commands.get(3),String.join(" ",commands.subList(4,commands.size()))));
            else if(action.equals("CANCEL") && commands.size()==3)
                Crownfall5eWizardTranscription.cancel(mob);
            else mob.tell("Use 5E WIZARD FEATURES | SKILL <skill> | SCHOLAR <skill> | COPY <spell ID> <scroll> | CANCEL.");
            return false;
        }
        if(sub.equals("DIVINE"))
        {
            intervention(mob,commands);
            return false;
        }
        if(sub.equals("BARD") || sub.equals("CLERIC"))
        {
            bardCleric(mob,sub,commands);
            return false;
        }
        if(sub.equals("PALADIN") || sub.equals("RANGER") || sub.equals("MARK"))
        {
            classFeatures(mob,sub,commands);
            return false;
        }
        if(sub.equals("CLEANSE"))
        {
            restoringTouch(mob,commands);
            return false;
        }
        if(sub.equals("ASI"))
        {
            spendAbilityImprovement(mob, commands);
            return false;
        }
        if(sub.equals("FEATURES"))
        {
            showFeatures(mob);
            return false;
        }
        if(sub.equals("STAND"))
        {
            mob.tell(commands.size()==2?Crownfall5eMobTopple2024.stand(mob):"Usage: 5E STAND");
            return false;
        }
        if(sub.equals("WEAPONMASTERY"))
        {
            if(commands.size()==2) mob.tell(Crownfall5eMobMastery2024.status(mob));
            else if(commands.size()==4 && commands.get(2).equalsIgnoreCase("LEARN"))
                mob.tell(Crownfall5eMobMastery2024.learn(mob,commands.get(3)));
            else if(commands.size()==4 && commands.get(2).equalsIgnoreCase("TACTICAL"))
                mob.tell(Crownfall5eMobMastery2024.tactical(mob,commands.get(3)));
            else if(commands.size()==5 && commands.get(2).equalsIgnoreCase("SWAP"))
                mob.tell(Crownfall5eMobMastery2024.swap(mob,commands.get(3),commands.get(4)));
            else mob.tell("Usage: 5E WEAPONMASTERY [LEARN weapon|SWAP old new|TACTICAL PUSH/SAP/SLOW/OFF]. Quote names containing spaces.");
            return false;
        }
        if(sub.equals("2024"))
        {
            if(commands.size()>2 && commands.get(2).equalsIgnoreCase("RESOURCES"))
                showResources2024(mob);
            else
                mob.tell("Usage: 5E 2024 RESOURCES");
            return false;
        }
        if(sub.equals("RESOURCES"))
        {
            showResources(mob);
            return false;
        }
        if(sub.equals("SAVE"))
        {
            rollSavingThrow(mob,commands);
            return false;
        }
        if(sub.equals("CHECK"))
        {
            rollAbilityCheck(mob,commands);
            return false;
        }
        if(sub.equals("SPELLS"))
        {
            showSpellSlots(mob);
            return false;
        }
        if(sub.equals("SLOT"))
        {
            spendSpellSlot(mob,commands);
            return false;
        }
        if(sub.equals("WARLOCK") || sub.equals("INVOCATION") || (sub.equals("PACT") && commands.size()>2))
        {
            useWarlock(mob,sub,commands);
            return false;
        }
        if(sub.equals("PACT"))
        {
            showPactSlots(mob);
            return false;
        }
        if(sub.equals("ARCANUM"))
        {
            useMysticArcanum(mob,commands);
            return false;
        }
        if(sub.equals("CAST"))
        {
            castSpell(mob,commands,false);
            return false;
        }
        if(sub.equals("INITIATIVE"))
        {
            if(commands.size()==2) mob.tell(Crownfall5eInitiative.status(mob));
            else if(commands.size()==3 && commands.get(2).equalsIgnoreCase("LEAVE"))
            {
                if(mob.isInCombat()) mob.tell("Exit native combat before leaving initiative.");
                else mob.tell(Crownfall5eInitiative.leave(mob)?"You left initiative.":"You are not in Crownfall initiative.");
            }
            else
            {
                final Record record=requireCharacter(mob);
                if(record.characterClass==null) return false;
                final String opponent=String.join(" ",commands.subList(2,commands.size()));
                mob.tell(Crownfall5eInitiative.enter(mob,mob.location()==null?null:mob.location().fetchInhabitant(opponent)));
            }
            return false;
        }
        if(sub.equals("ENDTURN") || (sub.equals("END") && commands.size()==3 && commands.get(2).equalsIgnoreCase("TURN")))
        {
            mob.tell(Crownfall5eInitiative.endTurn(mob));
            return false;
        }
        if(sub.equals("ACTIONS"))
        {
            mob.tell(Crownfall5eInitiative.economy(mob));
            return false;
        }
        if(sub.equals("CONDITIONS"))
        {
            mob.tell(Crownfall5eConditions.status(mob));
            return false;
        }
        if(sub.equals("STABILIZE"))
        {
            final String target=String.join(" ",commands.subList(2,commands.size()));
            final String result=Crownfall5eConditions.firstAid(mob,
                target.isEmpty() || mob.location()==null?null:mob.location().fetchInhabitant(target));
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("DODGE"))
        {
            final String result=Crownfall5eInitiative.dodge(mob);
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("MOVE"))
        {
            if(commands.size()==2) mob.tell(Crownfall5eMovement.status(mob));
            else
            {
                final String direction=commands.get(2);
                final int steps=commands.size()==4?CMath.s_int(commands.get(3)):1;
                if(commands.size()>4 || steps<1 || (!direction.equalsIgnoreCase("ADVANCE") && !direction.equalsIgnoreCase("RETREAT")))
                    mob.tell("Use 5E MOVE ADVANCE or RETREAT, followed by an optional positive number of five-foot steps.");
                else
                {
                    final String result=Crownfall5eMovement.changeRange(mob,direction.equalsIgnoreCase("RETREAT"),steps);
                    if(result!=null) mob.tell(result);
                }
            }
            return false;
        }
        if(sub.equals("DASH") || sub.equals("DISENGAGE"))
        {
            final String result=Crownfall5eMovement.action(mob,sub.equals("DASH"),false);
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("OPPORTUNITY"))
        {
            if(commands.size()==2)
                mob.tell(Crownfall5eInitiative.opportunityMode(mob,null));
            else if(commands.size()==3 && (commands.get(2).equalsIgnoreCase("ON") || commands.get(2).equalsIgnoreCase("OFF")))
                mob.tell(Crownfall5eInitiative.opportunityMode(mob,Boolean.valueOf(commands.get(2).equalsIgnoreCase("ON"))));
            else mob.tell("Use 5E OPPORTUNITY [ON|OFF].");
            return false;
        }
        if(sub.equals("CONCENTRATION"))
        {
            if(commands.size()==2) mob.tell(Crownfall5eConcentration.status(mob));
            else if(commands.size()==3 && commands.get(2).equalsIgnoreCase("END"))
                mob.tell(Crownfall5eConcentration.end(mob) ? "You ended your concentration." : "You are not concentrating.");
            else mob.tell("Usage: 5E CONCENTRATION [END]");
            return false;
        }
        if(sub.equals("RITUAL"))
        {
            if(commands.size()==2 || (commands.size()==3 && commands.get(2).equalsIgnoreCase("STATUS")))
                mob.tell(Crownfall5eConcentration.status(mob));
            else if(commands.size()==3 && commands.get(2).equalsIgnoreCase("CANCEL"))
            {
                if(Crownfall5eConcentration.isCastingRitual(mob)) Crownfall5eConcentration.interruptRitual(mob);
                else mob.tell("You have no ritual in progress.");
            }
            else
                mob.tell(Crownfall5eConcentration.startRitual(mob,commands.get(2),commands.subList(3,commands.size())));
            return false;
        }
        if(sub.equals("SPELL"))
        {
            if(commands.size()>2 && commands.get(2).equalsIgnoreCase("STATS")) showSpellStats(mob);
            else if(commands.size()>2 && commands.get(2).equalsIgnoreCase("LIST")) showSpellList(mob);
            else if(commands.size()==4 && commands.get(2).equalsIgnoreCase("INFO"))
            {
                final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(commands.get(3));
                mob.tell(spell==null ? "That ability is outside the mapped catalog. Use 5E SPELL LIST."
                    : Crownfall5eSpellCatalog.info(spell));
            }
            else mob.tell("Usage: 5E SPELL STATS, 5E SPELL LIST, or 5E SPELL INFO <ability ID>");
            return false;
        }
        if(sub.equals("SPELLBOOK"))
        {
            showSpellbook(mob);
            return false;
        }
        if(sub.equals("LEARN"))
        {
            learnSpell(mob,commands);
            return false;
        }
        if(sub.equals("KNOWN"))
        {
            showKnownSpells(mob);
            return false;
        }
        if(sub.equals("REPLACE"))
        {
            replaceKnownSpell(mob,commands);
            return false;
        }
        if(sub.equals("PREPARE"))
        {
            prepareSpell(mob,commands);
            return false;
        }
        if(sub.equals("UNPREPARE"))
        {
            unprepareSpell(mob,commands);
            return false;
        }
        if(sub.equals("PREPARED"))
        {
            showPreparedSpells(mob);
            return false;
        }
        if(sub.equals("SPEND"))
        {
            spendResource(mob,commands);
            return false;
        }
        if(sub.equals("SPELLTHIEF"))
        {
            if(commands.size()>3 && commands.get(2).equalsIgnoreCase("COUNTER")
                && Crownfall5eArcaneTrickster2024.level(mob)>=17)
            {
                final String name=String.join(" ",commands.subList(3,commands.size()));
                mob.tell(Crownfall5eAbjurer2024.declare(mob,classTarget(mob,name),true,name.equalsIgnoreCase("OFF")));
            }
            else if(commands.size()>3) mob.tell("Use 5E SPELLTHIEF [ON|OFF|STATUS|COUNTER <caster|OFF>].");
            else mob.tell(Crownfall5eSpellThief.command(mob,commands.size()==3?commands.get(2):""));
            return false;
        }
        if(sub.equals("MAGEHAND"))
        {
            final String result=Crownfall5eArcaneTrickster2024.control(mob,commands.subList(2,commands.size()));
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("ASSASSIN"))
        {
            final String result=Crownfall5eAssassin2024.command(mob,commands.subList(2,commands.size()));
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("THIEF"))
        {
            final String result=Crownfall5eThief2024.command(mob,commands.subList(2,commands.size()));
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("MERCY"))
        {
            final String result=Crownfall5eMercy2024.command(mob,commands.subList(2,commands.size()));
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("ELEMENTS"))
        {
            final String result=Crownfall5eElements2024.command(mob,commands.subList(2,commands.size()));
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("SHADOW"))
        {
            final String result=Crownfall5eShadowMonk2024.command(mob,commands.subList(2,commands.size()));
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("OPENHAND"))
        {
            final String result=Crownfall5eOpenHand2024.command(mob,commands.subList(2,commands.size()));
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("PSI"))
        {
            usePsi(mob,commands);
            return false;
        }
        if(sub.equals("KNIGHT"))
        {
            useKnight(mob,commands);
            return false;
        }
        if(sub.equals("CHAMPION"))
        {
            useChampion(mob,commands);
            return false;
        }
        if(sub.equals("ZEALOT"))
        {
            useZealot(mob,commands);
            return false;
        }
        if(sub.equals("WORLDTREE") || sub.equals("WORLD_TREE"))
        {
            useWorldTree(mob,commands);
            return false;
        }
        if(sub.equals("WILDHEART") || sub.equals("WILD_HEART"))
        {
            final String option=commands.size()>2?commands.get(2).toUpperCase(java.util.Locale.ROOT):"";
            final String text=String.join(" ",commands.subList(Math.min(3,commands.size()),commands.size()));
            final String result;
            if(option.isEmpty()) result=Crownfall5eWildHeart2024.status(mob);
            else if(option.equals("RAGE")) result=Crownfall5eWildHeart2024.rage(mob,commands.subList(3,commands.size()));
            else if(option.equals("ASPECT")) result=Crownfall5eWildHeart2024.selectAspect(mob,text);
            else if(option.equals("EAGLE") && text.isEmpty()) result=Crownfall5eWildHeart2024.eagle(mob);
            else if(option.equals("RAM") && (text.equalsIgnoreCase("ON") || text.equalsIgnoreCase("OFF")))
                result=Crownfall5eWildHeart2024.ramMode(mob,text.equalsIgnoreCase("ON"));
            else if(option.equals("SENSE") && text.isEmpty()) result=Crownfall5eWildRitual.sense(mob);
            else result="Use 5E WILDHEART [RAGE <animal> [power]|ASPECT <animal|OFF>|EAGLE|RAM <ON|OFF>|SENSE].";
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("BERSERKER"))
        {
            final String result;
            final String verb=commands.size()>2?commands.get(2):"";
            if(verb.equalsIgnoreCase("PRESENCE"))
                result=Crownfall5eBerserker2024.presence(mob,String.join(" ",commands.subList(3,commands.size())));
            else if(verb.equalsIgnoreCase("RETALIATE") && commands.size()==4
                && (commands.get(3).equalsIgnoreCase("ON") || commands.get(3).equalsIgnoreCase("OFF")))
                result=Crownfall5eBerserker2024.counter(mob,commands.get(3).equalsIgnoreCase("ON"));
            else if(verb.isEmpty()) result=Crownfall5eBerserker2024.status(mob);
            else result="Use 5E BERSERKER [RETALIATE <ON|OFF>|PRESENCE <creatures separated by +|RESTORE>].";
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("RAGE"))
        {
            final String option=commands.size()>2?commands.get(2).toUpperCase(java.util.Locale.ROOT):"";
            if(option.equals("STATUS"))
            {
                mob.tell(Crownfall5eActiveFeatures.isRaging(mob)?"Your Rage is active.":"You are not currently raging.");
                return false;
            }
            if(option.equals("POUNCE"))
            {
                final String direction=commands.size()>3?commands.get(3):"";
                final int steps=commands.size()==5?CMath.s_int(commands.get(4)):0;
                if(steps<1 || !(direction.equalsIgnoreCase("ADVANCE") || direction.equalsIgnoreCase("RETREAT")))
                    mob.tell("Use 5E RAGE POUNCE <ADVANCE|RETREAT> <steps>.");
                else mob.tell(Crownfall5eMovement.pounce(mob,direction.equalsIgnoreCase("RETREAT"),steps));
                return false;
            }
            if(option.equals("RECOVERY"))
            {
                final String mode=commands.size()>3?commands.get(3).toUpperCase(java.util.Locale.ROOT):"";
                if(commands.size()>4 || !(mode.isEmpty() || mode.equals("ON") || mode.equals("OFF")))
                    mob.tell("Use 5E RAGE RECOVERY [ON|OFF].");
                else mob.tell(Crownfall5eBarbarian2024.recovery(mob,mode.isEmpty()?null:Boolean.valueOf(mode.equals("ON"))));
                return false;
            }
            final String result=option.equals("OFF") ? Crownfall5eActiveFeatures.endRage(mob)
                : option.equals("EXTEND") ? Crownfall5eActiveFeatures.extendRage(mob)
                : option.isEmpty() ? Crownfall5eActiveFeatures.activateRage(mob) : "Usage: 5E RAGE [OFF|EXTEND]";
            mob.tell(result);
            return false;
        }
        if(sub.equals("BRUTAL"))
        {
            mob.tell(Crownfall5eRecklessAttack.brutal(mob,commands.subList(2,commands.size())));
            return false;
        }
        if(sub.equals("RECKLESS"))
        {
            final String result=(commands.size()>2 && commands.get(2).equalsIgnoreCase("OFF"))
                ? Crownfall5eRecklessAttack.cancel(mob) : Crownfall5eRecklessAttack.ready(mob);
            mob.tell(result);
            return false;
        }
        if(sub.equals("SMITE"))
        {
            if(commands.size()>2 && commands.get(2).equalsIgnoreCase("OFF"))
                mob.tell(Crownfall5eDivineSmite.cancel(mob));
            else if(commands.size()==3 && commands.get(2).equalsIgnoreCase("FREE"))
                mob.tell(Crownfall5eDivineSmite.ready(mob,0));
            else if(commands.size()!=3)
                mob.tell("Use 5E SMITE <FREE|slot level|OFF>.");
            else
            {
                try { mob.tell(Crownfall5eDivineSmite.ready(mob,Integer.parseInt(commands.get(2)))); }
                catch(final NumberFormatException e) { mob.tell("Specify a spell slot level from 1 to 5."); }
            }
            return false;
        }
        if(sub.equals("INSPIRE"))
        {
            if(commands.size()<3)
            {
                mob.tell("Usage: 5E INSPIRE <target name>");
                return false;
            }
            final StringBuilder targetName=new StringBuilder();
            for(int i=2;i<commands.size();i++)
            {
                if(targetName.length()>0) targetName.append(' ');
                targetName.append(commands.get(i));
            }
            final MOB target=(mob.location()==null)?null:mob.location().fetchInhabitant(targetName.toString());
            if(target==null)
                mob.tell("You do not see that target here. Bardic Inspiration uses same-room range as a 60-foot approximation.");
            else
            {
                final String outcome=Crownfall5eActiveFeatures.grantBardicInspiration(mob,target);
                if(outcome!=null) mob.tell(outcome);
            }
            return false;
        }
        if(sub.equals("ACTIONSURGE") || sub.equals("ACTION"))
        {
            final Record r=requireCharacter(mob);
            if(r.characterClass==null) return false;
            if(Crownfall5eInitiative.enrolled(mob))
            {
                if(r.characterClass!=Crownfall5eCombat.CoreClass.FIGHTER || r.level<2)
                { mob.tell("Action Surge requires Fighter level 2."); return false; }
                try(final Use surge=Crownfall5eInitiative.reserve(mob,Cost.SURGE,true))
                {
                    if(surge==null) return false;
                    if(!Crownfall5eFighterFeatures.spendActionSurge(mob))
                    { mob.tell("You have no Action Surge use remaining."); return false; }
                    surge.spend();
                    mob.tell("Action Surge grants an extra action this turn. Use it for a non-Magic action.");
                }
                return false;
            }
            final MOB target=mob.getVictim();
            if(!Crownfall5eFighterFeatures.eligibleForActionSurge(r.characterClass.name(),r.level,
                    (target!=null)&&mob.isInCombat()))
            {
                mob.tell(Crownfall5eFighterFeatures.status(mob));
                mob.tell("The current Action Surge adapter requires you to be in combat with a visible target; it grants one immediate extra weapon attack.");
                return false;
            }
            if(!mob.mayPhysicallyAttack(target))
            {
                mob.tell("You cannot physically attack your current target right now.");
                return false;
            }
            if(!Crownfall5eFeatureData.load(mob,"FIGHTER",r.level,
                    mob.charStats().getStat(CharStats.STAT_CHARISMA)).stream().anyMatch(e -> e.name.equalsIgnoreCase("Action Surge") && e.current>0))
            {
                mob.tell("You have no Action Surge use remaining.");
                return false;
            }
            final com.planet_ink.coffee_mud.Libraries.interfaces.CombatLibrary combat=CMLib.combat();
            final boolean sent=combat instanceof com.planet_ink.coffee_mud.Libraries.MUDFight
                && ((com.planet_ink.coffee_mud.Libraries.MUDFight)combat).attemptAttackAction(mob,target,mob.fetchWieldedItem());
            if(!sent)
            {
                mob.tell("The extra attack could not be started; your Action Surge use was not spent.");
                return false;
            }
            if(!Crownfall5eFighterFeatures.spendActionSurge(mob))
                mob.tell("The extra attack was sent, but its resource ledger could not be updated. Please report this to an administrator.");
            else
            {
                Crownfall5eEldritchKnight2024.nativeSurge(mob);
                mob.tell("You use Action Surge to make an additional weapon attack. "+Crownfall5eFighterFeatures.status(mob));
            }
            return false;
        }
        if(sub.equals("MANEUVER"))
        {
            useManeuver(mob,commands);
            return false;
        }
        if(sub.equals("SECONDWIND"))
        {
            int shift=0;
            if(commands.size()!=2){
                if(commands.size()!=4||!commands.get(2).equalsIgnoreCase("SHIFT")){mob.tell("Usage: 5E SECONDWIND [SHIFT signed-steps]");return false;}
                try{shift=Integer.parseInt(commands.get(3));}catch(NumberFormatException ex){mob.tell("Use signed range steps, each five feet.");return false;}
                if(shift==0){mob.tell("Choose a nonzero shift.");return false;}
            }
            final int healed=Crownfall5eActiveFeatures.useSecondWind(mob,shift);
            if(healed==-6) return false;
            if(healed==-4){mob.tell("Tactical Shift is unavailable at that distance or in this encounter.");return false;}
            if(healed==-5){mob.tell("You use Second Wind at full HP.");return false;}
            if(healed==-2) mob.tell("You have already used your bonus action this round.");
            else if(healed==-3) mob.tell("You cannot act right now.");
            else if(healed<0) mob.tell("Second Wind is available only to Fighters.");
            else if(healed==0) mob.tell("You have no Second Wind use remaining, or you are already at full HP.");
            else mob.tell("You use Second Wind and recover "+healed+" HP.");
            return false;
        }
        if(sub.equals("SNEAKATTACK"))
        {
            final Record r=requireCharacter(mob);
            if(r.characterClass==null) return false;
            if(r.characterClass!=Crownfall5eCombat.CoreClass.ROGUE)
                mob.tell("Sneak Attack is available only to Rogues.");
            else
                mob.tell("Your Sneak Attack is "+Crownfall5eActiveFeatures.sneakAttackDice(r.level)+"d6. It applies once per turn when you hit with a finesse or ranged weapon and have advantage, or have an adjacent ally engaging the target and no disadvantage. A critical hit doubles the remaining Sneak Attack dice.");
            return false;
        }
        if(sub.equals("CUNNING"))
        {
            if(commands.size()>=3)
            {
                final String option=commands.get(2);
                String result=null;
                if(option.equalsIgnoreCase("STRIKE"))
                    result=Crownfall5eRogue2024.ready(mob,commands.subList(3,commands.size()));
                else if(option.equalsIgnoreCase("AIM") && commands.size()==3)
                    result=Crownfall5eRogue2024.steadyAim(mob);
                else if(option.equalsIgnoreCase("HIDE") && commands.size()==3)
                    result=Crownfall5eRogueFeatures.cunningHide(mob);
                else
                    result="";
                if(result==null || !result.isEmpty())
                {
                    if(result!=null) mob.tell(result);
                    return false;
                }
            }
            if(commands.size()==3 && Crownfall5eInitiative.enrolled(mob)
            && (commands.get(2).equalsIgnoreCase("DASH") || commands.get(2).equalsIgnoreCase("DISENGAGE")))
            {
                if(!Crownfall5eRogueFeatures.isRogueAtLeast(mob,2))
                    mob.tell("Cunning Action requires Rogue level 2.");
                else
                {
                    final String result=Crownfall5eMovement.action(mob,commands.get(2).equalsIgnoreCase("DASH"),true);
                    if(result!=null) mob.tell(result);
                }
                return false;
            }
            if((commands.size()<4)||(!commands.get(2).equalsIgnoreCase("DASH")))
            {
                mob.tell("Use 5E CUNNING DASH, DISENGAGE, HIDE, AIM, or STRIKE. Outside initiative, use DASH <direction>.");
                return false;
            }
            final StringBuilder direction=new StringBuilder();
            for(int i=3;i<commands.size();i++)
            {
                if(direction.length()>0) direction.append(' ');
                direction.append(commands.get(i));
            }
            mob.tell(Crownfall5eRogueFeatures.cunningDash(mob,direction.toString(),metaFlags));
            return false;
        }
        if(sub.equals("STROKE"))
        {
            if(commands.size()<3 || commands.get(2).equalsIgnoreCase("STATUS"))
                mob.tell(Crownfall5eStrokeOfLuck.status(mob));
            else if(commands.get(2).equalsIgnoreCase("ATTACK"))
                mob.tell(Crownfall5eStrokeOfLuck.armAttack(mob));
            else if(commands.get(2).equalsIgnoreCase("SAVE"))
                mob.tell(Crownfall5eStrokeOfLuck.armSave(mob));
            else if(commands.get(2).equalsIgnoreCase("OFF"))
                mob.tell(Crownfall5eStrokeOfLuck.cancelAttack(mob));
            else
                mob.tell("Usage: 5E STROKE [ATTACK|SAVE|OFF|STATUS]. For a failed ability check, add STROKE to 5E CHECK.");
            return false;
        }
        if(sub.equals("UNCANNY"))
        {
            final Record r=requireCharacter(mob);
            if(r.characterClass==null) return false;
            if(r.characterClass!=Crownfall5eCombat.CoreClass.ROGUE)
                mob.tell("Uncanny Dodge is available only to Rogues.");
            else if(r.level<5)
                mob.tell("Uncanny Dodge unlocks at Rogue level 5. Your current level is "+r.level+".");
            else
                mob.tell("Uncanny Dodge halves a visible attacker's attack damage using your reaction. In initiative, it refreshes at the start of your next turn.");
            return false;
        }
        if(sub.equals("EMPTYBODY") || sub.equals("STILLNESS"))
        {
            mob.tell(sub.equals("EMPTYBODY") ? "Use 5E FOCUS SUPERIOR for Superior Defense."
                : "Self-Restoration automatically ends one supported condition at the end of a level-10 Monk's turn.");
            return false;
        }
        if(sub.equals("DEFLECT"))
        {
            if((commands.size()>2)&&(commands.get(2).equalsIgnoreCase("OFF")))
            {
                Crownfall5eMonkDefense.cancelDeflectMissiles(mob);
                mob.tell("You lower your guard and stop readying Deflect Attacks.");
            }
            else if(commands.size()>=4 && commands.get(2).equalsIgnoreCase("REDIRECT"))
                mob.tell(Crownfall5eMonkDefense.armDeflect(mob,String.join(" ",commands.subList(3,commands.size()))));
            else if(commands.size()==2)
                mob.tell(Crownfall5eMonkDefense.armDeflectMissiles(mob));
            else mob.tell("Use 5E DEFLECT [OFF|REDIRECT <target|ATTACKER>].");
            return false;
        }
        if(sub.equals("EVASION"))
        {
            final Record r=requireCharacter(mob);
            if(r.characterClass==null) return false;
            if(Crownfall5eMonkDefense.hasEvasion(mob))
                mob.tell("You have Evasion. When an effect allows a Dexterity saving throw for half damage, you take no damage on a success and half damage on a failure. Evasion requires that you can act.");
            else if((r.characterClass==Crownfall5eCombat.CoreClass.MONK)||(r.characterClass==Crownfall5eCombat.CoreClass.ROGUE))
                mob.tell("Evasion unlocks at level 7. Your current level is "+r.level+".");
            else
                mob.tell("Evasion is a Monk or Rogue feature.");
            return false;
        }
        if(sub.equals("FOCUS") || sub.equals("KI"))
        {
            final java.util.List<String> args=commands.subList(2,commands.size());
            final String advanced=args.isEmpty()?null:Crownfall5eMonk2024.command(mob,args);
            final String result=advanced!=null?advanced:Crownfall5eMonkFocus2024.command(mob,args,sub.equals("KI"),metaFlags);
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("LAYONHANDS"))
        {
            if(commands.size()<3) { mob.tell("Usage: 5E LAYONHANDS <HP> OR 5E LAYONHANDS <target name> <HP>"); return false; }
            final MOB target;
            final String amountText;
            if(commands.size()==3)
            {
                target=mob;
                amountText=commands.get(2);
            }
            else
            {
                final StringBuilder targetName=new StringBuilder();
                for(int i=2;i<commands.size()-1;i++)
                {
                    if(targetName.length()>0) targetName.append(' ');
                    targetName.append(commands.get(i));
                }
                target=(mob.location()==null)?null:mob.location().fetchInhabitant(targetName.toString());
                amountText=commands.get(commands.size()-1);
                if(target==null) { mob.tell("You do not see that target here. Lay on Hands requires touch range in the same room."); return false; }
            }
            int amount;
            try { amount=Integer.parseInt(amountText); }
            catch(final NumberFormatException e) { mob.tell("Enter a whole-number amount of HP to restore."); return false; }
            final int healed=Crownfall5eActiveFeatures.useLayOnHands(mob,target,amount);
            if(healed==-6) return false;
            if(healed==-1) mob.tell("Lay on Hands is available only to Paladins.");
            else if(healed==-2) mob.tell("The amount must be greater than zero.");
            else if(healed==-3) mob.tell("You cannot spend more Lay on Hands points than the target's missing HP.");
            else if(healed==-4) mob.tell("Lay on Hands requires a target in your room.");
            else if(healed==-5) mob.tell("That target is already at full HP.");
            else if(healed==0) mob.tell("You do not have enough Lay on Hands points remaining.");
            else
            {
                mob.tell("You restore "+healed+" HP to "+(target==mob?"yourself":target.name())+" with Lay on Hands.");
                if(target!=mob) target.tell(mob.name()+" restores "+healed+" HP to you with Lay on Hands.");
            }
            return false;
        }
        if(sub.equals("REST"))
        {
            restoreResources(mob,commands);
            return false;
        }
        if(sub.equals("AWARD"))
        {
            if(!CMSecurity.isASysOp(mob))
            {
                mob.tell("Only a SysOp can award Crownfall 5e XP.");
                return false;
            }
            if(commands.size() < 3)
            {
                mob.tell("Usage: 5E AWARD <positive amount>");
                return false;
            }
            final long amount;
            try
            {
                amount = Long.parseLong(commands.get(2));
            }
            catch(final NumberFormatException e)
            {
                mob.tell("XP amount must be a whole number.");
                return false;
            }
            if(amount <= 0L)
            {
                mob.tell("XP award must be greater than zero.");
                return false;
            }
            try
            {
                final Record before = Crownfall5eCharacterData.load(mob);
                final int gained = Crownfall5eCharacterData.awardExperience(mob, amount);
                final Record updated = Crownfall5eCharacterData.load(mob);
                int hpGain=0;
                if(gained>0)
                {
                    hpGain=applyLevelUpHitPoints(mob, updated);
                    final int asiGain=Crownfall5eCharacterData.addPendingAbilityImprovements(mob,before.level,updated.level);
                    mob.tell("You gained " + gained + " Crownfall 5e level(s). Your maximum and current HP increased by " + hpGain + ".");
                    if(asiGain>0)
                        mob.tell("You have " + Crownfall5eCharacterData.load(mob).pendingAbilityImprovements + " unspent ability improvement(s). Use 5E ASI to spend one.");
                }
                mob.tell("Awarded " + amount + " Crownfall 5e XP. Total: " + updated.experience + ". Level: " + updated.level + ".");
            }
            catch(final IllegalStateException e)
            {
                mob.tell("Choose your 5e class first with: 5E CLASS <class>");
            }
            return false;
        }
        if(sub.equals("STYLE"))
        {
            final Record record=Crownfall5eCharacterData.load(mob);
            if(record.characterClass==null)
            {
                mob.tell("Choose your 5e class first with 5E CLASS <class>.");
                return false;
            }
            final String subclass=Crownfall5eSubclasses.selected(mob);
            if(commands.size()<3)
            {
                mob.tell(Crownfall5eFightingStyles.summary(mob,record.characterClass.name(),record.level,subclass));
                return false;
            }
            int slot=1;
            String style=commands.get(2);
            if(style.equalsIgnoreCase("REPLACE"))
            {
                if(record.characterClass==Crownfall5eCombat.CoreClass.FIGHTER && commands.size()>3
                && Crownfall5eFightingStyles.replaceFighterStyle(mob,record.level,String.join(" ",commands.subList(3,commands.size()))))
                    mob.tell("Fighting Style replaced.");
                else mob.tell("Choose an available replacement after gaining a Fighter level, outside combat.");
                return false;
            }
            if(style.equalsIgnoreCase("EXTRA"))
            {
                if(commands.size()<4)
                {
                    mob.tell("Usage: 5E STYLE EXTRA <style>.");
                    return false;
                }
                slot=2;
                style=String.join(" ",commands.subList(3,commands.size()));
            }
            else style=String.join(" ",commands.subList(2,commands.size()));
            if(Crownfall5eFightingStyles.choose(mob,record.characterClass.name(),record.level,subclass,slot,style))
                mob.tell("Fighting Style selected: "+Crownfall5eFightingStyles.normalize(style)+".");
            else
                mob.tell("That Fighting Style choice is unavailable. Use 5E STYLE to see the supported feats.");
            return false;
        }
        if(sub.equals("CELESTIAL"))
        {
            useCelestial(mob,commands);
            return false;
        }
        if(sub.equals("GOO"))
        {
            useGreatOldOne(mob,commands);
            return false;
        }
        if(sub.equals("ARCHFEY"))
        {
            final String result=Crownfall5eArchfey2024.command(mob,commands.subList(2,commands.size()));
            if(result!=null) mob.tell(result);
            return false;
        }
        if(sub.equals("FIEND"))
        {
            useFiend(mob,commands);
            return false;
        }
        if(sub.equals("CLOCKWORK"))
        {
            useClockwork(mob,commands);
            return false;
        }
        if(sub.equals("ABERRANT"))
        {
            useAberrant(mob,commands);
            return false;
        }
        if(sub.equals("WILD"))
        {
            useWild(mob,commands);
            return false;
        }
        if(sub.equals("DRACONIC"))
        {
            useDraconic(mob,commands);
            return false;
        }
        if(sub.equals("ILLUSIONIST"))
        {
            useIllusionist(mob,commands);
            return false;
        }
        if(sub.equals("DIVINER"))
        {
            useDiviner(mob,commands);
            return false;
        }
        if(sub.equals("ABJURER"))
        {
            useAbjurer(mob,commands);
            return false;
        }
        if(sub.equals("EVOKER"))
        {
            if(commands.size()==2) mob.tell(Crownfall5eEvoker2024.status(mob));
            else if(commands.size()==4 && commands.get(2).equalsIgnoreCase("SAVANT"))
                mob.tell(Crownfall5eEvoker2024.savant(mob,commands.get(3)));
            else mob.tell("Use 5E EVOKER or 5E EVOKER SAVANT <spell ID>.");
            return false;
        }
        if(sub.equals("SUBCLASS"))
        {
            final Record record=Crownfall5eCharacterData.load(mob);
            if(record.characterClass==null)
            {
                mob.tell("Choose your 5e class first with 5E CLASS <class>.");
                return false;
            }
            if(commands.size()<3)
            {
                mob.tell(Crownfall5eSubclasses.summary(record.characterClass.name(),record.level,Crownfall5eSubclasses.selected(mob)));
                return false;
            }
            if(commands.get(2).equalsIgnoreCase("LIST"))
            {
                mob.tell(Crownfall5eSubclasses.summary(record.characterClass.name(),record.level,""));
                return false;
            }
            final StringBuilder requestedBuilder=new StringBuilder();
            for(int i=2;i<commands.size();i++)
            { if(i>2) requestedBuilder.append('_'); requestedBuilder.append(commands.get(i)); }
            final String requested=requestedBuilder.toString();
            if(!Crownfall5eSubclasses.supports(record.characterClass.name(),requested))
            {
                mob.tell("That subclass is not listed for your class. Use 5E SUBCLASS LIST.");
                return false;
            }
            if(record.level<Crownfall5eSubclasses.choiceLevel(record.characterClass.name()))
            {
                mob.tell(record.characterClass.name()+" subclass selection unlocks at level "+Crownfall5eSubclasses.choiceLevel(record.characterClass.name())+".");
                return false;
            }
            if(Crownfall5eSubclasses.choose(mob,record.characterClass.name(),record.level,requested))
            {
                if(Crownfall5eDraconic2024.level(mob)>0) mob.recoverMaxState();
                Crownfall5eAssassin2024.grantTools(mob);
                mob.tell(Crownfall5eSubclasses.summary(record.characterClass.name(),record.level,Crownfall5eSubclasses.selected(mob)));
            }
            else
                mob.tell("A subclass is already selected: "+Crownfall5eSubclasses.selected(mob)+". Subclass changes are not enabled.");
            return false;
        }
        if(sub.equals("XP"))
        {
            final Record record = Crownfall5eCharacterData.load(mob);
            if(record.characterClass == null)
                mob.tell("You have not chosen a Crownfall 5e class. Use: 5E CLASS <class>");
            else if(record.level >= 20)
                mob.tell("Crownfall 5e: " + record.characterClass.name() + ", level 20 (maximum), "
                    + record.experience + " XP.");
            else
                mob.tell("Crownfall 5e: " + record.characterClass.name() + ", level " + record.level
                    + ", " + record.experience + " XP. Next level at "
                    + Crownfall5eCombat.xpForLevel(record.level + 1) + " XP.");
            return false;
        }
        if(sub.equals("SHEET") || sub.equals("STATUS"))
        {
            showSheet(mob);
            return false;
        }
        mob.tell("Unknown 5e subcommand. Use 5E HELP.");
        return false;
    }


    private Record requireCharacter(final MOB mob)
    {
        final Record record=Crownfall5eCharacterData.load(mob);
        if(record.characterClass==null)
            mob.tell("Choose your 5e class first with 5E CLASS <class>.");
        return record;
    }

    private int charisma(final MOB mob)
    {
        return mob.charStats().getStat(CharStats.STAT_CHARISMA);
    }

    private void sorcererFeatures(final MOB mob, final String sub, final List<String> args)
    {
        final String cmd=args.size()>2?args.get(2).toUpperCase(java.util.Locale.ROOT):"STATUS";
        final String result;
        if(sub.equals("METAMAGIC"))
        {
            if(cmd.equals("STATUS")) result=Crownfall5eMetamagic.status(mob);
            else if(cmd.equals("LEARN") && args.size()==4) result=Crownfall5eMetamagic.choose(mob,args.get(3),null);
            else if(cmd.equals("REPLACE") && args.size()==5) result=Crownfall5eMetamagic.choose(mob,args.get(4),args.get(3));
            else result="Use 5E METAMAGIC [LEARN <option>|REPLACE <old> <new>].";
        }
        else if(cmd.equals("STATUS")) result=Crownfall5eSorcerer2024.status(mob);
        else if(cmd.equals("INNATE") && args.size()==3) result=Crownfall5eSorcerer2024.innate(mob);
        else if(cmd.equals("FONT") && args.size()==5 && (args.get(3).equalsIgnoreCase("CREATE") || args.get(3).equalsIgnoreCase("SPEND")))
            result=Crownfall5eSorcerer2024.font(mob,featureSlot(args.get(4)),args.get(3).equalsIgnoreCase("CREATE"));
        else result="Use 5E SORCERER [INNATE|FONT <CREATE|SPEND> <slot>].";
        if(result!=null) mob.tell(result);
    }

    private void druidFeatures(final MOB mob, final String sub, final List<String> args)
    {
        final String cmd=args.size()>2?args.get(2).toUpperCase(java.util.Locale.ROOT):"STATUS";
        final String result;
        if(sub.equals("WILDSHAPE"))
        {
            if(cmd.equals("STATUS")) result=Crownfall5eWildShape.status(mob);
            else if(cmd.equals("LEARN") && args.size()>3)
                result=Crownfall5eWildShape.learn(mob,String.join(" ",args.subList(3,args.size())));
            else if(cmd.equals("SWAP") && args.size()==5)
                result=Crownfall5eWildShape.queueSwap(mob,args.get(3),args.get(4));
            else result=Crownfall5eWildShape.transform(mob,String.join(" ",args.subList(2,args.size())));
        }
        else
        {
            switch(cmd)
            {
            case "STATUS": result=Crownfall5eWildShape.status(mob); break;
            case "ORDER":
                result=args.size()==4 || args.size()==5?Crownfall5eDruid2024.order(mob,args.get(3),args.size()==5?args.get(4):null)
                    :"Use 5E DRUID ORDER WARDEN or ORDER MAGICIAN <cantrip ID>.";
                break;
            case "RESURGENCE":
                result=args.size()==4?Crownfall5eDruid2024.resurgence(mob,featureSlot(args.get(3)),args.get(3).equalsIgnoreCase("SLOT"))
                    :"Use 5E DRUID RESURGENCE <slot level|SLOT>. SLOT exchanges a use for a first-level slot.";
                break;
            case "NATURE":
                result=args.size()==4?Crownfall5eDruid2024.natureMagician(mob,featureSlot(args.get(3))):"Use 5E DRUID NATURE <uses>.";
                break;
            case "COMPANION":
                result=args.size()==4?Crownfall5eDruid2024.companion(mob,args.get(3).equalsIgnoreCase("SHAPE")?0:featureSlot(args.get(3)))
                    :"Use 5E DRUID COMPANION <SHAPE|slot level>.";
                break;
            case "FURY":
                result=args.size()==4?Crownfall5eDruid2024.fury(mob,args.get(3)):"Use 5E DRUID FURY <POTENT|COLD|FIRE|LIGHTNING|THUNDER>.";
                break;
            default: result="Use 5E DRUID [ORDER|COMPANION|RESURGENCE|FURY|NATURE].";
            }
        }
        if(result!=null) mob.tell(result);
    }

    private void bardCleric(final MOB mob, final String cls, final List<String> args)
    {
        final String cmd=args.size()>2?args.get(2).toUpperCase(java.util.Locale.ROOT):"STATUS";
        final String result;
        if(cls.equals("BARD"))
        {
            switch(cmd)
            {
            case "STATUS": result=Crownfall5eBardFeatures.status(mob); break;
            case "FONT": result=args.size()==4?Crownfall5eBardFeatures.font(mob,featureSlot(args.get(3))):"Use 5E BARD FONT <slot>."; break;
            case "COUNTERCHARM":
                result=args.size()==4 && (args.get(3).equalsIgnoreCase("ON") || args.get(3).equalsIgnoreCase("OFF"))
                    ?Crownfall5eBardFeatures.countercharm(mob,args.get(3).equalsIgnoreCase("ON")):"Use 5E BARD COUNTERCHARM ON or OFF.";
                break;
            default: result="Use 5E BARD [FONT <slot>|COUNTERCHARM ON/OFF].";
            }
        }
        else
        {
            switch(cmd)
            {
            case "STATUS": result=Crownfall5eCleric2024.status(mob); break;
            case "ORDER":
                result=args.size()==4 || args.size()==5?Crownfall5eCleric2024.order(mob,args.get(3),args.size()==5?args.get(4):null)
                    :"Use 5E CLERIC ORDER PROTECTOR or ORDER THAUMATURGE <cantrip ID>.";
                break;
            case "SPARK":
                result=args.size()>4?Crownfall5eCleric2024.spark(mob,classTarget(mob,String.join(" ",args.subList(4,args.size()))),args.get(3))
                    :"Use 5E CLERIC SPARK <HEAL|RADIANT|NECROTIC> <target>.";
                break;
            case "STRIKES":
                result=args.size()==4?Crownfall5eCleric2024.chooseStrikes(mob,args.get(3))
                    :"Use 5E CLERIC STRIKES <POTENT|RADIANT|NECROTIC>.";
                break;
            case "TURN":
                result=Crownfall5eCleric2024.turnUndead(mob,args.size()==3?java.util.Collections.emptyList():
                    java.util.Arrays.asList(String.join(" ",args.subList(3,args.size())).split("\\+")));
                break;
            default: result="Use 5E CLERIC [ORDER|SPARK|TURN].";
            }
        }
        if(result!=null) mob.tell(result);
    }

    private void intervention(final MOB mob, final List<String> args)
    {
        if(args.size()==2 || args.get(2).equalsIgnoreCase("STATUS"))
        {
            mob.tell(Crownfall5eDivineIntervention.status(mob));
            return;
        }
        final boolean wish=args.get(2).equalsIgnoreCase("WISH");
        final int id=wish?3:2;
        if(args.size()<=id) { mob.tell("Use 5E DIVINE [WISH] <spell ID> [target]."); return; }
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(args.get(id));
        final Record record=Crownfall5eCharacterData.load(mob);
        final List<String> targets=new ArrayList<>(args.subList(id+1,args.size()));
        final String result=Crownfall5eDivineIntervention.cast(mob,spell,wish,()->{
            final Ability nativeSpell=CMClass.getAbility(spell.id);
            if(nativeSpell==null && !spell.id.equals(Crownfall5eCleric2024.FLAME) && !spell.id.equals(Crownfall5eDruid2024.WISP))
            {
                mob.tell("This catalog entry requires its own class casting feature.");
                return false;
            }
            return invokeMapped(mob,record,spell,nativeSpell,targets,spell.level,true);
        });
        if(result!=null) mob.tell(result);
    }

    private static MOB classTarget(final MOB mob, final String name)
    {
        if(name.equalsIgnoreCase("SELF")) return mob;
        return mob.location()==null?null:mob.location().fetchInhabitant(name);
    }

    private static int featureSlot(final String option)
    {
        if(option.equalsIgnoreCase("FREE")) return 0;
        try { return Math.max(-1,Integer.parseInt(option)); }
        catch(final NumberFormatException invalid) { return -1; }
    }

    private void restoringTouch(final MOB mob, final List<String> commands)
    {
        if(commands.size()!=4 && commands.size()!=5)
        {
            mob.tell("Use 5E CLEANSE <SELF|target> <conditions separated by +> [HP].");
            return;
        }
        final int heal;
        try { heal=commands.size()==5?Integer.parseInt(commands.get(4)):0; }
        catch(final NumberFormatException invalid) { mob.tell("Choose a whole-number healing amount."); return; }
        final String result=Crownfall5ePaladin2024.restorativeHands(mob,classTarget(mob,commands.get(2)),heal,
            java.util.Arrays.asList(commands.get(3).split("\\+")));
        if(result!=null) mob.tell(result);
    }

    private void classFeatures(final MOB mob, final String sub, final List<String> commands)
    {
        final String option=commands.size()>2?commands.get(2).toUpperCase(java.util.Locale.ROOT):"STATUS";
        final String result;
        switch(sub)
        {
        case "PALADIN":
            if(option.equals("STATUS")) result=Crownfall5ePaladin2024.status(mob);
            else if(option.equals("SENSE") && commands.size()==3) result=Crownfall5ePaladin2024.divineSense(mob);
            else if(option.equals("STEED") && commands.size()==4)
                result=Crownfall5ePaladin2024.findSteed(mob,featureSlot(commands.get(3)));
            else if(option.equals("ABJURE") && commands.size()>3)
                result=Crownfall5ePaladin2024.abjure(mob,java.util.Arrays.asList(String.join(" ",commands.subList(3,commands.size())).split("\\+")));
            else result="Use 5E PALADIN [SENSE|ABJURE <foes separated by +>|STEED <FREE|slot>].";
            break;
        case "RANGER":
            if(option.equals("STATUS")) result=Crownfall5eRanger2024.status(mob);
            else if(option.equals("TIRELESS") && commands.size()==3) result=Crownfall5eRanger2024.defensiveFeature(mob,false);
            else if(option.equals("VEIL") && commands.size()==3) result=Crownfall5eRanger2024.defensiveFeature(mob,true);
            else if(option.equals("PROFICIENCY") && commands.size()>3)
                result=Crownfall5eRanger2024.chooseProficiency(mob,String.join(" ",commands.subList(3,commands.size())));
            else if(option.equals("EXPERTISE") && commands.size()>3)
                result=Crownfall5eRanger2024.chooseExpertise(mob,String.join(" ",commands.subList(3,commands.size())));
            else if(option.equals("LANGUAGE") && commands.size()==4)
                result=Crownfall5eRanger2024.chooseLanguage(mob,commands.get(3));
            else if((option.equals("CLIMB") || option.equals("SWIM")) && commands.size()==4)
                result=Crownfall5eRanger2024.rove(mob,option.equals("SWIM"),commands.get(3));
            else result="Use 5E RANGER [TIRELESS|VEIL|EXPERTISE <skill>|LANGUAGE <ID>|CLIMB/SWIM <direction>].";
            break;
        default:
            if(commands.size()<4) result="Use 5E MARK <FREE|slot|MOVE> <target>.";
            else result=Crownfall5eRanger2024.castMark(mob,classTarget(mob,String.join(" ",commands.subList(3,commands.size()))),
                option.equals("MOVE")?0:featureSlot(option),option.equals("MOVE"));
            break;
        }
        if(result!=null) mob.tell(result);
    }

    private void showFeatures(final MOB mob)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        mob.tell("^H--- UNLOCKED 5E CLASS FEATURES ---^N");
        for(final Crownfall5eFeatures.Feature f:Crownfall5eFeatures.features(r.characterClass.name(),r.level))
            mob.tell(f.toString());
        if(r.characterClass==Crownfall5eCombat.CoreClass.MONK)
        {
            mob.tell("Use 5E FOCUS for available actions. The feature list shows progression, not implementation status.");
            return;
        }
        mob.tell("Implemented active actions: Barbarian Rage, Reckless Attack and Brutal Strike, Fighter Second Wind, Paladin Lay on Hands, Monk Flurry of Blows and Patient Defense. Other class/subclass features remain incomplete.");
    }

    private void showResources(final MOB mob)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        if(r.characterClass==Crownfall5eCombat.CoreClass.PALADIN) mob.tell(Crownfall5ePaladin2024.status(mob));
        if(r.characterClass==Crownfall5eCombat.CoreClass.RANGER) mob.tell(Crownfall5eRanger2024.status(mob));
        if(r.characterClass==Crownfall5eCombat.CoreClass.MONK)
        {
            mob.tell(Crownfall5eMonkFocus2024.status(mob,r.level));
            return;
        }
        final List<Entry> entries=Crownfall5eFeatureData.load(mob,r.characterClass.name(),r.level,charisma(mob));
        if(entries.size()==0)
        {
            mob.tell("No tracked class resource pools are available for your class at this level.");
            return;
        }
        mob.tell("^H--- 5E CLASS RESOURCES ---^N");
        for(final Entry e:entries)
            mob.tell(e.name+": "+e.current+"/"+e.maximum+" (recovers on "+(e.refresh==Crownfall5eFeatures.RestType.SHORT?"short or long":"long")+" rest)");
    }

    private void spendResource(final MOB mob, final List<String> commands)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        if(commands.size()<3)
        {
            mob.tell("Usage: 5E SPEND <resource name> [amount]");
            return;
        }
        if(r.characterClass==Crownfall5eCombat.CoreClass.MONK)
        {
            mob.tell("Use 5E FOCUS to spend Focus Points on Monk abilities.");
            return;
        }
        int amount=1;
        if(commands.size()>3)
        {
            try { amount=Integer.parseInt(commands.get(commands.size()-1)); }
            catch(final NumberFormatException e) { mob.tell("Amount must be a positive whole number."); return; }
        }
        if(amount<=0) { mob.tell("Amount must be positive."); return; }
        final int end=(commands.size()>3)?commands.size()-1:commands.size();
        final StringBuilder resource=new StringBuilder();
        for(int i=2;i<end;i++) { if(i>2) resource.append(' '); resource.append(commands.get(i)); }
        try
        {
            if(!Crownfall5eFeatureData.spend(mob,r.characterClass.name(),r.level,charisma(mob),resource.toString(),amount))
                mob.tell("Not enough "+resource+" remaining.");
            else
                mob.tell("Spent "+amount+" "+resource+". Use 5E RESOURCES to check your remaining pool.");
        }
        catch(final IllegalArgumentException e) { mob.tell(e.getMessage()); }
    }

    private void restoreResources(final MOB mob, final List<String> commands)
    {
        final String option=commands.size()>2?commands.get(2).toUpperCase(java.util.Locale.ROOT):"STATUS";
        if(option.equals("STATUS") || option.equals("CANCEL") || option.equals("RESUME"))
        {
            if(commands.size()<=3) mob.tell(Crownfall5eRest.control(mob,option));
            else mob.tell("Use 5E REST STATUS, CANCEL, or RESUME.");
            return;
        }
        final Crownfall5eFeatures.RestType type;
        try { type=Crownfall5eFeatures.RestType.valueOf(option); }
        catch(final IllegalArgumentException badType)
        { mob.tell("Use 5E REST SHORT [DICE n] or LONG, with optional SWAP pairs."); return; }
        final List<String> sections=java.util.Arrays.asList("DICE","SWAP","RECOVER","CANTRIP","MASTERY");
        final java.util.Map<String,List<String>> choices=new java.util.HashMap<>();
        final List<String> empty=java.util.Collections.emptyList();
        int index=3;
        while(index<commands.size())
        {
            final String section=commands.get(index++).toUpperCase(java.util.Locale.ROOT);
            if(!sections.contains(section) || choices.containsKey(section))
            { mob.tell("Choose each rest option at most once: DICE, SWAP, RECOVER, CANTRIP, MASTERY."); return; }
            final int from=index;
            while(index<commands.size() && !sections.contains(commands.get(index).toUpperCase(java.util.Locale.ROOT))) index++;
            if(from==index) { mob.tell("Supply choices after "+section+"."); return; }
            choices.put(section,commands.subList(from,index));
        }
        final List<String> diceChoice=choices.get("DICE");
        int dice=0;
        if(diceChoice!=null)
        {
            try
            {
                if(diceChoice.size()!=1) throw new NumberFormatException();
                dice=Integer.parseInt(diceChoice.get(0));
            }
            catch(final NumberFormatException badCount) { mob.tell("Choose one whole number of Hit Point Dice."); return; }
        }
        try
        {
            mob.tell(Crownfall5eRest.start(mob,type,dice,choices.getOrDefault("SWAP",empty),choices.getOrDefault("RECOVER",empty),
                choices.getOrDefault("CANTRIP",empty),choices.getOrDefault("MASTERY",empty)));
        }
        catch(final IllegalArgumentException | IllegalStateException invalid) { mob.tell(invalid.getMessage()); }
    }

    private void useManeuver(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eBattleMaster.status(mob)); return; }
        final String option=args.get(2).toUpperCase(java.util.Locale.ROOT);
        final String text=String.join(" ",args.subList(3,args.size()));
        final String result;
        switch(option)
        {
        case "LIST":
            result="Maneuvers: "+java.util.Arrays.toString(Crownfall5eBattleMaster.Maneuver.values())+". Use 5E MANEUVER LEARN <maneuver>."; break;
        case "LEARN":
            result=Crownfall5eBattleMaster.learn(mob,text); break;
        case "SWAP":
            final String[] pair=text.split("(?i) +FOR +",2);
            result=pair.length==2?Crownfall5eBattleMaster.swap(mob,pair[0],pair[1]):"Use 5E MANEUVER SWAP <old> FOR <new>."; break;
        case "OFF":
            result=Crownfall5eBattleMaster.cancelPrecision(mob); break;
        case "KNOW":
            result=Crownfall5eBattleMaster.knowEnemy(mob,classTarget(mob,text),text.equalsIgnoreCase("RESTORE")); break;
        case "STUDENT":
            result=args.size()==3?Crownfall5eBattleMaster.student(mob,"","")
                :args.size()==5?Crownfall5eBattleMaster.student(mob,args.get(3),args.get(4)):"Use 5E MANEUVER STUDENT <skill> <tool>."; break;
        case "DC":
            result=text.equalsIgnoreCase("STR") || text.equalsIgnoreCase("DEX")
                ?Crownfall5eBattleMaster.mode(mob,option,text.toUpperCase(java.util.Locale.ROOT)):"Use 5E MANEUVER DC <STR|DEX>."; break;
        case "RELENTLESS": case "WILLING":
            result=text.equalsIgnoreCase("ON") || text.equalsIgnoreCase("OFF")
                ?Crownfall5eBattleMaster.mode(mob,option,text.toUpperCase(java.util.Locale.ROOT)):"Choose ON or OFF."; break;
        case "DISARMING_ATTACK":
            result=Crownfall5eBattleMaster.prepare(mob,option,null,text); break;
        case "BAIT_AND_SWITCH":
            final boolean protectAlly=text.toUpperCase(java.util.Locale.ROOT).endsWith(" ALLY");
            final String name=protectAlly?text.substring(0,text.length()-5):text;
            result=Crownfall5eBattleMaster.prepare(mob,option,classTarget(mob,name),protectAlly?"ALLY":"SELF"); break;
        default:
            result=Crownfall5eBattleMaster.prepare(mob,option,text.isEmpty()?null:classTarget(mob,text),""); break;
        }
        if(result!=null) mob.tell(result);
    }

    private void usePsi(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5ePsiWarrior2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(java.util.Locale.ROOT);
        final String text=String.join(" ",args.subList(3,args.size()));
        final String setting=text.toUpperCase(java.util.Locale.ROOT);
        final String result;
        switch(option)
        {
        case "FIELD":
            result=Crownfall5ePsiWarrior2024.field(mob,classTarget(mob,text),setting.equals("OFF")); break;
        case "STRIKE":
            result=java.util.Arrays.asList("OFF","ON","PRONE","PUSH","PULL").contains(setting)
                ?Crownfall5ePsiWarrior2024.strikeMode(mob,setting):"Choose STRIKE <OFF|ON|PRONE|PUSH|PULL>."; break;
        case "LEAP":
            result=Crownfall5ePsiWarrior2024.leap(mob); break;
        case "BULWARK":
            result=Crownfall5ePsiWarrior2024.bulwark(mob,text); break;
        case "GUARD": case "WILLING":
            if(!setting.equals("ON") && !setting.equals("OFF")) result="Choose ON or OFF.";
            else result=option.equals("GUARD")?Crownfall5ePsiWarrior2024.guard(mob,setting.equals("ON"))
                :Crownfall5ePsiMotion.willing(mob,setting.equals("ON"));
            break;
        case "RECHARGE":
            result=Crownfall5ePsiWarrior2024.recharge(mob,setting); break;
        case "MOVE": case "TELEKINESIS":
            result=psiMotion(mob,args.subList(3,args.size()),option.equals("TELEKINESIS")); break;
        case "ATTACK":
            result=Crownfall5ePsiMotion.strike(mob,text.isEmpty()?mob.getVictim():classTarget(mob,text)); break;
        default:
            result="Use 5E PSI [FIELD|STRIKE|MOVE|WILLING|LEAP|GUARD|BULWARK|TELEKINESIS|ATTACK|RECHARGE].";
            break;
        }
        if(result!=null) mob.tell(result);
    }

    private String psiMotion(final MOB mob, final List<String> args, final boolean spell)
    {
        if(args.size()<2) return "Use "+(spell?"TELEKINESIS":"MOVE")+" <destination> [ITEM] <target>.";
        final boolean object=args.get(1).equalsIgnoreCase("ITEM");
        final String name=String.join(" ",args.subList(object?2:1,args.size()));
        final MOB target=object?null:classTarget(mob,name);
        final Item item=target==null?Crownfall5ePsiMotion.findItem(mob,name):null;
        final String where=args.get(0);
        return spell?Crownfall5ePsiMotion.telekinesis(mob,target,item,where):Crownfall5ePsiMotion.move(mob,target,item,where);
    }

    private void useKnight(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eEldritchKnight2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(java.util.Locale.ROOT);
        final String result;
        if(option.equals("BOND") && args.size()>4)
        {
            final Item item=mob.fetchItem(null,Wearable.FILTER_ANY,String.join(" ",args.subList(4,args.size())));
            final Item nearby=item!=null || mob.location()==null?item:mob.location().findItem(String.join(" ",args.subList(4,args.size())));
            result=Crownfall5eWarBond.begin(mob,CMath.s_int(args.get(3)),nearby instanceof Weapon?(Weapon)nearby:null);
        }
        else if(option.equals("SUMMON") && args.size()==4) result=Crownfall5eWarBond.summon(mob,CMath.s_int(args.get(3)));
        else if(option.equals("RELEASE") && args.size()==4) result=Crownfall5eWarBond.release(mob,CMath.s_int(args.get(3)));
        else if(option.equals("WARMAGIC") && args.size()==4 && args.get(3).equalsIgnoreCase("OFF"))
            result=Crownfall5eEldritchKnight2024.cancel(mob);
        else if(option.equals("WARMAGIC") && args.size()>4)
            result=Crownfall5eEldritchKnight2024.ready(mob,featureSlot(args.get(3)),args.get(4),args.subList(5,args.size()));
        else if(option.equals("CHARGE") && args.size()==5)
            result=Crownfall5eEldritchKnight2024.charge(mob,knightSteps(args.get(3),args.get(4)));
        else if(option.equals("SHIELD") && args.size()==4 && (args.get(3).equalsIgnoreCase("ON") || args.get(3).equalsIgnoreCase("OFF")))
            result=Crownfall5eEldritchKnight2024.shieldMode(mob,args.get(3).equalsIgnoreCase("ON"));
        else if(option.equals("COUNTER") && args.size()>3)
        {
            final String name=String.join(" ",args.subList(3,args.size()));
            result=Crownfall5eAbjurer2024.declare(mob,classTarget(mob,name),true,name.equalsIgnoreCase("OFF"));
        }
        else result="Use 5E KNIGHT BOND <1|2> <weapon>, SUMMON or RELEASE <1|2>, WARMAGIC <slot> <spell> [AFTER] [args], CHARGE <ADVANCE|RETREAT> <steps>, SHIELD <ON|OFF>, or COUNTER <caster|OFF>.";
        if(result!=null) mob.tell(result);
    }

    private static int knightSteps(final String direction, final String number)
    {
        final int steps=CMath.s_int(number);
        if(steps<1 || steps>6) return 0;
        return direction.equalsIgnoreCase("RETREAT")?steps:direction.equalsIgnoreCase("ADVANCE")?-steps:0;
    }

    private void useChampion(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eChampion2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(java.util.Locale.ROOT);
        if(option.equals("INSPIRATION") && args.size()==4)
        {
            mob.tell(Crownfall5eChampion2024.inspiration(mob,args.get(3)));
            return;
        }
        if(option.equals("SHIFT") && args.size()==4 && args.get(3).equalsIgnoreCase("OFF"))
        {
            mob.tell(Crownfall5eChampion2024.shift(mob,false,0));
            return;
        }
        if(option.equals("SHIFT") && args.size()==5)
        {
            final boolean retreat=args.get(3).equalsIgnoreCase("RETREAT");
            if((retreat || args.get(3).equalsIgnoreCase("ADVANCE")) && CMath.isInteger(args.get(4)))
            {
                mob.tell(Crownfall5eChampion2024.shift(mob,retreat,CMath.s_int(args.get(4))));
                return;
            }
        }
        mob.tell("Use 5E CHAMPION SHIFT <ADVANCE|RETREAT> <steps>, SHIFT OFF, or INSPIRATION <ATTACK|CHECK|SAVE|DAMAGE|FEATURE|ANY|OFF>.");
    }

    private void useZealot(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eZealot2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(java.util.Locale.ROOT);
        final String text=String.join(" ",args.subList(3,args.size()));
        final String result;
        if(option.equals("FURY")) result=Crownfall5eZealot2024.furyMode(mob,text);
        else if(option.equals("HEAL") && com.planet_ink.coffee_mud.core.CMath.isInteger(text))
            result=Crownfall5eZealot2024.heal(mob,Integer.parseInt(text));
        else if(option.equals("FOCUS") && (text.equalsIgnoreCase("ON") || text.equalsIgnoreCase("OFF")))
            result=Crownfall5eZealot2024.focusMode(mob,text.equalsIgnoreCase("ON"));
        else if(option.equals("PRESENCE")) result=Crownfall5eZealot2024.presence(mob,text);
        else if(option.equals("RAGE") && text.isEmpty()) result=Crownfall5eZealot2024.rageOfTheGods(mob);
        else if(option.equals("RESCUE")) result=Crownfall5eZealot2024.rescue(mob,classTarget(mob,text),text.equalsIgnoreCase("OFF"));
        else result="Use 5E ZEALOT [FURY <RADIANT|NECROTIC>|HEAL <dice>|FOCUS <ON|OFF>|PRESENCE <creature+creature|RESTORE>|RAGE|RESCUE <creature|SELF|OFF>].";
        if(result!=null) mob.tell(result);
    }

    private void useWorldTree(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eWorldTree2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(java.util.Locale.ROOT);
        final String text=String.join(" ",args.subList(3,args.size()));
        final String result;
        if(option.equals("GIFT") && !text.isEmpty())
            result=Crownfall5eWorldTree2024.gift(mob,classTarget(mob,text),text.equalsIgnoreCase("OFF"));
        else if(option.equals("BRANCH") && !text.isEmpty())
        {
            final boolean hold=args.size()>4 && args.get(args.size()-1).equalsIgnoreCase("HOLD");
            final String name=hold?String.join(" ",args.subList(3,args.size()-1)):text;
            result=Crownfall5eWorldTree2024.branches(mob,classTarget(mob,name),name.equalsIgnoreCase("OFF")?"OFF":hold?"HOLD":"PULL");
        }
        else if(option.equals("ROOTS")) result=Crownfall5eWorldTree2024.roots(mob,text.toUpperCase(java.util.Locale.ROOT));
        else if(option.equals("FOLLOW") && (text.equalsIgnoreCase("ON") || text.equalsIgnoreCase("OFF")))
            result=Crownfall5eWorldTree2024.willingly(mob,text.equalsIgnoreCase("ON"));
        else if((option.equals("RAGE") || option.equals("TRAVEL")) && args.size()>3
            && (args.size()==4 || args.get(4).equalsIgnoreCase("FAR")))
            result=Crownfall5eWorldTree2024.travel(mob,args.get(3),args.size()>4,
                args.size()>5?String.join(" ",args.subList(5,args.size())):"",option.equals("RAGE"));
        else result="Use 5E WORLDTREE [GIFT <creature|OFF>|BRANCH <creature|OFF> [HOLD]|ROOTS <PUSH|TOPPLE|OFF>|RAGE|TRAVEL <direction[:rooms]> [FAR <allies>]|FOLLOW <ON|OFF>].";
        if(result!=null) mob.tell(result);
    }

    private void useCelestial(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eCelestial2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(java.util.Locale.ROOT);
        final String name=String.join(" ",args.subList(3,args.size()));
        final String result;
        if(option.equals("HEAL") && args.size()>3)
            result=Crownfall5eCelestial2024.heal(mob,args.size()==4?mob:classTarget(mob,String.join(" ",args.subList(4,args.size()))),featureSlot(args.get(3)));
        else if(option.equals("RADIANT") && !name.isEmpty()) result=Crownfall5eCelestial2024.radiantTarget(mob,classTarget(mob,name),name);
        else if(option.equals("BLESS") && !name.isEmpty()) result=Crownfall5eCelestial2024.bless(mob,name);
        else if(option.equals("SEAR") && !name.isEmpty()) result=Crownfall5eCelestial2024.sear(mob,classTarget(mob,name),name);
        else if(option.equals("SPLASH") && !name.isEmpty()) result=Crownfall5eCelestial2024.splash(mob,name);
        else if(option.equals("ORDER") && !name.isEmpty()) result=Crownfall5eIllusionist2024.celestialOrder(mob,classTarget(mob,name),name.equalsIgnoreCase("OFF"));
        else if(option.equals("TOUCH") && !name.isEmpty()) result=Crownfall5eIllusionist2024.celestialTouch(mob,classTarget(mob,name));
        else result="Use 5E CELESTIAL [HEAL <dice> [target]|RADIANT <target|AUTO|OFF>|BLESS <targets|OFF>|SEAR <SELF|ANY|ally|OFF>|SPLASH <foes|NONE>|ORDER <foe|OFF>|TOUCH <creature>].";
        if(result!=null) mob.tell(result);
    }

    private void useGreatOldOne(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eGreatOldOne2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(java.util.Locale.ROOT);
        final String text=String.join(" ",args.subList(3,args.size()));
        final String result;
        if((option.equals("LINK") || option.equals("CONTEST")) && !text.isEmpty())
            result=Crownfall5eGreatOldOne2024.link(mob,classTarget(mob,text),option.equals("CONTEST"));
        else if(option.equals("SPEAK") && !text.isEmpty()) result=Crownfall5eGreatOldOne2024.reply(mob,text);
        else if(option.equals("SHIELD") && (text.equalsIgnoreCase("OPEN") || text.equalsIgnoreCase("CLOSE")))
            result=Crownfall5eGreatOldOne2024.option(mob,text.toUpperCase(java.util.Locale.ROOT));
        else result=Crownfall5eGreatOldOne2024.option(mob,text.isEmpty() && (option.equals("CLEAR") || option.equals("RESTORE"))?option:"");
        if(result!=null) mob.tell(result);
    }

    private void useFiend(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eFiend2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(Locale.ROOT);
        final String name=String.join(" ",args.subList(3,args.size()));
        final String result;
        if(option.equals("LUCK") && args.size()==4) result=Crownfall5eFiend2024.readyLuck(mob,name);
        else if(option.equals("RESIST") && args.size()==4) result=Crownfall5eFiend2024.resilience(mob,name);
        else if(option.equals("HURL") && !name.isEmpty()) result=Crownfall5eFiend2024.hurl(mob,classTarget(mob,name),name);
        else result="Use 5E FIEND [LUCK <CHECK|SAVE|ANY|OFF>|RESIST <type>|HURL <foe|OFF|RESTORE>].";
        if(result!=null) mob.tell(result);
    }

    private void useClockwork(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eClockwork2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(Locale.ROOT);
        final String text=String.join(" ",args.subList(3,args.size()));
        final String result;
        if(option.equals("BALANCE")) result=Crownfall5eClockwork2024.ready(mob,text.isEmpty()||text.equalsIgnoreCase("SELF")?mob:classTarget(mob,text),text.equalsIgnoreCase("OFF"));
        else if(option.equals("BASTION") && args.size()>=4)
            result=Crownfall5eClockwork2024.ward(mob,args.size()==4?mob:classTarget(mob,String.join(" ",args.subList(4,args.size()))),featureSlot(args.get(3)));
        else if(option.equals("ABSORB") && args.size()==4) result=Crownfall5eClockwork2024.absorb(mob,featureSlot(args.get(3)));
        else if(option.equals("TRANCE") && (text.isEmpty() || text.equalsIgnoreCase("RESTORE"))) result=Crownfall5eClockwork2024.trance(mob,!text.isEmpty());
        else if(option.equals("CAVALCADE")) result=Crownfall5eClockwork2024.cavalcade(mob,text);
        else if(option.equals("MANIFEST") && args.size()==4) result=Crownfall5eClockwork2024.manifest(mob,featureSlot(args.get(3)));
        else result="Use 5E CLOCKWORK [BALANCE <target|OFF>|BASTION <dice> [target]|ABSORB <dice>|TRANCE [RESTORE]|CAVALCADE [target=HP + object|RESTORE]|MANIFEST <0-6>].";
        if(result!=null) mob.tell(result);
    }

    private void useAberrant(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell("Psionic Spells: "+Crownfall5eAberrant2024.prepared(mob)+". Use 5E CAST PSIONIC <spell ID> from level 6."); return; }
        final String option=args.get(2).toUpperCase(Locale.ROOT);
        final String text=String.join(" ",args.subList(3,args.size()));
        final String result;
        if(option.equals("LINK") && !text.isEmpty()) result=Crownfall5eAberrant2024.link(mob,classTarget(mob,text),text.equalsIgnoreCase("OFF"));
        else if(option.equals("SPEAK") && !text.isEmpty()) result=Crownfall5eAberrant2024.speak(mob,text);
        else if(option.equals("REVEAL")) result=Crownfall5eAberrant2024.reveal(mob,args.subList(3,args.size()));
        else if(option.equals("ESCAPE")) result=Crownfall5eAberrant2024.escape(mob);
        else if(option.equals("WARP") && args.size()==4) result=Crownfall5eAberrant2024.warp(mob,args.get(3));
        else result="Use 5E ABERRANT [LINK <creature|OFF>|SPEAK <message>|REVEAL <modes>|ESCAPE|WARP <direction|RESTORE>].";
        if(result!=null) mob.tell(result);
    }

    private void useWild(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eWildMagic2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(Locale.ROOT);
        final String result;
        if(option.equals("TABLE") && args.size()==3) result=Crownfall5eWildSurges.table();
        else if(option.equals("TIDES") && args.size()<=4) result=Crownfall5eWildMagic2024.tides(mob,args.size()==3?"ANY":args.get(3));
        else if(option.equals("SURGE") && args.size()==4 && (args.get(3).equalsIgnoreCase("ON") || args.get(3).equalsIgnoreCase("OFF")))
            result=Crownfall5eWildMagic2024.surgeMode(mob,args.get(3).equalsIgnoreCase("ON"));
        else if(option.equals("PICK") && args.size()==4) result=Crownfall5eWildMagic2024.pick(mob,CMath.s_int(args.get(3)));
        else if(option.equals("TAME") && args.size()==4)
            result=Crownfall5eWildMagic2024.tame(mob,args.get(3).equalsIgnoreCase("OFF")?0:featureSlot(args.get(3)));
        else if(option.equals("BEND") && args.size()==4 && args.get(3).equalsIgnoreCase("OFF"))
            result=Crownfall5eWildMagic2024.bend(mob,"OFF","",null);
        else if(option.equals("BEND") && args.size()>=6)
            result=Crownfall5eWildMagic2024.bend(mob,args.get(3),args.get(4),classTarget(mob,String.join(" ",args.subList(5,args.size()))));
        else if(option.equals("TARGET") && args.size()>=4)
        {
            final String names=String.join(" ",args.subList(3,args.size()));
            final List<MOB> targets=new ArrayList<>();
            if(!names.equalsIgnoreCase("OFF"))
                for(final String name:names.split("\\+",-1)) targets.add(name.trim().isEmpty()?null:classTarget(mob,name.trim()));
            result=Crownfall5eWildSurges.targets(mob,targets);
        }
        else if(option.equals("BLINK") && args.size()==4) result=Crownfall5eWildSurges.blink(mob,args.get(3));
        else result="Use 5E WILD [TIDES [ATTACK|CHECK|SAVE|ANY|OFF]|SURGE ON/OFF|BEND <PLUS|MINUS> <test> <creature>|PICK 1/2|TABLE|TAME <row|OFF>|TARGET <creatures|OFF>|BLINK <direction>].";
        if(result!=null) mob.tell(result);
    }

    private void useDraconic(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eDraconic2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(Locale.ROOT);
        final String result;
        if(option.equals("AFFINITY") && args.size()==4) result=Crownfall5eDraconic2024.choose(mob,args.get(3));
        else if(option.equals("WINGS") && (args.size()==3 || (args.size()==4
            && (args.get(3).equalsIgnoreCase("OFF") || args.get(3).equalsIgnoreCase("RESTORE")))))
            result=Crownfall5eDraconic2024.wings(mob,args.size()==3?"ON":args.get(3));
        else if(option.equals("BREATH") && args.size()>=4)
            result=Crownfall5eDraconicSpells.exhale(mob,String.join(" ",args.subList(3,args.size())));
        else if(option.equals("ORDER") && args.size()>=4)
        {
            final String target=String.join(" ",args.subList(3,args.size()));
            result=Crownfall5eIllusionist2024.order(mob,classTarget(mob,target),target.equalsIgnoreCase("OFF"));
        }
        else result="Use 5E DRACONIC [AFFINITY <type>|WINGS [OFF|RESTORE]|BREATH <foes>|ORDER <foe|OFF>].";
        if(result!=null) mob.tell(result);
    }

    private void useIllusionist(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eIllusionist2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(Locale.ROOT);
        final String result;
        if(args.size()==4 && option.equals("SAVANT")) result=Crownfall5eIllusionist2024.savant(mob,args.get(3));
        else if(args.size()==4 && option.equals("CANTRIP")) result=Crownfall5eIllusionist2024.bonusCantrip(mob,args.get(3));
        else if(args.size()==4 && option.equals("RECHARGE")) result=Crownfall5eIllusionist2024.recharge(mob,featureSlot(args.get(3)));
        else if(args.size()==4 && option.equals("SELF") && (args.get(3).equalsIgnoreCase("ON") || args.get(3).equalsIgnoreCase("OFF")))
            result=Crownfall5eIllusionist2024.ready(mob,args.get(3).equalsIgnoreCase("ON"));
        else if(args.size()<=4 && option.equals("REALITY")) result=Crownfall5eIllusionist2024.reality(mob,args.size()==3?"":args.get(3));
        else if(args.size()==3 && option.equals("CROSS")) result=Crownfall5eIllusionist2024.cross(mob);
        else if(args.size()>=4 && option.equals("STEP"))
        {
            int modifier=4;
            while(modifier<args.size() && !args.get(modifier).equalsIgnoreCase("CHARM")) modifier++;
            final String name=String.join(" ",args.subList(3,modifier));
            final boolean here=name.equalsIgnoreCase("HERE"), clear=name.equalsIgnoreCase("OFF");
            final MOB subject=modifier+1<args.size()?classTarget(mob,String.join(" ",args.subList(modifier+1,args.size()))):null;
            if(modifier<args.size() && (clear || subject==null)) result="Choose a creature after CHARM.";
            else result=Crownfall5eIllusionist2024.step(mob,here||clear?null:classTarget(mob,name),subject,here,clear);
        }
        else if(args.size()>=4 && option.equals("ORDER"))
        {
            final String target=String.join(" ",args.subList(3,args.size()));
            result=Crownfall5eIllusionist2024.order(mob,classTarget(mob,target),target.equalsIgnoreCase("OFF"));
        }
        else result="Use 5E ILLUSIONIST [SAVANT <spell ID>|CANTRIP <spell ID>|SELF <ON|OFF>|RECHARGE <slot>|REALITY [direction]|CROSS|ORDER <creature|OFF>|STEP <creature|HERE|OFF> [CHARM <creature>]].";
        if(result!=null) mob.tell(result);
    }

    private void useDiviner(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eDiviner2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(Locale.ROOT);
        final String result;
        if(args.size()==4 && option.equals("SAVANT")) result=Crownfall5eDiviner2024.savant(mob,args.get(3));
        else if(args.size()==4 && option.equals("EYE")) result=Crownfall5eDiviner2024.activate(mob,args.get(3));
        else if(args.size()==4 && option.equals("PORTENT") && args.get(3).equalsIgnoreCase("CANCEL"))
            result=Crownfall5eDiviner2024.cancel(mob);
        else if(args.size()>=5 && option.equals("PORTENT"))
            result=Crownfall5eDiviner2024.ready(mob,CMath.s_int(args.get(3)),args.get(4),
                args.size()==5?mob:classTarget(mob,String.join(" ",args.subList(5,args.size()))));
        else result="Use 5E DIVINER [SAVANT <spell ID>|PORTENT <die> <ATTACK|CHECK|SAVE|ANY> [creature]|PORTENT CANCEL|EYE <DARKVISION|COMPREHENSION|SIGHT>].";
        if(result!=null) mob.tell(result);
    }

    private void useAbjurer(final MOB mob, final List<String> args)
    {
        if(args.size()==2) { mob.tell(Crownfall5eAbjurer2024.status(mob)); return; }
        final String option=args.get(2).toUpperCase(java.util.Locale.ROOT);
        final String result;
        if(args.size()==4 && option.equals("SAVANT")) result=Crownfall5eAbjurer2024.savant(mob,args.get(3));
        else if(args.size()==4 && option.equals("RECHARGE")) result=Crownfall5eAbjurer2024.recharge(mob,featureSlot(args.get(3)));
        else if(args.size()>3 && (option.equals("PROJECT") || option.equals("COUNTER")))
        {
            final String name=String.join(" ",args.subList(3,args.size()));
            result=Crownfall5eAbjurer2024.declare(mob,classTarget(mob,name),option.equals("COUNTER"),name.equalsIgnoreCase("OFF"));
        }
        else result="Use 5E ABJURER [SAVANT <spell ID>|RECHARGE <slot>|PROJECT <creature|OFF>|COUNTER <caster|OFF>].";
        if(result!=null) mob.tell(result);
    }

    private void useWarlock(final MOB mob, final String sub, final List<String> args)
    {
        final Record record=requireCharacter(mob);
        if(record.characterClass==null) return;
        if(record.characterClass!=Crownfall5eCombat.CoreClass.WARLOCK)
        { mob.tell("This feature requires a Warlock character."); return; }
        final String cmd=args.size()>2?args.get(2).toUpperCase(java.util.Locale.ROOT):"STATUS";
        final String result;
        if(sub.equals("INVOCATION"))
        {
            if(cmd.equals("STATUS") || cmd.equals("LIST")) result=Crownfall5eInvocations.status(mob,record.level);
            else if(cmd.equals("LEARN") && args.size()==4) result=Crownfall5eInvocations.select(mob,null,args.get(3));
            else if(cmd.equals("REPLACE") && args.size()==5) result=Crownfall5eInvocations.select(mob,args.get(3),args.get(4));
            else if(cmd.equals("CAST") && args.size()>=4)
                result=Crownfall5eInvocations.cast(mob,args.get(3),args.subList(4,args.size()));
            else result="Use 5E INVOCATION LIST | LEARN <choice> | REPLACE <old> <new> | CAST <choice> [target arguments].";
        }
        else if(cmd.equals("STATUS")) result=Crownfall5eWarlock2024.status(mob,record.level);
        else if(cmd.equals("CUNNING") || cmd.equals("CONTACT")) result=Crownfall5eWarlock2024.startRite(mob,cmd.equals("CONTACT"));
        else if(cmd.equals("CANCEL"))
        {
            Crownfall5eWarlock2024.interrupt(mob);
            return;
        }
        else if(cmd.equals("HEX") && args.size()>=4)
            result=Crownfall5eWarlockSpells.moveHex(mob,classTarget(mob,String.join(" ",args.subList(3,args.size()))));
        else if(cmd.equals("TOME"))
            result=args.size()==3?Crownfall5eInvocations.tomeStatus(mob):Crownfall5eInvocations.queueTome(mob,args.subList(3,args.size()));
        else if(cmd.equals("BLADE") && args.size()>=5)
        {
            final String action=args.get(3).toUpperCase(java.util.Locale.ROOT);
            if(action.equals("CONJURE") || action.equals("BIND"))
                result=Crownfall5ePactBlade.bind(mob,String.join(" ",args.subList(4,args.size())),action.equals("CONJURE"));
            else
            {
                final boolean optional=args.size()==6 && ((action.equals("SMITE") && args.get(5).equalsIgnoreCase("PRONE"))
                    || (action.equals("LIFEDRINKER") && args.get(5).equalsIgnoreCase("HEAL")));
                if(args.size()>5 && !optional) result="Use PRONE with SMITE or HEAL with LIFEDRINKER.";
                else result=Crownfall5ePactBlade.preference(mob,action,args.get(4).toUpperCase(java.util.Locale.ROOT),optional);
            }
        }
        else result="Use 5E WARLOCK STATUS | CUNNING | CONTACT | CANCEL | TOME [five spell IDs] | BLADE <CONJURE|BIND|TYPE|STAT|SMITE|LIFEDRINKER> <choice>.";
        if(result!=null) mob.tell(result);
    }

    private void useMysticArcanum(final MOB mob, final List<String> commands)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        if(r.characterClass!=Crownfall5eCombat.CoreClass.WARLOCK)
        { mob.tell("Mystic Arcanum is a Warlock feature."); return; }
        if(commands.size()<3 || commands.get(2).equalsIgnoreCase("LIST"))
        { mob.tell(Crownfall5eMysticArcanum.summary(mob,r.level)); return; }
        final String action=commands.get(2).toUpperCase();
        if(action.equals("LEARN") || action.equals("REPLACE"))
        {
            if(commands.size()!=5)
            { mob.tell("Usage: 5E ARCANUM LEARN|REPLACE <6-9> <native spell ability ID>"); return; }
            final int arcanumLevel;
            try { arcanumLevel=Integer.parseInt(commands.get(3)); }
            catch(final NumberFormatException e) { mob.tell("Arcanum level must be 6, 7, 8, or 9."); return; }
            final String abilityID=commands.get(4);
            Ability selected=null;
            for(final Enumeration<Ability> e=mob.allAbilities();e.hasMoreElements();)
            {
                final Ability a=e.nextElement();
                if(Crownfall5eSpellcasting.isSpellAbility(a) && a.ID().equalsIgnoreCase(abilityID))
                { selected=a; break; }
            }
            if(selected==null)
            { mob.tell("You must already know that native CoffeeMud spell/prayer/chant. Mystic Arcanum choices are DM-awarded."); return; }
            if(action.equals("REPLACE"))
            {
                if(Crownfall5eMysticArcanum.replace(mob,r.level,arcanumLevel,selected.ID()))
                    mob.tell("Mystic Arcanum level "+arcanumLevel+" is now "+selected.ID()+". Its existing use status is preserved.");
                else mob.tell("Choose a different DM-awarded spell for an existing arcanum. You may replace one arcanum when you gain a Warlock level.");
                return;
            }
            if(!Crownfall5eMysticArcanum.learn(mob,r.level,arcanumLevel,selected.ID()))
            { mob.tell("Cannot record that Arcanum: check the Warlock level unlock, level 6-9, and whether a choice is already recorded."); return; }
            mob.tell("Mystic Arcanum level "+arcanumLevel+" recorded as "+selected.ID()+". It can be cast once per long rest without spending a Pact Magic slot.");
            return;
        }
        if(action.equals("CAST"))
        {
            if(!Crownfall5eInitiative.allowAction(mob)) return;
            if(Crownfall5eConcentration.isCastingRitual(mob))
            { mob.tell("Finish or cancel your ritual before casting another spell."); return; }
            if(commands.size()<4)
            { mob.tell("Usage: 5E ARCANUM CAST <6-9> [target arguments]"); return; }
            final int arcanumLevel;
            try { arcanumLevel=Integer.parseInt(commands.get(3)); }
            catch(final NumberFormatException e) { mob.tell("Arcanum level must be 6, 7, 8, or 9."); return; }
            final String abilityID=Crownfall5eMysticArcanum.selectedSpell(mob,arcanumLevel);
            if(abilityID==null)
            { mob.tell("No spell is recorded for that Mystic Arcanum level. Use 5E ARCANUM LEARN after the DM awards a spell."); return; }
            if(!Crownfall5eMysticArcanum.canCast(mob,r.level,arcanumLevel,abilityID))
            { mob.tell("That Mystic Arcanum is unavailable, not unlocked, or already used since your last long rest."); return; }
            Ability selected=null;
            for(final Enumeration<Ability> e=mob.allAbilities();e.hasMoreElements();)
            {
                final Ability a=e.nextElement();
                if(Crownfall5eSpellcasting.isSpellAbility(a) && a.ID().equalsIgnoreCase(abilityID))
                { selected=a; break; }
            }
            if(selected==null)
            { mob.tell("You no longer know the recorded native ability "+abilityID+". Ask a DM to restore it."); return; }
            final List<String> spellArgs=new ArrayList<String>();
            for(int i=4;i<commands.size();i++) spellArgs.add(commands.get(i));
            final Ability arcanum=selected;
            try(final Use use=Crownfall5eInitiative.reserve(mob,Cost.MAGIC,true))
            {
                if(use==null) return;
                if(!Crownfall5eInitiative.invokeSpell(mob,()->arcanum.invoke(mob,spellArgs,null,false,0)))
                { mob.tell("The native ability did not successfully invoke; Mystic Arcanum was not expended."); return; }
                use.spend();
            }
            if(!Crownfall5eMysticArcanum.markUsed(mob,r.level,arcanumLevel,abilityID))
                mob.tell("WARNING: the ability invoked, but Mystic Arcanum usage could not be recorded. Contact an administrator.");
            else mob.tell("Mystic Arcanum level "+arcanumLevel+" expended. This feature recharges on a long rest.");
            mob.tell("Native CoffeeMud spell effects, mana costs, resistance, and scaling remain unchanged; this is a once-per-long-rest usage adapter.");
            return;
        }
        mob.tell("Usage: 5E ARCANUM LIST | LEARN <6-9> <ability ID> | CAST <6-9> [target arguments]");
    }

    private void showSpellSlots(final MOB mob)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        if(r.characterClass==Crownfall5eCombat.CoreClass.WARLOCK)
        {
            showPactSlots(mob);
            return;
        }
        final String cls=Crownfall5eThirdCaster.spellClass(mob,r);
        final List<Crownfall5eSpellSlots.Slot> slots=Crownfall5eSpellSlots.load(mob,cls,r.level);
        mob.tell(Crownfall5eSpellSlots.summary(cls,r.level,slots));
        mob.tell("5E CAST can invoke a learned CoffeeMud spell/prayer/chant; see 5E HELP for the current bridge limitations.");
    }


    private void showPactSlots(final MOB mob)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        if(r.characterClass!=Crownfall5eCombat.CoreClass.WARLOCK)
        { mob.tell("Pact Magic is available only to Warlocks."); return; }
        final int max=Crownfall5eSpellSlots.warlockPactSlotCount(r.level);
        final int current=Crownfall5eSpellSlots.currentPactSlots(mob,"WARLOCK",r.level);
        mob.tell("Warlock Pact Magic: "+current+"/"+max+" slot(s), all cast at spell level "+Crownfall5eSpellSlots.warlockPactSlotLevel(r.level)+".");
        mob.tell("Pact slots recover on a completed short or long rest. Use 5E REST SHORT.");
        if(r.level>=2) mob.tell(Crownfall5eWarlock2024.status(mob,r.level)+" Use 5E WARLOCK CUNNING.");
    }

    private void showSpellList(final MOB mob)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        mob.tell(Crownfall5eSpellCatalog.listFor(Crownfall5eThirdCaster.spellClass(mob,r)));
    }

    private void showPreparedSpells(final MOB mob)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        if(Crownfall5eArcaneTrickster2024.level(mob)>0) { mob.tell(Crownfall5eArcaneTrickster2024.status(mob)); return; }
        if(Crownfall5eEldritchKnight2024.level(mob)>0) { mob.tell(Crownfall5eEldritchKnight2024.status(mob)); return; }
        if(Crownfall5ePsiWarrior2024.level(mob)>=18) { mob.tell("Always prepared: Telekinesis. Use 5E PSI TELEKINESIS."); return; }
        if(!Crownfall5eSpellcasting.isSpellcastingClass(r.characterClass.name()))
        { mob.tell("Your 5e class does not use spell selection."); return; }
        mob.tell(Crownfall5ePreparedSpells.summary(mob,r.characterClass.name(),r.level));
        if(r.characterClass==Crownfall5eCombat.CoreClass.PALADIN && r.level>=2)
            mob.tell("Always prepared: Divine Smite"+(r.level>=5?", Find Steed.":"."));
        if(r.characterClass==Crownfall5eCombat.CoreClass.RANGER) mob.tell("Always prepared: Hunter's Mark.");
    }

    private void prepareSpell(final MOB mob, final List<String> commands)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        if(commands.size()<3) { mob.tell("Usage: 5E PREPARE <ability ID>"); return; }
        if(Crownfall5eArcaneTrickster2024.level(mob)>0) { mob.tell(Crownfall5eArcaneTrickster2024.learn(mob,commands.get(2))); return; }
        if(Crownfall5eEldritchKnight2024.level(mob)>0) { mob.tell(Crownfall5eEldritchKnight2024.learn(mob,commands.get(2))); return; }
        final String className=r.characterClass.name();
        if(!Crownfall5ePreparedSpells.isPreparedCaster(className))
        { mob.tell("Prepared-spell selection is currently implemented for Cleric, Druid, Paladin, and Wizard."); return; }
        final String abilityID=commands.get(2);
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(abilityID);
        if(spell==null) { mob.tell("That spell is not in the mapped Crownfall 5e catalog."); return; }
        if(!spell.availableTo(className)) { mob.tell("Your class cannot prepare "+spell.name+"."); return; }
        if(!Crownfall5ePreparedSpells.canPrepare(className,r.level,abilityID))
        { mob.tell("You do not yet have spell slots of that level, or that spell is not eligible for your class."); return; }
        if(className.equalsIgnoreCase("WIZARD") && !Crownfall5eWizardSpellbook.knows(mob,abilityID))
        { mob.tell("That spell is not in your spellbook. Use 5E LEARN only when the DM awards you a spell."); return; }
        if(!Crownfall5ePreparedSpells.prepare(mob,className,r.level,abilityID))
        { mob.tell("You already prepared that spell, or your prepared-spell capacity is full. Use 5E PREPARED to check your list."); return; }
        mob.tell(spell.name+" is now prepared."+(className.equalsIgnoreCase("WIZARD")?""
            :" You must also know its mapped CoffeeMud ability to cast it through the current bridge."));
    }

    private void showSpellbook(final MOB mob)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        if(r.characterClass!=Crownfall5eCombat.CoreClass.WIZARD)
        { mob.tell("Only Wizards have a 5e spellbook."); return; }
        mob.tell(Crownfall5eWizardSpellbook.summary(mob,r.level));
    }

    private void learnSpell(final MOB mob, final List<String> commands)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        if(commands.size()<3) { mob.tell("Usage: 5E LEARN <ability ID>"); return; }
        if(Crownfall5eArcaneTrickster2024.level(mob)>0) { mob.tell(Crownfall5eArcaneTrickster2024.learn(mob,commands.get(2))); return; }
        if(Crownfall5eEldritchKnight2024.level(mob)>0) { mob.tell(Crownfall5eEldritchKnight2024.learn(mob,commands.get(2))); return; }
        final String id=commands.get(2);
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(id);
        if(spell==null) { mob.tell("That spell is not in the mapped Crownfall 5e catalog."); return; }
        if(r.characterClass==Crownfall5eCombat.CoreClass.WIZARD)
        {
            if(spell.level==0)
            {
                mob.tell(Crownfall5eWizardSpellbook.learnCantrip(mob,r.level,id)
                    ? spell.name+" has been recorded as a Wizard cantrip."
                    : "Check your Wizard cantrip list, available choices, and duplicate status.");
                return;
            }
            if(!spell.availableTo("WIZARD") || !Crownfall5eWizardSpellbook.learn(mob,r.level,id))
            { mob.tell("Cannot add that spell to your spellbook: check class access, spell level, duplicate status, and remaining book capacity."); return; }
            mob.tell(spell.name+" has been added to your spellbook as a Wizard research choice.");
            return;
        }
        final String c=r.characterClass.name();
        if(!Crownfall5eKnownSpells.isKnownCaster(c))
        { mob.tell("Your class does not use this known-spell command. Wizard spellbooks are handled separately."); return; }
        if(!Crownfall5eKnownSpells.learn(mob,c,r.level,id))
        { mob.tell("Cannot record that spell: check class access, available slot level, known-spell capacity, and duplicate status."); return; }
        mob.tell(spell.name+" has been recorded as a known spell. Use 5E KNOWN to see your selections and replacement rules.");
    }

    private void showKnownSpells(final MOB mob)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        final String c=r.characterClass.name();
        if(!Crownfall5eKnownSpells.isKnownCaster(c))
        { mob.tell("Known-spell tracking is currently implemented for Bard, Sorcerer, and Ranger."); return; }
        mob.tell(Crownfall5eKnownSpells.summary(mob,c,r.level));
        if(Crownfall5eFiend2024.level(mob)>0) mob.tell(Crownfall5eFiend2024.status(mob));
        if(Crownfall5eArchfey2024.level(mob)>0) mob.tell(Crownfall5eArchfey2024.status(mob));
        if(Crownfall5eGreatOldOne2024.level(mob)>0) mob.tell(Crownfall5eGreatOldOne2024.status(mob));
        if(Crownfall5eCelestial2024.level(mob)>0) mob.tell(Crownfall5eCelestial2024.status(mob));
        if(Crownfall5eClockwork2024.level(mob)>0) mob.tell(Crownfall5eClockwork2024.status(mob));
        if(Crownfall5eAberrant2024.level(mob)>0) mob.tell("Always prepared: "+Crownfall5eAberrant2024.prepared(mob)+".");
        if(Crownfall5eDraconic2024.level(mob)>0) mob.tell("Always prepared: "+Crownfall5eDraconic2024.available(mob)+".");
        if(r.characterClass==Crownfall5eCombat.CoreClass.RANGER) mob.tell("Always prepared: Hunter's Mark.");
        if(r.characterClass==Crownfall5eCombat.CoreClass.WARLOCK)
        {
            if(r.level>=9) mob.tell("Always prepared: Contact Other Plane for 5E WARLOCK CONTACT.");
            mob.tell(Crownfall5eInvocations.tomeStatus(mob));
        }
    }

    private void replaceKnownSpell(final MOB mob, final List<String> commands)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        final String className=r.characterClass.name();
        if(Crownfall5eArcaneTrickster2024.level(mob)>0)
        {
            mob.tell(commands.size()==4?Crownfall5eArcaneTrickster2024.replace(mob,commands.get(2),commands.get(3))
                :"Use 5E REPLACE <old ability ID> <new ability ID> after gaining a Rogue level.");
            return;
        }
        if(Crownfall5eEldritchKnight2024.level(mob)>0)
        {
            mob.tell(commands.size()==4?Crownfall5eEldritchKnight2024.replace(mob,commands.get(2),commands.get(3))
                :"Use 5E REPLACE <old ability ID> <new ability ID> after gaining a Fighter level.");
            return;
        }
        if(r.characterClass==Crownfall5eCombat.CoreClass.RANGER)
        { mob.tell("Rangers replace spells with 5E REST LONG SWAP <old ID> <new ID>."); return; }
        if(!Crownfall5eKnownSpells.isKnownCaster(className))
        { mob.tell("Level-up spell replacement is available to Bards, Sorcerers, and Warlocks."); return; }
        if(commands.size()<4)
        { mob.tell("Usage: 5E REPLACE <old ability ID> <new ability ID>. Use this when you gain a 5e level."); return; }
        final Crownfall5eSpellCatalog.Spell oldSpell=Crownfall5eSpellCatalog.find(commands.get(2));
        final Crownfall5eSpellCatalog.Spell newSpell=Crownfall5eSpellCatalog.find(commands.get(3));
        if(oldSpell==null || newSpell==null)
        { mob.tell("Both spells must be in the mapped Crownfall 5e catalog. Use 5E SPELL LIST."); return; }
        if(!Crownfall5eKnownSpells.replace(mob,className,r.level,oldSpell.id,newSpell.id))
        { mob.tell("Replacement denied. Check class access, spell level, invocation prerequisites, and your replacement allowance for this level."); return; }
        mob.tell("Known spell replaced: "+oldSpell.name+" -> "+newSpell.name+".");
    }

    private void unprepareSpell(final MOB mob, final List<String> commands)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        if(commands.size()<3) { mob.tell("Usage: 5E UNPREPARE <ability ID>"); return; }
        final String className=r.characterClass.name();
        if(!Crownfall5ePreparedSpells.isPreparedCaster(className))
        { mob.tell("Prepared-spell selection is currently implemented for Cleric, Druid, Paladin, and Wizard."); return; }
        synchronized(mob)
        {
            if(Crownfall5ePreparedSpells.count(mob)<=Crownfall5ePreparedSpells.capacity(className,r.level))
                mob.tell("Use 5E REST LONG SWAP <old ID> <new ID> to change your prepared list.");
            else if(!Crownfall5ePreparedSpells.unprepare(mob,commands.get(2)))
                mob.tell("That spell is not currently prepared.");
            else mob.tell("Excess prepared spell removed.");
        }
    }

    private void showSpellStats(final MOB mob)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        final String cls=Crownfall5eThirdCaster.spellClass(mob,r);
        final int stat=Crownfall5eSpellcasting.abilityStat(cls);
        if(stat<0) { mob.tell("Your 5e class does not have spellcasting."); return; }
        final int score=mob.charStats().getStat(stat);
        mob.tell("5e spellcasting ability: "+(stat==CharStats.STAT_INTELLIGENCE?"Intelligence":(stat==CharStats.STAT_WISDOM?"Wisdom":"Charisma")));
        mob.tell("Spell save DC: "+(Crownfall5eSpellcasting.spellSaveDC(cls,r.level,score)+Crownfall5eSorcerer2024.saveBonus(mob)));
        mob.tell("Spell attack bonus: +"+Crownfall5eSpellcasting.spellAttackBonus(cls,r.level,score));
        mob.tell("These are 5e reference values; CoffeeMud's native spell resistance and mana rules still apply.");
    }

    public boolean warMagicCast(final MOB mob, final List<String> commands)
    {
        return Crownfall5eEldritchKnight2024.replacing(mob) && castSpell(mob,commands,true);
    }

    private boolean castSpell(final MOB mob, final List<String> commands, final boolean warMagic)
    {
        if(!Crownfall5eInitiative.allowAction(mob)) return false;
        if(Crownfall5eCleric2024.heavyArmorBlocksSpells(mob))
        { mob.tell("Your Heavy armor requires Protector training to cast."); return false; }
        if(Crownfall5eWizard2024.armorBlocksSpells(mob))
        { mob.tell("Wizards lack training with your worn armor or shield. Remove it to cast."); return false; }
        if(Crownfall5eConcentration.isCastingRitual(mob))
        { mob.tell("Finish or cancel your ritual before casting another spell."); return false; }
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return false;
        if(Crownfall5ePsiWarrior2024.level(mob)>=18 && commands.size()>=4
            && (commands.get(3).equalsIgnoreCase(Crownfall5ePsiMotion.SPELL) || commands.get(3).equalsIgnoreCase("Spell_ForcefulHand")))
        {
            final String result=commands.get(2).equalsIgnoreCase("FREE") || commands.get(2).equals("0")
                ?psiMotion(mob,commands.subList(4,commands.size()),true):"Use 5E PSI TELEKINESIS or 5E CAST FREE for Telekinetic Master.";
            if(result!=null) mob.tell(result);
            return false;
        }
        final boolean knight=Crownfall5eEldritchKnight2024.level(mob)>0;
        final boolean trickster=Crownfall5eArcaneTrickster2024.level(mob)>0;
        final String spellClass=Crownfall5eThirdCaster.spellClass(mob,r);
        if(!Crownfall5eSpellcasting.isSpellcastingClass(spellClass))
        { mob.tell("Your 5e class does not have spellcasting."); return false; }
        if(commands.size()<4)
        { mob.tell("Usage: 5E CAST <slot level|0 for cantrip> <ability ID> [target arguments]"); return false; }
        if(Crownfall5eWildMagic2024.pending(mob))
        { mob.tell("Choose your Controlled Chaos result with 5E WILD PICK before casting again."); return false; }
        final String requested=commands.get(3);
        final Crownfall5eSpellCatalog.Spell spell=Crownfall5eSpellCatalog.find(requested);
        if(spell==null)
        { mob.tell("That ability is not yet in the Crownfall 5e spell catalog. Use 5E SPELL LIST to see supported spells."); return false; }
        if(!Crownfall5eSpellThief.allowCasting(mob,spell.id)) return false;
        if((knight && !Crownfall5eEldritchKnight2024.knows(mob,spell))
            || (trickster && !Crownfall5eArcaneTrickster2024.knows(mob,spell) && !Crownfall5eSpellThief.prepared(mob,spell)))
        { mob.tell("Select this Wizard spell before casting it. Use 5E LEARN or 5E PREPARE."); return false; }
        if(!Crownfall5eDruid2024.canCastShaped(mob,spell))
        { mob.tell("You cannot cast that spell in Wild Shape. Beast Spells unlocks at Druid level 18."); return false; }
        if(Crownfall5eDruid2024.armorBlocksSpells(mob))
        { mob.tell("You lack training with your worn armor."); return false; }
        if(spell.id.equals(Crownfall5eArchfey2024.MISTY))
        {
            final String result=(knight || trickster)
                ?Crownfall5eEldritchKnight2024.mistyStep(mob,featureSlot(commands.get(2)),
                    commands.size()==6?knightSteps(commands.get(4),commands.get(5)):0)
                :Crownfall5eArchfey2024.cast(mob,commands.get(2),commands.subList(4,commands.size()));
            if(result!=null) mob.tell(result);
            return false;
        }
        final boolean freeRequested=commands.get(2).equalsIgnoreCase("FREE");
        final boolean eyeCast=freeRequested && Crownfall5eDiviner2024.freeSight(mob,spell.id);
        final boolean phantasmalFree=freeRequested && Crownfall5eIllusionist2024.alwaysPrepared(mob,spell.id);
        final boolean freeDragon=freeRequested && Crownfall5eDraconic2024.DRAGON.equals(spell.id) && Crownfall5eDraconic2024.level(mob)>=18;
        final boolean draconicPrepared=r.characterClass==Crownfall5eCombat.CoreClass.SORCERER && Crownfall5eDraconic2024.alwaysPrepared(mob,spell.id);
        final boolean psionic=commands.get(2).equalsIgnoreCase("PSIONIC");
        if(psionic && !Crownfall5eAberrant2024.eligible(mob,spell))
        { mob.tell("Psionic Sorcery requires Aberrant Sorcerer level 6 and a leveled Psionic Spell."); return false; }
        final boolean originPrepared=Crownfall5eAberrant2024.alwaysPrepared(mob,spell.id) || Crownfall5eClockwork2024.prepared(mob,spell.id) || Crownfall5eFiend2024.prepared(mob,spell.id) || Crownfall5eArchfey2024.prepared(mob,spell.id)
            || Crownfall5eGreatOldOne2024.prepared(mob,spell.id) || Crownfall5eCelestial2024.prepared(mob,spell.id);
        final int slotLevel=(eyeCast || phantasmalFree || freeDragon || psionic)?spell.level:featureSlot(commands.get(2));
        if(spell.id.equals(Crownfall5eRanger2024.MARK) || spell.id.equals(Crownfall5ePaladin2024.STEED_SPELL)
        || spell.id.equals(Crownfall5ePaladin2024.SMITE_SPELL))
        {
            final String result;
            if(spell.id.equals(Crownfall5eRanger2024.MARK))
                result=Crownfall5eRanger2024.castMark(mob,classTarget(mob,String.join(" ",commands.subList(4,commands.size()))),slotLevel,false);
            else if(spell.id.equals(Crownfall5ePaladin2024.STEED_SPELL))
                result=Crownfall5ePaladin2024.findSteed(mob,slotLevel);
            else result=slotLevel<0?"Use a spell slot or FREE.":Crownfall5eDivineSmite.ready(mob,slotLevel);
            if(result!=null) mob.tell(result);
            return false;
        }
        if(slotLevel<0 || (freeRequested && !eyeCast && !phantasmalFree && !freeDragon))
        { mob.tell("Spell-slot level must be 0 for a cantrip or 1 to 9 for a leveled spell."); return false; }
        if(spell.id.equals(Crownfall5eAbjurer2024.COUNTER))
        { mob.tell("Set the Counterspell reaction with 5E "+(knight?"KNIGHT":trickster?"SPELLTHIEF":"ABJURER")+" COUNTER <caster>."); return false; }
        if(knight && spell.id.equals("Spell_Shield"))
        { mob.tell("Use 5E KNIGHT SHIELD ON to ready the Shield reaction."); return false; }
        if(spell.castingTime.equals("Reaction") && Crownfall5eInitiative.enrolled(mob))
        { mob.tell(spell.name+" needs a reaction trigger. Its trigger is not connected in Crownfall initiative."); return false; }
        final boolean tome=r.characterClass==Crownfall5eCombat.CoreClass.WARLOCK && Crownfall5eInvocations.tomeGrants(mob,spell.id);
        if(!knight && !trickster && !tome && !draconicPrepared && !originPrepared && !Crownfall5eIllusionist2024.alwaysPrepared(mob,spell.id)
            && !Crownfall5eBardFeatures.spellList(r.characterClass.name(),r.level,spell))
        { mob.tell("Your 5e class does not have access to "+spell.name+"."); return false; }
        if(!tome && !draconicPrepared && !originPrepared && Crownfall5eKnownSpells.isKnownCaster(r.characterClass.name()) && !Crownfall5eKnownSpells.knows(mob,spell.id))
        { mob.tell(spell.name+" is not recorded as one of your known spells. Use 5E LEARN only when the DM awards it."); return false; }
        final String className=r.characterClass.name();
        final boolean wizard=r.characterClass==Crownfall5eCombat.CoreClass.WIZARD;
        if(wizard && spell.level==0 && !Crownfall5eWizardSpellbook.knowsCantrip(mob,spell.id)
            && !Crownfall5eIllusionist2024.grantsCantrip(mob,spell.id))
        { mob.tell("Choose this Wizard cantrip before casting it. Use 5E LEARN or your long-rest cantrip swap."); return false; }
        final boolean breakerPrepared=wizard && Crownfall5eAbjurer2024.alwaysPrepared(mob,spell.id);
        final boolean phantomPrepared=wizard && Crownfall5eIllusionist2024.alwaysPrepared(mob,spell.id);
        if(wizard && spell.level>0 && !eyeCast && !breakerPrepared && !phantomPrepared && !Crownfall5eWizardSpellbook.knows(mob,spell.id))
        { mob.tell(spell.name+" must be in your Wizard spellbook."); return false; }
        if(spell.level>0 && Crownfall5ePreparedSpells.isPreparedCaster(className)
            && !Crownfall5ePreparedSpells.isPrepared(mob,spell.id)
            && !eyeCast && !breakerPrepared && !phantomPrepared && !Crownfall5eWizardCapstones.alwaysPrepared(mob,className,r.level,spell.id))
        { mob.tell(spell.name+" is not prepared. Use 5E PREPARE "+spell.id+" first."); return false; }
        if(slotLevel<spell.level || slotLevel>9)
        { mob.tell(spell.name+" requires a level "+spell.level+" slot or higher. Use 0 only for cantrips."); return false; }
        if(spell.level==0 && slotLevel!=0)
        { mob.tell("Cantrips are cast at will: use 5E CAST 0 "+spell.id+"."); return false; }
        final boolean hasMeta=commands.size()>4 && commands.get(4).equalsIgnoreCase("META");
        if(hasMeta && commands.size()<6) { mob.tell("Specify Metamagic options after META."); return false; }
        final List<String> spellArgs=new ArrayList<>(commands.subList(hasMeta?6:4,commands.size()));
        final Crownfall5eMetamagic.Plan metamagic;
        final Crownfall5eEvoker2024.Cast evoker;
        final Crownfall5eIllusionist2024.Cast illusion;
        final Crownfall5eDraconic2024.Cast draconic;
        final Crownfall5eGreatOldOne2024.Cast greatOldOne;
        try
        {
            greatOldOne=Crownfall5eGreatOldOne2024.plan(mob,spell,slotLevel,spellArgs);
            metamagic=Crownfall5eMetamagic.plan(mob,spell,hasMeta?commands.get(5):null);
            evoker=Crownfall5eEvoker2024.cast(mob,spell,slotLevel,spellArgs);
            draconic=Crownfall5eDraconic2024.cast(mob,spell,freeDragon,spellArgs);
            illusion=Crownfall5eIllusionist2024.cast(mob,spell,slotLevel,phantasmalFree,draconic.brief,spellArgs);
        }
        catch(final IllegalArgumentException invalid) { mob.tell(invalid.getMessage()); return false; }
        final boolean dispelBonus=breakerPrepared && (spellArgs.isEmpty() || !spellArgs.get(0).equalsIgnoreCase("ACTION"));
        if(breakerPrepared && !dispelBonus) spellArgs.remove(0);
        final boolean wizardFreeCast=!eyeCast && !evoker.overchannel() && Crownfall5eWizardCapstones.isFreeCast(mob,spell.id,spell.level,
            r.characterClass.name(),r.level) && slotLevel==spell.level;
        final boolean freeSignature=wizardFreeCast && spell.level==3;
        final boolean usesSlot=spell.level>0 && !wizardFreeCast && !eyeCast && !phantasmalFree && !freeDragon && !psionic;
        final int recoverSlot;
        if(spell.divination && spellArgs.size()>=2 && spellArgs.get(spellArgs.size()-2).equalsIgnoreCase("RECOVER"))
        {
            recoverSlot=featureSlot(spellArgs.get(spellArgs.size()-1));
            if(!usesSlot || recoverSlot<1 || Crownfall5eDiviner2024.recovery(mob,spell,slotLevel,recoverSlot)==0)
            { mob.tell("Expert Divination requires an expended slot of level 5 or lower and below the paid slot."); return false; }
            spellArgs.subList(spellArgs.size()-2,spellArgs.size()).clear();
        }
        else recoverSlot=0;
        final Crownfall5eAbjurer2024.Cast abjurer=Crownfall5eAbjurer2024.cast(mob,spell,slotLevel,usesSlot);
        final boolean pact=r.characterClass==Crownfall5eCombat.CoreClass.WARLOCK;
        if(usesSlot && pact)
        {
            final int pactLevel=Crownfall5eSpellSlots.warlockPactSlotLevel(r.level);
            if(slotLevel!=pactLevel)
            { mob.tell("Your Warlock Pact Magic slots are all level "+pactLevel+". Cast this spell using 5E CAST "+pactLevel+" "+spell.id+"."); return false; }
        }
        Ability selected=null;
        for(final Enumeration<Ability> e=mob.allAbilities();e.hasMoreElements();)
        {
            final Ability a=e.nextElement();
            if(Crownfall5eSpellcasting.isSpellAbility(a) && a.ID().equalsIgnoreCase(requested))
            { selected=a; break; }
        }
        final boolean warlockSpell=Crownfall5eWarlockSpells.isMapped(spell.id);
        final boolean hand=Crownfall5eArcaneTrickster2024.HAND.equals(spell.id);
        final boolean custom=warlockSpell || spell.id.equals(Crownfall5eCleric2024.FLAME) || spell.id.equals(Crownfall5eDruid2024.WISP);
        final boolean secret=r.characterClass==Crownfall5eCombat.CoreClass.BARD && !spell.availableTo("BARD");
        final boolean granted=Crownfall5eCleric2024.grantsCantrip(mob,spell.id) || Crownfall5eDruid2024.grantsCantrip(mob,spell.id);
        if(selected==null && (wizard || knight || trickster || draconicPrepared || originPrepared || secret || granted || tome || spell.id.equals("Spell_CrownfallEldritchBlast")))
        {
            selected=CMClass.getAbility(Crownfall5eArchfey2024.nativeId(spell.id));
            if(selected!=null) selected.setProficiency(100);
        }
        if(hand) selected=new Spell_CrownfallMageHand();
        if(illusion.custom()) selected=illusion.castingAbility();
        final Crownfall5eCelestialSpells celestial=Crownfall5eCelestialSpells.create(spell.id);
        if(celestial!=null) selected=celestial;
        if(Crownfall5eClockwork2024.AID.equals(spell.id)) selected=Crownfall5eClockwork2024.aidTool(slotLevel);
        if(Crownfall5ePsionicSpell.mapped(spell.id)) selected=Crownfall5ePsionicSpell.create(spell.id,spell.name);
        if(Crownfall5eDraconic2024.ORB.equals(spell.id) || Crownfall5eDraconic2024.BREATH.equals(spell.id)) selected=new Crownfall5eDraconicSpells(Crownfall5eDraconic2024.BREATH.equals(spell.id));
        if(selected==null && !custom)
        { mob.tell("You must know the mapped CoffeeMud ability "+requested+" before casting it."); return false; }
        final Ability castingAbility=selected;
        final boolean cureWounds=spell.id.equals("Prayer_CureLight");
        final Crownfall5eWildSurges.Cast wildCast=Crownfall5eWildSurges.cast(mob);
        final java.util.function.BooleanSupplier invoke=()->greatOldOne.invoke(castingAbility,()->wildCast.invoke(()->abjurer.invoke(castingAbility,()->evoker.invoke(()->metamagic.invoke(
            ()->draconic.invoke(()->illusion.invoke(()->illusion.custom()
                ? (draconic.brief?illusion.create(castingAbility):Crownfall5eConcentration.invoke(mob,spell,()->illusion.create(castingAbility)))
                : invokeMapped(mob,r,spell,castingAbility,spellArgs,slotLevel,false))))))));
        final CastResult result;
        final boolean breathBonus=Crownfall5eDraconic2024.BREATH.equals(spell.id);
        final boolean wildBonus=Crownfall5eWildSurges.quick(mob) && (spell.castingTime.equals("Action") || spell.castingTime.equals("Action or ritual"));
        final boolean handBonus=hand && trickster && !spellArgs.isEmpty() && spellArgs.get(0).equalsIgnoreCase("BONUS");
        if(handBonus) spellArgs.remove(0);
        final Cost cost=handBonus || dispelBonus || illusion.bonus() || wildBonus || metamagic.quickened() || spell.castingTime.equals("Bonus action") ? Cost.BONUS : Cost.MAGIC;
        try(final Use use=warMagic?null:Crownfall5eInitiative.reserve(mob,cost,true))
        {
            if(warMagic && cost!=Cost.MAGIC) return false;
            if(!warMagic && (!metamagic.actionAvailable(use) || (warlockSpell && !Crownfall5eWarlockSpells.bonusAvailable(mob,use))
                || (handBonus && !Crownfall5eArcaneTrickster2024.bonusAvailable(mob,use))
                || !illusion.bonusAvailable(use)
                || ((breathBonus || wildBonus) && !Crownfall5eDraconic2024.bonusAvailable(mob,use))
                || (dispelBonus && !Crownfall5eAbjurer2024.bonusAvailable(mob,use)))) return false;
            final java.util.function.BooleanSupplier authorized=()->Crownfall5eInitiative.invokeSpell(mob,
                ()->Crownfall5eSpellThief.invoke(mob,spell,psionic?spell.level:slotLevel,castingAbility,
                    ()->knight?Crownfall5eEldritchKnight2024.invoke(mob,invoke)
                        :trickster?Crownfall5eArcaneTrickster2024.invoke(mob,invoke)
                        :psionic?Crownfall5eAberrant2024.cast(mob,spell,invoke):invoke.getAsBoolean()));
            result=usesSlot
                ? Crownfall5eSpellSlots.castWithSlot(mob,spellClass,r.level,slotLevel,authorized)
                : ((freeSignature?Crownfall5eWizardCapstones.castSignature(mob,spell.id,authorized):authorized.getAsBoolean())
                    ? CastResult.CAST : CastResult.INVOKE_FAILED);
            if(!warMagic && (result==CastResult.CAST || result==CastResult.SPEND_FAILED || abjurer.retainedSlot()))
            {
                if(handBonus) Crownfall5eArcaneTrickster2024.spendBonus(mob,use);
                else if(illusion.bonus()) illusion.spendBonus(use);
                else if(breathBonus || wildBonus) Crownfall5eDraconic2024.spendBonus(mob,use);
                else if(dispelBonus) Crownfall5eAbjurer2024.spendBonus(mob,use);
                else if(warlockSpell) Crownfall5eWarlockSpells.spendBonus(mob,use);
                else metamagic.spendAction(use);
            }
        }
        if(result==CastResult.NOT_YOUR_TURN)
        { mob.tell("Wait for your Crownfall turn."); return false; }
        if(result==CastResult.TURN_LIMIT)
        {
            mob.tell("You can expend only one spell slot to cast a spell per turn. "
                +(Crownfall5eInitiative.enrolled(mob) ? "Wait for your next turn." : "Wait for the next six-second window."));
            return false;
        }
        if(result==CastResult.NO_SLOT)
        {
            if(pact) mob.tell("You have no Pact Magic slots remaining. Recover them with a short or long rest.");
            else mob.tell("You do not have an available level "+slotLevel+" spell slot.");
            return false;
        }
        if(result==CastResult.INVOKE_FAILED)
        {
            if(abjurer.interrupted()) mob.tell("Counterspell interrupts your casting. No 5e spell slot was spent.");
            else if(abjurer.retainedSlot()) mob.tell("Spell Breaker preserves your Dispel Magic slot.");
            else mob.tell("The ability did not successfully invoke; no 5e spell slot was spent.");
            return false;
        }
        illusion.complete(usesSlot && result==CastResult.CAST);
        if(usesSlot && result==CastResult.CAST)
        {
            Crownfall5eAbjurer2024.onSlotCast(mob,spell,slotLevel);
            Crownfall5eDiviner2024.onSlotCast(mob,spell,slotLevel,recoverSlot);
        }
        Crownfall5eWarlock2024.interrupt(mob);
        if(spell.level>0) Crownfall5eRest.cast(mob,castingAbility);
        if(usesSlot)
        {
            if(result==CastResult.SPEND_FAILED)
                mob.tell("WARNING: the spell invoked, but its 5e slot could not be recorded. Contact an administrator.");
            else if(pact)
                mob.tell("Warlock Pact Magic slot expended. Remaining: "+Crownfall5eSpellSlots.currentPactSlots(mob,"WARLOCK",r.level)+"/"+Crownfall5eSpellSlots.warlockPactSlotCount(r.level)+".");
            else mob.tell("5e level "+slotLevel+" spell slot expended.");
        }
        else if(spell.level==0) mob.tell("You cast the cantrip without expending a 5e spell slot.");
        if(eyeCast) mob.tell("The Third Eye casts See Invisibility without expending a spell slot.");
        if(psionic) mob.tell("Psionic Sorcery spends "+spell.level+" Sorcery Point(s) without expending a spell slot.");
        if(phantasmalFree) mob.tell("Phantasmal Creatures casts "+spell.name+" without expending a spell slot.");
        if(freeDragon) mob.tell("Dragon Companion casts Summon Dragon without expending a spell slot.");
        if(draconic.brief) mob.tell("The dragon lasts one minute without concentration.");
        if(wizardFreeCast) mob.tell("Wizard capstone: "+spell.name+" was cast without expending a spell slot.");
        if(slotLevel>spell.level && !Crownfall5eIllusionist2024.summon(spell.id) && !warlockSpell && !cureWounds && !spell.resolvedDamage && !("SORCERER".equals(r.characterClass.name()) && spell.id.equals("Spell_Invisibility")))
            mob.tell("The selected higher-level slot is tracked, but CoffeeMud's native spell effect is not yet scaled for upcasting.");
        mob.tell("Native CoffeeMud mana costs and resistance rules still apply. Only spells in the current mapped catalog are accepted.");
        evoker.complete();
        Crownfall5eClockwork2024.onCast(mob);
        Crownfall5eWildSurges.action(mob);
        Crownfall5eArchfey2024.breakInvisibility(mob);
        if(usesSlot && result==CastResult.CAST && spell.availableTo("SORCERER")) Crownfall5eWildMagic2024.onSlotCast(mob);
        if(usesSlot && result==CastResult.CAST && cost==Cost.MAGIC) Crownfall5eArchfey2024.onSlottedAction(mob,spell,castingAbility);
        return true;
    }

    private boolean invokeMapped(final MOB mob, final Record record, final Crownfall5eSpellCatalog.Spell spell,
                                 final Ability ability, final List<String> args, final int slot, final boolean intervention)
    {
        final String cls=Crownfall5eThirdCaster.spellClass(mob,record);
        final int score=mob.charStats().getStat(Crownfall5eSpellcasting.abilityStat(cls));
        if(spell.id.equals(Crownfall5eArcaneTrickster2024.HAND)) return Crownfall5eArcaneTrickster2024.castHand(mob,ability,args);
        if(spell.id.equals(Crownfall5eWarlockSpells.HEX))
            return Crownfall5eWarlockSpells.applyHex(mob,args.size()<2?null:classTarget(mob,String.join(" ",args.subList(1,args.size()))),
                slot,args.isEmpty()?"":args.get(0));
        if(spell.id.equals(Crownfall5eWarlockSpells.AGATHYS))
        {
            if(!args.isEmpty() && (args.size()!=1 || !args.get(0).equalsIgnoreCase("SELF")))
            { mob.tell("Armor of Agathys targets only yourself."); return false; }
            return Crownfall5eWarlockSpells.armor(mob,slot);
        }
        if(spell.id.equals(Crownfall5eGreatOldOne2024.SUMMON) && Crownfall5eGreatOldOne2024.briefSummon(mob))
            return ability.invoke(mob,args,null,intervention,0);
        return Crownfall5eConcentration.invoke(mob,spell,()->{
            if(spell.id.equals(Crownfall5eDruid2024.WISP))
                return Crownfall5eDruid2024.starryWisp(mob,classTarget(mob,String.join(" ",args)),cls,record.level);
            if(spell.id.equals(Crownfall5eCleric2024.FLAME))
                return Crownfall5eCleric2024.sacredFlame(mob,classTarget(mob,String.join(" ",args)),record.level,cls.equals("CLERIC"));
            if(ability instanceof Prayer_CureLight)
                return ((Prayer_CureLight)ability).invokeCrownfall(mob,args,slot,score,intervention);
            final int dc=Crownfall5eSpellcasting.spellSaveDC(cls,record.level,score)+Crownfall5eSorcerer2024.saveBonus(mob);
            final int attack=Crownfall5eSpellcasting.spellAttackBonus(cls,record.level,score);
            if(Crownfall5eClockwork2024.AID.equals(spell.id)) return Crownfall5eClockwork2024.aid(mob,ability,args,slot);
            if(ability instanceof Crownfall5eCelestialSpells) return ((Crownfall5eCelestialSpells)ability).cast(mob,args,slot,dc,attack);
            if(Crownfall5eCelestial2024.REVIVIFY.equals(spell.id)) return Crownfall5eCelestialSpells.revivify(mob,ability,args,intervention);
            if(ability instanceof Crownfall5ePsionicSpell) return ((Crownfall5ePsionicSpell)ability).invokeCrownfall(mob,args,slot,record.level,dc);
            if(ability instanceof Crownfall5eDraconicSpells)
                return Crownfall5eDraconic2024.BREATH.equals(spell.id)?((Crownfall5eDraconicSpells)ability).breathe(mob,args,slot,dc)
                    :((Crownfall5eDraconicSpells)ability).orb(mob,args,slot,attack);
            if(ability instanceof Spell_DispelMagic && Crownfall5eAbjurer2024.level(mob)>0)
                return ((Spell_DispelMagic)ability).invokeCrownfall(mob,args,slot,record.level,score);
            if(ability instanceof Spell_BurningHands)
                return ((Spell_BurningHands)ability).invokeCrownfall(mob,args,slot,dc);
            if(ability instanceof Spell_Fireball)
                return ((Spell_Fireball)ability).invokeCrownfall(mob,args,slot,dc);
            if(ability instanceof Spell_Frost)
                return ((Spell_Frost)ability).invokeCrownfall(mob,args,record.level,attack);
            if(ability instanceof Spell_MagicMissile)
                return ((Spell_MagicMissile)ability).invokeCrownfall(mob,args,slot);
            if(ability instanceof Spell_CrownfallAcidSplash)
                return ((Spell_CrownfallAcidSplash)ability).invokeCrownfall(mob,args,record.level,dc);
            if(ability instanceof Spell_CrownfallThunderwave)
                return ((Spell_CrownfallThunderwave)ability).invokeCrownfall(mob,args,slot,dc);
            if(ability instanceof Spell_CrownfallScorchingRay)
                return ((Spell_CrownfallScorchingRay)ability).invokeCrownfall(mob,args,slot,attack);
            if(ability instanceof Spell_CrownfallShatter)
                return ((Spell_CrownfallShatter)ability).invokeCrownfall(mob,args,slot,dc);
            if(ability instanceof Spell_CrownfallConeOfCold)
                return ((Spell_CrownfallConeOfCold)ability).invokeCrownfall(mob,args,slot,dc);
            if(ability instanceof Spell_CrownfallEldritchBlast)
                return ((Spell_CrownfallEldritchBlast)ability).invokeCrownfall(mob,args,record.level,score);
            if(ability instanceof Spell_ShockingGrasp)
                return ((Spell_ShockingGrasp)ability).invokeCrownfall(mob,args,record.level,attack);
            if(cls.equals("SORCERER") && spell.id.equals("Spell_Invisibility") && (slot>2 || Crownfall5eMetamagic.twinned(mob)))
                return castInvisibility(mob,ability,args,slot-1+(Crownfall5eMetamagic.twinned(mob)?1:0));
            if(spell.id.equals(Crownfall5eDiviner2024.SEE_INVISIBILITY))
            {
                if(!ability.invoke(mob,args,null,intervention,0)) return false;
                final Ability sight=mob.fetchEffect(spell.id);
                if(sight==null) return false;
                sight.setStat("TICKDOWN",Long.toString((3600000L+CMProps.getTickMillis()-1)/CMProps.getTickMillis()));
                return true;
            }
            if(spell.id.equals(Crownfall5eArchfey2024.PERSON))
            {
                final MOB target=classTarget(mob,String.join(" ",args));
                if(!Crownfall5eArchfey2024.humanoid(target))
                { mob.tell("Choose a humanoid target for Dominate Person."); return false; }
                return ability.invoke(mob,args,target,intervention,0);
            }
            final boolean invoked=ability.invoke(mob,args,null,intervention,0);
            if(invoked && spell.id.equals("Spell_HearThoughts")) Crownfall5eAberrant2024.focusThoughts(mob);
            if(invoked && spell.concentrationSeconds>0 && (Crownfall5eFiend2024.prepared(mob,spell.id)
                || Crownfall5eArchfey2024.prepared(mob,spell.id) || Crownfall5eGreatOldOne2024.prepared(mob,spell.id) || Crownfall5eCelestial2024.prepared(mob,spell.id)) && mob.location()!=null)
                for(final Enumeration<Ability> effects=mob.location().effects();effects.hasMoreElements();)
                {
                    final Ability effect=effects.nextElement();
                    if(effect.invoker()==mob && effect.ID().equals(spell.id)) Crownfall5eConcentration.effectAttached(effect);
                }
            return invoked;
        });
    }

    private boolean castInvisibility(final MOB caster, final Ability ability, final List<String> args, final int maximum)
    {
        final Set<MOB> targets=new java.util.LinkedHashSet<>();
        final String text=String.join(" ",args);
        if(text.isEmpty()) targets.add(caster);
        else for(final String name:text.split("\\+",-1))
        {
            final MOB target=name.trim().isEmpty()?null:classTarget(caster,name.trim());
            if(target==null || target.amDead() || target.location()!=caster.location()
            || (target!=caster && (!Crownfall5eSpellcasting.inSpellRange(caster,target,0) || !CMLib.flags().canBeSeenBy(target,caster))))
            {
                caster.tell("Choose living targets within touch range separated by +.");
                return false;
            }
            targets.add(target);
        }
        if(targets.size()>maximum || (Crownfall5eMetamagic.twinned(caster) && targets.size()<2))
        {
            caster.tell("Choose "+(Crownfall5eMetamagic.twinned(caster)?"at least two and ":"")+"up to "+maximum+" target(s).");
            return false;
        }
        boolean applied=false;
        for(final MOB target:targets)
        {
            if(!ability.invoke(caster,new ArrayList<>(),target,applied,0))
            {
                if(!applied) return false;
            }
            else applied=true;
        }
        return applied;
    }

    private void spendSpellSlot(final MOB mob, final List<String> commands)
    {
        final Record r=requireCharacter(mob);
        if(r.characterClass==null) return;
        if(commands.size()<3) { mob.tell("Usage: 5E SLOT <spell level 1-9|PACT>"); return; }
        if(commands.get(2).equalsIgnoreCase("PACT"))
        {
            if(r.characterClass!=Crownfall5eCombat.CoreClass.WARLOCK)
            { mob.tell("Pact Magic is available only to Warlocks."); return; }
            if(!Crownfall5eSpellSlots.spendPactSlot(mob,"WARLOCK",r.level))
            { mob.tell("You have no Pact Magic slots remaining."); return; }
            mob.tell("You expend one Warlock Pact Magic slot. Remaining: "+Crownfall5eSpellSlots.currentPactSlots(mob,"WARLOCK",r.level)+"/"+Crownfall5eSpellSlots.warlockPactSlotCount(r.level)+".");
            return;
        }
        final int slotLevel;
        try { slotLevel=Integer.parseInt(commands.get(2)); }
        catch(final NumberFormatException e) { mob.tell("Spell-slot level must be a number from 1 to 9."); return; }
        if(!Crownfall5eSpellSlots.spend(mob,r.characterClass.name(),r.level,slotLevel))
        { mob.tell("No available spell slot at that level for your class and 5e level."); return; }
        mob.tell("You expend one level "+slotLevel+" spell slot. No spell is cast; this command only tracks slot expenditure.");
    }

    private void showSheet(final MOB mob)
    {
        final Record record = Crownfall5eCharacterData.load(mob);
        if(record.characterClass == null)
        {
            mob.tell("You have not created a Crownfall 5e character yet. Choose a class with: 5E CLASS <class>");
            return;
        }
        final int str = mob.charStats().getStat(CharStats.STAT_STRENGTH);
        final int dex = mob.charStats().getStat(CharStats.STAT_DEXTERITY);
        final int con = mob.charStats().getStat(CharStats.STAT_CONSTITUTION);
        final int intel = mob.charStats().getStat(CharStats.STAT_INTELLIGENCE);
        final int wis = mob.charStats().getStat(CharStats.STAT_WISDOM);
        final int cha = mob.charStats().getStat(CharStats.STAT_CHARISMA);
        final int hp = Crownfall5eCombat.maximumHitPoints(record.characterClass.name(), record.level, con)+Crownfall5eDraconic2024.bonusHP(mob);
        final StringBuilder out = new StringBuilder();
        out.append("^H--- CROWNFALL 5E CHARACTER SHEET ---^N\n");
        out.append("Class: ").append(record.characterClass.name()).append("\n");
        out.append("Level: ").append(record.level).append(" / 20\n");
        out.append("Experience: ").append(record.experience).append(" XP\n");
        out.append("Proficiency bonus: +").append(Crownfall5eCombat.proficiencyBonus(record.level)).append("\n");
        out.append("Hit die: d").append(record.characterClass.hitDie).append("\n");
        out.append("5e fixed-average HP estimate: ").append(hp).append("\n");
        out.append("CoffeeMud maximum HP: ").append(mob.maxState().getHitPoints()).append("\n");
        out.append("Unspent ability improvements: ").append(record.pendingAbilityImprovements).append("\n");
        out.append("Ability scores (CoffeeMud current stats):\n");
        appendAbility(out, "STR", str);
        appendAbility(out, "DEX", dex);
        appendAbility(out, "CON", con);
        appendAbility(out, "INT", intel);
        appendAbility(out, "WIS", wis);
        appendAbility(out, "CHA", cha);
        out.append("^H------------------------------------^N\n");
        out.append("Note: HP is an estimate only; native CoffeeMud HP/level are not changed yet.");
        mob.tell(out.toString());
    }

    /** Apply fixed-average HP for newly earned levels exactly once. */
    private int applyLevelUpHitPoints(final MOB mob, final Record record)
    {
        final int from=Math.max(1,Math.min(record.level,record.hitPointLevelApplied));
        final int levels=Math.max(0,record.level-from);
        if(levels==0)
        {
            Crownfall5eCharacterData.setHitPointLevelApplied(mob,record.level);
            return 0;
        }
        final int con=mob.charStats().getStat(CharStats.STAT_CONSTITUTION);
        final int perLevel=Crownfall5eCombat.hitPointGainPerLevel(record.characterClass,con);
        final int gain=levels*perLevel;
        mob.baseState().setHitPoints(Math.max(1,mob.baseState().getHitPoints()+gain));
        mob.recoverMaxState();
        mob.curState().adjHitPoints(gain,mob.maxState());
        Crownfall5eCharacterData.setHitPointLevelApplied(mob,record.level);
        return gain;
    }

    private void spendAbilityImprovement(final MOB mob, final List<String> commands)
    {
        final Record record=Crownfall5eCharacterData.load(mob);
        if(record.characterClass==null)
        {
            mob.tell("Choose your 5e class first with 5E CLASS <class>.");
            return;
        }
        if(record.pendingAbilityImprovements<=0)
        {
            mob.tell("You have no unspent ability improvements. They are earned at class-specific levels.");
            return;
        }
        final int[] abilities=new int[2];
        final int[] increases=new int[2];
        int slots=0;
        if(commands.size()==4)
        {
            abilities[0]=abilityCode(commands.get(2));
            increases[0]=parseIncrease(commands.get(3));
            slots=1;
        }
        else if(commands.size()==6)
        {
            abilities[0]=abilityCode(commands.get(2));
            increases[0]=parseIncrease(commands.get(3));
            abilities[1]=abilityCode(commands.get(4));
            increases[1]=parseIncrease(commands.get(5));
            slots=2;
        }
        else
        {
            mob.tell("Usage: 5E ASI STR 2  OR  5E ASI STR 1 DEX 1. Scores normally cap at 20; a level-20 Barbarian can raise STR/CON to 24.");
            return;
        }
        if((abilities[0]<0)||(increases[0]<1)||(increases[0]>2)
            ||((slots==2)&&((abilities[1]<0)||(increases[1]!=1)||(increases[0]!=1)||(abilities[0]==abilities[1]))))
        {
            mob.tell("Invalid ASI. Use one +2 increase or two different +1 increases.");
            return;
        }
        final int oldCon=Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_CONSTITUTION));
        for(int i=0;i<slots;i++)
        {
            final int current=mob.baseCharStats().getStat(abilities[i]);
            final int cap=Crownfall5ePrimalChampion.abilityScoreCap(record.characterClass.name(),record.level,abilities[i]);
            if(current+increases[i]>cap)
            {
                mob.tell("That increase would raise an ability score above its cap of "+cap+".");
                return;
            }
        }
        for(int i=0;i<slots;i++)
            mob.baseCharStats().setStat(abilities[i],mob.baseCharStats().getStat(abilities[i])+increases[i]);
        mob.recoverCharStats();
        final int newCon=Crownfall5eCombat.abilityModifier(mob.charStats().getStat(CharStats.STAT_CONSTITUTION));
        final int hpAdjustment=(newCon-oldCon)*record.level;
        if(hpAdjustment!=0)
        {
            final int newBase=Math.max(1,mob.baseState().getHitPoints()+hpAdjustment);
            final int actualDelta=newBase-mob.baseState().getHitPoints();
            mob.baseState().setHitPoints(newBase);
            mob.recoverMaxState();
            mob.curState().adjHitPoints(actualDelta,mob.maxState());
        }
        else
            mob.recoverMaxState();
        Crownfall5eCharacterData.setPendingAbilityImprovements(mob,record.pendingAbilityImprovements-1);
        mob.tell("Ability improvement applied. Remaining choices: " + (record.pendingAbilityImprovements-1) + ".");
        mob.tell("Your ability scores and derived modifiers have been recalculated.");
    }

    private int abilityCode(final String value)
    {
        if(value==null) return -1;
        final String v=value.toUpperCase();
        if(v.equals("STR")||v.equals("STRENGTH")) return CharStats.STAT_STRENGTH;
        if(v.equals("DEX")||v.equals("DEXTERITY")) return CharStats.STAT_DEXTERITY;
        if(v.equals("CON")||v.equals("CONSTITUTION")) return CharStats.STAT_CONSTITUTION;
        if(v.equals("INT")||v.equals("INTELLIGENCE")) return CharStats.STAT_INTELLIGENCE;
        if(v.equals("WIS")||v.equals("WISDOM")) return CharStats.STAT_WISDOM;
        if(v.equals("CHA")||v.equals("CHARISMA")) return CharStats.STAT_CHARISMA;
        return -1;
    }

    private int parseIncrease(final String value)
    {
        try { return Integer.parseInt(value.replace("+","")); }
        catch(final Exception e) { return -1; }
    }

    private void appendAbility(final StringBuilder out, final String label, final int score)
    {
        final int mod = Crownfall5eCombat.abilityModifier(score);
        out.append("  ").append(label).append(" ").append(score).append(" (")
            .append(mod >= 0 ? "+" : "").append(mod).append(")\n");
    }

    @Override
    public boolean canBeOrdered()
    {
        return false;
    }

    /** Player-facing ability check. PROF/EXPERTISE are explicit until skill proficiencies are stored per character. */
    private void rollAbilityCheck(final MOB mob, final List<String> commands)
    {
        if(commands.size()<4)
        {
            mob.tell("Usage: 5E CHECK <STR|DEX|CON|INT|WIS|CHA> <DC> [PROF] [EXPERTISE] [ADV|DIS] [STROKE|TACTICAL]");
            return;
        }
        final Record record=Crownfall5eCharacterData.load(mob);
        if(record.characterClass==null) { mob.tell("Choose your 5e class first with 5E CLASS."); return; }
        final String ability=commands.get(2).toUpperCase();
        int stat;
        Crownfall5eCombat.Skill skill=null;
        if(ability.equals("STR")||ability.equals("STRENGTH")) stat=CharStats.STAT_STRENGTH;
        else if(ability.equals("DEX")||ability.equals("DEXTERITY")) stat=CharStats.STAT_DEXTERITY;
        else if(ability.equals("CON")||ability.equals("CONSTITUTION")) stat=CharStats.STAT_CONSTITUTION;
        else if(ability.equals("INT")||ability.equals("INTELLIGENCE")) stat=CharStats.STAT_INTELLIGENCE;
        else if(ability.equals("WIS")||ability.equals("WISDOM")) stat=CharStats.STAT_WISDOM;
        else if(ability.equals("CHA")||ability.equals("CHARISMA")) stat=CharStats.STAT_CHARISMA;
        else
        {
            try { skill=Crownfall5eCombat.Skill.valueOf(ability); }
            catch(final IllegalArgumentException invalid)
            { mob.tell("Choose STR, DEX, CON, INT, WIS, CHA, or a skill such as ATHLETICS."); return; }
            stat=skill.abilityCode;
        }
        final int dc;
        try { dc=Integer.parseInt(commands.get(3)); }
        catch(final NumberFormatException e) { mob.tell("The ability-check DC must be a number."); return; }
        if((dc<1)||(dc>50)) { mob.tell("The DC must be between 1 and 50."); return; }
        boolean proficient=false, expertise=false, advantage=false, disadvantage=false, useStroke=false, useTactical=false, primal=false;
        MOB socialTarget=null;
        for(int i=4;i<commands.size();i++)
        {
            final String option=commands.get(i).toUpperCase();
            if(option.equals("PRIMAL"))
            {
                if(primal || !Crownfall5eBarbarian2024.primalSkill(mob,skill))
                { mob.tell("PRIMAL requires a supported skill and an active Barbarian Rage."); return; }
                primal=true;
            }
            else if(option.equals("TRACKMARK"))
            {
                if(!Crownfall5eRanger2024.tracksQuarry(mob,skill))
                { mob.tell("TRACKMARK requires an active Hunter's Mark and a Perception or Survival check to find its target."); return; }
                advantage=true;
            }
            else if(option.equals("AGAINST"))
            {
                if(socialTarget!=null || i+1>=commands.size()
                    || (skill!=Crownfall5eCombat.Skill.PERSUASION && skill!=Crownfall5eCombat.Skill.DECEPTION
                        && skill!=Crownfall5eCombat.Skill.INTIMIDATION && skill!=Crownfall5eCombat.Skill.PERFORMANCE))
                { mob.tell("Use AGAINST <creature> with a social skill check."); return; }
                socialTarget=classTarget(mob,commands.get(++i));
                if(socialTarget==null || socialTarget==mob)
                { mob.tell("Choose another creature in this room for the social check."); return; }
            }
            else if(option.equals("TOOL"))
            {
                if(!Crownfall5eBattleMaster.toolProficient(mob))
                { mob.tell("Choose a Student of War tool proficiency first."); return; }
                proficient=true;
            }
            else if(option.equals("TACTICAL"))
            { if(useTactical||useStroke) { mob.tell("Choose one check recovery option."); return; } useTactical=true; }
            else if(option.equals("STROKE"))
            { if(useStroke||useTactical) { mob.tell("Choose one check recovery option."); return; } useStroke=true; }
            else if(option.equals("PROF")||option.equals("PROFICIENT"))
            { if(proficient) { mob.tell("PROF may only be specified once."); return; } proficient=true; }
            else if(option.equals("EXPERTISE"))
            { if(expertise) { mob.tell("EXPERTISE may only be specified once."); return; } proficient=true; expertise=true; }
            else if(option.equals("ADV")||option.equals("ADVANTAGE"))
            { if(advantage||disadvantage) { mob.tell("Choose ADV or DIS only once."); return; } advantage=true; }
            else if(option.equals("DIS")||option.equals("DISADVANTAGE"))
            { if(advantage||disadvantage) { mob.tell("Choose ADV or DIS only once."); return; } disadvantage=true; }
            else { mob.tell("Unknown check option: "+commands.get(i)+"."); return; }
        }
        if(primal) stat=CharStats.STAT_STRENGTH;
        advantage|=skill==Crownfall5eCombat.Skill.ATHLETICS && Crownfall5eChampion2024.athlete(mob);
        expertise|=Crownfall5eRanger2024.expertise(mob,skill) || Crownfall5eWizard2024.expertise(mob,skill);
        proficient|=expertise || Crownfall5eRanger2024.proficient(mob,skill) || Crownfall5eWizard2024.proficient(mob,skill);
        proficient|=Crownfall5eBarbarian2024.knowsSkill(mob,skill) || Crownfall5eBattleMaster.proficient(mob,skill)
            || Crownfall5eMercy2024.proficient(mob,skill);
        disadvantage|=com.planet_ink.coffee_mud.Libraries.Crownfall5eMartialConditions.poisoned(mob)
            || Crownfall5eBerserker2024.seesFearSource(mob) || Crownfall5ePaladin2024.seesFearSource(mob)
            || Crownfall5eWildSurges.afraid(mob) || Crownfall5eWarlockSpells.hexDisadvantage(mob,stat);
        advantage|=skill==Crownfall5eCombat.Skill.PERCEPTION && Crownfall5eWildSurges.perception(mob);
        advantage|=stat==CharStats.STAT_STRENGTH && Crownfall5eActiveFeatures.isRaging(mob);
        if(Crownfall5eFeyStep2024.charmedBy(socialTarget,mob))
        {
            advantage=true;
            mob.tell("The Charmed condition grants advantage on this social check.");
        }
        final int portent=Crownfall5eDiviner2024.replacement(mob,Crownfall5eDiviner2024.Test.CHECK);
        if(portent==0) advantage|=Crownfall5eWildMagic2024.takeTides(mob,Crownfall5eDiviner2024.Test.CHECK);
        if(portent==0 && Crownfall5eClockwork2024.balance(mob,advantage,disadvantage)) advantage=disadvantage=false;
        int first=portent==0?Crownfall5eClockwork2024.floor(mob,Crownfall5eCombat.rollD20(false,false)):portent;
        int second=(portent==0 && advantage!=disadvantage)?Crownfall5eClockwork2024.floor(mob,Crownfall5eCombat.rollD20(false,false)):0;
        if(portent==0 && Crownfall5eChampion2024.rerolls(mob,Crownfall5eChampion2024.Roll.CHECK))
        {
            if(second==0 || first<=second) first=Crownfall5eCombat.rollD20(false,false);
            else second=Crownfall5eCombat.rollD20(false,false);
        }
        final int die=Crownfall5eRogueFeatures.resolveReliableTalentRoll(first,second,portent==0 && advantage,portent==0 && disadvantage,
                proficient,record.characterClass.name(),record.level);
        final int score=mob.charStats().getStat(stat);
        final int bonus=Crownfall5eCombat.skillCheckBonus(score,record.level,proficient,expertise)
            +(portent==0?Crownfall5eWildMagic2024.bendBonus(mob,Crownfall5eDiviner2024.Test.CHECK):0)
            +Crownfall5eCleric2024.thaumaturgeBonus(mob,skill)+Crownfall5eDruid2024.magicianBonus(mob,skill)
            +Crownfall5eBattleMaster.checkBonus(mob,skill,false)
            +(!proficient && skill!=null && record.characterClass==Crownfall5eCombat.CoreClass.BARD && record.level>=2
                ?Crownfall5eCombat.proficiencyBonus(record.level)/2:0);
        int finalDie=die;
        int total=finalDie+bonus;
        boolean stroked=false;
        if((total<dc)&&useStroke&&Crownfall5eStrokeOfLuck.consumeFailedCheck(mob,true,true))
        {
            finalDie=20;
            total=finalDie+bonus;
            stroked=true;
        }
        if(stat==CharStats.STAT_STRENGTH) total=Crownfall5eBarbarian2024.strengthTotal(mob,total);
        total+=Crownfall5eFiend2024.luck(mob,Crownfall5eDiviner2024.Test.CHECK,total,dc);
        final int inspired=total<dc?Crownfall5eActiveFeatures.consumeBardicInspirationBonus(mob):0;
        total+=inspired;
        final int tactical=useTactical?Crownfall5eActiveFeatures.tacticalMind(mob,total,dc):0;
        total+=Math.abs(tactical);
        if(useTactical) mob.tell(tactical>0?"Tactical Mind adds "+tactical+"; one Second Wind use spent.":tactical<0?"Tactical Mind adds "+(-tactical)+"; check still fails, no use spent.":"Tactical Mind not used (success or unavailable).");
        mob.tell("5e "+ability+" ability check"+(primal?" (Primal Knowledge, Strength)":"")+": d20 "+first+(second>0?" / "+second:"")
            +(proficient?" (proficient)":"")+(expertise?" (expertise)":"")
            +(Crownfall5eRogueFeatures.hasReliableTalent(record.characterClass.name(),record.level)&&proficient?"; Reliable Talent":"")
            +(stroked?"; Stroke of Luck treats the die as 20":"")
            +(bonus>=0?" + ":" - ")+Math.abs(bonus)+(tactical!=0?" + "+Math.abs(tactical):"")+" = "+total+" vs DC "+dc+" — "+(total>=dc?"SUCCESS":"FAILURE")+".");
        if(useStroke&&!stroked)
            mob.tell("Stroke of Luck was not spent (the check succeeded, you are not a level-20 Rogue, or the feature was already used).");
    }

    /** Player-facing 5e saving throw using the chosen 5e class progression. */
    private void rollSavingThrow(final MOB mob, final List<String> commands)
    {
        if(commands.size()<4)
        {
            mob.tell("Usage: 5E SAVE <STR|DEX|CON|INT|WIS|CHA> <DC> [ADV|DIS] [INDOMITABLE|SURVIVOR] [DAMAGE <amount>]");
            return;
        }
        final Record record=Crownfall5eCharacterData.load(mob);
        if(record.characterClass==null)
        {
            mob.tell("Choose your 5e class first with 5E CLASS.");
            return;
        }
        final String ability=commands.get(2).toUpperCase();
        final Crownfall5eCombat.SavingThrow save;
        if(ability.equals("STR")||ability.equals("STRENGTH")) save=Crownfall5eCombat.SavingThrow.STRENGTH;
        else if(ability.equals("DEX")||ability.equals("DEXTERITY")) save=Crownfall5eCombat.SavingThrow.DEXTERITY;
        else if(ability.equals("CON")||ability.equals("CONSTITUTION")) save=Crownfall5eCombat.SavingThrow.CONSTITUTION;
        else if(ability.equals("INT")||ability.equals("INTELLIGENCE")) save=Crownfall5eCombat.SavingThrow.INTELLIGENCE;
        else if(ability.equals("WIS")||ability.equals("WISDOM")) save=Crownfall5eCombat.SavingThrow.WISDOM;
        else if(ability.equals("CHA")||ability.equals("CHARISMA")) save=Crownfall5eCombat.SavingThrow.CHARISMA;
        else
        {
            mob.tell("Unknown save ability. Use STR, DEX, CON, INT, WIS, or CHA.");
            return;
        }
        final int dc;
        try { dc=Integer.parseInt(commands.get(3)); }
        catch(final NumberFormatException e) { mob.tell("The saving throw DC must be a number."); return; }
        if((dc<1)||(dc>50)) { mob.tell("The DC must be between 1 and 50."); return; }
        boolean adv=false;
        boolean dis=false;
        boolean useIndomitable=false, survivor=false;
        Integer damage=null;
        int arg=4;
        while(arg<commands.size())
        {
            final String option=commands.get(arg).toUpperCase();
            if(option.equals("ADV")||option.equals("ADVANTAGE"))
            {
                if(adv||dis) { mob.tell("Choose ADV or DIS only once."); return; }
                adv=true; arg++;
            }
            else if(option.equals("DIS")||option.equals("DISADVANTAGE"))
            {
                if(adv||dis) { mob.tell("Choose ADV or DIS only once."); return; }
                dis=true; arg++;
            }
            else if(option.equals("SURVIVOR"))
            {
                if(survivor || useIndomitable || record.characterClass!=Crownfall5eCombat.CoreClass.MONK || record.level<14)
                { mob.tell("SURVIVOR requires Monk level 14 and cannot be combined with INDOMITABLE."); return; }
                survivor=true; arg++;
            }
            else if(option.equals("INDOMITABLE"))
            {
                if(useIndomitable || survivor) { mob.tell("Choose only one saving throw reroll."); return; }
                useIndomitable=true; arg++;
            }
            else if(option.equals("DAMAGE"))
            {
                if((damage!=null)||(arg+1>=commands.size())||(arg+2!=commands.size()))
                { mob.tell("DAMAGE must be followed by one amount and must be the final option."); return; }
                try { damage=Integer.valueOf(commands.get(arg+1)); }
                catch(final NumberFormatException e) { mob.tell("Damage must be a whole number."); return; }
                if((damage.intValue()<0)||(damage.intValue()>100000))
                { mob.tell("Damage must be between 0 and 100000."); return; }
                arg+=2;
            }
            else { mob.tell("Unknown save option: "+commands.get(arg)+". Use ADV, DIS, INDOMITABLE, SURVIVOR, or DAMAGE <amount>."); return; }
        }
        final int scoreCode=save.abilityCode;
        final int score=mob.charStats().getStat(scoreCode);
        final boolean slipperyMind=Crownfall5eRogueFeatures.hasSlipperyMind(record.characterClass.name(),record.level,save);
        final boolean disciplined=Crownfall5eMonkFeatures.hasDiamondSoul(record.characterClass.name(),record.level);
        final boolean proficient=Crownfall5eCombat.classSavingThrowProficient(record.characterClass.name(),save)||slipperyMind||disciplined;
        final int bonus=Crownfall5eCombat.savingThrowBonus(score,record.level,proficient);
        final int aura=Crownfall5eAuraOfProtection.bonusFor(mob)
            +(save==Crownfall5eCombat.SavingThrow.DEXTERITY?Crownfall5ePsiWarrior2024.cover(mob):0);
        if(Crownfall5eRecklessAttack.staggeredSave(mob))
        {
            dis=true;
            mob.tell("Staggering Blow applies disadvantage to this save.");
        }
        if(Crownfall5eWarlockSpells.eldritchHexDisadvantage(mob,scoreCode))
        {
            dis=true;
            mob.tell("Eldritch Hex applies disadvantage to this save.");
        }
        if(save==Crownfall5eCombat.SavingThrow.DEXTERITY
            && com.planet_ink.coffee_mud.Libraries.Crownfall5eMartialConditions.restrained(mob)) dis=true;
        if(Crownfall5eBarbarian2024.advantageOnSave(mob,save)
        || (save==Crownfall5eCombat.SavingThrow.DEXTERITY && Crownfall5eMonkFocus2024.dodgeActive(mob)))
            adv=true;
        final Crownfall5eWildMagic2024.Roll savingRoll=Crownfall5eWildMagic2024.roll(mob,Crownfall5eDiviner2024.Test.SAVE,adv,dis,null);
        final int natural=savingRoll.natural;
        final int mindSliver=Crownfall5eAberrant2024.savePenalty(mob);
        final int base=save==Crownfall5eCombat.SavingThrow.STRENGTH
            ?Crownfall5eBarbarian2024.strengthTotal(mob,savingRoll.total()+bonus+aura-mindSliver):savingRoll.total()+bonus+aura-mindSliver;
        final int lucky=base+Crownfall5eFiend2024.luck(mob,Crownfall5eDiviner2024.Test.SAVE,base,dc);
        final int total=lucky+(lucky<dc?Crownfall5eActiveFeatures.consumeBardicInspirationBonus(mob):0);
        boolean succeeded=total>=dc;
        mob.tell("5e "+save.name()+" save: d20 "+natural+(bonus>=0?" + ":" - ")+Math.abs(bonus)
            +(adv!=dis?(adv?" (advantage)":" (disadvantage)"):"")
            +(disciplined?" (Disciplined Survivor)":"")
            +(aura>0?" + "+aura+" Aura of Protection":"")+" = "+total+" vs DC "+dc+" — "+(succeeded?"SUCCESS":"FAILURE")+".");
        if(survivor && !succeeded)
        {
            if(!Crownfall5eResourceLedger2024.spend(mob,"Monk","Focus Points",record.level,1))
                mob.tell("No Focus Points remain for Disciplined Survivor.");
            else
            {
                final int reroll=Crownfall5eCombat.rollD20(adv,dis);
                final int rerollTotal=reroll+bonus+aura;
                succeeded=rerollTotal>=dc;
                mob.tell("Disciplined Survivor spent 1 Focus: d20 "+reroll+", total "+rerollTotal
                    +" vs DC "+dc+" — "+(succeeded?"SUCCESS":"FAILURE")+".");
            }
        }
        if(useIndomitable&&!succeeded)
        {
            if(!Crownfall5eIndomitable.eligible(record.characterClass.name(),record.level))
                mob.tell("Indomitable requires Fighter level 9.");
            else if(!Crownfall5eIndomitable.spendUse(mob))
                mob.tell("No Indomitable uses remain until a long rest.");
            else
            {
                final int reroll=Crownfall5eCombat.rollD20(adv,dis);
                final int rerollTotal=Crownfall5eIndomitable.rerollTotal(reroll,bonus+aura,record.level);
                succeeded=rerollTotal>=dc;
                mob.tell("Indomitable spent: reroll d20 "+reroll+(bonus>=0?" + ":" - ")+Math.abs(bonus)
                    +" + "+record.level+" Fighter level"+(aura>0?" + "+aura+" Aura of Protection":"")+" = "+rerollTotal+" vs DC "+dc+" — "+(succeeded?"SUCCESS":"FAILURE")+".");
            }
        }
        else if(useIndomitable&&succeeded)
            mob.tell("Indomitable was not used because the first save succeeded; no use was spent.");
        if(aura>0) mob.tell("A nearby allied Paladin's Aura of Protection adds +"+aura+" to this save.");
        if(slipperyMind) mob.tell("Slippery Mind grants you Wisdom and Charisma saving-throw proficiency.");
        else if(proficient) mob.tell("Your "+record.characterClass.name()+" saving-throw proficiency applies.");
        if(damage!=null)
        {
            final boolean dexteritySave=(save==Crownfall5eCombat.SavingThrow.DEXTERITY);
            final boolean evasion=dexteritySave&&Crownfall5eMonkDefense.hasEvasion(mob);
            final int resolved=Crownfall5eMonkDefense.evasionDamage(damage.intValue(),succeeded,evasion);
            if(evasion)
                mob.tell("Evasion resolves the "+damage+" damage to "+resolved+" damage ("+(succeeded?"successful Dexterity save: no damage":"failed Dexterity save: half damage")+"). This reports the adjusted amount; it does not automatically apply damage to your character.");
            else
                mob.tell("Save-based effect damage: "+resolved+" (no 5e Evasion applies). This reports the amount; it does not automatically apply damage to your character.");
        }
    }

}
