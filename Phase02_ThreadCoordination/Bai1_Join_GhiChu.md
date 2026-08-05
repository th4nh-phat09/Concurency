# Bài 1 — join()

## Roadmap

Thuộc [A.RoadMap.md](../A.RoadMap.md):

- 2.1 join()

Câu hỏi chính Phase 2:

```text
Thread phối hợp với nhau như thế nào?
```

Bài này chưa học sâu:

- `interrupt()` — bài sau ([Bai2_Interrupt_GhiChu.md](Bai2_Interrupt_GhiChu.md)).

---

## 1. Ví dụ đời thường

Bạn (main) sai 1 nhân viên (worker thread) đi pha cà phê. Có 2 cách chờ:

- **Không chờ gì cả**: bạn quay lại bàn làm việc khác, rồi tự ý cầm ly lên uống — có khi ly còn trống trơn vì nhân viên chưa pha xong.
- **`join()`**: bạn đứng ngay tại quầy, KHÔNG làm gì khác, đợi tới khi nhân viên pha xong đưa ly cho bạn, rồi mới quay đi.
- **`join(500)`**: bạn đợi tối đa 500ms thôi, hết giờ thì tự bỏ đi làm việc khác dù cà phê chưa xong (nhân viên vẫn tiếp tục pha ngầm phía sau).

---

## 2. join() là gì?

Thread A gọi `B.join()` nghĩa là: **A tạm dừng (block), chỉ chạy tiếp khi B kết thúc** (state B chuyển sang `TERMINATED`).

```java
Thread worker = new Thread(() -> { ... });
worker.start();
worker.join(); // main dung o day, doi worker chay xong
System.out.println("Chi chay toi day khi worker da xong");
```

Trong lúc `join()`, thread gọi (main) đang ở state gì? Xem lại [Bai4_ThreadLifecycle_GhiChu.md](../Phase01_JavaThread/Bai4_ThreadLifecycle_GhiChu.md) — đó chính là `WAITING`.

---

## 3. Vì sao cần join()?

Không có `join()`, thread cha đọc kết quả của thread con **quá sớm** — thread con có thể chưa chạy xong, dữ liệu chưa được ghi.

Xem `Bai1_Join.java` phần 1: đọc `ketQuaSai[0]` ngay sau `start()` → thường là `0` vì `t1` chưa kịp tính xong.

---

## 4. join(ms) — chờ có giới hạn

```java
worker.join(500); // doi toi da 500ms
```

Hết 500ms mà `worker` chưa xong, main **tự động chạy tiếp**, không đợi nữa. `worker` vẫn tiếp tục chạy ngầm (kiểm tra bằng `worker.isAlive()`).

Dùng khi: không muốn thread cha bị treo vô thời hạn nếu thread con bị "kẹt" quá lâu.

---

## 5. So với Node.js

```text
Node.js: await somePromise()          -> code JS "cho ket qua" nhung van la 1 thread, khong block CPU that
Java:    workerThread.join()          -> thread GOI join() bi BLOCK THAT SU, khong lam duoc viec gi khac
```

`join()` gần giống `await` ở chỗ "đợi xong việc mới đi tiếp", nhưng khác về bản chất: Java thật sự có 2 thread song song, `join()` là đồng bộ hóa giữa 2 luồng thực thi thật; `await` chỉ là cú pháp che giấu callback trên 1 thread.

---

## 6. Sai lầm phổ biến

### Sai lầm 1: Quên join(), đọc kết quả thread con ngay sau start()

```java
Thread t = new Thread(() -> ketQua = tinhToan());
t.start();
System.out.println(ketQua); // SAI, co the doc truoc khi t tinh xong
```

### Sai lầm 2: Tưởng join(ms) đảm bảo thread con dừng lại sau ms đó

Sai. `join(ms)` chỉ làm thread ĐANG GỌI (main) hết đợi, KHÔNG hề dừng/hủy thread con. Thread con vẫn chạy tiếp bình thường cho tới khi tự xong. Muốn dừng thread con thật sự phải dùng `interrupt()` (bài sau).

### Sai lầm 3: join() trên thread chưa start()

```java
Thread t = new Thread(task);
t.join(); // KHONG loi, tra ve NGAY LAP TUC vi thread chua bao gio RUNNABLE
```

Không exception, nhưng dễ gây hiểu nhầm là "đã chờ" trong khi thực ra thread còn chưa chạy.

---

## 7. Mapping với game server

```text
main thread khoi dong server
   -> tao thread load config tu DB
   -> configLoaderThread.join()   // doi load xong MOI cho server nhan request
   -> server.start()
```

Nếu thiếu `join()` ở đây, server có thể nhận request trong khi config vẫn `null` → NullPointerException hoặc dùng config rỗng.

---

## 8. Trade-off

| Cách | Ưu | Nhược |
|---|---|---|
| `join()` | Đảm bảo có kết quả đầy đủ, đơn giản | Block vô thời hạn nếu thread con treo/deadlock |
| `join(ms)` | Không bị treo vô hạn | Cần tự xử lý case "hết giờ mà chưa xong" |
| Không join | Không block | Đọc dữ liệu race, sai/thiếu |

---

## 9. Chạy bài

```bash
java Phase02_ThreadCoordination/Bai1_Join.java
```

---

## 10. Cần nhớ

```text
join()    = doi thread kia TERMINATED moi chay tiep, block VO THOI HAN
join(ms)  = doi toi da ms, het gio tu dong chay tiep, thread kia van chay ngam
khong join = doc du lieu thread con qua som -> sai/thieu
isAlive() = kiem tra thread con da xong chua (sau join(ms) het gio)
```

---

## 11. Tự nghịch

1. Đổi `t3.join(500)` thành `t3.join(3000)`, xem `isAlive()` in ra gì.
2. Xóa `t1.join()` ở cuối phần 1, thử chạy nhiều lần xem `ketQuaSai[0]` có lúc nào ra đúng 100000000 không (do CPU nhanh tình cờ).
3. Thử `t3.join(0)` — đọc doc Java xem `join(0)` tương đương gì.
