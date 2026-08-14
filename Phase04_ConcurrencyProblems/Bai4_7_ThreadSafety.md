# Bài 4.7: Thread Safety — Tổng kết Phase 4

## Thread Safety là gì?

Một đoạn code / object **thread-safe** = nhiều thread chạy đồng thời vẫn cho kết quả **đúng**, không cần người gọi tự thêm lock.

> Định nghĩa gọn: chạy 1 thread đúng thế nào, chạy N thread vẫn đúng y vậy.

---

## Bản đồ Phase 4 — cùng 1 con bug nhìn từ nhiều góc

| # | Tên | Góc nhìn | Câu thần chú |
|---|-----|----------|--------------|
| 4.1 | Race Condition | Kết quả phụ thuộc thứ tự thread chen nhau | "chạy nhiều lần ra khác nhau" |
| 4.2 | Data Race | 2 thread đụng cùng biến, ≥1 ghi, không đồng bộ | "thiếu happens-before" |
| 4.3 | Lost Update | Hậu quả: 1 bản cập nhật bị ghi đè mất | "update bay hơi" |
| 4.4 | Check-Then-Act | Check xong, act dựa trên check đã cũ | "if rồi làm — hở ở giữa" |
| 4.5 | Read-Modify-Write | **Pattern gốc**: đọc → sửa → ghi không liền mạch | "khoảng hở R→W" |
| 4.6 | Compound Operation | Ghép nhiều bước atomic ≠ atomic tổng | "từng bước an toàn, ghép thì không" |

**Insight xuyên suốt**: 4.1/4.3/4.5 là *cùng một thứ* (RMW hở). 4.4/4.6 là *cùng một thứ* (thao tác ghép hở). Gốc chung: **có khoảng hở giữa các bước mà thread khác chen vào được.**

---

## Checklist đọc code phát hiện bug (outcome của Phase)

Nhìn 1 đoạn code, hỏi 3 câu:

1. **Có shared mutable state không?** (static / instance field / object dùng chung). Không có → an toàn, khỏi lo.
2. **Có ≥1 thread GHI không?** Toàn đọc → an toàn.
3. **Thao tác có phải R-M-W hoặc Check-Then-Act không?** (`++`, `+=`, `if(chưa có) tạo`, `size()` rồi `get()`...). Có → **cần đồng bộ** (Phase 5 trở đi).

Đủ 3 điều kiện → có bug tiềm ẩn.

---

## Mapping codebase game server

- `balance++`, `score += diem` trong `BanCaServer` → RMW → phải `AtomicInteger` hoặc `synchronized`.
- `if (!worldMap.containsKey(id)) worldMap.put(id, ...)` → Check-Then-Act → dùng `putIfAbsent` (atomic) thay vì tự check.
- Đọc-rồi-ghi trên cùng player state qua 2 thread → Lost Update → confine về 1 thread (game loop) hoặc lock.

---

## Kế tiếp → Phase 5: Synchronization

Biết bug rồi, giờ **vá**: `synchronized` biến nhóm bước hở thành **1 khối atomic** — thread khác không chen vào giữa được nữa.
