/*
 * @Date: 2024-05-28 17:15:57
 * @LastEditTime: 2024-07-19 13:50:15
 * @FilePath: \OTSPhone\src\components\MatchPKPre\index.js
 * @Description: 
 */
/*
 * @Date: 2024-05-24 16:30:55
 * @LastEditTime: 2024-05-29 16:54:21
 * @FilePath: \OTSPhone\src\components\MatchPKPre\index.js
 * @Description: 
 */
import "./index.less";
import { memo, useState,useEffect,useContext,useReducer} from "react";
import { queryRepositoryInfo,collectReposity,disCollectReposity, savePracticeBasic, clearQuestionsInPractice,getOrderPracticeRealIndex} from "../../util/request.js"
import { Card,SafeArea,Toast } from "antd-mobile-v5";
import { todoReducer, initTodoNums,QuestionsContext } from "../../page/Center/QuestionsBase/QuestionsBaseDetail/reducer.js";
import match_user from "../../images/train/match_user.png";
import { FormattedMessage,useIntl  } from 'react-intl';


const MatchPKPre = (props) => {
    const { closeMask,challengeInfo,toMatchPractice,qrid } = props
    const [failTime,setFailTime] = useState(3*60*1000);//多人pk超时时间倒计时//!上传时改成3分钟
    const [myWebSocket,setMyWebSocket]=useState(null);
    const [matchNum,setMatchNum]=useState(0);//题库管理对话框
    const [matchSuccess,setMatchSuccess] = useState(false);//匹配成功？
    const [state,dispatch] = useReducer(todoReducer, initTodoNums);
    const [matchUsers,setMatchUsers] = useState([])
    const [pkType,setPKType]=useState('');
    const intl = useIntl();
  
    let g_timer2 = null
    
    useEffect(()=>{
        wsConnect()
    },[])

    useEffect(() => {
        if(pkType == 'loading' && failTime === 1000 && !matchSuccess){
            Toast.show({
                icon: 'fail',
                content: intl.formatMessage({ id: 'tip.matchOverTime' }),
            })
            setPKType('failed')
            clearInterval(g_timer2)
            g_timer2 = null
            // return false
        }
    }, [failTime]);

    const wsConnect = (param) => {

        const { hostname, port } = window.location;
        //! 上传时要改回第一个配置
        let myWebSocket = new WebSocket( `ws://${hostname}:${port}/mainFrame/webQuesResposityPK`);
        // let myWebSocket = new WebSocket( `ws://${hostname}:${80}/mainFrame/webQuesResposityPK`);
        setMyWebSocket(myWebSocket)
    
        const timeout = 1 * 60 * 60 * 1000; // 设置超时时间为10min
        let timer = null;
        timer = setTimeout(() => {
            console.log("10min断开连接");
            if (myWebSocket.readyState === WebSocket.OPEN) {
                myWebSocket.close(); // 关闭WebSocket连接
                dispatch({
                    type:'matchWS',
                    data:null
                })
            }
        }, timeout);
        myWebSocket.addEventListener("error", (e)=>{
            console.error("websocket发生错误" + e);
        })
        myWebSocket.onopen = () => {
            dispatch({
                type:'matchWS',
                data:myWebSocket
            })
            let sendRequest ={
                type:'enter_room',
                userid:localStorage.getItem('UserId'),
                qrid:qrid,
            }
            myWebSocket.send(JSON.stringify(sendRequest));
   
            // 匹配三分钟结束匹配
            g_timer2 = setInterval(() => {
                setFailTime(count => {
                    // console.log('定时器',count);
                    if(matchSuccess){
                        clearInterval(g_timer2)
                        return false
                    }
                    return count - 1000
                });
                
            }, 1000);
        };


        myWebSocket.onmessage = (e) => {
          let res = JSON.parse(e.data);
          let param = JSON.parse(res.param)
          switch (res.type) {
            case "enter_room":

                if(res.result === 'Failed'){
                    let _type = param.param.trim()
                    if( _type == 'size of questions is too small'){
                        Toast.show({
                            icon: 'fail',
                            content: intl.formatMessage({ id: 'tip.titleNotEnough' }),
                        })
                        return
                    }else if(_type == 'waiting for others to join'){
                        setPKType('loading')
                    }
                }

                if(res.result === 'success'){
                    setMatchSuccess(true)
                    setMatchUsers(param.roomInfo.userDataArray)
                    dispatch({
                        type:'matchQuestionData',
                        data:param.data
                    })
                    dispatch({
                        type:'matchRoomInfo',
                        data:param.roomInfo
                    })
                    setPKType('success')
                    setTimeout(() => {
                        toMatchPractice()
                    }, 1000);
                }
                
               
              break;
            case "update_room_info":
                dispatch({
                    type:'matchRoomInfo',
                    data:param.roomInfo
                })
                setMatchUsers(param.roomInfo.userDataArray)
              break;
            default:
              break;
          }
        };
        myWebSocket.onclose = (e) => {
            // dispatch(setMatchWS(null))
            console.error("websocket已断开",e);
            Toast.show({
                icon: 'fail',
                content: intl.formatMessage({ id: 'tip.connectError' }),
            })
        };
        myWebSocket.onerror = (e) => {
          console.error("websocket发生错误" + e);
        };
  
    };

    const getUrl =(url)=>{
        return `/mainFrame/CommonResource/downTrainHeadFile?imgUrl=${url}`
    }

    const quitMatch = () => {
        if(pkType && pkType == 'loading' && myWebSocket){
            let sendRequest ={
                type:'exit_room',
                userid:localStorage.getItem('UserId'),
                roomid:state.matchRoomInfo.roomid,
            }
            myWebSocket.send(JSON.stringify(sendRequest));
        }
        closeMask()
    }


    return(<div className="MatchPKPre">
        <div className="top">
            <div className="backIcon" onClick={() => { quitMatch() }}>
                <div className="back-icon"></div>
                {/* <Icon type="left" color="#fff" /> */}
            </div>
        </div>
        <div className="card-cont">
            <div className="match-card">
                {
                    pkType == 'failed'?
                    <div className="match-center" style={{ height:"100%" }}>
                        <div  className="match-bg-fail"></div>
                       
                        </div>
                    
                    :
                    <div className="match-box">
                        <div className="match-line">
                            {
                                matchUsers.map((item,index) => {
                                    if(index % 2 === 0) {
                                        return (
                                            <div className="user-box">
                                                <div className="user-icon" style={{background:`${item.photo ? getUrl(item?.photo) : match_user}`}}></div>
                                                <div className="user-name">{index}</div>
                                            </div>
                                        )
                                    }
                                })
                            }
                        </div>
                        <div className="match-center">
                        <div  className="match-bg"></div>
                       
                        </div>
                        <div className="match-line">
                                {
                                matchUsers.map((item,index) => {
                                    if(index % 2 != 0) {
                                        return (
                                            <div className="user-box">
                                                <div className="user-icon" style={{background:`${item.photo ? getUrl(item?.photo) : match_user}`}}></div>
                                                <div className="user-name">{index}</div>
                                            </div>
                                        )
                                    }
                                })
                            }
                        </div>
                    </div>
                }
                <div className="match-label">
                    {
                        pkType == 'success'?intl.formatMessage({ id: 'tip.matchSuc' }):pkType == 'failed'?intl.formatMessage({ id: 'tip.matchFail' }):intl.formatMessage({ id: 'tip.matching' })
                    }
                </div>
            </div>
            

        </div>
        
        
    </div>)
}


export default MatchPKPre;