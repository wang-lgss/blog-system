<template>
    <div class="all">
        <button class="clean" @click="clean">删除全部</button>
        <ul>
            <li 
                v-for="article in articles" 
                :key="article.articleId"
                @click="detailedView(article)"
            >
                <button class="delete" @click="myDelete(article.articleId)">✕</button>
                <h2>{{article.title}}</h2>
                <hr>
                <p>{{article.content}}</p>
                <span>
                    作者：{{article.author}}&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
                    发布时间：{{article.createTime}}
                </span>
            </li>
        </ul>
    </div>
</template>

<script>
export default {
    name:'MyArticle',
    data() {
        return {
            articles:[],
            wantDelete:[]
        }
    },
    methods: {
        detailedView(article){
            this.$router.push({
                name:'DetailedArticle',
                query:{articleId:article.articleId}
            })
        },
        myDelete(id) {
            for(let i = 0; i < this.articles.length; i++) {
                if(id === this.articles[i].articleId) {
                    this.wantDelete.push(this.articles[i].articleId)
                    this.articles.splice(i,1)
                }
            }
        },
        clean() {
            this.articles = []
            this.$axios.post('/CleanMyArticle').then(
                response => {
                    if (response.data.state) {
                        console.log("清空成功！")
                    } else {
                        console.log("清空失败！",response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        }
    },
    created() {
        this.$axios.post('/LoadMyArticle').then(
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
    },
    beforeRouteLeave(to, from, next) {
        if(this.wantDelete.length) {
            this.$axios.post('/DeleteMyArticle',{wantDelete:this.wantDelete}).then(
                response => {
                    if(response.data.state) {
                        console.log("删除成功！")
                    } else {
                        console.log("删除失败！",response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        }
        next()
    }
}
</script>

<style scoped>
.clean {
    position: absolute;
    top: -55px;
    right: 20px;
    right: 100px;
    color: grey;
    background-color: white;
    border: none;
    cursor: pointer;
}
.delete {
    position: absolute;
    right: 15px;
    top: 15px;
    font-size: 14px;
    background-color: white;
    border: none;
    cursor: pointer;
}
.all {
    position: relative;
    margin-top: 60px;
    padding: 0 100px;
}
ul {
    list-style-type: none;
}
li {
    position: relative;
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