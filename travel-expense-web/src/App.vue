<template>
  <main v-if="isCleanReportPage" :class="cleanLayoutClass">
    <router-view />
  </main>
  <el-container v-else class="app-shell">
    <el-header class="app-header">
      <div class="app-title">差旅报销系统</div>
    </el-header>
    <el-container class="app-body">
      <el-aside width="220px" class="app-aside">
        <el-menu router :default-active="route.path" class="app-menu">
          <el-menu-item index="/reports">
            <span>报销单列表</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const isReportList = computed(() => route.name === 'ReportList')
const isCleanReportPage = computed(() => (
  isReportList.value ||
  route.name === 'ReportForm' ||
  route.name === 'ReportDetail'
))
const cleanLayoutClass = computed(() => (
  isReportList.value ? 'report-list-shell' : 'report-document-shell'
))
</script>
