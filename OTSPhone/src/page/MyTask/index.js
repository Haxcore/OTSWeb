import "./index.less";
import { useEffect, useState, memo, useCallback } from "react";
import { NavBar, Icon, SearchBar } from "antd-mobile";
import {Dialog,InfiniteScroll} from 'antd-mobile-v5'

import PageWrap from "./../../components/PageWrap";
import JRoll from "./../../components/Jroll";
import ListItem from "./../../components/ListItem";
import {useRequestPageData } from "./../../util/hooks";
import { methodName, pageTitle } from "./config.js";
import { resetClassTransform } from "../../util";
import { Prompt } from "react-router-dom";
import {post} from '../../util/request'
import { FormattedMessage,useIntl  } from 'react-intl';

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const MyTask = (props) => {
    const intl = useIntl();
    let type= props.match.params.type;

    const { history, config,dispatch } = props
    const [height, setHeight] = useState(document.documentElement.clientHeight);
    const [rName,setRName]=useState("");//记录搜索中的名称
    const [chooseParams,setChooseParames]=useState({});//记录过滤条件
    const [atEnd,setatEnd] = useState(false);
    const [hasMore,setHasMore] = useState(true);
    const [page,setPage] = useState({...chooseParams,page:0,rows:10});
    const [list,setData] = useState([]);
    const [status,setStatus] = useState('loading');
    const special = (type=='class' || type=='exam'|| type=='course') ? true : false
    
    useEffect(() => {
        const height = document.documentElement.clientHeight
            - document.querySelector(".am-navbar").offsetHeight
            - document.querySelector(".am-search").offsetHeight;
        setHeight(height)
    }, [setHeight])

    

    const headerRender = () => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { props.history.push("/learn") }}>
                {pageTitle[type]}
            </NavBar>,
             <SearchBar key="search_bar" placeholder={intl.formatMessage({ id: 'btn.search' })} maxLength={30}
             value={rName}
             onChange={(v) => { setRName(v) }}
             onSubmit={(v) => {
                 
                 let params = {
                     name: v ? v : "",
                 }
                 setChooseParames(params);
                 setData([])
                 setPage({page:1,rows:10,...params})
                 resetClassTransform(".itemUl");

             }}
             cancelText={intl.formatMessage({ id: 'btn.cancle' })}
             onCancel={(v) => { setRName("");setChooseParames("");resetClassTransform(".itemUl"); }}
             />
        ]
    }

    // let [aa,bb,pageCallback] =useRequestPageData(methodName[type], type, null, chooseParams) ;
    const [jstatus, setJstatus] = useState("loading");

    useEffect(()=>{
        // setHasMore(true)
        // getMore(page)
        let curtype= props?.match?.params?.type;
            let func = methodName[curtype]
            let newPage = {...page}
            setHasMore(false)
            func(newPage).then((res) => {
                changeStatus(res)
            })
    },[page])


    useEffect(()=>{        
        if(status === 'loadSuccess'){
            setJstatus("success");
        }else if(status === 'noData'){
            if(list.length === 0){
                setJstatus("null");
            }else{
                setJstatus("success");
            } 
        }else if(status === 'loadFail'){
            setJstatus("error");
        }else if(status === 'refresh'){
            setJstatus("loading");
        }
         
    }, [status,list])
    // async function goHistory(id, event){
    //     let panoId = await getPanoNodeId(id)
    //     if(panoId){
    //         setTimeout(() => {
    //             setNeedPrompt(false);
    //             history.push({
    //                 pathname: `/myTrain/${id}/${panoId}/seeTrain`,
    //                 params: {
    //                    backUrl:`/mytask/myTrain`
    //                 }
    //             })
    //         }, 50)
            
    //     }else{
    //         Dialog.alert({
    //             content: '没有场景',
    //             closeOnMaskClick: true,
    //         })
    //     }
    // }
    const goDetail = async (_e) => {

        let ntype = "";
        let eid=_e.id;
        if (type === 'course' || type === 'class' ||  type === 'project' || type === 'competition') {
            ntype = type + 'detail';
        } else if (type === 'questionBase') {
            ntype = "questionsBaseDetail";
            eid=_e.nodeid;
        }else if(type === 'myTrain'){
            let panoId = await getPanoNodeId(_e.pid)
            let taskId = _e.id
            if(panoId){
                ntype = 'myTrain'
                eid = _e.pid
                setTimeout(() => {
                    setNeedPrompt(false);
                    debugger
                    props.history.push({
                        pathname: `/${ntype}/${eid}/${panoId}/myTrain/noTask`,
                        params: {
                           title:_e.title || _e.name,
                           data:_e,
                           backUrl:`/learn`,
                           type: 'myTrain'
                        }
                    })
                }, 50)
            }else{
                Dialog.alert({
                    content: intl.formatMessage({ id: 'tip.noSession' }),
                    closeOnMaskClick: true,
                })
            }
            return;
        }else{
            ntype = type;
        }
        setTimeout(() => {

            setNeedPrompt(false);
            props.history.push({
                pathname: `/${ntype}/${eid}`,
                params: {
                    title: _e.title || _e.name,
                    data: _e,
                    backUrl: `/mytask/${type}`
                }
            })
        }, 50);
        

    }
    const getPanoNodeId=async (id)=>{
        let res = await post("/trainPano/panoPractice/checkPanoPractice", {id: id})
        let panoSceneStr = res.data.data.panoScenes;
        let list = JSON.parse(panoSceneStr);
        if(list.length>0){
            // 排序
            let createTime = ''
            let num = 0
            for(let i=0;i<list.length;i++){
                let panoNodes = JSON.parse(list[i].panoNodes)
                for(let j=0;j<panoNodes.length;j++){
                    if(!panoNodes[j].valve){
                        if(createTime == '' || panoNodes[j].createTime<createTime){
                            createTime = panoNodes[j].createTime
                            num = i
                        }
                    }
                }
            }
            return list[num].id;
        }else{
            return null
        }
    }
    const [needPrompt, setNeedPrompt] = useState(true);
    const [from_my_custom_modal,set_from_my_custom_modal]=useState(false);

    const getMore = async() =>{
        debugger
        let curtype= props?.match?.params?.type;
        if(curtype) {
            let newPage = {...page,page:parseInt(page.page) + 1}
            let func = methodName[curtype]
            setPage(newPage)
            setHasMore(false)
            func(newPage).then((res) => {
                changeStatus(res)
            })
        }
        
        // getKonwledgeData(config.type, dispatch,newPage,getback)
        return false
    }

    const getback = (res) => {
        console.log('res',res)
        if(res.data.rows?.length>0) {
            setHasMore(true)
        }else {
            setatEnd(true)
            setHasMore(false)
        }

    }

    const changeStatus = (responen) => {
        debugger
        if (responen.status === 200 && responen.data) {//执行成功
            let _resData = special ? responen.data.forStudy : responen.data
            
            if (_resData.total > 0) {//有数据
                setStatus('loadSuccess');
                if (_resData.data) {
                    setData([...list,..._resData.data]);
                    // if (_resData.data.length !== page.rows) {
                    //    setStatus('noData');
                    // }
                }
                // setPageNo(params.page);//初始化页号
                
            } else {//无数据
                setStatus('noData');
                setData([]);
            }
            if(responen.data.data?.length>0) {
                setHasMore(true)
            }else {
                setatEnd(true)
                setHasMore(false)
            }
        } else {
            setStatus("loadFail")
        }
    }

    return (<PageWrap className="myTaskPage" headerRender={headerRender} status={jstatus} pullRefresh={false}>
        <Prompt
            when={needPrompt}
            message={() => {
                if (!from_my_custom_modal) {

                    setTimeout(() => {
                        set_from_my_custom_modal(true);
                        props.history.push("/learn") 
                    }, 50);

                }
                return from_my_custom_modal;

            }}
        />
        <div className="myTaskCont" style={{height:'100%',overflow:'auto'}}>
            
            {/* <JRoll scrollY={true} height={`${height}px`} status={status} callback={() => { pageCallback() }}> */}
                {
                    list.map((_e, _i) => {
                        return <>

                        <ListItem
                            key={_e.id}
                            imgUrl={_e.imgUrl}
                            title={_e.title || _e.name}
                            desc={_e.profile || _e.remark}
                            start={_e.start ?  _e.start : ""}
                            end={_e.end ? _e.end : ""}
                            updateTime={_e.lastUpdate}
                            onClick={() => { goDetail(_e) }}>
                        </ListItem>
                        {/* {
                            type && type == 'myTrain' && _e?.isSubmit?
                                <div className='historyIcon' onClick={()=>{goHistory(_e.pid)}}></div>
                            :''
                        } */}
                        </>
                    })
                }

            {/* </JRoll> */}
            <InfiniteScroll loadMore={getMore} hasMore={hasMore} threshold={10}>
                {
                    !atEnd?<span>{intl.formatMessage({ id: 'tip.loading' })}</span>:<span>{intl.formatMessage({ id: 'tip.nomoreData' })}</span>
                }
            </InfiniteScroll>
        </div>
    </PageWrap>);
}

export default memo(MyTask);