# Java Backend Foundation
# Chương 3 — Java SE, Java EE (Jakarta EE) và tại sao Java lại có Enterprise Edition

> Mục tiêu chương này
>
> Sau khi học xong bạn sẽ hiểu:
>
> - Java SE là gì?
> - Java EE là gì?
> - Jakarta EE là gì?
> - Enterprise nghĩa là gì?
> - Tại sao Java phải tạo thêm Java EE?
> - Java EE có phải framework không?
> - Servlet, JPA, CDI từ đâu ra?
> - Vì sao Spring Boot thay thế Java EE ở rất nhiều công ty?

---

# 1. Đến đây chúng ta đã có gì?

Ở chương trước.

Chúng ta đã biết.

```
Source Code

↓

Compile

↓

Bytecode

↓

JVM

↓

Program chạy
```

Điều đó có nghĩa.

Java hoàn toàn có thể viết được:

- Console App
- Desktop App
- Tool

Ví dụ.

```java
public static void main(String[] args){
    System.out.println("Hello");
}
```

Hoàn toàn bình thường.

---

Nhưng.

Có một vấn đề.

---

# 2. Nếu muốn viết Website thì sao?

Ví dụ.

Bạn muốn viết API.

```
GET /users
```

Java SE biết gì về HTTP không?

Không.

Java SE không biết:

- HTTP
- REST
- Cookie
- Session
- Servlet
- HTML

Nó chỉ biết:

```
String

ArrayList

Thread

Socket

File

Math
```

Đó đều là thư viện cơ bản.

---

Java SE giống như NodeJS mới cài.

Bạn có:

```javascript
fs

path

http

crypto
```

Nhưng chưa có Express.

---

# 3. Enterprise là gì?

Enterprise nghĩa là:

> Ứng dụng dành cho doanh nghiệp.

Ví dụ.

Một website ngân hàng.

↓

Enterprise.

---

Một hệ thống ERP.

↓

Enterprise.

---

Website bán hàng.

↓

Enterprise.

---

Quản lý nhân sự.

↓

Enterprise.

---

Những hệ thống này thường có:

- Database
- User
- Login
- Permission
- Transaction
- API
- Security

Java SE không cung cấp sẵn.

---

# 4. Java EE ra đời

Sun Microsystems nghĩ.

> "Nếu mỗi công ty tự viết Web Framework thì sẽ rất loạn."

Ví dụ.

Công ty A.

```
MyServlet
```

Công ty B.

```
WebHandler
```

Công ty C.

```
HttpProcess
```

Mỗi nơi một kiểu.

Developer chuyển công ty.

↓

Phải học lại.

---

Sun muốn.

```
Có một tiêu chuẩn chung.
```

↓

Ra đời.

```
Java EE

(Java Enterprise Edition)
```

---

# 5. Java EE là gì?

Java EE KHÔNG phải framework.

Đây là điều rất nhiều người hiểu sai.

Java EE là:

> Một bộ Specification dành cho Enterprise.

Nó chỉ định nghĩa:

Nếu muốn viết Web.

↓

API phải như thế này.

Nếu muốn ORM.

↓

API phải như thế này.

Nếu muốn Dependency Injection.

↓

API phải như thế này.

---

Java EE KHÔNG viết ORM.

Java EE KHÔNG viết Web Server.

Java EE KHÔNG viết Application Server.

Nó chỉ định nghĩa chuẩn.

---

# 6. Java EE gồm những gì?

Ví dụ.

```
Java EE

│

├── Servlet

├── JSP

├── JPA

├── CDI

├── JAX-RS

├── Bean Validation

├── JMS

├── JTA

└── ...
```

Tất cả đều là Specification.

Không phải Framework.

---

# 7. Java EE giống một bộ luật

Ví dụ.

JPA.

Java EE nói.

```
Muốn ORM.

↓

Phải có:

@Entity

@Id

EntityManager
```

Ai implement cũng phải làm vậy.

---

Servlet.

Java EE nói.

```
Muốn xử lý HTTP.

↓

Phải có:

HttpServlet

HttpRequest

HttpResponse
```

---

CDI.

Java EE nói.

```
Muốn Dependency Injection.

↓

Phải có:

@Inject
```

---

Đó đều là Specification.

---

# 8. Java EE không có code thật

Đây là điểm quan trọng.

Ví dụ.

JPA.

```
@Entity
```

Có.

Nhưng.

JPA không hề biết.

```
MySQL
```

Là gì.

Nó cũng không biết.

```
INSERT
```

Là gì.

Nó chỉ định nghĩa API.

---

Ai thực sự sinh SQL?

↓

Hibernate.

---

# 9. Specification và Implementation

Đây là sơ đồ quan trọng nhất.

```
Java EE

↓

Specification

↓

JPA

↓

Hibernate
```

Hay.

```
Java EE

↓

Servlet

↓

Tomcat
```

Java EE không chạy.

Tomcat mới chạy.

---

# 10. Jakarta EE là gì?

Ban đầu.

Java EE.

Do Oracle quản lý.

Sau đó.

