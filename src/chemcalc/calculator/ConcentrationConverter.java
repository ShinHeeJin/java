package chemcalc.calculator;

import chemcalc.model.CalculationHistory;
import chemcalc.util.InputUtils;

/**
 * 농도 변환기 — M, %, ppm, mg/mL, N 전방향 변환
 */
public class ConcentrationConverter {

    public static void run() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│         [6] 농도 변환기              │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.println("  1. 몰 농도 (M) 기준으로 전체 변환");
        System.out.println("  2. mg/mL  기준으로 전체 변환");
        System.out.println("  3. % w/v  기준으로 전체 변환");
        System.out.println("  4. ppm    기준으로 전체 변환");
        System.out.println("  5. 노르말 농도 (N) 계산");
        System.out.println("  0. 뒤로");

        String sel = InputUtils.readMenu("  선택 > ");
        switch (sel) {
            case "1" -> fromMolarity();
            case "2" -> fromMgMl();
            case "3" -> fromPercent();
            case "4" -> fromPpm();
            case "5" -> normalityCalc();
            case "0" -> {}
            default  -> System.out.println("  ⚠  잘못된 선택");
        }
    }

    private static void fromMolarity() {
        double M  = InputUtils.readPositive("  몰 농도 (M = mol/L) > ");
        double mw = InputUtils.readPositive("  분자량 (g/mol) > ");

        double mgMl   = M * mw;                  // g/L = mg/mL
        double pctWV  = mgMl / 10;               // % w/v
        double ppmMgL = mgMl * 1000;             // mg/L = ppm (수용액)

        printAllConc(M, mgMl, pctWV, ppmMgL, M, mw);
    }

    private static void fromMgMl() {
        double mgMl = InputUtils.readPositive("  농도 (mg/mL) > ");
        double mw   = InputUtils.readPositive("  분자량 (g/mol) > ");

        double M      = mgMl / mw;
        double pctWV  = mgMl / 10;
        double ppmMgL = mgMl * 1000;

        printAllConc(M, mgMl, pctWV, ppmMgL, M, mw);
    }

    private static void fromPercent() {
        double pct = InputUtils.readPositive("  % w/v 농도 (예: 0.9 for 0.9%) > ");
        double mw  = InputUtils.readPositive("  분자량 (g/mol) > ");

        double mgMl   = pct * 10;
        double M      = mgMl / mw;
        double ppmMgL = mgMl * 1000;

        printAllConc(M, mgMl, pct, ppmMgL, M, mw);
    }

    private static void fromPpm() {
        double ppm = InputUtils.readPositive("  ppm (= mg/L, 수용액 기준) > ");
        double mw  = InputUtils.readPositive("  분자량 (g/mol) > ");

        double mgMl  = ppm / 1000;
        double M     = mgMl / mw;
        double pctWV = mgMl / 10;

        printAllConc(M, mgMl, pctWV, ppm, M, mw);
    }

    private static void printAllConc(double M, double mgMl, double pctWV, double ppmMgL, double origM, double mw) {
        System.out.println("\n  ──────── 전체 농도 단위 변환 ────────");
        System.out.printf("  몰 농도   (M)    = %.6f mol/L%n",  M);
        System.out.printf("  mM              = %.4f mM%n",      M * 1000);
        System.out.printf("  μM              = %.2f μM%n",      M * 1_000_000);
        System.out.printf("  mg/mL           = %.4f mg/mL%n",   mgMl);
        System.out.printf("  μg/mL           = %.2f μg/mL%n",  mgMl * 1000);
        System.out.printf("  %% w/v           = %.4f%%%n",      pctWV);
        System.out.printf("  ppm (mg/L)      = %.2f ppm%n",     ppmMgL);
        System.out.printf("  ppb (μg/L)      = %.2f ppb%n",     ppmMgL * 1000);
        System.out.println("  ─────────────────────────────────────");
        CalculationHistory.add("농도변환", String.format("M=%.4e mg/mL=%.4f ppm=%.2f", M, mgMl, ppmMgL));
    }

    private static void normalityCalc() {
        System.out.println("\n  N = M × n 당량수");
        double M  = InputUtils.readPositive("  몰 농도 (M) > ");
        double n  = InputUtils.readPositive("  당량수 (n-equiv, 예: H2SO4=2, NaOH=1) > ");
        double N  = M * n;

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  노르말 농도 (N)  = %.4f N%n",  N);
        System.out.printf("  밀리당량        = %.2f meq/L%n", N * 1000);
        System.out.printf("  몰 농도 (M)     = %.4f M%n",    M);
        System.out.println("  ──────────────────────");
        CalculationHistory.add("노르말농도", String.format("M=%.4f × n=%.0f → N=%.4f", M, n, N));
    }
}
