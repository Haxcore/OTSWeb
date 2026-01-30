import {  useCallback, useState } from "react";
import { NavBar, Icon, Button, WhiteSpace, WingBlank,Modal } from 'antd-mobile';
import { useRequest } from "./../../util/hooks";
import PageWrap from "./../../components/PageWrap";
import "./index.less";
import QuestionNaireStart from "./starting";
import QuestionNaireResult from "./result";
import ExamDefaultImg from "./../../images/examDefaultBg.png";
import { getQuestionnaireDetail } from "../../util/request";
import { useEffect } from "react";
import { FormattedMessage,useIntl  } from 'react-intl';

const QuestionnaireDetail = (props) => {
    const intl = useIntl();

    const [data]= useState(props.location.params?.data?props.location.params?.data:{});
    console.log(data,'data')
    const [hasAnswer,setHasAnswer]=useState(data.hasAnswer);
    const [startModal,setStartModal]=useState(false);
    const [resutlModal,setResultModal]=useState(false);
    const [answerid,setAnswerid]=useState('');
    const [config,setConfig]=useState({
        ...data,
        memid:data.QuestionnaireMemberid,
        id:data.id,
        refresh:(answid)=>{setHasAnswer("1");setAnswerid(answid)}
     });


     useEffect(()=>{
        if(answerid){

            setConfig({...config,answerid:answerid});
        }
     },[answerid])


    const startNaire=()=>{
        //todo 跳转问卷页面
        setStartModal(true);
    }
    const checkState=()=>{

        let qstate=intl.formatMessage({ id: 'train.startQuestionnaire' });
        let useful=false;
        if(data.isclose){
            qstate=intl.formatMessage({ id: 'train.closed' });
            useful=true;
        }
        else if(data.isNotStart === "1")
        {
            qstate=intl.formatMessage({ id: 'train.unstart' });
            useful=true;
        }
        else if(data.isEnd=== "1")
        {
            qstate=intl.formatMessage({ id: 'train.end' });
            useful=true;
        }
        return {disabled:useful,state:qstate};
    }
    const resultView=()=>{
        //todo 查看问卷结果 构造modal窗口
        setResultModal(true);
    }

    const backCallback=()=>{
        if (!props.location.params) {
            window.history.back(-1);
            return;
        }

        const { callBack ,backUrl } = props.location.params;

        if (callBack) {
            callBack();
        } else if (backUrl) {
            props.history.push(backUrl)
        }
    }

    const {title,remark}=data;
    const headerRender = useCallback(()=>{
        return <div className="header-start">
            <NavBar  mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={()=>{backCallback()}}>
                {title}{data.isclose ? <span style={{color:"red"}}>（{intl.formatMessage({ id: 'label.close' })}）</span> : ""}
            </NavBar>
        </div>
            
    }, [ title, props.history ])

    return ( <PageWrap headerRender={headerRender} status={"success"} pullRefresh={false}>
                <div className="QuestionNaire" > 
                    {/* 问卷封面 */}
                    <div className="QuestionInfo">
                        <WhiteSpace></WhiteSpace>
                        {/* <img className="defaultIcon" src={ExamDefaultImg}  alt=""/>
                        11 */}
                        <div className="defaultIcon" style={{backgroundImage: "url("+data.imgUrl+"),url("+ExamDefaultImg+")"}}/>
                        {/* 问卷简介 */}
                        <div className="profile">
                            <div className="title">{remark}</div>
                            <div className="tipss">
                                {hasAnswer!=="1" ?<FormattedMessage id="tip.plzAnswerQA" />:<FormattedMessage id="tip.tksForYourAnswer" />}
                            </div>
                        </div>
                    </div>
                    {/* 开始问卷按纽 */}
                    <div className="QuestionBtn">
                    { 
                        hasAnswer!=="1" ?
                        <Button disabled={checkState().disabled} onClick={()=>{startNaire()}} type="primary" className="btn-start">{checkState().state}</Button>
                        :
                        <Button onClick={()=>{resultView()}} type="primary" className="btn-start"><FormattedMessage id="btn.viewDetail" /></Button>
                    }
                    </div>
                    
                    
                </div>
                <Modal
                        className="startModal"
                        style={{maxHeight:"100%"}}
                        popup
                        visible={resutlModal}
                        onClose={()=>{console.log("关闭窗口");}}
                        animationType="slide-up"
                        afterClose={() => { }}
                        title={""}>
                        {
                            <div style={{height:"100%"}}>
                                {/* 结果查看 */}
                                <QuestionNaireResult config={{...config,goBack:()=>setResultModal(false)}}></QuestionNaireResult>
                            </div>

                        }
                </Modal>
                <Modal
                        className="startModal"
                        style={{maxHeight:"100%"}}
                        popup
                        visible={startModal}
                        onClose={()=>{
                            // todo 未提示前关闭窗口不提交退出，不会保留进度
                            
                        }}
                        animationType="slide-up"
                        afterClose={() => { }}
                        title={""}>
                        {  
                            <div style={{height:"100%"}}>
                                {/* 考试组件 */}
                                <QuestionNaireStart config={{...config,goBack:()=>setStartModal(false)}}></QuestionNaireStart>
                            </div>
                        }
                </Modal>
    </PageWrap> );
}
 
export default QuestionnaireDetail;