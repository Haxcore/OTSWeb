import "./index.less";
import { memo, useCallback, useState, useEffect, Fragment } from "react";
import {  Icon, Button, Drawer, Card, WhiteSpace } from "antd-mobile";
import { useRequest } from "./../../util/hooks";
import { queryClassDetail, sGet, getEmployeeId, getEmployeeName, querySGroupInfo } from "../../util/request.js"
import StatusBox from "../../components/StatusBox";
import ApplyAddTrainClassTableUserControl from "../../components/ComTable/ApplyAddTrainClassTableUserControl";
import { ToastFunc } from "../../util";
import { Prompt } from "react-router-dom";
import { ParseTime } from './../../util/index'
import CardHeader from "antd-mobile/lib/card/CardHeader";
import { ProgressBar } from "antd-mobile-v5";
import { UpOutline, DownOutline} from 'antd-mobile-icons'
import { FormattedMessage,useIntl  } from 'react-intl';

const taskDict = {
    0:'type0', //课程
    1:'type1', //考试
    2:'type2', //问卷
  }
  
  
  const type1Colors = {
    '0%': '#809DFF',
    '100%': '#3A63F3',
  };
  
  const type0Colors = {
    '0%': '#4BDFAA',
    '100%': '#1DC88C',
  };
  
  const type2Colors = {
    '0%': '#FBD076',
    '100%': '#D7BA7D',
  };

  const processColor = {
    0:{
        left:'#4BDFAA',
        right:'#1DC88C'
    },
    1:{
        left:'#809DFF',
        right:'#3A63F3'
    },
    2:{
        left:'#FBD076',
        right:'#D7BA7D'
    },
  }
  
  const nameDict = {
    0:<FormattedMessage id="main.course" />,
    1:<FormattedMessage id="main.exam" />,
    2:<FormattedMessage id="main.questionaire" />,
  }

// 每环节内容
const RoundContent = (props) => {
    const {roundInfo,intoProject} = props
    console.log('roundInfo',roundInfo)
  
    
  
    return (
        <div className="round-row">
           {/*  ${taskDict[roundInfo.type]} */}
           {/* style={{backgroundImage:`url(${taskDict[roundInfo.type]})`}} */}

          <div className={`task-box ${taskDict[roundInfo.type]}` } onClick={()=>intoProject(roundInfo)}>
            <div className="task-box-left" >
                <div className="task_name" title={roundInfo.name}>{roundInfo.name}</div>
                <div className="task-box-info">
                    <div className="task_time" title={roundInfo.jsonObj.startTime}>
                    <FormattedMessage id="label.startTime" />：{roundInfo.jsonObj.startTime}
                    </div>
                    <div className="task_time" title={roundInfo.jsonObj.endTime}>
                    <FormattedMessage id="label.endTime" />：{roundInfo.jsonObj.endTime}
                    </div>
                    <div className="round_rate">
                    <div style={{textWrap:'nowrap'}}><FormattedMessage id="main.passRate" />：</div> 
                    <ProgressBar percent={roundInfo.process || 0} style={{
                        '--fill-color':`linear-gradient(to right, ${processColor[roundInfo.type].left}, ${processColor[roundInfo.type].right}`,
                        '--track-color': '#fff',
                        '--track-width': '0.2rem',
                        width:'100%'
                    }} />
                    {/* <ProgressBar percent={roundInfo.process} strokeColor={colorDict[roundInfo.type]} size="small" showInfo={false} /> */}
                    <div>{roundInfo.process}%</div>
                </div>
                </div>
            </div>
            <div className={`project-type project-type${roundInfo.type}`}>
                {nameDict[roundInfo.type]}
            </div>
          </div>
        </div>
    )
  
  }

const StudyProjectItem = (props) => {

    const { itemInfo,intoProject } = props
    const [ifShow, setIfShow] = useState(true);

    const changeShow = () => {
        setIfShow(!ifShow)
    }

    console.log('itemInfo',itemInfo)
    return(
      <div className={"StudyProjectItem card"}>
        <div className={"StudyProjectItem-titleline"}>
          <div className={"StudyProjectItem-titleline-left"}>
            <div className={"titleline-name"}>
                {itemInfo.name}
            </div>
            <div className={"titleline-status"} >
                {itemInfo.completeRate >= 100?<FormattedMessage id="label.finished" />:<FormattedMessage id="label.unfinished" />}
            </div>
            <div className={"titleline-process"}>
                <ProgressBar percent={itemInfo?.completeRate || 0} style={{
                '--fill-color':'#3fa9f5',
                width:'100%'
            }} />
            </div>
            <div className={"titleline-percent"}>{itemInfo?.completeRate || 0}%</div>
          </div>
          <div onClick={changeShow}>
            {
                ifShow?<UpOutline/>:<DownOutline />
            }
          </div>
          
          
        </div>
        {
            ifShow?
            <div className={"StudyProjectItem-content"}>
            {
                itemInfo?.tasks?.map(item => {
                return(
                    <RoundContent 
                    roundInfo={item}
                    intoProject={intoProject}
                    />
                )
                })
            }
            {/* <RoundContent /> */}
            </div>:''
        }
        
  
  
      </div>
    )
  
  }

