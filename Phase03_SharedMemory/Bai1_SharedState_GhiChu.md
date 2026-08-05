# Bài 1 — Shared State (Stack riêng vs Heap chung)

## Roadmap

Thuộc [A.RoadMap.md](../A.RoadMap.md):

- 3.1 Shared Memory
- 3.2 Shared Resource
- 3.3 Shared State

Câu hỏi chính Phase 3:

```text
Vì sao nhiều Thread bắt đầu sinh bug?
```

Ghi chú chi tiết hơn (sơ đồ heap/stack, 3 cách 1 object "trở thành shared", mapping game server): xem [BAi4_SHARED_MEMORY.md](BAi4_SHARED_MEMORY.md).

Bài sau: [Bai2_Mutable_vs_Immutable_GhiChu.md](Bai2_Mutable_vs_Immutable_GhiChu.md), [Bai3_CriticalSection_GhiChu.md](Bai3_CriticalSection_GhiChu.md).

---

## 1. Ví dụ đời thường

Mỗi nhân viên (thread) có 1 cái bàn làm việc riêng (Stack) — giấy tờ trên bàn đó chỉ mình họ đụng, không ai khác chạm vào. Nhưng cả văn phòng có chung 1 cái tủ hồ sơ (Heap) — ai cũng mở tủ ra đọc/ghi được.

Giấy trên bàn riêng → không bao giờ tranh chấp. Hồ sơ trong tủ chung → nếu 2 người cùng sửa 1 tờ cùng lúc → lộn xộn, mất dữ liệu.

---

## 2. Quy tắc 1 dòng

```text
Local variable trong method -> nam tren STACK rieng cua moi thread -> KHONG BAO GIO race
Static field / instance field -> nam tren HEAP dung chung -> race NEU khong dong bo
```

- `int i = 0;` khai báo trong 1 method → mỗi thread chạy method đó có 1 bản `i` riêng, dù 1000 thread cùng chạy 1 method giống hệt nhau.
- `static int sharedCounter;` → chỉ có ĐÚNG 1 bản duy nhất trong cả chương trình, mọi thread cùng đọc/ghi vào đúng 1 ô nhớ đó.

---

## 3. Bằng chứng qua code (Bai1_SharedState.java)

Cùng logic (100 thread × 1000 vòng lặp, đáp án đúng = 100.000), 2 cách viết:

| Cách | Biến dùng | Kết quả |
|---|---|---|
| `demoLocalVar()` | `int dem` khai báo TRONG lambda mỗi thread | Luôn đúng 100.000, KHÔNG cần `synchronized` |
| `demoSharedField()` | `static int sharedCounter` dùng chung | Đúng 100.000 CHỈ VÌ có `synchronized (LOCK)` bọc quanh `sharedCounter++` |

Nếu bỏ `synchronized` ở `demoSharedField()`, kết quả sẽ SAI (race), giống hệt bài [Bai2_RaceCondition.java](../Phase04_ConcurrencyProblems/Bai2_RaceCondition.java).

---

## 4. So với Node.js

Node.js chỉ có 1 thread chạy JS — mọi biến, dù `global` hay closure, đều được truy cập tuần tự (không có 2 dòng code JS chạy song song thật sự cùng lúc). Nên khái niệm "biến nào riêng, biến nào chung giữa các luồng" gần như không tồn tại trong tư duy Node.js thông thường — đây là khác biệt lớn nhất khi chuyển sang Java multi-thread.

---

## 5. Sai lầm phổ biến

### Sai lầm 1: Tưởng mọi biến trong class đều là shared

```java
class Xu {
    void tinh() {
        int tam = 0; // VAN la local var, tren STACK, KHONG shared du khai bao trong class
        tam++;
    }
}
```

Chỉ có **field** (khai báo ở cấp class, ngoài method) mới nằm trên heap và có thể shared. Biến khai báo BÊN TRONG method luôn là local var, luôn ở stack.

### Sai lầm 2: Tưởng static field lúc nào cũng nguy hiểm hơn instance field

Cả 2 đều CÓ THỂ shared và cần đồng bộ như nhau — khác biệt chỉ là: static field LUÔN LUÔN shared (1 bản/class), còn instance field CHỈ shared NẾU có ≥ 2 thread cùng cầm reference tới CÙNG 1 object đó.

### Sai lầm 3: new object riêng trong mỗi thread nhưng tưởng vẫn race

```java
new Thread(() -> { Counter c = new Counter(); c.count++; }).start();
new Thread(() -> { Counter c = new Counter(); c.count++; }).start();
```

2 thread này tạo 2 object `Counter` HOÀN TOÀN KHÁC NHAU trên heap → an toàn 100%, không race, dù cả 2 đều "dùng field instance".

---

## 6. Mapping với game server

```text
requestCount (HashMap thuong)  -> chi 1 thread (game loop) dung -> Thread Confinement, an toan
worldMap (ConcurrentHashMap)   -> nhieu thread (handler + game loop) cung dung -> phai dong bo
```

Xem chi tiết bảng phân tích field thật trong `BanCaServer.java` tại [BAi4_SHARED_MEMORY.md](BAi4_SHARED_MEMORY.md) mục 10.

---

## 7. Trade-off

| Cách | Ưu | Nhược |
|---|---|---|
| Local variable | An toàn tuyệt đối, không cần lock | Không giữ được state qua nhiều lần gọi, không share được kết quả giữa các thread |
| Static/instance field + lock | Share được state, cộng dồn kết quả | Cần đồng bộ đúng, tốn chi phí lock |

---

## 8. Chạy bài

```bash
java Phase03_SharedMemory/Bai1_SharedState.java
```

---

## 9. Cần nhớ

```text
Local variable trong method -> STACK rieng tung thread -> KHONG BAO GIO race
Static field                -> HEAP, 1 ban DUY NHAT -> LUON shared
Instance field              -> HEAP, shared NEU co >= 2 thread cung cam reference toi CUNG 1 object
Shared + Mutable + >=2 thread dong thoi = dieu kien du de co race
```

---

## 10. Tự nghịch

1. Bỏ `synchronized (LOCK)` trong `demoSharedField()`, chạy vài lần xem kết quả có luôn đúng 100.000 không.
2. Đổi `int[] results` (mảng, mỗi ô riêng cho từng thread) thành 1 biến `static int tongLocal` dùng chung — xem có race lại không.
3. Đọc thêm [BAi4_SHARED_MEMORY.md](BAi4_SHARED_MEMORY.md) mục 5 (3 cách 1 object "trở thành shared") để hiểu sâu hơn phần static field vs instance field vs lambda capture.
