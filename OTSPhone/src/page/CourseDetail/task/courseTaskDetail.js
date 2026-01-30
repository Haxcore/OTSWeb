import { Icon, Modal, NavBar } from "antd-mobile";
import { useEffect, useState,useRef } from "react";
import CountTime from "../../../components/CountTime";
import MyFileViwer from "../../../components/FileViewer";
import { ToastFunc } from "../../../util";
import Examing from "../../Examing";
import QuestionNaireDetail from "../../QuestionnaireDetail/starting";
import Catalog from "../Catalog";
import NoteDetail from "../notes/noteDetail";
import QuestionsDetail from "../questions/questionsDetail";
import { getEmployeeId, queryPaperInner, replaceAddressPort, loopPostRequest, PostRequest, updateTaskTempCurrentTime ,getCurrentUserId} from "./../../../util/request.js";
import ExaminationReport from '../../../page/Examination/Report';
import "./ctask.less"
import { memo } from "react";
import { useCallback } from "react";
import { Prompt } from "react-router-dom";
import { hideLoading, showLoading } from "../../../util/Axios";
import { SafeArea} from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';

//考试组件
const ExamingCom = (props) => {
  const intl = useIntl();

  const [examLocation, setExamLocation] = useState({});
  const [init, setInit] = useState(false);
  const [needPrompt, setNeedPrompt] = useState(true);
  const [from_my_custom_modal, set_from_my_custom_modal] = useState(false);
  const [isStartingExam, setIsStartingExam] = useState(false)
  useEffect(() => {
    setIsStartingExam(true);
    showLoading();
    queryPaperInner({ id: props.paperId, type: "forCourse", parentId: props.taskId, rootId: props.rootId }).then((res) => {
      setIsStartingExam(false);
      setNeedPrompt(false);
      hideLoading(false);
      if (res.data && res.data.code !== "timeout") {

        let location = {
          params: {...res.data,canSwitch:props.canSwitch, switchTime:res.data.switchTime||props.switchTime,canSnap:props.canSnap,snapTime:res.data.snapTime||props.snapTime,
            canCheckOnline:props.canCheckOnline,checkOnlineTime:res.data.checkOnlineTime||props.checkOnlineTime,canCheckBack:res.data.canCheckBack},
          config: { id: props.paperId, type: "forCourse", parentId: props.taskId },
          search: props.location.search,
                    
        }
        setExamLocation(location);
        setInit(true)
      }
    });

  }, [])

  return (<div style={{ height: "100%" }}>
    <Prompt
      when={needPrompt}
      message={() => {
        if (!from_my_custom_modal) {

          if (isStartingExam) {//判断是否正在开始考试

            ToastFunc({ content:intl.formatMessage({ id: 'exam.plzWait' }) })

          } else {
            setTimeout(() => {
              set_from_my_custom_modal(true);
              if (props.callBack) {
                props.callBack();
              };
            }, 50);
          }

        }
        return from_my_custom_modal;


      }}
    />
    {init && <Examing  {...props} location={examLocation} showBar={false} callBack={() => { if (props.callBack) { props.callBack() } }} isExecisetask={props.isexecisetask} />}
  </div>);
}

//问卷组件
const QuestionnaireCom = (props) => {

  const { courseid, qid, taskid, needsign, taskName } = props;

  let config = {
    courseid: courseid,
    id: qid,
    taskid: taskid,
    memid: getEmployeeId(),
    needsign: needsign,
    taskName: taskName,
    refresh: () => { }
  };

  return (<div style={{ height: "100%" }} className="startModal">
    <QuestionNaireDetail config={{ ...config, goBack: () => { if (props.callBack) { props.callBack() } }, fromCourse: true }} ></QuestionNaireDetail>
  </div>);
}

