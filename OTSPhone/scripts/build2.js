const fs = require('fs');
const path = require('path');
const  inquirer = require('inquirer');
const exec = require('child_process').exec;
let envProcess = {};
// 信息显示
function info(label, msg){
    console.log(`\x1B[46m ${label} :\x1B[0m ${msg}`);
}
// 读文件 获取当前的版本号
fs.readFile(path.join(__dirname, '../.env.production'), 'utf8', function(err, data) {
    let arr = data.split(/[\s\n]/);
    arr.forEach((e)=>{
        if(e && e.indexOf("=") > -1) {
            let brr = e.split("=");
            envProcess[brr[0]] = brr[1]
        }
    })
    // 命令行交互配置
    const promtList = [{
        type: 'input',
        name: 'version',
        message: "确认打包的版本号：",
        default: envProcess.PROJECT_VERSION,
        validate: function(val) {
            if(!val) {
                return "请输入版本号"
            }
            return true;
        }
    }]
    // 执行命令行
    inquirer.prompt(promtList).then(answer => {
        let str = '';
        if(answer && answer.version) {
            envProcess.PROJECT_VERSION = answer.version;
        }
        for(let key in envProcess) {
            str = `${str}${key}=${envProcess[key]}\n`
        }
        // 把版本号写入对应的文件
        fs.writeFile(path.join(__dirname, '../.env.production'), str, 'utf8', (err) => {
            console.log("success ------------------- 版本号更改完成")
            console.log("start ----------------------- 开始执行打包命令")
            // 执行打包命令
            const runBuild = exec("yarn build")
            // 输出打包结果
            runBuild.stdout.on('data', function(data) {
                info("runBuild", data)
            })
            runBuild.on('exit', function(data) {
                
            })
        })    
    })
})
