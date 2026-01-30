import "./index.less";
import { useState, useCallback, Fragment, useEffect } from "react";
import { NavBar, Icon, Accordion, List } from "antd-mobile";
import { useRequest } from "../../../../util/hooks";
import { queryOtsScoreDetail } from "../../../../util/request"
import { FormattedMessage,useIntl  } from 'react-intl';


const SeacherDetail = (props) => {

    const r_id = props.match?.params.id
    let [data, status, onRefresh] = useRequest(queryOtsScoreDetail, { rid: r_id });//查询班级数据
    const scoreDetail_data = data[0]?.detail;
    const intl = useIntl();

    const headerRender = useCallback(() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { props.history.goBack() }}>
                {intl.formatMessage({ id: 'teacher.gradeDetail' })}
            </NavBar>
        ]
    }, [props]);


    const getStateDesc = (state, type) => {
        switch (state) {// '/mainFrame/otsWeb/icon/CurveCorrect.png',

            case 1: {//"满足起始条件"
                switch (type) {
                    case "Generalstep": {
                        return '/mainFrame/otsWeb/icon/GenStart.png';
                    }
                    case "Qualitystep": {
                        return '/mainFrame/otsWeb/icon/QuaStart.png';
                    }
                    case "Curvetrackstep": {

                    }
                    case "PointFittingTrajectoryStep": {

                    }
                    case "PolylineittingStep": {
                        return '/mainFrame/otsWeb/icon/CurveStart.png';
                    }
                    default: {
                        return "";
                    }
                }
            }

            case 3: {//"步骤结束且得分"
                switch (type) {
                    case "Generalstep": {
                        return '/mainFrame/otsWeb/icon/GenCorrect.png';
                    }
                    case "Qualitystep": {
                        return '/mainFrame/otsWeb/icon/QuaCorrect.png';
                    }
                    case "Curvetrackstep": {

                    }
                    case "PointFittingTrajectoryStep": {

                    }
                    case "PolylineittingStep": {
                        return '/mainFrame/otsWeb/icon/CurveCorrect.png';
                    }
                    default: {
                        return "";
                    }
                }
            }
            case 4: {//"步骤结束且未得分"
                switch (type) {
                    case "Generalstep": {
                        return '/mainFrame/otsWeb/icon/GenError.png';
                    }
                    case "Qualitystep": {
                        return '/mainFrame/otsWeb/icon/QuaError.png';
                    }
                    case "Curvetrackstep": {

                    }
                    case "PointFittingTrajectoryStep": {

                    }
                    case "PolylineittingStep": {
                        return '/mainFrame/otsWeb/icon/CurveError.png';
                    }
                    default: {
                        return "";
                    }
                }
            }
            default: {


                switch (type) {
                    case "Generalstep": {
                        return '/mainFrame/otsWeb/icon/GenWait.png';
                    }
                    case "Qualitystep": {
                        return '/mainFrame/otsWeb/icon/QuaWait.png';
                    }
                    case "Curvetrackstep": {

                    }
                    case "PointFittingTrajectoryStep": {

                    }
                    case "PolylineittingStep": {
                        return '/mainFrame/otsWeb/icon/CurveWait.png';
                    }
                    default: {
                        return "";
                    }

                }


            }

        }

    }

    const stateExplain = (title,code) => {
        return (
            <div className="title-bar">
                <div className="title-step"> {title}</div>
                <div className="step-content">
                    <div className="step-item">
                        <img src={getStateDesc(2, code)} alt="" />
                        <span>{intl.formatMessage({ id: 'teacher.notRating' })}</span>
                    </div>
                    <div className="step-item">
                        <img src={getStateDesc(1, code)} alt="" />
                        <span>{intl.formatMessage({ id: 'teacher.startCondition' })}</span>
                    </div>
                    <div className="step-item">
                        <img src={getStateDesc(3, code)} alt="" />
                        <span>{intl.formatMessage({ id: 'teacher.endWithScore' })}</span>
                    </div>
                    <div className="step-item">
                        <img src={getStateDesc(4, code)} alt="" />
                        <span>{intl.formatMessage({ id: 'teacher.endWithoutScore' })}</span>
                    </div>
                </div>

            </div>

        )
    }


    const childrenList = (arr) => {
        let data = []
        data = Array.isArray(arr) ? arr : [arr]

        return (
            data.map((_e, index) => {
                return (
                    <Accordion accordion key={`detail_main_${index}_${_e.ProName}`} className="detail_main">
                        <Accordion.Panel header={`${_e.ProName}  ${intl.formatMessage({ id: 'label.totalScore' })}`}>
                            <div className="top_level">

                                {_e.Children && _e.Children.length > 0 ?
                                    _e.Children.map((item, index) => {
                                        if (item.Children && item.Children.length > 0) return childrenList(item)
                                        return (
                                            <div className="lower_level" key={`lower_level_${item.ID}`}>
                                                <div>
                                                    <div className="child_status">{intl.formatMessage({ id: 'label.status' })}<img src={getStateDesc(item.State, item.Type)} alt="" /> </div>
                                                    <div className="child_condition">
                                                        <span className="row_label">{intl.formatMessage({ id: 'label.totalScore' })}</span>
                                                        <span className="row_value">{item.ConStr}</span>
                                                    </div>
                                                    <div className="child_over">
                                                        <div className="overUP">
                                                            <span className="row_label">{intl.formatMessage({ id: 'teacher.overUpTimes' })}</span>
                                                            <span className="row_value">{item.TooBig}</span>
                                                        </div>
                                                        <div className="overDown">
                                                            <span className="row_label">{intl.formatMessage({ id: 'teacher.overDownTimes' })}</span>
                                                            <span className="row_value">{item.TooSmall}</span>
                                                        </div>
                                                    </div>
                                                    <div className="child_over">
                                                        <div className="overUP">
                                                            <span className="row_label">{intl.formatMessage({ id: 'teacher.maxup' })}</span>
                                                            <span className="row_value">{item.DeviationUp}</span>
                                                        </div>
                                                        <div className="overDown">
                                                            <span className="row_label">{intl.formatMessage({ id: 'teacher.maxdown' })}</span>
                                                            <span className="row_value">{item.DeviationDown}</span>
                                                        </div>
                                                    </div>
                                                    <div className="child_over">
                                                        <div className="overUP">
                                                            <span className="row_label">{intl.formatMessage({ id: 'teacher.setScore' })}</span>
                                                            <span className="row_value">{item.Score}</span>
                                                        </div>
                                                        <div className="overDown">
                                                            <span className="row_label">{intl.formatMessage({ id: 'teacher.realScore' })}</span>
                                                            <span className="row_value">{item.Getsocre}</span>
                                                        </div>
                                                    </div>
                                                    <div className="child_over">
                                                        <div className="overUP">
                                                            <span className="row_label">{intl.formatMessage({ id: 'teacher.completeValue' })}</span>
                                                            <span className="row_value">{item.finish || "#"}</span>
                                                        </div>
                                                        <div className="overDown">
                                                            <span className="row_label">{intl.formatMessage({ id: 'teacher.completeTime' })}</span>
                                                            <span className="row_value">{item.TimerStr === "UnFinished" ? intl.formatMessage({ id: 'label.unfinished' }) : item.TimerStr}</span>
                                                        </div>
                                                    </div>
                                                    <div className="child_over">
                                                        <span className="row_label">{intl.formatMessage({ id: 'label.detail' })}</span>
                                                        <span className="row_value">{item.detail}</span>
                                                    </div>
                                                </div>

                                            </div>
                                        )

                                    })
                                    : ''
                                }
                            </div>
                        </Accordion.Panel>

                    </Accordion>

                )
            })

        )

    }




    return (<div>
        <div>{headerRender()} </div>
        <div className="introduce">
            <div className="header-title">{intl.formatMessage({ id: 'teacher.statusDesc' })}</div>
            <div className="introduce-container">
                {stateExplain(intl.formatMessage({ id: 'teacher.normalStep' }), 'Generalstep')}
                {stateExplain(intl.formatMessage({ id: 'teacher.graStep' }), 'Qualitystep')}
                {stateExplain(intl.formatMessage({ id: 'teacher.complexStep' }), 'PolylineittingStep')}
            </div>

        </div>
        <div className="scoresearch_detail">
            {
                scoreDetail_data && scoreDetail_data.length > 0 ? childrenList(scoreDetail_data) : ''
            }
        </div>
    </div>
    )
}

export default SeacherDetail;