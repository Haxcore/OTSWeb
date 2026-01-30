/*
 * @Date: 2023-11-13 13:54:28
 * @LastEditTime: 2024-06-03 13:26:54
 * @FilePath: \OTSPhone\src\page\Learn\config.js
 * @Description: 
 */
// 顶部待办的配置
import { FormattedMessage } from 'react-intl';

export const homeTodo = [
    {
        name: <FormattedMessage id="menu.myQuestionBank" />,
        iconClass: "questionBase",
        key: "questionsBaseNums",
        type: "questionBase"
    },
    {
        name: <FormattedMessage id="main.myClass" />,
        iconClass: "class",
        key: "classNums",
        type: "class"
    },
    {
        name:  <FormattedMessage id="main.myCourse" />,
        iconClass: "course",
        key: "courseNums",
        type: "course"
    },
    {
        name: <FormattedMessage id="main.myExam" />,
        iconClass: "exam",
        key: "examNums",
        type: "exam"
    },
    {
        name:<FormattedMessage id="main.myQuestionaire" />,
        iconClass: "questionnaire",
        key: "questionnaireNums",
        type: "questionnaire",
    },
    {
        name: <FormattedMessage id="main.project" />,
        iconClass: "project",
        key: "projectNums",
        type: "project",
    },
    {
        name: <FormattedMessage id="main.skill" />,
        iconClass: "skillTrain",
        key: "skillTrainNums",
        type: "skillTrain",
    },
    {
        name: <FormattedMessage id="menu.myTrain" />,
        iconClass: "myTrain",
        key: "myTrainNums",
        type: "myTrain",
    },
    {
        name: <FormattedMessage id="menu.competition" />,
        iconClass: "competition",
        key: "competitionNums",
        type: "competition",
    }
]