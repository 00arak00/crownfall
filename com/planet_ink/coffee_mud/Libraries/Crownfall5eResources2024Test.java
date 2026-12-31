package com.planet_ink.coffee_mud.Libraries;
public final class Crownfall5eResources2024Test {
 private static int checks=0;
 private static void eq(int want,int got){checks++;if(want!=got)throw new AssertionError("Expected "+want+" got "+got);}
 private static void rejects(Runnable r){checks++;try{r.run();throw new AssertionError("Expected rejection");}catch(IllegalArgumentException|UnsupportedOperationException expected){}}
 public static void main(String[] args){
  eq(2,Crownfall5eResources2024.maximum("Barbarian","Rage",1));
  eq(3,Crownfall5eResources2024.maximum("Barbarian","Rage",3));
  eq(4,Crownfall5eResources2024.maximum("Barbarian","Rage",6));
  eq(5,Crownfall5eResources2024.maximum("Barbarian","Rage",12));
  eq(6,Crownfall5eResources2024.maximum("Barbarian","Rage",17));
  eq(2,Crownfall5eResources2024.maximum("Fighter","Second Wind",1));
  eq(3,Crownfall5eResources2024.maximum("Fighter","Second Wind",4));
  eq(4,Crownfall5eResources2024.maximum("Fighter","Second Wind",10));
  eq(0,Crownfall5eResources2024.maximum("Monk","Focus Points",1));
  eq(12,Crownfall5eResources2024.maximum("Monk","Focus Points",12));
  eq(0,Crownfall5eResources2024.maximum("Monk","Wholeness of Body",5,16));
  eq(1,Crownfall5eResources2024.maximum("Monk","Wholeness of Body",6,8));
  eq(3,Crownfall5eResources2024.maximum("Monk","Wholeness of Body",6,16));
  eq(0,Crownfall5eResources2024.recovered("Monk","Wholeness of Body",6,1,Crownfall5eResources2024.Rest.SHORT,16));
  eq(2,Crownfall5eResources2024.recovered("Monk","Wholeness of Body",6,1,Crownfall5eResources2024.Rest.LONG,16));
  eq(0,Crownfall5eResources2024.maximum("Monk","Flurry of Healing and Harm",10,16));
  eq(1,Crownfall5eResources2024.maximum("Monk","Flurry of Healing and Harm",11,8));
  eq(3,Crownfall5eResources2024.maximum("Monk","Flurry of Healing and Harm",11,16));
  eq(0,Crownfall5eResources2024.recovered("Monk","Flurry of Healing and Harm",11,1,Crownfall5eResources2024.Rest.SHORT,16));
  eq(2,Crownfall5eResources2024.recovered("Monk","Flurry of Healing and Harm",11,1,Crownfall5eResources2024.Rest.LONG,16));
  eq(0,Crownfall5eResources2024.maximum("Monk","Hand of Ultimate Mercy",16,16));
  eq(1,Crownfall5eResources2024.recovered("Monk","Hand of Ultimate Mercy",17,0,Crownfall5eResources2024.Rest.LONG,16));
  if(Crownfall5eMercy2024.recentDeath(-1) || !Crownfall5eMercy2024.recentDeath(86_400_000L)
   || Crownfall5eMercy2024.recentDeath(86_400_001L)) throw new AssertionError("Ultimate Mercy has a 24-hour corpse window.");
  eq(0,Crownfall5eResources2024.maximum("Sorcerer","Sorcery Points",1));
  eq(20,Crownfall5eResources2024.maximum("Sorcerer","Sorcery Points",20));
  eq(0,Crownfall5eResources2024.maximum("Cleric","Channel Divinity",1));
  eq(2,Crownfall5eResources2024.maximum("Cleric","Channel Divinity",2));
  eq(3,Crownfall5eResources2024.maximum("Cleric","Channel Divinity",6));
  eq(4,Crownfall5eResources2024.maximum("Cleric","Channel Divinity",18));
  eq(1,Crownfall5eResources2024.recovered("Barbarian","Rage",6,0,Crownfall5eResources2024.Rest.SHORT));
  eq(0,Crownfall5eResources2024.recovered("Fighter","Second Wind",4,3,Crownfall5eResources2024.Rest.SHORT));
  eq(7,Crownfall5eResources2024.recovered("Monk","Focus Points",9,2,Crownfall5eResources2024.Rest.SHORT));
  eq(4,Crownfall5eResources2024.recovered("Sorcerer","Sorcery Points",5,1,Crownfall5eResources2024.Rest.LONG));
  rejects(()->Crownfall5eResources2024.maximum("Fighter","Second Wind",21));
  rejects(()->Crownfall5eResources2024.recovered("Monk","Focus Points",5,6,Crownfall5eResources2024.Rest.LONG));
  eq(1,Crownfall5eResources2024.maximum("Wizard","Arcane Recovery",1));
  eq(0,Crownfall5eResources2024.recovered("Wizard","Arcane Recovery",5,0,Crownfall5eResources2024.Rest.SHORT));
  eq(1,Crownfall5eResources2024.recovered("Wizard","Arcane Recovery",5,0,Crownfall5eResources2024.Rest.LONG));
  eq(1,Crownfall5eResources2024.recovered("Cleric","Channel Divinity",6,0,Crownfall5eResources2024.Rest.SHORT));
  System.out.println("Stage 74 resource policy: "+checks+" checks passed");
 }
}
