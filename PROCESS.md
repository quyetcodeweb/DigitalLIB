# PROCESS.md - He thong quan ly thu vien so

## 1. Gioi thieu du an

Du an "He thong quan ly thu vien so" la ung dung web giup quan ly sach, danh muc sach va tai khoan nguoi dung trong thu vien. Nguoi dung co the xem danh sach sach, xem chi tiet, tim kiem theo ten sach, tac gia, ISBN, loc theo danh muc, phan trang va sap xep. Quan tri vien co them cac chuc nang them, sua, xoa sach va danh muc.

Nguoi dung chinh:
- Khach/USER: xem sach, tim kiem, loc sach.
- ADMIN: quan ly sach, danh muc va he thong.
- Lap trinh vien: co the tich hop du lieu qua RESTful API.

Ly do can he thong thu vien so:
- Tim kiem sach nhanh hon so voi ghi chep thu cong.
- Du lieu tap trung, de cap nhat, de mo rong.
- Co giao dien web va API JSON de phuc vu nhieu loai client.

## 2. Cong nghe su dung

- Java 21: ngon ngu lap trinh chay tren JVM, phu hop xay dung ung dung backend lon va on dinh. Yeu cau toi thieu cua de bai la Java 17, project dang dung Java 21.
- Spring Boot: framework giup khoi tao va chay ung dung Spring nhanh, co auto configuration va embedded server.
- Maven: cong cu quan ly dependency, compile, test va build file JAR.
- Spring Web: tao controller web, REST API va xu ly HTTP request.
- Spring Data JPA: lam viec voi database qua repository, giam viec viet SQL lap lai.
- Hibernate: implementation cua JPA, map entity Java voi bang database.
- MySQL: he quan tri co so du lieu quan he dung de luu users, roles, books, categories.
- Thymeleaf: template engine render HTML tu du lieu trong Model.
- Bootstrap: CSS framework giup giao dien gon, responsive va de dung.
- Spring Security: xu ly dang nhap, dang xuat, authentication va authorization.
- BCrypt: thuat toan bam mat khau mot chieu, co salt, khong luu plain text password.
- Bean Validation: validate input bang cac annotation nhu `@NotBlank`, `@Size`, `@Min`, `@Email`.
- RESTful API: API theo resource va HTTP method, tra JSON de Postman/mobile/frontend goi duoc.
- Liquibase: quan ly schema va seed data database bang changelog.
- Docker: dong goi ung dung thanh container de deploy de hon.

## 3. Cau truc thu muc

Package chinh: `app.com.thuvienso`.

- `config`: cau hinh Spring Security, web config, du lieu mau.
- `controller.web`: controller tra ve trang Thymeleaf.
- `controller.api`: REST controller tra JSON.
- `service`: interface business logic.
- `service.impl`: cai dat business logic.
- `repository`: lop truy cap database, ke thua `JpaRepository`.
- `entity`: cac class map voi bang database.
- `dto.request`: object nhan du lieu input tu form/API.
- `dto.response`: object tra du lieu output cho API/view.
- `mapper`: chuyen doi entity sang DTO va nguoc lai.
- `exception`: exception rieng va global handler.
- `templates`: giao dien Thymeleaf.
- `static/css`, `static/js`, `static/images`: tai nguyen tinh.
- `db/changelog`: file Liquibase tao bang va seed data.

## 4. Luong hoat dong cua he thong

Luong tong quat:

`Browser -> Controller -> Service -> Repository -> Database -> Service -> Controller -> View`

Luong hien thi danh sach sach:
1. Browser goi `GET /books`.
2. `BookWebController` nhan request, tao `Pageable`.
3. `BookService` lay du lieu sach.
4. `BookRepository` query database.
5. Controller dua `books`, `categories` vao Model.
6. Thymeleaf render `templates/books/list.html`.

Luong tim kiem sach:
1. User nhap keyword.
2. Browser goi `/books?search=java`.
3. Service goi JPQL search theo title, author, ISBN, description.
4. Ket qua duoc phan trang va hien thi.

Luong them sach:
1. ADMIN vao `/admin/books/create`.
2. Submit form bang POST.
3. Controller validate `BookRequest`.
4. Service kiem tra ISBN trung, category ton tai.
5. Repository luu `Book`.
6. Redirect ve `/admin/books`.

