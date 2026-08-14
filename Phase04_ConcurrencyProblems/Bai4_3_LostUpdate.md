# Bài 4.3: Lost Update — Cập nhật bị mất

## Định nghĩa

**Lost Update** = 2 thread cùng đọc 1 giá trị cũ, cùng tính, rồi cùng ghi đè lên nhau
→ **1 bản cập nhật bị ghi đè mất**.

Đây là **hậu quả** nhìn từ góc "kết quả", còn 4.1 (Race Condition) nhìn từ góc "`++` là 3 bước".
Cùng 1 con bug, 2 cách gọi tên.

---

## Diễn tiến (balance = 0, mỗi thread +100)

```
Thread A: đọc balance = 0
Thread B: đọc balance = 0   <-- vẫn còn CŨ, A chưa ghi
Thread A: ghi 0 + 100 = 100
Thread B: ghi 0 + 100 = 100  <-- đè lên, mất cập nhật của A
```

Đúng phải 200. Ra 100. Cập nhật của A **bay hơi**.

---

## Ví dụ đời thường

2 nhân viên cùng sửa 1 file Google Doc bản **offline**:
- Cả 2 tải bản gốc (10 dòng).
- A thêm dòng → lưu (11 dòng).
- B thêm dòng khác → lưu đè (11 dòng, nhưng là bản của B).
→ Sửa của A mất sạch. Đó là Lost Update.

---

## Gốc rễ

Nằm trong mẫu **Read-Modify-Write** (4.5): đọc giá trị → tính → ghi lại.
Khoảng hở giữa ĐỌC và GHI là chỗ thread khác chen vào làm giá trị đã đọc thành cũ.

## Fix (Phase 5+)

Gộp đọc + ghi thành 1 khối atomic: `synchronized`, hoặc `AtomicInteger` (Phase 9).

## Mapping game server

Cộng điểm: `int cũ = player.score; player.score = cũ + điểm;` qua 2 thread
→ mất điểm. Fix: `AtomicInteger score` + `score.addAndGet(điểm)`.
