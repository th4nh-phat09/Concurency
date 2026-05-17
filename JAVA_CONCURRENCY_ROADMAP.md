# Java Concurrency — Lộ trình học từ zero (v2 — đã redesign)

## Context về người học

- **Trình độ**: Fresher, từ Node.js sang Java. Quen code tuần tự (gọi API → đợi response → xử lý tiếp). Chưa có khái niệm gì về thread, process, concurrency.
- **Kiến thức hiện tại**: Biết Map là cặp key-value (từ Node.js). Chưa hiểu HashMap, ConcurrentHashMap, hay bất kỳ concurrent class nào trong Java.
- **Codebase thực tế**: Đang làm game server (Java + SmartFoxServer + Spring Boot + PostgreSQL). Codebase có dùng: `ConcurrentHashMap`, `AtomicInteger`, `AtomicLong`, `ReentrantLock`, `volatile`, `ScheduledExecutorService`, `ConcurrentLinkedQueue`. Nhưng chưa hiểu tại sao dùng, chỉ note lại.
- **Mục tiêu**: Hiểu concurrency từ gốc để đọc hiểu codebase và làm việc tốt hơn. Không cần lý thuyết nặng — học qua code chạy được, thấy kết quả.
- **Ngôn ngữ**: Giải thích bằng tiếng Việt, comment code bằng tiếng Việt KHÔNG dấu (tránh lỗi encoding terminal Windows).

---

## Kiến thức nền cần giải thích TRƯỚC khi code

### Process vs Thread
- **Process** = 1 app đang chạy (Chrome, IntelliJ, game server). Mỗi process có vùng nhớ riêng.
- **Thread** = 1 luồng thực thi BÊN TRONG process. Nhiều thread trong cùng process DÙNG CHUNG bộ nhớ (shared memory). Đây là nguồn gốc mọi bug concurrency.
- **Node.js insight**: Node.js mặc định 1 thread (event loop) → đó là vì sao bạn chưa từng gặp bug concurrency. Java thì mặc định nhiều thread.

### Concurrency vs Parallelism
- **Concurrency** = nhiều task "tiến triển" cùng lúc, có thể xen kẽ trên 1 CPU core (1 đầu bếp đảo 3 món).
- **Parallelism** = nhiều task chạy THẬT SỰ đồng thời trên nhiều CPU core (3 đầu bếp 3 món).
- Cả 2 trường hợp đều có vấn đề như nhau: shared memory → race condition.

### Tại sao code tuần tự không bị bug?
- 1 thread = 1 đường thẳng, không ai chen vào giữa.
- 2+ thread = giành nhau shared data → bug.
- `counter++` thực ra là 3 bước: ĐỌC → CỘNG → GHI. Thread khác chen vào giữa → mất data.

### Map cơ bản (cho người Node.js)
- Map = key-value, giống `new Map()` hoặc `{}` trong JS.
- Java có nhiều loại Map: `HashMap`, `TreeMap`, `LinkedHashMap`, `ConcurrentHashMap`...
- `HashMap` = nhanh, KHÔNG thread-safe. `ConcurrentHashMap` = nhiều thread vẫn an toàn.
- Quy tắc đơn giản: 1 thread → HashMap. Nhiều thread → ConcurrentHashMap.

---

# 🗺️ Lộ trình 15 bài

## 📦 Phần 1: Hiểu vấn đề

### ✅ Bài 1: Thread cơ bản — Tạo và chạy thread
**File**: `Bai1_ThreadBasic.java`
- Tạo thread bằng `Runnable` + `new Thread(runnable, "ten")`
- `.start()` (tạo thread mới) vs `.run()` (chạy trên thread hiện tại — bug fresher)
- `.join()` để đợi thread con xong (giống `await` JS)
- Quan sát: output xen kẽ, thứ tự non-deterministic

