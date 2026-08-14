# Bài 4.2 — Data Race vs Race Condition

## Mục tiêu

Hiểu rõ:

* **Data Race** là lỗi ở **mức truy cập dữ liệu (memory)**.
* **Race Condition** là lỗi ở **mức logic chương trình**.

Quan trọng nhất:

> **Loại bỏ Data Race chưa chắc đã loại bỏ Race Condition.**

---

# 1. Data Race là gì?

Một **Data Race** xảy ra khi:

* Có từ **2 thread** cùng truy cập **một biến**.
* Có **ít nhất một thread ghi (write)**.
* Các thao tác đó **không được đồng bộ (không synchronized/Lock/Atomic...)**.

Nói đơn giản:

> Hai thread cùng "đụng" vào một biến mà không có cơ chế bảo vệ.

### Ví dụ

```java
balance++;
```

Thực chất không phải một lệnh.

CPU/JVM thực hiện:

```text
Read balance
Modify (+1)
Write balance
```

Giả sử:

```text
balance = 5
```

Thread A

```text
Read 5
```

Thread B

```text
Read 5
```

Thread A

```text
Write 6
```

Thread B

```text
Write 6
```

Đáng lẽ kết quả phải là:

```text
7
```

Nhưng cuối cùng chỉ còn:

```text
6
```

Vì hai thread cùng ghi vào một biến mà không có synchronization.

=> **Đây là Data Race.**

---

# 2. Race Condition là gì?

Race Condition xảy ra khi:

> **Kết quả của chương trình phụ thuộc vào thứ tự thực thi (timing) của các thread.**

Nói cách khác:

Nếu đổi thứ tự chạy của các thread mà kết quả thay đổi thì đó là Race Condition.

Race Condition nói về **logic**, không phải chỉ riêng việc đọc/ghi biến.

---

# CASE 1 — Có Data Race và cũng có Race Condition

```java
balance1++;
```

Hai thread cùng chạy:

```java
Runnable task = () -> {
    for(int i=0;i<1000000;i++)
        balance1++;
};
```

### Có Data Race không?

Có.

Vì:

* Thread A ghi `balance1`
* Thread B cũng ghi `balance1`
* Không có synchronized

=> Hai thread cùng truy cập một biến mà không được bảo vệ.

**Đây là Data Race.**

---

### Có Race Condition không?

Có.

Vì:

Nếu:

```text
A chạy trước
```

kết quả sẽ khác

```text
B chạy trước
```

hoặc

```text
A và B chạy xen kẽ
```

Kết quả cuối cùng (`balance1`) phụ thuộc hoàn toàn vào timing.

=> **Race Condition.**

---

# CASE 2 — Không còn Data Race nhưng vẫn có Race Condition

Code:

```java
synchronized(lock){
    duTien = balance2 >=100;
}

Thread.sleep(5);

if(duTien){
    synchronized(lock){
        balance2 -=100;
    }
}
```

Giả sử:

```text
balance2 = 100
```

---

## Bước 1

Thread A

```text
Lock

CHECK:
balance =100

Unlock
```

---

## Bước 2

Thread B

```text
Lock

CHECK:
balance =100

Unlock
```

---

## Bước 3

Thread A

```text
Lock

ACT:
balance =0

Unlock
```

---

## Bước 4

Thread B

```text
Lock

ACT:
balance =-100

Unlock
```

---

## Có Data Race không?

**Không.**

Vì:

Mọi lần đọc:

```java
balance2 >=100
```

đều nằm trong

```java
synchronized
```

Mọi lần ghi:

```java
balance2 -=100;
```

cũng nằm trong

```java
synchronized
```

Không hề có hai thread cùng đọc/ghi biến mà thiếu synchronization.

=> **Không có Data Race.**

---

## Có Race Condition không?

Có.

Vì kết quả phụ thuộc vào thứ tự chạy.

Nếu:

```text
A

CHECK

ACT

B

CHECK

ACT
```

Thì chỉ rút được một lần.

Nhưng nếu:

```text
A CHECK

B CHECK

A ACT

B ACT
```

Thì cả hai đều nghĩ rằng còn đủ tiền và cùng rút.

Kết quả:

```text
balance = -100
```

Lỗi này xảy ra vì:

```text
CHECK

...

ACT
```

được tách thành hai critical section.

Trong khoảng giữa đó, thread khác có thể chen vào.

Đây gọi là:

* Check-Then-Act Race
* TOCTOU (Time Of Check To Time Of Use)

=> **Race Condition nhưng KHÔNG phải Data Race.**

---

# So sánh hai ví dụ

|                                             | CASE 1 | CASE 2  |
| ------------------------------------------- | ------ | ------- |
| Có thread cùng truy cập biến mà không sync? | ✅ Có   | ❌ Không |
| Có Data Race?                               | ✅ Có   | ❌ Không |
| Thứ tự chạy ảnh hưởng kết quả?              | ✅ Có   | ✅ Có    |
| Có Race Condition?                          | ✅ Có   | ✅ Có    |

---

# Điều quan trọng nhất cần nhớ

**Data Race**

> Hai thread cùng truy cập một biến (ít nhất một ghi) mà không có synchronization.

Đây là lỗi ở **mức dữ liệu (memory access).**

---

**Race Condition**

> Kết quả chương trình phụ thuộc vào thứ tự thực thi của các thread.

Đây là lỗi ở **mức logic.**

---

# Mối quan hệ

```text
Race Condition
│
├── Data Race
│
└── Các lỗi logic khác
      ├── Check-Then-Act
      ├── TOCTOU
      ├── Lost Update
      └── Order Bug
```

Nói ngắn gọn:

* **Data Race ⇒ luôn là Race Condition.**
* **Race Condition ⇒ chưa chắc là Data Race.**

Case 2 chính là minh chứng rõ nhất:

> Đã loại bỏ hoàn toàn Data Race, nhưng Race Condition vẫn tồn tại vì logic CHECK và ACT không được thực hiện như một thao tác nguyên tử (atomic).
