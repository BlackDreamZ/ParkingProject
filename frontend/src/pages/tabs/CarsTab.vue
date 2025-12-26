<template>
  <div class="box">
    <div class="toolbar">
      <div class="filters">
        <el-input v-model="plate" placeholder="Поиск по номеру..." clearable @clear="reloadFirst" @keyup.enter="reloadFirst" />
        <el-input v-model="owner" placeholder="Поиск по ФИО владельца..." clearable @clear="reloadFirst" @keyup.enter="reloadFirst" />
      </div>

      <el-button type="primary" @click="openCreate">Добавить</el-button>
    </div>

    <el-table :data="items" v-loading="loading" stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="plate" label="Номер" width="140" />
      <el-table-column label="Модель" min-width="180">
        <template #default="{ row }">{{ dash(row.model) }}</template>
      </el-table-column>
      <el-table-column prop="ownerFullName" label="Владелец" min-width="240" />
      <el-table-column prop="ownerId" label="OwnerId" width="110" />
      <el-table-column label="Создан" min-width="210">
        <template #default="{ row }">{{ fmtDateTime(row.createdAt) }}</template>
      </el-table-column>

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
        <el-form-item label="Номер" prop="plate">
          <el-input v-model="form.plate" />
        </el-form-item>

        <el-form-item label="Модель" prop="model">
          <el-input v-model="form.model" />
        </el-form-item>

        <el-form-item label="Владелец" prop="ownerId">
          <el-select
            v-model="form.ownerId"
            filterable
            remote
            reserve-keyword
            :remote-method="onOwnerSearch"
            :loading="ownersLoading"
            placeholder="Начни вводить ФИО (2+ символа)..."
            style="width: 100%"
          >
            <el-option v-for="o in ownerOptions" :key="o.id" :label="ownerLabel(o)" :value="o.id" />
          </el-select>

          <div class="hint">Если список пуст — начни вводить ФИО, или открой дропдаун (подтянем первых 20).</div>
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
import { ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { createCar, deleteCar, fetchCars, updateCar, type CarDto } from '@/api/cars'
import { fetchOwners, type OwnerDto } from '@/api/owners'
import { usePagedLoader } from '@/composables/usePagedLoader'
import { useDebounced } from '@/composables/useDebounced'
import { fmtDateTime, dash } from '@/utils/format'
import { notifyError, notifySuccess } from '@/ui/notify'

const plate = ref('')
const owner = ref('')

const { items, loading, page, size, totalItems, load } = usePagedLoader(fetchCars, { page: 0, size: 10, sort: 'createdAt,desc' })

async function reloadFirst() {
  await load({ plate: plate.value, owner: owner.value, page: 0 })
}

function onPage(p1: number) {
  load({ plate: plate.value, owner: owner.value, page: p1 - 1 })
}

function onSize(s: number) {
  load({ plate: plate.value, owner: owner.value, size: s, page: 0 })
}

// Dialog
const dlgVisible = ref(false)
const dlgLoading = ref(false)
const editId = ref<number | null>(null)

const dlgTitle = computed(() => (editId.value ? `Редактирование авто #${editId.value}` : 'Новое авто'))

const form = reactive<{ plate: string; model: string | null; ownerId: number | null }>({
  plate: '',
  model: null,
  ownerId: null,
})

const rules: FormRules = {
  plate: [{ required: true, message: 'Введите номер', trigger: 'blur' }],
  model: [{ max: 120, message: 'Максимум 120 символов', trigger: 'blur' }],
  ownerId: [{ required: true, message: 'Выбери владельца', trigger: 'change' }],
}

const formRef = ref<FormInstance>()

// Remote owners
const ownersLoading = ref(false)
const ownerOptions = ref<OwnerDto[]>([])

function ownerLabel(o: OwnerDto) {
  const phone = o.phone ? `, ${o.phone}` : ''
  return `${o.fullName}${phone} (#${o.id})`
}

async function prefillOwners() {
  ownersLoading.value = true
  try {
    const resp = await fetchOwners({ page: 0, size: 20, sort: 'fullName,asc' })
    ownerOptions.value = resp.items
  } catch (e) {
    notifyError(e)
  } finally {
    ownersLoading.value = false
  }
}

const onOwnerSearch = useDebounced(async (q: string) => {
  const query = q.trim()
  if (query.length < 2) return
  ownersLoading.value = true
  try {
    const resp = await fetchOwners({ query, page: 0, size: 20, sort: 'fullName,asc' })
    ownerOptions.value = resp.items
  } catch (e) {
    notifyError(e)
  } finally {
    ownersLoading.value = false
  }
}, 300)

function openCreate() {
  editId.value = null
  form.plate = ''
  form.model = null
  form.ownerId = null
  dlgVisible.value = true
  // so dropdown isn't empty
  if (ownerOptions.value.length === 0) prefillOwners()
}

function openEdit(row: CarDto) {
  editId.value = row.id
  form.plate = row.plate
  form.model = row.model
  form.ownerId = row.ownerId
  dlgVisible.value = true

  // add "current" option so select can render label immediately
  if (!ownerOptions.value.some((o) => o.id === row.ownerId)) {
    ownerOptions.value = [{ id: row.ownerId, fullName: row.ownerFullName, phone: null, createdAt: '' }, ...ownerOptions.value]
  }
}

async function save() {
  if (!formRef.value) return
  await formRef.value.validate(async (ok) => {
    if (!ok) return
    dlgLoading.value = true
    try {
      const payload = { plate: form.plate, model: form.model, ownerId: form.ownerId! }
      if (editId.value) {
        await updateCar(editId.value, payload)
        notifySuccess('Обновлено')
      } else {
        await createCar(payload)
        notifySuccess('Создано')
      }
      dlgVisible.value = false
      await load({ plate: plate.value, owner: owner.value })
    } catch (e) {
      notifyError(e)
    } finally {
      dlgLoading.value = false
    }
  })
}

async function remove(row: CarDto) {
  try {
    await ElMessageBox.confirm(`Удалить авто #${row.id}?`, 'Подтверждение', { type: 'warning' })
    await deleteCar(row.id)
    notifySuccess('Удалено')
    await load({ plate: plate.value, owner: owner.value })
  } catch (e) {
    if ((e as any)?.toString?.().includes('cancel')) return
    notifyError(e)
  }
}

onMounted(() => load({ plate: plate.value, owner: owner.value }))
</script>

<style scoped>
.box { display: flex; flex-direction: column; gap: 12px; }
.toolbar { display: flex; gap: 12px; align-items: center; justify-content: space-between; flex-wrap: wrap; }
.filters { display: flex; gap: 10px; flex-wrap: wrap; max-width: 740px; flex: 1; }
.hint { margin-top: 6px; font-size: 12px; opacity: 0.75; }
.pager { display: flex; justify-content: flex-end; }
</style>
