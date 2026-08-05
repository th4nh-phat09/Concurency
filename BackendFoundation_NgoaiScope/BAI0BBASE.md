# Java Backend Foundation
# Chương 4 — HTTP, Web Server, Servlet Container, Application Server, Tomcat và WildFly

> Mục tiêu chương này
>
> Sau khi học xong bạn sẽ hiểu:
>
> - HTTP Request thực sự đi như thế nào.
> - Web Server là gì.
> - Servlet Container là gì.
> - Application Server là gì.
> - Tomcat thực chất là gì.
> - WildFly khác Tomcat ở đâu.
> - Tại sao Spring Boot chỉ cần Tomcat.
> - Tại sao Jakarta EE thường chạy trên WildFly.
> - Luồng Browser → Database diễn ra như thế nào.

---

# 1. Mọi chuyện bắt đầu từ Browser

Giả sử bạn mở trình duyệt.

Gõ:

```
http://localhost:8080/users
```

Browser sẽ gửi một HTTP Request.

Ví dụ.

```
GET /users HTTP/1.1

Host: localhost:8080
```

Browser không biết Java.

Browser không biết Spring.

Browser chỉ biết:

> Gửi HTTP Request.

---

# 2. Vậy ai nhận Request đầu tiên?

Đây là câu hỏi quan trọng.

Không phải Spring.

Không phải Hibernate.

Không phải Controller.

Mà là:

```
Server
```

Ví dụ.

```
Browser

↓

HTTP Request

↓

Server
```

Server sẽ mở một cổng.

Ví dụ:

```
8080
```

Sau đó ngồi chờ.

```
Có ai gửi request không?
```

Nếu có.

↓

Nhận Request.

Đó gọi là:

```
Listening Port
```

---

# 3. Listening Port là gì?

Ví dụ.

Tomcat mở:

```
8080
```

Tomcat sẽ chạy vòng lặp.

```
while(true){

    đợi request

}
```

Có request.

↓

Đọc request.

↓

Xử lý.

↓

Trả Response.

---

NodeJS cũng vậy.

```javascript
app.listen(3000)
```

Express sẽ mở.

```
3000
```

↓

Đợi request.

---

Java cũng giống hệt.

Tomcat mở.

```
8080
```

↓

Đợi request.

---

# 4. Web Server là gì?

Đến đây.

Ta có định nghĩa.

Web Server là:

> Một chương trình luôn chạy để lắng nghe HTTP Request.

Ví dụ.

```
Browser

↓

HTTP

↓

Web Server
```

Web Server có nhiệm vụ:

- mở port
- nhận request
- gửi response

Chỉ vậy.

---

Ví dụ các Web Server nổi tiếng.

```
Apache HTTP Server

Nginx

Caddy

Tomcat

Jetty

Undertow
```

---

# 5. Nhưng Java Web phức tạp hơn

Giả sử Browser gửi.

```
GET /users
```

Tomcat nhận.

Nhưng.

Tomcat đâu biết.

```
/users
```

phải chạy class nào.

Ai xử lý?

---

Thế là Java tạo ra.

```
Servlet
```

---

# 6. Servlet là gì?

Servlet là một Specification.

Nó định nghĩa.

Nếu muốn xử lý HTTP.

↓

Class phải như thế này.

```java
public class UserServlet extends HttpServlet {

    protected void doGet(...) {

    }

}
```

Đây KHÔNG phải Tomcat.

Đây chỉ là API.

---

# 7. Ai gọi doGet()?

Bạn không gọi.

Browser cũng không gọi.

Tomcat gọi.

Flow.

```
Browser

↓

Tomcat

↓

UserServlet.doGet()

↓

Response
```

Tomcat chịu trách nhiệm.

- tạo Request object
- tạo Response object
- gọi đúng Servlet

---

# 8. Servlet Container là gì?

Đây là khái niệm cực kỳ quan trọng.

Servlet chỉ là class.

Ai quản lý nó?

↓

Servlet Container.

Servlet Container chịu trách nhiệm:

- tạo Servlet
- destroy Servlet
- mapping URL
- quản lý session
- quản lý lifecycle

Ví dụ.

```
Browser

↓

Servlet Container

↓

Servlet
```

---

Tomcat chính là:

> Servlet Container.

---

# 9. Tomcat thực chất là gì?

Tomcat là dự án Open Source của:

```
Apache Software Foundation
```

Tomcat implement Specification:

```
Servlet
```

Điều đó nghĩa là.

Tomcat hiểu.

```java
HttpServlet
```

Tomcat hiểu.

```java
@WebServlet
```

Tomcat hiểu.

```java
HttpServletRequest
```

Tomcat hiểu.

```java
HttpServletResponse
```

Bởi vì.

Tomcat implement Servlet Specification.

---

# 10. Tomcat làm những gì?

Tomcat.

```
Mở Port

↓

Nhận HTTP

↓

Parse HTTP

↓

Tạo Request Object

↓

Tạo Response Object

↓

Tìm đúng Servlet

↓

Gọi doGet()

↓

Trả Response
```

Tomcat KHÔNG biết.

```
MySQL
```

Tomcat KHÔNG biết.

```
Hibernate
```

Tomcat KHÔNG biết.

```
JPA
```

Tomcat chỉ biết.

```
HTTP
```

và

```
Servlet
```

---

# 11. Ví dụ thực tế

Browser.

```
GET /users
```

↓

Tomcat.

↓

Tomcat nhìn URL.

```
/users
```

↓

Tìm.

```
UserServlet
```

↓

Gọi.

```java
doGet()
```

↓

Servlet trả JSON.

↓

Tomcat gửi Browser.

---

# 12. Application Server là gì?

