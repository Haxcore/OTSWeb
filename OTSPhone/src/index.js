/*
 * @Date: 2022-10-08 16:48:21
 * @LastEditTime: 2024-07-18 17:58:47
 * @FilePath: \OTSPhone\src\index.js
 * @Description: 
 */
import React from 'react';
import ReactDOM from 'react-dom';
import Root from './Root';
import reportWebVitals from './reportWebVitals';
import 'amfe-flexible';
import localeZh from './locales/appLocaleZH.js';
import localeEn from './locales/appLocaleEN.js';
import { IntlProvider } from 'react-intl';
import { ConfigProvider} from "antd-mobile-v5";

import enUS from 'antd-mobile-v5/es/locales/en-US';
import zhCN from 'antd-mobile-v5/es/locales/zh-CN';


const currentLang = localStorage.getItem('languageType')
let locale = localeZh;
if ('CN' === currentLang) {
  locale = localeZh;
} else if ('EN' === currentLang) {
  locale = localeEn;
}
ReactDOM.render(
  <ConfigProvider locale={currentLang === 'EN' ? enUS : zhCN}>
  <IntlProvider locale={locale.locale} messages={locale.messages}>
    <Root />
  </IntlProvider>
  </ConfigProvider>
,
  document.getElementById('root')
);
reportWebVitals();

