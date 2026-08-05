# Bài 8 (+8B) — AtomicInteger, CAS & dòng họ Atomic: Ghi chú kẽ kẽ

> Gộp Bài 8 (AtomicInteger, CAS, so sánh 3 cách) + Bài 8B (AtomicReference, LongAdder, ABA). Quên thì đọc lại.
>
> Liên quan: [Bai8_AtomicInteger.java](Bai8_AtomicInteger.java), [Bai8B_AtomicFamily.java](Bai8B_AtomicFamily.java), Bài 2 (Race), Bài 3 (synchronized), Bài 7 (volatile).

---

## 0. Câu thần chú

> **CAS = 1 lệnh CPU "so sánh + gán" liền mạch → nền tảng lock-free. Atomic = vừa Visibility vừa Atomicity cho 1 BIẾN/object. Đếm 1 biến → Atomic (nhanh, không deadlock). Nhiều biến/logic phức tạp → synchronized.**

---

## 1. Vấn đề & 3 cách giải (Bài 8 demo)

`counter++` cần **atomicity** (gộp đọc-cộng-ghi). 4 thread × 1M:

| Cách | Kết quả (đúng=4tr) | Thời gian | Phán |
|---|---|---|---|
| `int++` | ~2.8tr (mất ~28%) | 22 ms | ❌ SAI, nhanh |
| `synchronized` | 4tr ✅ | 177 ms | ✅ đúng, CHẬM (block) |
| `AtomicInteger` | 4tr ✅ | 74 ms | ✅ đúng, NHANH (lock-free) |

→ Atomic nhanh hơn synchronized ~2.4x. (Atomic vẫn chậm hơn int ẩu — "đúng" luôn có giá.)

---

## 2. CAS (Compare-And-Swap) từ gốc

- CAS là **1 lệnh CPU** (`CMPXCHG` trên x86), không phải thủ thuật phần mềm.
- Hợp đồng (làm trong 1 nhịp không chia cắt):
  ```
  CAS(o, expected, new): NEU o == expected -> o = new, return true; NGUOC LAI return false
  ```
- Phép **so sánh + gán dính liền** → không thread nào chen giữa được → atomic.
- **Optimistic** (lạc quan): cứ làm, lúc ghi mới check, sai thì retry. Khác lock **pessimistic** (khóa trước cho chắc).
- Vòng lặp retry (ruột của `incrementAndGet`):
  ```java
  while (true) {
      int old = get();
      if (compareAndSet(old, old + 1)) return old + 1;   // fail -> lap lai
  }
  ```
- **Lock-free**: thread thua **spin (thử lại)**, KHÔNG bị park/ngủ → rẻ hơn lock.

---

## 3. Mẹo nhớ tên method

> **`getAndX` = trả CŨ. `XAndGet` = trả MỚI.** (giống `x++` vs `++x`)

| Method | Trả về |
|---|---|
| `getAndIncrement()` | giá trị CŨ rồi tăng (`x++`) |
| `incrementAndGet()` | tăng rồi trả MỚI (`++x`) |
| `getAndAdd(n)` / `addAndGet(n)` | CŨ / MỚI |
| `get()` | đọc giá trị hiện tại (bản mới nhất từ RAM) |
| `set(x)` | ghi đè giá trị |
| `compareAndSet(expect, new)` | CAS: chỉ set nếu hiện tại == expect |

`ref` = cái hộp; `ref.get()` = lấy/đọc đồ trong hộp; `ref.set(x)` = bỏ đồ vào.

---

## 4. Dòng họ Atomic (5 nhánh)

1. **Số/Bool đơn**: `AtomicInteger`, `AtomicLong`, `AtomicBoolean` — đếm, ID, cờ.
2. **Reference**: `AtomicReference<T>` (swap object), `AtomicStampedReference<T>` (+ version, fix ABA), `AtomicMarkableReference<T>` (+ cờ boolean).
3. **Mảng**: `AtomicIntegerArray`... — atomic từng ô.
4. **Field Updater**: `AtomicIntegerFieldUpdater`... — atomic 1 field `volatile` sẵn có, không cần bọc object (tiết kiệm RAM khi hàng triệu object). Hiếm dùng.
5. **Adder/Accumulator** (Java 8+): `LongAdder`, `LongAccumulator`, `DoubleAdder` — đếm tải CAO.

---

## 5. AtomicReference + cái BẪY (Bài 8B Demo 1, 2)

- `AtomicReference<T>` = AtomicInteger phiên bản cho **object**. Update = `updateAndGet(old -> objMoi)` (tạo object MỚI rồi swap reference).
- Ví von: cái **đinh** treo tờ giấy. Không sửa chữ tờ cũ — in tờ mới rồi đổi tờ trên đinh.
- ⚠️ **BẪY**: nó atomic cái **REFERENCE**, KHÔNG atomic **NỘI DUNG**.
  ```java
  ref.get().giaDan++;   // VAN RACE! get() ok, nhung ++ ben trong object la 3 buoc
  ```
  → object bỏ vào AtomicReference phải **IMMUTABLE** (final field, no setter). Update = swap object mới.
- Dùng cho: hot-swap config nguyên cục.

---

## 6. LongAdder vs AtomicLong (Bài 8B Demo 3)

- `AtomicLong` = **1 ô**, nhiều thread CAS → tải cao thì fail/retry nhiều → chậm.
- `LongAdder` = **nhiều ô (cell) riêng**, mỗi thread cộng ô của nó (ít đụng) → ghi cực nhanh; `sum()` gộp các ô lại.
- Ví von: AtomicLong = 1 bảng đếm chung (8 người giành); LongAdder = mỗi người 1 cuốn sổ, cuối ngày cộng lại.
- Demo: 8 thread × 2tr → AtomicLong 377ms, LongAdder 40ms (~9x).

