import "./index.less";
import {useCallback,useState,useReducer,useEffect } from "react";
import { NavBar, Icon,WhiteSpace,Button,WingBlank,Modal, List} from "antd-mobile";
import Question from "../../components/Question"
import QuestionProgress from "./progress"
import Jroll from "../../components/Jroll";
import React from "react";
import { getQuestionnaireDetail, loopPostRequest }  from "../../util/request";
import { useRequest ,useMyInterval} from "../../util/hooks";
import PageWrap from "../../components/PageWrap";
import { submitQuestionNaire,signCourseTask } from "../../util/request";
import { ToastFunc } from "../../util";
import { hideLoading, showLoading } from "../../util/Axios";
import { SafeArea} from "antd-mobile-v5";
import SignatureDetail from "../CourseDetail/SignatureDetail";
import { FormattedMessage,useIntl  } from 'react-intl';


// export const qType = {
//     "selectquestionexam": <FormattedMessage id="practice.single" />,
//     "mulselectquestionexam": <FormattedMessage id="practice.multiSelect" />,
//     "judgequestionexam":  <FormattedMessage id="practice.judge" />,
//     "fillquestionexam":  <FormattedMessage id="practice.fillQue" />,
//     "essayquestionexam":  <FormattedMessage id="practice.easy" />,
// }


