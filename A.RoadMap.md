# Java Concurrency Master Roadmap

> "Learn the fundamentals deeply before learning the tools."

---

# 🎯 Goal

Sau roadmap này có thể:

- Thiết kế Thread-safe System
- Đọc Game Server Java
- Đọc Spring Boot Source Code
- Hiểu Netty Thread Model
- Thiết kế Backend Concurrent Architecture
- Debug Race Condition / Deadlock
- Hiểu Java Memory Model
- Thiết kế Thread Pool
- Thiết kế Async Workflow
- Hiểu Distributed Concurrency

---

# ============================
# PHASE 0 — Computer Foundation
# ============================

## Question

Máy tính thực sự chạy chương trình như thế nào?

---

### 0.1 Computer Architecture

- CPU
- Core
- Register
- Cache
- RAM
- Instruction Cycle

Outcome

✔ CPU thực thi code như thế nào

---

### 0.2 Process

- Process
- Process Memory
- Virtual Memory
- Process Isolation
- PCB

Outcome

✔ Vì sao process không truy cập bộ nhớ của nhau

---

### 0.3 Thread

- Thread
- Program Counter
- Stack
- Shared Heap

Outcome

✔ Thread thực chất là gì

---

### 0.4 JVM Memory

- Heap
- Stack
- Metaspace

Outcome

✔ Object nằm đâu
✔ Local Variable nằm đâu

---

# ============================
# PHASE 1 — Java Thread
# ============================

## Question

Java tạo Thread như thế nào?

---

### 1.1 Thread

---

### 1.2 Runnable

---

### 1.3 Callable

---

### 1.4 Task

---

### 1.5 Thread Creation

- Thread
- Lambda

---

### 1.6 start() vs run()

---

### 1.7 Thread Lifecycle

- NEW
- RUNNABLE
- BLOCKED
- WAITING
- TIMED_WAITING
- TERMINATED

---

### 1.8 Thread Scheduler

- Scheduler
- Time Slice
- Context Switch
- Priority
- sleep()
- yield()

---

### 1.9 Daemon vs Non-Daemon Thread

- setDaemon()
- Khi nào JVM thoát

Outcome

✔ Biết Thread chạy như thế nào

---

# ============================
# PHASE 2 — Thread Coordination
# ============================

## Question

Thread phối hợp với nhau như thế nào?

---

### 2.1 join()

---

### 2.2 interrupt()

Outcome

✔ Thread chờ nhau

---

# ============================
# PHASE 3 — Shared Memory
# ============================

## Question

Vì sao nhiều Thread bắt đầu sinh bug?

---

### 3.1 Shared Memory

---

### 3.2 Shared Resource

---

### 3.3 Shared State

---

### 3.4 Mutable Object

---

### 3.5 Immutable Object

---

### 3.6 Critical Section

Outcome

✔ Biết vùng nguy hiểm của chương trình

---

# ============================
# PHASE 4 — Concurrency Problems
# ============================

## Question

Bug của Multi-thread đến từ đâu?

---

### 4.1 Race Condition

---

### 4.2 Data Race

---

### 4.3 Lost Update

---

### 4.4 Check Then Act

---

### 4.5 Read Modify Write

---

### 4.6 Compound Operation

---

### 4.7 Thread Safety

Outcome

✔ Đọc code và phát hiện bug

---

# ============================
# PHASE 5 — Synchronization
# ============================

## Question

Java sửa Race Condition như thế nào?

---

### 5.1 synchronized

---

### 5.2 Object Monitor

---

### 5.3 Monitor Lock

---

### 5.4 Intrinsic Lock

---

### 5.5 Reentrancy

---

### 5.6 wait()

---

### 5.7 notify()

---

### 5.8 notifyAll()

Outcome

✔ Hiểu Monitor của JVM

---

# ============================
# PHASE 6 — Explicit Lock
# ============================

## Question

Khi nào synchronized chưa đủ?

---

### 6.1 Lock Interface

---

### 6.2 ReentrantLock

---

### 6.3 ReadWriteLock

---

### 6.4 StampedLock

---

### 6.5 Condition

Outcome

✔ Biết khi nào nên dùng Lock

---

# ============================
# PHASE 7 — Liveness Problems
# ============================

## Question

Vì sao chương trình đứng?

---

### 7.1 Deadlock

---

### 7.2 Livelock

---

### 7.3 Starvation

---

### 7.4 Lock Ordering

---

### 7.5 Deadlock Detection

