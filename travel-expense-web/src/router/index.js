import { createRouter, createWebHistory } from 'vue-router'
import ReportList from '../views/ReportList.vue'
import ReportForm from '../views/ReportForm.vue'
import ReportDetail from '../views/ReportDetail.vue'

const routes = [
  {
    path: '/',
    redirect: '/reports'
  },
  {
    path: '/reports',
    name: 'ReportList',
    component: ReportList
  },
  {
    path: '/reports/new',
    name: 'ReportForm',
    component: ReportForm
  },
  {
    path: '/reports/detail/:id',
    name: 'ReportDetail',
    component: ReportDetail
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