### ✅ Bài 2: Race Condition — Bug kinh điển
**File**: `Bai2_RaceCondition.java`
- 2 thread cùng `balance++` 1 triệu lần → kết quả < 2 triệu
- `++` thực ra là 3 bước CPU → thread chen vào giữa → mất update
- Chạy nhiều lần → kết quả khác nhau → non-deterministic
- Có lần ra "đúng" → nguy hiểm: test pass không nghĩa code đúng

### ✅ Bài 3: synchronized — Cách fix đơn giản nhất
**File**: `Bai3_Synchronized.java`
- `synchronized (lockObject) { ... }` = "khóa cửa phòng", chỉ 1 thread vào
- `lockObject` là gì, vì sao cần (cho phép nhiều khóa cho nhiều việc)
- Cùng lock → block lẫn nhau. Khác lock → KHÔNG block (bug fresher hay mắc)
- `synchronized` method (lock ngầm là `this`)
- Trade-off: đúng nhưng chậm. Khóa càng nhỏ càng tốt.

---

## 📦 Phần 2: Đào sâu cơ chế (CỐT LÕI)

### Bài 4: Shared State & Critical Section
**File**: `Bai4_SharedState.java`
**Câu hỏi**: Cái gì cần khóa, cái gì KHÔNG cần?
- **Local variable** trong method → an toàn 100%, mỗi thread có **stack riêng**.
- **Instance field / static field** → shared trên heap, cần đồng bộ nếu nhiều thread truy cập.
- **Tham số method primitive** → an toàn (pass by value).
- **Tham số method object** → 2 thread có thể thấy CÙNG 1 object → không an toàn.
- Demo: 1000 thread cùng gọi 1 method có local var `int x` → không bao giờ bị race condition. Cùng method nhưng dùng instance field → bug ngay.
- **Bài học**: chỉ shared state mới cần đồng bộ. Khóa thừa = chậm vô lý.

### Bài 5: Deadlock — Khi 2 thread khóa lẫn nhau
**File**: `Bai5_Deadlock.java`
**Câu hỏi**: Lock có nguy hiểm gì không? Có thể nào lock mà chương trình kẹt cứng?
- Demo cổ điển: chuyển tiền giữa 2 tài khoản. T1 khóa A → muốn khóa B. T2 khóa B → muốn khóa A. → KẸT VĨNH VIỄN.
- Cách phát hiện: dùng `jstack` xem thread state.
- **3 cách tránh deadlock**:
  1. **Lock ordering** — luôn khóa theo cùng thứ tự (vd: id nhỏ trước id lớn)
  2. **tryLock với timeout** — không khóa được thì bỏ, không đợi mãi
  3. **Tránh lock nhiều thứ cùng lúc** — design lại để chỉ cần 1 lock
- Demo: fix deadlock bằng lock ordering.

### Bài 6: Memory Visibility — Vì sao thread không thấy thay đổi
**File**: `Bai6_MemoryVisibility.java`
**Câu hỏi**: Thread A set `flag = true`, thread B chạy `while (!flag)` → vì sao B chạy mãi mãi không thoát?
- Nguyên nhân: **CPU cache**. Mỗi CPU core có cache riêng. Thread A ghi vào cache của core 1, thread B đọc từ cache của core 2 → không thấy nhau.
- Thêm vấn đề: **JIT compiler** có thể tối ưu vòng lặp, cache giá trị `flag` vào register → không bao giờ đọc lại từ RAM.
- Demo: tạo 1 thread loop `while (!stop)`, main set `stop = true` sau 1s → thread con vẫn chạy mãi mãi (CPU 100%).
- Đây là **happens-before relationship** — thiết lập "thấy nhau" giữa các thread.
- Setup cho Bài 7.

