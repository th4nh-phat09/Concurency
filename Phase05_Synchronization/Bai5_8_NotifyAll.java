/*
 * Bai 5.8: notifyAll()
 *
 * Cau hoi: Vi sao nhieu luc nen dung notifyAll() thay vi notify()?
 *
 * notifyAll() danh thuc TAT CA thread trong wait set cua CUNG monitor.
 * Moi thread tinh day gianh lock LAN LUOT (khong cung luc), check lai dieu kien bang while.
 * Ai con hang thi lay, ai het hang thi wait() lai.
 *
 * Demo: 3 consumer, nhung producer chi bo 2 mon hang.
 *   -> 2 consumer lay duoc hang, 1 consumer con lai het hang -> ket trong wait().
 *   -> AI la thang bi ket la NON-DETERMINISTIC (JVM/OS quyet ai gianh lock truoc),
 *      KHONG PHAI cu consumer-3. Day la diem bay o phan shutdown ben duoi.
 */
public class Bai5_8_NotifyAll {

    // private + static + final: xem 5.1 / 5.6
    private static final Object lock = new Object();

    // so hang con lai. shared -> chi dung trong synchronized(lock)
    static int soHang = 0;

    public static void main(String[] args) throws InterruptedException {
        Thread[] consumers = {
            taoConsumer("consumer-1"),
            taoConsumer("consumer-2"),
            taoConsumer("consumer-3"),
        };

        Thread producer = new Thread(() -> {
            synchronized (lock) {
                soHang = 2;   // chi 2 mon cho 3 nguoi -> chac chan 1 nguoi doi hut
                System.out.println("producer: bo vao 2 mon hang -> notifyAll() (danh thuc CA 3)");
                lock.notifyAll();
            }
        });

        for (Thread c : consumers) c.start();
        // HACK DEMO: sleep ep 3 consumer vao wait() truoc roi moi cho producer. Production khong ep kieu nay.
        Thread.sleep(100);
        producer.start();
        producer.join();

        // HACK DEMO: cho 100ms de 2 consumer may man kip lay hang xong va TERMINATED.
        // Sau moc nay, chi con DUNG 1 consumer (thang doi hut) van dang ket trong wait().
        Thread.sleep(100);

        // FIX BUG TREO: khong biet THANG NAO bi ket (non-deterministic) -> interrupt CA 3.
        //   - 2 thang da xong (TERMINATED) -> interrupt() la no-op, vo hai.
        //   - 1 thang dang wait() -> interrupt() lam no bat InterruptedException va thoat.
        // (Ban cu KHONG dam bao consumer-3 la thang ket -> neu chi interrupt consumer-3
        //  ma thang ket la consumer-1 thi main se join() cho consumer-1 MAI MAI -> treo.)
        for (Thread c : consumers) c.interrupt();
        for (Thread c : consumers) c.join();

        System.out.println("Ket luan: notifyAll() danh thuc TAT CA, moi thread while-check lai; thang het hang phai ngu tiep.");
    }

    static Thread taoConsumer(String ten) {
        return new Thread(() -> {
            synchronized (lock) {
                // while: tinh day roi van phai check lai soHang (co the thang khac vua lay het)
                while (soHang == 0) {
                    try {
                        System.out.println(ten + ": chua co hang -> wait()");
                        lock.wait();
                    } catch (InterruptedException e) {
                        // bi interrupt (het hang, main goi interrupt de giai thoat) -> giu co interrupt + thoat
                        System.out.println(ten + ": bi interrupt vi khong con hang de lay -> thoat");
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                soHang--;
                System.out.println(ten + ": lay 1 mon, con lai " + soHang);
            }
        }, ten);
    }
}
