/*
 * @Date: 2023-11-13 13:54:29
 * @LastEditTime: 2024-05-31 10:48:54
 * @FilePath: \OTSPhone\src\page\Learn\reducer.js
 * @Description: 
 */
import React from "react";
// 待办的初始化数据 
export let initTodoNums = {
    "course": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "exam": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "questionnaire": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "class": {
        status: "loading",
        nums: 0,
        data: []
    },
    "questionBase": {
        status: "loading",
        nums: 0,
        data: []
    },
    "myTrain": {
        status: "loading",
        nums: 0,
        data: []
    },
    "project": {
        status: "loading",
        useful: 0,
        data: []
    },
    "skillTrain": {
        status: "loading",
        useful: 0,
        data: []
    },
    "competition": {
        status: "loading",
        useful: 0,
        data: []
    },
}

export function todoReducer(state={}, action){
    let newstate = Object.assign({}, state);
    switch(action.type){
        case "course": 
            newstate.course.status = action.data.status;
            newstate.course.nums = action.data.nums;
            newstate.course.data = action.data.data
            return newstate;
        case "exam":
            newstate.exam.status = action.data.status;
            newstate.exam.nums = action.data.nums;
            newstate.exam.data = action.data.data
            return newstate;
        case "questionnaire":
            newstate.questionnaire.status = action.data.status;
            newstate.questionnaire.nums = action.data.nums;
            newstate.questionnaire.data = action.data.data
            return newstate;
        case "class":
            newstate.class.status = action.data.status;
            newstate.class.nums = action.data.nums;
            newstate.class.data = action.data.data
            return newstate;
        case "questionBase":
            newstate.questionBase.status = action.data.status;
            newstate.questionBase.nums = action.data.nums;
            newstate.questionBase.data = action.data.data
            return newstate;
        case "myTrain":
            newstate.myTrain.status = action.data.status;
            newstate.myTrain.nums = action.data.nums;
            newstate.myTrain.data = action.data.data
            return newstate;
        case "project":
            newstate.project.status = action.data.status;
            newstate.project.nums = action.data.nums;
            newstate.project.data = action.data.data
            return newstate;    
        case "skillTrain":
            newstate.skillTrain.status = action.data.status;
            newstate.skillTrain.nums = action.data.nums;
            newstate.skillTrain.data = action.data.data
            return newstate;    
        case "competition":
            newstate.competition.status = action.data.status;
            newstate.competition.nums = action.data.nums;
            newstate.competition.data = action.data.data
            return newstate;
        default:
            return initTodoNums
    }
}

export const LearnContext = React.createContext();
