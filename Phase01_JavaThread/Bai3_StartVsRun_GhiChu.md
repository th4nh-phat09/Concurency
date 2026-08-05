# Bài 3 — start() vs run()

## Roadmap

Thuộc [A.RoadMap.md](../A.RoadMap.md):

- 1.6 start() vs run()

Bài này chưa học sâu:

- Thread Lifecycle — bài sau ([Bai4_ThreadLifecycle_GhiChu.md](Bai4_ThreadLifecycle_GhiChu.md)).
- Thread Scheduler chi tiết (time slice, context switch) — bài sau ([Bai5_ThreadScheduler_GhiChu.md](Bai5_ThreadScheduler_GhiChu.md)).

---

## 1. Ví dụ đời thường

Quán phở tiếp tục:

```text
Runnable task = tờ giấy ghi "nấu 1 tô phở"
```

- `task.run()` — TỰ MÌNH cầm tờ giấy đi nấu, tay chân bạn làm hết, khách khác đợi bạn xong mới tới lượt.
- `worker.start()` — GIAO tờ giấy cho 1 nhân viên khác, nhân viên đó tự đi nấu song song, bạn rảnh tay làm việc khác luôn.

---

## 2. Khác nhau cốt lõi

```java
Thread t = new Thread(task);

t.run();     // goi METHOD binh thuong, chay tren thread HIEN TAI (thuong la main)
t.start();   // xin JVM/OS tao THREAD MOI THAT SU, roi thread do goi run() ho
```

`run()` không có gì đặc biệt — nó chỉ là 1 method Java bình thường. Gọi `t.run()` giống hệt gọi `someObject.someMethod()`, chạy tuần tự ngay tại chỗ gọi, không tách thread.

`start()` mới là lệnh thật sự nhờ JVM cấp 1 thread mới (native thread từ OS), rồi thread đó tự động gọi `run()` bên trong nó.

---

## 3. Bằng chứng qua code (Bai3_StartVsRun.java)

Cách phát hiện: in tên thread đang chạy task ra bằng `Thread.currentThread().getName()`.

| Gọi | Tên thread thấy được | Thứ tự chạy |
|---|---|---|
| `tA.run(); tB.run();` | `main` (cả 2 lần) | Tuần tự — A xong hết mới tới B |
| `tC.start(); tD.start();` | `Thread-C`, `Thread-D` | Đan xen — chạy song song thật |

Nếu thấy tên thread là `main` sau khi gọi, nghĩa là KHÔNG có thread mới nào được tạo — bug rất dễ mắc khi gõ nhầm `.run()` thay vì `.start()`.

---

## 4. So với Node.js

Node.js không có khái niệm "gọi nhầm run() thay vì start()" — vì Node chỉ có 1 event loop, gọi hàm nào cũng chạy trên cùng 1 thread. Không tồn tại "tạo thread mới cho callback này".

Java thì có 2 lựa chọn thật sự khác nhau (chạy tại chỗ vs chạy trên thread khác), nên dễ gõ nhầm nếu quen tư duy Node.js.

---

## 5. Sai lầm phổ biến

### Sai lầm 1: Gõ `.run()` tưởng là `.start()`

Code compile được, chạy được, KHÔNG báo lỗi — nhưng chạy tuần tự chứ không song song. Bug âm thầm, dễ bỏ sót vì không crash.

### Sai lầm 2: Tưởng `start()` chạy NGAY LẬP TỨC

Sai. `start()` chỉ là XIN JVM/OS cấp thread. Việc thread đó thật sự chạy khi nào do OS Scheduler quyết định (xem [Bai5_ThreadScheduler_GhiChu.md](Bai5_ThreadScheduler_GhiChu.md)).

### Sai lầm 3: Gọi `start()` 2 lần trên cùng 1 Thread object

```java
Thread t = new Thread(task);
t.start();
t.start(); // IllegalThreadStateException
```

1 Thread object chỉ `start()` được đúng 1 lần. Muốn chạy lại phải tạo Thread object mới.

---

## 6. Mapping với game server

```text
requestHandler.run(taskXuLyBan)   // SAI neu muon xu ly song song -> block ca server
new Thread(taskXuLyBan).start()   // DUNG neu can xu ly rieng, khong chan thread khac
```

Trong `BanCaServer.java`, các job chạy trên `ScheduledExecutorService` thực chất cũng dựa trên nguyên tắc này — executor tự gọi `start()`/tương đương bên dưới, không phải gọi `run()` trực tiếp.

---

## 7. Trade-off

| Cách | Ưu | Nhược |
|---|---|---|
| `run()` | Đơn giản, debug dễ (tuần tự) | Không tận dụng được đa luồng |
| `start()` | Chạy song song thật | Non-deterministic thứ tự, cần `join()` nếu muốn đợi |

---

## 8. Chạy bài

```bash
java Phase01_JavaThread/Bai3_StartVsRun.java
```

---

## 9. Cần nhớ

```text
run()   = goi method binh thuong, KHONG tao thread moi
start() = xin JVM/OS tao thread moi, thread do tu goi run()
goi nham run() -> code chay dung nhung MAT tinh song song, khong bao loi
1 Thread object chi start() duoc 1 lan
```

---

## 10. Tự nghịch

1. Thử gọi `tC.start()` 2 lần liên tiếp, xem exception gì.
2. Xóa `join()`, xem dòng "PHAN 2" kết thúc có in trước khi 2 thread con xong không.
3. Đổi `Thread.sleep(1000)` thành `Thread.sleep(0)`, xem độ đan xen của Thread-C/D thay đổi ra sao.
