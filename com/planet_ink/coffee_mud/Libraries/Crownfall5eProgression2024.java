package com.planet_ink.coffee_mud.Libraries;
import java.util.*;
/** 2024 PHB progression metadata, separate from legacy 2014 gameplay rules.
 * Not a runtime feature implementation or certification of class readiness.
 */
public final class Crownfall5eProgression2024 {
 private Crownfall5eProgression2024() {}
 public static final class Entry {
  public final int level; public final String feature;
  Entry(int level,String feature){this.level=level;this.feature=feature;}
  public String toString(){return level+": "+feature;}
 }
 private static final Map<String,List<Entry>> DATA=new LinkedHashMap<String,List<Entry>>();
 private static void put(String name,Object... entries){
  List<Entry> list=new ArrayList<Entry>();
  for(int i=0;i<entries.length;i+=2) list.add(new Entry(((Integer)entries[i]).intValue(),(String)entries[i+1]));
  DATA.put(name,Collections.unmodifiableList(list));
 }
 static {
  put("BARBARIAN",1,"Rage",1,"Unarmored Defense",1,"Weapon Mastery",2,"Danger Sense",2,"Reckless Attack",3,"Primal Knowledge",3,"Barbarian Subclass",5,"Extra Attack",5,"Fast Movement",7,"Feral Instinct",7,"Instinctive Pounce",9,"Brutal Strike",11,"Relentless Rage",13,"Improved Brutal Strike",15,"Persistent Rage",17,"Improved Brutal Strike",18,"Indomitable Might",20,"Primal Champion");
  put("BARD",1,"Bardic Inspiration",1,"Spellcasting",2,"Expertise",2,"Jack of All Trades",3,"Bard Subclass",5,"Font of Inspiration",7,"Countercharm",9,"Expertise",10,"Magical Secrets",18,"Superior Inspiration",20,"Words of Creation");
  put("CLERIC",1,"Divine Order",1,"Spellcasting",2,"Channel Divinity",3,"Cleric Subclass",5,"Sear Undead",7,"Blessed Strikes",10,"Divine Intervention",14,"Improved Blessed Strikes",20,"Greater Divine Intervention");
  put("FIGHTER",1,"Fighting Style",1,"Second Wind",1,"Weapon Mastery",2,"Action Surge",2,"Tactical Mind",3,"Fighter Subclass",5,"Extra Attack",5,"Tactical Shift",9,"Indomitable",9,"Tactical Master",11,"Two Extra Attacks",13,"Studied Attacks",19,"Epic Boon",20,"Three Extra Attacks");
  put("MONK",1,"Martial Arts",1,"Unarmored Defense",2,"Monk's Focus",2,"Unarmored Movement",2,"Uncanny Metabolism",3,"Deflect Attacks",3,"Monk Subclass",4,"Slow Fall",5,"Extra Attack",5,"Stunning Strike",6,"Empowered Strikes",7,"Evasion",9,"Acrobatic Movement",10,"Heightened Focus",10,"Self-Restoration",13,"Deflect Energy",14,"Disciplined Survivor",15,"Perfect Focus",18,"Superior Defense",19,"Epic Boon",20,"Body and Mind");
  put("PALADIN",1,"Lay on Hands",1,"Spellcasting",1,"Weapon Mastery",2,"Fighting Style",2,"Paladin's Smite",3,"Channel Divinity",3,"Paladin Subclass",5,"Extra Attack",5,"Faithful Steed",6,"Aura of Protection",9,"Abjure Foes",10,"Aura of Courage",11,"Radiant Strikes",14,"Restoring Touch",18,"Aura Expansion",19,"Epic Boon");
  put("RANGER",1,"Spellcasting",1,"Favored Enemy",1,"Weapon Mastery",2,"Deft Explorer",2,"Fighting Style",3,"Ranger Subclass",5,"Extra Attack",6,"Roving",9,"Expertise",10,"Tireless",13,"Relentless Hunter",14,"Nature's Veil",17,"Precise Hunter",18,"Feral Senses",19,"Epic Boon",20,"Foe Slayer");
  put("ROGUE",1,"Expertise",1,"Sneak Attack",1,"Thieves' Cant",1,"Weapon Mastery",2,"Cunning Action",3,"Rogue Subclass",3,"Steady Aim",5,"Cunning Strike",5,"Uncanny Dodge",7,"Evasion",7,"Reliable Talent",11,"Improved Cunning Strike",14,"Devious Strikes",15,"Slippery Mind",18,"Elusive",19,"Epic Boon",20,"Stroke of Luck");
  put("SORCERER",1,"Spellcasting",1,"Innate Sorcery",2,"Font of Magic",2,"Metamagic",3,"Sorcerer Subclass",5,"Sorcerous Restoration",7,"Sorcery Incarnate",10,"Metamagic",17,"Metamagic",19,"Epic Boon",20,"Arcane Apotheosis");
  put("WARLOCK",1,"Pact Magic",1,"Eldritch Invocations",2,"Magical Cunning",3,"Warlock Subclass",9,"Contact Patron",11,"Mystic Arcanum",13,"Mystic Arcanum",15,"Mystic Arcanum",17,"Mystic Arcanum",19,"Epic Boon",20,"Eldritch Master");
  put("WIZARD",1,"Spellcasting",1,"Ritual Adept",1,"Arcane Recovery",2,"Scholar",3,"Wizard Subclass",5,"Memorize Spell",18,"Spell Mastery",19,"Epic Boon",20,"Signature Spells");
  put("DRUID",1,"Druidic",1,"Primal Order",1,"Spellcasting",2,"Wild Shape",2,"Wild Companion",3,"Druid Subclass",5,"Wild Resurgence",7,"Elemental Fury",15,"Improved Elemental Fury",18,"Beast Spells",19,"Epic Boon",20,"Archdruid");
 }
 public static Set<String> supportedClasses(){return Collections.unmodifiableSet(DATA.keySet());}
 public static List<Entry> all(String name){
  if(name==null)throw new IllegalArgumentException("Class required");
  List<Entry> entries=DATA.get(name.trim().toUpperCase(Locale.ROOT));
  if(entries==null)throw new IllegalArgumentException("2024 progression not yet migrated: "+name);
  return entries;
 }
 public static List<Entry> throughLevel(String name,int level){
  if(level<1||level>20)throw new IllegalArgumentException("Level must be 1..20");
  List<Entry> found=new ArrayList<Entry>();for(Entry e:all(name))if(e.level<=level)found.add(e);
  return Collections.unmodifiableList(found);
 }
 public static boolean has(String name,int level,String feature){
  for(Entry e:throughLevel(name,level))if(e.feature.equalsIgnoreCase(feature))return true;
  return false;
 }
}
