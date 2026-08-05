# Java Concurrency Learning Project

Dự án học Java Concurrency từ zero theo lộ trình trong [A.RoadMap.md](A.RoadMap.md) (roadmap chuẩn, chia theo Phase). Kiến thức ngoài scope (Distributed Concurrency, System Design) xem [KIEN_THUC_CAN_HOC.md](KIEN_THUC_CAN_HOC.md).

## Người học

- Fresher, background Node.js, mới chuyển sang Java.
- Đang làm việc trên codebase game server thực tế (Java + SmartFoxServer + Spring Boot + PostgreSQL) có dùng `ConcurrentHashMap`, `AtomicInteger`, `AtomicLong`, `ReentrantLock`, `volatile`, `ScheduledExecutorService`, `ConcurrentLinkedQueue` — nhưng chưa hiểu sâu.
- Mục tiêu: hiểu concurrency từ gốc để đọc/sửa được codebase thực tế.

## Quy tắc khi viết code và giải thích

1. **Ngôn ngữ giải thích**: Tiếng Việt, gần gũi, dễ hiểu. Liên hệ với Node.js khi có thể (ví dụ: `HashMap` ~ `Map` của JS).
2. **Comment trong code**: Tiếng Việt **KHÔNG dấu** (tránh lỗi encoding khi chạy terminal Windows). Ví dụ: `// dem so lan tang bien`.
3. **Code phải chạy được**: Mỗi bài là 1 file `.java` standalone, có `main`, in output rõ ràng ra console.
4. **Output có giải thích**: In ra console kèm giải thích (ví dụ: `System.out.println("Ket qua = " + balance + " (dung phai la 2000000)");`).
5. **Mỗi bài giải 1 câu hỏi cụ thể** — không nhồi nhiều khái niệm vào 1 bài.
6. **Cấu trúc file**: Mỗi Phase có 1 folder riêng `PhaseNN_TenPhase/` (vd `Phase05_Synchronization/`). Tên file giữ nguyên style cũ (`Bai3_Synchronized.java`, `BaiA2_SetInternals.java`...) — file mới thuộc Phase nào thì tạo trong folder Phase đó.

## Cấu trúc thư mục hiện tại

```
Phase00_ComputerFoundation/     — Computer/JVM foundation, heap/stack
Phase01_JavaThread/             — Thread cơ bản, start/run, lifecycle
Phase03_SharedMemory/           — Shared state, critical section
Phase04_ConcurrencyProblems/    — Race Condition, Data Race vs Race Condition
Phase05_Synchronization/        — synchronized
Phase07_LivenessProblems/       — Deadlock
Phase08_JavaMemoryModel/        — Memory Visibility, volatile
Phase09_LockFreeProgramming/    — AtomicInteger, CAS, Atomic family
Phase9B_CollectionsFoundation/  — ArrayList/LinkedList/Iterator/equals-hashCode/Comparable (non-concurrent, nền cho Phase 10)
Phase10_ConcurrentCollections/  — Iterator race, HashMap race
Phase11_ThreadConfinement/      — Thread Confinement, ThreadLocal
```

Phase chưa có folder (chưa học tới): Phase 02, 06, 12–19 — xem [A.RoadMap.md](A.RoadMap.md) để biết nội dung, tạo folder khi bắt đầu học.

## Quy trình học

1. Người dùng nói: "Tạo Phase N.x" (hoặc gọi theo tên cũ "Bài N") → tạo file trong đúng folder Phase, giải thích từng đoạn, hướng dẫn cách chạy.
2. Chạy thử, đọc output, hiểu rồi mới qua mục tiếp theo.
3. Có thắc mắc thì hỏi ngay tại chỗ đó — KHÔNG bỏ qua kiến thức nền.

## Khi giải thích khái niệm mới

