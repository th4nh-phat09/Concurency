/*
 * Bai 1: Thread co ban
 *
 * Cau hoi:
 *   - Thread la gi?
 *   - Tao thread kieu gi trong Java?
 *   - Chung chay nhu the nao?
 *
 * Quan sat: output cua 2 thread se XEN KE, va thu tu KHONG GIONG NHAU
 * giua cac lan chay (vi OS quyet dinh thread nao chay truoc).
 */
public class Bai1_ThreadBasic {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Main thread bat dau ===");
        System.out.println("Ten cua thread hien tai: " + Thread.currentThread().getName());
        System.out.println();

        // Buoc 1: Tao 1 Runnable
        // Runnable la 1 "task" - mot khoi cong viec ma thread se chay.
        // Giong callback function trong JavaScript.
        // Day la cu phap "lambda" (giong arrow function () => {...} cua JS).
        Runnable task = () -> {
            // lay ten cua thread dang chay task nay
            String tenThread = Thread.currentThread().getName();

            // dem tu 1 den 5
            for (int i = 1; i <= 5; i++) {
                System.out.println(tenThread + " dem: " + i);

                // gia lap cong viec mat thoi gian: ngu 300 mili-giay
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    System.out.println(tenThread + " bi ngat khi ngu");
                }
            }

            System.out.println(">>> " + tenThread + " da xong cong viec!");
        };

        // Buoc 2: Tao 2 thread tu cung 1 task
        Thread thread1 = new Thread(task, "Thread-A");
        Thread thread2 = new Thread(task, "Thread-B");

        // Buoc 3: Khoi dong thread bang .start()
        // QUAN TRONG: phai goi .start() chu KHONG phai .run()
        // - .start() => tao 1 thread MOI, chay task tren thread do
        // - .run()   => chi goi method binh thuong, chay TREN THREAD HIEN TAI
        //               (khong tao thread moi, mat y nghia)
        thread1.start();
        thread2.start();

        System.out.println(">>> Main thread da goi start() cho ca 2 thread");
        System.out.println(">>> Gio main se DOI 2 thread con xong (dung .join())");
        System.out.println();

        // Buoc 4: .join() = doi thread chay xong roi moi di tiep
        // Giong "await" trong JavaScript - block main thread cho den khi thread con xong.
        // Neu khong join, main co the ket thuc TRUOC khi thread con xong.
        thread1.join();
        thread2.join();

        System.out.println();
        System.out.println("=== Main thread ket thuc ===");
        System.out.println("Ca 2 thread con da xong, gio main moi di tiep");
    }
}
