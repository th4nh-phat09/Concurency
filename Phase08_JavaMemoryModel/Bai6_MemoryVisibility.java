/*
 * ==========================================================================
 *  Bai 6: MEMORY VISIBILITY - Vi sao thread khong "thay" nhau
 * ==========================================================================
 *
 * CAU HOI CHINH:
 *   Thread A set stop = true. Thread B chay while(!stop) {}.
 *   Vi sao B co the KHONG bao gio thay stop = true -> chay vong vinh cuu?
 *
 * --------------------------------------------------------------------------
 *  1. MEMORY VISIBILITY LA GI?
 * --------------------------------------------------------------------------
 *
 * Doi thuong: 2 nguoi cung ghi vao "so tay" rieng cua minh, thinh thoang moi
 * "dong bo" voi cuon so chinh tren ban. Neu A vua ghi vao so tay cua A, B doc
    * so tay cua B -> B khong thay update cua A. Phai co tin hieu "dong bo" thi
 * 2 ben moi thay nhau.
 *
 * Trong Java: 2 thread chay tren 2 CPU core khac nhau co the cung khong "thay
 * nhau" du cung 1 bien shared. Day goi la van de Memory Visibility.
 *
 * Khac voi Race Condition (Bai 2):
 *   - Race condition: 2 thread cung GHI -> mat update vi 3 buoc khong atomic.
 *   - Visibility:     1 thread GHI, thread khac DOC -> khong thay update.
 *   Day la 2 van de KHAC nhau. Memory model Java tach bach 2 cai nay.
 *
 * --------------------------------------------------------------------------
 *  2. HAI THU PHAM
 * --------------------------------------------------------------------------
 *
 * THU PHAM 1: CPU CACHE
 *   CPU hien dai khong doc/ghi truc tiep RAM (cham). Moi CORE co cache rieng
 *   (L1, L2). Khi ghi 1 bien:
 *     - Gia tri ghi vao CACHE cua core minh truoc.
 *     - Sau do (luc nao do) moi flush xuong RAM.
 *   Khi doc 1 bien:
 *     - Doc tu CACHE cua core minh.
 *     - Neu cache trong "tinh trang ngu", khong sync voi RAM -> doc gia tri cu.
 *
 *   So do don gian:
 *
 *      Core 1 (Thread A)            Core 2 (Thread B)
 *      +-------------+              +-------------+
 *      | L1 cache    |              | L1 cache    |
 *      | stop = true |              | stop = false|  <-- ban cu, chua sync
 *      +------+------+              +------+------+
 *             |                            |
 *             +------------+---------------+
 *                          |
 *                    +-----v-----+
 *                    |    RAM    |
 *                    | stop = ?  |  <-- co the chua flush
 *                    +-----------+
 *
 * THU PHAM 2: JIT HOIST (toi uu compile)
 *   JVM ban dau chay bytecode (cham). Sau vai nghin lan loop, JIT compiler
 *   bien method nong sang machine code va TOI UU. Mot toi uu kinh dien:
 *
 *     while (!stop) { demSoVong++; }
 *
 *   JIT thay 'stop' khong bi sua TRONG loop -> hoist phep doc 'stop' RA NGOAI
 *   loop -> dung gia tri cache (false) vinh vien:
 *
 *     boolean cached = stop;       // doc 1 lan
 *     while (!cached) { demSoVong++; }   // dung mai mai
 *
 *   Du Thread A co ghi stop = true xuong RAM -> Worker KHONG bao gio doc lai
 *   nua -> loop vinh cuu.
 *
 *   Day la toi uu HOP LE theo Java Memory Model (JMM): JMM khong bat compiler
 *   refresh bien moi vong loop tru khi ban yeu cau cu the (vd: dung volatile).
 *
 * --------------------------------------------------------------------------
 *  3. KHAI NIEM "HAPPENS-BEFORE"
 * --------------------------------------------------------------------------
 *
 * Java Memory Model dinh nghia quan he "happens-before":
 *   "Hanh dong X happens-before Y" = sau Y, thread thay duoc moi thay doi cua X.
 *
 * KHONG TU NHIEN co happens-before. Phai DUNG 1 trong cac cong cu sau de tao:
 *   1. synchronized (block hoac method)
 *   2. volatile      (don gian nhat - hoc o Bai 7)
 *   3. Atomic*       (AtomicInteger, AtomicReference - Bai 8)
 *   4. Lock          (ReentrantLock - Bai 9)
 *   5. Thread.start  / Thread.join
 *   6. Concurrent collection (ConcurrentHashMap, BlockingQueue - Bai 10, 11)
 *
 * Trong Bai 6 nay -> KHONG dung gi het -> KHONG co happens-before -> bug.
 *
 * --------------------------------------------------------------------------
 *  4. LIEN HE NODE.JS (de fresher de hieu)
 * --------------------------------------------------------------------------
 *
 * Node.js single-thread (1 event loop) -> KHONG BAO GIO co bug visibility.
 * Vi tat ca code chay tren cung 1 thread -> cung 1 cache -> luon thay update.
 *
 * Day la 1 trong nhung li do code Node.js "don gian hon" Java multi-thread.
 * Doi lai, Java parallel manh hon vi xai nhieu core that su.
 *
 * --------------------------------------------------------------------------
 *  5. DEMO BAI NAY LAM GI
 * --------------------------------------------------------------------------
 *
 *   - Tao 1 worker thread chay while(!stop) { demSoVong++; } - loop rong
 *   - Main thread sleep 2s roi set stop = true
 *   - Quan sat: worker KHONG THOAT du stop = true tu lau (CPU 100%)
 *   - Sau 5s timeout -> in thong bao bug
 *
 * --------------------------------------------------------------------------
 *  6. LUU Y KY THUAT
 * --------------------------------------------------------------------------
 *
 *   - Worker set daemon de JVM van thoat duoc khi worker bi ket vinh vien.
 *   - Co timeout 5s -> khong can Ctrl+C, terminal tu thoat.
 *   - Bug nay phu thuoc JIT: phai chay du lau (>~10k vong) JIT moi kick in.
 *     Tren HotSpot (JVM mac dinh) -> 99% se reproduce. Tren mot so JVM khac
 *     hoac CPU khac -> co the khong tai hien.
 *   - Fix se hoc o Bai 7: them 'volatile' vao stop -> JIT khong duoc hoist nua,
 *     moi lan doc deu di qua RAM -> Worker thay update ngay -> thoat loop.
 * ==========================================================================
 */
