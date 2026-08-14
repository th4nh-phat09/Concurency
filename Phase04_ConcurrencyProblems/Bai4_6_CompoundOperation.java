/*
 * Bai 4.6: Compound Operation (Thao tác ghép)
 *
 * Câu hỏi:
 * "Nếu từng thao tác riêng lẻ đều an toàn (atomic),
 * thì ghép nhiều thao tác lại có còn an toàn không?"
 *
 * ---------------------------------------------------------
 * Compound Operation là gì?
 *
 * Compound Operation là một logic được tạo thành từ
 * nhiều thao tác nhỏ liên tiếp.
 *
 * Ví dụ:
 *
 *     "Lấy phần tử cuối của List"
 *
 * JVM không có lệnh:
 *
 *     list.getLast();
 *
 * nên ta phải ghép:
 *
 *     Bước 1: size()
 *     Bước 2: get(index)
 *
 * Đây gọi là Compound Operation.
 *
 * ---------------------------------------------------------
 * Vấn đề
 *
 * Mỗi bước riêng lẻ có thể đều đúng.
 *
 * Nhưng TOÀN BỘ logic lại KHÔNG atomic.
 *
 * Vì sau khi thực hiện bước 1,
 * thread khác hoàn toàn có thể chen vào
 * và làm thay đổi dữ liệu trước khi bước 2 chạy.
 *
 * ---------------------------------------------------------
 * Đây cũng chính là một dạng Check-Then-Act
 *
 * CHECK:
 *
 *     int last = list.size() - 1;
 *
 * ACT:
 *
 *     list.get(last);
 *
 * Nếu giữa CHECK và ACT
 * thread khác remove() phần tử cuối
 * thì chỉ số "last" không còn đúng nữa.
 *
 * => IndexOutOfBoundsException.
 *
 * ---------------------------------------------------------
 * Bài học
 *
 * "Atomic từng bước"
 * KHÔNG có nghĩa là
 * "Atomic cả quy trình."
 *
 * Muốn cả quy trình an toàn,
 * phải đồng bộ (synchronized/Lock)
 * toàn bộ Compound Operation.
 */

import java.util.ArrayList;
import java.util.List;

public class Bai4_6_CompoundOperation {

    static List<Integer> list = new ArrayList<>();

    public static void main(String[] args) throws InterruptedException {

        // Tạo list gồm 1000 phần tử
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }

        // Thread đọc:
        // Muốn lấy phần tử cuối.
        Runnable reader = () -> {

            for (int i = 0; i < 10000; i++) {

                try {

                    // ===== CHECK =====
                    // Lấy vị trí phần tử cuối.
                    int last = list.size() - 1;

                    // Giả lập khoảng hở để thread khác chen vào.
                    Thread.yield();

                    // ===== ACT =====
                    // Lấy phần tử cuối theo chỉ số vừa tính.
                    list.get(last);

                } catch (IndexOutOfBoundsException e) {

                    System.out.println("BUG!");

                    System.out.println("CHECK: size() tính ra last = ...");

                    System.out.println("Thread khác đã remove() trước khi get().");

                    System.out.println("=> last không còn hợp lệ.");

                    System.out.println("=> Compound Operation bị phá vỡ.");

                    return;
                }
            }
        };

        // Thread ghi:
        // Liên tục xóa phần tử cuối.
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
        System.out.println("===== KẾT LUẬN =====");
        System.out.println("- size() riêng lẻ có thể an toàn.");
        System.out.println("- get() riêng lẻ có thể an toàn.");
        System.out.println("- Nhưng size() + get() là Compound Operation.");
        System.out.println("- Giữa hai bước thread khác có thể chen vào.");
        System.out.println("- Đây là một ví dụ điển hình của Check-Then-Act.");
        System.out.println("- Muốn an toàn phải đồng bộ cả hai bước.");
    }
}
