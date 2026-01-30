/*
 * @Date: 2022-10-08 16:48:22
 * @LastEditTime: 2024-05-15 11:04:35
 * @FilePath: \OTSPhone\src\reducer\trainDetailReducer.js
 * @Description: 
 */
//课程、考试、班级的初始化数据
export let initTodoState = {
    "course": {
        status: "loading",
        useful: 0,
        data: [],
    },
    "exam": {
        status: "loading",
        useful: 0,
        data: [],
    },
    "questionnaire": {
        status: "loading",
        useful: 0,
        data: [],
    },
    "class": {
        status: "loading",
        useful: 0,
        data: []
    },
}

export function todoReducer(state={}, action){
    let newState = Object.assign({}, state);
    console.log('todoReducer,',action)
    switch(action.type){
        case "course": 
            newState.course.status = action.data.status;
            newState.course.useful = action.data.useful;
            newState.course.data = action.data.data
            return newState;
        case "exam":
            newState.exam.status = action.data.status;
            newState.exam.useful = action.data.useful;
            newState.exam.data = action.data.data
            return newState;
        case "questionnaire":
            newState.questionnaire.status = action.data.status;
            newState.questionnaire.useful = action.data.useful;
            newState.questionnaire.data = action.data.data
            return newState;
        case "class":
            newState.class.status = action.data.status;
            newState.class.useful = action.data.useful;
            newState.class.data = action.data.data
            return newState;
        default:
            return initTodoState
    }
}
