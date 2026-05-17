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
    static int sharedCounter;
    static final Object lock = new Object();   // <-- THEM DONG NAY


    // Moi thread cong them 1000 lan
    static final int SO_LAN_TANG = 1000;

    // Tong cong 1000 thread
    static final int SO_THREAD = 1000;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Bai 4: Shared State & Critical Section ===");
        System.out.println(SO_THREAD + " thread, moi thread cong " + SO_LAN_TANG + " lan");
        System.out.println("Ket qua DUNG phai la: " + (SO_THREAD * SO_LAN_TANG));
        System.out.println();

        // ========================================
        // PHIEN BAN 1: Dung LOCAL VARIABLE (stack)
        // ========================================
        System.out.println(">>> PHIEN BAN 1: Dung LOCAL VAR (moi thread co bien rieng)");
        System.out.println("    Khong synchronized, khong khoa gi het.");
        chayThiNghiemLocalVar();

        System.out.println();

        // ========================================
        // PHIEN BAN 2: Dung STATIC FIELD (heap)
        // ========================================
        System.out.println(">>> PHIEN BAN 2: Dung STATIC FIELD (moi thread thay cung 1 bien)");
        System.out.println("    Khong synchronized, khong khoa gi het.");
        chayThiNghiemStaticField();

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("- Local var nam tren STACK rieng -> 100% an toan, KHONG can lock");
        System.out.println("- Static/instance field nam tren HEAP -> shared -> CAN dong bo");
        System.out.println("=> Chi shared state moi can lock. Khoa thua = cham vo ly.");
    }

    // ----------------------------------------
    // Phien ban 1: 1000 thread, moi thread chay method
    // co LOCAL VAR int demNoiBo. Khong dung sharedCounter.
    // Ket qua: tong tu`ng thread cong lai = 1000 * 1000 = 1,000,000.
    // Vi moi thread co bien rieng -> KHONG bao gio bi mat update.
    // ----------------------------------------
    static void chayThiNghiemLocalVar() throws InterruptedException {

        // Tao mang luu ket qua cua tung thread
        int[] ketQuaMoiThread = new int[SO_THREAD];

        Thread[] threads = new Thread[SO_THREAD];

        long start = System.currentTimeMillis();

        for (int i = 0; i < SO_THREAD; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                // *** LOCAL VAR - nam tren stack rieng cua thread nay ***
                int demNoiBo = 0;
                for (int k = 0; k < SO_LAN_TANG; k++) {
                    demNoiBo++;   // KHONG race condition, vi cua rieng minh
                }
                ketQuaMoiThread[index] = demNoiBo;
            });
            threads[i].start();
        }

        // Doi tat ca xong
        for (Thread t : threads) {
            t.join();
        }

        long thoiGian = System.currentTimeMillis() - start;

        // Cong tong cua tat ca thread
        long tong = 0;
        for (int v : ketQuaMoiThread) {
            tong += v;
        }

        System.out.println("    Tong = " + tong + "  (Thoi gian: " + thoiGian + " ms)");
        System.out.println("    -> Luon DUNG. Khong can synchronized!");
    }

    // ----------------------------------------
    // Phien ban 2: 1000 thread, tat ca cung tang sharedCounter
    // (static field tren HEAP). Khong synchronized.
    // Ket qua: < 1,000,000. Race condition kinh dien.
    // ----------------------------------------
    static void chayThiNghiemStaticField() throws InterruptedException {
        sharedCounter = 0;   // reset

        Thread[] threads = new Thread[SO_THREAD];

        long start = System.currentTimeMillis();

        for (int i = 0; i < SO_THREAD; i++) {
            threads[i] = new Thread(() -> {
                for (int k = 0; k < SO_LAN_TANG; k++) {
                    synchronized(lock)
                    {
                        sharedCounter++;   //
                    }   // *** SHARED tren heap -> race condition ***
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) {
            t.join();
        }

        long thoiGian = System.currentTimeMillis() - start;
        int mat = (SO_THREAD * SO_LAN_TANG) - sharedCounter;

        System.out.println("    sharedCounter = " + sharedCounter
                + "  (mat " + mat + " lan tang)"
                + "  (Thoi gian: " + thoiGian + " ms)");
        System.out.println("    -> SAI vi shared state khong dong bo.");
    }
}