Đến đây.

Có vấn đề.

Doanh nghiệp không chỉ cần:

```
Servlet
```

Họ còn cần.

- Database
- ORM
- Transaction
- Dependency Injection
- Messaging
- Security

Tomcat không có.

---

Thế là xuất hiện.

```
Application Server
```

---

# 13. Application Server

Application Server là:

> Một Server tích hợp rất nhiều Specification của Jakarta EE.

Ví dụ.

```
WildFly

│

├── Servlet

├── CDI

├── JPA

├── Bean Validation

├── JMS

├── JTA

└── ...
```

---

Application Server không chỉ biết HTTP.

Nó còn biết.

```
@Inject

@PersistenceContext

@Transactional

@Resource

...
```

---

# 14. Tomcat và WildFly

Đây là sơ đồ quan trọng nhất.

```
Tomcat

│

└── Servlet Container
```

Trong khi.

```
WildFly

│

├── Servlet Container

├── CDI

├── JPA

├── JTA

├── JMS

├── Security

└── ...
```

WildFly lớn hơn Tomcat rất nhiều.

---

# 15. Tại sao Jakarta EE thích WildFly?

Giả sử bạn viết.

```java
@Inject
UserService service;
```

Tomcat.

↓

Không hiểu.

Vì Tomcat không implement CDI.

---

Hoặc.

```java
@PersistenceContext
EntityManager em;
```

Tomcat.

↓

Không biết.

---

WildFly.

↓

Hiểu.

Vì WildFly implement đầy đủ Jakarta EE.

---

# 16. Tại sao Spring Boot chỉ cần Tomcat?

Đây là câu hỏi rất nhiều người mới học Java hỏi.

Câu trả lời.

Spring Boot tự mang theo tất cả.

Ví dụ.

```
Spring Boot

│

├── Embedded Tomcat

├── Spring MVC

├── Spring Data JPA

├── Spring Security

├── Spring Transaction

├── Jackson

├── Hibernate

└── ...
```

Tomcat chỉ cần lo.

```
HTTP
```

Mọi thứ khác.

Spring lo.

---

# 17. Embedded Tomcat là gì?

Ngày xưa.

Bạn phải cài Tomcat riêng.

```
Tomcat

↓

Deploy WAR
```

Ngày nay.

Spring Boot nhúng Tomcat vào.

```
app.jar

│

├── Spring

├── Hibernate

├── Tomcat

└── ...
```

Chạy.

```
java -jar app.jar
```

↓

Tomcat khởi động bên trong.

Không cần cài Tomcat nữa.

---

# 18. Luồng Request trong Spring Boot

Đây là luồng đầy đủ.

```
Browser

↓

HTTP

↓

Embedded Tomcat

↓

DispatcherServlet

↓

Controller

↓

Service

↓

Repository

↓

Hibernate

↓

Database
```

Tomcat chỉ xử lý đoạn đầu.

Hibernate chỉ xử lý đoạn cuối.

Spring đứng giữa điều phối.

---

# 19. DispatcherServlet là gì?

Đây là "trái tim" của Spring MVC.

Tomcat nhận Request.

↓

Tomcat KHÔNG gọi Controller.

Tomcat gọi.

```
DispatcherServlet
```

DispatcherServlet mới tìm.

```
@RestController
```

↓

Method phù hợp.

↓

Gọi method đó.

Flow.

```
Browser

↓

Tomcat

↓

DispatcherServlet

↓

Controller

↓

Service
```

Điểm này cực kỳ quan trọng.

---

# 20. So sánh với NodeJS

Node.

```
Browser

↓

Node Runtime

↓

Express

↓

Route

↓

Business Logic
```

Spring.

```
Browser

↓

Tomcat

↓

DispatcherServlet

↓

Controller

↓

Business Logic
```

Khá giống nhau.

Chỉ khác.

Express tự làm Web Framework.

Spring MVC chạy trên Servlet.

---

# 21. Tổng kết chương

## Sơ đồ quan trọng nhất

```
                    Browser
                        │
                     HTTP
                        │
        ┌───────────────┴───────────────┐
        │                               │
     Tomcat                        WildFly
        │                               │
    Servlet                    Servlet + CDI + JPA + ...
        │                               │
        └───────────────┬───────────────┘
                        │
                 Spring Boot
                        │
              Embedded Tomcat
                        │
               DispatcherServlet
                        │
                  Controller
                        │
                    Service
                        │
                  Repository
                        │
                    Hibernate
                        │
                     Database
```

---

## Điều cần nhớ

✅ Browser chỉ biết HTTP.

✅ Server mở Port và lắng nghe Request.

✅ Tomcat là Open Source.

✅ Tomcat implement Servlet Specification.

✅ Tomcat là Servlet Container.

✅ Servlet Container quản lý vòng đời của Servlet.

✅ Tomcat KHÔNG quản lý JPA.

✅ Tomcat KHÔNG quản lý Hibernate.

✅ Application Server lớn hơn Servlet Container.

✅ WildFly là Application Server.

✅ Spring Boot chỉ cần Tomcat vì Spring tự mang theo các thành phần enterprise.

---

# Chuẩn bị cho chương tiếp theo

Đến đây.

Chúng ta đã biết.

```
Browser

↓

Tomcat

↓

Servlet
```

Nhưng.

Tomcat làm sao biết.

```
/users
```

phải gọi Controller nào?

Spring MVC hoạt động như thế nào?

DispatcherServlet tìm Controller ra sao?

@RestController thực chất là gì?

@RequestMapping hoạt động thế nào?

Đó sẽ là toàn bộ nội dung của **Chương 5 — Spring Framework, Spring MVC và Request Lifecycle**.