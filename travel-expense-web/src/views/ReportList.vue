<template>
  <section class="report-list-page">
    <div class="page-header">
      <h1 class="page-title">报销单列表</h1>
    </div>

    <el-form :model="queryForm" label-width="90px" class="query-form">
      <div class="query-grid">
        <div class="query-item">
          <el-form-item label="报销单号">
            <el-input v-model="queryForm.reportNo" clearable placeholder="请输入报销单号" />
          </el-form-item>
        </div>
        <div class="query-item">
          <el-form-item label="标题">
            <el-input v-model="queryForm.title" clearable placeholder="请输入标题" />
          </el-form-item>
        </div>
        <div class="query-item">
          <el-form-item label="事由">
            <el-input v-model="queryForm.travelReason" clearable placeholder="请输入事由" />
          </el-form-item>
        </div>
        <div class="query-item">
          <el-form-item label="费用归属公司">
            <el-select v-model="queryForm.companyId" clearable filterable placeholder="请选择公司">
              <el-option
                v-for="item in companyOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </div>
        <div class="query-item">
          <el-form-item label="报销部门">
            <el-select v-model="queryForm.departmentId" clearable filterable placeholder="请选择部门">
              <el-option
                v-for="item in departmentOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </div>
        <div class="query-item">
          <el-form-item label="报销人">
            <el-select v-model="queryForm.reporterId" clearable filterable placeholder="请选择报销人">
              <el-option
                v-for="item in employeeOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </div>
        <div class="query-item">
          <el-form-item label="业务类型">
            <el-tree-select
              v-model="queryForm.businessTypeId"
              :data="businessTypeOptions"
              :props="businessTypeProps"
              clearable
              check-strictly
              filterable
              placeholder="请选择业务类型"
            />
          </el-form-item>
        </div>
        <div class="query-item query-button-item">
          <el-form-item label="">
            <div class="query-actions">
              <el-button type="primary" plain @click="goCreate">新增</el-button>
              <el-button type="primary" plain @click="handleReset">清除</el-button>
              <el-button type="primary" :loading="loading" @click="handleSearch">搜索</el-button>
            </div>
          </el-form-item>
        </div>
      </div>
    </el-form>

    <div class="table-scroll">
    <el-table
      v-loading="loading"
      :data="tableData"
      border
      stripe
      class="report-table"
      :cell-class-name="getTableCellClassName"
      :header-cell-class-name="getTableHeaderCellClassName"
      :cell-style="getTableCellStyle"
      :header-cell-style="getTableHeaderCellStyle"
      empty-text="暂无报销单数据"
    >
      <el-table-column type="index" label="序号" width="62" fixed="left" :index="tableIndex" align="center" />
      <el-table-column type="selection" width="48" fixed="left" align="center" />
      <el-table-column label="操作" width="104" fixed="left" align="center">
        <template #default="{ row }">
          <div class="table-actions">
            <el-tooltip content="查看" placement="top">
              <el-button link class="action-icon-button" type="primary" @click="goDetail(row.id)">
                <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M7 3.5h7l4 4V20.5H7z" /><path d="M14 3.5v4h4M9.5 12h6M9.5 15.5h6" /></svg>
              </el-button>
            </el-tooltip>
            <el-tooltip :content="canOperateDraft(row) ? '编辑' : '当前状态不可编辑'" placement="top">
              <span>
                <el-button
                  link
                  class="action-icon-button"
                  type="primary"
                  :disabled="!canOperateDraft(row)"
                  @click="goEdit(row.id)"
                >
                  <svg viewBox="0 0 24 24" aria-hidden="true"><path d="m4.5 19.5 4.2-1 9.6-9.6-3.2-3.2-9.6 9.6z" /><path d="m13.8 7 3.2 3.2M4.5 19.5l1-4.2" /></svg>
                </el-button>
              </span>
            </el-tooltip>
            <el-tooltip content="更多操作" placement="top">
              <el-dropdown trigger="click" @command="(command) => handleMoreAction(command, row)">
                <el-button link class="action-icon-button" type="primary" aria-label="更多操作">
                  <svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="8.5" /><circle cx="9" cy="12" r=".8" class="icon-fill" /><circle cx="12" cy="12" r=".8" class="icon-fill" /><circle cx="15" cy="12" r=".8" class="icon-fill" /></svg>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item v-if="canOperateDraft(row)" command="delete">删除</el-dropdown-item>
                    <el-dropdown-item v-if="canOperateDraft(row)" command="manualPush">手工推送</el-dropdown-item>
                    <el-dropdown-item command="copy">复制</el-dropdown-item>
                    <el-dropdown-item v-if="isPending(row)" command="withdraw">撤回</el-dropdown-item>
                    <el-dropdown-item v-if="canInvalidate(row)" command="invalidate">作废</el-dropdown-item>
                    <el-dropdown-item v-if="isReadOnlyTerminal(row)" command="view">查看</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </el-tooltip>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="报销单号" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          <el-button link type="primary" class="table-link" @click="goDetail(row.id)">{{ row.reportNo }}</el-button>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="单据状态" min-width="80">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reporterDisplay" label="报销人" min-width="100" show-overflow-tooltip />
      <el-table-column prop="departmentDisplay" label="报销部门" min-width="140" show-overflow-tooltip />
      <el-table-column prop="companyName" label="费用归属公司" min-width="120" show-overflow-tooltip />
      <el-table-column
        prop="businessTypeName"
        label="业务类型"
        min-width="100"
        align="left"
        header-align="left"
        class-name="business-type-column business-type-left-cell"
        label-class-name="business-type-column-header business-type-left-header"
      >
        <template #default="{ row }">
         <div class="business-type-text">
           {{ String(row.businessTypeName || '-').trim() }}
         </div>
        </template>
      </el-table-column>
      <el-table-column label="报销标题" min-width="120" show-overflow-tooltip>
        <template #default="{ row }">
          <el-button link type="primary" class="table-link" @click="goDetail(row.id)">{{ row.title }}</el-button>
        </template>
      </el-table-column>
      <el-table-column prop="travelReason" label="报销事由" min-width="120" show-overflow-tooltip />
      <el-table-column prop="totalSubsidyAmount" label="补助金额" min-width="80" align="right" header-align="right">
        <template #default="{ row }">
          {{ formatAmount(row.totalSubsidyAmount) }}
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="100" show-overflow-tooltip align="right" header-align="right">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
    </el-table>
    </div>

    <div class="pagination-bar">
      <el-pagination
        v-model:current-page="queryForm.pageNum"
        v-model:page-size="queryForm.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchReportList"
        @current-change="fetchReportList"
      />
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBusinessTypeTree, getCompanyList, getDepartmentList, getEmployeeList } from '../api/baseApi'
import * as reportApi from '../api/reportApi'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const companyOptions = ref([])
const departmentOptions = ref([])
const employeeOptions = ref([])
const businessTypeOptions = ref([])

