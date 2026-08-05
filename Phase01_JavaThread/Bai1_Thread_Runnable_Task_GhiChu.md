# Bài 1 — Thread, Runnable, Task

## Roadmap

Thuộc [A.RoadMap.md](../A.RoadMap.md):

- 1.1 Thread
- 1.2 Runnable
- 1.4 Task

Câu hỏi chính Phase 1:

```text
Java tạo Thread như thế nào?
```

Bài này chưa học sâu:

- `Callable` — để bài sau.
- `start()` vs `run()` — để bài riêng.
- Thread Lifecycle — để bài riêng.
- Thread Scheduler — để bài riêng.
- `join()` chi tiết — thuộc Phase 2, bài này chỉ dùng để main chờ demo xong.

---

## 1. Ví dụ đời thường

Tưởng tượng quán phở.

```text
Thread   = nhân viên
Runnable = tờ giấy ghi việc cần làm
Task     = tên chung của công việc
CPU core = cái bếp thật sự xử lý việc
```

Có việc “nấu phở”, nhưng nếu không có nhân viên làm thì việc đó không tự chạy.

Trong Java cũng vậy:

```text
Runnable task = công việc
Thread worker = người chạy công việc
```

---

## 2. Thread là gì?

**Thread** là luồng thực thi bên trong process.

Khi chạy chương trình Java, luôn có sẵn ít nhất 1 thread:

```text
main
```

Code trong `public static void main` chạy trên main thread.

Xem thread hiện tại:

```java
Thread.currentThread().getName()
```

---

## 3. Task là gì?

**Task** là công việc cần chạy.

Ví dụ trong game server:

- xử lý request bắn đạn
- update vị trí cá
- lưu log
- gửi reward về client

Task chưa nói chạy ở đâu. Nó chỉ là “việc”.

---

## 4. Runnable là gì?

`Runnable` là task **không trả kết quả**.

Interface gốc:

```java
public interface Runnable {
    void run();
}
```

Ví dụ:

```java
Runnable task = () -> {
    System.out.println("Dang lam viec");
};
```

Dòng trên mới tạo việc. Chưa có thread mới.

---

## 5. Thread chạy Runnable thế nào?

```java
Runnable task = () -> {
    System.out.println(Thread.currentThread().getName());
};

Thread worker = new Thread(task, "Worker-1");
worker.start();
```

Trace:

```text
1. main tạo Runnable task
2. main tạo Thread object
3. main gọi start()
4. JVM tạo native thread mới
5. OS Scheduler chọn lúc chạy
6. thread mới chạy method run() của Runnable
```

Điểm quan trọng:

```text
new Thread(...) chưa chạy task
start() mới bắt đầu xin chạy task
```

---

## 6. So với Node.js

Node.js thường:

```text
1 main event loop
callback chạy luân phiên trên main JS thread
```

Java server:

```text
nhiều thread thật
nhiều task có thể chạy song song thật
```

Vì vậy Java dễ gặp bug khi nhiều thread cùng sửa chung data. Nhưng bug đó học sau ở Phase 3/4.

---

## 7. Mapping với game server

Trong game server Java:

```text
RequestHandler thread nhận request từ client
GameLoop thread update room/cá/đạn
Scheduler thread chạy job theo thời gian
DB worker thread lưu dữ liệu
```

Các việc như “xử lý bắn”, “tick room”, “save user” là task.

Thread là nơi task chạy.

---

## 8. Sai lầm phổ biến

### Sai lầm 1: Tưởng tạo Runnable là task chạy ngay

Sai:

```java
Runnable task = () -> System.out.println("Hello");
```

Dòng này chưa in gì cả.

Cần:

```java
new Thread(task).start();
```

### Sai lầm 2: Tưởng `new Thread(...)` là thread đã chạy

Sai.

```java
Thread t = new Thread(task);
```

Lúc này state là:

```text
NEW
```

Chưa chạy.

### Sai lầm 3: Tưởng output đa thread luôn đúng thứ tự code

Sai.

```java
A.start();
B.start();
```

Không đảm bảo A in trước B.

OS Scheduler quyết định.

---

## 9. Trade-off

| Cách | Ưu | Nhược |
|---|---|---|
| `Thread` trực tiếp | Dễ thấy thread thật, hợp học nền | Production ít tự tạo nhiều thread thủ công |
| `Runnable` | Đơn giản, hợp task không cần return | Không trả kết quả |
| Lambda Runnable | Ngắn, giống JS arrow function | Task dài thì khó đọc |

---

## 10. Chạy bài

```bash
java Phase01_JavaThread/Bai1_Thread_Runnable_Task.java
```

Không dùng `javac` nếu không cần, để tránh `.class` cũ gây lú.

---

## 11. Cần nhớ

```text
Task = công việc
Runnable = task không trả kết quả
Thread = luồng chạy task
main = thread có sẵn
new Thread(...) = tạo thread object
start() = xin JVM/OS cho thread mới chạy
output đa thread không cố định
```

---

## 12. Tự nghịch

1. Đổi tên `NhanVien-A` thành `GameLoop-Thread`.
2. Đổi tên `NhanVien-B` thành `RequestHandler-Thread`.
3. Chạy 3 lần, xem thứ tự output có đổi không.
4. Xóa 2 dòng `join()`, xem main in tổng kết lúc nào.
