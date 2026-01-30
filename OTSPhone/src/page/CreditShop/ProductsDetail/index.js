/*
 * @Date: 2024-05-17 15:55:18
 * @LastEditTime: 2024-06-11 13:37:27
 * @FilePath: \OTSPhone\src\page\CreditShop\ProductsDetail\index.js
 * @Description: 
 */
import { Button, Icon,  Modal,  NavBar } from "antd-mobile"
import { useEffect,useCallback } from "react"
 import {Account} from 'sm-js-native'
import { checkPayPWD,exchangeGoods,updateUserInfoByToken,queryCreditGoodsBasicInfo} from "../../../util/request"
 import "./index.less"
import { useState } from "react"
import { useContext } from "react"
import { CloseOutline } from 'antd-mobile-icons'
import { Toast,Swiper,Selector,Stepper,TextArea,Popup,Divider,Input,NumberKeyboard } from "antd-mobile-v5";
import { IsNull } from "../../../util/request";
import { FormattedMessage,useIntl  } from 'react-intl';



const ExchangePop = (props) => {
    const {visible,onClose,data,specificationValue,countValue,remarkValue,stylesValue,gotoResult,id} = props

    const [keyVisible, setKeyVisible] = useState(false);
    const [inputValue, setInputValue] = useState('');
    const intl = useIntl();

    const onCloseKey = () => {
        setKeyVisible(false)
    }

    const onInput = (e) => {
        console.log('onInput',e)
        setInputValue(e)
    }

    const onConfirm = () => {
        let checkObj = {
            pwd:inputValue
        }
        checkPayPWD(checkObj).then(res => {
            let payload = {
                number: countValue,
                receiveMethod: '1',
                remark: remarkValue,
                price: countValue*data.creditPointNum,
                goodsSpecific: specificationValue[0] || '',
                goodsStyle: stylesValue[0] || '',
                name: data.name,
                id:id
            }
            console.log('exchangeGoods',payload)
            if(res.status ==200 && res.data.result === 'success'){
                exchangeGoods(payload).then(response => {
                    if(response.status ==200 && response.data.result === 'success'){
                        Toast.show({
                            content: intl.formatMessage({ id: 'shop.paySuccess' }),
                          })
                          gotoResult()
                        // setFinished(true);
                    }else if(response.data.result === 'Failed' && !IsNull(response.data.param) ){
                        Toast.show({
                            content: response.data.param,
                          })
                    }else{
                        Toast.show({
                            content: intl.formatMessage({ id: 'shop.payFail' }),
                          })
                    }
                })
            }
        })
    }

    

    return(
        <Popup
            className="ExchangePop"
            id="ExchangePop"
              visible={visible}
              onMaskClick={onClose}
              onClose={onClose}
              bodyStyle={{ height: '40vh' }}
            >
                <div className="ExchangePop-top"><CloseOutline style={{ position:'absolute',left:'0.5rem' }} onClick={onClose}/><span><FormattedMessage id="shop.plzEnterPwd" /></span></div>
                <div className="ExchangePop-cont">
                  <div className="name ellipsis">{data.name}</div>
                  <div className="info">
                    <div className="info-left">
                        <div className="specification">
                        <FormattedMessage id="shop.specification" />：{specificationValue}
                        </div>
                        <div className="count">
                        <FormattedMessage id="shop.number" />：{countValue}
                        </div>
                    </div>
                    <div className="info-right">
                        <div className="price"><span>{data.creditPointNum}</span> <FormattedMessage id="shop.coupon" /></div>
                    </div>
                  </div>
                  
                    <div className="remark ellipsis">
                    <FormattedMessage id="label.remark" />：{remarkValue}
                    </div>
                    
                    <Divider />
                    <div className="remark ellipsis" >
                        <Input value={inputValue} onChange={onInput} />
                    </div>
                    <div className="btn" onClick={onConfirm}>
                    <FormattedMessage id="btn.exchange" />
                    </div>
              </div>
            </Popup>
    )
}