const QuestionNaireDetail = ({config}) => {
    const intl = useIntl();
    
    //请求问卷数据
    const [ questionData, status ] = useRequest(getQuestionnaireDetail, {"id": config.id})
    const [memid]=useState(config.memid);
    const [needsign]=useState(config.needsign);
    const [taskName]=useState(config.taskName);

    const [per,SetPer]=useState(0);
    const [isLast,setIsLast]=useState(false);
    const [index,setIndex]=useState(0);
    let totalNum=questionData.length;

    let fromCourse=config.fromCourse ? config.fromCourse : false;//判断是否为来自于课程的问卷任务

    //当前进行修改的题目
    const [curQuestion,SetCurQuestion]=useState({});
    //保存答案集合map用作进度判断
    const [answereds,SetAnswereds]=useState([]);
    //利用hooks将updateAnswer函数传入子组件内部调用
    const [qningData,updateAnswer]=useReducer((state,action)=>{
        
        //旧属性赋值
        let newState = state; ;
        if(!newState.length||newState===0){
            newState= questionData;
        }
        let arr = []
        for(let i=0;i<newState.length;i++){
            
            if(newState[i].id===action.id){
                //子组件传递的值
                newState[i]=action;
                arr = [...answereds]
                const res=arr.findIndex(v => { return v === action.id;  });
                if(res<0 && action.state.length>0){
                    arr.push(action.id);
                }else if(res>=0 && action.state?.length<=0){
                    arr.splice(res,1)
                }

                SetAnswereds(arr)
            }
        }

        SetCurQuestion(action.curAnswer);
        //进度设置 计算进度
        SetPer(100*arr.length/totalNum);
        return newState;
    }, []);

    const [submitData]=useState(
        {
            data: qningData ? qningData.data : [],
            startTime:new Date().getTime(),
            endTime:new Date().getTime()
        });

    const[hasSubmited,setHasSubmited]=useState(false);//是否提交过问卷

    const[showAnswerCardDlg,setShowAnswerCardDlg]=useState(false);//是否显示答题卡的标识
    const[showSignDlg,setShowSignDlg]=useState(false);//是否显示答题卡的标识
    const[taskSignDescDlg,setTaskSignDescDlg] = useState({});


    //提交试卷函数
    const submitFunc=()=>{
        let params = {};
        let method = null;

        if (fromCourse) {
            params = {
                memid: config.memid,
                data: JSON.stringify(qningData),
                courseid: config.courseid,
                taskid: config.taskid,
                useTime: usetime,   
            }
            method = loopPostRequest;
        } else {
            params = {
                data: JSON.stringify(qningData),
                memid: memid,
                questionnaireid:config.id
            }
            method = submitQuestionNaire;
        }

        const callBacFunc=(res) => {
            if (res.status === 200 && res.data.result==='success') {
                setHasSubmited(true);
                ToastFunc({ content: intl.formatMessage({ id: 'tip.commitSuc' }) });

                if(needsign === "1" && !showSignDlg){//需要签名
                    if (res.data && res.data.param) {
                        let answ=JSON.parse(res.data.param);
                        setTaskSignDescDlg({ answerid: answ.answerid,membernswerid:answ.membernswerid});
                    }
                    setShowSignDlg(true);      
                  }else{
                    let answ=JSON.parse(res.data.param);
                    submitqninationSuccess(answ.membernswerid);
                  }

                
            } else {
                ToastFunc({ content: intl.formatMessage({ id: 'tip.commitFaild' }) });
            }
        }

        if(method === submitQuestionNaire){
            method(params).then((res) => {
            
                callBacFunc(res);
            })
        }else{
            method("trainWeb/Course/subTask",params,(res)=>{
                callBacFunc(res);
            },()=>{
                config.goBack();
            });
        }

        
    }
    //提交按钮
    const sumit=()=>{
        Modal.alert(intl.formatMessage({ id: 'train.subExamPaper' }), intl.formatMessage({ id: 'train.confirmSub' }), [
            { text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => console.log('cancel') },
            { text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => 
                {
                    submitFunc();               
                    
                }   
            },
          ])
    }
    //提交成功后的回调
    const submitqninationSuccess=(answid)=>{
        //提交成功
        config.refresh(answid);
        config.goBack();
    }
    const past=()=>{
        if(totalNum>0){
            if(index>0){
                setIsLast(false);
                setIndex(index-1);
            }
        } 
    }
    const next=()=>{
        if(totalNum>0){
            if(index+1>=totalNum-1){
                setIsLast(true);
            }
            setIndex(index+1);
        }  
    }

    const headerRender = () => {
        return (<div className="header">
                { !fromCourse ? (
                    <NavBar mode="light" 
                    rightContent={
                        <div>
                            <Button className="submit" onClick={() => sumit()}><FormattedMessage id="btn.sumbit" /></Button>
                        </div>
                    }
             key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() =>
                    {
                        Modal.alert(intl.formatMessage({ id: 'train.unsubQAPaper' }), intl.formatMessage({ id: 'train.confirmExit' }), [
                            { text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => console.log('cancel') },
                            { text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => 
                                {
                                    config.goBack();
                                }   
                            },
                          ])
                    }}>
                   {config.title}
                </NavBar>):""
                }
            </div>)
    }

    const [usetime,setUsetime] =useState(0);//计时时间

    useMyInterval(()=>{
        setUsetime(usetime+1);
    },1000,config.taskid)


    useEffect(()=>{
        setUsetime(0);
    },[config.taskid])//更新config.taskid后初始化计时


    const [width, setWidth] = useState(document.documentElement.clientWidth);
    useEffect(() => {
        // ! 正式环境和本地环境不同。本地环境需要减去底部tab的高度
        
        const cwidth = document.documentElement.clientWidth/6 -20;
        setWidth(cwidth)
    }, [setWidth])

     //点击答题卡
    const onClickAnswerCard = (e, i) => {
        //切换当前索引

        //setIndex(_e.no-1);
        setIndex(i);


        if (i + 1 >= totalNum) {
            setIsLast(true);
        } else {
            setIsLast(false);
        }
    }


    //todo 根据返回数据渲染组件
    return (
        <>
        <div style={{backgroundColor:"#fff"}}>
            <SafeArea position='top' />
        </div>
        <PageWrap className="NairePage" headerRender={headerRender} status={status} pullRefresh={false}>
            <div>
                <div style={{ display: "flex",margin:'15px 20px 0 0' }}>
                    <div style={{ flex:'1',width: "auto" }}>
                        <QuestionProgress per={per} />
                    </div>
                   
                    <div className="process-nav">
                        
                        {answereds.length}/{questionData.length}<FormattedMessage id="unit.question" />
                        <div className="anwerCard"  onClick={() => { setShowAnswerCardDlg(true) }}></div>
                        {fromCourse?<Button disabled={hasSubmited ? true : false} 
                            style={{height:'24px',lineHeight:'24px',fontSize:'14px',marginLeft:'8px'}}
                            onClick={sumit}><FormattedMessage id="btn.sumbit" /></Button>: ""}
                    </div>
                </div>

                {/* <WhiteSpace size="xl"/> */}
                <div style={{height:"100%",position: "relative", top: "0px", left: "0px", overflow: "scroll"}} 
                    className="itemUl" 
                    id={`jroll_${config.id}`} 
                    // scrollX={false}
                    options={{
                        bounce: false
                    }}>
                    <div className="content">
                    {
                            questionData && questionData.length > 0 ? questionData.map((_e, _index)=>{
                                _e.answerCallBack=updateAnswer;
                                return <WingBlank style={{display:index!==_index?"none":"inherit"}} key={`${_e.id}_WingBlank`}>
                                     
                                    {/* <div className="title">
                                        <div className="type" >{`[${qType[_e.questiontype]}]`}&nbsp;</div>
                                        <div >{_e.no} / {questionData.length}</div>
                                    </div> */}

                                        <Question  mode={hasSubmited ? 2: 0}  autoGroup={questionData} key={_e.id} data={_e} currentIndex={index} index={_index} submitData={submitData} showComment={false}  showTitleIndex={true}/>
                                    </WingBlank>
                            }) : ""
                    }
                    </div>
                </div>
             </div>
             <div className="footer">
                    {
                        <div style={{width:"100%",display:"flex",justifyContent: 'center'}}>
                            {/* <Button className="questionMenu" onClick={()=>past()}>上一题</Button> */}
                            {
                                isLast?<Button onClick={()=>sumit()} className="questionMenu" disabled={hasSubmited ? true: false}><FormattedMessage id="btn.sumbit" /></Button>
                                :<Button className="questionMenu" onClick={()=>next()}><FormattedMessage id="btn.nextQue" /></Button>
                            }
                        </div>
                    }
            </div>

            <Modal
                className="naireModalLess"
                popup
                visible={showAnswerCardDlg}
                closable={true}
                onClose={()=>{setShowAnswerCardDlg(false);console.log("关闭窗口")}}
                animationType="slide-up"
                afterClose={() => { }}
                >
                <List renderHeader={() => <div><FormattedMessage id="label.answerCard" /></div>} className="popup-list">
                    <ul style={{textAlign:"left"}}>
                        {  questionData && questionData.length > 0 ? questionData.map((_e, _index)=>{
                            return <div key={`${_e.id}_answerModal`} style={{display:"inline-block",margin:"0 10px",width: `${width}px` }}>
                                        <li className={`${answereds.includes(_e.id)?"downAnswer":""} question_index`} onClick={()=>onClickAnswerCard(_e,_index)}>{_e.no}</li>
                                        {
                                            index===_index?<li key={{_index}} className="currentQuestion"></li>:''
                                        }
                                        <WhiteSpace></WhiteSpace>
                                    </div>

                        }):""}
                    </ul>
                    {/* <List.Item>
                        <Button type="primary" onClick={()=>{setShowAnswerCardDlgDlg(false)}}>确定</Button>
                    </List.Item> */}
                </List>
                
            </Modal>


            <Modal className="ModalLess"
                popup
                visible={showSignDlg}
                closable={false}
                maskClosable={false}
                onClose={() => { setShowSignDlg(false); console.log("关闭窗口") }}
                animationType="slide-up"
                afterClose={() => { }}
            >
                <SignatureDetail  taskName={taskName} callBack={(url) => {
                    
                    let params = {
                        signUrl: url,
                        answerid: taskSignDescDlg.answerid,
                    }

                    
                    showLoading();
                    signCourseTask(params).then((data) => {
                        hideLoading();

                        if (data.status === 200 && data.data && data.data.result === "success") {
                            ToastFunc({ content: intl.formatMessage({ id: 'train.signSuc' }) });
                            setShowSignDlg(false);
                            submitqninationSuccess(taskSignDescDlg.membernswerid);

                        } else if (data.data && data.data.result === "Failed") {
                            ToastFunc({ content: data.data.param });
                            setShowSignDlg(false);
                            submitqninationSuccess(taskSignDescDlg.membernswerid);
                        } else {
                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'train.signFail' }),
                                [
                                    {
                                        text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                                            setShowSignDlg(false);
                                            submitqninationSuccess(taskSignDescDlg.membernswerid);
                                        }
                                    }
                                ]);

                        }
                    }).catch(() => {
                        hideLoading();
                        Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'train.signError' }),
                            [
                                {
                                    text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                                        setShowSignDlg(false);
                                        submitqninationSuccess(taskSignDescDlg.membernswerid);
                                    }
                                }
                            ]);

                    })



                }} failCallBack={() => {
                    setShowSignDlg(false);
                    submitqninationSuccess(taskSignDescDlg.membernswerid);
                }} />

            </Modal>

    </PageWrap>
    </>
    );
}
export default QuestionNaireDetail;