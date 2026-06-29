package main;

import main.controller.MainController;
import main.enumm.UrgencyLevel;

/**
 * Entry point. By default starts the interactive console UI driven by
 * {@link MainController}. Pass {@code --demo} as the first argument to run the
 * scripted demo scenario ({@link DemoScenario}) instead — useful for showing
 * all features in one go during a defense.
 */
public class Main {
    private static UrgencyLevel level;

    public static void main(String[] args) {
        boolean demo = args.length > 0 && (args[0].equalsIgnoreCase("--demo") || args[0].equalsIgnoreCase("-d"));
        if (demo) DemoScenario.run(level);
        else      new MainController().start();
    }
}