public class Bai6_MemoryVisibility {

    // Bien shared - KHONG co volatile, KHONG co synchronized
    // -> bug visibility
    static boolean stop = false;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Bai 6: Memory Visibility ===");
        System.out.println("Chuan bi tao 1 worker thread chay while(!stop) {}");
        System.out.println("Sau 2 giay main se set stop = true");
        System.out.println("Du doan: worker se thay stop = true va thoat...");
        System.out.println("Thuc te: worker se KHONG bao gio thay !!!");
        System.out.println();

        Thread worker = new Thread(() -> {
            System.out.println("[Worker] Bat dau loop while(!stop)...");
            long demSoVong = 0;

            while (!stop) {
                demSoVong++;
                // Loop rong - JIT se hoist phep doc stop ra ngoai
            }

            // Dong nay LE RA phai duoc in ra sau 2s, nhung se KHONG bao gio chay
            System.out.println("[Worker] DA THOAT sau " + demSoVong + " vong lap");
        });

        // Set daemon de JVM van thoat duoc khi worker bi ket
        worker.setDaemon(true);
        worker.start();

        // Main sleep 2 giay roi set stop = true
        System.out.println("[Main] Sleep 2 giay...");
        Thread.sleep(2000);

        System.out.println("[Main] Set stop = true");
        stop = true;

        System.out.println("[Main] Doi worker thoat (toi da 5 giay)...");
        worker.join(5000);

        if (worker.isAlive()) {
            System.out.println();
            System.out.println("!!! BUG !!!");
            System.out.println("Worker VAN CON CHAY sau 5 giay du stop = true tu lau");
            System.out.println("-> Worker khong THAY duoc update cua Main");
            System.out.println("-> Day la van de Memory Visibility");
            System.out.println();
            System.out.println("Nguyen nhan: JIT compiler hoist phep doc 'stop' ra ngoai loop");
            System.out.println("           Worker dung gia tri cache (false) mai mai");
            System.out.println();
            System.out.println("Fix: them 'volatile' vao bien stop -> hoc o Bai 7");
        } else {
            System.out.println();
            System.out.println("Lan nay JVM khong toi uu, worker thoat duoc.");
            System.out.println("Chay lai vai lan, hoac doi JVM/may khac se thay bug.");
        }

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("- Khong co bao dam thread B se 'thay' update cua thread A");
        System.out.println("- Trong Java cong cu tao 'thay nhau': synchronized, volatile,");
        System.out.println("  Atomic, Lock, Thread.join...");
        System.out.println("- Bai sau (Bai 7) hoc volatile - cach don gian nhat fix bug nay");
    }
}
