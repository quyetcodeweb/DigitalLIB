# Liquibase Database Migration Guide

## Giới thiệu

Dự án này sử dụng **Liquibase** để quản lý các thay đổi cơ sở dữ liệu (database migrations). Liquibase giúp:

- Quản lý phiên bản schema của database
- Tự động áp dụng các thay đổi khi ứng dụng khởi động
- Theo dõi các migration đã thực hiện
- Hỗ trợ rollback nếu cần

## Cấu trúc Changelog

```
src/main/resources/db/changelog/
├── db.changelog-master.yml          # Master file chính
├── 001-init-schema.yml              # Tạo bảng và index
└── 002-seed-data.yml                # Chèn dữ liệu mẫu
```

### db.changelog-master.yml

File này là điểm vào chính của Liquibase, nó bao gồm các changeset từ các file khác.

### 001-init-schema.yml

Chứa các thay đổi để tạo schema ban đầu:

- Tạo bảng: `roles`, `users`, `user_roles`, `categories`, `books`
- Tạo foreign keys
- Tạo indexes

### 002-seed-data.yml

Chèn dữ liệu mẫu vào database:

- 2 roles (ROLE_ADMIN, ROLE_USER)
- 2 users (admin, user)
- 3 categories
- 3 sample books

## Cách sử dụng

### 1. Chạy ứng dụng lần đầu

```bash
mvn spring-boot:run
```

Liquibase sẽ:

- Tạo bảng `DATABASECHANGELOG` để theo dõi các migration
- Thực hiện tất cả các changeset trong `db.changelog-master.yml`
- Tự động tạo schema và chèn dữ liệu

### 2. Thêm migration mới

#### Bước 1: Tạo file changeset mới

Ví dụ: `003-add-new-column.yml`

```yaml
databaseChangeLog:
  changesets:
    - id: 015-add-rating-to-books
      author: admin
      comment: Add rating column to books table
      changes:
        - addColumn:
            tableName: books
            columns:
              - column:
                  name: rating
                  type: DECIMAL(3,2)
                  defaultValue: 0
```

#### Bước 2: Include file vào master changelog

```yaml
databaseChangeLog:
  logicalFilePath: db/changelog/db.changelog-master.yml

  changesets:
    - include:
        file: db/changelog/001-init-schema.yml
    - include:
        file: db/changelog/002-seed-data.yml
    - include:
        file: db/changelog/003-add-new-column.yml # Thêm dòng này
```

#### Bước 3: Chạy ứng dụng

```bash
mvn spring-boot:run
```

Liquibase sẽ tự động phát hiện và thực hiện changeset mới.

## Liquibase Commands

### Xem status migration

```bash
mvn liquibase:status
```

### Xem danh sách thay đổi sẽ được áp dụng

```bash
mvn liquibase:changelogSyncToTag -Dliquibase.tag=v1.0
```

### Rollback (quay lại changeset trước)

```bash
mvn liquibase:rollback -Dliquibase.rollbackCount=1
```

### Rollback toàn bộ

```bash
mvn liquibase:dropAll
```

## Các loại Changeset phổ biến

### 1. Tạo bảng

```yaml
- createTable:
    tableName: my_table
    columns:
      - column:
          name: id
          type: BIGINT
          autoIncrement: true
          constraints:
            primaryKey: true
```

### 2. Thêm cột

```yaml
- addColumn:
    tableName: books
    columns:
      - column:
          name: rating
          type: DECIMAL(3,2)
```

### 3. Xóa cột

```yaml
- dropColumn:
    tableName: books
    columnName: old_column
```

### 4. Thay đổi cột

```yaml
- modifyDataType:
    tableName: books
    columnName: description
    newDataType: LONGTEXT
```

### 5. Chèn dữ liệu

```yaml
- insert:
    tableName: roles
    columns:
      - column:
          name: name
          value: NEW_ROLE
```

### 6. Cập nhật dữ liệu

```yaml
- update:
    tableName: books
    columns:
      - column:
          name: quantity
          value: 10
    where: isbn = '978-1-234567-00-1'
```

### 7. Tạo index

```yaml
- createIndex:
    tableName: books
    indexName: idx_books_title
    columns:
      - column:
          name: title
```

### 8. Thêm Foreign Key

```yaml
- addForeignKeyConstraint:
    baseTableName: books
    baseColumnNames: category_id
    referencedTableName: categories
    referencedColumnNames: id
    constraintName: fk_books_category_id
```

### 9. Thực thi SQL custom

```yaml
- sql:
    sql: INSERT INTO roles (name) VALUES ('CUSTOM_ROLE')
    splitStatements: false
```

## Cấu hình Liquibase

### application.properties

```properties
spring.liquibase.enabled=true
spring.liquibase.change-log=classpath:db/changelog/db.changelog-master.yml
```

### application-dev.properties

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.liquibase.enabled=true
logging.level.liquibase=INFO
```

### application-prod.properties

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.liquibase.enabled=true
logging.level.liquibase=WARN
```

## Best Practices

1. **Mỗi changeset một thay đổi**: Mỗi changeset nên chỉ thực hiện một thay đổi logic

2. **ID duy nhất**: Mỗi changeset phải có ID duy nhất trong file

3. **Comment rõ ràng**: Thêm comment để giải thích mục đích của changeset

4. **Author**: Ghi rõ tác giả thực hiện thay đổi

5. **Rollback contexts**: Xử lý rollback một cách an toàn

```yaml
- id: 020-some-change
  author: admin
  comment: Add new column to books
  rollback:
    - dropColumn:
        tableName: books
        columnName: new_column
  changes:
    - addColumn:
        tableName: books
        columns:
          - column:
              name: new_column
              type: VARCHAR(50)
```

6. **Không edit changeset đã chạy**: Không chỉnh sửa changeset đã được thực hiện

7. **Test migrations**: Test migration trên database dev trước khi deploy

## Troubleshooting

### Lỗi: "Migration already applied"

Nếu bạn vô tình xóa dòng include từ master file, Liquibase sẽ báo lỗi. Giải pháp:

- Thêm lại dòng include
- Hoặc kiểm tra bảng `DATABASECHANGELOG` và xóa record

### Lỗi: "Checksum mismatch"

Nếu bạn chỉnh sửa changeset đã chạy:

1. Không nên làm điều này!
2. Nếu cần, tạo changeset mới để fix
3. Hoặc rollback và chạy lại

### Lỗi: Foreign Key Constraint

Khi xóa bảng, phải xóa các bảng con trước:

```yaml
- dropTable:
    tableName: books
- dropTable:
    tableName: categories
```

## Tài liệu tham khảo

- [Liquibase Official Documentation](https://docs.liquibase.com/)
- [Spring Boot Liquibase Integration](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto-execute-liquibase-database-migrations-on-startup)
