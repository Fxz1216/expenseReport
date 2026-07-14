# 差旅报销单系统

## 项目简介

差旅报销单系统是一个基于 Spring Boot 的 Web 应用，用于企业员工的差旅费用报销管理。

## 技术栈

- **框架**: Spring Boot 3.2.12
- **语言**: Java 17
- **数据库**: MySQL
- **ORM**: MyBatis-Plus 3.5.11
- **工具**: Lombok

## 项目结构

`
├── src/
│   ├── main/
│   │   ├── java/          # Java 源代码
│   │   └── resources/     # 配置文件
│   └── test/              # 测试代码
├── travel-expense-web/    # 前端项目
├── 文档资料/               # 项目文档
└── pom.xml                # Maven 配置
`

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 启动步骤

1. 克隆项目
   git clone <repository-url>
   cd sy

2. 配置数据库
   - 创建 MySQL 数据库
   - 修改 application.yml 中的数据库连接信息

3. 编译项目
   mvn clean install

4. 启动应用
   mvn spring-boot:run

## 开发规范

- 使用 Lombok 简化实体类代码
- 数据库访问层使用 MyBatis-Plus
- 接口设计遵循 RESTful 规范

## 项目文档

- API接口文档.docx
- 设计文档: design.docx, 详细设计.docx
- 概要设计: 差旅报销单概要设计.docx
- 表结构定义.docx
- 开发自测报告.docx
