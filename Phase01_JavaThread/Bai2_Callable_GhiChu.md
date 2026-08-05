# Bài 2 — Callable

## Roadmap

Thuộc [A.RoadMap.md](../A.RoadMap.md), mục **1.3 Callable**.

Bài trước: [Bai1_Thread_Runnable_Task.java](Bai1_Thread_Runnable_Task.java) — Thread, Runnable, Task.

---

## 1. Vấn đề thực tế

`Runnable` không trả kết quả:

```java
public interface Runnable {
    void run();
}
```

Nếu task cần **tính toán rồi trả về kết quả** (ví dụ: tính tổng điểm, đọc dữ liệu, gọi API) thì `Runnable` không đủ.

Câu hỏi: Java có task nào trả được kết quả không?

---

## 2. Callable là gì?

`Callable<V>` là task **có trả kết quả**, kiểu `V`.

Interface gốc:

```java
public interface Callable<V> {
    V call() throws Exception;
}
```

So Node.js:

```text
Runnable  ~ function không return: function() { lam viec; }
Callable  ~ function có return:    function() { return ket_qua; }
```

---

## 3. Bảng so sánh

| | `Runnable` | `Callable<V>` |
|---|---|---|
| Method | `run()` | `call()` |
| Trả kết quả | Không (void) | Có, kiểu `V` |
| Ném checked exception | Không được | Được (`throws Exception`) |
| `Thread` nhận trực tiếp | Có | **Không** |

---

## 4. Vì sao Thread không nhận Callable trực tiếp?

```java
Thread t = new Thread(callable); // LOI BIEN DICH
```

`Thread` constructor chỉ nhận `Runnable`. Không có constructor nhận `Callable`.

Lý do: `Thread.run()` là `void`, không có chỗ chứa kết quả trả về của `call()`.

---

## 5. Giải pháp: FutureTask

`FutureTask<V>` là lớp cầu nối:

- Nó **implements Runnable** → `Thread` chạy được.
- Nó **giữ luôn kết quả** của `Callable` bên trong.

```java
Callable<Integer> job = () -> 123;

FutureTask<Integer> future = new FutureTask<>(job);
Thread t = new Thread(future); // OK, vi FutureTask la Runnable
t.start();

Integer ketQua = future.get(); // doi ket qua
```

Trace:

```text
1. Callable mo ta viec can lam + gia tri tra ve
2. FutureTask boc Callable, tro thanh Runnable
3. Thread chay FutureTask (thuc chat la chay Callable ben trong)
4. FutureTask luu ket qua sau khi call() xong
5. main goi future.get() de lay ket qua
```

`future.get()`:

- **Block** thread gọi nó cho đến khi task xong.
- Giống `await` một `Promise` trong JS.
- Nếu task chưa xong, `get()` đứng chờ. Nếu task đã xong, `get()` trả ngay.

---

## 6. Sai lầm phổ biến

### Sai lầm 1: Cố truyền Callable thẳng vào Thread

```java
new Thread(callable); // loi bien dich
```

Phải bọc qua `FutureTask` trước.

### Sai lầm 2: Gọi `future.get()` trước khi `start()`

```java
FutureTask<Integer> future = new FutureTask<>(job);
future.get(); // treo vinh vien, vi task chua bao gio chay
```

Phải `new Thread(future).start()` trước, rồi mới `get()`.

### Sai lầm 3: Tưởng `call()` chạy ngay khi tạo Callable

```java
Callable<Integer> job = () -> {
    System.out.println("chay roi");
    return 1;
};
```

Dòng trên **chưa in gì**. Callable chỉ mô tả việc, giống Runnable — phải có Thread (qua FutureTask) chạy nó.

---

## 7. Khi nào dùng cái nào?

| Tình huống | Dùng |
|---|---|
| Chạy việc, không cần kết quả (in log, gửi thông báo, update trạng thái) | `Runnable` |
| Cần kết quả trả về (tính điểm, đọc file, gọi API trả JSON) | `Callable` |
| Cần bắt checked exception rõ ràng trong task | `Callable` |

---

## 8. Trade-off

| Cách | Ưu | Nhược |
|---|---|---|
| `Runnable` | Đơn giản, nhẹ | Không lấy được kết quả |
| `Callable` + `FutureTask` | Lấy được kết quả, bắt được exception | Dài dòng hơn, phải bọc `FutureTask` thủ công |
| `Callable` + `ExecutorService` (học ở Phase 12) | Gọn hơn nhiều, không cần tự tạo `Thread`/`FutureTask` | Chưa học tới, tạm thời dùng cách thủ công này |

Ghi chú: Cách dùng `FutureTask` thủ công ở bài này là **cách nền tảng** để hiểu cơ chế. Thực tế production thường dùng `ExecutorService.submit(callable)` — học ở Phase 12.

---

## 9. Mapping game server

Ví dụ trong game server:

- Task "tính tổng tiền thắng của phiên chơi" → cần kết quả → `Callable`.
- Task "ghi log giao dịch" → không cần kết quả → `Runnable`.
- Task "gọi xuống DB lấy số dư user" → cần kết quả, có thể lỗi (SQLException) → `Callable`.

---

## 10. Chạy bài

```bash
java Phase01_JavaThread/Bai2_Callable.java
```

---

## 11. Cần nhớ

```text
Runnable.run()    -> khong return
Callable<V>.call() -> return V, duoc throw Exception
Thread chi nhan Runnable, khong nhan Callable truc tiep
FutureTask = Runnable + giu ket qua cua Callable
future.get() = doi ket qua, giong await Promise
```

---

## 12. Tự nghịch

1. Đổi `tinhTongTask` để tính tổng từ 1 đến 1000, xem kết quả đổi.
2. Thử cho `Callable` ném `throw new RuntimeException("loi")`, xem `future.get()` báo lỗi gì (gợi ý: `ExecutionException`).
3. Thử gọi `future.get()` NGAY SAU khi tạo `FutureTask`, TRƯỚC khi `start()` — xem chương trình có treo không (rồi Ctrl+C thoát).
