import { Checkbox,List,Input} from "antd";
import {useState,useEffect,memo} from "react";

function isJSON(str) {
    if (typeof str == 'string') {
        try {
            var obj=JSON.parse(str);
            if(typeof obj == 'object' && obj ){
                return true;
            }else{
                return false;
            }
        } catch(e) {
            return false;
        }
    }

}
//todo 比较两个数组是否相等（不比较顺序）
export function compareArray(arr, brr) {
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
function matchValue(value1, value2) {
    var res = false;
    if(!value1 || !value2){
        return res;
    }
    if(Array.isArray(value1) || Array.isArray(value2)){
        var arr1 = Array.isArray(value1) ? value1 : value1.split(";");
        var arr2 = Array.isArray(value2) ? value2 : value2.split(";");
        if(compareArray(arr1, arr2)){
            res = true;
        }
    }else if(value1 === value2){
        res = true;
    }
    return res;
}
function getFillValue(source,id){
    if(!source){
        return {value:''};
    }
    const val=source.find((e)=>{
        return e.id===id;
    })
    if(!val){
        return {value:''};
    }
    return val;
}
const AnswerPlugin=(props)=>{

    const {code,defaultshow,id,data,callBack,mode,curQuestion}=props;

    const [placeHolder,setPlaceHoder]=useState(isJSON(defaultshow)?"":defaultshow);

    const [value,setValue]=useState('');

    //!关联题目更新时进行默认显示判断，未赋值则进行默认赋值
    const showDefault=()=>{
        if(isJSON(defaultshow)){
            JSON.parse(defaultshow).forEach((v,i)=>{
                    let refCode = v["refCode"]; 			
                    if(refCode.split(".").length === 2){
                        let temp = refCode.split(".");
                        if(temp[0] === "this"){
                            //!this替换为父题目的code answer为父值
                            temp[0] = data.code;
                        }
                        refCode = temp.join(".");
                    }
                    if(refCode === curQuestion["code"]){
                        //!获取当前关联题目更新时需要进行格式化
                        if(matchValue(v["refValue"],  curQuestion["value"])){
                            if(!data.value){
                                //?值为空时进行赋值、若有多个条件则执行最后一个 
                                onChange(v["value"]);
                                setPlaceHoder(v["value"]);
                            }						   							
                        }
                    }
                });
        }
    };
    useEffect(()=>{
        showDefault();
    // eslint-disable-next-line react-hooks/exhaustive-deps
    },[curQuestion])
    useEffect(()=>{
        if(getFillValue(mode!==0?data.answer:data.items,id).value!==''){
            setValue(getFillValue(mode!==0?data.answer:data.items,id).value);
            return;
        }
        //当前答案有值时不进行更新
        if(data.curAnswer){
            return;
        }
        setValue(placeHolder);
        onChange(placeHolder);
    // eslint-disable-next-line react-hooks/exhaustive-deps
    },[])
    const onChange=(val)=>{

        //构造填空题answer对象
        //{id,value,code}
        let param={id,code};

        param.value=val;
        //赋值
        setValue(val);
        callBack(param);
    }

    return(
        <div>
            {
                mode!==0?
                <Input autoHeight type="text" value={getFillValue(data.answer,id).value} editable={false} code={code} placeholder={placeHolder} className='answerplugin'  key={{id}}/>
                :
                <Input autoHeight type="text" value={value} onChange={v=>onChange(v.currentTarget.value)} code={code} placeholder={placeHolder} onBlur={v=>onChange(v.currentTarget.value)} className='answerplugin'  key={{id}}/>
            }
            
        </div>
    )}
const AnswerListPlugin=(props)=>{

    const {list,code,defaultshow,id,data,callBack,mode,curQuestion}=props;
    
    const [placeHolder,setPlaceHoder]=useState(isJSON(defaultshow)?"":defaultshow);

    //!关联题目更新时进行默认显示判断，未赋值则进行默认赋值
    const showDefault=()=>{
        if(isJSON(defaultshow)){
            JSON.parse(defaultshow).forEach((v,i)=>{
                    let refCode = v["refCode"]; 			
                    if(refCode.split(".").length === 2){
                        let temp = refCode.split(".");
                        if(temp[0] === "this"){
                            //!this替换为父题目的code answer为父值
                            temp[0] = data.code;
                        }
                        refCode = temp.join(".");
                    }
                    if(refCode === curQuestion["code"]){
                        //!获取当前关联题目更新时需要进行格式化
                        if(matchValue(v["refValue"],  curQuestion["value"])){
                            if(!data.value){
                                //?值为空时进行赋值、若有多个条件则执行最后一个 
                                onChange(v["value"]);
                                setPlaceHoder(v["value"]);
                            }						   							
                        }
                    }
                });
        }
    };
    useEffect(()=>{
        //渲染默认项
        showDefault();
    // eslint-disable-next-line react-hooks/exhaustive-deps
    },[curQuestion])
    useEffect(()=>{
        //保存默认answer,若已赋值
        if(getFillValue(mode!==0?data.answer:data.items,id).value!==''){
            return;
        }
        //当前答案有值时不进行更新
        if(data.curAnswer){
            return;
        }
        onChange(placeHolder);
    // eslint-disable-next-line react-hooks/exhaustive-deps
    },[placeHolder])

    const onChange=(val)=>{

        let param={id,code};

        param.value=val;

        callBack(param);
    }

    const optionItem=list.split(";");
    return(
        <div>
            <select disabled={mode!==0?true:false} placeholder={placeHolder} value={getFillValue(mode!==0?data.answer:data.items,id).value}  code={code}  onChange={(val)=>onChange(val.target.value)} className='answerlistplugin'  key={{id}}>
                <option value={''}></option>
                {optionItem.map((_e,_index)=>{
                    return(
                        <option value={_e}>{_e}</option>
                    );
                })}
            </select>
        </div>
    )}
const AnswerCheckBoxplugin=(props)=>{

    const {checkbox,code,defaultshow,id,data,callBack,mode,curQuestion}=props;
    
    //可能不是json格式
    const [optionItem]=useState(isJSON(checkbox)?JSON.parse(checkbox):checkbox.split(";"));

    const [placeHolder,setPlaceHoder]=useState(isJSON(defaultshow)?[]:defaultshow.split(";"));

    const answerInit=()=>{
        let item={id:id, value:[],time:new Date().getTime(),code:code}
        let hasAnswer=false;
        if(!data.answer){
            if(data.items){
                data.items.forEach(element => {
                    if(element.id===id){
                        item=element;
                        hasAnswer=true;
                    }
                });
            }
        }else{
            data.answer.forEach(element => {
                if(element.id===id){
                    item={...item,value:element.value.split(";")}
                    hasAnswer=true;
                }
            });
        }
        if(!hasAnswer){
            //初始化传值
            optionItem.forEach(element => {
                const result=placeHolder.findIndex((v) => {
                    return v === element.item;
                });
                if(result>=0){
                    optionItem[result].checked=true;
                    item.value.push(optionItem[result].item);
                }
            });
        }
        return item;
    }
    const [param,setParam]=useState(null);

    //!关联题目更新时进行默认显示判断，未赋值则进行默认赋值
    const showDefault=()=>{
        if(isJSON(defaultshow)){
            JSON.parse(defaultshow).forEach((v,i)=>{
                    let refCode = v["refCode"]; 			
                    if(refCode.split(".").length === 2){
                        let temp = refCode.split(".");
                        if(temp[0] === "this"){
                            //!this替换为父题目的code answer为父值
                            temp[0] = data.code;
                        }
                        refCode = temp.join(".");
                    }
                    if(refCode === curQuestion["code"]){
                        //!获取当前关联题目更新时需要进行格式化
                        if(matchValue(v["refValue"],  curQuestion["value"])){
                            if(!props.value){
                                //?值为空时进行赋值、若有多个条件则执行最后一个 
                                setPlaceHoder(v["value"].split(";"));
                            }						   							
                        }
                    }
                });
        }
    };
    useEffect(()=>{
        showDefault();
    // eslint-disable-next-line react-hooks/exhaustive-deps
    },[curQuestion])

    useEffect(()=>{
        if(placeHolder.length>0){
            setParam(answerInit());
        }
    },[placeHolder])
    
    useEffect(()=>{
        if(param){
            callBack(param);
        }
    },[param])

    //如果存在默认值则加入
    const onChange=(val,item)=>{

        //构造填空题answer对象
        //{id,value,code}
        let p=Object.assign({},param);

        //增加或移除数组中的元素
        if(val.target.checked){

            p.value.push(item);
        }else{
            p.value.splice(p.value.findIndex(ite => ite === item), 1);
        }
        p.time=new Date().getTime();
        setParam(p);
    }
   
    return(
        <div>
            <List  code={code} className='answerCheckBoxplugin'  key={{id}}>
                {optionItem.map((_e,_index)=>{

                    return(
                            mode!==0?
                            //todo 填空题报告样式待修改
                            // className={`item ${_e.rightitem?"rightChecked":param.value.includes(_e.id)?"wrongChecked":null}`}
                            <Checkbox checked={param?param.value.includes(_e.item):false} key={_e.id}>
                                {_e.item}
                            </Checkbox>
                            :
                            <Checkbox  checked={param?param.value.includes(_e.item):false} key={_e.item} onChange={(val)=>onChange(val,_e.item)}>
                                {_e.item}
                            </Checkbox>
                    );
                })}
            </List>
        </div>
    )}

const fillItem=({data})=>{
    let item;
    if(data.class==="answerplugin"){

        item=<AnswerPlugin {...data}></AnswerPlugin>

    }else if(data.class==="answerlistplugin"){

        item=<AnswerListPlugin {...data}></AnswerListPlugin>; 

    }else if(data.class==="answerCheckBoxplugin"){

        item=<AnswerCheckBoxplugin {...data}></AnswerCheckBoxplugin>

    }
    return item;
}
export default memo(fillItem);