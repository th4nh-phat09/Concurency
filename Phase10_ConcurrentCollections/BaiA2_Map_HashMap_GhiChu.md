# Bài A.2 — Map & HashMap mổ bụng: Ghi chú đầy đủ

> Từ "Map là gì" → họ nhà Map → HashMap mổ bụng → race. Quên thì đọc lại.
>
> Liên quan: [BaiA2_HashMapRace.java](BaiA2_HashMapRace.java), [BaiA1_1_ArrayList_GhiChu.md](BaiA1_1_ArrayList_GhiChu.md), Bài 10 (ConcurrentHashMap), A.3 (Set = Map bỏ value).

---

## 0. Câu thần chú

> **HashMap = mảng hộc + hash chọn hộc → get/put O(1). Nhiều key cùng hộc → linked list (>8 → cây). Đầy 0.75 → resize gấp đôi. KHÔNG thread-safe: nhiều thread put → mất data; Java 7 còn treo (vòng tròn).**

---

# PHẦN 1: Map là gì?

> **Map = bảng tra cứu cặp `KEY → VALUE`.** Đưa key vào, lấy value ra.

- Lưu gì: tên→điểm, ID phòng→object, config key→giá trị...
- Ví von: **từ điển** (từ → nghĩa), **danh bạ** (tên → số đt).
- 2 luật: **KEY độc nhất** (put trùng key → đè value cũ); **VALUE trùng được**.
- ⚠️ Map **KHÔNG phải Collection** (nhánh riêng — không nằm dưới Collection).
- Liên hệ JS: `Map` Java ~ `new Map()` / `{}` của JS.
- Thao tác: `put`, `get`, `getOrDefault`, `remove`, `containsKey`, `size`; duyệt `entrySet()` / `keySet()`.

---

# PHẦN 2: Họ nhà Map

```
        Map (interface)
   ┌─────┼──────────────┐
HashMap  LinkedHashMap  TreeMap
```

| Con | Thứ tự duyệt | Tốc độ | Dùng khi |
|---|---|---|---|
| **HashMap** | loạn (theo hash) | O(1) | mặc định, 90% case |
| **LinkedHashMap** | nhớ thứ tự insert (hoặc access → **LRU cache**) | O(1) | cần giữ thứ tự |
| **TreeMap** | sort theo key (A→Z) | O(log n) | cần key sắp xếp / tìm khoảng |

→ Demo thực tế: bỏ cùng data `banana,apple,cherry,date` → HashMap `[banana,date,apple,cherry]` (loạn), LinkedHashMap `[banana,apple,cherry,date]` (insert), TreeMap `[apple,banana,cherry,date]` (sort).
→ 3 con này = 3 con của Set (HashSet/LinkedHashSet/TreeSet) bỏ value. Học Map xong Set khỏi học lại.

---

# PHẦN 3: HashMap mổ bụng (đứa phổ biến nhất)

## 3.1 Mảng hộc + Hash
```java
class HashMap { Node<K,V>[] table; int size; }   // mang 16 "hoc" mac dinh
class Node { K key; V value; int hash; Node next; }
```
- **Hash** = công thức biến KEY → 1 con số (`key.hashCode()`). Cùng key → luôn cùng số.
- `put`: `hash(key)` → số → `% 16` (thực ra `& (n-1)`) → ra **hộc nào** → cất vào hộc đó.
- `get`: `hash(key)` → cùng hộc → tới thẳng lấy. **O(1)** (không duyệt như List).
- Ví von: **tủ 16 ngăn**, hash = "nhìn mã hồ sơ tính bỏ ngăn số mấy". Lấy thì tính lại → mở thẳng ngăn đó.

## 3.2 Collision (đụng hộc)
- 2 key khác tính ra **cùng hộc** → nối thành **linked list** trong hộc đó (đó là để làm gì có con trỏ `next`).
- `get` trong hộc: duyệt list + dùng **`equals()`** so từng node. → Cần CẢ hashCode (tìm hộc) LẪN equals (so trong hộc).
- → **16 hộc chứa được HÀNG TRĂM key**, không phải 16 (mỗi hộc xếp chồng nhiều).

