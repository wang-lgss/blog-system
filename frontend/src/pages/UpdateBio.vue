<template>
    <div class="all">
        <div class="userinput">
            <span>简介：</span>
            <textarea cols="30" rows="3" v-model="bio" placeholder="内容不超过100字"></textarea>
        </div>
        <div class="buttons">
            <button @click="update">确认</button>
            <button @click="$router.back()">返回</button>
        </div>
    </div>
</template>

<script>
export default {
    name:'UpdateBio',
    data() {
        return {
            bio:this.$store.state.bio
        }
    },
    methods: {
        update() {
            if(this.bio.length > 100) {
                alert("内容不能超过100字！")
            } else {
                this.$axios.post('/UpdateBio',{bio:this.bio}).then(
                    response => {
                        if(response.data.state) {
                            alert("修改成功！")
                            this.$store.commit('setBio',this.bio)
                            this.$router.back()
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
}
</script>

<style scoped>
textarea::placeholder {
    font-size: 12px; /* 设置placeholder字体大小 */
}
.userinput {
    display: flex;
    justify-content: center;
}
textarea {
    padding: 10px;
    font-size: 18px;
    /* 删除聚焦时的样式 */
    outline: none;
    /* 禁止用户调整文本区域的大小 */
    resize: none; 
}
.userinput span {
    font-size: 20px;
}
button {
    height: 40px;
    width: 100px;
    border: none;
    background-color: rgba(0, 0, 0, 0.07);
    font-size: 18px;
    margin-left: 50px;
    margin-right: 50px;
    border-radius: 5px;
}
button:hover {
    background-color: rgba(0, 0, 0, 0.15);
}
.buttons {
    margin-top: 45px;
    text-align: center;
}
.all {
    margin-top: 30px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
}
</style>