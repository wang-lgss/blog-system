<template>
    <div>
        <div class="in-login-box">
            <div class="userinput">
                <span>验证码：</span><input 
                    class="myinput" 
                    type="text" 
                    placeholder="请输入验证码"
                    v-model="inputForm.inputCaptcha"
                >        
                <button class="getCaptcha" @click="getCaptcha">获取验证码</button>
            </div>
            <div class="userinput">
                <span>新密码：</span><input 
                class="myinput2" 
                type="text" 
                placeholder="6-30位大小写字母、数字、点号"
                v-model="inputForm.newPwd"
            >  
            </div>
        </div>
        <div class="buttons">
            <button @click="$router.back()">上一步</button>
            <button @click="updatePwd">更改</button>
        </div>
    </div>
</template>

<script>
export default {
    name:'VerifyEmailFindPwd',
    data() {
        return {
            inputForm:{
                inputCaptcha:'',
                newPwd:'',
                token:''
            }
        }
    },
    methods: {
        updatePwd(){
            this.inputForm.token = sessionStorage.getItem('token')
            this.$axios.post('/FindPwd',this.inputForm).then(
                response => {
                    if(response.data.state) {
                        sessionStorage.removeItem('token');
                        alert("密码修改成功！")
                        this.$router.push('/hello-world/login')
                    } else {
                        alert(response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        },
        getCaptcha(){
            const time = Date.now()
            alert("验证码获取中，这可能需要十几秒")
            this.$axios.post('/GetCaptcha').then(
                response => {
                    console.log(response)
                    console.log(response.headers.authorization)
                    if(response.data.state) {
                        console.log("用时：",(Date.now() - time) / 1000,"s")
                        sessionStorage.setItem('token',response.data.token)
                        alert("验证码获取成功，请注意查收邮件！")
                    } else {
                        console.log("验证码获取失败！",response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        },
        startCountdown(){
            if (this.intervalId !== null) {
                clearInterval(this.intervalId);
            }
            this.countdown = 60;
            this.intervalId = setInterval(() => {
                if (this.countdown > 0) {
                    this.countdown--;
                } else {
                    clearInterval(this.intervalId);
                    this.intervalId = null;
                }
            }, 1000);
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
.getCaptcha {
    padding: 0 7px;
    height: 35px;
    width: 75px;
    border: 1px solid rgba(0, 0, 0, 0.3);
    border-left: none;
    border-radius: 0 3px 3px 0;
    background-color: white;
    font-size: 12px;
    color: grey;
}
.getCaptcha:hover {
    cursor: pointer;
}
.myinput {
    box-sizing: border-box;
    padding-left: 8px;
    height: 35px;
    width: 170px;
    margin: 18px 0;
    border: 1px solid rgba(0, 0, 0, 0.3);
    border-right: none;
    border-radius: 3px 0 0 3px;
    outline: none;
    font-size: 16px;
}
.myinput2 {
    box-sizing: border-box;
    padding-left: 8px;
    height: 35px;
    width: 245px;
    margin: 18px 0;
    border: 1px solid rgba(0, 0, 0, 0.3);
    border-radius: 3px;
    outline: none;
    font-size: 15px;
}
.in-login-box span {
    font-size: 20px;
}
.buttons button {
    height: 40px;
    width: 100px;
    border: none;
    background-color: rgba(0, 0, 0, 0.07);
    font-size: 18px;
    margin-left: 50px;
    margin-right: 50px;
    border-radius: 5px;
}
.buttons button:hover {
    background-color: rgba(0, 0, 0, 0.15);
}
.in-login-box {
    margin-top: 50px;
}
.buttons {
    margin-top: 40px;
    text-align: center;
}
</style>