### Bài 7: volatile — Fix visibility (KHÔNG fix atomicity)
**File**: `Bai7_Volatile.java`
- Thêm `volatile` vào biến `stop` → thread con thấy ngay → thoát loop.
- `volatile` đảm bảo **mỗi lần đọc/ghi đều đi qua RAM**, không cache trong register/CPU cache.
- **CỰC KỲ QUAN TRỌNG**: `volatile` KHÔNG fix race condition. `volatile int x; x++` VẪN bị race vì `++` là 3 bước.
- **Khi nào dùng volatile**:
  1. Flag boolean (vd `volatile boolean running`)
  2. Reference được swap nguyên con (vd `volatile Config config = newConfig`)
  3. Single-write-multi-read pattern
- **Khi nào KHÔNG đủ**: cộng/trừ/đếm → dùng `AtomicInteger` (Bài 8)
- Trong codebase: `volatile boolean running` để báo thread dừng.

---

## 📦 Phần 3: Tools tốt hơn synchronized

### Bài 8: AtomicInteger & CAS — Cộng trừ không cần lock
**File**: `Bai8_AtomicInteger.java`
- Lấy lại Bài 2: thay `int balance` bằng `AtomicInteger balance`
- `balance.incrementAndGet()` = atomic ++ (1 bước, không thể bị chen)
- So sánh 3 cách: `int` (sai), `synchronized` (đúng, chậm), `AtomicInteger` (đúng, NHANH)
- Benchmark: AtomicInteger thường nhanh hơn synchronized **5-10 lần**.
- Giải thích **CAS (Compare-And-Swap)**: "đọc giá trị cũ, tính giá trị mới, ghi NẾU giá trị cũ chưa bị ai đổi, nếu bị đổi thì thử lại". Lock-free!
- Methods: `get()`, `set()`, `incrementAndGet()`, `addAndGet(n)`, `compareAndSet(expect, update)`
- Trong codebase: `AtomicInteger idCount` để tạo ID unique cho mỗi entity.
- Cũng học sơ `AtomicLong`, `AtomicBoolean`, `AtomicReference`.

---

## 📚 Phần Phụ A: Java Collections & Heap Internals (chèn giữa Bài 8 và Bài 9)

> **Lý do chèn**: User là fresher từ Node.js, khi gặp `synchronizedList`/`ArrayList` ở Bài 8 nhận ra mơ hồ về cách collection hoạt động trên heap, cách resize, hashing, ... Tinh thần "học cho tới nơi tới chốn" để khi đến Bài 10 (`ConcurrentHashMap`) đã có nền vững.
>
> **Phạm vi**: List + Set + Map cơ bản. SKIP: Queue/Deque (sẽ chạm ở Bài 11), Stream API (học sau khi xong concurrency).

### A.0: Heap, Stack, Object Layout & Reference (chat-only)
**Không có file demo** — thuần khái niệm + hình vẽ ASCII.
- Stack vs Heap revisit (mở rộng từ Bài 4) — lần này có sơ đồ object layout
- Object trên heap = **header** (mark word + class pointer) + **fields**
- Reference = "địa chỉ con trỏ" tới object trên heap (8 byte trên 64-bit JVM)
- **Primitive vs Reference**: `int` = 4 byte ngay trong stack/field. `Integer` = reference đến object trên heap. Autoboxing = tạo object mới (recap bug Bài 4).
- **Pass-by-value (LUÔN)**: kể cả với object, Java pass địa chỉ theo value. Reassign tham số trong method KHÔNG đổi biến gọi. Bẫy fresher kinh điển.
- **Garbage collection brief**: object hết reference → GC dọn. Liên hệ Node.js: V8 cũng có GC.

### A.1: List family — `ArrayList`, `LinkedList`
**File**: `BaiA1_ListInternals.java`
- **`ArrayList`** mổ bụng:
  - Bên trong là `Object[] elementData` + `int size` + `capacity` (mặc định 10).
  - `add()` khi đầy → **resize**: `Arrays.copyOf` qua mảng mới gấp **1.5x**, mảng cũ cho GC.
  - Phép tính big-O: `get(i)` O(1), `add` cuối O(1) amortized, `add` giữa O(n), `remove` O(n).
