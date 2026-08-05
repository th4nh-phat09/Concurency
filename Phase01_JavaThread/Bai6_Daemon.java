/*
 * Bai 6: Daemon vs Non-Daemon Thread - JVM thoat khi nao?
 *
 * Cau hoi: JVM (chuong trinh Java) thoat khi nao? Co phai het main() la thoat luon khong?
 *
 * Y tuong:
 *   - Non-daemon thread (mac dinh): JVM PHAI DOI thread nay chay xong moi duoc thoat.
 *   - Daemon thread (setDaemon(true)): JVM KHONG can doi, thoat luon du daemon con chay,
 *     JVM se GIET daemon ngang xuong khi khong con non-daemon nao song.
 */
public class Bai6_Daemon {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== 1. Non-daemon (mac dinh) - JVM PHAI doi ===");
        Thread nonDaemon = new Thread(() -> {
            for (int i = 1; i <= 3; i++) {
                System.out.println("  [nonDaemon] dang chay lan " + i);
                try { Thread.sleep(300); } catch (InterruptedException e) {}
            }
            System.out.println("  [nonDaemon] chay XONG");
        });
        // KHONG setDaemon -> mac dinh la non-daemon
        System.out.println("nonDaemon.isDaemon() = " + nonDaemon.isDaemon());
        nonDaemon.start();
        nonDaemon.join(); // doi de thay ro no chay xong het 3 lan
        System.out.println("Main da doi nonDaemon xong het.");

        System.out.println();
        System.out.println("=== 2. Daemon - JVM KHONG doi, thoat la giet ngang ===");
        Thread daemon = new Thread(() -> {
            int lan = 0;
            while (true) {
                lan++;
                System.out.println("  [daemon] dang chay lan " + lan + " (chay mai mai, khong tu dung)");
                try { Thread.sleep(300); } catch (InterruptedException e) {}
            }
        });
        daemon.setDaemon(true); // PHAI goi TRUOC start(), sau start() se loi
        System.out.println("daemon.isDaemon() = " + daemon.isDaemon());
        daemon.start();

        System.out.println("Main ngu 1000ms roi KET THUC (khong join daemon)...");
        Thread.sleep(1000);
        System.out.println("=== Main ket thuc day. Neu thay dong nay la dong CUOI CUNG duoc in ===");
        System.out.println("=== nghia la JVM da GIET daemon ngang xuong, khong doi no chay het ===");
        // KHONG can lam gi them - main() ket thuc, khong con non-daemon nao song
        // -> JVM tu thoat, giet daemon dang chay do dang while(true)
    }
}
