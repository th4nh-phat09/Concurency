/*
 * Bai 3: synchronized - Cach fix race condition don gian nhat
 *
 * Cau hoi: Lam sao ngan 2 thread chen vao nhau khi cung sua 1 bien?
 *
 * Y tuong: dung "synchronized" - giong "khoa cua phong".
 *   - Chi 1 thread duoc vao phong tai 1 thoi diem
 *   - Cac thread khac phai DOI ben ngoai
 *   - Khi thread trong phong xong, mo cua, thread tiep theo vao
 *
 * Trade-off: synchronized lam code CHAM hon vi cac thread phai xep hang.
 * Bai nay so sanh:
 *   - Cach 1: KHONG synchronized (race condition, sai nhung nhanh)
 *   - Cach 2: CO synchronized (dung nhung cham hon)
 */
public class Bai3_Synchronized {

    static int balance;

    static final int SO_LAN_TANG = 1_000_000;

    // Doi tuong dung lam "khoa". Bat ky object nao cung duoc.
    // Mac dinh tao 1 Object rong de lam khoa.
    static final Object lock = new Object();

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Bai 3: synchronized ===");
        System.out.println("Moi thread chay balance++ " + SO_LAN_TANG + " lan");
        System.out.println("Ket qua DUNG phai la: " + (2 * SO_LAN_TANG));
        System.out.println();

        // ========================================
        // CACH 1: KHONG synchronized (race condition)
        // ========================================
        System.out.println(">>> CACH 1: KHONG synchronized (race condition)");
        for (int lan = 1; lan <= 3; lan++) {
            balance = 0;

            Runnable taskKhongSync = () -> {
                for (int i = 0; i < SO_LAN_TANG; i++) {
                    balance++;   // race condition o day
                }
            };

            long start = System.currentTimeMillis();
            Thread t1 = new Thread(taskKhongSync);
            Thread t2 = new Thread(taskKhongSync);
            t1.start(); t2.start();
            t1.join();  t2.join();
            long thoiGian = System.currentTimeMillis() - start;

            System.out.println("  Lan " + lan + ": balance = " + balance
                    + "  | Thoi gian: " + thoiGian + " ms");
        }

        System.out.println();

        // ========================================
        // CACH 2: CO synchronized (luon dung)
        // ========================================
        System.out.println(">>> CACH 2: CO synchronized (luon dung 2000000)");
        for (int lan = 1; lan <= 3; lan++) {
            balance = 0;

            Runnable taskCoSync = () -> {
                for (int i = 0; i < SO_LAN_TANG; i++) {
                    // Khoa cua: chi 1 thread duoc vao block nay tai 1 thoi diem
                    synchronized (lock) {
                        balance++;
                    }
                    // Het block synchronized -> mo cua, thread khac duoc vao
                }
            };

            long start = System.currentTimeMillis();
            Thread t1 = new Thread(taskCoSync);
            Thread t2 = new Thread(taskCoSync);
            t1.start(); t2.start();
            t1.join();  t2.join();
            long thoiGian = System.currentTimeMillis() - start;

            System.out.println("  Lan " + lan + ": balance = " + balance
                    + "  | Thoi gian: " + thoiGian + " ms");
        }

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("- Khong sync: nhanh nhung SAI (mat data)");
        System.out.println("- Co sync   : LUON DUNG nhung cham hon nhieu lan");
        System.out.println("=> Co dong bo = co cai gia phai tra (performance)");
    }
}
