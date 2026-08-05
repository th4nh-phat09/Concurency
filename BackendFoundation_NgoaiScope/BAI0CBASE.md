# Java Backend Foundation
# Chương 5 — JAR vs WAR: Tại sao có WAR và vì sao Spring Boot lại dùng JAR?

> Mục tiêu chương này
>
> Sau khi học xong bạn sẽ hiểu:
>
> - Tại sao Java cần JAR.
> - WAR sinh ra để giải quyết vấn đề gì.
> - WAR và JAR khác nhau ở đâu.
> - Tại sao ngày xưa dùng WAR.
> - Tại sao bây giờ Spring Boot dùng JAR.
> - Khi nào dùng JAR, khi nào dùng WAR.

---

# 1. Tại sao phải đóng gói?

Giả sử bạn viết một project Java.

```
User.java
Order.java
Product.java
Main.java
```

Compile xong sẽ thành.

```
User.class
Order.class
Product.class
Main.class
...
```

Một project thật có thể có:

- vài nghìn file `.class`
- hàng trăm thư viện
- file cấu hình
- resource

Không ai muốn copy từng file lên server.

Giải pháp là:

```
Đóng gói

↓

1 file duy nhất
```

Đó là lý do JAR ra đời.

---

# 2. JAR là gì?

JAR là viết tắt của:

```
Java Archive
```

Có thể hiểu đơn giản:

> **JAR là định dạng đóng gói chuẩn của Java.**

Nó dùng để gom:

- code của bạn
- thư viện
- file cấu hình
- resource

thành **một file duy nhất**.

Ví dụ.

```
api.jar
```

Sau khi có JAR.

Bạn chỉ cần:

```bash
java -jar api.jar
```

Ứng dụng sẽ chạy.

---

# 3. JAR dùng để làm gì?

JAR không chỉ dùng cho Web.

Nó có thể dùng cho:

- Console Application
- Desktop Application
- Spring Boot Application
- Library

Ví dụ.

```
hibernate-core.jar

jackson.jar

mysql-connector.jar
```

Đây đều là thư viện Java được phát hành dưới dạng JAR.

---

# 4. Ngày xưa Java Web hoạt động như thế nào?

Muốn làm Website.

Bạn cần một chương trình luôn mở port và chờ HTTP Request.

Ví dụ.

```
Browser

↓

HTTP Request

↓

Tomcat
```

Tomcat là phần mềm chạy trên Server.

Tomcat luôn chạy trước.

Ứng dụng của bạn sẽ được Tomcat mở và thực thi.

---

# 5. Nhưng Tomcat cần biết cách mở ứng dụng

Giả sử bạn đưa cho Tomcat một file:

```
shop.jar
```

Tomcat không biết:

- Servlet ở đâu?
- HTML ở đâu?
- CSS ở đâu?
- Cấu hình Web ở đâu?

JAR không định nghĩa những thứ này.

Tomcat cần một định dạng dành riêng cho Web.

---

# 6. WAR ra đời

WAR là viết tắt của:

```
Web Application Archive
```

Có thể hiểu đơn giản:

> **WAR là một JAR được bổ sung thêm cấu trúc dành riêng cho Web Application.**

Nó vẫn là file đóng gói.

Nhưng bên trong có thêm các thư mục và cấu trúc mà Tomcat hiểu.

Ví dụ.

```
shop.war

├── WEB-INF/
├── META-INF/
├── css/
├── js/
└── ...
```

Tomcat chỉ cần nhìn vào WAR là biết cách chạy ứng dụng.

---

# 7. Deploy thời Java EE

Ngày xưa quy trình deploy thường là:

```
Code

↓

Build

↓

shop.war

↓

Copy vào Tomcat

↓

Tomcat chạy ứng dụng
```

Điều này có nghĩa:

> **Tomcat phải được cài sẵn trên Server.**

Ví dụ.

```
Ubuntu

├── Java
├── Tomcat
└── shop.war
```

