<template>
  <div class="page">
    <el-alert
      title="Страница 2: бронирование/освобождение и оплата (поиск + пагинация)"
      type="info"
      show-icon
      :closable="false"
      class="mb"
    />

    <BookingsTable />
  </div>
</template>

<script setup lang="ts">
import BookingsTable from '@/pages/tabs/BookingsTable.vue'
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.mb {
  margin-bottom: 12px;
}
</style>
