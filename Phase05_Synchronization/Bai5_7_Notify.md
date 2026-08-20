# Bài 5.7: notify()

## Nối mạch: từ 5.6 sang đây

Bài 5.6 mới xong 1 vế: thread thiếu điều kiện thì `wait()` — nhả khóa, vào
phòng chờ ngủ. Nhưng nó tự dậy KHÔNG? Không. Ai đó phải **gọi dậy**.

Nếu không có ai gọi → thread ngủ mãi mãi (ngủ đông). Vô dụng.

Vậy phải có vế 2: thread nào vừa **làm cho điều kiện thành đúng** (vd bỏ hàng
vào kho) thì có trách nhiệm gọi thằng đang chờ dậy. Đó chính là `notify()`.

> `wait()` (5.6) và `notify()` (5.7) LUÔN đi thành cặp: 1 thằng ngủ, 1 thằng gọi.

---

## notify() là gì?

`notify()` đánh thức **1 thread bất kỳ** đang nằm trong wait set của **cùng monitor**.

```java
synchronized (lock) {
    lock.notify();
}
```

Nó không đánh thức thread đang wait trên object khác.

---

## Ví dụ đời thường

Phòng chờ khám bệnh.

Y tá gọi **1 người bất kỳ** đang ngồi chờ.

Người đó tỉnh dậy, nhưng chưa vào phòng khám ngay nếu bác sĩ vẫn đang khóa cửa xử lý người trước.

---

## Điểm dễ nhầm

`notify()` **không nhả lock ngay**.

Nó chỉ đánh thức 1 thread.

Thread được đánh thức phải đợi thread hiện tại ra khỏi block `synchronized` thì mới giành lock lại được.

```java
synchronized (lock) {
    lock.notify();
    // van dang giu lock o day
}
// ra day moi nha lock
```

---

## Rủi ro của notify()

`notify()` chọn 1 thread bất kỳ.

Nếu có nhiều loại thread đang chờ nhiều điều kiện khác nhau, nó có thể đánh thức nhầm.

Thread bị đánh thức nhầm check `while`, thấy điều kiện chưa đúng, ngủ lại.
Thread cần được đánh thức thì vẫn ngủ.

Có thể kẹt.

---

## Khi nào dùng notify()?

Dùng khi chắc chắn:

- Chỉ có 1 loại thread đang chờ.
- Chỉ có 1 điều kiện cần chờ.
- Đánh thức ai cũng đúng.

Nếu không chắc, dùng `notifyAll()`.

---

## Chốt

> `notify()` = đánh thức 1 thread bất kỳ trong wait set của cùng monitor.

## Mapping game server

Nếu chỉ có 1 worker thread chờ queue có task, `notify()` đủ.
Nếu nhiều loại worker chờ nhiều điều kiện, `notify()` dễ gọi nhầm. Khi đó ưu tiên `notifyAll()` hoặc dùng `BlockingQueue`.
