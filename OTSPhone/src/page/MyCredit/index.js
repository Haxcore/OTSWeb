import { Button, Icon,  Modal,  NavBar } from "antd-mobile"
import { useEffect,useCallback } from "react"
 import {Account} from 'sm-js-native'
import { appLogOut,getCurrentToken,updateUserInfoByToken,queryMyCreditRecords,
    queryCreditRankData,queryMyCreditRecordsDetail
} from "../../util/request"
 import "./index.less"
import { useState } from "react"
import PageWrap from "../../components/PageWrap"
import { useContext } from "react"
import { context } from "../../reducer" 
import { QuestionCircleOutline} from 'antd-mobile-icons'
import { Empty } from "antd-mobile-v5";
import TodayCredit from "./TodayCredit"
import CreditRank from "./CreditRank"
import MyTickits from "./MyTickits"
import credit from "./../../images/credit/credit.png"
import credit_active from "./../../images/credit/credit_active.png"
import coupons from "./../../images/credit/coupons.png"
import coupons_active from "./../../images/credit/coupons_active.png"
import rankings from "./../../images/credit/rankings.png"
import rankings_active from "./../../images/credit/rankings_active.png"
import { FormattedMessage,useIntl  } from 'react-intl';

const MyCredit = (props) => {
    const intl = useIntl();

    const [data, setData] = useState([]);
    const [status, setStatus] = useState("loading");
    const [currentTab, setCurrentTab] = useState("1");
    const [totalInfo, setTotalInfo] = useState({});
    const [creditInfo, setCreditInfo] = useState({});
    const [rankInfo, setRankInfo] = useState({});
    const [chartInfo, setChartInfo] = useState([]);
    const [missionTitle, setMissionTitle] = useState(intl.formatMessage({ id: 'shop.today' }));
    const [nowDate,setNowDate] = useState(1);

    

    const onRefresh = () => {
        
        setStatus("loading");
        return updateUserInfoByToken().then((responen) => {
            if (responen.status === 200 && responen.data) {
                setData(responen.data);
                localStorage.setItem("user_token", JSON.stringify(responen.data));
                setStatus("success");

            } else {
                setStatus("error");
            }
            return responen;
        }).catch(() => {
            setStatus("error")
        })
    }

    const dispatch = useContext(context)[1];

    useEffect(()=>{
        let today = new Date();
        let year = today.getFullYear();
        let month = String(today.getMonth() + 1).padStart(2, '0');
        let day = String(today.getDate()).padStart(2, '0');

        let formattedDate = `${year}-${month}-${day}`;
        setNowDate(formattedDate)
        
        if(currentTab == '1') {
            let obj = {
                date:formattedDate,
                type:-1
            }
            queryMyCreditRecordsDetail(obj).then(responen => {
                console.log('queryMyCreditRecordsDetail',responen)
                if (responen.status === 200 && responen.data) {
                    setCreditInfo(responen.data)
                }
            })
        }
        if(currentTab == '2') {
            let obj = {
                type:-1
            }
            queryMyCreditRecords(obj).then(responen => {
                if (responen.status === 200 && responen.data) {
                console.log('queryMyCreditRecords',responen.data)
                    setChartInfo(responen.data?.data)
                }
            })
        }
        if(currentTab == '3') {
            let obj = {
                // id:UserId,
                type:-1
            }
            queryCreditRankData(obj).then(responen => {
                console.log('queryCreditRankData',responen)
                if (responen.status === 200 && responen.data) {
                    let data = {...responen.data}
                    setRankInfo(data)
                }
            })
        }
    },[currentTab])

    const getCurrentDayData = (date) => {
        let obj = {
            date,
            type:-1
        }
        setMissionTitle(date?date:intl.formatMessage({ id: 'shop.today' }))
        queryMyCreditRecordsDetail(obj).then(responen => {
            console.log('queryMyCreditRecordsDetail',responen)
            if (responen.status === 200 && responen.data) {
                setCreditInfo(responen.data)
            }
        })
    }


    useEffect(()=>{
        window.history.pushState(null,null,document.URL);
    })

    useEffect(() => {
        let currentToken = getCurrentToken();
        let token = localStorage.getItem("user_token");
        let storeToken= token ? JSON.parse(token).token : "";
        if (!token || storeToken !== currentToken ) {//token对应的用户缓存信息不存在 或者 当前token不一致都要更新缓存信息
            onRefresh()
        } else {
            let UserId = localStorage.getItem('UserId')?localStorage.getItem('UserId'):''
            let obj = {
                // id:UserId,
                self:true,
                type:-1
            }
            // queryEmployeeByID(obj).then(responen => {
            //     console.log("queryEmployeeByID",responen);
            //     if (responen.status === 200 && responen.data) {
            //         let result = responen.data
            //         let myCreditTotalInfo = {
            //             totalCredits:result.totalCredits,
            //             totalTickets:result.totalTickets,
            //         }
            //         setTotalInfo(myCreditTotalInfo)
            //     }
            // })
            queryCreditRankData(obj).then(responen => {
                console.log("queryCreditRankData",responen);
                if (responen.status === 200 && responen.data) {
                    let result = responen.data.data
                    let myCreditTotalInfo = {
                        totalCredits:result.totalCredits || 0,
                        totalTickets:result.totalTickets || 0,
                        rank:result.rank
                    }
                    setTotalInfo(myCreditTotalInfo)
                }
            })
            setData(JSON.parse(token));
            setStatus("success");
        }
    }, [])


    const onLeftMenuBack = () => {
        props.history.push("/learn")
    }

    const changeTab = (value) => {
        setCurrentTab(value)
    }

    return (
         <PageWrap className="MyCredit" headerRender={()=>{}} status={status} pullRefresh={true} onRefresh={()=>{return onRefresh()}}>
        <div className="MyCreditPage" >
            
        <div className="top">
            <div className="backIcon" onClick={() => { onLeftMenuBack() }}>
                <div className="backToLearn-icon"></div>
                {/* <Icon type="left" color="#fff" /> */}
                <span><FormattedMessage id="user.myPoint" /></span>
            </div>
            
            
        </div>
        <div className="credit-top">
            <div className="creditTotal">{totalInfo.totalCredits}<span style={{fontSize:'0.6rem'}}>分</span></div>
            <div className={`credit-tab`}>
                <div onClick={()=>changeTab('1')} className={`credit-tab-card ${currentTab=='1'?"active-card":"nomal-card"}`}>
                    <div className="highlight-label">{creditInfo.dailyTotal}</div>
                    <div className="tab-label">
                        <div className={currentTab === '1'?'credit_active':'credit'}></div>
                        {/* <img src={currentTab === '1'?credit_active:credit}/> */}
                        <span><FormattedMessage id="shop.todayCredit" /></span>
                        </div>
                </div>
                <div onClick={()=>changeTab('2')} className={`credit-tab-card ${currentTab=='2'?"active-card":"nomal-card"}`}>
                    <div className="highlight-label">{totalInfo.totalTickets}</div>
                    <div className="tab-label">
                        <div className={currentTab === '2'?'coupons_active':'coupons'}></div>
                        <span><FormattedMessage id="shop.coupon" /></span></div>
                </div>
                <div onClick={()=>changeTab('3')} className={`credit-tab-card ${currentTab=='3'?"active-card":"nomal-card"}`}>
                <div className="nohighlight-label">第<span className="highlight-label">{totalInfo.rank>99?'99+':totalInfo.rank}</span>名</div>
                    <div className="tab-label">
                        <div className={currentTab === '3'?'rankings_active':'rankings'}></div>
                        <span><FormattedMessage id="point.rank" /></span></div>
                </div>
            </div>
        </div>
        <div className="mission-cont">
            {
                currentTab === '2' ?
                <MyTickits data={chartInfo} getCurrentDayData={getCurrentDayData}/>:'' 
            }
            {
                currentTab === '1' || currentTab === '2'?
                <TodayCredit data={creditInfo} title={currentTab === '1'?intl.formatMessage({ id: 'shop.today' }):missionTitle}/>:'' 
            }

            {
                currentTab === '3'?
                <CreditRank data={rankInfo}/>:'' 
            }

          

           

        </div>
    </div>
  </PageWrap>

    
    );
}
export default MyCredit;