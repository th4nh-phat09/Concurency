# Phase 0.4 — JVM Memory: Ghi chú

> File này gom nội dung 0.4 (Heap, Stack, Metaspace ở góc độ JVM cụ thể) đã học qua chat — chưa có file `.java` demo (thuần lý thuyết nền). Đây là mảnh CUỐI CÙNG của Phase 0.
>
> Liên quan: [Bai0_3_Thread_GhiChu.md](Bai0_3_Thread_GhiChu.md) (Stack/Heap ở góc độ OS/Thread chung), [Bai0_5_ObjectLayout_GhiChu.md](Bai0_5_ObjectLayout_GhiChu.md) (Object layout, Pass-by-value chi tiết), [Bai0_BASE.md](Bai0_BASE.md) (JVM/JIT/Bytecode).

---

## 0. Câu thần chú

> **JVM chia bộ nhớ làm 3 khu: Heap (object + static field, chung mọi Thread), Stack (local var, riêng mỗi Thread), Metaspace (class metadata/bytecode).**

Câu hỏi gốc: Object nằm đâu? Local variable nằm đâu?

---

## 1. Ba khu vực bộ nhớ JVM

```
                    JVM MEMORY
   +----------------------------------------------+
   |  METASPACE (class metadata, bytecode)         |
   |  - class Player, class BanCaServer...         |
   +----------------------------------------------+
   |  HEAP (chung moi Thread)                      |
   |  - object new ra, gia tri static field        |
   +----------------------------------------------+
   |  Thread A Stack    | Thread B Stack            |
   |  (rieng, local var)| (rieng, local var)         |
   +----------------------------------------------+
```

### a) Heap
- Khu lớn nhất. NƠI DUY NHẤT chứa mọi `object` tạo bằng `new` (kể cả `String`, `ArrayList`, `Player`...).
- Cũng chứa **giá trị** của mọi static field (từ Java 8+).
- Đây chính là "Shared Heap" ở [0.3](Bai0_3_Thread_GhiChu.md) — mọi Thread cùng JVM đều thấy chung khu này.
- GC (Garbage Collector) dọn rác ở đây.

### b) Stack
- Mỗi Thread có 1 Stack RIÊNG (khớp 0.3).
- Mỗi lần gọi method → JVM đẩy thêm 1 **call frame** lên Stack đó, chứa local variable + reference (con trỏ) + tham số method.
- Method return → frame đó bị pop ra, tự dọn NGAY LẬP TỨC (không cần GC).

### c) Metaspace (thay "PermGen" thời Java 7 trở về trước)
- Chứa **metadata của class**: tên class, method signature, bytecode của method, định nghĩa static field...
- ⚠️ Phân biệt nhỏ dễ nhầm: **giá trị** static field → Heap. **Định nghĩa class** (class object, method bytecode) → Metaspace.
- Ít khi cần quan tâm, trừ bug `OutOfMemoryError: Metaspace` (thường do load quá nhiều class động — ClassLoader leak).

---

## 2. Trả lời thẳng 2 outcome của Phase 0

- ✔ **Object nằm đâu** → **Heap**, luôn luôn (dù tạo trong method nào, Thread nào).
- ✔ **Local variable nằm đâu** → **Stack** của Thread đang chạy method đó.
  - Riêng biến kiểu **object**: bản thân *reference* (con trỏ) nằm Stack, nhưng *object nó trỏ tới* nằm Heap — đúng bài Pass-by-value đã học kỹ ở [Bai0_5_ObjectLayout_GhiChu.md](Bai0_5_ObjectLayout_GhiChu.md).

---

## 3. Soi con bắn cá 🐟

Mỗi request/connection tới `BanCaServer` chạy trên 1 Thread:
- Thread đó có **Stack riêng** lo local variable xử lý request → an toàn 100%.
- Field như `worldMap`, `pendingPushAll` là static/instance field → nằm **Heap** → mọi Thread request khác đều thấy → đây là điểm phải canh me đồng bộ (`ConcurrentHashMap`, `ConcurrentLinkedQueue`).

---

## 4. Tóm tắt 1 dòng/ý

- JVM chia 3 khu: Heap (object + static field, chung), Stack (local var, riêng/Thread), Metaspace (class metadata/bytecode).
- Object luôn nằm Heap, dù tạo ở đâu.
- Local variable nằm Stack của Thread đang chạy; nếu là object thì chỉ reference nằm Stack, object thật vẫn ở Heap.
- Metaspace: giá trị static field ở Heap, nhưng định nghĩa class/method ở Metaspace — dễ nhầm.
- Game server: local var trong xử lý request → an toàn; field static/instance (`worldMap`...) → chung Heap → cần đồng bộ.

---

## ✅ PHASE 0 — COMPUTER FOUNDATION: HOÀN THÀNH

Đã học đủ 4 mục: 0.1 Computer Architecture, 0.2 Process, 0.3 Thread, 0.4 JVM Memory.

## 🎯 Kế tiếp: Phase 1 — Java Thread (Thread, Runnable, Callable, start/run, Lifecycle, Scheduler)
