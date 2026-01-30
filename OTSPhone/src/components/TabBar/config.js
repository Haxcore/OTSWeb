/*
 * @Date: 2022-10-08 16:48:21
 * @LastEditTime: 2024-05-31 15:37:15
 * @FilePath: \OTSPhone\src\components\TabBar\config.js
 * @Description: 
 */
// 底部按钮的配置
import { FormattedMessage } from 'react-intl';

export const tabConfig = [
    {
      title: <FormattedMessage id="menu.myLearn" />,
      type: "learn"
    },
    {
      title: <FormattedMessage id="menu.studyCenter" />,
      type: "center"
    },
    {
      title: <FormattedMessage id="menu.workstation" />,
      type: "application"
    },
    {
      title: <FormattedMessage id="menu.me" />,
      type: "me"
    }
]
export const showRouter = ["/learn", "/center", "/application", "/me"]


// 底部按钮的配置
export const tabShopConfig = [
  {
    title: <FormattedMessage id="shop.shop" />,
    type: "shop"
  },
  {
    title: <FormattedMessage id="shop.order" />,
    type: "myOrders"
  },
  {
    title: <FormattedMessage id="shop.credit" />,
    type: "myCredit"
  },
]
export const showShopRouter = ["/shop", "/shop/myOrders", "/shop/myCredit"]