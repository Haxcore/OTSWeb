package com.supcon.commonResource.Entity.enumClass;

public enum FileDirectory_Enum {

	employeesHeadportraitPath("Headportrait"),/*人员头像上传路径*/
	ImportEmployeesFilePath("ImportEmployeesFile"),/*上传文件路径*/
	exportEmployeesFilePath("ExportEmployeesFile"),/*导出文件路径*/
	uploadCefFilePath("UploadCertificates"),/*证书上传路径文件路径*/
	uploadCefFilePathTemp("TempCefFiles"),/*证书上传临时路径文件路径*/
	uploadTrainHeadPathTEMP("TempTrainHead"),/*课程、班级、问卷、考试图像文件临时路径文件路径*/
	uploadTrainHeadPath("TrainHead"),/*课程、班级、问卷、考试图像文件路径文件路径*/
	uploadQuestionBaseHeadPath("QuestionBaseHead"),/*题库封面图像文件路径文件路径*/
	employeesSignatruePath("EmployeeSignatrueFile"),/*人员签章图片上传路径*/
	examinationSnapPath("examinationSnapPath"),/*考试抓拍图片上传路径*/
	systemShowPicPath("systemShowPicPath"),/*轮播图像上传路径*/
	panoramicPicPath("panoramicPicPath"),/*全景图片上传路径*/
	panoramicNodePath("panoramicNodePath"),/*实训学习图片上传路径*/
	panoramicVideoPath("panoramicVideoPath"),/*全景视频上传路径*/
	creditGoodsFilePath("creditGoodsFilePath");    /*积分商品图片路径*/
	
    private String directory;

    FileDirectory_Enum(String directory) {
        this.directory = (directory);
    }
	
    public String toString()
    {
    	return directory.toString();
    }
	
}
