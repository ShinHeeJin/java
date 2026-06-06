package chemcalc.calculator;

import chemcalc.model.CalculationHistory;
import chemcalc.util.InputUtils;

/**
 * 희석 계산기 — C1V1 = C2V2
 */
public class DilutionCalculator {

    public static void run() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│         [2] 희석 계산기              │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.println("  C1V1 = C2V2  공식 기반");
        System.out.println("  모르는 값 하나를 선택하세요:");
        System.out.println("  1. C2 계산  (C1·V1·V2 입력)");
        System.out.println("  2. V2 계산  (C1·V1·C2 입력)");
        System.out.println("  3. C1 계산  (V1·C2·V2 입력)");
        System.out.println("  4. V1 계산  (C1·C2·V2 입력)");
        System.out.println("  5. 연속 희석 계산");
        System.out.println("  0. 뒤로");

        String sel = InputUtils.readMenu("  선택 > ");
        switch (sel) {
            case "1" -> calcC2();
            case "2" -> calcV2();
            case "3" -> calcC1();
            case "4" -> calcV1();
            case "5" -> serialDilution();
            case "0" -> {}
            default  -> System.out.println("  ⚠  잘못된 선택");
        }
    }

    private static void calcC2() {
        double c1 = InputUtils.readPositive("  C1 (원액 농도, 단위 자유) > ");
        double v1 = InputUtils.readPositive("  V1 (취하는 부피, mL) > ");
        double v2 = InputUtils.readPositive("  V2 (최종 부피, mL) > ");
        double c2 = c1 * v1 / v2;
        printResult("C2", c2, "C1="+c1+" C2="+c2+" V1="+v1+"mL V2="+v2+"mL");
    }

    private static void calcV2() {
        double c1 = InputUtils.readPositive("  C1 (원액 농도) > ");
        double v1 = InputUtils.readPositive("  V1 (취하는 부피, mL) > ");
        double c2 = InputUtils.readPositive("  C2 (목표 농도) > ");
        double v2 = c1 * v1 / c2;
        printResult("V2", v2, "C1="+c1+" C2="+c2+" V1="+v1+"mL V2="+v2+"mL");
    }

    private static void calcC1() {
        double v1 = InputUtils.readPositive("  V1 (취한 부피, mL) > ");
        double c2 = InputUtils.readPositive("  C2 (희석 후 농도) > ");
        double v2 = InputUtils.readPositive("  V2 (최종 부피, mL) > ");
        double c1 = c2 * v2 / v1;
        printResult("C1", c1, "C1="+c1+" C2="+c2+" V1="+v1+"mL V2="+v2+"mL");
    }

    private static void calcV1() {
        double c1 = InputUtils.readPositive("  C1 (원액 농도) > ");
        double c2 = InputUtils.readPositive("  C2 (목표 농도) > ");
        double v2 = InputUtils.readPositive("  V2 (최종 부피, mL) > ");
        double v1 = c2 * v2 / c1;
        printResult("V1", v1, "C1="+c1+" C2="+c2+" V1="+v1+"mL V2="+v2+"mL");
    }

    private static void serialDilution() {
        double initConc = InputUtils.readPositive("  초기 농도 (C0) > ");
        double factor   = InputUtils.readPositive("  희석 배수 (예: 10 = 1:10) > ");
        int    steps    = InputUtils.readInt("  희석 단계 수 (1-10) > ", 1, 10);

        System.out.println("\n  ──────── 연속 희석 결과 ────────");
        System.out.printf("  단계 0: %.6e%n", initConc);
        double conc = initConc;
        for (int i = 1; i <= steps; i++) {
            conc = conc / factor;
            System.out.printf("  단계 %d: %.6e  (1:%,.0f 희석)%n", i, conc, Math.pow(factor, i));
        }
        System.out.println("  ────────────────────────────────");
        CalculationHistory.add("연속희석", String.format("C0=%.4e ÷%.0f × %d단계 → %.4e", initConc, factor, steps, conc));
    }

    private static void printResult(String label, double val, String rec) {
        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  %s = %.6f%n", label, val);
        System.out.printf("  희석 배수: 1 / %.2f%n", val > 0 ? (label.startsWith("C2") ? (double)(int)(val) : val) : 1);
        System.out.println("  ──────────────────────");
        CalculationHistory.add("희석계산기", rec);
    }
}