Oracle chuyển toàn bộ Java EE sang Eclipse Foundation.

Đồng thời đổi tên.

```
Java EE

↓

Jakarta EE
```

Ngày nay.

Hai cái gần như là một.

Chỉ khác tên.

---

# 11. Vậy Java EE có phải Java SE không?

Không.

Đây là hai khái niệm khác nhau.

Java SE.

↓

Core Java.

Java EE.

↓

Bộ Specification Enterprise.

---

Quan hệ của chúng.

```
Java SE

↓

Jakarta EE
```

Jakarta EE được xây dựng trên Java SE.

Không thể có Jakarta EE nếu không có Java SE.

---

# 12. Java 17 có phải Java EE không?

Không.

Đây là chỗ nhiều người nhầm.

Java 17.

↓

Version.

Java EE.

↓

Edition.

Ví dụ.

```
Java 8

↓

SE
```

Hoặc.

```
Java 17

↓

Jakarta EE
```

Hai chiều hoàn toàn khác nhau.

---

# 13. So sánh với NodeJS

NodeJS.

```
Node Runtime

↓

Express

↓

REST API
```

Java.

```
Java SE

↓

Jakarta EE

↓

REST API
```

Đây chỉ là ví dụ để dễ hình dung.

Thực tế.

Express là Framework.

Jakarta EE là Specification.

Không giống nhau hoàn toàn.

---

# 14. Vì sao Spring xuất hiện?

Ngày xưa.

Muốn viết Web.

Bạn phải dùng.

```
Servlet

JPA

CDI

EJB

...
```

Khá nhiều cấu hình.

Khá nhiều XML.

Khá nhiều boilerplate.

Spring xuất hiện.

Nói rằng.

> "Để tao làm đơn giản hơn."

---

Ví dụ.

Java EE.

```java
@Inject
UserService service;
```

Spring.

```java
@Autowired
UserService service;
```

---

Java EE.

```java
EntityManager.persist(user);
```

Spring.

```java
userRepository.save(user);
```

---

Java EE.

Deploy WAR.

↓

Tomcat.

Spring Boot.

```
java -jar app.jar
```

Chạy luôn.

---

# 15. Spring có thay thế Java EE không?

Không.

Spring vẫn dùng rất nhiều Specification của Jakarta EE.

Ví dụ.

Spring Boot.

↓

Dùng.

```
JPA
```

↓

Hibernate.

Spring Boot không tự viết ORM.

---

Hay.

Spring MVC.

↓

Vẫn chạy trên.

```
Servlet
```

↓

Tomcat.

Spring Boot không tự viết Web Server.

---

Điều Spring làm là.

```
Bao bọc.

↓

Đơn giản hóa.

↓

Tự cấu hình.
```

---

# 16. Flow quan trọng nhất

```
Java SE

↓

Jakarta EE

↓

Specification

↓

Implementation

↓

Application
```

Ví dụ.

```
Java SE

↓

Jakarta EE

↓

JPA

↓

Hibernate

↓

MySQL
```

Hoặc.

```
Java SE

↓

Jakarta EE

↓

Servlet

↓

Tomcat

↓

HTTP
```

---

# 17. Tại sao bây giờ ít học Java EE?

Bởi vì.

Spring Boot.

Giải quyết hầu hết vấn đề.

Hiện nay.

Rất nhiều công ty tuyển.

```
Java

Spring Boot

Hibernate

JPA
```

Ít nơi yêu cầu.

```
EJB

JSF

CDI

...
```

Nhưng.

Bạn vẫn cần hiểu Jakarta EE.

Bởi vì.

Spring sử dụng rất nhiều Specification của Jakarta EE.

---

# 18. Tổng kết chương

## Sơ đồ quan trọng nhất

```
                Java SE
                    │
                    ▼
            Jakarta EE
        (Specification)
                    │
        ┌───────────┴───────────┐
        │                       │
      Servlet                 JPA
        │                       │
     Tomcat                Hibernate
```

---

## Điều cần nhớ

✅ Java SE là nền tảng.

✅ Jakarta EE là bộ Specification.

✅ Jakarta EE không phải Framework.

✅ Jakarta EE không phải ORM.

✅ Jakarta EE không phải Web Server.

✅ Jakarta EE chỉ định nghĩa API.

✅ Hibernate implement JPA.

✅ Tomcat implement Servlet.

✅ Spring Boot vẫn dùng JPA và Servlet.

✅ Spring Boot chỉ giúp sử dụng chúng đơn giản hơn.

---

# Chuẩn bị cho chương tiếp theo

Đến đây.

Chúng ta đã biết.

```
Java SE

↓

Jakarta EE

↓

Servlet
```

Nhưng.

Servlet chỉ là một Specification.

Ai mới là người:

- mở port 8080?
- nhận HTTP Request?
- gọi đúng Servlet?
- trả Response về Browser?

Tomcat là gì?

Tomcat có phải Web Server không?

Tomcat khác WildFly như thế nào?

Application Server là gì?

Đó sẽ là toàn bộ nội dung của **Chương 4**.