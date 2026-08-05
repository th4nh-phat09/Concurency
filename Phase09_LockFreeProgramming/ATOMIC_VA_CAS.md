# Atomic & CAS — Cộng trừ không cần lock

> Ghi chú core về Atomic class — tool fix race condition cho **đếm số / swap reference đơn lẻ** mà KHÔNG cần `synchronized`. Nhanh hơn lock 5-10x trong tình huống ít contention.
>
> Liên quan: Bài 2 (Race Condition), Bài 3 (synchronized), Bài 7 (volatile), Bài 8 (AtomicInteger). File [HAPPENS_BEFORE.md](HAPPENS_BEFORE.md) cho visibility.

---

## 1. Atomic là gì?

**Atom** trong vật lý = "không thể chia nhỏ thêm". Trong concurrency, **atomic operation** = 1 hành động **không thể bị chen ngang giữa chừng**.

**Đời thường**:
- **KHÔNG atomic**: pha cà phê (3 bước: lấy ly → đổ nước → bỏ cà phê). Người khác có thể chen vào lấy ly khi bạn đang bước 2.
- **Atomic**: bấm nút thang máy. 1 cú bấm. Không ai chen vào "giữa cú bấm" được.

→ Mục tiêu của Atomic class: **biến những thao tác 3 bước thành 1 bước**.

---

## 2. Vì sao `int balance; balance++` KHÔNG atomic?

`balance++` là 3 bước CPU:

```
1. READ  balance vao register     <-- thread khac co the chen vao day
2. ADD   1
3. WRITE register vao balance     <-- hoac chen vao day
```

→ 2 thread cùng `balance++` → đan xen 3 bước → mất update → **race condition** (Bài 2).

---

## 3. AtomicInteger — fix bằng cách nào?

```java
// Bai 2 - SAI
static int balance;
balance++;                       // 3 buoc -> race

// Bai 8 - DUNG
static AtomicInteger balance = new AtomicInteger(0);
balance.incrementAndGet();       // 1 buoc atomic -> khong race
```

**Bonus**: `AtomicInteger` cũng tự lo **visibility** (như `volatile`). Không cần thêm `volatile`.

→ **2 trong 1**: atomicity + visibility.

---

## 4. Cơ chế bên trong: CAS (Compare-And-Swap)

`incrementAndGet()` thần kỳ vậy thôi, bên dưới dùng 1 CPU instruction tên là **CAS** (`lock cmpxchg` trên x86).

### CAS là gì? (đời thường)

> Bạn để 1 tờ tiền 100k ở bàn:
>
> "Nếu tờ tiền vẫn là 100k thì đổi thành 101k. Nếu đã bị ai đổi thành 99k rồi thì đừng làm gì cả."

→ 1 cú duy nhất, không thể bị chen.

### CAS trong Java

`compareAndSet(expected, newValue)`:
- Nếu giá trị hiện tại == `expected` → đổi thành `newValue`, return `true`.
- Nếu khác → không đổi, return `false`.

### Cách `incrementAndGet()` xài CAS

```java
public int incrementAndGet() {
    int oldValue;
    int newValue;
    do {
        oldValue = get();              // doc gia tri hien tai
        newValue = oldValue + 1;       // tinh gia tri moi
    } while (!compareAndSet(oldValue, newValue));   // dat thu, neu bi ai chen thi LAP LAI
    return newValue;
}
```

→ Đây là **CAS retry loop**. Bị thread khác chen → không sao, lặp lại đến khi thành công.

→ Vì không phải chờ lock, không phải block thread → gọi là **lock-free**, nhanh hơn `synchronized` 5-10x trong tình huống ít contention.

### So sánh `synchronized` vs CAS

| `synchronized` | CAS / Atomic |
|---|---|
| Thread không vào được → **ngủ chờ** (block) | Thread bị chen → **thử lại** (không ngủ) |
| OS schedule lại thread → tốn | Vẫn chạy CPU → nhanh |
| Cứng, đơn giản, an toàn | Mềm dẻo, scale tốt khi ít contention |

---

## 5. Các method `AtomicInteger` + mẹo nhớ tên

