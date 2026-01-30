/*
 * @Date: 2022-10-08 16:48:21
 * @LastEditTime: 2024-05-31 15:38:57
 * @FilePath: \OTSPhone\src\components\TabsControl\config.js
 * @Description: 
 */
import { FormattedMessage } from 'react-intl';
// 底部按钮的配置
export const tabConfig = [
    {
      title: <FormattedMessage id="menu.newClass" />,
      type: "newClass",
    },
    {
      title: <FormattedMessage id="menu.newCourse" />,
      type: "newCourse"
    },
    {
      title: <FormattedMessage id="menu.newExercise" />,
      type: "newExercise"
    }
]
export const showRouter = ["/newClass", "/newCourse", "/newExercise"]