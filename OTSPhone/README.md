### 项目介绍

> OTS web移动端的项目

### 如何启动项目？
> 安装项目依赖

  npm install / yarn install

> 启动项目

npm run start / yarn start

> 新增第三方库

npm install xxx --save / yarn add xxx

### 项目结构

```

│  .env.development        ---------------------------------- 本地环境变量配置
│  .env.production         ---------------------------------- 发布版本变量配置
│  .eslintcache            
│  package.json            ---------------------------------- 项目依赖信息
│  README.md               ---------------------------------- 项目信息（如何启动项目，项目简介等信息）
│  yarn.lock
│  
├─build                     --------------------------------- 项目打包生成的文件（文件内容不做展开）
│  ......            
├─config                    --------------------------------- 打包配置信息（create-react-app的基础上做了一些更改配置）       
│  │  env.js
│  │  getHttpsConfig.js
│  │  modules.js
│  │  paths.js
│  │  pnpTs.js
│  │  webpack.config.js
│  │  webpackDevServer.config.js
│  │  
│  └─jest
│          cssTransform.js
│          fileTransform.js
│          
├─public                    ---------------------------------  项目的一些静态资源文件
│      favicon.ico
│      index.html
│      logo192.png
│      logo512.png
│      manifest.json
│      robots.txt
│      
├─scripts                 ------------------------------------ 脚本文件
│      build.js           -------------------------- 打包脚本
│      start.js           -------------------------- 启动服务的脚本
│      test.js            -------------------------- 单元测试
│       
└─src                     ------------------------------------ 项目文件
    │  index.css          -------------------------- css文件。可写一些通用的css内容，比如页面样式的重置。
    │  index.js           -------------------------- 项目的入口文件
    │  logo.svg
    │  reportWebVitals.js 
    │  Root.js            -------------------------- 路由配置
    │  setupProxy.js      -------------------------- 设置本地服务的代理 （目前是设置/mainFrame => localhost:8080）
    │  setupTests.js
    │  
    ├─components          -------------------------- 业务组件文件夹
    │  ├─Jroll            -------------------------- 流畅滑动组件 支持X， Y滑动；
    │  │      index.js
    │  │      index.less
    │  │      README.md
    │  │      
    │  ├─ListItem         -------------------------- 列表组件，左图右文字的类型。 用于课程，考试，班级，问卷列表界面。
    │  │      index.js
    │  │      index.less
    │  │      
    │  ├─PageWrap         -------------------------- 界面通用组件。包含：下拉刷新， 页面状态等功能
    │  │      index.js
    │  │      index.less
    │  │      README.md
    │  │      
    │  ├─StatusBox       --------------------------- 状态组件。支持null, error, loading等状态的显示。 
    │  │      index.js
    │  │      index.less
    │  │      README.md
    │  │      
    │  └─TabBar          --------------------------- TabBar业务组件。 用于本地测试。真正部署到移动设备时，不显示此组件。
    │          config.js
    │          index.js
    │          tabBar.less
    │          
    ├─images            ---------------------------- 图片资源文件夹
    │      appli.png
    │      appli_active.png
    │      center.png
    │      center_active.png
    │      default.jpg
    │      error.png
    │      learn.png
    │      learn_active.png
    │      login-bg.jpg
    │      me.png
    │      me_active.png
    │      netError.png
    │      null.png
    │      searchNull.png
    │      
    ├─page             ------------------------------- 页面的文件夹
    │  ├─Learn         ------------------------------- 我的学习
    │  │      config.js
    │  │      index.js
    │  │      ItemDetail.js
    │  │      learn.less
    │  │      reducer.js
    │  │      Todo.js
    │  │      
    │  ├─Login        -------------------------------- 登陆界面 （用于本地测试）
    │  │      index.js
    │  │      login.less
    │  │      
    │  ├─MyClass     --------------------------------- 我的班级
    │  │      index.js
    │  │      index.less
    │  │      
    │  └─MyCourse    -------------------------------- 我的课程
    │          index.js
    │          index.less
    │          
    ├─reducer        --------------------------------- useReducer控制最外层的公用变量
    │      index.js
    │      
    └─util           --------------------------------封装一些公共的方法
            hooks.js
            index.js
            request.js
  

```


### 其他

#### 忽略文件

- node_modules
> 项目需要的包依赖。体积过大。在提交的时候可以忽略此文件。

- yarn.lock [可选]
> 锁定依赖包的版本信息。 可选择性的提交。



### 开发小Tip

#### 关于css的写法

> 支持less和css的方式
> less 参考网站: http://lesscss.cn
> 项目引入了less预编译语言。它扩展了变量， Mixin， 函数等特性，使CSS更易维护和扩展。



#### 关于数据管理

> 项目的React版本>16.8. 可以使用hooks的useState进行组件内部的数据管理。 也可以使用useReducer和useContext进行组件（页面）间的数据共享。






