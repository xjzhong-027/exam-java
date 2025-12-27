# 在线考试系统

## 项目简介

在线考试系统是一个前后端分离的在线考试平台，支持教师创建考试、学生参加考试、自动评分等功能。

## 技术栈

### 后端
- **框架**：Spring Boot 2.7.18
- **数据库**：MySQL 8.0
- **ORM**：Spring Data JPA
- **工具**：Lombok、Swagger (springdoc-openapi)
- **测试**：JUnit

### 前端
- **框架**：Vue 3 + TypeScript
- **构建工具**：Vite
- **路由**：Vue Router
- **状态管理**：Pinia
- **UI组件**：原生开发

## 项目结构

```
.
├── src/                    # 后端源码
│   └── main/java/com/exam/
│       ├── controller/      # 控制器层（REST接口）
│       ├── service/         # 业务逻辑层
│       ├── repository/      # 数据访问层
│       ├── entity/          # 实体类
│       ├── dto/             # 数据传输对象
│       ├── vo/              # 视图对象
│       ├── common/          # 公共类（统一响应体、异常处理等）
│       ├── config/          # 配置类（Swagger配置等）
│       └── ExamApplication.java # 启动类
└── frontend/                # 前端源码
    └── src/
        ├── api/             # API接口
        ├── components/      # 组件
        ├── views/           # 页面视图
        ├── router/          # 路由配置
        ├── stores/          # 状态管理
        └── utils/           # 工具函数
```

## 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+

## 快速开始

### 1. 数据库配置

创建数据库：
```sql
CREATE DATABASE exam_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

复制配置模板并修改数据库连接信息：
```bash
# 复制配置模板
cp src/main/resources/application.yml.template src/main/resources/application.yml
cp src/main/resources/application-dev.yml.template src/main/resources/application-dev.yml
```

修改 `src/main/resources/application.yml` 中的数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/exam_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
```

### 2. 运行后端

```bash
# 使用Maven运行
mvn spring-boot:run

# 或者打包后运行
mvn clean package
java -jar target/online-examination-system-1.0.0.jar
```

### 3. 运行前端

```bash
cd frontend
npm install
npm run dev
```

### 4. 访问应用

- **前端应用**：http://localhost:5173（Vite默认端口）
- **后端API文档**：http://localhost:8080/swagger-ui.html

## 功能模块

- [x] 用户管理（注册、登录、个人信息管理）
- [x] 考试管理（创建、编辑、发布考试）
- [x] 题目管理（创建、编辑题目，支持单选、多选、判断题）
- [x] 答题模块（学生参加考试、提交答案）
- [x] 成绩管理（自动评分、成绩查询、待批改列表）
- [x] 前后端接口对接完成

## 注意事项

⚠️ **重要**：配置文件 `application.yml` 和 `application-dev.yml` 包含敏感信息，不会上传到仓库。请根据模板文件创建自己的配置文件。

## 作者

Exam Team

## 许可证

Apache 2.0

