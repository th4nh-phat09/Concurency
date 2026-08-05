# Bài 7 — `volatile`: Ghi chú kẽ kẽ

> Gom toàn bộ Bài 7 + các câu hỏi đào sâu (volatile vs lock, "set đè" vs "phụ thuộc giá trị cũ"). Quên thì đọc lại.
>
> Liên quan: [Bai7_Volatile.java](Bai7_Volatile.java), Bài 6 (Visibility), Bài 3 (synchronized), Bài 8 (AtomicInteger), [Bai6_MemoryVisibility_GhiChu.md](Bai6_MemoryVisibility_GhiChu.md).

---

## 0. Câu thần chú

> **`volatile` = kính nhìn xuyên cache (luôn thấy bản MỚI NHẤT từ RAM), NHƯNG không phải khóa (không gộp được nhiều bước). → Fix VISIBILITY, KHÔNG fix ATOMICITY.**

---

## 1. volatile làm gì

`volatile` ra lệnh cho **cả JIT lẫn CPU**:
- CẤM hoist biến vào register → buộc đọc lại từ memory mỗi lần.
- CẤM xài cache cũ → mỗi lần đọc/ghi đi **thẳng RAM**.

→ Tạo quan hệ **happens-before**: thread khác thấy update **ngay lập tức**.

---

## 2. Visibility vs Atomicity (TRÁI TIM CỦA BÀI)

| | Visibility | Atomicity |
|---|---|---|
| Nghĩa | thread khác có **thấy** giá trị mới không | thao tác có **liền mạch** (không bị chen giữa) không |
| volatile fix? | ✅ CÓ | ❌ KHÔNG |
| Ví dụ bug | `while(!stop)` không thoát (Bài 6) | `counter++` mất update (Bài 2) |

→ `volatile int counter; counter++` × nhiều thread → **VẪN race**, vì `++` vẫn là 3 bước ĐỌC-CỘNG-GHI. volatile chỉ lo "đọc bản mới", KHÔNG gộp 3 bước thành 1.

(Demo thực tế: mất ~22% update.)

---

## 3. volatile vs lock (synchronized)

| | volatile | lock / synchronized |
|---|---|---|
| Fix Visibility? | ✅ | ✅ (vào/ra khối khóa cũng flush cache) |
| Fix Atomicity (gộp nhiều bước)? | ❌ | ✅ |
| Chặn thread khác (block)? | ❌ không chặn ai | ✅ chặn, bắt xếp hàng |
| Thread không vào được thì sao | — (không có khái niệm chặn) | bị **block/park** (đỗ lại, không tốn CPU), lock nhả thì đánh thức |
| Tốc độ | rẻ | đắt hơn (phải đợi) |

→ lock lo **CẢ HAI** (đó là vì sao Bài 3 thêm synchronized thì `balance` ra đúng). volatile chỉ lo **visibility**.

> Lưu ý thuật ngữ: thread không lấy được lock thì bị "**blocked/parked**" (đợi tới khi có chỗ), KHÁC với `Thread.sleep` (ngủ theo thời gian).

---

## 4. ⭐ Khi nào volatile ĐỦ? — quy tắc "set đè"

> **volatile an toàn khi việc GHI KHÔNG cần nhìn giá trị CŨ ("set đè"). Số thread ghi KHÔNG phải điều cốt lõi.**

"1 thread set, nhiều thread đọc" chỉ là trường hợp **dễ nhất** (điều kiện ĐỦ), KHÔNG phải BẮT BUỘC. Nhiều thread ghi vẫn ổn nếu là set đè.

| Tình huống | volatile đủ? |
|---|---|
| 1 ghi, nhiều đọc | ✅ |
| Nhiều ghi nhưng **set đè** (`= true`, `= newObj`) | ✅ |
| Ghi **phụ thuộc giá trị cũ** (`++`, `--`, `+= x`) | ❌ → Atomic/lock |
| check-then-act (`if(!x){ x=... }`) | ❌ → Atomic/lock |

Ví dụ:
```java
volatile boolean stop;  stop = true;          // OK - set de, 10 thread set cung duoc
volatile Config config; config = newConfig;   // OK - thay nguyen con
volatile int counter;   counter++;            // SAI - phu thuoc gia tri cu -> race
```

---

## 5. Dùng volatile cho cái gì

✅ **Nên dùng:**
- Flag boolean: `volatile boolean running/stop` (báo dừng loop).
- Reference swap nguyên cục: `volatile Config config = newConfig`.
- Single-write, multi-read (hoặc multi-write kiểu set đè).

❌ **KHÔNG đủ → dùng cái khác:**
- Đếm/cộng/trừ (`++`, `--`) → **AtomicInteger** (Bài 8).
- Logic nhiều bước / nhiều biến → **synchronized / Lock** (Bài 3, 9).

---

## 6. Soi con bắn cá 🐟
```java
private volatile boolean running = true;   // BanCaServer.java
```
- Game loop: `while (running) { updateGame(); }`.
- `running` có thể bị nhiều chỗ set `false` (lệnh tắt, lỗi nghiêm trọng) → vẫn an toàn vì đều là **set đè**, không ai `running++`.
- Đúng kiểu dùng volatile → khỏi cần lock → nhanh hơn.

> Mẹo soi bug: thấy `volatile` mà đi kèm `++`/`--`/`+=` → **giật mình, 90% là bug.**

---

## 7. Demo trong file (kết quả thực tế)
- **DEMO 1**: thêm `volatile` vào `stop` → worker THOÁT (fix bug Bài 6). ✅
- **DEMO 2**: `volatile int counter; counter++` × 2 thread × 1M → counter ≈ 1.5tr (mất ~22%) → **VẪN race**. ❌

---

## 8. Tóm tắt 1 dòng/ý
- volatile = luôn đọc bản mới từ RAM (cấm hoist register + cấm cache cũ).
- Fix Visibility, KHÔNG fix Atomicity → `++` vẫn race.
- lock lo cả 2 (visibility + atomicity) nhưng đắt & chặn thread; volatile rẻ & không chặn.
- volatile đủ khi GHI là "set đè" (không nhìn giá trị cũ); số thread ghi không quan trọng.
- Đếm → Atomic (Bài 8); logic nhiều bước → lock (Bài 9).
- Con bắn cá: `volatile boolean running` = đúng bài.
