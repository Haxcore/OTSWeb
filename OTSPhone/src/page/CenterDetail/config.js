/*
 * @Date: 2023-01-05 10:42:24
 * @LastEditTime: 2024-06-05 10:04:11
 * @FilePath: \OTSPhone\src\page\CenterDetail\config.js
 * @Description: 
 */
import {queryApplyCourseWaitingData , queryApplyTrainClassWaitingData,queryApplyExamWaitingData}  from "./../../util/request";
import { FormattedMessage } from 'react-intl';

export const pageTitle = {
    "coursecenter":  <FormattedMessage id="menu.courseCenter" />,
    "exercise": <FormattedMessage id="menu.practiceCenter" />,
    "knowledge": <FormattedMessage id="menu.knowledgeBase" />,
    "classcenter":  <FormattedMessage id="menu.classCenter" />,
    "examcenter":  <FormattedMessage id="menu.examCenter" />,
};

export const methodName = {
    "coursecenter": queryApplyCourseWaitingData,
    "classcenter": queryApplyTrainClassWaitingData,
    "examcenter":queryApplyExamWaitingData,
} 