## 3.2b Treeify (Java 8+)
- Hộc **>8 node** → linked list dài → chậm O(n) → đổi thành **cây đỏ-đen** → O(log n).
- Hộc thưa lại (<6) → đổi về list. Hiếm xảy ra, là lưới an toàn.

## 3.3 Resize + Load factor 0.75
- **Load factor 0.75**: `số key > 0.75 × số hộc` (16→quá 12) → **resize gấp đôi hộc** (16→32→64).
- Resize = **rehash**: tạo mảng mới gấp đôi, **tính lại hộc cho TẤT CẢ key** (vì `%số_hộc` đổi), chuyển qua.
- Mục đích: giữ mỗi hộc ngắn → get/put luôn O(1).
- 0.75 = cân bằng RAM (load thấp tốn RAM) vs tốc độ (load cao hộc dài chậm).
- Ví von: tủ đầy → mua tủ to gấp đôi → xếp lại hết → mỗi ngăn lại ít.

---

# PHẦN 4: HashMap KHÔNG thread-safe (race)

## Chỗ bị race khi nhiều thread put
1. **`size++`** race → mất đếm (race Bài 2).
2. **Collision đè**: 2 thread thêm vào list 1 hộc → sửa `next` chen nhau → mất node.
3. **Resize đụng nhau** → mảng hộc corrupt (nguy hiểm nhất).

## ⭐ Vòng tròn Java 7 (bug huyền thoại)
- Java 7: resize chèn node vào **đầu** list (đảo ngược). 2 thread cùng resize → list nối thành **VÒNG TRÒN** (`A→B→A→B...`).
- Sau đó `get()` rơi vào hộc đó → **duyệt vô tận** → **CPU 100%, server treo** (không crash, chỉ đơ). Khác deadlock (CPU thấp).
- **Java 8+**: sửa rồi (giữ thứ tự) → hết treo, NHƯNG **vẫn mất data + size sai**.

## Demo (kết quả thực tế)
```
4 thread x 10000 put = 40000 (dung ra)
HashMap = ~27000-29000 (mat ~11000, moi lan khac)  -> race, mat data
ConcurrentHashMap = 40000 (luon dung)
```

## Fix: ConcurrentHashMap (Bài 10)
- Khóa **từng hộc riêng** (không khóa cả map) + CAS → nhiều thread put vẫn an toàn + nhanh.

---

# PHẦN 5: Soi con bắn cá 🐟
```java
private final Map<Integer, GameBanCa> worldMap = new ConcurrentHashMap<>();      // cross-thread
private final Map<String, Integer> peerToWorldMap = new ConcurrentHashMap<>();   // cross-thread
private final Map<String, Integer> requestCount = new HashMap<>();               // confined game loop
```
- `worldMap`, `peerToWorldMap`: handler + game loop **cùng đụng** → không confine được → **ConcurrentHashMap**.
- `requestCount`: chỉ game loop đụng (confined) → **HashMap thường** (nhanh hơn, an toàn vì 1 thread).

---

## TÓM TẮT 1 DÒNG/Ý
- Map = cặp key→value (như từ điển); key độc nhất; KHÔNG phải Collection.
- 3 loại: HashMap (loạn) / LinkedHashMap (insert/LRU) / TreeMap (sort).
- HashMap = mảng 16 hộc; hash(key) → chọn hộc → O(1).
- Collision → linked list trong hộc (>8 → cây); cần hashCode (hộc) + equals (so trong hộc).
- Load 0.75 → resize gấp đôi + rehash → giữ hộc ngắn.
- KHÔNG thread-safe: nhiều thread put → mất data; Java 7 còn treo (vòng tròn list).
- Fix: ConcurrentHashMap (khóa từng hộc + CAS) — Bài 10.
- Con bắn cá: worldMap = ConcurrentHashMap (cross-thread), requestCount = HashMap (confined).
