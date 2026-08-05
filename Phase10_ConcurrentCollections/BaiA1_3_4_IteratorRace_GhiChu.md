# Bài A.1.3 + A.1.4 — Iterator, CME & Race ArrayList: Ghi chú đầy đủ

> Gom toàn bộ lý thuyết Demo 1→4 + các câu hỏi đào sâu. Quên thì đọc lại.
>
> Liên quan: [BaiA1_3_4_IteratorRace.java](BaiA1_3_4_IteratorRace.java), Bài 2 (Race), Bài 3 (synchronized), [CAC_BIEN_SHARED_MEMORY.md](CAC_BIEN_SHARED_MEMORY.md) (Thread Confinement mục 9).

---

## 0. Câu thần chú

> **Iterator = máy duyệt dưới for-each. Sửa list khi đang duyệt → CME (cả 1 thread!). Nhiều thread add ArrayList → vỡ (size sai/null/exception). Fix: confine 1 thread (tốt nhất) / synchronizedList / CopyOnWriteArrayList.**

---

# KHỐI 1 — Iterator

## Iterator là gì
- **Iterator = "người dẫn đường" chuẩn hóa** để duyệt mọi loại collection bằng 1 cách chung, giấu đi ruột là mảng (ArrayList) hay node (LinkedList).
- 3 nút:
  - `hasNext()` → còn phần tử chưa duyệt không?
  - `next()` → lấy phần tử kế + nhích con trỏ tới.
  - `remove()` → xóa phần tử vừa `next()` (xóa an toàn khi đang duyệt).
- Ví von: hướng dẫn viên dẫn xem dãy tranh — "còn tranh không?" (hasNext) / "đây bức kế" (next). Khách khỏi cần biết tranh treo tường gạch hay gỗ.

## for-each = Iterator trá hình
```java
for (Integer x : list) { ... }
// Java tu dich ngam thanh:
Iterator<Integer> it = list.iterator();
while (it.hasNext()) { Integer x = it.next(); ... }
```
→ Nhớ điều này để hiểu CME ở khối 2.

---

# KHỐI 2 — ConcurrentModificationException (CME)

## ⚠️ Tên gây hiểu lầm
- Dù tên "Concurrent", **CME xảy ra ngay cả 1 THREAD**. Nó là bug **"sửa list trong lúc đang duyệt list đó"**, KHÔNG phải bug đa luồng.

## Bug trông như thế nào
```java
for (Integer x : list) {       // Iterator chay ngam
    if (x == 3) list.remove(x); // SUA list trong khi dang duyet -> BOOM
}
```

## Cơ chế: modCount vs expectedModCount (fail-fast)
Nhớ A.1.1: ArrayList có `modCount` = đếm số lần sửa cấu trúc (add/remove → modCount++).

1. **Tạo Iterator** (lúc bắt đầu for-each): chụp `expectedModCount = modCount` (vd cả 2 = 0).
2. **Mỗi `next()`**: kiểm tra `if (modCount != expectedModCount) throw CME;`
3. **Gọi `list.remove(3)`**: `modCount → 1`, nhưng `expectedModCount` vẫn 0.
4. **`next()` lần kế**: thấy `1 != 0` → **ném ConcurrentModificationException**.

→ **Fail-fast** = cố tình nổ sớm tại chỗ sai, thay vì âm thầm cho data sai. Java giúp mình, không hại.

Ví von: cô giáo điểm danh, giữa chừng ai đó xé 1 tên khỏi danh sách → cô lú → dừng + la "ai sửa danh sách!".

---

# KHỐI 2b — 3 cách FIX CME

Cốt lõi: **đừng sửa list "lén sau lưng" Iterator**.

| Cách | Code | Vì sao hết nổ |
|---|---|---|
| `Iterator.remove()` | `it.remove()` | Iterator tự cập nhật lại expectedModCount = modCount |
| `removeIf(lambda)` ✅ gọn nhất | `list.removeIf(x -> x==3)` | Java lo modCount đúng bên trong |
| Copy rồi duyệt | `for (x : new ArrayList<>(list)) list.remove(x)` | duyệt **bản copy** (ko ai sửa→ko CME), sửa **bản gốc** |

