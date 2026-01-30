/*
 * @Date: 2023-01-05 10:42:21
 * @LastEditTime: 2024-06-12 11:25:32
 * @FilePath: \OTSPhone\src\page\Center\index.js
 * @Description: 
 */
import React, { useReducer } from "react";
import { WhiteSpace} from 'antd-mobile';
import { tabConfig } from "./config.js";
import CenterListTab from "./centerTab.js";
import { todoReducer, initTodoNums, CenterContext } from "./reducer.js";
import "./center.less";
import { useEffect } from "react";



const Center = (props) => {

    const clickTitle = (type)=>{
        if(type === 'knowledge'){
            props.history.push(`/knowledge`);
        }else if(type === 'questionsBase'){
            props.history.push(`/questionsbase`);
        }else{
            props.history.push(`/centerdetail/${type}`);
        }
    } 

    useEffect(()=>{
        window.history.pushState(null,null,document.URL);
    })


    let store = useReducer(todoReducer, initTodoNums);
    return (
        //希望子组件共享状态使用Context上下文
        <CenterContext.Provider value={store}>
            <div className="CenterPage">
                <ul className="c-FBH centerHeader" >
                    {
                        tabConfig.map((val) => {
                            return <li className="centerItem" key={`item_${val.type}`}  onClick={()=>{clickTitle(val.type)}}>
                                <div className={`itemIcon ${val.type}`}></div>
                                <div className="itemName" >{val.title}</div>
                            </li>
                        })
                    }
                </ul>
                {/* <WhiteSpace size="md" style={{backgroundColor:'#f6f6f6'}}></WhiteSpace> */}
                <CenterListTab className="centerTabBarConn" {...props}> </CenterListTab>
            </div>
        </CenterContext.Provider>

    );
}

export default Center;