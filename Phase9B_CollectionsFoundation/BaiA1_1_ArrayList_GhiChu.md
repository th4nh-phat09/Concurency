# Bài A.1.1 — List & ArrayList mổ bụng: Ghi chú

> Đi từ khái niệm List chung → ArrayList cụ thể → nội dung bài. Quên thì đọc lại.
>
> Liên quan: [BaiA1_1_ArrayList.java](BaiA1_1_ArrayList.java), [Bai0_5_ObjectLayout_GhiChu.md](../Phase00_ComputerFoundation/Bai0_5_ObjectLayout_GhiChu.md), A.1.2 (LinkedList).

---

## 0. Câu thần chú

> **ArrayList = `Object[]` + `size` + `modCount`. Đầy thì cấp mảng mới ×1.5 rồi copy qua. `get(i)` O(1), add cuối O(1) amortized, `add(0,x)`/remove giữa O(n) vì phải dời mảng.**

---

## 1. List là gì? (khái niệm chung)

- **`List`** = 1 **interface** trong họ Collection (Iterable → Collection → List). Liên hệ JS: `List` ~ `Array` của JS.
- Đặc điểm của List:
  1. **Có thứ tự** (giữ đúng thứ tự cu add vào).
  2. **Cho phép trùng lặp** (add "apple" 2 lần → có 2 cái).
  3. **Truy cập theo index** (`get(0)`, `get(1)`...).
- List chỉ là "hợp đồng" — có nhiều class **thực thi** (implements) nó, mỗi class làm theo cách khác:

| Class | Ruột | Khi nào dùng |
|---|---|---|
| **ArrayList** | mảng động | 90% trường hợp — mặc định chọn |
| **LinkedList** | node nối nhau | hiếm — khi cần addFirst/removeFirst nhiều (A.1.2) |
| Vector | như ArrayList nhưng synchronized | CŨ, lỗi thời, đừng dùng |
| Stack | kế thừa Vector | CŨ, dùng ArrayDeque thay |

→ Bài này mổ **ArrayList** (đứa dùng nhiều nhất).

---

## 2. ArrayList ruột là gì?

Bên trong chỉ là 1 mảng cứng + vài biến đếm:
```java
class ArrayList {
    Object[] elementData;  // mang that su chua data
    int size;              // dang co BAO NHIEU phan tu
    int modCount;          // dem so lan sua doi (cho Iterator - A.1.3)
}
```

---

## 3. size vs capacity (phân biệt cốt lõi)

| | Nghĩa |
|---|---|
| **size** | số phần tử **thực tế** đã add (vd 7) |
| **capacity** | độ dài mảng `elementData` **cấp sẵn** (vd 10), mặc định 10 |

→ Ví von: **khay trứng 10 hốc** (capacity), đang để 7 quả (size), còn 3 hốc trống.

---

## 4. Resize — khi mảng đầy

Add quá capacity → ArrayList "dọn nhà":
1. Cấp mảng MỚI to hơn: `newCap = oldCap + (oldCap >> 1)` = **×1.5** (`>>1` là chia 2).
2. Copy hết phần tử cũ qua (`Arrays.copyOf`).
3. Mảng cũ bỏ cho GC.

Capacity nhảy: **10 → 15 → 22 → 33 → 49 → 73 → 109 → 163 → 244 → ...**

---

## 5. Big-O

| Thao tác | Big-O | Vì sao |
|---|---|---|
| `get(i)` | **O(1)** | mảng → nhảy thẳng tới ô i |
| `add(x)` cuối | **O(1)** amortized | thường đặt vào ô trống; thỉnh thoảng resize O(n) |
| `add(0,x)` chèn đầu | **O(n)** mỗi lần ⚠️ | phải dời cả mảng qua phải 1 nấc |
| `remove(i)` giữa | O(n) | dời mảng lấp chỗ trống |

"Amortized" = trung bình O(1), thỉnh thoảng tốn O(n) lúc resize (vì resize cấp dư ra → các add sau lấp miễn phí).

---

## 6. Nội dung 2 demo trong file

### Demo 1: Capacity tracker (reflection)
- Dùng reflection đọc field private `elementData` → thấy capacity nhảy thật: 10→15→22→33→...
- 200 phần tử → resize 9 lần. Xác nhận công thức ×1.5.
- ⚠️ **Lưu ý chạy (Java 9+)**: reflection vào `java.util` bị module chặn → phải thêm cờ:
  ```
  java --add-opens java.base/java.util=ALL-UNNAMED BaiA1_1_ArrayList
  ```
  (production KHÔNG nên thọc reflection kiểu này — chỉ để học.)

### Demo 2: add cuối vs add(0,x) — 100k lần
- add cuối: ~4 ms (O(1) amortized).
- add(0,x): ~335 ms — **chậm ~84 lần!** (O(n²) tổng cộng).
- Vì mỗi `add(0,x)` dời cả mảng qua phải. Tổng `1+2+...+100000 ≈ 5 tỉ` thao tác copy.
- Ví von: chen người vào ĐẦU hàng → tất cả lùi 1 bước; thêm CUỐI hàng → không ai nhúc nhích.

---

## 7. Tips
1. Biết trước số lượng lớn → `new ArrayList<>(100000)` để khỏi resize nhiều lần.
2. Cần chèn/xóa đầu liên tục → đừng dùng ArrayList, dùng `ArrayDeque.addFirst()` (O(1)).

---

## 8. Soi con bắn cá 🐟
```java
private final List<GameBanCa> bancaWorlds = new ArrayList<>();
private final List<GameBanCa> worldPools  = new ArrayList<>();
private final List<BcBot> bots = new ArrayList<>();
```
- Thao tác chủ yếu: **duyệt** (iterate update từng world) + **add cuối** → ArrayList là đúng (nhanh, cache-friendly).
- Mấy list này comment "single-threaded, game loop only" → **thread confinement** → xài ArrayList thường được, không cần thread-safe.

---

## 9. Tóm tắt 1 dòng/ý
- List = interface (có thứ tự, cho trùng, index). ArrayList là impl dùng nhiều nhất.
- ArrayList = `Object[]` + size + modCount.
- size = phần tử thật; capacity = ô cấp sẵn (mặc định 10).
- Đầy → resize ×1.5 → copy qua mảng mới.
- get O(1), add cuối O(1) amortized, add(0,x)/remove giữa O(n).
- Biết size → cấp sẵn capacity; chèn đầu nhiều → ArrayDeque.
- Con bắn cá: ArrayList cho list world/bot (confined trong game loop).
