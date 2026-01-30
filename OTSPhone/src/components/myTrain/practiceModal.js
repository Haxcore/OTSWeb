/*
 * @Date: 2023-11-13 13:54:15
 * @LastEditTime: 2024-06-07 16:46:09
 * @FilePath: \OTSPhone\src\components\myTrain\practiceModal.js
 * @Description: 
 */
import { useEffect, useRef, useState } from "react";
import { Checkbox, Modal, Button, Tabs, Radio, DotLoading, Input, Form, Toast, ProgressBar  } from 'antd-mobile-v5'

import { CloseOutline, UploadOutline } from 'antd-mobile-icons'

import { PostUploadFile, post } from '../../util/request';
// import AddQuestion from "./addQuestion";
import Evamination from '../Evamination'
import "./index.less";
import { FormattedMessage,useIntl  } from 'react-intl';


const PracticeModal = (props) => {
    const intl = useIntl();

    //createInfo是创建节点的功能
    //传递过来的node，如果没有node就是创建，有就是编辑, authority区分管理员是1，其他2, disabledChangeBtn判断是否发布
    let  { showStepDetail, setShowStepDetail, node, createPosition, trainId, id, authority, disabledChangeBtn, createInfo, match,taskId } = props
    const [tabNum, setTabNum] = useState();
    const [subjectList, setSubjectList] = useState([]);
    const [videoFile, setVideoFile] = useState('')//视频文件
    let [deleteVideoFile, setDeleteVideoFile] = useState('')
    const [videoUrl, setVideoUrl] = useState('')//视频地址
    const [pdfListUrl, setPdfListUrl] = useState([])//pdf地址列表
    const [previewSrc, setPreviewSrc] = useState('')//预览的PDF地址
    const [addNodeFrom] = Form.useForm();//创建步骤的form表单
    const [nameTip, setNameTip] = useState({})
    const [evaminationForm] = Form.useForm()//题目中配置表单
    const [addTip, setAddTip] = useState(false);
    const [appendTime, setAppendTime] = useState('')
    const [pdfAppendTime, setPdfAppendTime] = useState('')
    const [intervalTime, setIntervalTime] = useState(null)
    const [showIntervalTime, setShowIntervalTime] = useState()
    const [showPdfIntervalTime, setShowPdfIntervalTime] = useState()
    const [pdfIntervalTime, setPdfIntervalTime] = useState(null)
    let [seeVideo, setSeeVideo] = useState(true)
    let [seePdf, setSeePdf] = useState(false)
    let [answeredQuestion, setAnsweredQuestion] = useState(false)//进入弹窗，是否已经做过题目
    let [answerHistory, setAnswerHistory] = useState([])//展示用的历史题目答案
    let [isLoading, setIsLoading] = useState(false)
    let [deleteImgArray, setDeleteImgArray] = useState([])
    const [retakeExam, setRetakeExam] = useState(false)
    const [passRate, setPassRate] = useState(60)
    const [examNum, setExamNum] = useState(1)
    const [panoType, setPanoType] = useState(match.params.type)
    //tab页数据
    const [tabItems, setTabItems] = useState([])
    const [modalType, setModalType] = useState('H')//H横屏，L竖屏
    useEffect(() => {
        if(node){
            initShow()
        }else{
            if(panoType != 'trainCenter' && panoType != 'myTrain' && panoType != 'seeTrain'){
                let tabs = [
                    {
                        key: '1',
                        label: intl.formatMessage({ id: 'label.trainVedio' }),
                    },
                    {
                        key: '2',
                        label: intl.formatMessage({ id: 'label.deviceOper' }),
                    },
                    {
                        key: '3',
                        label: intl.formatMessage({ id: 'label.question' }),
                    }
                ]
                setTabItems(tabs)
            }
            setTabNum('1')
        }
        videoLoaded()
        let clientY = document.documentElement.clientHeight
        let clientX = document.documentElement.clientWidth
        if(clientX>clientY){
            setModalType("H")
        }else{
            setModalType('L')
        }
    }, []);
    useEffect(()=>{
        if(intervalTime != null){
            if(intervalTime>0){
                getVideoTime()
            }else{
                let params = {
                    panoNodeId: node.id, 
                    panoramicTrainId: trainId,
                    answerType: 'VideoAnswer'
                }
                post("/trainPano/panoNode/submitAnswers", params)
                Toast.show({
                    icon: 'success',
                    content: intl.formatMessage({ id: 'tip.vedioComp' }), 
                })
            }
        }
    }, [intervalTime])
    useEffect(()=>{
        if(pdfIntervalTime != null){
            if(pdfIntervalTime>0){
                getPdfTime()
            }else{
                let params = {
                    panoNodeId: node.id, 
                    panoramicTrainId: trainId,
                    answerType: 'DocumentAnswer'
                }
                post("/trainPano/panoNode/submitAnswers", params).then(res=>{
                    Toast.show({
                        icon: 'success',
                        content: intl.formatMessage({ id: 'tip.wordComp' }),
                    })
                })
            }
        }
    }, [pdfIntervalTime])
    const getVideoTime = (now, canSee) => {
        if(!canSee && !seeVideo){
            return;
        }
        setTimeout(()=>{
            let nowTime = JSON.parse(JSON.stringify(now || intervalTime))
            nowTime--
            let hour = Math.floor(nowTime/(3600))
            let mounte = Math.floor((nowTime - 3600*hour)/60)
            let miao = nowTime - hour*3600 - mounte*60
            setIntervalTime(Math.floor(nowTime))
            setShowIntervalTime(hour+':'+mounte+':'+miao)
        }, 1000)
    }
    const getPdfTime = (now, canSee)=>{
        if(!canSee && !seePdf){
            return;
        }
        setTimeout(()=>{
            let nowTime = JSON.parse(JSON.stringify(now || pdfIntervalTime))
            nowTime--
            setPdfIntervalTime(Math.floor(nowTime))
            let hour = Math.floor(nowTime/(3600))
            let mounte = Math.floor((nowTime - 3600*hour)/60)
            let miao = nowTime - hour*3600 - mounte*60
            setShowPdfIntervalTime(hour+':'+mounte+':'+miao)
            console.log('观看pdf');
        }, 1000)
    }
    //回显数据
    const initShow = async ()=>{
        let isShowPdf = false
        
        let tabs = []//存放tab页内容
        if(typeof node.retakeExam == 'boolean'){
            setRetakeExam(node.retakeExam)
            if(node.retakeExam){
                evaminationForm.setFieldValue('examNum', node.examNum)
                setExamNum(node.examNum)
            }
        }
        
        setPassRate(node.passRate)
        evaminationForm.setFieldValue('passRate', node.passRate)
        
        const reg = /^\d+$/;
        if(reg.test(node.videoBrowseTime)){
            setAppendTime(node.videoBrowseTime.toString())
        }
        if(reg.test(node.imgBrowseTime)){
            setPdfAppendTime(node.imgBrowseTime.toString())
        }
        let tab = 0
        if(node.examination){
            let list = JSON.parse(node.examination)
            if(list.length>0){
                tab = '3'
                if(panoType == 'trainCenter' || panoType == 'myTrain' || panoType == 'seeTrain'){
                    tabs.push({
                        key: '3',
                        label: intl.formatMessage({ id: 'label.question' }), 
                    })
                }
            }
            setSubjectList(list)
        }
        //!顺序不能切换，因为setTabNum有用
        if(node.imgArray){
            
            let pdfList = JSON.parse(node.imgArray)
            if(pdfList.length>0){
                tab = '2'
                if(panoType == 'trainCenter' || panoType == 'myTrain' || panoType == 'seeTrain'){
                    tabs.unshift({
                        key: '2',
                        label: intl.formatMessage({ id: 'label.deviceOper' }),
                    })
                }
                
                isShowPdf = true
            }
            setPdfListUrl(pdfList)
        }
        if(node.videoSrc){
            setVideoUrl(node.videoSrc)
            setVideoFile(node.videoSrc)
            tab = '1'
            if(panoType == 'trainCenter' || panoType == 'myTrain' || panoType == 'seeTrain'){
                tabs.unshift({
                    key: '1',
                    label: intl.formatMessage({ id: 'label.trainVedio' }),
                })
            }
            isShowPdf = false
        }
        if(panoType != 'trainCenter' && panoType != 'myTrain' && panoType != 'seeTrain'){
            tabs = [
                {
                    key: '1',
                    label: intl.formatMessage({ id: 'label.trainVedio' }),
                },
                {
                    key: '2',
                    label: intl.formatMessage({ id: 'label.deviceOper' }),
                },
                {
                    key: '3',
                    label: intl.formatMessage({ id: 'label.question' }),
                }
            ]
        }
        

        let obj = {}
        obj.name = node.title
        if(node.tip && node.tip!="undefined"){
            obj.tip = node.tip
        }
        setNameTip(obj)

        setTabItems(tabs)
        setTabNum(tab)
        if(tab == '2'){
            let pdfList = JSON.parse(node.imgArray)
            setPreviewSrc(pdfList[0])
        }
        if(isShowPdf){
            if(node.imgBrowseTime != null){
                setSeePdf(true)
            }
        }
        setIsLoading(true)
        let getAnswer = await post("/trainPano/panoNode/getAnswerRecord", {eid: localStorage.getItem('UserId'), panoNodeId: node.id})
        if(getAnswer.data && getAnswer.data.data){
            if(getAnswer.data.data.docSubmit){
                if(node.imgBrowseTime && JSON.parse(node.imgArray).length>0 && reg.test(node.imgBrowseTime) && node.imgBrowseTime !== '' 
                && node.imgBrowseTime !== null && (panoType == 'trainCenter' || panoType == 'myTrain')){
                    setPdfIntervalTime(Number(node.imgBrowseTime)*60)
                    let nowTime = Number(node.imgBrowseTime)
                    let hour = Math.floor(nowTime/(60))
                    let mounte = Math.floor(nowTime - 60*hour)
                    setShowPdfIntervalTime(hour+':'+mounte+':00')
                }
                if(JSON.parse(node.imgArray).length>0 && (node.imgBrowseTime === 0 || node.imgBrowseTime === '0') && (props.match.params.type == 'trainCenter' || props.match.params.type == 'myTrain')){
                    let params = {
                        panoNodeId: node.id, 
                        panoramicTrainId: trainId,
                        answerType: 'DocumentAnswer'
                    }
                    post("/trainPano/panoNode/submitAnswers", params)
                }
                
            }
            if(getAnswer.data.data.videoSubmit){
                if(node.videoBrowseTime && node.videoSrc && reg.test(node.videoBrowseTime) && node.videoBrowseTime !== '' 
                && node.videoBrowseTime !== null && (panoType == 'trainCenter' || panoType == 'myTrain')){
                    setIntervalTime(Number(node.videoBrowseTime)*60)
                    let nowTime = Number(node.videoBrowseTime)
                    let hour = Math.floor(nowTime/(60))
                    let mounte = Math.floor(nowTime - 60*hour)
                    setShowIntervalTime(hour+':'+mounte+':00')
                }
                if(node.videoSrc && (node.videoBrowseTime === 0 || node.videoBrowseTime === '0') && (props.match.params.type == 'trainCenter' || props.match.params.type == 'myTrain')){
                    let params = {
                        panoNodeId: node.id, 
                        panoramicTrainId: trainId,
                        answerType: 'VideoAnswer'
                    }
                    post("/trainPano/panoNode/submitAnswers", params)
                }
                
            }
        }
        setIsLoading(false)
    }
    //tab页切换视频，图片，题目
    const examClick = (key) => {
        setTabNum(key);
        if(pdfIntervalTime && pdfListUrl.length>0){
            if(key == '2'){
                setSeePdf(true)
                getPdfTime(null, true)
            }else{
                setSeePdf(false)
            }
        }
        if(key == '2' && pdfListUrl.length>0 && previewSrc==''){
            f_openPreviewSrc(0)
        }
        if(intervalTime && videoUrl!='' && videoUrl){
            if(key == '1'){
                setSeeVideo(true)
                getVideoTime(null, true)
            }else{
                setSeeVideo(false)
            }
        }
    };
    //清空上传的视频
    const f_deleteVideo=()=>{
        setDeleteVideoFile(videoUrl)
        setVideoFile('')
        setVideoUrl('')
    }
    const rightMenuVideo=(e)=>{
        e.preventDefault()
        return;
    }
    const videoLoaded=()=>{
        let dom = document.getElementById('modalVideo')
        if(!dom){
            setTimeout(()=>{
                videoLoaded()
            }, 1000)
            return;
        }
        dom['disablePictureInPicture'] = true
    }
    const yieldFrom=()=>{
        if(!addNodeFrom.getFieldValue().title || addNodeFrom.getFieldValue().title.trim() == ''){
            Toast.show({
                icon: 'fail',
                content:intl.formatMessage({ id: 'tip.plzEnterStep' })
            })
            return false;
        }
        if(addNodeFrom.getFieldValue().title.indexOf(' ')>-1){
            Toast.show({
                icon: 'fail',
                content:intl.formatMessage({ id: 'tip.stepNoEnter' })
            })
            return false;
        }
        if((!videoFile || videoFile=='') && (!pdfListUrl || pdfListUrl.length == 0) && (!subjectList || subjectList.length==0)){
            Toast.show({
                icon: 'fail',
                content:intl.formatMessage({ id: 'tip.leastOne' })
            })
            return false;
        }
        const reg = /^\d+$/;
        if(appendTime!='' && !reg.test(appendTime)){
            Toast.show({
                icon: 'fail',
                content: intl.formatMessage({ id: 'tip.vedioMustNumber' })
            })
            return;
        }
        if(pdfAppendTime!='' && !reg.test(pdfAppendTime)){
            Toast.show({
                icon: 'fail',
                content:intl.formatMessage({ id: 'tip.wordMustNumber' })
            })
            return;
        }
        if(subjectList.length>0){
            if(!passRate || passRate == ''){
                Toast.show({
                    icon: 'fail',
                    content: intl.formatMessage({ id: 'tip.plzPassPercent' })
                })
                return;
            }
            if(retakeExam && (!examNum || examNum=='')){
                Toast.show({
                    icon: 'fail',
                    content: intl.formatMessage({ id: 'tip.reexamTimes' })
                })
                return;
            }
        }
        
        return true
    }
    const appendTimeChange=(data)=>{
        const reg = /^\d+$/;
        if(reg.test(data.target.value) && data.target.value>10000){
            let list = data.target.value.split('')
            list.pop()
            setAppendTime(list.join('').trim());
        }else{
            let list = data.target.value.split('')
            for(let i=list.length-1;i>=0;i--){
                if(!reg.test(list[i])){
                    list.splice(i, 1)
                }
            }
            setAppendTime(list.join('').trim());
        }
    }
    const appendPdfTimeChange=(data)=>{
        const reg = /^\d+$/;
        if(reg.test(data.target.value) && (data.target.value>10000)){
            let list = data.target.value.split('')
            list.pop()
            setPdfAppendTime(list.join('').trim());
        }else{
            let list = data.target.value.split('')
            for(let i=list.length-1;i>=0;i--){
                if(!reg.test(list[i])){
                    list.splice(i, 1)
                }
            }
            setPdfAppendTime(list.join('').trim());
        }
    }
    
    //展示图片上得删除图标
    const f_mouseOverImg = (index, bool)=>{
        let list = [...pdfListUrl]
        list[index].isClose = bool
        setPdfListUrl(list)
    }
    //删除一个pdf图片
    const f_deletePdfItem = (index)=>{
        let nums = JSON.parse(JSON.stringify(pdfListUrl))
        let list = JSON.parse(JSON.stringify(pdfListUrl))
        setDeleteImgArray(item=>{
            return item.concat(list[index])
        })
        if(previewSrc == nums[index]){
            setPreviewSrc('')
        }
        nums.splice(index, 1)
        setPdfListUrl(nums)
    }
    //点击pdf预览
    const f_openPreviewSrc = (index)=>{
        setPreviewSrc(pdfListUrl[index])
    }

    //关闭 (添加题目)  弹窗
    const setAddQuestion = () => {
        setAddTip(false);
    };
    //添加题目
    const addSubjectList=(data)=>{
        setAddTip(false);
        let ids = data.map(item=>{
            return item.id
        })
        setIsLoading(true)
        let fromdata = new FormData()
        fromdata.append('ids', ids.join(','))
        PostUploadFile('/trainPano/panoNode/copyExaminationQuestions', fromdata).then(res=>{
            if(res.data.message == 'success'){
                setSubjectList(res?.data?.data || [])
            }else{
                setSubjectList([])
            }
            setIsLoading(false)
        }).catch(()=>{
            setIsLoading(false)
        })
    }
    const openJspModal = ()=>{
        if(window.top && window.top.openSelecteQuestion){
            let subjectMap = {}
            subjectList.forEach(item=>{
                subjectMap[item.id] = item
            })
            window.top.openSelecteQuestion((data)=>{
                addSubjectList(data)
            },{
                url: "/mainFrame/trainWeb/selectRepositoryQuestion",
                parent: 'panoTrain',
                type:"forresource",
                panoType: 'forPanoTrain',
                oldSubjectList: subjectMap
            })
        }else{
            setAddTip(true)
        }
        
    }
    const changeSubjectList=(data)=>{
        setSubjectList(data)
    }
    //展示pdf修改
    const pdfShow=(name)=>{
        try{
            let list = name.split('_SUPCON_OTS_')
            let str = list[0].split('/')
            return str[str.length-1]
        }catch(e){
            return name
        }
    }
    const f_inputnameChange=(val)=>{
        addNodeFrom.setFieldValue('title', val.target.value.trim())
    }
    const f_inputtipChange=(val)=>{
        addNodeFrom.setFieldValue('tip', val.target.value.trim())
    }
    const f_passRateChange =(data)=>{
        const reg = /^\d+$/;
        if(reg.test(data.target.value) && data.target.value>100){
            let list = data.target.value.split('')
            list.pop()
            evaminationForm.setFieldValue('passRate', list.join('').trim())
            setPassRate(list.join('').trim())
        }else{
            let list = data.target.value.split('')
            for(let i=list.length-1;i>=0;i--){
                if(!reg.test(list[i])){
                    list.splice(i, 1)
                }
            }
            evaminationForm.setFieldValue('passRate', list.join('').trim())
            setPassRate(list.join('').trim())
        }
    }
    const f_examNumChange=(data)=>{
        const reg = /^\d+$/;
        if(reg.test(data.target.value) && (data.target.value>10000 || data.target.value == 0)){
            let list = data.target.value.split('')
            list.pop()
            evaminationForm.setFieldValue('examNum', list.join('').trim())
            setExamNum(list.join('').trim())
        }else{
            let list = data.target.value.split('')
            for(let i=list.length-1;i>=0;i--){
                if(!reg.test(list[i])){
                    list.splice(i, 1)
                }
            }
            evaminationForm.setFieldValue('examNum', list.join('').trim())
            setExamNum(list.join('').trim())
        }
    }
    const f_retakeExam=(data)=>{
        setRetakeExam(data.target.checked)
    }
    return (
        <div className="practice-modal">
            <Modal
                header={
                    <div className="tableHead">
                        {intl.formatMessage({ id: 'label.viewStep' })}
                        <div onClick={setShowStepDetail} className="close">x</div>
                    </div>
                }
                visible={showStepDetail}
                cancelText=""
                bodyClassName={modalType == 'H'?'practice_modal_H':"practice_modal"}
                content={isLoading?<div style={{textAlign: 'center'}}>
                                        <DotLoading/>
                                    </div>:
                                    <>
                                        <div className="headNameTip">
                                            <div>
                                            {intl.formatMessage({ id: 'label.name' })}:{nameTip.name}
                                            </div>
                                            {
                                                nameTip.tip?
                                                <div>
                                                    {intl.formatMessage({ id: 'label.tip' })}:{nameTip.tip}
                                                </div>:''
                                            }
                                        </div>
                                        <Tabs onChange={examClick}>
                                            {
                                                tabItems.map(item=>{
                                                    return(
                                                        <Tabs.Tab title={item.label} key={item.key}>
                                                        </Tabs.Tab>
                                                    )
                                                })
                                            }
                                        </Tabs>
                                        {tabNum === '1' ? (
                                            <div className="modal-tab">
                                                {
                                                    (videoUrl == '' || videoUrl == undefined)? '':
                                                    <div style={{height: 'calc(100% - 100px)'}}>
                                                        
                                                        <video id="modalVideo" controlsList="nodownload" disablepictureInpicture="true" onContextMenu={rightMenuVideo} className="modal-tab-video" src={"/mainFrame/Resource"+videoUrl} controls autoPlay></video>
                                                        {
                                                            !authority&&videoUrl&&intervalTime>0?<div className="countdown">{showIntervalTime}</div>:''
                                                        }
                                                        
                                                    </div>
                                                }
                                            </div>
                                        ) : tabNum === '2' ? (
                                            <div className="modal-tab">
                                                <div className="yulanPdf">
                                                    
                                                    {
                                                        previewSrc?
                                                        <div className="yulanPdfContent">
                                                            <iframe src={"/mainFrame/trainWeb/js/generic/web/viewer.html?file=/mainFrame/Resource"+previewSrc} style={{width: '100%', height: '100%', background:'white'}}></iframe>
                                                            {
                                                                !authority&&pdfIntervalTime>0&&pdfListUrl.length>0?<div className="countdown">{showPdfIntervalTime}</div>:''
                                                            }
                                                        </div>
                                                        :
                                                        <div className="yulanText">
                                                            {intl.formatMessage({ id: 'train.viewArea' })}
                                                        </div>
                                                    }
                                                </div>
                                                <div className='pdfItems'>
                                                    {
                                                        pdfListUrl.map((item, index)=>{
                                                            return(
                                                                <div className={previewSrc == item?'pdfItemClick':'pdfItem'} key={index} onClick={()=>{f_openPreviewSrc(index)}}>
                                                                    {index+1}
                                                                </div>
                                                            )
                                                        })
                                                    }
                                                    
                                                </div>
                                            </div>
                                        ) : (
                                            <div className="modal-tab">
                                                
                                                <div style={{height: '100%'}}>
                                                <Evamination panoType={panoType} passRate={passRate} retakeExam={retakeExam} examNum={examNum}
                                                    disabledChangeBtn={disabledChangeBtn} answeredQuestion={answeredQuestion} answerHistory={answerHistory}
                                                    authority={authority} node={node} subjectList={subjectList}   NodeId={id} trainId={trainId} taskId={taskId}
                                                    changeAnsweredQuestion={(isQues)=>{setAnsweredQuestion(isQues)}} changeAnswerHistory={(list)=>{setAnswerHistory(list)}} changeSubjectList={changeSubjectList}/>
                                                </div>
                                            </div>
                                        )}
                                    </>
                                    }>
            </Modal>
        </div>
    );
};

export default PracticeModal;
