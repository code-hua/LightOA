<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getCalendarList, createCalendarEvent, deleteCalendarEvent } from '@/api/calendar'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { CalendarEvent } from '@/types'

const userStore = useUserStore()
const events = ref<CalendarEvent[]>([])
const loading = ref(false)
const viewMode = ref<'month' | 'week' | 'day'>('month')
const currentDate = ref(new Date())
const dialogVisible = ref(false)

const form = ref({
  title: '',
  startTime: '',
  endTime: '',
  location: '',
  remark: '',
  isPublic: false,
})

const formRules = {
  title: [{ required: true, message: '请输入日程标题', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
}

const formRef = ref()

onMounted(async () => {
  loading.value = true
  try {
    const res = await getCalendarList()
    events.value = res.data
  } finally { loading.value = false }
})

const currentMonth = computed(() => {
  const d = currentDate.value
  return `${d.getFullYear()}年${d.getMonth() + 1}月`
})

const calendarDays = computed(() => {
  const d = currentDate.value
  const year = d.getFullYear()
  const month = d.getMonth()
  const firstDay = new Date(year, month, 1).getDay()
  const daysInMonth = new Date(year, month + 1, 0).getDate()
  const days: { date: number; isCurrentMonth: boolean; isToday: boolean; events: CalendarEvent[] }[] = []

  const prevDays = new Date(year, month, 0).getDate()
  for (let i = firstDay - 1; i >= 0; i--) {
    days.push({ date: prevDays - i, isCurrentMonth: false, isToday: false, events: [] })
  }

  const today = new Date()
  for (let i = 1; i <= daysInMonth; i++) {
    const isToday = today.getFullYear() === year && today.getMonth() === month && today.getDate() === i
    const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(i).padStart(2, '0')}`
    const dayEvents = events.value.filter(e => e.startTime.startsWith(dateStr))
    days.push({ date: i, isCurrentMonth: true, isToday, events: dayEvents })
  }

  const remaining = 42 - days.length
  for (let i = 1; i <= remaining; i++) {
    days.push({ date: i, isCurrentMonth: false, isToday: false, events: [] })
  }

  return days
})

function prevMonth() {
  const d = new Date(currentDate.value)
  d.setMonth(d.getMonth() - 1)
  currentDate.value = d
}

function nextMonth() {
  const d = new Date(currentDate.value)
  d.setMonth(d.getMonth() + 1)
  currentDate.value = d
}

function goToToday() {
  currentDate.value = new Date()
}

async function handleCreate() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  try {
    await createCalendarEvent({
      ...form.value,
      creatorId: userStore.user!.id,
      creatorName: userStore.user!.name,
    })
    ElMessage.success('日程已创建')
    dialogVisible.value = false
    const res = await getCalendarList()
    events.value = res.data
    form.value = { title: '', startTime: '', endTime: '', location: '', remark: '', isPublic: false }
  } catch (e: any) {
    ElMessage.error(e.message)
  }
}

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('确定要删除此日程吗？', '确认')
    await deleteCalendarEvent(id)
    ElMessage.success('已删除')
    events.value = events.value.filter(e => e.id !== id)
  } catch {}
}
</script>

<template>
  <div class="page">
    <div class="page-header">
      <h2 class="page-title">日程管理</h2>
      <el-button type="primary" @click="dialogVisible = true">新建日程</el-button>
    </div>

    <el-card shadow="never">
      <!-- 日历控制栏 -->
      <div class="calendar-controls">
        <div class="controls-left">
          <el-button-group>
            <el-button @click="prevMonth">‹</el-button>
            <el-button @click="goToToday">今天</el-button>
            <el-button @click="nextMonth">›</el-button>
          </el-button-group>
          <span class="current-month">{{ currentMonth }}</span>
        </div>
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button value="month">月</el-radio-button>
          <el-radio-button value="week">周</el-radio-button>
          <el-radio-button value="day">日</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 月历视图 -->
      <div v-if="viewMode === 'month'" class="calendar-grid">
        <div class="weekday-header">
          <div v-for="d in ['日', '一', '二', '三', '四', '五', '六']" :key="d">{{ d }}</div>
        </div>
        <div class="days-grid">
          <div
            v-for="(day, idx) in calendarDays"
            :key="idx"
            class="day-cell"
            :class="{ 'other-month': !day.isCurrentMonth, 'today': day.isToday }"
          >
            <div class="day-number">{{ day.date }}</div>
            <div class="day-events">
              <div
                v-for="evt in day.events.slice(0, 3)"
                :key="evt.id"
                class="event-dot"
                :title="evt.title"
                @click.stop="ElMessage.info(evt.title)"
              >
                {{ evt.title }}
              </div>
              <div v-if="day.events.length > 3" class="event-more">+{{ day.events.length - 3 }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 日程列表（周/日视图简化为列表） -->
      <div v-else class="event-list">
        <el-empty v-if="events.length === 0" description="暂无日程" />
        <div v-for="evt in events" :key="evt.id" class="event-item">
          <div class="event-time">{{ evt.startTime }} - {{ evt.endTime }}</div>
          <div class="event-info">
            <div class="event-title">{{ evt.title }}</div>
            <div class="event-meta">{{ evt.location }} · {{ evt.creatorName }}</div>
          </div>
          <el-button type="danger" link size="small" @click="handleDelete(evt.id)">删除</el-button>
        </div>
      </div>
    </el-card>

    <!-- 新建日程弹窗 -->
    <el-dialog v-model="dialogVisible" title="新建日程" width="500px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入日程标题" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="form.location" placeholder="请输入地点" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息" />
        </el-form-item>
        <el-form-item label="公开">
          <el-switch v-model="form.isPublic" active-text="部门可见" inactive-text="仅自己" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-title { font-size: 20px; font-weight: 600; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }

.calendar-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.controls-left { display: flex; align-items: center; gap: 16px; }
.current-month { font-size: 18px; font-weight: 600; color: var(--text-primary); }

.calendar-grid { border: 1px solid var(--border-color); border-radius: 8px; overflow: hidden; }

.weekday-header {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  background: #f5f7fa;
}

.weekday-header > div {
  text-align: center;
  padding: 10px 0;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
}

.days-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
}

.day-cell {
  min-height: 100px;
  padding: 6px 8px;
  border-top: 1px solid var(--border-color);
  border-right: 1px solid var(--border-color);
  cursor: pointer;
}

.day-cell:nth-child(7n) { border-right: none; }
.day-cell:hover { background: #f9fafc; }
.day-cell.other-month { background: #fafafa; }
.day-cell.other-month .day-number { color: var(--text-placeholder); }

.day-cell.today .day-number {
  background: var(--primary-color);
  color: white;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.day-number { font-size: 13px; font-weight: 500; margin-bottom: 4px; }

.event-dot {
  font-size: 11px;
  padding: 2px 4px;
  background: var(--primary-light);
  color: var(--primary-color);
  border-radius: 3px;
  margin-bottom: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
}

.event-more { font-size: 11px; color: var(--text-secondary); }

.event-list { display: flex; flex-direction: column; gap: 8px; }
.event-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 16px;
  background: #f9fafc;
  border-radius: 8px;
}
.event-time { font-size: 13px; color: var(--text-secondary); white-space: nowrap; }
.event-info { flex: 1; }
.event-title { font-weight: 500; color: var(--text-primary); }
.event-meta { font-size: 12px; color: var(--text-secondary); margin-top: 2px; }
</style>
