# INSTRUCTION TẠO BỘ KHUNG CHUẨN SPRING BOOT

## PROJECT CUỐI KHÓA: PHÁT TRIỂN HỆ THỐNG QUẢN LÝ THƯ VIỆN SỐ

Bạn là một AI Coding Assistant chuyên về Java Spring Boot. Hãy hỗ trợ tôi xây dựng bộ khung chuẩn cho dự án cuối khóa: **Hệ thống quản lý thư viện số**.

Mục tiêu là tạo một ứng dụng Spring Boot hoàn chỉnh, có cấu trúc rõ ràng, dễ mở rộng, áp dụng đầy đủ kiến thức Spring Boot trong syllabus, bao gồm MVC, REST API, Spring Data JPA, Thymeleaf, Spring Security, Validation, Exception Handling, Profiles, Maven và Docker.

---

## 1. Mục tiêu tổng quan

Xây dựng hệ thống quản lý thư viện số giúp lưu trữ, quản lý và tra cứu sách. Ứng dụng cần có giao diện người dùng trực quan, API chuẩn RESTful và cơ chế bảo mật phân quyền rõ ràng.

Hệ thống cần hỗ trợ ít nhất 2 nhóm người dùng:

- **ADMIN**: Có quyền quản lý sách, danh mục, người dùng và dữ liệu hệ thống.
- **USER**: Có quyền xem danh sách sách, xem chi tiết sách, tìm kiếm và tra cứu thông tin.

---

## 2. Công nghệ bắt buộc

Sử dụng các công nghệ sau:

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- Thymeleaf
- Bootstrap
- MySQL
- Maven
- Bean Validation
- BCrypt Password Encoder
- Postman để test API
- Docker và Dockerfile nếu có thể

---

## 3. Yêu cầu kiến trúc dự án

Tạo dự án theo mô hình phân lớp chuẩn:

```text
src/main/java/com/example/library
│
├── config
│   ├── SecurityConfig.java
│   └── WebConfig.java
│
├── controller
│   ├── web
│   │   ├── HomeController.java
│   │   ├── BookWebController.java
│   │   ├── CategoryWebController.java
│   │   └── AuthController.java
│   │
│   └── api
│       ├── BookApiController.java
│       ├── CategoryApiController.java
│       └── UserApiController.java
│
├── dto
│   ├── request
│   │   ├── BookRequest.java
│   │   ├── CategoryRequest.java
│   │   └── RegisterRequest.java
│   │
│   └── response
│       ├── BookResponse.java
│       ├── CategoryResponse.java
│       └── ErrorResponse.java
│
├── entity
│   ├── Book.java
│   ├── Category.java
│   ├── User.java
│   └── Role.java
│
├── exception
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   └── BadRequestException.java
│
├── repository
│   ├── BookRepository.java
│   ├── CategoryRepository.java
│   ├── UserRepository.java
│   └── RoleRepository.java
│
├── service
│   ├── BookService.java
│   ├── CategoryService.java
│   ├── UserService.java
│   └── impl
│       ├── BookServiceImpl.java
│       ├── CategoryServiceImpl.java
│       └── UserServiceImpl.java
│
├── mapper
│   ├── BookMapper.java
│   └── CategoryMapper.java
│
└── LibraryApplication.java
```

Tạo thêm thư mục giao diện:

```text
src/main/resources
│
├── templates
│   ├── layout
│   │   └── main.html
│   ├── home.html
│   ├── books
│   │   ├── list.html
│   │   ├── detail.html
│   │   ├── form.html
│   │   └── manage.html
│   ├── categories
│   │   ├── list.html
│   │   └── form.html
│   ├── auth
│   │   ├── login.html
│   │   └── register.html
│   └── error.html
│
├── static
│   ├── css
│   │   └── style.css
│   ├── js
│   │   └── main.js
│   └── images
│
├── application.properties
├── application-dev.properties
└── application-prod.properties
```

---

## 4. Entity cần có

### 4.1 Book

Tạo entity `Book` gồm các trường cơ bản:

- id
- title
- author
- isbn
- publisher
- publishedYear
- quantity
- description
- imageUrl
- category
- createdAt
- updatedAt

Quan hệ:

- Nhiều sách thuộc một danh mục.
- `Book` có quan hệ `ManyToOne` với `Category`.

---

### 4.2 Category

Tạo entity `Category` gồm:

- id
- name
- description
- createdAt
- updatedAt

Quan hệ:

