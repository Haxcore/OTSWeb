/*
 * @Date: 2023-11-13 13:54:23
 * @LastEditTime: 2024-07-11 10:18:00
 * @FilePath: \OTSPhone\src\page\Center\reducer.js
 * @Description: 
 */
import React from "react";
// 待办的初始化数据 
let initTodoNums = {
    "coursecenter": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "exam": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "classcenter": {
        status: "loading",
        nums: 0,
        data: []
    },
    "examcenter": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "questionsbase":{
        status: "loading",
        nums: 0,
        data: []
    },
    "myTraincenter":{
        status: "loading",
        nums: 0,
        data: []
    },
    "myWS":null
}

function todoReducer(state = {}, action) {
    let newstate = Object.assign({}, state);
    switch (action.type) {
        case "classcenter":
            newstate.classcenter.status = action.data.status;
            newstate.classcenter.nums = action.data.nums;
            newstate.classcenter.data = action.data.data
            return newstate;
        case 'loadclasscenter':
            

            newstate.classcenter.data = state.classcenter?.data?[...state.classcenter?.data, ...action.data.data]:action.data.data;
            

            return newstate;
        case "coursecenter":
            newstate.coursecenter.status = action.data.status;
            newstate.coursecenter.nums = action.data.nums;
            newstate.coursecenter.data = action.data.data;
            return newstate;
        case 'loadcoursecenter':
            newstate.coursecenter.data = [...state.coursecenter?.data, ...action.data.data];
            return newstate;
        case "examcenter":
            newstate.examcenter.status = action.data.status;
            newstate.examcenter.nums = action.data.nums;
            newstate.examcenter.data = action.data.data;
            return newstate;
        case 'loadexamcenter':
            newstate.examcenter.data = [...state.examcenter?.data, ...action.data.data];
            return newstate;
        case "questionsbase":
            newstate.questionsbase.status = action.data.status;
            newstate.questionsbase.nums = action.data.nums;
            newstate.questionsbase.data = action.data.data;
            return newstate;
        case 'loadquestionsbase':
            newstate.questionsbase.data = [...state.questionsbase?.data, ...action.data.data];
            return newstate;
        case 'myTraincenter':
            newstate.myTraincenter.status = action.data.status;
            newstate.myTraincenter.nums = action.data.nums;
            newstate.myTraincenter.data = action.data.data;
            return newstate;
        case 'myWS':
                newstate.myWS = action.data;
                return newstate;
        default:
            return initTodoNums
    }
}

const CenterContext = React.createContext();

export {
    initTodoNums,
    todoReducer,
    CenterContext
}
