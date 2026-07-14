# 前端代码审查报告 — 补充发现

## P0 — 严重问题（运行时错误）

### 1. ReportDetail 提交时 subsidyCalendar 的 tripId 过期

**文件**: `ReportDetail.vue`，`handleSubmit()` 方法

**问题**: `handleSubmit` 先调用 `saveReport(true)` → `reportApi.update()`。后端 `updateReport` 会**删除旧的行程/补助/日历并重新插入**，生成全新的 DB ID。但随后直接调用 `buildSubsidyCalendarPayload()`，该方法依赖 `subsidyCalendarList.value`（保存前的旧数据），tripId 已过期。

**结果**: 后端 `submitReport` 使用过期的 tripId 查询 `tripCityTypeMap`，返回 null，报错 "行程城市类型信息缺失"。

**修复思路**: 与 ReportForm 的 tripId=0 修复模式一致：
1. `saveReport` 后重新调用 `reportApi.detail(id)` 获取最新详情
2. 从 `detail.subsidyList` 建立 `subsidyId → tripId` 映射
3. 用映射后的 tripId 构建提交参数

### 2. ReportList "手工推送" 发送的日历数据缺少 tripId

**文件**: `ReportList.vue`，`handleSubmit()` 方法

**问题**: 手工推送时，`detail.subsidyCalendarList` 来自 `ExpenseReportDetailVO`。查看 `SubsidyCalendarDetailVO`，该 VO **没有 `tripId` 字段**（只有 `subsidyId`）。因此发送的 JSON 中每个日历项缺少 `tripId`。

**代码**:
```javascript
await reportApi.submit({
  id: row.id,
  version,
  subsidyCalendarList  // 每个元素缺少 tripId
})
```

**后端对照**: `ExpenseReportSubmitDTO.subsidyCalendarList` 的元素类型是 `SubsidyCalendarSaveDTO`，必须有 `tripId` 字段。`tripId` 为 null 时，`tripCityTypeMap.get(null)` 返回 null，同样报错。

**修复思路**: 从 `detail.subsidyList` 建立 `subsidyId → tripId` 映射，给每个日历行补上 `tripId`。

---

## P1 — 重要问题

### 3. ReportForm 中 `tripForm.transportType` 是无效死代码

**文件**: `ReportForm.vue`

**问题**: 
- `tripForm` reactive 对象定义了 `transportType: ''`（第 390 行）
- `openTripDialog()`、`copyTrip()`、`loadCopyReport()` 都赋值了 `transportType`
- 但模板中行程弹窗 **没有 transportType 的 form-item**
- 后端 `TripSaveDTO` **没有此字段**

这是上一次修复 ReportDetail 时遗漏在 ReportForm 的对应清理。该值会随 save payload 发送但不被后端使用。

### 4. ReportDetail 删除行程时缺少 `tripId` 参数

**文件**: `ReportDetail.vue`，`handleDeleteTrip()` 方法

**问题**:
```javascript
await tripApi.delete({
  id: row.id,
  version: row.version,
  reportId: detail.id
  // 缺少 tripId
})
```

后端 `TripDeleteDTO` 同时有 `id` 和 `tripId` 两个字段。虽然注释说它们是 "等价" 的，但应同时发送 `tripId` 确保兼容性。

---

## 汇总表

| 优先级 | 文件 | 问题 | 影响 |
|--------|------|------|------|
| P0 | ReportDetail.vue | 提交时日历 tripId 过期 | 提交报错 "行程城市类型信息缺失" |
| P0 | ReportList.vue | 手工推送缺少日历 tripId | 手工推送报错 |
| P1 | ReportForm.vue | tripForm.transportType 死代码 | 发送无用字段 |
| P1 | ReportDetail.vue | handleDeleteTrip 缺少 tripId | 可能有兼容性问题 |