- Một danh mục có nhiều sách.
- `Category` có quan hệ `OneToMany` với `Book`.

---

### 4.3 User

Tạo entity `User` gồm:

- id
- fullName
- username
- email
- password
- enabled
- roles
- createdAt
- updatedAt

Quan hệ:

- Một user có thể có nhiều role.
- `User` có quan hệ `ManyToMany` với `Role`.

---

### 4.4 Role

Tạo entity `Role` gồm:

- id
- name

Ví dụ role:

- ROLE_ADMIN
- ROLE_USER

---

## 5. Repository

Tạo repository kế thừa `JpaRepository` cho các entity:

```java
public interface BookRepository extends JpaRepository<Book, Long> {
}
```

Cần có các query method sau:

- Tìm sách theo tên chứa từ khóa.
- Tìm sách theo tác giả.
- Tìm sách theo danh mục.
- Tìm sách theo ISBN.
- Kiểm tra username đã tồn tại chưa.
- Kiểm tra email đã tồn tại chưa.

Ví dụ:

```java
Page<Book> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);
List<Book> findByCategoryId(Long categoryId);
Optional<Book> findByIsbn(String isbn);
boolean existsByUsername(String username);
boolean existsByEmail(String email);
```

Cần sử dụng thêm JPQL với `@Query` cho chức năng tìm kiếm nâng cao:

```java
@Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%'))")
Page<Book> searchBooks(@Param("keyword") String keyword, Pageable pageable);
```

---

## 6. Service

Tạo interface service và class implementation riêng.

Ví dụ:

```text
BookService.java
BookServiceImpl.java
```

Các chức năng cần có trong `BookService`:

- Lấy danh sách sách có phân trang.
- Lấy chi tiết sách theo id.
- Tạo sách mới.
- Cập nhật sách.
- Xóa sách.
- Tìm kiếm sách theo từ khóa.
- Lọc sách theo danh mục.

Không viết logic nghiệp vụ trực tiếp trong Controller. Controller chỉ nhận request và gọi Service.

---

## 7. Web Controller với Thymeleaf

Xây dựng các trang web sau:

### Trang người dùng

- `/` hoặc `/home`: Trang chủ hiển thị sách nổi bật hoặc danh sách sách.
- `/books`: Danh sách sách có phân trang, tìm kiếm, sắp xếp.
- `/books/{id}`: Chi tiết sách.
- `/categories/{id}/books`: Danh sách sách theo danh mục.

### Trang quản trị

- `/admin/books`: Quản lý danh sách sách.
- `/admin/books/create`: Form thêm sách.
- `/admin/books/edit/{id}`: Form sửa sách.
- `/admin/books/delete/{id}`: Xóa sách.
- `/admin/categories`: Quản lý danh mục.

Sử dụng `Model`, `ModelAndView` để truyền dữ liệu từ Controller sang View.

---

## 8. REST API Controller

Tạo RESTful API trả về JSON.

### Book API

Base URL:

```text
/api/books
```

Các endpoint cần có:

```text
GET    /api/books
GET    /api/books/{id}
POST   /api/books
PUT    /api/books/{id}
DELETE /api/books/{id}
GET    /api/books/search?keyword=java
GET    /api/books/category/{categoryId}
```

Yêu cầu:

- GET trả về dữ liệu JSON.
- POST dùng để thêm mới.
- PUT dùng để cập nhật.
- DELETE dùng để xóa.
- Trả về đúng HTTP status code.

Ví dụ:

- 200 OK
- 201 Created
- 204 No Content
- 400 Bad Request
- 404 Not Found
- 403 Forbidden
- 500 Internal Server Error

---

## 9. DTO và Validation

Không nên nhận trực tiếp Entity từ request API. Hãy tạo DTO riêng.

Ví dụ `BookRequest`:

```java
public class BookRequest {
    @NotBlank(message = "Tên sách không được để trống")
    @Size(min = 2, max = 255, message = "Tên sách phải từ 2 đến 255 ký tự")
    private String title;

    @NotBlank(message = "Tác giả không được để trống")
    private String author;

    @Min(value = 0, message = "Số lượng không được âm")
    private Integer quantity;

    @NotNull(message = "Danh mục không được để trống")
    private Long categoryId;
}
```

Áp dụng validation cho:

- Thêm sách.
- Cập nhật sách.
- Tạo danh mục.
- Đăng ký tài khoản.

---

## 10. Xử lý ngoại lệ tập trung