const ProjectDetail = (props) => {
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
    // let classTitle = props.location.params ? props.location.params.title : "";
    let [data, status, onRefresh] = useRequest(querySGroupInfo, { id: classId });//查询班级数据

    const [hasIn, setHasIn] = useState(false);
    const [hasApply, setHasApply] = useState(false);
    const [classUseful, setClassUseful] = useState(false);
    const [taskstatus, setTaskstatus] = useState({});//记录任务的状态
    const [slideropen, setSlideropen] = useState(true);//记录抽屉的开关状态
    const [drawershow, setDrawershow] = useState("");//记录打开抽屉后显示的页面
    const [projectInfo, setprojectInfo] = useState("");//学习项目信息

    const [list, setList] = useState([])
    useEffect(() => {
        console.log('data',data)
        setprojectInfo(data)
        setList(data.workflows?data.workflows:[])
    }, [data])
    

    //进入任务
    const intoProject = (task) => {
        const { id, type, name, useful } = task;
        const {nostart,isclose,isEnd} = task.jsonObj
        if(isclose){
            ToastFunc({ type: "info", content: intl.formatMessage({ id: 'label.isClose' }) });
            return
        }else if(nostart){
            ToastFunc({ type: "info", content: intl.formatMessage({ id: 'label.noStart' }) });
            return
        }else if(isEnd){
            ToastFunc({ type: "info", content: intl.formatMessage({ id: 'tip.projectCantView' }) });
            return
        }

        if (type == 0) {// course : 课程详情
            setTimeout(() => {
                setNeedPrompt(false);
                props.history.push({
                    pathname: `/coursedetail/${task.jsonObj.id}`,
                    params: {
                        title: name,
                        classHasin: true,
                        classHasapply:true,
                        callBack: () => {
                            props.history.push({
                                pathname: `/ProjectDetail/${classId}`,
                                params: {
                                    title: projectInfo.name,
                                    callBack: () => { onLeftMenuBack() },
                                    backUrl: `/center`
                                }
                            })
                        },
                    }
                })
            }, 50)
        } else if (type == 1) {//class班级详情
            // if (!useful) {
            //     ToastFunc({ type: "info", content: "考试未开始或已结束了哦" });

            //     return
            // }
            setTimeout(() => {
                setNeedPrompt(false);
                props.history.push({
                    pathname: `/exam/${task.jsonObj.id}`,
                    params: {
                        data: task,
                        callBack: () => {
                            props.history.push({
                                pathname: `/ProjectDetail/${classId}`,
                                params: {
                                    title: projectInfo.name,
                                    callBack: () => { onLeftMenuBack() },
                                    backUrl: `/center`
                                }
                            })
                        },
                    }
                })
            }, 50);
        }else if(type == 2) {
            props.history.push({
                pathname: `/questionnaire/${task.jsonObj.id}`,
                params: {
                    data: task.jsonObj,
                    callBack: () => {
                        props.history.push({
                            pathname: `/ProjectDetail/${classId}`,
                            params: {
                                title: projectInfo.name,
                                callBack: () => { onLeftMenuBack() },
                                backUrl: `/center`
                            }
                        })
                    },
                }
            })
        }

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


    const [needPrompt, setNeedPrompt] = useState(true);
    const [from_my_custom_modal, set_from_my_custom_modal] = useState(false);


    const sider = status === "success" ? data !== null ? (<div className="ProjectDetailPage" >
        <div className="projectHeader">{headerRender()} </div>
        <div className="projectCont">

            <WhiteSpace style={{ backgroundColor: '#fafafa' }} size="sm" />
            <div className="ProjectDetail-topInfo" >
                <div className="ProjectDetail-title">{projectInfo.name}</div>
                {/* <div className="ProjectDetail-info">{projectInfo.name}</div> */}
            </div>
            <div className={`project-tag ${projectInfo.isEnd?"tag-compeleted":"tag-incompele"}`}>
                {projectInfo.isComplete}
            </div>
            <div className={"project-card"}>
                {
                    list.map(item => {
                        return(
                            <StudyProjectItem 
                              itemInfo={item}
                              intoProject={intoProject}
                            />
                          )
                    })
                }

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
                {/* {drawershow === 'ApplyAddTrainClassTableUserControl' ? <ApplyAddTrainClassTableUserControl {...props} callBack={() => { changeSlider(true, ''); onRefresh(); }} options={{ mode: 0, tableid: null, callback: () => { changeSlider(true, ''); onRefresh(); }, initdata: { ApplyClassEmployee: getEmployeeName(), ApplyClassEmployeeid: getEmployeeId(), ApplyClass: classTitle, ApplyClassid: classId } }} ></ApplyAddTrainClassTableUserControl> : ""} */}

            </Drawer>
        </Fragment>
    )

}

export default memo(ProjectDetail);