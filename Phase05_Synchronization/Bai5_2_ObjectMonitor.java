/*
 * Bai 5.2: Object Monitor (= Monitor Lock = Intrinsic Lock)
 *
 * Cau hoi: "lock" ma synchronized dung la CAI GI? No nam o dau?
 *
 * Tra loi: MOI object trong Java deu co san 1 o khoa an -> goi la MONITOR.
 *   - Object Monitor / Monitor Lock / Intrinsic Lock = BA TEN cua CUNG 1 thu.
 *   - "Intrinsic" = co san, khong phai tao them (khac Lock cua Phase 6 phai new).
 *   - synchronized(obj) = "muon o khoa cua obj".
 *
 * 3 cach viet synchronized, thuc chat khac nhau o LOCK LA OBJECT NAO:
 *   1. synchronized(obj) { }       -> khoa monitor cua `obj`
 *   2. synchronized method (thuong)-> khoa monitor cua `this`
 *   3. static synchronized method  -> khoa monitor cua `TenClass.class`
 *
 * Bai nay chung minh: block dung `this` va method thuong CHAN nhau
 * (vi cung 1 monitor = this).
 */
public class Bai5_2_ObjectMonitor {

    int balance = 0;

    // Cach 2: method synchronized -> lock la `this`
    synchronized void tangBangMethod() {
        balance++;
    }

    // Cach 1: block synchronized(this) -> CUNG lock `this` voi method tren
    void tangBangBlock() {
        synchronized (this) {
            balance++;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Bai5_2_ObjectMonitor obj = new Bai5_2_ObjectMonitor();

        // 1 thread goi method synchronized, 1 thread goi block synchronized(this)
        // Ca 2 dung CUNG monitor (this) -> chan nhau -> khong race
        Runnable t1 = () -> { for (int i = 0; i < 1_000_000; i++) obj.tangBangMethod(); };
        Runnable t2 = () -> { for (int i = 0; i < 1_000_000; i++) obj.tangBangBlock();  };

        Thread a = new Thread(t1), b = new Thread(t2);
        a.start(); b.start(); a.join(); b.join();

        System.out.println("balance = " + obj.balance + " (dung 2000000)");
        System.out.println("method synchronized va block synchronized(this)");
        System.out.println("dung CHUNG 1 monitor (this) -> chan nhau -> ket qua dung");
    }
}
