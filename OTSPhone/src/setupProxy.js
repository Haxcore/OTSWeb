/*
 * @Date: 2023-11-13 13:54:31
 * @LastEditTime: 2024-07-22 09:48:30
 * @FilePath: \OTSPhone\src\setupProxy.js
 * @Description: 
 */
const { createProxyMiddleware } = require("http-proxy-middleware");
const https = require('http');
module.exports = function(app){
    app.use(
        createProxyMiddleware("/mainFrame", {
            // target:"http://localhost:80",
            // target:"http://10.10.77.121:80",
            target:"http://10.30.70.172:81",
            // target:"http://10.30.70.123:81",
            // target:"http://10.30.71.180:81",
            changeOrigin: true,
            secure: false, // 忽略证书验证
            agent: new https.Agent({
              rejectUnauthorized: false,
            })
        })
    )
}