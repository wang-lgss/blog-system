<template>
    <div class="content" ref="content">
        <div v-if="info !== ''">
            <div class="image">
                <img :src="info.image" alt="profile picture">
                <span class="username">{{info.username}}</span>
                <button class="follow" v-show="isFollow" @click="isFollow = !isFollow">已关注</button>
                <button class="follow" v-show="!isFollow" @click="follow()">＋关注</button>
                <span class="bio">{{info.bio || "这个人什么都没有写"}}</span>
            </div>
            <hr>    
            <div class="buttons">
                <button id="article-btn">TA的作品</button>
                <button @click="$router.back()">返回</button>
            </div>
            <OtherArticle :articles='articles'/>
        </div>
    </div>
</template>

<script>
import OtherArticle from '../components/OtherArticle'
export default {
    name:'OtherCenter',
    data() {
        return {
            info:'',
            isFollow:'',
            articles:[],
            scrollTop:0
        }
    },
    components:{OtherArticle},
    methods:{
        follow() {
            if(this.info.username === this.$store.state.username) {
                alert('不能关注自己！')
            } else {
                this.isFollow = !this.isFollow
            }
        }
    },

    beforeRouteLeave(to, from, next) {
        // 储存离开之前的滚轮位置
        this.scrollTop = this.$refs.content.scrollTop
        // 如果关注发生修改，且关注不为空则请求修改关注
        if(this.isFollow !== this.info.isFollow && this.isFollow !== '') {
            this.$axios.post('/UpdateUserFollow',{isFollow:this.isFollow,author:this.info.username}).then(
                response => {
                    if(response.data.state) {
                        console.log("用户关注修改成功！")
                    } else {
                        console.log("修改失败！",response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        }
        // 清空articles，以防后续进入其他用户主页articles未及时修改的情况
        this.articles = []
        next()
    },
    activated() {
        // 恢复滚动条位置
        this.$refs.content.scrollTop = this.scrollTop
        // 检查params，如果没有并且info中也为空，则返回我的关注。这一项是为了防止出现页面刷新，数据丢失
        if(this.$route.params.info === '[object Object]') {
            if(this.info === '') {
                this.$router.push({name:'MyFollow'})
                return
            }
        // 如果不为空，更新info和isFollow的值
        } else {
            this.info = this.$route.params.info
            this.isFollow = this.info.isFollow
        }
        // 如果info不为空，则加载用户的文章作品
        if(this.info !== '') {
            this.$axios.post('/LoadOtherArticle',{userId:this.info.userId}).then(
                response => {
                    if (response.data.state) {
                        this.articles = response.data.articles
                    } else {
                        console.log("加载失败！",message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        }
    }
}
</script>

<style scoped>
.username {
    font-size: 18px;
}
.bio {
    font-size: 12px;
}
.follow {
    /* 透明背景 */
    background-color: transparent;
    border: none;
    margin: 10px 0;
    cursor: pointer;
    font-size: 12px;
}
#article-btn {
    background-color: rgba(0, 0, 0, 0.1);
}
.buttons {
    text-align: center;
}
.buttons button {
    margin: 0 10px;
    height: 50px;
    width: 120px;
    font-size: 20px;
    border: none;
    background-color: white;
}
.buttons button:hover {
    background-color: rgba(0, 0, 0, 0.1);
}
hr {
    margin: 20px 0;
}
.image {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
}
.image img {
    width: 100px;
    border-radius: 50%;
    margin: 40px 0 10px 0;
}
.content {
    overflow: auto;
    flex: 1;
    padding: 5%;
    padding-top: 0;
}

</style>