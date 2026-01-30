import "./index.less";
import { memo, useState,useEffect,useReducer } from "react";
import { WhiteSpace,Button,List,NavBar,Icon,Modal} from 'antd-mobile';
import {Stepper,Space,Image,ProgressBar,Mask,Popover} from "antd-mobile-v5"
import Question from "./../../../../components/Question"
import QuestionProgress from "./progress"
import Jroll from "./../../../../components/Jroll";
import React from "react";
import {formatTime, ToastFunc,isIos} from "./../../../../util"
import "./config.js"
import { qType ,sheetType} from "./config.js";
import {clearAnswersInExercise,getIds, postMockAnswer,updateMockExamUseTime,collectQuestionInExercise,
    submitReportInExercise,post,challengeTimeOut} from "../../../../util/request";
import { useRef } from "react";
import { Prompt } from "react-router-dom";
import {StarOutlined,StarFilled,ExclamationCircleOutline,CheckCircleOutline} from 'antd-mobile-icons';
import match_user from "../../../../images/train/match_user.png";
import MatchResult from "./../../../../components/MatchResult";
import { FormattedMessage,useIntl  } from 'react-intl';

const alert = Modal.alert;


//计时器
const TimerTicker=(props)=>{
    const {rid,examinationTime,successCallback,needUpdateTime=true,refresh}=props;
    const [examingTime,setExamingTime]=useState(examinationTime);

    const [usetime, setUsetime] = useState(0);//统计用时时间
    const progressRef=useRef();//返回同一个引用这样useTime修改时.current的值也会被修改
    const intl = useIntl();

    useEffect(() => {
        setUsetime(0);
    },[needUpdateTime]);
    // useMyInterval(() => {
    //     console.log("progressRef.current:",progressRef.current)
    //     setUsetime(usetime + 1);
    // }, 1000,rid)

    //考试限时大于0则开启定时器
    useEffect(() => {
        let timer = 0;
        if (examinationTime) {
            setExamingTime(examinationTime);
            timer = setInterval(() => {
                setUsetime(use=>{
                    return use+1;
                });
                setExamingTime(examingTime => {
                    if (examingTime === 1000 || examingTime < 0) {
                        
                        ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.timsupExmaSub' })});

                        successCallback();
                        
                        clearInterval(timer);
                    }
                    return examingTime - 1000
                });
            }, 1000)
        }
        return () => {
            console.log("用时",progressRef.current);
            // updateMockExamUseTime({id:rid,time:progressRef.current}).then
            // ((res)=>{
            //     if(refresh){
            //         refresh();
            //     }
            // });
            updateMockExamUseTime({id:rid,time:progressRef.current});

            // 组件销毁时，清除定时器
            clearInterval(timer);
        };
    }, [])

   
     
    useEffect(()=>{
        progressRef.current=usetime;
         
     })

    return (<div>{intl.formatMessage({ id: 'exam.remainTime' })}：{examingTime&&examingTime>0?formatTime(examingTime):intl.formatMessage({ id: 'exam.unlimitedTime' })} </div>);
}

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const QuestionAnswer = (props) => {
    const intl = useIntl();

    const {sourceSide,sourceAnswer,sourceQuestionInfo,title,mock=false,examinationTime,rid,stype,childrenType,matchCorrentCount,matchRoomInfo,matchWS,dispatch,
        totalScore=0,isSubmit=false,useTime=0,setting={},refresh,correctCount=0,footerHidden,enterStage,configId,finishedChallenge}=props;
    const [per,SetPer]=useState(0);
    const [isLast,setIsLast]=useState(false);
    const [index,setIndex]=useState(0);
    const [totalNum]=useState(sourceSide?.length?sourceSide?.length:0);
    //保存答案集合map用作进度判断
    const [answereds,SetAnswereds]=useState([]);
    //当前进行修改的题目
    const [curQuestion,SetCurQuestion]=useState({});
    const [examingTime,setExamingTime]=useState(examinationTime);
    const [sideSource,setSideSource]=useState(sourceSide);//记录答题的答题状态
    const [anwsSource,setAnwsSource]=useState({});//记录答案的显示状态
    const [statisticData,SetStatisticData]=useState({right:0,error:0,partRight:0,self:0,rightRate:0});
    const [lock, setLock] = useState(false);//防止反复提交的标志  
    const [pagination,setPagination]=useState({page: 1, pageSize: 10,total:0,id:rid});
    const [needPrompt,setNeedPrompt]=useState(true);
    const [showAnswerCardDlg,setShowAnswerCardDlgDlg]=useState(setting.showAnswerCard ? setting.showAnswerCard : false);//子组件的答题卡标识
    const [socreGet,setScoreGet]=useState(0);
    const [showSetting,setShowSetting]=useState(false);
    const [stopTime,setStopTime]=useState(false);//是否暂停用时时间
    const [needUpdateTime,setNeedUpdateTime]=useState(true);//时间组件退出时是否更新
    const [_correctCount,set_correctCount]=useState(correctCount);
    const [showSettingFocus,setShowSettingFocus]=useState(false);//输入框焦点输入
    const [countdown,setCountdown]=useState('');
    const [showMatchResult,setShowMatchResult]=useState({});
    const [curMatchQuestion,setCurMatchQuestion]=useState({});
    const [matchUser,setMatchUser]=useState([]);


    //利用hooks将updateAnswer函数传入子组件内部调用  
    //题目集合，分页查询
    const [dataSource,updateAnswer]=useReducer((state,action)=>{

        //旧属性赋值
        let newState = [...state];
        
        if (action.length > 0) {//传递过来的是数组
            newState = [...newState,...action];
            return newState;
        }
        
        for(let i=0;i<newState.length;i++){
            
            if(newState[i].id===action.id){
                //子组件传递的值
                if(action.isSetCollected){

                    newState[i]={...newState[i],isCollected:!newState.isCollected}
                    return newState;
                  
                }else{
                  //  debugger;

                    // if(action.questiontype === "fillquestionexam"){
                    //     let newItems= [];
                    //     if(newState[i].items){
                    //         newItems = newState[i].items;
                    //     }

                    //     if(action.items){

                    //         let find=false;

                    //         for(let j=0;j<newItems.length;j++){
                    //             for(let k=0;k<action.items.length;k++){

                    //                 if(newItems[j].id === action.items[k].id){
                    //                     newItems[j]= action.items[k];
                    //                     find=true;
                    //                     break;
                    //                 }
                    //             }
                    //         }

                    //         if(!find){

                    //             for(let k=0;k<action.items.length;k++){
                    //                 newItems.push(action.items[k]);
                    //             }

                    //         }

                    //     }

                    //     action.items=newItems;

                       
                    // }


                    newState[i]={...action,needCommit:true};
                    
                    SetAnswereds(answereds=>{
                        const res=answereds.findIndex(v => {
                            return v === action.id;
                        });
                        if(res<0){
                            answereds.push(action.id);
                        };
                        return answereds
                    });
                }
                
            }
        }
        //进度设置 计算进度
        SetPer(100*answereds.length/totalNum);
        return newState;
    },[]);

     //等效于 didMount 和 didUpdate 里写入 存放最新值防止闭包
    const tempDataSourceRef=useRef();
    const tempRidRef=useRef();
    const tempStypeRef=useRef();
    const tempChidrenTypeRef=useRef();
    const tempIndexRef=useRef();


    useEffect(() => {
        tempDataSourceRef.current=dataSource;
        tempRidRef.current=rid;
        tempStypeRef.current=stype;
        tempChidrenTypeRef.current=childrenType;
        tempIndexRef.current=index;

     });

    //提交函数
    const submitFunc=()=>{
        
        // **重新封装集合提交答案
        //!未作答题目不进行提交
        let subDate=Object.assign({},{
            data: tempDataSourceRef.current.filter((e)=>{ return e.needCommit; }),
            id: tempRidRef.current,
            type:tempStypeRef.current,
            childrenType:tempChidrenTypeRef.current,
            index:tempIndexRef.current,
        });
        //JSON对象转换为字符串后端解析
        subDate.data=JSON.stringify(subDate.data);
            
        //根据stype类型判断提交方法
        submitReportInExercise(subDate).then((res)=>{
                if(res.data.code === 200 && res.data.data === 'success' ){
                    ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.commitSuc' })});

                    setStopTime(true);//暂定用时，自动更新时间
                    // setTimeout(refresh({showAnswerCard:true}),10000);
                    //!打开答题卡 答题模式变为1
                    setTimeout(()=>{
                        setStopTime(true);//暂定用时，自动更新时间
                        refresh({showAnswerCard:true});
                    },200);
                 }           
            }).catch((error)=>{
 
                Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.examSubFaild' }),
                [
                    {
                        text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                                                    

                        }
                    }
                ]);

            });
    }

    //提交按钮
    const sumit=()=>{
        alert(intl.formatMessage({ id: 'train.subQuestion' }), intl.formatMessage({ id: 'train.ifConfirmSub' }), [
            { text:  intl.formatMessage({ id: 'btn.cancle' }), onPress: () => console.log('cancel') },
            { text:  intl.formatMessage({ id: 'btn.ok' }), onPress: () => 
                {
                    submitFunc();
                }   
            },
          ])
    }
   
    //点击答题卡
    const onClickAnswerCard=(_e)=>{
        //切换当前索引
        //!题目切换
        fetchDataSource(sideSource,_e.id);
        //?是否需要关闭答题卡
        //setShowAnswerCardDlgDlg(false);
    }
    const past=()=>{
        if(totalNum>0){
            if(index>0){
                fetchDataSource(sideSource,sideSource[index-1].id);
            }
        } 
    }
    const next=()=>{
        if(totalNum>0){
            if(index+1 <= totalNum-1){
                fetchDataSource(sideSource,sideSource[index+1].id);
            }else{
                ToastFunc({type:"info",content: intl.formatMessage({ id: 'train.noLeftQ' })});

            }
        }  
    }

    //提交答案
    const postAnswer=(qid)=>{
        
        let ini=dataSource.findIndex(v => {
            return v.id === qid;
        });
        let param={
            type:stype,
            childrenType:childrenType,
            id:rid,
            qid:qid,
            index:index,
            configId:configId,
            data: ini >= 0 ? JSON.stringify(getIndex(dataSource,curQuestion.id).data) : {},
        };
        postMockAnswer(param).then((res)=>{
            
            if(res.data.code === 200 && res.data.status !== undefined){
                
                updateAnswer(res.data.anwsData);
                const {isRight,isPartRight,questiontype}=res.data.anwsData;
                let status= questiontype === "essayquestionexam" ?  4 :
                                                isRight ? (isPartRight ? 3 : 1 ): 2;//根据isRight和isPartRight判断正确状态，1：正确；2：错误；3:部分正确;4:自行判断
                setAnwsSource({...anwsSource,[qid]: {hasAnswer:res.data.anwsData.hasAnswer ? "1" : "0",status:status}});
                if(stype === 'forChallengeExam' && res.data.pass){
                    showConfirm(res.data.pass)
                    return
                }
                //todo 是否设置自动切换下一题
                if(stype === 'forChallengeExam' || stype === 'forMatchExam'){
                    if(index+1 <= totalNum-1){
                        next()
                    }else if(stype === 'forChallengeExam'){
                        showConfirm(res.data.pass)
                        if(res.data.anwsData.isRight) {
                            status = 1
                        }
                    }
                    
                } 
                switch(status){
                    case 4: {//自行判断
                        SetStatisticData({...statisticData,self:statisticData.self+1});
                        break;
                    }
                    case 1: {//正确
                        SetStatisticData({...statisticData,right:statisticData.right+1});
                        break;
                    }
                    case 2: {//错误
                        SetStatisticData({...statisticData,error:statisticData.error+1});
                        break;
                    }
                    case 3: {//部分正确
                        SetStatisticData({...statisticData,partRight:statisticData.partRight+1});
                        break;
                    }
                    default:{
                    }

                }
            }
            
        })
    }

    //分页查询查询
    const fetchIds=(source,start)=>{
        const ids=[];
        for (let i = start; i < start+pagination.pageSize; i++) {
            if(source[i]){
                ids.push(source[i].id);
            }else{
                break;
            }
        }
        return ids;
    }
    const fetchDataSource=(source,currentQuestion)=>{
    
        const dIndex=dataSource.findIndex(v => {
            return v.id === currentQuestion;
        });
        if(dIndex>-1){
            SetCurQuestion(dataSource[dIndex]);

        }else{
            if(lock){
                return;
            }
            const findex=source.findIndex(v => {
                return v.id === currentQuestion;
            });

            if(findex === -1){
                return ;
            }

            const start=findex-findex%10;
            const ids=fetchIds(source,start);
            setLock(true);
            getIds({ids:JSON.stringify(ids),id:rid}).then(res=>{
                //新查询题目添加到source中
                // res.data.data.forEach(e => {
                //     dataSource.push(e); 
                // });
                
                updateAnswer(res.data.data);
                SetCurQuestion(getIndex([...dataSource,...res.data.data],currentQuestion).data);

                setLock(false);
            });
        }
    }
    const getIndex=(source,qid)=>{
        const _index=source.findIndex((e)=>{
            return e.id===qid;
        })
        return {data:source[_index],index:_index};
    }
    //统计答题状态
    const calcuStatisticData=(_answers)=>{
        let right=0;
        let error=0;
        let self=0;
        let partRight=0;
        _answers.forEach(e => {
            if(e.status===1){
                right++
            }else if(e.status===2){
                error++
            }else if(e.status===3){
                partRight++
            }else if(e.status===4){
                self++
            }
        });
        const _statistic={right:right,error:error,partRight:partRight,self:self};
        SetStatisticData(_statistic);
    }


    //初始化答题卡和题目的答题情况
    let g_timer = null

    useEffect(() => {

        if(stype ==='forMatchExam' || (stype === 'forChallengeExam' && enterStage?.limitTime >0 && !enterStage?.pass)){
            // !调试完成改成 5
            let count = stype ==='forMatchExam' ? 5 : enterStage?.limitTime
            setCountdown(Number(count)*60*1000);
            g_timer = setInterval(() => {
                setCountdown(examingTime => {
                    if (examingTime === 1000 ) {
                        if(stype === 'forChallengeExam'){
                            let num = Number(enterStage.correctNumber) - Number(statisticData.right)
                            let state = num <= 0 ? true :false
                            clearInterval(g_timer);
                            g_timer = null
                            showConfirm(state,'timer',)
                            postAnswer(curQuestion.id)
                        }else{
                            matchTimeOver() // 多人PK
                        }
                        clearInterval(g_timer);
                    }
                    return examingTime - 1000
                });
            }, 1000)
            
        }



        const ids=fetchIds(sideSource,0);
        getIds({ids:JSON.stringify(ids),id:rid}).then(res=>{
            if (res.data.code === 200) {
                const _dataSource = res.data.data;
                dataSource.push(..._dataSource);
                SetCurQuestion(_dataSource[0]);
            }

        })
        
        if (sourceAnswer.last_id) {//未提交时，提示是否跳转到上一次的答题记录

            //进度设置 计算进度
            SetPer(100 * sourceAnswer.data.length / totalNum);
            let ansJson = {};
            for (let i = 0; i < sourceAnswer.data.length; i++) {
                const {id} =  sourceAnswer.data[i];

                //根据isRight和isPartRight判断正确状态，1：正确；2：错误；3:部分正确 4:自行判断
                ansJson = { ...ansJson, [id]: {hasAnswer:"1",status:sourceAnswer.data[i].status,data:sourceAnswer.data[i]}};
                answereds.push(id);
            }
            setAnwsSource(ansJson);
            setScoreGet(sourceAnswer.score);
            calcuStatisticData(sourceAnswer.data);

            if(stype !== "forRandomExam"  && !isSubmit && stype !== 'forDailyExam'&& stype !== 'forChallengeExam' && stype !=='forMatchExam'){ //随机练习不回到上一次的练习记录
                Modal.alert('',intl.formatMessage({ id: 'tip.turnToLastRecord' }), [
                    { text:  intl.formatMessage({ id: 'btn.cancle' }), onPress: () => console.log('cancel') },
                    { text:  intl.formatMessage({ id: 'btn.ok' }), onPress: () => 
                        {
                            fetchDataSource(sideSource,sourceAnswer.last_id);
                        }   
                    },
                  ])
            }
            
        }
        //!提示跳转到上一次题目


        fetch({...pagination});

        return () => {
            //refresh();
            clearInterval(g_timer);
        };
        
        
    }, [])

  

    useEffect(() => {
        const {error,partRight,right,self} = statisticData
        const hasNum = error+partRight+right+self
        const total = sideSource.length
        // if(stype === 'forChallengeExam' && hasNum ==total && total!== 0){
        //     Modal.confirm({
        //         content: intl.formatMessage({ id: 'train.passFaild' }),
        //         okText:  intl.formatMessage({ id: 'btn.ok' }),
        //         cancelText:  intl.formatMessage({ id: 'btn.cancle' }),
        //         onOk() {
        //             props.history.push({pathname:`/student/practice/${rid}`});
        //         },
        //         onCancel() {
                    
        //         },
        //     })
        // }
    }, [statisticData]);

    const showConfirm = async(state,type) => {
        if(type =='timer' && g_timer){
            g_timer = null
            return
        }
        let txt = state ?  intl.formatMessage({ id: 'train.sucess' }) :  intl.formatMessage({ id: 'train.fail' })
        if(type =='timer'){
            challengeTimeOut({ id:rid, configId:configId }).then(res=>{
                console.log('res',res);
            })
        }
        alert(`${txt},  ${intl.formatMessage({ id: 'train.ansEnd' })}`, `${type == 'timer' ? intl.formatMessage({ id: 'train.chaTimesUp' }) :''} ${intl.formatMessage({ id: 'train.ifExit' })}`, [
            { text:  intl.formatMessage({ id: 'btn.cancle' }), onPress: () => console.log('cancel') },
            { text:  intl.formatMessage({ id: 'btn.ok' }), onPress: () => 
                {
                    finishedChallenge('challengeExam')
                }   
            },
          ])
        // const result = await Modal.confirm({
        //     header: (
        //         txt ==  intl.formatMessage({ id: 'train.sucess' })? <CheckCircleOutline /> :<ExclamationCircleOutline />
        //       ),
        //     title: `${txt},  ${intl.formatMessage({ id: 'train.ansEnd' })}`,
        //     content: `${type == 'timer' ? intl.formatMessage({ id: 'train.chaTimesUp' }) :''} ${intl.formatMessage({ id: 'train.ifExit' })}`,
        //     closeOnAction: true,
        //   })
        //   if (result) {
        //     finishedChallenge('challengeExam')
        //   } else {
        //     console.log('Cancel');
        //   }
      };

    //副作用修改当前题目索引
    useEffect(() => {
        if(curQuestion && JSON.stringify(curQuestion) !== "{}"){
            setIndex(getIndex(sourceSide,curQuestion.id).index);
        }
    }, [curQuestion])  

    const collectQuestion=()=>{


        if(lock){
            return;
        }
        setLock(true);

        let qid=curQuestion.id;

        collectQuestionInExercise({ id: rid, qid: qid }).then((res) => {
            if (res.data.code === 200 ) {
            
                if (stype === 'forCollectExam' && curQuestion.isCollected) {//收藏题库中的取消收藏，则删除data中的题目数据
                    refresh({});
                }else{
                    updateAnswer({id:curQuestion.id,isSetCollected:true,isCollected:!curQuestion.isCollected})
                    SetCurQuestion({...curQuestion,isCollected:!curQuestion.isCollected});
                }


            }else{
               ToastFunc({content: intl.formatMessage({ id: 'train.fail' })});
            }
            setLock(false);

        })
    }
    const getAnswerStaus=(qid)=>{
        if(anwsSource[qid]){
            return anwsSource[qid];
        }
        return {status:-2,hasAnswer:0}
    }
    //清空做题记录
    const clearAnswer = () => {intl.formatMessage({ id: 'train.ansEnd' })
        Modal.alert(intl.formatMessage({ id: 'train.clearTip' }), intl.formatMessage({ id: 'train.confirmClearRecord' }),
            [
                { text:  intl.formatMessage({ id: 'btn.cancle' }), onPress: () => { } },
                {
                  text:  intl.formatMessage({ id: 'btn.ok' }), onPress: () => {

                        clearAnswersInExercise({type:stype,childrenType:childrenType,id:rid}).then((res)=>{
                              
                            if(res.data.code === 200 ){
                               setTimeout(()=>{
                                setNeedUpdateTime(false)
                                refresh({}); //!清空记录
                               },500);
                               
                               
                            }
                        })                 
                   }
                }])
    }

    const [width, setWidth] = useState(document.documentElement.clientWidth);
    useEffect(() => {
         const cwidth = (document.documentElement.clientWidth - 20 )/6 -20;
        setWidth(cwidth)
    }, [setWidth])
    const settingChanged=(count)=>{
        post('/practice/settingPractice',{id:rid,correctCount:count,type:stype,childrenType:childrenType}).then((v)=>{
            ToastFunc({content:intl.formatMessage({ id: 'train.setSuc' })});
            set_correctCount(count);
        })
    }
    //todo 根据返回数据渲染组件


    useEffect(() => {
        let list = matchRoomInfo?.userDataArray?.sort((a, b) => b.correntNum - a.correntNum);  
        setMatchUser(list)
    }, [matchRoomInfo?.userDataArray]);

    const getPercent =(num)=>{
        return (num/matchCorrentCount)*100
    }

    useEffect(() => {
        if(matchWS == null){
            return
        }
        matchWS.onmessage = (e) => {
            let res = JSON.parse(e.data);
            let req = JSON.parse(res.param)
            switch (res.type) {
                case "submit_pass":
                    console.log('result',req,req.param);
                    let obj={
                        show:true,
                        result:req.param.pass
                    }
                    setShowMatchResult(obj)
                    break;
                case "time_out":
                    let ispass = req.roomInfo.userDataArray.find(el=>{return el.userID == localStorage.getItem('UserId')}).isWinner
                    let obj2={
                        show:true,
                        result:ispass
                    }
                    setShowMatchResult(obj2)
                    break;
                case "submit_no_pass":
                    getMatchAnswer(req.param)
                    break;
                case "update_room_info":
                    dispatch({
                        type:'matchRoomInfo',
                        data:req.roomInfo
                    })
                    let haspass = req.roomInfo.userDataArray.findIndex(el=>{return el.isWinner})
                    let ispass2 = req.roomInfo.userDataArray.find(el=>{return el.userID == localStorage.getItem('UserId')}).isWinner

                    if(haspass >= 0){
                        let obj3={
                            show:true,
                            result:ispass2
                        }
                        setShowMatchResult(obj3)
                    }
                    
                    break
                default:
                    break;
            }
          };
    }, [matchWS,sideSource,curMatchQuestion]);

    const getMatchAnswer = (res)=>{
        //!答案赋值
        let index=sideSource.findIndex(v => {
            return v.id === curMatchQuestion.id;
        });
        let status=0;
        if(index>=0){
            //设置错误状态
            //todo 根据正确情况设置状态，less样式中进行条件渲染
            const {isRight,isPartRight,questiontype}=res.anwsData;
            status= questiontype === "essayquestionexam" ?  4 :
                                            isRight ? isPartRight ? 3 : 1 : 2;//根据isRight和isPartRight判断正确状态，0：正确；1：错误；2:部分正确
            res.anwsData.status=status;
            sideSource[index].status=status;
        }
        //!对象内部赋值
        getIndex(dataSource,curMatchQuestion.id).data=curMatchQuestion;
        let _answers=[...dataSource];
        const i=_answers.findIndex(v => {
            return v.id === curMatchQuestion.id;
        });
        debugger
        if(i<0){
            _answers.push(res.anwsData);
        }else{  
            _answers[i]=res.anwsData;
        };
        // setIfLoading(false)
        // updateAnswer(_answers);
        calcuStatisticData(_answers);
        next()
        // handleChangeQuestion(true);
        
    }

    const matchSubmit= (qid)=>{
        
        let param=dataSource.find(e=>{
            return e.id===curQuestion.id
        })
        if(!param){
            param={...curQuestion};
        }
        // setIfLoading(true)
        // setHasAnswer(1);
        debugger
        setCurMatchQuestion(param)
        let sendRequest ={
            type:"submit_question",
            roomid:matchRoomInfo.roomid,
            qid:param.id,
            id:rid,
            data:JSON.stringify(param)
        }
        matchWS.send(JSON.stringify(sendRequest));
    }

    const matchTimeOver= ()=>{
        let sendRequest ={
            type:"time_out",
            roomid:matchRoomInfo.roomid
        }
        matchWS.send(JSON.stringify(sendRequest));
    }

    const setModalStates=()=>{
        props.history.goBack()
    }

    const backToPre = () => {
        if(stype==="forChallengeExam") {
            finishedChallenge('challengeExam')
        }else {
            props.history.goBack()
        }
    }

    return (
        <div className="ExamPage BaseExamPage" key={`${rid}_${stype}_ExamPage}`}>
                <div className="myclassHeader">
                    <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} 
                        onLeftClick={backToPre}
                        rightContent={<span className='rightSet' onClick={() => {setShowSetting(true);}}><FormattedMessage id="practice.setting" /></span>}
                    >
                        {title}
                    </NavBar>
                </div>
                <div className="viewContent" key={`${rid}_${stype}_viewContent}`}>
                    {
                        (stype !="forDailyExam" && stype !="forChallengeExam" && stype !="forMatchExam")?
                        <div style={{ display: "flex",alignItems:'center',paddingRight:'10px' }}>
                            <div style={{ flex:1 }}>
                                <QuestionProgress per={per} />
                            </div>
                            <div className="anwerCard" onClick={() => { setShowAnswerCardDlgDlg(true) }}></div>
                            {!isSubmit && mock ? 
                            <div className="btn-sumbit" onClick={() => { sumit() }} ><FormattedMessage id="btn.sumbit" /></div> 
                             :""}
                        </div>
                        :''
                    }
                    {
                        stype =="forChallengeExam"?<div className="challenge-title">
                            <div>{enterStage?.name}</div>
                            {
                                console.error('statisticData',statisticData)
                            }
                            {
                                !enterStage?.pass ? <div className="challengeExamCom_userInfo_num">{statisticData.right}/{sideSource.length}</div>:''
                            }
                            
                            </div>:''
                    }

                    {
                        stype =="forMatchExam"?<div className="match-title">
                            <div className="match_userInfo_num">{statisticData.right}/{sideSource.length}</div>
                            </div>:''
                    }

                    {/* 成功闯关要求 */}
                    {
                        stype =="forChallengeExam"?
                        enterStage?.pass ? <div className="challenge-info"><FormattedMessage id="train.chaSucNomoreRecord" /></div>:
                        <div className="challenge-info">
                            <div>{`您需要在${enterStage?.limitTime}分钟内答对${enterStage?.correctNumber}道题！`}</div>
                            <div>{
                                enterStage?.challengeTime ==0 ?
                                intl.formatMessage({ id: 'train.foeverChance' }):
                                `该关卡您共有${enterStage?.challengeTime}次闯关机会！`
                            }</div>
                            </div>:''
                    }

                    {/* PK情况 */}
                    {
                        stype =="forMatchExam"?
                        <div className="challenge-info">
                             <div className="forMatchExam_remark">率先答对{matchCorrentCount}题者获胜</div>
                            <div className="forMatchExam_userbox">
                                {
                                    matchUser?.map((el,index)=>{
                                        return<div className="forMatchExam_userList_row" key={el.userID}>
                                        <div className="forMatchExam_userList_userName">
                                            <Image className="forMatchExam_userList_avatar" src={el.photo ? `/mainFrame/CommonResource/downTrainHeadFile?imgUrl=${el.photo}` : match_user} preview={false} />
                                            {/* <div className={`forMatchExam_userList_userNametxt ${el.number==100 ? 'success' : 'failure'}`}>
                                                {
                                                    localStorage.getItem('UserId') == el.userID ? el.userName+'（自己）' :el.userName
                                                }
                                            </div> */}
                                        </div>
                                        <ProgressBar className="forMatchExam_userList_bar" 
                                            percent={getPercent(el.correntNum)} 
                                            showInfo={false} 
                                            text={
                                                <div className={`forMatchExam_userList_number ${getPercent(el.correntNum)==100 ? 'success' : 'failure'}`} >{getPercent(el.correntNum)} %</div>
                                            }
                                            style={{
                                                '--fill-color': getPercent(el.correntNum) == 100 ? '#ff861d':'#bedeff',
                                                '--track-width': '0.5rem',
                                              }}
                                            // strokeColor={getPercent(el.correntNum) == 100 ? '#ff861d':'#bedeff'}
                                        />
                                        <div  className={`forMatchExam_userList_userNametxt ${el.number==100 ? 'success' : 'failure'}`}>
                                                {
                                                    localStorage.getItem('UserId') == el.userID ? el.userName+`（${intl.formatMessage({ id: 'match.self' })}）` :el.userName
                                                }
                                            </div>
                                        
                                    </div>
                                    })
                            }
                            </div>
                            </div>:''
                    }
                    
                    {
                        (!enterStage?.pass || stype ==='forMatchExam')&&stype != "forMockExam"? <div className="challengeExamCom_countdown"> 
                        {
                                (enterStage?.limitTime > 0 || stype ==='forMatchExam') ? `${intl.formatMessage({ id: 'train.remainTime' })}：${formatTime(countdown)} ` : intl.formatMessage({ id: 'exam.unlimitedTime' })
                        }
                                
                        </div>:''
                    }

                        <div style={{height:"100%",position: "relative", top: "0px", left: "0px", overflow: "scroll"}}
                            className="itemUl"
                            id={`jroll_${rid}_${stype}`}
                            options={{
                                bounce: false
                            }}>
                            <div className="content">
                                    {
                                        curQuestion && curQuestion.id? 
                                        <div className="title">
                                            <div className="type">[{qType[curQuestion.questiontype]}] </div>
                                            {/* <div className="type">{`[${qType[curQuestion.questiontype]}]`} </div> */}
                                            <div>{getIndex(sourceSide,curQuestion.id).index + 1}/{sourceSide.length}</div>
                                            {stype === "forMockExam" ? <div>&nbsp;&nbsp;{`(${curQuestion.score}${intl.formatMessage({ id: 'unit.score' })})`}</div> : ""}
                                        </div>:''
                                    }
                                   
                                    {
                                        dataSource.map((e,i)=>{
                                            e.answerCallBack=updateAnswer;
                                            if(curQuestion && e.id===curQuestion.id){
                                                e={...e,...(anwsSource[e.id]?anwsSource[e.id].data:{})};
                                            }
                                            
                                            return <div hidden={ e.id!==curQuestion.id}>
                                                <Question  key={e.id} data={e}  mode={getAnswerStaus(e.id).hasAnswer==='1'||isSubmit? 1: 0} showComment={false} needShowCondition={false}/>
                                                <div className="oper-btn-box">
                                                {
                                                    stype ==='forMatchExam' ? <Button className="questionMenu postAnswer" type="primary" onClick={()=>{
                                                        matchSubmit(e.id)
                                                    }}> <FormattedMessage id="btn.nextQue" /></Button> 

                                                    :<Button className="questionMenu postAnswer"  style={{margin:"0 auto",border:"0pt",display: `${ getAnswerStaus(e.id).hasAnswer=== '1'||isSubmit ? "none" : "block" }`}} onClick={()=>{postAnswer(e.id)}}><FormattedMessage id="btn.submitAnswer" /></Button>    
                                                }
                                                    {
                                                        stype =="forDailyExam"?
                                                        <Button className="questionMenu postAnswer"  style={{margin:"0 auto",border:"0pt"}} onClick={collectQuestion}>{curQuestion && curQuestion.isCollected?<FormattedMessage id="btn.cancleCollect" />:<FormattedMessage id="btn.collect" />}</Button>
                                                        :''
                                                    }    
                                                </div>                  
                                                           
                                            </div>
                                        })
                                    }
                                    
                            </div>
                        </div>
                        <div>
                            {
                                footerHidden?"":
                                <div className="footer" style={{border:"0"}} >                
                                    <div style={{ width: "100%", display: "flex",justifyContent:'space-between' }}>
                                        <Button className="questionMenu" onClick={() => past()}> <FormattedMessage id="btn.prevQue" /></Button>
                                        {
                                            <Button className="questionMenu" onClick={() => next()}> <FormattedMessage id="btn.nextQue" /></Button>
                                        }
                                    </div>
                                </div>
                            }
                            

                            {stype === "forMockExam" ? <div className="timeShow">
                                {(!isSubmit && mock && !stopTime) ? (examingTime && examingTime > 0) ?
                                    <TimerTicker {...props} needUpdateTime={needUpdateTime} successCallback={()=>submitFunc()} refresh={()=>{refresh({showAnswerCard:true})}}/>
                                    : `${intl.formatMessage({ id: 'exam.remainTime' })}：${intl.formatMessage({ id: 'exam.unlimitedTime' })}`
                                :""}
                            </div>:""}

                            {
                                stype !="forDailyExam"?
                                <div className="foot foot-glg" onClick={() => { setShowAnswerCardDlgDlg(true) }}>
                                    <div className="glg-left">
                                        <div className="glg-flg">
                                            
                                            <div className="glg-ico flg-correct"></div><div className="num">{statisticData.right}</div>
                                            <div className="glg-ico flg-wrong"></div><div className="num">{statisticData.error}</div>
                                            <div className="glg-ico flg-half"></div><div className="num">{statisticData.partRight}</div>
                                            <div className="glg-ico flg-self"></div><div className="num">{statisticData.self}</div>
                                        </div>
                                    </div>
                                    
                                    <div className="glg-center" onClick={(e) => { e.stopPropagation(); collectQuestion()}}>
                                        {
                                            curQuestion && curQuestion.isCollected?
                                                <span className="collect-start">★</span> :
                                                <span className="dis-collect-start">☆</span>
                                        }
                                    </div>

                                    <div className="glg-sheet">

                                        <div className="sheet-seq">{index+1}/{totalNum}</div>
                                        <div className="sheet-ico"></div>

                                    </div>
                                </div>:''
                            }
                            
                        </div>
                        {
                            isIos()? <div style={{height:'55px',backgroundColor:'#fff'}}></div>:null
                        }
                        <Modal
                            className="ModalLess"
                            popup
                            visible={showAnswerCardDlg}
                            closable={true}
                            onClose={() => { setShowAnswerCardDlgDlg(false); console.log("关闭窗口") }}
                            animationType="slide-up"
                            afterClose={() => { }}
                        >
                            <List renderHeader={() => <div><FormattedMessage id="label.answerCard" /></div>} className="popup-list">

                                <ul className="header-tos">
                                    <div className="header-content">

                                        {isSubmit ?  <div className="title"> <FormattedMessage id="label.totalScore" />：{totalScore+intl.formatMessage({ id: 'unit.score' })}，<FormattedMessage id="label.owerScore" />：{socreGet+intl.formatMessage({ id: 'unit.score' })}, <FormattedMessage id="label.timeused" />: { useTime !== null ? formatTime(useTime*1000) : ""}</div> : ""}
                                        <div className="title-fse">
                                            <div className="fse-left">
                                                <div className="center-content">
                                                    <div className="correct-rate">{(statisticData.right * 100 / sideSource.length).toFixed(2)}%</div>
                                                    <div className="correct-rate-title"><FormattedMessage id="practice.rightRate" /></div>
                                                </div>
                                                
                                            </div>

                                            <div className="fse-right">
                                                <div className="fse-glg"> <div className="glg-ico flg-correct"></div><div className="num">
                                                <Popover content={intl.formatMessage({ id: 'practice.answerRight' })} placement="top-start" trigger="click">
                                                    <div className="glg-header"><FormattedMessage id="practice.answerRight" /></div>
                                                    </Popover>
                                                    <div className="glg-content">{statisticData.right} <FormattedMessage id="unit.question" /></div>
                                                </div>
                                                </div>
                                                <div className="fse-glg"> <div className="glg-ico flg-wrong"></div>
                                                    <div className="num">
                                                    <Popover content={intl.formatMessage({ id: 'practice.answerWrong' })} placement="top-start" trigger="click">
                                                        <div className="glg-header"><FormattedMessage id="practice.answerWrong" /></div>
                                                        </Popover>
                                                    <div className="glg-content">{statisticData.error} <FormattedMessage id="unit.question" /></div></div>
                                                </div>
                                                <div className="fse-glg"> <div className="glg-ico flg-half"></div><div className="num">
                                                    <Popover content={intl.formatMessage({ id: 'practice.paerRight' })} placement="top-start" trigger="click">
                                                    <div className="glg-header"><FormattedMessage id="practice.paerRight" /></div>
                                                    </Popover>
                                                    <div className="glg-content">{statisticData.partRight} <FormattedMessage id="unit.question" /></div>
                                                            </div>
                                                </div>
                                                <div className="fse-glg"> <div className="glg-ico flg-self"></div><div className="num">
                                                    <Popover content={intl.formatMessage({ id: 'practice.judgebySelf' })} placement="top-start" trigger="click">
                                                    <div className="glg-header"><FormattedMessage id="practice.judgebySelf" /></div>
                                                    </Popover>
                                                    <div className="glg-content">{statisticData.self} <FormattedMessage id="unit.question" /></div>
                                                            </div>
                                                </div>
                                                <div className="fse-glg"><div className="glg-ico flg-no"></div>
                                                    <div className="num">
                                                    <Popover content={intl.formatMessage({ id: 'practice.unanswered' })} placement="top-start" trigger="click">
                                                        <div className="glg-header"><FormattedMessage id="practice.unanswered" /></div>
                                                        </Popover>
                                                        <div className="glg-content">{totalNum - statisticData.right - statisticData.error - statisticData.partRight - statisticData.self} <FormattedMessage id="unit.question" /></div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </ul>
                                <ul>
                                    {
                                        sourceQuestionInfo.map((e, i) => {
                                            return <List key={e} className="card-sheet">
                                                    <List className="sheet-title">{qType[e]}</List>
                                                    <ul>
                                                    {
                                                        sourceSide.map((_e, _index) => {
                                                            if (_e.type !== e) {
                                                                return "";
                                                            }
                                                            return <div style={{ display: "inline-block", margin: "0 10px"}} key={`${_e.id}_${stype}_ModalLess`}>
                                                            {/* return <div style={{ display: "inline-block", margin: "0 10px",width:`${width}px` }} key={`${_e.id}_${stype}_ModalLess`}> */}
                                                                <li className={`${answereds.includes(_e.id) ? `answ-${getAnswerStaus(_e.id).status}` : ""} question_index`} onClick={() => onClickAnswerCard(_e)}>{getIndex(sideSource,_e.id).index+1}</li>
                                                                {
                                                                    index === _index ? <li key={{ _index }} className="currentQuestion"></li> : ''
                                                                }
                                                                <WhiteSpace></WhiteSpace>
                                                            </div>
                                                        })
                                                    }
                                                    </ul>
                                            </List>
                                        })
                                    }
                                </ul>
                            </List>
                        </Modal>
                        <Modal
                            className="ModalLess_Setting"
                            popup
                            visible={showSetting}
                            closable={false}
                            onClose={() => { setShowSetting(false);setShowSettingFocus(false)}}
                            animationType="slide-up"
                            afterClose={() => { }}
                        >
                            <div className= {`${ showSettingFocus ? "baseManagePageFocus" : "baseManagePage" }`} >
                                <List className="down">
                                    {
                                        <List.Item extra={<Icon type='right' color='#323232' />} onClick={() => { clearAnswer()}} >
                                            {mock?<FormattedMessage id="train.reStart" />:<FormattedMessage id="train.clearRecord" />}
                                        </List.Item>
                                    }
                                    {
                                       stype ==="forWrongExam" ? <List.Item extra={<Stepper digits={0} style={{float:"right",width:"fit-content"}} min={1} defaultValue={_correctCount} onChange={settingChanged}
                                       
                                       onFocus={()=>{setShowSettingFocus(true)}}
                                       onBlur={()=>{}}

                                       ></Stepper>}>
                                            <Space>
                                                <span><FormattedMessage id="train.ansTimes" /></span>
                                            </Space>
                                        </List.Item>
                                        :""
                                    }
                                </List>

                            </div>
                        </Modal>
                </div>
                {
                            showMatchResult.show?
                    <Mask visible={showMatchResult.show} opacity={0.2} getContainer={()=>{return document.getElementById('#myTaskPage')}}>
                       
                            <MatchResult setModalStates={setModalStates} matchCorrentCount={matchCorrentCount} result={showMatchResult.result} userDataArray={matchRoomInfo?.userDataArray} id={rid} history={props.history}/>
                    </Mask>:''
                }

                    {/* <MatchResult setModalStates={setModalStates} result={showMatchResult.result} id={id} history={history}/>:'' */}


            <Prompt
                when={needPrompt}
                message={() => {

                    if (showSetting) {//对话框在显示，则先关闭对话框
                        setTimeout(() => {
                            setShowSetting(false);
                        }, 50);
                        return false;
                    } else  if (showAnswerCardDlg) {//对话框在显示，则先关闭对话框
                        setTimeout(() => {
                            setShowAnswerCardDlgDlg(false);
                        }, 50);
                        return false;
                    } else {
                        return true;
                    }
                }}
            />
        </div>
    );
}
export default memo(QuestionAnswer);