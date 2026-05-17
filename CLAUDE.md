# Java Concurrency Learning Project

Dự án học Java Concurrency từ zero theo lộ trình trong [JAVA_CONCURRENCY_ROADMAP.md](JAVA_CONCURRENCY_ROADMAP.md).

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
6. **Cấu trúc file**: Đặt mỗi bài ở root project hoặc thư mục `src/` tùy thỏa thuận. Tên file đúng theo roadmap (`Bai1_ThreadBasic.java`, `Bai2_RaceCondition.java`, ...).

## Quy trình học

1. Người dùng nói: "Tạo Bài N" → tạo file, giải thích từng đoạn, hướng dẫn cách chạy.
2. Chạy thử, đọc output, hiểu rồi mới qua bài tiếp theo.
3. Có thắc mắc thì hỏi ngay tại bài đó — KHÔNG bỏ qua kiến thức nền.

## Khi giải thích khái niệm mới

- **Trước khi code**: giải thích khái niệm bằng ví dụ đời thường (tủ lạnh, ATM, hàng người xếp...) trước khi vào syntax Java.
- **Sau khi code**: chỉ ra mapping về codebase game server thực tế của user (roadmap đã ghi sẵn các ví dụ).
- **Trade-off**: luôn nói rõ ưu/nhược của mỗi tool (synchronized chậm hơn AtomicInteger, ReentrantLock phức tạp hơn synchronized nhưng linh hoạt hơn...).

## Môi trường

- OS: Windows 11
- Shell: Bash (Unix syntax) — dùng forward slash trong path
- Java JDK 11 đã cài (`javac` + `java` chạy được)

## Cách chạy file Java

```bash
javac BaiN_Ten.java   # bien dich -> tao file .class
java BaiN_Ten         # chay (KHONG co duoi .java)
```

⚠️ Nếu chạy `java BaiN_Ten.java` (có `.java`) sẽ lỗi `class found on application class path` khi đã có `.class` cũ. Luôn dùng `javac` rồi `java <ten-class>`.

---

## 📊 Tiến độ học

### ✅ Phần 1: Hiểu vấn đề — HOÀN THÀNH
- ✅ **Bài 1**: Thread cơ bản — `Bai1_ThreadBasic.java`
  - Hiểu: `Runnable` (task), `new Thread(task, "ten")`, `.start()` vs `.run()`, `.join()`
  - Insight: thứ tự thread non-deterministic, OS quyết định
  - Insight: main thread mặc định có sẵn, chỉ tạo thêm khi `.start()`
  - Insight: framework (Spring, SmartFox) tự tạo nhiều thread ngầm
- ✅ **Bài 2**: Race Condition — `Bai2_RaceCondition.java`
  - Demo `balance++` 1 triệu lần × 2 thread → kết quả < 2 triệu
  - Hiểu: `++` là 3 bước (read → add → write), không atomic
  - Insight: có lần ra "đúng" 2,000,000 → race condition cực nguy hiểm vì test pass không nghĩa code đúng
- ✅ **Bài 3**: synchronized — `Bai3_Synchronized.java`
  - `synchronized (lock) { ... }` = khóa cửa, 1 thread vào
  - Hiểu: lockObject là gì, vì sao cần (cho phép nhiều khóa song song)
  - Cùng lock → block lẫn nhau. Khác lock → KHÔNG block (bug fresher hay mắc)
  - Trade-off: synchronized chậm hơn ~10x, khóa càng nhỏ càng tốt

### ✅ Phần 2: Đào sâu cơ chế — HOÀN THÀNH
- ✅ **Bài 4**: Shared State & Critical Section — `Bai4_SharedState.java`
  - Stack (riêng từng thread, local var) vs Heap (chung, static/instance field, object `new`)
  - Local var → an toàn 100%, không cần lock. Static/instance field → shared, cần đồng bộ
  - Static field = 1 cái duy nhất / class. Instance field = 1 cái / object (race nếu nhiều thread cùng giữ 1 ref)
  - User tự thử fix bằng `synchronized(sharedCounter)` → tui phải giải thích bug **autoboxing primitive** (lock object thay đổi mỗi lần). Phải dùng `static final Object lock = new Object()` riêng.
  - Insight benchmark: V2 (synchronized) chạy NHANH hơn V1 (local var) → bẫy benchmark vì JIT warmup + thread creation overhead (1000 thread) dominates. Lock có chậm hay không phụ thuộc CONTENTION, không phải bản chất `synchronized`.
