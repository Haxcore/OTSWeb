import { useContext, useEffect } from "react";
import { BaseContext } from "./reducer.js";
import JRoll from "./../../../components/Jroll";
import StatusBox from "./../../../components/StatusBox";
 import { useRequestPageData } from "./../../../util/hooks.js";
import { useState } from "react";
import {  collectResource, getKonwledgeData, replaceAddressPort,UpViewCount } from "./../../../util/request.js";
import { Popover } from "antd-mobile";
import Item from "antd-mobile/lib/popover/Item";
import { FownloadfileFunc, ToastFunc,ParseTime } from "../../../util/index.js";
import { FormattedMessage,useIntl  } from 'react-intl';
import {Dialog,InfiniteScroll } from 'antd-mobile-v5'

const BaseDetail = ({ history, config , setShowBar, params}) => {
    const intl = useIntl();

    // 接收一个 context 对象（React.createContext 的返回值）并返回该 context 的当前值。
    // 当前的 context 值由上层组件中距离当前组件最近的 <MyContext.Provider> 的 value prop 决定。
    // 当组件上层最近的 <MyContext.Provider> 更新时，该 Hook 会触发重渲染，并使用最新传递给 MyContext provider 的 context value 值。
    // 即使祖先使用 React.memo 或 shouldComponentUpdate，也会在组件本身使用 useContext 时重新渲染。
    // 别忘记 useContext 的参数必须是 context 对象本身：
    const [state, dispatch] = useContext(BaseContext);
    const type = config.type;
    const data = state[type];
    const [popovervisiable,setPopovervisiable] =useState({});
    const [page,setPage] = useState({...params,page:1,rows:20});
    const [hasMore,setHasMore] = useState(true);
    const [atEnd,setatEnd] = useState(false);
    //处理Popover选择状态
    const handlePopoverChange = (visiable,id) => {     
        setPopovervisiable({...popovervisiable,id:visiable})  
    }

    const collectResourceList=(id)=>{
        collectResource({id:id}).then((data)=>{
            if(data.data.result === 'Failed'){
                ToastFunc({type:"info",content: data.param});
    
            }else{
                // refreshData();
                reload()
            }
        })
    }

  


    //处理Popover选择状态
    const handlePopoverSelect = (opt,target) => {  
          // "['oper','resourcetypetext','code','name','remark','type','lastEmployee','updatetime','url','viewRight','downLoadRight','hasCollection','filename','preVewUrl','resourcetype','viewcount','collectcount']",
        let id = target.id;

        setPopovervisiable({...popovervisiable,id:false})  
        if(opt.props.value === 'collectNote'){
           
            collectResourceList(id);
            
        }else if (opt.props.value === 'downloadNote'){
     
             let env = process.env.REACT_APP_ENV;
             if (env === "dev") {
                FownloadfileFunc("trainWeb/downloadFile?id="+id,null,null,intl );
                ToastFunc({content:intl.formatMessage({ id: 'rep.startDown' })+"..."});
             }else{
                 if(target && target.cell && target.cell.length > 17){
                    let [src] = replaceAddressPort(target.cell[17]);
                    FownloadfileFunc(src,()=>{setShowBar({url:src},true,"OutterView");},()=>{return document.querySelector(".knowledgePage") !== null},intl);
                    ToastFunc({content:intl.formatMessage({ id: 'rep.startDown' })+"..."});
                    
                }
                
             }
            UpViewCount({id:id});
        }else if (opt.props.value === 'viewNote'){
            previewFile(target);
            UpViewCount({id:id});
        }

    }

    const previewFile=(target)=>{
        let [oper, resourcetypetext, code, name, remark, type, lastEmployee, updatetime, url,viewRight,downLoadRight,hasCollection,filename,preVewUrl,resourcetype,viewcount,collectcount,surl] = target.cell;
        let nftype = "";

        //{/* //支持的文件格式png,jpeg,gif,bmp，pdf,CSV,xlsx,docx,mp4,webm,mp3 */}
        let [src, sgx] = replaceAddressPort(surl);
        if (sgx) {
            if (sgx === 'pdf') {
                nftype='pdf';
            } else if (sgx === 'mp4') {//各种视频类型
                nftype='mp4';
            } else if (sgx === 'webm') {
                nftype='webm';
            } else if (sgx === 'mov') {
                nftype='mov';
            } else if (sgx === 'png') {
                nftype='png';
            } else if (sgx === 'jpeg') {
                nftype='jpeg';
            } else if (sgx === 'gif') {
                nftype='gif';
            }else if (sgx === 'bmp') {
                nftype='bmp';
            } else {
                nftype='';
            }
        }
        if(nftype === ''){
            return;
        }

        let fileOption = {
            title: name,
            taskId: target.id,
            nftype: nftype,
            nsrc: src
        };
        setShowBar(fileOption,true,"FilePreView");
    }


    const [height, setHeight] = useState(document.documentElement.clientHeigh);

    useEffect(()=>{
        reload()
    },[type])

    useEffect(() => {
        // ! 正式环境和本地环境不同。本地环境需要减去底部tab的高度
        let diffHeight = 0;
        if (document.querySelector(".am-tab-bar")) {
            diffHeight = document.querySelector(".am-tab-bar").offsetHeight;
        }
        const height = document.querySelector(".am-tabs-content-wrap").offsetHeight - diffHeight;
        setHeight(height)
    }, [setHeight])

    // let [status, pageCallback,refreshData] = useRequestPageData(getKonwledgeData, config.type, dispatch,params); 
    const getMore = async() =>{
        let newPage = {...page,page:parseInt(page.page) + 1}
        setPage(newPage)
        setHasMore(false)
        getKonwledgeData(config.type, dispatch,newPage,getback)
        return false
    }
    const getback = (res) => {
        if(res.data.rows?.length>0) {
            setHasMore(true)
        }else {
            setatEnd(true)
            setHasMore(false)
        }

    }

    const reload = () => {
        getKonwledgeData(config.type, dispatch,page,getback)
    };

    return (<div className="detailItem">
        <div className="cont">
            {
                data ? data.status === "success" ? data.data.length > 0 ?
                    <div style={{height:'100%'}} >
                        {
                            data.data.map((_e, _i) => {
                                return  <div key={`${_e.id}knowledge_div`} className="kw-div">
                                    <div className={`kw-icon kw-icon-${_e.cell[14]}`}></div>
                                    <div className="kw-content c-omit" onClick={()=>{if(_e.cell[9] !== undefined && _e.cell[9] === '1'){previewFile(_e)}}}>
                                    <div className="kw-content-title c-omit">{_e.cell[3]}</div>
                                    <div className="kw-content-note c-omit">
                                        <div className="kw-content-time c-omit">{ParseTime(_e.cell[7])}</div>
                                        <div className="kw-content-emp c-omit">{_e.cell[6]}<FormattedMessage id="train.upload" /></div>
                                        <div className="kw-content-emp c-omit" onClick={(e) => { e.stopPropagation();   collectResourceList(_e.id);}}>
                                            {_e.cell[11] === "1" ?
                                                <span className="collect-start" >★</span> :
                                                <span className="dis-collect-start">☆</span>
                                            } </div>
                                    </div>
                                    </div>
                                    <div className="kw-oper">

                                    <Popover mask key={`${_e.isReadonly}_popo`}
                                        overlayClassName="fortest"
                                        overlayStyle={{ color: 'currentColor' }}
                                        visible={popovervisiable[_e.id] !== 'undefined' && popovervisiable[_e.id] === true ? true : false }
                                        overlay={[   
                                            (_e.cell[9] !== undefined && _e.cell[9] === '1' ? <Item key="ViewNote" value="viewNote">{intl.formatMessage({ id: 'btn.review' })}</Item> : ""),
                                            (_e.cell[10] !== undefined && _e.cell[10] === '1' ? <Item key="DownNote" value="downloadNote">{intl.formatMessage({ id: 'train.download' })}</Item> : ""),
                                            (<Item key="CollectNote" value="collectNote" >{_e.cell[11] === "1" ? intl.formatMessage({ id: 'btn.cancleCollect' }): intl.formatMessage({ id: 'btn.collect' })}</Item>),
                                        ]}
                                        align={{
                                            overflow: { adjustY: 0, adjustX: 0 },
                                            offset: [-10, 10],
                                        }}
                                        onVisibleChange={(v)=>{handlePopoverChange(v,_e.id)}}
                                        onSelect={(target)=>{handlePopoverSelect(target,_e)}}
                                        placement="topRight"
                                        >
                                        <div style={{
                                            height: '100%',
                                            padding: '0 15px',
                                            marginRight: '-15px',
                                            display: 'flex',
                                            alignItems: 'center',
                                        }}
                                        >
                                        </div>
                                    </Popover>

                                    </div>

                                </div>

                            })
                        }
                        <InfiniteScroll loadMore={getMore} hasMore={hasMore} threshold={10}>
                            {
                                !atEnd?<span>{intl.formatMessage({ id: 'tip.loading' })}</span>:<span>{intl.formatMessage({ id: 'tip.nomoreData' })}</span>
                            }
                        </InfiniteScroll>
                    </div>
                    : <StatusBox status={"null"} size={"sm"} /> : <StatusBox status={data.status} size={"sm"} onReload={()=>{reload(params)}} />:""
            }
           
        </div>
    </div>);
}
export default BaseDetail;