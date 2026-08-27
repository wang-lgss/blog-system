<template>
    <div class="all">
        <div>
            <div class="userinput">
                <span>邮　箱：</span><input 
                    class="myinput2" 
                    type="text" 
                    :placeholder="tip[myClass].input"
                    v-model="email"
                >
            </div>
            <div class="userinput">
                <span>验证码：</span><input 
                    class="myinput" 
                    type="text" 
                    placeholder="请输入验证码"
                    v-model="inputForm.inputCaptcha"
                >        
                <button class="getCaptcha" @click="getCaptcha">获取验证码</button>
            </div>
        </div>
        <div class="buttons">
            <button @click="$router.back()">返回</button>
            <button @click="next">{{tip[myClass].button}}</button>
        </div>
    </div>
</template>

<script>
export default {
    name:'VerifyEmail',
    data() {
        return {
            email:'',
            tip:{
                old:{
                    input:'请输入原邮箱',
                    button:'下一步',
                    next:'/ValOECaptcha',
                    getCaptcha:'/ValOldEmail'
                },
                new:{
                    input:'请输入新邮箱',
                    button:'更换',
                    next:'/ValNECaptcha',
                    getCaptcha:'/ValNewEmail'
                }
            },
            inputForm:{
                inputCaptcha:'',
                token:''
            }
        }
    },
    watch:{
        myClass(newValue){
            if(newValue === 'new' && !this.$route.meta.verifyEntry) {
                alert("请先进行原邮箱验证！")
                this.$router.push({
                    name:'VerifyEmail',
                    query:{myClass:'old'}
                })
            } else {
                this.$route.meta.verifyEntry = false
            }
        }
    },
    computed:{
        myClass() {
            return this.$route.query.myClass || 'old'
        }
    },
    methods: {
        next() {
            this.inputForm.token = sessionStorage.getItem('token')
            this.$axios.post(this.tip[this.myClass].next,this.inputForm).then(
                response => {
                    if(response.data.state) {
                        sessionStorage.removeItem('token');
                        if(this.myClass === 'old') {
                            this.$route.meta.verifyEntry = true
                            this.$router.push({
                                name:'VerifyEmail',
                                query:{myClass:'new'},
                            })
                            this.email = ''
                            this.inputForm.inputCaptcha = ''
                        } else if(this.myClass === 'new') {
                            alert("修改成功！")
                            this.$router.push({name:'AccountInfo'})
                            location.reload();
                        } else {
                            this.$router.push({name:'AccountInfo'})
                        }                       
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
            this.$axios.post(this.tip[this.myClass].getCaptcha,{email:this.email}).then(
                response => {
                    if(response.data.state) {
                        console.log("用时：",(Date.now() - time) / 1000,"s")
                        sessionStorage.setItem('token',response.data.token)
                        alert("验证码获取成功，请注意查收邮件！")
                    } else {
                        alert(response.data.message)
                    }
                },
                error => {
                    console.log("请求失败！",error.message)
                }
            )
        },
    },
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
.userinput span {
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