- ✅ **Bài 5**: Deadlock — `Bai5_Deadlock.java`
  - Demo chuyển tiền 2 tài khoản: T1 (A→B) lock A xong đợi B, T2 (B→A) lock B xong đợi A → kẹt vĩnh viễn
  - 4 điều kiện Coffman: Mutual Exclusion + Hold-and-Wait + No Preemption + Circular Wait. Đủ 4 mới deadlock, phá 1 trong 4 = không deadlock
  - Fix: **Lock Ordering** — luôn khóa theo cùng thứ tự (vd: id nhỏ trước) → phá Circular Wait
  - Khái niệm **Daemon thread**: JVM chỉ thoát khi mọi non-daemon chết. Set daemon trong demo deadlock để JVM thoát được không treo terminal. ⚠️ Phải `setDaemon(true)` TRƯỚC `.start()`
  - Phân biệt: Deadlock vs Livelock vs Starvation
  - Detect production: `jstack <pid>` in ra "Found 1 deadlock"
  - Cách fix khác sẽ học Bài 9 (`tryLock` với timeout — phá Hold-and-Wait)
- ✅ **Bài 6**: Memory Visibility — `Bai6_MemoryVisibility.java`
  - Demo: worker chạy `while(!stop)`, main set `stop = true` sau 2s → worker KHÔNG bao giờ thoát
  - 2 thủ phạm:
    1. **CPU cache**: mỗi core cache riêng, thread A ghi vào cache core của A, B đọc cache core của B → không thấy
    2. **JIT hoist**: JIT thấy `stop` không đổi trong loop → cache vào register → đọc 1 lần dùng vĩnh viễn
  - Khái niệm **happens-before**: cần synchronized/volatile/Atomic/Lock/Thread.join để 2 thread "thấy" nhau
  - Liên hệ Node.js: single-thread → không bao giờ gặp visibility bug
- ✅ **Bài 7**: volatile — `Bai7_Volatile.java`
  - Demo 1: thêm `volatile boolean stop` → worker thoát ngay (fix bug Bài 6)
  - Demo 2: `volatile int counter; counter++` × 2 thread × 1M → VẪN race, mất ~30-60% update
  - **Bài học cốt lõi**: phân biệt **Visibility** (volatile fix) vs **Atomicity** (volatile KHÔNG fix)
  - Khi nào dùng volatile: flag boolean, reference swap nguyên cục, single-write multi-read
  - Khi nào KHÔNG đủ: `++`, `--`, check-then-set → phải Atomic hoặc synchronized
  - Codebase mapping: `volatile boolean running` để báo dừng game loop

### 🟡 Phần 3: Tools tốt hơn synchronized — ĐANG HỌC
- ✅ **Bài 8**: AtomicInteger & CAS — `Bai8_AtomicInteger.java`
  - Demo 4-way: `int` thường (race), `synchronized` (đúng-chậm), `AtomicInteger.incrementAndGet()` (đúng-nhanh ~5-10x), `compareAndSet` flag transition.
  - Demo gen unique ID bằng `getAndIncrement()` qua 5 thread × 3 ID.
  - **Bài học cốt lõi**: tất cả method Atomic (`incrementAndGet`, `addAndGet`, ...) đều xài CAS retry loop dưới capo → **đều atomic**, không phải chỉ `compareAndSet` mới safe.
  - **Mẹo nhớ tên**: vị trí `get` quyết định trả CŨ/MỚI. `getAndX` = trả CŨ, `XAndGet` = trả MỚI. (giống `x++` vs `++x`)
  - **Mở rộng `AtomicReference`**: atomic cái REFERENCE, KHÔNG atomic NỘI DUNG → object phải **immutable** (`final` fields, no setter). Update = tạo object mới + CAS swap reference. `updateAndGet(lambda)` viết retry loop hộ.
  - **Giới hạn Atomic**: chỉ làm với 1 biến/object. Multi-variable hoặc nhiều object riêng biệt (vd chuyển tiền A→B) → cần synchronized/Lock.
  - **Bẫy ABA** (mention only): với immutable hiếm gây bug; linked list lock-free → dùng `AtomicStampedReference`.
  - **`Collections.synchronizedList`**: bọc `ArrayList` thread-safe bằng cách synchronized mọi method. Đơn giản, an toàn nhưng không bảo vệ compound op (vd `contains`-then-`add`). Nền cho Phần Phụ A.
- ⏭️ Bài 9: ReentrantLock — **DỜI lại sau Phần Phụ A** (user xác nhận muốn fundamentals trước)

### 🟡 Phần Phụ A — Java Collections & Heap Internals — ĐANG HỌC
User đã yêu cầu chèn Phần Phụ A giữa Bài 8 và Bài 9 vì khi gặp `synchronizedList` ở Bài 8 nhận ra mơ hồ về ArrayList resize + heap layout. Tinh thần "học cho tới nơi tới chốn" → cover toàn bộ Collections (List + Set + Map). User skip Stream API và Queue/Deque cho Phần Phụ A — sẽ học sau.

