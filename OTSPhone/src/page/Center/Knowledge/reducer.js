/* eslint-disable no-duplicate-case */
import React from "react";
// 待办的初始化数据 
let stateData = {
    "resource": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "courseware": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "library": {
        status: "loading",
        nums: 0,
        data: []
    },
    "video": {
        status: "loading",
        nums: 0,
        data: []
    },
}

function todoReducer(state = {}, action) {

    let newstate = Object.assign({}, state);
    switch (action.type) {
        case "resource":
            newstate.resource.status = action.data.status;
            newstate.resource.nums = action.data.nums;
            newstate.resource.data = action.data.data
            return newstate;
        case "loadresource":
            newstate.resource.data = [...state.resource.data, ...action.data.data];
            return newstate;
        case "courseware":
            newstate.courseware.status = action.data.status;
            newstate.courseware.nums = action.data.nums;
            newstate.courseware.data = action.data.data
            return newstate;
        case "loadcourseware":
            newstate.courseware.data = [...state.courseware.data, ...action.data.data];
            return newstate;
        case "library":
            newstate.library.status = action.data.status;
            newstate.library.nums = action.data.nums;
            newstate.library.data = action.data.data
            return newstate;
        case "loadlibrary":
            newstate.library.data = [...state.library.data, ...action.data.data];
            return newstate;
        case "video":
            newstate.video.status = action.data.status;
            newstate.video.nums = action.data.nums;
            newstate.video.data = action.data.data
            return newstate;
        case "loadvideo":
            newstate.video.data = [...state.video.data, ...action.data.data];
            return newstate;        
        default:
            return stateData;
    }
}

const BaseContext = React.createContext();

export {
    stateData,
    todoReducer,
    BaseContext
}
