import { useState, useEffect } from "react";
import { Grid, Card, Button, DotLoading, Space, Radio, Switch, List, Modal, Toast, ProgressBar  } from 'antd-mobile-v5'

import {sourceAnswer, statusType, statusTypeColor} from "./config.js";
import './index.less'
import { CloseOutline } from 'antd-mobile-icons'

import Question from './Question'
import { post} from "../../util/request.js";
import QuestionAnswer from "./questionAnswerTemplate";
import { FormattedMessage,useIntl  } from 'react-intl';

const Evamination = (props)=>{
    const intl = useIntl();

    const [load,setLoading]=useState(false);
    const [hasAnswer,setHasAnswer]=useState();//如果有答案1禁止提交做题，无答案：0可以做题，等于2是无答案的查看模式
    const [dataSource, setDataSource] = useState([])//全部题目的数据
    const [sideSource,setSideSource]=useState([]);//全部题目的内容id和type
    const [curData,setCurData]=useState({});//当前题目内容
    const [answerData,setAnswerData]=useState();//当前题目的答案解析
    const [tempAnswer,setTempAnswer]=useState([]);//已经做完的题目的答案，暂存.做题时候一个一个加进来，初始化为空，点提交后，该数据拿来展示结果
    const [allSum, setAllSum] = useState()
    const [submitEd, setSubmitEd] = useState(false)//是否显示是否合格
    const [showMakeupExam, setShowMakeupExam] =useState(false)//是否显示补考按钮
    const [showAnswer, setShowAnswer] = useState(false)//显示答案解析
    const [pType]=useState('forMockExam');
    const [panoType] = useState(props.panoType)
    const [nowIndex, setNowIndex] = useState(0)
    const [answerNum, setAnswerNum] = useState(0)
    const [showAnswerCardDlg, setShowAnswerCardDlgDlg] = useState(false)
    const [modalType, setModalType] = useState('H')//H横屏，L竖屏

    //!不能补考，就展示答案，answeredQuestion给true，answerHistory答案
    //subjectList:所有题目id信息, answeredQuestion是表示是否提交, answerHistory是做题历史，切换tab时候保存数据使用
    const { 
        node, subjectList, taskId, trainId, authority, changeSubjectList, answeredQuestion, changeAnsweredQuestion, answerHistory, changeAnswerHistory, disabledChangeBtn,
        passRate, retakeExam, examNum
    }=props
    console.error('props========',props);
    useEffect(()=>{
        let clientY = document.documentElement.clientHeight
        let clientX = document.documentElement.clientWidth
        if(clientX>clientY){
            setModalType("H")
        }else{
            setModalType('L')
        }
    }, [])
    //查询所有题目的详细内容
    useEffect(async ()=>{
        setLoading(true)
        
        //已经做过题目，state是1或者-1，这个时候直接查询答案
        //答案是点提交之后，将dataSource数据添加了一些字段后的数据
        let ids = []
        subjectList.forEach(item=>{
            ids.push(item.id)
        })
        
        if(node && node.id){
            if(panoType.indexOf('seeTrain')>-1){
                setShowAnswer(true)
                seeTrainInit(ids)
                return;
            }else{
                if(authority || panoType.indexOf('preview')>-1){
                    setHasAnswer(1)
                    setSideSource(subjectList)
                }else{
                    //!学习模式
                    let getAnswer = await post("/trainPano/panoNode/getAnswerRecord", {eid: localStorage.getItem('UserId'), panoNodeId: node.id})
                    if(getAnswer.data && getAnswer.data.data){
                        if(!getAnswer.data.data.canSubmit){
                            setShowAnswer(true)
                            if(getAnswer.data && getAnswer.data.data.history){
                                seeTrainInit(ids, getAnswer)
                            }
                            return;
                        }else{
                            //!有答案记录，并且能补考的时候执行,变成查看模式一样的状态
                            if(getAnswer.data && getAnswer.data.data.history){
                                setShowMakeupExam(true)
                                seeTrainInit(ids, getAnswer)
                                return;
                            }
                        }
                    }
                    if(!answeredQuestion){
                        setSideSource(subjectList)
                        setHasAnswer(0)
                        setTempAnswer(answerHistory)
                    }else{
                        setHasAnswer(1)
                        setTempAnswer(answerHistory)
                        setAnswerData(answerHistory[0])
                        let myScore = 0
                        answerHistory.forEach(item=>{
                            myScore += (item.myscore || 0)
                        })
                        setAnswerNum(myScore)
                    }
                    let list = JSON.parse(JSON.stringify(subjectList))
                    for (let i = 0; i < list.length; i++) {
                        const _i=answerHistory.findIndex(v => {
                            return v.id === list[i].id;
                        });
                        if(_i>=0){
                            list[i].status=answerHistory[_i].status?answerHistory[_i].status:0;
                            if(!answeredQuestion){
                                list[i].answered = true
                            }
                        };
                    }
                    setSideSource(list)
                }
            }
        }else{
            setSideSource(subjectList)
            //!没有node，只有在创建节点的时候
            setHasAnswer(1)
        }
        post("/trainPano/panoNode/getExaminationInfo", {ids: ids.toString()}).then(res=>{
            setDataSource(res.data.data)
            let sum = 0
            res.data.data.forEach(item=>{
                sum += item.score
            })
            setAllSum(sum)
            if(res.data.data[0]){
                setCurData(res.data.data[0])
            }else{
                setCurData({})
            }
            setLoading(false)
        })
    }, [subjectList])

    const seeTrainInit=async (ids, getAnswerData)=>{
        setSubmitEd(true)
        setHasAnswer(1)
        let allSource = await post("/trainPano/panoNode/getExaminationInfo", {ids: ids.toString()})
        if(allSource.data.data.length == 0){
            return;
        }
        setDataSource(allSource.data.data)
        let sum = 0
        allSource.data.data.forEach(item=>{
            sum += item.score
        })
        setAllSum(sum)
        let getAnswer;
        if(!getAnswerData){
            getAnswer = await post("/trainPano/panoNode/getAnswerRecord", {eid: localStorage.getItem('UserId'), panoNodeId: node.id})
        }else{
            getAnswer = getAnswerData
        }
        if(getAnswer.data && getAnswer.data.data.history != ''){
            let templateList = JSON.parse(getAnswer.data.data.history) || []
            let answerList = allSource.data.data.map(item=>{
                let temIndex = templateList.findIndex(v=>{return v.id == item.id})
                if(temIndex>-1){
                    return templateList[temIndex]
                }else{
                    return item
                }
            })
            let subjectListCopy = JSON.parse(JSON.stringify(subjectList))
            for(let i=0;i<subjectListCopy.length;i++){
                let temIndex = templateList.findIndex(v=>{return v.id == subjectList[i].id})
                subjectListCopy[i].status = temIndex>-1&&templateList[temIndex].status?templateList[temIndex].status : 0
            }
            setSideSource(subjectListCopy)
            // initAnswer(answerList)
            setTempAnswer(answerList)
            let myScore = 0
            answerList.forEach(item=>{
                myScore += (item.myscore || 0)
            })
            setAnswerNum(myScore)
            setCurData(answerList[0])
            setAnswerData(answerList[0])
            //跳转第一题
            // handleOrderClick(answerList[0].id, answerList)
        }else{
            setSideSource(subjectList)
            if(allSource.data && allSource.data.data && allSource.data.data.length > 0){
                setCurData(allSource.data.data[0])
            }
        }
        setLoading(false)
    }
    //切换题目详细内容，
    const fetchDataSource=(source,currentQuestion)=>{
        const dIndex=source.findIndex(v => {
            return v.id === currentQuestion;
        });
        setCurData(source[dIndex]);
    }
    //切换题目的点击事件
    const handleChangeQuestion=(v)=>{
        let now = nowIndex
        if(v){
            if(sideSource[now+1]){
                // setNowIndex(now+1)
                handleOrderClick(sideSource[now+1].id, null, now+1)
            }else{
                Toast.show({
                    icon: 'fail',
                    content: intl.formatMessage({ id: 'tip.alLastOne' }),
                })
            }
        }else{
            if(sideSource[now-1]){
                handleOrderClick(sideSource[now-1].id, null, now-1)
                // setNowIndex(now-1)
            }else{
                Toast.show({
                    icon: 'fail',
                    content: intl.formatMessage({ id: 'tip.alLastOne' }),
                })
            }
        }
    }
    //切换题目，改变解析和题目内容
    const handleOrderClick=(id, template, now)=>{
        fetchDataSource(dataSource?dataSource : template, id)
        //!查看模式或者已经提交答案时候，才能查看解析
        if(submitEd || panoType.indexOf('seeTrain')>-1){
            setAnswerData(getIndex(tempAnswer?tempAnswer : template, id).data)
        }else{
            if(answeredQuestion){
                setAnswerData(getIndex(tempAnswer?tempAnswer : template, id).data)
            }else{
                setAnswerData(null)
            }
        }
        setNowIndex(now)
    }
    const closeSelectedSide=(index, e)=>{
        setCurData({})
        setAnswerData(null)
        let list = [].concat(sideSource)
        list.splice(index, 1)
        setSideSource(list)
        changeSubjectList(list)
        setNowIndex(0)
        e.stopPropagation()
        return false;
    }
    const getIndex=(source,qid)=>{
        if(!source || source.length == 0 || !qid){
            return -1
        }
        const _index=source.findIndex((e)=>{
            return e.id===qid;
        })
        return {data:source[_index],index:_index};
    }

    //答案提交
    const handleSubmitQuestion=async ()=>{
        setSubmitEd(true)
        //提交之后，查接口，赋予tampAnswer答案
        setHasAnswer(1)
        //!tempAnswer是答案数据，做了的才会有数据进来
        let hasAnswerTemp = []
        tempAnswer.forEach(item=>{
            hasAnswerTemp.push(item.id)
        })
        let newTempAnswer = JSON.parse(JSON.stringify(tempAnswer))
        //提交答案之后，切换tab页不能答题
        changeAnsweredQuestion(true)
        dataSource.forEach(item=>{
            if(hasAnswerTemp.indexOf(item.id) == -1){
                newTempAnswer.push(item)
            }
        })
        let answerList = newTempAnswer.map(item=>{
            item.hasAnswer = true
            if(item.questiontype == 'selectquestionexam'){
                item.items.forEach(i=>{
                    if(i.id == item.state){
                        item.isRight = i.rightitem
                        item.status = i.rightitem?1:2
                    }
                    if(i.rightitem){
                        item.rightIndex = i.no
                    }
                })
                item.myscore = item.isRight?item.score : 0
            }
            if(item.questiontype == 'judgequestionexam'){
                item.rightIndex = item.state==item.standardAnswer?intl.formatMessage({ id: 'train.right' }):intl.formatMessage({ id: 'train.wrong' })
                item.isRight = item.state==item.standardAnswer?true:false
                item.myscore = item.state==item.standardAnswer?item.score:0
                item.status = item.state==item.standardAnswer?1:2
            }
            if(item.questiontype == 'mulselectquestionexam'){
                let arr = JSON.parse(item.picked)
                let str = arr.join(';')
                item.rightIndex = str
                let isAll = [].concat(item.state);//选择的答案
                let bufenAnswer = 0
                let hasErrorAnswer = false
                item.items.forEach(i=>{
                    if(i.rightitem){
                        let index = isAll.indexOf(i.id)
                        if(index != -1){
                            bufenAnswer++
                        }
                    }else{
                        let index = isAll.indexOf(i.id)
                        if(index != -1){
                            hasErrorAnswer = true
                        }
                    }
                })
                if(hasErrorAnswer){
                    item.isRight = false
                    item.isPartRight = false
                    item.status = 2
                    item.myscore = 0
                }else{
                    if(bufenAnswer == arr.length){
                        item.isRight = true
                        item.isPartRight = true
                        item.status = 1//全队
                        item.myscore = item.score
                    }else{
                        item.isRight = false
                        item.myscore = getPartScore(item, bufenAnswer)
                        if(item.myscore>0){
                            item.status = 3//半对
                            item.isPartRight = true
                        }else{
                            item.status = 2//错误
                            item.isPartRight = false
                        }
                    }
                }
            }
            return item
        })
        setTempAnswer(answerList)
        let myScore = 0
        answerList.forEach(item=>{
            myScore += item.myscore
        })
        setAnswerNum(myScore)
        changeAnswerHistory(answerList)
        let list = [].concat(sideSource)
        for (let i = 0; i < answerList.length; i++) {
            const _i=list.findIndex(v => {
                return v.id === answerList[i].id;
            });
            if(_i>=0){
                list[_i].status=answerList[i].status?answerList[i].status:0;
            };
        }
        setSideSource(list)
        if(list[0]){
            //跳转第一题,因为答案和题目顺序不同，这里做处理
            let answerIndex = answerList.findIndex(v=>{
                return v.id == list[0].id
            })
            setAnswerData(answerList[answerIndex])
            fetchDataSource(dataSource, list[0].id)
            setNowIndex(0)
        }
        let params = {
            history: JSON.stringify(newTempAnswer), 
            panoNodeId: node.id, 
            panoramicTrainId: trainId,
            answerType: 'ExamAnswer',
            taskId: taskId,
        }
        let submitRes = await post("/trainPano/panoNode/submitAnswers", params)
        if(submitRes && submitRes.data.message == 'success'){
            Toast.show({
                icon: 'success',
                content: intl.formatMessage({ id: 'tip.commitSuc' }),
            })
            let getAnswer = await post("/trainPano/panoNode/getAnswerRecord", {eid: localStorage.getItem('UserId'), panoNodeId: node.id})
            if(getAnswer.data && getAnswer.data.data){
                if(getAnswer.data.data.canSubmit){
                    setShowMakeupExam(true)
                }else{
                    setShowAnswer(true)
                }
            }
        }
    }
    const f_openMakeupExam=()=>{
        setShowMakeupExam(false)
        setSubmitEd(false)
        setHasAnswer(0)
        changeAnsweredQuestion(false)
        setTempAnswer([])
        setAnswerNum(0)
        changeAnswerHistory([])
        let list = [].concat(subjectList)
        setSideSource(list)
        if(list[0]){
            //跳转第一题,因为答案和题目顺序不同，这里做处理
            setAnswerData('')
            fetchDataSource(list, list[0].id)
            setNowIndex(0)
        }
    }
    const getPartScore=(data, bufenAnswer)=>{
        debugger
        if(data.strategy == 0){
            return 0
        }
        if(data.strategy == 1){//少选得分
            return data.strategyScore*bufenAnswer
        }
        if(data.strategy == 2){//少选比例得分
            return Math.floor(data.score*(bufenAnswer/data.pickedAnswers.length))
        }
        return 0
    }
    //做题后回调
    const answerCallBack=(param)=>{
        //!将已经做过的题目添加answered参数
        let sideIndex = sideSource.findIndex(item=>{
            return item.id == param.id
        })
        let list = JSON.parse(JSON.stringify(sideSource))
        list[sideIndex].answered = true
        setSideSource(list)

        //!先将答案存到临时区，提交答案后进行上传
        const i=tempAnswer.findIndex(v => {
            return v.id === param.id;
        });
        if(i<0){
            tempAnswer.push(param);
        }else{  
            tempAnswer[i]=param;
        };
        setTempAnswer([...tempAnswer]);
        changeAnswerHistory(tempAnswer)
    }
    return(
        <div className="practiceEvaminationContainer">
            {
            load?<div className="extendLayout"><DotLoading/></div>:
                    <div style={{height: '100%', position: 'relative'}}>
                        {
                            curData ?
                            <div style={{height: 'calc(100% - 45px)', overflow: 'auto'}}>
                                <div className="qContent">
                                
                                    <Card bordered={false}>
                                        <Question key={curData.id} data={{...curData, ...getIndex([...tempAnswer], curData.id,pType).data}} answerCallBack={answerCallBack} answerIndex={getIndex(sideSource, curData.id).index+1} mode={hasAnswer} answer={{ ...getIndex(tempAnswer,curData.id).data}}></Question>
                                    </Card>
                                </div>
                            {
                                (answerData && showAnswer)?
                                // style={{color: statusTypeColor[+answerData.status]}}
                                <div className="answerItem">
                                    <QuestionAnswer data={{...curData, ...getIndex([...tempAnswer], curData.id,pType).data}} pType={pType} ifLoading={false}></QuestionAnswer>
                                </div>:''
                            }
                            </div>:""
                        }
                        <div className="centerContent">
                            {
                                sideSource.length>0?
                                <>
                                    <Button block type="primary" disabled={nowIndex == 0} onClick={()=>{
                                        handleChangeQuestion(false)
                                    }}>{intl.formatMessage({ id: 'btn.prevQue' })}</Button>
                                    <Button block type="primary" disabled={nowIndex == sideSource.length-1} onClick={()=>{
                                        handleChangeQuestion(true)
                                    }}>{intl.formatMessage({ id: 'btn.nextQue' })}</Button>
                                </>
                                :''
                            }
                            <div style={{textAlign: 'center'}}>
                                {
                                    authority || showMakeupExam?'':
                                        <Button block disabled={hasAnswer>0 || sideSource.length == 0} style={{width: '60px',borderColor: '#1677ff', color: '#1677ff'}} onClick={()=>{handleSubmitQuestion()}}>
                                            {intl.formatMessage({ id: 'btn.sumbit' })}
                                        </Button>
                                }
                                {
                                    showMakeupExam?<Button type="primary" onClick={f_openMakeupExam}>{intl.formatMessage({ id: 'course.reExam' })}</Button>:''
                                }
                            </div> 
                            <div className="allAnswer" onClick={()=>{setShowAnswerCardDlgDlg(!showAnswerCardDlg)}}></div>
                        </div>

                        {
                            showAnswerCardDlg?
                            <div className={modalType == 'H'?'allAnswerStepModal_H':"allAnswerStepModal"}>
                                <div className="allAnswerHead">
                                {intl.formatMessage({ id: 'label.answerCard' })}
                                </div>
                                {
                                    !authority?
                                    <div className="prativeAllDetail">
                                        <div className="prativeItemDetail" title={allSum}>
                                            <div className="prativewTitle"> {intl.formatMessage({ id: 'label.totalScore' })}:</div>
                                            <div className="prativewContent">{allSum}</div>
                                        </div>
                                        <div className="prativeItemDetail" title={Math.floor(allSum*passRate/10)/10}>
                                            <div className="prativewTitle">{intl.formatMessage({ id: 'label.passScore2' })}:</div>
                                            <div className="prativewContent">{Math.floor(allSum*passRate/10)/10}</div>
                                        </div>
                                        <div className="prativeItemDetail">
                                            <div className="prativewTitle">{intl.formatMessage({ id: 'label.owerScore' })}:</div>
                                            <div className="prativewContent">{answerNum}</div>
                                        </div>
                                        <div className="prativeItemDetail">
                                            <div className="prativewTitle">{intl.formatMessage({ id: 'label.isPassed' })}:</div>
                                            {
                                                submitEd ? 
                                                <div className="prativewContent" style={{color: answerNum>=Math.floor(allSum*passRate/10)/10?'#2c9c2c':'red'}}>
                                                    {answerNum>=Math.floor(allSum*passRate/10)/10?intl.formatMessage({ id: 'label.passScore' }):intl.formatMessage({ id: 'label.UNpass' })}
                                                </div> : ''
                                            }
                                        </div>
                                    </div>:''
                                }
                                <div className="allAnswerScroll">
                                    {
                                        sideSource.map((_e1,_i1)=>{
                                            return(
                                                <div style={{position: 'relative', display: 'inline-block'}} className="answerStepItem">
                                                    <div key={_e1.id} style={{backgroundColor: _e1.answered&&!_e1.status?'rgb(167 161 161)':''}} onClick={()=>{handleOrderClick(_e1.id, null, _i1);setShowAnswerCardDlgDlg(false)}} className={`answerItem cardStatus ${statusType[_e1.status]}`}>
                                                        {_i1+1}
                                                    </div>
                                                    <div style={{opacity: nowIndex == _i1?'1':'0'}} className="clicked"></div>
                                                    {/* {
                                                        authority && !disabledChangeBtn?<CloseOutline style={{position: 'absolute', top: '-5px',right: '-5px', color: 'red'}} onClick={(e)=>{closeSelectedSide(_i1, e)}}/>:''
                                                    } */}
                                                    
                                                </div>
                                            )
                                        })
                                    }
                                </div>
                            </div>:''
                        }
                    </div>
            }
        </div>
    )
}
export default Evamination