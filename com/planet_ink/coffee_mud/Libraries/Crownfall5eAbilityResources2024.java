package com.planet_ink.coffee_mud.Libraries;
/** A narrow, fail-closed resource gate for 2024 class abilities.
 * Caller must perform the gameplay effect only when spend() returns true.
 * This is not an automatic combat hook.
 */
public final class Crownfall5eAbilityResources2024 {
 private Crownfall5eAbilityResources2024() {}
 public interface Ledger {
  int current(String className,String resource,int level);
  boolean spend(String className,String resource,int level,int amount);
  int rest(String className,String resource,int level,Crownfall5eResources2024.Rest rest);
 }
 public static final class Ability {
  public final String className,resource;
  public final int minimumLevel,cost;
  private Ability(String c,String r,int l,int n){className=c;resource=r;minimumLevel=l;cost=n;}
 }
 public static final Ability RAGE=new Ability("Barbarian","Rage",1,1);
 public static final Ability SECOND_WIND=new Ability("Fighter","Second Wind",1,1);
 public static final Ability FLURRY_OF_BLOWS=new Ability("Monk","Focus Points",2,1);
 public static final Ability PATIENT_DEFENSE=new Ability("Monk","Focus Points",2,1);
 public static final Ability STEP_OF_THE_WIND=new Ability("Monk","Focus Points",2,1);
 public static final Ability METAMAGIC=new Ability("Sorcerer","Sorcery Points",2,1);
 public static final Ability CHANNEL_DIVINITY=new Ability("Cleric","Channel Divinity",2,1);
 public static boolean canSpend(Ledger ledger,String className,int level,Ability ability,int cost){
  if(ledger==null||ability==null||className==null||level<ability.minimumLevel||level>20||cost<ability.cost) return false;
  if(!ability.className.equalsIgnoreCase(className.trim())) return false;
  try {
   int max=Crownfall5eResources2024.maximum(ability.className,ability.resource,level);
   return cost<=max && ledger.current(ability.className,ability.resource,level)>=cost;
  } catch(RuntimeException e){return false;}
 }
 public static boolean spend(Ledger ledger,String className,int level,Ability ability,int cost){
  if(!canSpend(ledger,className,level,ability,cost)) return false;
  return ledger.spend(ability.className,ability.resource,level,cost);
 }
 public static int recover(Ledger ledger,String className,int level,Ability ability,Crownfall5eResources2024.Rest rest){
  if(ledger==null||ability==null||className==null||!ability.className.equalsIgnoreCase(className.trim())||level<ability.minimumLevel||level>20||rest==null)
   throw new IllegalArgumentException("Invalid recovery request");
  return ledger.rest(ability.className,ability.resource,level,rest);
 }
}
