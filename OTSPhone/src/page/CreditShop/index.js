import {   Modal,  NavBar } from "antd-mobile"
import { InfiniteScroll ,Grid,Popup,CascaderView} from "antd-mobile-v5";
import { useEffect,useCallback } from "react"
 import {Account} from 'sm-js-native'
import { queryCreditGoods,queryTypeTree,updateUserInfoByToken,
    queryCreditRankData
} from "../../util/request"
 import "./index.less"
import { useState } from "react"
import PageWrap from "../../components/PageWrap"
import { useContext } from "react"
import { context } from "../../reducer" 
import { QuestionCircleOutline} from 'antd-mobile-icons'
import { Button } from "antd-mobile-v5";
import { FormattedMessage } from 'react-intl';


  

const ProductCard = (props)=>{
    const { itemInfo,list,gotoDetail } = props
    

    const getUrl = () =>{
        let temp = []
        temp = itemInfo?.pictures?.filter(el=>{return el.zoom})
        return temp[0]?.url
    }

    

    return<div className="nomal-card" key={itemInfo.id}  onClick={()=>{gotoDetail(itemInfo.id)}}>
            {/* <Image className="card_image" src={itemInfo?.pictures.length ? getUrl(index): defalutImg} width={'100%'} preview/> */}
            <div className={'pro-img'} style={{background:`url(${itemInfo?.pictures.length ? getUrl():''}) no-repeat`,backgroundSize:'cover'}}></div>
            <div className={'pro-info'}>
                <div className={'pro-title ellipsis'}>{itemInfo.name}</div>
                {/* <div className={'pro-sold ellipsis'}>{itemInfo.specification}</div> */}
                <div className={'pro-price'}><span>{itemInfo.creditPointNum}</span> <FormattedMessage id="shop.coupon" /></div>
            </div>
    </div>
}

const CategoryCont = (props) => {
    const [value, setValue] = useState([])
    
    const confirmSearch = () => {
        props.onConfirm(value[value.length-1])
    }

    const clearValue = () => {
        setValue(['createTime'])
    }

    return (
        <div className="CategoryCont">
            <CascaderView
            options={props.options}
            value={value}
            onChange={(val, extend) => {
                setValue(val)
                console.log('onChange', val, extend.items)
            }}
            />
            <div className="CategoryCont-btn">
                <Button
                onClick={clearValue}
                block 
            >
                <FormattedMessage id="btn.clear" />
            </Button>
            <Button color='primary' onClick={confirmSearch} block ><FormattedMessage id="btn.ok" /></Button>

            </div>
      </div>
    )
}