- **Trước khi code**: giải thích khái niệm bằng ví dụ đời thường (tủ lạnh, ATM, hàng người xếp...) trước khi vào syntax Java.
- **Sau khi code**: chỉ ra mapping về codebase game server thực tế của user (`fishshooting-extension-4`, `BanCaServer.java`).
- **Trade-off**: luôn nói rõ ưu/nhược của mỗi tool (synchronized chậm hơn AtomicInteger, ReentrantLock phức tạp hơn synchronized nhưng linh hoạt hơn...).
- **KHÔNG nhảy cóc/thiếu khung tổng quan**: LUÔN đi "X là gì → họ/family tổng quan → đi sâu chi tiết". User rất nhạy với việc bị phang thẳng internals trước khi đặt khung cảnh.

## Môi trường

- OS: Windows 11
- Shell: Bash (Unix syntax) — dùng forward slash trong path
- Java JDK 11 đã cài (`javac` + `java` chạy được). JDK 21 cần riêng khi học Phase Virtual Threads.

## Cách chạy file Java

**Cách ưu tiên (single-file mode, Java 11+) — KHÔNG tạo `.class`:**
```bash
java Phase05_Synchronization/Bai3_Synchronized.java
```

Cách cổ điển (tạo `.class`, dùng khi cần — vd reflection `--add-opens`):
```bash
cd Phase05_Synchronization
javac Bai3_Synchronized.java   # bien dich -> tao file .class
java Bai3_Synchronized         # chay (KHONG co duoi .java)
```

⚠️ **ĐỪNG TRỘN 2 cách**: nếu đã `javac` ra `.class` cũ rồi sửa `.java` mà chạy `java X` (không `.java`) → chạy nhằm `.class` CŨ → lú. Ưu tiên xài `java X.java` thuần, không để rác `.class`.

---

## 📊 Tiến độ học (map theo Phase của A.RoadMap.md)

### ✅ Phase 0-1: Computer Foundation + Thread — HOÀN THÀNH
- **Thread cơ bản** — `Phase01_JavaThread/Bai1_ThreadBasic.java`
  - `Runnable` (task), `new Thread(task, "ten")`, `.start()` vs `.run()`, `.join()`
  - Insight: thứ tự thread non-deterministic, OS quyết định. Main thread mặc định có sẵn, chỉ tạo thêm khi `.start()`. Framework (Spring, SmartFox) tự tạo nhiều thread ngầm.
  - `Bai1b_StartVsRun.java`: demo riêng phân biệt `.start()` vs `.run()` bằng cách in tên thread chạy task.

### ✅ Phase 3: Shared Memory — HOÀN THÀNH
- **Bài 1 — Shared State** — `Phase03_SharedMemory/Bai1_SharedState.java`
  - Stack (riêng từng thread, local var) vs Heap (chung, static/instance field, object `new`)
  - Local var → an toàn 100%, không cần lock. Static/instance field → shared, cần đồng bộ
  - Static field = 1 cái duy nhất / class. Instance field = 1 cái / object (race nếu nhiều thread cùng giữ 1 ref)
  - User tự thử fix bằng `synchronized(sharedCounter)` → bug **autoboxing primitive** (lock object thay đổi mỗi lần). Phải dùng `static final Object lock = new Object()` riêng.
  - Insight benchmark: bản synchronized chạy NHANH hơn bản local var → bẫy benchmark vì JIT warmup + thread creation overhead (1000 thread) dominates. Lock chậm hay không phụ thuộc CONTENTION, không phải bản chất `synchronized`.
- **Bài 2 — Mutable vs Immutable Object** — `Phase03_SharedMemory/Bai2_Mutable_vs_Immutable.java`
  - Mutable object (field sửa được sau khi tạo) + shared + nhiều thread cùng sửa → race, mất update
  - Immutable object (field `final`, không setter) + shared + nhiều thread cùng đọc → KHÔNG BAO GIỜ race
  - `final` trên reference object chỉ khóa reference, KHÔNG khóa nội dung bên trong (vd `final List` vẫn `.add()` được)
- **Bài 3 — Critical Section** — `Phase03_SharedMemory/Bai3_CriticalSection.java`
  - Critical Section = đoạn code DUY NHẤT đụng shared mutable state, chỉ đoạn đó cần khóa
  - Khóa cả method (kể cả phần không liên quan) chậm hơn ~15 lần so với khóa đúng critical section (đo thực tế: 294ms vs 19ms)
  - Nguyên tắc: khóa càng nhỏ càng tốt, nhưng phải khóa ĐỦ (thiếu 1 dòng đụng shared state vẫn còn race)

