/*
 * Bai 5.6: wait()
 *
 * Cau hoi: 1 thread muon DOI dieu kien ma khong dot CPU thi lam sao?
 *
 * Sai cach: while (!coHang) {}  -> busy-wait, CPU chay lien tuc 100%.
 * Dung cach: wait()             -> nha lock va ngu trong wait set cua monitor.
 *
 * Luat bat buoc (3 dieu):
 *   1. Phai goi wait() ben trong synchronized(lock)  <- neu khong -> IllegalMonitorStateException
 *   2. wait() se NHA lock roi moi ngu (khac Thread.sleep giu lock)
 *   3. Luon dat wait() trong while, KHONG dung if     <- xem giai thich duoi cho wait()
 */
public class Bai5_6_Wait {

    // private: giau lock, class khac khong cuop duoc de khoa bay (xem bai 5.1)
    // static : coHang la static (1 cai/class) nen lock cung phai static -> moi thread gianh CUNG 1 o khoa
    // final  : khong ai gan lai lock -> doi o khoa = het chan
    private static final Object lock = new Object();

    // coHang = dieu kien ma consumer dang cho. Shared state -> moi truy cap phai trong synchronized(lock).
    static boolean coHang = false;

    public static void main(String[] args) throws InterruptedException {
        Thread consumer = new Thread(() -> {
            // phai giu lock TRUOC khi wait() -> wait() moi co cai de nha
            synchronized (lock) {
                // while chu KHONG phai if: khi tinh day phai check LAI dieu kien.
                // Ly do: (1) thread khac co the cuop hang truoc, (2) spurious wakeup (JVM tu tinh du khong ai notify).
                while (!coHang) {
                    try {
                        System.out.println("consumer: chua co hang -> wait() (nha lock va ngu trong wait set)");
                        lock.wait();   // <- tai day: NHA lock + ngu. Thread khac gio vao synchronized(lock) duoc.
                        // tinh day o day -> vong while quay lai check !coHang mot lan nua
                    } catch (InterruptedException e) {
                        // bi danh thuc bang interrupt() thay vi notify -> giu nguyen co interrupt roi thoat
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                System.out.println("consumer: tinh day, thay coHang=true -> lay hang");
            }
        });

        Thread producer = new Thread(() -> {
            synchronized (lock) {
                // vao duoc day CHINH LA bang chung consumer da NHA lock luc goi wait().
                // Neu wait() khong nha lock -> producer se ket ngoai cua mai mai.
                System.out.println("producer: vao duoc lock -> chung minh consumer da nha lock khi wait()");
                coHang = true;          // sua dieu kien
                lock.notifyAll();       // danh thuc consumer dang ngu trong wait set
                // luu y: notifyAll KHONG nha lock ngay. Lock chi nha khi ra khoi block synchronized nay (dong duoi).
            }
        });

        consumer.start();
        // HACK CHI DE DEMO: sleep 100ms ep consumer chay truoc (vao wait) roi moi cho producer chay.
        // Production TUYET DOI khong ep thu tu thread bang sleep -> khong dam bao, de vo.
        // O day chi de output ra dep, de doc. Dung cach that su la vong while + wait/notify da lo trong code.
        Thread.sleep(100);
        producer.start();

        consumer.join();
        producer.join();

        System.out.println("Ket luan: wait() = NHA lock + ngu trong wait set cua monitor (khac sleep: sleep giu lock).");
    }
}
