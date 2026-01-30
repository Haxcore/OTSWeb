/*
 * @Date: 2024-05-17 15:55:18
 * @LastEditTime: 2024-06-14 10:07:28
 * @FilePath: \OTSPhone\src\page\MyCredit\CreditRank\index.js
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
import gold_medal from "../../../images/credit/gold_medal.svg"
import silver_medal from "../../../images/credit/silver_medal.svg"
import bronze_medal from "../../../images/credit/bronze_medal.svg"
import { FormattedMessage,useIntl  } from 'react-intl';

const medalDict = {
    0:gold_medal,
    1:silver_medal,
    2:bronze_medal,
}
const rankColor = {
    0:'#FAD672',
    1:'#DFE3E6',
    2:'#DFB073 ',
}


const CreditRank = (props) => {
    const { data } = props
    const intl = useIntl();

    return (
        <div className="CreditRank" >
            <div className="CreditRank-top">
                <div className="warning-img"></div>
                <FormattedMessage id="point.only10" />
            </div>
            <div className="nomal-card">
                <div className="table-head">
                    <div className="head-rank"><FormattedMessage id="point.rank2" /></div>
                    <div className="head-empName"><FormattedMessage id="point.username" /></div>
                    <div className="head-empCode"><FormattedMessage id="point.usercode" /></div>
                    <div className="head-quartName"><FormattedMessage id="label.position" /></div>
                    <div className="head-totalCredit"><FormattedMessage id="point.pointsCount" /></div>
                </div>
                <div className="table-body">
                    {
                        data.data?.length?
                        data.data.map((item,index) => {
                            if(index<10) {
                                return(
                                    <div className="table-row">
                                        <div className="head-rank"><img src={medalDict[index]}/></div>
                                        <div className="head-empName">{item.empName}</div>
                                        <div className="head-empCode">{item.empCode}</div>
                                        <div className="head-quartName">{item.quartName}</div>
                                        <div className="head-empCode" style={{color:rankColor[index]?rankColor[index]:'#4073F2'}}>{item.totalCredit}</div>
                                    </div>
                                )
                            }
                        }):
                        <Empty
                        style={{ padding: '64px 0' }}
                        description={ intl.formatMessage({ id: 'tip.noData' })}
                        />
                    }
                  
                </div>
                
                
            </div>
        
        </div>

    
    );
}
export default CreditRank;