import "./index.less";
import { useState, useCallback, Fragment, useEffect } from "react";
import { NavBar, Icon, Drawer, Accordion, Modal, List, InputItem } from "antd-mobile";
import { queryOTSScore } from "../../../../util/request"
import { hideLoading, showLoading } from "../../../../util/Axios";
import { useRequestPageData } from "../../../../util/hooks"
import StatusBox from "../../../../components/StatusBox";
import JRoll from "../../../../components/Jroll";
import StationChooseView from "../chooseView";
import { Prompt } from "react-router-dom";
import { SafeArea} from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const Seacher = (props) => {

    const [siderOpen, setSiderOpen] = useState(false);
    const [drawershow, setDrawershow] = useState("");
    const intl = useIntl();

    //todo 过滤条件

    const [paramsConfig, setParamsConfig] = useState({authType:"2001_OTSmgr_4"});
    //查询成绩,返回回调函数 重新查询
    const [status, data, nextPageCallBack, refreshDistributeDate] = useRequestPageData(queryOTSScore, null, null, paramsConfig);
    const [scoreList, setScoreList] = useState(data ? data : [])
    const setShowBar = (options, visible, showPage) => {
        setSiderOpen(visible);
        setDrawershow(showPage);
    }

    const showMainBar = () => {
        setSiderOpen(false);
    }

    const siderBar = () => {
        return (<StationChooseView {...props}
            isetShowBar={() => { setShowBar({}, false, ''); }}
            isetParamsConfig={(p) => { setParamsConfig({...p,authType:"2001_OTSmgr_4"})}}
            showable={drawershow === "ChooseView"}
        />)

    }

    useEffect(() => {
        if (!data) return
        if (data && data.length > 0) {
            setScoreList(data)
        }

    })
    useEffect(() => {
        const arr = [...scoreList]
        if (scoreList && scoreList.length > 0) {
            arr.map((item) => {
                item.showDetail = false
            })
        }
        setScoreList(arr)

    }, [scoreList && scoreList.length])


    const changeShowState = (id) => {
        
        const newarr = [...scoreList]
        newarr.map((val) => {
            if (val.id === id) {
                val.showDetail = !val.showDetail
            }

        })
        
        setScoreList(newarr)
    }


     const goDetail=(id)=> {
        props.history.push({
            pathname: `/scoreSearch/${id}`,
            params: {
                rid: id,
            }
           
        })
    }



    const [height, setHeight] = useState(document.documentElement.clientHeight);
    useEffect(() => {
        // ! 正式环境和本地环境不同。本地环境需要减去底部tab的高度
        let diffHeight = 0;
        if (document.querySelector(".am-navbar")) {
            diffHeight = document.querySelector(".am-navbar").offsetHeight;
        }
        const height = document.querySelector(".am-drawer-content").offsetHeight - diffHeight;
        setHeight(height);

    }, [setHeight])



    const headerRender = useCallback(() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { props.history.goBack() }}
                rightContent={<span style={{ fontSize: "14px" }} onClick={() => { setShowBar({}, true, "ChooseView"); }}>{intl.formatMessage({ id: 'train.filter' })}</span>}
            >
                {intl.formatMessage({ id: 'teacher.scoreSearch' })}
            </NavBar>
        ]
    }, [props]);



    const mainBar = () => {

        return (<div className="seachPage">
            <div style={{backgroundColor:"#fff"}}>
                <SafeArea position='top' />
            </div>
            <div>{headerRender()} </div>
            <div>
                {
                    data.length > 0 ? <JRoll
                        // enable={!showScoreDesc}
                        scrollY={true}
                        id={`jroll_seachPage`}
                        height={height}
                        className="JrollCenter"
                        status={status}
                        callback={() => { nextPageCallBack() }}
                    >
                        {
                            data.map((e) => {
                                return (<div className={e.showDetail ?'allInfo' :'someInfo'} key={e.id}>
                                    <div className="score_card" >
                                        <div className="score_header" onClick={() => { changeShowState(e.id) }}>
                                            <div className="header_name">{e.cell[3]}</div>
                                            <div className="header_score">
                                                <span style={{ paddingRight: '8px' }}>{ e.cell[9] }{intl.formatMessage({ id: 'unit.score' })}</span>
                                                <Icon type={e.showDetail ? 'down' : 'up'} color="#646464" size="sm" />
                                            </div>
                                        </div>
                                        <div className="score_body" onClick={() => {goDetail(e.id)  }}>
                                            <div className="score_row">
                                                <span className="row_title">{intl.formatMessage({ id: 'teacher.examStart' })}</span>
                                                <span className="row_content">{e.cell[1]}</span>
                                            </div>
                                            <div className="score_row">
                                                <span className="row_title">{intl.formatMessage({ id: 'teacher.examEnd' })}</span>
                                                <span className="row_content">{e.cell[2]}</span>
                                            </div>
                                            <div className="score_row">
                                                <span className="row_title">{intl.formatMessage({ id: 'teacher.examPro' })}</span>
                                                <span className="row_content">{e.cell[6]}</span>
                                            </div>
                                            <div className="score_row">
                                                <span className="row_title">{intl.formatMessage({ id: 'teacher.proName' })}</span>
                                                <span className="row_content">{e.cell[7]}</span>
                                            </div>
                                            <div className="score_row">
                                                <span className="row_title">{intl.formatMessage({ id: 'teacher.changci' })}</span>
                                                <span className="row_content">{e.cell[10]}</span>
                                            </div>
                                            <div className="score_row">
                                                <div className="row_left">
                                                    <span className="row_title">{intl.formatMessage({ id: 'teacher.userNo' })}</span>
                                                    <span className="row_content">{e.cell[4]}</span>
                                                </div>
                                                <div className="row_right">
                                                    <span className="row_title">{intl.formatMessage({ id: 'teacher.sitNo' })}</span>
                                                    <span className="row_content">{e.cell[5]}</span>
                                                </div>
                                            </div>

                                            <div className="score_row">
                                                <div className="row_left">
                                                    <span className="row_title">{intl.formatMessage({ id: 'teacher.percentGrade' })}</span>
                                                    <span className="row_content">{e.cell[11]}</span>
                                                </div>
                                                <div className="row_right">
                                                    <span className="row_title">{intl.formatMessage({ id: 'label.totalScore' })}</span>
                                                    <span className="row_content">{e.cell[8]}</span>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>)
                            })
                        }
                    </JRoll> : <StatusBox status={"null"} size={"sm"} />
                }
            </div>


        </div>);
    }


    return (
        <Fragment>
            <Drawer
                className="teacherStation-Drawer"
                enableDragHandle
                contentStyle={{ color: "#A6A6A6", textAlign: "center" }}
                position={"right"}
                open={siderOpen}
                sidebar={siderBar()}
                sidebarStyle={{ backgroundColor: "white", width: `${drawershow === 'ChooseView' ? '75%' : '100%'}` }}
                onOpenChange={showMainBar}
            >
                {mainBar()}
            </Drawer>
        </Fragment>);
}

export default Seacher;