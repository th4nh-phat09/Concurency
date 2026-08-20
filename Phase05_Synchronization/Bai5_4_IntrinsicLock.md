# Bài 5.4: Intrinsic Lock

## Intrinsic Lock là gì?

**Intrinsic Lock** = ổ khóa **có sẵn bên trong mỗi object Java**.

`intrinsic` nghĩa là **nội tại / có sẵn**, không cần `new` riêng.

Nó chính là monitor lock của bài 5.3, chỉ khác tên gọi.

---

## Vì sao có tên này?

Java có 2 nhóm lock lớn:

| Nhóm | Ví dụ | Tạo thế nào |
|---|---|---|
| Intrinsic lock | `synchronized (obj)` | Có sẵn trong object |
| Explicit lock | `new ReentrantLock()` | Tự tạo object lock riêng |

Phase 5 học **intrinsic lock** qua `synchronized`.
Phase 6 học **explicit lock** qua `ReentrantLock`, `ReadWriteLock`, `StampedLock`.

---

## Ví dụ đời thường

Mỗi căn nhà xây sẵn đã có cửa và ổ khóa.
Bạn không cần mua thêm ổ khóa ngoài.

Đó là **intrinsic lock**.

Còn `ReentrantLock` giống mua thêm ổ khóa rời, tự quản lý `lock()` / `unlock()`.

---

## Trong Java

```java
Object obj = new Object();

synchronized (obj) {
    // dang giu intrinsic lock cua obj
}
```

Thread không tạo lock mới.
Thread chỉ **mượn ổ khóa có sẵn** của `obj`.

---

## Chốt

3 tên cùng 1 cơ chế:

| Tên | Nhấn mạnh |
|---|---|
| Object Monitor | Gắn với object |
| Monitor Lock | Nó là ổ khóa |
| Intrinsic Lock | Nó có sẵn, không cần tạo |

> `synchronized` = dùng intrinsic lock có sẵn trong object.

## Mapping game server

`synchronized (room)` không tạo lock mới.
Nó dùng intrinsic lock có sẵn trong object `room`.

Nếu muốn linh hoạt hơn như `tryLock()`, timeout, nhiều condition → qua Phase 6 dùng explicit lock.
