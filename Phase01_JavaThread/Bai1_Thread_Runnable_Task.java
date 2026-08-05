/*
 * Bai 1: Thread, Runnable, Task
 *
 * Cau hoi roadmap Phase 1.1, 1.2, 1.4:
 *   Java tao Thread nhu the nao?
 *
 * Vi du doi thuong:
 *   Thread   = nhan vien
 *   Runnable = to giay ghi viec can lam
 *   Task     = ten chung cua cong viec
 *
 * Cach chay uu tien:
 *   java Phase01_JavaThread/Bai1_Thread_Runnable_Task.java
 */
public class Bai1_Thread_Runnable_Task {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Main thread: " + Thread.currentThread().getName());

        // Runnable = task khong tra ket qua
        Runnable task = () -> {
            String ten = Thread.currentThread().getName();
            for (int i = 1; i <= 3; i++) {
                System.out.println(ten + " dem " + i);
            }
        };

        Thread a = new Thread(task, "NhanVien-A");
        Thread b = new Thread(task, "NhanVien-B");

        System.out.println("Truoc start(): " + a.getState()); // NEW

        a.start(); // xin JVM/OS chay tren thread moi
        b.start();

        a.join(); // doi 2 thread con xong
        b.join();

        System.out.println("Sau join(): " + a.getState()); // TERMINATED
        System.out.println("Quan sat: thu tu dem cua A/B co the dan xen, khong co dinh.");
    }
}
