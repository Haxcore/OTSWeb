import { Checkbox, List  } from 'antd-mobile-v5'

import "./index.less";
import {useState,useEffect,memo} from "react";
import {qType, sideSourceList} from "./config.js";
import { FormattedMessage,useIntl  } from 'react-intl';

const SingleQuestion=({data,mode,answerIndex,answerCallBack,answer={}})=>{
    const intl = useIntl();
    
    const hanlerEL = data.title.replace(/<img/g,"<img style='max-width:100%;max-height:100%'")
    
    const [state,setState]=useState(answer.state);
    const onChange=({no,id})=>{

        console.log("对选择答案进行赋值");
        //设置选择值
        data.state=id;
        //!构造answer为关联题目使用
        data.curAnswer={"code":data.code,"value":no};
        //调用回调函数传递回答值
        answerCallBack(data);
        setState(id);
    }
    useEffect(() => {
        setState(answer.state);
    }, [answer.state]);
    const CurModule=({item})=>{
        let dom=null;
        if(mode===0){
            //考试模式
            dom=<div>
                <Checkbox className="item" style={{marginTop: '10px'}} checked={state === item.id} onChange={() => onChange(item)}>
                        <div className="itemContent"> {item.title} </div>
                </Checkbox>

            </div>
        }else if(mode===1){
            //结果查看模式 根据结果改变样式
            dom=<div>
                    <Checkbox className={`item ${item.rightitem?"rightChecked":item.id===state?"wrongChecked":null}`} checked={state === item.id} key={item.id}>
                        <div className="itemContent"> {item.title} </div>
                    </Checkbox>

                </div>
        }else if(mode===2){
            //无答案的结果查看模式
            dom=<div>
                    <Checkbox className="item" checked={state === item.id}>
                        <div className="itemContent"> {item.title} </div>
                    </Checkbox>

                </div>
        }
        return dom;
    }
    return (
        <div className="SingleQuestion">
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
export default memo(SingleQuestion);