/*
 * Bai Phu A.1.3 + A.1.4: Iterator + ConcurrentModificationException + Race ArrayList
 *
 * 4 demo:
 *   1. CME single-thread: sua list trong for-each -> exception
 *   2. 3 cach fix CME: Iterator.remove, removeIf, copy list
 *   3. Race ArrayList multi-thread: 4 thread × 10k add
 *      -> quan sat size sai / null bat thuong / exception
 *   4. So sanh fix: synchronizedList vs CopyOnWriteArrayList
 *
 * Bai hoc:
 *   - CME khong phai bug concurrency thuan tuy, xay ra ca single-thread
 *   - Co che fail-fast qua field modCount + expectedModCount cua iterator
 *   - ArrayList race lo nhieu trieu chung khac nhau, KHONG deterministic
 *   - synchronizedList don gian, CopyOnWriteArrayList tot khi read>>write
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BaiA1_3_4_IteratorRace {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Bai Phu A.1.3 + A.1.4: Iterator + Race ===\n");

        // demo1_CMESingleThread();
        // demo2_FixCME();
        // demo3_RaceArrayList();
        demo4_CompareSafeList();

        // System.out.println("\n=== Ket luan ===");
        // System.out.println("- CME = fail-fast khi modCount khac expectedModCount");
        // System.out.println("- Fix CME: Iterator.remove() / removeIf / copy list");
        // System.out.println("- Race ArrayList: KHONG deterministic, may lan it loi nhung dut khoat sai");
        // System.out.println("- synchronizedList: don gian, lock toan list, ko bao ve compound op");
        // System.out.println("- CopyOnWriteArrayList: read lock-free, write rat ton, hop read>>write");
    }

    // ============================================================
    // DEMO 1: CME single-thread
    // ============================================================
    static void demo1_CMESingleThread() {
        System.out.println(">>> DEMO 1: CME khi sua list trong for-each (SINGLE-THREAD)");

        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        try {
            for (Integer x : list) {
                System.out.println("    iterate x = " + x);
                if (x == 5) {
                    list.remove(x);   // BOOM o lan next() ke tiep
                }
            }
            System.out.println("    [LA] khong throw exception");
        } catch (ConcurrentModificationException e) {
            System.out.println("    [BOOM] ConcurrentModificationException!");
            System.out.println("    Ly do: list.remove() lam modCount thay doi,");
            System.out.println("           Iterator.next() lan ke phat hien != expectedModCount");
        }
        System.out.println();
    }

    // ============================================================
    // DEMO 2: 3 cach fix CME
    // ============================================================
    static void demo2_FixCME() {
        System.out.println(">>> DEMO 2: 3 cach fix CME");

        // CACH 1: Iterator.remove() - co dien
        List<Integer> list1 = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        Iterator<Integer> it = list1.iterator();
        while (it.hasNext()) {
            if (it.next() == 3) it.remove();
        }
        System.out.println("    [CACH 1] Iterator.remove(): " + list1);

        // CACH 2: removeIf - Java 8+, ngon nhat
        List<Integer> list2 = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        list2.removeIf(x -> x == 3);
        System.out.println("    [CACH 2] removeIf(lambda):  " + list2);

        // CACH 3: copy list
        List<Integer> list3 = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        for (Integer x : new ArrayList<>(list3)) {
            if (x == 3) list3.remove(x);
        }
        System.out.println("    [CACH 3] copy roi iterate:  " + list3);
        System.out.println();
    }

    // ============================================================
    // DEMO 3: Race condition ArrayList multi-thread
    // ============================================================
    static void demo3_RaceArrayList() throws InterruptedException {
        System.out.println(">>> DEMO 3: Race ArrayList - 4 thread × 10,000 add");
        System.out.println("    Phai du = 40,000. Chay 5 lan xem ket qua khac nhau ra sao:");

        int N_THREAD = 4;
        int N_ADD = 10_000;

        for (int run = 1; run <= 5; run++) {
            List<Integer> list = new ArrayList<>();
            int exceptions = chayDeRace(list, N_THREAD, N_ADD);

            int actualSize = list.size();
            int expect = N_THREAD * N_ADD;

            // Dem so o null trong list (resize race tao null)
            int nullCount = 0;
            for (int i = 0; i < actualSize; i++) {
                try {
                    if (list.get(i) == null) nullCount++;
                } catch (Exception e) { /* skip */ }
            }

            System.out.printf("    Lan %d: size=%d (le ra %d, lech %+d), o null=%d, exceptions=%d%n",
                    run, actualSize, expect, actualSize - expect, nullCount, exceptions);
        }
        System.out.println();
    }

    static int chayDeRace(List<Integer> list, int nThread, int nAdd) throws InterruptedException {
        Thread[] threads = new Thread[nThread];
        int[] excCount = {0};   // mutable holder

        for (int i = 0; i < nThread; i++) {
            final int tid = i;
            threads[i] = new Thread(() -> {
                for (int k = 0; k < nAdd; k++) {
                    try {
                        list.add(tid * nAdd + k);
                    } catch (Exception e) {
                        synchronized (excCount) { excCount[0]++; }
                    }
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        return excCount[0];
    }

    // ============================================================
    // DEMO 4: synchronizedList vs CopyOnWriteArrayList
    // ============================================================
    static void demo4_CompareSafeList() throws InterruptedException {
        System.out.println(">>> DEMO 4: 2 cach fix - synchronizedList vs CopyOnWriteArrayList");

        int N_THREAD = 4;
        int N_ADD = 10_000;
        int expect = N_THREAD * N_ADD;

        // -- synchronizedList --
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        long t1 = System.currentTimeMillis();
        chayDeRace(syncList, N_THREAD, N_ADD);
        long syncTime = System.currentTimeMillis() - t1;

        // -- CopyOnWriteArrayList --
        List<Integer> cowList = new CopyOnWriteArrayList<>();
        long t2 = System.currentTimeMillis();
        chayDeRace(cowList, N_THREAD, N_ADD);
        long cowTime = System.currentTimeMillis() - t2;

        System.out.println("    +-------------------------------+--------+----------+");
        System.out.println("    | Cach                          | size   | Tg (ms)  |");
        System.out.println("    +-------------------------------+--------+----------+");
        System.out.printf("    | synchronizedList              | %6d | %8d |%n",
                syncList.size(), syncTime);
        System.out.printf("    | CopyOnWriteArrayList          | %6d | %8d |%n",
                cowList.size(), cowTime);
        System.out.println("    +-------------------------------+--------+----------+");
        System.out.println("    -> Ca 2 deu DUNG = " + expect);
        System.out.println("    -> CopyOnWriteArrayList CHAM hon nhieu vi moi add copy ca mang");
        System.out.println("       (4 × 10,000 = 40,000 lan copy mang day dan)");
        System.out.println("    -> CopyOnWrite chi nen dung khi READ >> WRITE");
        System.out.println("       (vd: list listener, config list, doc lien tuc, sua hiem)");

        // Demo compound operation van race voi synchronizedList
        System.out.println("\n    >>> CANH BAO: synchronizedList KHONG bao ve compound op:");
        System.out.println("    SAI:");
        System.out.println("        if (!list.contains(x)) list.add(x);   // 2 thao tac roi -> race");
        System.out.println("    DUNG:");
        System.out.println("        synchronized (list) {");
        System.out.println("            if (!list.contains(x)) list.add(x);");
        System.out.println("        }");
    }
}