### Lưu ý cách 3 (dễ lú): `new ArrayList<>(list)` đẻ ra LIST MỚI
```java
for (Integer x : new ArrayList<>(list3)) {  // <- duyet BAN COPY (object moi, an danh)
    if (x == 3) list3.remove(x);             // <- sua BAN GOC
}
```
→ 2 object riêng biệt, mỗi cái có modCount riêng. Iterator chạy trên copy (ko ai sửa→ko CME), list3 gốc bị sửa thì kệ (ko ai duyệt nó). Cu hay lú vì cái copy **ẩn danh nằm trong dòng `for`**.

> Quy tắc vàng: **đừng add/remove trong for-each của chính list đó**. Xóa theo điều kiện → `removeIf`.

---

# KHỐI 3 — Race ArrayList (Demo 3)

## `list.add(x)` KHÔNG atomic (nhiều bước)
```
1. kiem tra du cho? (thieu -> resize: cap mang moi + copy)
2. elementData[size] = x    (ghi vao o thu 'size')
3. size++                   (tang size)
```
3 bước tách rời → nhiều thread chen vào → vỡ. (Giống `counter++` Bài 2 nhưng phức tạp hơn.)

## 3 triệu chứng (mỗi cái 1 kiểu vỡ)

**A — size SAI (mất phần tử):** `size++` chính là race Bài 2. 2 thread cùng đọc size=100, cùng ghi 101 → mất 1 lần. Add 40k → ra ~14k-23k.

**B — ô NULL:** 2 thread cùng `elementData[100]=...` (đè nhau, 1 cái mất), rồi cùng size++ → ô 101 chẳng ai ghi → để `null`.

**C — Exception khi resize:**
- *AIOOBE:* mảng dài 10, size=9 (còn 1 ô). 2 thread cùng đọc size=9 → cùng kết luận "đủ chỗ, khỏi resize". A ghi ô 9, size→10. B ghi ô **10** → mảng chỉ tới ô 9 → **ArrayIndexOutOfBounds**.
- *NPE/mất data khi resize:* resize = đẻ mảng mới + **copy TỪNG phần tử qua** (vòng lặp, không phải 1 phát). 2 thread cùng resize ("cùng dọn nhà") → đứa này dựng mảng A, đứa kia mảng B, `elementData` cuối chỉ trỏ 1 mảng → **phần tử mới của thread thua bị vứt** (mảng nó bị bỏ); hoặc treo biển khi copy dở → người vào thấy ô null.

→ Triệu chứng **non-deterministic**: mỗi lần chạy 1 kiểu, 1 con số khác.

Ví von dọn nhà: 2 ông cùng thuê nhà mới + khiêng đồ + 1 thùng mới riêng. Biển địa chỉ cuối ghi 1 nhà → thùng mới của ông kia (ở nhà bị bỏ) mất tiêu. → **mất data, không phải "dư 1 nhà".**

---

# KHỐI 4 — 2 cách FIX race (Demo 4)

## ① Collections.synchronizedList
```java
List<Integer> safe = Collections.synchronizedList(new ArrayList<>());
```
- Bọc 1 lớp khóa → **mỗi method** (add/get/remove) tự `synchronized` → 1 lúc 1 thread.
- ✅ Đơn giản, cân bằng đọc-ghi. ⚠️ Iterate phải **tự khóa** `synchronized(safe){ for... }`. ⚠️ KHÔNG bảo vệ compound op.
- Ví von: dãy ghế cũ + 1 bảo vệ gác cửa, vào từng người.

## ② CopyOnWriteArrayList
```java
List<Integer> safe = new CopyOnWriteArrayList<>();
```
- **Ghi** = chép cả mảng mới → sửa bản chép → tráo con trỏ. **Đọc** = đọc thẳng, KHÔNG khóa.
- Ví von: bảng menu quán. Khách đọc thoải mái. Thêm món = lấy **bảng trống mới, chép hết món cũ qua, thêm món, tráo bảng** (ko đụng bảng đang treo).

### 2 thread ĐỌC + 1 thread GHI (vì sao đọc an toàn ko khóa)
- Thread đọc bám **Mảng-Cũ** (bất biến). Thread ghi dựng **Mảng-Mới riêng** rồi tráo con trỏ.
- → Đọc thấy "ảnh chụp" cũ (có thể hơi cũ nhưng **nhất quán**, ko rách). Ko CME, ko null, ko crash.

