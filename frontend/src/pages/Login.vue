<template>
    <div>
        <div class="in-login-box">
            <div class="userinput">
                <span>账号：</span><input 
                    class="myinput" 
                    type="text" 
                    @keyup.enter="login" 
                    v-model="loginForm.authInput" 
                    placeholder="请输入账号"
                >
            </div>
            <div class="userinput">
                <span>密码：</span><input 
                    class="myinput" 
                    type="password" 
                    @keyup.enter="login" 
                    v-model="loginForm.password" 
                    placeholder="请输入密码"
                >
            </div>
            <router-link class="forgetps" to="/hello-world/find-password">忘记密码</router-link>
        </div>
        <div class="buttons">
            <button @click="$router.push('/hello-world/register')">注册</button>
            <button @click="login">登录</button>
        </div>
    </div>
</template>

<script>
export default {
    name:'Login',
    data() {
        return {
            loginForm:{
                authInput:'',
                password:''
            }
        }
    },
    methods: {
        login(){
            this.$axios.post('/Login',this.loginForm).then(
                response => {
                    if(response.data.state) {
                        this.$router.push('/home/read-article')
                    } else {
                        alert(response.data.message)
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
.forgetps {
    position: relative;
    left: 141px;
    bottom: 10px;
    text-decoration: none;
    color: grey;
    font-size: 12px;
}
</style>