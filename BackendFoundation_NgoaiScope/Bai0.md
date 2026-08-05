# Java từ Mã Máy đến JDK — Note Đầy Đủ

---

## Tầng 1: Mã Máy — Ngôn ngữ gốc của CPU

CPU chỉ hiểu **số 0 và 1** — không hơn không kém.

```
10110000 01100001  ← CPU đọc được trực tiếp
```

- Mỗi dòng là một lệnh: cộng, trừ, chuyển dữ liệu...
- Con người **không thể viết** thế này được
- Mỗi loại CPU (Intel, ARM, Apple M1...) có mã máy **khác nhau** → viết cho máy này không chạy được trên máy kia

---

## Tầng 2: Assembly — Đặt tên cho số

Thay vì viết `10110000`, người ta đặt tên dễ đọc hơn:

```asm
MOV AL, 61h   ; gán giá trị 97 vào thanh ghi AL
ADD AL, 1     ; cộng thêm 1
```

- Dễ đọc hơn một chút nhưng **vẫn gần sát máy**
- Vẫn phụ thuộc vào từng loại CPU

---

## Tầng 3: Ngôn ngữ Bậc Cao — Con người viết được

C, C++, Java, Python... Con người viết, **compiler dịch xuống** mã máy.

```java
int a = 97;
a = a + 1;
```

**Vấn đề với C/C++:**
- Compile ra thẳng **mã máy của hệ điều hành đó luôn**
- Compile trên Windows → chỉ chạy trên Windows
- Muốn chạy trên Mac → phải **compile lại từ đầu**

---

## Tầng 4: Bytecode — Giải pháp của Java

Java **không compile ra mã máy luôn** — mà compile ra một **ngôn ngữ trung gian** gọi là Bytecode.

```
Bạn viết:        int a = 1 + 2;

Compiler dịch ra bytecode:
                 iconst_1
                 iconst_2
                 iadd
                 istore_1
```

- Bytecode **không phải mã máy** — CPU không đọc được trực tiếp
- Nó là dạng **"mã máy ảo"**
- Ai đọc được nó? → **JVM**
- Nằm trong file `.class`, đóng gói thành file `.jar`

---

## Tầng 5: JVM — Máy tính ảo chạy Bytecode

JVM là một chương trình, **giả lập một cái máy tính** — nhận bytecode vào, dịch ra mã máy thật của hệ điều hành hiện tại.

```
Bytecode (.class / .jar)
        ↓
[JVM trên Windows]  →  mã máy Windows
[JVM trên Mac]      →  mã máy Mac
[JVM trên Linux]    →  mã máy Linux
```

Bạn chỉ cần compile **một lần** ra bytecode — JVM lo phần còn lại trên từng máy.

> **"Write once, run anywhere"** — đây là lý do Java ra đời.

### JVM gồm 2 cách dịch bytecode:

| | Interpreter | JIT |
|---|---|---|
| Cách hoạt động | Dịch từng dòng bytecode khi chạy | Nhớ đoạn hay dùng, lưu mã máy sẵn |
| Tốc độ | Chậm | Nhanh |
| Khi nào dùng | Lúc mới khởi động | Sau khi warm-up |

---

## Tầng 6: JIT — Tăng tốc cho JVM

JIT (**Just-In-Time Compiler**) nằm **bên trong JVM**.

```
Lần 1 chạy đoạn code X:
  → Interpreter dịch từng dòng bytecode → mã máy → chạy
  → JIT: "đoạn này chạy rồi, lưu mã máy lại"

Lần 2, 3, 4... chạy lại đoạn X:
  → JIT: "có sẵn rồi" → lấy mã máy ra dùng luôn
  → Không dịch lại nữa → NHANH
```

> Giống bạn tra từ điển — lần đầu tra mất công, nhưng bạn **ghi chú ra giấy**, lần sau nhìn giấy luôn không cần tra nữa.

**Warm-up:** Lý do Java lúc mới khởi động hơi chậm — JIT chưa lưu được gì. Chạy một lúc rồi **nhanh dần**.

---

