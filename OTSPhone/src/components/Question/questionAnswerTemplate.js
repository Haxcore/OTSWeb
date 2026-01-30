import { WhiteSpace, WingBlank,List,TextareaItem, InputItem, } from "antd-mobile"
import { Space } from "antd-mobile-v5"
import { useEffect } from "react";
import {useState} from "react";
import { FormattedMessage,useIntl  } from 'react-intl';

const SingleAnswer=({data,onlyShowAnswer})=>{
    const intl = useIntl();

    const {isRight,errormsg,picked,analyze,rightIndex}=data;
    return(
        <div className="answer_div">
            <Space style={{'--gap':"24px"}}  direction="vertical">
                {!onlyShowAnswer?
                    (isRight?<li style={{color:"green"}}>{intl.formatMessage({ id: 'train.ansRight' })}</li>:
                    <li style={{color:"red"}}>{intl.formatMessage({ id: 'train.ansWrong' })}:{errormsg}</li>)
                    :""
                }
                <div className={`answerStatus ${isRight ? "right" : "error"}`}><span>{intl.formatMessage({ id: 'train.answer' })}: </span>{rightIndex || picked}</div>
                <div className="ans-analyse">
                    <div>
                        
                            <span>{intl.formatMessage({ id: 'train.analysis' })}: </span>
                            <div className="c-omit9">{analyze}</div>
                    </div>
                </div>
            </Space>
        </div> 
    )
}
const MultiAnswer=({data,onlyShowAnswer})=>{
    const intl = useIntl();

    const {isRight,errormsg,picked,analyze,rightIndex}=data;
    return(
        <div className="answer_div">
            <Space style={{'--gap':"24px"}}  direction="vertical">
                { !onlyShowAnswer?
                    (isRight? <li style={{color:"green"}}>{intl.formatMessage({ id: 'train.ansRight' })}</li>:
                    <li style={{color:"red"}}>{intl.formatMessage({ id: 'train.ansWrong' })}:{errormsg}</li>)
                    :""
                }
                <div className={`answerStatus ${isRight ? "right" : "error"}`}><span>{intl.formatMessage({ id: 'train.answer' })}: </span>{rightIndex || picked}</div>
                <div className="ans-analyse">
                    <div>
                        <span>{intl.formatMessage({ id: 'train.analysis' })}:</span>
                        <div className="c-omit9">{analyze}
                        </div>
                    </div>
                </div>
            </Space>
        </div> 
    )
} 
const JudgeAnswer=({data,onlyShowAnswer})=>{
    const intl = useIntl();

    const {isRight,errormsg,rightIndex,analyze,isright}=data;

    const [right, setRight] = useState(isright);
    useEffect(() => {
        setRight(data.isright);
    }, [data.id]);
 
    return(
        <div className="answer_div">
            <Space style={{'--gap':"24px"}}  direction="vertical">
                { !onlyShowAnswer?
                    (isRight?<li style={{color:"green"}}>{intl.formatMessage({ id: 'train.ansRight' })}</li>:
                    <li style={{color:"red"}}>{intl.formatMessage({ id: 'train.ansWrong' })}:{errormsg}</li>)
                    :""
                }
                <div className={`answerStatus ${isRight ? "right" : "error"}`}><span>{intl.formatMessage({ id: 'train.answer' })}: </span>{right === '0' ? intl.formatMessage({ id: 'train.wrong' }) : intl.formatMessage({ id: 'train.right' })}</div>
                <div className="ans-analyse">
                    <div>
                        <span>{intl.formatMessage({ id: 'train.analysis' })}:</span>
                        <div className="c-omit9">{analyze}
                        </div>
                    </div>
                </div>
            </Space>
        </div> 
    )
}
const FillAnswer=({data,onlyShowAnswer})=>{  
    const intl = useIntl();

    const {myanswerAry,analyze,anwstr}=data;
    if(myanswerAry){
        //排序
        myanswerAry.sort((e1,e2)=>{
            
            return data.title.indexOf(e1._id)-data.title.indexOf(e2._id);
        },false);
    }
    //构造答案列表
    return(
        <ui className="contAnswer" renderHeader={intl.formatMessage({ id: 'train.myAns' })}>
            <div className="itemUI">

                {onlyShowAnswer ?  <div>{intl.formatMessage({ id: 'train.answer' })}:{anwstr}</div> : ""}
                {!onlyShowAnswer ?
                    <li>
                        <div>{intl.formatMessage({ id: 'train.myAns2' })}</div>
                        {data.canlookanswer === "1" ? null : <div>{intl.formatMessage({ id: 'train.rightAns' })}</div>}
                        <div>{intl.formatMessage({ id: 'train.resultAns' })}</div>
                        <div>{intl.formatMessage({ id: 'label.owerScore' })}</div>
                    </li>
                    : ""}
                {
                    !onlyShowAnswer && myanswerAry ? myanswerAry.map((answer) => {
                        return (
                            <li>
                                {!onlyShowAnswer ? <div>{answer.myanswer}</div> : ""}
                                {data.canlookanswer === "1" ? null : <div>{answer.standardAnswer}</div>}
                                {!onlyShowAnswer ? <div>{answer.error ? answer.error : "{intl.formatMessage({ id: 'train.ansRight' })}"}</div> : ""}
                                {!onlyShowAnswer ? <div>{answer.curscore ? answer.curscore.toFixed(2) : 0}</div> : ""}
                            </li>
                        )
                    }) : ""
                }               
            </div>
            <div className="ans-analyse">
                <div>
                    <div>{intl.formatMessage({ id: 'train.analysis' })}:</div>
                    <div className="c-omit9">{analyze}
                    </div>
                </div>
            </div> 
        </ui>   
    )
}
const EasyAnswer=({data,showComment,onlyShowAnswer})=>{
    const intl = useIntl();

    const {getscore,allscore,analyze,comment}=data;
    const [resultView]=useState(true);
    return(
        <List>
            <List.Item>
            {intl.formatMessage({ id: 'exam.answerkey' })}:<TextareaItem disabled={resultView} autoHeight type="text" maxLength={200}  rows={3}  defaultValue={analyze} className='answerplugin textarea'/>
            </List.Item>
            {!onlyShowAnswer && showComment ?
                <List.Item>
                    {intl.formatMessage({ id: 'label.totalScore' })}:{allscore}
                </List.Item>
                : ""}
            {!onlyShowAnswer && showComment ?
                <List.Item>
                    {intl.formatMessage({ id: 'label.owerScore' })}:{getscore}
                </List.Item>
                : ""}
            <List.Item>
                {intl.formatMessage({ id: 'train.analysis' })}:
                    <div className="c-omit9 ansyquestion_content" >{analyze}</div> 
            </List.Item>
            {
              !onlyShowAnswer && showComment ?
                    <List.Item>
                        {intl.formatMessage({ id: 'train.comment' })}:<TextareaItem disabled={resultView} autoHeight maxLength={200} rows={3} type="text" defaultValue={comment} className='answerplugin' />
                    </List.Item>
                    : ""
            }
            
        </List>
    )
}
const questionAnswer=(props)=>{

    let dom="";
    //state表示为逐题模式还是分页模式，默认为逐题模式
    const {data,showComment,onlyShowAnswer} = props;
    //答案查看模式
    switch (data.questiontype) {
        case "selectquestionexam":
            dom =  <SingleAnswer data={data} onlyShowAnswer={onlyShowAnswer}></SingleAnswer>
            
            break;
        case "mulselectquestionexam":
            
            dom =  <MultiAnswer data={data} onlyShowAnswer={onlyShowAnswer}></MultiAnswer>
            break;
        case "judgequestionexam":
            
            dom =  <JudgeAnswer data={data} onlyShowAnswer={onlyShowAnswer}></JudgeAnswer>
            break;
        case "fillquestionexam":

            dom =  <FillAnswer data={data} onlyShowAnswer={onlyShowAnswer}></FillAnswer>
            break;
        case "essayquestionexam":

            dom = <EasyAnswer data={data} showComment={showComment} onlyShowAnswer={onlyShowAnswer}></EasyAnswer>
            break;
        default:
            dom =<div><FormattedMessage id="train.noMatch" /></div>
            break;
        }
    return dom
   
}
export default questionAnswer;