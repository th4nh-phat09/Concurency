/*
 * Bai 5: Deadlock — Khi 2 thread khoa lan nhau
 *
 * Tinh huong: Chuyen tien giua tai khoan A va B.
 *   T1: A -> B  (khoa A truoc, roi B)
 *   T2: B -> A  (khoa B truoc, roi A)
 *   => Moi thread giu 1 khoa, doi khoa kia -> ket vinh vien.
 *
 * 3 cach fix:
 *   1. Lock ordering  — luon khoa theo cung thu tu (id nho truoc) [demo bai nay]
 *   2. tryLock        — thu khoa, khong duoc thi bo                [Bai 9]
 *   3. Thiet ke lai   — gop lai chi dung 1 lock
 */
public class Bai5_Deadlock {

    static class Account {
        final int id;
        int balance;
        Account(int id, int balance) { this.id = id; this.balance = balance; }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Bai 5: Deadlock ===\n");

        System.out.println(">>> PHAN 1: Khoa nguoc thu tu -> DEADLOCK");
        demoDeadlock();

        System.out.println("\n>>> PHAN 2: Lock ordering (id nho truoc) -> AN TOAN");
        demoLockOrdering();
    }

    // -------------------------------------------------------
    // PHAN 1: Deadlock
    // T1 goi (A->B): khoa A roi B
    // T2 goi (B->A): khoa B roi A
    // => Nguoc thu tu -> ket cung
    // -------------------------------------------------------
    static void chuyenTienDeadlock(Account from, Account to, int amount) {
        synchronized (from) {
            System.out.println("  " + Thread.currentThread().getName()
                + " giu " + from.id + ", doi " + to.id + "...");
            try { Thread.sleep(100); } catch (InterruptedException e) {}
            synchronized (to) {
                from.balance -= amount;
                to.balance   += amount;
            }
        }
    }

    static void demoDeadlock() throws InterruptedException {
        Account a = new Account(1, 1000);
        Account b = new Account(2, 1000);

        Thread t1 = new Thread(() -> chuyenTienDeadlock(a, b, 100), "T1");
        Thread t2 = new Thread(() -> chuyenTienDeadlock(b, a, 100), "T2");

        // Set daemon de JVM khong bi treo mai khi 2 thread ket cung
        t1.setDaemon(true);
        t2.setDaemon(true);

        t1.start(); t2.start();
        t1.join(3000); t2.join(3000);

        if (t1.isAlive() && t2.isAlive()) {
            System.out.println("  !!! DEADLOCK: ca 2 thread van song sau 3s");
            System.out.println("  T1 giu Account 1, doi Account 2");
            System.out.println("  T2 giu Account 2, doi Account 1");
            System.out.println("  -> Khong ai nhuong -> ket vinh vien");
        } else {
            System.out.println("  Lan nay may man, chay lai se thay deadlock");
        }
    }

    // -------------------------------------------------------
    // PHAN 2: Lock Ordering
    // Du goi (A,B) hay (B,A) -> luon khoa id nho truoc
    // => Cung thu tu -> khong bao gio deadlock
    // -------------------------------------------------------
    static void chuyenTienLockOrdering(Account from, Account to, int amount) {
        Account first  = from.id < to.id ? from : to;
        Account second = from.id < to.id ? to   : from;

        synchronized (first) {
            synchronized (second) {
                from.balance -= amount;
                to.balance   += amount;
            }
        }
    }

    static void demoLockOrdering() throws InterruptedException {
        Account a = new Account(1, 100_000);
        Account b = new Account(2, 100_000);

        // 2 thread chuyen nguoc chieu nhau 500 lan
        Thread t1 = new Thread(() -> { for (int i = 0; i < 500; i++) chuyenTienLockOrdering(a, b, 1); }, "T1");
        Thread t2 = new Thread(() -> { for (int i = 0; i < 500; i++) chuyenTienLockOrdering(b, a, 1); }, "T2");

        t1.start(); t2.start();
        t1.join();  t2.join();

        int tong = a.balance + b.balance;
        System.out.println("  Account 1 = " + a.balance + ", Account 2 = " + b.balance);
        System.out.println("  Tong = " + tong + (tong == 200_000 ? " ✓ DUNG" : " ✗ SAI"));
        System.out.println("  -> KHONG deadlock, ket qua chinh xac");
    }
}