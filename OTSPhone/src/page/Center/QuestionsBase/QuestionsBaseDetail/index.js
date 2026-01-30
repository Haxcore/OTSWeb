import "./index.less";
import { memo, useState,useEffect,useContext,useReducer} from "react";
import { NavBar, Icon,  Button,List, Modal, InputItem, TextareaItem } from "antd-mobile";
import { useRequest } from "./../../../../util/hooks";
import { queryRepositoryInfo,collectReposity,disCollectReposity, savePracticeBasic, clearQuestionsInPractice,getOrderPracticeRealIndex,getChallengeInfo,post} from "../../../../util/request.js"
import PageWrap from "../../../../components/PageWrap";
import { ToastFunc } from "../../../../util";
import { ImageUploader,SafeArea,Mask } from "antd-mobile-v5";
import { Prompt } from "react-router-dom";
import { hideLoading, showLoading } from "../../../../util/Axios";
import ChallengeRoad from "../../../../components/ChallengeRoad";
import MatchPKPre from "../../../../components/MatchPKPre";
import { todoReducer, initTodoNums,QuestionsContext } from "./reducer.js";
import { FormattedMessage,useIntl  } from 'react-intl';


const QuestionsBaseDetail = (props) => {
    const intl = useIntl();

    const [showEditTitleCatlogDlg,setShowEditTitleCatlogDlg]=useState(false);//题库管理编辑题库对话框
    const [showManageCatlogDlg,setShowManageCatlogDlg]=useState(false);//题库管理对话框

    const [needPrompt,setNeedPrompt]=useState(true);

    const headerRender = () => {
            return [
                <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {onLeftMenuBack()}}
                rightContent={hasIn ? <span onClick={() => {setShowManageCatlogDlg(true)}}><FormattedMessage id="induct.manage" /></span> : ""}
                >
                    <FormattedMessage id="train.practiceDetail" />
                </NavBar>
            ]
    }
    let nodeId=props.match.params.id;//类别id

    // let title=props.location.params ? props.location.params.title :"";

    let [data, status, onRefresh] = useRequest(queryRepositoryInfo, { id: nodeId});

    let [odata, ostatus, orderRefresh] = useRequest(getOrderPracticeRealIndex, { id: nodeId});


    const [jstatus,setJstatus]=useState(null);

    const[rid,setRid]=useState(null);//题库id

    const [hasIn,setHasIn]=useState(false);//是否收藏

    const [baseBasicMsg,setBaseBasicMsg]=useState({basicTitle: data ? data.name : "",profile: data ? data.profile : "",headerImage:null , headerURL:[]});//题库信息

    const [orderIndex,setOrderIndex]=useState(0);//题库管理对话框
    const [maskVisible,setMaskVisible]=useState(false);//闯关蒙层
    const [matchVisible,setMatchVisible]=useState(false);//匹配蒙层

    
    const [challengeInfo,setChallengeInfo]=useState([]);//闯关信息
    const [currentQuestionCount,setCurrentQuestionCount]=useState('');
    const [enterStage,setEnterStage]=useState({});
    const [state,dispatch] = useReducer(todoReducer, initTodoNums);
    //刷新题库
    const onRefreshQuestionBase=()=>{

        onRefresh();
        orderRefresh();
    }

 
    useEffect(() => {

        if (data) {
            setHasIn(data.isCollected);
            setRid(data.repositoryId);
            // setRid(data?.matchCorrentCount);
            dispatch({
                type:'matchCorrentCount',
                data:data?.matchCorrentCount
            })
            setBaseBasicMsg({...baseBasicMsg,basicTitle: data ? data.name : "",profile: data ? data.profile : "",
            headerURL: data.fileUrl? [{url:data.fileUrl}]:[] });            
        }
        setJstatus(status)
 
    }, [data]) 


    useEffect(() => {

        if (odata) {
            setOrderIndex(odata.currentIndex);     
        }
  
    }, [odata]) 



    //收藏题库
    const collectRep=(callback)=>{

        if(!nodeId){
            return
        }
        let method= hasIn ? disCollectReposity :collectReposity;
        let textDesc=hasIn ?  intl.formatMessage({ id: 'tip.ifCancelCol' }) :  intl.formatMessage({ id: 'tip.ifCol' })

        Modal.alert(intl.formatMessage({ id: 'label.tip' }), textDesc,
        [
            {
                text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => {
                }
            },
            {
                text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {
                    method({id: nodeId}).then((data)=>{
                        if(data.data.code === 200){
                            onRefreshQuestionBase();
                             if(callback){
                                callback();
                             }
                        }
                    })
                }
            }
        ]);
      
    }

    //菜单返回
    const onLeftMenuBack = () => {

        if (!props.location.params) {
            window.history.back(-1);
            return;
        }

        const { callBack, backUrl } = props.location.params;

        if (callBack) {
            callBack();
        } else if (backUrl) {
            props.history.push(backUrl)
        }

    }
     
    //清空记录
    const clearRecords = (type) => {

        let content= ""
        if(type === "forWrongExam"){
            content=intl.formatMessage({ id: 'train.wrongAns' });
        }else if(type === "forCollectExam"){
            content=intl.formatMessage({ id: 'btn.collect' });
        }
        Modal.alert(intl.formatMessage({ id: 'label.tip' }), intl.formatMessage({ id: 'tip.confirmClearAll' })+content+'？',
            [
                { text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => { } },
                {
                    text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => {

                        clearQuestionsInPractice({id:nodeId,type:type}).then((data)=>{
                            if(data.data.code === 200){
                                onRefreshQuestionBase();
                                ToastFunc({content:intl.formatMessage({ id: 'tip.clearCom' })})
                            }
                        })


                    }
                }])
    }
    const config={
        mistake:0,
        collect:1,
        order:2,
        mock:3,
        random:4,
        spacial:5,
        classify:6,
        search:7,
        daily:8,
        pk:9,
        challenge:10,
    }
    //!初始化
    const startInit=(_config)=>{
        if (!hasIn) {
             ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.plzCol' })});

            return;
        }
        switch(_config){
            case config.mistake:
                toMistakedPractice();
                return;
            case config.collect:
                toCollectPractice()
                return;
            case config.order:
                toOrderPractice();
                return;
            case config.mock:
                toMockExam();
                return;
            case config.random:
                toRandomPractice();
                return;
            case config.spacial:
                toSpecialPractice();
                return;
            case config.classify:
                toClassify();
                return;
            case config.search:
                toSearch();
                return;
            case config.daily:
                toDaily();
                return;
            case config.pk:
                toMatchPK();
                return;
            case config.challenge:
                canIntoChallenge();
                return;
            default:
                ToastFunc({type:"info",content:intl.formatMessage({ id: 'tip.noSup' })});

                return;
        }
    }
    //错题练习
    const toMistakedPractice=()=>{
        if(!data.mistakeQuesionNumber||data.mistakeQuesionNumber===0){
            ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.wrongNotEnough' })});

            return;
        }
        props.history.push(`./${rid}/mistakedPractice`)
    }
    //收藏练习
    const toCollectPractice=()=>{
        if(!data.collectionQuestionNumber||data.collectionQuestionNumber===0){
            ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.colNotEnough' })});

            return;
        }
        props.history.push(`./${rid}/collectedPractice`)
    }
    //随机练习
    const toRandomPractice=()=>{
        props.history.push(`./${rid}/randomPractice`)
    }
    //顺序练习
    const toOrderPractice=()=>{
        props.history.push(`./${rid}/orderPractice`)
    }
    //模拟考试
    const toMockExam=()=>{

        props.history.push({
            pathname: `./${rid}/mockSetting`,
            params: {
               needCheckLast:true
            }
        })

    }
    const toSpecialPractice=()=>{
        ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.noSup' })});
    }

    //模拟考试
    const toSearch=()=>{

        props.history.push({
            pathname: `./${rid}/SearchBase`,
        })

    }

    //模拟考试
    const toClassify = () => {

        props.history.push({
            pathname: `./${rid}/ClassifyPracticeDes`,
        })

    }

    //每日一题
    const toDaily=()=>{

        props.history.push({
            pathname: `./${rid}/DailyPractice`,
        })

    }

     //闯关
     const toChallenge=(value)=>{
        props.history.replace(`./${rid}/ChallengePractice?qid=${value.id}`)
    }

    // 多人PK
    const toMatchPractice=()=>{
        props.history.push(`./${rid}/matchPractice`)
        
    }

    const toShowMask = ()=> {
        setMaskVisible(true)
    }
    
    //保存题库信息
    const saveQuestionBasic=()=>{
        const {basicTitle,profile,headerImage,headerURL}=baseBasicMsg;
         
        console.error("baseBasicMsg:",basicTitle,profile,headerImage);

        if(!basicTitle){
            ToastFunc({content:intl.formatMessage({ id: 'tip.pracNameCantEmpty' })});
            return;
        }

        let formData = new FormData();
        formData.append("id", nodeId);
        formData.append("name", basicTitle);
        formData.append("profile", profile);
        formData.append("fromFile", headerImage);
        formData.append("showImage", headerURL && headerURL.length > 0 ? true : false);//判断是否界面显示图片


        showLoading();
        savePracticeBasic(formData).then((data)=>{
            
            if(data.status === 200 && data.data && data.data.result === "success"){
                ToastFunc({content:intl.formatMessage({ id: 'tip.saveSuc' })});
                onRefresh();
                setShowEditTitleCatlogDlg(false);
            }else{
                ToastFunc({content:intl.formatMessage({ id: 'tip.saveFaild' })});
            }
            hideLoading();
        })

    }

    function mockUpload(file) {
 
        let url =  {
            "url": URL.createObjectURL(file),
         }
         
        setTimeout(()=>setBaseBasicMsg({ ...baseBasicMsg, headerImage: file ,headerURL: [url]}),50);
        return url;
    }

    const canIntoChallenge= ()=>{
        let param ={
            id:data.repositoryId,
            type:"forChallengeExam"
        }
        const pre = post('/practice/isPracticeExist', param);//练习信息
        
        pre.then((res) => {
            if (res.status === 200 && res.data.data === 'success') {
                getChallengeInfo({id:data.repositoryId}).then(res=>{
                    if(res.status ==200){
                        let list = res?.data?.data
                        setCurrentQuestionCount(res.data.totalQuestionSize)
                        if(list?.length){
                            setChallengeInfo(list)
                            toShowMask()
                        }else{
                             ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.noChaInfo' })});
                            return
                        }
                    }
                }).catch(err=>{
                    console.error(err);
                })
            }
        });
    }

    // 打开匹配窗口
    const toMatchPK = () => {
        setMatchVisible(true)
    }


    return (
        // <QuestionsContext.Provider value={store}>
        <PageWrap className="myTaskPage" id="myTaskPage" headerRender={headerRender} status={jstatus} pullRefresh={true}  scrollToTopTarget=".baseDetailPage .myclassBaseCont" onRefresh={()=>{        
            onRefreshQuestionBase()
        }}>
            <div className="baseDetailPage" >
                <div className="myclassBaseCont">
                    <div className="class-msg">
                        <div className="class-title msgPlug c-omit">{data ? data.name : ""}</div>
                        <div className="class-remark "><FormattedMessage id="label.updateTime" />：{data ? data.updateTime : "" }</div>
                        <div className="class-remark  " >
                            <div className="remark-item"><FormattedMessage id="train.author" />：{data ? data.username : "" }</div>
                            <div className="remark-item"><FormattedMessage id="train.qNums" />：{data ? data.number : "" }</div>
                            <div className="remark-item"><FormattedMessage id="train.collectNums" />：{data ? data.collectionNum : "" }</div>
                        </div>
                        <div className="class-remark  class-profile"><FormattedMessage id="label.profile" />：{data ? data.profile : "" }</div>
                        <div className="class-enterclass"  onClick={()=>{collectRep()}}>{
                            hasIn ? <Button className="class-been-enter-btn" size="small"><FormattedMessage id="btn.alcollect" /></Button>:<Button className="class-enterbtn" size="small">{intl.formatMessage({ id: 'btn.collect' })}</Button>
                        }
                        </div>
                    </div>
                    <div className="class-task-e-content">
                        <div className="class-task-title"><FormattedMessage id="train.pracRecord" /></div>
                        <div className="c-content" style={{ pointerEvents: 'all'}}>
                            <div className="history-content" onClick={() => startInit(config.mistake)}>
                                <div className="history-item-icon icon-wrong"></div>
                                <div className="history-item-title"><FormattedMessage id="train.myFault" /></div>
                                <div className="history-item-num">({data.mistakeQuesionNumber ? data.mistakeQuesionNumber  : 0})</div>
                            </div>
                            <div className="history-content"  onClick={() => startInit(config.collect)}>
                                <div className="history-item-icon icon-collect"></div>
                                <div className="history-item-title"><FormattedMessage id="train.myCollet" /></div>
                                <div className="history-item-num">({data.collectionQuestionNumber ? data.collectionQuestionNumber : 0})</div>

                            </div>
                        </div>
                    </div>
                    
                    <div className="class-task-title"><FormattedMessage id="train.practiceMode" /></div>

                    <div className="class-content">

                            <div className="tabsWrap">
                                <List className="chapterList" key="classDetailList" style={{ pointerEvents: 'all'}}>

                                    <List.Item className="list-item" onClick={() => startInit(config.order)} >
                                        <div className="task-title li-tema" >
                                            <div className="task-icon">
                                                <div className={`bgImage bgImage_seq`} ></div>
                                            </div>
                                            <div className="task_content">
                                                <div className="cont-title bold" ><FormattedMessage id="train.orderPrac" /></div>
                                                <div className="cont-content" >{orderIndex !== undefined ? orderIndex : "0"}/{data && data.number ? data.number : "0"}</div>
                                            </div>
                                        </div>

                                    </List.Item>

                                    <List.Item className="list-item" onClick={() => startInit(config.mock)} >
                                        <div className="task-title li-tema" >
                                            <div className="task-icon">
                                                <div className={`bgImage bgImage_mock`}></div>
                                            </div>
                                            <div className="task_content">
                                                <div className="cont-title bold" ><FormattedMessage id="train.simExam" /></div>
                                                <div className="cont-content" ><FormattedMessage id="train.bySimExam" /></div>
                                            </div>
                                        </div>
                                    </List.Item>
                                </List>
                                <List className="chapterList" key="classDetailList2" style={{ pointerEvents: 'all' }}>
                                    <List.Item className="list-item" onClick={() => startInit(config.classify)} >
                                        <div className="task-title li-tema" >
                                            <div className="task-icon">
                                                <div className={`bgImage bgImage_classify`}></div>
                                            </div>
                                            <div className="task_content">
                                                <div className="cont-title bold" ><FormattedMessage id="train.typePrac" /></div>
                                                <div className="cont-content" ><FormattedMessage id="train.byTypePrac" /></div>
                                            </div>
                                        </div>
                                    </List.Item>
                                    <List.Item className="list-item" onClick={() => { startInit(config.random)}} >
                                        <div className="task-title li-tema" >
                                            <div className="task-icon">
                                                <div className={`bgImage bgImage_radom`}></div>
                                            </div>
                                            <div className="task_content">
                                                <div className="cont-title bold" ><FormattedMessage id="train.random" /></div>
                                                <div className="cont-content" ><FormattedMessage id="train.byRandom" /></div>
                                            </div>
                                        </div>
                                    </List.Item>
                                </List>
                                <List className="chapterList" key="classDetailList3" style={{ pointerEvents:'all' }}>
                                    <List.Item className="list-item" onClick={() => {startInit(config.search)}} >
                                        <div className="task-title li-tema" >
                                            <div className="task-icon">
                                                <div className={`bgImage bgImage_search`}></div>
                                            </div>
                                            <div className="task_content">
                                                <div className="cont-title bold" ><FormattedMessage id="train.search" /></div>
                                                <div className="cont-content"><FormattedMessage id="train.bySearch" /></div>
                                            </div>
                                        </div>
                                    </List.Item>
                                    <List.Item className="list-item" onClick={() => {startInit(config.daily)}} >
                                        <div className="task-title li-tema" >
                                            <div className="task-icon">
                                                <div className={`bgImage bgImage_daily`}></div>
                                            </div>
                                            <div className="task_content">
                                                <div className="cont-title bold" ><FormattedMessage id="train.dailyPrac" /></div>
                                                <div className="cont-content"><FormattedMessage id="train.byDailyPrac" /></div>
                                            </div>
                                        </div>
                                    </List.Item>
                                </List>


                                <List className="PKQuestion" key="classDetailList5" style={{ pointerEvents:'all' }}>
                                    <List.Item className="list-item" onClick={() => {startInit(config.pk)}} >
                                        <div className="task-title li-tema" >
                                            <div className="task-icon">
                                                <div className={`bgImage bgImage_pk`}></div>
                                            </div>
                                            <div className="task_content">
                                                <div className="cont-title bold" ><FormattedMessage id="train.matchPK" /></div>
                                                <div className="cont-content"><FormattedMessage id="train.byMatchPK" /></div>
                                            </div>
                                        </div>
                                    </List.Item>
                                    <List.Item className="list-item" onClick={() => {startInit(config.challenge)}} >
                                        <div className="task-title li-tema" >
                                            <div className="task-icon">
                                                <div className={`bgImage bgImage_challenge`}></div>
                                            </div>
                                            <div className="task_content">
                                                <div className="cont-title bold" ><FormattedMessage id="train.challenge" /></div>
                                                <div className="cont-content"><FormattedMessage id="train.bychallenge" /></div>
                                            </div>
                                        </div>
                                        
                                    </List.Item>
                                </List>
                                

                            </div>


                    </div>
                </div>
                    {/* 题目管理对话框 */}
                    <Modal className="modal-manage-catlog-dlg"
                        popup
                        visible={showManageCatlogDlg}
                        closable={false}
                        onClose={() => { }}
                        animationType="slide-up"
                        afterClose={() => { }}
                    >
                        <div className="baseManagePage" >
                            <div style={{backgroundColor:"#fff"}}>
                                <SafeArea position='top' />
                            </div>
                            <div className="myclassHeader">

                                <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { setShowManageCatlogDlg(false) }}>
                                <FormattedMessage id="train.practiceManage" />
                            </NavBar>

                            </div>

                            <List className="down">

                                <List.Item key="nav_bar_title" onClick={() => {
                                    setShowEditTitleCatlogDlg(true);
                                    setBaseBasicMsg({...baseBasicMsg, headerURL: baseBasicMsg.headerURL &&  baseBasicMsg.headerURL.length >0 ?
                                            baseBasicMsg.headerURL : (data && data.fileUrl ? [{url:data.fileUrl }] :[])});
                                    }}>
                                    <div className="cont"><FormattedMessage id="btn.editBank" /></div>
                                    <Icon type='right' color='#323232' />
                                </List.Item>
                                <List.Item key="nav_bar_clear" onClick={() => clearRecords("forWrongExam")}>
                                    <div className="cont"><FormattedMessage id="practice.clearError" /></div>
                                    <Icon type='right' color='#323232' />
                                </List.Item>
                                <List.Item key="nav_bar_delete" onClick={() => clearRecords("forCollectExam")}>
                                    <div className="cont"><FormattedMessage id="practice.clearCollect" /></div>
                                    <Icon type='right' color='#323232' />
                                </List.Item>

                                <List.Item key="nav_bar_discollect" className="list-item-save"  onClick={() => collectRep(
                                    function(){
                                        setShowManageCatlogDlg(false);
                                    }
                                )}>
                                        <Button key="item_discollect" className="discollect" ><FormattedMessage id="btn.cancleCollect" /></Button>
                                </List.Item>

                            </List>
                        </div>
                    </Modal>

                    {/* 编辑题目标题对话框 */}
                    <Modal className="modal-manage-catlog-dlg"
                        popup
                        visible={showEditTitleCatlogDlg}
                        closable={false}
                        onClose={() => { }}
                        animationType="slide-up"
                        afterClose={() => { }}
                    >
                        <div className="baseManagePage" >
                            <div style={{backgroundColor:"#fff"}}>
                                <SafeArea position='top' />
                            </div>
                            <div className="myclassHeader">

                                <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { setShowEditTitleCatlogDlg(false) }}>
                                <FormattedMessage id="train.editPracInfo" />
                            </NavBar>

                            </div>

                            <List className="down">

                                <List.Item >
                                    <div className="cont-title"><span style={{color:"red"}}>*</span><FormattedMessage id="train.pracName" />&nbsp;<div style={{color:"red", whiteSpace: "pre-line",wordBreak: "break-all"}}>(<FormattedMessage id="tip.afterChangeShow" />)</div></div>
                                    <div className="cont-title-content">
                                        <InputItem key="item_title" placeholder={intl.formatMessage({ id: 'train.plzPracName' })} onChange={(v) => {
                                            setBaseBasicMsg({ ...baseBasicMsg, basicTitle: v });
                                        }} value={baseBasicMsg.basicTitle}></InputItem>
                                    </div>
                                </List.Item>
                                <List.Item >
                                    <div className="cont-remark"><FormattedMessage id="practice.remark" /></div>
                                    <div className="cont-title-content">
                                    <TextareaItem key="item_remark" rows={5} count={200} maxLength={200} value={baseBasicMsg.profile}
                                        onChange={(v) => {
                                            setBaseBasicMsg({ ...baseBasicMsg, profile: v });
                                        }}
                                        placeholder={intl.formatMessage({ id: 'train.plzPracDesc' })}
                                    ></TextareaItem>
                                    </div>
                                </List.Item>
                                <List.Item >
                                    <div className="cont-remark"><FormattedMessage id="train.cover" /></div>
                                    <div className="cont-title-content">
 
                                    <ImageUploader
                                        value={baseBasicMsg.headerURL }
                                        onChange={(v) => {
 
                                            if(v.length === 0){//删除图片
                                                setBaseBasicMsg({ ...baseBasicMsg,headerImage: null ,headerURL: []});
                                            }
                                        }}
                                        upload={mockUpload}
                                        maxCount={1}
                                    />

                                    </div>
                                </List.Item>

                                <List.Item className="list-item-save">
                                    <Button key="item_save" className="save" onClick={()=>{saveQuestionBasic()}} ><FormattedMessage id="train.save" /></Button>
                                </List.Item>
                                
                            </List>
                        </div>
                    </Modal>
           
                <Prompt
                    when={needPrompt}
                    message={() => {

                        if (showEditTitleCatlogDlg) {//对话框在显示，则先关闭对话框
                            setTimeout(() => {
                                setShowEditTitleCatlogDlg(false);
                            }, 50);
                            return false;
                        } else if (showManageCatlogDlg) {//对话框在显示，则先关闭对话框
                            setTimeout(() => {
                                setShowManageCatlogDlg(false);
                            }, 50);
                            return false;
                        } else {
                            return true;
                        }
                    }}
                />
           
            </div>
            <Mask visible={maskVisible} opacity={0.2} getContainer={()=>{return document.getElementById('#myTaskPage')}}>
                {
                    maskVisible?
                    <ChallengeRoad 
                    closeMask={() => setMaskVisible(false)}
                    challengeInfo={challengeInfo}
                    toChallenge={toChallenge}
                    currentQuestionCount={currentQuestionCount}
                />:''
                }
                
            </Mask>
            <Mask visible={matchVisible} opacity={0.2} getContainer={()=>{return document.getElementById('#myTaskPage')}}>
                {
                    matchVisible?
                    <MatchPKPre 
                    closeMask={() => setMatchVisible(false)}
                    challengeInfo={challengeInfo}
                    toMatchPractice={toMatchPractice}
                    currentQuestionCount={currentQuestionCount}
                    qrid = {rid}
                />:''
                }
            </Mask>
        </PageWrap>
    
        // </QuestionsContext.Provider>
                    
    );

}
export default memo(QuestionsBaseDetail);