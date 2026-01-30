import fillItem from "./questionTemplate";
import "./index.less";
import ReactDOM from 'react-dom';
import parseHtml from '../../util/plugin';
import {useState,useCallback,useEffect } from "react";
import { FormattedMessage,useIntl  } from 'react-intl';

//todo 解析后端html代码生成填空题目元素
const FillQuestion=({data,mode,needShowCondition,isReport,changeCounter})=>{
    const intl = useIntl();

    //解析元素为对象，如果有列表则用模板生成
    const {answerCallBack,curQuestion}=data;
    const el= data.title;
    const [refCodeMap]=useState([]);
    const [canShow,setCanShow]=useState(data.refShowList.length===0 || isReport);

    //回调函数包装pickerAnswer数组对象
    const callBack=(_e)=>{

        let _answer=Object.assign({},data);
        if(_e){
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
        }
        
        //todo处理填空题显示隐藏
        _answer.canshow=canShow;
        //答题中查看则不进行参数回调
        if(answerCallBack){
            answerCallBack(_answer);
            //!关联题目状态变化
            refCellChange(_e);
            // changeCounter()
        }

    }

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
             //是否包含在显示条件集合中
             const contained=data.refShowList.map(x=>x.showRefCode).indexOf(e.code);
             if(contained===-1){
                 return;
             }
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
             setCanShow(canShowFlag);

         }
    }


    //当前题目变化例如切换题目，点击选择其他题目的答案进行关联性变化
    useEffect(()=>{
        refCellChange(curQuestion);
    },[curQuestion])
    useEffect(()=>{
        callBack();
    },[canShow])


    //解析html代码传入回调函数
    const [jsx, setJsx] = useState("");
    useEffect(() => {
        setJsx(parseHtml(el, null, { data, callBack, mode, curQuestion }));
        // console.log('jsxxxxxx',jsx,);
    }, [el,JSON.stringify(data),  mode, JSON.stringify(curQuestion)])


    return (
        <div className="Question">

            {(!needShowCondition || canShow!==false) ? jsx : <span className="warning">{intl.formatMessage({ id: 'tip.cantShow' })}</span>}
        </div>);
}
export default FillQuestion;