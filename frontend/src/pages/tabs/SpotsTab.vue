<template>
  <div class="box">
    <div class="toolbar">
      <div class="filters">
        <el-input v-model="q" placeholder="Поиск по коду/адресу..." clearable @clear="reloadFirst" @keyup.enter="reloadFirst" />
        <el-select v-model="active" clearable placeholder="Активность" style="width: 160px" @change="reloadFirst">
          <el-option label="Активные" :value="true" />
          <el-option label="Неактивные" :value="false" />
        </el-select>
      </div>

      <el-button type="primary" @click="openCreate">Добавить</el-button>
    </div>

    <el-table :data="items" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="code" label="Код" width="140" />
      <el-table-column prop="address" label="Адрес" min-width="260" />
      <el-table-column prop="isActive" label="Активно" width="110">
        <template #default="{ row }">
          <el-tag :type="row.isActive ? 'success' : 'info'">{{ row.isActive ? 'Да' : 'Нет' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="note" label="Примечание" min-width="240" />
      <el-table-column prop="createdAt" label="Создан" min-width="210" />

      <el-table-column label="Действия" width="170" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">Ред.</el-button>
          <el-button size="small" type="danger" @click="remove(row)">Удал.</el-button>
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

    <el-dialog v-model="dlgVisible" :title="dlgTitle" width="640px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="Код" prop="code">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="Адрес" prop="address">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="Активно" prop="isActive">
          <el-switch v-model="form.isActive" />
        </el-form-item>
        <el-form-item label="Примечание" prop="note">
          <el-input v-model="form.note" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dlgVisible=false">Отмена</el-button>
        <el-button type="primary" :loading="dlgLoading" @click="save">Сохранить</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { pickApiMessage } from '@/api/http'
import { createSpot, deleteSpot, fetchSpots, updateSpot, type ParkingSpotDto } from '@/api/spots'
import { usePagedLoader } from '@/composables/usePagedLoader'

const q = ref('')
const active = ref<boolean | undefined>(undefined)

const { items, loading, page, size, totalItems, load } = usePagedLoader(fetchSpots, { page: 0, size: 10, sort: 'createdAt,desc' })

async function reloadFirst() {
  await load({ query: q.value, active: active.value, page: 0 })
}

function onPage(p1: number) {
  load({ query: q.value, active: active.value, page: p1 - 1 })
}

function onSize(s: number) {
  load({ query: q.value, active: active.value, size: s, page: 0 })
}

const dlgVisible = ref(false)
const dlgLoading = ref(false)
const editId = ref<number | null>(null)

const dlgTitle = computed(() => (editId.value ? `Редактирование места #${editId.value}` : 'Новое место'))

const form = reactive<{ code: string; address: string; isActive: boolean; note: string | null }>({
  code: '',
  address: '',
  isActive: true,
  note: null,
})

const rules: FormRules = {
  code: [{ required: true, message: 'Введите код', trigger: 'blur' }],
  address: [{ required: true, message: 'Введите адрес', trigger: 'blur' }],
}

const formRef = ref<FormInstance>()

function openCreate() {
  editId.value = null
  form.code = ''
  form.address = ''
  form.isActive = true
  form.note = null
  dlgVisible.value = true
}

function openEdit(row: ParkingSpotDto) {
  editId.value = row.id
  form.code = row.code
  form.address = row.address
  form.isActive = row.isActive
  form.note = row.note
  dlgVisible.value = true
}

async function save() {
  if (!formRef.value) return
  await formRef.value.validate(async (ok) => {
    if (!ok) return
    dlgLoading.value = true
    try {
      const payload = { code: form.code, address: form.address, isActive: form.isActive, note: form.note }
      if (editId.value) {
        await updateSpot(editId.value, payload)
        ElMessage.success('Обновлено')
      } else {
        await createSpot(payload)
        ElMessage.success('Создано')
      }
      dlgVisible.value = false
      await load({ query: q.value, active: active.value })
    } catch (e) {
      ElMessage.error(pickApiMessage(e))
    } finally {
      dlgLoading.value = false
    }
  })
}

async function remove(row: ParkingSpotDto) {
  try {
    await ElMessageBox.confirm(`Удалить место #${row.id}?`, 'Подтверждение', { type: 'warning' })
    await deleteSpot(row.id)
    ElMessage.success('Удалено')
    await load({ query: q.value, active: active.value })
  } catch (e) {
    if ((e as any)?.toString?.().includes('cancel')) return
    ElMessage.error(pickApiMessage(e))
  }
}

onMounted(() => load({ query: q.value, active: active.value }))
</script>

<style scoped>
.box { display: flex; flex-direction: column; gap: 12px; }
.toolbar { display: flex; gap: 12px; align-items: center; justify-content: space-between; flex-wrap: wrap; }
.filters { display: flex; gap: 10px; flex-wrap: wrap; max-width: 740px; flex: 1; }
.pager { display: flex; justify-content: flex-end; }
</style>
