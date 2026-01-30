import { useContext , useEffect } from "react";
import { Icon } from "antd-mobile";
import {Dialog} from 'antd-mobile-v5'

import { LearnContext } from "./reducer.js";
import Jroll from "./../../components/Jroll";
import StatusBox from "./../../components/StatusBox";
import CourseDefaultImg from "./../../images/courseDefaultBg.png";
import ClassDefaultImg from "./../../images/classDefaultBg.png";
import ExamDefaultImg from "./../../images/examDefaultBg.png";
import QuestionBaseDefaultImg from "./../../images/default.jpg";

import  { getHomeWaitingNums, post } from "./../../util/request.js";
import { FormattedMessage,useIntl  } from 'react-intl';

const SHOW_MORE_NUMS = 3;

// 根据类型不同，显示的不同的默认图片
const defalutImgSet = {
    "course": `url(${CourseDefaultImg})`,
    "class": `url(${ClassDefaultImg})`,
    "questionnaire": `url(${ExamDefaultImg})`,
    "exam": `url(${ExamDefaultImg})`,
    "questionBase": `url(${QuestionBaseDefaultImg})`,
    "project": `url(${CourseDefaultImg})`,
    "skillTrain": `url(${ClassDefaultImg})`,
    "myTrain": `url(${QuestionBaseDefaultImg})`,
    "competition": `url(${CourseDefaultImg})`,
};

const ItemDetail = ({ config, history }) => {
    const intl = useIntl();

    const [ state, dispatch ] = useContext(LearnContext);
    const type = config.type;
    const data = state[type];
    const reload = ()=> {
        getHomeWaitingNums(config.type, dispatch)
    }

    useEffect(()=>{
        getHomeWaitingNums(type, dispatch)
    }, [type, dispatch]);

    
    const clickTitle = ()=>{
        history.push(`/mytask/${type}`);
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
    async function goHistory(id, event){
        let panoId = await getPanoNodeId(id)
        if(panoId){
            history.push({
                pathname: `/myTrain/${id}/${panoId}/seeTrain`,
                params: {
                   backUrl:`/learn`
                }
            })
        }else{
            Dialog.alert({
                content: intl.formatMessage({ id: 'scene.nosence' }),
                closeOnMaskClick: true,
            })
        }
    }
    const goDetail=async (_e)=> {
        let ntype="";
        let eid=_e.id;
        if (type === 'course' || type === 'class' ||  type === 'project' ||  type === 'competition') {
            ntype = type+'detail';
        } else if (type === 'questionBase') {
            ntype = "questionsBaseDetail";
            eid=_e.nodeid;
        }else if(type === 'myTrain'){
            let panoId = await getPanoNodeId(_e.pid)
            if(panoId){
                ntype = 'myTrain'
                eid = _e.pid
                history.push({
                    pathname: `/${ntype}/${eid}/${panoId}/myTrain/noTask`,
                    params: {
                       title:_e.title || _e.name,
                       data:_e,
                       backUrl:`/learn`,
                       type: 'myTrain'
                    }
                })
                return;
            }else{
                Dialog.alert({
                    content: intl.formatMessage({ id: 'scene.nosence' }),
                    closeOnMaskClick: true,
                })
                return;
            }
        }else{
            ntype = type;
        }

        history.push({
            pathname: `/${ntype}/${eid}`,
            params: {
               title:_e.title || _e.name,
               data:_e,
               backUrl:`/learn`
            }
        })
    }
    return <div className="detailItem">
        <div className="title c-FBH" onClick={clickTitle}>
            <div className={`todoIcon ${config.iconClass}`}></div>
            <div className="name">{config.name}</div>
            {
                data && data.data && data.data.length > SHOW_MORE_NUMS ? <div className="more">
                    <FormattedMessage id="main.more" />
                    <Icon  type={"right"}color="#646464"/>
                </div> : null 
            }
        </div>
        <div className="contt">
        {
            data.status === "success" ? data.data && data.data.length > 0 ? <Jroll 
            className="itemUl" 
            id={`jroll_${config.key}`} 
            scrollY={false}
            options={{
                bounce: false
            }}>
                {
                    data.data.map((_e, _i)=>{
                        return <>
                            <li key={_e.id}  onClick={()=>goDetail(_e)}>
                                <div  className="bgImage"  style={{backgroundImage: _e.imgUrl ? "url("+_e.imgUrl+"),"+defalutImgSet[config.type] : defalutImgSet[config.type] }}></div>
                                <div  className="c-omit name">{_e.title || _e.name}</div>
                            </li>
                            {/* {
                                type && type == 'myTrain' && _e?.isSubmit?
                                <div className='historyIcon' onClick={()=>{goHistory(_e.pid)}}></div>:''
                            } */}
                        </>
                    })
                }
            </Jroll>: <StatusBox status={"null"} size={"sm"} /> : <StatusBox status={data.status} size={"sm"} onReload={reload}/>
        }
        </div>
    </div>;

}

export default ItemDetail;