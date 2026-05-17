# Happens-Before — Chìa khóa Memory Visibility trong Java

> Ghi chú core về **happens-before** — khái niệm quan trọng nhất của Java Memory Model. Hiểu cái này = hiểu vì sao `volatile`, `synchronized`, `Atomic`, `Lock` đều "fix được visibility".
>
> Liên quan: Bài 6 (Memory Visibility), Bài 7 (volatile), Bài 8 (Atomic), Bài 9 (Lock).

---

## 1. Vấn đề cần khái niệm này

Bài 6 đã chỉ ra: thread A và thread B **không tự động thấy nhau**. Lý do:

- **CPU cache** riêng từng core, không tự sync với RAM.
- **JIT compiler** có thể hoist phép đọc ra ngoài loop, dùng cache vĩnh viễn.
- **Compiler reorder** lệnh nội bộ để tối ưu.

→ Cần 1 khái niệm để trả lời: **"lúc nào thấy, lúc nào không?"**

Java đưa ra: **happens-before**.

> Nó **không phải tool**, không phải syntax. Nó là **mối quan hệ logic** giữa 2 hành động — như "lời hứa" rằng thread sẽ thấy nhau.

---

## 2. Định nghĩa bằng đời thường

**Lời hứa giao kèo**:

> "Anh đi mua đồ xong (A) thì gọi điện cho tôi (B). Khi tôi nhận được điện (B), tôi **CHẮC CHẮN** đồ đã mua xong (A)."

→ **A happens-before B** = sau khi B xảy ra, mọi thay đổi A làm đã **"hoàn tất và thấy được"**.

**Quan trọng**: KHÔNG TỰ NHIÊN có happens-before. Phải có 1 trong các "lời hứa" được Java công nhận. Java có **6 quy tắc** tạo happens-before.

---

## 3. Quy tắc 1: Program Order (trong cùng 1 thread)

**Trong cùng 1 thread, code đứng trước happens-before code đứng sau.**

```java
int x = 1;        // (A)
int y = x + 1;    // (B) - chac chan thay x = 1
```

→ Đây là cảm giác "tuần tự" mà code Node.js của bạn quen.

⚠️ Lưu ý: compiler **CÓ THỂ** reorder lệnh nội bộ, nhưng phải đảm bảo **kết quả nhìn thấy giống như tuần tự** (gọi là "as-if-serial"). Người viết code không cần lo.

→ **Quy tắc này CHỈ áp dụng trong CÙNG 1 thread**. Ra ngoài thread → vứt hết.

---

## 4. Quy tắc 2: Monitor Lock (synchronized)

**`unlock(M)` happens-before mọi `lock(M)` của thread khác sau đó** — với cùng object `M`.

```java
static int x = 0;
static final Object lock = new Object();

// Thread T1
synchronized (lock) {
    x = 10;             // (A)
}                       // unlock o day

// Thread T2 (chay sau T1)
synchronized (lock) {   // lock o day
    System.out.println(x);   // (B) - chac chan thay x = 10
}
```

→ Khi T2 vào `synchronized` block của cùng `lock`, mọi update T1 làm trong block trước đó **được "publish"** ra cho T2.

→ Đây là lý do `synchronized` không chỉ chống race, mà còn **đảm bảo visibility**. **2 trong 1**.

---

## 5. Quy tắc 3: Volatile (CHÌA KHÓA Bài 7)

**Ghi 1 biến `volatile` happens-before mọi lần đọc biến đó sau đó (bởi thread khác).**

```java
static volatile boolean ready = false;

// Thread T1
ready = true;       // (A) - volatile write

// Thread T2
while (!ready) {}   // (B) - volatile read
// Sau day chac chan thay ready = true
```

→ Đây chính là cách **Bài 7** fix bug Bài 6.

**Cơ chế**: ghi volatile **đẩy mọi thứ trong cache xuống RAM**, đọc volatile **đọc lại từ RAM** (kèm memory barrier). Nên thread đọc thấy đúng ngay.

---

## 6. Quy tắc 4: Thread Start

**Mọi action TRƯỚC `t.start()` happens-before mọi action TRONG thread `t`.**

```java
int x = 100;                 // (A)
Thread t = new Thread(() -> {
    System.out.println(x);   // (B) - chac chan thay x = 100
});
t.start();                   // (C)
```

→ Khi bạn `start()` thread mới, mọi cài đặt làm trước đó đều **chuyển giao** sang thread con.

→ Cực kỳ tiện: bạn setup data trong main, start thread → thread mới thấy data đầy đủ.

---

## 7. Quy tắc 5: Thread Join

**Mọi action TRONG thread `t` happens-before action TRONG thread cha SAU `t.join()`.**

```java
int[] result = new int[1];

Thread t = new Thread(() -> {
    result[0] = doHeavyComputation();   // (A)
});
t.start();
t.join();   // (B)

System.out.println(result[0]);   // (C) - chac chan thay (A)
```

→ Đây là pattern **fork-join**: chạy 1 task song song, đợi nó xong, đọc kết quả → **không cần synchronized, không cần volatile** vì `join()` tự lo visibility.

→ Trong `Bai2_RaceCondition.java`: `t1.join(); t2.join();` rồi đọc `balance` → đọc được giá trị cuối cùng nhờ rule này (cho dù race condition vẫn xảy ra trong lúc chạy).

---

## 8. Quy tắc 6: Transitivity (TÍNH BẮC CẦU — CỰC KỲ QUAN TRỌNG)

**Nếu A happens-before B, và B happens-before C, thì A happens-before C.**

→ Tưởng tầm thường nhưng đây là **vũ khí mạnh nhất**. Nó cho phép **biến volatile "kéo theo" các biến non-volatile khác**.