## Tầng 6b: JIT không chỉ DỊCH — nó còn TỐI ƯU (mối liên hệ với Concurrency)

JIT làm 2 việc, không phải 1:
1. **Dịch** bytecode → mã máy (đã nói ở trên).
2. **Tối ưu** đoạn code cho chạy nhanh nhất — tự ý sửa cách chạy miễn sao kết quả (nó nghĩ) không đổi.

### Tối ưu kinh điển: "Hoist" (kéo phép đọc biến ra ngoài loop)

```java
while (!stop) { demSoVong++; }      // truoc toi uu
```
JIT thấy trong loop **không ai sửa `stop`** → kết luận "`stop` đứng yên" → đọc 1 lần, ghi ra giấy, xài hoài:
```java
boolean ghiChu = stop;              // doc 1 lan = false
while (!ghiChu) { demSoVong++; }    // xai 'false' mai mai, khong doc lai 'stop'
```

### Vì sao tối ưu này gây BUG trong multi-thread?

> **JIT chỉ nhìn 1 thread — nó KHÔNG biết có thread khác tồn tại.**

Từ góc nhìn riêng của thread đó: "code tao không có dòng nào sửa `stop`" → hoist là **100% hợp lệ**. JIT không hề biết có thread khác (vd `main`) lén set `stop = true` sau lưng. → Kết quả: thread này **không bao giờ thấy** update của thread kia → `while(!stop)` chạy vĩnh viễn (CPU 100%).

→ Đây chính là bug **Memory Visibility** (Bài 6). Thủ phạm song song: **CPU cache** (mỗi core có cache riêng, chưa đồng bộ RAM).

### Fix: `volatile`

```java
static volatile boolean stop = false;
```
`volatile` = ra lệnh cho JIT + CPU: *"biến này có thể bị thread khác đổi sau lưng — CẤM hoist ra giấy, CẤM cache, mỗi lần đụng phải đọc/ghi thẳng RAM."* → JIT không dám hoist nữa → thread thấy update ngay → thoát loop. (Chi tiết: Bài 7.)

> **Gói gọn:** JIT tối ưu giả định single-thread → vô tình giấu update của thread khác → `volatile` báo cho nó biết "đừng tối ưu biến này".

---

## Tầng 7: JRE — JVM + Thư viện chuẩn

### Tại sao chỉ có JVM thôi chưa đủ?

Bạn viết code Java dùng `ArrayList`, `HashMap`, `String`... Mấy cái đó **không phải do bạn viết** — nó là code Java viết sẵn.

```java
List<String> list = new ArrayList<>();  // ArrayList là ai viết? Oracle viết sẵn cho bạn dùng
list.add("hello");
```

`ArrayList` là **một đống file .class** — JVM cần đọc mấy file đó thì mới hiểu `ArrayList` là gì. Thiếu → **crash ngay**.

### JRE = JVM + Thư viện chuẩn

```
JRE
├── JVM  (engine chạy bytecode)
└── Thư viện chuẩn (Standard Library)
    ├── java.lang   → String, Math, Object, System...
    ├── java.util   → ArrayList, HashMap, List...
    ├── java.io     → đọc ghi file
    ├── java.net    → HTTP, socket, network...
    ├── java.nio    → I/O hiệu năng cao
    └── ... còn nhiều nữa
```

> JVM là **động cơ xe**, thư viện chuẩn là **xăng + bánh xe + vô lăng** — thiếu mấy thứ đó thì động cơ cũng không chạy đi đâu được.

**Dùng khi:** Máy chỉ cần **chạy** app Java, không cần viết code.

> ⚠️ Từ **Java 11 trở đi**, Oracle bỏ JRE riêng — gộp vào JDK luôn. Giờ cài Java là cài JDK, không tách nữa.

---

## Tầng 8: JDK — Bộ đồ nghề đầy đủ cho Dev

### JDK = JRE + Công cụ phát triển