const businessTypeProps = {
  value: 'id',
  label: 'name',
  children: 'children'
}

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  reportNo: '',
  title: '',
  companyId: null,
  departmentId: null,
  reporterId: null,
  businessTypeId: null,
  travelReason: ''
})

onMounted(async () => {
  await fetchBaseData()
  await fetchReportList()
})

async function fetchBaseData() {
  try {
    const [companies, departments, employees, businessTypes] = await Promise.all([
      getCompanyList(),
      getDepartmentList(),
      getEmployeeList(),
      getBusinessTypeTree()
    ])
    companyOptions.value = normalizeBaseList(companies, 'companyName')
    departmentOptions.value = normalizeBaseList(departments, 'departmentName')
    employeeOptions.value = normalizeBaseList(employees, 'employeeName')
    businessTypeOptions.value = normalizeBaseTree(businessTypes, 'typeName')
  } catch (error) {
    ElMessage.error('基础数据加载失败')
  }
}

async function fetchReportList() {
  loading.value = true
  try {
    const params = buildQueryParams()
    const result = await reportApi.list(params)
    tableData.value = normalizeReportRows(result?.list || [])
    total.value = Number(result?.total || 0)
  } catch (error) {
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function buildQueryParams() {
  const params = {
    pageNum: queryForm.pageNum,
    pageSize: queryForm.pageSize
  }
  ;['reportNo', 'title', 'travelReason'].forEach((key) => {
    if (queryForm[key]) params[key] = queryForm[key]
  })
  ;['companyId', 'departmentId', 'reporterId', 'businessTypeId'].forEach((key) => {
    if (queryForm[key] !== null && queryForm[key] !== undefined && queryForm[key] !== '') {
      params[key] = queryForm[key]
    }
  })
  return params
}

function handleSearch() {
  queryForm.pageNum = 1
  fetchReportList()
}

function handleReset() {
  queryForm.pageNum = 1
  queryForm.pageSize = 10
  queryForm.reportNo = ''
  queryForm.title = ''
  queryForm.companyId = null
  queryForm.departmentId = null
  queryForm.reporterId = null
  queryForm.businessTypeId = null
  queryForm.travelReason = ''
  fetchReportList()
}

function goCreate() {
  router.push('/reports/new')
}

function goDetail(id) {
  router.push(`/reports/detail/${id}`)
}

function goEdit(id) {
  router.push(`/reports/detail/${id}?mode=edit`)
}

function goCopy(row) {
  router.push({
    path: '/reports/new',
    query: {
      copyId: row.id
    }
  })
}

function tableIndex(index) {
  return (queryForm.pageNum - 1) * queryForm.pageSize + index + 1
}

function getTableCellClassName({ column }) {
  if (column.property === 'businessTypeName') {
    return 'business-type-left-cell'
  }
  return ''
}

function getTableHeaderCellClassName({ column }) {
  if (column.property === 'businessTypeName') {
    return 'business-type-left-header'
  }
  return ''
}

function getTableCellStyle({ column }) {
  if (column.property === 'businessTypeName') {
    return {
      textAlign: 'left',
      paddingLeft: '0px'
    }
  }
  return {}
}

function getTableHeaderCellStyle({ column }) {
  if (column.property === 'businessTypeName') {
    return {
      textAlign: 'left',
      paddingLeft: '0px'
    }
  }
  return {}
}

async function getReportDetailForAction(row) {
  try {
    const result = await reportApi.detail(row.id)
    return result?.data?.data ?? result?.data ?? result
  } catch (error) {
    ElMessage.error('获取单据详情失败')
    return null
  }
}

function resolveVersion(row, detail) {
  const version = hasValue(row.version) ? row.version : detail?.version
  if (!hasValue(version)) {
    ElMessage.warning('当前单据缺少版本号，无法执行该操作')
    return null
  }
  return version
}

function hasValue(value) {
  return value !== null && value !== undefined && value !== ''
}

async function handleSubmit(row, actionText = '提交') {
  try {
    loading.value = true
    const detail = await getReportDetailForAction(row)
    if (!detail) return
    const version = resolveVersion(row, detail)
    if (version === null) return
    const subsidyTripMap = {}
    ;(detail.subsidyList || []).forEach((s) => {
      if (s.id != null && s.tripId != null) {
        subsidyTripMap[s.id] = s.tripId
      }
    })
    const subsidyCalendarList = (detail.subsidyCalendarList || []).map((row) => ({
      ...row,
      tripId: subsidyTripMap[row.subsidyId] ?? row.tripId
    }))
    if (!Array.isArray(subsidyCalendarList) || subsidyCalendarList.length === 0) {
      ElMessage.warning('补助日历数据不能为空')
      return
    }
    if (subsidyCalendarList.some((row) => row.tripId == null || row.tripId === '')) {
      ElMessage.warning('补助日历缺少行程标识，请刷新页面后重试')
      return
    }
    loading.value = false
    await ElMessageBox.confirm(`确认${actionText}报销单 ${row.reportNo} 吗？`, `${actionText}确认`, {
      confirmButtonText: actionText,
      cancelButtonText: '取消',
      type: 'warning'
    })
    loading.value = true
    await reportApi.submit({
      id: row.id,
      version,
      subsidyCalendarList
    })
    ElMessage.success(`${actionText}成功`)
    await fetchReportList()
  } catch (error) {
    if (error !== 'cancel') {
      // request.js has already shown backend errors.
    }
  } finally {
    loading.value = false
  }
}

async function handleDelete(row) {
  await handleVersionedAction(row, {
    text: '删除',
    message: `确认删除报销单 ${row.reportNo} 吗？删除后不可恢复。`,
    api: reportApi.deleteById
  })
}

async function handleWithdraw(row) {
  await handleVersionedAction(row, {
    text: '撤回',
    message: `确认撤回报销单 ${row.reportNo} 吗？`,
    api: reportApi.withdraw
  })
}

async function handleInvalidate(row) {
  await handleVersionedAction(row, {
    text: '作废',
    message: `确认作废报销单 ${row.reportNo} 吗？作废后不可恢复。`,
    api: reportApi.invalidate
  })
}

async function handleMoreAction(command, row) {
  if (command === 'view') {
    goDetail(row.id)
    return
  }
  if (command === 'manualPush') {
    await handleSubmit(row, '手工推送')
    return
  }
  if (command === 'copy') {
    goCopy(row)
    return
  }
  const actionMap = {
    withdraw: handleWithdraw,
    invalidate: handleInvalidate,
    delete: handleDelete
  }
  const action = actionMap[command]
  if (action) await action(row)
}

async function handleVersionedAction(row, action) {
  try {
    await ElMessageBox.confirm(action.message, `${action.text}确认`, {
      confirmButtonText: action.text,
      cancelButtonText: '取消',
      type: 'warning'
    })
    loading.value = true
    const detail = hasValue(row.version) ? null : await getReportDetailForAction(row)
    if (!hasValue(row.version) && !detail) return
    const version = resolveVersion(row, detail)
    if (version === null) return
    await action.api({
      id: row.id,
      version
    })
    ElMessage.success(`${action.text}成功`)
    await fetchReportList()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      // request.js has already shown backend errors.
    }
  } finally {
    loading.value = false
  }
}

function canOperateDraft(row) {
  return Number(row.status) === 1
}

function isPending(row) {
  return Number(row.status) === 2
}

function canInvalidate(row) {
  return Number(row.status) === 3
}

function isReadOnlyTerminal(row) {
  return Number(row.status) === 4 || Number(row.status) === 5
}

function normalizeBaseList(list, fallbackNameField) {
  return (list || []).map((item) => ({
    ...item,
    id: item.id,
    name: item.name ?? item[fallbackNameField] ?? '',
    code: item.code ?? ''
  }))
}

function normalizeBaseTree(list, fallbackNameField) {
  return normalizeBaseList(list, fallbackNameField).map((item) => ({
    ...item,
    children: normalizeBaseTree(item.children || [], fallbackNameField)
  }))
}

function normalizeReportRows(rows) {
  return rows.map((row) => {
    const department = findById(departmentOptions.value, row.departmentId)
    const employee = findById(employeeOptions.value, row.reporterId)
    const departmentName = displayName(row.departmentName, departmentOptions, row.departmentId)
    const reporterName = displayName(row.reporterName, employeeOptions, row.reporterId)
    return {
      ...row,
      companyName: displayName(row.companyName, companyOptions, row.companyId),
      departmentName,
      departmentDisplay: displayDepartment(departmentName, row.departmentNo ?? row.departmentCode ?? row.deptCode ?? row.deptNo ?? department?.code),
      reporterName,
      reporterDisplay: displayReporter(reporterName, row.reporterNo ?? row.reporterCode ?? row.employeeCode ?? row.employeeNo ?? row.reimburserNo ?? employee?.code),
      businessTypeName: displayTreeName(row.businessTypeName, businessTypeOptions, row.businessTypeId)
    }
  })
}

function displayName(value, optionsRef, id) {
  if (value && String(value) !== String(id)) return value
  return findById(optionsRef.value, id)?.name || value || ''
}

function displayTreeName(value, optionsRef, id) {
  const name = (value && String(value) !== String(id))
    ? value
    : findTreeById(optionsRef.value, id)?.name || value || ''
  const parts = String(name).split(' > ')
  return parts[parts.length - 1] || name
}

function displayReporter(name, code) {
  if (!code || String(name).includes(String(code))) return name
  return `${name}[${code}]`
}

function displayDepartment(name, code) {
  if (!code || String(name).includes(String(code))) return name
  return `[${code}]${name}`
}

function findById(list, id) {
  return (list || []).find((item) => String(item.id) === String(id))
}

function findTreeById(list, id) {
  for (const item of list || []) {
    if (String(item.id) === String(id)) return item
    const child = findTreeById(item.children || [], id)
    if (child) return child
  }
  return null
}

function statusText(status) {
  const map = {
    1: '未提交',
    2: '审批中',
    3: '审批通过',
    4: '已完成',
    5: '已作废'
  }
  return map[status] || '未知'
}

function statusTagType(status) {
  const map = {
    1: 'info',
    2: 'warning',
    3: 'success',
    4: 'success',
    5: 'danger'
  }
  return map[status] || 'info'
}

function formatAmount(value) {
  return Number(value || 0).toFixed(2)
}

function formatDate(value) {
  return value ? String(value).slice(0, 10) : '-'
}
</script>

<style scoped>
.query-form {
  padding: 15px 18px 3px;
  margin: 0 0 14px;
  overflow-x: auto;
  background: #fff;
  border: 1px solid #dcdfe6;
}

.query-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 0 20px;
}

