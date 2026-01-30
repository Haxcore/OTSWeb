/*
 * @Date: 2024-06-11 10:01:18
 * @LastEditTime: 2024-07-25 14:00:16
 * @FilePath: \OTSPhone\src\components\Evamination\easyQuestion.js
 * @Description: 
 */
import {Input } from "antd";
import "./index.less";
import {useState,useEffect} from "react";
import {qType, sideSourceList} from "./config.js";
import { FormattedMessage,useIntl  } from 'react-intl';

const EasyQuestion=({data,mode,answerCallBack,answerIndex,answer={}})=>{
    const intl = useIntl();
    
    const hanlerEL = data.title.replace(/<img/g,"<img style='max-width:100%;max-height:100%'")

    const [value,setValue]=useState(answer.state);

    useEffect(() => {
        
        setValue(answer.state);
    }, []);

    const onChange=(val)=>{

        //构造填空题answer对象
        //{id,value,code}
        let _answer=Object.assign({},data);

        _answer.state=val;

        setValue(val);

        answerCallBack(_answer);
    }
    //条件渲染
const CurModule=(item)=>{
    let dom=null;
    if(mode===0){
        //考试模式
        dom=<Input.TextArea autoHeight type="text"  defaultValue={value} onBlur={val=>onChange(val.currentTarget.value)} className='answerplugin'/>
    }else if(mode===1){
        //结果查看模式 根据结果改变样式
        dom=<Input.TextArea autoHeight type="text"  defaultValue={value} readOnly={true} className='answerplugin'/>
    }else if(mode===2){
        //无答案的结果查看模式
        dom=<Input.TextArea autoHeight type="text"  defaultValue={value} readOnly={true} className='answerplugin'/>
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
        {
            <CurModule></CurModule>
        }
        </div>
    </div>)
}
export default EasyQuestion;