```java
AtomicInteger n = new AtomicInteger(10);

n.get();                    // doc -> 10
n.set(20);                  // ghi -> 20

n.incrementAndGet();        // ++n  -> 21 (tra MOI)
n.getAndIncrement();        // n++  -> 21 nhung tra 20 (tra CU)

n.decrementAndGet();        // --n
n.getAndDecrement();        // n--

n.addAndGet(5);             // n += 5, tra MOI
n.getAndAdd(5);             // n += 5, tra CU

n.compareAndSet(30, 100);   // neu n == 30 thi set 100, return true
n.updateAndGet(x -> x * 2); // n = n*2 - lambda chay tu dong CAS retry loop
```

### Mẹo vàng nhớ tên

> **Vị trí của "get" quyết định trả CŨ hay MỚI.**
>
> - **`getAnd...`** = `n++` (đếm trước trả sau) → trả **CŨ**.
> - **`...AndGet`** = `++n` (làm trước trả sau) → trả **MỚI**.

Giống `x++` vs `++x` của Java/JS bạn đã quen.

---

## 6. Bài học cốt lõi: TẤT CẢ method Atomic đều atomic

Đây là chỗ fresher hay nhầm:

> **"Chỉ `compareAndSet` mới atomic, các method khác không atomic" — SAI.**

**Sự thật**: tất cả method `incrementAndGet()`, `addAndGet()`, `updateAndGet()`, `getAndIncrement()`, ... đều **gọi CAS retry loop bên trong** → tất cả đều atomic.

→ Cứ dùng method nào tiện, không cần tự viết CAS loop. Trừ trường hợp đặc biệt cần custom logic.

---

## 7. AtomicReference — atomic cho object

```java
static AtomicReference<Config> config = new AtomicReference<>(new Config());

config.set(newConfig);                                  // atomic swap REFERENCE
config.updateAndGet(old -> old.withDebug(true));        // atomic CAS retry
```

**LƯU Ý CỰC QUAN TRỌNG**:
- `AtomicReference` atomic cái **reference** (con trỏ).
- KHÔNG atomic cái **nội dung object**.

→ Object bên trong **PHẢI immutable** (`final` field, no setter). Update = tạo **object mới** + CAS swap reference.

```java
// SAI - object mutable
config.get().setDebug(true);   // race! Nhieu thread cung sua field

// DUNG - immutable + swap
config.updateAndGet(old -> old.withDebug(true));   // tao Config moi, CAS swap
```

---

## 8. Giới hạn Atomic — KHI NÀO KHÔNG ĐỦ

Atomic chỉ làm với **1 biến / 1 object đơn lẻ**. **KHÔNG dùng được** cho 3 trường hợp dưới.

### 8.1. Multi-variable invariant — chuyển tiền A → B

#### Đời thường

Bạn chuyển 100k từ ví A sang ví B:
- Bước 1: rút 100k khỏi ví A.
- Bước 2: bỏ 100k vào ví B.

Giữa bước 1 và 2, **nếu có ai đếm tổng tiền** → họ thấy "ví A = 0, ví B = 0" → tưởng mất 100k.

#### Code

```java
AtomicInteger from = new AtomicInteger(1000);
AtomicInteger to = new AtomicInteger(0);

// Thread T1 - chuyen tien
from.addAndGet(-100);   // (A) -> from = 900
// <-- T2 chen vao day
to.addAndGet(100);      // (B) -> to = 100
```

#### Timeline BUG

```
Thoi gian | T1 (chuyen tien)           | T2 (dem tong tien)
----------|----------------------------|---------------------------
t1        | from.addAndGet(-100)       |
          | -> from = 900              |
t2        |                            | int a = from.get() -> 900
t3        |                            | int b = to.get()   -> 0
t4        |                            | tong = 900 (SAI! le ra 1000)
t5        | to.addAndGet(100)          |
          | -> to = 100                |
```

→ T2 thấy tổng **bị thiếu 100k** dù không ai làm mất tiền. Lỗi vì T2 đọc giữa lúc T1 đang chuyển.

#### Fix

```java
synchronized (lock) {
    from.addAndGet(-100);
    to.addAndGet(100);
}
// T2 doc tong tien cung phai synchronized cung lock
synchronized (lock) {
    int total = from.get() + to.get();
}
```

→ Atomic không cứu được vì atomic chỉ "1 bước". 2 bước cần lock to hơn.

---

### 8.2. Compound op (check-then-act)

#### Đời thường