Tomcat sẽ đọc file WAR và chạy ứng dụng.

---

# 8. Một Tomcat có thể chạy nhiều ứng dụng

Ví dụ.

```
Tomcat

├── shop.war
├── crm.war
├── hr.war
└── game.war
```

Tất cả các ứng dụng đều dùng chung một Tomcat.

Đây là kiến trúc rất phổ biến của Java EE trước đây.

---

# 9. Spring Boot thay đổi cách Deploy

Spring Boot đặt ra câu hỏi:

> "Tại sao phải bắt người dùng cài Tomcat?"

Giải pháp của Spring Boot là:

> **Nhúng Tomcat vào luôn trong ứng dụng.**

Ví dụ.

```
shop.jar

├── Code của bạn
├── Spring Framework
├── Embedded Tomcat
└── Các thư viện khác
```

Bây giờ chỉ cần.

```bash
java -jar shop.jar
```

Spring Boot sẽ:

- khởi động ứng dụng
- khởi động Tomcat bên trong
- mở port
- sẵn sàng nhận HTTP Request

Không cần cài Tomcat riêng nữa.

---

# 10. Kiến trúc cũ và mới

## Java EE

```
Server

├── Tomcat
└── shop.war
```

Tomcat chạy ứng dụng.

---

## Spring Boot

```
Server

└── shop.jar
      │
      ├── App
      ├── Spring
      └── Embedded Tomcat
```

Ứng dụng tự mang theo Tomcat.

---

# 11. Vì sao Spring Boot thích JAR?

Không phải vì WAR kém.

Mà vì cách Deploy đã thay đổi.

Ngày xưa.

```
Tomcat

↓

Ứng dụng
```

Ngày nay.

```
Ứng dụng

↓

Tự mang Tomcat
```

Mỗi ứng dụng là một process độc lập.

Điều này rất phù hợp với kiến trúc Microservice.

Ví dụ.

```
user.jar

order.jar

payment.jar
```

Mỗi service chạy riêng.

Restart riêng.

Deploy riêng.

Scale riêng.

---

# 12. WAR còn dùng không?

Có.

Spring Boot vẫn hỗ trợ build WAR.

Nếu công ty đã có sẵn:

- Tomcat
- WildFly
- Payara
- GlassFish

thì vẫn có thể deploy bằng WAR.

Tuy nhiên.

Đa số các dự án Spring Boot mới hiện nay đều dùng JAR.

---

# 13. So sánh JAR và WAR

| JAR | WAR |
|------|------|
| Java Archive | Web Application Archive |
| Định dạng đóng gói chung của Java | Định dạng đóng gói dành cho Web |
| Có thể chạy trực tiếp bằng `java -jar` (nếu là executable JAR) | Thường được deploy lên Tomcat hoặc Application Server |
| Spring Boot sử dụng phổ biến | Java EE truyền thống sử dụng phổ biến |
| Có thể chứa Embedded Tomcat | Không chứa Tomcat, cần Server bên ngoài |

---

# 14. Tóm tắt

## JAR

> Đóng gói ứng dụng Java thành một file duy nhất.

---

## WAR

> Đóng gói ứng dụng Web theo cấu trúc mà Tomcat/Application Server hiểu.

---

## Java EE

```
Code

↓

WAR

↓

Tomcat

↓

Ứng dụng chạy
```

---

## Spring Boot

```
Code

↓

JAR (đã có Embedded Tomcat)

↓

java -jar

↓

Ứng dụng chạy
```

---

# Điều quan trọng nhất cần nhớ

Đừng nghĩ:

> **WAR bị JAR thay thế.**

Hãy nghĩ:

> **Ngày xưa Tomcat chạy ứng dụng nên cần WAR.**

> **Ngày nay ứng dụng tự mang theo Tomcat nên chỉ cần JAR.**

**Không phải JAR tốt hơn WAR.**

**Mà là cách triển khai (Deployment) của Java đã thay đổi.**