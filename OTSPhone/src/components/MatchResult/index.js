/*
 * @Date: 2024-05-28 17:15:57
 * @LastEditTime: 2024-06-07 15:25:25
 * @FilePath: \OTSPhone\src\components\MatchResult\index.js
 * @Description: 
 */
/*
 * @Date: 2024-05-24 16:30:55
 * @LastEditTime: 2024-05-29 16:54:21
 * @FilePath: \OTSPhone\src\components\MatchResult\index.js
 * @Description: 
 */
import "./index.less";
import { memo, useState,useEffect,useContext,useReducer} from "react";
import { queryRepositoryInfo,collectReposity,disCollectReposity, savePracticeBasic, clearQuestionsInPractice,getOrderPracticeRealIndex} from "../../util/request.js"
import { Card,ProgressBar,Toast,Image } from "antd-mobile-v5";
import { todoReducer, initTodoNums,QuestionsContext } from "../../page/Center/QuestionsBase/QuestionsBaseDetail/reducer.js";
import pk_lose_bg from "../../images/train/pk_lose_bg.png";
import pk_win_bg from "../../images/train/pk_win_bg.png";
import pk_win from "../../images/train/pk_win.png";
import pk_lose from "../../images/train/pk_lose.png";
import match_user from "../../images/train/match_user.png";
import { FormattedMessage,useIntl  } from 'react-intl';


const MatchResult = (props) => {
    const { setModalStates,result,toMatchPractice,qrid,userDataArray ,matchCorrentCount} = props
    const [failTime,setFailTime] = useState(3*60*1000);//多人pk超时时间倒计时//!上传时改成3分钟
    const [myWebSocket,setMyWebSocket]=useState(null);
    const [matchNum,setMatchNum]=useState(0);//题库管理对话框
    const [matchSuccess,setMatchSuccess] = useState(false);//匹配成功？
    const [state,dispatch] = useReducer(todoReducer, initTodoNums);
    const [matchUsers,setMatchUsers] = useState([])
    const [pkType,setPKType]=useState('');
    console.log('result-----------------',result,setModalStates)
    const myId= localStorage.getItem('UserId')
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
            return false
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
        setModalStates()
    }

    const getRank =()=>{
        let rankList = [...new Set(userDataArray.map(el=>{return el.correntNum}))]
        let result = 0
        userDataArray.map(el=>{
            if(el.userID === myId){
                result = rankList.findIndex(count=>{return count == el.correntNum})
            }
        })
        switch (result) {
            case 0:
                return '一'
            case 1:
                return '二'
            case 2:
                return '三'
            case 3:
                return '四'        
            default:
                break;
        }
        
    }

    const getPercent =(num)=>{
        return (num/matchCorrentCount)*100
    }
    return(<div className="MatchResult">
        <div className="top">
            <div className="backIcon" onClick={() => { quitMatch() }}>
                <div className="back-icon"></div>
                {/* <Icon type="left" color="#fff" /> */}
            </div>
        </div>
        <div className="pkresult-cont">
            <div className={`${result?"pk_win_bg":"pk_lose_bg"}`}>
                <div  className={`${result?"pkresult_win_card":"pkresult_lose_card"}`} >
                    <div className="forMatchExam_userbox">
                                {
                                    userDataArray?.map((el,index)=>{
                                        return<div className="forMatchExam_userList_row" key={el.userID}>
                                        <div className="forMatchExam_userList_userName">
                                            <Image className="forMatchExam_userList_avatar" src={el.photo ? `/mainFrame/CommonResource/downTrainHeadFile?imgUrl=${el.photo}` : match_user} preview={false} />
                                            {/* <div className={`forMatchExam_userList_userNametxt ${el.number==100 ? 'success' : 'failure'}`}>
                                                {
                                                    localStorage.getItem('UserId') == el.userID ? el.userName+'（自己）' :el.userName
                                                }
                                            </div> */}
                                        </div>
                                        <ProgressBar className="forMatchExam_userList_bar" 
                                            percent={getPercent(el.correntNum)} 
                                            showInfo={false} 
                                            text={
                                                <div className={`forMatchExam_userList_number ${getPercent(el.correntNum)==100 ? 'success' : 'failure'}`} >{getPercent(el.correntNum)} %</div>
                                            }
                                            style={{
                                                '--fill-color': getPercent(el.correntNum) == 100 ? '#ff861d':'#bedeff',
                                                '--track-width': '0.5rem',
                                              }}
                                            // strokeColor={getPercent(el.correntNum) == 100 ? '#ff861d':'#bedeff'}
                                        />
                                        <div  className={`forMatchExam_userList_userNametxt ${el.number==100 ? 'success' : 'failure'}`}>
                                                {
                                                    localStorage.getItem('UserId') == el.userID ? el.userName+`（${intl.formatMessage({ id: 'train.self' })}）` :el.userName
                                                }
                                            </div>
                                        
                                    </div>
                                    })
                            }
                        </div>
                </div>
                <div className="match-label">
                   <div>
                       <div className={`${"pk_win_noun"}`} style={{backgroundColor:`${result?'#ff861d':'#cf2923'}`}}>
                           {intl.formatMessage({ id: 'match.di' })+getRank()+intl.formatMessage({ id: 'unit.ming' })}
                       </div>
                       <div className={`${"pk_win_label"}`} style={{color:`${result?'#fff':'#cf2923'}`}}>
                           {result?intl.formatMessage({ id: 'match.victory' }):intl.formatMessage({ id: 'match.failure' })}
                       </div>
                   </div>
                   <div className={`${result?"pk_win":"pk_lose"}`}>

                   </div>
                </div>
            </div>
            

        </div>
        
        
    </div>)
}


export default MatchResult;