### ✅ Phase 4: Concurrency Problems — HOÀN THÀNH
- **Race Condition** — `Phase04_ConcurrencyProblems/Bai2_RaceCondition.java`
  - Demo `balance++` 1 triệu lần × 2 thread → kết quả < 2 triệu
  - `++` là 3 bước (read → add → write), không atomic
  - Insight: có lần ra "đúng" 2,000,000 → race condition cực nguy hiểm vì test pass không nghĩa code đúng
- **Data Race vs Race Condition** — `BaiB2_DataRace_vs_RaceCondition_GhiChu.md` (2 khái niệm hay nhầm)

### ✅ Phase 5: Synchronization — phần lớn HOÀN THÀNH
- **synchronized** — `Phase05_Synchronization/Bai3_Synchronized.java`
  - `synchronized (lock) { ... }` = khóa cửa, 1 thread vào
  - lockObject là gì, vì sao cần (cho phép nhiều khóa song song)
  - Cùng lock → block lẫn nhau. Khác lock → KHÔNG block (bug fresher hay mắc)
  - Trade-off: synchronized chậm hơn ~10x, khóa càng nhỏ càng tốt
- ⏭️ **CÒN THIẾU trong Phase 5**: Object Monitor, Monitor Lock, Intrinsic Lock, Reentrancy, `wait()`/`notify()`/`notifyAll()` — chưa học, cần bổ sung trước khi coi Phase 5 xong hẳn.

### ✅ Phase 7: Liveness Problems — HOÀN THÀNH (phần Deadlock)
- **Deadlock** — `Phase07_LivenessProblems/Bai5_Deadlock.java`
  - Demo chuyển tiền 2 tài khoản: T1 (A→B) lock A xong đợi B, T2 (B→A) lock B xong đợi A → kẹt vĩnh viễn
  - 4 điều kiện Coffman: Mutual Exclusion + Hold-and-Wait + No Preemption + Circular Wait. Đủ 4 mới deadlock, phá 1 = không deadlock
  - Fix: **Lock Ordering** — luôn khóa theo cùng thứ tự (vd: id nhỏ trước) → phá Circular Wait
  - **Daemon thread**: JVM chỉ thoát khi mọi non-daemon chết. ⚠️ Phải `setDaemon(true)` TRƯỚC `.start()`
  - Phân biệt: Deadlock vs Livelock vs Starvation (chỉ mention, chưa demo riêng)
  - Detect production: `jstack <pid>` in ra "Found 1 deadlock"
  - Fix khác (tryLock timeout, phá Hold-and-Wait) học ở Phase 6 (ReentrantLock)

### ✅ Phase 8: Java Memory Model — phần lớn HOÀN THÀNH
- **Memory Visibility** — `Phase08_JavaMemoryModel/Bai6_MemoryVisibility.java`
  - Demo: worker chạy `while(!stop)`, main set `stop = true` sau 2s → worker KHÔNG bao giờ thoát
  - 2 thủ phạm: CPU cache (mỗi core cache riêng) + JIT hoist (cache biến vào register)
  - **happens-before**: cần synchronized/volatile/Atomic/Lock/Thread.join để 2 thread "thấy" nhau
  - Liên hệ Node.js: single-thread → không bao giờ gặp visibility bug
- **volatile** — `Phase08_JavaMemoryModel/Bai7_Volatile.java`
  - `volatile boolean stop` → worker thoát ngay (fix bug bài Visibility)
  - `volatile int counter; counter++` × 2 thread × 1M → VẪN race, mất ~30-60% update
  - Phân biệt **Visibility** (volatile fix) vs **Atomicity** (volatile KHÔNG fix)
  - Dùng khi: flag boolean, reference swap nguyên cục, single-write multi-read. KHÔNG đủ: `++`, `--`, check-then-set
  - Codebase mapping: `volatile boolean running` để báo dừng game loop
- ⏭️ **CÒN THIẾU**: Instruction Reordering, Memory Barrier riêng (chỉ chạm sơ qua qua JIT hoist).