@media (max-width: 1440px) {
  .query-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1024px) {
  .query-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .query-grid {
    grid-template-columns: 1fr;
  }
}

.query-item :deep(.el-form-item) {
  margin-bottom: 12px;
}

.query-item :deep(.el-form-item__label) {
  white-space: nowrap;
  font-size: 13px;
}

.query-item :deep(.el-input),
.query-item :deep(.el-select),
.query-item :deep(.el-tree-select) {
  width: 100%;
}

.query-button-item :deep(.el-form-item__content) {
  margin-left: 0 !important;
  justify-content: flex-end;
}

.query-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  white-space: nowrap;
}

.report-list-page {
  width: 100%;
  min-width: 0;
  box-sizing: border-box;
  padding-bottom: 56px;
}

.report-list-page .page-header {
  padding: 0 12px;
  margin: 0 0 14px;
}

.table-scroll {
  overflow-x: auto;
}

.report-table {
  width: 100%;
  font-size: 13px;
}

.report-table :deep(.el-table__header-wrapper th.el-table__cell) {
  height: 38px;
  background: #f2f3f5;
  color: #303133;
}

.report-table :deep(.el-table__row .el-table__cell) {
  padding: 5px 0;
}

.table-actions {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  white-space: nowrap;
}

.action-icon-button {
  width: 28px;
  height: 28px;
  padding: 4px;
}

