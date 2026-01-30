/*
 * @Date: 2022-10-08 16:48:23
 * @LastEditTime: 2024-05-31 16:17:24
 * @FilePath: \OTSPhone\src\page\Application\config.js
 * @Description: 
 */
// 顶部待办的配置
import { FormattedMessage } from 'react-intl';
export const homeTodo = [
    {
        name: <FormattedMessage id="todo.todaysTodo" />,
        iconClass: "day",
        key: "dayNums",
        type: "day",
        tag:0
    },
    {
        name: <FormattedMessage id="todo.sevenDays" />,
        iconClass: "week",
        key: "tdayNums",
        type: "tday",
        tag:1
    },
    {
        name: <FormattedMessage id="todo.amonth" />,
        iconClass: "month",
        key: "mdayNums",
        type: "mday",
        tag:2
    },
    {
        name: <FormattedMessage id="course.all" />,
        iconClass: "all",
        key: "allNums",
        type: "all",
        tag:-1
    }
]
// 顶部待办的配置
export const WaitTodo = [
    {
        name: <FormattedMessage id="todo.todo" />,
        type:"wait"
    },
    {
        name: <FormattedMessage id="todo.approval" />,
        type:"check"
    },
    {
        name: <FormattedMessage id="todo.takeEffect" />,
        type:"active"
    },
    {
        name: <FormattedMessage id="todo.Reject" />,
        type:"disagress"
    },
    {
        name: <FormattedMessage id="todo.void" />,
        type:"dispress"
    }
]
export const ApplicationTodo = [
    {
        name: <FormattedMessage id="todo.teacherStation" />,
        type:"teacherStation"
    }
]
// 流程表单菜单
export const WorkFlow = [
    {
        name: <FormattedMessage id="todo.newProcess" />,
        type:"newForm",
        path:"/application/workFlow/newForm"
    },
    {
        name: <FormattedMessage id="todo.ToDoList" />,
        type:"wait",
        path:"/application/workFlow/wait"
    },
    {
        name: <FormattedMessage id="todo.completedTasks" />,
        type:"active",
        path:"/application/workFlow/active"
    },
    {
        name: <FormattedMessage id="todo.myRequests" />,
        type:"check",
        path:"/application/workFlow/myRequest"
    },
]