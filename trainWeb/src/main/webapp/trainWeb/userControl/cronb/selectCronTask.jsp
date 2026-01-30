<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

 
<!-- <link rel="stylesheet" href="/mainFrame/trainWeb/userControl/cronb/cron/fontas/css/font-awesome.min.css"> -->
<link href="/mainFrame/trainWeb/userControl/cronb/cron/icheck/skin/blue.css" rel="stylesheet">
 


<div id="CronsTaskMsgDlg" class="container-fluid">
       <div class="col-xs-12 col-sm-12 col-md-10 col-md-offset-1">
        <div class="panel panel-primary">
            <div class="panel-heading" style="display: none;">
                <h3 class="panel-title"><spring:message code='z_0127'/></h3>
            </div>
            <div class="panel-body">

                <ul id="myTab" class="nav nav-tabs">
                    <!-- <li class="active"><a href="#t_second" data-toggle="tab"><spring:message code='auto_2074'/></a></li>
                    <li><a href="#t_min" data-toggle="tab"><spring:message code='z_0073'/></a></li>
                    <li><a href="#t_hour" data-toggle="tab"><spring:message code='auto_2365'/></a></li> -->
                    <li class="active"><a href="#t_day" data-toggle="tab"><spring:message code='auto_740'/></a></li>
                    <li><a href="#t_month" data-toggle="tab"><spring:message code='auto_741'/></a></li>
                   <!--  <li><a href="#t_quarter" data-toggle="tab"><spring:message code='z_0107'/></a></li>
                    <li><a href="#t_week" data-toggle="tab"><spring:message code='auto_799'/></a></li> -->
                    <li><a href="#t_year" data-toggle="tab"><spring:message code='auto_750'/></a></li>
                </ul>


                <div id="myTabContent" class="tab-content">
                    <div class="tab-pane fade" id="t_second">

                        <div class="radiocheck"><p><input type="radio" checked="checked" id="r_second" name="second"
                                                          class="firstradio">&nbsp;
                            &nbsp; <spring:message code='z_0128'/></p></div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <input type="radio" name="second" class="cycleradio">
                                        &nbsp; &nbsp;<spring:message code='z_0129'/>&nbsp; <spring:message code='z_0130'/>
                                        <input type="text" data-max="59" value="0" style="width:50px;" class="numberspinner"
                                               name="second">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='auto_2074'/>
                                    </div>
                                </div>
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <spring:message code='z_0131'/>

                                        <input type="text" data-max="59" value="0" style="width:50px;" class="numberspinner"
                                               name="second">
                                        <a href="javascript:;" data-spin="down"><i
                                                class="  icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>
                                        <spring:message code='auto_2074'/>
                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <input type="radio" name="second" class="loopradio">
                                        &nbsp; &nbsp;<spring:message code='z_0132'/>&nbsp; <spring:message code='z_0130'/>
                                        <input type="text" data-max="59" value="0" style="width:50px;" class="numberspinner"
                                               name="second">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='z_0133'/>
                                    </div>
                                </div>

                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <spring:message code='z_0134'/>

                                        <input type="text" data-max="59" value="0" style="width:50px;" class="numberspinner"
                                               name="second">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>
                                        <spring:message code='z_0135'/>
                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>


                        <div class="radiocheck">
                            <p><input type="radio" name="second" class="choiceradio">&nbsp; &nbsp;<spring:message code='z_0136'/>

                            <div class="row">
                                <div class="secondList" id="l_second">

                                </div>
                            </div>
                            </p>
                        </div>
                    </div>


                    <div class="tab-pane fade" id="t_min">
                        <div class="radiocheck"><p><input type="radio" checked="checked" id="r_minute" name="min"
                                                          class="firstradio">&nbsp;
                            &nbsp; <spring:message code='z_0137'/></p></div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <input type="radio" name="min" class="cycleradio">
                                        &nbsp; &nbsp;<spring:message code='z_0129'/>&nbsp; <spring:message code='z_0130'/>
                                        <input type="text" data-max="59" value="0" style="width:50px;" class="numberspinner"
                                               name="min">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='z_0073'/>
                                    </div>
                                </div>
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <spring:message code='z_0131'/>

                                        <input type="text" data-max="59" value="0" style="width:50px;" class="numberspinner"
                                               name="min">
                                        <a href="javascript:;" data-spin="down"><i
                                                class="  icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>
                                        <spring:message code='z_0073'/>
                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <input type="radio" name="min" class="loopradio">
                                        &nbsp; &nbsp;<spring:message code='z_0132'/>&nbsp; <spring:message code='z_0130'/>
                                        <input type="text" data-max="59" value="0" style="width:50px;" class="numberspinner"
                                               name="min">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='z_0138'/>
                                    </div>
                                </div>

                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <spring:message code='z_0134'/>

                                        <input type="text" data-max="59" value="0" style="width:50px;" class="numberspinner"
                                               name="min">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>
                                        <spring:message code='z_0139'/>
                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>

                        <div class="radiocheck">
                            <p><input type="radio" name="min" class="choiceradio">&nbsp; &nbsp;<spring:message code='z_0136'/>

                            <div class="row">
                                <div class="minList" id="l_min">

                                </div>
                            </div>
                            </p>
                        </div>
                    </div>

                    <div class="tab-pane fade" id="t_hour">

                        <div class="radiocheck"><p><input type="radio" checked="checked" id="r_hour" name="hour"
                                                          class="firstradio">&nbsp;
                            &nbsp; <spring:message code='z_0140'/></p></div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <input type="radio" name="hour" class="cycleradio">
                                        &nbsp; &nbsp;<spring:message code='z_0129'/>&nbsp; <spring:message code='z_0130'/>
                                        <input type="text" data-rule="hour" style="width:50px;" class="numberspinner"
                                               name="hour">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='auto_2365'/>
                                    </div>
                                </div>
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <spring:message code='z_0131'/>

                                        <input type="text" data-rule="hour" style="width:50px;" class="numberspinner"
                                               name="hour">
                                        <a href="javascript:;" data-spin="down"><i
                                                class="  icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>
                                        <spring:message code='auto_2365'/>
                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <input type="radio" name="hour" class="loopradio">
                                        &nbsp; &nbsp;<spring:message code='z_0132'/>&nbsp; <spring:message code='z_0130'/>
                                        <input type="text" data-rule="hour" style="width:50px;" class="numberspinner"
                                               name="hour">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='z_0141'/>
                                    </div>
                                </div>

                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <spring:message code='z_0134'/>

                                        <input type="text" data-rule="hour" style="width:50px;" class="numberspinner"
                                               name="hour">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>
                                        <spring:message code='z_0142'/>
                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>

                        <div class="radiocheck">
                            <p><input type="radio" name="hour" class="choiceradio">&nbsp; &nbsp;<spring:message code='z_0136'/>

                            <div class="row">
                                <div class="hourList" id="l_hour">

                                </div>
                            </div>
                            </p>
                        </div>

                    </div>

                    <div class="tab-pane fade in active" id="t_day">
                        <div class="radiocheck"><p><input type="radio" checked="checked" id="r_day" name="day"
                                                          class="firstradio">&nbsp;
                            &nbsp; <spring:message code='z_0143'/></p></div>

                        <div class="radiocheck" style="display:none"><p><input type="radio" name="day" class="noconfirmradio">&nbsp;
                            &nbsp; <spring:message code='z_0145'/></p></div>

                        <div class="radiocheck"><p><input type="radio" name="day" class="lastdayradio">&nbsp;
                            &nbsp; <spring:message code='z_0144'/></p></div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <input type="radio" name="day" class="cycleradio">
                                        &nbsp; &nbsp;<spring:message code='z_0129'/>&nbsp; <spring:message code='z_0130'/>
                                        <input type="text" data-rule="day" style="width:50px;" class="numberspinner"
                                               name="day">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='z_0146'/>
                                    </div>
                                </div>
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <spring:message code='z_0131'/>

                                        <input type="text" data-rule="day" style="width:50px;" class="numberspinner"
                                               name="day">
                                        <a href="javascript:;" data-spin="down"><i
                                                class="  icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>
                                        <spring:message code='z_0146'/>
                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <input type="radio" name="day" class="loopradio">
                                        &nbsp; &nbsp;<spring:message code='z_0132'/>&nbsp; <spring:message code='z_0130'/>
                                        <input type="text" data-rule="day" style="width:50px;" class="numberspinner"
                                               name="day">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='z_0147'/>
                                    </div>
                                </div>

                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <spring:message code='z_0134'/>

                                        <input type="text" data-rule="day" style="width:50px;" class="numberspinner"
                                               name="day">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>
                                        <spring:message code='z_0148'/>
                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>

                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-12 col-md-6">
                                    <div data-trigger="spinner" class="nearspin">
                                        <input type="radio" name="day" class="nearradio">
                                        &nbsp; &nbsp;<spring:message code='z_0149'/>&nbsp; <spring:message code='z_0150'/>
                                        <input type="text" data-rule="day" style="width:50px;" class="numberspinner"
                                               name="day">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='z_0151'/>
                                    </div>
                                </div>

                            </div>
                            </p>
                        </div>

                        <div class="radiocheck">
                            <p><input type="radio" name="day" class="choiceradio">&nbsp; &nbsp;<spring:message code='z_0136'/>

                            <div class="row">
                                <div class="dayList" id="l_day">

                                </div>
                            </div>
                            </p>
                        </div>

                    </div>

                    <div class="tab-pane fade" id="t_month">

                        <div class="radiocheck"><p><input type="radio" checked="checked" id="r_month" name="month"
                                                          class="firstradio">&nbsp;
                            &nbsp; <spring:message code='z_0149'/></p></div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <input type="radio" name="month" class="cycleradio">
                                        &nbsp; &nbsp;<spring:message code='z_0129'/>&nbsp; <spring:message code='z_0130'/>
                                        <input type="text" data-rule="month" style="width:50px;" class="numberspinner"
                                               name="month">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='z_0152'/>
                                    </div>
                                </div>
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <spring:message code='z_0131'/>

                                        <input type="text" data-rule="month" style="width:50px;" class="numberspinner"
                                               name="month">
                                        <a href="javascript:;" data-spin="down"><i
                                                class="  icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>
                                        <spring:message code='z_0152'/>
                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <input type="radio" name="month" class="loopradio">
                                        &nbsp; &nbsp;<spring:message code='z_0132'/>&nbsp; <spring:message code='z_0130'/>
                                        <input type="text" data-rule="month" style="width:50px;" class="numberspinner"
                                               name="month">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='z_0153'/>
                                    </div>
                                </div>

                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <spring:message code='z_0134'/>

                                        <input type="text" data-rule="month" style="width:50px;" class="numberspinner"
                                               name="month">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>
                                        <spring:message code='z_0154'/>
                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>

                        <div class="radiocheck">
                            <p><input type="radio" name="month" class="choiceradio">&nbsp; &nbsp;<spring:message code='z_0136'/>

                            <div class="row">
                                <div class="monthList" id="l_month">

                                </div>
                            </div>
                            </p>
                        </div>

                    </div>


                    <div class="tab-pane fade" id="t_quarter">
                        <div class="radiocheck"><p><input type="radio" checked="checked" id="r_quarter" name="quarter"
                                                          class="firstradioreactor">&nbsp;
                            &nbsp; <spring:message code='z_0155'/></p></div>


                        <div class="radiocheck">
                            <p><input type="radio" name="quarter" class="choiceradio">&nbsp; &nbsp;<spring:message code='z_0136'/>

                            <div class="row">
                                <div class="qtList" id="quarter_spe">
                                    <div class='col-xs-1 col-sm-1 col-md-4'><label><input type='checkbox'
                                                                                          value="1,4,7,10"> &nbsp;<spring:message code='z_0156'/></label>
                                    </div>
                                    <div class='col-xs-1 col-sm-1 col-md-4'><label><input type='checkbox'
                                                                                          value="2,5,8,11"> &nbsp;<spring:message code='z_0157'/></label>
                                    </div>
                                    <div class='col-xs-1 col-sm-1 col-md-4'><label><input type='checkbox'
                                                                                          value="3,6,9,12"> &nbsp;<spring:message code='z_0158'/></label>
                                    </div>
                                </div>
                            </div>
                            <div class="row">
                                <div class="quarterList" id="l_quarter">
                                </div>
                            </div>
                            </p>
                        </div>
                    </div>
                    <div class="tab-pane fade" id="t_week">
                        <div class="radiocheck"><p><input type="radio" checked="checked" id="r_week" name="week"
                                                          class="firstradio">&nbsp;
                            &nbsp; <spring:message code='z_0159'/></p></div>

                        <div class="radiocheck"><p><input type="radio" name="week" class="noconfirmradio">&nbsp;
                            &nbsp; <spring:message code='z_0160'/></p></div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <input type="radio" name="week" class="cycleradio">
                                        &nbsp; &nbsp;<spring:message code='z_0129'/>&nbsp; <spring:message code='z_0161'/>
                                        <input type="text" data-rule="percent" style="width:50px;" class="numberspinner"
                                               name="week">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a>
                                    </div>
                                </div>
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <spring:message code='z_0162'/>

                                        <input type="text" data-rule="percent" style="width:50px;" class="numberspinner"
                                               name="week">
                                        <a href="javascript:;" data-spin="down"><i
                                                class="  icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>

                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <input type="radio" name="week" class="loopradio">
                                        &nbsp; &nbsp;<spring:message code='z_0132'/> &nbsp;<spring:message code='z_0161'/>
                                        <input type="text" data-rule="percent" style="width:50px;" class="numberspinner"
                                               name="week">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='z_0163'/>
                                    </div>
                                </div>

                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="loopspin">
                                        <spring:message code='z_0164'/>

                                        <input type="text" data-rule="percent" style="width:50px;" class="numberspinner"
                                               name="week">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>
                                        <spring:message code='z_0165'/>

                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="designspin">
                                        <input type="radio" name="week" class="designradio">
                                        &nbsp; &nbsp;<spring:message code='z_0166'/>&nbsp; &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;<spring:message code='z_0167'/>
                                        <input type="text" data-rule="percent" style="width:50px;" class="numberspinner"
                                               name="week">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a> <spring:message code='z_0168'/>
                                    </div>
                                </div>

                                <div class="col-xs-12 col-sm-12 col-md-4">
                                    <div data-trigger="spinner" class="designspin">
                                        &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;<spring:message code='z_0169'/>

                                        <input type="text" data-rule="percent" style="width:50px;" class="numberspinner"
                                               name="week">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>

                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>

                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-12 col-md-6">
                                    <div data-trigger="spinner" class="lastspin">
                                        <input type="radio" name="week" class="lastradio">
                                        &nbsp; &nbsp;<spring:message code='z_0170'/>
                                        <input type="text" data-rule="percent" style="width:50px;" class="numberspinner"
                                               name="week">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a>
                                    </div>
                                </div>

                            </div>
                            </p>
                        </div>

                        <div class="radiocheck">
                            <p><input type="radio" name="week" class="choiceradio">&nbsp; &nbsp;<spring:message code='z_0136'/>

                            <div class="row">
                                <div class="weekList" id="l_week">

                                </div>
                            </div>
                            </p>
                        </div>
                    </div>
                    <div class="tab-pane fade" id="t_year">
                        <div class="radiocheck"><p><input type="radio" checked="checked" id="r_year" name="year"
                                                          class="unselectradio">&nbsp;
                            &nbsp; <spring:message code='z_0155'/></p></div>
                        <div class="radiocheck"><p><input type="radio" name="year"
                                                          class="firstradio">&nbsp;
                            &nbsp; <spring:message code='z_0171'/></p></div>


                        <div class="radiocheck">
                            <p>

                            <div class="row">
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <input type="radio" name="year" class="cycleradio">
                                        &nbsp; &nbsp;<spring:message code='z_0129'/>&nbsp; <spring:message code='z_0130'/>
                                        <input type="text" style="width:50px;" class="numberspinner"
                                               name="year" value="2021">
                                        <a href="javascript:;" data-spin="down"><i
                                                class=" icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i
                                                class="  icon-plus-sign icon-large"></i></a>
                                    </div>
                                </div>
                                <div class="col-xs-12 col-sm-6 col-md-4">
                                    <div data-trigger="spinner" class="cyclespin">
                                        <spring:message code='z_0131'/>

                                        <input type="text" style="width:50px;" class="numberspinner"
                                               name="year" value="2031">
                                        <a href="javascript:;" data-spin="down"><i
                                                class="  icon-minus-sign icon-large "></i></a>
                                        <a href="javascript:;" data-spin="up"><i class="icon-plus-sign icon-large"></i></a>

                                    </div>
                                </div>
                            </div>
                            </p>
                        </div>


                    </div>


                </div>


                <div class="panel panel-primary">
                    <div class="panel-heading">
                        <h3 class="panel-title"><spring:message code='z_0172'/></h3>
                    </div>

                    <div class="panel-body">
                        <div class="table-responsive">
                            <table class="table table-bordered">

                                <thead>
                                <tr>
                                    <th><spring:message code='auto_2074'/></th>
                                    <th><spring:message code='z_0073'/></th>
                                    <th><spring:message code='auto_2365'/></th>
                                    <th><spring:message code='z_0146'/></th>
                                    <th><spring:message code='z_0152'/></th>
                                    <th><spring:message code='z_0169'/></th>
                                    <th><spring:message code='auto_750'/></th>

                                </tr>
                                </thead>
                                <tbody>
                                <tr>
                                    <td><span name="v_second">*</span></td>
                                    <td><span name="v_min">*</span></td>
                                    <td><span name="v_hour">*</span></td>
                                    <td><span name="v_day">*</span></td>
                                    <td><span name="v_month">*</span></td>
                                    <td><span name="v_week">?</span></td>
                                    <td><span name="v_year"></span></td>
                                </tr>
                                </tbody>
                            </table>

                        </div>

                        <div class="well well-sm">
                            <div class="row">
                                <div class="col-xs-12 col-sm-12 col-md-2">
                                    <b><spring:message code='z_0173'/></b>
                                </div>
                                <div class="col-xs-12 col-sm-12 col-md-8">
                                    <input type="text" name="cron" style="width: 100%;" value="* * * * * ?" id="cron"/>
                                    <input type="hidden" id="transCron" name="transCron" value=""/>
                                </div>
                                <div class="col-xs-12 col-sm-12 col-md-2">
                                    <a id="explain" href="javascript:void(0)"
                                       class="button button-3d button-primary button-rounded button-small"><spring:message code='z_0174'/></a>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

            </div>
        </div>
    </div>
