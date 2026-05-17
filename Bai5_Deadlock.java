/*
 * Bai 5: Deadlock - Khi 2 thread khoa lan nhau
 *
 * Cau hoi: Lock co nguy hiem gi khong?
 *
 * Tinh huong: Chuyen tien giua 2 tai khoan A va B.
 *   - T1 chuyen tien tu A -> B: khoa A truoc, roi cho khoa B.
 *   - T2 chuyen tien tu B -> A: khoa B truoc, roi cho khoa A.
 *   - 2 thread chay cung luc -> ca 2 deu da nam 1 khoa, doi khoa kia
 *     ma khoa kia dang bi thang con lai giu -> KET VINH VIEN.
 *
 * 3 cach tranh deadlock:
 *   1. Lock ordering - luon khoa theo cung thu tu (vd: id nho truoc)
 *   2. tryLock voi timeout - khoa khong duoc thi bo (Bai 9)
 *   3. Thiet ke lai de chi can 1 lock
 *
 * Bai nay demo cach 1: Lock Ordering.
 */
public class Bai5_Deadlock {

    // Class don gian de mo phong tai khoan
    static class Account {
        final int id;
        int balance;

        Account(int id, int balance) {
            this.id = id;
            this.balance = balance;
        }
    }

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Bai 5: Deadlock ===\n");

        // ========================================
        // PHAN 1: Demo deadlock
        // ========================================
        System.out.println(">>> PHAN 1: Khoa theo thu tu tham so -> DEADLOCK");
        demoDeadlock();

        System.out.println();

        // ========================================
        // PHAN 2: Fix bang Lock Ordering
        // ========================================
        System.out.println(">>> PHAN 2: Khoa theo ID nho truoc -> KHONG deadlock");
        demoLockOrdering();

        System.out.println("\n=== Ket luan ===");
        System.out.println("- Deadlock xay ra khi nhieu thread khoa NGUOC THU TU nhau");
        System.out.println("- Fix: luon khoa theo MOT thu tu nhat quan (vd: id nho truoc)");
        System.out.println("- Bai sau (Bai 9) se hoc them tryLock voi timeout");
    }

    // ============================================================
    // Method bi DEADLOCK: khoa theo thu tu tham so (from -> to)
    // T1 goi (A, B) -> khoa A roi B
    // T2 goi (B, A) -> khoa B roi A
    // Ket qua: 2 thread khoa nguoc -> ket cung
    // ============================================================
    static void chuyenTienDeadlock(Account from, Account to, int amount) {
        synchronized (from) {
            System.out.println("    " + Thread.currentThread().getName()
                    + " da khoa Account " + from.id + ", chuan bi khoa Account " + to.id);

            // Sleep 100ms de tang xac suat dung deadlock
            // (de cho thread kia kip khoa cai con lai)
            try { Thread.sleep(100); } catch (InterruptedException e) {}

            synchronized (to) {
                from.balance -= amount;
                to.balance += amount;
                System.out.println("    " + Thread.currentThread().getName()
                        + " chuyen xong " + amount + "$ tu " + from.id + " -> " + to.id);
            }
        }
    }

    // ============================================================
    // Method AN TOAN: luon khoa account co ID nho truoc
    // Du goi (A, B) hay (B, A) thi thu tu khoa cung la (A, B)
    // -> Khong bao gio deadlock
    // ============================================================
    static void chuyenTienLockOrdering(Account from, Account to, int amount) {
        // Quyet dinh thu tu khoa: id nho truoc, id lon sau
        Account lock1 = from.id < to.id ? from : to;
        Account lock2 = from.id < to.id ? to : from;

        synchronized (lock1) {
            synchronized (lock2) {
                from.balance -= amount;
                to.balance += amount;
            }
        }
    }

    // ============================================================
    // PHAN 1: chay 2 thread chuyen tien nguoc chieu -> deadlock
    // ============================================================
    static void demoDeadlock() throws InterruptedException {
        Account a = new Account(1, 1000);
        Account b = new Account(2, 1000);

        Thread t1 = new Thread(() -> chuyenTienDeadlock(a, b, 100), "T1");
        Thread t2 = new Thread(() -> chuyenTienDeadlock(b, a, 200), "T2");

        // JVM chỉ thoát khi TẤT CẢ thread non-daemon đã chết. Daemon thread bị JVM giết không thương tiếc khi đó.

        // Cụ thể:

        // Mặc định: thread bạn new Thread(...) ra là non-daemon.
        // Main thread cũng là non-daemon.
        // Khi main và mọi thread khác bạn tạo đã return/chết → JVM tắt.
        // Nếu còn 1 thread non-daemon nào đó đang chạy hoặc treo → JVM đợi mãi, terminal không thoát.
        // Set daemon de JVM van thoat duoc khi 2 thread nay ket cung
        // (neu khong set daemon, JVM se treo mai mai)
        t1.setDaemon(true);
        t2.setDaemon(true);

        t1.start();
        t2.start();

        // Doi toi da 3 giay
        t1.join(3000);
        t2.join(3000);

        if (t1.isAlive() && t2.isAlive()) {
            System.out.println("    !!! DEADLOCK xay ra: ca 2 thread van con song sau 3 giay !!!");
            System.out.println("    T1 dang giu Account 1, doi Account 2");
            System.out.println("    T2 dang giu Account 2, doi Account 1");
            System.out.println("    -> Khong ai nhuong ai -> ket vinh vien");
            System.out.println("    (JVM thoat duoc nho 2 thread nay duoc set daemon)");
        } else {
            System.out.println("    Lan nay may man khong deadlock (chay lai vai lan se thay)");
        }
    }

    // ============================================================
    // PHAN 2: chay 1000 lan chuyen tien nguoc chieu voi lock ordering
    // -> khong bao gio deadlock
    // ============================================================
    static void demoLockOrdering() throws InterruptedException {
        Account a = new Account(1, 100000);
        Account b = new Account(2, 100000);

        // Tao 2 thread, moi thread chuyen 500 lan
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 500; i++) {
                chuyenTienLockOrdering(a, b, 1);
            }
        }, "T1");

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 500; i++) {
                chuyenTienLockOrdering(b, a, 1);
            }
        }, "T2");

        long start = System.currentTimeMillis();
        t1.start(); t2.start();
        t1.join(); t2.join();
        long thoiGian = System.currentTimeMillis() - start;

        System.out.println("    Da chay xong 1000 lan chuyen tien nguoc chieu");
        System.out.println("    Thoi gian: " + thoiGian + " ms");
        System.out.println("    Account 1 balance = " + a.balance);
        System.out.println("    Account 2 balance = " + b.balance);
        System.out.println("    Tong = " + (a.balance + b.balance) + " (phai = 200000)");
        System.out.println("    -> KHONG deadlock, ket qua dung");
    }
}
