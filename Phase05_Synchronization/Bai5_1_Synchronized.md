# Bài 5.1 — `synchronized`: Ghi chú bản chất + các bẫy hay dính

>Nhớ câu này là chuẩn nhất:
>synchronized(acc) chỉ chặn những code khác cũng đang muốn lấy chính monitor acc. Nó không khóa toàn bộ object acc.
> File này gom toàn bộ câu hỏi "đào tới gốc" mình hỏi trước khi vào Bài 3, cùng các trường hợp dùng SAI để rút kinh nghiệm. Quên thì đọc lại file này.
>
> Liên quan: [Bai5_1_Synchronized.java](Bai5_1_Synchronized.java), [CAC_BIEN_SHARED_MEMORY.md](CAC_BIEN_SHARED_MEMORY.md), Phase 4 (Race Condition), bug autoboxing ở Shared Memory, Deadlock ở Phase 7.

---

## 0. Câu thần chú gói cả bài

> **`synchronized` không khóa BIẾN — nó mượn ổ khóa (monitor) của một OBJECT. Chỉ thread nào xin CÙNG ổ khóa đó mới phải xếp hàng đợi nhau. Ai không xin ổ khóa thì chạy thẳng, không bị chặn.**

---

## 1. Bản chất: khóa object, không phải khóa biến

- Biến `balance` (primitive) chỉ là vài byte trong RAM. Phần cứng **không có cơ chế khóa 1 ô nhớ** để cấm mọi truy cập — lệnh đọc/ghi CPU không bao giờ hỏi "ô này có khóa không?".
- ⇒ Khóa **buộc phải là "thỏa thuận" (cooperative)**: một cái token/cờ hiệu mà các thread tự giác cầm.
- **Mọi object trong Java đều có sẵn 1 ổ khóa gắn trong header** (gọi là **monitor**). `synchronized(obj)` = "mượn ổ khóa gắn sẵn của `obj`". Mình **không tạo** ổ khóa, chỉ **chọn mượn** ổ khóa của object nào.
- Primitive (`int`, `long`...) **không phải object → không có monitor → không khóa lên nó được**.

---

## 2. "Thỏa thuận quân tử" + "thằng trèo cửa sổ"

- Ổ khóa giống thỏa thuận quân tử: **chỉ ràng buộc ai chịu cầm chung cái chìa.**
- Thread nào **không qua `synchronized`** mà đụng thẳng biến (`balance++`) → **KHÔNG bị chặn** → vẫn race. Đây là "thằng trèo cửa sổ".
- ⇒ Muốn an toàn: **MỌI chỗ đụng biến đều phải `synchronized` với CÙNG 1 ổ khóa.** Sót 1 chỗ là toang.

### Cách chặn thằng trèo cửa sổ: `private`
- Để field `private` → trình biên dịch **CẤM** code ngoài class đụng trực tiếp → ép mọi đường đi qua method có khóa.
- ⇒ `private` không chỉ để "che giấu" — nó là **công cụ ép buộc thread-safety** (biến thỏa thuận quân tử thành luật cứng).
- Trong `BanCaServer.java` gần như mọi field đều `private` — không phải ngẫu nhiên.

---

## 3. Cốt lõi: CÙNG lock → chặn nhau / KHÁC lock → KHÔNG chặn

> `synchronized(A)` và `synchronized(B)` chỉ chặn nhau khi **A và B là CÙNG 1 object**. Khác object = khác ổ khóa = hai cửa độc lập = không ai đợi ai.

- Đây là bài học trung tâm của Bài 3.
- Con dao 2 lưỡi:
  - Dùng đúng (private lock) → giấu ổ khóa, tránh người ngoài phá.
  - Dùng sai (2 thread cần đồng bộ mà lỡ xài 2 ổ khóa khác nhau) → **tưởng đã khóa mà thực ra không → vẫn race**. ⚠️ Bug fresher kinh điển.

---

# 4. Khóa `this` vs `private final Object lock`

Khi dùng `synchronized`, Java cần một **object làm ổ khóa (lock/monitor)**.

Có 2 cách thường gặp:

```java
synchronized (this) {
    // ...
}
```

