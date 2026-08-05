# Bài 2 — Mutable Object vs Immutable Object

## Roadmap

Thuộc [A.RoadMap.md](../A.RoadMap.md):

- 3.4 Mutable Object
- 3.5 Immutable Object

Bài trước: [Bai1_SharedState_GhiChu.md](Bai1_SharedState_GhiChu.md).
Bài liên quan: [BAi4_SHARED_MEMORY.md](BAi4_SHARED_MEMORY.md) mục 7 (Ba loại tính chất shared trên heap).

---

## 1. Ví dụ đời thường

**Mutable** — cuốn sổ tay chung của cả nhóm: ai cũng cầm được cây bút, ai cũng viết đè lên trang chung. 2 người viết cùng lúc → chữ chồng lên nhau, mất chữ.

**Immutable** — tấm bảng khắc đá: khắc xong là XONG, không ai sửa được nữa. Muốn nội dung khác → khắc 1 tấm đá MỚI, không đục sửa tấm cũ. Bao nhiêu người cùng đọc tấm đá đó cùng lúc cũng không sao — đọc không làm hỏng gì cả.

---

## 2. Mutable Object là gì?

Object có field **không final**, có method cho phép thay đổi giá trị field SAU KHI đã tạo.

```java
class DiemMutable {
    int x, y;
    void diChuyen(int dx, int dy) { x += dx; y += dy; } // SUA duoc
}
```

Nếu 2 thread cùng cầm reference tới CÙNG 1 `DiemMutable` và cùng gọi `diChuyen()` — race condition y hệt bài `balance++` ở [Bai2_RaceCondition.java](../Phase04_ConcurrencyProblems/Bai2_RaceCondition.java): `x += dx` là đọc-cộng-ghi, không atomic.

---

## 3. Immutable Object là gì?

Object có TẤT CẢ field là `final`, gán đúng 1 lần trong constructor, **không có method nào sửa field** sau đó.

```java
class DiemImmutable {
    final int x, y;
    DiemImmutable(int x, int y) { this.x = x; this.y = y; }
    DiemImmutable diChuyenToi(int dx, int dy) {
        return new DiemImmutable(x + dx, y + dy); // TAO OBJECT MOI, khong sua object cu
    }
}
```

`diChuyenToi()` trông giống "di chuyển" nhưng thực chất **tạo ra 1 object hoàn toàn mới**, object gốc (`this`) không hề bị đụng tới.

`String` trong Java chính là ví dụ immutable kinh điển: `"abc".toUpperCase()` không sửa chuỗi gốc, nó trả về chuỗi MỚI `"ABC"`.

---

## 4. Vì sao Immutable an toàn tuyệt đối?

Race condition cần 2 điều kiện: **shared** (nhiều thread cùng cầm ref) + **mutable** (có thể sửa). Immutable object triệt tiêu điều kiện thứ 2 ngay từ gốc — dù bao nhiêu thread cùng đọc 1 object immutable, không ai sửa được nó, nên không bao giờ có race, **không cần lock, không cần đồng bộ gì cả**.

Đây là lý do roadmap liệt kê Immutable là 1 trong các "cách né race" — xem [BAi4_SHARED_MEMORY.md](BAi4_SHARED_MEMORY.md) mục 8 (Quy tắc vàng): "Đừng mutable" là 1 trong 3 chiến lược chính.

---

## 5. Bằng chứng qua code (Bai2_Mutable_vs_Immutable.java)

| Phần | Object | 50 thread × 1000 lần | Kết quả |
|---|---|---|---|
| 1 | `DiemMutable` chung, gọi `diChuyen()` không lock | cùng SỬA | Sai — mất update (x, y < 50000 mong đợi) |
| 2 | `DiemImmutable` chung, chỉ đọc / tạo object mới | cùng ĐỌC | Luôn đúng — object gốc (5,5) không hề đổi |

---

## 6. So với Node.js

Node.js hay khuyến khích dùng `const` + object literal mới thay vì mutate object cũ (Redux, React state đều theo triết lý này) — vì cùng lý do: object không đổi thì không sợ ai đọc thấy state "nửa vời" giữa lúc đang sửa. Java Records (từ Java 16, roadmap này dùng JDK 11 nên chưa có) chính là cách gọn để khai báo immutable class.

---

## 7. Sai lầm phổ biến

### Sai lầm 1: Tưởng có `final` trên field object là immutable

```java
final List<Integer> list = new ArrayList<>();
list.add(1); // VAN sua duoc noi dung ben trong!
```

`final` chỉ khóa **reference** (không gán lại `list = ...` được), KHÔNG khóa NỘI DUNG bên trong object. Muốn thật sự immutable phải dùng `List.of(...)` hoặc `Collections.unmodifiableList(...)`.

### Sai lầm 2: Immutable object chứa field là mutable object khác

```java
final class Diem {
    final int[] toaDo; // final chi khoa REFERENCE, mang ben trong VAN sua duoc: toaDo[0] = 99
}
```

Immutable "thật" phải đảm bảo mọi field bên trong cũng immutable (hoặc không public trực tiếp reference đó ra ngoài).

### Sai lầm 3: Tưởng gọi method trên immutable object là nó tự đổi

```java
diemGoc.diChuyenToi(1, 1); // KHONG gan lai bien -> ket qua bi VUT DI, diemGoc khong doi
```

Phải gán: `diemGoc = diemGoc.diChuyenToi(1, 1);` — và lúc này biến `diemGoc` trỏ sang OBJECT MỚI, object cũ không hề bị sửa.

---

## 8. Mapping với game server

```text
Player object co field x, y thay doi lien tuc (vi tri di chuyen)   -> MUTABLE, can dong bo neu nhieu thread dung
Cau hinh game (GameConfig: soTien, tyLeThang...) doc luc start server, khong doi -> hop IMMUTABLE
```

Nếu 1 object cấu hình được load 1 lần và chỉ đọc suốt vòng đời server, khai báo nó immutable (`final` field, không setter) giúp khỏi cần lock khi nhiều thread cùng đọc — nhanh hơn và an toàn hơn `synchronized`.

---

## 9. Trade-off

| Cách | Ưu | Nhược |
|---|---|---|
| Mutable + lock | Sửa tại chỗ, tiết kiệm bộ nhớ | Cần đồng bộ, chậm hơn, dễ quên lock ở 1 chỗ nào đó |
| Immutable | Không cần lock, an toàn tuyệt đối khi đọc | Mỗi lần "sửa" phải tạo object mới → tốn bộ nhớ hơn nếu sửa liên tục |

---

## 10. Chạy bài

```bash
java Phase03_SharedMemory/Bai2_Mutable_vs_Immutable.java
```

---

## 11. Cần nhớ

```text
Mutable   = field sua duoc sau khi tao -> nhieu thread cung sua = race
Immutable = field final, khong sua duoc -> nhieu thread cung doc = KHONG BAO GIO race
final field object chi khoa REFERENCE, KHONG khoa NOI DUNG ben trong object do
"sua" immutable = tao object MOI, khong dung object cu
```

---

## 12. Tự nghịch

1. Bỏ `synchronized`/lock ra khỏi phần 1 nếu đã có, thử tăng `N_THREAD`/`N_LOOP` xem race rõ hơn không.
2. Thử thêm `void setX(int x)` vào `DiemImmutable` (phá field `final`), xem còn immutable đúng nghĩa không.
3. Viết thử 1 class `final int[] mang` — chứng minh `final` không ngăn được `mang[0] = 99`.