Bãi đỗ xe có 10 chỗ, 2 bảo vệ A và B đếm xe vào:
- A nhìn bảng: "đang 9 xe, OK còn 1 chỗ" → cho xe 1 vào.
- Cùng lúc B nhìn bảng: "đang 9 xe, OK còn 1 chỗ" → cho xe 2 vào.
- Cả 2 cùng tăng đếm → **11 xe trong bãi 10 chỗ → tràn**.

Vấn đề: giữa lúc A "nhìn bảng" và "cho vào", B chen vào nhìn.

#### Code

```java
AtomicInteger counter = new AtomicInteger(0);

if (counter.get() < 10) {        // (1) check
    counter.incrementAndGet();   // (2) act
}
```

Cả (1) và (2) **atomic riêng** → nhưng giữa (1) và (2) thread khác có thể chen.

#### Timeline BUG

```
Thoi gian | T1                          | T2
----------|-----------------------------|------------------------
t1        | counter.get() = 9 -> OK     |
t2        |                             | counter.get() = 9 -> OK
t3        | counter.incrementAndGet()   |
          | -> counter = 10             |
t4        |                             | counter.incrementAndGet()
          |                             | -> counter = 11  (TRAN!)
```

#### Fix 1: synchronized block (đơn giản)

```java
synchronized (lock) {
    if (counter.get() < 10) {
        counter.incrementAndGet();
    }
}
```

#### Fix 2: CAS retry thủ công (lock-free)

```java
while (true) {
    int current = counter.get();
    if (current >= 10) {
        return;   // het cho, bo
    }
    if (counter.compareAndSet(current, current + 1)) {
        return;   // dat thanh cong, xong
    }
    // bi thread khac chen -> lap lai
}
```

→ CAS đảm bảo "chỉ tăng nếu giá trị vẫn là `current`". Bị chen → CAS fail → loop lại check + act.

→ Đây là pattern **"atomic compound op"** — nâng cao của Atomic.

---

### 8.3. Cần lock với timeout / interruptible

→ Phải dùng `ReentrantLock` (Bài 9). Atomic không có khái niệm "đợi tối đa X giây".

---

## 9. Bẫy ABA (mention sơ — fresher KHÔNG cần lo)

### Đời thường

Bạn để 1 cuốn sổ trên bàn (giá trị **A**). Đi pha cà phê quay lại, vẫn thấy cuốn sổ trên bàn (vẫn **A**). Bạn nghĩ: **"không ai đụng vào"**.

Nhưng thực tế:
- Lúc bạn đi: ai đó cầm cuốn sổ đi (giá trị thành **B** = trống).
- Lúc bạn về: họ trả cuốn sổ lại (giá trị về lại **A**).

Nhìn từ ngoài: "không thay đổi". Nhưng có người đã đụng và có thể đã đọc/sửa nội dung.

→ **CAS chỉ biết "giá trị bằng nhau", không biết "ai đã đụng giữa chừng".**

### Code minh họa BUG (stack lock-free)

```java
class Stack {
    AtomicReference<Node> top = new AtomicReference<>();

    void pop() {
        Node oldTop = top.get();        // doc top = A
        Node newTop = oldTop.next;       // newTop = B
        // <-- thread khac chen vao day
        top.compareAndSet(oldTop, newTop);
    }
}
```

### Kịch bản ABA cụ thể

Stack ban đầu: `top -> A -> B -> C`

```
Thoi gian | T1 (muon pop A)             | T2
----------|-----------------------------|---------------------------
t1        | oldTop = top.get() -> A     |
t2        | newTop = A.next    -> B     |
t3        |                             | pop A -> stack: B -> C
t4        |                             | pop B -> stack: C
t5        |                             | push A LAI -> stack: A -> C
          |                             | (A.next gio la C, khong phai B!)
t6        | compareAndSet(A, B)         |
          | THANH CONG! top = B         |
          | NHUNG B da bi pop tu lau    |
          | -> stack hong               |
```

→ CAS thấy `top` vẫn là `A` → set `B` → **nhưng B đã bị pop**, không thuộc stack nữa → corrupt.

### Khi nào ABA gây bug, khi nào không?

