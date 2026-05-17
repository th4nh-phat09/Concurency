# Kiến thức cần học sau (ngoài scope khóa Java Concurrency)

> File này ghi lại các chuyên đề **liên quan nhưng ngoài scope** khóa học `JAVA_CONCURRENCY_ROADMAP.md` hiện tại. Mục đích: biết cái gì có sẵn để sau này học, tránh nhầm lẫn scope.
>
> Khóa hiện tại CHỈ cover **in-process concurrency** — race giữa các thread cùng 1 JVM. Khi gặp các tình huống ngoài 1 JVM (nhiều instance, nhiều server, microservice...) thì các tool đã học (`synchronized`, `AtomicInteger`, `ReentrantLock`, `ConcurrentHashMap`...) **KHÔNG có hiệu lực** — phải dùng tool khác hẳn dưới đây.

---

## 1. Distributed Concurrency / Distributed Systems

### Vấn đề
Khi backend chạy **nhiều process/instance** (vd: 2 con SmartFoxServer sau load balancer, hoặc microservice nhiều con cùng update 1 DB), race condition không xảy ra trên RAM nội bộ (vì khác heap), nhưng **xuất hiện lại ở tầng tài nguyên dùng chung bên ngoài**: database, Redis, file system, message queue...

### Ví dụ kinh điển
- 2 instance cùng đọc `balance = 1000` từ DB → cả 2 cùng trừ 100 → cả 2 cùng `UPDATE balance = 900` → mất 1 lần trừ. (Đáng ra phải còn `800`.)
- 2 instance cùng tạo order với cùng 1 `order_id` từ logic in-memory → conflict ở DB.

### Tool cần học
| Tool | Khi nào dùng |
|---|---|
| **DB transaction + isolation level** | Cơ bản nhất. Nhóm nhiều câu SQL thành 1 đơn vị atomic. Phải hiểu các level: READ UNCOMMITTED, READ COMMITTED, REPEATABLE READ, SERIALIZABLE — và bug đi kèm (dirty read, non-repeatable read, phantom read). |
| **Optimistic locking** | Thêm cột `version` vào row, mỗi lần update `WHERE version = ?`. Nếu version đã đổi → fail → retry. Phù hợp khi conflict ít. |
| **Pessimistic locking** | `SELECT ... FOR UPDATE` — khóa row trong DB cho đến khi commit. Phù hợp khi conflict nhiều. |
| **Distributed lock** | Khi không có DB hoặc cần lock vượt qua DB. Phổ biến: **Redis Redlock**, **Zookeeper**, **etcd**. |
| **Idempotency keys** | Client gửi mỗi request kèm 1 unique key. Server lưu key đã xử lý → request trùng key → trả lại response cũ, không xử lý lại. Đặc biệt quan trọng cho payment, order. |
| **Event sourcing / CQRS** | Pattern lưu event thay vì state, replay để dựng lại state. Tránh race vì append-only. |
| **CRDT (Conflict-free Replicated Data Type)** | Data structure tự merge được kể cả khi 2 node update đồng thời. Dùng trong collaborative editing (Figma, Google Docs). |

### Liên hệ codebase game server thực tế
- Trong **1 instance** SmartFoxServer: dùng `ConcurrentHashMap`, `AtomicInteger`, `ReentrantLock` → đây là toàn bộ scope khóa học.
- Nếu sau này scale lên **nhiều instance** (load balancer): jackpot pool, player balance phải chuyển sang DB transaction hoặc Redis lock. **KHÔNG dùng `ReentrantLock` cho liên-instance được** — vì lock chỉ có hiệu lực trong 1 JVM.

---

## 2. System Design (chuyên đề riêng)

Distributed concurrency chỉ là 1 mảnh của system design. Các chủ đề liên quan cần học để build hệ thống lớn:

| Chủ đề | Note |
|---|---|
| **Scaling**: vertical vs horizontal | Tăng RAM/CPU 1 máy vs thêm nhiều máy |
| **Load balancing** | Nginx, HAProxy, AWS ELB. Round-robin / least-connection / sticky session |
| **Caching** | Redis, Memcached. Cache aside, write-through, write-behind. Cache invalidation là 1 trong 2 thứ khó nhất CS. |
| **Database**: replication, sharding | Master-slave, multi-master, partitioning |
| **CAP theorem** | Consistency / Availability / Partition tolerance — chỉ chọn được 2 |
| **Message queue** | Kafka, RabbitMQ, SQS — async giữa các service |
| **Service discovery** | Khi có nhiều microservice tìm nhau qua mạng |
| **Circuit breaker, retry, backoff** | Xử lý khi service phụ thuộc bị chết |
| **Observability**: log, metric, trace | Prometheus, Grafana, Jaeger, ELK |

### Tài liệu gợi ý
- *Designing Data-Intensive Applications* — Martin Kleppmann (sách hay nhất về distributed systems cho dân thực hành)
- *System Design Interview* — Alex Xu (vol 1 + 2, dễ đọc, cho phỏng vấn senior)
- ByteByteGo (YouTube) — Alex Xu, video ngắn dễ tiêu

---

## 3. Java Concurrency nâng cao (sau khi xong khóa hiện tại)

Các topic Java concurrency **chính thống** nhưng ngoài 15 bài hiện tại:
- **Java Memory Model (JMM) chính thức**: happens-before chi tiết, reordering, fences
- **`StampedLock`** — biến thể `ReentrantReadWriteLock` với optimistic read
- **`Phaser`, `CountDownLatch`, `CyclicBarrier`, `Semaphore`** — synchronizer cấp cao
- **Fork/Join Framework + parallel stream** — chia task đệ quy
- **`ThreadLocal`** — biến riêng từng thread (dùng trong Spring để giữ context request)
- **Virtual Threads (Project Loom, Java 21+)** — thread cực nhẹ, viết code blocking nhưng scale như async. Đổi cuộc chơi.
- **Reactive Programming**: Project Reactor, RxJava — pattern khác hẳn, push-based stream

---

## Cách dùng file này

- Khi đang học khóa concurrency mà **lỡ chạm** vào topic nào ở đây → biết là ngoài scope, KHÔNG đào sâu trong khóa hiện tại.
- Học xong khóa concurrency → mở file này, chọn chủ đề phù hợp để học tiếp.
- Khi nhận ra topic mới đáng ghi → bổ sung vào đây để khỏi quên.
