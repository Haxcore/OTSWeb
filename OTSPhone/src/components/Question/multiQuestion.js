import { Checkbox,WingBlank,WhiteSpace,List} from "antd-mobile";
import "./index.less";
import {useState} from "react";
import parseHtml from '../../util/plugin';

const MultiQuestion=({data,mode,onlyShowAnswer,showTitleIndex,changeCounter})=>{

    const {id,type,questionType,state,answerCallBack}=data;
    const title = data.title
    const [param,setParam]=useState(data);
    const onChange=(_value)=>{

        console.log("对选择答案进行赋值");
        let pam=Object.assign({},param);
        //数组中的值
        if(pam.state.length===0){
            pam.state=[_value];
        }else if(pam.state.includes(_value)){
            pam.state.splice(pam.state.indexOf(_value),1);
        }else{
            pam.state.push(_value);
        }
        //为回调参数重新赋值
        setParam(pam);
        //调用回调函数传递回答值
        answerCallBack(pam);
        changeCounter()
    }
    //条件渲染
const CurModule=({item})=>{
    let dom=null;
    if(mode===0){
        //考试模式
        dom=<div>
                <Checkbox.CheckboxItem className={!data.state.includes(item.id) ? 'item' : 'checked-item'} checked={data.state.includes(item.id)} key={item.id} onChange={() => onChange(item.id)}>
                    {item.title}
                </Checkbox.CheckboxItem>
            </div>
    }else if(mode===1){
        //结果查看模式 根据结果改变样式
        if(!onlyShowAnswer){
            dom=<div>
            <Checkbox.CheckboxItem className={`item ${item.rightitem?"rightChecked":data.state.includes(item.id)?"wrongChecked":null}`} checked={data.state.includes(item.id)} key={item.id}>
                {item.title}
            </Checkbox.CheckboxItem>
            {/* <WhiteSpace></WhiteSpace> */}
        </div>
        }else{
            dom=<div>
            <Checkbox.CheckboxItem className={`item ${item.rightitem?"rightChecked":null}`} checked={item.rightitem} key={item.id}>
                {item.title}
            </Checkbox.CheckboxItem>
            {/* <WhiteSpace></WhiteSpace> */}
        </div>
        }
        
    }else if(mode===2){
        //无答案的结果查看模式
        dom=dom=<div>
                    <Checkbox.CheckboxItem className="item" checked={data.state.includes(item.id)} key={item.id}>
                        {item.title}
                    </Checkbox.CheckboxItem>
                    {/* <WhiteSpace></WhiteSpace> */}
                </div>
    }
    return dom;
}
    return (
        <div className="Question" style={{display:mode?"block":"flex"}}>
            <div className="title">
                {<div dangerouslySetInnerHTML={showTitleIndex ? { __html: `${data.no}.${title}` } : { __html: title }} />}
            </div>
            <List>
                {data.items.map(item => (
                    <div key={`${item.id}Question`}>
                        <CurModule item={item}></CurModule>
                    </div> 
                ))}
            </List>
        </div>);
}
export default MultiQuestion;