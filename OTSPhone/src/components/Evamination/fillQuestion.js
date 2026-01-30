import "./index.less";
import parseHtml from './plugin';
import {useState,useEffect} from "react";
import {qType, sideSourceList} from "./config.js";
import { FormattedMessage,useIntl  } from 'react-intl';

//todo 解析后端html代码生成填空题目元素
const FillQuestion=({data,mode,answerCallBack,answerIndex, answer={}})=>{
    const intl = useIntl();
    
    //解析元素为对象，如果有列表则用模板生成
    const {curQuestion}=data;
    
    const hanlerEL = data.title.replace(/<img/g,"<img style='max-width:100%;max-height:100%'")
    
    const [refCodeMap]=useState([]);

    //回调函数包装pickerAnswer数组对象
    const callBack=(_e)=>{

        if(!_e){
            return;
        }
        let _answer={...data,...answer};
        let canShow=true;//默认显示
        if(_answer.items){
            //动态删除和替换
            let flag=false;
            for(let i=0;i<_answer.items.length;i++){
                
                if(_answer.items[i].id===_e.id){
                    _answer.items[i]=_e;
                    flag=true;
                    break;
                }
            }
            if(!flag){
                _answer.items.push(_e);
            }
        }else{
            _answer.items=[];
            _answer.items.push(_e);
        }
        _answer.curAnswer={..._e,code:`${data.code}.${_e.code}`};
        //todo处理填空题显示隐藏
        _answer.canshow=canShow;

        //答题中查看则不进行参数回调
        if(answerCallBack){
            answerCallBack(_answer);
            //!关联题目状态变化
            refCellChange(_e);
        }
    
    }

    //解析html代码传入回调函数
    const jsx=parseHtml(hanlerEL,null,{data:answer,callBack,mode,curQuestion});


    //todo 比较两个数组是否相等（不比较顺序）
    function compareArray(arr, brr) {
        let flag = true;
        if(arr.length !== brr.length){
            flag = false;
        }else{
            arr.forEach(function(item){
                if(brr.indexOf(item) < 0){
                    flag = false
                }
            })
        }
        return flag;
    }

    //todo 关联题目的状态处理
    const refCellChange=(e)=>{
         //显示条件的处理
         if(!e){
            return;
         }
         if(data.refShowList && data.refShowList.length > 0){
             refCodeMap[e.code]=e.value;
             let canShowFlag = false;
             data.refShowList.forEach((item, i)=>{
                 if(canShowFlag === false){
                     let value =  refCodeMap[item.showRefCode]
                      if(value){
                        //显示条件需全部满足
                        if(value === item.showRefValue){
                            canShowFlag =  true
                        }else if(item.showRefCode.indexOf(".") > -1){
                            // 填空题目关联，判断逻辑不同
                            canShowFlag = true;
                            let arr = Array.isArray(value) ? value : value.split(";");
                            let brr = item.showRefValue.split(";");
                            if(!compareArray(arr, brr)){
                                canShowFlag =  false
                            }
                        }else if(Array.isArray(value)) {
                            // 多选题
                            canShowFlag = true;
                            let arr = value;
                            let brr = item.showRefValue.split(";");
                            if(!compareArray(arr, brr)){
                                canShowFlag =  false
                            }
                        }
                      }
                 }   
             })
             //是否显示
             if(canShowFlag !==data.canshow){
                 data.canShow=canShowFlag;
             }
         }	 
    }
    useEffect(()=>{
        refCellChange(curQuestion);
    },[curQuestion])
    return (
        <div className="SingleQuestion">
            <div className="title">
                <div className="titleScore">{`${answerIndex}(${data.score}${intl.formatMessage({ id: 'unit.score' })}):`}&nbsp;&nbsp;</div>
                <div className="type">{ qType[data.questiontype]} </div>
            </div>
            <div className="questionList">
                {jsx}
            </div>
        </div>)
}
export default FillQuestion;