/*
 * Bai 5.1: synchronized - Cach fix race condition don gian nhat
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
public class Bai5_1_Synchronized {

    static int balance;
    static final int SO_LAN_TANG = 1_000_000;

    // Vi sao lock nhu the nay? 2 tu khoa, 2 ly do KHAC nhau:
    //   static  -> "CAP": balance la static (1 cai/class) nen lock cung phai
    //              static (1 cai/class) thi moi thread moi gianh CUNG 1 o khoa.
    //              Lock non-static -> moi object 1 lock rieng -> khong chan nhau -> race.
    //   private -> "TAM NHIN": giau lock, class khac KHONG cam duoc de khoa bay
    //              vao viec khong lien quan balance (vd new Bai5_1() roi synchronized(lock)).
    //   final   -> khong ai gan lai lock = new Object() giua chung (doi o khoa = het chan).
    private static final Object lock = new Object();

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Bai 5.1: synchronized ===");
        System.out.println("Moi thread chay balance++ " + SO_LAN_TANG + " lan");
        System.out.println("Ket qua DUNG phai la: " + (2 * SO_LAN_TANG));
        System.out.println();
        System.out.println(">>> CO synchronized (luon dung 2000000)");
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
        System.out.println("- Co sync   : LUON DUNG nhung cham hon nhieu lan");
        System.out.println("=> Co dong bo = co cai gia phai tra (performance)");
    }
}
