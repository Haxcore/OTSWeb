/*
 * @Date: 2024-05-17 10:20:46
 * @LastEditTime: 2024-06-14 10:09:02
 * @FilePath: \OTSPhone\src\page\MyCredit\TodayCredit\index.js
 * @Description: 
 */
/*
 * @Date: 2024-05-17 10:20:46
 * @LastEditTime: 2024-06-03 17:08:15
 * @FilePath: \OTSPhone\src\page\MyCredit\TodayCredit\index.js
 * @Description: 
 */
import { Button, Icon,  Modal,  NavBar } from "antd-mobile"
import { useEffect,useCallback } from "react"
 import {Account} from 'sm-js-native'
import { appLogOut,getCurrentToken,updateUserInfoByToken,clearToken} from "../../../util/request"
 import "./index.less"
import { useState } from "react"
import { useContext } from "react"
import { context  } from "../../../reducer" 
import { QuestionCircleOutline} from 'antd-mobile-icons'
import { Empty,ProgressBar,Divider } from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';


const MissionItem = (props) => {
    const { item} = props
    let percentage = (item?.task?.overcomeCredit / item?.task?.maxCredit) * 100;
    console.log('missionItem',percentage,item)

    return (
        <div className="missionItem">
           <div className="missionItem-name">{item.credit.code}:{item.credit.name}({item?.task?.name})</div>
           {/* <div className="missionItem-desc">{item?.overTime}</div> */}
           {
               item.credit.remark?<div className="missionItem-desc">{item.credit.remark}</div>:''
           }
           <div className="missionItem-desc">{item?.task.finishType}上限{item.task.maxCredit}分</div>
           <div className="missionItem-desc"><FormattedMessage id="point.alreadyReceived" /><span className="getpoints">{item.task.overcomeCredit}</span>分</div>
           <div className="missionItem-process">
                <ProgressBar percent={percentage} style={{
                    '--fill-color':`linear-gradient(to right, #FFA658, #DE192E)`,
                    '--track-color': `#DCDCDC`,
                    '--track-width': '0.25rem',
                    width:'80%'
                }} />
                <div className="missionItem-points">
                <span className="getpoints">{percentage}%</span>
                </div>
           </div>
        </div>
    )
}

const TodayCredit = (props) => {
    const { data,title } = props
    const intl = useIntl();

    return (
        <div className="TodayCredit" >
            <div className="nomal-card">
                <div className="TodayCredit-top">{title}<FormattedMessage id="point.earnPoints" /> <span style={{color:'#DF1C2F',fontSize:'0.4rem'}}>{data.dailyTotal}分</span></div>
                {
                    data?.data?.length?
                    data?.data.map(item => {
                        return(
                            <MissionItem 
                            item={item}
                            />
                        )
                    })
                    :
                    <Empty
                        style={{ padding: '64px 0' }}
                        description={intl.formatMessage({ id: 'tip.noData' })}
                        />

                }
                
            </div>
        
        </div>

    
    );
}
export default TodayCredit;