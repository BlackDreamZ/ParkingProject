<template>
  <div class="box">
    <div class="toolbar">
      <div class="filters">
        <el-input v-model="plate" placeholder="Номер авто..." clearable @clear="reloadFirst" @keyup.enter="reloadFirst" />
        <el-input v-model="owner" placeholder="ФИО владельца..." clearable @clear="reloadFirst" @keyup.enter="reloadFirst" />

        <el-select v-model="active" clearable placeholder="Active" style="width: 120px" @change="reloadFirst">
          <el-option label="Active" :value="true" />
          <el-option label="Released" :value="false" />
        </el-select>

        <el-select v-model="paid" clearable placeholder="Paid" style="width: 120px" @change="reloadFirst">
          <el-option label="Paid" :value="true" />
          <el-option label="Unpaid" :value="false" />
        </el-select>
      </div>

      <el-button type="primary" @click="openCreate">Создать бронь</el-button>
    </div>

    <el-table :data="items" v-loading="loading" stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="spotCode" label="Место" width="120" />
      <el-table-column prop="spotAddress" label="Адрес места" min-width="220" />
      <el-table-column prop="plate" label="Номер" width="140" />
      <el-table-column prop="ownerFullName" label="Владелец" min-width="200" />
      <el-table-column label="Начало" min-width="210">
        <template #default="{ row }">{{ fmtDateTime(row.startTs) }}</template>
      </el-table-column>
      <el-table-column label="Конец" min-width="210">
        <template #default="{ row }">{{ row.endTs ? fmtDateTime(row.endTs) : '—' }}</template>
      </el-table-column>

      <el-table-column label="Active" width="110">
        <template #default="{ row }">
          <el-tag :type="row.active ? 'success' : 'info'">{{ row.active ? 'Да' : 'Нет' }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="Paid" width="120">
        <template #default="{ row }">
          <el-switch
            :model-value="row.paid"
            :disabled="payingIds.has(row.id)"
            @change="(val) => onPaidToggle(row.id, !!val)"
          />
        </template>
      </el-table-column>

      <el-table-column label="Действия" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" :disabled="!row.active || releasingIds.has(row.id)" @click="release(row.id)">
            Освободить
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next"
        :total="totalItems"
        :page-size="size"
        :page-sizes="[10, 20, 50, 100]"
        :current-page="page + 1"
        @update:page-size="onSize"
        @update:current-page="onPage"
      />
    </div>

    <el-dialog v-model="dlgVisible" title="Создать бронь" width="640px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="Место" prop="spotId">
          <el-select
            v-model="form.spotId"
            filterable
            remote
            reserve-keyword
            :remote-method="onSpotSearch"
            :loading="spotsLoading"
            placeholder="Код или адрес (2+ символа)..."
            style="width: 100%"
          >
            <el-option v-for="s in spotOptions" :key="s.id" :label="spotLabel(s)" :value="s.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="Авто" prop="carId">
          <el-select
            v-model="form.carId"
            filterable
            remote
            reserve-keyword
            :remote-method="onCarSearch"
            :loading="carsLoading"
            placeholder="Номер или владелец (2+ символа)..."
            style="width: 100%"
          >
            <el-option v-for="c in carOptions" :key="c.id" :label="carLabel(c)" :value="c.id" />
          </el-select>
        </el-form-item>

        <el-alert
          type="info"
          :closable="false"
          show-icon
          title="Подсказка: можно искать по коду/адресу места и по номеру/владельцу авто. В списках показываем первые 20."
        />
      </el-form>

      <template #footer>
        <el-button @click="dlgVisible=false">Отмена</el-button>
        <el-button type="primary" :loading="dlgLoading" @click="create">Создать</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { type FormInstance, type FormRules } from 'element-plus'
import { createBooking, fetchBookings, releaseBooking, setBookingPaid } from '@/api/bookings'
import { fetchCars, type CarDto } from '@/api/cars'
import { fetchSpots, type ParkingSpotDto } from '@/api/spots'
import { usePagedLoader } from '@/composables/usePagedLoader'
import { useDebounced } from '@/composables/useDebounced'
import { fmtDateTime } from '@/utils/format'
import { notifyError, notifySuccess } from '@/ui/notify'

const plate = ref('')
const owner = ref('')
const active = ref<boolean | undefined>(undefined)
const paid = ref<boolean | undefined>(undefined)

const { items, loading, page, size, totalItems, load } = usePagedLoader(fetchBookings, { page: 0, size: 10, sort: 'startTs,desc' })

async function reloadFirst() {
  await load({ plate: plate.value, owner: owner.value, active: active.value, paid: paid.value, page: 0 })
}

function onPage(p1: number) {
  load({ plate: plate.value, owner: owner.value, active: active.value, paid: paid.value, page: p1 - 1 })
}

function onSize(s: number) {
  load({ plate: plate.value, owner: owner.value, active: active.value, paid: paid.value, size: s, page: 0 })
}

const releasingIds = ref<Set<number>>(new Set())
async function release(id: number) {
  releasingIds.value.add(id)
  try {
    await releaseBooking(id)
    notifySuccess('Освобождено')
    await load({ plate: plate.value, owner: owner.value, active: active.value, paid: paid.value })
  } catch (e) {
    notifyError(e)
  } finally {
    releasingIds.value.delete(id)
  }
}

const payingIds = ref<Set<number>>(new Set())
async function onPaidToggle(id: number, val: boolean) {
  payingIds.value.add(id)
  try {
    await setBookingPaid(id, val)
    notifySuccess('Сохранено')
    await load({ plate: plate.value, owner: owner.value, active: active.value, paid: paid.value })
  } catch (e) {
    notifyError(e)
    await load({ plate: plate.value, owner: owner.value, active: active.value, paid: paid.value })
  } finally {
    payingIds.value.delete(id)
  }
}

// Create booking dialog
const dlgVisible = ref(false)
const dlgLoading = ref(false)
const form = reactive<{ spotId: number | null; carId: number | null }>({ spotId: null, carId: null })

const rules: FormRules = {
  spotId: [{ required: true, message: 'Выбери место', trigger: 'change' }],
  carId: [{ required: true, message: 'Выбери авто', trigger: 'change' }],
}

const formRef = ref<FormInstance>()

// Remote spot select
const spotsLoading = ref(false)
const spotOptions = ref<ParkingSpotDto[]>([])

function spotLabel(s: ParkingSpotDto) {
  return `${s.code} | ${s.address} (#${s.id})`
}

async function prefillSpots() {
  spotsLoading.value = true
  try {
    const resp = await fetchSpots({ active: true, page: 0, size: 20, sort: 'createdAt,desc' })
    spotOptions.value = resp.items
  } catch (e) {
    notifyError(e)
  } finally {
    spotsLoading.value = false
  }
}

const onSpotSearch = useDebounced(async (q: string) => {
  const query = q.trim()
  if (query.length < 2) return
  spotsLoading.value = true
  try {
    const resp = await fetchSpots({ query, active: true, page: 0, size: 20, sort: 'createdAt,desc' })
    spotOptions.value = resp.items
  } catch (e) {
    notifyError(e)
  } finally {
    spotsLoading.value = false
  }
}, 300)

// Remote car select
const carsLoading = ref(false)
const carOptions = ref<CarDto[]>([])

function carLabel(c: CarDto) {
  const model = c.model ? ` — ${c.model}` : ''
  return `${c.plate}${model} | ${c.ownerFullName} (#${c.id})`
}

async function prefillCars() {
  carsLoading.value = true
  try {
    const resp = await fetchCars({ page: 0, size: 20, sort: 'createdAt,desc' })
    carOptions.value = resp.items
  } catch (e) {
    notifyError(e)
  } finally {
    carsLoading.value = false
  }
}

const onCarSearch = useDebounced(async (q: string) => {
  const query = q.trim()
  if (query.length < 2) return
  carsLoading.value = true
  try {
    // backend умеет фильтровать по plate и owner; здесь просто пробуем оба
    const resp = await fetchCars({ plate: query, owner: query, page: 0, size: 20, sort: 'createdAt,desc' })
    carOptions.value = resp.items
  } catch (e) {
    notifyError(e)
  } finally {
    carsLoading.value = false
  }
}, 300)

function openCreate() {
  form.spotId = null
  form.carId = null
  dlgVisible.value = true
  if (spotOptions.value.length === 0) prefillSpots()
  if (carOptions.value.length === 0) prefillCars()
}

async function create() {
  if (!formRef.value) return
  await formRef.value.validate(async (ok) => {
    if (!ok) return
    dlgLoading.value = true
    try {
      await createBooking({ spotId: form.spotId!, carId: form.carId! })
      notifySuccess('Бронь создана')
      dlgVisible.value = false
      await load({ plate: plate.value, owner: owner.value, active: active.value, paid: paid.value })
    } catch (e) {
      notifyError(e)
    } finally {
      dlgLoading.value = false
    }
  })
}

onMounted(() => load({ plate: plate.value, owner: owner.value, active: active.value, paid: paid.value }))
</script>

<style scoped>
.box { display: flex; flex-direction: column; gap: 12px; }
.toolbar { display: flex; gap: 12px; align-items: center; justify-content: space-between; flex-wrap: wrap; }
.filters { display: flex; gap: 10px; flex-wrap: wrap; max-width: 980px; flex: 1; }
.pager { display: flex; justify-content: flex-end; }
</style>
