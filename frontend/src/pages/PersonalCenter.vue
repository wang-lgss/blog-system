<template>
    <div class="content" ref="content">
        <div class="image">
            <img :src="image" alt="profile picture">
            <span>{{username}}</span>
        </div>
        <hr>
        <div class="buttons">
            <button 
                :class="{selected:isSelectedPC[1]}" 
                @click="$router.push({name:'AccountInfo'})"
            >账号信息</button>
            <button 
                :class="{selected:isSelectedPC[2]}"
                @click="$router.push({name:'MyArticle'})"
            >我的作品</button>
            <button 
                :class="{selected:isSelectedPC[3]}"
                @click="$router.push({name:'MyFavorite'})"
            >我的收藏</button>
            <button 
                :class="{selected:isSelectedPC[4]}"
                @click="$router.push({name:'MyFollow'})"
            >我的关注</button>
            <button 
                :class="{selected:isSelectedPC[5]}"
                @click="$router.push({name:'History'})"
            >历史记录</button>
        </div>
        <keep-alive include="MyFavorite">
            <router-view></router-view>
        </keep-alive>
    </div>
</template>

<script>
import { mapState } from 'vuex'
export default {
    name:'PersonalCenter',
    data() {
        return {
            scrollTop:0
        }
    },
    computed:{
        ...mapState(['isSelectedPC','image','username'])
    },
    beforeRouteLeave(to, from, next) {
        this.scrollTop = this.$refs.content.scrollTop
        next()
    },
    activated() {
        this.$refs.content.scrollTop = this.scrollTop
    },
}
</script>

<style scoped>
.buttons .selected {
    background-color: rgba(0, 0, 0, 0.1);
}
.buttons {
    text-align: center;
}
.buttons button {
    margin: 0 10px;
    height: 50px;
    width: 120px;
    font-size: 20px;
    border: none;
    background-color: white;
    cursor: pointer;
}
.buttons button:hover {
    background-color: rgba(0, 0, 0, 0.1);
}
hr {
    margin: 20px 0;
}
.image {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
}
.image img {
    width: 100px;
    border-radius: 50%;
    margin: 40px 0 20px 0;
}
.content {
    overflow: auto;
    flex: 1;
    padding: 5%;
    padding-top: 0;
}

</style>