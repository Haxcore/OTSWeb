### 组件简介
 
> 页面通常会有相通的部分。 比如状态（成功， 加载中， 失败）等。并且默认增加了下拉刷新功能。


### Props配置

 props | 类型 | 默认值 | 备注 
 :-- | :-- | :-- | :--
 className | String | "" | className配置 
 id | String | 随机生成的字符串 | ID，组件的唯一标识
 onRefresh | func (promise) | promise函数 | 刷新的函数。 因为会有异步请求。 所以此处默认onRefresh是返回一个promise函数 | 
 headerRender |func | 空函数 | 可配置页面导航
 pullRefresh | boolean | true | 是否开启下拉刷新 
 