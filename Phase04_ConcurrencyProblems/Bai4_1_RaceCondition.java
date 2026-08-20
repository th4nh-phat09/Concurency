/*
 * Bai 4.1: Race Condition - Bug kinh dien
 *
 * Cau hoi: Chuyen gi xay ra khi 2 thread cung sua 1 bien?
 *
 * Thu nghiem:
 *   - 1 bien `balance` ban dau = 0
 *   - 2 thread, moi thread chay `balance++` 1 trieu lan
 *   - Ket qua DUNG phai la 2,000,000
 *   - Nhung thuc te se LUON < 2,000,000 (mat data)
 *
 * Vi sao? `balance++` KHONG phai 1 buoc, ma la 3 buoc ben trong CPU:
 *   1. DOC gia tri balance hien tai
 *   2. CONG them 1
 *   3. GHI nguoc lai vao balance
 * Thread B co the chen vao giua 3 buoc nay cua thread A -> mat lan tang.
 *
 * Chay thi nghiem 5 lan lien tiep -> thay ket qua KHAC NHAU moi lan
 * -> chung minh race condition la non-deterministic.
 */
public class Bai4_1_RaceCondition {

    // shared resource 
    // `static` de 2 thread cung truy cap duoc, khong can object
    static int balance;

    // Moi thread se cong 1 trieu lan
    static final int SO_LAN_TANG = 1000000;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Bai 4.1: Race Condition ===");
        System.out.println("Moi thread se chay balance++ " + SO_LAN_TANG + " lan");
        System.out.println("Ket qua DUNG phai la: " + (2 * SO_LAN_TANG));
        System.out.println();

        for (int lan = 1; lan <= 5; lan++) {

            balance = 0;
            Runnable task = () -> {
                for (int i = 0; i < SO_LAN_TANG; i++) {
                    balance++;   // <-- DAY chinh la cho bug xay ra
                }
            };
            Thread t1 = new Thread(task, "T1");
            Thread t2 = new Thread(task, "T2");
            t1.start();
            t2.start();
            t1.join();
            t2.join();
            int ketQuaDung = 2 * SO_LAN_TANG;
            int bMat = ketQuaDung - balance;
            System.out.println("Lan " + lan + ": balance = " + balance
                    + "  (mat " + bMat + " lan tang = "
                    + String.format("%.2f", (bMat * 100.0 / ketQuaDung)) + "%)");
        }

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("Co lan co the ra dung, co lan sai -> test pass khong co nghia la code dung");
        System.out.println("Ket qua phu thuoc vao timing cua thread -> non-deterministic");
        System.out.println("Day chinh la RACE CONDITION");
    }
}
