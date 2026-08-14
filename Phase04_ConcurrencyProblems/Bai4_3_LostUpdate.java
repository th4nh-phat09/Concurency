/*
 * Bai 4.3: Lost Update - Cap nhat bi mat
 *
 * Cau hoi: Vi sao update cua 1 thread "bay hoi"?
 *
 * Lost Update = 2 thread cung DOC gia tri cu, cung tinh, cung GHI de len nhau.
 *   Thread A doc balance=0 -> tinh 0+100=100
 *   Thread B doc balance=0 (VAN con cu) -> tinh 0+100=100
 *   A ghi 100. B ghi 100.  => Ket qua 100, dang le phai 200. Mat 1 update.
 *
 * Khac Race Condition (4.1) o goc nhin: 4.1 nhin vao "++ ho 3 buoc",
 * con Lost Update nhin vao HAU QUA "1 ban cap nhat bi de mat".
 */
public class Bai4_3_LostUpdate {

    static int balance = 0;

    public static void main(String[] args) throws InterruptedException {
        // Moi thread: doc balance, cong 1, ghi lai -> lam 1 trieu lan
        // (loop lon de 2 thread chong nhau that -> lo race)
        Runnable task = () -> {
            for (int i = 0; i < 1000000; i++) {
                int cu = balance;        // DOC
                balance = cu + 1;        // GHI (dua tren ban da doc, co the da cu)
            }
        };

        Thread a = new Thread(task);
        Thread b = new Thread(task);
        a.start(); b.start();
        a.join(); b.join();

        System.out.println("balance = " + balance);
        System.out.println("Dung phai = " + (2 * 1000000) + " (2 thread x 1 trieu x 1)");
        System.out.println("Thieu -> co update bi GHI DE mat (Lost Update)");
    }
}
