import VueRouter from 'vue-router'
import store from '../store'

import HelloWorld from '../pages/HelloWorld'
import Home from '../pages/Home'
import Login from '../pages/Login'
import Register from '../pages/Register'
import FindPassword from '../pages/FindPassword'
import ReadArticle from '../pages/ReadArticle'
import PublishArticle from '../pages/PublishArticle'
import VerifyEmailRegister from '../pages/VerifyEmailRegister'
import VerifyEmailFindPwd from '../pages/VerifyEmailFindPwd'
import DetailedArticle from '../pages/DetailedArticle'
import PersonalCenter from '../pages/PersonalCenter'
import AccountInfo from '../pages/AccountInfo'
import UpdateImage from '../pages/UpdateImage'
import UpdateUsername from '../pages/UpdateUsername'
import UpdatePwd from '../pages/UpdatePwd'
import VerifyEmail from '../pages/VerifyEmail'
import MyFavorite from '../pages/MyFavorite'
import MyFollow from '../pages/MyFollow'
import History from '../pages/History'
import UpdateBio from '../pages/UpdateBio'
import MyArticle from '../pages/MyArticle'
import OtherCenter from '../pages/OtherCenter'

// import HomeView from '../views/HomeView.vue'
// 获取原型对象push函数
const originalPush = VueRouter.prototype.push
// 获取原型对象replace函数
const originalReplace = VueRouter.prototype.replace
// 修改原型对象中的push函数
VueRouter.prototype.push = function push(location){
    return originalPush.call(this , location).catch(err=>err)
}
// 修改原型对象中的replace函数
VueRouter.prototype.replace = function replace(location){
    return originalReplace.call(this , location).catch(err=>err)
}
const router = new VueRouter({
    routes:[
        {
            path:'/',
            redirect:'/home'
        },
        {
            name:'HelloWorld',
            path:'/hello-world',
            component:HelloWorld,
            children:[
                {
                    name:'Login',
                    path:'login',
                    component:Login
                },
                {   
                    name:'Register',
                    path:'register',
                    component:Register,
                    meta:{
                        verifyEntry:false
                    }
                },
                {
                    name:'FindPassword',
                    path:'find-password',
                    component:FindPassword,
                    meta:{
                        verifyEntry:false
                    }
                },
                {
                    name:'VerifyEmailRegister',
                    path:'verify-email-register',
                    component:VerifyEmailRegister,
                    beforeEnter: (to,from,next) => {
                        if(from.name === 'Register' && from.meta.verifyEntry) {
                            from.meta.verifyEntry = false
                            next()
                        } else {
                            alert("您还没有填写账号信息！")
                            next({name:'Register'})
                        }
                    }
                },
                {
                    name:'VerifyEmailFindPwd',
                    path:'verify-email-findpwd',
                    component:VerifyEmailFindPwd,
                    beforeEnter: (to,from,next) => {
                        if(from.name === 'FindPassword' && from.meta.verifyEntry) {
                            from.meta.verifyEntry = false
                            next()
                        } else {
                            alert("您还没有填写账号信息！")
                            next({name:'FindPassword'})
                        }
                    }
                }
            ]
        },
        {
            name:'Home',
            path:'/home',
            component:Home,
            redirect: { name: 'ReadArticle' },
            meta: { requireAuth: true },
            beforeEnter(to, from, next) {
                if(from.path === '/hello-world/login') {
                    store.commit('setUsername','')
                    store.commit('setImage','')
                }
                next()
            },
            children:[
                {
                    name:'ReadArticle',
                    path:'read-article',
                    component:ReadArticle,
                    beforeEnter(to,from,next) {
                        store.commit('setIsSelectedHome',1)
                        next()
                    }
                },
                {
                    name:'PublishArticle',
                    path:'publish-article',
                    component:PublishArticle,
                    beforeEnter(to,from,next) {
                        store.commit('setIsSelectedHome',2)
                        next()
                    }
                },
                {
                    name:'DetailedArticle',
                    path:'detailed-article',
                    component:DetailedArticle,
                    beforeEnter: (to,from,next) => {
                        if(
                            from.name === 'ReadArticle' || from.name === 'MyFavorite' || 
                            from.name === 'History' || from.name === 'MyArticle' || 
                            from.name === 'OtherCenter'
                        ) {
                            next()
                        } else {
                            next({name:'ReadArticle'})
                        }
                    }
                },
                {
                    name:'PersonalCenter',
                    path:'personal-center',
                    component:PersonalCenter,
                    redirect: { name: 'AccountInfo' },
                    beforeEnter(to,from,next) {
                        store.commit('setIsSelectedHome',3)
                        next()
                    },
                    children:[
                        {
                            name:'AccountInfo',
                            path:'account-info',
                            component:AccountInfo,
                            beforeEnter(to,from,next) {
                                store.commit('setIsSelectedPC',1)
                                next()
                            }
                        },
                        {
                            name:'UpdateImage',
                            path:'update-image',
                            component:UpdateImage
                        },
                        {
                            name:'UpdateUsername',
                            path:'update-username',
                            component:UpdateUsername
                        },
                        {
                            name:'UpdatePwd',
                            path:'update-pwd',
                            component:UpdatePwd
                        },
                        {
                            name:'UpdateBio',
                            path:'update-bio',
                            component:UpdateBio
                        },
                        {
                            name:'VerifyEmail',
                            path:'verify-email',
                            component:VerifyEmail,
                            meta:{verifyEntry:false},
                        },
                        

                        {
                            name:'MyArticle',
                            path:'my-article',
                            component:MyArticle,
                            beforeEnter(to,from,next) {
                                store.commit('setIsSelectedPC',2)
                                next()
                            }
                        },


                        {
                            name:'MyFavorite',
                            path:'my-favorite',
                            component:MyFavorite,
                            beforeEnter(to,from,next) {
                                store.commit('setIsSelectedPC',3)
                                next()
                            }
                        },


                        {
                            name:'MyFollow',
                            path:'my-follow',
                            component:MyFollow,
                            beforeEnter(to,from,next) {
                                store.commit('setIsSelectedPC',4)
                                next()
                            }
                        },


                        {
                            name:'History',
                            path:'history',
                            component:History,
                            beforeEnter(to,from,next) {
                                store.commit('setIsSelectedPC',5)
                                next()
                            }
                        },
                    ]
                },
                {
                    name:'OtherCenter',
                    path:'other-center/:info',
                    component:OtherCenter
                }
            ]
        }
    ]
})
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    if (to.matched.some(record => record.meta.requireAuth)) {
        if (!token) {
            next({name: 'Login'})
        } else {
            next()
        }
    } else {
        next()
    }
})
export default router