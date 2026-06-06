package chemcalc.calculator;

import chemcalc.model.CalculationHistory;
import chemcalc.util.InputUtils;

/**
 * 몰 계산기 — 질량/몰수/분자량 상호 변환
 */
public class MoleCalculator {

    public static void run() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│         [1] 몰 계산기                │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.println("  1. 질량 → 몰수  (mass + MW → mol)");
        System.out.println("  2. 몰수 → 질량  (mol + MW → mass)");
        System.out.println("  3. 당량 계산     (mol × equiv)");
        System.out.println("  0. 뒤로");

        String sel = InputUtils.readMenu("  선택 > ");
        switch (sel) {
            case "1" -> massToMol();
            case "2" -> molToMass();
            case "3" -> equivCalc();
            case "0" -> {}
            default -> System.out.println("  ⚠  잘못된 선택");
        }
    }

    private static void massToMol() {
        double mass = InputUtils.readPositive("  질량 (g) > ");
        double mw   = InputUtils.readPositive("  분자량 (g/mol) > ");

        double mol  = mass / mw;
        double mmol = mol * 1_000;
        double umol = mol * 1_000_000;

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  mol   = %.6f mol%n",  mol);
        System.out.printf("  mmol  = %.4f mmol%n", mmol);
        System.out.printf("  μmol  = %.2f μmol%n", umol);
        System.out.println("  ──────────────────────");

        String rec = String.format("%.4f g / %.2f g/mol = %.6f mol", mass, mw, mol);
        CalculationHistory.add("몰계산기", rec);
    }

    private static void molToMass() {
        double mol = InputUtils.readPositive("  몰수 (mol) > ");
        double mw  = InputUtils.readPositive("  분자량 (g/mol) > ");

        double mass  = mol * mw;
        double massM = mol * 1_000 * mw;  // mmol → mg

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  질량  = %.4f g%n",  mass);
        System.out.printf("  질량  = %.2f mg (%.4f mmol 기준)%n", massM, mol * 1000);
        System.out.println("  ──────────────────────");

        CalculationHistory.add("몰계산기", String.format("%.4f mol × %.2f = %.4f g", mol, mw, mass));
    }

    private static void equivCalc() {
        double baseMol = InputUtils.readPositive("  기준 물질 몰수 (mol) > ");
        double equiv   = InputUtils.readPositive("  당량 (equiv) > ");
        double mw      = InputUtils.readPositive("  당량 물질 분자량 (g/mol) > ");

        double targetMol  = baseMol * equiv;
        double targetMass = targetMol * mw;

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  필요 몰수  = %.6f mol%n",  targetMol);
        System.out.printf("  필요 질량  = %.4f g%n",    targetMass);
        System.out.printf("            = %.2f mg%n",    targetMass * 1000);
        System.out.println("  ──────────────────────");

        CalculationHistory.add("당량계산",
            String.format("%.4f mol × %.2f equiv × %.2f = %.4f g", baseMol, equiv, mw, targetMass));
    }
}
