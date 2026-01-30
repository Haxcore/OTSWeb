/*
 * @Date: 2022-10-08 16:48:23
 * @LastEditTime: 2024-05-31 10:51:50
 * @FilePath: \OTSPhone\src\page\Learn\index.js
 * @Description: 
 */
import React, { useReducer } from "react";
import { NavBar } from 'antd-mobile';
import './learn.less';
import ItemDetail from "./ItemDetail.js";
import { homeTodo } from "./config.js";
import { todoReducer, initTodoNums, LearnContext } from "./reducer.js";
import PageWrap  from  "./../../components/PageWrap";
import { getHomeWaitingNums } from "../../util/request";
import { useState } from "react";
import { useEffect } from "react";
import { Prompt } from "react-router-dom";
import { hideLoading, showLoading } from "../../util/Axios";

export default function LearnTab(props) {
    
    let store = useReducer(todoReducer,  initTodoNums);
    const [state,dispatch]=store;

    const refresh=()=>{
        let questionBaseFunc = getHomeWaitingNums("questionBase", dispatch);
        let classFunc=getHomeWaitingNums("class", dispatch);
        let courseFunc=getHomeWaitingNums("course", dispatch);
        let examFunc=getHomeWaitingNums("exam", dispatch);
        let questionnaireFunc=getHomeWaitingNums("questionnaire", dispatch);
        let skillTrainFunc=getHomeWaitingNums("skillTrain", dispatch);
        let competitionFunc=getHomeWaitingNums("competition", dispatch);


        return  Promise.all([questionBaseFunc,classFunc,courseFunc,examFunc,questionnaireFunc,skillTrainFunc,competitionFunc]);
    }


    const [height, setHeight] = useState(document.documentElement.clientHeight);
    useEffect(() => {
         const height = document.documentElement.clientHeight -50;
        setHeight(height);
    }, [])

    useEffect(()=>{
        window.history.pushState(null,null,document.URL);
    })


     return <LearnContext.Provider  value={store}>
        
        {/* <NavBar mode="light" key="nav_bar" leftContent={"我的学习"}></NavBar> */}
        <PageWrap className="learnPage" onRefresh={refresh} pullRefresh={true} scrollToTopTarget=".learnPage .cont">
              <div className="cont" style={{height:`${height}px`,paddingBottom:"20pt",overflow:"auto"}}  >
                 {
                    homeTodo.map((_e, _i) => {
                        return <ItemDetail key={`item_${_e.key}`} config={_e}  history={props.history} />
                    })
                }
             </div>
        </PageWrap>
    </LearnContext.Provider>;
}