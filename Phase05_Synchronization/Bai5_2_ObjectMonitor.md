# Bài 5.2: Object Monitor (Monitor Lock = Intrinsic Lock = ổ khóa BÊN TRONG monitor)

## 0. Monitor là khái niệm GÌ? (khung tổng quát trước khi vào Java)

Monitor **KHÔNG phải Java đẻ ra**. Nó là 1 khái niệm lý thuyết concurrency
có từ thập niên 1970 (Hoare / Brinch Hansen). Java chỉ *hiện thực* lại nó.

Monitor = 1 **thiết kế** giải bài toán: "nhiều thread dùng chung 1 tài nguyên
mà không loạn". Nó gói **3 thứ vào cùng 1 chỗ**:

1. **Mutual exclusion (ổ khóa)** — 1 thời điểm chỉ 1 thread duoc o trong.
2. **Wait set (phòng chờ)** — thread nào thiếu điều kiện thì vào đây ngủ.
3. **Báo hiệu (signal)** — thread khác làm xong thì đánh thức (`notify`).

Java hiện thực monitor bằng cách **nhét sẵn 1 monitor vào MỌI object**.
Nên bạn không phải `new Monitor()` — chỉ cần `synchronized(object)` là mượn được.

```
Khái niệm Monitor (1970s, lý thuyết)
        │  Java hiện thực bằng cách...
        ▼
Mỗi Object có sẵn 1 monitor        <- Java bắt đầu từ ĐÂY (phần dưới)
        │  gồm 2 phần
        ├── ổ khóa    -> 5.3 Monitor Lock, 5.5 Reentrancy
        └── phòng chờ -> 5.6 wait / 5.7 notify / 5.8 notifyAll
```

> Nhớ: `wait/notify` (5.6-5.8) KHÔNG phải tính năng rời rạc — chúng chính là
> phần "phòng chờ + báo hiệu" của monitor. Học có khung này thì sau đỡ bỡ ngỡ.

Liên hệ Node.js: Node single-thread nên **không có** khái niệm monitor.
Không ai tranh tài nguyên cùng lúc thì khỏi cần ổ khóa.

---

## 3 cái tên — KHÔNG cùng 1 thứ (đọc kỹ chỗ này)

Đây là chỗ RẤT dễ lú. Roadmap ghi 3 mục (5.2 Object Monitor, 5.3 Monitor Lock,
5.4 Intrinsic Lock) — nhưng chúng **KHÔNG bằng nhau hết**:

- **Object Monitor** = **CẢ CỤM** = ổ khóa **+** phòng chờ (wait set). To nhất.
- **Monitor Lock** = **CHỈ cái ổ khóa** bên trong monitor. (1 trong 2 phần)
- **Intrinsic Lock** = **CHỈ cái ổ khóa** — y hệt Monitor Lock, khác mỗi tên gọi.

Nói cách khác:

```
Object Monitor   (cả cụm)
├── ổ khóa   <- CHÍNH LÀ "Monitor Lock" = "Intrinsic Lock" (2 tên, 1 vật)
└── phòng chờ (wait set)  <- 5.6 wait / 5.7 notify / 5.8 notifyAll
```

Vậy:
- **Monitor Lock == Intrinsic Lock** → CÙNG 1 thứ (cái ổ khóa). ✅
- **Object Monitor** → to hơn, BAO cả ổ khóa lẫn phòng chờ. ❌ không bằng ổ khóa.

Vì sao 2 tên cho 1 ổ khóa?
- **Monitor Lock** — nhấn: ổ khóa đó nằm trong *monitor*.
- **Intrinsic Lock** — nhấn: ổ khóa đó *có sẵn* (intrinsic = nội tại), khỏi tạo.

> **Mỗi object trong Java có sẵn 1 monitor. Trong monitor có 1 ổ khóa.**
> `synchronized` chính là đi mượn *ổ khóa* đó.

---

## Ví dụ đời thường

Mỗi **phòng họp** (object) có sẵn 1 **monitor**, gồm: **1 ổ khóa ở cửa** +
**1 ghế chờ ngoài hành lang** (phòng chờ).
- Ai muốn vào phải cầm chìa → **khóa cửa** (ổ khóa) → họp → trả chìa.
- Người tới sau phải **đợi** chìa được trả.
- Ai đang họp mà thiếu điều kiện (vd chờ tài liệu) → ra **ghế chờ** ngồi (`wait`),
  nhường phòng, tới khi có người **gọi dậy** (`notify`).
- Ổ khóa + ghế chờ có sẵn theo phòng, không ai làm mới → **intrinsic**.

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
