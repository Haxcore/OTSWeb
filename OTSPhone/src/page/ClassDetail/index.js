import "./index.less";
import { memo, useCallback, useState, useEffect, Fragment } from "react";
import { NavBar, Icon, Button, Drawer, Card, WhiteSpace } from "antd-mobile";
import { useRequest } from "./../../util/hooks";
import { queryClassDetail, sGet, getEmployeeId, getEmployeeName, queryPaperInner } from "../../util/request.js"
import StatusBox from "../../components/StatusBox";
import ApplyAddTrainClassTableUserControl from "../../components/ComTable/ApplyAddTrainClassTableUserControl";
import { ToastFunc } from "../../util";
import { Prompt } from "react-router-dom";
import { ParseTime } from './../../util/index'
import CardHeader from "antd-mobile/lib/card/CardHeader";
import { FormattedMessage,useIntl  } from 'react-intl';

const ClassDetail = (props) => {
    const intl = useIntl();

    const headerRender = useCallback(() => {
        return [
            <div className="bgImage">
                <div className="backIcon" onClick={() => { onLeftMenuBack() }}>
                    <Icon type="left" color="#fff" />
                </div>
            </div>
            // <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {onLeftMenuBack()}}>
            //     班级详情
            // </NavBar>
        ]
    }, [props])
    let classId = props.match.params.id;

    let classTitle = props.location.params ? props.location.params.title : "";
    let [data, status, onRefresh] = useRequest(queryClassDetail, { id: classId });//查询班级数据

    const [hasIn, setHasIn] = useState(false);
    const [hasApply, setHasApply] = useState(false);
    const [classUseful, setClassUseful] = useState(false);
    const [taskstatus, setTaskstatus] = useState({});//记录任务的状态
    const [slideropen, setSlideropen] = useState(true);//记录抽屉的开关状态
    const [drawershow, setDrawershow] = useState("");//记录打开抽屉后显示的页面

    const [list, setList] = useState([])
    useEffect(() => {
        setList(data.items)
    }, [data])
    

    useEffect(() => {
        let ntaskstatus = {};
        //递归遍历各个任务
        const recuiseTask = (task) => {

            let statusT = "";
            if (task.type === 'Course') {//课程
                statusT = task.scoreRate < 100 ? 'status_3' : 'status_4'
            } else if (task.type === 'Examination') {//课程

                if (task.hasDone && task.hasMarked) {
                    statusT = "status_2";
                } else if (!task.hasMarked && task.hasDone) {
                    statusT = "status_1";
                } else {
                    statusT = "status_0";
                }
            }

            ntaskstatus = { ...ntaskstatus, [task.id]: statusT };
        }

        if (data && data.items) {
            for (let i = 0; i < data.items.length; i++) {
                data.items[i].isShow = false
                recuiseTask(data.items[i]);
            }
            setTaskstatus(ntaskstatus)
        }

        setHasIn(data.hasin);
        setHasApply(data.hasapply);
        setClassUseful(data.useful);

    }, [data])


    //获取任务状态对应的文字描述 0 未考 1 待审批 2已考  3 未完成 4已完成 
    const getStatusText = (status) => {

        if (status === "status_0") {
            return <FormattedMessage id="label.noExam2" />;
        } else if (status === "status_1") {
            return <FormattedMessage id="label.pending" />;
        } else if (status === "status_2") {
            return <FormattedMessage id="label.finishExam" />;
        } else if (status === "status_3") {
            return <FormattedMessage id="label.finished" />;
        } else if (status === "status_4") {
            return <FormattedMessage id="label.unfinished" />;
        } else {
            return "";
        }

    }

    //进入任务
    const enterTask = (task) => {
        const { id, type, name, useful } = task;

        if (!classUseful) {
            ToastFunc({ type: "info", content: intl.formatMessage({ id: 'tip.classEndOrNotStart' }) });

            return;
        }

        if (type === 'Course') {// course : 课程详情
            setTimeout(() => {
                setNeedPrompt(false);
                props.history.push({
                    pathname: `/coursedetail/${id}`,
                    params: {
                        title: name,
                        classHasin: hasIn,
                        classHasapply:hasApply,
                        callBack: () => {
                            props.history.push({
                                pathname: `/classDetail/${classId}`,
                                params: {
                                    title: classTitle,
                                    callBack: () => { onLeftMenuBack() },
                                    backUrl: `/center`
                                }
                            })
                        },
                    }
                })
            }, 50)
        } else if (type === 'Examination') {//class班级详情

            if (!useful) {
                ToastFunc({ type: "info", content: intl.formatMessage({ id: 'class.examHasEnd' }) });

                return
            }
            setTimeout(() => {
                setNeedPrompt(false);
                props.history.push({
                    pathname: `/exam/${id}`,
                    params: {
                        data: task,
                        callBack: () => {
                            props.history.push({
                                pathname: `/classdetail/${classId}`,
                                params: {
                                    title: classTitle,
                                    callBack: () => { onLeftMenuBack() },
                                    backUrl: `/center`
                                }
                            })
                        },
                    }
                })
            }, 50);
        }

    }

    //设置抽屉状态
    const changeSlider = (open, target) => {
        setSlideropen(open);
        setDrawershow(target);
    }

    //菜单返回
    const onLeftMenuBack = () => {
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

    //判断是否可点击
    const canClick = (canIn) => {
        if (!canIn) {
            ToastFunc({ type: "info", content: intl.formatMessage({ id: 'class.afterJoinToLearn' }) });

        }
        return canIn;

    }

    // 多行溢出展开收起状态
    const clickArrow = (e, key) => {
        let arr = []
        list.map((item) => {
            if (item.id === key) {
                item.isShow = !item.isShow
            }
            arr.push(item)
        })
        setList(arr)
        e.stopPropagation();
    }

    //获取任务标签
    const getTask = (task) => {
        // console.log(task,'task');
        return (<Card key={`Card_${task.id}`} key={`li_${task.id}`} onClick={() => { if (!canClick(hasIn)) { return; }; enterTask(task) }}>
            <Card.Header className="task-title li-tema" key={`task-title_${task.id}`} title={`${task.no}. ${task.name}`} extra={
                <span className={`${task.type === 'Course' ? 'course-type' : 'exam-type'}`} key={`type_${task.id}`}>{task.type === 'Course' ? <FormattedMessage id="main.course" />: <FormattedMessage id="main.exam" />}</span>
            } />
            <Card.Body className="list-item"  >

                <div className={`task-content li-tema ${task.isShow ? '' : 'c-omit3'}`} key={`task-content_${task.id}`}  >{task.profile}</div>

                <div className="task-state li-tema" key={`task-state_${task.id}`}>
                    <div className="task-state-left " >{(task.startTime === null || task.startTime === "") &&
                        (task.endTime === null || task.endTime === "") ? <FormattedMessage id="label.noTime" /> : `${ParseTime(task.startTime)}~${ParseTime(task.endTime)}`}</div>
                    {
                        Number(task.profile.length) > 70 ?
                            <div className="open" onClick={(e) => clickArrow(e, task.id)}>
                                <Icon type={task.isShow ? "up" : 'down'} color="#2F5496" size="xs" />
                            </div>
                            : ''
                    }
                    {/* <div className="task-state-right " key={`task-state-left_${task.id}`}>
                        {getStatusText(taskstatus[task.id])}
                    </div> */}
                </div>

                {task.type === 'Examination' ?
                    <div className="exam-task-detail">
                        {
                            <div className="task-exam-total" key={`task-exam-total-${task.id}`}>
                                {sGet('auto_2483')} &nbsp; {task.allScore}{sGet('auto_1790')} &nbsp;&nbsp;  {sGet('auto_2484')} &nbsp; {task.passScore}{sGet('auto_1790')}
                            </div>
                        }
                        {
                            task.type === 'Examination' && taskstatus[task.id] === 'status_2' ?
                                <div className={`${task.isPass ? 'task-exam-socre pass-exam-socre' : "task-exam-socre"}`} key={`task-exam-score-${task.id}`}>
                                    {sGet('auto_2481')} &nbsp; {task.score}{sGet('auto_1790')} &nbsp;&nbsp; {task.isPass ? sGet("auto_1796") : sGet("auto_1797")}
                                </div>
                                : ''
                        }
                    </div> : ""}
            </Card.Body></Card>)

    }
    const [needPrompt, setNeedPrompt] = useState(true);
    const [from_my_custom_modal, set_from_my_custom_modal] = useState(false);

    const sider = status === "success" ? data !== null ? (<div className="classDetailPage" >
        <Prompt
            when={needPrompt}
            message={() => {
                if (!from_my_custom_modal) {

                    setTimeout(() => {
                        set_from_my_custom_modal(true);
                        onLeftMenuBack();
                    }, 50);

                }
                return from_my_custom_modal;

            }}
        />

        <div className="myclassHeader">{headerRender()} </div>
        <div className="myclassCont">
            <div className="class-msg">
                <div className="class-title msgPlug c-omit">{data.title}{data.isclose ? <span style={{ color: "red" }}>（<FormattedMessage id="label.close" />）</span> : ""}</div>
                <div className="class-remark msgPlug c-omit3"><FormattedMessage id="label.profile" />：{data.profile}</div>
                <div className="class-note msgPlug  ">
                    <div className="class-credit msgPlug" >
                        <div className="class-credit-item"><FormattedMessage id="main.course" />：{data.coursenumber}</div>
                        <div className="class-credit-item" style={{paddingLeft:'5px'}}><FormattedMessage id="main.exam" />：{data.examnumber}</div>
                    </div>
                    <div className="class-time msgPlug">
                        {(data.start === null || data.start === "") && (data.end === null || data.end === "") ? <FormattedMessage id="label.noTime" /> :
                            `${data.start ? ParseTime(data.start) : <FormattedMessage id="course.startNolimit" />}~${data.end ? ParseTime(data.end) : <FormattedMessage id="course.endNolimit" />}`}
                    </div>

                </div>
                <div className="class-enterclass">{
                    hasIn ? <Button className="class-been-enter-btn" size="small"><FormattedMessage id="label.hasJoin" /></Button> : 
                    (hasApply ? <Button className="class-been-enter-btn" size="small"><FormattedMessage id="label.audit" /></Button> : <Button className="class-enterbtn" size="small" onClick={() => { changeSlider(false, 'ApplyAddTrainClassTableUserControl') }}><FormattedMessage id="class.joinClass" /></Button>)
                }
                </div>
            </div>

            <WhiteSpace style={{ backgroundColor: '#fafafa' }} size="sm" />
            <div className="class-task-title"><FormattedMessage id="class.classTask" /></div>
            <div className="class-content">
                <div className="tabsWrap">
                    <div className="chapterList" key="classDetailList" style={{ pointerEvents: 'all' }}>

                        {
                            list ? list.map((e, i) => {
                                return getTask(e)
                            }) : ""
                        }


                    </div>
                </div>


            </div>
        </div>

    </div>
    ) : <StatusBox status={"null"} size={"sm"} /> : <StatusBox status={status} size={"sm"} />;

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
                {drawershow === 'ApplyAddTrainClassTableUserControl' ? <ApplyAddTrainClassTableUserControl {...props} callBack={() => { changeSlider(true, ''); onRefresh(); }} options={{ mode: 0, tableid: null, callback: () => { changeSlider(true, ''); onRefresh(); }, initdata: { ApplyClassEmployee: getEmployeeName(), ApplyClassEmployeeid: getEmployeeId(), ApplyClass: classTitle, ApplyClassid: classId } }} ></ApplyAddTrainClassTableUserControl> : ""}

            </Drawer>
        </Fragment>
    );

}

export default memo(ClassDetail);