/*
 * Bai 8: AtomicInteger & CAS (Compare-And-Swap)
 *
 * Van de: synchronized dung nhung cham vi block thread.
 * CAS giai quyet bang 1 lenh CPU duy nhat lam 3 viec:
 *   "Neu value == expected thi SET = newValue, tra ve true. Nguoc lai false."
 *
 * Pseudocode ben trong incrementAndGet():
 *   while (true) {
 *       old = read();
 *       if (compareAndSet(old, old + 1)) return old + 1;
 *       // fail -> thu lai, khong ngu
 *   }
 *
 * Lock-free: thread khong bi block, chi spin -> nhanh hon synchronized 5-10x.
 * Gioi han: chi tot voi thao tac DON GIAN (cong/tru/dem).
 *           Logic nhieu buoc (if-then-set) van phai dung synchronized/Lock.
 *
 * 3 demo:
 *   V1: int++          -> SAI (race)
 *   V2: synchronized   -> DUNG, CHAM
 *   V3: AtomicInteger  -> DUNG, NHANH
 */

import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Bai8_AtomicInteger {

    static int           rawCounter    = 0;
    static int           syncCounter   = 0;
    static AtomicInteger atomicCounter = new AtomicInteger(0);
    static final Object  LOCK          = new Object();

    static final int N_THREAD = 4;
    static final int N_LOOP   = 1_000_000;
    static final int DUNG     = N_THREAD * N_LOOP;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Bai 8: AtomicInteger & CAS ===");
        System.out.println(N_THREAD + " thread x " + N_LOOP + " lan = " + DUNG + "\n");

        long t1 = chayV1();
        long t2 = chayV2();
        long t3 = chayV3();

        System.out.printf("V1 int++        : %7d  (%4d ms) -> %s%n",
            rawCounter, t1, rawCounter == DUNG ? "DUNG" : "SAI (race)");
        System.out.printf("V2 synchronized : %7d  (%4d ms) -> DUNG, cham%n",
            syncCounter, t2);
        System.out.printf("V3 Atomic (CAS) : %7d  (%4d ms) -> DUNG, nhanh (%.1fx)%n",
            atomicCounter.get(), t3, (double) t2 / t3);

        System.out.println();
        demoGenUniqueId();
        demoCompareAndSet();
    }

    // -------------------------------------------------------
    // V1: int thuong — SAI
    // -------------------------------------------------------
    static long chayV1() throws InterruptedException {
        rawCounter = 0;
        return chay(() -> { for (int k = 0; k < N_LOOP; k++) rawCounter++; });
    }

    // -------------------------------------------------------
    // V2: synchronized — DUNG nhung CHAM
    // -------------------------------------------------------
    static long chayV2() throws InterruptedException {
        syncCounter = 0;
        return chay(() -> {
            for (int k = 0; k < N_LOOP; k++)
                synchronized (LOCK) { syncCounter++; }
        });
    }

    // -------------------------------------------------------
    // V3: AtomicInteger — DUNG va NHANH
    // -------------------------------------------------------
    static long chayV3() throws InterruptedException {
        atomicCounter.set(0);
        return chay(() -> { for (int k = 0; k < N_LOOP; k++) atomicCounter.incrementAndGet(); });
    }

    // helper: tao N_THREAD thread, chay runnable, tra ve thoi gian ms
    static long chay(Runnable task) throws InterruptedException {
        Thread[] threads = new Thread[N_THREAD];
        for (int i = 0; i < N_THREAD; i++) threads[i] = new Thread(task);
        long start = System.currentTimeMillis();
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        return System.currentTimeMillis() - start;
    }

    // -------------------------------------------------------
    // Demo: gen unique ID bang getAndIncrement()
    // 5 thread, moi thread xin 3 ID -> 15 ID phai unique het
    // -------------------------------------------------------
    static AtomicInteger idGen = new AtomicInteger(0);

    static void demoGenUniqueId() throws InterruptedException {
        System.out.println(">>> Demo: gen unique ID");
        List<Integer> ids = Collections.synchronizedList(new ArrayList<>());
        Thread[] threads = new Thread[5];

        for (int i = 0; i < 5; i++) {
            threads[i] = new Thread(() -> {
                for (int k = 0; k < 3; k++) ids.add(idGen.getAndIncrement());
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        long unique = ids.stream().distinct().count();
        System.out.println("  Phat " + ids.size() + " ID, unique: " + unique
            + (unique == ids.size() ? " ✓ Khong trung" : " ✗ CO TRUNG"));
        System.out.println();
    }

    // -------------------------------------------------------
    // Demo: compareAndSet truc tiep
    // -------------------------------------------------------
    static void demoCompareAndSet() {
        System.out.println(">>> Demo: compareAndSet");
        AtomicInteger flag = new AtomicInteger(0);

        System.out.println("  CAS(0->1): " + flag.compareAndSet(0, 1) + ", flag=" + flag.get()); // true
        System.out.println("  CAS(0->2): " + flag.compareAndSet(0, 2) + ", flag=" + flag.get()); // false, flag van 1
        System.out.println("  CAS(1->2): " + flag.compareAndSet(1, 2) + ", flag=" + flag.get()); // true
    }
}