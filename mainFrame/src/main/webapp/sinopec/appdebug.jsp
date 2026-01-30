<%@ page language="java" contentType="text/html; charset=UTF-8"
  pageEncoding="UTF-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<html xmlns="http://www.w3.org/1999/xhtml" lang="zh-CN">
<head>
<title>SUPCON Web</title>
<meta http-equiv="content-type" content="text/html; charset=utf-8" />
<meta name="keywords" content="<spring:message code='z_1036'/>" />
<meta name="description" content="<spring:message code='z_1037'/>" />
</head>
</style>
<body>
	<xmp>
		<%=session.getAttribute("userInfoXML") %>
	</xmp>
</body>
</html>
