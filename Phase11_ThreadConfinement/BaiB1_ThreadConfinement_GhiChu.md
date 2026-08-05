# Bài bổ sung B1 — Thread Confinement: Ghi chú

> Giam data cho 1 thread → né race. Quên thì đọc lại. Liên quan: [CAC_BIEN_SHARED_MEMORY.md](CAC_BIEN_SHARED_MEMORY.md) (mục 9), Bài 4 (stack confinement), Bài 2 (race).

---

## 0. Câu thần chú

> **Thread Confinement = giam data cho ĐÚNG 1 thread đụng. 1 thread → không ai giành → KHÔNG race → KHỎI cần lock. Là cách "né share", tốt nhất khi áp dụng được (nhanh, không deadlock, đơn giản).**

---

## 1. Ý tưởng
- Race cần: shared + mutable + ≥2 thread đụng. Confinement **phá điều kiện "≥2 thread"** → chỉ 1 thread đụng → hết race.
- Là cách số 3 trong 4 cách tránh race (CAC_BIEN_SHARED_MEMORY mục 8): không share / immutable / **confine** / đồng bộ.
- Né chứ không chống: không cho nhiều thread giành ngay từ đầu, thay vì khóa cẩn thận.
- Ví von: bếp nhiều đầu bếp giành kho = race. Confine = chỉ 1 đầu bếp vào kho, người khác ghi giấy bỏ hộp thư.

## 2. Ba kiểu confinement

| Kiểu | Là gì | An toàn |
|---|---|---|
| **Ad-hoc** | lập trình viên TỰ đảm bảo 1 thread đụng (không gì ép) | yếu — phá luật là toang |
| **Stack confinement** | local var trong method (stack riêng mỗi thread) | mạnh — Java tự ép, không escape |
| **ThreadLocal** | mỗi thread 1 bản copy riêng | mạnh — Java ép |

- Stack confinement = local var an toàn 100% (Bài 4/A.0) — confinement tự động mạnh nhất.
- Ad-hoc = dựa kỷ luật code (game loop con bắn cá). Nhanh nhưng mong manh.
- ThreadLocal = vd bọc `SimpleDateFormat` (không thread-safe) cho mỗi thread 1 cái.

## 3. 🐟 Pattern con bắn cá: game loop + hàng đợi (KINH ĐIỂN)

**Vấn đề:** SmartFox tạo nhiều handler thread (không kiểm soát được). Để chúng đụng thẳng game state → phải khóa tùm lum.

**Giải pháp:** dồn TẤT CẢ logic game vào 1 game loop thread duy nhất. Handler chỉ bỏ message vào queue:
```java
// Handler thread (nhieu): chi BO vao queue, KHONG dung game state
pendingPushAll.add(new Object[]{ ... });          // BanCaServer dong 714

// Game loop thread (DUY NHAT): LAY ra xu ly het
while ((p = pendingPushAll.poll()) != null) {     // dong 139
    // dung game state o day, tren 1 thread duy nhat -> confined
}
```
- `pendingPushAll` (`ConcurrentLinkedQueue`) = **cây cầu** thread-safe: nhiều handler bỏ vào, 1 loop lấy ra.
- Mọi thay đổi game state trên 1 thread → confined → khỏi khóa.
- Vì vậy `requestCount`, `lastRequestTime` là `HashMap` thường vẫn an toàn (chỉ game loop đụng). Còn `worldMap`/`peerToWorldMap` là `ConcurrentHashMap` vì handler CŨNG đụng (không confine được).

## 4. ⭐ = Node.js
- Node.js = 1 thread (event loop) + 1 queue event → không bao giờ race.
- Con bắn cá bắt chước mô hình đó cho game logic: 1 game loop + 1 queue.
- Tên pattern: **event loop / actor model / single-writer**.
- → Dân Node.js đã quen confinement mà không biết tên.

## 5. Confinement vs Lock

| | Confinement | Lock/Atomic |
|---|---|---|
| Cách | né share | cho share + đồng bộ |
| Tốc độ | nhanh nhất (ko khóa) | chậm hơn |
| Deadlock | không bao giờ | có thể |
| Khi nào | gom được về 1 thread | buộc nhiều thread đụng chung |

