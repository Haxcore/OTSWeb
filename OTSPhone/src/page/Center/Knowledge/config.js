/*
 * @Date: 2022-10-08 16:48:22
 * @LastEditTime: 2024-07-05 17:53:32
 * @FilePath: \OTSPhone\src\page\Center\Knowledge\config.js
 * @Description: 
 */
import { FormattedMessage } from 'react-intl';
 
// 顶部知识库类型
export const bases = [
    { title: <FormattedMessage id="train.resourceLibrary" />,type:'resource',authorityid:'4000_45',id:'7'},
    { title: <FormattedMessage id="train.courseLibrary" />,type:'courseware',authorityid:'4000_46',id:'8' },
    { title:<FormattedMessage id="train.bookLibrary" />,type:'library',authorityid:'4000_48',id:'10' },
    { title: <FormattedMessage id="train.videoLibrary" />,type:'video',authorityid:'4000_47',id:'9' }
]
 


export const basesType = {
  resource:<FormattedMessage id="train.resourceRep" />,
  courseware:<FormattedMessage id="train.courseRep" />,
  library:<FormattedMessage id="train.bookRep" />,
  video:<FormattedMessage id="train.videoRep" />
}

export const newList =[{
    name: <FormattedMessage id="train.resourceLibrary" />,
    iconClass: "resource-icon",
    key: "resource",
    type: "resource",
    authorityid:'4000_45'
  },
  {
    name: <FormattedMessage id="train.courseLibrary" />,
    iconClass: "courseware-icon",
    key: "courseware",
    type: "courseware",
    authorityid:'4000_46'
  },
  {
    name: <FormattedMessage id="train.bookLibrary" />,
    iconClass: "library-icon",
    key: "library",
    type: "library",
    authorityid:'4000_48'
  },
  {
    name: <FormattedMessage id="train.videoLibrary" />,
    iconClass: "video-icon",
    key: "video",
    type: "video",
    authorityid:'4000_47'
  }]