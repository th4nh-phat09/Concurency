# Bài 3 — `synchronized`: Ghi chú bản chất + các bẫy hay dính

> File này gom toàn bộ câu hỏi "đào tới gốc" mình hỏi trước khi vào Bài 3, cùng các trường hợp dùng SAI để rút kinh nghiệm. Quên thì đọc lại file này.
>
> Liên quan: [Bai3_Synchronized.java](Bai3_Synchronized.java), [CAC_BIEN_SHARED_MEMORY.md](CAC_BIEN_SHARED_MEMORY.md), Bài 2 (Race Condition), Bài 4 (bug autoboxing), Bài 5 (Deadlock).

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

## 4. Khóa `this` vs `private final Object lock`

### Khóa object luôn được (nếu nó là object đứng yên)
```java
class Counter {
    private int count = 0;
    public synchronized void inc() { count++; }   // khoa = this, viet tat cua synchronized(this)
}
```
- `synchronized` method = tự động khóa lên `this`. Gọn, dùng tốt cho demo/code nhỏ/private.

### Vì sao đôi khi cần ổ khóa riêng `private final Object lock`
Khóa `this` (public) ⇒ **ổ khóa của mình thành tài sản công cộng**, ai cầm object cũng mượn được ⇒ 2 rủi ro:

1. **Block oan**: người ngoài `synchronized(acc){ sleep(10000); }` → giữ ổ khóa 10s dù không đụng data → mọi synchronized method của acc bị treo 10s.
2. **Deadlock**: người ngoài khóa `acc` + 1 object khác theo thứ tự ngược với code của mình → kẹt 2 chiều (Bài 5).

**Fix**: dùng `private final Object lock = new Object();` → người ngoài không với tới ổ khóa.

```java
class TaiKhoan {
    private int balance;
    private final Object lock = new Object();   // o khoa rieng, giau kin
    public void napTien(int x) {
        synchronized (lock) { balance += x; }
    }
}
```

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
