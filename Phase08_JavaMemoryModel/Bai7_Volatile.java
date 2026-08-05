/*
 * Bai 7: volatile - Fix Memory Visibility (KHONG fix atomicity)
 *
 * Cau hoi: volatile lam gi, fix gi va KHONG fix gi?
 *
 * volatile dam bao 2 dieu:
 *   1. Moi lan DOC bien -> doc tu RAM (khong dung cache CPU/register)
 *   2. Moi lan GHI bien -> ghi xuong RAM ngay
 *   -> Thread khac thay duoc update lien tuc.
 *   -> Cam JIT hoist phep doc ra ngoai loop.
 *
 * NHUNG volatile KHONG fix race condition:
 *   - volatile int x; x++;  VAN race vi ++ la 3 buoc (DOC -> CONG -> GHI)
 *   - Cac buoc rieng le moi thread thay nhau, nhung tong the van bi chen.
 *
 * Bai nay co 2 demo:
 *   - Demo 1: them volatile vao bien stop -> fix bug Bai 6, worker thoat ngay
 *   - Demo 2: volatile int counter; counter++ -> VAN race, mat update
 */
public class Bai7_Volatile {

    // ===== Demo 1: volatile FIX visibility =====
    static volatile boolean stop = false;

    // ===== Demo 2: volatile KHONG fix atomicity =====
    static volatile int counter = 0;

    static final int SO_LAN_TANG = 1_000_000;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Bai 7: volatile ===\n");

        // ----------------------------------------
        // DEMO 1: volatile fix Memory Visibility
        // ----------------------------------------
        System.out.println(">>> DEMO 1: volatile FIX bug Bai 6 (visibility)");
        demoVisibility();

        System.out.println();

        // ----------------------------------------
        // DEMO 2: volatile KHONG fix race condition
        // ----------------------------------------
        System.out.println(">>> DEMO 2: volatile KHONG fix race condition (atomicity)");
        demoAtomicity();

        System.out.println("\n=== Ket luan ===");
        System.out.println("- volatile FIX visibility (cho thread khac thay update ngay)");
        System.out.println("- volatile KHONG FIX atomicity (++,--,= +1 van race)");
        System.out.println("- Dung volatile cho: flag boolean, reference swap nguyen con,");
        System.out.println("  single-write multi-read");
        System.out.println("- Cong tru / dem: dung AtomicInteger (Bai 8)");
        System.out.println("- Logic phuc tap nhieu buoc: dung synchronized hoac Lock (Bai 9)");
    }

    // ============================================================
    // DEMO 1: lap lai bug Bai 6 nhung them volatile
    // -> worker phai thoat ngay khi main set stop = true
    // ============================================================
    static void demoVisibility() throws InterruptedException {
        stop = false;   // reset

        Thread worker = new Thread(() -> {
            System.out.println("    [Worker] Bat dau loop while(!stop)...");
            long demSoVong = 0;
            while (!stop) {
                demSoVong++;
            }
            System.out.println("    [Worker] DA THOAT sau " + demSoVong + " vong lap");
        });

        worker.setDaemon(true);
        worker.start();

        System.out.println("    [Main] Sleep 2 giay roi set stop = true...");
        Thread.sleep(2000);

        System.out.println("    [Main] Set stop = true");
        stop = true;

        worker.join(3000);

        if (worker.isAlive()) {
            System.out.println("    !!! Worker van bi ket - volatile khong fix duoc???");
        } else {
            System.out.println("    -> Volatile lam viec ngon lanh: worker thoat sau khi stop = true");
        }
    }

    // ============================================================
    // DEMO 2: volatile counter, 2 thread cung counter++
    // -> Du co volatile van bi mat update
    // ============================================================
    static void demoAtomicity() throws InterruptedException {
        counter = 0;   // reset

        Runnable task = () -> {
            for (int i = 0; i < SO_LAN_TANG; i++) {
                counter++;   // van la 3 buoc: doc -> cong -> ghi
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);

        long start = System.currentTimeMillis();
        t1.start(); t2.start();
        t1.join();  t2.join();
        long thoiGian = System.currentTimeMillis() - start;

        int dung = 2 * SO_LAN_TANG;
        int mat = dung - counter;

        System.out.println("    counter = " + counter
                + "  (dung phai = " + dung + ")");
        System.out.println("    Mat " + mat + " lan tang ("
                + String.format("%.2f", mat * 100.0 / dung) + "%)");
        System.out.println("    Thoi gian: " + thoiGian + " ms");
        System.out.println("    -> volatile KHONG fix race condition vi ++ la 3 buoc");
    }
}
