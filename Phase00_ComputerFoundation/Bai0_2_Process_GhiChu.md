# Phase 0.2 — Process: Ghi chú

> File này gom nội dung 0.2 (Process, Process Memory, Virtual Memory, Process Isolation, PCB) đã học qua chat — chưa có file `.java` demo (thuần lý thuyết nền, chưa đụng code).
>
> Liên quan: [Bai0_1_ComputerArchitecture_GhiChu.md](Bai0_1_ComputerArchitecture_GhiChu.md) (CPU/RAM), tiếp theo học 0.3 Thread (Process vs Thread).

---

## 0. Câu thần chú

> **Process = 1 căn nhà riêng biệt, có tường bao (Virtual Memory) ngăn process khác đụng vào. Thread (0.3) thì sống CHUNG 1 căn nhà — đây là gốc rễ khác biệt giữa "process an toàn" và "thread dễ bug".**

Câu hỏi gốc: Vì sao process không truy cập bộ nhớ của nhau?

---

## 1. Process là gì

- **Process** = 1 chương trình đang chạy (Chrome, IntelliJ, game server Java).
- Mỗi process có vùng nhớ RAM **riêng biệt hoàn toàn** — không ai đụng vào ai, trừ khi cố tình dùng cơ chế đặc biệt (pipe, socket, shared memory segment) để nói chuyện xuyên process.

---

## 2. Virtual Memory — cơ chế tạo ra sự "riêng biệt" đó

Thực tế cả trăm process cùng chạy chung 1 thanh RAM vật lý — vậy làm sao "riêng biệt" được?

- OS **không** cho process nào thấy địa chỉ RAM thật. Mỗi process được cấp 1 dải "địa chỉ ảo" riêng — như thể nó sở hữu **toàn bộ RAM cho riêng nó**.
- OS giữ 1 **bảng dịch (page table)**: ánh xạ địa chỉ ảo của process A → địa chỉ RAM thật; địa chỉ ảo của process B → chỗ RAM thật KHÁC.

```
Process A (dia chi ao)        Process B (dia chi ao)
   0x1000 -----+                 0x1000 -----+
                \                             \
                 v                             v
        [Page Table cua OS] ---> RAM that (cho A)   RAM that (cho B, khac han)
```

→ 2 process dùng "cùng con số địa chỉ ảo" nhưng trỏ tới 2 chỗ RAM thật khác nhau — về mặt vật lý **không thể** đụng vào nhau.

---

## 3. Process Isolation

= hệ quả trực tiếp của Virtual Memory. Process A viết vào địa chỉ ảo của nó, dịch ra RAM thật ở chỗ chỉ A biết — Process B không có cách nào chạm tới đó, trừ khi OS chủ động cho phép (shared memory segment, IPC).

⭐ **Mấu chốt**: đây không phải do "code tử tế" mà là **phần cứng + OS ép buộc**.

---

## 4. PCB (Process Control Block)

= "hồ sơ lý lịch" OS giữ cho mỗi process:
- Process ID
- Trạng thái (đang chạy / đang đợi)
- Con trỏ tới bảng địa chỉ ảo (page table) của process đó
- Danh sách file đang mở, v.v.

Mỗi lần OS chuyển qua chạy process khác (context switch cấp process) → lưu/nạp lại PCB.

---

## 5. Bắc cầu sang Thread (0.3)

Thread khác Process ở chỗ: **nhiều Thread sống chung trong 1 Process** → dùng CHUNG 1 dải địa chỉ ảo đó, chung 1 Heap.

→ Đây là lý do **Thread có bug Race Condition/Visibility còn Process thì không** — 2 Process dù chạy song song, không bao giờ tự nhiên giẫm chân lên biến của nhau (khác Heap hoàn toàn); 2 Thread trong cùng Process thì CÓ (chung Heap).

---

## 6. Liên hệ Node.js

- `node app.js` chạy = 1 Process.
- `pm2` chạy 4 instance Node song song → 4 Process riêng biệt, mỗi cái vùng nhớ riêng, KHÔNG share biến trong RAM.
- → Đó là lý do phải dùng Redis/DB để share state giữa các instance (xem [KIEN_THUC_CAN_HOC.md](../KIEN_THUC_CAN_HOC.md) mục Distributed Concurrency — race lúc đó chuyển từ RAM sang tài nguyên chung bên ngoài).

---

## 7. Tóm tắt 1 dòng/ý

- Process = chương trình đang chạy, vùng nhớ riêng biệt hoàn toàn.
- Virtual Memory: mỗi process có địa chỉ ảo riêng, OS dịch qua page table ra RAM thật khác nhau.
- Process Isolation = hệ quả Virtual Memory, do phần cứng + OS ép buộc, không phải "code tử tế".
- PCB = hồ sơ OS giữ cho mỗi process (ID, trạng thái, page table...).
- Thread (0.3) khác Process: sống chung 1 Process → chung Heap → đây là gốc bug concurrency mà Process không có.
- Node.js multi-instance (pm2) = multi-process → không share RAM → phải dùng Redis/DB.

---

## 🎯 Kế tiếp: 0.3 — Thread (Program Counter, Stack, Shared Heap)
