package com.planet_ink.coffee_mud.Libraries;

public final class Crownfall5eMonkRules2024Test {
    private static int checks;
    private static void check(boolean ok,String label) {
        if(!ok) throw new AssertionError(label);
        checks++;
    }
    public static void main(String[] args) {
        for(int lv=1;lv<=20;lv++) {
            int die=lv<5?6:lv<11?8:lv<17?10:12;
            check(Crownfall5eMonkRules2024.die(lv)==die,"die at "+lv);
            check(Crownfall5eFeatures.martialArtsDie(lv).equals("1d"+die),"display at "+lv);
            check(Crownfall5eMonkRules2024.strikes(lv,true)==(lv<2?0:lv<10?2:3),"flurry at "+lv);
            check(Crownfall5eMonkRules2024.strikes(lv,false)==1,"single attack at "+lv);
            check(Crownfall5eResources2024.maximum("Monk","Focus Points",lv)==(lv<2?0:lv),"pool at "+lv);
        }
        check(Crownfall5eMonkRules2024.strikes(0,true)==0 && Crownfall5eMonkRules2024.strikes(21,false)==0,"invalid strike");
        check(Crownfall5eFeatures.resources("Monk",1,10).isEmpty(),"no level-one pool");
        check(Crownfall5eFeatures.features("Monk",20).stream().noneMatch(f->f.name.equals("Ki")||f.name.equals("Perfect Self")),"no retired features");
        check(Crownfall5eMonkRules2024.perfectRecovery(14,0)==0,"level gate");
        for(int points=0;points<=20;points++)
            check(Crownfall5eMonkRules2024.perfectRecovery(15,points)==Math.max(0,4-points),"floor at "+points);
        check(Crownfall5eMonkRules2024.ability(18,12)==18 && Crownfall5eMonkRules2024.ability(9,17)==17,"higher ability");
        check(Crownfall5eMonkRules2024.damage(1,-3)==0,"negative damage");
        check(Crownfall5eMonkRules2024.damage(12,4)==16,"modifier once");
        Crownfall5eMonkRules2024.Defense d=new Crownfall5eMonkRules2024.Defense();
        d.activate(2,11);
        check(d.dodging(2)&&d.dodging(2)&&!d.dodging(3),"Dodge does not consume");
        check(d.absorb(0)==0&&d.remaining()==11,"zero damage");
        check(d.absorb(3)==0&&d.remaining()==8,"partial absorption");
        d.activate(3,7);
        check(d.remaining()==8,"lower offer");
        d.activate(4,12);
        check(d.remaining()==12,"no stacking");
        d.clear(false);
        check(!d.dodging(4)&&d.remaining()==12,"short rest");
        check(d.absorb(14)==2&&d.remaining()==0,"overflow");
        d.activate(5,4);
        d.clear(true);
        check(d.remaining()==0&&!d.dodging(5),"long rest");
        System.out.println("Stage 94 Monk rules: "+checks+" checks passed.");
    }
}
