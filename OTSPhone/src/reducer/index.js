import React from "react";

// 默认的公共数据
let initState = {
    "userName": "",
    "token": "",
    "continue":true,
}

function loginReducer(state={}, action) {
    
    switch(action.type){
        case "login": // 登陆
            return {...state, ...action.data};
        case "timer":
            return {...state, ...action.data};
        default: 
            return {...state}; 
    }
}

const context = React.createContext();

export {
    loginReducer,
    initState,
    context,
}
