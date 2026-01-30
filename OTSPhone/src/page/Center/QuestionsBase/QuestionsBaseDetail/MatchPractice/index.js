/*
 * @Date: 2024-05-24 14:48:36
 * @LastEditTime: 2024-06-06 09:53:12
 * @FilePath: \OTSPhone\src\page\Center\QuestionsBase\QuestionsBaseDetail\MatchPractice\index.js
 * @Description: 
 */
import {useState,useEffect,useReducer,useContext} from "react";
import { allListTypeCount,getOrderExerciseAnwsers,all,post} from "../../../../../util/request.js"
import Practice from "../../QuestionAnswer"
import StatusBox from "./../../../../../components/StatusBox";
import { useLocation } from "react-router-dom";
import { todoReducer, initTodoNums,QuestionsContext } from "../reducer.js";
import { FormattedMessage } from 'react-intl';

const MatchPractice=(props)=>{

    const id=props.match.params.id;
    const location = useLocation();

    const query = new URLSearchParams(location.search);
    const [loading,setLoading]=useState(true);
    const [pagination,setPagination]=useState({page: 1, pageSize: 10,total:0,id:id,type:"forMatchExam"});
    const [sideSource,setSideSource]=useState([]);
    const [answerData,setAnswerData]=useState([]);
    const [questionInfo,setQuestionInfo]=useState([]);
    const [setting,setSetting]=useState({});
    const [state,dispatch] = useReducer(todoReducer, initTodoNums);

    //!初始化并行请求
    const fetch = (params = {}) => {

        setLoading(true);
        const pre = post('/practice/isPracticeExist', params);//练习信息
        pre.then((res) => {
            if (res.status === 200 && res.data.data === 'success') {
                const _questionInfo = state.matchQuestionData.questionInfo
                setSideSource(state.matchQuestionData.data);
                setQuestionInfo(_questionInfo);
                setLoading(false);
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
        // <QuestionsContext.Provider value={store}>

            <div className="baseManagePage seq-baseMag" >        
                 {
                    loading?
                    <StatusBox status={"loading"} />
                    :
                    
                    <Practice rid={id} stype={"forMatchExam"} sourceAnswer={answerData} sourceSide={sideSource} 
                    sourceQuestionInfo={questionInfo} refresh={refresh} title={<FormattedMessage id="practice.pk" />}
                    footerHidden={true} {...props} mock={false} 
                    finishedChallenge={backFuc}
                    matchCorrentCount={state.matchCorrentCount}
                    matchRoomInfo={state.matchRoomInfo}
                    matchWS={state.matchWS}
                    dispatch={dispatch}
                    ></Practice>
                 }
            </div>
        //    </QuestionsContext.Provider>
    );
}
export default MatchPractice;
