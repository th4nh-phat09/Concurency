# Bài 5.6: wait() / notify() / notifyAll()

## Vấn đề cần giải

Thread muốn **đợi 1 điều kiện** ("có hàng thì lấy", "đủ người thì bắt đầu").
Cách ngu: `while(!coHang) {}` — quay vòng liên tục, **đốt CPU vô ích** (busy-wait).
Cách đúng: **ngủ đi**, khi nào có việc thì được **đánh thức**. Đó là `wait/notify`.

---

## 3 method — đều thuộc MỌI object (gắn với monitor)

| Method | Làm gì |
|--------|--------|
| `wait()` | Thread **nhả lock** và **ngủ** trong "phòng chờ" (wait set) của monitor |
| `notify()` | Đánh thức **1** thread bất kỳ đang ngủ trong phòng chờ đó |
| `notifyAll()` | Đánh thức **tất cả** thread trong phòng chờ |

Nhớ ở 5.2: monitor = **ổ khóa + phòng chờ**. `wait/notify` chính là dùng cái phòng chờ đó.

---

## 3 luật BẮT BUỘC (sai là bug/exception)

1. **Phải đang giữ monitor** mới gọi được → luôn gọi trong `synchronized(lock)`.
   Gọi ngoài → `IllegalMonitorStateException`.
2. **`wait()` nhả lock** khi ngủ (khác `sleep()` — sleep ôm khư khư lock).
   Nhờ vậy thread khác mới vào được để `notify()`.
3. **Luôn `wait()` trong `while(điều kiện)`**, KHÔNG dùng `if`:
   - Bị đánh thức chưa chắc điều kiện đã đúng (thread khác cướp trước).
   - Có **spurious wakeup** — tự dưng tỉnh dù không ai notify. `while` check lại cho chắc.

---

## Ví dụ đời thường

Phòng khám: bệnh nhân (consumer) **ngồi ghế chờ** (wait) — nhường quầy (nhả lock)
cho người khác. Y tá gọi tên (notify) → tỉnh dậy vào khám.
- `notify()` = gọi 1 người. `notifyAll()` = gọi hết cả phòng chờ (ai nhanh chân vào trước).

---

## notify() vs notifyAll() — chọn cái nào?

- `notify()` rẻ hơn nhưng rủi ro: đánh thức nhầm thread chờ điều kiện khác → nó check `while`
  thấy chưa đúng, ngủ lại → người cần thức thì không được gọi → **kẹt**.
- `notifyAll()` an toàn hơn: đánh thức hết, ai đúng điều kiện thì chạy, ai sai ngủ tiếp.
- **Mặc định dùng `notifyAll()`** trừ khi chắc chắn chỉ 1 loại thread chờ 1 điều kiện.

---

## Chốt

> `wait/notify` = cơ chế **ngủ/đánh thức** qua phòng chờ của monitor.
> Luôn: trong `synchronized`, `wait()` trong `while`, ưu tiên `notifyAll()`.

## Mapping game server

Hàng đợi công việc (BlockingQueue) bên trong chính là wait/notify: thread xử lý
`wait()` khi hàng rỗng, thread nhận request `put` vào rồi `notify` đánh thức.
Phase 12 sẽ học `BlockingQueue` gói sẵn cơ chế này — khỏi tự viết wait/notify tay.
