# Bài 5.6: wait()

## Nối mạch: ta đang ở đâu?

Nhớ lại bài 5.2: **monitor có 2 phần** — ổ khóa + phòng chờ (wait set).

Từ 5.1 → 5.5 (synchronized, monitor lock, reentrancy) ta mới xài **1 nửa**:
cái **ổ khóa**. Nó trả lời câu: "1 thời điểm chỉ 1 thread được vào critical section".

Nhưng ổ khóa KHÔNG giải được 1 tình huống: thread vào được rồi, nhưng
**điều kiện chưa tới** (chưa có hàng, chưa đủ người). Nó không làm gì được,
mà cứ giữ khóa đứng đó thì chặn luôn thread khác — thread mà lẽ ra sẽ tạo ra
điều kiện đó. Kẹt.

Đây là lúc mở **nửa còn lại của monitor: phòng chờ**. 3 bài 5.6/5.7/5.8 chính là
bộ đôi "vào phòng chờ ngủ" (`wait`) và "gọi dậy" (`notify`/`notifyAll`).

```
Monitor
├── ổ khóa        <- 5.1-5.5 (xong)
└── phòng chờ     <- 5.6 wait / 5.7 notify / 5.8 notifyAll  (ĐANG Ở ĐÂY)
```

---

## Vấn đề cần giải

Thread muốn **đợi 1 điều kiện**.

Ví dụ:

- Chưa có hàng thì consumer phải đợi.
- Chưa đủ người thì phòng game phải đợi.
- Chưa có task thì worker phải đợi.

Cách ngu:

```java
while (!coHang) {
}
```

Đây là **busy-wait**: thread không làm gì nhưng vẫn quay vòng liên tục, đốt CPU.

---

## wait() làm gì?

`wait()` làm 2 việc cùng lúc:

1. **Nhả monitor lock** đang giữ.
2. **Ngủ** trong wait set của monitor đó.

> `wait()` không chỉ ngủ. Nó ngủ và nhả khóa.

Đây là điểm khác `Thread.sleep()`:

| API | Có nhả lock không? |
|---|---|
| `Thread.sleep()` | Không |
| `lock.wait()` | Có |

---

## Vì sao wait() phải nhả lock?

Nếu consumer giữ lock rồi ngủ luôn, producer không bao giờ vào được để thêm hàng.

Vậy producer không thêm hàng được.
Consumer cũng không tỉnh.

Kẹt.

Nên `wait()` bắt buộc nhả lock trước khi ngủ.

---

## Luật bắt buộc

```java
synchronized (lock) {
    while (!coHang) {
        lock.wait();
    }
}
```

Luôn nhớ:

1. Gọi `wait()` trong `synchronized(lock)`.
2. Luôn dùng `while`, không dùng `if`.
3. Khi tỉnh dậy, phải check lại điều kiện.

---

## Vì sao dùng while?

Vì tỉnh dậy chưa chắc điều kiện đã đúng:

- Thread khác có thể cướp hàng trước.
- JVM cho phép **spurious wakeup** — tự tỉnh dù không ai gọi notify.

`while` giúp check lại. Sai thì ngủ tiếp.

---

## Chốt

> `wait()` = nhả lock + ngủ trong wait set của monitor.

## Mapping game server

Worker thread xử lý queue: nếu queue rỗng thì ngủ. Khi request thread bỏ task vào queue, nó đánh thức worker.

Thực tế production ít viết `wait()` tay. Phase 12 học `BlockingQueue`, nó bọc sẵn cơ chế này.
