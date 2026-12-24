package com.planet_ink.coffee_mud.Libraries;

/** Selected 2024 PHB resource maximums and rest recovery rules.
 * Pure rules module; intentionally not wired to the legacy MOB tattoo ledger.
 */
public final class Crownfall5eResources2024 {
 private Crownfall5eResources2024() {}
 public enum Rest { SHORT, LONG }
 public static int maximum(String className, String resource, int level) {
  if(className==null||resource==null||level<1||level>20) throw new IllegalArgumentException("Class, resource and level 1..20 required");
  String c=className.trim().toUpperCase(java.util.Locale.ROOT);
  String r=resource.trim().toUpperCase(java.util.Locale.ROOT);
  if(c.equals("BARBARIAN")&&r.equals("RAGE")) return level>=17?6:level>=12?5:level>=6?4:level>=3?3:2;
  if(c.equals("FIGHTER")&&r.equals("SECOND WIND")) return level>=10?4:level>=4?3:2;
  if(c.equals("MONK")&&r.equals("FOCUS POINTS")) return level>=2?level:0;
  if(c.equals("SORCERER")&&r.equals("SORCERY POINTS")) return level>=2?level:0;
  if(c.equals("CLERIC")&&r.equals("CHANNEL DIVINITY")) return level>=18?3:level>=6?2:level>=2?1:0;
  throw new IllegalArgumentException("Resource not yet modeled in 2024 policy: "+c+" / "+r);
 }
 /** Recovery on a completed rest. Long rest fully restores each supported pool.
  * Short rest: Rage and Second Wind recover one expended use; Monk Focus fully restores.
  * Sorcery Points and Channel Divinity short-rest recovery are deliberately not modeled here.
  */
 public static int recovered(String className,String resource,int level,int current,Rest rest) {
  int max=maximum(className,resource,level);
  if(current<0||current>max||rest==null) throw new IllegalArgumentException("Invalid resource state or rest");
  if(rest==Rest.LONG) return max-current;
  String c=className.trim().toUpperCase(java.util.Locale.ROOT);
  String r=resource.trim().toUpperCase(java.util.Locale.ROOT);
  if(c.equals("BARBARIAN")&&r.equals("RAGE")) return Math.min(1,max-current);
  if(c.equals("FIGHTER")&&r.equals("SECOND WIND")) return Math.min(1,max-current);
  if(c.equals("MONK")&&r.equals("FOCUS POINTS")) return max-current;
  throw new UnsupportedOperationException("Short-rest policy requires further 2024 rules review: "+c+" / "+r);
 }
}