Tạo `GlobalExceptionHandler` dùng `@RestControllerAdvice` để xử lý lỗi tập trung.

Cần xử lý:

- ResourceNotFoundException
- BadRequestException
- MethodArgumentNotValidException
- AccessDeniedException
- Exception chung

Response lỗi nên có dạng:

```json
{
  "timestamp": "2026-05-15T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Không tìm thấy sách",
  "path": "/api/books/1"
}
```

---

## 11. Spring Security

Thiết lập bảo mật bằng Spring Security.

Yêu cầu:

- Mật khẩu phải được mã hóa bằng BCrypt.
- User có thể đăng nhập, đăng xuất.
- ADMIN có quyền thêm, sửa, xóa dữ liệu.
- USER chỉ có quyền xem dữ liệu.
- Các endpoint `/admin/**` chỉ cho ADMIN.
- Các endpoint POST, PUT, DELETE trong `/api/**` chỉ cho ADMIN.
- Các endpoint GET trong `/api/books/**` cho phép public hoặc USER đều xem được.

Phân quyền gợi ý:

```text
/                       permitAll
/home                   permitAll
/books/**               permitAll
/auth/**                permitAll
/admin/**               hasRole("ADMIN")
/api/books GET          permitAll
/api/books POST         hasRole("ADMIN")
/api/books PUT          hasRole("ADMIN")
/api/books DELETE       hasRole("ADMIN")
```

Tạo tài khoản mặc định khi chạy ứng dụng lần đầu:

```text
Admin:
username: admin
password: admin123
role: ROLE_ADMIN

User:
username: user
password: user123
role: ROLE_USER
```

Mật khẩu lưu trong database bắt buộc phải được mã hóa BCrypt.

---

## 12. Thymeleaf và Bootstrap

Giao diện cần rõ ràng, dễ dùng, có responsive cơ bản.

Các thành phần giao diện cần có:

- Navbar
- Footer
- Trang danh sách sách dạng card hoặc table
- Trang chi tiết sách
- Form thêm/sửa sách
- Form thêm/sửa danh mục
- Trang đăng nhập
- Trang đăng ký
- Thông báo lỗi validation
- Nút tìm kiếm
- Bộ lọc danh mục
- Phân trang

Dùng Bootstrap để làm giao diện đẹp hơn.

---

## 13. Phân trang và sắp xếp

Áp dụng `Pageable`, `Page`, `Sort` cho danh sách sách.

URL gợi ý:

```text
/books?page=0&size=10&sort=title,asc
/api/books?page=0&size=10&sort=createdAt,desc
```

Cần hiển thị:

- Trang hiện tại.
- Tổng số trang.
- Nút Previous.
- Nút Next.
- Sắp xếp theo tên sách, năm xuất bản hoặc ngày tạo.

---

## 14. Spring Profiles

Tạo file cấu hình riêng:

```text
application.properties
application-dev.properties
application-prod.properties
```

`application-dev.properties` dùng cho môi trường phát triển.

`application-prod.properties` dùng cho môi trường triển khai thật.

Ví dụ:

```properties
spring.profiles.active=dev
```

Yêu cầu:

- Dev có thể dùng database local.
- Prod dùng biến môi trường cho database URL, username, password.

---

## 15. Maven

Cấu hình `pom.xml` đầy đủ dependency:

- spring-boot-starter-web
- spring-boot-starter-thymeleaf
- spring-boot-starter-data-jpa
- spring-boot-starter-security
- spring-boot-starter-validation
- mysql-connector-j
- lombok nếu cần
- spring-boot-devtools nếu cần
- spring-boot-starter-test

Đảm bảo có thể build bằng lệnh:

```bash
mvn clean package
```

Chạy ứng dụng bằng:

```bash
mvn spring-boot:run
```

Hoặc chạy file JAR:

```bash
java -jar target/library-0.0.1-SNAPSHOT.jar
```

---

## 16. Docker

Nếu có thể, tạo `Dockerfile` để đóng gói ứng dụng.

Ví dụ yêu cầu:

```text
Dockerfile
.dockerignore
docker-compose.yml
```

Dockerfile cần build và chạy được ứng dụng Spring Boot.

`docker-compose.yml` nên có:

- service app
- service database MySQL

---

## 17. Dữ liệu mẫu

Tạo dữ liệu mẫu khi chạy ứng dụng:

