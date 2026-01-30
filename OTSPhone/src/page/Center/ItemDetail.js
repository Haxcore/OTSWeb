import { useContext, useEffect } from "react";
import {Dialog,InfiniteScroll } from 'antd-mobile-v5'

import { CenterContext } from "./reducer.js";
import JRoll from "./../../components/Jroll";
import StatusBox from "./../../components/StatusBox";
import ListItem from "./../../components/ListItem";
import { useRequestPageData } from "./../../util/hooks.js";
import { useState } from "react";
import { getCenterData, post } from "./../../util/request.js";
import { FormattedMessage,useIntl  } from 'react-intl';

const ListDetail = ({ history, config }) => {
    const intl = useIntl();

    // 接收一个 context 对象（React.createContext 的返回值）并返回该 context 的当前值。
    // 当前的 context 值由上层组件中距离当前组件最近的 <MyContext.Provider> 的 value prop 决定。
    // 当组件上层最近的 <MyContext.Provider> 更新时，该 Hook 会触发重渲染，并使用最新传递给 MyContext provider 的 context value 值。
    // 即使祖先使用 React.memo 或 shouldComponentUpdate，也会在组件本身使用 useContext 时重新渲染。
    // 别忘记 useContext 的参数必须是 context 对象本身：
    const [state, dispatch] = useContext(CenterContext);
    const type = config.type;
    const data = state[type] ;
    const reload = () => {
        getCenterData(config.type, dispatch,page,getback)
    };

    const [height, setHeight] = useState(document.documentElement.clientHeight);
    const [page,setPage] = useState({page:1,rows:10});
    const [hasMore,setHasMore] = useState(true);
    const [atEnd,setatEnd] = useState(false);

    
  
    useEffect(() => {
        // ! 正式环境和本地环境不同。本地环境需要减去底部tab的高度

        let h=document.documentElement.clientHeight;

        let diffHeight = 0;

        if (document.querySelector(".centerHeader")) {
            diffHeight += document.querySelector(".centerHeader").offsetHeight;
        }
        getCenterData(config.type, dispatch,page,getback)
        // if (document.querySelector(".am-tabs-content-wrap")) {
        //     diffHeight += document.querySelector(".am-tabs-tab-bar-wrap").offsetHeight;
        // }

        // if (document.querySelector(".am-tab-bar")) {
        //     diffHeight += document.querySelector(".am-tab-bar").offsetHeight;
        // }

        // if (document.querySelector(".adm-tabs-tab-wrapper")) {
        //     diffHeight += document.querySelector(".adm-tabs-tab-wrapper").offsetHeight;
        // }
        if(document.querySelector(".adm-tabs-tab-list")) {
            diffHeight += document.querySelector(".adm-tabs-tab-list").offsetHeight;
        }
       
        if(document.querySelector(".adm-tabs-header")) {
            diffHeight += document.querySelector(".adm-tabs-header").offsetHeight;
        }

        const height = h - diffHeight -20;
        setHeight(height)
    }, [setHeight,type])

    // let [status, pageCallback] = useRequestPageData(getCenterData, config.type, dispatch);

    async function goDetail(type, id,title) {
        if (type === 'coursecenter') {// course : 课程详情
            history.push({
                pathname: `/coursedetail/${id}`,
                params: {
                   title:title,
                   backUrl:`/center`
                }
            })
        }else if(type === 'classcenter'){//class班级详情
            history.push({
                pathname: `/classdetail/${id}`,
                params: {
                   title:title,
                   backUrl:`/center`
                }
            })
        }else if(type === 'questionsbase'){//题库详情
            history.push({
                pathname: `/questionsBaseDetail/${id}`,
                params: {
                   title:title,
                   backUrl:`/center`
                }
            })
        }else if (type === 'examcenter') {//考试详情
            history.push({
                pathname: `/exam/${id}`,
                params: {
                   title:title,
                //    data:_e,
                   backUrl: `/center`
                }
            })
        }else if(type === 'myTraincenter'){
            let panoId = await getPanoNodeId(id)
            if(panoId){
                history.push({
                    pathname: `/myTrain/${id}/${panoId}/myTrain/noTask`,
                    params: {
                       backUrl:`/center`,
                       type: 'center'
                    }
                })
                return;
            }else{
                Dialog.alert({
                    content: intl.formatMessage({ id: 'tip.noSession' }),
                    closeOnMaskClick: true,
                })
                return;
            }
        }
    }
    async function goHistory(id, event){
        let panoId = await getPanoNodeId(id)
        if(panoId){
            history.push({
                pathname: `/myTrain/${id}/${panoId}/seeTrain/noTask`,
                params: {
                   backUrl:`/center`
                }
            })
        }else{
            Dialog.alert({
                content: intl.formatMessage({ id: 'tip.noSession' }),
                closeOnMaskClick: true,
            })
        }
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

    const getMore = async() =>{
        let newPage = {...page,page:parseInt(page.page) + 1}
        setPage(newPage)
        setHasMore(false)
        getCenterData(config.type, dispatch,newPage,getback)
        return false
    }
    const getback = (res) => {
        if(res.data.rows?.length>0) {
            setHasMore(true)
        }else {
            setatEnd(true)
            setHasMore(false)
        }

    }
    return <div className="detailItem">
        <div className="cont" style={{height:'calc(100vh - 4rem)',overflow: 'auto',}}>
            {
                data?.status === "success" ? (data.data.length > 0 ?
                    // <JRoll scrollY={true} id={`jroll_${config.type}`} height={height} className="JrollCenter" status={status} callback={() => { pageCallback() }} >
                    <div style={{height:'100%'}}>
                    {
                           type !== "questionsbase"&&type!=='myTraincenter' ? data?.data.map((_e, _i) => {
                                return <ListItem key={_e.cell[0]} imgUrl={_e.cell[9]}  title={_e.cell[1]} desc={_e.cell[6]} start={_e.cell[10]} end={_e.cell[11]}
                                    onClick={() => { goDetail(type, _e.cell[0],_e.cell[1]) }}>
                                </ListItem>

                            }):
                            data?.data.map((_e, _i) => {
                                return<>
                                    <ListItem key={_e.id} imgUrl=""  title={_e.name} desc={""} start={""} end={""} type={type} isSubmit={_e?.isSubmit}
                                        onClick={() => { goDetail(type, _e.id,_e.name) }}>
                                    </ListItem>
                                    {/* {
                                        type && type == 'myTraincenter' && _e?.isSubmit?
                                            <div className='historyIcon' onClick={()=>{goHistory(_e.id)}}></div>
                                        :''
                                    } */}
                                </>
                                 
                            })
                        }
                        <InfiniteScroll loadMore={getMore} hasMore={hasMore} threshold={10}>
                            {
                                !atEnd?<span>{intl.formatMessage({ id: 'tip.loading' })}</span>:<span>{intl.formatMessage({ id: 'tip.nomoreData' })}</span>
                            }
                        </InfiniteScroll>
                        </div>   
                    // </JRoll>
                    : <StatusBox status={"null"} size={"sm"} />) : <StatusBox status={data.status} size={"sm"} onReload={reload} />
            }
            
        </div>
        

        {/* <InfiniteScroll loadMore={test}  hasMore={test}/> */}
    </div>;
}

export default ListDetail;