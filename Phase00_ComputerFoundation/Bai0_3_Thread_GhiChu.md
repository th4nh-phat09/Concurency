# Phase 0.3 — Thread: Ghi chú

> File này gom nội dung 0.3 (Thread, Program Counter, Stack, Shared Heap) đã học qua chat — chưa có file `.java` demo (thuần lý thuyết nền, chưa đụng code, code thật bắt đầu ở Phase 1).
>
> Liên quan: [Bai0_2_Process_GhiChu.md](Bai0_2_Process_GhiChu.md) (Process), [Bai0_5_ObjectLayout_GhiChu.md](Bai0_5_ObjectLayout_GhiChu.md) (Stack/Heap chi tiết ở góc độ JVM/object layout), tiếp theo 0.4 JVM Memory.

---

## 0. Câu thần chú

> **Thread = 1 luồng chạy độc lập (PC + Stack riêng) nhưng sống chung 1 Heap với các Thread khác cùng Process. MỌI bug concurrency xảy ra ở Shared Heap, KHÔNG BAO GIỜ ở Stack riêng.**

Câu hỏi gốc: Thread thực chất là gì?

---

## 1. Process vs Thread — ví von nhà máy

- **Process** (0.2) = cả 1 nhà máy, có tường bao riêng (Virtual Memory), không ai đụng vào ai.
- **Thread** = từng công nhân trong nhà máy đó — nhiều công nhân làm việc cùng lúc, nhưng CHUNG 1 nhà máy (chung tài nguyên, chung kho nguyên liệu = Heap).

---

## 2. 2 thứ mỗi Thread có RIÊNG dù sống chung Process

### a) Program Counter (PC)
- Mỗi Thread có 1 PC riêng — con trỏ trỏ tới dòng lệnh kế tiếp nó sẽ chạy.
- Ví von: mỗi công nhân có 1 tờ giấy ghi mình đang làm tới dòng nào.
- Nhờ vậy nhiều Thread chạy được các đoạn code khác nhau (hoặc cùng đoạn nhưng khác vị trí) mà không lẫn lộn.

### b) Stack riêng
- Đã học kỹ ở [Bai0_5_ObjectLayout_GhiChu.md](Bai0_5_ObjectLayout_GhiChu.md).
- Giữ local variable + call frame + reference (con trỏ).
- ⭐ Đây là lý do **local variable luôn an toàn 100%** dù bao nhiêu Thread — mỗi Thread đọc/ghi Stack của chính nó, không đụng Stack Thread khác.

---

## 3. Shared Heap — điểm khác biệt CHÍ MẠNG so với Process

Mọi Thread trong CÙNG 1 Process dùng **CHUNG 1 Heap**. Object `new` ra, static field, instance field — tất cả nằm trên Heap này, mọi Thread đều thấy và đụng vào được.

```
           PROCESS (1 nha may)
   +------------------------------------------+
   | Thread A          Thread B                |
   | PC: dong 5        PC: dong 12             |
   | Stack A (rieng)   Stack B (rieng)         |
   |    local var         local var            |
   |                                            |
   |         SHARED HEAP (chung ca 2)          |
   |         object, static field...           |
   +------------------------------------------+
```

---

## 4. Đây là gốc rễ MỌI bug concurrency

Race Condition ([Phase04](../Phase04_ConcurrencyProblems/)), Memory Visibility ([Phase08](../Phase08_JavaMemoryModel/)), Deadlock ([Phase07](../Phase07_LivenessProblems/)) — tất cả xảy ra ở tầng **Shared Heap**, KHÔNG BAO GIỜ ở Stack riêng của từng Thread.

So sánh ngược lại Process (0.2): Process KHÔNG có bug này vì mỗi Process có Heap riêng hoàn toàn (Virtual Memory cách ly) — không share với Process khác.

---

## 5. Liên hệ Node.js

- Node.js = 1 Process, chạy **1 Thread duy nhất** (event loop) → không có "Thread khác" để share Heap gây race → lý do JS code tuần tự thấy an toàn tự nhiên.
- Java mặc định tạo nhiều Thread (kể cả khi không tự tạo — GC thread, JIT compiler thread, Spring/SmartFox tự spawn ngầm) → nhiều Thread share Heap → phải luôn cảnh giác.

---

## 6. Tóm tắt 1 dòng/ý

- Thread = luồng chạy độc lập bên trong Process, công nhân trong 1 nhà máy.
- Riêng: Program Counter (dòng lệnh đang chạy) + Stack (local var, call frame).
- Chung: Heap (object, static/instance field) — mọi Thread cùng Process đều thấy.
- Local var (Stack) → an toàn 100%. Heap → cần đồng bộ nếu nhiều Thread đụng.
- Đây là lý do Thread có bug concurrency mà Process (0.2) không có.
- Node.js 1 Thread (event loop) → không bao giờ gặp bug này; Java multi-thread mặc định → phải cảnh giác.

---

## 🎯 Kế tiếp: 0.4 — JVM Memory (Heap, Stack, Metaspace)
