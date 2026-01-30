
import { Accordion, List,Radio, NavBar, Button, Icon, SearchBar, Tabs } from "antd-mobile";
import { useEffect, useState } from "react";
import { resetClassTransform, ToastFunc } from "../../../util";
import { queryEmployee} from "../../../util/request";
import { useRequestAccordionData, useRequestPageData } from "../../../util/hooks";
import { selectEmployee } from "../../../util/request";
import StatusBox from "../../StatusBox";
import JRoll from "../../Jroll";
import "./index.less";
import ListItem from "antd-mobile/lib/list/ListItem";
import { FormattedMessage,useIntl  } from 'react-intl';
 
const RadioItem=Radio.RadioItem;


//人员列表组件
const EmpListDetail = ({config,name,radiokey={},radioOnChange,user_type }) => {
    const [height, setHeight] = useState(document.documentElement.clientHeight);
    useEffect(() => {

         
        let page=document.querySelector(".mePage");

        let h=page ? page.clientHeight : document.documentElement.clientHeight;

        let diffHeight = 0;

        if (document.querySelector(".header")) {
            diffHeight += document.querySelector(".header").offsetHeight;
        }

        if (document.querySelector(".footer")) {
            diffHeight += document.querySelector(".footer").offsetHeight;
        }
        const height = h - diffHeight -95;
        setHeight(height);

        console.log("height",height);
        
    }, [setHeight])

    let [status, data,pageCallback,refreshData] = useRequestPageData(queryEmployee, null, null,{name:name,type:user_type ? user_type :''});

    const [jstatus, setJstatus] = useState("loading");

    useEffect(()=>{     
           
        if(status === 'loadSuccess'){
            setJstatus("success");
         }else if(status === 'noData'){
            if(data.length === 0){
                setJstatus("null");
            }else{
                setJstatus("success");
            } 
        }else if(status === 'loadFail'){
            setJstatus("error");
        }else if(status === 'refresh'){
            setJstatus("loading");
        }
         
    }, [status,data])
 
    return <div className="detailItem">
        <div className="cont">
            
                
            <JRoll scrollY={true} id={`jroll_selectEmployee`} height={height} className="JrollCenter" status={status} callback={() => {pageCallback() }} >
                {jstatus === "success" ? data && data.length > 0 ?

                    data.map((_e, _i) => {
                        const [id, photo, name, code, userName, sex, birthDay, dep, depid, quarters,
                            quartersid, quartersLeave, state, enterWorkTime, politicalStatusID,
                            politicalStatus, nationID, nation, certificateTypeID, certificateType,
                            certificateNumber, talentNames, talentids, officePhone, phone, Email, address] = _e.cell;

                        return <ListItem key={`key_radio_${id}`} >
                            <RadioItem value={id} key={`radio_${id}`} checked={radiokey.id === id} onClick={() => { radioOnChange(id, name) }}>
                                <div className={`tabIcon`}></div>
                                <div className="headgers_content">
                                    <div className="heagers-fiv-first">
                                        <div className="heagers-fiv">{name}</div>
                                        <div className="heagers-fiv heagers">{code}</div>
                                    </div>
                                    <div className="heagers">123{quarters}</div>
                                    <div className="heagers">{dep}</div>
                                </div>

                            </RadioItem></ListItem>

                    })

                    : <StatusBox status={"null"} size={"sm"} /> : <StatusBox status={jstatus} size={"sm"} onReload={refreshData} />
                }
            </JRoll>

        </div>
    </div>;
}


