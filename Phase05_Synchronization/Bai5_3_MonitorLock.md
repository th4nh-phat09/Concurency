# Bài 5.3: Monitor Lock

## Monitor Lock là gì?

**Monitor Lock** là phần "ổ khóa" bên trong monitor của mỗi object.

Ở bài 5.2 mình đã biết:

> Mỗi object trong Java có sẵn 1 monitor.

Monitor gồm 2 phần lớn:

1. **Lock** — ai đang giữ quyền vào `synchronized`.
2. **Wait set** — phòng chờ cho `wait()` / `notify()` / `notifyAll()`.

Bài này chỉ nhìn vào phần số 1: **Monitor Lock**.

---

## Ví dụ đời thường

Một phòng họp có:

- 1 ổ khóa cửa.
- 1 hàng ghế chờ bên ngoài.

**Monitor Lock** = ổ khóa cửa.

Ai cầm chìa thì được vào phòng. Người khác phải đợi.

---

## Trong Java

```java
synchronized (lock) {
    balance++;
}
```

Nghĩa là:

1. Thread xin **monitor lock** của object `lock`.
2. Nếu chưa ai giữ → vào block.
3. Nếu có thread khác đang giữ → bị BLOCKED.
4. Ra khỏi block → nhả monitor lock.

---

## BLOCKED khác WAITING

| Trạng thái | Đang làm gì |
|---|---|
| `BLOCKED` | Đang chờ lấy monitor lock để vào `synchronized` |
| `WAITING` | Đã vào rồi, gọi `wait()`, nhả lock và ngủ trong wait set |

Bài này nói về `BLOCKED`.
Bài 5.6-5.8 nói về `WAITING` qua `wait/notify`.

---

## Chốt

> **Monitor Lock** = ổ khóa của monitor. `synchronized` dùng nó để đảm bảo mỗi lúc chỉ 1 thread vào critical section.

## Mapping game server

Nếu 2 request cùng `synchronized (player)`:

- Request A giữ monitor lock của `player`.
- Request B phải `BLOCKED` chờ.
- A xong, B mới vào.

Nhờ vậy state của cùng 1 player không bị 2 thread sửa chen nhau.
