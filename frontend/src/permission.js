import router from './router'
import { getToken } from '@/utils/auth'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'
import { loadDicts } from '@/utils/dict'

const whiteList = ['/login', '/404']

let routesLoaded = false

export function setRoutesLoaded(val) { routesLoaded = val }

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const permissionStore = usePermissionStore()
  const hasToken = getToken()

  if (!hasToken) {
    if (whiteList.indexOf(to.path) !== -1) {
      next()
    } else {
      next(`/login?redirect=${to.path}`)
    }
    return
  }

  if (to.path === '/login') {
    next({ path: '/dashboard' })
    return
  }

  if (!routesLoaded) {
    try {
      await userStore.getInfo()
      const menus = await userStore.getRouters()
      if (menus && Array.isArray(menus) && menus.length > 0) {
        permissionStore.generateRoutes(menus)
      }
      await loadDicts()
      routesLoaded = true
    } catch {
      userStore.resetToken()
      next(`/login?redirect=${to.path}`)
      return
    }
  }

  if (to.matched.length === 0) {
    next('/404')
  } else {
    next()
  }
})
