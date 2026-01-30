
import { Accordion, List,Radio, NavBar, Button, Icon, SearchBar, Tabs } from "antd-mobile";
import { useEffect, useState } from "react";
import { resetClassTransform, ToastFunc } from "../../../util";
import { queryTypeTree} from "../../../util/request";
import { useRequestAccordionData, useRequestPageData } from "../../../util/hooks";
import { selectEmployee } from "../../../util/request";
import StatusBox from "../../StatusBox";
import JRoll from "../../Jroll";
import "./index.less";
import ListItem from "antd-mobile/lib/list/ListItem";
import simplify from "semver/ranges/simplify";
import { FormattedMessage,useIntl  } from 'react-intl';
 
const RadioItem=Radio.RadioItem;


const SelectTree = (props) => {
    const intl = useIntl();

    const {rootid}=props;

    const [rName,setRName]=useState("");//记录搜索中的名称
 
    let [status,data,datasource,pageCallback]=useRequestAccordionData(queryTypeTree,null,null,{rootid: rootid});

    const [root,setRoot]=useState({id:"",title:""});//
    const [radioMenukey, setRadioMenukey] = useState({});
    const [activeKey, setActiveKey] = useState(["9"]);
 
    const [radiokey, setRadiokey] = useState("");
    const radioOnChange=(key,value)=>{
         
        if(radiokey && radiokey.id === key){
            setRadiokey({});
        }else{
            setRadiokey({id:key,value:value});
        }
    }
    const needChecked=props.needChecked ? props.needChecked : false;//是否必选

 
    const onChange=(key)=>{//使用
        console.log("key",key)
        //pageCallback(key);      
    }

    //获取所有的非叶子节点
    const recurse = (pdata) => {
        let keys = [];
        let func = (pdata) => {
         
            //将结点下的所有结点添加到state
            if (pdata.children && pdata.children.length > 0) {   
                //将本身添加到state
                keys = [ ...keys, pdata.metadata.id];
                for (let i = 0; i < pdata.children.length; i++) {
                    func(pdata.children[i]);
                }
            }
        }
        func(pdata);
        return keys;
    }

    useEffect(()=>{     

        if(status === 'success' && data && data.children && data.children.length > 0){
             setRoot({id:data.metadata.id,title:data.data.title})
             setActiveKey(recurse(data));
        } 
         
    }, [status,data])


    const callbackOK=()=>{
                
        if(radiokey.id ){
             props.dialogCallback(radiokey.id,radiokey.value);
            setRadiokey({});
        }else{
            if(needChecked){
                ToastFunc({content:intl.formatMessage({ id: 'train.plzType' })});
                return;
            }
        }
    }

    const callbackCancel=()=>{
        props.dialogBack();
        setRadiokey({});
    }


   const getPanel=(odata)=>{
 
    if (odata === null || odata.children === undefined) {
        return;
    }

    let data=datasource[odata.metadata.id];


    if (data != null && data.attr !== undefined) {

        if(data && data.children && data.children.length > 0){

            return <Accordion  penAnimation={{}} key={`ac_${data.metadata.id}`}  defaultActiveKey={activeKey} className="my-accordion" onChange={(v) => { onChange(v) }} >
            <Accordion.Panel header={
                               
               <RadioItem key={`video_${data.metadata.id}`}  checked={radiokey.id === data.metadata.id}  onClick={()=>{radioOnChange(data.metadata.id,data.data.title)} }>
                    {data.data.title}
               </RadioItem>
             
            } key={data.metadata.id} code={data.attr.code} className={`content_${data.metadata.id}`} >  
                 {
                     data.children.map((_e, _i) => {
                         return getPanel(_e)
                     })
                 }
             </Accordion.Panel>
         </Accordion>
        }else{
             
             return <List className="my-list" key={`li_${data.metadata.id}`}> 
             <List.Item value={data.metadata.id} key={`radio_${data.metadata.id}`} >
              
             <RadioItem key={`video_${data.metadata.id}`}  checked={radiokey.id === data.metadata.id}  onClick={()=>{radioOnChange(data.metadata.id,data.data.title)} }>
                  {data.data.title}
             </RadioItem>
            </List.Item></List>
        }  
    } else {
        return null;
    } 
          
  

    }

 
     
    return props.showable ? (<div className="meVideoTreePage" >
        <div className="header">
            <NavBar mode="light" key="nav_bar" icon={needChecked ? "" : <Icon type="left" color="#323232" />} onLeftClick={() => {callbackCancel()}}> {props.dialogTitle}</NavBar>
            {/* <SearchBar key="search_bar" placeholder="搜索" maxLength={30}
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
             /> */}
        </div>
        <div className="content">
        {
            getPanel(data)
        }  
        
        <StatusBox status={status} />
        </div>
        <div className="footer">
            {!needChecked ? <Button className="btn-box" key="btn_cancel" style={{ float: "left", width: "max-content", margin: "0 10px", padding: "0 10px" }} onClick={() => { callbackCancel() }} >{intl.formatMessage({ id: 'btn.cancle' })}</Button> : ""}
            <Button className="btn-box" key="btn_ok" style={{ float: "left", width: "max-content", margin: "0 10px", padding: "0 10px" }} onClick={() => {callbackOK()}} >{intl.formatMessage({ id: 'btn.ok' })}</Button>
        </div>
    </div>):null;
}
 
export default SelectTree;