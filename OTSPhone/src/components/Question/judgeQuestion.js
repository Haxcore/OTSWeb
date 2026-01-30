import {WingBlank,WhiteSpace,List,Checkbox } from "antd-mobile";
import { useEffect } from "react";
import {useState} from "react";
 import "./index.less";
import parseHtml from '../../util/plugin';
import { FormattedMessage,useIntl  } from 'react-intl';


const JudgeQuestion=({data,mode,onlyShowAnswer,showTitleIndex,changeCounter})=>{
    const intl = useIntl();

    const {state,answerCallBack}=data;
    const title = data.title
    useEffect(()=>{

        if(state !== undefined){
            setValue(state);
        }

    },[state])


    const [value,setValue]=useState(state);
    const [param,setParam]=useState(data);
    const onChange=(_value)=>{

        console.log("对选择答案进行赋值");
        let pam=Object.assign({},param);
        //设置选择值
        setValue(_value);
        pam.state=_value;
        pam.curAnswer={"code":data.code,"value":_value};
        //为回调参数重新赋值
        setParam(pam);
        //调用回调函数传递回答值
        answerCallBack(pam);
        changeCounter()
    }
    const judgeCheck = [
        { value: "1", label: intl.formatMessage({ id: 'train.right' }) },
        { value: "0", label: intl.formatMessage({ id: 'train.wrong' }) },
      ];
      //条件渲染
const CurModule=(ii)=>{
    let dom=null;
    let i=ii.item;
    if(mode===0){
        //考试模式
        dom=<div>
                <Checkbox.CheckboxItem className={value !== i.value ? 'item' : 'checked-item'} checked={value === i.value} key={i.value} onChange={() => onChange(i.value)}>
                    {i.label}
                </Checkbox.CheckboxItem>
                {/* <WhiteSpace></WhiteSpace> */}
            </div>
    }else if(mode===1){
        //结果查看模式 根据结果改变样式
        if (!onlyShowAnswer) {
            dom = <div>
                <Checkbox.CheckboxItem className={`item ${i.value === data.isright ? "rightChecked" : !data.isRight ? "wrongChecked" : null}`} checked={value === i.value} key={i.value}>
                    {i.label}
                </Checkbox.CheckboxItem>
                {/* <WhiteSpace></WhiteSpace> */}
            </div>
        } else {
            dom = <div>
                <Checkbox.CheckboxItem className={`item ${i.value === data.isright ? "rightChecked" :  null}`} checked={i.value === data.isright} key={i.value}>
                    {i.label}
                </Checkbox.CheckboxItem>
                {/* <WhiteSpace></WhiteSpace> */}
            </div>
        }
    }else if(mode===2){
        //无答案的结果查看模式
        dom=<div>
                <Checkbox.CheckboxItem className="item" checked={value === i.value} key={i.value}>
                    {i.label}
                </Checkbox.CheckboxItem>
                {/* <WhiteSpace></WhiteSpace> */}
            </div>
    }
    return dom;
}
    return (
        <div className="Question">
            <div className="title">
              {showTitleIndex  ? `${data.no}.${parseHtml(title,null,{title})}` : parseHtml(title,null,{title}) }
            </div>

            <List>
                {judgeCheck.map(i => (
                    // <WingBlank key={`${data.id}_${i.value}_judgeCheck`}>
                    <div  key={`${data.id}_${i.value}_judgeCheck`}>
                        {
                            <CurModule item={i}></CurModule>
                        }
                    </div>
                        
                   // { </WingBlank> }
                ))}
            </List>
        </div>);
}
export default JudgeQuestion;