→ Ưu tiên confinement khi gom được; phần cross-thread mới dùng concurrent/lock.

## 6. ⚠️ Bẫy ad-hoc confinement
- An toàn CHỈ KHI không ai phá luật. 1 dòng ở thread khác lỡ đụng field "confined" (vd `requestCount` HashMap) → race ẩn quay lại, **cực khó tìm** (99% chạy đúng).
- Khi sửa game server: luôn hỏi *"field này có phải chỉ game loop đụng? Mình có phá luật confinement không?"*

## 6b. ThreadLocal — đào sâu (định nghĩa + syntax + ứng dụng)

**Định nghĩa:** `ThreadLocal<T>` = 1 "hộp" mà MỖI THREAD có 1 bản giá trị RIÊNG. Cùng 1 biến, thread A set → A thấy của A, B thấy của B. Là confinement do Java ép.

**Mô hình:** như `Map<Thread, T>` ngầm — `get/set` tự hiểu "thread hiện tại". Giá trị lưu TRÊN từng thread (field `threadLocals`), `tl` chỉ là chìa khóa tra.

**Syntax:**
```java
ThreadLocal<Integer> tl = ThreadLocal.withInitial(() -> 0);  // khoi tao mac dinh moi thread
tl.get();        // lay gia tri cua thread hien tai
tl.set(x);       // dat cho thread hien tai
tl.remove();     // xoa (BAT BUOC khi dung thread pool!)
```

**5 ứng dụng thật:**
1. **Request/user context** (Spring `SecurityContextHolder`) — biết "user nào" ở mọi tầng mà ko truyền tham số.
2. **Logging context** (SLF4J `MDC`) — gắn request-id vào mọi dòng log để trace 1 request.
3. **Bọc object ko thread-safe** — `ThreadLocal<SimpleDateFormat>` (xem dưới).
4. **Transaction/DB connection** — Hibernate/Spring gắn connection theo thread (ngầm).
5. **`ThreadLocalRandom`** — Random mỗi thread riêng, nhanh hơn Random chung khi đa luồng (game random sát thương/vị trí cá).

**Ví dụ SimpleDateFormat (kinh điển):**
- `SimpleDateFormat` KHÔNG thread-safe (có "biến nháp" Calendar bên trong). 8 thread cùng `parse()` 1 cái dùng chung → giẫm biến nháp → ~20k lỗi (ngày rác / NumberFormatException). Demo: `BaiB1_DateFormatDemo.java`.
- Fix: `ThreadLocal<SimpleDateFormat>` → mỗi thread 1 cái riêng → biến nháp riêng → 0 lỗi. Vừa an toàn vừa nhanh (tái dùng, ko tạo mới mỗi lần).
- Ví von: máy tính bỏ túi có 1 màn hình nháp. 8 người giành 1 máy → bấm đè nhau → sai. Phát mỗi người 1 máy (ThreadLocal) → đúng hết.

**⚠️ Bẫy memory leak:** thread trong **pool** sống mãi → `set()` mà quên `remove()` → giá trị dính vĩnh viễn + task sau thấy rác của task trước. → luôn `remove()` trong `finally`.

**Đừng nhầm:** ThreadLocal là "KHÔNG share" (mỗi thread cô lập), KHÔNG phải "share an toàn". Cần nhiều thread thấy chung 1 giá trị → ThreadLocal sai.

**Liên hệ Node.js:** Node ko có ThreadLocal (single-thread) nhưng có `AsyncLocalStorage` cho cùng bài toán (mang context xuyên chuỗi async).

---

## 7. Tóm tắt 1 dòng/ý
- Confinement = giam 1 thread → phá điều kiện "≥2 thread" của race → khỏi lock.
- 3 kiểu: ad-hoc (quy ước), stack (local var, auto), ThreadLocal.
- Pattern game: game loop thread + queue cầu nối (handler push, loop poll).
- = Node.js event loop; ưu: nhanh, không deadlock; bẫy: ad-hoc mong manh.
