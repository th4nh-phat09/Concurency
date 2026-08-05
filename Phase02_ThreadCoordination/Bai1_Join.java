/*
 * Bai 1: join() - lam sao 1 thread DOI thread khac chay xong?
 *
 * Cau hoi: main tao thread con, lam sao main biet luc nao thread con XONG
 *          de doc ket qua, thay vi doan mo?
 *
 * Y tuong: goi worker.join() tren thread dang doi (vd main).
 *   - Thread goi join() se BI CHAN (state WAITING/TIMED_WAITING) cho toi khi
 *     thread duoc join() ket thuc (hoac het timeout).
 */
public class Bai1_Join {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== 1. KHONG join() - doan mo, SAI ===");
        int[] ketQuaSai = new int[1];
        Thread t1 = new Thread(() -> {
            ketQuaSai[0] = tinhTongCham();
        });
        t1.start();
        // KHONG doi -> doc ket qua ngay, luc nay t1 co the CHUA chay xong
        System.out.println("Doc ngay sau start(): ketQua = " + ketQuaSai[0] + " (co the la 0, SAI)");
        t1.join(); // don dep truoc khi qua phan sau

        System.out.println();
        System.out.println("=== 2. CO join() - doi xong roi moi doc, DUNG ===");
        int[] ketQuaDung = new int[1];
        Thread t2 = new Thread(() -> {
            ketQuaDung[0] = tinhTongCham();
        });
        t2.start();
        t2.join(); // BLOCK o day cho toi khi t2 chay xong
        System.out.println("Doc sau join(): ketQua = " + ketQuaDung[0] + " (luon dung 100000000)");

        System.out.println();
        System.out.println("=== 3. join(ms) - doi CO GIOI HAN thoi gian ===");
        Thread t3 = new Thread(() -> {
            try { Thread.sleep(2000); } catch (InterruptedException e) {}
            System.out.println("  [t3] lam xong sau 2000ms");
        });
        t3.start();
        long start = System.currentTimeMillis();
        t3.join(500); // chi doi toi da 500ms, KHONG doi t3 chay het 2000ms
        long thoiGianCho = System.currentTimeMillis() - start;
        System.out.println("Main doi " + thoiGianCho + "ms roi CHAY TIEP (khong doi t3 xong)");
        System.out.println("t3 con song khong? isAlive() = " + t3.isAlive() + " (true = t3 van dang chay ngam)");
        t3.join(); // doi that su xong de ket thuc chuong trinh sach se

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("- join()    : doi VO THOI HAN, chi tiep tuc khi thread kia TERMINATED");
        System.out.println("- join(ms)  : doi TOI DA ms, het gio tu dong chay tiep du thread kia chua xong");
        System.out.println("- Khong join = doc ket qua thread con qua som -> data sai/thieu");
    }

    // task gia lap tinh toan mat thoi gian
    static int tinhTongCham() {
        long tong = 0;
        for (int i = 1; i <= 100_000_000; i++) {
            tong += 1;
        }
        return (int) tong;
    }
}
