# Bài 5.8: notifyAll()

## Nối mạch: vì sao cần thêm notifyAll() khi đã có notify()?

Bài 5.7 dùng `notify()` — gọi **1 thread bất kỳ** trong phòng chờ dậy.

Ổn khi mọi thread chờ **cùng 1 điều kiện**. Nhưng khi phòng chờ có nhiều loại
thread chờ nhiều điều kiện KHÁC nhau, `notify()` có thể gọi trúng thằng chưa
đủ điều kiện → nó dậy, thấy chưa tới lượt, ngủ lại. Thằng ĐÚNG vẫn ngủ. Kẹt.

`notifyAll()` sinh ra để chữa đúng chỗ đó: gọi **hết cả phòng** dậy, ai đúng
điều kiện thì chạy, ai chưa thì ngủ tiếp. An toàn hơn, đổi lại tốn CPU hơn.

> 5.7 `notify` = gọi 1 người. 5.8 `notifyAll` = gọi cả phòng. Cùng là "gọi dậy",
> khác ở phạm vi.

---

## notifyAll() là gì?

`notifyAll()` đánh thức **tất cả thread** đang nằm trong wait set của **cùng monitor**.

```java
synchronized (lock) {
    lock.notifyAll();
}
```

Sau đó mỗi thread tự giành lock lại, rồi check điều kiện trong `while`.

---

## Ví dụ đời thường

Phòng chờ có nhiều người.

Y tá không biết gọi ai đúng, nên gọi lớn:

> Ai đủ điều kiện thì vào.

Tất cả tỉnh dậy. Ai đúng điều kiện thì vào. Ai chưa đúng thì ngồi chờ tiếp.

---

## Vì sao notifyAll() an toàn hơn notify()?

`notify()` chỉ gọi 1 thread bất kỳ.

Nếu gọi nhầm thread đang chờ điều kiện khác, nó tỉnh dậy rồi ngủ lại. Thread cần chạy vẫn ngủ. Có thể kẹt.

`notifyAll()` gọi hết, nên thread đúng điều kiện có cơ hội chạy.

---

## Trade-off

| API | Ưu | Nhược |
|---|---|---|
| `notify()` | Ít đánh thức, rẻ hơn | Dễ gọi nhầm, dễ kẹt nếu nhiều điều kiện |
| `notifyAll()` | An toàn hơn | Đánh thức nhiều thread, tốn CPU hơn |

Quy tắc thực dụng:

> Mặc định dùng `notifyAll()` nếu chưa chắc `notify()` đủ đúng.

---

## Luôn đi với while

Sau `notifyAll()`, nhiều thread cùng tỉnh nhưng tài nguyên có thể không đủ cho tất cả.

Ví dụ 3 consumer tỉnh, nhưng chỉ có 2 món hàng.

Consumer thứ 3 phải check lại trong `while`, thấy hết hàng thì ngủ tiếp hoặc dừng.

---

## Chốt

> `notifyAll()` = đánh thức tất cả thread trong wait set. An toàn hơn `notify()`, nhưng tốn hơn.

## Mapping game server

Nếu nhiều worker chờ nhiều loại trạng thái phòng game, `notifyAll()` tránh gọi nhầm worker.

Nhưng production thường dùng abstraction cao hơn: `BlockingQueue`, `Condition`, `CountDownLatch` — dễ đọc và ít bug hơn wait/notify tay.
