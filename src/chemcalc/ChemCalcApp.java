package chemcalc;

import chemcalc.menu.MainMenu;
import java.io.PrintStream;

public class ChemCalcApp {
    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));
        System.setErr(new PrintStream(System.err, true, "UTF-8"));
        new MainMenu().start();
    }
}
