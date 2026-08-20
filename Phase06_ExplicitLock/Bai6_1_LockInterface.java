/*
 * Bai 6.1: Lock Interface (java.util.concurrent.locks.Lock)
 *
 * Cau hoi: synchronized da fix duoc race roi, vi sao con can Lock?
 *   -> Vi synchronized CUNG. Lock cho ta dieu khien o khoa BANG TAY -> linh hoat hon
 *      (thu khoa, hen gio, huy khi cho...). Bai nay hoc CAI CO BAN nhat truoc:
 *      lock() / unlock() thay cho synchronized, van fix duoc race y het.
 *
 * Khai niem:
 *   - Lock          = INTERFACE (hop dong): co lock(), unlock(), tryLock(), lockInterruptibly()...
 *   - ReentrantLock = BAN CAI pho bien nhat cua interface do (giong ArrayList cai List).
 *
 * KY LUAT SONG CON: luon unlock() trong khoi finally.
 *   synchronized tu nha khi ra khoi block -> khong bao gio quen.
 *   Lock phai TU nha -> neu giua chung nem exception ma khong finally -> KHONG BAO GIO nha
 *   -> moi thread khac ket vinh vien (deadlock). finally dam bao nha du co loi hay khong.
 */

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Bai6_1_LockInterface {

    static int balance;
    static final int SO_LAN_TANG = 1_000_000;

    // Khai bao kieu Lock (interface) nhung tao bang ReentrantLock (ban cai).
    //   - Vi sao khai bao kieu interface? De sau doi ban cai khac (vd ReentrantReadWriteLock)
    //     ma code dung ben duoi khong phai sua -> quen thuoc giong List list = new ArrayList<>().
    //   - private static final: y het lock object o bai 5.1
    //       static -> balance la static -> lock cung 1 cai/class
    //       private -> giau, khong ai cuop lock khoa bay
    //       final  -> khong gan lai giua chung
    private static final Lock lock = new ReentrantLock();

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Bai 6.1: Lock Interface (lock/unlock thay synchronized) ===");
        System.out.println("Moi thread chay balance++ " + SO_LAN_TANG + " lan");
        System.out.println("Ket qua DUNG phai la: " + (2 * SO_LAN_TANG));
        System.out.println();

        for (int lan = 1; lan <= 3; lan++) {
            balance = 0;

            // MO HINH 3 BUOC CUA MOI EXPLICIT LOCK (thuoc long):
            //   (1) ACQUIRE          -> lock.lock()          : bam khoa, gianh quyen vao
            //          |
            //          v
            //   (2) CRITICAL SECTION -> try { ... }          : vung code chi 1 thread duoc vao
            //          |
            //          v
            //   (3) RELEASE          -> finally { unlock() }  : LUON nha, du co loi hay khong
            Runnable task = () -> {
                for (int i = 0; i < SO_LAN_TANG; i++) {
                    lock.lock();          // (1) ACQUIRE: bam khoa bang tay (giong buoc vao synchronized)
                    try {
                        balance++;        // (2) CRITICAL SECTION: chi 1 thread vao duoc
                    } finally {
                        lock.unlock();    // (3) RELEASE: BAT BUOC nha trong finally. Du balance++ nem loi van nha.
                    }
                    // Neu quen unlock() -> lan sau lock.lock() cua thread khac se ket mai mai.
                }
            };

            Thread t1 = new Thread(task);
            Thread t2 = new Thread(task);
            t1.start(); t2.start();
            t1.join();  t2.join();

            System.out.println("  Lan " + lan + ": balance = " + balance
                    + (balance == 2 * SO_LAN_TANG ? "  (DUNG)" : "  (SAI!)"));
        }

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("- Lock.lock()/unlock() fix race y het synchronized.");
        System.out.println("- Khac biet: phai TU unlock() trong finally (synchronized tu nha).");
        System.out.println("- Doi lai su ky luat do -> bai 6.2 se cho thay Lock lam duoc thu synchronized KHONG the.");
    }
}
