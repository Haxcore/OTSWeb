import { Checkbox, List  } from 'antd-mobile-v5'
import {useState,useEffect,memo} from "react";
import "./index.less";
import {qType, sideSourceList} from "./config.js";
import { FormattedMessage,useIntl  } from 'react-intl';

const JudgeQuestion=({data,mode,answerCallBack,answerIndex,answer={}})=>{
    const intl = useIntl();
    
    const hanlerEL = data.title.replace(/<img/g,"<img style='max-width:100%;max-height:100%'")
    const [state,setState]=useState(answer.state);

    const onChange=(_value)=>{

        console.log("对选择答案进行赋值");

        //设置选择值
        data.state=_value;
        //为回调参数重新赋值
        setState(_value)
        //调用回调函数传递回答值
        answerCallBack(data);
    }
    useEffect(() => {
        setState(answer.state);
    }, [answer.state]);

    const judgeCheck = [
        { value: "1", label: intl.formatMessage({ id: 'train.right' }) },
        { value: "0", label: intl.formatMessage({ id: 'train.wrong' }) },
      ];
      //条件渲染
    const CurModule=({item})=>{
        let dom=null;
        if(mode===0){
            //考试模式
            dom=<div>
                    <Checkbox className="item" checked={state === item.value} key={item.value} onChange={() => onChange(item.value)}>
                        <div className="itemContent"> {item.label} </div>
                    </Checkbox>

                </div>
        }else if(mode===1){
            //结果查看模式 根据结果改变样式
            dom=<div>
                    <Checkbox className={`item ${item.value===data.isright?"rightChecked":state===item.value?"wrongChecked":null}`} checked={state === item.value} key={item.value}>
                        <div className="itemContent"> {item.label} </div>
                    </Checkbox>

                </div>
        }else if(mode===2){
            //无答案的结果查看模式
            dom=<div>
                    <Checkbox className="item" checked={state === item.value} key={item.value}>
                        <div className="itemContent"> {item.label} </div>
                    </Checkbox>

                </div>
        }
        return dom;
    }
    return (
        <div className="SingleQuestion">
            <div className="title">
                <div className="titleScore">{`${answerIndex}(${data.score}${intl.formatMessage({ id: 'unit.score' })}):`}&nbsp;&nbsp;</div>
                <div className="titleContent">
                    {<div dangerouslySetInnerHTML={{ __html: hanlerEL }}/>}
                </div>
            </div>
            <div className="type">{ qType[data.questiontype]} </div>
            <div className="questionList">
                <List renderHeader={() =>hanlerEL}>
                    {judgeCheck.map(i => (
                    
                        <CurModule item={i}></CurModule>

                    ))}
                </List>
            </div>
        </div>);
}
export default memo(JudgeQuestion);