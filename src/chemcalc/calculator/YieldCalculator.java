package chemcalc.calculator;

import chemcalc.model.CalculationHistory;
import chemcalc.util.InputUtils;

/**
 * 수율 계산기 — 이론 수율, % 수율, 원자 경제성
 */
public class YieldCalculator {

    public static void run() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│         [4] 수율 계산기              │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.println("  1. % 수율 계산");
        System.out.println("  2. 이론 수율 계산");
        System.out.println("  3. 원자 경제성 (Atom Economy)");
        System.out.println("  4. E-factor 계산");
        System.out.println("  0. 뒤로");

        String sel = InputUtils.readMenu("  선택 > ");
        switch (sel) {
            case "1" -> percentYield();
            case "2" -> theoreticalYield();
            case "3" -> atomEconomy();
            case "4" -> eFactor();
            case "0" -> {}
            default  -> System.out.println("  ⚠  잘못된 선택");
        }
    }

    private static void percentYield() {
        System.out.println("\n  [이론 수율을 먼저 계산합니다]");
        double limitMass = InputUtils.readPositive("  한계 시약 질량 (g) > ");
        double limitMW   = InputUtils.readPositive("  한계 시약 분자량 (g/mol) > ");
        double prodMW    = InputUtils.readPositive("  생성물 분자량 (g/mol) > ");
        double stoich    = InputUtils.readPositive("  화학양론 계수 (생성물/한계시약, 예: 1.0) > ");

        double limitMol   = limitMass / limitMW;
        double theoMass   = limitMol * stoich * prodMW;
        double actualMass = InputUtils.readPositive("\n  실제 얻은 생성물 질량 (g) > ");
        double pctYield   = actualMass / theoMass * 100;

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  한계 시약 몰수  = %.6f mol%n", limitMol);
        System.out.printf("  이론 수율       = %.4f g%n",   theoMass);
        System.out.printf("  실제 수율       = %.4f g%n",   actualMass);
        System.out.printf("  %% 수율          = %.2f%%%n",  pctYield);
        System.out.println(yieldGrade(pctYield));
        System.out.println("  ──────────────────────");
        CalculationHistory.add("수율계산", String.format("이론=%.4fg 실제=%.4fg → %.2f%%", theoMass, actualMass, pctYield));
    }

    private static void theoreticalYield() {
        double limitMass = InputUtils.readPositive("  한계 시약 질량 (g) > ");
        double limitMW   = InputUtils.readPositive("  한계 시약 분자량 (g/mol) > ");
        double prodMW    = InputUtils.readPositive("  생성물 분자량 (g/mol) > ");
        double stoich    = InputUtils.readPositive("  화학양론 계수 > ");

        double limitMol = limitMass / limitMW;
        double theoMass = limitMol * stoich * prodMW;

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  한계 시약 몰수  = %.6f mol%n", limitMol);
        System.out.printf("  이론 수율       = %.4f g%n",   theoMass);
        System.out.printf("                  = %.2f mg%n",  theoMass * 1000);
        System.out.printf("                  = %.4f mmol%n", limitMol * stoich * 1000);
        System.out.println("  ──────────────────────");
        CalculationHistory.add("이론수율", String.format("%.4fg / %.2f → %.4fg", limitMass, limitMW, theoMass));
    }

    private static void atomEconomy() {
        System.out.println("\n  원자 경제성 = (목표 생성물 MW 합) / (모든 반응물 MW 합) × 100");
        double targetMW = InputUtils.readPositive("  목표 생성물 분자량 합 (g/mol) > ");
        double reactMW  = InputUtils.readPositive("  모든 반응물 분자량 합 (g/mol) > ");
        double ae = targetMW / reactMW * 100;

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  원자 경제성 = %.2f%%%n", ae);
        System.out.println(ae >= 100 ? "  ★ 부산물 없음 (100%)" :
                           ae >= 80  ? "  ✓ 우수한 원자 경제성" :
                           ae >= 50  ? "  △ 보통 — 개선 여지 있음" :
                                       "  ✗ 낮음 — 그린 케미스트리 재검토 필요");
        System.out.println("  ──────────────────────");
        CalculationHistory.add("원자경제성", String.format("%.2f/%.2f = %.2f%%", targetMW, reactMW, ae));
    }

    private static void eFactor() {
        System.out.println("\n  E-factor = (폐기물 kg) / (생성물 kg)  — 낮을수록 친환경");
        double waste  = InputUtils.readPositive("  총 폐기물 양 (g) > ");
        double product = InputUtils.readPositive("  생성물 양 (g) > ");
        double ef = waste / product;

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  E-factor = %.2f%n", ef);
        System.out.println(ef < 5   ? "  ★ 우수 (정밀화학 기준 달성)" :
                           ef < 25  ? "  ✓ 양호" :
                           ef < 100 ? "  △ 개선 권고" :
                                      "  ✗ 높음 — 용매 회수·폐기물 저감 필요");
        System.out.printf("  참고: 제약(25-100), 정밀화학(5-50), 석유화학(<1)%n");
        System.out.println("  ──────────────────────");
        CalculationHistory.add("E-factor", String.format("폐기물=%.2fg 생성물=%.2fg → EF=%.2f", waste, product, ef));
    }

    private static String yieldGrade(double pct) {
        if (pct >= 95) return "  ★★★ 정량적 수율 (Quantitative)";
        if (pct >= 80) return "  ★★  우수한 수율";
        if (pct >= 60) return "  ★   양호한 수율";
        if (pct >= 40) return "  △   보통 수율 — 반응 조건 검토 권장";
        return "  ✗   낮은 수율 — 최적화 필요";
    }
}
