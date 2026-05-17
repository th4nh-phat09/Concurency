/*
 * Bai Phu A.1.1: ArrayList mo bung
 *
 * Cau hoi: ArrayList ben trong thuc su la gi? Resize hoat dong ra sao?
 *          Vi sao add(0, x) cham hon add cuoi?
 *
 * 2 demo:
 *   1. Capacity tracker - peek mang noi bo bang reflection
 *      -> thay capacity nhay: 10 -> 15 -> 22 -> 33 -> ...
 *   2. add cuoi vs add(0, x) - thay roi O(1) vs O(n^2)
 *
 * Luu y: Demo 1 dung java.lang.reflect.Field de doc field private
 *        'elementData' cua ArrayList. Production code KHONG nen lam.
 *        Day chi de hoc.
 */

import java.lang.reflect.Field;
import java.util.ArrayList;

public class BaiA1_1_ArrayList {

    public static void main(String[] args) throws Exception {

        System.out.println("=== Bai Phu A.1.1: ArrayList mo bung ===\n");

        demo1_CapacityTracker();
        demo2_AddCuoiVsAddDau();

        System.out.println("\n=== Ket luan ===");
        System.out.println("- ArrayList = Object[] elementData + size + modCount");
        System.out.println("- Capacity nhay theo cap so 1.5x: 10 -> 15 -> 22 -> 33 -> ...");
        System.out.println("- add cuoi: O(1) amortized (thi thoang resize O(n))");
        System.out.println("- add(0, x): O(n) moi lan -> 100k lan = O(n^2) = cham");
        System.out.println("- Tip: biet truoc size lon -> new ArrayList<>(N) de tranh resize");
    }

    // ============================================================
    // DEMO 1: Peek capacity bang reflection - thay resize that
    // ============================================================
    static void demo1_CapacityTracker() throws Exception {
        System.out.println(">>> DEMO 1: Capacity tracker - thay ArrayList resize that mat");
        System.out.println("    (Peek field private 'elementData' bang reflection)\n");

        ArrayList<Integer> list = new ArrayList<>();

        // Lay reference den field private 'elementData' cua class ArrayList
        // setAccessible(true) cho phep doc du la private (chi nen dung de hoc)
        Field f = ArrayList.class.getDeclaredField("elementData");
        f.setAccessible(true);

        System.out.println("    +-----+--------+-----------+-----------+");
        System.out.println("    | add | size   | capacity  | thay doi  |");
        System.out.println("    +-----+--------+-----------+-----------+");

        int prevCap = -1;
        int phienBan = 0;

        for (int i = 1; i <= 200; i++) {
            list.add(i);

            // Lay mang noi bo va xem .length la bao nhieu
            Object[] inner = (Object[]) f.get(list);
            int cap = inner.length;

            // Chi in khi capacity NHAY (resize) hoac lan dau
            if (cap != prevCap) {
                phienBan++;
                String thayDoi;
                if (prevCap == -1) {
                    thayDoi = "lan dau cap mang";
                } else {
                    thayDoi = "RESIZE: " + prevCap + " -> " + cap
                            + "  (x" + String.format("%.2f", (double) cap / prevCap) + ")";
                }
                System.out.printf("    | %3d | %6d | %9d | %s%n",
                        i, list.size(), cap, thayDoi);
                prevCap = cap;
            }
        }
        System.out.println("    +-----+--------+-----------+-----------+");
        System.out.println("    Tong " + phienBan + " lan capacity thay doi cho 200 phan tu");
        System.out.println("    -> Cong thuc: newCap = oldCap + (oldCap >> 1) = oldCap × 1.5");
        System.out.println();
    }

    // ============================================================
    // DEMO 2: add cuoi vs add(0, x) - 100k lan
    // ============================================================
    static void demo2_AddCuoiVsAddDau() {
        System.out.println(">>> DEMO 2: add CUOI vs add(0, x) chen DAU - 100,000 lan");
        System.out.println();

        int N = 100_000;

        // ----- Phien ban 1: add cuoi -----
        ArrayList<Integer> list1 = new ArrayList<>();
        long t1 = System.currentTimeMillis();
        for (int i = 0; i < N; i++) {
            list1.add(i);   // O(1) amortized
        }
        long timeAddCuoi = System.currentTimeMillis() - t1;

        // ----- Phien ban 2: add(0, x) chen dau -----
        ArrayList<Integer> list2 = new ArrayList<>();
        long t2 = System.currentTimeMillis();
        for (int i = 0; i < N; i++) {
            list2.add(0, i);   // O(n) moi lan -> tong O(n^2)
        }
        long timeAddDau = System.currentTimeMillis() - t2;

        System.out.println("    +-------------------+----------+--------------------+");
        System.out.println("    | Cach              | Tong tg  | Big-O              |");
        System.out.println("    +-------------------+----------+--------------------+");
        System.out.printf("    | add cuoi (list.add)| %5d ms | O(1) amortized     |%n", timeAddCuoi);
        System.out.printf("    | add(0, x) chen dau | %5d ms | O(n^2) tong cong   |%n", timeAddDau);
        System.out.println("    +-------------------+----------+--------------------+");

        if (timeAddCuoi > 0) {
            System.out.println("    -> add(0, x) cham hon ~"
                    + String.format("%.0fx", (double) timeAddDau / Math.max(timeAddCuoi, 1)));
        }
        System.out.println("    -> Vi sao? Moi lan add(0, x), ArrayList phai don ca");
        System.out.println("       mang qua phai 1 nac. Phan tu thu k lam don k phan tu.");
        System.out.println("       Tong: 1 + 2 + ... + 100,000 = ~5 ti thao tac copy.");
        System.out.println();
        System.out.println("    Fix: dung ArrayDeque.addFirst() neu can chen dau lien tuc.");
    }
}
