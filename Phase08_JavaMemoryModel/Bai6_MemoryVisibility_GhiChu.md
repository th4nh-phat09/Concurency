# Bài 6 — Memory Visibility: Ghi chú kẽ kẽ

> File này gom toàn bộ Bài 6 + các câu hỏi đào sâu (cache vs register, đối chiếu Bài 2, happens-before). Quên thì đọc lại.
>
> Liên quan: [Bai6_MemoryVisibility.java](Bai6_MemoryVisibility.java), [Bai0_BASE.md](Bai0_BASE.md) (Tầng 6b: JIT tối ưu), Bài 2 (Race), Bài 7 (volatile fix).

---

## 0. Câu thần chú

> **Visibility bug = 1 thread GHI, thread khác ĐỌC nhưng KHÔNG thấy update. Java KHÔNG tự đảm bảo 2 thread "thấy nhau" — phải tự tạo bằng volatile / synchronized / ...**

Câu hỏi gốc: Thread A set `stop = true`. Thread B chạy `while(!stop){}`. Vì sao B có thể chạy **mãi mãi không thoát**?

---

## 1. Visibility KHÁC Race Condition (đừng nhầm — đây là 2 bug khác nhau)

| | Race Condition (Bài 2) | Visibility (Bài 6) |
|---|---|---|
| Tình huống | nhiều thread cùng **GHI** | 1 thread GHI, thread kia **ĐỌC** |
| Hậu quả | mất update (đè nhau) — sai số | đọc nhằm giá trị cũ / không thấy update |
| Ví dụ | `balance++` ra < 2 triệu | `while(!stop)` không thoát |
| Bản chất | `++` 3 bước không atomic | thiếu "happens-before" |

→ `synchronized` fix CẢ HAI. `volatile` chỉ fix Visibility, KHÔNG fix Race (Bài 7).

---

## 2. Hai thủ phạm

### Thủ phạm #1 — CPU Cache (tầng phần cứng)
- CPU nhiều **core**, mỗi core có **cache riêng** (L1/L2) vì đọc RAM chậm.
- Ghi biến → vào cache của core mình trước, **lúc nào đó** mới flush xuống RAM.
- Đọc biến → đọc từ cache của core mình, có thể là bản cũ.
- Ví von: 2 nhân viên, mỗi người 1 **sổ tay riêng**, thỉnh thoảng mới chép qua **sổ cái** (RAM). A ghi sổ tay A, B đọc sổ tay B → B không thấy.

```
   Core 1 (Worker)            Core 2 (Main)
   cache: stop=false          cache: stop=true
        |                          |
        +------------+-------------+
                     |
                +----v----+
                |   RAM   |  stop = ?  (co the chua sync)
                +---------+
```

### Thủ phạm #2 — JIT Hoist vào Register (tầng compiler) ⭐ đứa CHÍNH
- JIT không chỉ DỊCH bytecode → mã máy, nó còn **TỐI ƯU** (xem [Bai0_BASE.md](Bai0_BASE.md) Tầng 6b).
- Tối ưu "hoist": thấy biến **không bị sửa trong loop** → đọc 1 lần, nhốt vào **register**, xài hoài:
```java
while (!stop) { demSoVong++; }   // truoc
// JIT bien thanh:
boolean ghiChu = stop;           // doc 1 lan = false
while (!ghiChu) { demSoVong++; } // xai 'false' mai mai, KHONG doc lai
```
- **Mấu chốt: JIT chỉ nhìn 1 thread → KHÔNG biết thread khác sửa `stop` sau lưng** → với nó, hoist là 100% hợp lệ. Cái sai là mình quên báo "biến này bị thread khác đổi".

---

## 3. ⭐ Cache vs Register — vì sao Bài 6 KẸT VĨNH VIỄN còn Bài 2 chỉ MẤT MỘT PHẦN?

> Đây là câu hỏi đào sâu quan trọng nhất. Khác biệt nằm ở: **biến có bị sửa BÊN TRONG loop không?**

### Hiểu nhầm cần bỏ: "cache nhốt vĩnh viễn"
- **SAI.** Cache **có** đồng bộ xuống RAM, chỉ là vào lúc **không đoán trước** (trễ & thất thường).
- ⇒ Nếu CHỈ do cache → worker sẽ thoát được, chỉ là **trễ**. Cache = "thấy trễ", KHÔNG phải "không bao giờ thấy".

### Vì sao Bài 6 "vĩnh viễn"?
- `stop` **KHÔNG bị sửa trong loop** → JIT nhốt vào **register** → worker **không thèm đọc cache/RAM nữa lần nào** → dù cache có sync, RAM đã `true`, worker vẫn không ngó → **kẹt mãi mãi**.
- ⇒ Register hoist = "**không bao giờ thấy**" (cao hơn tầng cache).

