package chemcalc.util;

import java.util.Scanner;

public class InputUtils {

    private static final Scanner sc = new Scanner(System.in);

    public static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                double val = Double.parseDouble(line);
                if (Double.isNaN(val) || Double.isInfinite(val)) {
                    System.out.println("  ⚠  유효한 숫자를 입력하세요.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  숫자만 입력 가능합니다.");
            }
        }
    }

    public static double readPositive(String prompt) {
        while (true) {
            double v = readDouble(prompt);
            if (v > 0) return v;
            System.out.println("  ⚠  0보다 큰 값을 입력하세요.");
        }
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) return val;
                System.out.printf("  ⚠  %d ~ %d 사이 값을 입력하세요.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  정수만 입력 가능합니다.");
            }
        }
    }

    public static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    public static String readMenu(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim().toUpperCase();
    }
}