- **`LinkedList`**: doubly-linked node, `get(i)` O(n), `addFirst`/`addLast`/`removeFirst`/`removeLast` O(1).
- Khi nào dùng cái nào? (90% case là `ArrayList`)
- **Iterator + `ConcurrentModificationException`** — fail-fast là gì, vì sao xảy ra trong cả single-thread (sửa list khi đang iterate).
- **Demo race**: 4 thread cùng `add` vào `ArrayList` shared → quan sát: corrupt array, exception, mất phần tử. So với `Collections.synchronizedList` → an toàn nhưng chậm.

### A.2: Set family + equals/hashCode + Comparable/Comparator
**File**: `BaiA2_SetInternals.java`
- **`HashSet`**: bên trong xài `HashMap`, không thứ tự, `add`/`contains` O(1) avg.
- **`LinkedHashSet`**: thứ tự = thứ tự insertion.
- **`TreeSet`**: tự động sort (cần `Comparable` hoặc `Comparator`), red-black tree, O(log n).
- **Hợp đồng `equals`/`hashCode`** — cực kỳ quan trọng:
  - Nếu `a.equals(b)` thì `a.hashCode() == b.hashCode()` (BẮT BUỘC).
  - Quên override `hashCode` → `HashSet` chứa **trùng lặp ngầm**, `contains` không tìm được.
- **`Comparable<T>`** vs **`Comparator<T>`**:
  - `Comparable` = "natural order" của class (vd `String`, `Integer` đã có sẵn).
  - `Comparator` = thứ tự tùy biến truyền từ ngoài (vd `TreeSet<>(Comparator.comparingInt(...))`)
- **Demo**: `Player` class quên override `hashCode` → `HashSet<Player>` chứa 2 player giống nhau. Override → fix.

### A.3: Map family — `HashMap` mổ bụng
**File**: `BaiA3_MapInternals.java`
- **`HashMap`** kiến trúc:
  - Bên trong là `Node<K,V>[] table` (mặc định 16 bucket), mỗi bucket là 1 linked list.
  - Hash function: `hash(key) = key.hashCode() ^ (key.hashCode() >>> 16)` rồi `& (table.length - 1)`.
  - **Collision** (2 key cùng bucket) → linked list. Java 8+: linked list dài >8 → **treeify** thành red-black tree (O(log n) thay vì O(n)).
  - **Load factor 0.75**: khi `size > 0.75 * capacity` → resize gấp 2x, **rehash** tất cả entry.
- **`LinkedHashMap`**: nhớ thứ tự (insertion hoặc access — dùng làm **LRU cache** thuần Java).
- **`TreeMap`**: sort key, O(log n).
- **Vì sao `HashMap` KHÔNG thread-safe**:
  - Java 7 trở về trước: 2 thread đồng thời resize → linked list bị nối thành **vòng tròn** → `get` next sau đó vào **infinite loop** (CPU 100%). Bug kinh điển toàn ngành.
  - Java 8+: không infinite loop nữa nhưng vẫn mất data, sai size.
- **Demo race**: 4 thread cùng `put` 10000 entry vào `HashMap` chung → quan sát data sai, có thể treo. Đặt nền cho **Bài 10 (`ConcurrentHashMap`)** sau Bài 9.

---

## 📦 Phần 3 (tiếp): Tools tốt hơn synchronized

### Bài 9: ReentrantLock — Lock linh hoạt
**File**: `Bai9_ReentrantLock.java`
- Khi `synchronized` không đủ:
  - `tryLock()` — thử lock, không được thì bỏ qua
  - `tryLock(timeout)` — đợi tối đa X giây
  - `lockInterruptibly()` — có thể bị interrupt khi đang đợi
  - **Fair lock** — đảm bảo FIFO (thread đến trước được phục vụ trước)
  - **Condition** — wait/signal kiểu mới (thay cho `wait/notify` cổ)
