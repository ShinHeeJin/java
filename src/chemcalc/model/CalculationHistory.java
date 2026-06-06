package chemcalc.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;

public class CalculationHistory {

    private static final int MAX = 20;
    private static final Deque<String> history = new ArrayDeque<>();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void add(String module, String entry) {
        String record = String.format("[%s] %-12s | %s", LocalTime.now().format(FMT), module, entry);
        if (history.size() >= MAX) history.pollFirst();
        history.addLast(record);
    }

    public static void print() {
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("  계산 히스토리 (최근 " + MAX + "개)");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        if (history.isEmpty()) {
            System.out.println("  기록 없음");
        } else {
            int i = 1;
            for (String s : history) {
                System.out.printf("  %2d. %s%n", i++, s);
            }
        }
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    public static void clear() {
        history.clear();
        System.out.println("  히스토리가 지워졌습니다.");
    }
}
