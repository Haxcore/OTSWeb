import React from "react";
// 待办的初始化数据 
let initTodoNums = {
    "matchWS":null,
    "matchQuestionData":{},//多人PK的题目信息
    "matchRoomInfo":{},//多人pk当前进入房间的信息，包含房间号、房间编码、pk人员信息{roomNo,roomid,userDataArray}
    "matchCorrentCount":0,//多人pK的答对题数
    // 授权信息
    startAuth:false,//是否开启授权
    bHasAuth:false,//是否有授权
    bHasTime:false,//是否有时间授权
    lLeftTime:'',//授权剩余时间
    showTrail:false,//是否展示试用时间
    trailTime:7205,//试用时间(两小时，每次减5，由于第一次就开始减，所以此处+5)
}

function todoReducer(state = {}, action) {
    let newstate = Object.assign({}, state);
    switch (action.type) {
        case 'matchWS':
                newstate.matchWS = action.data;
                return newstate;
        case 'matchQuestionData':
                newstate.matchQuestionData = action.data;
                return newstate;
        case 'matchRoomInfo':
                newstate.matchRoomInfo = action.data;
                return newstate;
        case 'matchCorrentCount':
                newstate.matchCorrentCount = action.data;
                return newstate;
        case "SAVE_STARTAUTH": 
                newstate.startAuth = action.data;
                return newstate;
        case "SAVE_BHASAUTH": 
                newstate.bHasAuth = action.data;
                return newstate;
        case "SAVE_BHASTIME":
                newstate.bHasTime = action.data;
                return newstate;
        case "SAVE_1LEFTTIME":
                newstate.lLeftTime = action.data;
                return newstate;
        case "SAVE_SHOWTRAIL":
                newstate.showTrail = action.data;
                return newstate;
        case "SAVE_TRAILTIME":
                newstate.trailTime = action.data;
                return newstate;
        default:
            return initTodoNums
    }
}

const QuestionsContext = React.createContext();

export {
    initTodoNums,
    todoReducer,
    QuestionsContext
}
