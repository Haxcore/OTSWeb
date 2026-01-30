import "./index.less";
import { memo, useCallback, useState, useEffect, Fragment } from "react";
import { NavBar, Icon, Button, Drawer, Card, WhiteSpace } from "antd-mobile";
import { useRequest } from "./../../util/hooks";
import { queryClassDetail, sGet, getEmployeeId, getEmployeeName, queryMyTalentTrainList } from "../../util/request.js"
import StatusBox from "../../components/StatusBox";
import ApplyAddTrainClassTableUserControl from "../../components/ComTable/ApplyAddTrainClassTableUserControl";
import { ToastFunc } from "../../util";
import { Prompt } from "react-router-dom";
import { ParseTime } from './../../util/index'
import CardHeader from "antd-mobile/lib/card/CardHeader";
import { FormattedMessage } from 'react-intl';



const TrainProjectItem = (props) => {
    const { itemInfo,intoProject } = props
  
    
  
    return(
      <div className={"TrainProjectItem card"}>
        <div className={"TrainProjectItem-titleline"}>
          <div className={"name"}>
            {itemInfo.name}
          </div>
          <div className={"detail"}>
            <div><FormattedMessage id="label.ownerType" />：{itemInfo.type}</div>
            <Button size="small" type="primary" onClick={()=>intoProject(itemInfo)}
            disabled={itemInfo.isEnd||itemInfo.nostart?true:false}>{itemInfo.isEnd?<FormattedMessage id="train.end" />:itemInfo.nostart?<FormattedMessage id="train.unstart" />:<FormattedMessage id="btn.enterDetail" />}</Button>
          </div>
        </div>
        <div className={"TrainProjectItem-content"}>
        </div>
  
  
      </div>
    )
  
  }

const TrainListDetail = (props) => {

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
    let planid = props.match.params.id;
    let [data, status, onRefresh] = useRequest(queryMyTalentTrainList, { type: 'forDetail',planid:planid });//查询数据

    const [hasIn, setHasIn] = useState(false);
    const [hasApply, setHasApply] = useState(false);
    const [classUseful, setClassUseful] = useState(false);
    const [taskstatus, setTaskstatus] = useState({});//记录任务的状态
    const [slideropen, setSlideropen] = useState(true);//记录抽屉的开关状态
    const [drawershow, setDrawershow] = useState("");//记录打开抽屉后显示的页面

    const [trainInfo, setTrainInfo] = useState("");// 技能培训信息


    const [list, setList] = useState([])
    useEffect(() => {
        if(data.length) {
            setTrainInfo(data[0])
            setList(data[0].taskList)
        }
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



    const intoProject = (value) => {
        props.history.push({
            pathname: `/projectDetail/${value.id}`,
            // params: {
            //     data: task,
            //     callBack: () => {
            //         props.history.push({
            //             pathname: `/skillTrain/${planid}`,
            //             params: {
            //                 title: trainInfo.name,
            //                 callBack: () => { onLeftMenuBack() },
            //                 backUrl: `/center`
            //             }
            //         })
            //     },
            // }
        })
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



    const sider = status === "success" ? data !== null ? (<div className="trainDetailPage" >
        <div className="trainListHeader">{headerRender()} </div>
        <div className="trainListCont">

            <WhiteSpace style={{ backgroundColor: '#fafafa' }} size="sm" />
            <div className="trainList-task-title">{trainInfo.name}</div>
            <div className="trainList-task-info">
                {
                    trainInfo.startTime?
                    <div>
                        <FormattedMessage id="train.startEndTime" />：<span>{trainInfo.startTime}</span>
                    </div>:''
                }
                <div>~</div>
                {
                    trainInfo.endTime?
                    <div>
                       <span>{trainInfo.endTime}</span>
                    </div>:''
                }
            </div>
            <div className="trainList-task-info">
            <FormattedMessage id="label.profile" />：<span>{trainInfo.intruction}</span>
            </div>

            <div className="trainList-project">
                {
                    list.map(item => {
                        return (
                            <TrainProjectItem 
                            itemInfo={item}
                            intoProject={intoProject}
                            />
                        )
                    })
                }
            </div>

            

            <div>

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

                {/* {drawershow === 'ApplyAddTrainClassTableUserControl' ? <ApplyAddTrainClassTableUserControl {...props} callBack={() => { changeSlider(true, ''); onRefresh(); }} options={{ mode: 0, tableid: null, callback: () => { changeSlider(true, ''); onRefresh(); }, initdata: { ApplyClassEmployee: getEmployeeName(), ApplyClassEmployeeid: getEmployeeId(), ApplyClass: trainInfo.name, ApplyClassid: planid } }} ></ApplyAddTrainClassTableUserControl> : ""} */}
                
            </Drawer>
        </Fragment>
    )

}

export default memo(TrainListDetail);