hoặc:

```java
private final Object lock = new Object();

synchronized (lock) {
    // ...
}
```

---

## 4.1. `synchronized` method = khóa `this`

Ví dụ:

```java
class Counter {
    private int count = 0;

    public synchronized void inc() {
        count++;
    }
}
```

Viết đầy đủ tương đương:

```java
class Counter {
    private int count = 0;

    public void inc() {
        synchronized (this) {
            count++;
        }
    }
}
```

Tức là:

```text
synchronized method
        ↓
synchronized (this)
        ↓
Khóa chính object hiện tại
```

Ví dụ:

```java
Counter counter = new Counter();
```

thì:

```text
counter
  ↓
┌─────────────────┐
│ Counter object  │
│                 │
│ count = 10      │
│                 │
│ 🔒 this         │
└─────────────────┘
```

### Khi nào cách này ổn?

Code nhỏ, class đơn giản, và object không bị code bên ngoài dùng làm lock thì:

```java
public synchronized void inc() {
    count++;
}
```

rất tiện và dễ đọc.

**Không phải `synchronized(this)` là sai.**

---

# 4.2. Vấn đề khi khóa `this`

Vấn đề nằm ở chỗ:

> `this` là object mà bên ngoài có thể cầm được.

Ví dụ:

```java
class TaiKhoan {
    private int balance = 1000;

    public synchronized void napTien(int x) {
        balance += x;
    }

    public synchronized void rutTien(int x) {
        balance -= x;
    }
}
```

Hai method trên thực chất đều khóa:

```java
synchronized (this)
```

Tức là:

```text
TaiKhoan acc
      │
      ├── balance
      │
      └── 🔒 this
```

Bây giờ code bên ngoài cũng có thể khóa `acc`:

```java
TaiKhoan acc = new TaiKhoan();

synchronized (acc) {
    Thread.sleep(10000);
}
```

Thread này đang giữ `acc` làm lock trong 10 giây.

Trong lúc đó thread khác gọi:

```java
acc.napTien(100);
```

thì:

```text
Thread A                    Thread B

synchronized(acc)
      ↓
   🔒 giữ lock
      ↓
   sleep 10s

                            acc.napTien()
                                  ↓
                         synchronized(this)
                                  ↓
                              🔒 cần lock
                                  ↓
                              BLOCK ❌
```

Thread A thậm chí **không đụng tới `balance`**, nhưng Thread B vẫn bị block.

Đây gọi là:

> **Block oan** — code bên ngoài giữ lock của mình dù không liên quan đến logic của mình.

---

# 4.3. Dùng `private final Object lock`

Thay vì lấy chính object `TaiKhoan` làm lock, ta tạo một object riêng:

```java
class TaiKhoan {
    private int balance = 1000;

    private final Object lock = new Object();

    public void napTien(int x) {
        synchronized (lock) {
            balance += x;
        }
    }

    public void rutTien(int x) {
        synchronized (lock) {
            balance -= x;
        }
    }
}
```

Bây giờ object sẽ giống:

```text
TaiKhoan acc
│
├── balance = 1000
│
└── 🔒 lock
```

`lock` được khai báo:

```java
private final Object lock = new Object();
```

Nghĩa là:

### `private`

Code bên ngoài không thể lấy lock:

```java
acc.lock; // ❌ không truy cập được
```

### `final`

Biến `lock` không thể trỏ sang object khác sau khi khởi tạo:

```java
lock = new Object(); // ❌
```

Điều này rất quan trọng vì ta muốn **một ổ khóa cố định** bảo vệ `balance`.

---

# 4.4. Lúc này bên ngoài không thể phá lock của mình

Code bên ngoài có thể:

```java
TaiKhoan acc = new TaiKhoan();
```

nhưng không biết object nào là lock.

Nó không thể làm:

```java
synchronized (acc.lock) {
    // ❌ không truy cập được
}
```

Trong khi bên trong class:

```java
synchronized (lock) {
    balance += x;
}
```

vẫn hoạt động bình thường.

Ta đã tách:

```text
Object business
      │
      ├── balance
      │
      └── private lock 🔒
             ↑
             │
       chỉ class biết
```

