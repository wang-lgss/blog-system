<template>
    <div class="all">
        <ul>
            <li v-for="info in userInfo" :key="info.userId" @click="toOtherCenter(info)">
                <div class="userInfo">
                    <img :src="info.image" alt="profile picture">
                    <div>
                        <span>{{info.username}}</span>
                        <p>{{info.bio || "这个人什么都没有写"}}</p>
                    </div>
                </div>
                <hr>
            </li>
        </ul>
    </div>
</template>

<script>
export default {
    name:'MyFollow',
    data() {
        return {
            userInfo:[]
        }
    },
    methods:{
        toOtherCenter(info) {
            this.$router.push({
                name:'OtherCenter',
                params:{info}
            })
        }
    },
    created() {
        this.$axios.post('/LoadFollow').then(
            response => {
                if(response.data.state) {
                    this.userInfo = response.data.userInfo
                } else {
                    console.log("加载失败！",response.data.message)
                }
            },
            error => {
                console.log("请求失败！",error.message)
            }
        )
    }
}
</script>

<style scoped>
hr {
    border-color: rgba(0, 0, 0, 0.2);
}
span {
    display: inline-block;
    font-size: 18px;
    margin-bottom: 5px;
}
p {
    width: 600px;
    font-size: 12px;
    color: grey;
    white-space: nowrap; /* 文本不自动换行 */
    overflow: hidden;  /* 溢出隐藏 */
    text-overflow: ellipsis; /* 使用省略号来表示被截断的文本 */
}
img {
    width: 60px;
    height: 60px;
    border-radius: 50%;
    margin-right: 15px;
}
.all {
    display: flex;
    justify-content: center;
    margin-top: 30px;
    background-color: aqua;
    background-color: white;
}
ul {
    list-style-type: none;
}
.userInfo {
    display: flex;
    align-items: center;
    box-sizing: border-box; /* 宽高包含内边距和边框 */
    padding: 20px 30px;
    cursor: pointer;
    background-color: aquamarine;
    background-color: white;
}
.userInfo:hover {
    background-color: rgba(0, 0, 0, 0.1);
}
</style>