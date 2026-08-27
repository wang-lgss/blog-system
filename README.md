# MyBlog 博客系统

前后端分离的个人博客系统。支持注册登录(邮箱验证码)、发布/编辑文章、点赞、收藏、关注、浏览历史、头像上传等功能。

## 项目结构

```
blog-system/
├── backend/                        # 后端
│   ├── src/main/java/org/example/  # Servlet 源码(myblog 包为接口,entity 包为工具)
│   ├── src/main/resources/         # config.properties.example(配置模板)
│   ├── src/main/webapp/WEB-INF/    # web.xml、依赖 jar
│   ├── sql/schema.sql              # 数据库建库建表脚本
│   └── uploads/image/              # 用户头像存储目录(001.png 为默认头像)
└── frontend/                       # 前端(Vue 2)
    └── src/                        # 页面、路由、Vuex、axios 封装
```

## 技术栈

- **后端**:Java 11、Servlet 3.1、JWT(jjwt)、MySQL、Maven(war 包)、Tomcat 8.5
- **前端**:Vue 2、Vue Router、Vuex、Axios、Vue CLI 5

## 环境要求

| 依赖 | 版本 | 说明 |
|---|---|---|
| JDK | 11 | |
| Tomcat | 8.5 | HTTP 端口必须为 **8888** |
| MySQL | 5.x / 8.x | 本地 127.0.0.1:3306 |
| Node.js | ≥ 12.13(建议 16) | 前端构建用 |

## 启动步骤

### 1. 初始化数据库

在命令行执行(会创建 `myblog` 库和全部表结构):

```bash
mysql -uroot -p < backend/sql/schema.sql
```

### 2. 启动后端

1. 用 IDEA 打开 `backend` 目录,等待 Maven 导入完成
2. 生成本地配置:复制 `src/main/resources/config.properties.example` 为同目录下 `config.properties`,填写自己的数据库密码和邮箱 SMTP 授权码(该文件已 gitignore,不会上传)
3. 新建 Tomcat 运行配置:
   - 部署工件 `MyBlog:war exploded`,应用程序上下文为 `/`
   - 修改 Tomcat `conf/server.xml` 中 Connector 端口为 `8888`
   - JDK 选择 11
4. 启动 Tomcat,验证 `http://localhost:8888/image/001.png` 能看到默认头像

> 若报 **"部署源 'MyBlog:war exploded' 无效"**:编辑运行配置 → Deployment 页删掉现有条目 → 点 `+` → Artifact 重新添加一次即可。

### 3. 启动前端

```bash
cd frontend
npm install
npm run serve
```

浏览器打开 **http://localhost:8080**。

## 端口约定(重要,改之前先读)

| 端口 | 归属 | 说明 |
|---|---|---|
| 8080 | 前端 dev server | axios 的 baseURL 写死指向它,由 dev server 代理到后端(`vue.config.js`) |
| 8888 | Tomcat 后端 | 后端返回的头像 URL 写死 `http://localhost:8888/image/...` |

两个端口都不能变,也不能被占用:

- Tomcat 不是 8888 → 所有头像 404
- 8080 被占用 → vue-cli 自动改用 8081,而 axios 仍请求 8080 → 所有接口失效

## 配置项

| 配置 | 文件 | 说明 |
|---|---|---|
| 数据库账号密码 | `backend/src/main/resources/config.properties` | 不提交,模板见 `config.properties.example` |
| 邮箱 SMTP 授权码 | 同上 | QQ 邮箱设置中开启 SMTP 服务后获取;未配置时发邮件会报错 |
| JWT 签名密钥 | 同上 | 至少 32 字节 |
| 头像上传目录 | `web.xml` 的 `uploadDir` 参数 | 默认 `backend/uploads/image`,换环境改这里 |

## 常见问题

- **收不到注册/找回密码邮件**:检查 `config.properties` 邮箱配置,QQ 邮箱授权码过期需重新生成
- **`npm run serve` 报 `ERR_OSSL_EVP_UNSUPPORTED`**:Node 17+ 的 openssl 兼容问题,设置环境变量 `NODE_OPTIONS=--openssl-legacy-provider` 后重试
- **头像 404**:确认 `web.xml` 中 `uploadDir` 指向的目录存在且里面有图片
- **令牌失效弹窗**:JWT 有效期为 1 小时,过期后重新登录即可