Đây chính là **encapsulation của lock**.

---

# 4.5. Vì sao `final` quan trọng?

Giả sử không có `final`:

```java
private Object lock = new Object();
```

Sau đó có thể vô tình:

```java
lock = new Object();
```

Khi đó các thread có thể đang khóa object cũ, trong khi thread khác lại khóa object mới.

Ví dụ:

```text
Thread A
   ↓
synchronized(lock cũ)
   ↓
🔒 lock cũ


lock = lock mới


Thread B
   ↓
synchronized(lock mới)
   ↓
🔒 lock mới
```

Hai thread tưởng đang dùng cùng lock nhưng thực tế:

```text
🔒 lock cũ    ≠    🔒 lock mới
```

→ mất tác dụng đồng bộ.

Vì vậy thường viết:

```java
private final Object lock = new Object();
```

để lock **cố định suốt vòng đời object**.

---

# 4.6. Một ví dụ đầy đủ

```java
class TaiKhoan {

    private int balance = 1000;

    // Lock riêng để bảo vệ balance
    private final Object lock = new Object();

    public void napTien(int amount) {
        synchronized (lock) {
            balance += amount;
        }
    }

    public void rutTien(int amount) {
        synchronized (lock) {
            if (balance >= amount) {
                balance -= amount;
            }
        }
    }

    public int getBalance() {
        synchronized (lock) {
            return balance;
        }
    }
}
```

Ở đây ta có:

```text
                    TaiKhoan
                       │
             ┌─────────┴─────────┐
             │                   │
          balance             private lock
             │                   │
       shared state          🔒 bảo vệ
             │                   │
             └──────────┬────────┘
                        │
                  synchronized
```

Ba method:

```text
napTien()
rutTien()
getBalance()
```

đều dùng **cùng một lock**.

Vì vậy nếu:

```text
Thread A → napTien()
Thread B → rutTien()
Thread C → getBalance()
```

thì chúng phải tranh nhau cùng một lock:

```text
             🔒 lock
                │
       ┌────────┼────────┐
       ↓        ↓        ↓
      T1       T2       T3
   napTien   rutTien  getBalance
```

Tại một thời điểm chỉ một thread được vào critical section.

---

# 4.7. Có thể có nhiều lock

Khi class lớn hơn, ta thậm chí có thể chia lock:

```java
class UserManager {

    private final Object balanceLock = new Object();
    private final Object profileLock = new Object();

    private int balance;
    private String name;

    public void updateBalance(int amount) {
        synchronized (balanceLock) {
            balance += amount;
        }
    }

    public void updateName(String name) {
        synchronized (profileLock) {
            this.name = name;
        }
    }
}
```

Lúc này:

```text
balance ──→ 🔒 balanceLock

name    ──→ 🔒 profileLock
```

Hai operation không liên quan có thể chạy đồng thời:

```text
Thread A                    Thread B

balanceLock                 profileLock
     ↓                           ↓
updateBalance()             updateName()
     ↓                           ↓
     chạy                      chạy
```

Đây là một ưu điểm lớn của việc **dùng lock riêng thay vì khóa cả `this`**.

---

# 4.8. Khi nào dùng cách nào?

### `synchronized method`

```java
public synchronized void inc() {
    count++;
}
```

Dùng tốt khi:

* Class đơn giản.
* Critical section đơn giản.
* Không cần nhiều loại lock.
* Không lo code bên ngoài dùng object làm lock.

Ưu điểm:

```text
Gọn
Dễ đọc
Dễ viết
```

---

### `private final Object lock`

```java
private final Object lock = new Object();

public void inc() {
    synchronized (lock) {
        count++;
    }
}
```

Dùng khi:

* Muốn **ẩn lock khỏi bên ngoài**.
* Muốn kiểm soát rõ data nào được bảo vệ bởi lock nào.
* Class phức tạp hơn.
* Có nhiều nhóm shared state.
* Muốn tránh việc bên ngoài vô tình lock object của mình.

---

# 4.9. Chốt tư duy

Đừng nhớ đơn giản rằng:

> "`synchronized(this)` xấu, `private final Object lock` tốt."

