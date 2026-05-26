import { defineStore } from 'pinia'
import router from '@/router'

const modules = import.meta.glob('@/views/**/*.vue')

function loadView(viewPath) {
  if (!viewPath) return null
  const key = `/src/views/${viewPath}`
  return modules[key] || null
}

function getNavChildren(children) {
  if (!children || !Array.isArray(children)) return []
  return children.filter(c => c.menuType === 'DIR' || c.menuType === 'MENU')
}

function menuPathToRelative(fullPath, parentPath) {
  if (!fullPath) return ''
  if (!parentPath) return fullPath.replace(/^\//, '')
  let rel = fullPath
  if (rel.startsWith(parentPath)) {
    rel = rel.substring(parentPath.length)
  }
  return rel.replace(/^\//, '')
}

function convertMenusToRoutes(menus, parentPath) {
  if (!menus || !Array.isArray(menus)) return []
  const routes = []
  parentPath = parentPath || ''

  for (const menu of menus) {
    if (menu.menuType === 'BTN') continue
    if (menu.visible === 0) continue

    const isDir = menu.menuType === 'DIR'
    const fullPath = menu.path || ''
    const relPath = menuPathToRelative(fullPath, parentPath)
    const navChildren = getNavChildren(menu.children)
    const hasChildren = navChildren.length > 0

    const route = {
      path: relPath,
      name: fullPath.replace(/\//g, '-').replace(/^-/, '') || 'menu-' + menu.id,
      meta: {
        title: menu.menuName,
        icon: menu.icon || '',
        fullPath: fullPath
      },
      hidden: menu.visible === 0
    }

    if (isDir && hasChildren) {
      route.redirect = navChildren[0].path || fullPath
      route.children = convertMenusToRoutes(menu.children, fullPath)
    } else if (menu.component) {
      const viewComponent = loadView(menu.component)
      if (viewComponent) {
        route.component = viewComponent
      }
    }

    routes.push(route)
  }
  return routes
}

export const usePermissionStore = defineStore('permission', {
  state: () => ({
    routes: [],
    addRoutes: []
  }),

  actions: {
    generateRoutes(menus) {
      const accessedRoutes = convertMenusToRoutes(menus)
      this.addRoutes = accessedRoutes

      const dashboardRoute = {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled', fullPath: '/dashboard' }
      }
      this.routes = [dashboardRoute, ...accessedRoutes]

      for (const route of accessedRoutes) {
        router.addRoute('Layout', route)
      }

      return accessedRoutes
    }
  }
})
