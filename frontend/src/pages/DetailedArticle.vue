<template>
    <div class="content" v-if="isLike !== '' && isFavorite !== '' && isFollow !== ''">
        <div class="alltext">
            <div class="otherinfo">
                <span class="author" @click="goOtherCenter(article.author)">作者：{{article.author}}</span>
                <button @click="follow(article.author)" v-show="!isFollow">＋关注</button>
                <button @click="follow(article.author)" v-show="isFollow">已关注</button>
                <span>发布时间：{{article.createTime}}</span>
            </div>
            <div class="buttons">
                <button @click="$router.back()">返&nbsp;&nbsp;回</button>
                <button @click="isLike = !isLike" v-show="!isLike">点&nbsp;&nbsp;赞</button>
                <button @click="isLike = !isLike" v-show="isLike">已&nbsp;点&nbsp;赞</button>
                <button @click="isFavorite = !isFavorite" v-show="!isFavorite">收&nbsp;&nbsp;藏</button>
                <button @click="isFavorite = !isFavorite" v-show="isFavorite">已&nbsp;收&nbsp;藏</button>
            </div>
            <span class="title">{{article.title}}</span>
            <hr>
            <pre>{{article.content}}</pre>
        </div>
    </div>
</template>

<script>
export default {
    name:'DetailedArticle',
    data() {
        return {
            articleId:this.$route.query.articleId,
            article:{},
            isFollow:'',
            isLike:'',
            isFavorite:'',
            oldIsFollow:'',
            oldIsLike:'',
            oldIsFavorite:'',
        }
    },
    methods: {
        follow(author) {
            if(author === this.$store.state.username) {
                alert("不能关注自己！")
            } else {
                this.isFollow = !this.isFollow
            }
        },
        goOtherCenter(author) {
            this.$axios.post('/LoadAuthorInfo',{author}).then(
                response => {
                    if(response.data.state) {
                        this.$router.push({
                            name:'OtherCenter',
                            params:{
                                info:{...response.data.info,isFollow:this.isFollow}
                            }
                        })
                    } else {
                        alert("加载失败！" + response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        },
        LoadArticle() {
            this.$axios.get('/LoadArticle',{params:{articleId:this.articleId}}).then(
                response => {
                    if(response.data.state) {
                        this.article = response.data.articles[0]
                        this.LoadArticleLikeAndFav()
                    } else {
                        console.log("加载文章失败！",response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        },
        LoadArticleLikeAndFav() {
            this.$axios.post('/LoadArticleLikeAndFav',{articleId:this.article.articleId}).then(
                response => {
                    if(response.data.state){
                        this.oldIsLike = response.data.isLike
                        this.oldIsFavorite = response.data.isFavorite

                        this.isLike = response.data.isLike
                        this.isFavorite = response.data.isFavorite
                        this.LoadUserFollow()
                    } else {
                        console.log("点赞或收藏加载失败！",response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        },
        LoadUserFollow() {
            this.$axios.post('/LoadUserFollow',{author:this.article.author}).then(
                response => {
                    if(response.data.state){
                        this.oldIsFollow = response.data.isFollow

                        this.isFollow = response.data.isFollow

                        this.UpdateHistoryRecord()
                    } else {
                        console.log("关注加载失败！",response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        },
        UpdateHistoryRecord() {
            this.$axios.post('/UpdateHistoryRecord',{articleId:this.article.articleId}).then(
                response => {
                    if(response.data.state) {

                    } else {
                        console.log("历史记录更新失败！",response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        }
    },
    // created(){
    //     this.LoadArticle()
    // },
    async created() {
        try {
            // 第一个请求：加载文章
            const response = await this.$axios.get('/LoadArticle',{params:{articleId:this.articleId}});
            if (response.data.state) {
                this.article = response.data.articles[0];
            } else {
                console.log("加载文章失败！", response.data.message);
            }
            // 第二个请求：加载点赞和收藏状态
            const response2 = await this.$axios.post('/LoadArticleLikeAndFav',{articleId:this.article.articleId });
            if (response2.data.state) {
                this.oldIsLike = response2.data.isLike;
                this.oldIsFavorite = response2.data.isFavorite;
    
                this.isLike = response2.data.isLike;
                this.isFavorite = response2.data.isFavorite;
            } else {
                console.log("点赞或收藏加载失败！", response2.data.message);
            }
            // 第三个请求：加载用户关注状态
            const response3 = await this.$axios.post('/LoadUserFollow',{author:this.article.author})
            if(response3.data.state){
                this.oldIsFollow = response3.data.isFollow

                this.isFollow = response3.data.isFollow
            } else {
                console.log("关注加载失败！",response3.data.message)
            }
            // 第四个请求：更新历史记录
            const response4 = await this.$axios.post('/UpdateHistoryRecord',{articleId:this.article.articleId})
            if(response4.data.state) {

            } else {
                console.log("历史记录更新失败！",response4.data.message)
            }
        } catch(error) {
            console.log("请求失败！", error.message);
        }
    },
    beforeRouteLeave(to,from,next){
        if(this.oldIsLike !== this.isLike || this.oldIsFavorite !== this.isFavorite) {
            if(this.oldIsFavorite !== this.isFavorite) {
                this.$store.commit('setIsUpdFav',true)
            }
            this.$axios.post('/UpdateArticleLikeAndFav',{
                articleId:this.article.articleId,
                isLike:this.isLike,
                isFavorite:this.isFavorite
            }).then(
                response => {
                    if(response.data.state) {
                        
                    } else {
                        console.log("点赞或收藏修改失败！",response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        }
        if(this.oldIsFollow !== this.isFollow) {
            this.$axios.post('/UpdateUserFollow',{
                author:this.article.author,
                isFollow:this.isFollow
            }).then(
                response => {
                    if(response.data.state) {

                    } else {
                        console.log("关注修改失败！",response.data.message)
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
.author {
    cursor: pointer;
}
.otherinfo * {
    margin-right: 15px;
}
.otherinfo button {
    background-color: white;
    border: none;
    cursor: pointer;
}
.otherinfo {
    position: absolute;
    top: 60px;
    font-size: 13px;
}
pre {
    width: 100%;
    white-space: pre-wrap; /* 使得 <pre> 标签内的文本既保留了格式，又能在必要时自动换行。 */
    word-wrap: break-word; /* 可选，用于处理长单词 */
    font-size: 20px;
}
.alltext {
    position: relative;
    box-sizing: border-box;
    margin: auto;
    width: 1000px;
    min-height: 1414px;
    padding: 120px;
    font-size: 18px;
    box-shadow: 0 0 30px 0 rgba(0, 0, 0, 0.3);
}
.buttons {
    position: absolute;
    /* margin: 50px 0; */
    text-align: center;
    top: 40px;
    right: 30px;
}
.buttons button {
    margin: 0 15px;
    height: 40px;
    width: 90px;
    border: none;
    background-color: rgba(0, 0, 0, 0.07);
    font-size: 15px;
    border-radius: 20px; 
}
.buttons button:hover {
    background-color: rgba(0, 0, 0, 0.15);
}
.title {
    display: inline-block;
    width: 100%;
    font-size: 30px;
    text-align: center;
    border: none;
    outline: none;
}
hr {
    margin: 10px 0 10px;
}
.content {
    overflow: auto;
    flex: 1;
    padding: 5%;
}
</style>