| | AtomicLong | LongAdder |
|---|---|---|
| Ghi tải cao | chậm | **nhanh** |
| Đọc giá trị | `get()` tức thì, chính xác | `sum()` gộp ô, chậm hơn, không "ảnh chụp" tuyệt đối |
| CAS / `compareAndSet` | ✅ | ❌ không có |
| Gen ID (`incrementAndGet`) | ✅ | ❌ (`increment()` trả `void`) |

**LongAdder KHÔNG dùng được khi:**
- Gen ID (cần số trả về ngay & duy nhất) — `increment()` trả `void`, phải `sum()` riêng → 2 bước → trùng ID.
- Cần đọc chính xác tức thời / thường xuyên.
- Cần CAS logic.
→ **Đếm/metric tải cao → LongAdder. ID / CAS / đọc chính xác → AtomicLong.**

---

## 7. Bẫy ABA + AtomicStampedReference (Bài 8B Demo 4)

- **ABA**: giá trị đi A→B→A. CAS thường chỉ thấy "vẫn A" → tưởng không ai đụng → **bị lừa**.
- Ví von: ví 100k để bàn, về thấy vẫn 100k nhưng thật ra có người rút rồi bỏ lại tờ khác.
- **Fix: `AtomicStampedReference`** = giá trị **+ tem version** (chỉ tăng). CAS check CẢ giá trị LẪN tem.
  ```java
  AtomicStampedReference<Integer> ref = new AtomicStampedReference<>(100, 0); // gia tri 100, tem 0
  ref.getReference();  // 100
  ref.getStamp();      // 0
  ref.compareAndSet(100, 150, 0, 1);  // (giaTriCu, giaTriMoi, temCu, temMoi) - 4 tham so
  ```
  → A→B→A làm tem nhảy 0→1→2 → CAS với tem cũ 0 → FAIL → bắt được ABA.
- ABA **vô hại** với đếm số; **nguy hiểm** với lock-free linked list/stack (node tái dùng → corrupt).
- Đời thường hiếm tự dùng (đã có ConcurrentHashMap/Queue lo) → biết để hiểu ABA là đủ.

---

## 8. Atomic vs synchronized — chọn đứa nào

| | Atomic (CAS) | synchronized / Lock |
|---|---|---|
| Cơ chế | lạc quan: thử + retry (spin) | bi quan: khóa + block (park) |
| Tốc độ tải thấp/vừa | nhanh hơn 2-10x | chậm hơn |
| Tốc độ tải CỰC cao | spin đốt CPU → tệ → dùng LongAdder | block (ngủ) **tiết kiệm CPU hơn** |
| Phạm vi | **1 biến/object** | **nhiều biến, cả khối code** |
| Deadlock? | KHÔNG bao giờ | CÓ thể |
| Logic phức tạp (if-else nhiều bước) | không làm được | làm tốt |

**Quy tắc chọn:**
- 1 biến, đếm/cộng/swap, tải thấp-vừa → **Atomic**.
- Đếm/metric tải CỰC cao → **LongAdder**.
- Nhiều biến cùng lúc / logic nhiều bước (chuyển tiền A→B, check-then-act phức tạp) → **synchronized/Lock**.

(Cả 3 đều có happens-before → đều fix visibility. Atomic & synchronized còn fix atomicity; volatile thì không.)

---

## 9. Soi con bắn cá 🐟 (chỗ xài Atomic thật)

| Chỗ | Code | Loại | Mục đích |
|---|---|---|---|
| `GameBanCa.idCount` | `AtomicInteger` → `incrementAndGet()` | AtomicInteger | gen ID entity (cá/đạn), mỗi cái 1 ID duy nhất, không lock |
| `BcBot.BOT_COUNT` | `AtomicLong(MAX)` → `decrementAndGet()` | AtomicLong | gen ID **bot** đếm LÙI từ MAX → tách dải ID khỏi người chơi thật (đếm tăng) |
| `TransactionQueue.isProcessing` | `AtomicBoolean` | AtomicBoolean | cờ "đang xử lý queue" |

> Mẹo `decrementAndGet()` đếm lùi cho bot = trick hay để 2 dải ID không đụng nhau.
> Lưu ý: cờ kiểu `if (flag.get()) ...; flag.set(true)` là check-then-set 2 bước — chỉ an toàn nếu 1 thread truy cập (confinement). Bản atomic chuẩn hơn là `flag.compareAndSet(false, true)` (transition 1 lần duy nhất).

---

## 10. Tóm tắt 1 dòng/ý
- CAS = lệnh CPU "so sánh + gán" 1 nhịp → lock-free (retry thay vì block).
- Atomic = Visibility + Atomicity cho 1 biến; nhanh hơn lock, không deadlock; chỉ lo 1 biến.
- `getAndX` trả CŨ, `XAndGet` trả MỚI.
- AtomicReference: swap object (immutable!); atomic reference ≠ atomic nội dung.
- LongAdder: tải cao nhanh hơn AtomicLong; KHÔNG gen ID / KHÔNG CAS được.
- ABA: A→B→A lừa CAS; fix bằng AtomicStampedReference (tem version).
- Nhiều biến/logic phức tạp → synchronized; 1 biến đếm → Atomic; metric tải cao → LongAdder.
- Con bắn cá: idCount (AtomicInteger), BOT_COUNT (AtomicLong đếm lùi), isProcessing (AtomicBoolean).
