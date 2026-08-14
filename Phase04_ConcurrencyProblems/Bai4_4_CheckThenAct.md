# Bài 4.4: Check-Then-Act — Kiểm tra rồi mới làm

## Định nghĩa

**Check-Then-Act** = KIỂM TRA 1 điều kiện (check) rồi HÀNH ĐỘNG (act) dựa trên nó.
Bug: giữa lúc check và act, thread khác chen vào làm điều kiện **không còn đúng nữa**.

```
if (chưa có)      // CHECK
    tạo mới;      // ACT  <-- lúc này "chưa có" có thể đã sai
```

---

## Ví dụ đời thường

Đặt vé xem phim ghế A5:
- A xem "ghế A5 trống" → bấm đặt.
- B cũng xem "ghế A5 trống" (A chưa xong) → cũng bấm đặt.
→ 2 người cùng đặt 1 ghế. Check ("trống") đã cũ khi act ("đặt") xảy ra.

---

## Các biến thể hay gặp

- **Lazy init:** `if (instance == null) instance = new ...` → tạo 2 object.
- **Kiểm tra rồi thêm:** `if (!map.chứa(k)) map.put(k, v)` → tạo trùng.
- **Kiểm tra tồn tại file/ID rồi ghi** → ghi đè nhau.

Điểm chung: **check và act là 2 bước rời**, không phải 1.

---

## Liên hệ 4.6

Check-Then-Act chính là 1 dạng **Compound Operation** (thao tác ghép):
ghép "check" + "act" mà tưởng là 1 thao tác liền.

## Fix (Phase 5+)

Gộp check + act vào **cùng 1 khối** `synchronized`, hoặc dùng thao tác atomic gộp sẵn
(`putIfAbsent`, `compareAndSet` — học sau).

## Mapping game server

`if (!worldMap.containsKey(id)) worldMap.put(id, player)` → 2 thread cùng qua check
→ ghi đè player. Fix: khối `synchronized` bao cả 2, hoặc `putIfAbsent` (Phase 10).
