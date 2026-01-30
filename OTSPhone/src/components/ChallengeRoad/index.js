/*
 * @Date: 2024-05-24 16:30:55
 * @LastEditTime: 2024-07-22 14:32:28
 * @FilePath: \OTSPhone\src\components\ChallengeRoad\index.js
 * @Description: 
 */
import "./index.less";
import { memo, useState,useEffect,useContext,useReducer} from "react";
import { queryRepositoryInfo,collectReposity,disCollectReposity, savePracticeBasic, clearQuestionsInPractice,getOrderPracticeRealIndex} from "../../util/request.js"
import { Card,SafeArea,Toast } from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';

const ChallengeRoad = (props) => {
    const { closeMask,challengeInfo,toChallenge,currentQuestionCount } = props
    const [currentStage,setCurrentStage]=useState({});
    const intl = useIntl();
  

    useEffect(()=>{
        let newCurrentStage = challengeInfo.find(el=>{return !el.pass})
        if(!newCurrentStage){
            newCurrentStage = challengeInfo[challengeInfo.length-1]
        }
        setCurrentStage(newCurrentStage)
    },[challengeInfo])

    const gotoChallenge = (obj) => {
        console.log('value',obj)
        if(Number(obj.correctNumber) > Number(currentQuestionCount)){
            Toast.show({
                icon: 'fail',
                content: intl.formatMessage({ id: 'challenge.desc5' }),
            })
            return
        }
        if (obj.challengeTime !== 0) {
            // 挑战次数不限不用判断
            if(obj.limitTime!==0 && Number(obj.remainChallengeTime) <= 0){
                Toast.show({
                    icon: 'fail',
                    content: intl.formatMessage({ id: 'challenge.desc6' }),
                })
                return
            }
        }
        let index = challengeInfo.findIndex(el=>{return el.id === obj.id})
        debugger
        if(!obj.id) {
            let curItem = challengeInfo.find(el=>{return !el.pass})
            let objStr = JSON.stringify(curItem)
            sessionStorage.setItem('enterStage',objStr)
            toChallenge(obj)
        }else
        if(index==0 || challengeInfo[index-1].pass){
            let objStr = JSON.stringify(obj)
            sessionStorage.setItem('enterStage',objStr)
            toChallenge(obj)
        }else{
            Toast.show({
                icon: 'fail',
                content: intl.formatMessage({ id: 'challenge.desc7' }),
            })
            return
        }
    }

    return(<div className="ChallengeRoad">
        <div className="top">
            <div className="backIcon" onClick={() => { closeMask() }}>
                <div className="back-icon"></div>
                {/* <Icon type="left" color="#fff" /> */}
            </div>
        </div>
        <div className="card-cont">
            <div className="rules-card">
                    <div className="card-top">
                        <div>{intl.formatMessage({ id: 'challenge.cha1First' })+currentStage?.name+intl.formatMessage({ id: 'challenge.cha1Last' })}</div>
                        <div className="start-btn" onClick={gotoChallenge}>{intl.formatMessage({ id: 'challenge.startCha' })}</div>
                    </div>
                    <div className="rules-cont" >
                        <div className="rules-name">{intl.formatMessage({ id: 'challenge.rules' })}</div>
                        <div className="rules-row">
                            {
                            currentStage?.limitTime ==0 ?`1.${intl.formatMessage({ id: 'challenge.rulesTime1first' }) + currentStage?.correctNumber+intl.formatMessage({ id: 'challenge.rulesTime1last' })}`:
                            // `1.您需要在${currentStage?.limitTime}分钟内答对${currentStage?.correctNumber}道题！`
                            `1.${intl.formatMessage({ id: 'challenge.rulesTime2first' })+currentStage?.limitTime+intl.formatMessage({ id: 'challenge.rulesTime2mid' })}${currentStage?.correctNumber+intl.formatMessage({ id: 'challenge.rulesTime1last' })}`
                            }
                        </div>
                        <div className="rules-row">
                            {
                                currentStage?.challengeTime ==0 ?
                                `2.${intl.formatMessage({ id: 'challenge.nolimit' })}`:
                                // `2.该关卡您共有${currentStage?.challengeTime}次闯关机会！`
                                `2.${intl.formatMessage({ id: 'challenge.rules2first' })+currentStage?.challengeTime+intl.formatMessage({ id: 'challenge.rules2last' })}`
                            }

                        </div>
                    </div>
                
            </div>
            

        </div>
        <div className="roads-cont">
            {
                challengeInfo?.length?challengeInfo.map((item,index) => {
                    console.log('challengeInfo',item,index)
                    if(index % 2 == 0) {
                        //
                        return(
                            <div className={index===0?'road-bg':'road-bg bg-up'} style={{transform: `translateY(-${(index/2)*1.96}rem)`}}> 
                                <div className="right-Level">
                                    <div className={item.pass?'pass_level':'unpass_level'} onClick={()=>gotoChallenge(item)}></div>
                                    {index}
                                    </div>
                                {
                                    challengeInfo.length > index+1?
                                    <div className="left-Level"><div onClick={()=>gotoChallenge(challengeInfo[index+1])} className={challengeInfo[index+1].pass?'pass_level':'unpass_level'}></div>{index+1}</div>:''
                                }
                                
                            </div>
                        )
                    }
                    
                }):''
            }
        </div>
        
    </div>)
}


export default memo(ChallengeRoad);