/*
 * @Date: 2022-10-08 16:48:22
 * @LastEditTime: 2024-06-05 10:49:25
 * @FilePath: \OTSPhone\src\page\Center\QuestionsBase\QuestionAnswer\config.js
 * @Description: 
 */
import { FormattedMessage } from 'react-intl';

export const qType = {
        selectquestionexam: <FormattedMessage id="practice.single" />,
        mulselectquestionexam: <FormattedMessage id="practice.multiSelect" />,
        judgequestionexam: <FormattedMessage id="practice.judge" />,
        fillquestionexam: <FormattedMessage id="practice.fillQue" />,
        essayquestionexam: <FormattedMessage id="practice.easy" />,
}

export const sheetType = [

        {
                type: "selectquestionexam",
                desc:<FormattedMessage id="practice.single" />
               
        },
        {
                type: "mulselectquestionexam",
                desc:<FormattedMessage id="practice.multiSelect" />
                
        },
        {
                type: "judgequestionexam",
                desc:<FormattedMessage id="practice.judge" />
               
        },
        {
                type: "fillquestionexam",
                desc:<FormattedMessage id="practice.fillQue" />
               
        },
        {
                type: "essayquestionexam",
                desc:<FormattedMessage id="practice.easy" />
        }
] 
 