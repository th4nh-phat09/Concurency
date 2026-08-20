/*
 * Bai 5.7: notify()
 *
 * Cau hoi: Thread dang wait() thi AI danh thuc no?
 *
 * notify() danh thuc 1 thread BAT KY trong wait set cua CUNG monitor.
 *
 * Diem de nham (bai nay chung minh):
 *   - notify() chi DANH THUC, KHONG nha lock ngay.
 *   - Thread duoc danh thuc phai cho producer RA KHOI synchronized moi gianh lai lock duoc.
 */
public class Bai5_7_Notify {

    // private + static + final: xem giai thich day du o bai 5.1 / 5.6
    private static final Object lock = new Object();

    // shared state -> chi doc/ghi trong synchronized(lock)
    private static boolean coHang = false;

    public static void main(String[] args) throws InterruptedException {
        Thread consumer = new Thread(() -> {
            synchronized (lock) {
                // while chu khong if: tinh day van phai check lai (cuop hang / spurious wakeup)
                while (!coHang) {
                    try {
                        System.out.println("consumer: wait() -> nha lock, ngu");
                        lock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                // in ra SAU khi producer da ra khoi synchronized -> chung minh consumer phai doi nha lock
                System.out.println("consumer: lay hang (chi chay duoc SAU khi producer nha lock)");
            }
        });

        Thread producer = new Thread(() -> {
            synchronized (lock) {
                coHang = true;
                System.out.println("producer: co hang -> notify() 1 thread");
                lock.notify();   // danh thuc 1 thread trong wait set
                // Ngay sau notify() consumer VAN chua chay duoc, vi producer con giu lock o day:
                System.out.println("producer: notify xong nhung VAN dang giu lock (consumer chua chay)");
            }   // <- ra khoi block: TAI DAY lock moi thuc su duoc nha
            System.out.println("producer: ra khoi synchronized -> gio moi nha lock that su");
        });

        consumer.start();
        // HACK DEMO: sleep ep consumer vao wait() truoc. Production khong ep thu tu kieu nay (xem 5.6).
        Thread.sleep(100);
        producer.start();

        consumer.join();
        producer.join();

        System.out.println("Ket luan: notify() danh thuc 1 thread, nhung lock chi nha khi RA KHOI synchronized.");
    }
}
