import "./index.less";
import { useState, memo, useCallback, Fragment,useEffect } from "react";
import { NavBar, Icon, SearchBar, Tabs, Drawer, InputItem, Button, ActionSheet, DatePicker, List, Modal } from "antd-mobile";
import { bases, basesType, newList } from "./config.js";
import { sGet } from "../../../util/request";
import BaseDetail from "./BaseDetail";
import { BaseContext, stateData, todoReducer } from "./reducer";
import { useReducer } from "react";
import MyFileViwer from "../../../components/FileViewer";
import IframeViewer from "../../../components/IframeViewer"
import { Prompt } from "react-router-dom";
import SelectResourceTree from "../../../components/AccordionDialog/SelectTree";
import { FormattedMessage,useIntl  } from 'react-intl';
// import { useEffect } from "react/cjs/react.development";
import { useLocation } from "react-router-dom";



const checkTime = (i) => {
    if (i < 10) {
        i = '0' + i;
    }
    return i;
}

//文件预览组件
const MyFilePreView = (props) => {

    const headerRender = useCallback(() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { props.callBack()}}
            >{props.title}</NavBar>
        ]
    }, [props])
  
    return (<div style={{height:"100%",overflow:"hidden",width:"100%",display:"flex",flexDirection:"column"}}>
        <div className="mycourseHeader">{headerRender()} </div>
      {/* { init &&  <Examing  {...props}  location={examLocation} showBar={false} callBack={()=>{if(props.callBack){props.callBack()}}} isExecisetask={props.isexecisetask}/> } */}
        <div style={{ flex: "1",overflow:"auto"}}>
            <MyFileViwer key='MyFileViwer'
                {...props}
                taskid={props.taskId}
                fileType={props.nftype}
                fileUrl={props.nsrc}
            />
        </div>
    </div>);
}

//筛选组件
const ChooseView=({resourceName,reourseStateIndex,reourseStateStr,resourceStart,resourceEnd,setParams,setShowBar,setResourceStateIndex,setResourceStateStr,setResourceName,setResourceStart,setResourceEnd,setShowResourceType,
    resourceTypeParam,setResourceTypeParam,currentType,showDataPick,setShowDataPick})=>{
    const intl = useIntl();

    // 选择收藏状态的方法
    const stateOnclick=() => {
        const btnOptions = [intl.formatMessage({ id: 'course.all' }), intl.formatMessage({ id: 'btn.collect' }),intl.formatMessage({ id: 'btn.uncollect' }),intl.formatMessage({ id: 'btn.delete' })];
        ActionSheet.showActionSheetWithOptions({
            options: btnOptions,
            maskClosable: true,
            destructiveButtonIndex: btnOptions.length - 1,
            "data-seed": 'cleectId',
        },

            (index) => {
                if (index === -1) {
                    return;
                }
                if (index < btnOptions.length - 1) {//选择数据
                    setResourceStateIndex(index);
                    setResourceStateStr(btnOptions[index]);

                } else if (index === btnOptions.length - 1) {//删除
                    setResourceStateIndex("");
                    setResourceStateStr("");
                }

            });
    }


    //清空查询数据
    const clearQuery=()=>{
        setResourceName("");
        setResourceStateIndex("");
        setResourceStateStr("");
        setResourceStart();
        setResourceEnd();
        setResourceTypeParam({...resourceTypeParam,[currentType]:{}});

        setParams({})
    }

    //查询
    const Query=()=>{
        let resourceStartFormat="";
        if(resourceStart ){
            let sdata=new Date(resourceStart);
            resourceStartFormat=sdata.getFullYear() + "-" + checkTime(sdata.getMonth()+1) + "-" + checkTime(sdata.getDate());
        }

        let resourceEndFormat="";
        if(resourceEnd){
            let sdata=new Date(resourceEnd);
            resourceEndFormat=sdata.getFullYear() + "-" + checkTime(sdata.getMonth()+1) + "-" + checkTime(sdata.getDate());
        }

        let params={
            name:resourceName ? resourceName : "",
            state:reourseStateIndex ? reourseStateIndex : "",
            start:resourceStartFormat,
            end:resourceEndFormat
        }
        
        params={...params, ...resourceTypeParam};

        if (setParams) { 
            setParams(params)
        }
        setShowBar({},false,'');
        

    }

    return (<div className="choosePage">
        <div className="choose-header"><FormattedMessage id="train.filter" /></div>
        <div className="choose-condition">
            
            <InputItem placeholder={intl.formatMessage({ id: 'train.plzResource' })} value={resourceName} onChange={(v)=>{setResourceName(v)}}><FormattedMessage id="train.resourceName" /></InputItem>

            <InputItem placeholder={intl.formatMessage({ id: 'train.plzType' })} onClick={()=>setShowResourceType(true)} 
              value={resourceTypeParam[currentType] ? resourceTypeParam[currentType].nodename : ""} 
              editable={false}><FormattedMessage id="train.typeSys" /></InputItem>

            <InputItem placeholder={intl.formatMessage({ id: 'train.plzStatus' })}  onClick={stateOnclick} value={reourseStateStr} editable={false}><FormattedMessage id="train.collectStatus" /></InputItem>

            <DatePicker
                disabled={!showDataPick}
                mode="date"
                title={intl.formatMessage({ id: 'train.plzTime' })}
                value={resourceStart}
                onOk={(v) => { setResourceStart(v)}}>
                <List.Item arrow="horizontal"> <FormattedMessage id="train.updateStartTime" /></List.Item>
            </DatePicker>

            <DatePicker
                disabled={!showDataPick}
                mode="date"
                title={intl.formatMessage({ id: 'train.plzTime' })}
                format="YYYY-MM-DD"
                value={resourceEnd}
                onOk={(v) => {setResourceEnd(v)}}>
                <List.Item arrow="horizontal"> <FormattedMessage id="train.updateEndTime" /></List.Item>
            </DatePicker>

        </div>
        <div className="choose-footer">
            <Button onClick={clearQuery}><FormattedMessage id="btn.clear" /></Button>
            <Button onClick={Query}><FormattedMessage id="btn.ok" /></Button>
        </div>
    </div>);

}


// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const KnowledgeBase = (props) => {
    const intl = useIntl();

    const [slideropen, setSlideropen] = useState(false);
    const [drawershow, setDrawershow] = useState("");
    const [fileOper, setFileOper] = useState({});//记录待预览的文件信息
    const [chooseParams,setChooseParames]=useState({});//记录筛选的数据

    const [resourceName,setResourceName]=useState("");//资源名称
    const [reourseStateIndex,setResourceStateIndex]=useState("");//收藏状态索引
    const [reourseStateStr,setResourceStateStr]=useState("");//收藏状态名称
    const [resourceStart,setResourceStart]=useState();//开始时间
    const [resourceEnd,setResourceEnd]=useState();//结束时间
    let store = useReducer(todoReducer, stateData);
    const [needPrompt,setNeedPrompt]=useState(true);
    const [showResourceType,setShowResourceType]=useState(false);//培训体系类型
    const [currentTab,setCurrentTab]=useState({type:'resource',rootid:'7'});
    const [norightsIds,setNorightsIds]=useState([]);
    const [baseList,setBaseList]=useState([]);

    const [resourceTypeParam,setResourceTypeParam]=useState({
        resource:{nodeid:"",nodename:""},
        courseware:{nodeid:"",nodename:""},
        library:{nodeid:"",nodename:""},
        video:{nodeid:"",nodename:""}
    });
    const [showDataPick,setShowDataPick]=useState(true); 
    const location = useLocation();

    useEffect(() => {
        const params  = new URLSearchParams(location.search);
        const noRightCodes  = params.get("noRightCodes");
        const decodedParam = decodeURIComponent(noRightCodes);
        let newNoRights = decodedParam.split(',')
        setNorightsIds(newNoRights)
        let newBase = getBases(bases,newNoRights)
        let list = newList.filter(val => !newNoRights.includes(val.authorityid))
        if(newBase?.length) {
            setCurrentTab({type:newBase[0].type,rootid:newBase[0].id})
        }
        setBaseList(list)
    },[location.search])

    const headerRender =() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { props.history.push("/center") }}
                rightContent={<span onClick={() => {showSearch()}}><FormattedMessage id="train.filter" /></span>}
            >
                {intl.formatMessage({ id: 'menu.knowledgeBase' })}
                {/* {sGet('auto_1976')} */}
            </NavBar>,
            <SearchBar key="search_bar" placeholder={intl.formatMessage({ id: 'btn.search' })} maxLength={30}
                value={resourceName}
                onChange={(v) => { setResourceName(v) }}
                onSubmit={(v) => {
                    let resourceStartFormat = "";
                    if (resourceStart) {
                        let sdata = new Date(resourceStart);
                        resourceStartFormat = sdata.getFullYear() + "-" + checkTime(sdata.getMonth() + 1) + "-" + checkTime(sdata.getDate());
                    }

                    let resourceEndFormat = "";
                    if (resourceEnd) {
                        let sdata = new Date(resourceEnd);
                        resourceEndFormat = sdata.getFullYear() + "-" + checkTime(sdata.getMonth() + 1) + "-" + checkTime(sdata.getDate());
                    }

                    let params = {
                        name: v ? v : "",
                        state: reourseStateIndex ? reourseStateIndex : "",
                        start: resourceStartFormat,
                        end: resourceEndFormat
                    }
                    setChooseParames(params);
                }} 
                onCancel={(v) => { setResourceName("");setResourceStateIndex(""); setResourceStateStr(""); setResourceStart("");setResourceEnd("");  setChooseParames({}) }}
                />
        ]
    }
    const showSearch=()=>{
        setResourceName("");
        setResourceStateIndex("");
        setResourceStateStr("");
        setResourceStart();
        setResourceEnd();
        setResourceTypeParam({});
        setChooseParames({})
        setShowBar({},true,"ChooseView");
    }


    //设置预览文件的显示与关闭
    const setShowBar=(options,listable,showPage)=>{
        setFileOper(options);
        setSlideropen(listable);
        setDrawershow(showPage);
    }

    const showMainBar=()=>{
        setSlideropen(false);
    }

    const sider=()=>{        
        switch (drawershow) {
            case 'FilePreView':{
                return ( <MyFilePreView {...props}
                    callBack={() => { setShowBar({}, false,'') }}
                    title={fileOper.title}
                    taskId={fileOper.taskId}
                    nftype={fileOper.nftype}
                    nsrc={fileOper.nsrc} />)
            }
            case 'ChooseView':{
                return ( <ChooseView {...props}  
                    setParams={setChooseParames} 
                    setShowBar={setShowBar} 
                    resourceName={resourceName}
                    setResourceName={setResourceName}
                    reourseStateIndex={reourseStateIndex}
                    setResourceStateIndex={setResourceStateIndex}
                    reourseStateStr={reourseStateStr}
                    setResourceStateStr={setResourceStateStr}
                    resourceStart={resourceStart}
                    setResourceStart={setResourceStart}
                    resourceEnd={resourceEnd}
                    setResourceEnd={setResourceEnd}
                    setShowResourceType={setShowResourceType}
                    showDataPick={showDataPick}
                    setShowDataPick={setShowDataPick}
                    currentType={currentTab.type}
                    resourceTypeParam={resourceTypeParam}
                    setResourceTypeParam={setResourceTypeParam}
                    />)
            }
            case 'OutterView':{
                return ( <IframeViewer {...props}
                    callback={() => { setShowBar({}, false,'') }}
                    url={fileOper.url}
                    />)
                    
            }
               
        
            default:
                return (<div className="choose-view"></div>);
        }
}
    const changeTabs=(data)=>{
        setResourceName("");
        setChooseParames({})
        setCurrentTab({type:data.type,rootid:data.id});
    }

    const getBases = (menu,list) => {
        let newMenu = []
        let newNoRights = list?list:norightsIds
        menu.map(item => {
            let itemOne = newList.find(val => val.type === item.type) 
            if(itemOne) {
                if(newNoRights?.length && newNoRights?.includes(itemOne.authorityid)) {
                    return ''
                }else {
                    newMenu.push(item)
                }
            }
        })
        return newMenu
    }

    const mainBar = () => {
        
        return (<div className="knowledgePage">
            <div className="mycourseHeader">{headerRender()} </div>
            <Tabs tabs={getBases(bases)} initialPage={0} animated={false} useOnPan={false} swipeable={false} onChange={(data)=>{changeTabs(data)}}>
                {
                    baseList.map((val) => {
                        return <div key={`item_${val.key}`} style={{ display: 'block', alignItems: 'center', justifyContent: 'left', height: '100%', backgroundColor: '#fff' }}>
                            <BaseDetail config={val} history={props.history} setShowBar={setShowBar} params={ chooseParams} />
                        </div>
                    })
                }
            </Tabs>

        </div>);
    } 

    return (
        <BaseContext.Provider value={store}>
            <Fragment>
                <Drawer
                    className="knowledge-Drawer"
                    enableDragHandle
                    contentStyle={{ color: "#A6A6A6", textAlign: "center" }}
                    position={"right"}
                    transitions={false}
                    open={slideropen}
                    sidebar={sider()}
                    sidebarStyle={{ backgroundColor: "white" ,width:`${drawershow === 'ChooseView' ? '75%' : '100%'}`}}
                    onOpenChange={showMainBar}
                >
                   {mainBar()}
                </Drawer>

                <Modal
                className="showResourceTypeModal"
                popup
                maskClosable={true}
                visible={showResourceType}
                onClose={()=>{setShowResourceType(false)}}
                animationType="slide-up"
                afterClose={() => {}}
                >
                 <SelectResourceTree rootid={currentTab.rootid} needChecked={false} dialogCallback={(id,value)=>{
                     setResourceTypeParam({...resourceTypeParam,[currentTab.type]:{
                         nodeid:id,
                         nodename:value
                     }}
                     );
                     setShowResourceType(false);
                 }} radiokey={{'id':resourceTypeParam[currentTab.type] && resourceTypeParam[currentTab.type].nodeid ? resourceTypeParam[currentTab.type].nodeid : ""}} dialogBack={()=>{setShowResourceType(false);}} dialogTitle={basesType[currentTab.type]} showable={true}/>
 
            </Modal>

                <Prompt
                    when={needPrompt}
                    message={() => {
                         
                        ActionSheet.close();
                        if(showResourceType){
                            setTimeout(() => {
                                setShowResourceType(false);
                            }, 50);
                            return false;
                        }else if (slideropen) {//对话框在显示，则先关闭对话框
                            setTimeout(() => {
                                setShowBar({}, false, '');
                            }, 50);
                            return false;
                        } else {
                            return true;
                        }
                    }}
                />

               
            </Fragment>
        </BaseContext.Provider>);
}

export default memo(KnowledgeBase);