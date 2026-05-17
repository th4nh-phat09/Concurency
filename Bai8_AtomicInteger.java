/*
 * Bai 8: AtomicInteger & CAS (Compare-And-Swap)
 *
 * Cau hoi: Co cach nao vua DUNG vua NHANH hon synchronized khong?
 *
 * Y tuong CAS:
 *   - 1 lenh CPU duy nhat lam 3 viec atomic:
 *       "Neu value hien tai == expected thi SET = newValue. Khac thi FAIL."
 *   - Lock-free: thread fail thi THU LAI ngay, KHONG bi ngu (khac synchronized)
 *   - Optimistic locking: gia su khong ai chen ngang, sai thi lam lai
 *
 * Pseudocode CAS retry loop (cua incrementAndGet):
 *   while (true) {
 *       old = read(counter);
 *       new = old + 1;
 *       if (compareAndSet(old, new)) return new;  // 1 lenh CPU atomic
 *       // fail thi lap lai
 *   }
 *
 * Bai nay so sanh 3 cach + demo gen unique ID:
 *   V1: int thuong + ++       -> SAI (race)
 *   V2: synchronized           -> DUNG nhung CHAM
 *   V3: AtomicInteger          -> DUNG va NHANH (5-10x V2)
 *   Demo: gen unique ID bang getAndIncrement()
 */

