/*
 * @Date: 2023-11-13 13:54:23
 * @LastEditTime: 2024-06-06 10:24:31
 * @FilePath: \OTSPhone\src\page\Center\config.js
 * @Description: 
 */
/*
 * @Date: 2023-11-13 13:54:23
 * @LastEditTime: 2024-05-31 15:47:08
 * @FilePath: \OTSPhone\src\page\Center\config.js
 * @Description: 
 */
import { FormattedMessage } from 'react-intl';
// 顶部待办的配置
export const tabs = [
  { title: <FormattedMessage id="menu.newClass" /> },
  { title: <FormattedMessage id="menu.newCourse" /> },
  { title: <FormattedMessage id="menu.newExam" /> },
  { title: <FormattedMessage id="menu.newQuestions" /> },
  { title: <FormattedMessage id="menu.newTrain" /> }
]

export const newList =[{
  name: <FormattedMessage id="main.class" />,
  iconClass: "class",
  key: "classNums",
  type: "classcenter"
},
{
  name: <FormattedMessage id="main.course" />,
  iconClass: "course",
  key: "courseNums",
  type: "coursecenter"
},
{
  name: <FormattedMessage id="main.exam" />,
  iconClass: "exam",
  key: "examNums",
  type: "examcenter"
},
{
  name: <FormattedMessage id="menu.questions" />,
  iconClass: "questions",
  key: "questionsNums",
  type: "questionsbase"
},
{
  name: <FormattedMessage id="menu.train" />,
  iconClass: "questions",
  key: "myTrainNums",
  type: "myTraincenter"
}]


export const imgList = [
  {
    name: "../../images/s1.jpg",
  },
  {
    name: "../../images/s2.jpg",
  },
  {
    name: "../../images/s3.jpg",
  }
]

export const tabConfig = [
  {
    title: <FormattedMessage id="menu.classCenter" />,
    type: "classcenter"
  },
  {
    title: <FormattedMessage id="menu.courseCenter" />,
    type: "coursecenter"
  },
  // {
  //   title: "练习中心",
  //   type: "exercise"
  // },
  {
    title: <FormattedMessage id="menu.examCenter" />,
    type: "examcenter"
  },
  {
    title: <FormattedMessage id="menu.knowledgeBase" />,
    type: "knowledge"
  },
  {
    title: <FormattedMessage id="menu.questions" />,
    type: "questionsBase"
  }
]