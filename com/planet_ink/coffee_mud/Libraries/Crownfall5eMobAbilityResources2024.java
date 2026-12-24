package com.planet_ink.coffee_mud.Libraries;
import com.planet_ink.coffee_mud.MOBS.interfaces.MOB;
/** MOB-backed adapter; does not alter legacy resource tattoos. */
public final class Crownfall5eMobAbilityResources2024 implements Crownfall5eAbilityResources2024.Ledger {
 private final MOB mob;
 public Crownfall5eMobAbilityResources2024(MOB mob){if(mob==null)throw new IllegalArgumentException("MOB required");this.mob=mob;}
 public int current(String c,String r,int l){return Crownfall5eResourceLedger2024.current(mob,c,r,l);}
 public boolean spend(String c,String r,int l,int amount){return Crownfall5eResourceLedger2024.spend(mob,c,r,l,amount);}
 public int rest(String c,String r,int l,Crownfall5eResources2024.Rest rest){return Crownfall5eResourceLedger2024.rest(mob,c,r,l,rest);}
}