### ✅ Phase 9: Lock-Free Programming — HOÀN THÀNH
- **AtomicInteger & CAS** — `Phase09_LockFreeProgramming/Bai8_AtomicInteger.java`
  - Demo 4-way: `int` thường (race), `synchronized` (đúng-chậm), `AtomicInteger.incrementAndGet()` (đúng-nhanh ~5-10x), `compareAndSet` flag transition
  - Gen unique ID bằng `getAndIncrement()` qua 5 thread × 3 ID
  - Tất cả method Atomic (`incrementAndGet`, `addAndGet`...) đều xài CAS retry loop dưới capo → **đều atomic**
  - Mẹo nhớ tên: `getAndX` = trả CŨ, `XAndGet` = trả MỚI (giống `x++` vs `++x`)
  - `AtomicReference` — `Bai8B_AtomicFamily.java`: atomic cái REFERENCE, KHÔNG atomic NỘI DUNG → object phải **immutable**. `updateAndGet(lambda)` viết retry loop hộ.
  - Giới hạn Atomic: chỉ 1 biến/object. Multi-variable (vd chuyển tiền A→B) → cần synchronized/Lock
  - Bẫy ABA (mention): `AtomicStampedReference` cho linked list lock-free
  - `Collections.synchronizedList`: bọc `ArrayList` thread-safe, KHÔNG bảo vệ compound op (vd `contains`-then-`add`)

### ✅ Phase 9B: Collections Foundation (Non-Concurrent) — HOÀN THÀNH
Phase bổ sung (không có gốc trong A.RoadMap ban đầu, thêm vào vì cần nền trước Phase 10). Toàn bộ nội dung trong `Phase9B_CollectionsFoundation/`.
- **ArrayList mổ bụng** — `BaiA1_1_ArrayList.java`: `Object[] elementData` + `size` + `modCount`, resize ×1.5 (`Arrays.copyOf`), capacity nhảy 10→15→22→33→49..., Big-O get O(1)/add cuối O(1) amortized/add(0,x) O(n) ⚠️
- **LinkedList** — `BaiA1_2_LinkedList.java`: doubly-linked node, Big-O get O(n)/addFirst-Last O(1), cache CPU tệ hơn ArrayList ~3-10x. Joshua Bloch: "Don't use LinkedList. Just don't."
- **Iterator + CME + Race ArrayList** — trong `Phase10_ConcurrentCollections/BaiA1_3_4_IteratorRace.java`: for-each = syntactic sugar cho Iterator, CME cơ chế `modCount` vs `expectedModCount` (fail-fast), fix bằng `Iterator.remove()`/`removeIf()`/copy list. Race ArrayList → fix `Collections.synchronizedList` (không bảo vệ compound op) vs `CopyOnWriteArrayList`.
- **equals/hashCode + Comparable/Comparator** — `BaiA2_SetInternals.java`, `BaiA3_Comparable_Comparator_GhiChu.md`: hợp đồng `a.equals(b)` → bắt buộc `a.hashCode()==b.hashCode()`. Quên override → HashSet trùng lặp ngầm. `Comparable` = natural order, `Comparator` = tùy biến từ ngoài.
- **HashMap mổ bụng** — `Phase10_ConcurrentCollections/BaiA2_Map_HashMap_GhiChu.md`: mảng hộc `Node[]` mặc định 16, hash = `hashCode^(>>>16) & (n-1)`, collision → linked list, Java 8+ treeify khi >8, load factor 0.75 → resize ×2 rehash. Race → Java 7 vòng lặp vô hạn, Java 8+ mất data.
- ⏸️ **HỌC SAU (không critical path)**: LinkedHashMap/Set chi tiết (LRU cache), TreeMap navigation, Stream API.

### 🟡 Phase 10: Concurrent Collections — MỚI CHẠM
- Đã có: Iterator race + HashMap race (`ConcurrentModificationException`, `HashMap` mất data đa thread, so sánh `ConcurrentHashMap` chạy đúng)
- ⏭️ **CÒN THIẾU**: ConcurrentHashMap cơ chế (bucket-level lock), CopyOnWriteArrayList, BlockingQueue chưa học riêng — nằm trong roadmap Phase 10/12.

