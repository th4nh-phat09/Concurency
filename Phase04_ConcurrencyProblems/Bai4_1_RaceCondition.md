# Race Condition trong Java

## Race Condition là gì?

**Race Condition** xảy ra khi **nhiều thread cùng truy cập và thay đổi một vùng dữ liệu dùng chung (Shared Resource) mà không có cơ chế đồng bộ**.

Kết quả cuối cùng sẽ **phụ thuộc vào thứ tự thực thi của các thread**, và thứ tự này do Scheduler quyết định nên **không thể dự đoán trước**.

> Race Condition là một trong những lỗi phổ biến và nguy hiểm nhất trong lập trình đa luồng.

---

# Shared Resource là gì?

Shared Resource là bất kỳ dữ liệu nào được nhiều thread cùng truy cập.

Ví dụ:

* Biến đếm (`counter`)
* Số dư tài khoản (`balance`)
* Danh sách (`List`)
* `HashMap`
* Object dùng chung

Ví dụ:

```java
class Counter {
    int count = 0;
}
```

Nếu nhiều thread cùng sửa `count` thì có thể xảy ra Race Condition.

---

# Ví dụ đơn giản

Giả sử có:

```java
int count = 0;
```

Hai thread cùng thực hiện:

```java
count++;
```

Nhiều người nghĩ:

```text
0

↓

1

↓

2
```

Nhưng thực tế chưa chắc.

---

# count++ không phải là một thao tác

Đây là điều quan trọng nhất cần nhớ.

Dòng:

```java
count++;
```

Thực chất JVM thực hiện gần giống:

```java
temp = count;

temp = temp + 1;

count = temp;
```

Có **3 bước**.

Không phải 1 bước.

---

# Race Condition xảy ra như thế nào?

Ban đầu:

```text
count = 0
```

Thread A:

```text
Đọc count

↓

temp = 0
```

Scheduler chuyển CPU sang Thread B.

Thread B:

```text
Đọc count

↓

temp = 0

↓

temp++

↓

temp = 1

↓

count = 1
```

Scheduler quay lại Thread A.

Thread A vẫn còn:

```text
temp = 0

↓

temp++

↓

temp = 1

↓

count = 1
```

Kết quả:

```text
count = 1
```

Trong khi đáng lẽ phải là:

```text
count = 2
```

Một lần tăng đã bị mất.

Đây gọi là:

> **Lost Update**

---

# Minh họa

```text
Ban đầu

count = 0

────────────────────────────

Thread A

Đọc count = 0

↓

(temp = 0)

──────── Scheduler ────────

Thread B

Đọc count = 0

↓

temp++

↓

count = 1

──────── Scheduler ────────

Thread A

temp++

↓

count = 1

────────────────────────────

Kết quả cuối

count = 1 ❌
```

---

# Ví dụ thực tế

```java
class Counter {

    int count = 0;

    public void increment() {
        count++;
    }
}
```

Tạo hai thread:

```java
Counter counter = new Counter();

Thread t1 = new Thread(() -> {
    for (int i = 0; i < 100000; i++) {
        counter.increment();
    }
});

Thread t2 = new Thread(() -> {
    for (int i = 0; i < 100000; i++) {
        counter.increment();
    }
});

t1.start();
t2.start();

t1.join();
t2.join();

System.out.println(counter.count);
```

Kỳ vọng:

```text
200000
```

Nhưng kết quả có thể là:

```text
198745
```

hoặc

```text
199321
```

hoặc

```text
199999
```

Mỗi lần chạy có thể khác nhau.

---

# Vì sao kết quả khác nhau?

Vì Scheduler.

Scheduler quyết định:

```text
Thread A chạy lúc nào

↓

Thread B chạy lúc nào

↓

Có bị Context Switch hay không
```

Nếu Context Switch xảy ra giữa 3 bước của `count++` thì Race Condition xuất hiện.

---

# Race Condition chỉ xảy ra khi đủ 3 điều kiện

## 1. Có nhiều thread

Ví dụ:

```text
Thread A

Thread B
```

---

## 2. Có Shared Resource

Ví dụ:

```java
int count;
```

Nếu mỗi thread có biến riêng thì sẽ không có Race Condition.

---

## 3. Có ít nhất một thread ghi dữ liệu

Ví dụ:

```java
count++;
```

Nếu tất cả chỉ đọc:

```java
System.out.println(count);
```

thì thường không xảy ra Race Condition.

---

# Những ví dụ thường gặp

## Tăng biến đếm

```java
count++;
```

---

## Trừ tiền

```java
balance -= 100;
```

---

## Thêm phần tử

```java
list.add(user);
```

---

## Ghi HashMap

```java
map.put(key, value);
```

Nếu dùng `HashMap` thông thường trong nhiều thread cũng có thể gây lỗi.

---

# Race Condition có nguy hiểm không?

Rất nguy hiểm.

Ví dụ tài khoản ngân hàng:

```text
Balance = 1000
```

Thread A:

```text
Rút 700
```

Thread B:

```text
Rút 500
```

Nếu Race Condition xảy ra:

```text
Balance = 300
```

hoặc

```text
Balance = 500
```

Trong khi kết quả đúng phải là:

```text
Không đủ tiền
```

Đây là lý do các hệ thống ngân hàng phải đồng bộ rất chặt chẽ.

---

# Làm sao tránh Race Condition?

Java cung cấp nhiều cơ chế:

* `synchronized`
* `ReentrantLock`
* `AtomicInteger`
* `ConcurrentHashMap`
* `Semaphore`
* ...

Đơn giản nhất là:

```java
public synchronized void increment() {
    count++;
}
```

Lúc này chỉ một thread được phép thực hiện `increment()` tại một thời điểm.

---

# Tóm tắt

| Khái niệm       | Ý nghĩa                                                                           |
| --------------- | --------------------------------------------------------------------------------- |
| Race Condition  | Nhiều thread cùng thao tác dữ liệu dùng chung dẫn đến kết quả không xác định      |
| Shared Resource | Dữ liệu được nhiều thread cùng truy cập                                           |
| Lost Update     | Một lần cập nhật bị ghi đè bởi thread khác                                        |
| Nguyên nhân     | Context Switch xảy ra giữa các bước của một thao tác không nguyên tử (non-atomic) |

---

# Kết luận

* Race Condition là hậu quả của việc nhiều thread cùng thao tác trên dữ liệu dùng chung mà không được đồng bộ.
* `count++` không phải là một thao tác nguyên tử (Atomic Operation), mà gồm nhiều bước nên rất dễ xảy ra Race Condition.
* Scheduler và Context Switch khiến thứ tự thực thi giữa các thread không thể dự đoán trước.
* Hiểu Race Condition là nền tảng để học `synchronized`, `Lock`, `AtomicInteger` và các kỹ thuật đồng bộ khác.
