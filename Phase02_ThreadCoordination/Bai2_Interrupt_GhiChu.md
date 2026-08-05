# Bài 2 — interrupt()

## Roadmap

Thuộc [A.RoadMap.md](../A.RoadMap.md):

- 2.2 interrupt()

Bài trước: [Bai1_Join_GhiChu.md](Bai1_Join_GhiChu.md) — `join()`.

Outcome Phase 2: ✔ Thread chờ nhau.

---

## 1. Ví dụ đời thường

Bạn gõ cửa phòng nhân viên đang làm việc, báo "thôi dừng lại đi". Nhân viên có 2 kiểu phản ứng:

- **Đang ngủ trưa (sleep)**: bị bạn gõ cửa đánh thức dậy NGAY LẬP TỨC, biết ngay có người muốn mình dừng.
- **Đang cắm cúi làm việc (vòng lặp thường)**: không nghe thấy tiếng gõ cửa gì cả — TRỪ KHI nhân viên đó thỉnh thoảng tự ngẩng đầu lên nhìn cửa xem có ai gõ không (`isInterrupted()`).

`interrupt()` không phải nút "tắt máy ép buộc" — nó chỉ là gõ cửa. Có nghe hay không, có dừng hay không, do chính thread đó quyết định.

---

## 2. interrupt() là gì?

Mỗi Thread có sẵn 1 cờ nội bộ gọi là **interrupt status** (đúng/sai). `interrupt()` chỉ làm 1 việc: **bật cờ đó lên** (hoặc đánh thức sớm nếu đang sleep/wait/join).

```java
thread.interrupt();          // bat co interrupt, KHONG ep thread dung
thread.isInterrupted();      // hoi: co dang bi bat khong? (khong xoa co)
Thread.interrupted();        // hoi + XOA co (static, hoi ve thread HIEN TAI)
```

---

## 3. 2 tình huống khác nhau hoàn toàn

### Tình huống A: Thread đang trong sleep()/wait()/join()

Các API này ĐANG SẴN chờ interrupt — hễ bị `interrupt()`, chúng **thức dậy ngay lập tức** và ném `InterruptedException`.

```java
try {
    Thread.sleep(5000);
} catch (InterruptedException e) {
    // bi danh thuc SOM, khong phai do het 5000ms
}
```

Xem `Bai2_Interrupt.java` phần 1 — `t1` đang ngủ 5000ms nhưng bị đánh thức chỉ sau ~500ms.

### Tình huống B: Thread đang chạy vòng lặp thường (không sleep/wait)

KHÔNG có gì tự động cả. `interrupt()` chỉ âm thầm bật cờ lên. Thread phải **tự chủ động kiểm tra** `isInterrupted()` trong vòng lặp thì mới biết mà tự thoát.

```java
while (!Thread.currentThread().isInterrupted()) {
    // lam viec
}
// tu thoat khi thay co bi bat
```

Xem phần 2 — `t2` tự thoát vì có check `isInterrupted()`. Xem phần 3 — `t3` KHÔNG check, nên `interrupt()` hoàn toàn vô tác dụng, nó chạy tới khi tự hết điều kiện riêng (`1000ms`), không liên quan gì tới lệnh `interrupt()`.

---

## 4. So với Node.js

Node.js không có khái niệm tương đương — muốn dừng 1 tác vụ đang chạy trong Node thường phải tự cài cờ `let stopped = false` rồi check trong loop/callback. `interrupt()` của Java thực chất cũng là 1 dạng "cờ tự check" — chỉ khác là JVM tích hợp sẵn cờ đó vào từng Thread object, và có thêm hiệu ứng đặc biệt khi thread đang sleep/wait/join.

---

## 5. Sai lầm phổ biến

### Sai lầm 1: Tưởng interrupt() ép thread dừng ngay

Sai. Xem phần 3 — nếu thread không tự check, `interrupt()` vô nghĩa, nó cứ chạy tiếp.

### Sai lầm 2: Bắt được InterruptedException rồi... nuốt luôn (nuốt exception)

```java
try {
    Thread.sleep(5000);
} catch (InterruptedException e) {
    // BO TRONG - SAI, mat tin hieu "co ai muon dung minh"
}
```

Nên: log lại, dọn dẹp tài nguyên, rồi thoát vòng lặp hoặc `return` khỏi `run()`. Nếu method của bạn có thể ném exception, cân nhắc set lại cờ `Thread.currentThread().interrupt()` để tầng gọi phía trên còn biết.

### Sai lầm 3: Nhầm interrupt() với dừng thread bằng force

Java KHÔNG CÓ cách nào ép chết 1 thread ngay lập tức (method `Thread.stop()` cũ đã bị deprecated vì cực nguy hiểm — dừng giữa chừng có thể để lại state dở dang, ví dụ giữa lúc đang cộng tiền tài khoản). `interrupt()` là cách "lịch sự" duy nhất được khuyến khích — báo hiệu rồi để thread tự dọn dẹp và tự thoát.

---

## 6. Mapping với game server

```text
ScheduledExecutorService job dang chay vong lap game loop
   -> muon shutdown server -> goi executor.shutdownNow()
   -> ben trong no goi interrupt() len cac thread dang chay job
   -> game loop PHAI tu check isInterrupted() (hoac bat InterruptedException tu sleep)
      de biet ma thoat vong lap, dong ket noi, luu state, roi return
```

Nếu game loop không check `isInterrupted()`, server "shutdown" xong nhưng thread vẫn chạy ngầm mãi — leak thread.

---

## 7. Trade-off

| Cách dừng thread | Ưu | Nhược |
|---|---|---|
| `interrupt()` + tự check | An toàn, thread tự dọn dẹp trước khi thoát | Phải chủ động code check ở đúng chỗ, dễ quên |
| Cờ `volatile boolean stop` tự chế | Đơn giản, dễ hiểu | Không đánh thức được thread đang `sleep()`/`wait()` — phải đợi hết sleep mới check được cờ |
| `Thread.stop()` (deprecated) | Dừng ngay lập tức | Cực nguy hiểm, có thể để state dở dang, KHÔNG dùng |

---

## 8. Chạy bài

```bash
java Phase02_ThreadCoordination/Bai2_Interrupt.java
```

---

## 9. Cần nhớ

```text
interrupt()       = chi bat 1 co hieu, KHONG ep thread dung ngay
sleep/wait/join   = tu dong thuc day SOM, nem InterruptedException
vong lap thuong   = PHAI tu goi isInterrupted() de biet ma tu thoat
khong check       = interrupt() vo tac dung hoan toan
Thread.stop()     = deprecated, KHONG dung, nguy hiem
```

---

## 10. Tự nghịch

1. Trong phần 2, đổi điều kiện thành vòng lặp KHÔNG check `isInterrupted()`, xem `t2` có bao giờ dừng không (Ctrl+C để thoát nếu treo).
2. Thử gọi `t1.interrupt()` TRƯỚC khi `t1.start()`, xem chuyện gì xảy ra khi `sleep()` chạy sau đó.
3. So sánh `isInterrupted()` (không xóa cờ) với `Thread.interrupted()` (xóa cờ) — gọi liên tiếp 2 lần xem khác nhau thế nào.
