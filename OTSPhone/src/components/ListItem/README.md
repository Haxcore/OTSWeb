### 组件简介
 
> 图片文字并排的组件。 用于课程，考试，班级，问卷列表界面。


### Props配置

 props | 类型 | 默认值 | 备注 
 :-- | :-- | :-- | :--
 imgUrl | String | "" | 图片的URl。如果没有传图片的地址，或者是无效的地址的话。则使用默认图片
 title| string | "" | 主标题
 desc | string | "" | 描述性文字
 start | string | "" | 开始时间
 end | string | "" | 结束时间
 onClick | func | ()=>{} | 点击事件 
