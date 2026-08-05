/*
 * Bai 1b: .start() vs .run() - chung minh tan mat
 *
 * Cau hoi: goi .run() thi co gi khac .start()?
 *
 * MEO: task se in ra TEN cua thread dang chay no.
 *   - Neu thay ten "main"      -> task dang chay tren thread main (khong co thread moi)
 *   - Neu thay ten "Thread-C"  -> task dang chay tren thread moi that su
 *
 * Quan sat:
 *   PHAN 1 (.run)  : ten luon la "main", va A chay XONG HET roi moi toi B (tuan tu)
 *   PHAN 2 (.start): ten la "Thread-C"/"Thread-D", va chung DAN XEN nhau (song song)
 */
public class Bai3_StartVsRun {

    public static void main(String[] args) throws InterruptedException {

        // task chung: dem 1->3, moi lan in ra TEN thread dang chay no
        Runnable task = () -> {
            String ten = Thread.currentThread().getName();
            for (int i = 1; i <= 3; i++) {
                System.out.println("   [task chay tren thread: " + ten + "] dem " + i);
                try { Thread.sleep(1000); } catch (InterruptedException e) {}
            }
        };

        // =====================================================
        // PHAN 1: goi .run()  -> SAI, khong de ra thread moi
        // =====================================================
        System.out.println("===== PHAN 1: goi .run() =====");
        System.out.println("Thread dang dieu khien o day: " + Thread.currentThread().getName());

        Thread tA = new Thread(task, "Thread-A");
        Thread tB = new Thread(task, "Thread-B");

        // .run() = goi method binh thuong. Main chay het task cua tA,
        // xong moi chay tiep task cua tB. KHONG co thread A/B nao that su sinh ra.
        tA.run();
        tB.run();

        System.out.println(">> Nhin ten thread o tren: TOAN LA 'main'!");
        System.out.println(">> Va A dem xong het 1-2-3 roi moi toi B (tuan tu, khong dan xen).\n");

        // =====================================================
        // PHAN 2: goi .start() -> DUNG, de ra thread moi
        // =====================================================
        System.out.println("===== PHAN 2: goi .start() =====");

        Thread tC = new Thread(task, "Thread-C");
        Thread tD = new Thread(task, "Thread-D");

        tC.start();   // de ra thread moi, chay task tren do
        tD.start();   // de ra thread moi nua

        tC.join();    // main doi 2 thread con xong roi moi in dong tong ket
        tD.join();

        System.out.println(">> Nhin ten thread o tren: la 'Thread-C' / 'Thread-D' (KHONG phai main)!");
        System.out.println(">> Va chung DAN XEN nhau (chay song song that su).");
    }
}
