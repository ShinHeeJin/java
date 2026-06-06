package chemcalc.calculator;

import chemcalc.model.CalculationHistory;
import chemcalc.util.InputUtils;

/**
 * 칼럼 크로마토그래피 계산기
 */
public class ColumnCalculator {

    public static void run() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│         [5] 칼럼 계산기              │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.println("  1. 실리카 양 & 칼럼 크기 계산");
        System.out.println("  2. Rf 값으로 분리 가능성 평가");
        System.out.println("  3. 용리액 부피 추정");
        System.out.println("  0. 뒤로");

        String sel = InputUtils.readMenu("  선택 > ");
        switch (sel) {
            case "1" -> silicaCalc();
            case "2" -> rfEval();
            case "3" -> eluentVolume();
            case "0" -> {}
            default  -> System.out.println("  ⚠  잘못된 선택");
        }
    }

    private static void silicaCalc() {
        double compoundMg = InputUtils.readPositive("  정제할 화합물 양 (mg) > ");

        System.out.println("\n  분리 난이도를 선택하세요:");
        System.out.println("  1. 쉬움  (ΔRf > 0.2)  → 실리카 30배");
        System.out.println("  2. 보통  (ΔRf 0.1~0.2) → 실리카 50배");
        System.out.println("  3. 어려움 (ΔRf < 0.1) → 실리카 100배");
        int diff = InputUtils.readInt("  선택 > ", 1, 3);
        double ratio = diff == 1 ? 30 : diff == 2 ? 50 : 100;

        double silicaG    = compoundMg / 1000 * ratio;
        double columnCm3  = silicaG / 0.5;   // 실리카 밀도 ~0.5 g/cm³
        double diameter   = estimateDiameter(columnCm3);
        double height     = columnCm3 / (Math.PI * diameter * diameter / 4);

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  실리카 양    = %.1f g%n",  silicaG);
        System.out.printf("  칼럼 부피    = %.1f cm³%n", columnCm3);
        System.out.printf("  권장 직경    = %.1f cm%n",  diameter);
        System.out.printf("  충전 높이    = %.1f cm%n",  height);
        System.out.printf("  용리액 총량  = %.0f ~ %.0f mL (약 10~15 column volume)%n",
                          columnCm3 * 10, columnCm3 * 15);
        System.out.println("  ──────────────────────");
        CalculationHistory.add("칼럼계산",
            String.format("%.0fmg × %d = %.1fg 실리카, %.1fcm × %.1fcm", compoundMg, (int) ratio, silicaG, diameter, height));
    }

    private static double estimateDiameter(double vol) {
        if (vol < 10)  return 1.0;
        if (vol < 30)  return 1.5;
        if (vol < 80)  return 2.0;
        if (vol < 200) return 3.0;
        if (vol < 500) return 4.0;
        return 5.0;
    }

    private static void rfEval() {
        System.out.println("\n  TLC Rf 값 입력 (0.0 ~ 1.0):");
        double rf1 = InputUtils.readPositive("  목표 화합물 Rf > ");
        double rf2 = InputUtils.readPositive("  불순물/부산물 Rf > ");
        if (rf1 > 1 || rf2 > 1) { System.out.println("  ⚠  Rf는 0~1 범위여야 합니다."); return; }

        double delta = Math.abs(rf1 - rf2);

        System.out.println("\n  ──────── Rf 분석 ────────");
        System.out.printf("  ΔRf = %.3f%n", delta);
        if (delta >= 0.2) {
            System.out.println("  ✓ 분리 용이 — 기본 실리카 칼럼으로 충분");
            System.out.println("  권장 Rf(목표): 0.2~0.4 범위로 조정");
        } else if (delta >= 0.1) {
            System.out.println("  △ 분리 가능 — 실리카 많이 사용, 천천히 용리");
            System.out.println("  gradient 용리 고려");
        } else {
            System.out.println("  ✗ 분리 어려움 — 다음을 고려하세요:");
            System.out.println("    • 역상(Reverse Phase) HPLC");
            System.out.println("    • 다른 용리액 시스템 탐색");
            System.out.println("    • 재결정 또는 다른 정제 방법");
        }
        System.out.printf("  목표 화합물 Rf %.2f → %s%n", rf1,
            rf1 < 0.15 ? "너무 낮음 (용리액 극성 높이기)" :
            rf1 > 0.35 ? "너무 높음 (용리액 극성 낮추기)" : "적정 범위");
        System.out.println("  ─────────────────────────");
        CalculationHistory.add("Rf평가", String.format("Rf1=%.2f Rf2=%.2f ΔRf=%.3f", rf1, rf2, delta));
    }

    private static void eluentVolume() {
        double colVol   = InputUtils.readPositive("  칼럼 부피 (mL) > ");
        double fractions = InputUtils.readPositive("  수집할 분획 수 > ");
        double fracVol  = InputUtils.readPositive("  분획 부피 (mL/tube) > ");

        double totalVol = fractions * fracVol;
        double cvRatio  = totalVol / colVol;

        System.out.println("\n  ──────── 용리액 계획 ────────");
        System.out.printf("  총 용리액 부피   = %.1f mL%n", totalVol);
        System.out.printf("  Column Volume 배수 = %.1f CV%n", cvRatio);
        System.out.printf("  분획 수           = %.0f개%n",  fractions);
        System.out.printf("  분획당 부피       = %.1f mL%n", fracVol);
        System.out.println("  권장: 목표물 Rf 0.25 기준 ~3~5 CV에서 용출 예상");
        System.out.println("  ────────────────────────────");
        CalculationHistory.add("용리액계획", String.format("%.0f분획 × %.1fmL = %.1fmL (%.1fCV)", fractions, fracVol, totalVol, cvRatio));
    }
}
