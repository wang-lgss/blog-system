<template>
    <div class="all">
        <div class="info">
            <div class="eachinfo">
                <span>头　像：</span>&nbsp;<img :src="image" alt="profile picture">
                <button @click="$router.push({name:'UpdateImage'})">修改</button>
            </div>
            <div class="eachinfo">
                <span>用户名：{{username}}</span>
                <button @click="$router.push({name:'UpdateUsername'})">修改</button>
            </div>
            <div class="eachinfo">
                <span>账　号：{{account}}</span>
            </div>
            <div class="eachinfo">
                <span>密　码：******</span>
                <button @click="$router.push({name:'UpdatePwd'})">修改</button>
            </div>
            <div class="eachinfo">
                <span>邮　箱：{{email}}</span>
                <button @click="$router.push('/home/personal-center/verify-email?myClass=old')">修改</button>
            </div>
            <div class="eachinfo">
                <span>简　介：{{bio || "什么都没有"}}</span>
                <button @click="$router.push({name:'UpdateBio'})">修改</button>
            </div>
        </div>
    </div>
</template>

<script>
import { mapState } from 'vuex'
export default {
    name:'AccountInfo',
    computed:{
        ...mapState(['username','account','image','email','bio'])
    }
}
</script>

<style scoped>
.eachinfo button {
    position: absolute;
    right: -50px;
}
.eachinfo span {
    font-size: 18px;
}
.eachinfo {
    position: relative;
    height: 50px;
    display: flex;
    align-items: center;
}
.info {
    min-width: 300px;
}
img {
    width: 50px;
    border-radius: 50%;
}
.all {
    margin-top: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
}
</style>