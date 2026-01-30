import { Button, Icon,  Modal,  NavBar } from "antd-mobile"
import { useEffect,useRef } from "react"
 import {Account} from 'sm-js-native'
import { appLogOut,getCurrentToken,updateUserInfoByToken,queryCreditOrder,
    queryCreditRankData,deleteCreditOrder
} from "../../util/request"
import { FormatTableDta } from "../../util"
import "./index.less"
import { useState } from "react"
import PageWrap from "../../components/PageWrap"
import { useContext } from "react"
import { context } from "../../reducer" 
import { Empty,Tabs,Input,SwipeAction,Dialog,Image,Tag } from "antd-mobile-v5";
import { SearchOutline} from 'antd-mobile-icons'
import { FormattedMessage,useIntl  } from 'react-intl';



const OrderItem = (props) => {
    const intl = useIntl();

    const { dataInfo,getOrder } = props
    const [imgs,setImgs] = useState([])
    const ref = useRef(null)
    console.log('dataInfo',dataInfo)


    const getUrl =(list)=>{
        let path = list ? JSON.parse(list) :[]
        let url =  window.location.origin +'/mainFrame/CommonResource/downTrainHeadFile?imgUrl='+ path[0]
        return list ? url : ''
    }

    const deleteOrder = () => {
        let obj = {
            ids:JSON.stringify([dataInfo.orderid])
        }
        deleteCreditOrder(obj).then(res => {
            if(res.status ==200 && res.data.result !=='Failed'){
                getOrder()
            }
        })
        ref.current?.close()
    }
    return(
        <div className="normal-card">
            <SwipeAction
                ref={ref}
                closeOnAction={false}
                closeOnTouchOutside={false}
                rightActions={[
                {
                    key: 'delete',
                    text: intl.formatMessage({ id: 'btn.delete' }),
                    color: 'danger',
                    onClick: async () => {
                    await Dialog.confirm({
                        content: intl.formatMessage({ id: 'tip.deleteconfirm' }),
                    })
                    deleteOrder()
                    
                    },
                },
                ]}
            >
                <div className="card-cont">
                    <div className="card-top">
                        <div className="goodsId ellipsis"><FormattedMessage id="shop.goodsCode" />：{dataInfo.goodsCode}</div>
                        <div className="orderId ellipsis"><FormattedMessage id="shop.orderCode" />：{dataInfo.orderid}</div>
                    </div>
                    <div className="info-cont">
                        <div className="order-img" >
                            <Image src={getUrl(dataInfo.imgs)}/>
                        </div>
                        <div className="order-info">
                            <div className="order-name">{dataInfo.goodsName}</div>
                            <div className="order-detail">
                                <div className="goods-styles"></div>
                                <div className="goods-price">
                                    <span style={{marginRight:'0.5rem'}}>x{dataInfo.number}</span>
                                    <span>{dataInfo.totalPrice}<FormattedMessage id="shop.couponPrice" /></span>
                                </div>
                            </div>
                            <div className="order-remark ellipsis"><FormattedMessage id="label.remark" />：{dataInfo.remark}</div>
                            <div className="order-time">
                                <div><FormattedMessage id="label.createTime" />{dataInfo.createTime}</div>
                                <div>
                                <Tag
                                    color='primary'
                                    fill='outline'
                                    style={{ '--border-radius': '0.2rem',
                                    '--background-color': '#c5e5fc',
                                    '--text-color': '#3FA9F5',
                                }}
                                >
                                    {dataInfo.state}
                                </Tag>
                                    </div>
                            </div>
                        </div>
                    </div>

                </div>

            </SwipeAction>
            
            
        </div>
    )
}

const MyOrders = (props) => {
    const intl = useIntl();

    const [data, setData] = useState([]);
    const [list, setList] = useState([]);
    const [status, setStatus] = useState("loading");
    const [currentTab, setCurrentTab] = useState("0");

    

    const onRefresh = () => {
        
        setStatus("loading");
        return updateUserInfoByToken().then((responen) => {
            if (responen.status === 200 && responen.data) {
                setData(responen.data);
                localStorage.setItem("user_token", JSON.stringify(responen.data));
                getOrder()
                setStatus("success");

            } else {
                setStatus("error");
            }
            return responen;
        }).catch(() => {
            setStatus("error")
        })
    }

    useEffect(()=>{
        getOrder()
    },[currentTab])

    const getOrder = () => {
        let colum = ["id","orderid","goodsCode","goodsName","createTime","employee","number","unitPrice","totalPrice","state","remark","imgs"]
        let obj = {
            querycolumn: JSON.stringify(colum),
            idcolumn: 'id',
            sidx: 'createTime',
            sord: 'desc',
            requestType: 'myOrder',
            orderState: currentTab,
            page: 1,
            rows: 10000,
        }
        queryCreditOrder(obj).then(res => {
            if(res.status ==200 && res.data.result !=='Failed'){
                let list = FormatTableDta(colum,res.data.rows)
                console.log('list',list)
                setList(list)
                setStatus("success");
            }else{
                // message.error('获取数据失败')
            }
        })
    }


    useEffect(()=>{
        window.history.pushState(null,null,document.URL);
    })

    useEffect(() => {
        let currentToken = getCurrentToken();
        let token = localStorage.getItem("user_token");
        let storeToken= token ? JSON.parse(token).token : "";
        let currentDiv = document.querySelector('.MyOrdersPage'); // 选择当前div元素
        let parentDiv = currentDiv.parentNode; // 获取当前div元素的父级元素
        parentDiv.style.height = '100%';  // 设置中间的div高度为100%
        if (!token || storeToken !== currentToken ) {//token对应的用户缓存信息不存在 或者 当前token不一致都要更新缓存信息
            onRefresh()
        } else {
            getOrder()
            setData(JSON.parse(token));
            setStatus("success");
        }
    }, [])


    const onLeftMenuBack = () => {
        props.history.push("/learn")
    }

    const changeTab = (value) => {
        console.log('changeTab',value)
        setCurrentTab(value)
    }

    

    return (
        <PageWrap className="MyOrders" headerRender={()=>{}} status={status} pullRefresh={true} onRefresh={()=>{return onRefresh()}}>
        <div className="MyOrdersPage" >
            
        <div className="top">
            <div className="backIcon" onClick={() => { onLeftMenuBack() }}>
                <div className="back-icon"></div>
                {/* <Icon type="left" color="#fff" /> */}
                <span><FormattedMessage id="shop.myorder" /></span>
            </div>
            
            
        </div>
        <div className="orders-top">
            <Tabs style={{
            '--title-font-size': '0.3rem',
            }}
            onChange={changeTab}
            activeKey={currentTab}
          >
            <Tabs.Tab title={intl.formatMessage({ id: 'course.all' })} key='-1' />
            <Tabs.Tab title={intl.formatMessage({ id: 'shop.unexchange' })} key='0' />
            <Tabs.Tab title={intl.formatMessage({ id: 'label.finished' })} key='1' />
            </Tabs>
            {/* <div className="orders-search">
                <Input />
                <SearchOutline  className="orders-searchIcon"/>
            </div> */}
        </div>
        <div className="orders-cont">
          
            {
                list?.length?list.map(item => {
                    return(
                        <OrderItem 
                        dataInfo={item}
                        getOrder={getOrder}
                        />
                    )
                }):<Empty description={intl.formatMessage({ id: 'label.finished' })}/>
            }
          
          
          

        </div>
    </div>
  </PageWrap>

    
    );
}
export default MyOrders;