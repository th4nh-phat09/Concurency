/*
 * Bai 4: Thread Lifecycle - thread di qua nhung trang thai nao?
 *
 * Cau hoi: lam sao THAY duoc tung trang thai NEW/RUNNABLE/BLOCKED/WAITING/TIMED_WAITING/TERMINATED?
 *
 * Cach do: dung thread.getState() in ra console dung luc.
 */
public class Bai4_ThreadLifecycle {

    static final Object lock = new Object();

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== 1. NEW ===");
        Thread t1 = new Thread(() -> {
            try { Thread.sleep(200); } catch (InterruptedException e) {}
        });
        System.out.println("Truoc khi start(): " + t1.getState()); // NEW

        System.out.println();
        System.out.println("=== 2. RUNNABLE ===");
        t1.start();
        System.out.println("Sau khi start(): " + t1.getState()); // RUNNABLE
        t1.join();

        System.out.println();
        System.out.println("=== 3. TERMINATED ===");
        System.out.println("Sau khi join() xong: " + t1.getState()); // TERMINATED

        System.out.println();
        System.out.println("=== 4. BLOCKED (doi lock synchronized) ===");
        Thread giuLock = new Thread(() -> {
            synchronized (lock) {
                try { Thread.sleep(1500); } catch (InterruptedException e) {}
            }
        });
        Thread doiLock = new Thread(() -> {
            synchronized (lock) {
                System.out.println("  doiLock vao duoc roi");
            }
        });
        giuLock.start();
        Thread.sleep(300); // cho giuLock chac chan da vao synchronized truoc
        doiLock.start();
        Thread.sleep(300); // cho doiLock kip toi cho lock va bi BLOCKED
        System.out.println("Trang thai doiLock luc dang cho: " + doiLock.getState()); // BLOCKED
        giuLock.join();
        doiLock.join();

        System.out.println();
        System.out.println("=== 5. WAITING (join khong co timeout) ===");
        Thread worker = new Thread(() -> {
            try { Thread.sleep(1000); } catch (InterruptedException e) {}
        });
        Thread nguoiCho = new Thread(() -> {
            try { worker.join(); } catch (InterruptedException e) {} // khong co timeout -> WAITING
        });
        worker.start();
        nguoiCho.start();
        Thread.sleep(300); // cho nguoiCho chac chan da vao worker.join()
        System.out.println("Trang thai nguoiCho luc dang join() khong timeout: " + nguoiCho.getState()); // WAITING
        worker.join();
        nguoiCho.join();

        System.out.println();
        System.out.println("=== 6. TIMED_WAITING (sleep co thoi gian) ===");
        Thread ngu = new Thread(() -> {
            try { Thread.sleep(1000); } catch (InterruptedException e) {}
        });
        ngu.start();
        Thread.sleep(300); // cho ngu chac chan dang trong Thread.sleep()
        System.out.println("Trang thai ngu luc dang sleep(): " + ngu.getState()); // TIMED_WAITING
        ngu.join();

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("NEW -> RUNNABLE -> (BLOCKED/WAITING/TIMED_WAITING) -> RUNNABLE -> TERMINATED");
        System.out.println("RUNNABLE khong co nghia dang chay, chi co nghia du dieu kien de CPU chon chay.");
    }
}
