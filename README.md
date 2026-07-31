# AI Chatbot Application (Dự án Chatbot AI)

Đây là một dự án khung (Skeleton Project) được xây dựng bằng **Spring Boot 3.2.5**, **Java 21**, và cơ sở dữ liệu **MySQL 8.0** chạy trên Docker. Dự án được thiết lập sẵn cấu trúc cơ bản để phát triển một ứng dụng Chatbot tích hợp trí tuệ nhân tạo (AI).

---

## Công nghệ sử dụng (Tech Stack)

* **Backend Framework:** Spring Boot 3.2.5
* **Ngôn ngữ lập trình:** Java 21
* **Quản lý mã nguồn & Dependencies:** Maven
* **Cơ sở dữ liệu:** MySQL 8.0 (chạy qua Docker Compose)
* **ORM:** Spring Data JPA (Hibernate)
* **Tiện ích:** Lombok, Validation (kiểm tra tính hợp lệ của dữ liệu đầu vào)

---

## Cấu trúc dự án (Project Structure)

```text
AI_chatbot/
├── docker-compose.yml          # Cấu hình container MySQL database
├── AI_chatbot/                 # Thư mục chứa mã nguồn backend Spring Boot
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/           # Mã nguồn Java (Controller, Service, Repository, Entity,...)
│   │   │   └── resources/      # File cấu hình (application.properties), templates, static
│   │   └── test/               # Kiểm thử ứng dụng (Unit tests)
│   ├── pom.xml                 # Khai báo các thư viện phụ thuộc của Maven
│   └── mvnw/mvnw.cmd           # Maven Wrapper để chạy ứng dụng
└── README.md                   # Tài liệu hướng dẫn này
```

---

## Hướng dẫn thiết lập & Chạy dự án (Setup & Getting Started)

### 1. Yêu cầu hệ thống (Prerequisites)
Đảm bảo máy tính của bạn đã cài đặt các công cụ sau:
* **JDK 21** (Phù hợp với cấu hình Java 21 trong `pom.xml`)
* **Docker & Docker Compose**
* Một IDE hỗ trợ lập trình Java (ví dụ: IntelliJ IDEA, Eclipse, hoặc VS Code)

### 2. Khởi chạy Cơ sở dữ liệu (MySQL Database)
Dự án được tích hợp Docker Compose để khởi chạy MySQL nhanh chóng. Chạy lệnh sau tại thư mục gốc của dự án:

```bash
docker-compose up -d
```

*MySQL Container sẽ khởi tạo với các thông số cấu hình:*
* **Tên Container:** `baber_chatbot`
* **Tên Database:** `baber_AI_chatbot`
* **Cổng bên ngoài:** `3310` (ánh xạ từ cổng `3306` của MySQL container, tránh xung đột cổng mặc định của hệ thống)
* **Mật khẩu Root:** `123456`

### 3. Cấu hình ứng dụng Spring Boot
Hãy cập nhật tệp cấu hình cơ sở dữ liệu trong `AI_chatbot/src/main/resources/application.properties` để kết nối tới cơ sở dữ liệu MySQL vừa khởi tạo:

```properties
# Tên ứng dụng
spring.application.name=AI_chatbot

# Cấu hình kết nối cơ sở dữ liệu MySQL
spring.datasource.url=jdbc:mysql://localhost:3310/baber_AI_chatbot?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=123456
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Cấu hình JPA / Hibernate
spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

### 4. Khởi chạy Ứng dụng Spring Boot
Di chuyển vào thư mục ứng dụng backend:
```bash
cd AI_chatbot
```

Sau đó chạy ứng dụng bằng công cụ Maven Wrapper:
* **Trên Windows (Command Prompt hoặc PowerShell):**
  ```cmd
  mvnw.cmd spring-boot:run
  ```
* **Trên Linux/macOS:**
  ```bash
  ./mvnw spring-boot:run
  ```

Ứng dụng mặc định chạy ở cổng `8080` (Truy cập thử tại: `http://localhost:8080`).

---

## Định hướng phát triển Chatbot AI (AI Development Roadmap)

Để tích hợp tính năng chatbot AI vào dự án khung này, bạn có thể tham khảo lộ trình triển khai sau:

1. **Tích hợp Spring AI / LangChain4j**:
   Bổ sung các thư viện tương tác với mô hình ngôn ngữ lớn (như OpenAI, Google Gemini, Ollama, v.v.).
   *Ví dụ, thêm Dependency cho Google Gemini (Spring AI):*
   ```xml
   <!-- Lưu ý: Cần thêm spring-ai-bom trong mục <dependencyManagement> trước -->
   <dependency>
       <groupId>org.springframework.ai</groupId>
       <artifactId>spring-ai-vertex-ai-gemini-spring-starter</artifactId>
   </dependency>
   ```

2. **Xây dựng Cấu trúc Các Layer nghiệp vụ**:
   * **`controller`**: Tạo API RESTful để nhận câu hỏi của người dùng và trả về phản hồi từ chatbot.
   * **`service`**: Xử lý logic hội thoại, gửi prompt tới mô hình AI, định dạng lại kết quả nhận được.
   * **`repository`**: Tương tác với MySQL database bằng Spring Data JPA.
   * **`entity` / `model`**: Định nghĩa cấu trúc dữ liệu bảng như `ChatSession`, `ChatMessage` để lưu giữ lịch sử chat.

3. **Quản lý lịch sử hội thoại (Chat History / Context)**:
   Để chatbot có tính nhất quán và ghi nhớ ngữ cảnh trò chuyện, hãy lưu lịch sử hội thoại của từng người dùng vào bảng MySQL và truyền lịch sử này làm ngữ cảnh (system/user messages) trong mỗi cuộc gọi API AI tiếp theo.
