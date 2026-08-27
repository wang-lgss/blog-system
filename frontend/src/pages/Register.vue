<template>
    <div>
        <div class="in-login-box">
            <div class="userinput">
                <span>用户名：</span><input class="myinput" type="text" v-model="registerForm.username" placeholder="4-20位大小写字母、数字、下划线">
            </div>
            <div class="userinput">
                <span>账　号：</span><input class="myinput" type="text" v-model="registerForm.account" placeholder="6-20位数字">
            </div>
            <div class="userinput">
                <span>密　码：</span><input class="myinput" type="password" v-model="registerForm.password" placeholder="6-30位大小写字母、数字、点号">
            </div>
            <div class="userinput">
                <span>邮　箱：</span><input class="myinput" type="text" v-model="registerForm.email" placeholder="请输入有效邮箱">
            </div>
        </div>
        <div class="buttons">
            <button @click="$router.push('/hello-world/login')">返回</button>
            <button @click="next">下一步</button>
        </div>
    </div>
</template>

<script>
export default {
    name:'Register',
    data() {
        return {
            registerForm:{
                username:'',
                account:'',
                password:'',
                email:''
            }
        }
    },
    methods: {
        next(){
            this.$axios.post('/ValRegister',this.registerForm).then(
                response => {
                    if(response.data.state) {
                        this.$route.meta.verifyEntry = true
                        this.$router.push('/hello-world/verify-email-register')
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
.userinput {
    display: flex;
    align-items: center;
    justify-content: center;
}
.myinput {
    padding-left: 8px;
    height: 30px;
    width: 220px;
    margin: 9px 0;
    border: 1px solid rgba(0, 0, 0, 0.3);
    border-radius: 3px;
    outline: none;
    font-size: 15px;
}
.myinput::placeholder {
    font-size: 13px; /* 设置placeholder字体大小 */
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
    margin-top: 30px;
}
.buttons {
    margin-top: 30px;
    text-align: center;
}
</style>