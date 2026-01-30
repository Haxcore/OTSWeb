### 组件简介

> 反应界面/模块状态的状态组件。支持 error null loading 三种状态的显示。支持 小 正常 大三种大小设置。 

### Props配置


 props | 类型 | 默认值 | 备注 
 :-- | :-- | :-- | :--
 className | String | "" | className配置 
 status | 'error', 'null', 'loading' | 'null' |  组件状态 
 size | 'sm', 'md', 'lg' | 'md' | 图标的大小设置
 desc | String | "" | 可为空。 如果是status === error, 则文案为"加载失败，点击可重新加载"； 如果status === null, 则文案为"数据为空"； 如果status === loading， 则文案为"加载中......"
onReload  | function | ()=>{} | 当status为"error"时， 可以通过点击进行重新加载。
