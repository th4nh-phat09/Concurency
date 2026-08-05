# Data Race vs Race Condition trong Java Multithreading

## Tổng quan

**Data Race** và **Race Condition** là hai khái niệm khác nhau nhưng thường đi cùng nhau trong lập trình đa luồng.

---

## Data Race

### Định nghĩa
Xảy ra khi **2 thread cùng truy cập một biến shared** mà không có synchronization, trong đó ít nhất một thread đang **ghi** vào biến đó.

### Ví dụ

```java
int count = 0; // shared variable

// Thread A
count++; // đọc → tăng → ghi

// Thread B
count++; // đọc → tăng → ghi

// Expected: 2
// Got: 1 (có thể!) ❌
```

**Tại sao ra 1?** Vì `count++` không phải atomic — nó gồm 3 bước: đọc, tăng, ghi. Nếu A và B cùng đọc `count = 0` trước khi ai ghi lại, cả hai ghi `1` → mất một lần tăng.

### Cách fix

```java
// Cách 1: synchronized
synchronized (lock) {
    count++;
}

// Cách 2: AtomicInteger
AtomicInteger count = new AtomicInteger(0);
count.incrementAndGet();
```

---

## Race Condition

### Định nghĩa
Xảy ra khi **kết quả của chương trình phụ thuộc vào thứ tự thực thi của các thread**. Đây là lỗi *logic*, không chỉ là lỗi kỹ thuật.

### Ví dụ — Check-then-Act

```java
// Thread A và Thread B cùng chạy đoạn này
if (balance >= 100) {       // ← cả hai cùng check: true
    withdraw(100);          // ← cả hai đều rút!
}

// balance ban đầu = 100
// Expected: rút 1 lần, balance = 0
// Got: rút 2 lần, balance = -100 ❌
```

Dù từng operation có thể được sync riêng, nhưng **khoảng trống giữa check và act** vẫn tạo ra race condition.

### Cách fix

```java
synchronized (this) {
    if (balance >= 100) {   // check và act trong cùng 1 critical section
        withdraw(100);
    }
}
```

---

## Điểm khác nhau cốt lõi

| | Data Race | Race Condition |
|---|---|---|
| **Bản chất** | Lỗi kỹ thuật | Lỗi logic |
| **Nguyên nhân** | Thiếu synchronization | Sai thứ tự thực thi |
| **Có thể xảy ra khi** | Không có sync | Kể cả khi đã sync |
| **Luôn gây bug?** | Không (đôi khi "may mắn") | Không (phụ thuộc timing) |
| **Fix bằng** | `synchronized`, `Atomic*`, `volatile` | Thiết kế lại critical section |

---

## Quan hệ giữa hai khái niệm

```
Data Race  ──thường gây ra──▶  Race Condition
                                      ▲
                              (nhưng RC có thể tồn tại
                               mà không cần data race!)
```

- Data race **thường dẫn đến** race condition
- Race condition **không cần** data race để tồn tại
- Fix data race **chưa chắc** fix được race condition

---

## Ví dụ Race Condition không có Data Race

```java
// Dùng ConcurrentHashMap — không có data race
ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();

// Thread A
if (!map.containsKey("key")) {      // check
    map.put("key", 1);              // act
}

// Thread B (chạy cùng lúc)
if (!map.containsKey("key")) {      // check → cũng thấy chưa có
    map.put("key", 2);              // act → ghi đè!
}
// Không có data race (ConcurrentHashMap lo rồi)
// Nhưng vẫn có race condition ở logic check-then-act ❌
```

**Fix:** Dùng `map.putIfAbsent("key", 1)` — atomic check-and-act.

---

## Tóm tắt nhanh

> **Data race** = thiếu `synchronized` / `volatile` / `Atomic*`
>
> **Race condition** = logic sai, thứ tự thực thi ảnh hưởng kết quả
>
> Cả hai đều nguy hiểm vì **bug xuất hiện không nhất quán** — chạy 100 lần mới lỗi 1 lần.