### Ví dụ thực tế — Pattern "publish object an toàn"

```java
static int data;                        // KHONG volatile
static volatile boolean ready = false;  // CO volatile

// Thread T1
data = 42;          // (A) - non-volatile write
ready = true;       // (B) - volatile write

// Thread T2
if (ready) {        // (C) - volatile read, thay ready = true
    print(data);    // (D) - chac chan thay data = 42 ???
}
```

**Phân tích bằng quy tắc**:
- (A) HB (B) — Quy tắc 1 (program order trong T1)
- (B) HB (C) — Quy tắc 3 (volatile write HB volatile read)
- (C) HB (D) — Quy tắc 1 (program order trong T2)
- → **(A) HB (D)** nhờ transitivity!

→ Dù `data` KHÔNG volatile, T2 vẫn thấy đúng `data = 42`. **Volatile `ready` "kéo theo" visibility của `data`.**

→ Pattern này gọi là **"volatile piggyback"** — đăng ký 1 biến volatile làm "cờ phất", các biến khác đi nhờ. Cực kỳ hữu ích.

---

## 9. Áp dụng vào Bài 6 (bug) và Bài 7 (fix)

### Bài 6 — BUG

```java
static boolean stop = false;   // KHONG volatile, KHONG synchronized

// Main thread
stop = true;     // (A)

// Worker thread
while (!stop)   // (B)
```

**Phân tích**:
- (A) ở thread main, (B) ở thread worker → quy tắc 1 không áp dụng (khác thread).
- Không có `synchronized` → quy tắc 2 không áp dụng.
- Không có `volatile` → quy tắc 3 không áp dụng.
- Không có `start`/`join` boundary giữa A và B → quy tắc 4, 5 không áp dụng.
- → **KHÔNG có happens-before nào** → worker không bắt buộc thấy → BUG.

### Bài 7 — FIX

```java
static volatile boolean stop = false;   // CO volatile

// Main thread
stop = true;     // (A) - volatile write

// Worker
while (!stop)   // (B) - volatile read
```

**Phân tích**:
- Quy tắc 3 (Volatile): (A) happens-before (B).
- → Worker **chắc chắn thấy** `stop = true` → thoát loop.

---

## 10. Sơ đồ tổng kết — 6 cách tạo happens-before

```
       +-- Trong cung 1 thread --+
   1.  | Code truoc HB code sau  |  (Program Order)
       +-------------------------+

       +-- Synchronized -----------------------------+
   2.  | unlock(M) HB lock(M) cua thread khac sau   |
       +--------------------------------------------+

       +-- Volatile -------------------------------------+
   3.  | volatile write HB volatile read sau cua thread |
       |  khac (cung bien)                              |
       +------------------------------------------------+

       +-- Thread lifecycle -------------------+
   4.  | t.start()    HB action trong thread t |
   5.  | action trong thread t  HB t.join()    |
       +---------------------------------------+

       +-- Logic ----------------------------+
   6.  | A HB B, B HB C => A HB C            |  (Transitivity)
       +-------------------------------------+
```

---

## 11. Bonus — các tool khác cũng tạo happens-before

Ngoài 6 quy tắc cơ bản, các tool concurrency cao cấp **đều dựa trên** happens-before:

| Tool | Bài | Quy tắc HB tương đương |
|---|---|---|
| `AtomicInteger.set()` / `.get()` | Bài 8 | Tương đương volatile (set HB get) |
| `ReentrantLock.unlock()` / `.lock()` | Bài 9 | Tương đương Quy tắc 2 |
| `CountDownLatch.countDown()` / `.await()` | sau | countDown HB await return |
| `Semaphore.release()` / `.acquire()` | sau | release HB acquire |
| `BlockingQueue.put()` / `.take()` | Bài 11 | put HB take của cùng item |
| `ConcurrentHashMap.put()` / `.get()` | Bài 10 | put HB get của cùng key |
| `Future.get()` (sau khi task done) | Bài 14 | task action HB get return |

→ **Mọi tool concurrency của Java đều bảo đảm happens-before.** Đó là lý do dùng `ConcurrentHashMap` không cần thêm `volatile`, hay dùng `BlockingQueue` không cần `synchronized` cho data truyền qua.

---

## 12. Tóm gọn 5 dòng

1. **Happens-before là MỐI QUAN HỆ LOGIC**, không phải tool. Là "lời hứa" Java công nhận để 2 thread thấy nhau.
2. **KHÔNG TỰ NHIÊN có** — phải tạo bằng 1 trong 6 quy tắc (Program Order, Monitor Lock, Volatile, Thread Start, Thread Join, Transitivity).
3. **Volatile + Transitivity** là cặp bài trùng — biến volatile làm "cờ phất" kéo theo visibility cho các biến khác (volatile piggyback).
4. **Bài 6 không có quy tắc nào → bug. Bài 7 thêm volatile → áp dụng quy tắc 3 → fix.**
5. **Mọi tool concurrency cao cấp** (Atomic, Lock, BlockingQueue, ConcurrentHashMap, Future...) đều dựa trên happens-before bên dưới.

---

## 13. Khi nào cần áp dụng kiến thức này?

- **Đọc code multi-thread**: thấy biến shared → tự hỏi "có happens-before nào đảm bảo thread khác thấy không?"
- **Viết code multi-thread**: cần share data giữa thread → chọn tool phù hợp tạo happens-before (volatile, synchronized, Atomic, concurrent collection...).
- **Debug bug "không hiểu sao thread không thấy update"**: 99% là thiếu happens-before.
- **Performance tuning**: synchronized tốn hơn volatile, volatile tốn hơn final → chọn tool yếu nhất đủ dùng.
