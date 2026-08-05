/*
 * Bai 4: Shared State & Critical Section
 *
 * Cau hoi: Cai gi THUC SU can khoa, cai gi KHONG can?
 *
 * Y tuong cot loi:
 *   - Local variable trong method  -> nam tren STACK rieng cua moi thread
 *                                   -> 1000 thread = 1000 ban sao rieng
 *                                   -> KHONG BAO GIO race condition
 *
 *   - Static field / instance field -> nam tren HEAP dung chung
 *                                    -> moi thread deu thay cung 1 cho
 *                                    -> Race condition neu khong dong bo
 *
 * Bai nay so sanh 2 phien ban CUNG LOGIC:
 *   - Phien ban 1: dung local var  -> 1000 thread van DUNG, KHONG can synchronized
 *   - Phien ban 2: dung static field -> 1000 thread BUG ngay
 */
public class Bai4_SharedState {

    // BIEN SHARED tren HEAP - moi thread deu thay
    static int sharedCounter = 0;
    static final Object LOCK = new Object();
 
    static final int N_THREAD = 100;
    static final int N_LOOP   = 1000;
    static final int DUNG     = N_THREAD * N_LOOP; // 100_000
    
 public static void main(String[] args) throws InterruptedException {
        System.out.println("Ket qua dung: " + DUNG);
        System.out.println();
 
        demoLocalVar();    // luon dung, khong can lock
        demoSharedField(); // dung vi co lock
    }
 
    // ------------------------------------------------
    // LOCAL VAR — moi thread co bien rieng tren stack
    // ------------------------------------------------
    static void demoLocalVar() throws InterruptedException {
        int[] results = new int[N_THREAD];
        Thread[] threads = new Thread[N_THREAD];
 
        for (int i = 0; i < N_THREAD; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> {
                int dem = 0;           // local var: chi thread nay thay
                for (int k = 0; k < N_LOOP; k++) dem++;
                results[idx] = dem;
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
 
        long tong = 0;
        for (int v : results) tong += v;
 
        System.out.println("[LOCAL VAR]     tong = " + tong
            + (tong == DUNG ? " ✓ DUNG (khong can lock)" : " ✗ SAI"));
    }
 
    // ------------------------------------------------
    // STATIC FIELD — tat ca thread dung chung tren heap
    // ------------------------------------------------
    static void demoSharedField() throws InterruptedException {
        sharedCounter = 0;
        Thread[] threads = new Thread[N_THREAD];
 
        for (int i = 0; i < N_THREAD; i++) {
            threads[i] = new Thread(() -> {
                for (int k = 0; k < N_LOOP; k++) {
                    synchronized (LOCK) {
                        sharedCounter++; // shared: phai lock
                    }
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
 
        System.out.println("[STATIC FIELD]  sharedCounter = " + sharedCounter
            + (sharedCounter == DUNG ? " ✓ DUNG (nho co lock)" : " ✗ SAI (race condition)"));
    }
}
