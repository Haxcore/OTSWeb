import { useEffect, useContext } from "react";
import { LearnContext } from "./reducer.js";
import { getHomeWaitingNums } from "./../../util/request.js";

export default  function Todo({data, onClick=()=>{}}){
    const [state,  dispatch ] = useContext(LearnContext);
    const type = data.type;
    
    useEffect(()=>{
        getHomeWaitingNums(type, dispatch)
    }, [type, dispatch]);
   
    return <li key={data.key} className="todoItem" onClick={onClick}>
        <div className={`todoIcon ${data.iconClass}`}></div>
        <div className="nums">{state[data.type].nums || 0}</div>
        <div className="name">{data.name}</div>
    </li>
}