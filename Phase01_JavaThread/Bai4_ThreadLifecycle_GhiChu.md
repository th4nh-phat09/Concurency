# Thread Life Cycle trong Java

## Thread Life Cycle là gì?

**Thread Life Cycle** là vòng đời của một thread, mô tả các trạng thái mà thread sẽ trải qua từ khi được tạo đến khi kết thúc.

Một thread trong Java sẽ đi qua các trạng thái sau:

```text
        new Thread()
             │
             ▼
           NEW
             │
         start()
             │
             ▼
        RUNNABLE
             │
   ┌─────────┼─────────┐
   │         │         │
   ▼         ▼         ▼
BLOCKED   WAITING   TIMED_WAITING
   │         │         │
   └─────────┴─────────┘
             │
             ▼
        RUNNABLE
             │
      run() kết thúc
             │
             ▼
       TERMINATED
```

---

# 1. NEW

Thread đã được tạo nhưng **chưa được khởi động**.

### Ví dụ

```java
Thread t = new Thread(() -> {
    System.out.println("Hello");
});
```

Trạng thái:

```text
NEW
```

### Đặc điểm

* Đã có object `Thread` trong bộ nhớ.
* Chưa được JVM Scheduler đưa vào hàng đợi thực thi.
* Chưa chạy bất kỳ dòng code nào trong `run()`.

---

# 2. RUNNABLE

Khi gọi:

```java
t.start();
```

Thread chuyển sang:

```text
RUNNABLE
```

### Lưu ý quan trọng

Nhiều người nghĩ RUNNABLE nghĩa là **đang chạy**, nhưng thực tế **không phải**.

RUNNABLE bao gồm cả:

* Đang chờ CPU (Ready)
* Đang thực sự sử dụng CPU (Running)

Java gộp hai trạng thái này thành một.

Ví dụ:

```text
CPU có 4 core

100 Thread đều RUNNABLE

CPU chỉ chạy được 4 Thread

96 Thread còn lại vẫn là RUNNABLE
```

JVM Scheduler sẽ quyết định thread nào được CPU thực thi.

---

# 3. BLOCKED

Thread bị chặn vì **đang chờ lấy lock của `synchronized`**.

Ví dụ:

```java
Object lock = new Object();

Thread A = new Thread(() -> {
    synchronized (lock) {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
        }
    }
});

Thread B = new Thread(() -> {
    synchronized (lock) {
        System.out.println("Thread B");
    }
});
```

Trong 5 giây đầu:

```text
Thread A : RUNNABLE (đang giữ lock)

Thread B : BLOCKED (đợi lock)
```

### Khi nào chuyển sang BLOCKED?

* Muốn vào một `synchronized`.
* Lock đang bị thread khác giữ.

Khi lock được giải phóng:

```text
BLOCKED
      ↓
RUNNABLE
```

---

# 4. WAITING

Thread tạm dừng **vô thời hạn**, chỉ tiếp tục khi có thread khác đánh thức.

Một số API đưa thread vào WAITING:

```java
object.wait();

thread.join();

LockSupport.park();
```

Ví dụ:

```java
Thread worker = new Thread(() -> {
    System.out.println("Done");
});

worker.start();

worker.join();
```

Thread gọi `join()` sẽ chuyển sang:

```text
WAITING
```

cho đến khi `worker` chạy xong.

---

# 5. TIMED_WAITING

Giống WAITING nhưng **có thời gian chờ**.

Một số API:

```java
Thread.sleep(3000);

object.wait(3000);

thread.join(3000);
```

Ví dụ:

```java
Thread.sleep(3000);
```

Trong 3 giây:

```text
TIMED_WAITING
```

Hết thời gian:

```text
TIMED_WAITING
        ↓
RUNNABLE
```

---

# 6. TERMINATED

Thread kết thúc sau khi phương thức `run()` thực thi xong.

Ví dụ:

```java
Thread t = new Thread(() -> {
    System.out.println("Done");
});

t.start();
```

Sau khi `run()` kết thúc:

```text
TERMINATED
```

Một thread **không thể gọi `start()` lần thứ hai**.

Ví dụ:

```java
t.start();
t.start();
```

Kết quả:

```text
IllegalThreadStateException
```

---

# Ví dụ hoàn chỉnh

```java
Thread t = new Thread(() -> {
    try {
        Thread.sleep(3000);
    } catch (InterruptedException e) {
    }
});

System.out.println(t.getState()); // NEW

t.start();

System.out.println(t.getState()); // RUNNABLE

Thread.sleep(100);

System.out.println(t.getState()); // TIMED_WAITING

Thread.sleep(4000);

System.out.println(t.getState()); // TERMINATED
```

---

# Chuyển trạng thái

```text
NEW
 │
 │ start()
 ▼
RUNNABLE
 │
 ├──────────────► BLOCKED
 │                 │
 │                 ▼
 │             RUNNABLE
 │
 ├──────────────► WAITING
 │                 │
 │                 ▼
 │             RUNNABLE
 │
 ├──────────────► TIMED_WAITING
 │                 │
 │                 ▼
 │             RUNNABLE
 │
 ▼
TERMINATED
```

---

# Bảng tóm tắt

| Trạng thái    | Ý nghĩa                                       |
| ------------- | --------------------------------------------- |
| NEW           | Thread vừa được tạo, chưa gọi `start()`       |
| RUNNABLE      | Đã sẵn sàng chạy hoặc đang chạy               |
| BLOCKED       | Đang chờ lấy lock của `synchronized`          |
| WAITING       | Đợi vô thời hạn đến khi thread khác đánh thức |
| TIMED_WAITING | Đợi trong một khoảng thời gian xác định       |
| TERMINATED    | Thread đã thực thi xong và kết thúc           |

---

# `sleep()` vs `wait()`

Đây là điểm rất dễ nhầm khi học multithreading.

| `Thread.sleep()`                 | `Object.wait()`                              |
| -------------------------------- | -------------------------------------------- |
| Không giải phóng lock            | Giải phóng lock                              |
| Chờ theo thời gian               | Chờ đến khi được `notify()` hoặc hết timeout |
| Thuộc lớp `Thread`               | Thuộc lớp `Object`                           |
| Không cần ở trong `synchronized` | Bắt buộc phải gọi trong `synchronized`       |

Ví dụ:

```java
synchronized (lock) {
    Thread.sleep(5000);
}
```

Trong 5 giây này:

* Thread vẫn giữ lock.
* Thread khác không thể vào `synchronized(lock)`.

Trong khi:

```java
synchronized (lock) {
    lock.wait();
}
```

Ngay khi gọi `wait()`:

* Thread nhả lock.
* Thread khác có thể lấy lock và tiếp tục thực thi.

Đây là sự khác biệt quan trọng giữa `sleep()` và `wait()` khi lập trình đa luồng.

---

# Kết luận

* Một thread trong Java luôn bắt đầu từ **NEW** và kết thúc ở **TERMINATED**.
* **RUNNABLE** bao gồm cả trạng thái đang chờ CPU và đang thực thi.
* **BLOCKED** xảy ra khi chờ lock của `synchronized`.
* **WAITING** là chờ vô thời hạn.
* **TIMED_WAITING** là chờ có giới hạn thời gian.
* Hiểu rõ vòng đời của thread là nền tảng để học các chủ đề tiếp theo như `synchronized`, `Lock`, `ExecutorService`, Thread Pool, Race Condition và Deadlock.