- Ít nhất 3 danh mục sách.
- Ít nhất 10 sách.
- 1 tài khoản admin.
- 1 tài khoản user.

Có thể dùng `CommandLineRunner` hoặc `data.sql`.

---

## 18. Yêu cầu về AI Coding và AI First

Trong quá trình code, hãy áp dụng tư duy AI First:

- Tạo code theo từng module rõ ràng.
- Sau mỗi phần code, giải thích ngắn gọn chức năng của file đó.
- Ưu tiên sinh code sạch, dễ đọc, dễ sửa.
- Gợi ý cách test API bằng Postman.
- Gợi ý cách kiểm tra lỗi thường gặp.
- Không viết code quá rối hoặc nhồi nhét nhiều logic trong một class.
- Tự kiểm tra sự nhất quán giữa Entity, Repository, Service, Controller, DTO và View.

---

## 19. Yêu cầu chất lượng mã nguồn

Code cần đảm bảo:

- Tên package, class, method rõ ràng.
- Tuân thủ mô hình Controller - Service - Repository.
- Không viết logic nghiệp vụ trong Controller.
- Có xử lý ngoại lệ rõ ràng.
- Có validation dữ liệu đầu vào.
- Có phân quyền bảo mật.
- Có DTO cho API.
- Có mapper chuyển đổi Entity sang DTO và ngược lại.
- Không hard-code thông tin database trong môi trường production.
- Có comment vừa đủ ở những đoạn khó hiểu.

---

## 20. Tiêu chí hoàn thành

Dự án được xem là hoàn thành khi đáp ứng các yêu cầu sau:

1. Chạy được ứng dụng Spring Boot không lỗi.
2. Kết nối được database MySQL.
3. Có đầy đủ entity Book, Category, User, Role.
4. Có CRUD sách.
5. Có CRUD danh mục.
6. Có tìm kiếm sách.
7. Có phân trang và sắp xếp.
8. Có giao diện Thymeleaf + Bootstrap.
9. Có REST API chuẩn JSON.
10. Có validation request.
11. Có xử lý ngoại lệ tập trung.
12. Có đăng nhập, đăng xuất.
13. Có mã hóa mật khẩu BCrypt.
14. Có phân quyền ADMIN và USER.
15. Có Spring Profiles dev/prod.
16. Có thể build bằng Maven.
17. Có Dockerfile nếu triển khai Docker.
18. Code sạch, dễ đọc, dễ mở rộng.

---

## 21. Nhiệm vụ cụ thể cho AI Code

Hãy tạo bộ khung dự án Spring Boot hoàn chỉnh theo các yêu cầu trên.

Khi tạo code, hãy làm theo thứ tự:

1. Tạo cấu trúc thư mục chuẩn.
2. Tạo `pom.xml`.
3. Tạo file cấu hình database và profile.
4. Tạo Entity.
5. Tạo Repository.
6. Tạo DTO.
7. Tạo Mapper.
8. Tạo Service interface.
9. Tạo Service implementation.
10. Tạo Exception Handler.
11. Tạo REST API Controller.
12. Tạo Web Controller.
13. Tạo cấu hình Spring Security.
14. Tạo giao diện Thymeleaf.
15. Tạo dữ liệu mẫu.
16. Tạo Dockerfile nếu có thể.
17. Hướng dẫn chạy project.
18. Hướng dẫn test API bằng Postman.

---

## 22. Kết quả đầu ra mong muốn

Sau khi hoàn thành, hãy cung cấp:

- Danh sách file đã tạo.
- Nội dung code từng file quan trọng.
- Hướng dẫn cấu hình database.
- Hướng dẫn chạy bằng Maven.
- Hướng dẫn đăng nhập tài khoản admin/user.
- Hướng dẫn test API bằng Postman.
- Hướng dẫn build JAR.
- Hướng dẫn chạy Docker nếu có.

---

## 23. Lưu ý quan trọng

Không được chỉ tạo project đơn giản thiếu chức năng. Dự án phải thể hiện rõ kiến thức Spring Boot đã học trong syllabus, đặc biệt là:

- Dependency Injection
- IoC Container
- MVC
- Thymeleaf
- Spring Data JPA
- Query Method
- JPQL
- Paging and Sorting
- RESTful API
- Validation
- Global Exception Handling
- Spring Security
- BCrypt
- Profiles
- Maven build
- Docker deployment

Hãy ưu tiên tạo bộ khung có thể chạy được trước, sau đó mới mở rộng thêm chức năng nâng cao.
