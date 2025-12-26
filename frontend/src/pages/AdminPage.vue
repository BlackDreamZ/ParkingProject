<template>
  <div class="page">
    <el-alert
      title="Страница 1: учет мест, автомобилей, владельцев (CRUD + поиск + пагинация)"
      type="info"
      show-icon
      :closable="false"
      class="mb"
    />

    <el-tabs v-model="tab">
      <el-tab-pane label="Владельцы" name="owners">
        <OwnersTab />
      </el-tab-pane>

      <el-tab-pane label="Автомобили" name="cars">
        <CarsTab />
      </el-tab-pane>

      <el-tab-pane label="Места" name="spots">
        <SpotsTab />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import OwnersTab from '@/pages/tabs/OwnersTab.vue'
import CarsTab from '@/pages/tabs/CarsTab.vue'
import SpotsTab from '@/pages/tabs/SpotsTab.vue'

const tab = ref<'owners' | 'cars' | 'spots'>('owners')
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
