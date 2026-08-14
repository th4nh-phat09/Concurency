# Bài 5.2: Object Monitor (= Monitor Lock = Intrinsic Lock)

## 3 cái tên — 1 cơ chế

Roadmap ghi 3 mục (5.2 Object Monitor, 5.3 Monitor Lock, 5.4 Intrinsic Lock)
nhưng **chúng là CÙNG 1 thứ**, chỉ khác cách gọi:

- **Object Monitor** — nhấn: nó gắn với 1 *object*.
- **Monitor Lock** — nhấn: nó là 1 *ổ khóa*.
- **Intrinsic Lock** — nhấn: nó *có sẵn* (intrinsic = nội tại), không phải tạo thêm.

> **Mỗi object trong Java đều có sẵn 1 ổ khóa ẩn gọi là monitor.**
> `synchronized` chính là đi mượn ổ khóa đó.

---

## Ví dụ đời thường

Mỗi **phòng họp** (object) có sẵn **1 chìa khóa** treo ở cửa (monitor).
- Ai muốn vào phải cầm chìa → khóa cửa → họp → trả chìa.
- Người khác muốn vào phải **đợi** chìa được trả.
- Chìa có sẵn theo phòng, không ai phải đi làm chìa mới → **intrinsic**.

`Lock` của Phase 6 thì ngược lại: phải tự đi *làm* 1 ổ khóa (`new ReentrantLock()`).

---

## `synchronized` khóa monitor của object NÀO?

| Cách viết | Lock là monitor của |
|-----------|---------------------|
| `synchronized (obj) { }` | `obj` |
| `synchronized void m() { }` (method thường) | `this` |
| `static synchronized void m() { }` | `TênClass.class` |

**Quy tắc vàng:** 2 đoạn code chỉ chặn nhau khi **dùng CÙNG 1 monitor**.

Hệ quả cần nhớ (bug fresher hay mắc):
- Method thường `synchronized` và `synchronized(this)` → **cùng `this`** → chặn nhau. ✅
- Method thường (`this`) và `static` method (`Class`) → **2 monitor khác nhau** → **KHÔNG** chặn nhau. ⚠️

---

## Monitor gồm gì bên trong (mở rộng, sẽ đào ở 5.6)

Mỗi monitor thực ra có 2 phần:
- **Ổ khóa** (owner + đếm số lần vào — xem 5.5 Reentrancy).
- **Phòng chờ (wait set)** — chỗ các thread `wait()` nằm ngủ, chờ `notify()` (xem 5.6).

Nên monitor không chỉ là "khóa", mà là "khóa + phòng chờ" — nền cho `wait/notify`.

---

## Chốt

> `synchronized(x)` = mượn monitor **có sẵn** của object `x`.
> Cùng object → cùng monitor → chặn nhau. Khác object → khỏi chặn.

## Mapping game server

`synchronized (player) { ... }` trong `BanCaServer` = mượn monitor của chính object
`player` đó. 2 request cùng tác động 1 `player` → cùng monitor → xếp hàng.
Nhưng 2 `player` khác nhau → 2 monitor → chạy song song thoải mái.
