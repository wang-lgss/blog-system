import Vue from 'vue'
import App from './App.vue'

import VueRouter from 'vue-router'
import router from './router'

import store from './store'
import axios from './axios'

Vue.use(VueRouter)
Vue.config.productionTip = false
Vue.prototype.$axios = axios

new Vue({
    render: h => h(App),
    store,
    router,
    beforeCreate() {
        Vue.prototype.$bus = this
    }
}).$mount('#app')