| Loại data | ABA gây bug? | Lý do |
|---|---|---|
| `AtomicInteger` (counter, ID) | KHÔNG | Số 5 chỉ là số 5, không có "danh tính" |
| `AtomicReference<Immutable>` | KHÔNG | Object immutable không thể thay đổi nội dung |
| `AtomicReference<Node>` (linked list, stack lock-free) | **CÓ** | Reference cũ có thể trỏ tới object đã bị "tái sử dụng" |
| Object pool (recycle object) | CÓ | Object cũ về pool, được dùng lại với state khác |

### Fix: AtomicStampedReference

Mỗi giá trị kèm 1 **"stamp" (số phiên bản)** — mỗi lần set tăng stamp. CAS check **cả giá trị + stamp**.

```java
AtomicStampedReference<Node> top = new AtomicStampedReference<>(initial, 0);

int[] stampHolder = new int[1];
Node oldTop = top.get(stampHolder);
int oldStamp = stampHolder[0];

// ... lam viec ...

top.compareAndSet(oldTop, newTop, oldStamp, oldStamp + 1);
// neu stamp da khac -> fail (du gia tri co the giong)
```

→ A → B → A: stamp tăng 2 lần → CAS fail vì stamp khác.

### Fresher có cần lo không?

**KHÔNG**. Bẫy ABA chỉ xuất hiện khi:
- Tự viết data structure lock-free (linked list, stack, queue).
- Object pool tái sử dụng object cũ.

Với code backend đời thường:
- Dùng `AtomicInteger` → không có ABA.
- Dùng `AtomicReference<Immutable>` → không có ABA.
- Dùng `ConcurrentHashMap`, `BlockingQueue` → JDK đã handle nội bộ.

→ **Senior backend cũng hiếm khi đụng**. Biết tồn tại là đủ.

---

## 10. Liên hệ happens-before

`AtomicInteger` cũng cover happens-before (như `volatile`):

```java
AtomicInteger counter;
counter.set(10);    // (A) tao happens-before
// thread khac:
counter.get();      // (B) chac chan thay 10
```

→ Quy tắc tương tự volatile (xem [HAPPENS_BEFORE.md](HAPPENS_BEFORE.md)). KHÔNG cần `volatile AtomicInteger` — vô nghĩa.

---

## 11. Bảng tổng kết — khi nào dùng cái gì?

| Tình huống | Tool | Ví dụ |
|---|---|---|
| Cờ boolean (single write) | `volatile boolean` | `volatile boolean running` |
| Đếm số (++, +=, --) | `AtomicInteger` / `AtomicLong` | `AtomicInteger requestCount` |
| Swap reference object immutable | `AtomicReference<T>` | `AtomicReference<Config>` |
| Sửa nhiều biến cùng lúc | `synchronized` / `Lock` | Chuyển tiền A → B |
| Compound op (check-then-act) | `synchronized` / `Lock` / CAS retry | "Nếu chưa có thì add" |
| Lock có timeout / interrupt | `ReentrantLock` | Bài 9 |
| Map shared | `ConcurrentHashMap` | Bài 10 |
| Producer-consumer | `BlockingQueue` | Bài 11 |

---

## 12. Tóm gọn 5 dòng

1. **Atomic = thao tác 1 bước, không thể bị chen.**
2. **`AtomicInteger`** biến `int++` 3 bước → 1 bước, dùng CPU instruction CAS bên dưới.
3. **CAS retry loop** = lock-free, nhanh hơn `synchronized` 5-10x trong tình huống ít contention.
4. **Mọi method Atomic đều atomic** — không phải chỉ `compareAndSet`. Mẹo tên: `getAndX` = trả CŨ, `XAndGet` = trả MỚI.
5. **Giới hạn**: chỉ với 1 biến/object đơn lẻ. Multi-variable / compound op → vẫn phải `synchronized` / `Lock`.

---

## 13. Khi nào áp dụng kiến thức này?

- **Đếm request, ID generator, counter shared**: `AtomicInteger` / `AtomicLong`.
- **Cờ shutdown 2 trạng thái** (running -> stopped, idle -> busy): `compareAndSet`.
- **Hot-reload config** (swap reference object immutable): `AtomicReference<Config>`.
- **Đụng vào việc sửa nhiều biến đồng thời** (chuyển tiền, transaction): KHÔNG dùng Atomic, dùng `synchronized` / `Lock` / DB transaction.
- **Tự viết lock-free data structure**: học sâu về `AtomicStampedReference`, ABA, memory ordering — ngoài scope khóa này.
