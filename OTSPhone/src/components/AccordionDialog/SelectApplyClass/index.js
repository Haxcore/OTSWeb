/*
 * @Date: 2022-10-08 16:48:21
 * @LastEditTime: 2024-06-06 16:16:01
 * @FilePath: \OTSPhone\src\components\AccordionDialog\SelectApplyClass\index.js
 * @Description: 
 */
/*
 * @Date: 2022-10-08 16:48:21
 * @LastEditTime: 2024-06-06 16:15:32
 * @FilePath: \OTSPhone\src\components\AccordionDialog\SelectApplyClass\index.js
 * @Description: 
 */

import { List,Radio, NavBar, Button, Icon } from "antd-mobile";
import { useEffect, useState } from "react";
import { useRequestAccordionData } from "../../../util/hooks";
import { queryApplyTrainClassWaitingData } from "../../../util/request";
import StatusBox from "../../StatusBox";
import "./index.less";
import { FormattedMessage,useIntl  } from 'react-intl';
 
const RadioItem=Radio.RadioItem;

//选择开放的课程对话康
const SelectApplyClass = (props) => {
    const intl = useIntl();

    const empid=props.empid ? props.empid : "";
    let [status,data]=useRequestAccordionData(queryApplyTrainClassWaitingData,null, null,{selecttype:"forcenter",update:true,empid:empid,page: 1,rows: 999});//一次查询出所有数据
    const [radiokey, setRadiokey] = useState("");
    const radioOnChange=(key,value)=>{
        if(radiokey && radiokey.id === key){
            setRadiokey({});
        }else{
            setRadiokey({id:key,value:value});
        }
    }

    useEffect(()=>{        
        if(status === 'loadSuccess'){
            console.log("data",data);
        } 
         
    }, [status,data])

    const callbackOK=()=>{
        if(radiokey.id ){
            props.dialogCallback(radiokey.id,radiokey.value);
        }
        setRadiokey({});
    }

    const callbackCancel=()=>{
        props.dialogBack();
        setRadiokey({});
    }


   const getPanel=(odata)=>{

        if (odata === null || odata.rows === undefined) {
            return;
        }

        let data=odata.rows;
        console.log("data:",data); 
   
         
        return data.map((_e, _i) => {         
            return <List className="my-list" key={`li_${_e.id}`}>
                <RadioItem value={_e.cell[1]} key={`radio_${_e.cell[0]}`} checked={radiokey.id === _e.cell[0]} onClick={() => { if (_e.cell[12] === false) radioOnChange(_e.cell[0], _e.cell[1]) }}>
                    <div className={`tabIcon`}></div><span className={`${_e.cell[12] === true ? "title-in-state" : "title-notin-state"}`}>{_e.cell[1]}</span>
                    <div className={`state ${_e.cell[12] === true ? "in-state" : "notin-state"}`}>{_e.cell[12] ? "已加入" : ""}</div>
                </RadioItem></List>
        })
    
     
    
    }
   
     
    return props.showable ? (<div className="meClassPage" >
        <div className="header">
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {callbackCancel()}}> {props.dialogTitle}</NavBar>
        </div>
        <div className="content">
        {
            getPanel(data)
        }
        <StatusBox status={status} />
        </div>
        <div className="footer">
            <Button className="btn-box" key="btn_cancel" style={{ float: "left", width: "max-content", margin: "0 10px", padding: "0 10px" }} onClick={() => { callbackCancel()}} >{intl.formatMessage({ id: 'btn.cancle' })}</Button>
            <Button className="btn-box" key="btn_ok" style={{ float: "left", width: "max-content", margin: "0 10px", padding: "0 10px" }} onClick={() => {callbackOK()}} >{intl.formatMessage({ id: 'btn.ok' })}</Button>
        </div>
    </div>):null;
}
 
export default SelectApplyClass;