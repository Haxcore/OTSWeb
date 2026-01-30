import { Checkbox,WingBlank,WhiteSpace,List} from "antd-mobile";
import "./index.less";
import {useState} from "react";
import parseHtml from '../../util/plugin';
 
const SingleQuestion=({data,mode,onlyShowAnswer,showTitleIndex,changeCounter})=>{

    const {state,answerCallBack}=data;
    const title = data.title
    const [param,setParam]=useState(data);
    const onChange=({no,id})=>{
        console.log("对选择答案进行赋值");
        let pam=Object.assign({},param);
        //设置选择值
        pam.state=id;
        //!构造answer为关联题目使用
        pam.curAnswer={"code":data.code,"value":no};
        //为回调参数重新赋值
        setParam(pam);
        //调用回调函数传递回答值
        answerCallBack(pam);
        changeCounter()
    }
    // useEffect(() => {
    //     eventEmitter = emitter.addListener("updateInfo",(msg)=>{
    //         this.setState({
    //             msg
    //         })
    //     });
    //     return
    //     return () => {
    //         cleanup
    //     };
    // }, [input]);

    const CurModule=({item})=>{
        let dom=null;
        if(mode===0){
            //考试模式
            dom=<div>
                <Checkbox.CheckboxItem className={state !== item.id ? 'item' : 'checked-item'} checked={state === item.id} key={item.id} onChange={() => onChange(item)} >
                    {item.title}
                </Checkbox.CheckboxItem>
            </div>
        }else if(mode===1){
            //结果查看模式 根据结果改变样式
            if (!onlyShowAnswer) {
                dom = <div>
                    <Checkbox.CheckboxItem className={`item ${item.rightitem ? "rightChecked" : item.id === state ? "wrongChecked" : null}`} checked={state === item.id} key={item.id}>
                        {item.title}
                    </Checkbox.CheckboxItem>
                </div>
            } else {
                dom = <div>
                    <Checkbox.CheckboxItem className={`item ${item.rightitem ? "rightChecked" : null}`} checked={item.rightitem} key={item.id}>
                        {item.title}
                    </Checkbox.CheckboxItem>
                </div>
            }

        }else if(mode===2){
            //无答案的结果查看模式
            dom=<div>
                    <Checkbox.CheckboxItem className="item" checked={state === item.id} key={item.id} >
                        {item.no+":"+item.title}
                    </Checkbox.CheckboxItem>
                </div>
        }
        return dom;
    }

    return (
        <div className="Question">
            <div className="title" >
                {<div dangerouslySetInnerHTML={showTitleIndex ? { __html: `${data.no}.${title}` } : { __html: title }} />}

            </div>
            <List>
                {data.items.map(item => (
                    <div  key={`${item.id}Question`}>
                        <CurModule item={item}></CurModule>
                    </div>
                ))}
            </List>
        </div>);
}
export default SingleQuestion;