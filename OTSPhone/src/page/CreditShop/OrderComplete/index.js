/*
 * @Date: 2024-05-23 15:55:41
 * @LastEditTime: 2024-06-04 13:42:25
 * @FilePath: \OTSPhone\src\page\CreditShop\OrderComplete\index.js
 * @Description: 
 */
import {   Modal,  NavBar } from "antd-mobile"
import { InfiniteScroll ,Grid,Popup,CascaderView} from "antd-mobile-v5";
import { useEffect,useCallback } from "react"
 import {Account} from 'sm-js-native'
 import "./index.less"
import { useState } from "react"
import { useContext } from "react"
import { Button,Image } from "antd-mobile-v5";
import result_success from '../../../images/credit/result_success.svg'

import { FormattedMessage } from 'react-intl';




const OrderComplete = (props) => {
    //菜单返回
    const onLeftMenuBack = () => {
        window.history.back(-1);
        return;
    }

    const gotoOrder = (id)=>{
        props.history.push(`/shop/myOrders`)
    }

    const gotoShop = (id)=>{
        props.history.push(`/shop`)

    }

    return (
        <div className="OrderComplete" >

        <div className="OrderCompletePage" >
            <div className="top">
                <div className="back-icon" onClick={onLeftMenuBack}></div>
                    {/* <Icon type="left" color="#fff" /> */}
                <span className="backIcon"><FormattedMessage id="shop.completeOrder" /></span>
            </div>
            <div className="result-cont">
                <Image src={result_success} className="result-img"/>
                <div className="result-info"><FormattedMessage id="shop.PurchaseSuc" /></div>
                <div className="result-desc"><FormattedMessage id="shop.plzContiOrOrder" /></div>
                <div className="result-btn">
                    <Button color='primary' size='small' onClick={gotoOrder}><FormattedMessage id="shop.goOrder" /></Button>
                    <Button size='small' onClick={gotoShop}><FormattedMessage id="shop.ContiShopping" /></Button>
                    </div>
            </div>
        </div>
        </div>
    
    );
}
export default OrderComplete;