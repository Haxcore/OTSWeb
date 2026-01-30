<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <!DOCTYPE html>
        <html id="record_printWraps">
        <head>
            <title><spring:message code='x_0352'/></title>
            <style>
                table {
                    border: 0;
                    margin: 0;
                    border-collapse: collapse;
                    font-family: Microsoft YaHei;
                }

                table td {
                    padding: 0;
                }

                .recordContent {
                    height: 200px
                }

                .recordTitle {
                    text-align: center;
                    margin: 10px 0 0 20px;
                }

                .recordData {
                    text-align: right;
                    font-size: 9pt;
                }

 
                .recordTr td {
                    border-color: black;
                    border: 1px;
                    border-style: solid;
                    height: 20px;
                    font-size: 9pt;
                    vertical-align: middle;
                    text-align: center;
                    word-wrap: break-word;
                    word-break: break-word;
                }

                .recordTr img {
                    max-width: 60px;
                    max-height: 60px;
                }

                .recordTr .p_show_record_content{
                    width: 262px;
                    margin: 0 auto;
                    text-align: left;
                }

                .recordDiv{
                    display: flex;
                    flex-direction: column;
                }

                .records_opr{
                    text-align: right;
                }

            </style>
        </head>
        <%@ include file="../../../commonResource/jsp/head.jsp" %>
        <script type="text/javascript" language="javascript" src="/mainFrame/commonResource/js/print/print.min.js"></script>
            <body>
                <div id="records" class="recordDiv">


                    <div style="float:right;margin:5px" class="records_opr" id="ignoreDiv">
                        <input class="btn btn-primary"  type="button"  @click="printPDF" value="<spring:message code='auto_2371'/>" />
                        <input class="btn btn-primary"  type="button" @click="closeWindow" value="<spring:message code='auto_2372'/>" />
        
                    </div>
                     
                    <table v-for="(tab,i) in res" class="recordMainTable"   style="margin: 0px auto; width: 600px;">
                        <colgroup>
                            <col style="width: 150px;">
                            <col style="width: 200px;">
                            <col style="width: 100px;">
                            <col style="width: 100px;">
                            <col style="width: 100px;">
                            <col style="width: 100px;">
                            <col style="width: 100px;">
                            <col style="width: 100px;">
                        </colgroup>
                        <tbody>
                            <tr>
                                <th class="recordTitle" colspan="8"></br></th>
                            </tr>
                            <tr>
                                <td class="recordData" colspan="8">
                                    <spring:message code='x_0353'/>:{{tab.year}}<spring:message code='auto_750'/> {{tab.month}}<spring:message code='auto_741'/> {{tab.day}}<spring:message code='auto_740'/>
                                </td>
                            </tr>
                            <tr class="recordTr">
                                <td><spring:message code='x_0354'/></td>
                                <td colspan="7">{{tab.trainName}}</td>
                            </tr>
                            <tr class="recordTr recordContent">
                                <td><spring:message code='auto_2349'/></td>
                                <td colspan="7">{{tab.content}}</td>
                            </tr>
                            <tr class="recordTr">
                                <td><spring:message code='x_0355'/></td>
                                <td colspan="3">{{tab.department}}</td>
                                <td><spring:message code='auto_1659'/></td>
                                <td colspan="3">{{tab.lecturers}}</td>
                            </tr>
                            <tr class="recordTr">
                                <td><spring:message code='x_0356'/></td>
                                <td colspan="3"><spring:message code='auto_809'/>{{tab.start}}<spring:message code='z_0131'/>{{tab.end}}</td>
                                <td><spring:message code='auto_1241'/></td>
                                <td colspan="3">{{tab.lecTime}}<spring:message code='auto_2695'/></td>
                            </tr>
                            <tr class="recordTr">
                                <td><spring:message code='z_0555'/></td>
                                <td><spring:message code='2001_16'/></td>
                                <td><spring:message code='x_0357'/></td>
                                <td><spring:message code='x_0358'/></td>
                                <td><spring:message code='z_0555'/></td>
                                <td><spring:message code='2001_16'/></td>
                                <td><spring:message code='x_0357'/></td>
                                <td><spring:message code='x_0358'/></td>
                            </tr>
                                <tr v-for="(student ,i) in tab.studentTable" class="recordTr">
                                    <td>
                                        {{student.dep1}}
                                    </td>
                                    <td>
                                        {{student.name1}}
                                    </td>
                                    <td>
                                        <img :src="student.img1" />
                                    </td>
                                    <td>
                                        {{student.evaluation1}}
                                    </td>
                                    <td>
                                        {{student.dep2}}
                                    </td>
                                    <td>
                                        {{student.name2}}
                                    </td>
                                    <td>
                                        <img :src="student.img2" />
                                    </td>
                                    <td>
                                        {{student.evaluation2}}
                                    </td>
                                </tr>
                            <tr class="recordTr">
                                <td>
                                    <spring:message code='x_0359'/>
                                </td>
                                <td colspan="7">
                                    <div>
                                        <input type="radio" :checked="tab.evtype==1" name="evaluaClass" disabled/>
                                        <label><spring:message code='z_0266'/></label>
                                        <input type="radio" :checked="tab.evtype==2" name="evaluaClass" disabled/>
                                        <label><spring:message code='z_0267'/></label>
                                        <input type="radio" :checked="tab.evtype==3" name="evaluaClass" disabled/>
                                        <label><spring:message code='x_0318'/></label>
                                    </div>
                                </td>
                            </tr>
                            <tr class="recordTr">
                                <td>
                                    <spring:message code='x_0360'/>
                                </td>
                                <td colspan="7">
                                    <p class="p_show_record_content">
                                        <input type="radio" class="" :checked="tab.tvtype==1" disabled/>
                                        <label><spring:message code='z_0258'/></label>
                                    </p>
                                    <p class="p_show_record_content">
                                        <input type="radio" :checked="tab.tvtype==2" disabled/>
                                        <label><spring:message code='z_0259'/></label>
                                    </p>
                                    <p class="p_show_record_content">
                                        <input type="radio" :checked="tab.tvtype==3" disabled />
                                        <label><spring:message code='z_0260'/></label>
                                    </p>
                                    <p class="p_show_record_content">
                                        <input type="radio" :checked="tab.tvtype==4" disabled/>
                                        <label><spring:message code='z_0261'/></label>
                                    </p>             
                                </td>
                            </tr>
                            <tr class="recordTr">
                                <td>
                                    <spring:message code='x_0361'/>
                                </td>
                                <td colspan="7">

                                <p v-for="(sum,i) in tab.summary">
                                        {{sum}}
                                    </p>
                                </td>
                        <tbody>
                    </table>

                    </div>
                </div>
            </body>
            <script type="text/javascript">
                $(function () {
                    var records = new Vue({
                        el: "#records",
                        data: function (e) {
                            return {
                                res:[    
                                    {
                                        studentTable:[
                                        {
                                            dep1:"",
                                            name1:"",
                                            signStc1:"",
                                            img1:"",
                                            evaluation1:"",
                                            dep2:"",
                                            name2:"",
                                            signSrc2:"",
                                            img2:"",
                                            evaluation2:""
                                        }
                                        ],
                                        year:"",
                                        month:"",
                                        day:"",
                                        trainName:"",
                                        content:"",
                                        department:'',
                                        lecturers:"",
                                        start:'',
                                        end:"",
                                        lecTime:'',
                                        evtype:1,
                                        tvtype:1,
                                        sums:""
                                    }
                                ]
                            }
                        },
                        methods: {

                            printPDF:function(){
                                // $("#record_temp_iframe")[0].contentWindow.print();
                                printJS({
                                    printable:'record_printWraps',
                                    type: 'html',
                                    scanStyles: false,
                                    css: '/mainFrame/commonResource/js/element-ui/element-ui.css',
                                    headStyle: 'display: none',
                                    maxWidth: 3000,
                                    ignoreElements: ['ignoreDiv'],
                                })
                            },
                            closeWindow:function(){
                                window.close();
                            }

                        },
                        mounted: function () {
                            var url="/mainFrame/template/recordTemplateView?id="+GetRequest().parentId
                            if(GetRequest().taskId){
                                url+="&taskId="+GetRequest().taskId
                            }
                            $.get(url,function(data){
                                
                                debugger;
                                for (const key in data) {
                                    if (records.hasOwnProperty.call(data, key)) {
                                        records[key] = data[key];
                                    }
                                }
                            })
                        }
                    });
                })
            </script>
        </html>