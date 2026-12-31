package com.planet_ink.coffee_mud.Libraries;

/** Selected 2024 PHB resource maximums and rest recovery rules.
 * Pure rules module; intentionally not wired to the legacy MOB tattoo ledger.
 */
public final class Crownfall5eResources2024 {
 private Crownfall5eResources2024() {}
 public enum Rest { SHORT, LONG }
 public static int maximum(String className, String resource, int level) {
  return maximum(className,resource,level,10);
 }
 public static int maximum(String className, String resource, int level, int wisdom) {
  if(className==null||resource==null||level<1||level>20) throw new IllegalArgumentException("Class, resource and level 1..20 required");
  String c=className.trim().toUpperCase(java.util.Locale.ROOT);
  String r=resource.trim().toUpperCase(java.util.Locale.ROOT);
  if(c.equals("BARBARIAN")&&r.equals("RAGE")) return level>=17?6:level>=12?5:level>=6?4:level>=3?3:2;
  if(c.equals("BARBARIAN")&&r.equals("INTIMIDATING PRESENCE")) return level>=14?1:0;
  if(c.equals("BARBARIAN")&&r.equals("WARRIOR OF THE GODS")) return level>=17?7:level>=12?6:level>=6?5:level>=3?4:0;
  if(c.equals("BARBARIAN")&&r.equals("ZEALOUS PRESENCE")) return level>=10?1:0;
  if(c.equals("BARBARIAN")&&r.equals("RAGE OF THE GODS")) return level>=14?1:0;
  if(c.equals("FIGHTER")&&r.equals("PSIONIC ENERGY")) return Crownfall5ePsiWarrior2024.maxDice(level);
  if(c.equals("FIGHTER")&&r.equals("SECOND WIND")) return level>=10?4:level>=4?3:2;
  if(c.equals("MONK")&&r.equals("FOCUS POINTS")) return level>=2?level:0;
  if(c.equals("MONK")&&r.equals("FLURRY OF HEALING AND HARM")) return level>=11?Math.max(1,Crownfall5eCombat.abilityModifier(wisdom)):0;
  if(c.equals("MONK")&&r.equals("HAND OF ULTIMATE MERCY")) return level>=17?1:0;
  if(c.equals("MONK")&&r.equals("WHOLENESS OF BODY")) return level>=6?Math.max(1,Crownfall5eCombat.abilityModifier(wisdom)):0;
  if(c.equals("SORCERER")&&r.equals("INNATE SORCERY")) return 2;
  if(c.equals("SORCERER")&&r.equals("SORCERY POINTS")) return level>=2?level:0;
  if(c.equals("WIZARD") && r.equals("ARCANE RECOVERY")) return 1;
  if(c.equals("WARLOCK")) {
   if(r.equals("MAGICAL CUNNING")) return level>=2?1:0;
   if(r.equals("CONTACT PATRON")) return level>=9?1:0;
   if(r.equals("GIFT OF THE DEPTHS")) return level>=5?1:0;
   if(r.equals("HEALING LIGHT")) return level>=3?level+1:0;
   if(r.equals("SEARING VENGEANCE")) return level>=14?1:0;
  }
  if(c.equals("CLERIC")&&r.equals("CHANNEL DIVINITY")) return level>=18?4:level>=6?3:level>=2?2:0;
  if(c.equals("PALADIN")) {
   if(r.equals("CHANNEL DIVINITY")) return level>=11?3:level>=3?2:0;
   if(r.equals("PALADINS SMITE")) return level>=2?1:0;
   if(r.equals("FAITHFUL STEED")) return level>=5?1:0;
  }
  if(c.equals("RANGER")) {
   if(r.equals("FAVORED ENEMY")) return level>=17?6:level>=13?5:level>=9?4:level>=5?3:2;
   if(r.equals("TIRELESS")) return level>=10?Math.max(1,Crownfall5eCombat.abilityModifier(wisdom)):0;
   if(r.equals("NATURES VEIL")) return level>=14?Math.max(1,Crownfall5eCombat.abilityModifier(wisdom)):0;
  }
  throw new IllegalArgumentException("Resource not yet modeled in 2024 policy: "+c+" / "+r);
 }
 /** Recovery on a completed rest. Long rest fully restores each supported pool.
  * Short rest: Rage and Second Wind recover one expended use; Monk Focus fully restores.
  * Cleric and Paladin Channel Divinity restore one use on a short rest.
  */
 public static int recovered(String className,String resource,int level,int current,Rest rest) {
  return recovered(className,resource,level,current,rest,10);
 }
 static int recovered(String className,String resource,int level,int current,Rest rest,int wisdom) {
  int max=maximum(className,resource,level,wisdom);
  if(current<0||current>max||rest==null) throw new IllegalArgumentException("Invalid resource state or rest");
  if(rest==Rest.LONG) return max-current;
  String c=className.trim().toUpperCase(java.util.Locale.ROOT);
  String r=resource.trim().toUpperCase(java.util.Locale.ROOT);
  if(c.equals("BARBARIAN")&&r.equals("RAGE")) return Math.min(1,max-current);
  if(c.equals("BARBARIAN")) return 0;
  if(c.equals("FIGHTER")&&(r.equals("SECOND WIND")||r.equals("PSIONIC ENERGY"))) return Math.min(1,max-current);
  if(c.equals("MONK")) return r.equals("FOCUS POINTS")?max-current:0;
  if(c.equals("CLERIC") && r.equals("CHANNEL DIVINITY")) return Math.min(1,max-current);
  if(c.equals("PALADIN")) return r.equals("CHANNEL DIVINITY")?Math.min(1,max-current):0;
  if(c.equals("RANGER") || c.equals("WARLOCK") || c.equals("WIZARD")) return 0;
  throw new UnsupportedOperationException("Short-rest policy requires further 2024 rules review: "+c+" / "+r);
 }
}