Luong dang nhap:
1. User mo `/login`.
2. Submit username/password ve `/login`.
3. Spring Security goi `UserDetailsService`.
4. Password duoc so khop bang BCrypt.
5. Thanh cong thi redirect `/`, that bai ve `/login?error`.

Luong phan quyen ADMIN/USER:
- `/admin/**`: chi role `ADMIN`.
- API `POST`, `PUT`, `DELETE`: chi `ADMIN`.
- API `GET`: role `USER` hoac `ADMIN`.
- Web `/`, `/books/**`, `/login`, `/register`: public.

Luong goi REST API:
1. Postman goi endpoint `/api/books`.
2. Security kiem tra quyen.
3. REST controller nhan JSON/request params.
4. Service xu ly.
5. Response tra JSON va HTTP status dung.

## 5. Entity va quan he database

`User`:
- `id`, `fullName`, `username`, `email`, `password`, `enabled`, `createdAt`, `updatedAt`.
- Quan he many-to-many voi `Role` qua bang `user_roles`.

`Role`:
- `id`, `name`.
- Gia tri mau: `ROLE_ADMIN`, `ROLE_USER`.

`Category`:
- `id`, `name`, `description`, `createdAt`, `updatedAt`.
- Co nhieu `Book`.

`Book`:
- `id`, `title`, `author`, `isbn`, `publisher`, `publishedYear`, `quantity`, `description`, `imageUrl`, `createdAt`, `updatedAt`.
- Thuoc mot `Category`.

Quan he:
- OneToMany: mot `Category` co nhieu `Book`.
- ManyToOne: mot `Book` thuoc mot `Category`.
- Book thuoc Category de loc sach theo chu de va quan ly kho sach ro rang.

## 6. Repository

`JpaRepository` cung cap san CRUD: `findAll`, `findById`, `save`, `deleteById`.

Query Method la cach Spring Data JPA tu sinh query tu ten method, vi du:
- `findByTitleContainingIgnoreCase`
- `findByAuthorContainingIgnoreCase`
- `findByCategoryId`
- `findByUsername`
- `findByEmail`

JPQL la ngon ngu query theo entity Java, khong query truc tiep theo ten bang. Project dung JPQL de search tong hop title, author, ISBN, description.

`Pageable` dung de phan trang: page, size.

`Sort` dung de sap xep theo title, publishedYear, quantity, id...

## 7. Service Layer

Khong viet logic truc tiep trong Controller vi Controller chi nen nhan request va tra response. Business logic nam o Service de de test, de tai su dung va tach trach nhiem.

Interface va Impl:
- Interface mo ta contract, vi du `BookService`.
- Impl chua logic cu the, vi du `BookServiceImpl`.

Dependency Injection la co che Spring tiem dependency vao class qua constructor. IoC la nguyen ly dao nguoc quyen khoi tao object cho Spring container.

## 8. Controller Layer

Web Controller dung `@Controller`, tra ve ten template Thymeleaf.

REST Controller dung `@RestController`, tra ve JSON truc tiep.

Annotation chinh:
- `@GetMapping`: xu ly HTTP GET.
- `@PostMapping`: tao moi/submit form.
- `@PutMapping`: cap nhat resource qua API.
- `@DeleteMapping`: xoa resource qua API.
- `Model`: dua du lieu tu controller sang view.
- `ModelAndView`: gom model va view trong mot object, project hien uu tien `Model`.

Controller hien co:
- `HomeController`
- `BookWebController`
- `AuthController`
- `AdminBookWebController`
- `AdminCategoryWebController`
- `AdminDashboardController`
- `BookApiController`
- `CategoryApiController`

## 9. Thymeleaf

Thymeleaf render HTML bang cach thay expression trong template bang du lieu tu Model.

Cu phap hay dung:
- `th:text`: hien thi text.
- `th:each`: lap qua danh sach.
- `th:if`: hien thi co dieu kien.
- `th:href`: tao URL dung context path.
- `th:object`, `th:field`: form binding voi DTO.
- `#fields.hasErrors`: hien validation error.

Vi du form them sach bind voi `BookRequest`, neu validation loi thi quay lai form va hien thong bao.

## 10. Validation

Can validate de tranh du lieu rong, sai dinh dang, so am hoac category khong hop le.

