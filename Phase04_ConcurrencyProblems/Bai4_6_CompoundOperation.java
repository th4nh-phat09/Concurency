/*
 * Bai 4.6: Compound Operation - Thao tac ghep
 *
 * Cau hoi: Neu tung thao tac rieng le deu atomic,
 *          thi ghep nhieu thao tac lai co con atomic khong?
 *
 * Tra loi: KHONG.
 * Compound Operation = mot logic duoc tao tu nhieu thao tac nho lien tiep.
 * Moi buoc rieng le co the dung, nhung ca quy trinh van co khoang ho.
 * Thread khac chen vao giua cac buoc -> data thay doi -> bug.
 *
 * Vi du: lay phan tu cuoi list
 *   1. int last = list.size() - 1;  // CHECK
 *   2. list.get(last);              // ACT
 *
 * Neu thread khac remove() sau buoc 1 truoc buoc 2,
 * last khong con hop le -> IndexOutOfBoundsException.
 */

import java.util.ArrayList;
import java.util.List;

public class Bai4_6_CompoundOperation {

    static List<Integer> list = new ArrayList<>();

    public static void main(String[] args) throws InterruptedException {
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }

        Runnable reader = () -> {
            for (int i = 0; i < 10000; i++) {
                try {
                    int last = list.size() - 1;  // CHECK
                    Thread.yield();              // tao khoang ho cho thread khac chen vao
                    list.get(last);               // ACT
                } catch (IndexOutOfBoundsException e) {
                    System.out.println("BUG!");
                    System.out.println("CHECK: da tinh last theo size cu");
                    System.out.println("Thread khac da remove() truoc khi get()");
                    System.out.println("=> Compound Operation bi pha vo");
                    return;
                }
            }
        };

        Runnable writer = () -> {
            for (int i = 0; i < 900; i++) {
                if (!list.isEmpty()) {
                    list.remove(list.size() - 1);
                }
                Thread.yield();
            }
        };

        Thread readerThread = new Thread(reader);
        Thread writerThread = new Thread(writer);

        readerThread.start();
        writerThread.start();

        readerThread.join();
        writerThread.join();

        System.out.println();
        System.out.println("===== KET LUAN =====");
        System.out.println("- size() rieng le co the dung");
        System.out.println("- get() rieng le co the dung");
        System.out.println("- Nhung size() + get() la Compound Operation");
        System.out.println("- Giua hai buoc thread khac co the chen vao");
        System.out.println("- Muon an toan phai dong bo ca hai buoc");
    }
}
