# Bài 4.5: Read-Modify-Write — Đọc-Sửa-Ghi

## Định nghĩa

**Read-Modify-Write (RMW)** = mẫu 3 bước: **ĐỌC** giá trị → **SỬA** (tính toán) → **GHI** lại.
Nếu 3 bước không liền mạch (thread khác chen vào giữa) → mất cập nhật.

Đây là **PATTERN GỐC** đứng sau nhiều bug Phase 4.

---

## RMW ẩn ở khắp nơi

| Code | 3 bước ẩn |
|------|-----------|
| `balance++` (4.1) | đọc balance → +1 → ghi |
| `cũ = balance; balance = cũ+100` (4.3) | đọc → +100 → ghi |
| `counter += n` | đọc counter → +n → ghi |

Tất cả **cùng bản chất**: khoảng hở giữa ĐỌC và GHI là chỗ race chen vào.
`balance++` chỉ là cách viết gọn của R-M-W — bên trong CPU vẫn 3 bước.

---

## Ví dụ đời thường

Đếm kho: nhân viên A đọc "còn 10 thùng" trên bảng, cùng lúc B cũng đọc "10".
A bán 1 → ghi "9". B nhập 1 → ghi "11" (dựa trên số 10 đã đọc).
→ Thực tế phải là 10, nhưng bảng ghi 11. Số của A mất.

---

## Vì sao tách riêng thành 1 bài?

Để thấy 4.1 / 4.3 **không phải 2 bug khác nhau** — chúng là **cùng 1 pattern RMW**.
Hiểu RMW = hiểu gốc, khỏi học vẹt từng ca.

## Fix (Phase 5+)

Biến 3 bước thành 1 thao tác atomic: `synchronized`, hoặc `AtomicInteger`
(dùng CAS — Compare-And-Swap, Phase 9).

## Mapping game server

Mọi `+=`, `++`, `--` trên state dùng chung (điểm, số đạn, HP) đều là RMW
→ phải `Atomic*` hoặc `synchronized`.
