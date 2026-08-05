# Bài A.1.2 — LinkedList vs ArrayList: Ghi chú

> Quên thì đọc lại. Liên quan: [BaiA1_2_LinkedList.java](BaiA1_2_LinkedList.java), [BaiA1_1_ArrayList_GhiChu.md](BaiA1_1_ArrayList_GhiChu.md), [Bai0_5_ObjectLayout_GhiChu.md](../Phase00_ComputerFoundation/Bai0_5_ObjectLayout_GhiChu.md).

---

## 0. Câu thần chú

> **LinkedList = node nối nhau (rải rác heap), chỉ thắng ArrayList ở addFirst/removeFirst. Thua thảm ở get(i) (O(n)) và iterate (cache miss). Thực tế: dùng ArrayList; cần deque → ArrayDeque; LinkedList "đừng dùng".**

---

## 1. Iterate là gì (nền)

- **Iterate = duyệt = đi qua TỪNG phần tử, từ đầu tới cuối, mỗi lần xử lý 1 cái.** (như điểm danh từng học sinh)
- 3 cách trong Java:
  - `for (Integer x : list) {...}` — for-each, gọn nhất (dấu `:` đọc là "trong")
  - `for (int i=0; i<list.size(); i++) list.get(i)` — for index
  - `Iterator it = list.iterator(); while(it.hasNext()) it.next();` — Iterator thủ công (A.1.3)
- Liên hệ JS: `for (const x of arr)` / `arr.forEach(...)`.

---

## 2. LinkedList ruột = node nối 2 chiều

```java
class Node { Integer item; Node prev; Node next; }
```
```
first                                              last
  v                                                  v
[prev|10|next] <-> [prev|20|next] <-> [prev|30|next]
```
- Giữ 2 con trỏ `first`, `last`. Mỗi node trỏ node trước + sau. KHÔNG có mảng, KHÔNG có index.
- Ví von: ArrayList = dãy ghế đánh số (nhảy thẳng ghế 50); LinkedList = đoàn tàu (đi bộ qua 49 toa mới tới toa 50).

---

## 3. Big-O (ngược với ArrayList)

| Thao tác | ArrayList | LinkedList |
|---|---|---|
| `get(i)` | **O(1)** | **O(n)** ⚠️ đi bộ từ đầu/cuối |
| `addFirst`/`removeFirst` | O(n) | **O(1)** ✅ |
| `addLast`/`removeLast` | O(1) | O(1) |
| add/remove giữa (đã có node) | O(n) | O(1) |
| iterate | nhanh | chậm (mục 5) |

---

## 4. Kết quả benchmark thực tế

| Benchmark | Kết quả | Ai thắng |
|---|---|---|
| addFirst × 100k | ArrayList 318ms / LinkedList 2ms | **LinkedList ~159x** |
| get(i) random × 50k | ArrayList 2ms / LinkedList 1927ms | **ArrayList ~964x** 🚀 |
| iterate full × 100 | ~hòa (0.9–1.0x) | hòa (xem mục 5) |

→ LinkedList chỉ vô địch addFirst. get(i) là **thảm họa** (gần 1000x chậm) — đừng bao giờ `get(i)` LinkedList trong loop.

---

## 5. ⭐ Vì sao iterate ArrayList nhanh hơn (CACHE) + vì sao benchmark ra HÒA

### CPU đọc RAM theo "cache line" (~64 byte)
- CPU không đọc từng byte — mỗi lần bê nguyên **1 khối ~64 byte** vào cache.
- Ví von: vào kho bê nguyên 1 thùng đồ gần nhau (nhanh) thay vì chạy lại lấy từng món.
- Phần tử **liền kề** → 1 lần bê được nhiều → **cache hit** (nhanh).
- Phần tử **rải rác** → mỗi món chạy lại RAM → **cache miss** (chậm).

### ArrayList vs LinkedList trong RAM
```
ArrayList:  [ô0][ô1][ô2][ô3]...      <- LIEN KE 1 khoi -> doc suong
LinkedList: Node@A1B ... Node@9FE ... <- RAI RAC moi node 1 noi -> cache miss
```

### Vì sao benchmark 3 ra HÒA (không như lý thuyết)?
Vì list chứa **`Integer` (boxed)**, không phải `int`:
```
ArrayList<Integer>:
  [ref0][ref1][ref2]...   <- mang REFERENCE lien ke (tot)
    |     |     |
    v     v     v
  Int@A Int@X Int@P       <- nhung OBJECT Integer RAI RAC (xau)
```
→ Mảng reference liền kề, nhưng lấy giá trị phải **chạy theo con trỏ tới Integer rải rác** → cache miss → mất gần hết lợi thế → hòa với LinkedList.
→ Nếu dùng **`int[]`** (giá trị nằm thẳng trong mảng) → ArrayList thắng đậm.
→ **Lại là cái giá của autoboxing** (A.0): boxing → object rải rác → mất lợi thế cache.

---

## 6. Joshua Bloch: "Don't use LinkedList. Just don't."

- LinkedList chỉ thắng addFirst/removeFirst.
- Mà cần deque (2 đầu) → **`ArrayDeque`** nhanh hơn cả LinkedList (mảng vòng, cache tốt).
- → LinkedList gần như không có lý do tồn tại trong code mới.

| Nhu cầu | Dùng |
|---|---|
| Mặc định, get(i), iterate, add cuối | **ArrayList** (90% case) |
| Hàng đợi 2 đầu | **ArrayDeque** (KHÔNG phải LinkedList) |
| LinkedList | ...đừng |

---

## 7. Soi con bắn cá 🐟
- Con bắn cá xài `ArrayList` cho list world/bot (duyệt + add cuối) → đúng. KHÔNG có LinkedList (đúng tinh thần Bloch).
- Cần hàng đợi thread-safe → dùng `ConcurrentLinkedQueue`, không phải LinkedList.

---

## 8. Tóm tắt 1 dòng/ý
- Iterate = duyệt từng phần tử (for-each / for-index / Iterator).
- LinkedList = node nối 2 chiều, rải rác heap.
- get(i) O(n) thảm họa; addFirst O(1) thắng; iterate chậm vì cache miss.
- CPU đọc RAM theo cache line 64 byte → liền kề nhanh, rải rác chậm.
- ArrayList<Integer> mất lợi thế cache vì boxing (Integer rải rác); int[] thì thắng đậm.
- Thực tế: ArrayList 90%, deque → ArrayDeque, LinkedList đừng dùng.
