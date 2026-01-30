/*
 * @Date: 2024-05-24 14:48:36
 * @LastEditTime: 2024-07-18 14:58:43
 * @FilePath: \OTSPhone\src\page\Center\QuestionsBase\QuestionsBaseDetail\DailyPractice\index.js
 * @Description: 
 */
import {useState,useEffect} from "react";
import { allListTypeCount,getOrderExerciseAnwsers,all,post} from "../../../../../util/request.js"
import Practice from "../../QuestionAnswer"
import StatusBox from "./../../../../../components/StatusBox";
import { Card,SafeArea,Toast } from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';

const OrderPractice=(props)=>{
    const intl = useIntl();

    const id=props.match.params.id;
    const [loading,setLoading]=useState(true);
    const [pagination,setPagination]=useState({id:id,type:"forDailyExam"});
    const [sideSource,setSideSource]=useState([]);
    const [answerData,setAnswerData]=useState([]);
    const [questionInfo,setQuestionInfo]=useState([]);
    const [setting,setSetting]=useState({});
    //!初始化并行请求
    const fetch = (params = {}) => {

        setLoading(true);
        const pre = post('/practice/isPracticeExist', params);//练习信息
        pre.then((res) => {
            if (res.status === 200 && res.data.data === 'success') {
                const v1 = post('/practice/oneQuestionPerDay', params);//答案
                const v2 = post('/practice/records', params);//练习信息

                all([v1,v2]).then((res) => {
                    console.log('res',res);
                    if(res[0]?.data?.result === 'Failed') {
                        Toast.show({
                            icon: 'fail',
                            content: res[0]?.data?.param,
                        })
                    }
                    //res为接收的数组
                    const res1 = res[0].data.data;
                    const res2 = res[1].data;
                    const _questionInfo = res[0].data.questionInfo;
                    setSideSource(res1);
                    setAnswerData(res2);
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
    return (
            <div className="baseManagePage seq-baseMag" >        
                 {
                    loading?
                    <StatusBox status={"loading"} />
                    :
                    <Practice rid={id} stype={"forDailyExam"} sourceAnswer={answerData} sourceSide={sideSource?.length?sideSource:[]} sourceQuestionInfo={questionInfo?questionInfo:[]} refresh={refresh} title={<FormattedMessage id="practice.daily" />} footerHidden={true} {...props} mock={false}></Practice>
                 }
            </div>
    );
}
export default OrderPractice;

//forChallengeExam
//forDailyExam
//forMatchExam