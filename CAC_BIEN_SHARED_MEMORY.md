# Các biến shared memory giữa các thread

> Ghi chú để xem lại khi quên: **biến nào shared giữa các thread**, **biến nào riêng**, và **bản chất** vì sao.
>
> Liên quan: Bài 4 (Shared State), A.0 (Heap/Stack/Object layout), Bài 2 (Race Condition).

---

## 1. Quy tắc 1 dòng

**Cái gì nằm trên HEAP (hoặc Method Area) → có thể shared. Cái gì nằm trên STACK → riêng mỗi thread.**

Nhưng "trên heap" KHÔNG tự động = shared. Phải có **≥ 2 thread cùng cầm reference** tới object đó thì mới thực sự shared.

---

## 2. Sơ đồ tổng thể tòa nhà JVM

```
+============================ JVM PROCESS ============================+
|                                                                     |
|  +-- STACK Thread T1 --+  +-- STACK Thread T2 --+  +-- STACK Tn --+ |
|  | local vars cua T1   |  | local vars cua T2   |  | ...          | |
|  | param method        |  | param method        |  |              | |
|  | call frames         |  | call frames         |  |              | |
|  +---------------------+  +---------------------+  +--------------+ |
|        ^ rieng                ^ rieng                ^ rieng        |
|                                                                     |
|  +============================ HEAP =============================+  |
|  |  CHUNG cho moi thread - moi thread deu co the doc/ghi         |  |
|  |                                                               |  |
|  |  +-- Object A --+    +-- Object B --+    +-- Object C --+     |  |
|  |  | header       |    | header       |    | header       |     |  |
|  |  | field1       |    | field1       |    | field1       |     |  |
|  |  | field2       |    | field2       |    | ...          |     |  |
|  |  +--------------+    +--------------+    +--------------+     |  |
|  +===============================================================+  |
|                                                                     |
|  +======================= METHOD AREA ===========================+  |
|  |  (Java 8+ goi la Metaspace)                                   |  |
|  |  - Class metadata (bytecode, method, etc.)                    |  |
|  |  - STATIC FIELD - 1 ban duy nhat / class                      |  |
|  |  - Constant pool                                              |  |
|  +===============================================================+  |
+=====================================================================+
```

- **Stack**: bàn làm việc cá nhân của từng thread. Không ai khác chạm.
- **Heap**: kho chung của tòa nhà. Mọi thread đều có thể vào đọc/ghi.
- **Method Area / Metaspace**: bảng thông báo chung. Chứa class metadata + static field.

Từ góc nhìn concurrency, Method Area = "heap mở rộng" — cũng dùng chung cho mọi thread.

---

## 3. Bảng phân loại biến

| Loại biến | Nằm ở đâu | Shared? | Ví dụ |
|---|---|---|---|
| Local variable trong method | Stack riêng từng thread | KHÔNG | `int i = 0` trong for loop |
| Method parameter primitive | Stack riêng | KHÔNG | `void f(int x)` |
| Method parameter object (reference) | Reference ở stack, object ở heap | Reference riêng nhưng **object có thể shared** nếu nhiều thread cùng nhận cùng 1 ref | `void f(Player p)` |
| Instance field (`this.x`) | Heap (trong object đó) | CÓ — nếu nhiều thread cùng cầm ref tới object đó | `class A { int count; }` |
| Static field (`ClassName.x`) | Method Area / Metaspace, 1 bản duy nhất / class | LUÔN shared | `static int counter` |
| Object tạo bằng `new` | Heap | Shared nếu reference được "publish" cho nhiều thread | `new ArrayList<>()` |

---

## 4. Bản chất shared = REACHABILITY (có thread nào cầm reference không)

> **Object trên heap KHÔNG tự động shared.** Thread chỉ thấy được object nếu nó có **reference** trỏ tới (trực tiếp hoặc gián tiếp).

### Ví dụ tương phản

**Không shared** (object trên heap nhưng chỉ 1 thread biết):

```java
void doSomething() {
    Player p = new Player();   // object Player tao tren heap
    p.name = "Alice";
    // p het scope -> chi co thread goi method nay biet ve p
    // GC se don p sau do
}
```

→ An toàn, không race.

**Shared** (reference được "publish" cho mọi thread):

```java
static Player sharedPlayer = new Player();   // ref nam o STATIC FIELD
```

→ Bất kỳ thread nào cũng đọc được `sharedPlayer` → race tiềm tàng.

**Bài học**: shared = **có ≥ 2 thread cầm reference tới CÙNG 1 object**. Việc nằm trên heap chỉ là điều kiện CẦN, không phải ĐỦ.

---

## 5. Ba cách một object "trở thành shared"

### Cách 1 — Static field (mạnh nhất, dễ shared nhất)

```java
class Game {
    static int score = 0;          // 1 ban duy nhat / class, nam o metaspace
    static Player champion;        // ref nay moi thread deu doc duoc
}
```

