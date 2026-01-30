import "./index.less";
import { useEffect, useState, memo, useCallback } from "react";
import { NavBar, Icon,WhiteSpace,Modal,Switch,List,Button, Card} from "antd-mobile";
import PageWrap from "./../../../components/PageWrap";
import JRoll from "./../../../components/Jroll";
import {useRequestData} from "./../../../util/hooks";
import {queryExaminationReport} from "./../../../util/request";
import StatusBox from "./../../../components/StatusBox";
import QuestionAnswer from "./../../../components/Question"
import CardBody from "antd-mobile/lib/card/CardBody";
import { Prompt } from "react-router-dom";
import { FormattedMessage,useIntl  } from 'react-intl';

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const ExaminationReport = (props) => {
    const intl = useIntl();

    const [height, setHeight] = useState(document.documentElement.clientHeight);

    const fromCourse= props.config ? props.config.fromCourse: false;

    const [id]=useState(!fromCourse ? props.location.id : props.config.id);

    const extra=!fromCourse ? (props.location.extra ? props.location.extra :  {} ): (props.config.extra ? props.config.extra : {}) ;


    const [curQuestion,SetCurQuestion]=useState();
    const [onlyWrong,SetOnlyWrong]=useState(false);
    const [curIndex,SetCurIndex]=useState(1);
    const [showDetail,SetShowDetail]=useState(false);
    useEffect(() => {
        const height = document.documentElement.clientHeight
            - document.querySelector(".am-navbar").offsetHeight
            - document.querySelector(".report-card").offsetHeight - 6;
        setHeight(height)
        if(curQuestion){
            SetCurIndex(curQuestion.no);
        }
    }, [height,curQuestion])

    const {location,history}=props;
    
    const canlookscore=location.canlookscore && location.canlookscore === "1" ?  true :  props.config && props.config.extra.canlookscore ? props.config.extra.canlookscore === "1": false;
    const canlookanswer=location.canlookanswer && location.canlookanswer === "1" ?  true :  props.config && props.config.extra.canlookanswer ? props.config.extra.canlookanswer === "1": false;
    const isExercise=location.isExercise;

    const letftMenu=()=>{
        
        if(isExercise){
           setNeedPrompt(false);
           if(props.location.callback){
                props.location.callback();
           }else{
            window.history.back(-1);
           }
        }else{
            const {callback}=props  &&  props.config ? props.config : {} ;
            fromCourse ? (location.callback ? location.callback() : (callback ? callback() : history.push("/learn"))): window.history.back(-1);
        }

        
    }

    const headerRender = () => {
        return fromCourse ? "":
        <div className="headerNav">
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { 
                letftMenu() }}>
               <FormattedMessage id="exam.examReport" />
            </NavBar>
        </div>
            
    }

    //todo 待封装查询报告详情数据

    let [status,data,pageCallback] =useRequestData(queryExaminationReport,null,{...extra,id:id});

    const detailTitle=()=>{
        return(
             <List.Item
                    extra={<Switch
                                checked={onlyWrong}
                                onChange={() => {
                                    let only = !onlyWrong;
                                    //刷新当前题目，改变当前题目索引
                                    const cur=data.data.find(function(_e) {  //find返回符合筛选挑条件的第一个元素
                                        if(!_e.groupQuestiontype){
                                            return only || ( !_e.isRight);//only为true则显示全部
                                        }else{
                                            return false
                                        }
                                    })
                                    SetCurQuestion(cur);
                                    SetOnlyWrong(only);
                                }}
                            />}
        ><FormattedMessage id="exam.onlyMistake" /></List.Item>

        )
    }

    function changeQuestion(oper,index){
        //true上一题 false 下一题
        let newIndex=index;
        if(oper){
            newIndex=newIndex+1;
        }else{
            newIndex=newIndex-1;
        }
        //如果当前索引不合法则return退出
        if(newIndex<=0||newIndex>data.number){
            return;
        }
        //切换题目，遍历集合
        const cur=data.data.find(function(_e) {  //find返回符合筛选挑条件的第一个元素
            let opera=newIndex===_e.no;
            if(onlyWrong){
                opera=opera&&!_e.isRight
            }
            return opera;
        })
        if(cur){ 
            SetCurQuestion(cur);
        }else{
            //递归调用 是否没有上一步题目
            changeQuestion(oper,newIndex);
        }
    }

    function goDetail(_e) {
        SetCurQuestion(_e);
        SetShowDetail(true);
    }
    const {isPass,allScore,overLineScore,getScore,submitTime}= data;

    const [needPrompt, setNeedPrompt] = useState(true);
    const [from_my_custom_modal,set_from_my_custom_modal]=useState(false);
    
    const [width, setWidth] = useState(document.documentElement.clientWidth);
 
    useEffect(() => {
         const cwidth = (document.documentElement.clientWidth )/6 -20;
        setWidth(cwidth)
    }, [setWidth])

    return (<PageWrap headerRender={headerRender}  pullRefresh={false}>
        <Prompt
            when={needPrompt}
            message={() => {
                if (!from_my_custom_modal) {
                    setTimeout(() => {
                        set_from_my_custom_modal(true);
                        letftMenu();
                    }, 50);

                }
                return from_my_custom_modal;

            }}
        />
        <div className="report-card">
            <div className="score"><FormattedMessage id="exam.answerReport" /></div>
            <div className="score-num">
                <span className="num">{getScore}</span>
                <span className="content">{intl.formatMessage({ id: 'unit.score' })}</span>
            </div>
                {/* <div className="report-result">
                    {
                        canlookscore ?
                            <div className="report-desc">
                                <div className="title item">得分:&nbsp;&nbsp;<span className="result-score">{getScore}</span>分</div>
                                <div className="passStatus" style={{ background: isPass === '1' ? "#2F9631" : "#B00020" }}>
                                    <div className="inner" >{isPass === "1" ? "及格" : "不及格"}</div>
                                </div>
                            </div> : ""
                    } 

                    <div className="report-detail">
                        <span className="item"><span className="header">总分</span>:&nbsp;&nbsp;{allScore}分</span>
                        <span className="item"><span className="header">合格分数</span>:&nbsp;&nbsp;{overLineScore}分</span>
                        <span className="item item-time"><span className="header">提交时间</span>:&nbsp;&nbsp;<span>{submitTime ? submitTime.split(".")[0]  : ""}</span></span> 
                    </div>
                </div> */}

        </div>
       
        <div className="examinationReportPageView" style={{height : `${height}px`,overflow:"auto"}} >
            {
                status === "success" ? data.data && data.data.length > 0 ? <div 
                className="itemUl" 
                id={`jroll_${id}`} 
                height={`${height}px`}
                options={{
                    bounce: false
                }}>
                <ul style={{textAlign:"left", overflow: "auto", height: "100%"}}>
                    {
                        data.data.map((_e, _i) => {
                            if(_e.questiontype==="questionGroup"){
                                return "";
                            }
                            return <div style={{display:"inline-block",margin:"0 10px",width:`${width}px`}} key={`${_e.id}_question`}>
                                        <li  className="question_index" onClick={()=>{goDetail(_e)}} style={{background:(_e.isRight?"#2F9631":"#B00020")}}>
                                                {_e.no}
                                        </li> 
                                        <WhiteSpace></WhiteSpace>
                                    </div>

                        })
                    } 
                </ul>
                </div>: <StatusBox status={"null"} size={"sm"} /> : <StatusBox status={status} size={"sm"} onReload={()=>pageCallback}/>
            }
           {/* 展示题目详情下方窗口 */}
           <Modal
                className="popupModal"
                popup
                visible={showDetail}
                onClose={()=>{SetShowDetail(false); SetOnlyWrong(false)}}
                animationType="slide-up"
                afterClose={() => { }}
                title={detailTitle()}
                >
                    {
                    curQuestion?
                    <div style={{height:"100%"}}>
                        <div className="header">
                                {curQuestion!=null?<div className="noTitle">第{curQuestion.no}题({curQuestion.score+intl.formatMessage({ id: 'unit.score' })})</div>:""}
                        </div>
                        <div className="content">
                            <QuestionAnswer data={curQuestion} mode={canlookanswer ? 1 : 2} isReport={true}></QuestionAnswer>
                        </div>
                        <div className="footer">
                            <Button style={{width:"48%"}} onClick={()=>changeQuestion(false,curIndex)}><FormattedMessage id="btn.prevQue" /></Button>
                            <Button style={{width:"48%"}} onClick={()=>changeQuestion(true,curIndex)}><FormattedMessage id="btn.nextQue" /></Button>
                        </div>
                    </div>
                    :
                    <StatusBox status={"null"} size={"sm"} />
                    }
            </Modal>
        </div>
    </PageWrap>);
}

export default memo(ExaminationReport);