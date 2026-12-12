(function(){
	var editIndex = undefined;
	
	var $main=$("#gmtool-seasData");
	var $table=$main.children(".table-content");
	var $combox=null;
	var $searchInput=null;
	var loadData=null;
	$("#dd").hide();
	$("#save").hide();
	$("#ManagerMS").hide();
	$("#loading").hide();
	$("#upfload").hide();
	$("#upfloadBatech").hide();
	$table.datagrid({
		loadMsg:'数据载入中........',
		fit:true,
		fitColumns:true,
		singleSelect:false,
		onOpen:bind,
		sortName:"id",
		sortOrder:"desc",
		remoteSort:false,
		columns:[[
		          {field:'id',title:'id',width:100,align:'center',sortable:true},
		          {field:'date',title:'date',width:100,align:'center',sortable:true},
		          {field:'platform',title:'platform',width:100,align:'center',sortable:true},
		          {field:'mediaSource',title:'media_source',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'agency',title:'agency',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'country',title:'country',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'cost',title:'cost',width:100,align:'center',sortable:true,
		        	  formatter:function(value,row,index){
		        		  return "$" + (+value)
		          }},
		          {field:'time',title:'time',width:100,align:'center',sortable:true,hidden:true},
		          {field:'rate',title:'rate',width:100,align:'center',sortable:true,hidden:true},
		          ]],
		toolbar:'#gmtool-seasData .tb'
	});
	
	
	
	function bind(){
		var $main=$("#gmtool-seasData");
		var $tb=$main.children(".tb");
		$tb.children('[iconCls="icon-add"]').click(function(){append();});//增加
		$tb.children('[iconCls="icon-reload"]').click(function(){laod();});
		$tb.children('[iconCls="icon-save"]').click(function(){accept();});//修改
		$tb.children('[iconCls="icon-undo"]').click(function(){reject();});
		$tb.children('.unsave').click(function(){getChanges();});
		$tb.children('[iconCls="icon-remove"]').click(function(){remove();});	//减少
		$tb.children('.search').click(function(){search();});
		$tb.children('.meidia').click(function(){appendMedia();});
		$tb.children('.update').click(function(){waoUpdata();});
		$tb.children('.updateBetch').click(function(){waoUpdataBetch();});
		$combox=$tb.children(".searchType");
		$searchInput=$tb.children(".searchInput");
		$combox.combobox({
			height:25,
			width:75
		});
	}
	//关闭新增窗口
	function close(){
		$('#dd').dialog('close');
		}
	//关闭新增MS窗口
	function closeMs(){
		$('#addMS').dialog('close');
	}
	//关闭修改窗口
	function closeMs(){
		$('#updateMS').dialog('close');
	}
	//关闭修改窗口
	function closeSave(){
		$('#save').dialog('close');
		}
	
	//修改时间格式
	function formateTime(time){
		 var timeOne = time.toString().replace(/\//g , "");
		 var timeMonth = timeOne.substring(0,2);
		 var timeDay = timeOne.substring(2,4);
		 var timeyear = timeOne.substring(4,8);
		 var newTime = timeyear + "-"+ timeMonth + "-" + timeDay;
		 return newTime;
	
     }  
	//反向修改时间格式
	function formateTimeReverse(time){
		 var timeOne = time.toString().replace(/-/g , "");
		 var timeMonth = timeOne.substring(4,6);
		 var timeDay = timeOne.substring(6,8);
		 var timeyear = timeOne.substring(0,4);
		 var newTime = timeMonth + "/"+ timeDay + "/" + timeyear;
		 return newTime;
	
     }  
	//筛选
	function search(){
		var startTime = formateTime($("#startTime").val());
		var endTime = formateTime($("#endTime").val()); 
		if(startTime == "" || startTime == null){
			alert("请输入开始时间");
			return;
		}
		if(endTime == "" || endTime == null){
			alert("请输入时间");
			return;
		}
		var data = new Date(startTime);
		var startTimeStamp = (Date.parse(data))/1000;
		var endTimeStamp = Date.parse(endTime)/1000;
		GMTool.ajax({
			async: true,
			beforeSend: function () {
			    ShowDiv();
			},
			complete: function () {
			    HiddenDiv();
			},
			url:"businessInt_query_data",
			data:{
				start_time:startTimeStamp,
				end_time:endTimeStamp
				},
			dataType:"json",
			type:"post",
			success:function(data){
				loadData=data.result;
				//dataJson = JSON.parse(loadData)
				$table.datagrid("loadData",loadData)
//				$.parser.parse($table.parent());
//				$table.datagrid("resize",{
//					height:$("#gmtool-marketDayReport").height()
//				});
			}
		});
	}
	
	
	
	
	
	
	function laod(){
		GMTool.ajax({
			url:"getSeasRecordList",
			data:{key:0},
			dataType:"json",
			type:"get",
			success:function(data){
				loadData=data.result;
				$table.datagrid("loadData",data.result);
				$.parser.parse($table.parent());
				$table.datagrid("resize",{
					height:$("#gmtool-seasData").height()
				});
			}
		});
	}
	
	function endEditing(){
		if (editIndex == undefined){
			return true
			}
		if ($table.datagrid('validateRow', editIndex)){
			var ed = $table.datagrid('getEditor', {index:editIndex,field:'date'});
			$table.datagrid('endEdit', editIndex);
			editIndex = undefined;
			return true;
		} else {
			return false;
		}
	}
	function clickRow(index){
		if (editIndex != index){
			if (endEditing()){
				$table.datagrid('selectRow', index)
						.datagrid('beginEdit', index);
				editIndex = index;
			} else {
				$table.datagrid('selectRow', editIndex);
			}
		}
	}
	//关联查询
	function selectBox(){
		var  row=$table.datagrid("getSelected");
		$.ajax({
            url:'api/business_get_mediaSource',
            dataType:"json",
            success:function(data){
            	loadData=data.result;
            	var themecombo2 =[{ 'text':'请选择','id':'','agent':''}];  
            	for(var p in loadData){
            		dataMediaSource = loadData[p].name;
                    themecombo2.push({"text":dataMediaSource,"id":loadData[p].name,"agent":loadData[p].agent});  
            	}
            	$("#MediaSourceSave").combobox("loadData", themecombo2); 
            	var dataM = $('#MediaSourceSave').combobox('getData');
		    		if (dataM.length > 0) {
                     $('#MediaSourceSave').combobox('select',row["mediaSource"]);
		    		 }
            	//关联查询
            	$('#MediaSourceSave').combobox({  
                    onSelect: function (row) {  
                        if (row != null) {  
                        	 $.ajax({  
                     		    	type: "POST",  
                     		    	url: "api/businessInt_get_agentOne?name=" + row.text ,  
                     		    	data: '',  
                     		    	dataType: "json",  
                     		    	success: function(response){//调用成功  
                     		    		var themecombo3 =[]; 
                     		    		loadDate = response.result;
                     		    		for(var p in loadDate){
                                    		agency = loadDate[p].agent;
                                            themecombo3.push({"name":agency,"id":loadDate[p].id});  
                                    	}
                     		    		$('#AgencySave').combobox("loadData",themecombo3); 
                     		    		var data = $('#AgencySave').combobox('getData');
                     		    		if (data.length > 0) {
                                             $('#AgencySave').combobox('select', data[0].name);
                     		    		 }
                     		    		
                     		    	}  
                        	 	});  
                        }  
                    }  
                });  
            }

        });
	}
	/**
	 * 新增页面
	 */
	function append(){
		$("#dd").show();
		$('#dd').dialog({
		    title: '增加',
		    width: 800,
		    height: 400,
		    closed: false,
		    cache: false,
		    modal: true,
		    buttons: [{
                text: 'Ok',
                iconCls: 'icon-ok',
                handler: function () {
                   var date = formateTime($("#date").val());
                   var platform = $('#Platform').combobox('getValue');
                   var mediaSource = $('#MediaSource').combobox('getValue');
                   var agency = $('#Agency').combobox('getValue');
                   var country = $('#Country').combobox('getValue');
                   var cost =  $("#Cost").val();
                   var time = (Date.parse(date))/1000;
                   GMTool.ajax({
           			url:"businessInt_add_data",
           			data:{
           				date:date,
           				platform:platform,
    		    		mediaSource:mediaSource,
    		    		agency:agency,
    		    		country:country,
    		    		cost:cost,
    		    		time:time,
    		    		rate:""
           				},
           			dataType:"json",
           			type:"post",
           			success:function(data){
           				alert("添加成功");
           				close();  
           				search();},
       				error:function(){
    					alert("糟糕，数据出现错误。");
    				}
           		});
                   
                }
            }],
            onOpen : function() {
                $.ajax({
                    url:'api/business_get_mediaSource',
                    dataType:"json",
                    success:function(data){
                    	loadData=data.result;
                    	var themecombo2 =[{ 'text':'请选择','id':'','agent':''}];  
                    	for(var p in loadData){
                    		dataMediaSource = loadData[p].name;
                            themecombo2.push({"text":dataMediaSource,"id":loadData[p].name,"agent":loadData[p].agent});  
                    	}
                    	$("#MediaSource").combobox("loadData", themecombo2); 
                    	var dataM = $('#MediaSource').combobox('getData');
     		    		if (dataM.length > 0) {
                             $('#MediaSource').combobox('select', dataM[0].text);
     		    		 }
                    	//关联查询
                    	$('#MediaSource').combobox({  
                            onSelect: function (row) {  
                                if (row != null) {  
                                	 $.ajax({  
                             		    	type: "POST",  
                             		    	url: "api/businessInt_get_agentOne?name=" + row.text ,  
                             		    	data: '',  
                             		    	dataType: "json",  
                             		    	success: function(response){//调用成功  
                             		    		var themecombo3 =[]; 
                             		    		loadDate = response.result;
                             		    		for(var p in loadDate){
                                            		agency = loadDate[p].agent;
                                                    themecombo3.push({"name":agency,"id":loadDate[p].id});  
                                            	}
                             		    		$('#Agency').combobox("loadData",themecombo3); 
                             		    		var data = $('#Agency').combobox('getData');
                             		    		if (data.length > 0) {
                                                     $('#Agency').combobox('select', data[0].name);
                             		    		 }
                             		    		
                             		    	}  
                                	 	});  
                                }  
                            }  
                        });  
                    }

                });

            }
		});
	}
	/**
	 * 删除
	 */
	function remove(){
		var  row=$table.datagrid("getSelected");
		var id=row["id"];
		var index=$table.datagrid("getRowIndex",row);
		if (index==null||index==undefined){
			alert("获取行标失败");
			return
			}
		GMTool.ajax({
			url:"businessInt_delete_data",
			dataType:"json",
			data:{
				"id":id
				},
			success:function(data){
			if(!data.success){
				alert("删除失败");
				return;
				}
			search();
		}});
	}
	/**
	 * 修改
	 */
	function accept(){
		var row = $table.datagrid('getSelected');
		if(row == null || row ==""){
			alert("请选择一列");
			return;
		}
		$("#save").show();
		$('#save').dialog({
		    title: '修改数据',
		    width: 800,
		    height: 400,
		    closed: false,
		    cache: false,
		    modal: true,
		    buttons: [{
                text: 'Ok',
                iconCls: 'icon-ok',
                handler: function () {
                   var date = formateTime($("#DateSave").val());
                   var platform = $('#PlatformSave').combobox('getValue');
                   var mediaSource = $('#MediaSourceSave').combobox('getValue');
                   var agency = $('#AgencySave').combobox('getValue');
                   var country = $('#CountrySave').combobox('getValue');
                   var cost =  $("#CostSave").textbox('getValue');;
                   var time = (Date.parse(date))/1000;
                   var id = row["id"];
                   GMTool.ajax({
              			url:"businessInt_update_data",
              			data:{
              				date:date,
              				platform:platform,
              				mediaSource:mediaSource,
              				agency:agency,
              				country:country,
              				cost:cost,
              				time:time,
              				rate:"",
              				id:id
              				},
              			dataType:"json",
              			type:"post",
              			success:function(data){
              				alert("修改成功");
              				closeSave();  
              				search();
              			},
          				error:function(){
          					alert("修改失败");
       				}
              		});
                	   
                }
            }],
            onOpen : function() {
            	var date = formateTimeReverse(row["date"]);
            	$("#DateSave").textbox("setValue",date);
                $('#PlatformSave').textbox('setValue',row["platform"]);
               
                $('#AgencySave').textbox('setValue',row["agency"]);
                $('#CountrySave').textbox('setValue',row["country"]);
                $("#CostSave").textbox("setValue",row["cost"]);
                selectBox();
                $('#MediaSourceSave').textbox('setValue',row["mediaSource"]);
             
            }
		});
		
//		if (endEditing()){
//			var rows = $table.datagrid('getChanges');
//			var reg=/^[0-9]+.?[0-9]*$/;
//			for(var i=0;i<rows.length;i++){
//				rows[i].id=""+rows[i].id;
//				if(!reg.test(rows[i].cost)){alert("请输入数字");return;}
//				rows[i].cost=""+rows[i].cost;
//				rows[i].date=""+rows[i].date;
//			}
//			GMTool.ajax({ url:"updateSeasRecord", dataType:"json", data:{records:JSON.stringify(rows)}, success:function(data){
//					if(!data.success){ alert("修改失败");return;}
//					$table.datagrid('acceptChanges');
//			}});
//		}else{
//			alert("没有发现修改项");
//		}
	}
	function appendMedia(){
		$("#ManagerMS").show();
			$('#ManagerMS').dialog({
			    title: '管理MS',
			    width: 800,
			    height: 400,
			    closed: false,
			    cache: false,
			    modal: true,
			    buttons: [{
			    	text: 'readList',
			    	iconCls: 'icon-search',
			    	handler: function () {
			    		GMTool.ajax({
	            			url:"businessJson_get_mediaSource",
	            			dataType:"json",
	            			type:"post",
	            			success:function(data){
	            				loadData=data.result;
	            				
	            				$('#ManagerMSTable').datagrid("loadData",loadData);
	            			},
	        				error:function(){
	     					alert("糟糕，数据出现错误。");
	     				}
	            		});
			    		
			    		
			    		
			    		
			    	}
			    },{
	            	 text: 'add',
	                 iconCls: 'icon-add',
	                 handler: function () {
	                	 var  row=$("#ManagerMSTable").datagrid("getSelected");
	                	 $('#addMS').dialog({
	             		    title: '新增agency',
	             		    width: 400,
	             		    height: 200,
	             		    closed: false,
	             		    cache: false,
	             		    modal: true,
	             		    buttons: [{
	                             text: 'Ok',
	                             iconCls: 'icon-ok',
	                             handler: function () {
	                                var mediaSource = $('#MediaSourceSaveMG').combobox('getValue');
	                                var agency =  $("#AgencySaveMG").val();
	                                var time = (Date.parse(date))/1000;
	                                GMTool.ajax({
	                        			url:"businessInt_add_mediaSource",
	                        			data:{
	                        				agent:agency,
	                        				name:mediaSource
	                        				},
	                        			dataType:"json",
	                        			type:"post",
	                        			success:function(data){
	                        				alert("添加成功");
	                        				closeMs();  
	                        				}
	                        		});
	                             }
	                         }],
	                         onOpen : function() {$.ajax({
                                 url:'api/business_get_mediaSource',
                                 dataType:"json",
                                 success:function(data){
                                 	loadData=data.result;
                                 	var themecombo2 =[{ 'text':'请选择','id':'','agent':''}];  
                                 	for(var p in loadData){
                                 		dataMediaSource = loadData[p].name;
                                         themecombo2.push({"text":dataMediaSource,"id":loadData[p].name,"agent":loadData[p].agent});  
                                 	}
                                 	$("#MediaSourceSaveMG").combobox("loadData", themecombo2); 
                                 	var dataM = $('#MediaSourceSaveMG').combobox('getData');
                  		    		if (dataM.length > 0) {
                                          $('#MediaSourceSaveMG').combobox('select', dataM[0].text);
                  		    		 }
                                 }

                             }); }
	             		});
	                 }
	            },{
	           	 	text: 'updat',
	           	 	iconCls: 'icon-save',
	           	 	handler: function () {
	           	 		var  row=$("#ManagerMSTable").datagrid("getSelected");
	           	 		if(row == null || row ==""){
	           	 			alert("请选择一列");
	           	 			return;
	           	 		}
	           	 	 $('#updateMS').dialog({
	             		    title: '修改agency',
	             		    width: 400,
	             		    height: 200,
	             		    closed: false,
	             		    cache: false,
	             		    modal: true,
	             		    buttons: [{
	                             text: 'Ok',
	                             iconCls: 'icon-ok',
	                             handler: function () {
	                                var mediaSource = $('#MediaSourceUpdateMG').combobox('getValue');
	                                var agency =  $("#AgencyUpateMG").val();
	                                var id = row["id"];
	                                GMTool.ajax({
	                        			url:"business_update_mediaSourc",
	                        			data:{
	                        				id:id,
	                        				agent:agency,
	                        				name:mediaSource
	                        				},
	                        			dataType:"json",
	                        			type:"post",
	                        			success:function(data){
	                        				alert("修改成功");
	                        				closeMs();  
	                        				}
	                        		});
	                             }
	                         }],
	                         onOpen : function() {
	                        	 $('#MediaSourceUpdateMG').textbox('setValue',row["name"]);
	                        	 $('#AgencyUpateMG').textbox('setValue',row["agent"]);
	                        }
	             		});
	           	 	}
	            },{
	           	 	text: 'remove',
	           	 	iconCls: 'icon-remove',
	           	 	handler: function () {
	           	 		var  row=$("#ManagerMSTable").datagrid("getSelected");
	           	 		
	           	 	var id=row["id"];
	        		var index=$("#ManagerMSTable").datagrid("getRowIndex",row);
	        		if (index==null||index==undefined){
	        			alert("获取行标失败");
	        			return
	        			}
	        		GMTool.ajax({
	        			url:"business_delete_mediaSourc",
	        			dataType:"json",
	        			data:{
	        				"id":id
	        				},
	        			success:function(data){
	        				alert("删除成功，请点击readList");
	        			if(!data.success){
	        				alert("删除失败");
	        				return;
	        				}
	        			search();
	        		}});
	           	 		
	           	 	}
	            },{
	                text: 'Ok',
	                iconCls: 'icon-ok',
	                handler: function () {
	                   var date = formateTime($("#date").val());
	                   var platform = $('#Platform').combobox('getValue');
	                   var mediaSource = $('#MediaSource').combobox('getValue');
	                   var agency = $('#Agency').combobox('getValue');
	                   var country = $('#Country').combobox('getValue');
	                   var cost =  $("#Cost").val();
	                   var time = (Date.parse(date))/1000;
	                   GMTool.ajax({
	           			url:"businessInt_add_data",
	           			data:{
	           				date:date,
	           				platform:platform,
	    		    		mediaSource:mediaSource,
	    		    		agency:agency,
	    		    		country:country,
	    		    		cost:cost,
	    		    		time:time,
	    		    		rate:""
	           				},
	           			dataType:"json",
	           			type:"post",
	           			success:function(data){
	           				alert("添加成功");
	           				close();  
	           				search();},
	       				error:function(){
	    					alert("糟糕，数据出现错误。");
	    				}
	           		});
	                   
	                }
	            }],
	            onOpen : function() {}
			});
			flag = false;
	}
	function reject(){
		$table.datagrid('rejectChanges');
		editIndex = undefined;
	}
	function getChanges(){
		var rows = $table.datagrid('getChanges');
		alert(rows.length+' rows are changed!');
	}
	
	function ShowDiv() {
		$("#loading").show();
		}
	function HiddenDiv() {
		$("#loading").hide();
		}
	/**
	 * wao海外导入
	 */
	function waoUpdata(){

		$("#upfload").show();
		$('#upfload').dialog({
		    title: 'wao花费导入',
		    width: 800,
		    height: 400,
		    closed: false,
		    cache: false,
		    modal: true,
		    buttons: [{
		    	
		    }],
            onOpen : function() {
            	
            }
		});
	
	}
	var insert = {"type":"insert"};
	$("#booten").click(function uploadExcel(){
		$("#uploadExcel").form('submit');  
	});
	$("#uploadExcel").form({  
        type : 'post',  
        url : 'uploadtoWaoOverseasCost',
        data:  insert,
        dataType : "json",  
        onSubmit: function() {  
        	var fileName= $('#excel').filebox('getValue');  
        	
              //对文件格式进行校验    
            var d1=/\.[^\.]+$/.exec(fileName); 
            var d2 = d1["0"];
            //var d3 = da[0];
            if (fileName == "") {    
                  $.messager.alert('Excel用户导入', '请选择将要上传的文件!');   
                  return false;    
             }else if(d1["0"]!=".xls" && d1["0"]!=".xlsx" && d1["0"]!=".csv"){  
                 $.messager.alert('提示','请选择相应格式文件！','info');    
                 return false;   
             }  
             $("#booten").linkbutton('disable');  
            return true;    
        },   
        success : function(result) {  
            if (result == "success") {  
                $.messager.alert('提示!', '导入成功','info',  
                        function() {  
                            $("#booten").linkbutton('enable');  
                            $('#importExcel').dialog('close');  
                            $('#user').datagrid('reload');  
                        });  
            } else {  
                $.messager.confirm('提示',"导入失败!");  
                $("#booten").linkbutton('enable');  
            }  
        }  
    });  
	
	
	
	function waoUpdataBetch(){

		$("#upfloadBatech").show();
		$('#upfloadBatech').dialog({
		    title: 'wao花费导入',
		    width: 800,
		    height: 400,
		    closed: false,
		    cache: false,
		    modal: true,
		    buttons: [{
		    	
		    }],
            onOpen : function() {
            	
            }
		});
	
	}
	
	$("#bootenBetch").click(function uploadExcel(){
		$("#upfloadBatechExcell").form('submit');  
	});
	
	$("#upfloadBatechExcell").form({  
        type : 'post',  
        url :  'uploadtoWaoOverseasCost',
        data:  {'type':'update'},
        dataType : "json",  
        onSubmit: function() {  
            var fileName= $('#excelBetch').filebox('getValue');  
              //对文件格式进行校验    
            var d1=/\.[^\.]+$/.exec(fileName); 
            var d2 = d1["0"];
            //var d3 = da[0];
            if (fileName == "") {    
                  $.messager.alert('Excel用户导入', '请选择将要上传的文件!');   
                  return false;    
             }else if(d1["0"]!=".xls" && d1["0"]!=".xlsx" && d1["0"]!=".csv"){  
                 $.messager.alert('提示','请选择相应格式文件！','info');    
                 return false;   
             }  
             $("#bootenBetch").linkbutton('disable');  
            return true;    
        },   
        success : function(result) {  
            if (result == "success") {  
                $.messager.alert('提示!', '修改成功','info',  
                        function() {  
                            $("#bootenBetch").linkbutton('enable');  
                            $('#importExcel').dialog('close');  
                            $('#user').datagrid('reload');  
                        });  
            } else {  
                $.messager.confirm('提示',"导入失败!");  
                $("#bootenBetch").linkbutton('enable');  
            }  
        }  
    });  
	
	
})()