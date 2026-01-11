import { ElMessage } from 'element-plus'
import { pickApiMessage } from '@/api/http'

export function notifyError(err: unknown, title = 'Ошибка') {
  ElMessage({
    type: 'error',
    message: `${title}: ${pickApiMessage(err)}`,
    showClose: true,
    duration: 6000,
  })
}

export function notifySuccess(message: string) {
  ElMessage({
    type: 'success',
    message,
    showClose: true,
    duration: 2500,
  })
}
