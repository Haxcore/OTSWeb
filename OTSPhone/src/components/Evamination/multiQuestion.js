import { Checkbox, List  } from 'antd-mobile-v5'
import "./index.less";
import {useState,useEffect,memo} from "react";
import {qType, sideSourceList} from "./config.js";
import { FormattedMessage,useIntl  } from 'react-intl';
const MultiQuestion=({data,mode,answerCallBack, answerIndex, answer={}})=>{
    const intl = useIntl();

    const hanlerEL = data.title.replace(/<img/g,"<img style='max-width:100%;max-height:100%'")
    const [param,setParam]=useState({...data,...answer});

    useEffect(() => {
        setParam({...data,...answer}); 
    }, [data]);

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
        setParam(pam);
        //调用回调函数传递回答值
        answerCallBack(pam);
    }
    //条件渲染
const CurModule=({item})=>{
    let dom=null;
    if(mode===0){
        //考试模式
        dom=<div>
                <Checkbox className="item" checked={param.state.includes(item.id)} key={item.id} onChange={() => onChange(item.id)}>
                    <div className="itemContent"> {item.no+":"+item.title} </div>
                </Checkbox>
            </div>
    }else if(mode===1){
        //结果查看模式 根据结果改变样式
        dom=<div>
                <Checkbox className={`item ${item.rightitem?"rightChecked":param.state.includes(item.id)?"wrongChecked":null}`} checked={param.state.includes(item.id)} key={item.id}>
                    <div className="itemContent"> {item.no+":"+item.title} </div>
                </Checkbox>

            </div>
    }else if(mode===2){
        //无答案的结果查看模式
        dom=dom=<div>
                    <Checkbox checked={param.includes(item.id)} key={item.id}>
                        <div className="itemContent"> {item.no+":"+item.title} </div>
                    </Checkbox>

                </div>
    }
    return dom;
}
    return (
        <div className="SingleQuestion" style={{display:mode?"block":"block"}}>
            <div className="title">
                <div className="titleScore">{`${answerIndex}(${data.score}${intl.formatMessage({ id: 'unit.score' })}):`}</div>
                <div className="titleContent">
                    {<div dangerouslySetInnerHTML={{ __html: hanlerEL }}/>}
                </div>
            </div>
            <div className="type">{ qType[data.questiontype]} </div>
            <div className="questionList">
                <List renderHeader={() => hanlerEL}>
                    {data.items.map(item => (
    
                        <CurModule key={item.id} item={item}></CurModule>

                    ))}
                </List>
            </div>
        </div>);
}
export default memo(MultiQuestion);