<template>
    <div class="all">
        <div class="login-box">
            <div class="welcome">
                <span>welcome</span>
            </div>
            <hr>
            <keep-alive include="Register">
                <router-view></router-view>
            </keep-alive>
        </div>
    </div>
</template>

<script>
export default {
    name:'HelloWorld',
}
</script>

<style scoped>
.welcome {
    font-weight: bold;
    font-family: "Times New Roman", Times, serif;
    font-size: 40px;
    margin-top: 25px;
    margin-bottom: 25px;
    text-align: center;
}
.all {
    background-color: #F0EFF2;
    display: flex;
    justify-content: center;
    align-items: center;
    height: 100vh;
}
.login-box {
    border-radius: 10px;
    width: 550px;
    height: 450px;
    background-color: white;
    box-shadow: 0 0 30px 1px rgba(0, 0, 0, 0.5);
}
</style>