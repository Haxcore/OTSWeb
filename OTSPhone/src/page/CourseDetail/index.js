import "./index.less";
import { memo, useCallback, useState, useEffect, Fragment } from "react";
import { NavBar, Icon, Tabs, Button, List, Drawer, Modal, Popover, Card, InputItem, TextareaItem } from "antd-mobile";
import { useRequest, useRequestPageData } from "./../../util/hooks";
import { tabs } from "./config.js";
import { queryCourseDetail, stringToDate, getNextDate, deleteCourseOverallComment, querycomment, getEmployeeId, getLanguage, getEmployeeName, startupBeforExamination } from "../../util/request.js"
import TaskNote from "./goNote";
import NoteDetail from "./notes/noteDetail";
import QuestionsDetail from "./questions/questionsDetail";
import TaskCourseQuesion from "./goCourseQuestion";
import CourseTaskDetail from "./task/courseTaskDetail";
import StatusBox from "../../components/StatusBox";
import Catalog from "./Catalog";
import Comment from './../../components/CommentList'
import ApplyAddCourseTableUserControl from "../../components/ComTable/ApplyAddCourseTableUserControl";
import QuestionNaireResult from "../QuestionnaireDetail/result";
import { Prompt } from "react-router-dom";
import { ToastFunc,getUrlParams } from "../../util";
import { IsNull, signCourseTask, post } from "../../util/request";
import { hideLoading, showLoading } from "../../util/Axios";
import { SafeArea } from "antd-mobile-v5";
import SignatureDetail from "./SignatureDetail";
import TaskListDetail from "./TaskListDetail";
import cookie from 'react-cookies'
import { FormattedMessage,useIntl  } from 'react-intl';

