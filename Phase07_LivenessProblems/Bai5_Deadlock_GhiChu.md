# Bài 5 — Deadlock + Daemon thread: Ghi chú

> Quên thì đọc lại file này. Liên quan: [Bai5_Deadlock.java](Bai5_Deadlock.java), Bài 3 (synchronized), Bài 9 (ReentrantLock + tryLock).

---

## 0. Câu thần chú

> **Deadlock = nhiều thread mỗi đứa GIỮ 1 khóa, lại ĐỢI khóa mà đứa khác đang giữ → vòng tròn đợi nhau → kẹt vĩnh viễn. Không crash, không báo lỗi, chỉ TREO.**

Ví dụ đời thường: 2 ông cần cả **bút + tẩy**. A chộp bút trước rồi đợi tẩy; B chộp tẩy trước rồi đợi bút. Chộp cùng lúc → A ôm bút đợi tẩy, B ôm tẩy đợi bút → không ai nhả → ngồi đợi nhau tới già.

---

## 1. Bốn điều kiện Coffman (PHẢI ĐỦ CẢ 4 mới deadlock)

Deadlock chỉ xảy ra khi **đồng thời** thỏa cả 4. Thiếu **bất kỳ 1** cái → KHÔNG deadlock. → Muốn diệt deadlock = **phá 1 trong 4**.

| # | Điều kiện | Nghĩa | Trong demo chuyển tiền |
|---|---|---|---|
| 1 | **Mutual Exclusion** (loại trừ lẫn nhau) | 1 tài nguyên 1 lúc chỉ 1 thread giữ được | 1 lúc chỉ 1 thread khóa được Account A |
| 2 | **Hold and Wait** (giữ và đợi) | thread đang GIỮ 1 khóa mà còn ĐỢI xin khóa khác, không nhả cái đang giữ | T1 giữ A rồi còn đợi xin B |
| 3 | **No Preemption** (không giành lại được) | không ai cướp/giật khóa từ tay thread khác được, phải đợi nó tự nhả | không cướp được khóa A từ T1 |
| 4 | **Circular Wait** (đợi vòng tròn) | chuỗi thread đợi nhau tạo thành VÒNG: A đợi B, B đợi A (hoặc dài hơn) | T1 đợi B (T2 giữ), T2 đợi A (T1 giữ) → vòng |

### Phá từng điều kiện như thế nào?
- Phá (1) Mutual Exclusion → dùng tài nguyên không cần khóa độc quyền (vd dữ liệu immutable, hoặc Atomic). Thường khó/không khả thi.
- Phá (2) Hold-and-Wait → **`tryLock` có timeout** (Bài 9): xin khóa không được trong X giây thì NHẢ luôn cái đang giữ, thử lại sau. Hoặc: xin HẾT khóa cùng lúc (all-or-nothing), không được thì buông.
- Phá (3) No Preemption → lock cho phép interrupt / giật lại (phức tạp, ít dùng).
- Phá (4) Circular Wait → **Lock Ordering** ⭐ — dễ nhất, dùng nhiều nhất (xem mục 2).

---

## 2. Fix #1: Lock Ordering (phá Circular Wait) — DÙNG NHIỀU NHẤT

> **Luôn xin nhiều khóa theo MỘT thứ tự nhất quán trong toàn codebase** → không bao giờ tạo được vòng tròn.

```java
// Du chuyen A->B hay B->A, LUON khoa account ID NHO truoc
Account lock1 = from.id < to.id ? from : to;   // id nho
Account lock2 = from.id < to.id ? to : from;   // id lon
synchronized (lock1) {
    synchronized (lock2) {
        from.balance -= amount;
        to.balance   += amount;
    }
}
```

Vì mọi thread đều khóa theo thứ tự `1 → 2`, không đứa nào khóa ngược `2 → 1` → vòng tròn bất khả thi → hết deadlock. (Ví von: ai cũng lấy bút trước rồi mới tẩy → không ai kẹt.)

Quy tắc thực tế: chọn 1 tiêu chí sắp thứ tự ổn định (id, hashCode, tên...) và **áp dụng nhất quán mọi nơi cần >1 khóa**.

## 2b. Fix #2: tryLock có timeout (phá Hold-and-Wait) — học kỹ ở Bài 9
```java
if (lockA.tryLock(1, TimeUnit.SECONDS)) {
    try {
        if (lockB.tryLock(1, TimeUnit.SECONDS)) { ... }
        else { /* khong xin duoc B -> NHA A, thu lai */ }
    } finally { lockA.unlock(); }
}
```
→ Không đợi mãi → không bị kẹt cứng. Nhược: phải code retry, phức tạp hơn synchronized.

---

## 3. Daemon thread vs Non-daemon thread

