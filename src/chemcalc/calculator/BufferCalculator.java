package chemcalc.calculator;

import chemcalc.model.CalculationHistory;
import chemcalc.util.InputUtils;

/**
 * 버퍼 계산기 — Henderson-Hasselbalch 방정식
 */
public class BufferCalculator {

    public static void run() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│         [3] 버퍼 계산기              │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.println("  pH = pKa + log([A⁻] / [HA])");
        System.out.println();
        System.out.println("  1. pH 계산    (pKa + 비율 → pH)");
        System.out.println("  2. 비율 계산  (pKa + pH → [A⁻]/[HA])");
        System.out.println("  3. 버퍼 조제  (목표 pH + 총 부피 → 필요량)");
        System.out.println("  4. 상용 버퍼 pKa 참고표");
        System.out.println("  0. 뒤로");

        String sel = InputUtils.readMenu("  선택 > ");
        switch (sel) {
            case "1" -> calcPH();
            case "2" -> calcRatio();
            case "3" -> prepBuffer();
            case "4" -> printPKaTable();
            case "0" -> {}
            default  -> System.out.println("  ⚠  잘못된 선택");
        }
    }

    private static void calcPH() {
        double pka   = InputUtils.readDouble("  pKa > ");
        double ratio = InputUtils.readPositive("  [A⁻]/[HA] 비율 > ");
        double ph    = pka + Math.log10(ratio);

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  pH = %.4f%n", ph);
        System.out.printf("  버퍼 용량 최대 범위: pH %.1f ~ %.1f%n", pka - 1, pka + 1);
        System.out.println("  ──────────────────────");
        CalculationHistory.add("버퍼pH", String.format("pKa=%.2f ratio=%.3f → pH=%.4f", pka, ratio, ph));
    }

    private static void calcRatio() {
        double pka = InputUtils.readDouble("  pKa > ");
        double ph  = InputUtils.readDouble("  목표 pH > ");
        double ratio = Math.pow(10, ph - pka);

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  [A⁻] / [HA]  = %.4f%n", ratio);
        if (ratio > 1) {
            System.out.printf("  비율 (A⁻:HA) = %.1f : 1%n", ratio);
        } else {
            System.out.printf("  비율 (A⁻:HA) = 1 : %.1f%n", 1.0 / ratio);
        }
        double percentBase = ratio / (1 + ratio) * 100;
        System.out.printf("  [A⁻] 비율   = %.1f%%%n", percentBase);
        System.out.printf("  [HA] 비율   = %.1f%%%n", 100 - percentBase);
        System.out.println("  ──────────────────────");
        CalculationHistory.add("버퍼비율", String.format("pKa=%.2f pH=%.2f → [A⁻]/[HA]=%.4f", pka, ph, ratio));
    }

    private static void prepBuffer() {
        double pka      = InputUtils.readDouble("  pKa > ");
        double ph       = InputUtils.readDouble("  목표 pH > ");
        double concM    = InputUtils.readPositive("  버퍼 총 농도 (M) > ");
        double volML    = InputUtils.readPositive("  최종 부피 (mL) > ");
        double mwAcid   = InputUtils.readPositive("  산(HA) 분자량 (g/mol) > ");
        double mwBase   = InputUtils.readPositive("  염기(A⁻) 분자량 (g/mol) > ");

        double ratio     = Math.pow(10, ph - pka);
        double totalMol  = concM * volML / 1000.0;
        double molBase   = totalMol * ratio / (1 + ratio);
        double molAcid   = totalMol - molBase;

        System.out.println("\n  ──────── 버퍼 조제 레시피 ────────");
        System.out.printf("  실제 pH     : %.4f%n", ph);
        System.out.printf("  HA  필요량  : %.4f mmol → %.4f g%n", molAcid * 1000, molAcid * mwAcid);
        System.out.printf("  A⁻  필요량  : %.4f mmol → %.4f g%n", molBase * 1000, molBase * mwBase);
        System.out.printf("  최종 부피   : %.1f mL로 맞춤%n", volML);
        System.out.println("  → 두 물질 용해 후 증류수로 최종 부피 조정");
        System.out.println("  ──────────────────────────────────");
        CalculationHistory.add("버퍼조제",
            String.format("pH=%.2f %.2fM %.0fmL: HA=%.4fg A⁻=%.4fg", ph, concM, volML, molAcid * mwAcid, molBase * mwBase));
    }

    private static void printPKaTable() {
        System.out.println("\n  ──────── 상용 버퍼 pKa 참고 ────────");
        System.out.println("  버퍼명              pKa    유효 pH 범위");
        System.out.println("  ─────────────────────────────────────");
        System.out.println("  Citric acid         3.13   2.1 – 4.1");
        System.out.println("  Acetic acid         4.76   3.8 – 5.8");
        System.out.println("  MES                 6.15   5.5 – 6.7");
        System.out.println("  PIPES               6.76   6.1 – 7.5");
        System.out.println("  MOPS                7.20   6.5 – 7.9");
        System.out.println("  HEPES               7.48   6.8 – 8.2");
        System.out.println("  Tris                8.06   7.0 – 9.0");
        System.out.println("  Boric acid          9.24   8.2 – 10.3");
        System.out.println("  CAPS               10.40   9.7 – 11.1");
        System.out.println("  Phosphate (1→2)     7.20   5.8 – 8.0");
        System.out.println("  Phosphate (2→3)    12.35  11.3 – 13.0");
        System.out.println("  ─────────────────────────────────────");
    }
}
