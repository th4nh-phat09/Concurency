# Bẫy Compound Op (synchronizedList) — Ghi chú

> Quên thì đọc lại. Liên quan: [BaiA1_CompoundOp.java](BaiA1_CompoundOp.java), [BaiA1_3_4_IteratorRace_GhiChu.md](BaiA1_3_4_IteratorRace_GhiChu.md) (khối 6), Bài 3 (synchronized).

---

## 0. Câu thần chú

> **`synchronizedList` an toàn TỪNG method, KHÔNG an toàn CHUỖI method. `if (!list.contains(x)) list.add(x)` vẫn race vì check & add tách rời → bọc `synchronized(list){...}` khóa CẢ CỤM.**

---

## 1. Vấn đề

Luật mong muốn: *"chưa có x thì mới thêm"* (tránh trùng):
```java
if (!list.contains(x)) list.add(x);
```
Nghe có vẻ ổn vì `list` là `synchronizedList` (đã thread-safe). **Nhưng vẫn trùng.**

## 2. Vì sao vẫn trùng? — KHE HỞ giữa 2 method

`synchronizedList` khóa **từng method riêng lẻ**:
- `contains()` → khóa → kiểm tra → **NHẢ KHÓA**
- `add()` → khóa → thêm → nhả khóa

→ Giữa lúc `contains` **nhả khóa** và `add` **giành khóa lại** có 1 **KHE HỞ**. Thread khác chen vào đó được.

## 3. Trace 2 thread (list rỗng, cùng add "Alice")

| t | Thread A | Thread B | list |
|---|---|---|---|
| 1 | `contains` → chưa có → false | | `[]` |
| 2 | | `contains` → chưa có (A chưa add) → false | `[]` |
| 3 | `add("Alice")` | | `[Alice]` |
| 4 | | `add("Alice")` | `[Alice, Alice]` ❌ trùng |

→ Cả 2 check TRƯỚC khi đứa nào kịp add → cả 2 thấy "chưa có" → cả 2 add.

## 4. Demo thực tế (2 thread, mỗi thread add 0..999)

```
SAI  (khong khoa ca cum): size = 1721 / 1798 / 1517 ...  (le ra 1000 -> trung hang tram!)
DUNG (khoa ca cum):       size = 1000 (luon dung)
```
→ SAI: mỗi lần 1 con số khác → **non-deterministic** (lúc dính lúc không = vẫn bug, giống Bài 2). Test thấy đúng ≠ code đúng.

## 5. Fix: khóa CẢ CỤM

```java
synchronized (list) {                       // ca check + add trong 1 o khoa
    if (!list.contains(x)) list.add(x);
}
```
→ Từ check tới add nằm trong 1 khóa duy nhất → không ai chen giữa → đứa sau thấy "đã có" → không add lại → hết trùng.

## 6. Nối với Data Race vs Race Condition

> Đây là **race condition mà KHÔNG có data race**: mỗi method (`contains`, `add`) đồng bộ đúng ô nhớ (không data race), nhưng **logic check-then-act tách rời** → kết quả tùy timing → **race condition**.
> → Sửa data race (dùng synchronizedList) CHƯA đủ; phải khóa cả **cụm logic**.

## 7. Quy tắc chung (mọi compound op, không chỉ List)

Bất kỳ "kiểm-tra-rồi-hành-động" (check-then-act) trên shared data đều cần khóa cả cụm:
- `if (!map.containsKey(k)) map.put(k, v)` → dùng `map.putIfAbsent(k, v)` (atomic) hoặc khóa.
- `if (x.get() < 10) x.incrementAndGet()` (Atomic) → vẫn race, phải khóa hoặc CAS loop.
- `if (!list.contains) list.add` → `synchronized(list){...}`.

## 8. Tóm tắt 1 dòng/ý
- synchronizedList khóa từng method, KHÔNG khóa chuỗi method.
- Khe hở giữa contains và add → 2 thread cùng thấy "chưa có" → cùng add → trùng.
- Demo 2 thread: SAI ~1700 (trùng), DUNG 1000.
- Fix: `synchronized(list){ check + add }` khóa cả cụm.
- Bản chất: race condition không data race (check-then-act tùy timing).
- Quy tắc: mọi check-then-act trên shared data phải khóa cả cụm (hoặc dùng method atomic như putIfAbsent).
