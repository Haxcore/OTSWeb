/*
 * @Date: 2024-07-05 11:03:37
 * @LastEditTime: 2024-07-05 16:14:53
 * @FilePath: \OTSPhone\src\routes\privateRoutes.js
 * @Description: 
 */

//权限控制路由
export const privateRoutes = [
  {
    path: '/questionsbase', // 题库中心
    authorityid:["_Train_PRACTICE_MGR"],
    exact: true,
  },
  {
    path: '/knowledge',
    authorityid:["4000_47","4000_48","4000_46","4000_45"],// 视频，图书，课件，资源
    exact: true,
    children:true
  },
  
];

