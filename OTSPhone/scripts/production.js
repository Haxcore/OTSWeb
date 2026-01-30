'use strict';

// Do this as the first thing so that any code reading it knows the right env.
process.env.BABEL_ENV = 'production';
process.env.NODE_ENV = 'production';

// Makes the script crash on unhandled rejections instead of silently
// ignoring them. In the future, promise rejections that are not handled will
// terminate the Node.js process with a non-zero exit code.
process.on('unhandledRejection', err => {
  throw err;
});

// Ensure environment variables are read.
require('../config/env');

const fs = require('fs-extra');
const paths = require('../config/paths');
const checkRequiredFiles = require('react-dev-utils/checkRequiredFiles');

const FileSizeReporter = require('react-dev-utils/FileSizeReporter');


const measureFileSizesBeforeBuild =
  FileSizeReporter.measureFileSizesBeforeBuild;


const isInteractive = process.stdout.isTTY;

// Warn and crash if required files are missing
if (!checkRequiredFiles([paths.appHtml, paths.appIndexJs])) {
  process.exit(1);
}

// We require that you explicitly set browsers and do not fall back to
// browserslist defaults.
const { checkBrowsers } = require('react-dev-utils/browsersHelper');
checkBrowsers(paths.appPath, isInteractive)
  .then(() => {
    // First, read the current file sizes in build directory.
    // This lets us display how much they changed later.
    return measureFileSizesBeforeBuild(paths.appBuild);
  })
  .then(previousFileSizes => {

    copyToProduction();
  })


function copyToProduction() {
  const fileUrl="H:/OTSCODE/src/OTSWeb/pomProject/trainWeb/src/main/webapp/trainApp";
  emptyDir(fileUrl);
  fs.copySync(paths.appBuild, fileUrl);
}

const emptyDir = function(fileUrl){ 
  const files = fs.readdirSync(fileUrl);//读取该文件夹
    files.forEach(function(file){
      let stats = fs.statSync(fileUrl+'/'+file);
      if(stats.isDirectory()){
        emptyDir(fileUrl+'/'+file);
      }else{
      fs.unlinkSync(fileUrl+'/'+file); 
      console.log("删除文件"+fileUrl+'/'+file+"成功");
      }        
  }); 
} 