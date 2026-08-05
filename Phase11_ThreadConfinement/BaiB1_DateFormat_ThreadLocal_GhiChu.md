# ThreadLocal qua ví dụ SimpleDateFormat: Ghi chú

> Bổ trợ cho [BaiB1_ThreadConfinement_GhiChu.md](BaiB1_ThreadConfinement_GhiChu.md). Demo: [BaiB1_DateFormatDemo.java](BaiB1_DateFormatDemo.java).

---

## 0. Câu thần chú

> **`SimpleDateFormat` KHÔNG thread-safe vì `parse()` ghi dần vào 1 "biến nháp" (Calendar) CHUNG. Cùng input vẫn sai vì biến nháp bị thread khác giẫm giữa chừng. Fix: `ThreadLocal<SimpleDateFormat>` → mỗi thread 1 cái riêng → biến nháp riêng.**

---

## 1. Ý tưởng demo (thí nghiệm kiểm chứng)

- Cho **8 thread** cùng `parse("2020-01-01")` nhiều lần.
- Dịch cùng 1 chuỗi cố định → đáp án **phải luôn** = ngày 2020-01-01.
- Đếm số lần ra **SAI / crash** (dùng `AtomicInteger sai` vì 8 thread cùng đếm → tránh race Bài 2).
- 2 chế độ: **dùng chung** 1 SimpleDateFormat vs **ThreadLocal**.
- Kết quả: dùng chung → ~20,000 lỗi (mỗi lần khác = non-deterministic). ThreadLocal → 0 lỗi.

## 2. ⭐ Vì sao cùng input `"2020-01-01"` vẫn ra SAI?

`parse()` KHÔNG phải hàm thuần (stateless) — nó **stateful**: ghi dần vào field `calendar` (lịch nháp) qua nhiều bước:
```
1. reset lich nhap
2. doc "2020" -> ghi nam = 2020
3. doc "01"   -> ghi thang = 1
4. doc "01"   -> ghi ngay = 1
5. calendar.getTime() -> doc lich nhap -> tao Date
```
→ Lịch nháp này là field **DÙNG CHUNG** (8 thread xài chung 1 SimpleDateFormat).

**Trace 2 thread:**
| Bước | Thread A | Thread B | Lịch nháp (CHUNG) |
|---|---|---|---|
| 1 | ghi năm=2020 | | năm=2020 |
| 2 | | reset (B bắt đầu) | **trống!** |
| 3 | ghi tháng=1 | | tháng=1 (năm bị xóa) |
| 4 | ghi ngày=1 | | tháng=1,ngày=1,năm=?? |
| 5 | getTime() đọc | | → ngày 1970 / rác / crash ❌ |

→ Input của A vẫn đúng, nhưng **B giẫm lịch nháp giữa chừng** → A ráp kết quả sai. **Lỗi ở biến nháp chung, KHÔNG phải input.**

Ví von: 2 người dùng chung 1 tờ giấy nháp tính toán. A viết 2020, B xóa giấy, A viết tiếp rồi đọc → thiếu năm → sai. Dù cùng phép tính.

## 3. Fix: ThreadLocal

```java
ThreadLocal<SimpleDateFormat> fmt =
    ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));
fmt.get().parse("2020-01-01");   // moi thread 1 SimpleDateFormat rieng -> lich nhap rieng
```
→ Mỗi thread 1 tờ nháp riêng → không giẫm → 0 lỗi. Vừa an toàn vừa nhanh (tái dùng, không khóa, không tạo mới mỗi lần).

## 4. ⭐ Khi nào dùng ThreadLocal — 2 NHÓM

### Nhóm 1: Mang "context" theo thread — khỏi truyền tham số xuyên suốt
- Nỗi đau: thông tin (user, request-id) cần ở tận sâu call stack → phải đèo tham số qua từng hàm (xấu).
- ThreadLocal: "dán" lên thread đầu request, `get()` ở bất kỳ đâu.
- Ca thật: Spring `SecurityContextHolder` (user), SLF4J `MDC` (request-id), Hibernate/Spring (transaction/connection).
- Ví von: bảng tên đeo ngực — khỏi giới thiệu lại ở mỗi phòng.

### Nhóm 2: Mỗi thread 1 OBJECT riêng (không thread-safe / tốn tạo)
- Nỗi đau: object không thread-safe (SimpleDateFormat) hoặc tốn tạo, không muốn khóa.
- ThreadLocal: mỗi thread 1 cái riêng → an toàn + nhanh (tái dùng, không khóa).
- Ca thật: `SimpleDateFormat`, `ThreadLocalRandom`, buffer tái dùng.
- Ví von: phát mỗi người 1 máy tính bỏ túi riêng.

### Dấu hiệu nhận biết
1. "Cần X khắp nơi trong 1 thread, X khác nhau giữa thread/request?" → Nhóm 1.
2. "Object không thread-safe / tốn tạo, muốn mỗi thread 1 cái khỏi khóa?" → Nhóm 2.

## 5. ⛔ Khi nào KHÔNG dùng
- Cần nhiều thread thấy CHUNG 1 giá trị → ThreadLocal sai (mỗi đứa bản riêng). Dùng Atomic/lock/ConcurrentHashMap.
- Truyền tham số dễ → cứ truyền (ThreadLocal làm data ẩn, khó lần).
- Thread pool mà quên `remove()` → memory leak.

## 6. Tóm tắt 1 dòng/ý
- parse() stateful (ghi vào lịch nháp chung) → cùng input vẫn sai khi đa luồng.
- Fix: ThreadLocal → mỗi thread 1 SimpleDateFormat riêng → 0 lỗi.
- Dùng ThreadLocal: (1) mang context theo thread, (2) mỗi thread 1 object riêng.
- Không dùng khi cần share chung; nhớ remove() trong thread pool.
