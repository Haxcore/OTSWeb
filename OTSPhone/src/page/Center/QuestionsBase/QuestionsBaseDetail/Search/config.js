import { FormattedMessage } from 'react-intl';
 
// 顶部知识库类型
export const bases = [
    { title: <FormattedMessage id="course.all" /> },
    { title: <FormattedMessage id="practice.single" /> },
    { title: <FormattedMessage id="practice.multiSelect" /> },
    { title: <FormattedMessage id="practice.judge" /> },
    { title: <FormattedMessage id="practice.fillQue" />},
    { title: <FormattedMessage id="practice.easy" /> },
]
/*
 selectQuestion:"",
            mulselectQuestion"",
            judgeQuestionNum:"",
            essayQuestionNum:"",
             fillQuestionPoint:"",

*/


export const newList =[{
    name: <FormattedMessage id="course.all" />,
    iconClass: "resource-icon",
    key: "all",
    type: "all"
  },
  {
    name: <FormattedMessage id="practice.single" />,
    iconClass: "resource-icon",
    key: "SingleSelectQuestion",
    type: "SingleSelectQuestion"
  },
  {
    name: <FormattedMessage id="practice.multiSelect" />,
    iconClass: "resource-icon",
    key: "MultSelectQuestion",
    type: "MultSelectQuestion"
  },
  {
    name: <FormattedMessage id="practice.judge" />,
    iconClass: "resource-icon",
    key: "JudgeQuestion",
    type: "JudgeQuestion"
  },
  {
    name: <FormattedMessage id="practice.fillQue" />,
    iconClass: "resource-icon",
    key: "FillQuestion",
    type: "FillQuestion"
  },
  {
    name: <FormattedMessage id="practice.easy" />,
    iconClass: "resource-icon",
    key: "EssayQuestion",
    type: "EssayQuestion"
  },

]