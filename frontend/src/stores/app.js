import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', {
  state: () => ({
    sidebarOpened: true,
    sidebarWithoutAnimation: false
  }),

  actions: {
    toggleSidebar() {
      this.sidebarOpened = !this.sidebarOpened
    }
  }
})