Outcome

✔ Debug Deadlock

---

# ============================
# PHASE 8 — Java Memory Model
# ============================

## Question

Vì sao Thread khác không nhìn thấy dữ liệu?

---

### 8.1 Memory Visibility

---

### 8.2 CPU Cache

---

### 8.3 Cache Coherence (MESI) ⭐⭐⭐⭐⭐

---

### 8.4 Main Memory

---

### 8.5 volatile

---

### 8.6 Instruction Reordering

---

### 8.7 Memory Barrier

---

### 8.8 Happens-before

Outcome

✔ Hiểu JMM

---

# ============================
# PHASE 9 — Lock-Free Programming
# ============================

## Question

Có cách nào không cần Lock?

---

### 9.1 AtomicInteger

---

### 9.2 AtomicLong

---

### 9.3 AtomicReference

---

### 9.4 CAS

---

### 9.5 ABA Problem

---

### 9.6 LongAdder

Outcome

✔ Hiểu Lock-Free

---

# ============================
# PHASE 9B — Collections Foundation (Non-Concurrent)
# ============================

## Question

Trước khi học bản concurrent, Collection thường hoạt động bên trong thế nào?

> Phase này KHÔNG có trong bản gốc A.RoadMap — bổ sung từ JAVA_CONCURRENCY_ROADMAP.md (Phần Phụ A) vì cần làm nền để hiểu TẠI SAO Phase 10 (Concurrent Collections) thiết kế như vậy (vd ConcurrentHashMap khóa từng bucket — phải hiểu bucket là gì trước).

---

### 9B.1 ArrayList Internals

- `Object[] elementData` + `size` + `capacity`
- Resize: `oldCap + (oldCap >> 1)` (×1.5), `Arrays.copyOf`
- Big-O: get O(1), add cuối O(1) amortized, add giữa O(n)

---

### 9B.2 LinkedList Internals

- Doubly-linked node (item + prev + next)
- Big-O: get O(n), addFirst/Last O(1)
- Cache locality kém hơn ArrayList

---

### 9B.3 Iterator & ConcurrentModificationException

- Fail-fast: `modCount` vs `expectedModCount`
- CME xảy ra cả single-thread khi sửa list trong for-each
- Fix: `Iterator.remove()`, `removeIf()`, copy list

---

### 9B.4 equals() / hashCode() Contract

- `a.equals(b)` → bắt buộc `a.hashCode() == b.hashCode()`
- Quên override `hashCode` → `HashSet`/`HashMap` chứa trùng lặp ngầm

---

### 9B.5 Comparable / Comparator

- `Comparable<T>` = natural order của class
- `Comparator<T>` = thứ tự tùy biến truyền từ ngoài
- Dùng cho `TreeSet`/`TreeMap`/`Collections.sort`

---

### 9B.6 HashMap Internals

- `Node<K,V>[] table` (mặc định 16 bucket)
- Hash function: `hash(key) = key.hashCode() ^ (key.hashCode() >>> 16)` rồi `& (table.length - 1)`
- Collision → linked list, Java 8+ treeify khi >8 phần tử/bucket
- Load factor 0.75 → resize ×2, rehash toàn bộ
- Vì sao KHÔNG thread-safe: Java 7 resize đồng thời → vòng tròn linked list → infinite loop. Java 8+ không loop nhưng vẫn mất data.

Outcome

✔ Hiểu cấu trúc bên trong Collection thường → sẵn sàng học bản concurrent

---

# ============================
# PHASE 10 — Concurrent Collections
# ============================

## Question

Collection nào Thread-safe?

---

### 10.1 Thread-safe Collections

---

### 10.2 ConcurrentHashMap

---

### 10.3 CopyOnWriteArrayList

---

### 10.4 BlockingQueue

---

### 10.5 ConcurrentLinkedQueue

---

### 10.6 PriorityBlockingQueue

Outcome

✔ Chọn đúng Collection

---

# ============================
# PHASE 11 — Thread Confinement
# ============================

## Question

Có cách nào khỏi phải Lock?

---

### 11.1 Thread Confinement

---

### 11.2 ThreadLocal

---

### 11.3 Immutable Design

---

### 11.4 Safe Publication

Outcome

✔ Thiết kế Thread-safe bằng Design

---

# ============================
# PHASE 12 — Executor Framework
# ============================

## Question

Production tạo Thread như thế nào?

---

### 12.1 Executor

---

### 12.2 ExecutorService

