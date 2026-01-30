
import { Accordion, List, NavBar, Icon, SearchBar } from "antd-mobile";
import { useEffect, useState } from "react";
import { resetClassTransform } from "../../../util";
import { useRequestAccordionData } from "../../../util/hooks";
import { queryPracticeTree } from "../../../util/request";
import StatusBox from "../../StatusBox";
import { FormattedMessage,useIntl  } from 'react-intl';
 
import "./index.less";
 import PageWrap from "../../PageWrap";
 
 
const SelectQuestionBaseType = ({title,showable=true,height="100%",clickDetail,onLeftClick,pullRefresh=false,showBar=true}) => {
    const intl = useIntl();

    const [rName,setRName]=useState("");//记录搜索中的名称
    const [chooseParams,setChooseParames]=useState({});//记录过滤条件

    let [status,data,datasource,pageCallback,refreshData]=useRequestAccordionData(queryPracticeTree,null,null,{rootid: 800,authcode:"_Train_PRACTICE_MGR"});//计分题目类别

    const [menuData,setMenuData]=useState([]);//左侧的菜单数据
    const [root,setRoot]=useState({id:"",title:""});//
    const [radioMenukey, setRadioMenukey] = useState({});
    const [activeKey, setActiveKey] = useState(["800"]);


    const[srcHeight,setSrcHeight]=useState(height === "100%" ? document.documentElement.clientHeight : height);


    useEffect(()=>{


        if(showBar){
            let ght= height - 45-38;
            setSrcHeight(ght)
        }else{
            setSrcHeight(height)
        }       


    },[height,showBar])


    const radioMenuOnChange=(key,value)=>{
        if(radioMenukey && radioMenukey.id === key){
            setRadioMenukey({});
        }else{
            setRadioMenukey({id:key,value:value});
            let element=document.getElementsByClassName(`content_${key}`)[0];
            if(element){
                element.scrollIntoView({behavior:"smooth",block:"start",inline:"nearest"});
            }
        }
    }


    const [radiokey, setRadiokey] = useState({});
    const radioOnChange=(key,value)=>{
         
        if(radiokey && radiokey.id === key){
            setRadiokey({});
        }else{
            setRadiokey({id:key,value:value});

            if(clickDetail){
                clickDetail({id:key,title:value});
            }
            

        }
    }
 
    console.log("datasource",datasource);

    const onChange=(key)=>{//使用
        console.log("key",key)
        //pageCallback(key);      
    }


    const getRootAllMenuData=(data)=>{
        let memu=[];
        for(let i=0;i< data.length ;i++){
           if(data[i] && data[i].children && data[i].children.length > 0){//筛选非叶子节点
            memu.push(data[i]);
           }
        }
        console.log("memu",memu);
        return memu;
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

        // if(status === 'loadSuccess'){
        //     setJstatus("success");
        // }else if(status === 'noData'){
        //     if(data && data.children && data.children.length === 0){
        //         setJstatus("null");
        //     }else{
        //         setJstatus("success");
        //     } 
        // }else if(status === 'loadFail'){
        //     setJstatus("error");
        // }else if(status === 'refresh'){
        //     setJstatus("loading");
        // }

        if(status === 'success' && data && data.children && data.children.length > 0){
             setRoot({id:data.metadata.id,title:data.data.title})
            setMenuData(getRootAllMenuData(data.children)); 
            setActiveKey(recurse(data));
        } 
         
    }, [status,data])

  

    const headerRender = () => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {if(onLeftClick){onLeftClick()} }}>
                {title}
            </NavBar>,
             <SearchBar key="search_bar" placeholder={intl.formatMessage({ id: 'train.search' })} maxLength={30}
             value={rName}
             onChange={(v) => { setRName(v) }}
             onSubmit={(v) => {
                 
                 let params = {
                     name: v ? v : "",
                 }
                 setChooseParames(params);
                 resetClassTransform(".itemUl");
                 refreshData(params)
             }} 
             onCancel={(v) => { setRName("");setChooseParames("");resetClassTransform(".itemUl");refreshData({name: ""})}}
             />
        ]
    }
    


    //获取左侧菜单
    const getLeftPanel = (odata) => {

        if (odata && odata.length === 0) {

            return <List className="my-list" key={`li_${root.id}`}>
                <List.Item value={root.id} key={`radio_${root.id}`} checked={radioMenukey.id === root.id} >
                  <div className="c-omit" style={{overflowX: "scroll"}} onClick={() => { radioMenuOnChange(root.id, root.title) }}>{root.title}</div>
                </List.Item></List>
        }

        return <Accordion className="leftAccordion" accordion={true} openAnimation={{}} key={`ac_${data.metadata.id}`} defaultActiveKey={"800"} >
            <Accordion.Panel header={data.data.title} key={data.metadata.id} code={data.attr.code} className="leftAccordion-header">
                {
                    odata.map((_e, _i) => {
                        return <List className="my-list" key={`li_${_e.metadata.id}`}>
                            {/* className={`${radioMenukey.id === _e.metadata.id ? "checked-item": "nochecked-item"}`} */}
                            <List.Item  value={_e.metadata.id} key={`radio_${_e.metadata.id}`} className={`${radioMenukey.id === _e.metadata.id ? "checked-item": "nochecked-item"}`}  checked={radioMenukey.id === _e.metadata.id}   onClick={() => { 
                                
                                radioMenuOnChange(_e.metadata.id, _e.data.title) }}>
                           
                            <div className="c-omit" style={{overflowX: "scroll"}}> {_e.data.title}</div>
                            </List.Item>
                            </List>
                    })
                }
            </Accordion.Panel>
        </Accordion>

    }

    //右侧数据
   const getPanel=(odata)=>{

        if (odata === null || odata.metadata === undefined) {
            return;
        }

        let data=datasource[odata.metadata.id];

        if (data != null && data.attr !== undefined) {
 
            if(data && data.children && data.children.length > 0){

                return <Accordion  penAnimation={{}} key={`ac_${data.metadata.id}`}  defaultActiveKey={activeKey} className="my-accordion" onChange={(v) => { onChange(v) }} >
                <Accordion.Panel header={data.data.title} key={data.metadata.id} code={data.attr.code} className={`content_${data.metadata.id}`} >  
                     {
                         data.children.map((_e, _i) => {
                             return getPanel(_e)
                         })
                     }
                 </Accordion.Panel>
             </Accordion>
            }else{
                 
                 return <List className="my-list" key={`li_${data.metadata.id}`} onClick={()=>{
                      if(data.leafNode){//叶子节点才能点击
                        radioOnChange(data.metadata.id,data.data.title)
                     }} }> 
                 <List.Item value={data.metadata.id} key={`radio_${data.metadata.id}`} checked={radiokey.id === data.metadata.id} >
                 <div className="c-omit" style={{overflowX: "scroll"}}>{data.data.title}</div>
                </List.Item></List>
            }  
        } else {
            return null;
        } 

    }
     
    return showable ? status==="success" ? (
        <PageWrap className="myTaskPage" headerRender={()=>{if(showBar){return headerRender()}}} status={status} pullRefresh={pullRefresh} onRefresh={()=>refreshData(chooseParams)} >
            <div className="meTreePage" style={{ height: srcHeight }} >
                <div className="content">
                    <div className="cont-left">
                        {
                            getLeftPanel(menuData)
                        }
                    </div>
                    <div className="cont-right">
                        {
                            getPanel(data)
                        }
                    </div>
                </div>
            </div>
        </PageWrap>) :  <StatusBox status={status} /> :null;
}
 
export default SelectQuestionBaseType;