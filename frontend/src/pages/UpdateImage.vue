<template>
    <div class="all">
        <!-- 图片更新区域 -->
        <div class="updateimage">
            <!-- 显示当前存储的图片，如果没有选择新图片则显示 -->
            <img :src="$store.state.image" alt="profile picture" v-show="!imageUrl">
            <!-- 显示裁剪预览，当选择了新图片时显示 -->
            <div class="preview" v-show="imageUrl"></div>
            
            <!-- 当没有选择图片时显示的按钮 -->
            <div class="buttons" v-show="!imageUrl">
                <button @click="$refs.file.click()">更换</button> <!-- 打开文件选择 -->
                <button @click="$router.back()">返回</button> <!-- 返回上一页 -->
            </div>
            
            <!-- 当选择了图片时显示的按钮 -->
            <div class="buttons" v-show="imageUrl">
                <button @click="getCutFile">上传</button> <!-- 上传裁剪后的图片 -->
                <button @click="cancel">取消</button> <!-- 取消选择 -->
            </div>
        </div>
        
        <!-- 裁剪区域，当选择了图片时显示 -->
        <div class="cut-wrapper" v-show="imageUrl">
            <img ref="imgRef" :src="imageUrl" @load="onImageLoad"> <!-- 显示选择的图片，加载时初始化裁剪器 -->
        </div>
        
        <!-- 隐藏的文件输入，用于选择图片 -->
        <input type="file" ref="file" v-show="false" @change="onFileChange" accept="image/*">
    </div>
</template>

<script>
import 'cropperjs/dist/cropper.css'; // 导入 Cropper.js 的样式
import Cropper from 'cropperjs'; // 导入 Cropper.js 库

export default {
    name: 'UpdateImage',
    data() {
        return {
            imageUrl: null, // 存储用户选择的图片的 URL
            cropper: null, // Cropper.js 实例
        }
    },
    methods: {
        // 取消选择图片
        cancel() {
            this.imageUrl = null; // 清空图片 URL
            this.$refs.file.value = null; // 重置文件输入
            this.cropper.destroy(); //摧毁这一次的cropper实例
        },
        
        // 图片加载完成后初始化 Cropper
        onImageLoad() {
            if (this.imageUrl) {
                this.initCropper(); // 初始化 Cropper 实例
            }
        },
        
        // 处理文件选择事件
        onFileChange(event) {
            const file = event.target.files[0]; // 获取用户选择的文件
            const maxSize = 5 * 1024 * 1024; // 限制文件大小为 5MB

            if (file) {
                if (file.size > maxSize) {
                    alert('文件大小不能超过5MB'); // 文件过大时提示
                    this.imageUrl = null; // 清空图片 URL
                    if (this.cropper) {
                        this.cropper.destroy(); // 销毁已有的 Cropper 实例
                        this.cropper = null;
                    }
                } else if (file.type.startsWith('image/')) {
                    // 如果是图片文件，读取文件内容
                    const reader = new FileReader();
                    reader.onload = (e) => {
                        this.imageUrl = e.target.result; // 设置图片预览的 URL
                    };
                    reader.readAsDataURL(file); // 读取文件为 Data URL
                } else {
                    alert("请选择图片文件！"); // 不是图片文件时提示
                    this.imageUrl = null;
                    if (this.cropper) {
                        this.cropper.destroy();
                        this.cropper = null;
                    }
                }
            } else {
                this.imageUrl = null;
                if (this.cropper) {
                    this.cropper.destroy();
                    this.cropper = null;
                }
            }
        },
        
        // 初始化 Cropper 实例
        initCropper() {
            const option = {
                aspectRatio: 1, // 裁剪框的宽高比
                viewMode: 1, // 视图模式
                preview: '.preview', // 预览元素的选择器
            };
            this.cropper = new Cropper(this.$refs.imgRef, option); // 创建 Cropper 实例
        },
        
        // 获取裁剪后的图片并上传
        getCutFile() {
            this.cropper.getCroppedCanvas({ imageSmoothingQuality: 'high' }).toBlob((blob) => {
                const formData = new FormData(); // 创建 FormData 实例
                formData.append('image', blob); // 将 Blob 对象添加到 FormData 中

                // 使用 Axios 发送 POST 请求
                this.$axios.post('/UploadImage', formData, {
                    headers: {
                        'Content-Type': 'multipart/form-data', // 设置请求头
                    }
                }).then(
                    response => {
                        if (response.data.state) {
                            alert("上传成功！");
                            this.cancel(); // 取消选择，重置状态
                            location.reload()
                        } else {
                            console.log("上传失败！", response.data.message);
                        }
                    },
                    error => {
                        console.log("请求失败！", error.message);
                    }
                );
            });
        }
    }
}
</script>

<style scoped>
.buttons button{
    margin: 0 20px;
    padding: 1px 3px;
}
.updateimage img {
    width: 150px;
    border-radius: 50%;
    margin-bottom: 30px;
}
.updateimage {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 300px;
}
.all {
    margin-top: 30px;
    display: flex;
    align-items: center;
    justify-content: center;
}
.cut-wrapper {
    margin-left: 30px;
    width: 300px;
    height: 300px;
}
.cut-wrapper img {
    display: block;
    max-width: 100%;
}
.preview {
    width: 150px;
    height: 150px;
    border-radius: 50%;
    overflow: hidden;
    margin-bottom: 30px;
}
</style>