package chemcalc.calculator;

import chemcalc.model.CalculationHistory;
import chemcalc.util.InputUtils;

/**
 * 화학 특화 단위 변환기 — 온도/압력/에너지/길이/부피
 */
public class UnitConverter {

    public static void run() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│         [7] 단위 변환기              │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.println("  1. 온도   (°C / K / °F)");
        System.out.println("  2. 압력   (atm / Pa / bar / mmHg / psi)");
        System.out.println("  3. 에너지 (J / cal / eV / kJ/mol / kcal/mol)");
        System.out.println("  4. 길이   (Å / nm / pm / m)");
        System.out.println("  5. 부피   (L / mL / μL / cm³ / in³)");
        System.out.println("  6. 질량   (g / kg / mg / μg / lb / oz)");
        System.out.println("  0. 뒤로");

        String sel = InputUtils.readMenu("  선택 > ");
        switch (sel) {
            case "1" -> temperature();
            case "2" -> pressure();
            case "3" -> energy();
            case "4" -> length();
            case "5" -> volume();
            case "6" -> mass();
            case "0" -> {}
            default  -> System.out.println("  ⚠  잘못된 선택");
        }
    }

    private static void temperature() {
        System.out.println("  입력 단위: 1=°C  2=K  3=°F");
        int from = InputUtils.readInt("  선택 > ", 1, 3);
        double val = InputUtils.readDouble("  값 > ");

        double celsius = switch (from) {
            case 1 -> val;
            case 2 -> val - 273.15;
            case 3 -> (val - 32) * 5.0 / 9.0;
            default -> throw new IllegalStateException();
        };

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  °C = %.4f%n", celsius);
        System.out.printf("  K  = %.4f%n", celsius + 273.15);
        System.out.printf("  °F = %.4f%n", celsius * 9.0 / 5.0 + 32);
        System.out.println("  ──────────────────────");
        CalculationHistory.add("온도변환", String.format("입력=%.2f → %.4f°C / %.4fK", val, celsius, celsius + 273.15));
    }

    private static void pressure() {
        System.out.println("  입력 단위: 1=atm  2=Pa  3=bar  4=mmHg  5=psi");
        int from = InputUtils.readInt("  선택 > ", 1, 5);
        double val = InputUtils.readPositive("  값 > ");

        double pa = switch (from) {
            case 1 -> val * 101325.0;
            case 2 -> val;
            case 3 -> val * 100000.0;
            case 4 -> val * 133.322;
            case 5 -> val * 6894.76;
            default -> throw new IllegalStateException();
        };

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  atm  = %.6f%n",    pa / 101325.0);
        System.out.printf("  Pa   = %.2f%n",    pa);
        System.out.printf("  kPa  = %.4f%n",    pa / 1000);
        System.out.printf("  bar  = %.6f%n",    pa / 100000.0);
        System.out.printf("  mmHg = %.4f%n",    pa / 133.322);
        System.out.printf("  torr = %.4f%n",    pa / 133.322);
        System.out.printf("  psi  = %.4f%n",    pa / 6894.76);
        System.out.println("  ──────────────────────");
        CalculationHistory.add("압력변환", String.format("입력=%.4f → %.6fatm / %.2fPa", val, pa / 101325.0, pa));
    }

    private static void energy() {
        System.out.println("  입력 단위: 1=J  2=cal  3=eV  4=kJ/mol  5=kcal/mol");
        int from = InputUtils.readInt("  선택 > ", 1, 5);
        double val = InputUtils.readDouble("  값 > ");

        final double NA = 6.02214076e23;
        final double eVtoJ = 1.60218e-19;

        double j = switch (from) {
            case 1 -> val;
            case 2 -> val * 4.184;
            case 3 -> val * eVtoJ;
            case 4 -> val * 1000 / NA;
            case 5 -> val * 4184 / NA;
            default -> throw new IllegalStateException();
        };

        System.out.println("\n  ──────── 결과 (단분자 기준) ────────");
        System.out.printf("  J           = %.6e%n",  j);
        System.out.printf("  cal         = %.6e%n",  j / 4.184);
        System.out.printf("  eV          = %.6e%n",  j / eVtoJ);
        System.out.println("  ── 몰 단위 ──────────────────────────");
        System.out.printf("  kJ/mol      = %.4f%n",  j * NA / 1000);
        System.out.printf("  kcal/mol    = %.4f%n",  j * NA / 4184);
        System.out.printf("  J/mol       = %.4f%n",  j * NA);
        System.out.println("  ─────────────────────────────────────");
        CalculationHistory.add("에너지변환", String.format("입력=%.4e → %.4fkJ/mol", val, j * NA / 1000));
    }

    private static void length() {
        System.out.println("  입력 단위: 1=Å  2=nm  3=pm  4=m  5=cm");
        int from = InputUtils.readInt("  선택 > ", 1, 5);
        double val = InputUtils.readPositive("  값 > ");

        double m = switch (from) {
            case 1 -> val * 1e-10;
            case 2 -> val * 1e-9;
            case 3 -> val * 1e-12;
            case 4 -> val;
            case 5 -> val * 1e-2;
            default -> throw new IllegalStateException();
        };

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  Å  = %.6e%n", m / 1e-10);
        System.out.printf("  nm = %.6e%n", m / 1e-9);
        System.out.printf("  pm = %.6e%n", m / 1e-12);
        System.out.printf("  m  = %.6e%n", m);
        System.out.printf("  cm = %.6e%n", m / 1e-2);
        System.out.println("  ──────────────────────");
        CalculationHistory.add("길이변환", String.format("입력=%.4e → %.4enm", val, m / 1e-9));
    }

    private static void volume() {
        System.out.println("  입력 단위: 1=L  2=mL  3=μL  4=cm³  5=nL");
        int from = InputUtils.readInt("  선택 > ", 1, 5);
        double val = InputUtils.readPositive("  값 > ");

        double L = switch (from) {
            case 1 -> val;
            case 2 -> val / 1_000;
            case 3 -> val / 1_000_000;
            case 4 -> val / 1_000;
            case 5 -> val / 1_000_000_000;
            default -> throw new IllegalStateException();
        };

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  L   = %.6e%n", L);
        System.out.printf("  mL  = %.4f%n",  L * 1_000);
        System.out.printf("  μL  = %.2f%n",  L * 1_000_000);
        System.out.printf("  nL  = %.2f%n",  L * 1_000_000_000);
        System.out.printf("  cm³ = %.4f%n",  L * 1_000);
        System.out.println("  ──────────────────────");
        CalculationHistory.add("부피변환", String.format("입력=%.4e → %.4fmL", val, L * 1000));
    }

    private static void mass() {
        System.out.println("  입력 단위: 1=g  2=kg  3=mg  4=μg  5=lb  6=oz");
        int from = InputUtils.readInt("  선택 > ", 1, 6);
        double val = InputUtils.readPositive("  값 > ");

        double g = switch (from) {
            case 1 -> val;
            case 2 -> val * 1_000;
            case 3 -> val / 1_000;
            case 4 -> val / 1_000_000;
            case 5 -> val * 453.592;
            case 6 -> val * 28.3495;
            default -> throw new IllegalStateException();
        };

        System.out.println("\n  ──────── 결과 ────────");
        System.out.printf("  kg  = %.6f%n",  g / 1_000);
        System.out.printf("  g   = %.4f%n",  g);
        System.out.printf("  mg  = %.2f%n",  g * 1_000);
        System.out.printf("  μg  = %.2f%n",  g * 1_000_000);
        System.out.printf("  lb  = %.6f%n",  g / 453.592);
        System.out.printf("  oz  = %.4f%n",  g / 28.3495);
        System.out.println("  ──────────────────────");
        CalculationHistory.add("질량변환", String.format("입력=%.4e → %.4fg", val, g));
    }
}
