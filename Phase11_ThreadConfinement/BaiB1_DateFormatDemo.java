/*
 * Demo: SimpleDateFormat KHONG thread-safe -> dung chung bi loi
 * vs ThreadLocal -> moi thread 1 cai rieng -> dung
 *
 * Dung parse() (chuoi -> Date) vi no pha "bien nhap" manh hon format -> de thay loi.
 */

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

public class BaiB1_DateFormatDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== CHAY CHUNG 1 SimpleDateFormat (8 thread, parse) ===");
        demo(false);
        System.out.println("\n=== CHAY ThreadLocal (8 thread, moi thread 1 cai) ===");
        demo(true);
    }

    static void demo(boolean threadLocal) throws InterruptedException {
        // 1 cai dung chung
        final SimpleDateFormat chung = new SimpleDateFormat("yyyy-MM-dd");
        // ban ThreadLocal: moi thread 1 cai rieng
        final ThreadLocal<SimpleDateFormat> tl =
                ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

        final Date expected = makeDate();           // 2020-01-01
        final AtomicInteger sai = new AtomicInteger();

        Runnable task = () -> {
            for (int i = 0; i < 5000; i++) {
                try {
                    SimpleDateFormat fmt = threadLocal ? tl.get() : chung;
                    Date d = fmt.parse("2020-01-01");        // chuoi -> Date
                    if (!d.equals(expected)) sai.incrementAndGet();   // ra sai ngay
                } catch (Exception e) {
                    sai.incrementAndGet();                   // hoac throw luon
                }
            }
        };

        Thread[] ts = new Thread[8];
        for (int i = 0; i < 8; i++) ts[i] = new Thread(task);
        for (Thread t : ts) t.start();
        for (Thread t : ts) t.join();

        System.out.println("  So lan parse SAI/loi: " + sai.get()
                + (threadLocal ? "  (= 0 -> luon dung!)" : "  (> 0 -> dung chung bi race!)"));
    }

    static Date makeDate() {
        try { return new SimpleDateFormat("yyyy-MM-dd").parse("2020-01-01"); }
        catch (Exception e) { throw new RuntimeException(e); }
    }
}
