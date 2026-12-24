import java.util.*;
import com.planet_ink.coffee_mud.core.CMClass;
import com.planet_ink.coffee_mud.Commands.interfaces.Command;

public class CommandProbe {
    public static void main(String[] args) {
        List<Object> commands = new ArrayList<Object>();
        System.out.println("Starting CoffeeMud command loader test...");
        try {
            boolean result = CMClass.loadObjectsIntoList(
                commands,
                "./com/planet_ink/coffee_mud/Commands",
                Command.class,
                false
            );
            System.out.println("Loader result: " + result);
            System.out.println("Commands loaded: " + commands.size());
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }
}
