<template>
    <div class="all">
        <div>
            <div class="userinput">
                <span>旧密码：</span><input class="myinput" type="text" v-model="pwdForm.oldPwd" placeholder="请输入旧密码">
            </div>
            <div class="userinput">
                <span>新密码：</span><input class="myinput" type="text" v-model="pwdForm.newPwd" placeholder="6-30位大小写字母、数字、点号">
            </div>
        </div>
        <div class="buttons">
            <button @click="update">确认</button>
            <button @click="$router.back()">返回</button>
        </div>
    </div>
</template>

<script>
export default {
    name:'UpdatePwd',
    data() {
        return {
            pwdForm:{
                oldPwd:'',
                newPwd:''
            }
        }
    },
    methods: {
        update() {
            this.$axios.post('/UpdatePwd',this.pwdForm).then(
                response => {
                    if(response.data.state) {
                        alert("密码修改成功！")
                        this.$router.back()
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
}
</script>

<style scoped>
.myinput::placeholder {
    font-size: 13px; /* 设置placeholder字体大小 */
}
.userinput {
    display: flex;
    align-items: center;
    justify-content: center;
}
.myinput {
    padding-left: 8px;
    height: 30px;
    width: 220px;
    margin: 18px 0;
    border: 1px solid rgba(0, 0, 0, 0.3);
    border-radius: 3px;
    outline: none;
    font-size: 15px;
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