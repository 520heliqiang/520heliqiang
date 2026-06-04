import { ref } from 'vue'

let count = 0
export const globalLoading = ref(false)

export function startLoading() {
  count++
  globalLoading.value = true
}

export function stopLoading() {
  if (--count <= 0) {
    count = 0
    globalLoading.value = false
  }
}
