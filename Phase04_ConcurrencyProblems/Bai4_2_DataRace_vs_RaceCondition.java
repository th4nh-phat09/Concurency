/*
 * Bai 4.2: Data Race vs Race Condition
 *
 * Cau hoi: 2 khai niem nay khac nhau cho nao?
 *
 * Chay 2 case cho thay chung DOC LAP:
 *   CASE 1: CO data race + CO race condition  -> balance++ khong sync
 *   CASE 2: KHONG data race + VAN CO race cond -> ATM: check-then-act,
 *           moi thao tac da boc synchronized rieng (khong data race)
 *           nhung KHOANG HO giua CHECK va ACT van sai (race condition).
 *
 * Case 2 la diem mau chot: bo het data race roi (moi doc/ghi deu sync)
 * ma van bug -> race condition song mot minh, khong can data race.
 */
public class Bai4_2_DataRace_vs_RaceCondition {

    static final Object lock = new Object();

    // ---- CASE 1: bien thuong, khong dong bo ----
    static int balance1 = 0;

    // ---- CASE 2: ATM, so du chung ----
    static int balance2 = 100;   // chi du rut 1 lan 100
    static int soLanRut = 0;

    public static void main(String[] args) throws InterruptedException {
        case1();
        case2();
    }

    // CASE 1: CO data race (2 thread ghi balance1 khong sync) + CO race condition
    static void case1() throws InterruptedException {
        balance1 = 0;
        Runnable task = () -> {
            for (int i = 0; i < 1000000; i++) balance1++;   // R-M-W khong sync = data race
        };
        Thread a = new Thread(task), b = new Thread(task);
        a.start(); b.start(); a.join(); b.join();

        System.out.println("CASE 1 (data race + race cond): balance = " + balance1
                + " / dung 2000000");
        System.out.println("  -> thieu vi 2 thread dam len o nho balance (data race)\n");
    }

    // CASE 2: KHONG data race (moi thao tac da sync) nhung VAN race condition
    static void case2() throws InterruptedException {
        // 2 nguoi cung rut 100 tu tai khoan chi con 100
        Runnable task = () -> {
            boolean duTien;
            synchronized (lock) {           // CHECK - atomic rieng le, KHONG data race
                duTien = balance2 >= 100;
            }
            // <-- KHOANG HO: nhuong CPU cho thread kia chen vao day
            try { Thread.sleep(5); } catch (InterruptedException e) {}
            if (duTien) {
                synchronized (lock) {       // ACT - atomic rieng le, KHONG data race
                    balance2 -= 100;
                    soLanRut++;
                }
            }
        };
        Thread a = new Thread(task), b = new Thread(task);
        a.start(); b.start(); a.join(); b.join();

        System.out.println("CASE 2 (KHONG data race, VAN race cond): so lan rut = " + soLanRut
                + " (dung 1),  balance = " + balance2 + " (dung 0)");
        System.out.println("  -> moi thao tac da boc synchronized -> KHONG con data race");
        System.out.println("  -> nhung 2 thread cung qua CHECK (thay du tien) roi cung ACT");
        System.out.println("     -> rut 2 lan, balance am (race condition)");
        System.out.println("  -> fix: gop CHECK + ACT vao CUNG 1 khoi synchronized");
    }
}
