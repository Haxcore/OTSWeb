/*
 * @Date: 2022-10-08 16:48:24
 * @LastEditTime: 2024-06-14 10:08:24
 * @FilePath: \OTSPhone\src\page\Examination\records.js
 * @Description: 
 */
import {Steps,WhiteSpace,Button,List} from "antd-mobile";
import "./index.less";
import { FormattedMessage,useIntl  } from 'react-intl';

const Records=({_e,history,examinationId,callBack,setRoute})=>{
    const {record,canlookscore,checkPermission}=_e;
    const intl = useIntl();

    //点击查看报告按钮
    const onClickReport = (_e) => {
        setTimeout(() => {
            if (setRoute) {
                setRoute()
            }
            //跳转到查看报表页面，展示答题卡，且标识答题卡完成情况
            history.push({
                pathname: `/examinatioReport`,
                id: _e.id,//"e727508e-374f-41d5-956f-68395fe6c214"
                canlookscore: canlookscore,
                canlookanswer: checkPermission,
                callback: () => {
                    history.push({
                        pathname: `/exam/${examinationId}`,
                        params: {
                            callBack: callBack,
                            backUrl: `/learn`
                        }
                    })
                }
            })
        }, 50);

    }
    return    <div style={{width:"100%"}}>
                {/* <WhiteSpace size="lg" /> */}
                <div className="my-list">
                    {record.map((_e,_index)=>{
                        const {isMarked,isPass,getScore}=_e;
                        return <div className="record-list" key={`${_e.id}_recordList`}>
                                    <div className="progress"  key={`${_e.id}_progress`}>
                                        <div className="cirle"></div>
                                        <div className={_index+1 === record.length ? 'unline' :"line"}></div>
                                    </div>
                                    <div className="record-detail"  key={`${_e.id}_detail`}>
                                        <div className="record-content">
                                            <div className="top">
                                                <span className="score">{canlookscore !== '0'  && isMarked ? `${intl.formatMessage({ id: 'label.owerScore' })}：${parseFloat(getScore.toFixed(2))}`: isMarked?<FormattedMessage id="label.reviewed" />:<FormattedMessage id="label.unreviewed" />}</span>
                                                <span className={isMarked?isPass?"passed":"unpassed":""} >{isMarked?isPass?<FormattedMessage id="label.pass" />:<FormattedMessage id="label.fail" />:""}</span>
                                            </div>
                                            <div className="time">{_e.endTime.slice(0,10)}</div>
                                        </div>
                                        <div className="record-btn">
                                          <Button  disabled={!isMarked} onClick={()=>onClickReport(_e)}><FormattedMessage id="exam.viewReport" /></Button>
                                        </div>
                                    </div>
                                </div>
                    })}
                    
                </div>
                {/* <List className="my-list">
                    {
                        record.map((_e,_index)=>{
                            const {isMarked,isPass,getScore}=_e;
                             
                            //判断批阅以及是否及格
                            return  <List.Item multipleLine  extra={<Button className="checkReport_Btn" disabled={!isMarked} onClick={()=>onClickReport(_e)}>查看报告</Button>} >
                                        <div style={{display:"flex"}}>
                                            <div className="title">{canlookscore !== '0'  && isMarked ? `得分:${parseFloat(getScore.toFixed(2))}`: isMarked?"已批阅":"未批阅"}</div>
                                            {
                                                canlookscore !== '0' && isMarked?<div className="passStatus" style={{background:isPass?"#2F9631":"#B00020"}}>
                                                    <div className="inner">{isMarked?isPass?"及格":"不及格":""}</div>
                                                </div>:""   
                                            }                                     
                                        </div> 
                                        <List.Item.Brief>{_e.endTime}</List.Item.Brief>
                                    </List.Item>
                            //<Steps.Step title="已批阅" status="finish"  description=/>
                        })
                    }
                   
                </List> */}
              </div>

}
export default Records;