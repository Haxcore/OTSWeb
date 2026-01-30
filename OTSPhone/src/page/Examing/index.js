import "./index.less";
import { memo, useCallback,useState,useEffect,useReducer } from "react";
import { NavBar, Icon,Flex, Checkbox,Slider} from "antd-mobile";
import { WhiteSpace,Button,WingBlank,Progress,Modal,List,Accordion,Radio} from 'antd-mobile';
import Question from "./../../components/Question"
import QuestionProgress from "./progress"
import { submitExamination,autoSaveTempExamination,selectEmployee,queryPaperInner, loopPostRequest ,signCourseTask,post} from "../../util/request"
import { ToastFunc,getUrlParams } from "../../util";
import React from "react";
import {formatTime} from "./../../util"
import { Prompt } from "react-router-dom";
import SelectEmployee from "../../components/AccordionDialog/SelectEmployees";
import { hideLoading, showLoading } from "../../util/Axios";
// import {qType} from "./../QuestionnaireDetail/starting";
import SignatureDetail from "../CourseDetail/SignatureDetail";
import cookie from 'react-cookies'
import ExamCamera from "../../components/ExamCamera";
import { useRef } from "react";
import { useImperativeHandle } from "react";
import { forwardRef } from "react";
import ExamImgCode from "../../components/ExamImgCode";
import { FormattedMessage,useIntl  } from 'react-intl';

const alert = Modal.alert;

//计时器
const TimerTicker=forwardRef((props,ref)=>{
    const intl = useIntl();

    const {isExaming,examinationTime,submitFunc,getSnapState,showSnap,canSwitch,switchTime,getCurSwitchTime}=props;

    const [examingTime,setExamingTime]=useState(examinationTime);
    let [restSwitch,setRestSwitch]=useState(switchTime);

    //子组件将方法暴露出去
    useImperativeHandle(ref,()=>({
        getTimeTickTime:()=>{
            return examingTime;
        }
    }))   

    //考试限时大于0则开启定时器
    let timer = 0;
    useEffect(() => {
        if(examinationTime <= 0 ){//时间为0，不倒计时
            return
        }

         let timer = 0;
        if (isExaming && TimerTicker) {
            if(examingTime!=0){
                timer = setInterval(() => {

                    setExamingTime(examingTime => {

                        if (examingTime < 0 ) {
                            submitFunc();         
                            clearInterval(timer)
                        }
                        let newTime = document[getVisibilityState()] === "hidden" ? examingTime :examingTime - 1000
                        return newTime
                    });
    
                }, 1000)
            }
        }
        return () => {
            console.log("exit")
            // 组件销毁时，清除定时器
            clearInterval(timer)
        };
    }, [isExaming,examinationTime])

    useEffect(()=>{
        if(restSwitch <0 && canSwitch.toString()=='true'){
            // submitFunc();
            alert(intl.formatMessage({ id: 'tip.noSwitchingTimes' }))
        }
        getCurSwitchTime(restSwitch)
    },[restSwitch])


    const [startCloseTime,setStartCloseTime]=useState(0);//切换到后台的时间

    //抓拍后考试自动提交是因为打开相机或文件夹，检测不到页面隐藏时间，回到考试页面时startCloseTime=0，screenCloseTime不正常导致考试时间变成0
    //第二次抓拍又出现startCloseTime有值，但是值不准确，screenCloseTime很大，导致考试小于零
    const listenEvent = () => {        
    

        let spState=showSnap && getSnapState && getSnapState();

        let showingSpDlg= showSnap && spState && spState.getTime() > 0; 

        let currentTime = new Date();
        //这里打开拍照对话框时统计隐藏考试界面的时间
         if (document[getVisibilityState()] === "hidden") {
            if(canSwitch.toString()=='true' && (!showingSpDlg)){//显示拍照对话框时，不统计切换次数
                console.log('离开该页面',canSwitch,restSwitch);
                setRestSwitch(restSwitch=>{
                    return restSwitch-1;
                })
            }
            

            setStartCloseTime(currentTime.getTime());
            if(spState){
                setStartCloseTime(spState.getTime());
            }

        } else {
            console.log('切回');
            
            if(canSwitch.toString()=='true' && 0 <=  restSwitch  && restSwitch <= 3){
                
                let msg= intl.formatMessage({ id: 'tip.lastSwiTime' }) +(restSwitch );

                ToastFunc({content:msg, duration:3});
            }

            let tempStartCloseTime = startCloseTime;

            if(tempStartCloseTime === 0){//开始时间为0 统计错误，需要获取考试的抓拍开始时间
                
                if(!spState){
                    return ;
                }else{
                    tempStartCloseTime = spState.getTime();
                 }
            }
            let screenCloseTime = Math.floor((currentTime.getTime() - tempStartCloseTime) / 1000)*1000;

            setExamingTime(examingTime => {
                return examingTime - screenCloseTime
            });
        }
    }

    const getVisibilityState=()=>{
        var prefixes = ['webkit', 'moz', 'ms', 'o'];
    
        if ('visibilityState' in document) {
          return 'visibilityState';
        }
    
        for (var i = 0; i < prefixes.length; i++) {
            if ((prefixes[i] + 'VisibilityState') in document){
              return prefixes[i] + 'VisibilityState';
            }  
        }
        // 找不到返回 null
        return null;
    }


    const  getHiddenProp=()=>{
        var prefixes = ['webkit','moz','ms','o'];
        // 如果hidden 属性是原生支持的，我们就直接返回
        if ('hidden' in document) {
          return 'hidden';
        }
        
        // 其他的情况就循环现有的浏览器前缀，拼接我们所需要的属性 
        for (var i = 0; i < prefixes.length; i++){
          // 如果当前的拼接的前缀在 document对象中存在 返回即可
          if ((prefixes[i] + 'Hidden') in document) {
            return prefixes[i] + 'Hidden';
          }  
        }
    
        // 其他的情况 直接返回null
        return null;
    }
    useEffect(()=>{
        let visProp=getHiddenProp();

        if (visProp) {

            // 有些浏览器也需要对这个事件加前缀以便识别。
            var evtname = visProp.replace(/[H|h]idden/, '') + 'visibilitychange';
            document.removeEventListener(evtname,listenEvent);
            document.addEventListener(evtname, listenEvent,false);
        }

         return ()=>{
            if (visProp) {

                // 有些浏览器也需要对这个事件加前缀以便识别。
                var evtname = visProp.replace(/[H|h]idden/, '') + 'visibilitychange';
                document.removeEventListener(evtname,listenEvent);
    
            }
        }

    })


    

   return (<div className="show-retime"><FormattedMessage id="exam.remainTime" />：{examingTime && examingTime >0 ? formatTime(examingTime) :examinationTime==0?<FormattedMessage id="exam.unlimitedTime" />: <FormattedMessage id="exam.TimesUp" />} </div>);
})


// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const ExaminationDetail = ({location, history ,fromCourse,courseid,callBack,isExecisetask,taskName,needsign}) => {
    const intl = useIntl();
    const qType = {
        "selectquestionexam": intl.formatMessage({ id: 'practice.single' }),
        "mulselectquestionexam": intl.formatMessage({ id: 'practice.multiSelect' }),
        "judgequestionexam":  intl.formatMessage({ id: 'practice.judge' }),
        "fillquestionexam":  intl.formatMessage({ id: 'practice.fillQue' }),
        "essayquestionexam":  intl.formatMessage({ id: 'practice.easy' }),
    }
    const examinationAllData =location && location.params ? location.params : {_totalquestion:0,examinationTime:0};

    const isExercise=examinationAllData.isExercise;
    
    const canCheckBack=examinationAllData.canCheckBack;

    const {canSnap,snapTime,switchTime,canSwitch,checkOnlineTime,canCheckOnline} = isExercise ? {canSnap:false,canSwitch:false,canCheckOnline:false}:examinationAllData;
    
    const {_totalquestion,examinationTime}=location && location.params ? location.params : {_totalquestion:0,examinationTime:0};
    const [taskDesc,setTaskDesc]=useState(taskName);
    const [taskTitle,setTaskTitle]=useState(null);

    const {id,parentId,title} = location && location.config ? location.config : { id: null, parentId: null } ;

    const popCallBack = location && location.callBack ? location.callBack : null;
    const [per,SetPer]=useState(0);
    const [showEmpDlg,setShowEmpDlg]=useState(false);
    const [showAnswerCardDlg,setShowAnswerCardDlgDlg]=useState(false);
    const [showSignDlg,setShowSignDlg]=useState(false);
    const [showSignMode,setShowSignMode]=useState("forExamMode");//签名模式
    const [taskSignDescDlg,setTaskSignDescDlg] = useState(false);

    const [isLast,setIsLast]=useState(false);
    const [isFirst,setIsFirst]=useState(true);
    const [index,setIndex]=useState(0);
    const [pageIndex,setPageIndex]=useState(1)
    const [isExaming]=useState(true);
    const [totalNum]=useState(_totalquestion);
    //保存答案集合map用作进度判断
    const [answereds,SetAnswereds]=useState([]);
    //当前进行修改的题目
    const [curQuestion,SetCurQuestion]=useState({});
    //利用hooks将updateAnswer函数传入子组件内部调用
    const [examingData,updateAnswer]=useReducer((state,action)=>{
        //旧属性赋值
        let newState = Object.assign({}, state);
        let arr = []
        for(let i=0;i<newState.data.length;i++){
            if(newState.data[i].id===action.id){
                //子组件传递的值
                newState.data[i]=action;
                arr = [...answereds]
                const res=arr.findIndex(v => { return v === action.id;  });
                if(res<0){
                    if(action.questiontype!=='fillquestionexam'&&action.state.length>0){
                        arr.push(action.id);
                    }else if(action.questiontype==='fillquestionexam'&&action.curAnswer?.value?.length>0){
                        arr.push(action.id);
                    }
                }else{
                    if(action.questiontype==='fillquestionexam' && action.curAnswer?.value?.length<=0){
                        arr.splice(res,1)
                    }else if(action.questiontype!=='fillquestionexam'&&(!action.state || action.state.length<=0)){
                        arr.splice(res,1)
                    }
                }
                SetAnswereds(arr)
            }
        }
           
        // setIndex(action.no-1)
        SetCurQuestion(action.curAnswer);
        //进度设置 计算进度
        SetPer(100*arr.length/totalNum);
        return newState;
    }, location.params);

    const [submitData,setSubmitData]=useState(
        fromCourse === undefined ? (isExercise ?{//练习
            data: examingData ? examingData.data : [],
            id:id,
            snapFile:[],
            parentId:parentId,
            startTime:new Date().getTime(),
            endTime:new Date().getTime(),
            isExercise:"exercise",
       }:{//考试
            data: examingData ? examingData.data : [],
            id:id,
            snapFile:canSnap && snapTime!=0 ? examinationAllData.snapFile :[],
            parentId:parentId,
            startTime:new Date().getTime(),
            endTime:new Date().getTime(),

       }): isExecisetask !== undefined ? {//练习
        data: examingData ? examingData.data : [],
        id:id,
        parentId:parentId,
        taskid:parentId,
        courseid:courseid,
        startTime:new Date().getTime(),
        endTime:new Date().getTime(),
        isExercise:isExecisetask,
       }:{//课程任务考试
        data: examingData ? examingData.data : [],
        id:id,
        parentId:parentId,
        taskid:parentId,
        courseid:courseid,
        snapFile:canSnap && snapTime!=0 ? examinationAllData.snapFile :[],
        startTime:new Date().getTime(),
        endTime:new Date().getTime(),
       });
    const autoGroup=examingData ? examingData.state === "0" : false;//是否整卷或逐卷

    const group = examingData ? examingData.autoGroup : false;//是否自动分组
    const ExamingContext = React.createContext();
    const [examingTime,setExamingTime]=useState(isExercise ? 0 : examinationTime);
    const [globleChangeCount,setGlobleChangeCount]=useState(0);
    const [stopCamera,setStopCamera]=useState(false)
 
    const [examsubData,setExamsubData]=useState({});//考试待提交的数据
    const [examSignUrl,setExamSignUrl]=useState("");//考试签名图片地址

    


    //提交试卷函数
    const submitFunc=(callback,radiokey={},signUrl="")=>{
        clearInterval(examTimer);  
        setStopCamera(true)     
        showLoading()
        //外部参数
        let outData={};
        if(location.search){
            console.log(location.search,'location.search');
            const paramStr=getUrlParams("param",location.search);
            if(paramStr){
                outData=JSON.parse(paramStr);
            }
        }
       
        
        // **重新封装集合提交答案
        let subDate=Object.assign({},submitDataRef.current,outData);
        if(signUrl){
            subDate.signUrl=signUrl;//签名图片地址
        }
        //设置提交时间
        subDate.endTime=new Date().getTime();
        subDate.fihishTime=getCurrentTime();
        subDate.data=JSON.stringify(subDate.data);
        subDate.snapFile=JSON.stringify(subDate.snapFile);
        //添加下一步处理人
        if(radiokey.id){
            subDate.nextdeal = radiokey.id;
            subDate.close = true;
        }


        const callbackfunc=(res)=>{
            hideLoading();
            
            let result;
            const data=res.data;
            //如果返回特定值，有下一步流程则进行审批人员选择
            if(res.status === 200){
                //成功返回上一步页面
                //判断内部报错与工作流跳出
                if(data.result__code){
                    if(data.result__code==="601"||data.result__code==="602"){
    
                        console.log('内部错误601') 
                        
                    }else if(data.result__code==="701"){
    
                        console.log('内部错误701') 
                    }else if(data.result__code === "400"){
    
                        console.log('内部错误400') 
                    }else{
                        console.log('内部错误') 
                    }
                    ToastFunc({content:data.message});
                }else{
                    
                    if(data["result"] === "success"){		
    
                        console.log("提交成功");
                        hideLoading()
    
                        if (needsign === "1" && !showSignDlg) {//需要签名
                            console.log('需要签名');
                            if (data.param) {
                                setTaskSignDescDlg({ answerid: JSON.parse(data.param).answerid, });
                            }
                            setShowSignMode("forTaskMode");
                            setTaskTitle("");
                            setShowSignDlg(true);
                        } else {
                            setNeedPrompt(false);
                            setTimeout(() => {
                                submitExaminationSuccess(data);
                            }, 100);
                        }
                        ToastFunc({content:intl.formatMessage({ id: 'tip.commitSuc' })});
                      
                    }else{
                        if(data["param"] === "neednext"){
                            console.log("打开选择处理人窗口")
    
                            //查询是否需要考试签名
                            const pre = post('/workflow/queryeditfieldbytableStep', { "tabletype": "ApplyCheckExaminationTable", "wfid": "" });
                            pre.then((res) => {
                                hideLoading();
                                if (res.status === 200) {
                                    

                                    var needShowSign = res.data.needsign === "1" ? true : false;//1或者0
                                    if (needShowSign) {
                                        setTimeout(() => {
                                            setExamsubData({
                                                 callback: (url)=>{
                                                    setExamSignUrl(url);//签名图片地址
                                                    setShowEmpDlg(true);
                                                },
                                            });
                                             
                                             
                                            if(fromCourse === undefined){
                                                setTaskDesc(title);
                                            }else{
                                                setTaskDesc(taskName);
                                            }
                                            setTaskTitle(intl.formatMessage({ id: 'exam.examSign' }));
                                            setShowSignMode("forExamMode");
                                            setShowSignDlg(true);
                                        }, 50);

                                    } else {
                                        setShowEmpDlg(true);
                                    }
                                }
                            }).catch(() => {
                                setShowEmpDlg(true);
                            });

    
    
    
                           
                        }else{
                            ToastFunc({content:intl.formatMessage({ id: 'tip.commitFaild' })});
                        }
                    }
                }	  
                console.log('成功返回上一步页面') 
                
            }else{
                console.log('错误')
                ToastFunc({content:intl.formatMessage({ id: 'tip.commitError' })+"，status："+res.status});
            }
            if(callback){
                callback();
            }
            return result;
        }

        let method= fromCourse === undefined ? submitExamination : loopPostRequest;//考试

        if( method === submitExamination){          
            showLoading();
            loopPostRequest("trainWeb/ExaminationPageFolder/submitExamination",subDate,(res)=>{
                callbackfunc(res)
            },(error)=>{
                hideLoading();
                console.error("提交错误");    
                Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.commitError' }),
                [
                    {
                        text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                            set_from_my_custom_modal(true);
                            setTimeout(()=>{
                                backfuc();
                            },100);
                            
    
                        }
                    }
                ]);
            })

        }else{
            showLoading();

            method("trainWeb/Course/subTask",subDate,(res)=>{
                callbackfunc(res)
            },()=>{
                Modal.alert(intl.formatMessage({ id: 'label.tip' }),intl.formatMessage({ id: 'tip.commitError' }),
                [
                    {
                        text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                            set_from_my_custom_modal(true);
                            setTimeout(()=>{
                                backfuc();
                            },100);
                            
    
                        }
                    }
                ]);
            });
        }

       
    }
    //选择完人员提交
    const submitNextDeal=(radiokey={})=>{
        
        if(!radiokey.id){
            ToastFunc({content:intl.formatMessage({ id: 'tip.plzSelectedReviewer' })});
            return;
        }
        submitFunc(()=>{setShowEmpDlg(false)},radiokey,examSignUrl);
        hideLoading();
    }
    //提交按钮
    const sumit=()=>{
        alert(intl.formatMessage({ id: 'train.subExamPaper' }), intl.formatMessage({ id: 'exam.confirmSub' }), [
            { text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => console.log('cancel') },
            { text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => 
                {                  

                    submitFunc();
                }   
            },
          ])
    }
    //提交成功后的回调
    const submitExaminationSuccess=(data={})=>{

        clearInterval(examTimer)
        hideLoading();
       
        if(isExercise){
             //提示是否查看答案
             Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'exam.ifShowAns' }), [{
                text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {
                    backfuc();
                }
            },{
                text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
                    console.log('详细报告');
                     debugger
                    setTimeout(() => {
                        let json=JSON.parse(data.param);
                        if(data.param && json.examinationReportid){
                            //跳转到查看报表页面，展示答题卡，且标识答题卡完成情况
                            history.push({
                                pathname: `/examinatioReport`,
                                id: json.examinationReportid,
                                canlookscore: "1",
                                canlookanswer: "1",
                                isExercise:isExercise,
                                callback: () => {
                                    setNeedPrompt(false);
                                    // history.push({
                                    //     pathname: `/exam/${parentId}`,
                                    //     params: {
                                    //         // callBack: callBack,
                                    //         backUrl: `/learn`
                                    //     }
                                    // })
                                    window.history.back(-1);
                                    //backfuc();
                                }
                            })
                        } 
                        
                    }, 100);

                    // setTimeout(() => {
                    //     backfuc();
                    // }, 80);
          
                }
            }]);
        }else{
            //提交成功
            backfuc();
        }
       
        console.log("提交成功");
    }

    // 整卷的时候滚动到当前题目
    const scorllCurrent=(num)=>{
        let element=document.getElementsByClassName("am-question-lg")[num];
        if( element){
            element.scrollIntoView({behavior:"smooth",block:"center",inline:"start"});
        }
    }
    //点击答题卡
    const onClickAnswerCard=(e,i)=>{
        if(canCheckBack == 'false') {
            ToastFunc({ type: "info", content: intl.formatMessage({ id: 'exam.notallowBack' }) });
            return
        }
        //切换当前索引
        setIndex(i);
        if(autoGroup){//整卷
            // let currentPage =Math.floor(i/10)
            // setPageIndex(currentPage+1)
            // let index = String(i)
            // const num = index.substring(index.length-1)
            // scorllCurrent(num)
            scorllCurrent(i) //无分页时
        } else {//逐题
          
            if (i + 1 >= totalNum) {
                setIsLast(true);
            } else {
                setIsLast(false);
            }
        }
        
        //?是否需要关闭答题卡
        //setShowAnswerCardDlgDlg(false);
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

    useEffect(()=>{
         if(id == null){//传递过来的考试试卷id为空则返回上一个页面
            setNeedPrompt(false);
             window.history.back(-1);
         }
        
    },[])

    useEffect(()=>{
        let arr=[]
        if(examinationAllData.isCache){
            for(let j=0;j<examinationAllData.data.length;j++){
                const current = examinationAllData.data[j]
                if(current.questiontype==='fillquestionexam' && current.curAnswer?.value?.length>0){
                    arr.push(current.id);
                }else if(current.questiontype!=='fillquestionexam' && current.state?.length>0){
                    arr.push(current.id);
                }
                SetAnswereds(arr)
                
            }
            SetPer(100*arr.length/totalNum);
        }
        
    },[])
    //初始化题目
    useEffect(() => {
        if(totalNum<=1){
            setIsLast(true);
        }
    }, [totalNum])

    //todo 选择提交的人员属性待封装
    // const [radiokey, setRadiokey] = useState("");
    // let [status,data,datasource,pageCallback]=useRequestAccordionData(selectEmployee);
    // const onChange=(key)=>{//使用
    //     console.log("key",key)
    //     pageCallback(key);
    // }
    // const radioOnChange=(key,value)=>{
    //     console.log("radiochange:",key,value);
    //     setRadiokey({id:key,value:value});
    // }
    const [questionData,setQuestionData]=useState([]);
    const [pageData,setPageData]= useState([])
    useEffect(() => {
        if (examingData) {
            let arr = [];
            for (let _index = 0; _index < examingData.data.length; _index++) {
                let _e = examingData.data[_index];
                if (autoGroup || _e.questiontype !== 'questionGroup') {//当前数据项需要显示，则添加到数组中
                    arr.push(_e);
                }
            }
            setQuestionData(arr);
            setPageData(arr);
        }
    }, [JSON.stringify(examingData ? examingData.data : "")]);

    // useEffect(()=>{
    //     if(autoGroup){
    //         console.log('pageIndex',pageIndex);
    //         let arr =[...pageData]
    //         if(arr.length<10){
    //             setIsLast(true);
    //         }
    //         if(pageIndex!==1 )setIsFirst(false)
    //         if(pageIndex===1){
    //             setIsLast(false);
    //             setIsFirst(true)
    //             setQuestionData(examingData.data.slice(0,10))
    //         }else if((pageIndex-1) === Math.floor(arr.length/10)){
    //             setIsLast(true);
    //             setQuestionData(arr.slice((pageIndex-1)*10,arr.length))
    //         }else{
    //             setIsLast(false);
    //             setQuestionData(arr.slice((pageIndex-1)*10,pageIndex*10))
    //         }
    //     }
    // },[pageIndex])

    const pastPage=()=>{
        if(totalNum>0){
            let lastPage = pageIndex-1
            setPageIndex(lastPage) 
            scorllCurrent(0) 
        } 
    }
    const nextPage=()=>{
        if(totalNum>0){
            let nextPage = pageIndex+1
            setPageIndex(nextPage)
            scorllCurrent(0)

        }  
    }



    const changeSnapTime=(snaptime)=>{
        examinationAllData.snapTime = snaptime
    }

    const changeCheckOnlineTime=(checkOnlineTime)=>{
        examinationAllData.checkOnlineTime = checkOnlineTime
    }


    const getCurSwitchTime=(swtich)=>{
        examinationAllData.switchTime = swtich
    }
    //等效于 didMount 和 didUpdate 里写入 存放最新值防止闭包
    const submitDataRef = useRef()
    useEffect(()=>{
        submitDataRef.current = submitData
    })
    const changeSnapFile =(snapFile)=>{
        examinationAllData.snapFile = snapFile
        let arr={...submitData,snapFile}
        setSubmitData(arr)
    }

    //同步抓拍过程中的考试时间
    const UpdateCloseSnapTime=(snaptime)=>{
        examinationAllData.snapTime = snaptime
    }


    //等效于 didMount 和 didUpdate 里写入 存放最新值防止闭包
    const tempExaminationRef=useRef();
    const getCurrentTime=()=>{
       return tempExaminationRef.current ? tempExaminationRef.current.getTimeTickTime() :0;
    }

    const tempSnapRef=useRef();
    const getSnapCurrent=()=>{
       return tempSnapRef.current ? tempSnapRef.current.getTempSnapStateRef() : null;
    }

    const getSnapState=()=>{
        return getSnapCurrent()
    }
 
    const saveTempExam=()=>{
        var courseParam={
            id:submitData.id,	 
            taskid:submitData.taskid,
            courseid:submitData.courseid,
            parentId:parentId,
            ...examinationAllData,
            data:JSON.stringify(submitData.data),
            examinationTime:getCurrentTime(),
        };

        if( examinationTime === "" || examinationTime ===0 ||  courseParam.examinationTime !== 0){
            autoSaveTempExamination(courseParam);
            setGlobleChangeCount(0)
        }
       
    }
    let examTimer = null
    useEffect(()=>{
        if(!isExercise){
            examTimer=setInterval(()=>{
                saveTempExam();
            },10000)
            return()=>{
                clearInterval(examTimer)
            }
        }
    },[])

    // 操作三次自动缓存考试信息
    const changeCounter=()=>{
        if(globleChangeCount >=3){
            saveTempExam()
            setGlobleChangeCount(1)
        }else{
            setGlobleChangeCount(globleChangeCount +1)
        }
    }
    useEffect(()=>{
        if(!isExercise){
            changeCounter();
        }
    },[setGlobleChangeCount])



    
    const [needPrompt,setNeedPrompt]=useState(true);
    const [from_my_custom_modal,set_from_my_custom_modal]=useState(false);
    const backfuc = () => {
        if (fromCourse === undefined) {
            window.history.back(-1);
        }
        if (callBack) { 
            callBack();
        }
    }

    const [width, setWidth] = useState(document.documentElement.clientWidth);
    useEffect(() => {
        // ! 正式环境和本地环境不同。本地环境需要减去底部tab的高度
        const cwidth = document.documentElement.clientWidth/6 -20;
        setWidth(cwidth)
    }, [setWidth])


    //todo 根据返回数据渲染组件
    return (
        <div className="ExamPage" id="ExamPage" >           
            <Prompt when={needPrompt} message={(loc) => {
                    if(!from_my_custom_modal){
                        if(showSignDlg){
                            setShowSignDlg(false);
                            setNeedPrompt(false);
                            setTimeout(()=>{
                                submitExaminationSuccess();
                            },20)
                            return false;
                        }
                         let title= isExercise==false ?intl.formatMessage({ id: 'exam.ifExitCurExam' }) : intl.formatMessage({ id: 'exam.ifExitPreExam' });

                         Modal.alert(intl.formatMessage({ id: 'label.tip' }), title,
                        [
                            {
                                text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {
                                  
                                }
                            },
                            {
                                text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
                                   
                                   setTimeout(()=>{
                                   set_from_my_custom_modal(true);
                                    if(fromCourse === undefined){
                                        window.history.back(-1);
                                        clearInterval(examTimer)
                                        // if (popCallBack) {
                                        //     popCallBack();
                                        // }
                                        // else {
                                        //     history.push(
                                        //         "/learn"
                                        //     )
                                        // }
                                    }else{//来源于课程需要调用回调函数
                                        setNeedPrompt(false);
                                        backfuc();
                                    }
                                   
                                    //
                                    //history.push(loc);
                                   },50);                                    
                                }
                            }
                        ]);

                    }
                    return from_my_custom_modal;
                  }
                 }
            />

            {fromCourse === undefined ?

                <div className="header">
                    <NavBar rightContent={<span className="submit" onClick={sumit}><FormattedMessage id="btn.sumbit" /></span>} mode="light" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { 
                        backfuc()
                        //history.location.callBack();
                 }}>
                      {isExercise==true ? <FormattedMessage id="exam.pre-examPractice" />:<FormattedMessage id="exam.examPage" /> }
                </NavBar>
                </div> : ""
            }
            {location  && examingData && examingData.data ?
            <div className="viewContent">
            <div className="progressBar">
                    <div style={{flex:1}}>
                        <QuestionProgress per={per}/>
                    </div>
                    <div className="perCount">{`${answereds?.length}/${totalNum}`}</div>
                    <div className="anwerCard" onClick={()=>{setShowAnswerCardDlgDlg(true)}}></div>
                    {fromCourse !== undefined ? 
                     <div class="am-navbar-sumbit" onClick={sumit}> <FormattedMessage id="btn.sumbit" /></div> : ""}
                     
            </div>
            <WhiteSpace size="xl"/>
            <div style={{height:"100%",position: "relative", top: "0px", left: "0px", overflow: "scroll"}} 
                className="itemUl" 
                id={`jroll_${location && location.config ? location.config.id : ""}`} 
                // scrollX={false}
                options={{ bounce: false }}>
                <div className="content">
                    {
                        questionData.map((_e, _index)=>{
                            _e.answerCallBack=updateAnswer;
                            _e.curQuestion=curQuestion;
                            return <WingBlank  key={`${_index}_WingBlank`} style={{display:  autoGroup || ( index ===_index &&  _e.questiontype !== 'questionGroup' ) ? "inherit" : "none"}} className="am-question-lg">
                                {_e.questiontype !== 'questionGroup' ?
                                 
                                    <div className="title">
                                        {autoGroup  ?  group ? "" : <div className="type" >{`[${qType[_e.questiontype]}]`}&nbsp;</div> 
                                        : ''}
                                        <div className="titleCount" >
                                            {
                                                _e.no?<span>{`${intl.formatMessage({ id: 'match.di' })} ${_e.no} ${intl.formatMessage({ id: 'unit.question' })}（${_e.score}${intl.formatMessage({ id: 'unit.score' })}）`}</span>:''

                                            }
                                            {
                                                console.log(11111,qType[_e.questiontype])
                                                //qType[_e.questiontype].slice(0,2)
                                            }
                                            {/* <span>{`第 ${_e.no} 题（${_e.score}分）`}</span> */}
                                            {autoGroup ? '' : group ? <span className="titleType">{qType[_e.questiontype]?qType[_e.questiontype].slice(0,2):''}</span> :''}
                                        </div>
                                    </div>

                                    : ""}
                                    <Question autoGroup={autoGroup} key={_e.id} data={_e} currentIndex={index} index={_index} submitData={submitData} changeCounter={changeCounter}/>
                                </WingBlank>
                        })
                }
                </div>
            </div>
            <div>
                <div className="footer">
                    {
                        autoGroup ?
                        <Button onClick={sumit} style={{width:"100%"}} className="questionMenu"><FormattedMessage id="btn.sumbit" /></Button>
                        // <div style={{width:"100%",display:"flex",justifyContent:'space-between'}}>
                        //     <Button className="questionMenu" disabled={isFirst} onClick={()=>pastPage()}>上一页</Button>
                        //     {
                        //         isLast?<Button onClick={sumit} className="questionMenu">提交</Button>:<Button className="questionMenu" onClick={()=>nextPage()}>下一页</Button>
                        //     }
                        // </div>
                        :<div style={{width:"100%",display:"flex",justifyContent:'space-between'}}>
                            {
                                canCheckBack != 'false'?<Button className="questionMenu" onClick={()=>past()}><FormattedMessage id="btn.prevQue" /></Button>:''
                            }
                            
                            {
                                isLast?<Button  onClick={sumit} className="questionMenu"><FormattedMessage id="btn.sumbit" /></Button>:<Button className="questionMenu" style={{flex:1}} onClick={()=>next()}><FormattedMessage id="btn.nextQue" /></Button>
                            }

                        </div>
                    }
                    
                </div>
                {/* 若时间大于0则开启定时器 */}
                
                <div className="timeShow">

                    <TimerTicker canSwitch={canSwitch} switchTime={switchTime} getCurSwitchTime={getCurSwitchTime} isExaming={isExaming} examinationTime={examingTime} submitFunc={submitFunc} ref={tempExaminationRef} getSnapState={getSnapState} showSnap={canSnap && snapTime !== 0 && !stopCamera} />
                    {
                        // canSnap && snapTime !== 0 && !stopCamera ? <ExamCamera examinationTime={examingTime} counter={snapTime} changeSnapTime={changeSnapTime} changeSnapFile={changeSnapFile} ref={tempSnapRef} /> : ''
                        canCheckOnline && checkOnlineTime != 0 && !stopCamera ? <ExamImgCode examinationTime={examingTime} counter={checkOnlineTime} changeCheckOnlineTime={changeCheckOnlineTime} /> : ''
                    }

                </div>
                     
            </div>
            <Modal
                className="showEmpModal"
                popup
                visible={showEmpDlg}
                onClose={()=>console.log("关闭窗口")}
                animationType="slide-up"
                afterClose={() => {}}
                >
               
                        <SelectEmployee showable={true} needChecked={true}  dialogCallback={(id,value) => {
                            submitNextDeal({id:id});
                        }
                        } dialogBack={()=>{}} dialogTitle={intl.formatMessage({ id: 'tip.plzSelectedReviewer' })} /> 
            </Modal>
            <Modal
                className="ModalLess"
                popup
                visible={showAnswerCardDlg}
                onClose={()=>{setShowAnswerCardDlgDlg(false);console.log("关闭窗口")}}
                animationType="slide-up"
                afterClose={() => { }}
                >
                <List className="popup-list">
                    <div className="titleBar"><FormattedMessage id="label.answerCard" /></div>
                    <ul style={{textAlign:"left"}}>
                        {pageData.map((_e, _index)=>{
                            if(_e.questiontype==="questionGroup"){
                                return "";
                            }
                            return <div key={_e.id} style={{display:"inline-block",margin:"0 10px",width: `${width}px` }}>
                                        <li className={`${answereds.includes(_e.id)?"downAnswer":""} question_index`} onClick={()=>onClickAnswerCard(_e,_index)}>{_e.no}</li>
                                        {
                                            index===_index?<li key={{_index}} className="currentQuestion"></li>:''
                                        }
                                        <WhiteSpace></WhiteSpace>
                                    </div>

                        })}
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
                <SignatureDetail  taskTitle={taskTitle} taskName={taskDesc} callBack={(url) => {
            
                   setNeedPrompt(false);

                    if(fromCourse === undefined || showSignMode === "forExamMode"){//考试
                        debugger
                        setShowSignDlg(false);

                        if(examsubData.callback){
                            examsubData.callback(url);
                        }
                    
                        return;
                    }



                    let params = {
                        signUrl: url,
                        answerid: taskSignDescDlg.answerid,
                    }

                    showLoading();
                    signCourseTask(params).then((data) => {
                        hideLoading();
                        if (data.status === 200 && data.data && data.data.result === "success") {
                            ToastFunc({ content: intl.formatMessage({ id: 'train.signSuc' })});
                            setShowSignDlg(false);
                            submitExaminationSuccess();

                        } else if (data.data && data.data.result === "Failed") {
                            ToastFunc({ content: data.data.param });
                            setShowSignDlg(false);
                            backfuc();
                        } else {
                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'train.signFail' }),
                                [
                                    {
                                        text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                                            setShowSignDlg(false);
                                            backfuc();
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
                                        backfuc();
                                    }
                                }
                            ]);
                    })
                }} failCallBack={() => {
                    backfuc()
                }} />

            </Modal>
            
            </div> : ""}
        </div>
    );
}
// 解决函数组件无用渲染的问题，类组件中可以继承pureComponent和重写shouldComponentUpdate生命周期方法
// React.memo会返回一个纯化(purified)的组件MemoFuncComponent，这个组件将会在JSX标记中渲染出来。
// 当组件的参数props和状态state发生改变时，React将会检查前一个状态和参数是否和下一个状态和参数是否相同，
// 如果相同，组件将不会被渲染，如果不同，组件将会被重新渲染。
export default memo(ExaminationDetail);