---

### 12.3 ThreadPoolExecutor

---

### 12.4 ScheduledExecutorService

---

### 12.5 ForkJoinPool

---

### 12.6 Work Stealing

Outcome

✔ Đọc được Game Server
✔ Đọc được Backend

---

# ============================
# PHASE 13 — Async Programming
# ============================

## Question

Làm Async như thế nào?

---

### 13.1 Future

---

### 13.2 FutureTask

---

### 13.3 CompletableFuture

---

### 13.4 CompletionStage

Outcome

✔ Thiết kế Async Workflow

---

# ============================
# PHASE 14 — Concurrent Utilities
# ============================

## Question

Java còn cung cấp gì nữa?

---

### 14.1 Semaphore

---

### 14.2 CountDownLatch

---

### 14.3 CyclicBarrier

---

### 14.4 Phaser

---

### 14.5 Exchanger

Outcome

✔ Đồng bộ nhiều Thread

---

# ============================
# PHASE 15 — Concurrent Design Patterns
# ============================

## Question

Thiết kế Concurrent System như thế nào?

---

### 15.1 Producer Consumer

---

### 15.2 Worker Thread

---

### 15.3 Read Write Pattern

---

### 15.4 Guarded Suspension

---

### 15.5 Balking Pattern

---

### 15.6 Thread-per-Message

---

### 15.7 Half Sync Half Async

Outcome

✔ Thiết kế Concurrent Architecture

---

# ============================
# PHASE 16 — Production Concurrency
# ============================

## Spring

- Request Thread
- Tomcat Thread Pool
- @Async
- Scheduler

---

## Database

- Isolation Level
- Optimistic Lock
- Pessimistic Lock

---

## Distributed

- Idempotency
- Distributed Lock
- Kafka Consumer
- RabbitMQ Consumer

---

## Modern Java

- Virtual Thread
- Structured Concurrency

Outcome

✔ Thiết kế Production System

---

# ============================
# PHASE 17 — Performance & Debugging
# ============================

## Question

Debug Multi-thread như thế nào?

---

### 17.1 Thread Dump

---

### 17.2 jstack

---

### 17.3 Java Flight Recorder

---

### 17.4 VisualVM

---

### 17.5 JMH

---

### 17.6 Contention Analysis

---

### 17.7 Deadlock Analysis

Outcome

✔ Debug Production

---

# ============================
# PHASE 18 — Case Studies
# ============================

Mỗi Case Study tập trung vào một nhóm kiến thức.

---

### Case 1

Thread-safe Counter

- synchronized
- AtomicInteger

---

### Case 2

Producer Consumer

- BlockingQueue
- wait()/notify()

---

### Case 3

Connection Pool

- Lock
- Condition

---

### Case 4

Rate Limiter

- Semaphore
- AtomicLong

---

### Case 5

Concurrent Cache

- ConcurrentHashMap
- ReadWriteLock

---

### Case 6

Chat Server

- Thread Pool
- Queue
- Concurrent Collections

---

### Case 7

Flash Sale

- Atomic
- Lock
- Database Lock

---

### Case 8

Task Scheduler

- ScheduledExecutorService

Outcome

✔ Biết áp dụng từng nhóm kiến thức vào bài toán thực tế.

---

# ============================
# PHASE 19 — Capstone Project
# ============================

## 🎓 Build a Multiplayer Game Server Tick Loop

Thiết kế từ đầu:

Client

↓

Network Layer

↓

Packet Decoder

↓

Message Queue

↓

Game Loop Thread

↓

Room Manager

↓

Player Manager

↓

Physics / Logic Update

↓

Event Queue

↓

Persistence Thread

↓

Database

---

Kiến thức sử dụng

✔ Thread

✔ Scheduler

✔ Shared Memory

✔ Race Condition

✔ synchronized

✔ Lock

✔ Atomic

✔ Java Memory Model

✔ Concurrent Collections

✔ Thread Pool

✔ BlockingQueue

✔ Producer Consumer

✔ Async

✔ Performance

---

# Learning Rules

Mỗi bài phải học theo đúng thứ tự.

1. Vấn đề thực tế
2. Vì sao sinh ra vấn đề
3. JVM / OS hoạt động thế nào
4. Giải pháp
5. API Java
6. Trace từng bước
7. Sai lầm phổ biến
8. Ứng dụng thực tế
9. So sánh với giải pháp khác

> Không học API trước.
>
> Luôn học bản chất trước.