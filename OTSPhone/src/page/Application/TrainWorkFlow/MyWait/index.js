import "./index.less";
import { useEffect, useState, memo } from "react";
import { NavBar, Icon, SearchBar, Card } from "antd-mobile";
import PageWrap from "./../../../../components/PageWrap";
import JRoll from "./../../../../components/Jroll";
import { useRequestPageData } from "./../../../../util/hooks";
import { queryTableList, selectMyApply } from "../../../../util/request";
import { resetClassTransform } from "../../../../util";
import { FormattedMessage,useIntl  } from 'react-intl';

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const MyWait = (props) => {

    const [height, setHeight] = useState(document.documentElement.clientHeight);
    const [rName,setRName]=useState("");//记录搜索中的名称
    const [chooseParams,setChooseParames]=useState({range : 2,filterState:"Applying"});//记录过滤条件
    const intl = useIntl();

    useEffect(() => {
        const height = document.documentElement.clientHeight
            - document.querySelector(".am-navbar").offsetHeight
            - document.querySelector(".am-search").offsetHeight;
        setHeight(height)
    }, [setHeight])

    const headerRender =() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { props.history.push("/application") }}>
                {intl.formatMessage({ id: 'todo.ToDoList' })}
            </NavBar>,
            <SearchBar key="search_bar" placeholder={intl.formatMessage({ id: 'todo.plzCodeToFilter' })} maxLength={30}
                value={rName}
                onChange={(v) => { setRName(v) }}
                onSubmit={(v) => {
                    
                    let params = {
                        ...chooseParams,
                        tablefilter_tableid: v ? v : "",
                    }
                    setChooseParames(params);
                    resetClassTransform(".itemUl");
                }} 
                onCancel={(v) => { setRName("");setChooseParames({range : 2,filterState:"Applying"});resetClassTransform(".itemUl"); }}
                />
        ]
    }
    let [status,List,pageCallback]=useRequestPageData(queryTableList,null,null,chooseParams);

    const [jstatus, setJstatus] = useState("loading");

    useEffect(()=>{   
             
        if(status === 'loadSuccess'){
            setJstatus("success");
        }else if(status === 'noData'){
            if(List.length === 0){
                setJstatus("null");
            }else{
                setJstatus("success");
            } 
        }else if(status === 'loadFail'){
            setJstatus("error");
        }else if(status === 'refresh'){
            setJstatus("loading");
        }
         
    }, [status,List])

    function goDetail(classType,id) {

        if (classType === 'ApplyAddCourseTable' || classType === 'ApplyAddTrainClass' || classType === 'ApplyVideoTable') {
            props.history.push({
                pathname: `/application/workFlow/openForm`,
                params: {
                    tabletype: classType,
                    tableid: id,
                    callback: () => {
                        props.history.push(`/application/workFlow/wait`)
                    }
                }
            })
        }         
    }

    return (<PageWrap className="MyRequestPage" headerRender={headerRender} status={jstatus} pullRefresh={false}>
        <div className="myTaskCont">
             <JRoll scrollY={true} height={`${height}px`} status={status} callback={() => { pageCallback() }}>
                <Card className="myCard">
                    {

                        List.map((_e, _i) => {
                            const [id,trainGoal,statecode,state,name,departmentname,inittime,actionname,next,type,classType,dealer] = _e.cell;
                            return <Card.Body  key={_i} onClick={()=>{goDetail(classType,id)}} >
                                 <li className="tableType">{type}</li>
                                <li className="tableID">{id}</li>
                                <li className="tableContent" >
                                <div className="emp-time">{intl.formatMessage({ id: 'todo.madeTime' })}：{inittime}</div>
                                    <div className="table-emp" >
                                        <div className="emp-name">{intl.formatMessage({ id: 'todo.curUser' })}：{dealer}</div>
                                        <div className="tables-status">{intl.formatMessage({ id: 'label.status' })}：{state}</div>
                                        </div>
                                   
                                </li>
                            </Card.Body>
                        })
                    }

                </Card>
            </JRoll>
        </div>
    </PageWrap>);
}

export default memo(MyWait);