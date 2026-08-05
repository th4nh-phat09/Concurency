# Comparable vs Comparator: Ghi chú (HỌC SAU — chưa ưu tiên)

> ⏸️ Đã giảng sơ, **để dành học kỹ SAU khi xong concurrency** (không nằm trong critical path). Note lại để khỏi quên.
> Dùng cho: TreeSet / TreeMap (sort), `Collections.sort()`.

---

## Vấn đề
TreeSet/TreeMap tự sort. Built-in (Integer, String) thì biết sort sẵn. Class TỰ TẠO → phải dạy nó sort kiểu gì. 2 cách:

## Cách 1: Comparable — thứ tự "mặc định" gắn TRONG class
```java
class Score implements Comparable<Score> {
    int points;
    @Override public int compareTo(Score other) {
        return Integer.compare(this.points, other.points);   // sort points tang dan
    }
}
```
- "Natural order" — gắn sẵn vào class, 1 class chỉ **1 cái**.
- Ví von: cách sắp xếp mặc định in sẵn trên tem sản phẩm.

## Cách 2: Comparator — luật sort truyền TỪ NGOÀI (linh hoạt)
```java
new TreeSet<>(Comparator.comparingInt((Score s) -> s.points).reversed());  // giam dan
new TreeSet<>(Comparator.comparing((Score s) -> s.player));                // theo ten
```
- Mang từ ngoài vào, **1 class có N Comparator** khác nhau.
- Ví von: luật sắp xếp riêng cho tình huống ("xếp theo giá", "theo tên").

## compareTo/compare trả về int
```
am  (<0): this DUNG TRUOC other (this nho hon)
0       : bang nhau
duong   : this DUNG SAU (this lon hon)
```
Mẹo: `a.compareTo(b)` ≈ `a - b`. a nhỏ → âm → a đứng trước.

## Khi nào dùng
| | Comparable | Comparator |
|---|---|---|
| Ở đâu | trong class (compareTo) | ngoài (truyền vào) |
| Số lượng | 1 (mặc định) | N (nhiều kiểu) |
| Dùng khi | class có 1 thứ tự tự nhiên | cần nhiều kiểu / ko sửa được class |

## Tóm tắt
- Comparable = thứ tự mặc định trong class; Comparator = luật sort từ ngoài, linh hoạt.
- Cho TreeSet/TreeMap/Collections.sort.
- compareTo: âm/0/dương = trước/bằng/sau.
