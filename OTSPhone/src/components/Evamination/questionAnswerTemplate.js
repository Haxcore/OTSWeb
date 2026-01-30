// import {List, Input,Space,Typography,Spin} from "antd";
import { List, Input, Space, Radio, Switch, Slider, Form, Toast, ProgressBar  } from 'antd-mobile-v5'

import {useState} from "react";
import { FormattedMessage,useIntl  } from 'react-intl';

// const { Title, Paragraph} = Typography;
const ContentDiv=(data)=>{
    const {analyze} = data
    return(
        <div>
            <div><FormattedMessage id="exam.explanation" />:</div>
            {
                analyze?<div style={{whiteSpace: 'pre-wrap'}}> {analyze} </div>:null
            }
        </div>
    )
}
const SingleAnswer=({data})=>{
    const {isRight,errormsg,analyze,state,isPartRight}=data;
    return(
        <div className="QuestionAnswer">
                <Space size="large">
                    <div className="answerStatus right"><FormattedMessage id="exam.answerkey" />:{data.picked}</div>
                    <div className={`answerStatus ${isRight?"right":"error"}`}><FormattedMessage id="exam.myanswer" />:{
                        state?data.items.find(e=>{return e.id===state}).no:'无'
                    }</div>
                </Space>
                <div className="ans-analyse">
                    <ContentDiv analyze={analyze}></ContentDiv>
                    {/* <Typography>
                        <Title level={5}>答案解析:</Title>
                        {
                            analyze?<Paragraph> <pre>{analyze}</pre> </Paragraph>:null
                        }
                    </Typography> */}
                </div>
        </div> 
    )
}
const MultiAnswer=({data})=>{
    const {isRight,errormsg,state,analyze, status}=data;
    let states='';
    if(state){
        state.forEach(e=>{
            const result=data.items.find(_e=>{return e===_e.id});
            if(result){
                states+=result.no+" ";
            }
        })
    }
    return(
        <div className="QuestionAnswer">
                <Space size="large">
                    <div className="answerStatus right"><FormattedMessage id="exam.answerkey" />:{data.picked}</div>
                    <div className={`answerStatus ${isRight?"right":status == 3?'conflex':"error"}`}><FormattedMessage id="exam.myanswer" />:{
                        state.length>0?states:<FormattedMessage id="label.no" />
                    }</div>
                </Space>
                <div className="ans-analyse">
                <ContentDiv analyze={analyze}></ContentDiv>

                    {/* <Typography>
                        <Title level={5}>答案解析:</Title>
                        {
                            analyze?<Paragraph> <pre>{analyze}</pre> </Paragraph>:null
                        }
                    </Typography> */}
                </div>
        </div> 
    )
} 
const JudgeAnswer=({data})=>{
    const {isright,errormsg,state,analyze}=data;
    return(
        <div className="QuestionAnswer">
                <Space size="large">
                    <div className="answerStatus right"><FormattedMessage id="exam.answerkey" />:{isright==='1'?'正确':'错误'}</div>
                    <div className={`answerStatus ${state===isright?"right":"error"}`}><FormattedMessage id="exam.myanswer" />:{state?state==='1'?<FormattedMessage id="train.right" />:<FormattedMessage id="train.wrong" />:<FormattedMessage id="label.no" />}</div>
                </Space>
                <div className="ans-analyse">
                    <ContentDiv analyze={analyze}></ContentDiv>

                    {/* <Typography>
                        <Title level={5}>答案解析:</Title>
                        {
                            analyze?<Paragraph> <pre>{analyze}</pre> </Paragraph>:null
                        }
                        
                    </Typography> */}
                </div>
        </div> 
    )
}
const questionAnswer=(props,type)=>{
    let dom="";
    //state表示为逐题模式还是分页模式，默认为逐题模式
    const {data, pType,ifLoading} = props;
    //答案查看模式
    switch (data.questiontype) {
        case "selectquestionexam":
            dom =  <SingleAnswer data={data}></SingleAnswer>
            
            break;
        case "mulselectquestionexam":
            
            dom =  <MultiAnswer data={data}></MultiAnswer>
            break;
        case "judgequestionexam":
            
            dom =  <JudgeAnswer data={data}></JudgeAnswer>
            break;
        default:
            dom =<div><FormattedMessage id="train.noMatch" /></div>
            break;
        }
    // return <Spin spinning={ifLoading}>{dom}</Spin>
    return <div>{dom}</div>
   
}
export default questionAnswer;