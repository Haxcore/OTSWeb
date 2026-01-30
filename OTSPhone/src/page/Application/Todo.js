import { useEffect, useContext } from "react";
import { ApplicationContext } from "./reducer.js";
import {queryWorkWaitingData} from "./../../util/request.js";

export default  function Todo({data}){
    const [state,dispatch] = useContext(ApplicationContext);
    const tag = data.tag;
    
    useEffect(()=>{    //组件渲染后调用，如果有返回值则在组件销毁时调用
        queryWorkWaitingData({ dayFilter: tag})
    },[tag]);//传入tag值，如果没有变化不会重新渲染
   
    return <li key={data.key} className="todoItem applicaiton">
        <div className={`todoIcon ${data.iconClass}`}></div>
        <div className="nums">{state[data.type].nums}</div>
        <div className="name">{data.name}</div>
    </li>
}