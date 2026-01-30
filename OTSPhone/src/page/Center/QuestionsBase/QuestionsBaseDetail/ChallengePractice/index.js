/*
 * @Date: 2024-05-24 14:48:36
 * @LastEditTime: 2024-06-05 19:37:56
 * @FilePath: \OTSPhone\src\page\Center\QuestionsBase\QuestionsBaseDetail\ChallengePractice\index.js
 * @Description: 
 */
import {useState,useEffect,useReducer} from "react";
import { allListTypeCount,getOrderExerciseAnwsers,all,post} from "../../../../../util/request.js"
import Practice from "../../QuestionAnswer"
import StatusBox from "./../../../../../components/StatusBox";
import { useLocation } from "react-router-dom";
import { FormattedMessage } from 'react-intl';

const ChallengePractice=(props)=>{

    const id=props.match.params.id;
    const location = useLocation();

    const query = new URLSearchParams(location.search);
    const configId = query.get("qid");
    const [loading,setLoading]=useState(true);
    const [pagination,setPagination]=useState({page: 1, pageSize: 10,total:0,id,type:"forChallengeExam",configId});
    const [sideSource,setSideSource]=useState([]);
    const [answerData,setAnswerData]=useState([]);
    const [questionInfo,setQuestionInfo]=useState([]);
    const [setting,setSetting]=useState({});
    let enterStage = JSON.parse(sessionStorage.getItem('enterStage'))
    //!初始化并行请求
    const fetch = (params = {}) => {

        setLoading(true);
        const pre = post('/practice/isPracticeExist', params);//练习信息
        pre.then((res) => {
            if (res.status === 200 && res.data.data === 'success') {
                const v1 = post('/practice/challenge', params);//答案

                all([v1,]).then((res) => {
                    //res为接收的数组
                    const res1 = res[0]?.data?.data;
                    const _questionInfo = res[0].data.questionInfo;

                    setSideSource(res1);
                    setQuestionInfo(_questionInfo);
                    setLoading(false);

                });
            }
        });
    };
    //!初始化请求题目集合
    useEffect(() => {
        fetch({...pagination})
    }, []);
    const refresh=(setting={})=>{
        setSetting(setting);
        fetch({...pagination});
    }
    
    const backFuc=(param)=>{
        props.history.push({
            pathname:`./../${id}`,
            query:{fromPage:param || ''} 
        });
    }

    return (
            <div className="baseManagePage seq-baseMag" >        
                 {
                    loading?
                    <StatusBox status={"loading"} />
                    :
                    
                    <Practice rid={id} stype={"forChallengeExam"} configId={configId} enterStage={enterStage} sourceAnswer={answerData} sourceSide={sideSource} sourceQuestionInfo={questionInfo} refresh={refresh} title={<FormattedMessage id="train.challenge" />} footerHidden={true} {...props} mock={false} finishedChallenge={backFuc}></Practice>
                 }
            </div>
    );
}
export default ChallengePractice;