Annotation:
- `@NotNull`: khong duoc null.
- `@NotBlank`: chuoi khong rong.
- `@Size`: gioi han do dai.
- `@Min`: gia tri toi thieu.
- `@Email`: email dung dinh dang.
- `@Valid`: kich hoat validate object input.
- `BindingResult`: nhan danh sach loi khi validate form Thymeleaf.

DTO hien co:
- `BookRequest`
- `CategoryRequest`
- `RegisterRequest`

## 11. Exception Handling

Xu ly loi tap trung giup API tra response nhat quan, controller gon hon.

Class:
- `ResourceNotFoundException`: loi 404 khi khong tim thay sach/danh muc.
- `BadRequestException`: loi 400 khi input sai nghiep vu, vi du ISBN trung.
- `GlobalExceptionHandler`: bat exception va tra JSON.
- `ErrorResponse`: gom `timestamp`, `status`, `error`, `message`, `path`.

Mau loi API:

```json
{
  "timestamp": "2026-05-18T14:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Book not found",
  "path": "/api/books/99"
}
```

## 12. Security

Authentication la xac thuc nguoi dung la ai.

Authorization la kiem tra nguoi dung co quyen lam gi.

Role:
- `ROLE_ADMIN`: quan ly sach, danh muc, goi API ghi.
- `ROLE_USER`: xem va tim kiem sach.

BCrypt bam mat khau mot chieu. Khi dang nhap, he thong dung `passwordEncoder.matches(rawPassword, encodedPassword)` de so khop.

`SecurityFilterChain` cau hinh:
- Public: `/`, `/books/**`, `/categories/**`, `/login`, `/register`, `/css/**`, `/js/**`, `/images/**`.
- Admin: `/admin/**`.
- API GET: `USER` hoac `ADMIN`.
- API POST/PUT/DELETE: `ADMIN`.
- Form login: `/login`.
- Logout: `/logout`.
- HTTP Basic: bat de test API bang Postman.

Endpoint admin can bao ve vi day la noi thay doi du lieu quan trong cua thu vien.

## 13. RESTful API

REST API la cach thiet ke endpoint theo resource. JSON la format trao doi du lieu nhe, de doc, de parse.

HTTP method:
- GET: lay du lieu.
- POST: tao moi.
- PUT: cap nhat.
- DELETE: xoa.

HTTP status:
- 200 OK: thanh cong.
- 201 Created: tao moi thanh cong.
- 204 No Content: xoa thanh cong.
- 400 Bad Request: input sai.
- 403 Forbidden: khong co quyen.
- 404 Not Found: khong tim thay.
- 500 Internal Server Error: loi server.

Test bang Postman:
- API GET dung Basic Auth `user / 123456` hoac `admin / 123456`.
- API ghi dung Basic Auth `admin / 123456`.
- Chon Body raw JSON voi POST/PUT.

## 14. Spring Profiles

Profile la cau hinh rieng cho moi moi truong.

- `dev`: chay local, show SQL, log chi tiet.
- `prod`: dung bien moi truong, tat show SQL, log gon hon.

Chay dev:

```bash
mvn spring-boot:run
```

Chay prod:

```bash
java -Dspring.profiles.active=prod -jar target/thuvienso-0.0.1-SNAPSHOT.jar
```

Bien moi truong prod:

```bash
DB_URL=jdbc:mysql://server:3306/thuvienso_db
DB_USERNAME=prod_user
DB_PASSWORD=secure_password
```

## 15. Build va Run

Tao database MySQL:

```sql
CREATE DATABASE thuvienso_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Chay project:

```bash
cd thuvienso
mvn spring-boot:run
```

Build JAR:

```bash
mvn clean package
```

Chay JAR:

```bash
java -jar target/thuvienso-0.0.1-SNAPSHOT.jar
```

Chay Docker:

```bash
docker build -t thuvienso .
docker compose up -d
```

URL kiem tra:
- `http://localhost:8080`
- `http://localhost:8080/books`
- `http://localhost:8080/login`
- `http://localhost:8080/admin`

## 16. Tai khoan mau

Du lieu mau duoc tao boi Liquibase va duoc `DataInitializer` dam bao lai bang BCrypt khi app start.

- Admin: `admin / 123456`
- User: `user / 123456`

Mat khau luu trong database la BCrypt hash, khong luu plain text.

## 17. API Documentation

Base URL: `http://localhost:8080/api`

