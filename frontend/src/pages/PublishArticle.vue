<template>
    <div class="content" ref="content">
        
        <div class="alltext">
            <div class="buttons">
                <button id="my-delete-btn" @click="myDelete">删除草稿</button>
                <button @click="save">保存</button>
                <button @click="publish">发布</button>
            </div>
            <input 
                class="title"
                type="text" 
                :placeholder="titleTip" 
                v-model="alltext.title" 
                @focus="titleTip = false" 
                @blur="titleTip='点击输入文章标题'"
            >
            <hr>
            <textarea 
                ref="textarea" 
                :placeholder="textTip" 
                v-model="alltext.content" 
                :style="{height:height}"
                @focus="textTip = false" 
                @blur="textTip='点击编辑文章内容'"
            ></textarea>
        </div>
    </div>
</template>

<script>
export default {
    name:'PublishArticle',
    data() {
        return {
            height:'auto',
            titleTip:'点击输入文章标题',
            textTip:'点击编辑文章内容',
            alltext:{
                title:'',
                content:''
            }
        }
    },
    methods: {
        myDelete() {
            this.$axios.post('/DeleteDraft').then(
                response => {
                    if(response.data.state) {
                        alert("删除成功！")
                        location.reload();
                    } else {
                        alert("删除失败！")
                        console.log("删除失败！",response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        },
        save(){
            let title = this.alltext.title.trim()
            let content = this.alltext.content.trim()
            if(title.length === 0) {
                alert('标题不能为空！')
                return
            }
            if(title.length > 24) {
                alert('标题过长！')
                return
            }
            if(content.length === 0) {
                alert('内容不能为空！')
                return
            }
            this.$axios.post('/SaveArticle',{title,content}).then(
                response => {
                    if(response.data.state) {
                        alert("保存成功！")
                    } else {
                        console.log(response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        },
        publish(){
            let title = this.alltext.title.trim()
            let content = this.alltext.content.trim()
            if(title.length === 0) {
                alert('标题不能为空！')
                return
            }
            if(title.length > 24) {
                alert('标题过长！')
                return
            }
            if(content.length === 0) {
                alert('内容不能为空！')
                return
            }
            const isConfirm = confirm("您确定要发布这篇文章吗？")
            if(isConfirm) {
                this.$axios.post('/PublishArticle',{title,content}).then(
                    response => {
                        if(response.data.state) {
                            this.alltext.title = ''
                            this.alltext.content = ''
                            alert("发表成功！")
                            location.reload();
                        } else {
                            console.log(response.data.message)
                        }
                    },
                    error => {
                        console.log("请求失败！",error.message)
                    }
                )
            }
        }
    },
    watch:{
        'alltext.content'(){
            const scrollTop = this.$refs.content.scrollTop;
            this.height = 'auto'
            this.$nextTick(() => {
                const scrollHeight = this.$refs.textarea.scrollHeight;
                this.height = scrollHeight + 'px'
                this.$nextTick(() => {
                    this.$refs.content.scrollTop = scrollTop;
                })
            })
        }
    },
    created() {
        this.$axios.post('/LoadDraft').then(
            response => {
                if(response.data.state) {
                    this.alltext.title = response.data.title
                    this.alltext.content = response.data.content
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
#my-delete-btn {
    font-size: 14px;
}
.buttons {
    position: absolute;
    /* margin: 50px 0; */
    text-align: center;
    top: 40px;
    right: 30px;
}
button {
    margin: 0 15px;
    height: 40px;
    width: 90px;
    border: none;
    background-color: rgba(0, 0, 0, 0.07);
    font-size: 16px;
    border-radius: 20px; 
}
button:hover {
    background-color: rgba(0, 0, 0, 0.15);
}
textarea {
    overflow: hidden; /* 隐藏滚动条 */
    resize: none; 
    /* 禁止用户调整文本区域的大小，以防他们重新启用滚动条 */
    /* min-height: 1000px; */
    width: 100%;
    font-size: 20px;
    outline: none;
    /* 删除聚焦时的样式 */
    border: none;
    line-height: 30px;
    /* background-color: aqua; */

}
.title {
    width: 100%;
    font-size: 30px;
    text-align: center;
    border: none;
    outline: none;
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
hr {
    margin: 10px 0 10px;
}
.content {
    overflow: auto;
    flex: 1;
    padding: 5%;
}
</style>