</div>

    <!-- <script src="/mainFrame/commonResource/js/JqueryUI/js/jquery-1.11.2.js"></script> -->
     <!-- <script type="text/javascript" src="/mainFrame/commonResource/theme/assets/js/jquery-ui.js"></script> -->

    <!-- <script type="text/javascript" src="/mainFrame/trainWeb/userControl/cronb/cron/bootstrap.min.js"></script>  -->
    <script type="text/javascript" src="/mainFrame/trainWeb/userControl/cronb/cron/spinner/jquery.spinner.min.js"></script>
    <script type="text/javascript" src="/mainFrame/trainWeb/userControl/cronb/cron/icheck/icheck.min.js"></script>

    <script type="text/javascript" src="/mainFrame/trainWeb/userControl/cronb/cron/cronboot.js"></script>
    <script type="text/javascript" src="/mainFrame/trainWeb/userControl/cronb/cron/init.js"></script>
 

<script type="text/javascript" language="javascript">


    var cronsTaskDlgCallBack = null;
	var g_OpenCronsTaskMgrDlgInner = false;

    var cronsTaskDlgParams=null;


    function openCronsTaskMgrDlgInner(callBack,cronStr=null) {
 
    	
        cronsTaskDlgCallBack = callBack;
        cronsTaskDlgParams=cronStr;
        
        $("#transCron").val(cronsTaskDlgParams);

        if (!g_OpenCronsTaskMgrDlgInner) {
            g_OpenCronsTaskMgrDlgInner = true;
            $("#CronsTaskMsgDlg").dialog({
                autoOpen: false,
                width:getClientWidth()-200,
                height:getClientHeight()-200,
                title: "<spring:message code='z_0126'/>",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                    [
                        {
                            text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                                cronsTaskDlgCallBack($("#cron").val());
                                $(this).dialog("close");
                                $('#panel-body').empty()
                            }
                        },/*button确定  */
                            
                    ],/* 按钮 */
                close: function () {
                    $(".tab-pane").removeClass("active","in")
                    $("#myTab li").removeClass("active")
                    $("#myTab li:first").addClass("active")
                    $("#t_day").addClass("in active")
                }
            });
        }
        $.fexpression();
        
        $("#CronsTaskMsgDlg").dialog("open");
        return false;
    }
	 
    
   
</script>
