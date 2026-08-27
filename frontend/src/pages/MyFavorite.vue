<template>
    <div class="all">
        <ul>
            <li 
                v-for="article in articles" 
                :key="article.articleId"
                @click="detailedView(article)"
            >
                <h2>{{article.title}}</h2>
                <hr>
                <p>{{article.content}}</p>
                <span>作者：{{article.author}}&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;发布时间：{{article.createTime}}</span>
            </li>
        </ul>
    </div>
</template>

<script>
export default {
    name:'MyFavorite',
    data() {
        return {
            articles:[]
        }
    },
    methods: {
        detailedView(article){
            this.$router.push({
                name:'DetailedArticle',
                query:{articleId:article.articleId}
            })
        }
    },
    activated() {
        if(this.$store.state.isUpdFav) {
            this.$axios.post('/LoadFavorite').then(
                response => {
                    if(response.data.state) {
                        this.articles = response.data.articles
                    } else {
                        console.log("加载失败！",response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
            this.$store.commit('setIsUpdFav',false)
        }
    },
    beforeDestroy() {
        console.log("即将销毁")
    },
}
</script>

<style scoped>
.all {
    margin-top: 40px;
    padding: 0 100px;
}
ul {
    list-style-type: none;
}
li {
    box-sizing: border-box; /* 宽高包含内边距和边框 */
    margin-bottom: 50px;
    padding: 30px 40px;
    height: 180px;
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
    font-size: 16px;
}
hr {
    margin-top: 10px;
    margin-bottom: 10px;
}
h2 {
    white-space: nowrap; /* 文本不自动换行 */
    overflow: hidden;  /* 溢出隐藏 */
    text-overflow: ellipsis; /* 使用省略号来表示被截断的文本 */
}
span {
    position: relative;
    top: 25px;
    font-size: 13px;
}
</style>