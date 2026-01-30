/*
 * @Date: 2023-11-13 13:54:30
 * @LastEditTime: 2024-06-03 15:32:23
 * @FilePath: \OTSPhone\src\page\MyTask\config.js
 * @Description: 
 */
import { queryClassWaitingData, queryCollectRepository, queryCourseWaitingData, queryExamWaitingData, queryQuestionnaireData, queryMyTrain,queryMySGroup,queryMyTalentTrainList,queryMyCompetition } from "./../../util/request";
import { FormattedMessage } from 'react-intl';

export const pageTitle = {
    "course": <FormattedMessage id="main.myCourse" />,
    "exam": <FormattedMessage id="main.myExam" />,
    "questionnaire": <FormattedMessage id="main.myQuestionaire" />,
    "class": <FormattedMessage id="main.myClass" />,
    "questionBase": <FormattedMessage id="menu.myQuestionBank" />,
    "skillTrain":<FormattedMessage id="main.skill" />,
    "project": <FormattedMessage id="main.project" />,
    "competition": <FormattedMessage id="menu.competition" />,
};

export const methodName = {
    "course": queryCourseWaitingData,
    "exam": queryExamWaitingData,
    "questionnaire": queryQuestionnaireData,
    "class": queryClassWaitingData,
    "questionBase":queryCollectRepository,
    "skillTrain":queryMyTalentTrainList,
    "project":queryMySGroup,
    "myTrain": queryMyTrain,
    "competition": queryMyCompetition,
} 