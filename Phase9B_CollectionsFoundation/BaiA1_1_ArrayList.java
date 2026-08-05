/*
 * Bai Phu A.1.1: ArrayList mo bung
 *
 * Ben trong ArrayList chi la 1 mang Object[]:
 *   - size     : so phan tu dang co
 *   - capacity : do dai that cua mang (>= size)
 *   - Khi size == capacity -> resize: cap moi = cap cu * 1.5
 *
 * 2 demo:
 *   1. Capacity tracker — peek mang noi bo bang reflection, thay cap nhay 1.5x
 *   2. add cuoi O(1) vs add(0,x) O(n) — thay chenh lech thoi gian that
 *
 * Note: reflection chi dung de hoc, production code khong nen lam.
 */

import java.lang.reflect.Field;
import java.util.ArrayList;

public class BaiA1_1_ArrayList {

    public static void main(String[] args) throws Exception {
        // demo1_CapacityTracker();
        demo2_AddCuoiVsAddDau();
    }

    // -------------------------------------------------------
    // DEMO 1: Capacity tracker
    // Doc field private 'elementData' bang reflection
    // -> thay capacity nhay theo 1.5x moi lan resize
    // -------------------------------------------------------
    static void demo1_CapacityTracker() throws Exception {
        System.out.println(">>> DEMO 1: Capacity tracker (peek bang reflection)\n");

        ArrayList<Integer> list = new ArrayList<>();
        Field f = ArrayList.class.getDeclaredField("elementData");
        f.setAccessible(true);

        System.out.println("  add  | size | capacity | ghi chu");
        System.out.println("  -----|------|----------|--------");

        int prevCap = -1;
        for (int i = 1; i <= 200; i++) {
            list.add(i);
            int cap = ((Object[]) f.get(list)).length;

            if (cap != prevCap) {
                String note = prevCap == -1
                    ? "lan dau"
                    : "RESIZE " + prevCap + " -> " + cap
                        + String.format(" (x%.2f)", (double) cap / prevCap);
                System.out.printf("  %4d | %4d | %8d | %s%n", i, list.size(), cap, note);
                prevCap = cap;
            }
        }
        System.out.println("\n  Cong thuc: newCap = oldCap + (oldCap >> 1)  tuc la x1.5\n");
    }

    // -------------------------------------------------------
    // DEMO 2: add cuoi vs add(0, x)
    // add cuoi : O(1) amortized
    // add dau  : O(n) moi lan -> tong O(n^2)
    // -------------------------------------------------------
    static void demo2_AddCuoiVsAddDau() {
        System.out.println(">>> DEMO 2: add CUOI vs add(0,x) — 100,000 lan\n");

        int N = 100_000;

        long t1 = System.currentTimeMillis();
        ArrayList<Integer> l1 = new ArrayList<>();
        for (int i = 0; i < N; i++) l1.add(i);
        long tCuoi = System.currentTimeMillis() - t1;

        long t2 = System.currentTimeMillis();
        ArrayList<Integer> l2 = new ArrayList<>();
        for (int i = 0; i < N; i++) l2.add(0, i);
        long tDau = System.currentTimeMillis() - t2;

        System.out.printf("  add cuoi  : %4d ms  O(1) amortized%n", tCuoi);
        System.out.printf("  add(0,x)  : %4d ms  O(n^2) tong cong  (~%.0fx cham hon)%n",
            tDau, (double) tDau / Math.max(tCuoi, 1));

        System.out.println("\n  Vi sao cham? Moi lan add dau, phai day ca mang qua phai 1 nac.");
        System.out.println("  100k lan = 1+2+...+100k = ~5 ti thao tac copy.");
        System.out.println("\n  Fix: dung ArrayDeque.addFirst() neu can chen dau lien tuc.");
    }
}