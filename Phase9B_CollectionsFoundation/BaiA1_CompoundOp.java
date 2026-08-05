/*
 * Demo GON: bay compound op voi synchronizedList - chi 2 thread
 *
 * 2 thread cung them so 0..999 vao 1 list chung, luat "chua co thi moi them".
 * Dung ra list cuoi phai co DUNG 1000 so (khong trung).
 *   - SAI : if (!contains) add          -> check & add tach roi -> trung -> size > 1000
 *   - DUNG: synchronized(list){ ... }    -> khoa ca cum -> dung 1000
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BaiA1_CompoundOp {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("SAI  (khong khoa ca cum): size = " + chay(false));
        System.out.println("DUNG (khoa ca cum):       size = " + chay(true));
        System.out.println("(dung ra phai = 1000. size > 1000 = co trung)");
    }

    static int chay(boolean khoaCaCum) throws InterruptedException {
        List<Integer> list = Collections.synchronizedList(new ArrayList<>());

        Runnable task = () -> {
            for (int x = 0; x < 1000; x++) {
                if (khoaCaCum) {
                    synchronized (list) {                       // khoa CA CUM check + add
                        if (!list.contains(x)) list.add(x);
                    }
                } else {
                    if (!list.contains(x)) list.add(x);         // SAI: check & add tach roi
                }
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start(); t2.start();
        t1.join();  t2.join();
        return list.size();
    }
}