→ Bất kỳ chỗ nào trong code cũng có thể `Game.score++` → **mọi thread đều thấy ngay lập tức** (modulo memory visibility — Bài 6).

### Cách 2 — Instance field qua shared object reference

```java
class Counter {
    int count = 0;   // instance field - 1 ban / object
}

// Trong main:
Counter c = new Counter();        // tao 1 object Counter tren heap
new Thread(() -> c.count++).start();   // thread 1 cam ref c
new Thread(() -> c.count++).start();   // thread 2 cam ref c (CUNG 1 object!)
```

→ 2 thread cùng nhận **cùng 1 reference `c`** → cùng đụng vào field `count` của **cùng 1 Counter object trên heap** → race.

**Tinh tế**: nếu mỗi thread `new Counter()` riêng → 2 object khác nhau → KHÔNG race.

```java
new Thread(() -> { Counter c = new Counter(); c.count++; }).start();   // c rieng moi thread
new Thread(() -> { Counter c = new Counter(); c.count++; }).start();   // c rieng moi thread
```

→ An toàn 100%, vì 2 object Counter độc lập.

### Cách 3 — Lambda capture (chính là cách `Bai2_RaceCondition.java` làm)

```java
static int balance;   // STATIC FIELD shared

Runnable task = () -> {
    for (int i = 0; i < 1_000_000; i++) {
        balance++;    // <-- lambda nay "capture" balance tu enclosing class
    }
};

Thread t1 = new Thread(task, "T1");   // cung 1 task object
Thread t2 = new Thread(task, "T2");   // cung 1 task object
```

→ Lambda `task` "nhìn" thấy `balance` qua scope của class. 2 thread chạy cùng 1 lambda → cùng đụng vào `balance` → race.

**Lambda capture local variable**: Java bắt buộc local var phải `final` hoặc effectively final → không thay đổi được → an toàn:

```java
void f() {
    int x = 0;
    Runnable r = () -> x++;   // COMPILE ERROR - x phai effectively final
}
```

→ Đây là cơ chế Java buộc nghĩ kỹ trước khi share local var.

---

## 6. Sơ đồ minh họa cho `Bai2_RaceCondition.java`

```
+============== JVM ==============+
|                                 |
|  STACK T1          STACK T2     |
|  +-----+           +-----+      |
|  | i=37|           | i=82|      |     <-- 'i' RIENG moi thread, an toan
|  +-----+           +-----+      |
|     |                 |         |
|     | doc/ghi         | doc/ghi |
|     v                 v         |
|  +-----------------------------+|
|  |       METHOD AREA           ||
|  |  Bai2_RaceCondition class:  ||
|  |    static int balance = ??? || <-- 1 BAN DUY NHAT, ca T1 va T2 dap vao
|  |    static int SO_LAN_TANG   ||
|  +-----------------------------+|
|                                 |
|  +-------- HEAP ---------------+|
|  | Runnable task object        || <-- ca T1 va T2 chay cung 1 task
|  | (lambda body)               ||
|  | Thread t1 object            ||
|  | Thread t2 object            ||
|  +-----------------------------+|
+=================================+
```

→ `i` an toàn (stack riêng), `balance` race (1 ô duy nhất ở method area, 2 thread cùng đập).

---

## 7. Ba loại tính chất shared trên heap

| Loại | Ví dụ | Race? |
|---|---|---|
| **Immutable** (không sửa được) | `String`, `Integer`, class có `final` field, no setter | KHÔNG bao giờ race |
| **Effectively isolated** (không thread nào khác cầm ref) | local `new ArrayList<>()` trong method, không escape ra ngoài | KHÔNG race |
| **Mutable + shared ref** | `static Map`, instance field qua shared object | RACE tiềm tàng |

---

## 8. Quy tắc vàng

> **"Shared mutable state"** là nguồn gốc 100% bug concurrency.

Muốn tránh? Chọn 1 trong 3:

1. **Đừng share** — mỗi thread state riêng (như local var).
2. **Đừng mutable** — immutable object: `final` field, no setter, không cho sửa.
3. **Vẫn share + mutable nhưng đồng bộ** — `synchronized`, `Atomic*`, `Lock`, `ConcurrentHashMap`... ← **cả khóa học Java Concurrency dạy cách số 3**.

Cách 1 và 2 thường tốt hơn (Java 21 Virtual Thread + Records cũng đẩy mạnh hướng này).

---

## 9. Tóm tắt 1 trang

- **Stack riêng từng thread → local var an toàn 100%, không cần lock.**
- **Heap chung mọi thread → shared được, nhưng phải có reference mới với tới được.**
- **3 cách object trở thành shared**:
  1. Static field (luôn shared)
  2. Instance field qua reference được nhiều thread cầm
  3. Lambda capture biến từ enclosing scope
- **Race chỉ xảy ra khi: shared + mutable + ≥ 2 thread đụng đồng thời.**
- **Tránh race bằng 1 trong 3 cách**: không share / immutable / đồng bộ (lock/atomic).
