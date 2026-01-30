/*
 * @Date: 2023-01-05 10:42:27
 * @LastEditTime: 2024-06-11 15:57:37
 * @FilePath: \OTSPhone\src\page\Examination\detail.js
 * @Description: 
 */
import { Button, InputItem, TextareaItem, WhiteSpace, WingBlank } from "antd-mobile";
import "./index.less";
import {ParseTime} from './../../util'
import { FormattedMessage,useIntl  } from 'react-intl';

const Detail = ({ _e ,showExercise,goPreExercise}) => {
    const intl = useIntl();

    return <div className="my-list" >

        <WhiteSpace></WhiteSpace>
        <div className="title" key="title">
            {_e.title}
        </div>
        <div className="profile" >{_e.profile}</div>
        <WhiteSpace style={{backgroundColor:'#fafafa'}} size="sm"></WhiteSpace>
        <div className="detail">
            <div className="title-item"> <FormattedMessage id="exam.totalScore" />：
                <span className="title-content">
                    {_e.allScore === '--' ? _e.allScore : (parseFloat(_e.allScore) > 0 ? parseFloat(_e.allScore)?.toFixed(1) : 0)}
                </span>
            </div>
            <div className="title-item"> <FormattedMessage id="label.passScore" />：
                <span className="title-content">
                    {(_e.passScore === null || _e.passScore === "" || _e.passScore === '--') ? _e.passScore : (parseFloat(_e.passScore) > 0 ? parseFloat(_e.passScore)?.toFixed(1) : 0)}
                </span>
            </div>
            <div className="title-item"> <FormattedMessage id="exam.paperNum" />：<span className="title-content">{`${intl.formatMessage({ id: 'mock.total2' }) + _e.questionNumber}`}</span></div>
            <div className="title-item"><FormattedMessage id="exam.canReExam" />：<span className="title-content">{_e.isMakeUp ? <FormattedMessage id="exam.allow" /> : <FormattedMessage id="exam.notallow" />}</span>  </div>
            {/* <div className="title-item">允许抓拍：<span className="title-content">{_e.canSnap ? "允许" : "不允许"}</span>  </div> */}
            <div className="title-item"><FormattedMessage id="exam.checkonline" />：<span className="title-content">{_e.canCheckOnline ? <FormattedMessage id="exam.allow" /> : <FormattedMessage id="exam.notallow" />}</span>  </div>
            
            <div className="title-item"> <FormattedMessage id="exam.duration" />：<span className="title-content">{_e.examinationTime !== null && _e.examinationTime !== "" && _e.examinationTime !== undefined ? _e.examinationTime : <FormattedMessage id="label.noTime" />}</span>  </div>
            <div className="title-item"> <FormattedMessage id="exam.examDeadline" />：<span className="title-content">{ParseTime(_e.deadline)}~{ParseTime(_e.endTime)}</span> </div>
            {showExercise ? <Button inline size="small" style={{background:"#2f5496",color: "#fff" }} onClick={() => {if(goPreExercise){goPreExercise()}}}><FormattedMessage id="exam.pre-examPractice" /></Button> :""}
            <div></div>
            
        </div>
    </div>
}
export default Detail;