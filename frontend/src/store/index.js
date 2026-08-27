import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)
const actions = {

}

const mutations = {
    setUsername(state,value){
        state.username = value
    },
    setImage(state,value){
        state.image = value
    },
    setAccount(state,value){
        state.account = value
    },
    setEmail(state,value){
        state.email = value
    },
    setBio(state,value){
        state.bio = value
    },
    setIsSelectedHome(state,value){
        // 该数组后面三个布尔值是代表对于板块按钮是否高亮
        // 如果是上一次是零，代表这是第一次切换，不需要把上一次的位置设置为false，反之则需要设置为false
        if(state.isSelectedHome[0] !== 0) {
            state.isSelectedHome.splice(state.isSelectedHome[0],1,false)
        }
        // 把传入的索引位置设置为true
        state.isSelectedHome.splice(value,1,true)
        // 把这次索引赋给数组首位
        state.isSelectedHome.splice(0,1,value)
    },
    setIsSelectedPC(state,value){
        if(state.isSelectedPC[0] !== 0) {
            state.isSelectedPC.splice(state.isSelectedPC[0],1,false)
        }
        state.isSelectedPC.splice(value,1,true)
        state.isSelectedPC.splice(0,1,value)
    },
    setArticles(state,value){
        state.articles = value
    },
    setIsUpdFav(state,value){
        state.isUpdFav = value
    }
}

const state = {
    articles:[],
    username:'',
    image:'',
    account:'',
    email:'',
    bio:'',
    // 被选择的板块，该数字第一位是上一次选中的索引，默认是0
    isSelectedHome:[0,false,false,false],
    isSelectedPC:[0,false,false,false,false,false],
    isUpdFav:true
}
export default new Vuex.Store({
    actions,
    mutations,
    state
})