- **Pattern bắt buộc**: `lock.lock(); try { ... } finally { lock.unlock(); }` — unlock PHẢI trong finally.
- "Reentrant" = 1 thread có thể lock lại nhiều lần (nested call → đếm count).
- Demo ATM: dùng tryLock để tránh đợi mãi.
- Trong codebase: `ReentrantLock lockFund` bảo vệ profits map.

---

## 📦 Phần 4: Concurrent Collections

### Bài 10: HashMap broken + ConcurrentHashMap
**File**: `Bai10_ConcurrentHashMap.java`
- 4 thread cùng put 10,000 entry vào `HashMap` → CRASH hoặc mất data hoặc CPU 100% (infinite loop).
- Thay bằng `ConcurrentHashMap` → OK, an toàn, vẫn nhanh.
- Giải thích bên trong (lúc này đã có nền tảng): HashMap = mảng hộc + linked list. Khi resize, link bị nối thành vòng → infinite loop. ConcurrentHashMap khóa từng hộc → an toàn.
- Demo các method đặc biệt:
  - `putIfAbsent(k, v)` — atomic put nếu chưa có
  - `computeIfAbsent(k, func)` — lazy init, tạo value nếu chưa có
  - `merge(k, v, fn)` — atomic update (vd: đếm số lần player bắn)
- Tại sao KHÔNG dùng `if (!map.containsKey(k)) map.put(k,v)` → vẫn race condition vì 2 bước tách rời.
- Trong codebase: `peerToWorldMap`, `BanCaServer.updateCCU` dùng computeIfAbsent.

### Bài 11: BlockingQueue & Producer-Consumer Pattern
**File**: `Bai11_BlockingQueue.java`
**Câu hỏi**: Thread A muốn gửi data cho Thread B xử lý — pattern chuẩn là gì?
- **Producer-Consumer pattern**: kinh điển trong system multi-thread.
- `BlockingQueue` = queue **tự động block**:
  - `.put(item)` — nếu queue đầy thì ĐỢI cho đến khi có chỗ
  - `.take()` — nếu queue rỗng thì ĐỢI cho đến khi có data
  - Khác `ConcurrentLinkedQueue` ở chỗ: queue thường dùng `.poll()` trả null nếu rỗng → phải tự loop
- Loại phổ biến: `LinkedBlockingQueue`, `ArrayBlockingQueue`
- Demo: producer thread gen data 100 cái, 3 consumer thread xử lý song song.
- Áp dụng: log queue, task queue, message queue, request queue.
- Trong codebase: `pendingPushAll` queue — handler push, game loop poll ra broadcast.

---

## 📦 Phần 5: Modern Concurrency (cách production code thật sự dùng)

### Bài 12: ExecutorService & Thread Pool
**File**: `Bai12_ExecutorService.java`
**Câu hỏi**: Vì sao production code KHÔNG BAO GIỜ `new Thread()` thủ công?
- Tạo thread mới TỐN tài nguyên (~1MB stack mỗi thread + setup OS).
- Server xử lý 1000 request/giây mà mỗi request `new Thread()` → sập máy.
- **Thread Pool** = pool sẵn N thread, tái sử dụng → submit task → 1 thread rảnh sẽ chạy.
- API: `Executors.newFixedThreadPool(n)`, `newCachedThreadPool()`, `newSingleThreadExecutor()`
- Submit task: `executor.submit(runnable)` hoặc `executor.submit(callable)`
- **NHỚ shutdown**: `executor.shutdown()` — không gọi thì JVM không tắt được.
- Demo: pool 4 thread chạy 100 task. Quan sát chỉ có 4 thread chạy luân phiên.
- Trong codebase: hầu hết framework (Spring, SmartFoxServer) dùng Executor bên trong.