Mà hãy nhớ:

```text
synchronized(this)
       ↓
Dùng chính object làm lock
       ↓
Đơn giản nhưng object đó có thể bị bên ngoài
dùng làm lock
```

Còn:

```text
private final Object lock
       ↓
Tạo lock riêng
       ↓
private → bên ngoài không lấy được
final   → lock không bị đổi
       ↓
Class kiểm soát hoàn toàn lock
```

Và quan trọng nhất:

> **Lock nên thuộc về logic mà nó bảo vệ.**

Ví dụ:

```java
private int balance;

private final Object balanceLock = new Object();
```

rồi:

```java
synchronized (balanceLock) {
    balance += amount;
}
```

Có thể đọc tư duy này thành:

```text
balance
   ↓
được bảo vệ bởi
   ↓
balanceLock
```

Đây là cách suy nghĩ quan trọng hơn việc chỉ nhớ cú pháp `synchronized`.


### ⭐ Insight quan trọng: vì sao private lock cứu được vụ "block oan"?
- Sau khi đổi: `napTien()` khóa lên **`lock`**, còn người ngoài `synchronized(acc)` khóa lên **`acc`** → **HAI ổ khóa KHÁC NHAU**.
- Người ngoài giữ ổ khóa của `acc` bao lâu cũng kệ → `napTien()` dùng ổ khóa của `lock`, **chạy phà phà không đợi**.
- Ví von: nhân viên chuyển sang đi **cửa hông bí mật** (`lock`); người lạ ngồi canh **cửa chính** (`acc`) → canh nhầm cửa, vô hại.
- ⇒ private lock không "cấm" người ngoài khóa, mà **dời ổ khóa thật sang chỗ người ngoài không với tới**.

---

## 5. Khi nào BẮT BUỘC tạo ổ khóa riêng (không khóa thẳng được)

| Tình huống | Khóa lên cái gì |
|---|---|
| Tăng field của object, object đứng yên | `synchronized(this)` / synchronized method — gọn ✅ |
| Bảo vệ biến **primitive** (`int`, `long`) | PHẢI tạo `private final Object lock` (primitive không có monitor) |
| Object **bị gán lại** (`x = new ...`) | PHẢI lock riêng (`final`) — khóa theo object cũ, gán lại là lạc ổ khóa |
| Muốn **giấu ổ khóa** khỏi người ngoài | `private final Object lock` |

### ⚠️ Bug autoboxing — "ổ khóa đổi mỗi lần" (đã dính ở Bài 4)
```java
static Integer balance = 0;
synchronized (balance) { balance++; }   // SAI! vo dung, van race
```

**Vì sao "ổ khóa đổi mỗi lần"?** Vì `Integer` là **immutable** (không sửa được). `balance++` không sửa Integer cũ mà:
1. unbox `@A` → lấy int `0`
2. `+ 1` → `1`
3. box lại → tạo **Integer object MỚI `@B`**
4. `balance = @B` → balance **trỏ sang object khác**, bỏ `@A` cho GC

`synchronized(balance)` = mượn ổ khóa của *object balance đang trỏ tới lúc đó*. Mà object đó đổi liên tục sau mỗi `++`:
- Thread 1: `synchronized(balance)` lúc balance trỏ `@A` → khóa `@A`
- Sau `++`, balance trỏ `@B`
- Thread 2: `synchronized(balance)` lúc balance trỏ `@B` → khóa `@B` (KHÁC `@A`!)
- ⇒ hai thread khóa hai object khác nhau → rơi vào "khác lock → không chặn" → **vẫn race**

**Ví von**: ổ khóa là cái cửa gắn biển "balance". Mỗi lần `++` lại xây cửa MỚI rồi dời biển "balance" sang cửa mới. Người trước gác cửa cũ, người sau gác cửa mới → hai người gác hai cửa khác nhau → chẳng ai chặn ai.

**Fix**: khóa lên object **đứng yên**:
```java
static int balance = 0;                     // int thuong, ++ truc tiep, khong de object moi
static final Object lock = new Object();     // final -> 1 cua DUY NHAT, dung yen mai mai
synchronized (lock) { balance++; }           // luc nao cung khoa dung 1 cua -> het race
```
⇒ Quy tắc: ổ khóa phải là **object cố định** (thường để `final`). Đừng bao giờ khóa lên thứ bị gán lại / autobox.

