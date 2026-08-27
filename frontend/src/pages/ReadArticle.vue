<template>
    <div class="content" ref="content">
        <div class="search">
            <input type="text" class="myinput" ref="myinput" v-model="searchContent" @keydown.enter="search">
            <button v-show="searchContent" @click="clean">✕</button>
            <button @click="search">搜索</button>
        </div>
        <ul>
            <li 
                v-for="article in articles" 
                :key="article.articleId"
                @click="detailedView(article)"
            >
                <h1>{{article.title}}</h1>
                <hr>
                <p>{{article.content}}</p>
                <span>作者：{{article.author}}&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;发布时间：{{article.createTime}}</span>
            </li>
        </ul>
        <div class="tip" v-if="isShowTip">
            <p>这里什么都没有诶...</p>
        </div>
    </div>
</template>

<script>
export default {
    name:'ReadArticle',
    data() {
        return {
            isShowTip:false,
            searchContent:'',
            articles:[],
            scrollTop:0
        }
    },
    watch:{
        searchContent(newValue){
            if(newValue === '') {
                this.articles = this.$store.state.articles
                if(this.articles.length) {
                    this.isShowTip = false
                } else {
                    this.isShowTip = true
                }
            }
        }
    },
    methods: {
        clean() {
            this.searchContent = ''
            this.$refs.myinput.focus()
        },
        search(){
            if(this.searchContent.trim().length === 0) {
                alert("搜索内容不能为空！")
            } else {
                this.$axios.post('/SearchArticles',{searchContent:this.searchContent}).then(
                    response => {
                        if(response.data.state) {
                            this.articles = response.data.articles
                            if(this.articles.length) {
                                this.isShowTip = false
                            } else {
                                this.isShowTip = true
                            }
                        } else {
                            alert(response.data.message)
                        }
                    },
                    error => {
                        console.log("请求失败！",error.message)
                    }
                )
            }
        },
        detailedView(article){
            this.$router.push({
                name:'DetailedArticle',
                query:{articleId:article.articleId}
            })
        }
    },
    beforeRouteLeave(to, from, next) {
        this.scrollTop = this.$refs.content.scrollTop
        next()
    },
    activated() {
        this.$refs.content.scrollTop = this.scrollTop
    },
    created() {
        this.$axios.post('/LoadArticle').then(
            response => {
                if(response.data.state) {
                    this.$store.commit('setArticles',response.data.articles)
                    this.articles = response.data.articles
                    console.log(response)
                    if(this.articles.length) {
                        this.isShowTip = false
                    } else {
                        this.isShowTip = true
                    }
                } else {
                    console.log("加载文章失败！",response.data.message)
                }
            },
            error => {
                console.log("请求失败！",error.message)
            }
        )
    }
}
</script>

<style scoped>
.tip {
    position: relative;
    top: 50px;
    text-align: center;
}
.tip p {
    font-size: 20px;
    color: rgba(0, 0, 0, 0.6);
}
span {
    position: relative;
    top: 35px;
    font-size: 13px;
}
.content {
    overflow: auto;
    flex: 1;
    padding: 7%;
    padding-top: 0;
}
h1 {
    white-space: nowrap; /* 文本不自动换行 */
    overflow: hidden;  /* 溢出隐藏 */
    text-overflow: ellipsis; /* 使用省略号来表示被截断的文本 */
}
.search {
    
    position: relative;
    display: flex;
    align-items: center; /* 垂直居中 */
    justify-content: center; /* 水平居中 */
    margin-top: 50px;
    margin-bottom: 50px;
}
/* 清除按钮 */
.search button:nth-of-type(1) {
    position: absolute;
    left: 895px;
    /* height: 40px; */
    /* width: 25px; */
    background-color: white;
    /* background-color: aqua; */
    border: none;
    /* border-top: 1px solid rgba(0, 0, 0, 0.3);
    border-bottom: 1px solid rgba(0, 0, 0, 0.3); */
    cursor: pointer;
}
/* 搜索按钮 */
.search button:nth-of-type(2) { 
    height: 40px;
    width: 80px;
    background-color: rgba(0, 0, 0, 0.07);
    font-size: 18px;
    border-radius: 0 20px 20px 0; 
    border: 1px solid rgba(0, 0, 0, 0.3);
}
.search button:nth-of-type(2):hover {
    background-color: rgba(0, 0, 0, 0.15);
}
.myinput {
    outline: none;  /*去掉默认焦点样式 */
    box-sizing: border-box;
    font-size: 16px;
    padding-left: 20px;
    padding-right: 28px;
    height: 40px;
    width: 600px;
    border: 1px solid rgba(0, 0, 0, 0.3);
    border-right: none;
    border-radius: 20px 0 0 20px;
}
hr {
    margin-top: 10px;
    margin-bottom: 10px;
}
ul {
    list-style-type: none;
}
li {
    box-sizing: border-box; /* 宽高包含内边距和边框 */
    margin-bottom: 50px;
    padding: 40px;
    height: 220px;
    box-shadow: 0 0 20px 0px rgba(0, 0, 0, 0.5);
    /* 当元素的任何可过渡属性(all)发生变化时，这个变化将在0.3秒内以ease缓动函数的方式平滑过渡。 */
    transition: all 0.3s ease;
    cursor: pointer;
}
li:hover {
    transform: scale(0.97);
}
li p {
    white-space: nowrap; /* 文本不自动换行 */
    overflow: hidden;  /* 溢出隐藏 */
    text-overflow: ellipsis; /* 使用省略号来表示被截断的文本 */
    font-size: 18px;
}
</style>