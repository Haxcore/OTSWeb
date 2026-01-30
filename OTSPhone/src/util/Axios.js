/*
 * @Date: 2022-10-08 16:48:24
 * @LastEditTime: 2024-06-14 10:34:07
 * @FilePath: \OTSPhone\src\util\Axios.js
 * @Description: 
 */

import Axios from 'axios';
import cookie from 'react-cookies';
import LoadingEx from "./../components/Loading"
import {QUERY_TIMEOUT} from "./config.js"
import Qs from "qs";
import { ToastFunc } from './index.js';
import { getCurrentToken } from './request';
import { FormattedMessage,useIntl  } from 'react-intl';
 
///实现一个有加载动画的axios
const axiosLoading = Axios.create({
    baseURL: "/mainFrame",
    widthCredentials: true,
    timeout: QUERY_TIMEOUT ,
    dataType: "JSON",
    headers: {
        'Content-Type': "application/x-www-form-urlencoded; charset=UTF-8",
        'X-Requested-With': 'XMLHttpRequest',
    }
})
// 当前正在请求的数量
let requestCount = 0;

// 显示loading
export function showLoading () {
    
    if (requestCount === 0) {
        LoadingEx.show();
    }
    requestCount++;
}


// 隐藏loading
export function hideLoading () {
    
    requestCount--;
    
    if (requestCount === 0) {
        LoadingEx.remove();
    }
}

axiosLoading.interceptors.request.use(
    config => {
        
        // requestCount为0，才创建loading, 避免重复创建
        if (config.headers && config.headers.isLoading !== false) {
            showLoading();
        }
 

        if (config.method === "post") {
            config.data.token= getCurrentToken();
            config.data = Qs.stringify(config.data);
        }
        return config;
    },
    error => {
        // 判断当前请求是否设置了不显示Loading
        if (error.config && error.config.headers.isLoading !== false) {
            hideLoading();
        }
        return Promise.reject(error);
    }
)

axiosLoading.interceptors.response.use(
    response => { 
        
        // 判断当前请求是否设置了不显示Loading
        if (response.config && response.config.headers.isLoading  !== false) {
            hideLoading();
        }
        return response;
    },
    error => {
        const intl = useIntl();
        if (error.config && error.config.headers.isLoading  !== false) {
            hideLoading();
        }

        if(error === undefined || error.code === "ECONNABORTED"){
            ToastFunc({content: intl.formatMessage({ id: 'tip.serverTimeout' })});

            return {data:{code:"timeout"}};
        }

        return Promise.reject(error);
    }
)

export default axiosLoading;