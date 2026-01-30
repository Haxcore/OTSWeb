/* eslint-disable no-duplicate-case */
import React from "react";


/*

{
    name: "全部",
    iconClass: "resource-icon",
    key: "all",
    type: "all"
  },
  {
    name: "单选题",
    iconClass: "courseware-icon",
    key: "SingleSelectQuestion",
    type: "SingleSelectQuestion"
  },
  {
    name: "多选题",
    iconClass: "library-icon",
    key: "MultSelectQuestion",
    type: "MultSelectQuestion"
  },
  {
    name: "判断题",
    iconClass: "video-icon",
    key: "JudgeQuestion",
    type: "JudgeQuestion"
  },
  {
    name: "填空题",
    iconClass: "library-icon",
    key: "FillQuestion",
    type: "FillQuestion"
  },
  {
    name: "问答题",
    iconClass: "library-icon",
    key: "EssayQuestion",
    type: "EssayQuestion"
  },


*/



// 待办的初始化数据 
let stateData = {
    "all": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "SingleSelectQuestion": {
        status: "loading",
        nums: 0,
        data: [],
    },
    "MultSelectQuestion": {
        status: "loading",
        nums: 0,
        data: []
    },
    "JudgeQuestion": {
        status: "loading",
        nums: 0,
        data: []
    },
    "FillQuestion": {
        status: "loading",
        nums: 0,
        data: []
    },
    "EssayQuestion": {
        status: "loading",
        nums: 0,
        data: []
    },
}

function todoReducer(state = {}, action) {
    
    let newstate = Object.assign({}, state);
    switch (action.type) {
        case "all":
            newstate.all.status = action.data.status;
            newstate.all.nums = action.data.nums;
            newstate.all.data = action.data.data
            return newstate;
        case "loadall":
            newstate.all.data = [...state.all.data, ...action.data.data];
            return newstate;
        case "SingleSelectQuestion":
            newstate.SingleSelectQuestion.status = action.data.status;
            newstate.SingleSelectQuestion.nums = action.data.nums;
            newstate.SingleSelectQuestion.data = action.data.data
            return newstate;
        case "loadSingleSelectQuestion":
            newstate.SingleSelectQuestion.data = [...state.SingleSelectQuestion.data, ...action.data.data];
            return newstate;
        case "MultSelectQuestion":
            newstate.MultSelectQuestion.status = action.data.status;
            newstate.MultSelectQuestion.nums = action.data.nums;
            newstate.MultSelectQuestion.data = action.data.data
            return newstate;
        case "loadMultSelectQuestion":
            newstate.MultSelectQuestion.data = [...state.MultSelectQuestion.data, ...action.data.data];
            return newstate;
        case "JudgeQuestion":
            newstate.JudgeQuestion.status = action.data.status;
            newstate.JudgeQuestion.nums = action.data.nums;
            newstate.JudgeQuestion.data = action.data.data
            return newstate;
        case "loadJudgeQuestion":
            newstate.JudgeQuestion.data = [...state.JudgeQuestion.data, ...action.data.data];
            return newstate;
        case "FillQuestion":
            newstate.FillQuestion.status = action.data.status;
            newstate.FillQuestion.nums = action.data.nums;
            newstate.FillQuestion.data = action.data.data
            return newstate;
        case "loadFillQuestion":
            newstate.FillQuestion.data = [...state.FillQuestion.data, ...action.data.data];
            return newstate;
        case "EssayQuestion":
            newstate.EssayQuestion.status = action.data.status;
            newstate.EssayQuestion.nums = action.data.nums;
            newstate.EssayQuestion.data = action.data.data
            return newstate;
        case "loadEssayQuestion":
            newstate.EssayQuestion.data = [...state.EssayQuestion.data, ...action.data.data];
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
