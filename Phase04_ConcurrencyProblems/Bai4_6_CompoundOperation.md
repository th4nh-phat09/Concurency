# Bài 4.6: Compound Operation — Thao tác ghép

## Định nghĩa

**Compound Operation** = GHÉP nhiều thao tác (mỗi cái có thể đã atomic) thành 1 logic.
→ Tổng thể **VẪN KHÔNG atomic**, vì thread khác chen vào giữa các bước.

> Từng bước an toàn KHÔNG có nghĩa là ghép lại an toàn.

---

## Ví dụ trong code

"Lấy phần tử cuối list" = 2 bước ghép:
```
int last = list.size() - 1;   // bước 1
list.get(last);               // bước 2  <-- size có thể đã đổi
```
Giữa 2 bước, thread khác `remove()` → `size` giảm → `get(last)` văng `IndexOutOfBounds`.

Dù `size()` và `get()` **mỗi cái riêng lẻ** chạy đúng, **ghép** lại thì hở.

---

## Ví dụ đời thường

Chuyển khoản = 2 thao tác ghép: **trừ tài khoản A** + **cộng tài khoản B**.
Mỗi thao tác riêng có thể đúng, nhưng nếu hệ thống chết **giữa 2 bước**
→ A mất tiền, B chưa nhận. Phải gộp thành 1 "giao dịch" nguyên khối.

---

## Quan hệ với các bài khác

Compound Operation là **khái niệm bao trùm**:
- **Check-Then-Act** (4.4) = compound "check" + "act".
- **Read-Modify-Write** (4.5) = compound "read" + "modify" + "write".

Cùng gốc: **nhiều bước rời → có khoảng hở → thread khác chen vào.**

## Fix (Phase 5+)

Gộp toàn bộ chuỗi bước vào **cùng 1 khối** `synchronized` → thành 1 thao tác nguyên khối
(atomic), không ai chen giữa được.

## Mapping game server

`if (list.size() > 0) list.get(0)` hoặc "kiểm tra đủ đạn rồi bắn rồi trừ đạn"
= compound → phải bọc chung 1 khối lock.
