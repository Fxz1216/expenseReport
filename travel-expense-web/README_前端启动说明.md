# 差旅报销系统前端启动说明

## 技术栈

- Vue 3
- Vite
- Element Plus
- Axios
- Vue Router

## 启动前提

1. 启动 MySQL。
2. 启动后端 Spring Boot 服务。

## 安装与启动

在 `travel-expense-web` 目录下执行：

```bash
npm install
npm run dev
```

前端访问地址：

```text
http://localhost:5173/reports
```

## 构建命令

```bash
npm run build
```

## 接口与代理

- 接口 `baseURL`：`/api/travel`
- Vite 代理后端地址：`http://localhost:8080`

## 当前前端完成功能

- 报销单列表查询
- 新建报销单
- 报销单详情查看
- 报销单编辑
- 补录行程新增、编辑、删除、复制
- 同一出行人日期重复校验
- 补助信息列表
- 补助日历查看与编辑
- 行选、列选、全选、取消全选
- 金额不能超过标准金额校验
- 费用合计联动
- 保存、提交、返回确认、提交确认、删除确认
- 单据头部固定
- 列表更多操作

## 当前需要后端配合事项

- `/api/travel/report/list` 每条数据需要返回 `version` 字段。
- `/api/travel/report/delete`、`/api/travel/report/withdraw`、`/api/travel/report/invalidate` 需要后端实际实现。
- `save` / `update` / `submit` 需要支持 `subsidyCalendarList`。
