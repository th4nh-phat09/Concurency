/*
 * Bai 5.6: wait() / notify() / notifyAll()
 *
 * Cau hoi: 1 thread muon DOI 1 dieu kien (vd "co hang moi lay")
 *          ma khong ngoi quay CPU (busy-wait) -> lam sao?
 *
 * Tra loi: wait() / notify() - 2 method cua MOI object (di kem monitor).
 *   - wait()   : thread NHA lock va NGU trong "phong cho" cua monitor.
 *   - notify() : danh thuc 1 thread dang ngu trong phong cho do.
 *   - notifyAll(): danh thuc TAT CA.
 *
 * BAT BUOC goi trong synchronized (phai dang giu monitor moi wait/notify duoc).
 * Luon wait() trong VONG LAP while(dieu kien) - khong dung if (tranh spurious wakeup).
 *
 * Demo: 1 consumer doi hang, 1 producer bo hang vao roi danh thuc.
 */
public class Bai5_6_WaitNotify {

    static final Object lock = new Object();
    static boolean coHang = false;   // dieu kien cho

    public static void main(String[] args) throws InterruptedException {

        // Consumer: doi den khi co hang
        Thread consumer = new Thread(() -> {
            synchronized (lock) {
                while (!coHang) {                 // WHILE, khong phai IF
                    try {
                        System.out.println("consumer: chua co hang -> wait() (nha lock, ngu)");
                        lock.wait();              // nha lock + ngu
                    } catch (InterruptedException e) {}
                }
                System.out.println("consumer: duoc danh thuc, co hang -> lay hang");
            }
        });

        // Producer: bo hang vao roi danh thuc consumer
        Thread producer = new Thread(() -> {
            synchronized (lock) {
                System.out.println("producer: bo hang vao");
                coHang = true;
                lock.notify();                    // danh thuc consumer dang wait
                System.out.println("producer: notify() xong (nha lock khi ra khoi block)");
            }
        });

        consumer.start();
        Thread.sleep(100);   // cho consumer vao wait truoc cho de quan sat
        producer.start();

        consumer.join(); producer.join();
        System.out.println("Xong. wait/notify = ngu/danh thuc qua phong cho cua monitor.");
    }
}