### Vì sao Bài 2 chỉ "mất một phần" (ra ~1.07 triệu)?
- `balance++` = **đọc VÀ ghi `balance` mỗi vòng** → JIT **không thể** hoist (biến đang thay đổi liên tục) → buộc đọc/ghi qua cache/RAM mỗi vòng → cache có flush → update **rò rỉ qua nhau** (lờ mờ) → không kẹt, nhưng mất một phần do giẫm chân (interleaving).

### Bảng đối chiếu
| | Bài 6 (`stop`) | Bài 2 (`balance`) |
|---|---|---|
| Biến bị sửa trong loop? | **Không** | **Có** (`++` mỗi vòng) |
| JIT làm gì | nhốt vào **register**, đọc 1 lần | không nhốt được, đọc/ghi mỗi vòng |
| Hậu quả | **kẹt vĩnh viễn** | **mất một phần** (~1.07tr) |
| Loại bug | Visibility thuần | Race (atomicity) + chút visibility |

> Trong demo thực tế cả 2 thủ phạm cùng góp mặt, nhưng **JIT register hoist** là đứa "đóng đinh" làm bug thành vĩnh viễn & dễ tái hiện trên HotSpot.

---

## 4. happens-before — khái niệm cốt lõi

> "X **happens-before** Y" = sau khi Y chạy, thread **chắc chắn thấy** mọi thay đổi mà X đã làm.

- KHÔNG tự nhiên có. Phải tạo bằng 1 trong:
  1. `synchronized` (Bài 3)
  2. **`volatile`** (Bài 7 — đơn giản nhất)
  3. `Atomic*` (Bài 8)
  4. `Lock` / ReentrantLock (Bài 9)
  5. `Thread.start()` / `Thread.join()`
  6. Concurrent collections (Bài 10, 11)
- Bài 6 **cố tình không dùng gì** → không có happens-before → bug.

### "làm sao 2 thread lấy được giá trị MỚI NHẤT?"
> **Không có cách nào đảm bảo nếu không dùng công cụ đồng bộ.** Không có chúng, thread đọc được "bản nào tình cờ trong cache lúc đó" — hên xui. Muốn chắc chắn → tạo happens-before.

---

## 5. Liên hệ Node.js
- Node.js **1 thread (event loop)** → chỉ 1 cache → **không bao giờ** gặp bug visibility.
- Đây là 1 lý do code Node.js "đơn giản hơn". Đánh đổi: Java xài nhiều core thật → mạnh hơn nhưng phải lo visibility.

---

## 6. Fix (Bài 7): `volatile`
```java
static volatile boolean stop = false;
```
`volatile` ra lệnh cho **cả JIT lẫn CPU**:
- CẤM hoist vào register → buộc đọc lại mỗi vòng.
- CẤM xài cache cũ → đọc/ghi thẳng RAM.

→ Đóng **cả 2 cửa** → worker thấy update ngay → thoát.

⚠️ Nhưng `volatile` KHÔNG fix Race Condition: `volatile int x; x++` vẫn race (vì `++` vẫn 3 bước). → Bài 7 sẽ mổ kỹ Visibility vs Atomicity.

---

## 7. Soi con bắn cá 🐟
```java
private volatile boolean running = true;   // BanCaServer.java
```
Game loop chạy `while (running) { updateGame(); }`. Nếu `running` KHÔNG `volatile`, khi 1 thread khác set `running = false` để tắt server → game loop có thể **không bao giờ thấy → server không tắt được** (đúng bug Bài 6). Thêm `volatile` → mỗi vòng đọc RAM thật → tắt là thấy ngay.

---

## 8. Triệu chứng & cách nhận biết
- `while(!flag)` không thoát, **CPU 100%** (1 core quay loop rỗng).
- Khác Deadlock (CPU thấp, đứng im). Visibility infinite-loop = CPU cao.
- "Lúc chạy được lúc không" tùy máy/JVM → đúng kiểu non-deterministic chết người.

---

## 9. Tóm tắt 1 dòng/ý
- Visibility = ghi/đọc không thấy nhau; khác Race (ghi đè nhau).
- 2 thủ phạm: CPU cache (thấy trễ) + JIT hoist vào register (không bao giờ thấy).
- Bài 6 kẹt vĩnh viễn vì `stop` đứng yên trong loop → JIT nhốt register. Bài 2 chỉ mất một phần vì `balance` bị sửa mỗi vòng → không nhốt được.
- Cache đồng bộ TRỄ & thất thường, KHÔNG phải vĩnh viễn.
- happens-before không tự có → tạo bằng volatile/synchronized/Atomic/Lock/join.
- Fix: `volatile` (đóng cả cửa register + cache). Nhưng không fix race.
