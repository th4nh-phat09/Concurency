/*
 * Bai 4.5: Read-Modify-Write - Doc-Sua-Ghi
 *
 * Cau hoi: Cai gi la MAU CHUNG dang sau ca dong bug tren?
 *
 * Read-Modify-Write = 3 buoc: DOC gia tri -> SUA (tinh toan) -> GHI lai.
 *   Neu 3 buoc nay khong lien mach (thread khac chen giua) -> mat update.
 *
 * Day la PATTERN bao trum:
 *   - balance++      (4.1) = read balance, +1, write   -> RMW
 *   - cu = balance; balance = cu+100 (4.3)              -> RMW
 *   - counter += n                                       -> RMW
 * Ban chat GIONG NHAU: khoang ho giua READ va WRITE la cho race chen vao.
 *
 * Bai nay khong demo bug moi, chi CHUNG MINH: viet tay 3 buoc = y het `++`.
 */
public class Bai4_5_ReadModifyWrite {

    static int counter = 0;

    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> {
            for (int i = 0; i < 1000000; i++) {
                // 3 buoc R-M-W viet ro rang (chinh la ruot cua counter++)
                int r = counter;   // READ
                int m = r + 1;     // MODIFY
                counter = m;       // WRITE
            }
        };

        Thread a = new Thread(task);
        Thread b = new Thread(task);
        a.start(); b.start();
        a.join(); b.join();

        System.out.println("counter = " + counter + " (dung phai 2000000)");
        System.out.println("Viet tay R-M-W cung race y het counter++ -> day la GOC bug");
    }
}
