/*
 * @Date: 2023-01-05 10:42:23
 * @LastEditTime: 2024-06-06 14:35:45
 * @FilePath: \OTSPhone\src\page\Application\TeacherStation\Mistake\index.js
 * @Description: 
 */
import "./index.less";
import { useState,useCallback, Fragment,useEffect } from "react";
import { NavBar, Icon, Drawer, InputItem, Button, ActionSheet, DatePicker, List, WhiteSpace,Picker } from "antd-mobile";
import { useRequest } from "../../../../util/hooks"
import { queryOTSMistake,queryOTSServer,queryOTSProject,queryOTSSubject } from "../../../../util/request"
import {useRequestPageData} from "../../../../util/hooks"
import CardBox from "../../../../components/Card";
import Pie from "./line";
import { ToastFunc } from "../../../../util";
import StationChooseView from "../chooseView";
import { SafeArea} from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';



// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const Distribute = (props) => {

    const [siderOpen, setSiderOpen] = useState(false);
    const [drawershow, setDrawershow] = useState("");
    const [start,setStart]=useState("");//开始时间
    const [end,setEnd]=useState("");    //结束时间
    const intl = useIntl();

    
    const headerRender = useCallback(() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { props.history.goBack() }}
                rightContent={<span onClick={() => { setShowBar({},true,"ChooseView");}}>{intl.formatMessage({ id: 'train.filter' })}</span>}
            >
                {intl.formatMessage({ id: 'teacher.errror' })}
            </NavBar>
        ]
    }, [props]);

   
 
    const [paramsConfig,setParamsConfig]=useState({authType: '2001_OTSmgr_17'});

    //查询成绩,返回回调函数 重新查询
    const [data, status,refreshDistributeDate] = useRequest(queryOTSMistake, paramsConfig);
   
    useEffect(()=>{
        refreshDistributeDate(paramsConfig);

    },[JSON.stringify(paramsConfig)])
    
    const setShowBar=(options,visible,showPage)=>{
        setSiderOpen(visible);
        setDrawershow(showPage);
    }

    const showMainBar=()=>{
        setSiderOpen(false);
    }

    const siderBar=()=>{
        return ( <StationChooseView {...props} 
            otsnodeid_name="otsnodeid"
            project_name="project"
            km_name="subjectName"
            kmid_name="km"
            start_name="startTime"
            end_name="endTime"
            isetShowBar={()=>{setShowBar({},false,'');}} 
            isetParamsConfig={(p)=>setParamsConfig({...p,authType: '2001_OTSmgr_17'})}
            showable={drawershow === "ChooseView"}
            />)

    }
    const mainBar = () => {
        return (<div className="knowledgePage">
                    <div style={{backgroundColor:"#fff"}}>
                        <SafeArea position='top' />
                    </div>
                    <div className="mycourseHeader">{headerRender()} </div>
                    <CardBox body={ <Pie  dataSource={data}/>} title={intl.formatMessage({ id: 'teacher.errror' })}/> 
                    
        </div>);
    } 

    return (
            <Fragment>
                <Drawer
                    className="teacherStation-Drawer"
                    enableDragHandle
                    contentStyle={{ color: "#A6A6A6", textAlign: "center" }}
                    position={"right"}
                    open={siderOpen}
                    sidebar={siderBar()}
                    sidebarStyle={{ backgroundColor: "white" ,width:`${drawershow === 'ChooseView' ? '75%' : '100%'}`}}
                    onOpenChange={showMainBar}
                >
                   {mainBar()}
                </Drawer>
            </Fragment>);
}

export default Distribute;