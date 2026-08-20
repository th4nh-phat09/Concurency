# Bài 6.1: Lock Interface

## Nối mạch: từ Phase 5 sang đây

Phase 5 học `synchronized` = **intrinsic lock** — ổ khóa CÓ SẴN trong mọi object,
JVM **tự nhả** khi ra khỏi block. Tiện, nhưng **cứng**: không thử khóa được,
không hẹn giờ được, không hủy khi đang chờ được.

Phase 6 mở ra **explicit lock** — ổ khóa ta **tự cầm, tự bấm bằng tay**. Bài đầu
tiên (6.1) học cái cơ bản nhất: `lock()` / `unlock()` thay cho `synchronized`,
vẫn fix được race y hệt. Siêu năng lực để dành 6.2.

---

## Ví dụ đời thường

- `synchronized` = **cửa tự động** ở siêu thị: bước vào là đóng khóa sau lưng,
  bước ra là tự mở. Không có nút bấm, không tùy chỉnh.
- `ReentrantLock` = **khóa tay có bảng điều khiển**: bạn tự bấm nút KHÓA, tự bấm
  nút MỞ. Có thêm nút "thử khóa", "hẹn giờ chờ", "hủy". Linh hoạt — nhưng **quên
  bấm MỞ thì kẹt cả nhà**.

---

## Lock là INTERFACE, ReentrantLock là bản cài

Giống hệt `List` / `ArrayList`:

```java
List<T> list = new ArrayList<>();          // interface = ArrayList
Lock    lock = new ReentrantLock();         // interface = ReentrantLock
```

- **`Lock`** = hợp đồng, định nghĩa các nút: `lock()`, `unlock()`, `tryLock()`,
  `lockInterruptibly()`.
- **`ReentrantLock`** = bản cài phổ biến nhất của hợp đồng đó.
- Khai báo kiểu `Lock` (không phải `ReentrantLock`) → sau đổi bản cài khác
  (vd `ReentrantReadWriteLock` ở bài 6.3) khỏi phải sửa code dùng.

---

## Mô hình 3 bước của MỌI explicit lock (thuộc lòng)

```
① ACQUIRE
   lock.lock()
       ↓
② CRITICAL SECTION
   try { ... }
       ↓
③ RELEASE
   finally { unlock() }
```

Ba bước này KHÔNG đổi cho mọi kiểu lock ở Phase 6 (ReentrantLock, ReadWriteLock,
StampedLock). Chỉ khác ở bước ① (cách acquire: `lock()`, `tryLock()`,
`readLock().lock()`...). Nhớ khung này thì học các bài sau chỉ là thay bước ①.

---

## Kỷ luật SỐNG CÒN: unlock() trong finally

```java
lock.lock();          // ① ACQUIRE
try {
    // ② CRITICAL SECTION
} finally {
    lock.unlock();   // ③ RELEASE — BAT BUOC o day
}
```

Vì sao **bắt buộc** `finally`?

- `synchronized` tự nhả khi ra khỏi block → **không bao giờ quên**, kể cả khi
  ném exception.
- `Lock` phải **tự nhả**. Nếu critical section ném exception mà không có `finally`
  → lệnh `unlock()` bị nhảy qua → lock **không bao giờ được nhả** → mọi thread
  khác `lock.lock()` sẽ kẹt **vĩnh viễn** (deadlock).
- `finally` chạy dù có lỗi hay không → đảm bảo luôn nhả.

> Quy tắc vàng: `lock()` xong là viết `try/finally` NGAY, đặt `unlock()` vào
> `finally` TRƯỚC khi viết logic bên trong. Đừng để nhớ sau.

---

## So sánh nhanh

| | `synchronized` | `Lock` (ReentrantLock) |
|---|---|---|
| Lấy khóa | tự động khi vào block | `lock.lock()` |
| Nhả khóa | tự động khi ra block | `lock.unlock()` — **tự nhớ** |
| Quên nhả | không thể quên | **quên được** → deadlock ⚠️ |
| Thử khóa / timeout / interrupt | ❌ | ✅ (bài 6.2) |
| Tách đọc/ghi | ❌ | ✅ (bài 6.3) |

---

## Chốt

> `Lock` = ổ khóa tự cầm bằng tay. `lock()`/`unlock()` fix race y hệt
> `synchronized`, đổi lại phải kỷ luật `try/finally`. Cái giá đó mua về sự
> linh hoạt mà 6.2 sẽ khai thác.

## Mapping game server

Codebase con bắn cá dùng `ReentrantLock` ở chỗ cần **tryLock** (thử khóa phòng
game, bận thì bỏ qua thay vì treo) hoặc cần khóa xuyên nhiều method — thứ
`synchronized` không làm được. Sẽ thấy rõ ở 6.2.
