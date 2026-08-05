# Bài 6 — Daemon vs Non-Daemon Thread

## Roadmap

Thuộc [A.RoadMap.md](../A.RoadMap.md):

- 1.9 Daemon vs Non-Daemon Thread

Câu hỏi: JVM (chương trình Java) THOÁT khi nào? Có phải hết `main()` là thoát ngay không?

---

## 1. Ví dụ đời thường

Cửa hàng đóng cửa (main kết thúc). Có 2 loại nhân viên:

- **Nhân viên chính thức (non-daemon)**: chủ tiệm PHẢI đợi họ làm xong việc rồi mới khóa cửa, tắt đèn. Việc dở dang không được bỏ ngang.
- **Bảo vệ ca đêm chạy nền (daemon)**: chỉ tồn tại ĐỂ PHỤC VỤ tiệm khi tiệm còn mở. Tiệm đóng cửa là đuổi thẳng, không cần đợi, không cần hỏi ý kiến.

Đã từng thấy `setDaemon(true)` trong [Bai5_Deadlock.java](../Phase07_LivenessProblems/Bai5_Deadlock.java) — dùng để demo mà không làm treo chương trình.

---

## 2. Quy tắc JVM thoát

```text
JVM chi thoat khi KHONG CON non-daemon thread nao dang song
(main thread MAC DINH la non-daemon)
```

- Còn ít nhất 1 non-daemon thread sống → JVM ĐỢI.
- Hết non-daemon (kể cả `main` đã return) → JVM thoát NGAY, **giết ngang** mọi daemon thread đang chạy, không cần dọn dẹp, không có finally chạy xong.

---

## 3. Cách set

```java
Thread t = new Thread(task);
t.setDaemon(true);   // PHAI goi TRUOC start()
t.start();
```

Gọi `setDaemon()` SAU `start()` sẽ ném `IllegalThreadStateException` — vì lúc đó thread đã bắt đầu chạy, không cho đổi loại giữa chừng nữa.

Mặc định mọi thread mới tạo là **non-daemon**, TRỪ 1 ngoại lệ: nếu thread cha là daemon thì thread con sinh ra từ nó cũng tự động là daemon (kế thừa).

---

## 4. Bằng chứng qua code (Bai6_Daemon.java)

| Loại | `isDaemon()` | Hành vi khi main kết thúc |
|---|---|---|
| non-daemon (mặc định) | `false` | Main đợi nó chạy xong hẳn (`nonDaemon.join()`) |
| daemon (`setDaemon(true)`) | `true` | Main không đợi, kết thúc là JVM giết ngang, dù daemon đang `while(true)` chạy mãi mãi |

Quan sát output: sau khi `main` in "Main ket thuc day", KHÔNG còn dòng `[daemon]` nào in tiếp nữa — chứng tỏ JVM đã thoát thật sự, giết thread daemon giữa chừng vòng lặp vô hạn.

---

## 5. So với Node.js

Node.js không có khái niệm daemon thread vì chỉ có 1 thread — process Node tự thoát khi **event loop rỗng** (không còn timer/promise/listener nào chờ), không liên quan gì tới "loại thread".

Java có nhiều thread thật, nên cần 2 loại để phân biệt: "việc quan trọng phải làm xong" (non-daemon) và "việc chạy nền, tiện thì chạy, tiệm đóng cửa thì thôi" (daemon).

---

## 6. Sai lầm phổ biến

### Sai lầm 1: setDaemon() sau start()

```java
Thread t = new Thread(task);
t.start();
t.setDaemon(true); // IllegalThreadStateException
```

### Sai lầm 2: Đặt việc QUAN TRỌNG (phải lưu data, phải chạy xong) vào daemon thread

Nếu JVM thoát đột ngột giữa chừng, daemon thread bị giết ngang — dữ liệu dở dang có thể mất, không có cơ hội dọn dẹp (finally không đảm bảo chạy). Chỉ nên dùng daemon cho việc PHỤ, không quan trọng nếu bị cắt ngang (ví dụ: thread log định kỳ, thread giám sát/heartbeat).

### Sai lầm 3: Tưởng non-daemon thread bị treo thì chương trình Java tự thoát

Sai. Nếu quên `join()`/dừng 1 non-daemon thread đang chạy vòng lặp vô hạn, JVM sẽ **KHÔNG BAO GIỜ THOÁT**, treo mãi mãi — đây là lý do 1 số bài trước (`Bai5_Deadlock.java`) phải chủ động `setDaemon(true)` để demo không làm treo terminal.

---

## 7. Mapping với game server

```text
GameLoop thread (tick moi phong, update vi tri ca/dan) -> non-daemon
   -> QUAN TRONG, server dang chay thi phai chay, khong the bi giet ngang

Thread log/monitor dinh ky (ghi log heartbeat moi 5s) -> co the la daemon
   -> khong quan trong bang, server tat thi tat theo, khong can doi no
```

Chọn sai loại có thể gây 2 hậu quả trái ngược: server không bao giờ tắt được (đặt nhầm việc phụ thành non-daemon), hoặc mất dữ liệu quan trọng khi tắt server (đặt nhầm việc chính thành daemon).

---

## 8. Trade-off

| Loại | Ưu | Nhược |
|---|---|---|
| non-daemon | Đảm bảo chạy xong, không mất dữ liệu dở dang | Quên dừng nó → JVM treo mãi, không thoát được |
| daemon | JVM thoát gọn, không cần đợi | Có thể bị giết ngang giữa chừng, mất việc dở dang |

---

## 9. Chạy bài

```bash
java Phase01_JavaThread/Bai6_Daemon.java
```

---

## 10. Cần nhớ

```text
JVM chi thoat khi KHONG CON non-daemon thread nao song
main thread mac dinh la non-daemon
setDaemon(true) PHAI goi TRUOC start()
daemon bi JVM GIET NGANG khi thoat, khong doi, khong dam bao dọn dep
viec quan trong (luu data, ket noi DB dang ghi) -> KHONG dat lam daemon
```

---

## 11. Tự nghịch

1. Thêm `daemon.join()` vào cuối bài, xem chương trình có bao giờ kết thúc không (Ctrl+C để thoát).
2. Thử gọi `daemon.setDaemon(true)` SAU `daemon.start()`, đọc exception ném ra.
3. Tạo 1 thread con bên trong daemon thread (không set daemon riêng), kiểm tra `isDaemon()` của thread con đó — có tự động là `true` không?