```
JDK
├── JRE
│   ├── JVM
│   │   ├── Interpreter
│   │   └── JIT
│   └── Thư viện chuẩn (java.util, java.io...)
└── Công cụ dev
    ├── javac      → compiler: dịch .java → bytecode
    ├── java       → chạy chương trình Java
    ├── javadoc    → tạo documentation từ comment
    ├── jdb        → debugger
    ├── jar        → đóng gói .class thành .jar
    ├── jconsole   → monitor JVM đang chạy
    └── jshell     → REPL, thử code Java nhanh
```

**Dùng khi:** Bạn là **lập trình viên** — cài cái này là có hết.

---

## Phân biệt javac và JIT — Hay nhầm nhất

Cả hai đều gọi là "compile" nhưng **hoàn toàn khác nhau**:

| | javac | JIT |
|---|---|---|
| **Nằm trong** | JDK (ngoài JVM) | JVM |
| **Chạy khi nào** | Trước khi chạy chương trình | Trong lúc chương trình đang chạy |
| **Dịch cái gì** | `.java` → `bytecode` | `bytecode` → `mã máy` |
| **Chạy mấy lần** | Một lần duy nhất | Liên tục |

---

## Hành trình đầy đủ từ code đến CPU

```
Bạn gõ code
      ↓
  MyApp.java
      ↓  javac (trong JDK) — chạy lệnh: javac MyApp.java
  MyApp.class (bytecode)  →  đóng gói thành MyApp.jar
      ↓  java (chạy lệnh: java -jar MyApp.jar)
  JVM đọc bytecode
  ├── Interpreter: dịch từng dòng → chạy ngay (chậm)
  └── JIT: thấy đoạn chạy nhiều → compile ra mã máy lưu lại (nhanh)
      ↓
  Mã máy thật
      ↓
  CPU thực thi
```

---

## Hộp trong hộp — Tổng quan

```
┌─────────────────────────────────────┐
│  JDK                                │
│  ┌─────────────────────────────┐    │
│  │  JRE                        │    │
│  │  ┌───────────────────────┐  │    │
│  │  │  JVM                  │  │    │
│  │  │  ├── Interpreter      │  │    │
│  │  │  └── JIT              │  │    │
│  │  └───────────────────────┘  │    │
│  │  + Thư viện chuẩn           │    │
│  │    (java.util, java.io...)  │    │
│  └─────────────────────────────┘    │
│  + javac  (compiler)                │
│  + jdb    (debugger)                │
│  + jar    (đóng gói)                │
│  + javadoc (docs)                   │
│  + jconsole (monitor)               │
└─────────────────────────────────────┘
```

---

## Tóm lại 1 câu mỗi thứ

| Thứ | Là gì |
|---|---|
| **Mã máy** | CPU đọc trực tiếp, toàn số 0 và 1 |
| **Assembly** | Đặt tên cho mã máy cho dễ đọc hơn |
| **Ngôn ngữ bậc cao** | Con người viết được, compiler dịch xuống |
| **Bytecode** | Java compile ra, trung gian, chưa phải mã máy |
| **JVM** | Đọc bytecode, dịch ra mã máy đúng hệ điều hành |
| **Interpreter** | Cách JVM dịch chậm — từng dòng một |
| **JIT** | Cách JVM dịch nhanh — nhớ đoạn hay dùng |
| **Thư viện chuẩn** | Code Oracle viết sẵn: ArrayList, String, HashMap... |
| **JRE** | JVM + Thư viện chuẩn — đủ để chạy app Java |
| **JDK** | JRE + javac + tools — đủ để dev Java |
| **javac** | Dịch .java → bytecode, nằm trong JDK, chạy trước |
| **.jar** | File đóng gói chứa bytecode (.class) để deploy |

---

## Bonus: GraalVM — Thế hệ tiếp theo

- JIT xịn hơn, tối ưu hơn HotSpot JIT mặc định
- Có thêm **Native Image**: compile thẳng ra file chạy không cần JVM
  - Khởi động cực nhanh (ms thay vì giây)
  - Dùng ít RAM hơn
  - Hay dùng với Quarkus, Micronaut cho microservices

---

*Note này tổng hợp từ cuộc hội thoại — cập nhật lần cuối: 2026*
