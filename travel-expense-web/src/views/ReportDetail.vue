<template>
  <section v-loading="pageLoading" class="document-page">
    <header class="document-header">
      <h1 class="document-title">差旅费用报销单</h1>
      <span class="document-date">提单日期 {{ documentDate(detail.createTime) }}</span>
    </header>

    <el-form ref="formRef" :model="form" :rules="rules" :disabled="!canEdit" label-width="104px" class="report-form">
      <el-collapse v-model="activeSections" class="section-collapse">
      <el-collapse-item name="basic">
        <template #title><span class="section-title">基础信息</span></template>
        <el-row :gutter="20" class="basic-grid">
          <el-col :span="24">
            <el-form-item label="报销标题" prop="title">
              <el-input v-model="form.title" maxlength="500" show-word-limit placeholder="请输入报销标题" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="报销人" prop="reporterId">
              <el-select v-model="form.reporterId" filterable placeholder="请选择报销人">
                <el-option v-for="item in employees" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="报销部门" prop="departmentId">
              <el-select v-model="form.departmentId" filterable placeholder="请选择部门">
                <el-option v-for="item in departments" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="费用归属公司" prop="companyId" class="company-form-item">
              <el-select v-model="form.companyId" filterable placeholder="请选择公司">
                <el-option v-for="item in companies" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="业务类型" prop="businessTypeId">
              <el-tree-select
                v-model="form.businessTypeId"
                :data="businessTypes"
                :props="businessTypeProps"
                check-strictly
                filterable
                placeholder="请选择业务类型"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="出差事由" prop="travelReason">
              <el-input v-model="form.travelReason" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="请输入出差事由" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-collapse-item>

      <el-collapse-item name="trips">
        <template #title>
          <div class="section-header">
            <span class="section-title">补录行程</span>
            <el-button v-if="canEdit" type="primary" size="small" @click.stop="openTripDialog()">补录行程</el-button>
          </div>
        </template>
        <el-table :data="trips" border stripe empty-text="暂无行程">
          <el-table-column type="index" label="序号" width="62" align="center" />
          <el-table-column label="出行人员" min-width="160">
            <template #default="{ row }">{{ travelerDisplay(row) }}</template>
          </el-table-column>
          <el-table-column label="出差日期" min-width="190">
            <template #default="{ row }">{{ tripDateRange(row) }}</template>
          </el-table-column>
          <el-table-column label="行程" min-width="170">
            <template #default="{ row }">{{ tripRoute(row) }}</template>
          </el-table-column>
          <el-table-column prop="tripDescription" label="行程说明" min-width="220" show-overflow-tooltip />
          <el-table-column label="操作" width="132" align="center">
            <template #default="{ $index }">
              <div v-if="canEdit" class="row-actions">
                <el-tooltip content="删除" placement="top"><el-button link type="danger" class="icon-action" @click="removeTrip($index)"><span>×</span></el-button></el-tooltip>
                <el-tooltip content="编辑" placement="top"><el-button link type="primary" class="icon-action" @click="openTripDialog($index)"><span>✎</span></el-button></el-tooltip>
                <el-tooltip content="复制" placement="top"><el-button link type="primary" class="icon-action" @click="copyTrip($index)"><span>⧉</span></el-button></el-tooltip>
              </div>
              <span v-else class="muted">只读</span>
            </template>
          </el-table-column>
        </el-table>
      </el-collapse-item>

      <el-collapse-item name="subsidies">
        <template #title>
          <div class="section-header subsidy-section-header">
            <div class="subsidy-header-left">
              <span class="section-title subsidy-title">补助信息</span>
              <span class="subsidy-header-summary subsidy-header-amount">{{ money(totals.totalSubsidyAmount) }}</span>
              <span v-if="subsidyTravelerSummary" class="subsidy-header-summary subsidy-header-traveler">（{{ subsidyTravelerSummary }}）</span>
            </div>
            <el-tooltip :content="subsidyTip" placement="top" :offset="6" popper-class="subsidy-tip-popper">
              <div class="subsidy-warning">
                <span class="subsidy-warning-icon">!</span>
                <span class="subsidy-warning-text">{{ subsidyTip }}</span>
              </div>
            </el-tooltip>
          </div>
        </template>
        <el-table :data="subsidyList" border stripe empty-text="暂无补助信息">
          <el-table-column type="index" label="序号" width="62" align="center" />
          <el-table-column prop="travelerName" label="出行人" min-width="120" />
          <el-table-column label="出差日期" min-width="190">
            <template #default="{ row }">{{ row.departureDate }} 至 {{ row.arrivalDate }}</template>
          </el-table-column>
          <el-table-column prop="subsidyDays" label="补助天数" width="90" />
          <el-table-column prop="tripRoute" label="行程" min-width="150" />
          <el-table-column prop="subsidyCity" label="补助城市" width="110" />
          <el-table-column label="申请金额" width="110" align="right">
            <template #default="{ row }">{{ money(row.applyAmount) }}</template>
          </el-table-column>
          <el-table-column label="补助金额" width="110" align="right">
            <template #default="{ row }">{{ money(row.subsidyAmount) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="72" align="center">
            <template #default="{ row }">
              <el-tooltip :content="canEdit ? '编辑补助日历' : '查看补助日历'" placement="top"><el-button link type="primary" class="icon-action" @click="openSubsidyCalendar(row)"><span>✎</span></el-button></el-tooltip>
            </template>
          </el-table-column>
        </el-table>
      </el-collapse-item>

      <el-collapse-item name="totals">
        <template #title>
          <div class="section-header total-header">
            <span class="section-title">费用合计</span>
            <span class="grand-total">差旅费总金额：<strong>{{ money(totals.totalSubsidyAmount) }}</strong></span>
          </div>
        </template>
        <div class="total-strip">
          <div class="total-item">
            <span>补助总金额</span><strong>{{ money(totals.totalSubsidyAmount) }}</strong>
          </div>
          <div class="total-item">
            <span>餐费补助</span><strong>{{ money(totals.mealSubsidyAmount) }}</strong>
          </div>
          <div class="total-item">
            <span>交通补助</span><strong>{{ money(totals.transportSubsidyAmount) }}</strong>
          </div>
          <div class="total-item">
            <span>通讯补助</span><strong>{{ money(totals.communicationSubsidyAmount) }}</strong>
          </div>
        </div>
      </el-collapse-item>

      <el-collapse-item name="remark">
        <template #title>
          <div class="section-header">
            <span class="section-title">备注信息</span>
            <el-button v-if="canEdit" link type="danger" :disabled="!form.remark" @click.stop="clearRemark">删除备注</el-button>
          </div>
        </template>
        <el-form-item label="备注内容">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="4"
            maxlength="1000"
            show-word-limit
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-collapse-item>
      </el-collapse>

    </el-form>

    <div class="footer-actions">
      <el-button @click="goBack">关闭</el-button>
      <el-button v-if="canEdit" type="primary" :loading="saving" @click="handleSave">保存</el-button>
      <el-button v-if="canEdit" type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
    </div>

    <el-dialog v-model="tripDialogVisible" title="补录行程" width="800px" class="trip-dialog">
      <el-alert
        class="trip-tip"
        type="warning"
        :closable="false"
        title="仅可补录未从申请单带入或未产生费用的行程信息"
        description="跨天跨城行程填写说明：出发城市-到达城市：武汉-北京；出发日期-到达日期：1号-5号；1号~5号补助按北京匹配；"
        show-icon
      />
      <el-form ref="tripFormRef" :model="tripForm" :rules="tripRules" label-width="120px" class="trip-form">
        <el-form-item label="出行人" prop="travelerId">
          <el-select v-model="tripForm.travelerId" filterable placeholder="请选择出行人">
            <el-option v-for="item in employees" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="出发城市" prop="departureCityId">
          <el-select v-model="tripForm.departureCityId" filterable placeholder="请选择出发城市">
            <el-option v-for="item in cities" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="到达城市" prop="arrivalCityId">
          <el-select v-model="tripForm.arrivalCityId" filterable placeholder="请选择到达城市">
            <el-option v-for="item in cities" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="出发到达日期" prop="departureDate">
          <el-date-picker
            v-model="tripDateRangeValue"
            type="daterange"
            value-format="YYYY-MM-DD"
            range-separator="至"
            start-placeholder="出发日期"
            end-placeholder="到达日期"
            :disabled-date="disabledFutureDate"
            unlink-panels
            @change="syncTripDateRange"
          />
        </el-form-item>
        <el-form-item label="行程说明" prop="tripDescription">
          <el-input v-model="tripForm.tripDescription" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="tripDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmTrip">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="calendarDialogVisible" title="补助日历" width="96vw" class="subsidy-calendar-dialog">
      <div class="subsidy-calendar-layout">
        <aside class="subsidy-calendar-sidebar">
          <div class="sidebar-field">
            <span>出差类型</span>
            <strong class="sidebar-highlight">{{ calendarSummary.businessType }}</strong>
          </div>
          <div class="calendar-timeline">
            <div class="timeline-node">
              <span>开始日期</span>
              <strong>{{ calendarSummary.startDate }}</strong>
            </div>
            <div class="timeline-route">{{ calendarSummary.route }} <b>{{ calendarSummary.days }}天</b></div>
            <div class="timeline-node end">
              <span>结束日期</span>
              <strong>{{ calendarSummary.endDate }}</strong>
            </div>
          </div>
          <div class="calendar-amounts">
            <div><span>补助金额</span><strong class="calendar-summary-amount">CNY {{ money(calendarActualTotal) }}</strong></div>
            <div><span>标准总额</span><strong class="calendar-summary-amount">CNY {{ money(calendarStandardTotal) }}</strong></div>
            <div><span>补助总额</span><strong class="calendar-summary-amount">CNY {{ money(calendarActualTotal) }}</strong></div>
          </div>
        </aside>
        <main class="subsidy-calendar-main">
          <div class="calendar-panel-header">
            <h2>出差补助</h2>
            <el-checkbox v-if="canEdit" :model-value="isAllCalendarSelected" @change="toggleAllCalendar">全选</el-checkbox>
          </div>
          <el-table :data="calendarDialogRows" border class="calendar-table" max-height="500" empty-text="暂无补助日历">
            <el-table-column label="出差日期" min-width="132">
              <template #default="{ row }">
                <div class="calendar-date-cell">
                  <div class="calendar-date-main">{{ row.calendarDate }}</div>
                  <div class="calendar-date-sub">
                    <span>星期{{ weekText(row.weekDay) }}</span>
                    <el-checkbox
                      v-if="canEdit"
                      class="calendar-row-checkbox"
                      :model-value="isCalendarRowSelected(row)"
                      @change="(value) => toggleCalendarRow(row, value)"
                    />
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="subsidyCity" label="补助城市" min-width="108" />
            <el-table-column min-width="200">
          <template #header>
            <div class="calendar-column-header">
              <span>餐费补助</span>
              <el-checkbox v-if="canEdit" :model-value="isColumnSelected('meal')" @change="(value) => toggleCalendarColumn('meal', value)" />
            </div>
          </template>
          <template #default="{ row }">
            <div class="calendar-benefit">
              <span class="calendar-standard">CNY {{ money(row.mealStandard) }} / 天</span>
              <div class="calendar-editor">
                <el-checkbox v-if="canEdit" v-model="row.mealSelected" @change="(value) => toggleCalendarItem(row, 'meal', value)" />
                <el-input-number v-if="canEdit" v-model="row.mealAmount" :min="0.01" :precision="2" :controls="false" :disabled="!row.mealSelected" @change="() => validateCalendarAmount(row, 'meal')" />
                <span v-else>{{ money(row.mealAmount) }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column min-width="200">
          <template #header>
            <div class="calendar-column-header">
              <span>交通补助</span>
              <el-checkbox v-if="canEdit" :model-value="isColumnSelected('transport')" @change="(value) => toggleCalendarColumn('transport', value)" />
            </div>
          </template>
          <template #default="{ row }">
            <div class="calendar-benefit">
              <span class="calendar-standard">CNY {{ money(row.transportStandard) }} / 天</span>
              <div class="calendar-editor">
                <el-checkbox v-if="canEdit" v-model="row.transportSelected" @change="(value) => toggleCalendarItem(row, 'transport', value)" />
                <el-input-number v-if="canEdit" v-model="row.transportAmount" :min="0.01" :precision="2" :controls="false" :disabled="!row.transportSelected" @change="() => validateCalendarAmount(row, 'transport')" />
                <span v-else>{{ money(row.transportAmount) }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column min-width="200">
          <template #header>
            <div class="calendar-column-header">
              <span>通讯补助</span>
              <el-checkbox v-if="canEdit" :model-value="isColumnSelected('communication')" @change="(value) => toggleCalendarColumn('communication', value)" />
            </div>
          </template>
          <template #default="{ row }">
            <div class="calendar-benefit">
              <span class="calendar-standard">CNY {{ money(row.communicationStandard) }} / 天</span>
              <div class="calendar-editor">
                <el-checkbox v-if="canEdit" v-model="row.communicationSelected" @change="(value) => toggleCalendarItem(row, 'communication', value)" />
                <el-input-number v-if="canEdit" v-model="row.communicationAmount" :min="0.01" :precision="2" :controls="false" :disabled="!row.communicationSelected" @change="() => validateCalendarAmount(row, 'communication')" />
                <span v-else>{{ money(row.communicationAmount) }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
          </el-table>
        </main>
      </div>
      <template #footer>
        <el-button @click="calendarDialogVisible = false">{{ canEdit ? '取消' : '关闭' }}</el-button>
        <el-button v-if="canEdit" type="primary" @click="confirmSubsidyCalendar">确认</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBusinessTypeTree, getCityList, getCompanyList, getDepartmentList, getEmployeeList } from '../api/baseApi'
import * as reportApi from '../api/reportApi'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const tripFormRef = ref()
const pageLoading = ref(false)
const saving = ref(false)
const submitting = ref(false)
const tripDialogVisible = ref(false)
const tripDateRangeValue = ref([])
const editingTripIndex = ref(-1)
const editingTripSource = ref(null)
const calendarDialogVisible = ref(false)
const calendarDialogRows = ref([])
const calendarDialogTripKey = ref('')
const calendarDialogTrip = ref(null)
const calendarEdits = ref({})
let tripKeySeed = 0
let temporaryTripIdSeed = 0
const activeSections = ref(['basic', 'trips', 'subsidies', 'totals', 'remark'])
const subsidyTip = '1、请根据实际出差日期选择补助 2、出差期间当日有用餐安排的请自行核减当日餐补 3、出差期间当日有用车的，请自行核减当日交补'

const companies = ref([])
const departments = ref([])
const employees = ref([])
const cities = ref([])
const businessTypes = ref([])
const trips = ref([])
const savedSnapshot = ref('')

const detail = reactive({
  id: null,
  reportNo: '',
  status: null,
  version: null,
  createTime: ''
})

const form = reactive({
  title: '',
  companyId: null,
  departmentId: null,
  reporterId: null,
  businessTypeId: null,
  travelReason: '',
  remark: ''
})

const tripForm = reactive({
  travelerId: null,
  departureCityId: null,
  arrivalCityId: null,
  departureDate: '',
  arrivalDate: '',
  tripDescription: ''
})

const businessTypeProps = {
  value: 'id',
  label: 'name',
  children: 'children'
}

const canEdit = computed(() => {
  return route.query.mode === 'edit' && Number(detail.status) === 1
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { max: 500, message: '标题最多500字', trigger: 'blur' }
  ],
  companyId: [{ required: true, message: '请选择公司', trigger: 'change' }],
  departmentId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  reporterId: [{ required: true, message: '请选择报销人', trigger: 'change' }],
  businessTypeId: [{ required: true, message: '请选择业务类型', trigger: 'change' }],
  travelReason: [
    { required: true, message: '请输入出差事由', trigger: 'blur' },
    { max: 500, message: '出差事由最多500字', trigger: 'blur' }
  ]
}

const tripRules = {
  travelerId: [{ required: true, message: '请选择出行人', trigger: 'change' }],
  departureCityId: [{ required: true, message: '请选择出发城市', trigger: 'change' }],
  arrivalCityId: [{ required: true, message: '请选择到达城市', trigger: 'change' }],
  departureDate: [{ required: true, message: '请选择出发到达日期', trigger: 'change' }],
  arrivalDate: [{ required: true, message: '请选择出发到达日期', trigger: 'change' }],
  tripDescription: [
    { required: true, message: '请输入行程说明', trigger: 'blur' },
    { max: 500, message: '行程说明最多500字', trigger: 'blur' }
  ]
}

onMounted(async () => {
  await loadBaseData()
  await loadDetail()
})

watch(
  () => route.params.id,
  async () => {
    await loadDetail()
  }
)

const subsidyList = computed(() => trips.value.map((trip, index) => buildSubsidy(trip, index)))

const subsidyCalendarList = computed(() => {
  const rows = []
  trips.value.forEach((trip, index) => {
    rows.push(...calendarRowsForTrip(trip, index))
  })
  return rows
})

const totals = computed(() => {
  const result = {
    mealSubsidyAmount: 0,
    transportSubsidyAmount: 0,
    communicationSubsidyAmount: 0,
    totalSubsidyAmount: 0
  }
  subsidyList.value.forEach((item) => {
    result.mealSubsidyAmount += item.mealAmount
    result.transportSubsidyAmount += item.transportAmount
    result.communicationSubsidyAmount += item.communicationAmount
    result.totalSubsidyAmount += item.subsidyAmount
  })
  return result
})

const subsidyTravelerSummary = computed(() => {
  const first = subsidyList.value[0]
  if (!first?.travelerName) return ''
  return `${first.travelerName}:${Number(first.subsidyDays || 0)}天`
})

const hasUnsavedChanges = computed(() => buildSnapshot() !== savedSnapshot.value)
const calendarStandardTotal = computed(() => sumCalendarAmounts(calendarDialogRows.value, 'Standard', true))
const calendarActualTotal = computed(() => sumCalendarAmounts(calendarDialogRows.value, 'Amount', true))
const isAllCalendarSelected = computed(() => calendarDialogRows.value.length > 0 &&
  ['meal', 'transport', 'communication'].every((type) => isColumnSelected(type)))
const calendarSummary = computed(() => {
  const trip = calendarDialogTrip.value
  return {
    businessType: findTreeById(businessTypes.value, form.businessTypeId)?.name || '-',
    startDate: trip?.departureDate || '-',
    endDate: trip?.arrivalDate || '-',
    route: trip ? tripRoute(trip) : '-',
    days: trip ? countDays(trip.departureDate, trip.arrivalDate) : 0
  }
})

async function loadBaseData() {
  try {
    const [companyData, departmentData, employeeData, cityData, businessTypeData] = await Promise.all([
      getCompanyList(),
      getDepartmentList(),
      getEmployeeList(),
      getCityList(),
      getBusinessTypeTree()
    ])
    companies.value = normalizeBaseList(companyData, 'companyName')
    departments.value = normalizeBaseList(departmentData, 'departmentName')
    employees.value = normalizeBaseList(employeeData, 'employeeName')
    cities.value = normalizeBaseList(cityData, 'cityName')
    businessTypes.value = normalizeBaseTree(businessTypeData, 'typeName')
  } catch (error) {
    ElMessage.error('基础数据加载失败')
  }
}

async function loadDetail() {
  const id = route.params.id
  if (!id) return
  pageLoading.value = true
  try {
    const result = await reportApi.detail(id)
    const data = result?.data?.data ?? result?.data ?? result
    Object.assign(form, {
      title: data.title || '',
      companyId: data.companyId ?? null,
      departmentId: data.departmentId ?? null,
      reporterId: data.reporterId ?? null,
      businessTypeId: data.businessTypeId ?? null,
      travelReason: data.travelReason || '',
      remark: data.remark || ''
    })
    Object.assign(detail, {
      id: data.id,
      reportNo: data.reportNo || '',
      status: data.status,
      version: data.version,
      createTime: data.createTime || ''
    })
    ensureSelectedOptions(data)
    calendarEdits.value = {}
    const dbTrips = data.trips || []
    trips.value = dbTrips.map((sourceTrip) => {
      const trip = {
        travelerId: getTripTravelerId(sourceTrip),
        departureCityId: sourceTrip.departureCityId ?? sourceTrip.departure_city_id ?? null,
        arrivalCityId: sourceTrip.arrivalCityId ?? sourceTrip.arrival_city_id ?? null,
        departureDate: getTripDepartureDate(sourceTrip),
        arrivalDate: getTripArrivalDate(sourceTrip),
        tripDescription: sourceTrip.tripDescription ?? sourceTrip.trip_description ?? '',
        tripId: getTripId(sourceTrip),
        _clientKey: createTripKey()
      }
      return trip
    })
    const calendars = data.subsidyCalendarList || []
    trips.value.forEach((trip) => {
      const tripRows = calendars.filter((row) => {
        const rowTripId = row.tripId ?? row.trip_id
        return rowTripId != null && String(rowTripId) === String(trip.tripId)
      })
      if (tripRows.length > 0) {
        calendarEdits.value[trip._clientKey] = tripRows.map((row) => ({
          tripId: trip.tripId,
          tripKey: trip._clientKey,
          calendarDate: row.calendarDate,
          weekDay: row.weekDay,
          subsidyCity: row.subsidyCity ?? '',
          mealSelected: row.mealSelected ?? Number(row.mealAmount || 0) > 0,
          mealStandard: row.mealStandard ?? 80,
          mealAmount: row.mealAmount ?? 80,
          transportSelected: row.transportSelected ?? Number(row.transportAmount || 0) > 0,
          transportStandard: row.transportStandard ?? 40,
          transportAmount: row.transportAmount ?? 40,
          communicationSelected: row.communicationSelected ?? Number(row.communicationAmount || 0) > 0,
          communicationStandard: row.communicationStandard ?? 40,
          communicationAmount: row.communicationAmount ?? 40
        }))
      }
    })
    markSavedState()
  } catch (error) {
    ElMessage.error('单据数据加载失败')
  } finally {
    pageLoading.value = false
  }
}

function ensureSelectedOptions(data) {
  ensureOption(companies.value, data.companyId, data.companyName)
  ensureOption(departments.value, data.departmentId, data.departmentName)
  ensureOption(employees.value, data.reporterId, data.reporterName)
  ensureTreeOption(businessTypes.value, data.businessTypeId, data.businessTypeName)
}

function openTripDialog(index = -1) {
  editingTripIndex.value = index
  const source = index >= 0 ? trips.value[index] : {}
  editingTripSource.value = index >= 0 ? source : null
  Object.assign(tripForm, {
    travelerId: getTripTravelerId(source) ?? form.reporterId ?? null,
    departureCityId: source.departureCityId ?? null,
    arrivalCityId: source.arrivalCityId ?? null,
    departureDate: getTripDepartureDate(source) ?? '',
    arrivalDate: getTripArrivalDate(source) ?? '',
    tripDescription: source.tripDescription ?? ''
  })
  tripDateRangeValue.value = tripForm.departureDate && tripForm.arrivalDate
    ? [tripForm.departureDate, tripForm.arrivalDate]
    : []
  tripDialogVisible.value = true
}

function copyTrip(index) {
  const source = trips.value[index]
  if (!source) return
  editingTripIndex.value = -1
  editingTripSource.value = null
  Object.assign(tripForm, {
    travelerId: getTripTravelerId(source) ?? null,
    departureCityId: source.departureCityId ?? null,
    arrivalCityId: source.arrivalCityId ?? null,
    departureDate: getTripDepartureDate(source) ?? '',
    arrivalDate: getTripArrivalDate(source) ?? '',
    tripDescription: source.tripDescription ?? ''
  })
  tripDateRangeValue.value = tripForm.departureDate && tripForm.arrivalDate
    ? [tripForm.departureDate, tripForm.arrivalDate]
    : []
  tripDialogVisible.value = true
}

function syncTripDateRange(value) {
  const [departureDate = '', arrivalDate = ''] = value || []
  tripForm.departureDate = departureDate
  tripForm.arrivalDate = arrivalDate
  tripFormRef.value?.clearValidate(['departureDate', 'arrivalDate'])
}

async function confirmTrip() {
  await tripFormRef.value.validate()
  if (tripForm.departureCityId === tripForm.arrivalCityId) {
    ElMessage.error('出发城市和到达城市不能相同')
    return
  }
  const today = toDateString(new Date())
  if (tripForm.departureDate > today) {
    ElMessage.error('出发日期不能晚于当前日期')
    return
  }
  if (tripForm.arrivalDate > today) {
    ElMessage.error('到达日期不能晚于当前日期')
    return
  }
  if (new Date(tripForm.departureDate) > new Date(tripForm.arrivalDate)) {
    ElMessage.error('到达日期不能早于出发日期')
    return
  }
  if (hasTripDateOverlap(tripForm, editingTripSource.value)) {
    ElMessage.error('同一出行人行程日期不能重复')
    return
  }
  const item = {
    ...tripForm,
    tripId: editingTripIndex.value >= 0
      ? getTripId(trips.value[editingTripIndex.value]) ?? createTemporaryTripId()
      : createTemporaryTripId()
  }
  if (editingTripIndex.value >= 0) {
    item._clientKey = trips.value[editingTripIndex.value]._clientKey || createTripKey()
    delete calendarEdits.value[item._clientKey]
    trips.value.splice(editingTripIndex.value, 1, item)
  } else {
    item._clientKey = createTripKey()
    trips.value.push(item)
  }
  tripDialogVisible.value = false
}

function hasTripDateOverlap(candidate, excludedTrip = null) {
  const candidateStart = toTimestamp(getTripDepartureDate(candidate))
  const candidateEnd = toTimestamp(getTripArrivalDate(candidate))
  if (candidateStart == null || candidateEnd == null) return false
  return trips.value.some((trip) => {
    const excludedSelf = trip === excludedTrip
    const sameTraveler = isSameTraveler(trip, candidate)
    const existingStart = toTimestamp(getTripDepartureDate(trip))
    const existingEnd = toTimestamp(getTripArrivalDate(trip))
    const dateOverlaps = existingStart != null && existingEnd != null &&
      existingStart <= candidateEnd && candidateStart <= existingEnd
    return !excludedSelf && sameTraveler && dateOverlaps
  })
}

function getTripTravelerId(trip) {
  const traveler = trip?.traveler
  const directId = trip?.travelerId ?? trip?.traveler_id
  if (directId !== null && directId !== undefined && directId !== '') return directId
  if (traveler && typeof traveler === 'object') {
    return traveler.id ?? traveler.travelerId ?? traveler.traveler_id ?? null
  }
  return findById(employees.value, traveler) ? traveler : null
}

function getTripId(trip) {
  return trip?.tripId ?? trip?.id ?? trip?.trip_id ?? null
}

function isSameTraveler(existing, candidate) {
  const existingId = getTripTravelerId(existing)
  const candidateId = getTripTravelerId(candidate)
  if (existingId != null && existingId !== '' && candidateId != null && candidateId !== '') {
    return String(existingId) === String(candidateId)
  }
  const existingName = getTripTravelerName(existing)
  const candidateName = getTripTravelerName(candidate)
  return Boolean(existingName && candidateName && existingName === candidateName)
}

function getTripTravelerName(trip) {
  const id = getTripTravelerId(trip)
  const travelerText = typeof trip?.traveler === 'string' && !id ? trip.traveler : ''
  return trip?.travelerName || trip?.traveler_name || trip?.traveler?.name || travelerText || nameOf(employees.value, id)
}

function getTripDepartureDate(trip) {
  return trip?.departureDate ?? trip?.departure_date ?? ''
}

function getTripArrivalDate(trip) {
  return trip?.arrivalDate ?? trip?.arrival_date ?? ''
}

function toTimestamp(value) {
  if (!value) return null
  const time = new Date(value).getTime()
  return Number.isNaN(time) ? null : time
}

async function removeTrip(index) {
  try {
    await ElMessageBox.confirm('确认删除该行程吗？删除后对应的补助信息将同步更新。', '删除确认', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    delete calendarEdits.value[trips.value[index]?._clientKey]
    trips.value.splice(index, 1)
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') throw error
  }
}

function buildSubsidy(trip, index) {
  const arrivalCity = findById(cities.value, trip.arrivalCityId)
  const departureCity = findById(cities.value, trip.departureCityId)
  const tripId = ensureTripId(trip)
  const calendarRows = calendarRowsForTrip(trip, index)
  const days = calendarRows.length
  const meal = sumCalendarType(calendarRows, 'meal')
  const transport = sumCalendarType(calendarRows, 'transport')
  const communication = sumCalendarType(calendarRows, 'communication')
  const applyAmount = sumCalendarAmounts(calendarRows, 'Standard', true)
  const total = meal + transport + communication
  return {
    tripIndex: index,
    tripId,
    travelerName: subsidyTravelerName(trip),
    departureDate: trip.departureDate,
    arrivalDate: trip.arrivalDate,
    subsidyDays: days,
    tripRoute: `${departureCity?.name || ''} - ${arrivalCity?.name || ''}`,
    subsidyCity: arrivalCity?.name || '',
    cityType: arrivalCity?.cityType ?? arrivalCity?.csfllx,
    applyAmount,
    subsidyAmount: total,
    mealAmount: meal,
    transportAmount: transport,
    communicationAmount: communication
  }
}

function buildCalendars(trip, index) {
  const arrivalCity = findById(cities.value, trip.arrivalCityId)
  const meal = mealStandard(arrivalCity?.cityType ?? arrivalCity?.csfllx)
  const tripId = ensureTripId(trip)
  const rows = []
  const start = new Date(trip.departureDate)
  const end = new Date(trip.arrivalDate)
  for (let date = new Date(start); date <= end; date.setDate(date.getDate() + 1)) {
    const calendarDate = toDateString(date)
    rows.push({
      tripId,
      tripKey: trip._clientKey,
      calendarDate,
      weekDay: weekDay(date),
      subsidyCity: arrivalCity?.name || '',
      mealSelected: true,
      mealStandard: meal,
      mealAmount: meal,
      transportSelected: true,
      transportStandard: 40,
      transportAmount: 40,
      communicationSelected: true,
      communicationStandard: 40,
      communicationAmount: 40
    })
  }
  return rows
}

function calendarRowsForTrip(trip, index) {
  const tripId = ensureTripId(trip)
  const rows = calendarEdits.value[trip._clientKey]
  if (rows) return rows.map((item) => ({ ...item, tripId }))
  return buildCalendars(trip, index)
}

function openSubsidyCalendar(row) {
  const trip = trips.value[row.tripIndex]
  if (!trip) return
  calendarDialogTripKey.value = trip._clientKey
  calendarDialogTrip.value = trip
  const tripId = ensureTripId(trip)
  calendarDialogRows.value = calendarRowsForTrip(trip, row.tripIndex).map((item) => ({ ...item, tripId }))
  calendarDialogVisible.value = true
}

function confirmSubsidyCalendar() {
  const tripId = ensureTripId(calendarDialogTrip.value)
  calendarEdits.value[calendarDialogTripKey.value] = calendarDialogRows.value.map((item) => ({
    ...item,
    tripId
  }))
  calendarDialogVisible.value = false
}

function toggleAllCalendar(value) {
  ;['meal', 'transport', 'communication'].forEach((type) => toggleCalendarColumn(type, value))
}

function toggleCalendarRow(row, value) {
  ;['meal', 'transport', 'communication'].forEach((type) => toggleCalendarItem(row, type, value))
}

function toggleCalendarColumn(type, value) {
  calendarDialogRows.value.forEach((row) => toggleCalendarItem(row, type, value))
}

function toggleCalendarItem(row, type, value) {
  row[`${type}Selected`] = Boolean(value)
  row[`${type}Amount`] = value ? Number(row[`${type}Standard`] || 0) : 0
}

function isCalendarRowSelected(row) {
  return ['meal', 'transport', 'communication'].every((type) => Boolean(row[`${type}Selected`]))
}

function isColumnSelected(type) {
  return calendarDialogRows.value.length > 0 &&
    calendarDialogRows.value.every((row) => Boolean(row[`${type}Selected`]))
}

function validateCalendarAmount(row, type) {
  const amountKey = `${type}Amount`
  const standard = Number(row[`${type}Standard`] || 0)
  const amount = Math.max(0, Number(row[amountKey] || 0))
  if (row[`${type}Selected`] && amount <= 0) {
    ElMessage.error('补助金额必须为正数')
    row[amountKey] = standard
    return
  }
  if (amount > standard) {
    ElMessage.error('补助金额不能大于标准金额')
    row[amountKey] = standard
    return
  }
  row[amountKey] = Number(amount.toFixed(2))
}

function sumCalendarType(rows, type) {
  return rows.reduce((total, row) => total + (row[`${type}Selected`] ? Number(row[`${type}Amount`] || 0) : 0), 0)
}

function sumCalendarAmounts(rows, suffix, selectedOnly = false) {
  return ['meal', 'transport', 'communication'].reduce((total, type) => total + rows.reduce((subtotal, row) => {
    if (selectedOnly && !row[`${type}Selected`]) return subtotal
    return subtotal + Number(row[`${type}${suffix}`] || 0)
  }, 0), 0)
}

function createTripKey() {
  tripKeySeed += 1
  return `trip-${tripKeySeed}`
}

function createTemporaryTripId() {
  while (trips.value.some((trip) => String(getTripId(trip)) === String(temporaryTripIdSeed))) {
    temporaryTripIdSeed += 1
  }
  const tripId = temporaryTripIdSeed
  temporaryTripIdSeed += 1
  return tripId
}

function ensureTripId(trip) {
  if (!trip) return null
  const tripId = getTripId(trip)
  if (tripId !== null && tripId !== undefined && tripId !== '') {
    trip.tripId = tripId
    return tripId
  }
  trip.tripId = createTemporaryTripId()
  return trip.tripId
}

async function handleSave() {
  const saved = await saveReportOnly()
  if (saved) {
    ElMessage.success('保存成功')
    await loadDetail()
  }
}

async function handleSubmit() {
  if (!(await validateBeforeSubmit())) return
  try {
    await ElMessageBox.confirm('确认提交当前报销单吗？提交后将进入审批流程。', '提交确认', {
      confirmButtonText: '提交',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (error) {
    if (error === 'cancel' || error === 'close') return
    throw error
  }
  const saved = await saveReportOnly(true)
  if (!saved) return
  try {
    submitting.value = true
    const detailResult = await reportApi.detail(detail.id)
    const data = detailResult?.data?.data ?? detailResult?.data ?? detailResult
    const calendarList = buildSubmitCalendarFromDetail(data)
    if (!calendarList) return
    const payload = {
      id: detail.id,
      version: data.version,
      subsidyCalendarList: calendarList
    }
    await reportApi.submit(payload)
    await ElMessageBox.alert('提交成功', '提示', {
      confirmButtonText: '确定',
      type: 'success'
    })
    router.push('/reports')
  } finally {
    submitting.value = false
  }
}

async function saveReportOnly(isSubmit = false) {
  await formRef.value.validate()
  if (trips.value.length === 0) {
    ElMessage.error('请至少补录一条行程')
    return null
  }
  const calendarPayload = buildSubsidyCalendarPayload(isSubmit ? '提交' : '保存')
  if (!calendarPayload) return null
  try {
    if (isSubmit) submitting.value = true
    else saving.value = true
    const payload = {
      id: detail.id,
      version: detail.version,
      ...form,
      trips: trips.value.map(({ _clientKey, ...trip }) => ({
        ...trip,
        tripId: ensureTripId(trip)
      })),
      subsidyCalendarList: calendarPayload
    }
    const result = await reportApi.update(payload)
    detail.version = result.version ?? result?.data?.version ?? result?.data?.data?.version
    markSavedState()
    return result
  } finally {
    saving.value = false
    if (!isSubmit) submitting.value = false
  }
}

function buildSubmitCalendarFromDetail(data) {
  const subsidyTripMap = {}
  ;(data.subsidyList || []).forEach((s) => {
    if (s.id != null && s.tripId != null) {
      subsidyTripMap[s.id] = s.tripId
    }
  })
  const rows = (data.subsidyCalendarList || []).map((row) => ({
    ...row,
    tripId: subsidyTripMap[row.subsidyId] ?? row.tripId
  }))
  if (rows.length === 0) {
    ElMessage.error('补助日历数据不能为空')
    return null
  }
  if (rows.some((row) => row.tripId == null || row.tripId === '')) {
    ElMessage.error('补助日历缺少行程标识，请重新生成行程后再提交')
    return null
  }
  return rows
}

function buildSubsidyCalendarPayload(actionText = '保存') {
  const rows = []
  trips.value.forEach((trip, index) => {
    const tripId = ensureTripId(trip)
    calendarRowsForTrip(trip, index).forEach(({ tripKey, trip_id, ...row }) => {
      rows.push({
        ...row,
        tripId
      })
    })
  })
  if (rows.length === 0) {
    ElMessage.error('补助日历数据不能为空')
    return null
  }
  if (rows.some((row) => row.tripId === null || row.tripId === undefined || row.tripId === '')) {
    ElMessage.error(`补助日历缺少行程标识，请重新生成行程后再${actionText}`)
    return null
  }
  return rows
}

async function validateBeforeSubmit() {
  await formRef.value.validate()
  if (trips.value.length === 0) {
    ElMessage.error('请至少补录一条行程')
    return false
  }
  if (hasDuplicateTrips()) {
    ElMessage.error('同一出行人行程日期不能重复')
    return false
  }
  if (!validateSubsidyAmounts()) return false
  return true
}

function validateSubsidyAmounts() {
  return subsidyCalendarList.value.every((row) => ['meal', 'transport', 'communication'].every((type) => {
    if (!row[`${type}Selected`]) return true
    const amount = Number(row[`${type}Amount`] || 0)
    const standard = Number(row[`${type}Standard`] || 0)
    if (amount <= 0) {
      ElMessage.error('补助金额必须为正数')
      return false
    }
    if (amount > standard) {
      ElMessage.error('补助金额不能大于标准金额')
      return false
    }
    return true
  }))
}

function hasDuplicateTrips() {
  for (let index = 0; index < trips.value.length; index += 1) {
    const current = trips.value[index]
    const currentStart = toTimestamp(getTripDepartureDate(current))
    const currentEnd = toTimestamp(getTripArrivalDate(current))
    for (let compareIndex = index + 1; compareIndex < trips.value.length; compareIndex += 1) {
      const compared = trips.value[compareIndex]
      const comparedStart = toTimestamp(getTripDepartureDate(compared))
      const comparedEnd = toTimestamp(getTripArrivalDate(compared))
      if (isSameTraveler(current, compared) &&
        currentStart != null && currentEnd != null &&
        comparedStart != null && comparedEnd != null &&
        currentStart <= comparedEnd && comparedStart <= currentEnd) {
        return true
      }
    }
  }
  return false
}

async function clearRemark() {
  if (!form.remark) return
  try {
    await ElMessageBox.confirm('确定清空备注信息吗？', '清空确认', {
      confirmButtonText: '清空',
      cancelButtonText: '取消',
      type: 'warning'
    })
    form.remark = ''
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') throw error
  }
}

async function goBack() {
  if (!canEdit.value) {
    router.push('/reports')
    return
  }
  const message = hasUnsavedChanges.value
    ? '当前页面有未保存修改，确认关闭吗？未保存的数据将丢失。'
    : '确认关闭当前单据页面吗？'
  try {
    await ElMessageBox.confirm(message, '关闭确认', {
      confirmButtonText: '确认关闭',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (error) {
    if (error === 'cancel' || error === 'close') return
    throw error
  }
  router.push('/reports')
}

function buildSnapshot() {
  return JSON.stringify({
    form: { ...form },
    trips: trips.value,
    calendarEdits: calendarEdits.value
  })
}

function markSavedState() {
  savedSnapshot.value = buildSnapshot()
}

function findById(list, id) {
  return list.find((item) => String(item.id) === String(id))
}

function findTreeById(list, id) {
  for (const item of list || []) {
    if (String(item.id) === String(id)) return item
    const child = findTreeById(item.children || [], id)
    if (child) return child
  }
  return null
}

function nameOf(list, id) {
  return findById(list, id)?.name || ''
}

function ensureOption(list, id, name) {
  if (id == null || !name || findById(list, id)) return
  list.push({ id, name, code: '' })
}

function ensureTreeOption(list, id, name) {
  if (id == null || !name || findTreeById(list, id)) return
  list.push({ id, name, code: '', children: [] })
}

function travelerDisplay(trip) {
  const traveler = findById(employees.value, getTripTravelerId(trip))
  if (!traveler) return getTripTravelerName(trip) || '-'
  const code = traveler.code || traveler.employeeCode || traveler.employeeNo
  return code ? `${traveler.name}/${code}` : traveler.name
}

function subsidyTravelerName(trip) {
  const traveler = findById(employees.value, getTripTravelerId(trip))
  const value = traveler?.name || getTripTravelerName(trip) || ''
  return String(value).split('/')[0].split('[')[0].trim()
}

function tripDateRange(trip) {
  return `${getTripDepartureDate(trip) || '-'} 至 ${getTripArrivalDate(trip) || '-'}`
}

function tripRoute(trip) {
  return `${nameOf(cities.value, trip.departureCityId) || '-'} - ${nameOf(cities.value, trip.arrivalCityId) || '-'}`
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

function mealStandard(cityType) {
  if (Number(cityType) === 1) return 100
  if (Number(cityType) === 2) return 80
  return 50
}

function countDays(start, end) {
  if (!start || !end) return 0
  return Math.floor((new Date(end) - new Date(start)) / 86400000) + 1
}

function weekDay(date) {
  const day = date.getDay()
  return day === 0 ? 7 : day
}

function weekText(day) {
  return ['一', '二', '三', '四', '五', '六', '日'][day - 1] || ''
}

function toDateString(date) {
  const yyyy = date.getFullYear()
  const mm = String(date.getMonth() + 1).padStart(2, '0')
  const dd = String(date.getDate()).padStart(2, '0')
  return `${yyyy}-${mm}-${dd}`
}

function money(value) {
  return Number(value || 0).toFixed(2)
}

function documentDate(value) {
  return value ? String(value).slice(0, 10) : toDateString(new Date())
}

function disabledFutureDate(date) {
  return toDateString(date) > toDateString(new Date())
}
</script>

<style scoped>
.document-page {
  width: min(1200px, calc(100% - 32px));
  min-height: calc(100vh - 48px);
  margin: 0 auto;
  padding: 0 18px 18px;
  box-sizing: border-box;
  background: #fff;
  color: #303133;
}

.document-header {
  position: sticky;
  top: 0;
  z-index: 10;
  height: 68px;
  margin: 0 -18px 12px;
  padding: 0 24px;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
}

.document-title {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
}

.document-date {
  position: absolute;
  right: 24px;
  color: #606266;
  font-size: 14px;
}

.report-form {
  font-size: 14px;
}

.report-form :deep(.el-form-item__label),
.report-form :deep(.el-input__inner),
.report-form :deep(.el-textarea__inner),
.report-form :deep(.el-select__placeholder),
.report-form :deep(.el-tree-select__placeholder),
.report-form :deep(.el-table) {
  font-size: 14px;
}

.report-form :deep(.el-input),
.report-form :deep(.el-select),
.report-form :deep(.el-tree-select) {
  width: 100%;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  height: 36px;
  padding-right: 4px;
}

.subsidy-section-header {
  gap: 12px;
  min-width: 0;
  align-items: center;
}

.subsidy-header-left {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  white-space: nowrap;
}

.subsidy-header-summary {
  color: #303133;
  font-size: 14px;
  font-weight: 400;
}

.subsidy-header-amount {
  margin-left: 16px;
}

.subsidy-header-traveler {
  margin-left: 0;
}

.section-title {
  display: flex;
  align-items: center;
  font-size: 16px;
  font-weight: 500;
}

.section-title::before {
  content: "";
  width: 3px;
  height: 18px;
  margin-right: 10px;
  background: #1677ff;
}

.subsidy-warning {
  display: flex;
  align-items: center;
  flex: 1;
  width: 0;
  min-width: 0;
  gap: 5px;
  cursor: default;
}

.subsidy-warning-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 15px;
  height: 15px;
  flex-shrink: 0;
  border-radius: 50%;
  color: #fff;
  background: #e6a23c;
  font-size: 12px;
  line-height: 15px;
}

.subsidy-warning-text {
  min-width: 0;
  overflow: hidden;
  color: #e6a23c;
  font-size: 14px;
  font-weight: 400;
  text-overflow: ellipsis;
  white-space: nowrap;
}

:global(.el-popper.subsidy-tip-popper),
:global(.el-popper.subsidy-tip-popper.is-dark) {
  max-width: 520px !important;
  padding: 8px 12px !important;
  color: #fff !important;
  background: #0588d8 !important;
  border-color: #0588d8 !important;
  border-radius: 3px !important;
  line-height: 1.5 !important;
  font-size: 14px !important;
}

:global(.subsidy-tip-popper .el-popper__arrow::before) {
  background: #0588d8 !important;
  border-color: #0588d8 !important;
}

.section-collapse {
  border: 0;
}

.section-collapse :deep(.el-collapse-item__header) {
  height: 36px;
  min-height: 36px;
  line-height: 36px;
  font-size: 16px;
  font-weight: 500;
  padding: 0 12px;
  background: #f3f4f6;
  border: 1px solid #e5e7eb;
}

.section-collapse :deep(.el-collapse-item) {
  margin-bottom: 8px;
}

.section-collapse :deep(.el-collapse-item__wrap) {
  border: 1px solid #e5e7eb;
  border-top: 0;
}

.section-collapse :deep(.el-collapse-item__content) {
  padding: 14px 12px;
}

.basic-grid :deep(.el-form-item) {
  margin-bottom: 14px;
}

:deep(.company-form-item .el-form-item__label) {
  width: 110px !important;
  white-space: nowrap !important;
  flex-shrink: 0 !important;
}

:deep(.company-form-item .el-form-item__content) {
  flex: 1 !important;
  min-width: 0 !important;
}

.trip-tip {
  margin-bottom: 20px;
}

:global(.trip-dialog) {
  border-radius: 4px;
}

:global(.trip-dialog .el-dialog__header) {
  padding: 18px 24px 14px;
  margin-right: 0;
  border-bottom: 1px solid #ebeef5;
}

:global(.trip-dialog .el-dialog__title) {
  font-size: 16px;
  font-weight: 500;
}

:global(.trip-dialog .el-dialog__body) {
  padding: 20px 32px;
}

:global(.trip-dialog .el-dialog__footer) {
  padding: 14px 32px 20px;
  border-top: 1px solid #ebeef5;
}

:global(.trip-dialog .el-alert) {
  align-items: flex-start;
  padding: 10px 14px;
  background: #fff7e6;
  border: 1px solid #ffe2ad;
}

:global(.trip-dialog .el-alert__icon) {
  margin-top: 2px;
  color: #e6a23c;
}

:global(.trip-dialog .el-alert__title),
:global(.trip-dialog .el-alert__description) {
  color: #7a6035;
  line-height: 22px;
}

.trip-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.trip-form :deep(.el-form-item__label) {
  padding-right: 18px;
  white-space: nowrap;
  text-align: right;
}

.trip-form :deep(.el-select) {
  width: 320px;
}

.trip-form :deep(.el-date-editor--daterange) {
  width: 420px;
}

.trip-form :deep(.el-textarea) {
  width: 620px;
}

.trip-form :deep(.el-textarea__inner) {
  min-height: 76px !important;
}

.row-actions {
  display: flex;
  justify-content: center;
  gap: 6px;
}

.icon-action {
  width: 26px;
  height: 26px;
  padding: 0;
  font-size: 18px;
}

.muted {
  color: #909399;
}

:global(.subsidy-calendar-dialog) {
  max-width: none;
  margin-top: 5vh !important;
}

:global(.subsidy-calendar-dialog .el-dialog__header) {
  padding: 18px 24px 14px;
  margin-right: 0;
  border-bottom: 1px solid #ebeef5;
}

:global(.subsidy-calendar-dialog .el-dialog__title) {
  font-size: 18px;
  font-weight: 500;
}

:global(.subsidy-calendar-dialog .el-dialog__body) {
  min-height: 620px;
  max-height: 86vh;
  padding: 20px 24px;
  box-sizing: border-box;
  overflow: auto;
}

:global(.subsidy-calendar-dialog .el-dialog__footer) {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 14px 24px 18px;
  border-top: 1px solid #ebeef5;
}

.subsidy-calendar-layout {
  display: flex;
  gap: 20px;
  min-height: 590px;
}

.subsidy-calendar-sidebar {
  width: 260px;
  min-height: 590px;
  flex-shrink: 0;
  padding: 24px 18px;
  box-sizing: border-box;
  border: 1px solid #ebeef5;
  background: #fff;
}

.sidebar-field span,
.timeline-node span,
.calendar-amounts span {
  display: block;
  margin-bottom: 8px;
  color: #909399;
  font-size: 13px;
}

.sidebar-highlight {
  color: #ff6a00;
  font-size: 15px;
  font-weight: 500;
}

.calendar-timeline {
  position: relative;
  margin: 34px 0 48px 10px;
  padding-left: 22px;
}

.calendar-timeline::before {
  content: "";
  position: absolute;
  left: 5px;
  top: 12px;
  bottom: 12px;
  width: 2px;
  background: #d9ecff;
}

.timeline-node {
  position: relative;
}

.timeline-node::before {
  content: "";
  position: absolute;
  left: -22px;
  top: 7px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #409eff;
}

.timeline-node strong {
  font-size: 14px;
  font-weight: 500;
}

.timeline-route {
  margin: 24px 0;
  padding: 12px 8px;
  color: #1677ff;
  font-size: 13px;
  background: #ecf5ff;
}

.timeline-route b {
  float: right;
  font-weight: 500;
}

.calendar-amounts {
  display: flex;
  flex-direction: column;
  gap: 28px;
  padding-top: 26px;
  border-top: 1px solid #ebeef5;
}

.calendar-summary-amount {
  color: #ff6a00;
  font-size: 18px;
  font-weight: 600;
}

.subsidy-calendar-main {
  flex: 1;
  min-width: 0;
  border: 1px solid #ebeef5;
}

.calendar-panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 56px;
  padding: 0 22px;
  background: #fff;
}

.calendar-panel-header h2 {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
}

.calendar-table :deep(th.el-table__cell) {
  height: 48px;
  background: #f5f7fa;
  color: #303133;
}

.calendar-table :deep(td.el-table__cell) {
  height: 64px;
  padding: 10px 0;
}

.calendar-date-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  line-height: 1.6;
}

.calendar-date-main {
  color: #303133;
}

.calendar-date-sub {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #909399;
  font-size: 12px;
}

.calendar-date-sub :deep(.el-checkbox) {
  height: auto;
}

.calendar-row-checkbox {
  margin-left: 2px;
}

.calendar-row-checkbox :deep(.el-checkbox__input) {
  display: inline-flex;
}

.calendar-column-header {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 8px;
}

.calendar-benefit {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 7px;
}

.calendar-standard {
  color: #ff6a00;
  font-size: 13px;
}

.calendar-editor {
  display: flex;
  align-items: center;
  gap: 8px;
}

.calendar-benefit .el-input-number {
  width: 92px;
}

.calendar-benefit :deep(.el-input__wrapper) {
  min-height: 28px;
}

.grand-total {
  padding-right: 16px;
  color: #606266;
  font-size: 14px;
  font-weight: 400;
}

.grand-total strong {
  color: #f56c6c;
  font-size: 16px;
}

.total-strip {
  display: flex;
  padding: 8px 0;
  background: #fff;
}

.total-item {
  flex: 1;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  border-right: 1px solid #e5e7eb;
}

.total-item:last-child {
  border-right: 0;
}

.total-item strong {
  color: #f56c6c;
  font-size: 16px;
}

.footer-actions {
  position: sticky;
  bottom: 0;
  z-index: 2;
  display: flex;
  justify-content: center;
  gap: 10px;
  padding: 16px 0 4px;
  background: #fff;
}

@media (max-width: 900px) {
  .subsidy-calendar-layout {
    display: block;
  }

  .subsidy-calendar-sidebar {
    width: 100%;
    min-height: auto;
    margin-bottom: 16px;
  }

  .total-strip {
    flex-wrap: wrap;
  }

  .total-item {
    flex: 0 0 50%;
    box-sizing: border-box;
  }
}
</style>
