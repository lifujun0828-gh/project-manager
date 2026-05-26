import { reactive } from 'vue'
import { getDictsByType } from '@/api/system'

const dictCache = reactive({})
let loaded = false

export async function loadDicts() {
  if (loaded) return
  const types = ['project_type', 'project_status', 'work_type', 'contract_type', 'expense_type', 'income_type', 'priority', 'business_type']
  const results = await Promise.allSettled(types.map(t => getDictsByType(t)))
  types.forEach((t, i) => {
    const r = results[i]
    if (r.status === 'fulfilled' && r.value?.code === 200) {
      dictCache[t] = {}
      for (const item of r.value.data) {
        dictCache[t][String(item.dictValue)] = item.dictLabel
      }
    }
  })
  loaded = true
}

export function getDictLabel(dictType, value) {
  if (value === null || value === undefined) return ''
  const map = dictCache[dictType]
  if (!map) return String(value)
  return map[String(value)] || String(value)
}

export function getDictMap(dictType) {
  return dictCache[dictType] || {}
}

export function getDictOptions(dictType) {
  const map = dictCache[dictType] || {}
  return Object.entries(map).map(([value, label]) => ({ value, label }))
}
