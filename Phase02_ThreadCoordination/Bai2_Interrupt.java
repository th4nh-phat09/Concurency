/*
 * Bai 2: interrupt() - lam sao BAO thread khac DUNG lai mot cach lich su?
 *
 * Cau hoi: main muon thread con NGUNG som (vd user bam Cancel), lam sao bao no dung?
 *
 * Y tuong: interrupt() KHONG ep buoc dung ngay lap tuc. No chi la 1 "co hieu" (flag)
 *          bao thread do: "co ai muon may dung day". Thread PHAI TU KIEM TRA va
 *          TU QUYET DINH dung hay khong.
 */
public class Bai2_Interrupt {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== 1. interrupt() thread dang sleep() ===");
        Thread t1 = new Thread(() -> {
            System.out.println("  [t1] bat dau ngu 5000ms");
            try {
                Thread.sleep(5000);
                System.out.println("  [t1] ngu du giac (KHONG toi day)");
            } catch (InterruptedException e) {
                // sleep() BI DANH THUC SOM boi interrupt() -> nem InterruptedException
                System.out.println("  [t1] bi danh thuc SOM boi interrupt(): " + e.getMessage());
            }
        });
        t1.start();
        Thread.sleep(500); // cho t1 chac chan dang trong Thread.sleep(5000)
        System.out.println("Main goi t1.interrupt()");
        t1.interrupt();
        t1.join();

        System.out.println();
        System.out.println("=== 2. interrupt() thread dang chay vong lap thuong (KHONG sleep) ===");
        Thread t2 = new Thread(() -> {
            long dem = 0;
            // PHAI tu kiem tra isInterrupted(), khong ai tu dung ho
            while (!Thread.currentThread().isInterrupted()) {
                dem++;
            }
            System.out.println("  [t2] tu thoat vong lap sau khi thay co interrupt, dem = " + dem);
        });
        t2.start();
        Thread.sleep(200);
        System.out.println("Main goi t2.interrupt()");
        t2.interrupt();
        t2.join();

        System.out.println();
        System.out.println("=== 3. Vong lap KHONG kiem tra isInterrupted() -> interrupt() VO DUNG ===");
        Thread t3 = new Thread(() -> {
            long dem = 0;
            long batDau = System.currentTimeMillis();
            // vong lap nay KHONG bao gio hoi isInterrupted() -> khong bao gio tu dung
            while (System.currentTimeMillis() - batDau < 1000) {
                dem++;
            }
            System.out.println("  [t3] tu dung vi het 1000ms, KHONG phai vi interrupt(), dem = " + dem);
        });
        t3.start();
        Thread.sleep(200);
        System.out.println("Main goi t3.interrupt() (nhung t3 khong them de y)");
        t3.interrupt();
        t3.join();

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("- interrupt() KHONG ep dung ngay - chi la 1 co hieu (flag)");
        System.out.println("- Neu thread dang sleep()/wait()/join() -> bi danh thuc SOM, nem InterruptedException");
        System.out.println("- Neu thread dang chay vong lap thuong -> PHAI tu check isInterrupted() de biet ma dung");
        System.out.println("- Quen check isInterrupted() = interrupt() vo tac dung, thread cu chay tiep");
    }
}
