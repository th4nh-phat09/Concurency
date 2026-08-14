/*
 * Bai 4.4: Check-Then-Act - Kiem tra roi moi lam
 *
 * Cau hoi: Vi sao "if chua co thi tao" lai tao 2 lan?
 *
 * Check-Then-Act = KIEM TRA 1 dieu kien (check) roi HANH DONG (act) dua tren no.
 *   Bug: giua luc check va act, thread khac chen vao lam dieu kien khong con dung.
 *
 * Vi du kinh dien: lazy init (chi tao 1 lan).
 *   if (instance == null)   // CHECK
 *       instance = new ...  // ACT
 *   2 thread cung thay null -> ca 2 cung tao -> tao 2 object (sai: dang le 1).
 */
import java.util.HashMap;
import java.util.Map;

public class Bai4_4_CheckThenAct {

    static Map<String, Integer> map = new HashMap<>();
    static int soLanTao = 0;

    public static void main(String[] args) throws InterruptedException {
        // "Neu chua co key thi tao" - 2 thread cung chay
        Runnable task = () -> {
            for (int i = 0; i < 100000; i++) {
                String key = "k" + i;
                if (!map.containsKey(key)) {   // CHECK: chua co
                    map.put(key, 1);           // ACT: tao
                    soLanTao++;                // dem so lan tao that
                }
            }
        };

        Thread a = new Thread(task);
        Thread b = new Thread(task);
        a.start(); b.start();
        a.join(); b.join();

        System.out.println("So key that su = 100000");
        System.out.println("So lan goi put = " + soLanTao + " (dung phai 100000)");
        System.out.println("put > 100000 -> 2 thread cung qua CHECK cung ACT -> tao trung");
    }
}
