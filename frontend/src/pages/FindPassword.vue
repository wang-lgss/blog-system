<template>
    <div>
        <div class="in-login-box">
            <div class="userinput">
                <span>账号：</span><input class="myinput" type="text" v-model="findForm.authInput" placeholder="请输入账号">
            </div>
            <div class="userinput">
                <span>邮箱：</span><input class="myinput" type="text" v-model="findForm.email" placeholder="请输入邮箱">
            </div>
        </div>
        <div class="buttons">
            <button @click="$router.push('/hello-world/login')">返回</button>
            <button @click="goFind">下一步</button>
        </div>
    </div>
</template>

<script>
export default {
    name:'FindPassword',
    data() {
        return {
            findForm:{
                authInput:'',
                email:''
            }
        }
    },
    methods: {
        goFind(){
            this.$axios.post('/ValFindPwd',this.findForm).then(
                response => {
                    if(response.data.state) {
                        this.$route.meta.verifyEntry = true
                        this.$router.push('/hello-world/verify-email-findpwd')
                    } else {
                        alert(response.data.message)
                    }
                },
                erorr => {
                    console.log("请求失败！",erorr.message)
                }
            )
        }
    },
}
</script>

<style scoped>
.userinput {
    display: flex;
    align-items: center;
    justify-content: center;
}
.myinput {
    padding-left: 8px;
    height: 30px;
    width: 200px;
    margin: 18px 0;
    border: 1px solid rgba(0, 0, 0, 0.3);
    border-radius: 3px;
    outline: none;
    font-size: 15px;
}
.in-login-box span {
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

.in-login-box {
    margin-top: 45px;
}
.buttons {
    margin-top: 45px;
    text-align: center;
}
</style>