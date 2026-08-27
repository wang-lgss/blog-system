<template>
    <div class="all" v-if="username && image">
        <nav>
            <ul>
                <li class="header">MyBlog</li>
                <li 
                    class="column"
                    :class="{selected:isSelectedHome[1]}" 
                    id="firstcol" 
                    @click="$router.push('/home/read-article')"
                >看看文章</li>
                <li 
                    class="column" 
                    :class="{selected:isSelectedHome[2]}" 
                    @click="$router.push('/home/publish-article')"
                >发布文章</li>
                <li 
                    class="column"
                    :class="{selected:isSelectedHome[3]}"  
                    @click="$router.push({name:'AccountInfo'})"
                >个人中心</li>
            </ul>
        </nav>
        <div class="welcome-router">
            <div class="welcome">
                <span>This &nbsp;&nbsp;is &nbsp;&nbsp;MyBlog</span>
                <img 
                    :src="image" 
                    @mouseenter="isEnterImg = true"
                    @mouseleave="isEnterImg = false"
                    :style="{transform: isShowInfo ? `scale(1.4)` : `scale(1)`}"
                    alt="profile picture"
                >
                <p>{{username}}</p>
                <!-- pointerEvents属性值为none时禁用鼠标事件，防止鼠标进入透明度为0的菜单时显示菜单 -->
                <div 
                    class='show-person-info'
                    :style="{
                        opacity: isShowInfo ? 1 : 0,
                        pointerEvents: isShowInfo ? 'auto' : 'none'
                    }"
                    @mouseenter="isEnterInfo = true"
                    @mouseleave="isEnterInfo = false"
                >
                    <div class="username">
                        <span>{{username}}</span>
                    </div>
                    <ul>
                        <li><router-link :to="{name: `AccountInfo`}">账号信息</router-link></li>
                        <li><router-link :to="{name: `MyArticle`}">我的作品</router-link></li>
                        <li><router-link :to="{name: `MyFavorite`}">我的收藏</router-link></li>
                        <li><router-link :to="{name: `MyFollow`}">我的关注</router-link></li>
                        <li><router-link :to="{name: `History`}">历史记录</router-link></li>
                        <li><a @click="backLogin">更换账号</a></li>
                    </ul>
                </div>
            </div>
            <keep-alive include="PublishArticle,ReadArticle,PersonalCenter,OtherCenter">
                <router-view></router-view>
            </keep-alive>
        </div>
    </div>
</template>

<script>
import { mapState } from 'vuex'
export default {
    name:'Home',
    data() {
        return {
            isEnterImg:false,
            isEnterInfo:false
        }
    },
    computed:{
        ...mapState(['username','image','isSelectedHome']),
        isShowInfo() {
            return this.isEnterImg || this.isEnterInfo
            // return true
        }
    },
    methods:{
        backLogin() {
            if(confirm('确认要登出当前账号吗？')) {
                localStorage.clear()
                this.$router.replace({name: `Login`})
            }
        }
    },
    created() {
        this.$axios.post('/LoadUserInfo').then(
            response => {
                if(response.data.state) {
                    this.$store.commit("setUsername",response.data.username)
                    this.$store.commit("setImage",response.data.imgSrc)
                    this.$store.commit("setAccount",response.data.account)
                    this.$store.commit("setEmail",response.data.email)
                    this.$store.commit("setBio",response.data.bio)
                } else {
                    console.log("加载失败！",response.data.message)
                }
            },
            error => {
                console.log("请求失败！",error.message)
            }
        )
    },
}
</script>

<style scoped>
.welcome img {
    position: absolute;
    right: 110px;
    width: 60px;
    border-radius: 50%;
    cursor: pointer;
    transition: 0.2s all linear;
    transform-origin: right top;
}
/* .welcome img:hover {
    transform: scale(1.3);
} */
nav {
    position: fixed;
    width: 10%;
    height: 100%;
}
ul {
    list-style-type: none;
}
.column {
    height: 50px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    margin: 30px 20px 30px;
    box-shadow: 0 0 10px 0px rgba(0, 0, 0, 0.5);
    border-radius: 25px;
}
.selected {
    background-color: rgba(0, 0, 0, 0.1);
}
.column:hover {
    background-color: rgba(0, 0, 0, 0.1);
}
.welcome {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 98%;
    flex: 0 0 10%;
    margin: 0 1% 0;
    box-shadow: 0 10px 10px 0 rgba(0, 0, 0, 0.3);
    z-index: 1;
}
.welcome > span {
    font-size: 30px;
}
.welcome p {
    position: absolute;
    right: 25px;
    font-family: "Times New Roman", Times, serif;
    cursor: pointer;
}
.header {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 50px;
    border-bottom: 1px solid rgba(0, 0, 0, 0.15);
    margin-bottom: 20px;
}
.welcome-router {
    position: fixed;
    margin-left: 10%;
    width: 90%;
    height: 100%;
    display: flex;
    flex-direction: column;
}
.welcome-router .welcome .show-person-info {
    width: 180px;
    /* height: 180px; */
    position: absolute;
    /* 
        100%为父元素高度，60px为图片高度，(100% - 60px) / 2是计算缩放后图片距离父元素上方的高度，
        由于变换原点为右上，所以缩放后的该高度和缩放前一致，
        (60px * 1.4) / 2是计算缩放后图片的一半高度
     */
    top: calc((100% - 60px) / 2 + (60px * 1.4) / 2);
    /*
        (60px * 1.4) / 2 计算缩放后图片宽度的一半，
        由于变换原点为右上，所以缩放后距离父元素右边的距离是不变的，也就是110px。
        - 180px / 2，减去菜单宽度的一半，就是right
     */
    right: calc((60px * 1.4) / 2 + 110px - 180px / 2);
    border-radius: 5px;
    z-index: -1;
    /* border: 1px solid black; */
    background-color: white;
    box-shadow: 0 0 10px 3px rgba(0,0,0,0.2);
    transition: 0.2s all linear;
}
/* .welcome img:hover ~ .show-person-info,
.welcome-router .welcome .show-person-info:hover {
    opacity: 1;
} */
.welcome .show-person-info .username {
    margin-top: 50px;
    /* margin-bottom: 20px; */
    text-align: center;
    font-size: 13px;
    color: black;
    /* background-color: aqua; */
    padding-bottom: 10px;
    border-bottom: 1px solid rgba(0, 0, 0, 0.2);
}
.welcome .show-person-info ul {
    border-radius: 5px;
}
.welcome .show-person-info ul li {
    /* background-color: purple; */
    line-height: 45px;
    text-align: center;
    /* border-bottom: 1px solid rgba(0, 0, 0, 0.2); */
    cursor: pointer;
}
.welcome .show-person-info ul li:hover {
    background-color: rgba(0, 0, 0, 0.1);
}
.welcome .show-person-info ul li:last-child {
    border: none;
}
.welcome .show-person-info ul li a {
    font-size: 15px;
    color: black;
    text-decoration: none;
    display: block;
}
</style>