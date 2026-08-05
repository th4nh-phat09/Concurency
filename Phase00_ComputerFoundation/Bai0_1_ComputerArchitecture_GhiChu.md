# Phase 0.1 — Computer Architecture: Ghi chú

> File này gom nội dung 0.1 (CPU/Core/Register/Cache/RAM/Instruction Cycle) đã học qua chat — chưa có file `.java` demo (thuần lý thuyết nền, chưa đụng code).
>
> Liên quan: [Bai0_BASE.md](Bai0_BASE.md) (Bytecode/JVM/JIT), [Bai0_5_ObjectLayout_GhiChu.md](Bai0_5_ObjectLayout_GhiChu.md) (Heap/Stack), `Phase08_JavaMemoryModel/Bai6_MemoryVisibility_GhiChu.md` (nơi CPU Cache gây bug thật).

---

## 0. Câu thần chú

> **CPU giống người thợ làm việc cực nhanh, chỉ theo lệnh viết sẵn từng bước. Register/Cache/RAM/Ổ đĩa là các "tầng kho đồ" xa dần người thợ — càng gần càng nhanh nhưng càng nhỏ.**

---

## 1. CPU, Core, và việc làm song song

- **CPU** = bản thân người thợ (chip xử lý).
- **Core** = 1 người thợ độc lập bên trong CPU, làm việc song song được với các Core khác. CPU 4-core = 4 người thợ cùng làm trong 1 xưởng.
- Đây là gốc rễ của **Concurrency thật (parallelism)**: nhiều Core → nhiều Thread chạy THẬT sự đồng thời (khác với 1 Core chia lát thời gian giả lập song song).

---

## 2. Instruction Cycle — CPU làm việc thế nào

Mỗi lệnh CPU chạy qua đúng 3 bước:

```
Fetch (lấy lệnh từ RAM) → Decode (dịch lệnh đó là gì) → Execute (thực thi)
```

Rồi lặp lại cho lệnh kế tiếp.

→ Liên hệ **Race Condition** (`Phase04_ConcurrencyProblems/Bai2_RaceCondition.java`): `counter++` là 3 bước (read → add → write) ở tầng Java, nhưng thực ra mỗi bước đó CPU cũng chạy qua trọn 1 chu trình Fetch-Decode-Execute riêng — càng nhiều bước, càng nhiều khe hở để thread khác chen vào giữa.

---

## 3. Bộ nhớ phân tầng — khoảng cách Register → Cache → RAM → Ổ đĩa

Người thợ có nhiều "kho đồ" ở khoảng cách khác nhau: túi áo (nhanh nhất, nhỏ nhất) → kệ sát người → kệ phòng → phòng khác → kho ngoài xưởng → nhà kho cách xa (chậm nhất, to nhất).

Quy đổi ra đời thường (1 CPU cycle ≈ 1 giây) để cảm nhận độ chênh lệch tốc độ:

| Tầng | Thời gian thật (CPU cycle) | Quy đổi đời thường (1 cycle = 1 giây) | Dung lượng cỡ |
|---|---|---|---|
| **Register** | ~1 cycle | 1 giây (lấy đồ trong túi áo) | vài chục byte |
| **Cache L1** | ~4 cycle | 4 giây (đưa tay lấy trên kệ sát người) | ~32-64 KB |
| **Cache L2** | ~12 cycle | 12 giây (đi vài bước lấy trên kệ phòng) | ~256KB-1MB |
| **Cache L3** | ~40 cycle | 40 giây (đi qua phòng khác lấy) | vài MB, share cho cả CPU |
| **RAM** | ~200 cycle | ~3-4 phút (lái xe ra kho ngoài xưởng) | GB |
| **SSD** | ~100,000-500,000 cycle | vài ngày | vài trăm GB - TB |
| **HDD** | ~10,000,000+ cycle | vài tháng | TB |

**Bài học**: càng gần CPU (Register/Cache) thì càng nhanh nhưng càng nhỏ và **càng riêng tư** (mỗi Core có Cache L1/L2 riêng, chỉ L3 mới share). Đây chính là lý do tồn tại bug **Memory Visibility** — 2 Core có 2 bộ Cache khác nhau, ghi vào Cache của mình trước, chưa chắc Core kia thấy ngay.

---

## 4. Liên hệ concurrency — vì sao tầng này quan trọng

- **Mỗi Core có Cache riêng** → Core A ghi giá trị vào Cache của A, Core B đọc Cache của B → không thấy nhau → phải có cơ chế "đồng bộ" (flush xuống RAM chung hoặc báo cho nhau) → xem tiếp **Phase 8.3 Cache Coherence (MESI)** (roadmap, chưa học) — cơ chế phần cứng để các Core Cache đồng bộ với nhau.
- Khoảng cách RAM (~200 cycle so với Register ~1 cycle) giải thích vì sao CPU/compiler luôn cố "giữ" giá trị càng gần Register càng tốt (JIT hoist — xem [Bai0_BASE.md](Bai0_BASE.md) Tầng 6b) — nhanh cho 1 thread, nhưng gây bug Visibility khi có thread khác đổi giá trị sau lưng.

---

## 5. Tóm tắt 1 dòng/ý

- CPU = người thợ, Core = thợ độc lập chạy song song thật.
- Instruction Cycle: Fetch → Decode → Execute, lặp lại — mỗi bước Java (`++`) thật ra chứa nhiều chu trình CPU nhỏ hơn.
- Bộ nhớ phân tầng: Register (1 cycle) → L1 (4) → L2 (12) → L3 (40) → RAM (200) → SSD/HDD (hàng trăm nghìn-triệu cycle). Càng gần CPU càng nhanh càng nhỏ càng riêng.
- Mỗi Core có Cache riêng → gốc rễ bug Memory Visibility, cần cơ chế đồng bộ (MESI ở tầng phần cứng, `volatile`/`synchronized` ở tầng Java).

---

## 🎯 Kế tiếp: 0.2 — Process (Virtual Memory, PCB, Process vs Thread)
