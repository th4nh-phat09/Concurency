/*
 * Bai Phu A.1.2: LinkedList vs ArrayList
 *
 * Cau hoi: LinkedList khac ArrayList ra sao? Khi nao thang/thua?
 *
 * 3 benchmark:
 *   1. addFirst × 100k        -> LinkedList nen thang (O(1) vs O(n))
 *   2. get(i) random × 50k    -> ArrayList thang dam (O(1) vs O(n))
 *   3. Iterate full × 100 lan -> ArrayList thang nho cache CPU
 *
 * Ket luan: LinkedList chi thang khi addFirst/removeFirst nhieu.
 *           Production thuong dung ArrayDeque thay LinkedList.
 */

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Random;

public class BaiA1_2_LinkedList {

    // Field volatile de JIT khong bo loop tinh sum
    static volatile long sink;

    public static void main(String[] args) {

        System.out.println("=== Bai Phu A.1.2: LinkedList vs ArrayList ===\n");

        // benchmark1_AddFirst();
        // benchmark2_RandomGet();
        benchmark3_IterateFull();

        // System.out.println("\n=== Ket luan ===");
        // System.out.println("- LinkedList THANG khi: addFirst/removeFirst lien tuc");
        // System.out.println("- ArrayList THANG khi: get(i), iterate, hau het case khac");
        // System.out.println("- Production: 90% case dung ArrayList, can deque -> ArrayDeque");
        // System.out.println("- Joshua Bloch (tac gia Java Collections): \"Don't use LinkedList\"");
    }

    // ============================================================
    // BENCHMARK 1: addFirst × 100k
    // ============================================================
    static void benchmark1_AddFirst() {
        System.out.println(">>> BENCHMARK 1: add o DAU × 100,000 lan");

        int N = 100_000;

        // ArrayList: add(0, x) -> O(n) moi lan
        ArrayList<Integer> arr = new ArrayList<>();
        long t1 = System.currentTimeMillis();
        for (int i = 0; i < N; i++) arr.add(0, i);
        long arrTime = System.currentTimeMillis() - t1;

        // LinkedList: addFirst -> O(1)
        LinkedList<Integer> linked = new LinkedList<>();
        long t2 = System.currentTimeMillis();
        for (int i = 0; i < N; i++) linked.addFirst(i);
        long linkedTime = System.currentTimeMillis() - t2;

        System.out.println("    +-----------------------------+----------+--------+");
        System.out.println("    | Cach                        | Tg (ms)  | Big-O  |");
        System.out.println("    +-----------------------------+----------+--------+");
        System.out.printf("    | ArrayList.add(0, x)         | %8d | O(n^2) |%n", arrTime);
        System.out.printf("    | LinkedList.addFirst         | %8d | O(n)   |%n", linkedTime);
        System.out.println("    +-----------------------------+----------+--------+");

        if (linkedTime > 0) {
            System.out.println("    -> LinkedList nhanh hon ~"
                    + String.format("%.1fx", (double) arrTime / Math.max(linkedTime, 1)));
        }
        System.out.println("    -> Day la TRUONG HOP HIEM HOI LinkedList thang ArrayList\n");
    }

    // ============================================================
    // BENCHMARK 2: get(i) random × 50k
    // ============================================================
    static void benchmark2_RandomGet() {
        System.out.println(">>> BENCHMARK 2: get(i) random × 50,000 lan tren list 100k");

        int N = 100_000;
        int Q = 50_000;

        ArrayList<Integer> arr = new ArrayList<>(N);
        LinkedList<Integer> linked = new LinkedList<>();
        for (int i = 0; i < N; i++) {
            arr.add(i);
            linked.add(i);
        }

        // Pre-gen random indices de fair (cung 1 chuoi)
        int[] indices = new int[Q];
        Random rand = new Random(42);
        for (int i = 0; i < Q; i++) indices[i] = rand.nextInt(N);

        // ArrayList: array index -> O(1)
        long t1 = System.currentTimeMillis();
        long sumArr = 0;
        for (int i = 0; i < Q; i++) sumArr += arr.get(indices[i]);
        long arrTime = System.currentTimeMillis() - t1;

        // LinkedList: duyet tu first/last -> O(n/2)
        long t2 = System.currentTimeMillis();
        long sumLinked = 0;
        for (int i = 0; i < Q; i++) sumLinked += linked.get(indices[i]);
        long linkedTime = System.currentTimeMillis() - t2;

        System.out.println("    +-----------------------------+----------+--------+");
        System.out.println("    | Cach                        | Tg (ms)  | Big-O  |");
        System.out.println("    +-----------------------------+----------+--------+");
        System.out.printf("    | ArrayList.get(i)            | %8d | O(1)   |%n", arrTime);
        System.out.printf("    | LinkedList.get(i)           | %8d | O(n)   |%n", linkedTime);
        System.out.println("    +-----------------------------+----------+--------+");

        if (arrTime > 0) {
            System.out.println("    -> ArrayList nhanh hon ~"
                    + String.format("%.0fx", (double) linkedTime / Math.max(arrTime, 1)));
        }
        System.out.println("    (sum = " + sumArr + " phai bang " + sumLinked + ")\n");
    }

    // ============================================================
    // BENCHMARK 3: iterate full × 100 lan
    // ============================================================
    static void benchmark3_IterateFull() {
        System.out.println(">>> BENCHMARK 3: iterate full list 100k × 100 lan (cache CPU)");

        int N = 100_000;
        int LOOPS = 100;

        ArrayList<Integer> arr = new ArrayList<>(N);
        LinkedList<Integer> linked = new LinkedList<>();
        for (int i = 0; i < N; i++) {
            arr.add(i);
            linked.add(i);
        }

        // Warmup JIT (dung volatile field de chac chan JIT khong bo loop)
        long warmupSink = 0;
        for (int w = 0; w < 3; w++) {
            for (Integer x : arr) warmupSink += x;
            for (Integer x : linked) warmupSink += x;
        }
        sink = warmupSink;   // ghi xuong field -> JIT khong bo

        // ArrayList: mang lien -> CPU cache TOT
        long t1 = System.currentTimeMillis();
        long sumArr = 0;
        for (int loop = 0; loop < LOOPS; loop++) {
            for (Integer x : arr) sumArr += x;
        }
        long arrTime = System.currentTimeMillis() - t1;
        sink = sumArr;   // ghi xuong field de JIT khong bo loop

        // LinkedList: node rai rac heap -> cache miss lien tuc
        long t2 = System.currentTimeMillis();
        long sumLinked = 0;
        for (int loop = 0; loop < LOOPS; loop++) {
            for (Integer x : linked) sumLinked += x;
        }
        long linkedTime = System.currentTimeMillis() - t2;
        sink = sumLinked;   // tuong tu

        System.out.println("    +-----------------------------+----------+");
        System.out.println("    | Cach                        | Tg (ms)  |");
        System.out.println("    +-----------------------------+----------+");
        System.out.printf("    | ArrayList iterate           | %8d |%n", arrTime);
        System.out.printf("    | LinkedList iterate          | %8d |%n", linkedTime);
        System.out.println("    +-----------------------------+----------+");

        if (arrTime > 0) {
            System.out.println("    -> ArrayList nhanh hon ~"
                    + String.format("%.1fx", (double) linkedTime / Math.max(arrTime, 1)));
        }
        System.out.println("    -> Ly do: ArrayList la mang lien (CPU cache friendly).");
        System.out.println("       LinkedList node rai rac heap -> cache miss moi node.");
    }
}
