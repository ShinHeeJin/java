package chemcalc.menu;

import chemcalc.calculator.*;
import chemcalc.model.CalculationHistory;
import chemcalc.util.InputUtils;

public class MainMenu {

    private static final String BANNER = """
            ╔══════════════════════════════════════════════╗
            ║   ██████╗██╗  ██╗███████╗███╗   ███╗        ║
            ║  ██╔════╝██║  ██║██╔════╝████╗ ████║        ║
            ║  ██║     ███████║█████╗  ██╔████╔██║        ║
            ║  ██║     ██╔══██║██╔══╝  ██║╚██╔╝██║        ║
            ║  ╚██████╗██║  ██║███████╗██║ ╚═╝ ██║        ║
            ║   ╚═════╝╚═╝  ╚═╝╚══════╝╚═╝     ╚═╝        ║
            ║         C A L C   v1.0                        ║
            ║   화학 전문가를 위한 실험실 계산기            ║
            ╚══════════════════════════════════════════════╝
            """;

    public void start() {
        System.out.println(BANNER);
        boolean running = true;
        while (running) {
            printMenu();
            String input = InputUtils.readMenu("  입력 > ");
            switch (input) {
                case "1" -> MoleCalculator.run();
                case "2" -> DilutionCalculator.run();
                case "3" -> BufferCalculator.run();
                case "4" -> YieldCalculator.run();
                case "5" -> ColumnCalculator.run();
                case "6" -> ConcentrationConverter.run();
                case "7" -> UnitConverter.run();
                case "H" -> historyMenu();
                case "Q" -> {
                    System.out.println("\n  실험 성공하세요! Good luck in the lab! 🔬");
                    running = false;
                }
                default -> System.out.println("  ⚠  1~7, H, Q 중 하나를 입력하세요.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("  [1] 몰 계산기        mol ↔ mass ↔ equiv");
        System.out.println("  [2] 희석 계산기      C1V1 = C2V2");
        System.out.println("  [3] 버퍼 계산기      Henderson-Hasselbalch");
        System.out.println("  [4] 수율 계산기      % yield, atom economy");
        System.out.println("  [5] 칼럼 계산기      실리카, Rf, 용리액");
        System.out.println("  [6] 농도 변환        M ↔ % ↔ ppm ↔ mg/mL");
        System.out.println("  [7] 단위 변환        온도·압력·에너지·길이");
        System.out.println("  ─────────────────────────────────────────");
        System.out.println("  [H] 계산 히스토리");
        System.out.println("  [Q] 종료");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void historyMenu() {
        CalculationHistory.print();
        System.out.println("  [C] 히스토리 지우기  [Enter] 돌아가기");
        String s = InputUtils.readMenu("  > ");
        if ("C".equals(s)) CalculationHistory.clear();
    }
}
