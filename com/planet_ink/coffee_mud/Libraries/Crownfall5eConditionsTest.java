package com.planet_ink.coffee_mud.Libraries;

import com.planet_ink.coffee_mud.Libraries.Crownfall5eConditions.Outcome;
import com.planet_ink.coffee_mud.Libraries.Crownfall5eConditions.State;

public final class Crownfall5eConditionsTest
{
    private static void check(final boolean result, final String message)
    {
        if(!result) throw new AssertionError(message);
    }

    public static void main(final String[] args)
    {
        final State buffer=new State();
        buffer.offer(7);
        buffer.offer(4);
        check(buffer.temporary==7,"a smaller offer retains the existing buffer");
        buffer.offer(9);
        check(buffer.absorb(6)==0 && buffer.temporary==3,"a larger offer replaces rather than stacks");
        check(buffer.absorb(8)==5 && buffer.temporary==0,"only overflow reaches actual HP");
        check(!Crownfall5eConditions.massive(4,13,10),"overflow just below maximum leaves death saves");
        check(Crownfall5eConditions.massive(4,14,10),"overflow equal to maximum is instant death");
        check(Crownfall5eConditions.massive(0,10,10),"massive damage at zero HP");

        final State saves=new State();
        check(saves.roll(1)==Outcome.CONTINUE && saves.failures==2,"natural 1 is two failures");
        check(saves.roll(20)==Outcome.REVIVED,"natural 20 restores a hit point with two failures");
        saves.regainHP();
        check(saves.failures==0 && saves.successes==0,"real healing resets death saves");
        check(saves.roll(10)==Outcome.CONTINUE && saves.roll(9)==Outcome.CONTINUE
            && saves.roll(19)==Outcome.CONTINUE && saves.roll(15)==Outcome.STABLE,
            "three nonconsecutive successes stabilize");
        check(saves.stable && saves.successes==0 && saves.failures==0,"stability resets both counters");
        check(saves.fail(2)==Outcome.CONTINUE && !saves.stable,"a critical hit destabilizes and adds two failures");
        check(saves.fail(1)==Outcome.DEAD && saves.deathPending,"third failure is native death");
        System.out.println("Crownfall5eConditionsTest passed");
    }
}