### ✅ Phase 11: Thread Confinement — HOÀN THÀNH
- `Phase11_ThreadConfinement/BaiB1_ThreadConfinement.java`
  - Giam data cho ĐÚNG 1 thread đụng → phá điều kiện "≥2 thread" của race → KHỎI cần lock
  - 3 kiểu: **ad-hoc** (quy ước, mong manh), **stack confinement** (local var, tự động mạnh nhất), **ThreadLocal** (mỗi thread 1 bản)
  - Pattern kinh điển con bắn cá: **game loop thread + hàng đợi cầu nối** (`pendingPushAll` ConcurrentLinkedQueue handler push, game loop poll) → mọi game state mutate trên 1 thread → confined = mô hình Node.js event loop
  - `worldMap` ConcurrentHashMap vì cross-thread; `requestCount` HashMap an toàn vì confined
  - `BaiB1_DateFormatDemo.java`: `SimpleDateFormat` không thread-safe → dùng `ThreadLocal<SimpleDateFormat>`

### 🎯 Kế tiếp
- **Phase 5 (vá lỗ hổng)**: Object Monitor, wait/notify/notifyAll, Reentrancy — chưa học, cần trước khi qua Phase 6.
- **Phase 6**: Explicit Lock — `ReentrantLock`, `tryLock`, `ReadWriteLock`, `StampedLock`, `Condition`.
- **Phase 12+**: Executor/Thread Pool, Semaphore/CountDownLatch/CyclicBarrier, BlockingQueue, CompletableFuture, Virtual Threads (JDK 21, học cuối cùng — cần cài JDK 21 riêng, project hiện JDK 11).

## Lịch sử quan trọng (bối cảnh, không phải nội dung học)

- **2026-06-12 — FULL RESTART**: user quyết định học lại từ đầu (đã học hết nhưng quên). Đi tuần tự lại, mỗi bài re-explain + soi vào con bắn cá `fishshooting-extension-4` (`BanCaServer.java` làm ví dụ thực tế xuyên suốt). File code cũ giữ nguyên, chỉ re-explain + chạy lại.
- **Đảo thứ tự Set/Map** (2026-06): học Map trước Set vì HashSet = HashMap bỏ value, học HashMap trước thì Set gần như miễn phí.
- **2026-06-12**: thêm Virtual Threads vào roadmap, dời xuống học cuối cùng — kế hoạch user: xong toàn bộ Phase → học SFS2X cơ bản → đọc lại game server → rồi mới quay lại Virtual Threads.
- **2026-07-31**: chuyển chuẩn roadmap từ `JAVA_CONCURRENCY_ROADMAP.md` (15 Bài, đã xóa) sang `A.RoadMap.md` (19 Phase chi tiết hơn). Đã bù phần Collections Foundation (Phase 9B) vào A.RoadMap vì roadmap cũ có mà bản mới thiếu. Cấu trúc file chia lại theo folder từng Phase.

## Phong cách giải thích đã thống nhất với user

- **Đi từ ví dụ đời thường TRƯỚC** rồi mới vào syntax (tủ lạnh, ATM, đầu bếp, từ điển...)
- **KHÔNG dump nhiều khái niệm 1 lần** — user đã phản ứng "chết cơm" khi bị phang khái niệm sớm quá
- **Liên hệ Node.js/JS** khi có thể (Promise ↔ CompletableFuture, callback ↔ Runnable, await ↔ join)
- Sau khi giải thích → **chạy code** → **đọc output cùng user** → giải thích quan sát
- Cuối mỗi bài có **bảng tóm tắt** + **thử nghiệm gợi ý** để user tự nghịch
- User là fresher từ Node.js, **chưa bao giờ multi-thread** — luôn nhắc Node.js single-thread vs Java multi-thread khi có dịp
- User hay **tự suy luận trước rồi hỏi xác nhận** — cứ xác nhận + tinh chỉnh, đừng giảng đè. User đào rất sâu (hỏi tới gốc CAS, ABA, cache vs register...). Tinh thần "học kỹ không học nhanh".
