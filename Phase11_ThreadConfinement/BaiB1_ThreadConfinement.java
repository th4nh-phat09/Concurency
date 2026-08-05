/*
 * Bai B1: Thread Confinement - 3 kieu (gon)
 *
 *   DEMO 1: Stack confinement  - local var moi thread rieng -> an toan tu dong
 *   DEMO 2: ThreadLocal        - moi thread 1 ban copy rieng
 *   DEMO 3: Ad-hoc confinement - quy uoc 1 thread dung; PHA luat -> race (loi!)
 */

import java.util.HashMap;
import java.util.Map;

public class BaiB1_ThreadConfinement {

    public static void main(String[] args) throws InterruptedException {
        demo1_StackConfinement();
        // demo2_ThreadLocal();
        // demo3_AdHoc_VaLoi();
    }

    // ================= DEMO 1: Stack confinement =================
    static void demo1_StackConfinement() throws InterruptedException {
        System.out.println("=== DEMO 1: Stack confinement (local var) ===");

        Runnable task = () -> {
            int local = 0;                              // LOCAL VAR -> stack rieng moi thread
            for (int i = 0; i < 1_000_000; i++) local++;
            System.out.println("  " + Thread.currentThread().getName()
                    + " local = " + local + "  (luon dung 1000000)");
        };
        Thread t1 = new Thread(task, "T1"), t2 = new Thread(task, "T2");
        t1.start(); t2.start(); t1.join(); t2.join();
        System.out.println("  -> Local var an toan 100%, KHONG can lock.");
        System.out.println("  -> LOI neu thay bang STATIC field chung: 2 thread dam nhau -> race (Bai 4).\n");
    }

    // ================= DEMO 2: ThreadLocal =================
    static void demo2_ThreadLocal() throws InterruptedException {
        System.out.println("=== DEMO 2: ThreadLocal (moi thread 1 ban rieng) ===");

        ThreadLocal<Integer> tl = ThreadLocal.withInitial(() -> 0);   // moi thread khoi tao = 0 rieng

        Runnable task = () -> {
            for (int i = 0; i < 5; i++) tl.set(tl.get() + 1);         // tang ban RIENG cua thread nay
            System.out.println("  " + Thread.currentThread().getName()
                    + " tl = " + tl.get() + "  (moi thread deu = 5, khong cong don len nhau)");
        };
        Thread t1 = new Thread(task, "T1"), t2 = new Thread(task, "T2"), t3 = new Thread(task, "T3");
        t1.start(); t2.start(); t3.start(); t1.join(); t2.join(); t3.join();
        System.out.println("  -> Cung 1 bien 'tl' nhung moi thread 1 ban copy rieng -> ko dung nhau.");
        System.out.println("  -> LOI hay gap: dung ThreadLocal trong thread POOL ma quen remove() -> ro ri bo nho.\n");
    }

    // ================= DEMO 3: Ad-hoc confinement + LOI khi pha luat =================
    static void demo3_AdHoc_VaLoi() throws InterruptedException {
        System.out.println("=== DEMO 3: Ad-hoc confinement + loi khi PHA luat ===");

        // Map "confined" - QUY UOC chi 1 thread dung -> dung HashMap thuong (ko khoa)
        Map<Integer, Integer> map = new HashMap<>();

        // (a) DUNG LUAT: chi 1 thread dung -> an toan
        Thread one = new Thread(() -> { for (int i = 0; i < 100_000; i++) map.put(i, i); });
        one.start(); one.join();
        System.out.println("  (a) 1 thread dung HashMap: size = " + map.size()
                + " (dung 100000) -> confined OK, ko can ConcurrentHashMap");

        // (b) PHA LUAT: 4 thread cung dung HashMap "confined" -> race!
        map.clear();
        Thread[] ts = new Thread[4];
        final int[] loi = {0};
        for (int t = 0; t < 4; t++) {
            final int tid = t;
            ts[t] = new Thread(() -> {
                try { for (int i = 0; i < 100_000; i++) map.put(tid * 100_000 + i, i); }
                catch (Exception e) { synchronized (loi) { loi[0]++; } }
            });
            ts[t].start();
        }
        for (Thread t : ts) t.join();
        System.out.println("  (b) 4 thread cung dung (PHA confinement): size = " + map.size()
                + " (le ra 400000), exceptions = " + loi[0]);
        System.out.println("  -> PHA luat -> HashMap race -> size sai / co the crash.");
        System.out.println("  -> BAI HOC: ad-hoc confinement an toan CHI KHI khong ai pha luat.");
    }
}