const SelectEmployee = (props) => {
    const user_type = props.type
    const intl = useIntl();
   
    const [rName,setRName]=useState("");//记录搜索中的名称
    const [chooseParams,setChooseParames]=useState({fstate:"1",fromVisitor:user_type? 'isVisitor':''});//记录过滤条件 q

    let [status,data,datasource,pageCallback]=useRequestAccordionData(selectEmployee,null,null,chooseParams);
    const [radiokey, setRadiokey] = useState("");
    const radioOnChange=(key,value)=>{
         
        if(radiokey && radiokey.id === key){
            setRadiokey({});
        }else{
            setRadiokey({id:key,value:value});
        }
    }
    const needChecked=props.needChecked ? props.needChecked : false;//是否必选

    // console.log("datasource",datasource);

    const onChange=(key)=>{//使用
        // console.log("key",key)
        pageCallback(key);      
    }


    useEffect(()=>{        
        if(status === 'loadSuccess'){
            console.log("data",data);
        } 
         
    }, [status,data])

    const callbackOK=()=>{
                
        if(radiokey.id ){
            props.dialogCallback(radiokey.id,radiokey.value,'user'+user_type);
            setRadiokey({});
        }else{
            if(needChecked){
                ToastFunc({content:intl.formatMessage({ id: 'tip.plzSelUser' })});
                return;
            }
        }
    }

    const callbackCancel=()=>{
        props.dialogBack();
        setRadiokey({});
    }


   const getPanel=(odata)=>{

        if (odata === null || odata.metadata === undefined) {
            return "";
        }

        let data=datasource[odata.metadata.id];
 

        if (data && data.attr !== undefined) {
 
            if(data && data.children && data.children.length > 0){
                return <Accordion accordion openAnimation={{}} key={`ac_${data.metadata.id}`} className="my-accordion" onChange={(v) => { onChange(v) }} >
                <Accordion.Panel header={<div className=" accordion-header-title">{data.data.title}</div>} key={data.metadata.id} code={data.attr.code}>
                     {
                         data.children.map((_e, _i) => {
                             return getPanel(_e)
                         })
                     }
                 </Accordion.Panel>
             </Accordion>
            }else if(data.hasChild){//含有子节点
             
                return <Accordion accordion openAnimation={{}} key={`ac_${data.metadata.id}`} className="my-accordion" onChange={(v) => { onChange(v) }} >
                <Accordion.Panel header={<div className=" accordion-header-title">{data.data.title}</div>} key={data.metadata.id} code={data.attr.code}>
                </Accordion.Panel>
             </Accordion>
            }else if(data.type && data.type === 'Employee'){//可能为员工或部门结点
                  return  <List className="my-list" key={`li_${data.metadata.id}`}> 
                 
                  <RadioItem value={data.metadata.id} key={`radio_${data.metadata.id}`} checked={radiokey.id === data.metadata.id}  onClick={()=>{radioOnChange(data.metadata.id,data.data.title)} }>
                  <div className={`tabIcon`}></div>{data.data.title}
                 </RadioItem></List>
                 
            }else{
                return  <List className="my-list" key={`li_${data.metadata.id}`}> 
                 <List.Item key={data.metadata.id} ><div className=" accordion-header-title">{data.data.title}</div></List.Item></List>
            }  
        } else {
            return "";
        } 


    }
     
    return props.showable ? (<div className="mePage" >
        <div className="header">
            <NavBar mode="light" key="nav_bar" icon={needChecked ? "" : <Icon type="left" color="#323232" />} onLeftClick={() => {callbackCancel()}}> {props.dialogTitle}</NavBar>
            <SearchBar key="search_bar" placeholder={intl.formatMessage({ id: 'train.search' })} maxLength={30}
             value={rName}
             onChange={(v) => { setRName(v) }}
             onSubmit={(v) => {
                 
                 let params = {
                     employeeName: v ? v : "",
                     fstate : "1",
                 }
                 setChooseParames(params);
                 resetClassTransform("#jroll_selectEmployee .itemUl");
             }}
             onCancel={(v) => { resetClassTransform("#jroll_selectEmployee .itemUl");;setRName("");setChooseParames({fstate : "1"});}}
             />
        </div>
        <div className="content">


            <Tabs tabs={[
                { title: intl.formatMessage({ id: 'label.department' }) },
                { title: intl.formatMessage({ id: 'label.employeeUser' }) },
            ]} initialPage={0} animated={false} useOnPan={false} swipeable={false}>
                {
                    getPanel(data)
                    
                }
                {
                     
                    <EmpListDetail user_type={user_type} name={chooseParams ? chooseParams.employeeName :""} radiokey={radiokey} radioOnChange={radioOnChange}/>
                }
            </Tabs>         
        
        <StatusBox status={status} />
        </div>
        <div className="footer">
            {!needChecked ? <Button className="btn-box" key="btn_cancel" style={{ float: "left", width: "max-content", margin: "0 10px", padding: "0 10px" }} onClick={() => { callbackCancel() }} >{intl.formatMessage({ id: 'btn.cancle' })}</Button> : ""}
            <Button className="btn-box" key="btn_ok" style={{ float: "left", width: "max-content", margin: "0 10px", padding: "0 10px" }} onClick={() => {callbackOK()}} >{intl.formatMessage({ id: 'btn.ok' })}</Button>
        </div>
    </div>):null;
}
 
export default SelectEmployee;