### ⚠️ Đừng khóa lên object bị thay
```java
private Player champion = new Player();
synchronized (champion) {
    champion = new Player();   // gan champion qua object MOI -> lan sau khoa object khac -> loan
}
```
⇒ Chỉ khóa lên object **đứng yên** (`final` đảm bảo điều đó).

---

## 6. Khóa object KHÔNG đóng băng cả object

> Khóa 1 object chỉ làm **thread xin cùng ổ khóa** phải đợi. Các hoạt động khác **không liên quan ổ khóa** vẫn chạy bình thường.

Ví dụ: A đang trong `tang()` (giữ ổ khóa `this`), B gọi hàm khác:

| B gọi | synchronized? | Kết quả |
|---|---|---|
| `tang()` | có (this) | BỊ CHẶN |
| `giam()` | có (this) | BỊ CHẶN (cùng ổ khóa `this`) |
| `xem()` | không | CHẠY LIỀN (không xin ổ khóa) |
| `inLog()` | không | CHẠY LIỀN |

- **TẤT CẢ synchronized method của cùng 1 object dùng CHUNG ổ khóa `this`** ⇒ chúng chặn lẫn nhau, dù là method khác nhau.
- Hàm không synchronized = "thằng trèo cửa sổ" → chạy tự do nhưng có thể đọc data dở dang.
- Bẫy hiệu năng: 2 synchronized method đụng **data khác nhau** vẫn chặn oan nhau vì chung `this` → giải bằng **lock splitting** (mỗi nhóm data 1 ổ khóa riêng — học sau).

---

## 7. Trade-off (luôn nhớ)

- `synchronized` **đúng nhưng CHẬM**: thread phải xếp hàng → mất tính song song.
- Nguyên tắc: **khóa càng nhỏ (ít code trong phòng) càng tốt** — chỉ bọc đúng đoạn đụng shared data, đừng bọc cả method dài.
- Vì chậm nên production hay né bằng: gom vào 1 thread (confinement), `AtomicInteger` (Bài 8), `ConcurrentHashMap` (Bài 10). Nhưng phải hiểu `synchronized` trước mới biết vì sao muốn né.

---

## 8. Checklist các trường hợp dùng SAI (rút kinh nghiệm)

1. ❌ **Khác ổ khóa mà tưởng đã đồng bộ** → 2 thread xài 2 lock → vẫn race.
2. ❌ **Sót 1 chỗ không khóa** (thằng trèo cửa sổ) → 1 đường đụng biến không qua lock → vẫn race.
3. ❌ **Khóa lên primitive / Integer autobox** → ổ khóa đổi mỗi lần → vô dụng.
4. ❌ **Khóa lên object bị gán lại** → lạc ổ khóa.
5. ❌ **Khóa `this` ở class công khai** → lộ ổ khóa → block oan / deadlock từ code ngoài.
6. ❌ **Bọc khóa quá to** (cả method dài) → chậm, mất song song không cần thiết.
7. ❌ **Quên field `private`** → người ngoài đụng thẳng → phá vỡ thỏa thuận.
8. ❌ **Tưởng khóa object là đóng băng cả object** → thật ra hàm không-synchronized vẫn chạy.

---

## 9. Tóm tắt 1 dòng cho mỗi ý

- Khóa object, không khóa biến.
- Mọi object có monitor sẵn; synchronized = mượn nó.
- Chỉ cùng ổ khóa mới chặn nhau.
- Mọi chỗ đụng biến phải cùng 1 ổ khóa; `private` ép buộc điều đó.
- Khóa `this` tiện nhưng lộ ổ khóa; `private final Object lock` an toàn hơn.
- Primitive / object-bị-gán-lại → bắt buộc lock riêng `final`.
- Khóa object ≠ đóng băng object; chỉ synchronized method chặn nhau.
- Đúng nhưng chậm → khóa nhỏ thôi, và có cách né tốt hơn ở các bài sau.