#### ✅ A.0: Heap, Stack, Object Layout & Reference (chat-only, done 2026-04-28)
- Stack riêng mỗi thread, Heap chung mọi thread → race chỉ xảy ra trên heap
- Object trên heap = HEADER (mark word + class pointer, ~12-16 byte) + FIELDS
- Reference = 8 byte pointer (trên 64-bit JVM)
- Primitive vs Reference: int 4 byte trực tiếp, Integer là reference
- Autoboxing recap (bug Bài 4: `synchronized(primitive)` tạo Integer mới mỗi lần)
- **Pass-by-value LUÔN** (kể cả object) — user request đào sâu, đã trace step-by-step 3 ví dụ:
  - Primitive: `tang(int n)` không đổi `x` gọi
  - Object sửa nội dung: `p.name = "Bob"` → biến gọi THẤY thay đổi (cùng trỏ object)
  - Object reassign: `p = new Player()` → KHÔNG đổi biến gọi (chỉ bản copy địa chỉ)
- GC brief, liên hệ V8 Node.js

#### ✅ A.1: List family
- **A.1.0** (chat-only): Collections Framework tổng quan — Iterable → Collection → List/Set/Queue, Map riêng. Interface vs Class (hợp đồng vs cách thực thi). User REQUEST step-back vì tui nhảy thẳng vào ArrayList trước khi đặt khung cảnh.
- ✅ **A.1.1**: ArrayList mổ bụng — `BaiA1_1_ArrayList.java`
  - ArrayList = `Object[] elementData` + `size` + `modCount`
  - size vs capacity (mặc định 10, lazy init Java 8+)
  - Resize: `oldCap + (oldCap >> 1)` = ×1.5, dùng `Arrays.copyOf`
  - Capacity nhảy: 10 → 15 → 22 → 33 → 49 → 73 → 109 → ...
  - Big-O: get O(1), add cuối O(1) amortized, add(0,x) O(n) ⚠️
  - Demo capacity tracker bằng reflection
  - Demo bẫy add(0,x) × 100k vs add cuối → chậm hơn 500-1000x
- ✅ **A.1.2**: LinkedList — `BaiA1_2_LinkedList.java`
  - Doubly-linked node (item + prev + next), pointer first/last
  - Big-O: get O(n), addFirst/Last O(1)
  - Cache CPU TỆ vì node rải rác heap → ArrayList iterate nhanh hơn ~3-10x
  - 3 benchmark: addFirst (LinkedList thắng), get random (ArrayList thắng), iterate (ArrayList thắng)
  - Joshua Bloch: "Don't use LinkedList. Just don't." → 90% case dùng ArrayList, cần deque dùng ArrayDeque
- ✅ **A.1.3 + A.1.4**: Iterator + CME + Race ArrayList — `BaiA1_3_4_IteratorRace.java`
  - For-each = syntactic sugar cho Iterator (hasNext/next/remove)
  - **CME** = bug single-thread khi sửa list trong for-each. Cơ chế: `modCount` (list) vs `expectedModCount` (iterator). Fail-fast.
  - 3 cách fix: `Iterator.remove()`, `removeIf(lambda)` (Java 8+), copy list
  - Race ArrayList: 4 thread × 10k add → triệu chứng KHÔNG deterministic (size sai, ô null, exception)
  - Fix: `Collections.synchronizedList` (đơn giản, lock toàn list, KHÔNG bảo vệ compound op) vs `CopyOnWriteArrayList` (read lock-free, write rất tốn vì copy mảng)
  - Compound op vẫn race → phải lock external `synchronized(list) { ... }`

### 🎯 Sắp học tiếp
- ⏭️ **A.2** (KẾ TIẾP): `Set` family + `equals`/`hashCode` + `Comparable`/`Comparator` — `HashSet`, `LinkedHashSet`, `TreeSet`. Demo: thiếu `hashCode` override → bug trùng lặp ngầm trong HashSet.
- **A.3**: `Map` family — `HashMap` mổ bụng (bucket array 16, hash function, collision linked list, Java 8+ treeify khi >8, load factor 0.75, resize 2x rehash), `LinkedHashMap` (LRU cache), `TreeMap`. Demo race `HashMap.put` → infinite loop Java 7 / data corruption Java 8+.

→ Khi user bảo "A.2" / "tiếp" → bắt đầu A.2.
→ Sau A.3 → quay lại Bài 9 ReentrantLock.
→ User CHƯA chạy file A.1.2 và A.1.3+4 trước khi compact (đã viết file, sẽ chạy sau hoặc bỏ qua).

## Phong cách giải thích đã thống nhất với user

- **Đi từ ví dụ đời thường TRƯỚC** rồi mới vào syntax (tủ lạnh, ATM, đầu bếp, từ điển...)
- **KHÔNG dump nhiều khái niệm 1 lần** — user đã phản ứng "chết cơm" khi tui phang "hộc tủ" sớm
- **Liên hệ Node.js/JS** khi có thể (Promise ↔ CompletableFuture, callback ↔ Runnable, await ↔ join)
- Sau khi giải thích → **chạy code** → **đọc output cùng user** → giải thích quan sát
- Cuối mỗi bài có **bảng tóm tắt** + **thử nghiệm gợi ý** để user tự nghịch
- User là fresher từ Node.js, **chưa bao giờ multi-thread** — luôn nhắc Node.js single-thread vs Java multi-thread khi có dịp