> **JVM chỉ tắt khi MỌI thread non-daemon đã chết. Daemon thread thì JVM kệ — khi non-daemon cuối cùng chết, JVM thoát luôn và GIẾT mọi daemon đang chạy dở.**

| | Non-daemon (mặc định) | Daemon |
|---|---|---|
| JVM có đợi nó chết mới thoát? | **CÓ** | KHÔNG |
| Khi mọi non-daemon chết | — | bị JVM giết ngay, không thương tiếc |
| Dùng cho | việc chính (main, worker quan trọng) | việc nền phục vụ (GC, scheduler, log flusher, game loop nền) |

### Quy tắc BẮT BUỘC
- `new Thread(...)` mặc định là **non-daemon**. `main` cũng non-daemon.
- ⚠️ **Phải gọi `setDaemon(true)` TRƯỚC `.start()`** — sau khi start là ném `IllegalThreadStateException`.

```java
Thread t = new Thread(task);
t.setDaemon(true);   // TRUOC start
t.start();
```

### Vì sao demo deadlock cần set daemon?
- 2 thread deadlock **không bao giờ chết**. Nếu để non-daemon → JVM đợi chúng chết → **terminal treo mãi mãi**.
- Set `daemon = true` → JVM kệ chúng → khi `main` chạy xong (sau `join(3000)`) là JVM thoát luôn, terminal không treo. Demo deadlock mà vẫn quan sát được rồi thoát gọn.

### Cảnh báo về daemon
- Daemon bị giết **đột ngột** giữa chừng → không chạy nốt `finally`, không kịp đóng file/flush data. → **Đừng** để daemon làm việc quan trọng cần dọn dẹp (ghi DB, đóng kết nối).

### Soi con bắn cá 🐟
`BanCaServer` đặt game loop là **daemon**:
```java
serverThread.setName("server_" + port);
serverThread.setDaemon(true);     // game loop la thread nen
serverThread.start();
```
→ Khi process chính (SmartFox) tắt, không phải chờ game loop tự kết thúc — JVM dọn luôn.

---

## 4. Phát hiện deadlock trên production

- Triệu chứng: server "đơ", request không phản hồi, **nhưng CPU KHÔNG cao** (khác với infinite loop — cái đó CPU 100%). Vì thread deadlock chỉ nằm đợi, không tốn CPU.
- Lệnh vàng: `jstack <pid>` → nó tự dò và in:
  ```
  Found 1 deadlock.
  "T1" ... waiting to lock <0x...> held by "T2"
  "T2" ... waiting to lock <0x...> held by "T1"
  ```
- Hoặc dùng `jconsole` / `VisualVM` → tab Threads → "Detect Deadlock".

---

## 5. Phân biệt 3 anh em hay nhầm

| | Mô tả | CPU | Có tự thoát? |
|---|---|---|---|
| **Deadlock** | mỗi thread giữ 1 khóa, đợi khóa đứa kia → đứng im | thấp | KHÔNG, kẹt vĩnh viễn |
| **Livelock** | các thread cứ "nhường nhau" liên tục nhưng không ai tiến được (như 2 người né nhau ở hành lang, cứ bước cùng hướng mãi) | cao (bận rộn mà vô ích) | KHÔNG (về lý thuyết) |
| **Starvation** (đói khóa) | 1 thread mãi không được cấp khóa vì mấy thread khác toàn giành trước (vd thread priority thấp) | tùy | có thể, nếu may mắn được cấp |

---

## 6. Checklist phòng deadlock khi code

1. ✅ Cần >1 khóa? → **luôn lấy theo 1 thứ tự nhất quán** (lock ordering).
2. ✅ Giữ khóa càng **ngắn** càng tốt, làm xong nhả liền — đừng gọi method lạ/chậm khi đang giữ khóa.
3. ✅ Tránh gọi **code bên ngoài (callback)** khi đang giữ khóa (nó có thể lại đi xin khóa khác → vòng tròn).
4. ✅ Cân nhắc `tryLock` có timeout cho chỗ rủi ro (Bài 9).
5. ✅ Tốt nhất: thiết kế để **chỉ cần 1 khóa** (hoặc gom vào 1 thread — confinement) → không thể deadlock.

---

## 7. Tóm tắt 1 dòng/ý
- Deadlock = giữ khóa + đợi khóa chéo nhau → treo, không crash.
- 4 điều kiện Coffman: Mutual Exclusion + Hold-and-Wait + No Preemption + Circular Wait. Đủ 4 mới kẹt.
- Phá 1 trong 4 = hết deadlock. Dễ nhất: **Lock Ordering** (phá Circular Wait).
- Daemon thread: JVM kệ, set `setDaemon(true)` TRƯỚC `start()`; non-daemon: JVM đợi nó chết.
- Phát hiện: `jstack <pid>` → "Found 1 deadlock"; dấu hiệu: đơ mà CPU thấp.