### Bài 13: ScheduledExecutorService — Hẹn giờ và lặp lại
**File**: `Bai13_ScheduledExecutor.java`
- `Executors.newScheduledThreadPool(2)` — pool chuyên schedule
- `schedule(task, delay, unit)` — chạy 1 lần sau delay
- `scheduleAtFixedRate(task, init, period, unit)` — lặp lại mỗi period (cứng theo timeline)
- `scheduleWithFixedDelay(...)` — đợi task xong + delay rồi chạy tiếp (mềm)
- Khác biệt fixedRate vs fixedDelay (rất hay nhầm).
- Demo: mô phỏng game server flush jackpot mỗi 5 giây.
- Trong codebase: `scheduler.schedule(() -> fakeFlushJackpot(...))`

### Bài 14: CompletableFuture — Async/Await kiểu Java (BONUS sướng cho dân JS)
**File**: `Bai14_CompletableFuture.java`
**Câu hỏi**: Có cách nào viết code async sạch như Promise của JS không?
- `CompletableFuture` = Promise của Java. Có `.thenApply()`, `.thenCompose()`, `.thenCombine()` y như `.then()` JS.
- Tạo: `CompletableFuture.supplyAsync(() -> goiAPI())`
- Chain: `.thenApply(x -> x.toUpperCase()).thenAccept(System.out::println)`
- Combine: `cf1.thenCombine(cf2, (a, b) -> a + b)` — đợi cả 2 xong
- All: `CompletableFuture.allOf(cf1, cf2, cf3)` — đợi tất cả
- Any: `anyOf(...)` — đợi đứa đầu tiên xong
- Demo: gọi 3 API song song (giả lập sleep), tổng hợp kết quả → thay vì 3s tuần tự chỉ mất ~1s.
- Đây là cách modern Java code (Spring Reactor, Vert.x, Netty) dựa trên.

---

## 📦 Phần 6: Tổng hợp

### Bài 15: Mini Game Server Simulation
**File**: `Bai15_MiniGameServer.java`
- Mô phỏng mini game server kết hợp TẤT CẢ:
  - `ConcurrentHashMap<String, Integer>` — player scores
  - `AtomicInteger` — đếm tổng request, atomic ID
  - `BlockingQueue` — message queue handler ↔ game loop
  - `ReentrantLock` — bảo vệ jackpot pool (cần `tryLock` với timeout)
  - `ExecutorService` — pool xử lý request
  - `ScheduledExecutorService` — flush jackpot, in stats định kỳ
  - `volatile boolean running` — flag dừng server
  - `CompletableFuture` — gọi giả lập DB async
- 3 player thread giả lập gửi request liên tục
- 1 game loop thread tiêu thụ message queue
- 1 scheduler thread in stats mỗi 2s
- Quan sát đầy đủ tool concurrency phối hợp.

---

## Cách dùng tài liệu này

1. Đưa file này cho Claude Code trong VS Code.
2. Bảo: "Tạo Bài N theo lộ trình này" → Claude Code sẽ tạo file, giải thích, chạy.
3. Sau khi hiểu bài N, bảo: "Tạo Bài N+1" → tiếp tục.
4. Có thắc mắc gì thì hỏi ngay tại bài đó.
5. Mỗi bài nên CHẠY và ĐỌC OUTPUT trước khi qua bài tiếp.
6. Mỗi bài có phần "Thử nghiệm gợi ý" — làm để hiểu sâu hơn.

---

## Changelog

- **v2** (lần update này): Tách thành 6 phần. Thêm 5 bài mới: Shared State (4), Deadlock (5), Memory Visibility (6), ExecutorService (12), CompletableFuture (14). Đổi `ConcurrentLinkedQueue` thành `BlockingQueue` (modern hơn). Đổi thứ tự để hiểu **vấn đề trước, tool sau**.
- **v1**: 10 bài gốc.