//考试报告组件
const ExamReportCom = (props) => {

  const { examinationReportid, canlookanswer, canlookscore, callBack } = props;

  let config = {
    id: examinationReportid,
    extra: {
      "memberId": "",
      "canlookanswer": canlookanswer || "1",
      "canlookscore": canlookscore || "1",
    },
  };

  return (<div style={{ height: "100%" }} className="startModal">
    <ExaminationReport {...props} config={{ ...config, callback: () => { if (callBack) { callBack() } }, fromCourse: true }} ></ExaminationReport>
  </div>);
}


const CourseTaskDetail = (props) => {
  const intl = useIntl();

  const { courseId, taskId, paperData, taskType, taskSrc, callBack, taskTitle, taskViewTime, getTaskCatalogue, isCompleteTask, qid, reportInfo, onRefresh, needsign, taskSigncDlg, setTaskSigncDlg, setTaskSignDescDlg, itemId,canSwitch,switchTime,canSnap,snapTime,canCheckOnline,checkOnlineTime,checkOnlinePermission } = props;

  const [nsrc, setNsrc] = useState("");
  const [nftype, setNftype] = useState("");
  const [showCatlogDlg, setShowCatlogDlg] = useState(false);
  const [showQuestionsDlg, setShowQuestionsDlg] = useState(false);
  const [showNotesDlg, setShowNotesDlg] = useState(false);
  const [orientation, setOrientation] = useState("L");//L表示横屏，P表示竖屏
  const [currentTime, setCurrentTime] = useState(0)//首次进入时上次观看的视频时间 || 文档的页码
  const [consumTime, setConsumTime] = useState(0)//已用时
  const [lastTime, setLastTime] = useState(0)//剩余时间


  useEffect(() => {

    let [src, sgx] = replaceAddressPort(taskSrc);
    setNsrc(src);
    if (sgx) {
      if (sgx === 'pdf') {
        setNftype('pdf');
      } else if (sgx === 'mp4') {//各种视频类型
        setNftype('mp4');
      } else if (sgx === 'webm') {
        setNftype('webm');
      } else if (sgx === 'mov') {
        setNftype('mov');
      }else if (sgx === 'htm') {//scorm课件
        setNftype('htm');
      }else if (sgx === 'html') {//scorm课件
        setNftype('html');
      } else {
        setNftype('');
      }
    }
  }, [taskSrc])


  const headerRender = () => {
    return (<NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {
      checkRouteBack()
    }}
      leftContent={<div className="task-left-title">{taskTitle}</div>}
      rightContent={
        <div className="task-right-content">
          <div className="task-right-question-content" onClick={() => { setShowQuestionsDlg(true) }}></div>
          <div className="task-right-mark-content" onClick={() => { setShowNotesDlg(true) }}></div>
          <div className="task-right-property-content" onClick={() => { setShowCatlogDlg(true) }}></div>
        </div>
      }>
    </NavBar>
    )
  }
  /*
   *  taskblock          章节
     *  examinationtask    考试
     *  offlinetask        线下任务
     *  Questionnairetask  问卷
     *  scormtask          scorm课件
     *  simtraintask       仿真实训
     *  videotask          视频
     *  virtualtask        半实物仿真
     *  wordtask           文档
     * execisetask 练习
  */

  //检查是否退出任务
  const checkRouteBack = () => {

    if (taskType === "examinationtask" || taskType === "execisetask") {

      let mes = intl.formatMessage({ id: 'exam.ifExitCurExam' });
      Modal.alert(intl.formatMessage({ id: 'label.tip' }), mes,
        [
          {
            text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {

            }
          },
          {
            text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
              callBack();
            }
          }
        ]);

    } else {
      callBack();
    }



  }

  const getWorkTaskPage = (page) =>{
    setCurrentTime(page)
  }

  //打开文档任务
  const openFileTask = useCallback((taskType, nsrc) => {

    if (!taskType) {
      return "";
    }

    switch (taskType) {
      case "wordtask": {
        if (!nsrc) {
          return "";
        }
        return (<MyFileViwer key={`${taskId}_MyFileViwer`}
          {...props}
          taskid={taskId}
          getWorkTaskPage={getWorkTaskPage}
          currentTime={currentTime}
          fileType={nftype}
          fileUrl={nsrc}
        />);
      }
      case "videotask": {
        if (!nsrc) {
          return "";
        }
        return (<MyFileViwer key={`${taskId}_MyFileViwer`}
          {...props}
          taskid={taskId}
          currentTime={currentTime}
          fileType={nftype}
          fileUrl={nsrc}
        />);
      }
      case "scormtask": {
        if (!nsrc) {
          return "";
        }
        return (<MyFileViwer key={`${taskId}_MyFileViwer`}
          {...props}
          taskid={taskId}
          fileType={nftype}
          fileUrl={nsrc}
          callBack={callBack}
        />);
      }
      default: {
        return "";
      }
    }
  }, [nsrc, currentTime]);



  //根据任务类型返回对应的显示组件
  const viewComponent = (taskType, nsrc) => {

    if (!taskType) {
      return "";
    }

    switch (taskType) {
      case "wordtask": {
        return openFileTask(taskType, nsrc);
      }

      case "videotask": {
        return openFileTask(taskType, nsrc);
      }

      case "scormtask": {
        return openFileTask(taskType, nsrc);
      }

      case "examinationtask": {
        return (<ExamingCom  {...props} paperId={paperData.paperId} courseid={courseId} taskId={taskId} fromCourse={false} rootId={courseId} callBack={callBack} taskName={taskTitle} needsign={needsign} canSwitch={canSwitch} switchTime={switchTime} canSnap={canSnap} snapTime={snapTime} canCheckOnline={canCheckOnline} checkOnlineTime={checkOnlineTime} />)
      }
      case "execisetask": {
        return (<ExamingCom  {...props} paperId={paperData.paperId} courseid={courseId} taskId={taskId} fromCourse={false} rootId={courseId} isexecisetask={true} callBack={callBack} taskName={taskTitle} needsign={needsign} />)
      }
      case "Questionnairetask": {
        return (<QuestionnaireCom  {...props} courseid={courseId} id={qid} taskid={taskId} callBack={callBack} taskName={taskTitle} needsign={needsign} />)
      }

      case "ViewExaminationReport": {
        return (<ExamReportCom  {...props} {...reportInfo} callBack={callBack} />)
      }

      default: {
        return "";
      }

    }
  }

  const listenEvent = () => {
    let clientWidth = document.documentElement.offsetWidth;
    let clientHeight = document.documentElement.offsetHeight;
    let orientation = clientWidth >= clientHeight ? "P" : "L";
    console.log("listenEvent orientationchange", clientWidth, clientHeight, orientation, window.orientation);
    setOrientation(orientation);
  }

  useEffect(() => {

    let clientWidth = document.documentElement.offsetWidth;
    let clientHeight = document.documentElement.offsetHeight;
    let orientation = clientWidth >= clientHeight ? "L" : "P";
    setOrientation(orientation);
    //添加屏幕的旋转事件
    window.removeEventListener("orientationchange", listenEvent)
    window.addEventListener('orientationchange', listenEvent);
    return () => {
      window.removeEventListener("orientationchange", listenEvent)
    }
  }, [])

  // 获取 课程视频任务等缓存时间
  useEffect(() => {
    let id = itemId ||taskId
    PostRequest("trainWeb/Course/getTaskTempCurrentTime", function (data) {
      if (data.currentTime) {
        setCurrentTime(data.currentTime)
      }
      if(data.remainTime){
        setConsumTime(data.remainTime)
        let time = (taskViewTime*60 - data.remainTime)/60
        setLastTime(time)
      }
    }, {
      "itemid": id
    });
  }, [])


  const postTask = (params) => {

    loopPostRequest("trainWeb/Course/subTask", params, (res) => {

      const data = res.data;
      if (res.status === 200) {
        //成功返回上一步页面
        //判断内部报错与工作流跳出
        if (data.result__code) {
          if (data.result__code === "601" || data.result__code === "602") {

            console.log('内部错误601')

          } else if (data.result__code === "701") {

            console.log('内部错误701')
          } else if (data.result__code === "400") {

            console.log('内部错误400')
          } else {
            console.log('内部错误')
          }
          ToastFunc({ content: data.message });
        } else {
          if (data["result"] === "success") {

            console.log("提交成功");

            if (needsign === "1" && !taskSigncDlg) {//需要签名

              setTaskSignDescDlg({
                answerid: JSON.parse(data.param).answerid,
                taskTitle: taskTitle,
              })
              setTaskSigncDlg(true);



            } else {
              onRefresh();
            }

          }
        }
      }
    });
  }

  //倒计时时结束时自动提交任务
  const submitCourseTask = (taskType) => {
    //videotask 视频  wordtask文档 scormtask课件
    //视频或文档任务时间到时自动提交
    if (taskType === 'videotask' || taskType === 'wordtask' ||taskType === 'scormtask') {
      let params = {
        taskid: taskId,
        courseid: courseId,
        itemId: itemId,
        time:consumTime,
      }
      postTask(params);
      if(taskViewTime !== 0){
        callBack('timeover')
      }
     

    }

  }


  return (<div className="courseTask-detail" >
    <div style={{backgroundColor:"#fff"}}>
        <SafeArea position='top' />
    </div>
    <div className="courseTaskDetailHeader">{headerRender()} </div>

    {
      taskType !== "examinationtask" && taskType !== "Questionnairetask" && taskType !== "execisetask" && taskType !== "ViewExaminationReport" && isCompleteTask !== true ? <div className="courseTaskLearnTime">
        <CountTime {...props} taskType={taskType} finishTime={currentTime} lastTime={lastTime} minViewTime={taskViewTime} consumTime={consumTime} completeView={() => { submitCourseTask(taskType); console.log("学习完成") }} id={taskId} />
      </div> : ""
    }

    <div className="landscape-task-right-content">
      <div className="task-right-question-content" onClick={() => { setShowQuestionsDlg(true) }}></div>
      <div className="task-right-mark-content" onClick={() => { setShowNotesDlg(true) }}></div>
      <div className="task-right-property-content" onClick={() => { setShowCatlogDlg(true) }}></div>
    </div>
    <div className="courseTaskDetailCont">
      {
        viewComponent(taskType, nsrc)
      }
    </div>
    <div className="modal-task">
      <Modal className="modal-catlog-dlg"
        popup
        visible={showCatlogDlg}
        closable={false}
        onClose={() => { setShowCatlogDlg(false); console.log("关闭窗口") }}
        animationType="slide-up"
        afterClose={() => { }}
      >
        <Catalog {...props} getTaskCatalogue={() => getTaskCatalogue()} showBar={false} />
      </Modal>
    </div>
    <div className="modal-task">
      <Modal className="modal-questions-dlg"
        popup
        visible={showQuestionsDlg}
        closable={false}
        onClose={() => { setShowQuestionsDlg(false); console.log("关闭窗口") }}
        animationType="slide-up"
        afterClose={() => { }}
      >
        <QuestionsDetail orientation={orientation} {...props} courseId={courseId} taskId={taskId} setQuestion={(title, content, mid) => { }} setDrawershow={(target) => { }} showable={true} showBar={false} />
      </Modal>
    </div>

    <div className="modal-task">
      <Modal className="modal-notes-dlg"
        popup
        visible={showNotesDlg}
        closable={false}
        onClose={() => { setShowNotesDlg(false); console.log("关闭窗口") }}
        animationType="slide-up"
        afterClose={() => { }}
      >
        <NoteDetail orientation={orientation} {...props} courseId={courseId} taskId={taskId} setQuestion={(title, content, mid) => { }} setDrawershow={(target) => { }} showable={true} showBar={false} />
      </Modal>
    </div>


  </div>
  )

}

export default memo(CourseTaskDetail);