const CreditShop = (props) => {

    const [list, setList] = useState([]);
    const [data, setData] = useState([]);
    const [status, setStatus] = useState("loading");
    const [filterName, setFilterName] = useState("");
    const [pageIndex, setPageIndex] = useState(1)
    const [pageSize, setPageSize] = useState(10000)
    const [sord, setSord] = useState('createTime')
    const [sordType, setSordType] = useState('desc')
    const [typeid, setTypeid] = useState('')
    
    const [hasMore, setHasMore] = useState(true)
    const [columnNum, setColumnNum] = useState(2)
    const [orientation, setOrientation] = useState("");//L表示横屏，P表示竖屏
    const [popupVisible, setPopupVisible] = useState(false)
    const [options, setOption] = useState([])
    
    
    useEffect(() => {
        let clientWidth = document.documentElement.offsetWidth;
        let clientHeight = document.documentElement.offsetHeight;
        // 处理横竖屏幕切换宽度取值
        const screenWidth = orientation === 'P'?clientWidth >= clientHeight?clientHeight:clientWidth:clientWidth >= clientHeight?clientWidth:clientHeight;
        let num = 4;
        if (screenWidth <= 768) {
            num = 3;
        }
        if (screenWidth <= 480) {
            num = 2;
        }
        setColumnNum(num)
    },[orientation])

    const listenEvent = (e) => {
        let clientWidth = document.documentElement.offsetWidth;
        let clientHeight = document.documentElement.offsetHeight;
        let orientation = clientWidth >= clientHeight ? "P" : "L";
        setOrientation(orientation);
    }

    useEffect(() => {
        let clientWidth = document.documentElement.offsetWidth;
        let clientHeight = document.documentElement.offsetHeight;
        let orientation = clientWidth >= clientHeight ? "L" : "P";
        setOrientation(orientation);
        //添加屏幕的旋转事件
        window.removeEventListener("orientationchange", listenEvent)
        window.addEventListener('orientationchange', listenEvent);
        return () => {
          window.removeEventListener("orientationchange", listenEvent)
        }
      }, [])
  

    const onRefresh = () => {
        setStatus("loading");
        return updateUserInfoByToken().then((responen) => {
            if (responen.status === 200 && responen.data) {
                setData(responen.data);
                localStorage.setItem("user_token", JSON.stringify(responen.data));
                setStatus("success");

            } else {
                setStatus("error");
            }
            return responen;
        }).catch(() => {
            setStatus("error")
        })
    }

    const dispatch = useContext(context)[1];

    useEffect(()=>{
        getGoodsData()
    },[filterName])



    const getGoodsData = (type,page, size,id,sordT)=>{
        let payload = {
            rows: size || pageSize,
            page: page || pageIndex,
            typeid:id== 'createTime'?'':id?id:typeid,
            name:filterName||'',
            sidx:type || sord,
            sord: sordT || sordType
        }
        queryCreditGoods(payload).then((res)=>{
            if(res.status == 200){
                // setTotal(res.data.total)
                let tempList = []
                setStatus("success");
                if(res.data?.data?.length <= 0 ) {
                    setHasMore(false)
                    setList([])
                    return
                }else {
                    setHasMore(true)
                }
                res.data.data?.map(el=>{
                    let obj = {...el}
                    if(el.img){
                        let imgs = el.img ? JSON.parse(el.img) :[]
                        let pictures = []
                        imgs?.map((p,i)=>{
                            pictures.push({
                                url:window.location.origin + '/mainFrame/CommonResource/downTrainHeadFile?imgUrl=' +p,
                                zoom : i==0 ? true :false
                            })
                            
                        })
                        obj['pictures'] = pictures
                    }else{
                        obj['pictures'] = []
                    }
                    tempList.push(obj)
                })
                setList(tempList)
                // 以下为滚动加载时
                // setPageIndex(val => val+1)
                // setList(val => [...val, ...tempList])
            }
        }).catch(err=>{
            console.error(err);
        })
    }

    // 修改排序
    const changeSord = (type) => {
        let newType = sordType=='desc'?'asc':'desc'
        if(type === sord) {
            setSordType(newType)
        }else {
            setSordType('asc')
        }
        setSord(type)
        getGoodsData(type,null,null,null,newType)
    }

    const onLeftMenuBack = () => {
        props.history.push("/learn")
    }

    // 搜索
    const changeFilterName = (e) => {
        setFilterName(e.target.value)
    }

    const onConfirmPop = (value) => {
        getGoodsData(null,null,null,value)
        setTypeid(value)
        setPopupVisible(false)
    }

    const showPop = () => {
        setPopupVisible(true)
        getCategory()
    }

    const closePop = () => {
        setPopupVisible(false)
    }

    const getCategory = () => {
        let obj = {
            rootid:'creditGoodsTree'
        }
        queryTypeTree(obj).then(res => {
            if (res.status === 200 && res.data) {
                let data = formatTree(res.data);
                setOption([data])
                console.log('data',res,data)
            } else {
                setStatus("error");
            }
            
        })
    }

    const formatTree = (data) => {
        let options = []
        let obj = {
            label:data.data.title,
            value:data.attr.id,
            children:[]
        }
        if(data.children?.length) {
            data.children.map(item => {
                let itemObj = {}
                itemObj = formatTree(item)
                obj.children.push(itemObj)
            })
        }
        if(!obj.children?.length) {
            delete obj.children
        }
        return obj
    }

    const gotoDetail = (id)=>{
        props.history.push(`/shop/ProductsDetail/${id}`)
    }

    return (
         <PageWrap className="CreditShop" headerRender={()=>{}} status={status} pullRefresh={true} onRefresh={()=>{return onRefresh()}}>
        <div className="CreditShopPage" >
            
            <div className="top">
                <div className="backIcon" onClick={() => { onLeftMenuBack() }}>
                    <div className="backToLearn-icon"></div>
                    {/* <Icon type="left" color="#fff" /> */}
                    <span><FormattedMessage id="shop.name" /></span>
                </div>
            </div>
            <div className="search-line">
                <div onClick={showPop} className="Category-icon"></div>
                <div className={`createTime ${sord==='createTime'?'active':''}`} onClick={()=>changeSord('createTime')}>
                <FormattedMessage id="shop.comprehensive" /></div>
                <div className={`creditPointNum ${sord==='creditPointNum'?'active':''}`} onClick={()=>changeSord('creditPointNum')}>
                <FormattedMessage id="shop.price" /><div className={`sord_${sord==='creditPointNum'?sordType?''+sordType:'asc':'default'}`}></div>
                </div>
                <div className={`orderNum ${sord==='orderNum'?'active':''}`} onClick={()=>changeSord('orderNum')}>
                <FormattedMessage id="shop.sales" />
                    <div className={`sord_${sord==='orderNum'?sordType?''+sordType:'asc':'default'}`}></div>
                </div>
                <div><input onBlur={getGoodsData} onChange={changeFilterName}/></div>
            </div>
            <div className="products-cont">
            <Grid columns={columnNum} gap={16}>
                {
                    list.length ? list?.map((el,index)=>{
                        return <Grid.Item>
                        <ProductCard 
                                gotoDetail={gotoDetail}
                                itemInfo={el}
                                list={list}
                                />
                        </Grid.Item>
                    }) :''
                }
            </Grid>

            <Popup
                visible={popupVisible}
                onMaskClick={() => {
                    setPopupVisible(false)
                }}
                bodyStyle={{ width: '60vw' }}
                position='left'
            >
                    <CategoryCont options={options}
                    closePop={closePop}
                    onConfirm={onConfirmPop}
                    />
            </Popup>

            

            {/* <InfiniteScroll loadMore={getGoodsData} hasMore={hasMore} /> */}

            </div>
        </div>
  </PageWrap>

    
    );
}
export default CreditShop;