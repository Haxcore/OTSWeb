import {TextareaItem } from "antd-mobile";
import "./index.less";
import {useState,memo} from "react";
import { useEffect } from "react";
const EasyQuestion=({data,mode,showTitleIndex,changeCounter})=>{
    const elIndex = data.no
    const el=data.title;
    const {answerCallBack,state}=data;
    const [value,setValue]=useState(state);

    useEffect(()=>{
        setValue(state);
    },[data,data.id])
    
    const answerInit=()=>{}

    const onChange=(val)=>{//构造填空题answer对象 {id,value,code}
        console.log('条件渲染 EasyQuestion填空题改变',val);
        let _answer=Object.assign({},data);
        _answer.state=val;
        setValue(val);
        changeCounter()
        answerCallBack(_answer);
    }
    //条件渲染
const CurModule=(item)=>{
    let dom=null;
    if(mode===0){
        //考试模式 EasyQuestion为问答题
        dom=<TextareaItem autoHeight type="text"  defaultValue={value} maxLength={200}  rows={3}  onBlur={val=>onChange(val)}  className='answerplugin'/>
    }else if(mode===1){
        //结果查看模式 根据结果改变样式
        dom=<TextareaItem autoHeight type="text"  defaultValue={value} maxLength={200}  rows={3} editable={false} className='answerplugin'/>
    }else if(mode===2){
        //无答案的结果查看模式
        dom=<TextareaItem autoHeight type="text"  defaultValue={value} maxLength={200}  rows={3} editable={false} className='answerplugin'/>
    }
    return dom;
}
    return (
        <div className="Question">
           <div className="title">
                {<div dangerouslySetInnerHTML={showTitleIndex ? { __html: `${elIndex}.${el}` } : { __html: el }} />}
            </div>
            {
                CurModule()
                // CurModule是一个方法，不是组件，下面的调用会导致持续渲染，从而使输入框无法填写
                // <CurModule></CurModule>
            }
        </div>);
}
export default memo(EasyQuestion);