import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Bai8_AtomicInteger {

    // V1: int thuong - shared tren heap, khong dong bo -> race
    static int rawCounter = 0;

    // V2: synchronized voi lock object rieng (giong Bai 4)
    static int syncCounter = 0;
    static final Object lock = new Object();

    // V3: AtomicInteger - dung CAS ben trong
    static AtomicInteger atomicCounter = new AtomicInteger(0);

    static final int SO_THREAD = 4;
    static final int SO_LAN_TANG = 1_000_000;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Bai 8: AtomicInteger & CAS ===");
        System.out.println(SO_THREAD + " thread, moi thread cong " + SO_LAN_TANG + " lan");
        System.out.println("Ket qua DUNG phai la: " + (SO_THREAD * SO_LAN_TANG));
        System.out.println();

        // -------- V1: int thuong --------
        long t1 = chayV1();
        int mat1 = (SO_THREAD * SO_LAN_TANG) - rawCounter;
        System.out.println(">>> V1: int thuong (++)");
        System.out.println("    Ket qua = " + rawCounter
                + "  (mat " + mat1 + " lan, "
                + String.format("%.1f", mat1 * 100.0 / (SO_THREAD * SO_LAN_TANG)) + "%)");
        System.out.println("    Thoi gian: " + t1 + " ms");
        System.out.println("    -> SAI: race condition kinh dien");
        System.out.println();

        // -------- V2: synchronized --------
        long t2 = chayV2();
        System.out.println(">>> V2: synchronized");
        System.out.println("    Ket qua = " + syncCounter);
        System.out.println("    Thoi gian: " + t2 + " ms");
        System.out.println("    -> DUNG nhung CHAM (thread bi block khi xin khoa)");
        System.out.println();

        // -------- V3: AtomicInteger (CAS) --------
        long t3 = chayV3();
        System.out.println(">>> V3: AtomicInteger (CAS lock-free)");
        System.out.println("    Ket qua = " + atomicCounter.get());
        System.out.println("    Thoi gian: " + t3 + " ms");
        System.out.println("    -> DUNG va NHANH (khong block, chi spin va thu lai)");
        System.out.println();

        // -------- So sanh toc do --------
        System.out.println("=== So sanh toc do (V2 vs V3) ===");
        if (t3 > 0) {
            System.out.println("    synchronized / AtomicInteger = "
                    + String.format("%.2fx", (double) t2 / t3)
                    + " (AtomicInteger nhanh hon)");
        }
        System.out.println();

        // -------- Demo gen unique ID --------
        demoGenUniqueId();

        // -------- Demo compareAndSet --------
        demoCompareAndSet();

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("- AtomicInteger dung CAS -> lock-free, khong block thread");
        System.out.println("- Cong/tru/dem don gian: AtomicInteger nhanh hon synchronized 5-10x");
        System.out.println("- Logic nhieu buoc phuc tap (if-then-set): van phai synchronized/Lock");
        System.out.println("- Atomic family: AtomicLong, AtomicBoolean, AtomicReference, AtomicIntegerArray");
        System.out.println("- Codebase game server: 'AtomicInteger idCount' -> getAndIncrement de gen player ID");
    }

    // ============================================================
    // V1: int thuong - SAI
    // ============================================================
    static long chayV1() throws InterruptedException {
        rawCounter = 0;
        Thread[] threads = new Thread[SO_THREAD];
        long start = System.currentTimeMillis();

        for (int i = 0; i < SO_THREAD; i++) {
            threads[i] = new Thread(() -> {
                for (int k = 0; k < SO_LAN_TANG; k++) {
                    rawCounter++;   // race: 3 buoc khong atomic
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        return System.currentTimeMillis() - start;
    }

    // ============================================================
    // V2: synchronized - DUNG nhung CHAM
    // ============================================================
    static long chayV2() throws InterruptedException {
        syncCounter = 0;
        Thread[] threads = new Thread[SO_THREAD];
        long start = System.currentTimeMillis();

        for (int i = 0; i < SO_THREAD; i++) {
            threads[i] = new Thread(() -> {
                for (int k = 0; k < SO_LAN_TANG; k++) {
                    synchronized (lock) {
                        syncCounter++;
                    }
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        return System.currentTimeMillis() - start;
    }

    // ============================================================
    // V3: AtomicInteger - DUNG va NHANH
    // ============================================================
    static long chayV3() throws InterruptedException {
        atomicCounter.set(0);
        Thread[] threads = new Thread[SO_THREAD];
        long start = System.currentTimeMillis();

        for (int i = 0; i < SO_THREAD; i++) {
            threads[i] = new Thread(() -> {
                for (int k = 0; k < SO_LAN_TANG; k++) {
                    atomicCounter.incrementAndGet();   // CAS retry loop ben trong
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        return System.currentTimeMillis() - start;
    }

    // ============================================================
    // Demo gen unique ID - kieu codebase game server
    // 5 thread cung xin ID, moi thread xin 3 cai -> phai unique het
    // ============================================================
    static AtomicInteger idCount = new AtomicInteger(0);

    static void demoGenUniqueId() throws InterruptedException {
        System.out.println(">>> Demo: gen unique ID bang getAndIncrement()");
        idCount.set(0);

        int N = 5;
        Thread[] threads = new Thread[N];
        // synchronizedList de log an toan, khong lien quan den demo chinh
        List<Integer> idsCollected = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < N; i++) {
            threads[i] = new Thread(() -> {
                for (int k = 0; k < 3; k++) {
                    int newId = idCount.getAndIncrement();   // tra ve CU, roi tang
                    idsCollected.add(newId);
                    System.out.println("    " + Thread.currentThread().getName()
                            + " nhan id = " + newId);
                }
            }, "T" + i);
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        long unique = idsCollected.stream().distinct().count();
        System.out.println("    Tong ID phat: " + idsCollected.size()
                + ", unique: " + unique);
        if (unique == idsCollected.size()) {
            System.out.println("    -> Tat ca ID deu unique, khong trung!");
        } else {
            System.out.println("    -> CO ID TRUNG (khong nen xay ra voi AtomicInteger)");
        }
        System.out.println();
    }

    // ============================================================
    // Demo compareAndSet - hon CAS truc tiep
    // Vi du: chi cho phep set tu 0 -> 1 (transition flag)
    // ============================================================
    static void demoCompareAndSet() {
        System.out.println(">>> Demo: compareAndSet (transition flag)");

        AtomicInteger flag = new AtomicInteger(0);

        boolean ok1 = flag.compareAndSet(0, 1);   // expect 0, set 1 -> OK
        System.out.println("    compareAndSet(0, 1) = " + ok1
                + ", flag = " + flag.get());

        boolean ok2 = flag.compareAndSet(0, 2);   // expect 0 (sai, dang la 1) -> FAIL
        System.out.println("    compareAndSet(0, 2) = " + ok2
                + ", flag = " + flag.get() + " (khong doi)");

        boolean ok3 = flag.compareAndSet(1, 2);   // expect 1 -> OK
        System.out.println("    compareAndSet(1, 2) = " + ok3
                + ", flag = " + flag.get());

        System.out.println("    -> compareAndSet la nen tang cua moi thao tac atomic");
    }
}
