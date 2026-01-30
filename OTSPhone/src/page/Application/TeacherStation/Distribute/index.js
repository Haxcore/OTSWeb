import "./index.less";
import { useState,useCallback, Fragment,useEffect } from "react";
import { NavBar, Icon, Drawer } from "antd-mobile";
import { useRequest } from "../../../../util/hooks"
import { queryOTSDistributeScore} from "../../../../util/request"
import CardBox from "../../../../components/Card";
import Pie from "./pie";
import StationChooseView from "../chooseView";
import { SafeArea} from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const Distribute = (props) => {

    const [siderOpen, setSiderOpen] = useState(false);
    const [drawershow, setDrawershow] = useState("");
    const intl = useIntl();
     
    const headerRender = useCallback(() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { props.history.goBack() }}
                rightContent={<span onClick={() => { setShowBar({},true,"ChooseView");}}>{intl.formatMessage({ id: 'train.filter' })}</span>}
            >
                {intl.formatMessage({ id: 'teacher.scoreFilter' })}
            </NavBar>
        ]
    }, [props]);

    const [paramsConfig,setParamsConfig]=useState({
        employeeids: '',
        depids: '',
        visitorids: '',
        companyids: '',
        km: '',
        start: '',
        end: '',
        project: '',
        authType: '2001_OTSmgr_15'
    });
    const [data=[0.0,0.0,0.0,0.0],status,refreshDistributeDate] = useRequest(queryOTSDistributeScore, paramsConfig);

    const [sourceData,setSourceData]=useState([0.0,0.0,0.0,0.0]);
    useEffect(()=>{

        if(data.length>0){
            setSourceData(data);
        }
    },[data]);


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
        return (<StationChooseView {...props}
            otsnodeid_name="otsnodeid"
            project_name="project"
            km_name="subjectName"
            kmid_name="km"
            start_name="startTime"
            end_name="endTime"
            isetShowBar={() => { setShowBar({}, false, ''); }}
            isetParamsConfig={(p) => { setParamsConfig({...p,authType: '2001_OTSmgr_15'}) }}
            showable={drawershow === "ChooseView"}
        />)
    }
    const mainBar = () => {
        
        return (<div className="knowledgePage">
                    <div style={{backgroundColor:"#fff"}}>
                        <SafeArea position='top' />
                    </div>
                    <div className="mycourseHeader">{headerRender()} </div>
                   
                    <CardBox body={ <Pie  dataSource={sourceData}/>} title={intl.formatMessage({ id: 'teacher.scoreFilterChart' })}/> 
                    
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