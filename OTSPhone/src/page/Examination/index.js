import "./index.less";
import { memo, useCallback,useEffect,useState} from "react";
import { NavBar, Icon,Tabs,List,Steps, Modal} from "antd-mobile";
import { WhiteSpace,Button} from 'antd-mobile';
import ExamDefaultImg from "./../../images/examDefaultBg.png";
import {queryPaperInner, startupBeforExamination,queryExamDetail, addEmployeeExaminationMember, sGet, getEmployeeId, getExaminationhasPreExercise, getExaminationPaperPreExercise} from "../../util/request"
import StatusBox from "./../../components/StatusBox";
import Detail from "./detail"
import Records from "./records"
import Ranks from "./rank"
import { ToastFunc } from "../../util";
import { Prompt } from "react-router-dom";
import { hideLoading, showLoading } from "../../util/Axios";
import { useRequestData } from "../../util/hooks";
import { FormattedMessage,useIntl  } from 'react-intl';

const ExaminationDetail = (props) => {
    const intl = useIntl();

    const [examinationId]=useState(props.match.params.id);

    let [status,data,pageCallback] =useRequestData(queryExamDetail,null,{id:examinationId});

    let [preStatus,pdata,prePageCallback] =useRequestData(getExaminationhasPreExercise,null,{parentId:examinationId});

    const [examInfo,setExamInfo]=useState({});

    const [preExam,setPreExam]=useState(false);//是否能考前练习
 
    useEffect(()=>{
        if(data && data.paperId){
            setExamInfo({data:data});
        }
    }, [data]);

    useEffect(()=>{
        if(pdata && pdata.result === "success"){
            setPreExam(true);
        }
    }, [pdata]);


    const tabs = [
            { title: intl.formatMessage({ id: 'exam.detail' }), sub: '1' },
            { title: intl.formatMessage({ id: 'exam.examRecord' }), sub: '2' },
            { title: intl.formatMessage({ id: 'exam.examRank' }), sub: '3' },
        ];
    const backCallback=()=>{
        if(window.history){
            window.history.back(-1);
            return
        }
        Modal.alert(intl.formatMessage({ id: 'label.tip' }),intl.formatMessage({ id: 'tip.plzSelectedReviewer' }), [
        { text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => console.log('cancel') },
        { text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
            props.history.push('/learn')
            return
        }},
        ])
        
        // if (!props.location.params) {
        //     window.history.back(-1);
        //     return;
        // }

        // const { callBack ,backUrl } = props.location.params;

        // if (callBack) {
        //     callBack();
        // } else if (backUrl) {
        //     props.history.push(backUrl)
        // }
    }

    const[isStartingExam,setIsStartingExam]=useState(false);//标识是否正在开始考试

    //!todo 考试要判断考试是否允许补考，时间是否开始或结束，是否已考合格等情况
    //立即开始
    function goDetail() {
        let param = {
            paperId: examInfo.data.paperId,
            type: "forexam",
            parentId: examinationId,
            rootId: examinationId,
        }  
        // setNeedPrompt(false);
        setIsStartingExam(true);
        showLoading(true);
        startupBeforExamination(param).then((res) => {
            if (res.data.result !== "success") {
                setIsStartingExam(false);
                hideLoading(false);
                ToastFunc({ content: res.data.param, duration: 3 });
                return;
            } else {
                queryPaperInner({id:examInfo.data.paperId,type:"forexam",parentId:examinationId,rootId:examinationId}).then((res)=>{
                    setIsStartingExam(false);
                    hideLoading(false);
                    if(res.data && res.data.code !== "timeout"){
                        // debugger
                        setNeedPrompt(false);
                        props.history.push({
                            pathname: `/examing`,
                            params: {...examInfo.data,...res.data},
                            callBack:()=>{
                                    props.history.push({
                                        pathname: `/exam/${examinationId}`,
                                        params: {
                                           callBack:()=>{backCallback()}
                                        }
                                    })
                                },
                            config:{id:examInfo.data.paperId,type:"Examintion",parentId:examinationId,title:examInfo.data.title}
                        })
                    }
                });
            }
        });
    }

    //申请加入考试
    function goApply(){
        addEmployeeExaminationMember({id:examinationId,type:"apply"}).then((res)=>{
            hideLoading(false);
            if(res.data && res.data.code !== "timeout" && res.data.result === "success"){
                 ToastFunc({content:intl.formatMessage({ id: 'tip.applySuccess' })});
                 pageCallback();
            }
        });

    }

    function goPreExercise(){
        let param = {
            paperId: examInfo.data.paperId,
            type: "forexam",
            parentId: examinationId,
            rootId: examinationId,
            isExercise:true,
        }
        //获取练习数据
        showLoading(true);               
        getExaminationPaperPreExercise(param).then((res)=>{
            hideLoading(false);
            if(res.data && res.data.code !== "timeout"){
                // debugger
                setNeedPrompt(false);
                props.history.push({
                    pathname: `/examing`,
                    params: {...examInfo.data,...res.data, ...{autoGroup:false,isExercise:true,defaultShowNum:0,initDone:false}},
                    callBack:()=>{
                            props.history.push({
                                pathname: `/exam/${examinationId}`,
                                params: {
                                    callBack:()=>{backCallback()}
                                }
                            })
                        },
                    config:{id:examInfo.data.paperId,type:"Examintion",parentId:examinationId,title:examInfo.data.title}
                })
            }
        });    
    }


   


    const title=(_e)=>{
        return (
            <div  className="bgImage"  style={{backgroundImage: "url("+examInfo.data.imgUrl+"),url("+ExamDefaultImg+")"}}>
                <div className="backIcon" onClick={() => backCallback()}>
                  <Icon type="left" color="#fff" />
                </div>
                
            </div>
        )
    }

    const examTabs = (_e) =>{
        return(
            <div className="content">
                <Tabs tabs={tabs} 
                    initialPage={0}
                    onChange={(tab, index) => { console.log('onChange', index, _e); }}
                    onTabClick={(tab, index) => { console.log('onTabClick', index, tab); }}
                >
                    <div style={{ backgroundColor: '#fff' }}>
                        <Detail _e={_e} showExercise={!examInfo.data.isclose && preExam && examInfo.data.hasin } goPreExercise={goPreExercise}/>
                        <div className="footer" style={{flexDirection:"column"}}>
                            {examInfo.data.isclose ? 
                            (<Button type={"primary"} className="btn-box  no-exam"><FormattedMessage id="label.close" /></Button>)
                            : (examInfo.data.hasin ? 
                            (
                            <Button type={"primary"} className={ examInfo.data.canExaminate &&  examInfo.data.examState != intl.formatMessage({ id: 'exam.onpublish' }) && examInfo.data.examState != intl.formatMessage({ id: 'exam.grading' }) ? "btn-box can-exam":"btn-box no-exam" }  onClick={() => {goDetail()}}><FormattedMessage id="label.start" /></Button>
                            )
                            :
                            (<Button type={"primary"} className={ examInfo.data.canExaminate ? "btn-box can-exam":"btn-box no-exam" }  onClick={() => {goApply()}}><FormattedMessage id="label.applyjoin" /></Button>)
                            )
                            }
                        </div>
                    </div>
                    <div style={{ display: 'flex',alignItems: 'center', justifyContent: 'left', backgroundColor: '#fff' }}>
                        <Records _e={_e} history={props.history} examinationId={examinationId} callBack={()=>{backCallback()}} setRoute={()=>setNeedPrompt(false)}   />
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'left',  backgroundColor: '#fff' }}>
                        <Ranks _e={_e} history={props.history}/>
                    </div>
                </Tabs>
                <WhiteSpace />
            </div>
      )} ;

    const [needPrompt, setNeedPrompt] = useState(true);
    const [from_my_custom_modal,set_from_my_custom_modal]=useState(false);
    return (
        <div className="Examination">
            <Prompt
                when={needPrompt}
                message={() => {
                    
                    if (!from_my_custom_modal) {

                        if(isStartingExam){//判断是否正在开始考试

                            ToastFunc({content:intl.formatMessage({ id: 'exam.plzWait' })})
                        }else{
                            
                            setTimeout(() => {
                                set_from_my_custom_modal(true);
                                backCallback();
                             }, 50);
                        }

                    }
                    return from_my_custom_modal;

                }}
            />
         { status === "success" ?
            examInfo.data? 
            <div className="exam-container" >
                {title(examInfo.data)}
                {examTabs(examInfo.data)}
                <WhiteSpace />
            </div> :<StatusBox status={"null"} size={"sm"} /> : <StatusBox status={status} size={"sm"}/> 
         }
        </div>
        
    );
}
//解决函数组件无用渲染的问题，类组件中可以继承pureComponent和重写shouldComponentUpdate生命周期方法
// React.memo会返回一个纯化(purified)的组件MemoFuncComponent，这个组件将会在JSX标记中渲染出来。
// 当组件的参数props和状态state发生改变时，React将会检查前一个状态和参数是否和下一个状态和参数是否相同，
// 如果相同，组件将不会被渲染，如果不同，组件将会被重新渲染。
export default memo(ExaminationDetail);