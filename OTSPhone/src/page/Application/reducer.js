import React from "react";
// 待办的初始化数据 
let initTodoNums = {
    "day": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "tday": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "mday": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "all": {
        status: "loading",
        nums: 0,
        data: []
    },
}

function todoReducer(state={}, action){
    let newstate = Object.assign({}, state);
    switch(action.type){
        case "day": 
            newstate.day.status = action.data.status;
            newstate.day.nums = action.data.nums;
            newstate.day.data = action.data.data
            return newstate;
        case "tday":
            newstate.tday.status = action.data.status;
            newstate.tday.nums = action.data.nums;
            newstate.tday.data = action.data.data
            return newstate;
        case "sday":
            newstate.sday.status = action.data.status;
            newstate.sday.nums = action.data.nums;
            newstate.sday.data = action.data.data
            return newstate;
        case "all":
            newstate.all.status = action.data.status;
            newstate.all.nums = action.data.nums;
            newstate.all.data = action.data.data
            return newstate;
        default:
            return initTodoNums
    }
}

const ApplicationContext = React.createContext();

export {
    initTodoNums,
    todoReducer,
    ApplicationContext
}