### 2 thread cùng GHI (lock-free chỉ cho ĐỌC!)
- Ghi có **1 ổ khóa** bên trong → 2 thread ghi phải **xếp hàng**.
- B giành khóa → chép [10,20,30]→[...,40] → tráo → nhả. C đợi xong → chép từ mảng **mới nhất** [...,40] → thêm 50 → [...,40,50]. → **đúng, đủ cả 40 và 50.**
- → Ghi vừa chậm (chép mảng) vừa phải đợi nhau.

### Bảng ai khóa ai
| | Đọc | Ghi |
|---|---|---|
| Đọc | ko khóa | ko khóa (đọc snapshot cũ) |
| Ghi | (đọc ko bị ghi chặn) | **CÓ khóa — ghi xếp hàng** |

---

# KHỐI 5 — Khi nào dùng cái nào (CÂY QUYẾT ĐỊNH)

**Câu 1: List có bị nhiều thread đụng không?**
- ❌ 1 thread → **ArrayList thường** (thread confinement). Tốt nhất, nhanh nhất. ← *con bắn cá chọn cái này*
- ✅ Nhiều thread → câu 2.

**Câu 2: Tỉ lệ đọc/ghi?**
- Đọc >>> ghi (listener, config) → **CopyOnWriteArrayList** (đọc miễn phí, ghi đắt nên phải hiếm).
- Ghi đều / cân bằng → **synchronizedList**.

> Luôn hỏi câu 1 TRƯỚC: "có THỰC SỰ cần share không?" Giam được 1 thread thì khỏi cần đồ thread-safe.

| Tình huống | Chọn |
|---|---|
| List world/bot, chỉ game loop đụng | ArrayList thường (confine) |
| List listener (đăng ký 1 lần, duyệt bắn event nhiều) | CopyOnWriteArrayList |
| Nhiều thread add/remove liên tục | synchronizedList (hoặc Queue - Bài 11) |

---

# KHỐI 6 — Bẫy compound op

`synchronizedList` chỉ khóa **từng method**, KHÔNG khóa **chuỗi method**:
```java
// SAI: contains nha khoa -> khe ho -> add. Thread khac chen vao -> trung
if (!safe.contains(x)) safe.add(x);

// DUNG: khoa CA CUM
synchronized (safe) {
    if (!safe.contains(x)) safe.add(x);
}
```

---

# KHỐI 7 — Soi con bắn cá 🐟

- **KHÔNG dùng** synchronizedList/CopyOnWriteArrayList.
- **Thread confinement**: list world/bot chỉ game loop đụng → `ArrayList` thường (nhanh hơn).
- **Concurrent collection** cho data cross-thread: `ConcurrentHashMap`, `ConcurrentLinkedQueue` (Map/Queue, ko phải List).
- **Copy-before-iterate (Cách 3 fix CME)** thật sự: `removeAllPlayers()`:
  ```java
  for (String cid : new ArrayList<>(peerToWorldMap.keySet())) extension.kickUser(cid);
  ```
  → kickUser xóa khỏi map → nếu duyệt thẳng sẽ CME → copy keySet trước.
- → Bài học: production thường **né share** (confine) hơn là bọc synchronizedList.

---

## TÓM TẮT 1 DÒNG/Ý
- Iterator = máy duyệt (hasNext/next/remove); for-each = Iterator trá hình.
- CME = sửa list khi đang duyệt → nổ (cả 1 thread); cơ chế modCount≠expectedModCount (fail-fast).
- Fix CME: removeIf (gọn) / Iterator.remove / copy-rồi-duyệt.
- Race ArrayList: add không atomic → size sai / null / AIOOBE,NPE (resize đụng nhau). Non-deterministic.
- Fix race: confine 1 thread (tốt nhất) / synchronizedList (cân bằng) / CopyOnWriteArrayList (đọc>>>ghi).
- CopyOnWrite: đọc lock-free, ghi chép cả mảng + xếp hàng khóa.
- synchronizedList KHÔNG bảo vệ compound op → tự khóa cả cụm.
- Data race (ô nhớ) ≠ Race condition (logic); có thể có cái này ko cái kia.
- Con bắn cá: confine + concurrent Map/Queue + copy-before-iterate, ko dùng synchronizedList.