### Book API

| Method | URL | Role | Mo ta |
|---|---|---|---|
| GET | `/api/books?page=0&size=10&sortBy=title&direction=ASC` | USER, ADMIN | Lay danh sach sach |
| GET | `/api/books/{id}` | USER, ADMIN | Lay chi tiet sach |
| GET | `/api/books/search?keyword=java` | USER, ADMIN | Tim sach theo title, author, ISBN |
| GET | `/api/books/category/{categoryId}` | USER, ADMIN | Loc sach theo danh muc |
| POST | `/api/books` | ADMIN | Tao sach |
| PUT | `/api/books/{id}` | ADMIN | Cap nhat sach |
| DELETE | `/api/books/{id}` | ADMIN | Xoa sach |

Request body tao/cap nhat sach:

```json
{
  "title": "Spring Boot Can Ban",
  "author": "Nguyen Van A",
  "isbn": "9781234567890",
  "publisher": "NXB Tre",
  "publishedYear": 2026,
  "quantity": 10,
  "description": "Sach hoc Spring Boot",
  "imageUrl": "https://via.placeholder.com/300x400",
  "categoryId": 1
}
```

Response mau:

```json
{
  "id": 1,
  "title": "Spring Boot Can Ban",
  "author": "Nguyen Van A",
  "isbn": "9781234567890",
  "publisher": "NXB Tre",
  "publishedYear": 2026,
  "quantity": 10,
  "description": "Sach hoc Spring Boot",
  "imageUrl": "https://via.placeholder.com/300x400",
  "categoryId": 1,
  "categoryName": "Lap trinh"
}
```

### Category API

| Method | URL | Role | Mo ta |
|---|---|---|---|
| GET | `/api/categories` | USER, ADMIN | Lay danh sach danh muc |
| GET | `/api/categories/{id}` | USER, ADMIN | Lay chi tiet danh muc |
| POST | `/api/categories` | ADMIN | Tao danh muc |
| PUT | `/api/categories/{id}` | ADMIN | Cap nhat danh muc |
| DELETE | `/api/categories/{id}` | ADMIN | Xoa danh muc |

Request body danh muc:

```json
{
  "name": "Lap trinh",
  "description": "Sach ve lap trinh va cong nghe phan mem"
}
```

## 18. AI Coding / AI First

AI Coding la viec dung cong cu AI de ho tro lap trinh: tao code mau, giai thich loi, viet test, refactor va viet tai lieu.

AI First la tu duy thiet ke quy trinh phat trien co AI ho tro ngay tu dau, nhung van can con nguoi review va hieu code.

Du an nay ap dung AI de:
- Phan tich yeu cau cuoi khoa.
- Tao skeleton Spring Boot theo layer.
- Viet DTO, service, controller, repository.
- Ra soat security va validation.
- Viet `PROCESS.md`.
- Debug build va refactor endpoint.

Luu y cho nguoi hoc:
- Khong copy code AI mot cach mu quang.
- Phai doc lai entity, service, controller de hieu luong chay.
- Phai test bang browser, Postman va Maven.
- Khi AI de xuat code, can so sanh voi yeu cau va convention cua project.

## 19. Tong ket kien thuc Spring Boot da ap dung

Project da ap dung:
- IoC va Dependency Injection.
- MVC voi Controller, Service, Repository.
- Spring Data JPA va Hibernate.
- Entity relationship: ManyToOne, OneToMany, ManyToMany.
- DTO cho input/output.
- Service Layer de tach business logic.
- Thymeleaf va Bootstrap cho giao dien.
- Bean Validation va BindingResult.
- Exception Handling tap trung.
- Spring Security, BCrypt, role ADMIN/USER.
- REST API JSON.
- Pagination va Sort.
- Spring Profiles dev/prod.
- Maven build JAR.
- Liquibase migration va seed data.
- Dockerfile va docker-compose.

## Checklist hien tai

- Web public: `/`, `/books`, `/books/{id}`.
- Auth: `/login`, `/register`, `/access-denied`.
- Admin: `/admin`, `/admin/books`, `/admin/categories`.
- API: `/api/books`, `/api/categories`.
- Tai khoan mau: `admin / 123456`, `user / 123456`.
- Build muc tieu: `mvn clean package`.
- Run muc tieu: `mvn spring-boot:run`.