.action-icon-button svg {
  width: 18px;
  height: 18px;
  fill: none;
  stroke: currentcolor;
  stroke-width: 1.7;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.action-icon-button .icon-fill {
  fill: currentcolor;
  stroke: none;
}

.table-actions :deep(.is-disabled) {
  color: #c0c4cc;
}

.table-link {
  justify-content: flex-start;
  font-size: 13px;
}

.pagination-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  justify-content: flex-end;
  padding: 10px 24px;
  background: #fff;
  border-top: 1px solid #e5e7eb;
}

:deep(.business-type-left-cell),
:deep(.business-type-column) {
  text-align: left !important;
}

:deep(.business-type-left-cell .cell),
:deep(.business-type-column .cell) {
  display: block !important;
  width: 100% !important;
  text-align: left !important;
  justify-content: flex-start !important;
  padding-left: 12px !important;
  margin-left: 0 !important;
}

:deep(.business-type-column-header),
:deep(.business-type-left-header) {
  text-align: left !important;
}

:deep(.business-type-column-header .cell),
:deep(.business-type-left-header .cell) {
  display: block !important;
  width: 100% !important;
  text-align: left !important;
  justify-content: flex-start !important;
  padding-left: 0 !important;
  margin-left: 0 !important;
}

:deep(.business-type-text) {
  display: block !important;
  width: 100% !important;
  text-align: left !important;
  margin-left: 0 !important;
  padding-left: 0 !important;
}
</style>
