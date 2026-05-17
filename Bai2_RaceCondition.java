/*
 * Bai 2: Race Condition - Bug kinh dien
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
public class Bai2_RaceCondition {

    // Bien chia se giua 2 thread - day la "tu lanh chung"
    // `static` de 2 thread cung truy cap duoc, khong can object
    static int balance;

    // Moi thread se cong 1 trieu lan
    static final int SO_LAN_TANG = 1_000_000;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== Bai 2: Race Condition ===");
        System.out.println("Moi thread se chay balance++ " + SO_LAN_TANG + " lan");
        System.out.println("Ket qua DUNG phai la: " + (2 * SO_LAN_TANG));
        System.out.println();

        // Chay thi nghiem 5 lan de thay tinh non-deterministic
        for (int lan = 1; lan <= 5; lan++) {

            // Reset balance ve 0 truoc moi lan thu
            balance = 0;

            // Tao task: cong balance 1 trieu lan
            Runnable task = () -> {
                for (int i = 0; i < SO_LAN_TANG; i++) {
                    balance++;   // <-- DAY chinh la cho bug xay ra
                }
            };

            // Tao 2 thread cung chay task tren
            Thread t1 = new Thread(task, "T1");
            Thread t2 = new Thread(task, "T2");

            t1.start();
            t2.start();

            t1.join();
            t2.join();

            // In ket qua
            int ketQuaDung = 2 * SO_LAN_TANG;
            int bMat = ketQuaDung - balance;
            System.out.println("Lan " + lan + ": balance = " + balance
                    + "  (mat " + bMat + " lan tang = "
                    + String.format("%.2f", (bMat * 100.0 / ketQuaDung)) + "%)");
        }

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("Khong lan nao ra dung " + (2 * SO_LAN_TANG));
        System.out.println("Va moi lan ra ket qua KHAC NHAU -> non-deterministic");
        System.out.println("Day chinh la RACE CONDITION");
    }
}
