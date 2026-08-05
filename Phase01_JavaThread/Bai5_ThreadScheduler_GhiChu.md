# Thread Scheduler trong Java

## Thread Scheduler là gì?

**Thread Scheduler** là cơ chế quyết định **thread nào sẽ được CPU thực thi tại một thời điểm**.

Điều quan trọng cần nhớ:

> **Java/JVM không trực tiếp quyết định thread nào chạy trước.**
>
> JVM chỉ tạo thread và giao cho **Operating System (OS Scheduler)** quản lý.

---

# Vai trò của Thread Scheduler

Giả sử máy tính có:

```text
CPU: 2 Core

Thread A
Thread B
Thread C
```

CPU chỉ có thể chạy tối đa **2 thread cùng lúc**.

Scheduler sẽ quyết định:

```text
Lượt 1

CPU 1 → Thread A

CPU 2 → Thread B
```

Một lúc sau:

```text
CPU 1 → Thread C

CPU 2 → Thread B
```

Sau đó:

```text
CPU 1 → Thread A

CPU 2 → Thread C
```

Thread nào được chạy tiếp hoàn toàn do Scheduler quyết định.

---

# Scheduler có chọn ngẫu nhiên không?

**Không.**

Scheduler sử dụng các thuật toán của hệ điều hành để lựa chọn thread.

Một số yếu tố ảnh hưởng:

* Thread Priority
* CPU đang rảnh hay bận
* Thread đang `sleep()`
* Thread đang chờ lock (`BLOCKED`)
* Thread vừa được đánh thức (`WAITING`)
* Chính sách Scheduling của hệ điều hành (Windows, Linux, macOS...)

Vì vậy:

> Scheduler **không chọn ngẫu nhiên**, nhưng kết quả thường **không thể dự đoán trước**.

---

# Ví dụ

```java
Thread A = new Thread(() -> System.out.println("A"));
Thread B = new Thread(() -> System.out.println("B"));
Thread C = new Thread(() -> System.out.println("C"));

A.start();
B.start();
C.start();
```

Nhiều người nghĩ output sẽ luôn là:

```text
A
B
C
```

Thực tế có thể là:

```text
A
C
B
```

hoặc

```text
C
A
B
```

hoặc

```text
B
C
A
```

Tất cả đều đúng.

---

# Vì sao lại như vậy?

Khi gọi:

```java
A.start();
```

Điều này **không có nghĩa Thread A chạy ngay lập tức**.

Nó chỉ có nghĩa:

> Tạo Thread A và đưa vào hàng đợi sẵn sàng thực thi (**RUNNABLE**).

Ví dụ:

```text
Main Thread

↓

A.start()

↓

Thread A → RUNNABLE

↓

Main Thread tiếp tục chạy

↓

B.start()

↓

Thread B → RUNNABLE

↓

C.start()

↓

Thread C → RUNNABLE
```

Lúc này Scheduler mới quyết định:

```text
Thread nào được CPU chạy trước?
```

---

# start() không đồng nghĩa với chạy ngay

Sai cách hiểu:

```text
start()

↓

run() chạy ngay
```

Đúng phải là:

```text
start()

↓

Thread chuyển sang RUNNABLE

↓

Scheduler chọn

↓

CPU thực thi run()
```

Đây là lý do vì sao thứ tự thực thi không được đảm bảo.

---

# Time Slice (Time Quantum)

Giả sử CPU chỉ có **1 Core**.

Có ba thread:

```text
Thread A

Thread B

Thread C
```

Scheduler sẽ chia thời gian:

```text
0 - 5 ms

CPU chạy Thread A

↓

5 - 10 ms

CPU chạy Thread B

↓

10 - 15 ms

CPU chạy Thread C

↓

15 - 20 ms

Quay lại Thread A
```

Mỗi khoảng thời gian CPU cấp cho một thread được gọi là:

> **Time Slice** (hoặc **Time Quantum**)

Sau khi hết Time Slice, Scheduler có thể:

* Cho thread hiện tại chạy tiếp.
* Hoặc chuyển sang thread khác.

---

# Context Switch

**Context Switch** là quá trình CPU chuyển từ việc thực thi thread này sang thread khác.

Ví dụ:

```text
CPU

↓

Thread A

↓

Thread B

↓

Thread C

↓

Thread A
```

Mỗi lần chuyển như vậy gọi là một **Context Switch**.

Khi Context Switch xảy ra, hệ điều hành phải:

1. Lưu trạng thái của thread hiện tại.
2. Chọn thread tiếp theo.
3. Khôi phục trạng thái của thread mới.
4. Tiếp tục thực thi.

Việc này có chi phí, vì vậy tạo quá nhiều thread sẽ làm chương trình chậm hơn do Context Switch diễn ra liên tục.

---

# Thread Priority

Java cho phép đặt độ ưu tiên của thread.

```java
thread.setPriority(Thread.MAX_PRIORITY);
```

Các mức:

```text
MIN_PRIORITY = 1

NORM_PRIORITY = 5

MAX_PRIORITY = 10
```

Tuy nhiên:

> Thread Priority **chỉ là gợi ý** cho Scheduler.

Hệ điều hành có thể bỏ qua hoàn toàn.

Không nên viết chương trình phụ thuộc vào Priority.

---

# yield()

```java
Thread.yield();
```

Ý nghĩa:

> Thread hiện tại chủ động nhường CPU cho Scheduler.

Scheduler có thể:

* Chuyển sang thread khác.
* Hoặc vẫn tiếp tục chạy chính thread đó.

Do đó:

`yield()` **không đảm bảo** thread khác sẽ được chạy.

---

# sleep()

```java
Thread.sleep(3000);
```

Khi gọi `sleep()`:

* Thread chuyển sang **TIMED_WAITING**.
* Không sử dụng CPU trong thời gian ngủ.
* Sau khi hết thời gian sẽ quay lại **RUNNABLE**.
* Scheduler sẽ quyết định khi nào thread được chạy tiếp.

Lưu ý:

> `sleep()` **không giải phóng lock** nếu thread đang ở trong `synchronized`.

---

# Tại sao output mỗi lần chạy có thể khác nhau?

Ví dụ:

```java
A.start();
B.start();
C.start();
```

Có thể nhận được:

Lần 1

```text
A
B
C
```

Lần 2

```text
C
A
B
```

Lần 3

```text
B
C
A
```

Nguyên nhân:

* Scheduler quyết định.
* CPU đang bận hay rảnh.
* Số lượng CPU Core.
* Hệ điều hành.
* Các thread khác của hệ thống.

Vì vậy:

> **Thứ tự thực thi của các thread không được đảm bảo.**

---

# Tóm tắt

| Khái niệm        | Ý nghĩa                                                      |
| ---------------- | ------------------------------------------------------------ |
| Thread Scheduler | Cơ chế chọn thread nào được CPU thực thi                     |
| Time Slice       | Khoảng thời gian CPU cấp cho một thread                      |
| Context Switch   | CPU chuyển từ thread này sang thread khác                    |
| Thread Priority  | Mức ưu tiên của thread (chỉ mang tính gợi ý)                 |
| yield()          | Chủ động nhường CPU, nhưng không đảm bảo thread khác sẽ chạy |
| sleep()          | Tạm dừng thread trong một khoảng thời gian                   |

---

# Kết luận

* JVM chỉ tạo và quản lý thread ở mức Java.
* Hệ điều hành mới là thành phần quyết định thread nào được CPU thực thi.
* `start()` chỉ đưa thread vào trạng thái **RUNNABLE**, không có nghĩa là chạy ngay.
* Scheduler không chọn ngẫu nhiên, nhưng thứ tự thực thi **không thể dự đoán trước**.
* Không bao giờ nên viết chương trình phụ thuộc vào thứ tự chạy của các thread nếu không sử dụng các cơ chế đồng bộ như `join()`, `synchronized`, `Lock`, `Semaphore`,...
