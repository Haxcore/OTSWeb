import { Button, List,DatePicker, Picker, WhiteSpace,Icon, Modal,LocaleProvider} from "antd-mobile";
import { useEffect,useState } from "react";
import { ToastFunc } from "../../../util";
import { useRequestPageData,useRequestAccordionData } from "../../../util/hooks";
import { queryOTSProject,queryOTSSubject,queryEmployee,selectEmployee} from "../../../util/request"
import SelectDepartMent  from "../../../components/AccordionDialog/selectDepartment";
import SelectUser from '../../../components/AccordionDialog/SelectEmployees'
import './index.less'
import { SafeArea,} from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';
import enUS from 'antd-mobile/es/locale-provider/en_US';
// import zhCN from 'antd-mobile/es/locale-provider/zh-CN';
// import { LocaleProvider } from 'antd-mobile/lib/locale-provider';
const StationChooseView=({ project_name="project",km_name="km",kmid_name="kmid",start_name="start",end_name="end",isetShowBar,isetParamsConfig,showable})=>{

    const [f_project,setF_project]=useState([]);//工程列表
    const [f_subject,setF_subject]=useState([]);//科目列表 
    const [curProject,setCurProject]=useState("");
    const [curSubject,setCurSubject]=useState("");
    const [curEmployee,setEmployee]=useState({id:'',name:''});
    const [curDepart,setCurDepart]=useState({id:'',name:''});
    const [curCompany,setCurCompany]=useState({id:'',name:''});
    const [curVisitor,setCurVisitor]=useState({id:'',name:''});
    const [start,setStart]=useState("");//开始时间
    const [end,setEnd]=useState("");    //结束时间
    const [showModal,setShowModal] = useState(false)
    const [dep_type,setDep_type] = useState('')//部门或公司的类型
    const [modal_type,setMod_type] = useState('')//人或公司的弹框类型
    const intl = useIntl();
    const currentLang = localStorage.getItem('languageType')
   
    let [pro_status, pro_data, pro_pageCallback,pro_refresh] = useRequestPageData(queryOTSProject, null, null,);
    let [sub_status, sub_data, sub_pageCallback,sub_refresh] = useRequestPageData(queryOTSSubject, null, null,{projectName:curProject[0]});
    // let [emp_status, emp_data,emp_pageCallback,emp_refreshData] = useRequestPageData(queryEmployee, null, null,{});
    // let [comp_status,comp_data,comp_datasource,comp_pageCallback]=useRequestAccordionData(selectEmployee,null,null,chooseParams);


    //更新工程列表
    useEffect(() => {
        let servers=[];
        pro_data.forEach(e => {
            const [id,name]=e.cell;
            servers.push({key:id,label:name,value:name});
        });
        setF_project(servers);
    }, [pro_data]);
    
    //更新科目列表
    useEffect(() => {
        let servers=[];
        sub_data.forEach(e => {
            const [id,name]=e.cell;
            servers.push({key:id,label:name,value:name});
        });
        setF_subject(servers);
    }, [sub_data]);


    const [paramsConfig,setParamsConfig]=useState({   
        [project_name]:curProject[0],
        [km_name]:curSubject[0],
        [kmid_name]:curSubject[0],
        [start_name]:start,
        [end_name]:end,
        employee:'',
        dep:'',
        visitor:'', 
        company:'',
    });

    const pickedChange=(val,type)=>{
        if (type===1){
            setCurProject(val);
        }else if(type===2){
            setCurSubject(val);
        }
    }
    //清空查询数据
    const clearQuery=()=>{
        
        setCurProject("");
        setCurSubject("");
        setStart("");
        setEnd("");
        setEmployee({})
        setCurDepart({})
        setCurCompany({})
        setCurVisitor({})
    }
    const checkTime = (i) => {
        if (i < 10) {
            i = '0' + i;
        }
        return i;
    }

    //查询
    const Query=()=>{    

        //  let error = "";
        // if (!curProject[0]) {
        //     error += "请选择工程;";
        //  }
        // if (!curSubject[0]) {
        //     error += "请选择科目;";
        //  }
 
        // if(error){
        //     ToastFunc({content: <span><span>{error}</span></span> })
        //    return; 
        // }
        
        let iparamsConfig = {
            [project_name]: curProject[0] || "",
            [km_name]: curSubject[0] || "" ,
            [kmid_name]:curSubject[0] || "",
            start: "",
            end: "",
            employeeids:curEmployee.id,
            depids:curDepart.id,
            visitorids:curVisitor.id, 
            companyids:curCompany.id,
        }  
        
        let startFormat="";
        if(start ){
            let sdata=new Date(start);
            startFormat=sdata.getFullYear() + "-" + checkTime(sdata.getMonth()+1) + "-" + checkTime(sdata.getDate());
            iparamsConfig={...iparamsConfig,start:startFormat}
        }
        let endFormat="";
        if(end){
            let sdata=new Date(end);
            endFormat=sdata.getFullYear() + "-" + checkTime(sdata.getMonth()+1) + "-" + checkTime(sdata.getDate());
            iparamsConfig={...iparamsConfig,end:endFormat}

        }
        setTimeout(()=>{
            isetParamsConfig(iparamsConfig);
            isetShowBar();
        },50);
        clearQuery()
    }
    const CustomChild = props=>{
        return(
            <div onClick={props.onClick}  >
                <div className="custLable">
                    {props.children}
                </div>
                <div className="customchild">
                    {/* <InputItem placeholder={`${intl.formatMessage({ id: 'teacher.clickSel' })}${props.children}`} value={props.item} disabled ></InputItem> */}
                    <Icon type="right" color="#848484" />
                </div>
                
            </div>
        )
        
    }


    const dialogBack= ()=>{
        setShowModal(false)
    }


    const dialogCallback=(key,value,type)=>{
        let obj={}
        obj={ id:key, name:value }
        if(type === 'isVisitor'){//公司
            setCurCompany(obj)
        }else if(type === 'department'){//部门
            setCurDepart(obj)
        }else if(type === 'user'){//员工
            setEmployee(obj)
        }else if(type === 'userisVisitor'){//访客
            setCurVisitor(obj)
        }
        
        setShowModal(false)

    }

    const language = [
        {
            value:'中国',
            label:'中国',
            language:undefined,
        },
        {
            value:'English',
            label:'English',
            language:enUS,
        }
    ]


    return showable ? (
    <div className="choosePage">

        <div style={{backgroundColor:"#fff"}}>
            <SafeArea position='top' />
        </div>
        <div className="choose-condition">
        <LocaleProvider locale={enUS}>
            <Picker data={f_project} cols={1} value={curProject} onChange={(val)=>{pickedChange(val,1)}} className="forss">
                <CustomChild item={curProject}><FormattedMessage id="teacher.project" /></CustomChild>
            </Picker>
            </LocaleProvider>
            <LocaleProvider locale={enUS}>
            <Picker data={f_subject} cols={1} disabled={!curProject} value={curSubject} onChange={(val)=>{pickedChange(val,2)}} className="forss">
                <CustomChild item={curSubject}><FormattedMessage id="teacher.subject" /></CustomChild>
            </Picker>
            </LocaleProvider>
            <CustomChild item={curEmployee.name} onClick={()=>{setShowModal(true);setDep_type('');setMod_type('user')}}><FormattedMessage id="label.employee" /></CustomChild>
            
            <CustomChild item={curDepart.name} onClick={()=>{setShowModal(true);setDep_type('');setMod_type('company')}}><FormattedMessage id="label.department" /></CustomChild>

            <CustomChild item={curCompany.name} onClick={()=>{setShowModal(true);setDep_type('isVisitor');setMod_type('company')}}><FormattedMessage id="teacher.campany" /></CustomChild>
            
            <CustomChild item={curVisitor.name} onClick={()=>{setShowModal(true);setDep_type('isVisitor');setMod_type('user')}}><FormattedMessage id="teacher.visiorName" /></CustomChild>
            
            <div className="custLable"><FormattedMessage id="teacher.startEnd" /></div>
            <div className="time">
                <div  style={{width:'100%'}}>
                    <LocaleProvider locale={enUS}>

                    <DatePicker
                        mode="date"
                        // locale={enUS}
                        // title={intl.formatMessage({ id: 'label.startTime' })}
                        value={start}
                        onOk={(v) => { setStart(v)}}>
                        <List.Item arrow="horizontal"></List.Item>
                    </DatePicker>
                    </LocaleProvider>

                </div>
                <div  style={{width:'100%'}} >
                <LocaleProvider locale={enUS}>
                    <DatePicker
                        mode="date"
                        // title={intl.formatMessage({ id: 'label.endTime' })}
                        format="YYYY-MM-DD"
                        value={end}
                        onOk={(v) => {setEnd(v)}}>
                        <List.Item arrow="horizontal" style={{paddingLeft:'15PX'}}></List.Item>
                    </DatePicker>
                    </LocaleProvider>
                </div>
                
            </div>

            <Modal
                visible={showModal}
                popup
                onClose={()=>{setShowModal(false);console.log("关闭窗口")}}
                afterClose={() => { }}
                closable={false}
                animationType = "slide-up"
            >
                <div style={{ height: '60vh'}}>
                    {
                        modal_type==='company'? <SelectDepartMent showable={showModal} type={dep_type} dialogBack={dialogBack} dialogCallback={dialogCallback}></SelectDepartMent>
                        :<SelectUser dialogCallback={dialogCallback} dialogBack={dialogBack} type={dep_type} dialogTitle={dep_type ? intl.formatMessage({ id: 'teacher.selVisitor' }):intl.formatMessage({ id: 'teacher.selEmployee' })} showable={showModal} />
                    }
                   
                </div>
            </Modal>

            

            
        </div>
        <div className="choose-footer-search">
            <Button onClick={clearQuery}><FormattedMessage id="teacher.reset" /></Button>
            <Button onClick={Query} style={{background:'#2f5496',color:'#fff',fontSize:'17px'}}><FormattedMessage id="btn.ok" /></Button>
            <WhiteSpace/>
        </div>

    </div>):"";

}
export default StationChooseView;