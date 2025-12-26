<template>
  <div class="box">
    <div class="toolbar">
      <el-input
        v-model="q"
        placeholder="Поиск по ФИО..."
        clearable
        @clear="reloadFirst"
        @keyup.enter="reloadFirst"
        style="max-width: 320px"
      />
      <el-button type="primary" @click="openCreate">Добавить</el-button>
    </div>

    <el-table :data="items" v-loading="loading" stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="fullName" label="ФИО" min-width="240" />
      <el-table-column label="Телефон" min-width="160">
        <template #default="{ row }">{{ dash(row.phone) }}</template>
      </el-table-column>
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

    <el-dialog v-model="dlgVisible" :title="dlgTitle" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="ФИО" prop="fullName">
          <el-input v-model="form.fullName" />
        </el-form-item>
        <el-form-item label="Телефон" prop="phone">
          <el-input v-model="form.phone" />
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
import { createOwner, deleteOwner, fetchOwners, updateOwner, type OwnerDto } from '@/api/owners'
import { usePagedLoader } from '@/composables/usePagedLoader'
import { fmtDateTime, dash } from '@/utils/format'
import { notifyError, notifySuccess } from '@/ui/notify'

const q = ref('')
const { items, loading, page, size, totalItems, load } = usePagedLoader(fetchOwners, { page: 0, size: 10, sort: 'createdAt,desc' })

async function reloadFirst() {
  await load({ query: q.value, page: 0 })
}

function onPage(p1: number) {
  load({ query: q.value, page: p1 - 1 })
}

function onSize(s: number) {
  load({ query: q.value, size: s, page: 0 })
}

// Dialog state
const dlgVisible = ref(false)
const dlgLoading = ref(false)
const editId = ref<number | null>(null)

const dlgTitle = computed(() => (editId.value ? `Редактирование владельца #${editId.value}` : 'Новый владелец'))

const form = reactive<{ fullName: string; phone: string | null }>({
  fullName: '',
  phone: null,
})

const rules: FormRules = {
  fullName: [{ required: true, message: 'Введите ФИО', trigger: 'blur' }],
  phone: [{ max: 50, message: 'Максимум 50 символов', trigger: 'blur' }],
}

const formRef = ref<FormInstance>()

function openCreate() {
  editId.value = null
  form.fullName = ''
  form.phone = null
  dlgVisible.value = true
}

function openEdit(row: OwnerDto) {
  editId.value = row.id
  form.fullName = row.fullName
  form.phone = row.phone
  dlgVisible.value = true
}

async function save() {
  if (!formRef.value) return
  await formRef.value.validate(async (ok) => {
    if (!ok) return
    dlgLoading.value = true
    try {
      if (editId.value) {
        await updateOwner(editId.value, { fullName: form.fullName, phone: form.phone })
        notifySuccess('Обновлено')
      } else {
        await createOwner({ fullName: form.fullName, phone: form.phone })
        notifySuccess('Создано')
      }
      dlgVisible.value = false
      await load({ query: q.value })
    } catch (e) {
      notifyError(e)
    } finally {
      dlgLoading.value = false
    }
  })
}

async function remove(row: OwnerDto) {
  try {
    await ElMessageBox.confirm(`Удалить владельца #${row.id}?`, 'Подтверждение', { type: 'warning' })
    await deleteOwner(row.id)
    notifySuccess('Удалено')
    await load({ query: q.value })
  } catch (e) {
    if ((e as any)?.toString?.().includes('cancel')) return
    notifyError(e)
  }
}

onMounted(() => load({ query: q.value }))
</script>

<style scoped>
.box { display: flex; flex-direction: column; gap: 12px; }
.toolbar { display: flex; gap: 12px; align-items: center; justify-content: space-between; flex-wrap: wrap; }
.pager { display: flex; justify-content: flex-end; }
</style>