const CourseDetail = (props) => {
    const intl = useIntl();

    const headerRender = useCallback(() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { leftMenuBack() }}
                rightContent={<span onClick={() => { changeSlider(false, 'Catalog') }}><FormattedMessage id="course.directory" /></span>} ><FormattedMessage id="course.courseDetail" />
            </NavBar>
        ]
    }, [props])

    let courseId = props.match.params.id;
    
    let courseTitle = props.location.params ? props.location.params.title : "";
   
    let classHasin = props.location.params ? props.location.params.classHasin : false;

    let classHasapply = props.location.params ? props.location.params.classHasapply : false;

    let [data, status, onRefresh] = useRequest(queryCourseDetail, { id: courseId });//查询课程数据


    const [taskstatus, setTaskstatus] = useState({});//记录任务的状态
    const [slideropen, setSlideropen] = useState(true);//记录抽屉的开关状态
    const [drawershow, setDrawershow] = useState("");//记录打开抽屉后显示的页面
    const [taskid, setTaskid] = useState("");//记录打开的任务id
    const [paperData, setPaperData] = useState("");//记录打开的任务中考试的id,父id等信息
    const [marktitle, setMarktitle] = useState("");//任务笔记标题
    const [markcontent, setMarkcontent] = useState("");//任务笔记内容
    const [markid, setMarkid] = useState("");//任务笔记id
    const [questiontitle, setQuestiontitle] = useState("");//任务问答标题
    const [questioncontent, setQuestioncontent] = useState("");//任务问答内容
    const [questionid, setQuestionid] = useState("");//任务问答id
    const [taskType, setTaskType] = useState(null);//记录打开的任务的类型
    const [taskSrc, setTaskSrc] = useState(null);//记录打开的任务的类型
    const [taskTitle, setTaskTitle] = useState('');//记录打开任务的标题
    const [taskLearningTime, setTaskLearningTime] = useState(0);//记录打开任务的至少学习的时间
    const [isCompleteTask, setIsCompleteTask] = useState(false);//记录是否为已完成的任务
    const [taskDescDlg, setTaskDescDlg] = useState(false);//记录任务对话框是否显示的标识
    const [taskDescArr, setTaskDescArr] = useState({});//记录任务对话框中需要显示的信息
    const [offtaskDescDlg, setOfftaskDescDlg] = useState(false);//记录线下任务对话框是否显示的标识
    const [offtaskDescArr, setOfftaskDescArr] = useState({});//记录线下任务对话框中需要显示的信息
    const [questionnaireId, setQuestionnaireId] = useState("");//记录打开的问卷任务id
    const [resutlModal, setResutlModal] = useState(false);//问卷详情对话框的显示
    const [questionnairePro, setQuestionnairePro] = useState({});//问卷详细信息的数据参数
    const [needPrompt, setNeedPrompt] = useState(true);//标识页面退出是否需要判断
    const [taskSigncDlg, setTaskSigncDlg] = useState(false);//记录签名对话框的标识
    const [taskSignDescDlg, setTaskSignDescDlg] = useState(false);//记录签名对话框内容标识
    const [taskListDetailDlg, setTaskListDetailDlg] = useState(false);//记录任务列表详情的标识
    const [taskListDetailDescDlg, setTaskListDetailDescDlg] = useState("");//记录任务列表详情内容标识
    const [reportInfo, setReportinfo] = useState({});//考试报告相关参数  {examinationReportid} canlookanswer={canlookanswer} canlookscore={canlookscore} 
    const [taskDetailInfo, setTaskDetailInfo] = useState({});//任务相关参数
    const [height, setHeight] = useState(document.documentElement.clientHeight);
    useEffect(() => {
        // ! 正式环境和本地环境不同。本地环境需要减去底部tab的高度
        let diffHeight = 0;

        if (document.querySelector(".am-tabs-tab-bar-wrap")) {
            diffHeight += document.querySelector(".am-tabs-tab-bar-wrap").offsetHeight;
        }
        if (document.querySelector(".overRate")) {
            diffHeight += document.querySelector(".overRate").offsetHeight + 20;
        }
        if (document.querySelector(".list-title")) {
            diffHeight += document.querySelector(".list-title").offsetHeight + 20;
        }
        if (document.querySelector(".course-content")) {
            const height = document.querySelector(".course-content").offsetHeight - diffHeight;
            setHeight(height)
        }


    }, [setHeight, status])

    useEffect(() => {

        let ntaskstatus = {};

        //递归遍历各个任务
        const recuiseTask = (task) => {

            if (task.type !== 'taskblock') {//任务
                let tstatus = getTaskStatus(task);//任务状态
                ntaskstatus = { ...ntaskstatus, [task.id]: tstatus };
            }

            if (task.childTasklist) {
                for (let i = 0; i < task.childTasklist.length; i++) {
                    recuiseTask(task.childTasklist[i]);
                }
            }
        }


        if (data && data.tasks) {
            for (let i = 0; i < data.tasks.length; i++) {
                recuiseTask(data.tasks[i]);
            }

            setTaskstatus(ntaskstatus)
        }

    }, [data])


    let taskNo = 0;//任务标号
    let ctaskNo = 0;//目录中的任务标号

    //获取当前任务的状态 处理状态 0 未开始 1 未完成 2 待批阅 3已完成 4  已结束 
    const getTaskStatus = (task) => {

        let taskStatusCode = "status_0";
        if (task.finishType + "" === "2") {

            let today = new Date();
            let start = stringToDate(task.start);
            let end = stringToDate(task.end);

            end = stringToDate(getNextDate(end));	//结束日期转化为第二天的时间,解决设置任务的结束时间为当天，任务已结束的问题      

            if (start > today) {
                taskStatusCode = "status_0";
            }
            if (end < today) {
                taskStatusCode = "status_4";
            }
            if (today >= start && today <= end) {
                let process = "" + task.process;
                if (process === "0") {
                    taskStatusCode = "status_1"
                }
                if (process === "100") {
                    taskStatusCode = "status_3"
                }
                if (process === "100" && task.hasMarked === false) {
                    taskStatusCode = "status_2"
                }
                if (process === "100" && (IsNull(task.hasMarked) || task.hasMarked) && task.needSignPic) {
                    taskStatusCode = "status_needsign"
                }
            }
        } else {
            let process = "" + task.process;
            if (process === "0") {
                taskStatusCode = "status_1"
            }
            if (process === "100") {
                taskStatusCode = "status_3"
            }
            if (process === "100" && task.hasMarked === false) {
                taskStatusCode = "status_2"
            }
            if (process === "100" && (IsNull(task.hasMarked) || task.hasMarked) && task.needSignPic) {
                taskStatusCode = "status_needsign"
            }
            // 判断整体任务的开始时间和结束时间
            if (data.start) {
                let today = new Date();
                let start = stringToDate(data.start);
                if (start > today) {
                    taskStatusCode = "status_0";
                }
            }
            //判断课程的整体时间,对状态做一次矫正
            if (data.end) {
                let today = new Date();
                let end = stringToDate(data.end);
                //end = stringToDate(getNextDate(end));	//结束日期转化为第二天的时间,解决设置任务的结束时间为当天，任务已结束的问题
                if (taskStatusCode === "status_0" || taskStatusCode === "status_1") {
                    if (today > end) {
                        taskStatusCode = "status_4"
                    }
                }
            }
        }
        if (task.needfinishPerTask === "1") {
            if (taskStatusCode === "status_1") {
                taskStatusCode = "status_5";
            }
        }
        return taskStatusCode;
    }

    //获取任务状态对应的文字描述 0 未开始 1 未完成 2 待批阅 3已完成 4  已结束 
    const getStatusText = (status) => {

        if (status === "status_0") {
            return intl.formatMessage({ id: 'train.unstart' });
        } else if (status === "status_1") {
            return intl.formatMessage({ id: 'label.unfinished' });
        } else if (status === "status_2") {
            return intl.formatMessage({ id: 'course.waitReview' });
        } else if (status === "status_3") {
            return intl.formatMessage({ id: 'label.finished' });
        } else if (status === "status_4") {
            return intl.formatMessage({ id: 'train.end' });
        } else if (status === "status_needsign") {
            return intl.formatMessage({ id: 'course.waitSignAgain' });
        } else if (status === "status_5") {
            return intl.formatMessage({ id: 'course.plzDoPre' });
        } else {
            return "";
        }

    }

    const innnerFuncState = (task) => {

        const { id, type, url, name, minviewtime, paperId, questionnaireid, answerid, needsign, itemId,canSwitch, switchTime,canSnap,snapTime,checkOnlineTime,canCheckOnline,checkOnlinePermission} = task;

        let cstatus = taskstatus[id];
        setTaskDetailInfo({
            taskid: id,
            taskSrc: url,
            taskTitle: name,
            taskLearningTime: minviewtime,
            paperData: { paperId: paperId, id: id },
            questionnaireId: questionnaireid,
            isCompleteTask: data.isclose ? true : cstatus !== 'status_1' && (type === 'wordtask' || type === 'videotask' ||type === 'scormtask') ? true : false,
            taskType: type,
            needsign: needsign,
            answerid: answerid,
            itemId: itemId,
            canSwitch:canSwitch ==='1',
            switchTime:switchTime,
            canSnap:canSnap,
            snapTime:snapTime,
            canCheckOnline:canCheckOnline,
            checkOnlineTime:checkOnlineTime,
            checkOnlinePermission:checkOnlinePermission
        })

        changeSlider(false, 'CourseTaskDetail');
    }

    //进入任务
    const enterTask = (task) => {

        const { id, type, url, name, minviewtime, paperId, questionnaireid, answerid, needsign, fileList, canSwitch, switchTime, canSnap,snapTime,canCheckOnline,checkOnlinePermission,checkOnlineTime,itemId} = task;

        const innerFunc = async () => {

            let status = taskstatus[id];//获取当前任务的状态
            //未完成状态和补考的考试可以进入，其他已完成状态查看详情



            if (status === 'status_4') {
                if (data.isclose) {
                    ToastFunc({ content: intl.formatMessage({ id: 'tip.courseclose' }) }); 
                    return;
                }
                ToastFunc({ content: intl.formatMessage({ id: 'tip.taskend' }) });
                return
            }


            if (status === 'status_5') {

                ToastFunc({ content: intl.formatMessage({ id: 'course.plzDoPre' }) });
                return;
            }

            if (status === 'status_1' || type === 'wordtask' || type === 'videotask'||type === 'scormtask') {

                /*
                    "examinationtask" : "考试"
                    "execisetask" : "练习"
                    "scormtask" : "SCR"
                    "wordtask" : "文档"
                    "videotask" : "视频"
                    "Questionnairetask" : "问卷"
                    "offlinetask" : "线下"
                    "virtualtask" : "半实物"
                    "simtraintask" : "仿真"
                    "trainPanoTask": "实训"
                */
                if (type === 'trainPanoTask' || type === 'examinationtask' || type === 'execisetask' || type === 'wordtask' || type === 'videotask' || type === 'Questionnairetask' ||type === 'scormtask') {


                    if (data.isclose) {//课程已结案 则无法考试、练习、问卷。但文档、视频、scorm课件可查看

                        if (type === 'examinationtask' || type === 'execisetask' || type === 'Questionnairetask') {
                            ToastFunc({ content: intl.formatMessage({ id: 'tip.courseclose' }) })

                        } else {
                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.courseEndIfDetail' }), [{
                                text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {

                                }
                            }, {
                                text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
                                    innnerFuncState(task);
                                }
                            }
                            ]);
                        }
                        return;

                    }

                    //考试任务前判断考试是否异常
                    let param = {
                        paperId: paperId,
                        type: "forCourse",
                        parentId: id,
                        rootId: id,
                    }

                    if (type === 'examinationtask') {
                        startupBeforExamination(param).then((res) => {

                            if (res.data.result !== "success") {
                                ToastFunc({ content: res.data.param, duration: 3 });
                                return;
                            } else {
                                innnerFuncState(task);
                            }
                        });
                    } else if(type === 'trainPanoTask'){
                        let panoRes = await post('/trainPano/panoPractice/getPanoScene', {id: task.panoramicTrainid, name: ''})
                        if(panoRes.data.data && panoRes.data.data.length>0){
                            props.history.push({
                                pathname: `/myTrain/${task.panoramicTrainid}/${panoRes.data.data[0].id}/myTrain/${task.id}`,
                                params: {
                                    title:task.panoramicTrainName,
                                    backUrl:props.location.pathname,
                                    type: 'center'
                                }
                            })
                        }
                        
                    }else {

                        if (type === 'videotask') {
                            if (status === 'status_1') {//视频任务弹出列表



                                if (fileList && fileList.length === 1) {//只有一个视频时直接打开视频文件

                                    let videoData = { itemId: fileList[0].id, url: url + fileList[0].filePath };
                                    let parames = { ...task, ...videoData };
                                    innnerFuncState(parames);

                                } else {
                                    setTaskListDetailDescDlg({
                                        items: fileList,
                                        url: url,
                                        currentTask: task,
                                    });
                                    setTaskListDetailDlg(true);
                                }
                            } else {

                                if (fileList && fileList.length === 1) {//只有一个视频时直接打开视频文件

                                    let videoData = { itemId: fileList[0].id, url: url + fileList[0].filePath };
                                    let parames = { ...task, ...videoData };
                                    innnerFuncState(parames);

                                } else {
                                    setTaskListDetailDescDlg({
                                        items: fileList,
                                        url: url,
                                        currentTask: task,
                                        itemId:itemId,
                                    });
                                    setTaskListDetailDlg(true);
                                }

                            }
                        } else {
                            innnerFuncState(task);
                        }
                    }
                } else {
                    if (type === 'offlinetask') {
                        ToastFunc({ content: intl.formatMessage({ id: 'tip.offlineing' })});
                    } else {
                        ToastFunc({ content: intl.formatMessage({ id: 'tip.missionTypeUnsup' }) });

                    }
                }

            } else if (status === 'status_3' || status === 'status_needsign') {//已完成或待补签
                switch (type) {
                    case "examinationtask": {
                        const openExamationReport = () => {
                            setTaskDetailInfo({
                                reportInfo: {
                                    examinationReportid: task.examinationReportid,
                                    canlookanswer: task.canlookanswer,
                                    canlookscore: task.canlookscore
                                },
                                taskid: id,
                                taskType: "ViewExaminationReport",
                                tasksrc: url,
                                taskTitle: name,
                                taskLearningTime: minviewtime
                            });
                            changeSlider(false, 'CourseTaskDetail');
                        }


                        if (data.isclose) {//课程已结案 则无法考试、练习、问卷，文档和视频可查看

                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.courseEndIfDetail' }), [{
                                text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {

                                }
                            }, {
                                text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {

                                    openExamationReport();
                                }
                            }
                            ]);
                            return;
                        }



                        //已完成的考试，再次点击时的操作课程时可能要补考或者是查看考试详情
                        if (task.caninto === '1') {//判断是否能补考

                            Modal.alert(intl.formatMessage({ id: 'label.oper' }), intl.formatMessage({ id: 'tip.compeleteExamSelectOpr' }), [{
                                text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {

                                }
                            }, {
                                text: intl.formatMessage({ id: 'btn.viewDetail' }), onPress: () => {
                                    openExamationReport();
                                }
                            }, {
                                text:intl.formatMessage({ id: 'course.reExam' }), onPress: () => {
                                    console.log('补考');
                                    setTaskDetailInfo({
                                        taskid: id,
                                        taskType: type,
                                        tasksrc: url,
                                        taskTitle: name,
                                        taskLearningTime: minviewtime,
                                        paperData: { paperId: paperId, id: id },
                                        needsign: needsign,
                                        answerid: answerid,
                                        canSwitch:canSwitch ==='1',
                                        switchTime:switchTime,
                                        canSnap:canSnap,
                                        snapTime:snapTime,
                                        canCheckOnline:canCheckOnline === '1',
                                        checkOnlineTime:checkOnlineTime,
                                        checkOnlinePermission:checkOnlinePermission
                                    });

                                    changeSlider(false, 'CourseTaskDetail');
                                }
                            }]);

                        } else {

                            setTaskDetailInfo({
                                reportInfo: {
                                    examinationReportid: task.examinationReportid,
                                    canlookanswer: task.canlookanswer,
                                    canlookscore: task.canlookscore
                                },
                                taskid: id,
                                taskType: "ViewExaminationReport",
                                tasksrc: url,
                                taskTitle: name,
                                taskLearningTime: minviewtime
                            });
                            changeSlider(false, 'CourseTaskDetail');

                        }

                        break;
                    }
                    case "Questionnairetask": {
                        //打开问卷详情
                        const openQuestionnairetask = () => {
                            let config = {
                                id: questionnaireid,
                                answerid: answerid,
                                memid: getEmployeeId(),
                                refresh: () => { }
                            };
                            setQuestionnairePro(config);
                            setResutlModal(true);
                        }

                        if (data.isclose) {//课程已结案 则无法考试、练习、问卷，文档和视频可查看

                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.courseEndIfDetail' }), [{
                                text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {

                                }
                            }, {
                                text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
                                    openQuestionnairetask()
                                }
                            }
                            ]);
                            return;
                        }

                        openQuestionnairetask();
                        break;
                    }

                    case "execisetask": {
                        const openExecisetask = () => {
                            setTaskDetailInfo({
                                reportInfo: {
                                    examinationReportid: task.examinationReportid,
                                    canlookanswer: "1",
                                    canlookscore: "1"
                                },
                                taskid: id,
                                taskType: "ViewExaminationReport",
                                tasksrc: url,
                                taskTitle: name,
                                taskLearningTime: minviewtime
                            });
                            changeSlider(false, 'CourseTaskDetail');
                        }


                        // 打开练习详情
                        if (data.isclose) {//课程已结案 则无法考试、练习、问卷，文档和视频可查看

                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.courseEndIfDetail' }), [{
                                text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {

                                }
                            }, {
                                text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {

                                    openExecisetask()
                                }
                            }
                            ]);
                            return;
                        }

                        openExecisetask();
                        break;
                    }

                    case "simtraintask": {

                        if (data.isclose) {

                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.courseEndIfDetail' }), [{
                                text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {

                                }
                            }, {
                                text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {

                                    taskDesc(task);
                                }
                            }
                            ]);
                            return;
                        }

                        taskDesc(task)
                        break;
                    }

                    case "virtualtask": {
                        if (data.isclose) {
                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.courseEndIfDetail' }), [{
                                text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {

                                }
                            }, {
                                text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {

                                    taskDesc(task);
                                }
                            }
                            ]);
                            return;
                        }
                        taskDesc(task)
                        break;
                    }

                    case "offlinetask": {
                        if (data.isclose) {

                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.courseEndIfDetail' }), [{
                                text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {

                                }
                            }, {
                                text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {

                                    offonlineTaskDesc(task);
                                }
                            }
                            ]);
                            return;
                        }
                        offonlineTaskDesc(task)
                        break;
                    }

                    default: { break; }
                }

            } else if (status === 'status_0') {
                if (data.isclose) {
                    ToastFunc({ content: intl.formatMessage({ id: 'tip.courseclose' }) });
                    return;
                }
                ToastFunc({ content: intl.formatMessage({ id: 'tip.missionNotStart' }) });

            } else if (status === 'status_2') {
                if (data.isclose) {
                    ToastFunc({ content: intl.formatMessage({ id: 'tip.courseclose' }) });
                    return;
                }
                ToastFunc({ content: intl.formatMessage({ id: 'tip.missionUnreview' }) });

            }
        }

        if (drawershow === "CourseTaskDetail" && taskDetailInfo.taskid === id) {//考试详情内同一个任务不做切换
            return;
        }

        if (drawershow === "CourseTaskDetail" && taskDetailInfo.taskid) {//在任务详情中进行任务切换，切换前给出提示

            let mes = intl.formatMessage({ id: 'tip.ifExitCurMission' });
            Modal.alert(intl.formatMessage({ id: 'label.tip' }), mes,
                [
                    {
                        text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {
                            return;
                        }
                    },
                    {
                        text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
                            if (taskDetailInfo.taskType === 'examinationtask') {
                                //    ToastFunc({content:"退出考试任务"});
                            }

                            innerFunc();
                        }
                    }
                ]);

        } else {
            innerFunc();
        }
    }

    //半实物仿真和仿真实训完成情况的任务描述
    const taskDesc = (task) => {

        let passScore = task.passRate / 100 * task.allScore;
        if (passScore > 0) {
            passScore = passScore.toFixed(1);
        }

        let testStatusText = task.currentScore >= passScore ? getLanguage("auto_1796") : getLanguage("auto_1797");

        setTaskDescArr({
            tname: task.name,
            tprofile: task.profile,
            toverTime: task.overTime,
            tallScore: task.allScore,
            passScore: passScore,
            tcurrentScore: task.currentScore !== null && task.currentScore !== "" ? !isNaN(parseFloat(task.currentScore)) ? parseFloat(task.currentScore).toFixed(1) : task.currentScore : "",
            testStatusText: testStatusText,
            detailOperation: task.detailOperation
        });
        setTaskDescDlg(true);
    }

    //线下任务的描述
    const offonlineTaskDesc = (data) => {

        let passScore = 0;//及格分
        if (data.rank === 0) {
            passScore = data.passRate / 100 * data.allScore;
            if (passScore > 0) {
                passScore = passScore.toFixed(1);
            }
        }
        let isPass = data.isPass ? data.isPass : false;
        let testStatusText = isPass ? getLanguage("auto_1796") : getLanguage("auto_1797");

        setOfftaskDescArr({
            rank: data.rank,
            tname: data.name,
            tprofile: data.profile,
            toverTime: data.overTime,
            tallScore: data.allScore,
            passScore: passScore,
            tcurrentScore: data.currentScore ? !isNaN(parseFloat(data.currentScore)) ? parseFloat(data.currentScore).toFixed(1) : data.currentScore : "",
            testStatusText: testStatusText
        });
        setOfftaskDescDlg(true);
    }


    //进入任务问答
    const enterTaskQuestions = (id, type) => {
        setTaskid(id);
        changeSlider(false, 'QuestionsDetail');
    }

    //进入任务笔记
    const enterTaskNotes = (id, type) => {
        setTaskid(id);
        changeSlider(false, 'NoteDetail');
    }

    //获取目录
    const getTaskCatalogue = (current) => {
        ctaskNo = 0;
        return <div className="chapterCatalog" key="chapterCatalogList" style={{ pointerEvents: 'all' }}>
            {
                data.tasks ? data.tasks.map((e, i) => {
                    return getTaskCatalogueDetail(e,current)
                }) : ""
            }
        </div>
    }


    //进入任务签名对话框
    const enterTaskSign = (task) => {

        setTaskSignDescDlg({
            answerid: task.answerid,
            taskTitle: task.name,
        })
        setTaskSigncDlg(true);

    }


    //设置抽屉状态
    const changeSlider = (open, target) => {
        setSlideropen(open);
        setDrawershow(target);
    }

    //获取任务类型的文本内容
    const taskTpyeDetail = (type) => {
        switch (type) {
            case "examinationtask": {
                return intl.formatMessage({ id: 'main.exam' });
            }
            case "execisetask": {
                return intl.formatMessage({ id: 'practice.practice' });
            }
            case "scormtask": {
                return "SCR";
            }
            case "wordtask": {
                return intl.formatMessage({ id: 'course.word' });
            }
            case "videotask": {
                return intl.formatMessage({ id: 'course.video' });
            }
            case "Questionnairetask": {
                return intl.formatMessage({ id: 'main.questionaire' });
            }
            case "offlinetask": {
                return intl.formatMessage({ id: 'course.offLine' });
            }
            case "virtualtask": {
                return intl.formatMessage({ id: 'course.halfReal' });
            }
            case "simtraintask": {
                return intl.formatMessage({ id: 'course.sim' });
            }
            default: {
                return "";

            }
        }

    }

    //获取目录任务标签
    const getTaskCatalogueDetail = (task,current) => {

        if (task.type === 'taskblock') {
            ctaskNo = 0;
            return (
                <div className="chapterCataloagitem" key={`Cataloagliblock_${task.id}`}>
                    <div className="chapterCataloagname" key={task.id}>{task.name}</div>
                    <div className="Cataloagtask-list" key={`Cataloagli_task_block_${task.id}`}>
                        {
                            task.childTasklist ? task.childTasklist.map((e, i) => {
                                return getTaskCatalogueDetail(e);
                            }) : {}
                        }

                    </div>
                </div>
            )
        } else {
            return (<List className="Cataloaglist-item" key={`Cataloagli_${task.id}`} onClick={() => { if (!canClick(classHasin || data.hasin)) { return; }; enterTask(task) }} >
                <div className="Cataloagtask-title li-tema" key={`Cataloagtask-title_${task.id}`}  >
                    <div className={`CataloagbgImage_${task.type} ${task.id ===current ?`current_${task.type}`:null}`} key={`Cataloagtbg_${task.id}`}>{taskTpyeDetail(task.type)}</div>
                    <div className={ task.id ===current ?'current_cataloagcont':'Cataloagcont'} key={`Cataloagtcont_${task.id}`}><FormattedMessage id="course.task" />{++ctaskNo}：{task.name}</div>
                </div>
                <div className="Cataloagtask-notes li-tema" key={`Cataloagtask-notes_${task.id}`} >
                    <div className={task.id ===current ?'current_Cataloagtask-notes-date':"Cataloagtask-notes-date"} >{task.startTime || task.endTime ? `${task.startTime}~${task.endTime}` : ""}</div></div>
            </List>)
        }
    }


    const [popovervisiable, setPopovervisiable] = useState({});//任务id和对应的可见性

    //处理Popover选择状态
    const handlePopoverSelect = (opt, id) => {
        setPopovervisiable({ ...popovervisiable, id: false })
        if (opt.props.value === 'delComment') {//删除
            deleteComment(id)
        }
    }

    //处理Popover选择状态
    const handlePopoverChange = (visiable, id) => {
        setPopovervisiable({ ...popovervisiable, id: visiable })
    }



    //获取任务标签
    const getTask = (task) => {

        if (task.type === 'taskblock') {

            taskNo = 0;//初始化任务编号
            return (
                <div className="chapteritem" key={`liblock_${task.id}`}>
                    <div className="chapter-name" key={task.id}>{task.name}</div>
                    <div className="task-list" key={`li_task_block_${task.id}`}>
                        {

                            task.childTasklist ? task.childTasklist.map((e, i) => {
                                return getTask(e);
                            }) : {}
                        }

                    </div>
                </div>
            )
        } else {
            return (<Card key={`Card_${task.id}`}><Card.Body className="list-item" key={`li_${task.id}`} onClick={() => { if (!canClick(classHasin || data.hasin)) { return; }; enterTask(task) }} >
                <div className="task-title li-tema" key={`task-title_${task.id}`}  >
                    <div className={`bgImage_${task.type}`} key={`tbg_${task.id}`}></div>
                    <div className="cont" key={`tcont_${task.id}`}><FormattedMessage id="course.task" />{++taskNo}：{task.name}</div>
                </div>

                <div className="task-content li-tema" key={`task-content_${task.id}`}  >{task.profile}</div>
                <div className="task-notes li-tema" key={`task-notes_${task.id}`} ><div className="task-notes-time" key={`task-notes-time_${task.id}`} ><FormattedMessage id="course.leaskLearn" />：{task.minviewtime}<FormattedMessage id="course.min" /></div>
                    <div className="task-notes-date" >{task.startTime || task.endTime ? `${task.startTime}~${task.endTime}` : ""}</div></div>
                <div className="task-state li-tema" key={`task-state_${task.id}`}>
                    <div className="task-state-left " key={`task-state-left_${task.id}`}>{getStatusText(taskstatus[task.id])}</div>
                    <div className="task-state-opr" key={`task-state_opr_${task.id}`}>
                        <div className="task-state-div" key={`task-state_div_${task.id}`}>
                            <div className="task-title-questions" key={`task-title-questions_${task.id}`} onClick={(e) => { e.stopPropagation(); if (!canClick(classHasin || data.hasin)) { return; }; enterTaskQuestions(task.id, task.type) }}>
                                <div className="bgImage" key={`task-tins_bgimge_${task.id}`}></div>
                                <div className="cont" key={`task-scont_opr_${task.id}`}><FormattedMessage id="course.qa" /></div>
                            </div>
                            <div className="task-title-notes" key={`task-state_opr_${task.id}`} onClick={(e) => { e.stopPropagation(); if (!canClick(classHasin || data.hasin)) { return; }; enterTaskNotes(task.id, task.type) }}>
                                <div className="bgImage" key={`task-tinss_bgimge_${task.id}`}></div>
                                <div className="cont" key={`task-statcont_opr_${task.id}`}><FormattedMessage id="course.record" /></div>
                            </div>

                            {taskstatus[task.id] === "status_needsign" ?
                                <div className="task-title-sign" key={`task-sign_opr_${task.id}`} onClick={(e) => {
                                    e.stopPropagation();
                                    if (!canClick(classHasin || data.hasin)) { return; };
                                    enterTaskSign(task);
                                }
                                }>
                                    <div className="bgImage" key={`task-tin_sign_bgimge_${task.id}`}></div>
                                    <div className="cont" key={`task-statcont_opr_${task.id}`}><FormattedMessage id="course.reSign" /></div>
                                </div>
                                : ""
                            }

                        </div>
                    </div>
                </div>
            </Card.Body></Card>)
        }
    }

    //删除评论
    const deleteComment = (targetId) => {
        Modal.alert(intl.formatMessage({ id: 'btn.delete' }), intl.formatMessage({ id: 'tip.confirmDel' }),
            [
                { text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => { console.log("cancel") } },
                {
                    text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
                        deleteCourseOverallComment(targetId).then((data) => {
                            if (data.data.result === "success") {
                                onRefresh();
                            }
                        });
                    }
                }
            ]);
    }

    const setMark = (title = "", content = "", markid = "") => {
        setMarktitle(title);
        setMarkcontent(content);
        setMarkid(markid);
    }

    const setQuestion = (title = "", content = "", qid = "") => {

        setQuestiontitle(title);
        setQuestioncontent(content);
        setQuestionid(qid);
    }


    //跳转到当前页面
    const toCurrentPage = () => {
        props.history.push({
            pathname: `/coursedetail/${courseId}`,
            params: {
                title: courseTitle,
                callBack: () => { leftMenuBack() },
                backUrl: `/center`
            }
        })
    }

    //判断是否可点击
    const canClick = (canIn) => {
        if (!canIn) {
            ToastFunc({ type: "info", content: intl.formatMessage({ id: 'tip.jointoLearn' }) });

        }
        return canIn;

    }


    const sider = status === "success" ? data !== null ? (<div className="courseDetailPage" >
        <div style={{backgroundColor:"#fff"}}>
            <SafeArea position='top' />
        </div>
        <div className="mycourseHeader">{headerRender()} </div>
        <div className="mycourseCont">
            <div className="course-msg">
                <div className="course-title msgPlug c-omit">{data.name}{data.isclose ? <span style={{ color: "red" }}>（<FormattedMessage id="label.close" />）</span> : ""}</div>
                <div className="course-remark msgPlug c-omit3">{data.goal}</div>
                <div className="course-note msgPlug  ">

                    <span className="course-credit " ><FormattedMessage id="label.credit" />：{data.score}<FormattedMessage id="unit.score" /></span>
                    <span>|</span>
                    <span className="course-time  ">
                        {(data.start === null || data.start === "") && (data.end === null || data.end === "") ? intl.formatMessage({ id: 'label.noTime' }):
                            `${data.start ? data.start : intl.formatMessage({ id: 'course.startNolimit' })}~${data.end ? data.end : intl.formatMessage({ id: 'course.endNolimit' })}`}
                    </span>
                </div>
                <div className=" course-entercourse">{
                    classHasin || data.hasin ? <Button className="course-been-enter-btn" size="small"><FormattedMessage id="label.hasJoin" /></Button> : 
                    (classHasapply || data.hasapply ? <Button className="course-been-enter-btn" size="small"><FormattedMessage id="label.audit" /></Button> :  <Button className="course-enterbtn" size="small" onClick={() => { changeSlider(false, 'ApplyAddCourseTableUserControl') }}><FormattedMessage id="course.joinCourse" /></Button>)
                }
                </div>
            </div>
            <div className="course-content">

                <div className="tabsWrap">
                    <Tabs tabs={tabs} initialPage={0} animated={false} useOnPan={false} swipeable={false}>
                        <div className="chapterList" key="courseDetailList" style={{ pointerEvents: 'all' }}>

                            {
                                data.tasks ? data.tasks.map((e, i) => {
                                    return getTask(e)
                                }) : ""
                            }


                        </div>
                        <div className="courseEvaluteList" style={{ pointerEvents: 'all' }}>
                            {
                                data.process !== undefined && data.process >= 100 && data.hasComment !== undefined && data.hasComment === false ?
                                <div className="overRate">        
                                    <Button className="rateBtn" onClick={() => { if (!canClick(classHasin || data.hasin)) { return; }; changeSlider(false, 'Comment') }}><FormattedMessage id="course.toCommment" /></Button>    
                                </div>:''
                            }
                            
                        
                            {/* <Comment data={data} deleteComment={deleteComment} canEdit={false} />  */}
                            
                            <Comment deleteComment={deleteComment} courseId={courseId} data={data} canEdit={false}/> 
                        </div>
                    </Tabs>
                </div>


            </div>
        </div>
        <Modal className="modal-taskdesc-dlg"
            popup={true}
            visible={taskDescDlg}
            closable={false}
            onClose={() => { setTaskDescDlg(false); console.log("关闭窗口") }}
            animationType="slide-up"
            afterClose={() => { }}
        >
            <List renderHeader={() => <div style={{ fontSize: '16pt' }}><FormattedMessage id="course.missionDetail" /></div>} className="popup-list">
                <List.Item>
                    <InputItem value={taskDescArr.tname} editable={false}><FormattedMessage id="course.missionName" /></InputItem>
                </List.Item>
                {taskDescArr.profile ?
                    <List.Item>
                        <InputItem value={taskDescArr.tprofile} editable={false}><FormattedMessage id="course.missionDesc" /></InputItem>
                    </List.Item> : ""
                }
                {taskDescArr.toverTime ?
                    <List.Item>
                        <InputItem value={taskDescArr.toverTime} editable={false}><FormattedMessage id="label.finishTime" /></InputItem>
                    </List.Item> : ""
                }
                <List.Item>
                    <InputItem value={'' + taskDescArr.tallScore} defaultValue="0" editable={false}><FormattedMessage id="label.totalScore" /></InputItem>
                </List.Item>
                <List.Item>
                    <InputItem value={'' + taskDescArr.passScore} defaultValue="0" editable={false}><FormattedMessage id="label.passScore2" /></InputItem>
                </List.Item>
                <List.Item>
                    <InputItem value={'' + taskDescArr.tcurrentScore} defaultValue="0" editable={false}><FormattedMessage id="label.owerScore" /></InputItem>
                </List.Item>
                <List.Item>
                    <InputItem value={taskDescArr.testStatusText} editable={false}><FormattedMessage id="label.status" /></InputItem>
                </List.Item>
                <List.Item>
                    <TextareaItem
                        title={intl.formatMessage({ id: 'course.stepEach' })}
                        autoHeight={true}
                        value={taskDescArr.detailOperation}
                        editable={false} />
                </List.Item>
            </List>
        </Modal>
        <Modal className="modal-offonlineTaskDesc-dlg"
            popup
            visible={offtaskDescDlg}
            closable={false}
            onClose={() => { setOfftaskDescDlg(false); console.log("关闭窗口") }}
            animationType="slide-up"
            afterClose={() => { }}
        >
            <List renderHeader={() => <div style={{ fontSize: '16pt' }}><FormattedMessage id="course.missionDetail" /></div>} className="popup-list">
                <List.Item>
                    <InputItem value={offtaskDescArr.tname} editable={false}><FormattedMessage id="course.missionName" /></InputItem>
                </List.Item>
                {offtaskDescArr.profile ?
                    <List.Item>
                        <InputItem value={offtaskDescArr.tprofile} editable={false}><FormattedMessage id="course.missionDesc" /></InputItem>
                    </List.Item> : ""
                }
                {offtaskDescArr.toverTime ?
                    <List.Item>
                        <InputItem value={offtaskDescArr.toverTime} editable={false}><FormattedMessage id="label.finishTime" /></InputItem>
                    </List.Item> : ""
                }
                {
                    offtaskDescArr.rank === 0 ?
                        <List.Item>
                            <InputItem value={'' + offtaskDescArr.tallScore} defaultValue="0" editable={false}><FormattedMessage id="label.totalScore" /></InputItem>
                        </List.Item>
                        : ""
                }
                {
                    offtaskDescArr.rank === 0 ?
                        <List.Item>
                            <InputItem value={'' + offtaskDescArr.passScore} defaultValue="0" editable={false}><FormattedMessage id="label.passScore2" /></InputItem>
                        </List.Item>
                        : ""
                }
                <List.Item>
                    <InputItem value={'' + offtaskDescArr.tcurrentScore} defaultValue="0" editable={false}>{getLanguage('z_0058') + '/' + getLanguage('auto_1743')}</InputItem>
                </List.Item>
                <List.Item>
                    <InputItem value={offtaskDescArr.testStatusText} editable={false}><FormattedMessage id="label.status" /></InputItem>
                </List.Item>
            </List>
        </Modal>
        <Modal
            className="startModal"
            style={{ maxHeight: "100%" }}
            popup
            visible={resutlModal}
            onClose={() => { console.log("关闭窗口"); }}
            animationType="slide-up"
            afterClose={() => { }}
            title={""}>
            {
                <div style={{ height: "100%" }}>
                    {/* 结果查看 */}
                    <QuestionNaireResult config={{ ...questionnairePro, goBack: () => setResutlModal(false) }}></QuestionNaireResult>
                </div>

            }
        </Modal>
    </div>
    ) : <StatusBox status={"null"} size={"sm"} /> : <StatusBox status={status} size={"sm"} />;


    const leftMenuBack = () => {

        window.history.back(-1);

        // if (!props.location.params) {
        //     window.history.back(-1);
        //     return;
        // }

        // const { callBack ,backUrl } = props.location.params;

        // if (callBack) {
        //     callBack();
        // }else if (backUrl) {
        //     props.history.push(backUrl)
        // }
    }

    // useEffect(()=>{
    //     debugger
    //     let meta=document.createElement('meta');
    //     meta.name="screen-orientation";
    //     meta.content='portrait';
    //     document.getElementsByTagName('head')[0].appendChild(meta);
    // },[])

    const pageRouteBack = {//页面回退方法的配置
        Catalog: () => { changeSlider(true, ''); onRefresh(); },
        Comment: () => { changeSlider(true, ''); onRefresh();  },
        NoteDetail: () => { changeSlider(true, ''); onRefresh(); },
        TaskNote: () => { setDrawershow('NoteDetail') },
        QuestionsDetail: () => { changeSlider(true, ''); onRefresh(); },
        TaskCourseQuesion: () => { setDrawershow('QuestionsDetail') },
        CourseTaskDetail: (obj) => {
            if (taskDetailInfo.taskType !== 'examinationtask' && taskDetailInfo.taskType !== 'execisetask') {//考试和练习类型的任务单独检查是否退出
                let mes = obj === 'timeover' ?intl.formatMessage({ id: 'tip.timesupIfExit' }): obj ==='htm'?intl.formatMessage({ id: 'tip.unsupTypeIfexit' })  : intl.formatMessage({ id: 'tip.ifExitCurMission' });
                Modal.alert(intl.formatMessage({ id: 'label.tip' }), mes,
                    [
                        {
                            text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {

                            }
                        },
                        {
                            text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
                                changeSlider(true, '');
                                onRefresh();
                            }
                        }
                    ]);
            } else {
                changeSlider(true, '');
                onRefresh();
            }





        },
        ApplyAddCourseTableUserControl: () => { changeSlider(true, ''); onRefresh(); },

    }



    return (
        <Fragment>
            <Drawer
                className="myDrawer"
                enableDragHandle
                contentStyle={{ color: "#A6A6A6", textAlign: "center" }}
                position="bottom"
                transitions={false}
                open={slideropen}
                sidebar={sider}
                sidebarStyle={{ backgroundColor: "white" }}
            >
                {drawershow === 'Catalog' ? <Catalog {...props} callBack={() => { pageRouteBack.Catalog() }} getTaskCatalogue={() => getTaskCatalogue()} showable={drawershow === 'Catalog'} /> : ""}
                {drawershow === 'Comment' ? <Comment {...props} callBack={() => { pageRouteBack.Comment() }} courseId={courseId} data={data} canEdit={true} showable={drawershow === 'Comment'} /> : ""}
                {drawershow === 'NoteDetail' ? <NoteDetail  {...props} callBack={() => { pageRouteBack.NoteDetail() }} courseId={courseId} taskId={taskid || taskDetailInfo.taskId} setMark={(title, content, mid) => { setMark(title, content, mid) }} setDrawershow={(target) => { setDrawershow(target) }} showable={drawershow === 'NoteDetail'} /> : ""}
                {drawershow === 'TaskNote' ? <TaskNote {...props} callBack={() => { pageRouteBack.TaskNote() }} courseId={courseId} taskId={taskid || taskDetailInfo.taskId} marktitle={marktitle} markid={markid} markcontent={markcontent} showable={drawershow === 'TaskNote'} /> : ""}
                {drawershow === 'QuestionsDetail' ? <QuestionsDetail  {...props} callBack={() => { pageRouteBack.QuestionsDetail() }} courseId={courseId} taskId={taskid || taskDetailInfo.taskId} setQuestion={(title, content, mid) => { setQuestion(title, content, mid) }} setDrawershow={(target) => { setDrawershow(target) }} showable={drawershow === 'QuestionsDetail'} /> : ""}
                {drawershow === 'TaskCourseQuesion' ? <TaskCourseQuesion {...props} callBack={() => { pageRouteBack.TaskCourseQuesion() }} courseId={courseId} taskId={taskid || taskDetailInfo.taskId} questiontitle={questiontitle} questionid={questionid} questioncontent={questioncontent} showable={drawershow === 'TaskCourseQuesion'} /> : ""}
                {drawershow === 'CourseTaskDetail' ? <CourseTaskDetail {...props} callBack={(val) => { pageRouteBack.CourseTaskDetail(val) }} getTaskCatalogue={() => getTaskCatalogue(taskDetailInfo.taskid)} courseId={courseId} taskId={taskDetailInfo.taskid} taskType={taskDetailInfo.taskType} taskSrc={taskDetailInfo.taskSrc} taskTitle={taskDetailInfo.taskTitle} taskViewTime={taskDetailInfo.taskLearningTime} paperData={taskDetailInfo.paperData} isCompleteTask={taskDetailInfo.isCompleteTask} qid={taskDetailInfo.questionnaireId} reportInfo={taskDetailInfo.reportInfo}
                    needsign={taskDetailInfo.needsign} canSwitch={taskDetailInfo.canSwitch} switchTime={taskDetailInfo.switchTime} canSnap={taskDetailInfo.canSnap} snapTime={taskDetailInfo.snapTime} canCheckOnline={taskDetailInfo.canCheckOnline} checkOnlinePermission={taskDetailInfo.checkOnlinePermission} checkOnlineTime={taskDetailInfo.checkOnlineTime} taskSigncDlg={taskSigncDlg} itemId={taskDetailInfo.itemId} setTaskSigncDlg={setTaskSigncDlg} setTaskSignDescDlg={setTaskSignDescDlg}
                    onRefresh={onRefresh} /> : ""}
                {drawershow === 'ApplyAddCourseTableUserControl' ? <ApplyAddCourseTableUserControl {...props} callBack={() => { pageRouteBack.ApplyAddCourseTableUserControl() }} options={{ mode: 0, tableid: null, callback: () => { pageRouteBack.ApplyAddCourseTableUserControl() }, initdata: { ApplyCourseEmployee: getEmployeeName(), ApplyCourseEmployeeid: getEmployeeId(), ApplyCourse: courseTitle, ApplyCourseid: courseId } }} ></ApplyAddCourseTableUserControl> : ""}

            </Drawer>

            <Modal className="modal-task-sign-dlg"
                popup
                visible={taskSigncDlg}
                closable={true}
                onClose={() => { setTaskSigncDlg(false); }}
                animationType="slide-up"
                afterClose={() => { }}
            >
                <SignatureDetail  {...props} taskName={taskSignDescDlg.taskTitle} callBack={(url) => {

                    console.error("taskSignDescDlg.answerid", taskSignDescDlg.answerid);
                    let params = {
                        signUrl: url,
                        answerid: taskSignDescDlg.answerid,
                    }


                    showLoading();
                    signCourseTask(params).then((data) => {
                        hideLoading();

                        if (data.status === 200 && data.data && data.data.result === "success") {
                            ToastFunc({ content: intl.formatMessage({ id: 'train.signSuc' }) });
                            setTaskSigncDlg(false);
                            onRefresh();

                        } else if (data.data && data.data.result === "Failed") {
                            ToastFunc({ content: data.data.param });
                        } else {
                            Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'train.signFail' }),
                                [
                                    {
                                        text: intl.formatMessage({ id: 'tip.iKnow' }), onPress: () => {
                                            setTaskSigncDlg(false);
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
                                        setTaskSigncDlg(false);

                                    }
                                }
                            ]);

                    })

                }} failCallBack={() => {
                    setTaskSigncDlg(false)
                }} />

            </Modal>

            <Modal className="modal-task-list-detail-dlg"
                popup
                visible={taskListDetailDlg}
                closable={true}
                onClose={() => { setTaskListDetailDlg(false); }}
                animationType="slide-up"
                afterClose={() => { }}
            >
                <TaskListDetail items={taskListDetailDescDlg.items} url={taskListDetailDescDlg.url} itemId={taskListDetailDescDlg.itemId} {...props} callBack={(data) => {

                    let parames = { ...taskListDetailDescDlg.currentTask, ...data };
                    innnerFuncState(parames);
                    setTaskListDetailDlg(false);

                }} />

            </Modal>

            <Prompt
                when={needPrompt}
                message={() => {

                    if (taskSigncDlg) {//签名对话框
                        setTaskSigncDlg(false);
                        return false;
                    }

                    if (taskListDetailDlg) {//任务列表对话框
                        setTaskListDetailDlg(false);
                        return false;
                    }

                    if (drawershow === '') {//没有显示的页面，可直接退出

                        let der = false;

                        if (taskDescDlg) {
                            setTaskDescDlg(false);
                        } else if (offtaskDescDlg) {
                            setOfftaskDescDlg(false);
                        } else if (resutlModal) {
                            setResutlModal(false);
                        } else {
                            der = true;
                            setNeedPrompt(false);
                        }
                        return der;
                    } else {//存在显示的其他页面，需要调用页面的回退函数
                        pageRouteBack[drawershow]();
                        return false;
                    }

                }}
            />
        </Fragment>
    );

}

export default memo(CourseDetail);