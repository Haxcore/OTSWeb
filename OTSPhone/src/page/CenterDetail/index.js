import "./index.less";
import { useEffect, useState, memo } from "react";
import { NavBar, Icon, SearchBar } from "antd-mobile";
import PageWrap from "./../../components/PageWrap";
import JRoll from "./../../components/Jroll";
import ListItem from "./../../components/ListItem";
import { useRequestPageData } from "./../../util/hooks";
import { methodName, pageTitle } from "./config.js";
import { resetClassTransform } from "../../util";
import { FormattedMessage,useIntl  } from 'react-intl';

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const CenterDetail = (props) => {
    const intl = useIntl();

    const [height, setHeight] = useState(document.documentElement.clientHeight);
    const [rName,setRName]=useState("");//记录搜索中的名称
    const [chooseParams,setChooseParames]=useState({});//记录过滤条件

    useEffect(() => {
        const height = document.documentElement.clientHeight
            - document.querySelector(".am-navbar").offsetHeight
            - document.querySelector(".am-search").offsetHeight;
        setHeight(height)
    }, [setHeight])

    const headerRender =() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { props.history.push("/center") }}>
                {pageTitle[props.match.params.type]}
            </NavBar>,
            <SearchBar key="search_bar" placeholder={ intl.formatMessage({ id: 'btn.search' })} maxLength={30}
                value={rName}
                onChange={(v) => { setRName(v) }}
                onSubmit={(v) => {
                    let params = {
                        name: v ? v : "",
                    }
                    setChooseParames(params);
                    resetClassTransform(".itemUl");
                }} 
                onCancel={(v) => { setRName("");setChooseParames("");resetClassTransform(".itemUl");}}
                />
        ]
    }
    let [status,List,pageCallback]=useRequestPageData(methodName[props.match.params.type],null,null,chooseParams);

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

    function goDetail(id,title) {
        if (!props.match.params || !props.match.params.type) {
            return
        }
        let type = props.match.params.type;
        switch (type) {
            case "classcenter":
                props.history.push({
                    pathname: `/classdetail/${id}`,
                    params: {
                        title: title,
                        backUrl: `/centerdetail/${type}`
                    }
                })
                break;
            case "coursecenter":
                props.history.push({
                    pathname: `/coursedetail/${id}`,
                    params: {
                        title: title,
                        backUrl: `/centerdetail/${type}`
                    }
                })
                break;
            case "examcenter":
                props.history.push({
                    pathname: `/exam/${id}`,
                    params: {
                       title:title,
                    //    data:_e,
                       backUrl: `/centerdetail/${type}`
                    }
                })

                break;
            default:
                break;
        }
    }

    return (<PageWrap className="centerDetailPage" headerRender={headerRender} status={jstatus} pullRefresh={false}>
        <div className="myTaskCont">
             <JRoll scrollY={true} height={`${height}px`} status={status} callback={() => { pageCallback() }}>
                {
                    List.map((_e, _i) => {
                        return <ListItem key={_e.cell[0]} imgUrl={_e.cell[9]}  title={_e.cell[1]} desc={_e.cell[6]}
                                         start={_e.cell[10]} end={_e.cell[11]} 
                                         status={_e.cell[12]}
                                         onClick={() => { goDetail(_e.id,_e.cell[1]) }}>
                                </ListItem>
                    })
                }

            </JRoll>
        </div>
    </PageWrap>);
}

export default memo(CenterDetail);