const ProductsDetail = (props) => {
    const [data, setData] = useState([]);
    const [list, setList] = useState([]);
    
    const [status, setStatus] = useState("loading");
    const [remarkValue, setRemarkValue] = useState("");
    const [countValue, setCountValue] = useState('1');
    const [specificationValue, setSpecificationValue] = useState([]);
    const [stylesValue, setStylesValue] = useState([]);
    const [popVisible, setPopVisible] = useState(false);
    
    
    // const [countValue, setCountValue] = useState(1);
    
    let id = props.match.params.id;

    useEffect(() =>{
        let obj = {
            id:id
        }
        queryCreditGoodsBasicInfo(obj).then(res => {
            if (res.status === 200 && res.data) {
                console.log('queryCreditGoodsBasicInfo',res)
                let data = res.data
                if(data.img){
                    let imgs = data.img ? JSON.parse(data.img) :[]
                    let pictures = []
                    imgs?.map((p,i)=>{
                        pictures.push({
                            url:window.location.origin + '/mainFrame/CommonResource/downTrainHeadFile?imgUrl=' +p,
                            zoom : i==0 ? true :false
                        })
                        
                    })
                    setList(pictures)
                }else{
                    // setList([{url:defalutImg,zoom:true}])
                }
                let obj = {...data}
                obj.specification = data?.specification ? data?.specification?.split(';').filter(item => item.trim() !== '') : ''
                if(obj.specification) {
                    obj.specification = obj.specification?.map(item => {
                        let newItem = {
                            label:item,
                            value:item,
                        }
                        return newItem
                    })
                }
                obj.design = data?.style ? data?.style?.split(';').filter(item => item.trim() !== '') :''
                if(obj.design) {
                    obj.design = obj.design?.map(item => {
                        let newItem = {
                            label:item,
                            value:item,
                        }
                        return newItem
                    })
                }
                setData(obj)
                setStatus("success");
            }
            console.log('queryCreditGoodsBasicInfo',res)
        })
    },[])

    const getUrl = (index) =>{
        return list[index]?.url
       
    }

    const items = list.map((item, index) => (
        <Swiper.Item key={index}>
          <div
            className={'swiper-content'}
            style={{ background: `url(${getUrl(index)}) no-repeat`,backgroundSize:'100% 100%' }}
            onClick={() => {
            //   Toast.show(`你点击了卡片 ${index + 1}`)
            }}
          >
            
          </div>
        </Swiper.Item>
      ))

    //菜单返回
    const onLeftMenuBack = () => {
        window.history.back(-1);
        return;
    }

    const openConfirm = () => {
        setPopVisible(true)
    }

    const closeConfirm = () => {
        setPopVisible(false)
    }

    const gotoResult = ()=>{
        props.history.push(`/shop/OrderComplete`)
    }

    console.log('data',data)
    return (
        // <PageWrap className="ProductsDetail" headerRender={()=>{}} status={status} pullRefresh={true} onRefresh={()=>{return onRefresh()}}>
        <div className="ProductsDetail" >
            <div className="back-icon" onClick={() => { onLeftMenuBack() }}></div>
            <div className="top" style={{}}>
                <Swiper style={{ '--height': '100%' }} indicatorProps={{className:'indicator'}}>{items}</Swiper>
                {/* <div className="backIcon" onClick={() => { onLeftMenuBack() }}> */}
            </div>
            <div className="products-cont">
               <div className="products-top">
                   <div className="price"><span>{data.creditPointNum}</span>  <FormattedMessage id="shop.coupon" /></div>
                   <div className="No"><FormattedMessage id="shop.goodsCode" />：{data.code}</div>
               </div>
               <div className="name ellipsis">{data.name}</div>
               <div className="styles">
               <FormattedMessage id="shop.selstyle" />：{
                        data?.design?.length? <Selector
                        value={stylesValue}
                        options={data?.design}
                        onChange={(arr, extend) => setStylesValue(arr)}
                      /> : <FormattedMessage id="tip.noData" />
                    }
               </div>
               <div className="specification">
               <FormattedMessage id="shop.selspecification" />：{
                        data?.specification?.length? <Selector
                        value={specificationValue}
                        options={data?.specification}
                        onChange={(arr, extend) => setSpecificationValue(arr)}
                      /> : <FormattedMessage id="tip.noData" />
                    }
               </div>
               <div className="count">
               <FormattedMessage id="shop.number2" />：<Stepper min={1} value={countValue}
                    onChange={val => {
                        setCountValue(val)
                    }}/>
               </div>
               <div className="remark">
               <FormattedMessage id="label.remark" />：<TextArea
                    placeholder=''
                    maxLength={200}
                    value={remarkValue}
                    onChange={val => {
                        setRemarkValue(val)
                    }}
                    />
               </div>
               <div className="btn" onClick={openConfirm}>
               <FormattedMessage id="btn.exchange" />
               </div>
               <ExchangePop 
                    visible={popVisible}
                    onClose={closeConfirm}
                    data={data}
                    specificationValue={specificationValue}
                    countValue={countValue}
                    remarkValue={remarkValue}
                    stylesValue={stylesValue}
                    gotoResult={gotoResult}
                    id={id}
               />
            </div>
            {/* <InfiniteScroll loadMore={getGoodsData} hasMore={hasMore} /> */}

        </div>
//   </PageWrap>

    
    );
}
export default ProductsDetail;