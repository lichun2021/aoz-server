(function(){
	var editIndex = undefined;
	var $main=$("#gmtool-seasData");
	var $table=$main.children(".table-content");
	var $combox=null;
	var $searchInput=null;
	var loadData=null;
	$table.datagrid({});
	laod();
	
	
	$("#booten").click(function uploadExcel(){
		$("#uploadExcel").form('submit');  
//		 var path =  $('#excel').filebox('getValue');
//		 var d1=/\.[^\.]+$/.exec(path); 
//         var d2 = d1["0"];
//        if (path == "") {
//            alert("请选择上传文件");
//        } else {
//            var formData = new FormData();
//            formData.append("fileinfo", path); 
//            $.ajax({
//                url: 'api/upFileExcell',
//                type: 'POST',
//                data:{ 
//                	file:path
//                	},  
//                dataType:"json",
//                //processData: false,       //必不可缺
//               // contentType: false,       //必不可缺
//                success: function (data) {
//                    alert("文件上传成功");
//                    $("#file").val() == "";
//                }
//            })
//        }
	});
	$("#uploadExcel").form({  
        type : 'post',  
        url : 'uploadtoCSV',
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
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	function bind(){
		var $main=$("#gmtool-seasData");
		var $tb=$main.children(".tb");
		$tb.children('[iconCls="icon-add"]').click(function(){append();});
		$tb.children('[iconCls="icon-reload"]').click(function(){laod();});
		$tb.children('[iconCls="icon-save"]').click(function(){accept();});
		$tb.children('[iconCls="icon-undo"]').click(function(){reject();});
		$tb.children('.unsave').click(function(){getChanges();});
		$tb.children('[iconCls="icon-remove"]').click(function(){remove();});
		$tb.children('.search').click(function(){search();});
		$tb.children('.server').click(function(){server();});
		$combox=$tb.children(".searchType");
		$searchInput=$tb.children(".searchInput");
		$combox.combobox({
			height:25,
			width:75
		});
	}
	//修改日期格式
	function formateTime(time){
		 var timeOne = time.toString().replace(/\//g , "");
		 var timeDate = timeOne.substring(0,4);
		 var timeyear = timeOne.substring(4,8);
		 var newTime = timeyear.substring(2.3) + timeDate;
		 return newTime;
	
      }  
	//筛选
	function search(){
		var row=$table.datagrid("getSelected");
		if(row == null){
			alert("请选择一条数据");
			return;
		}
		var usrid = row["user_id"];
		var middtime = row["date"];
		var server_id = row["server_id"];
		var server =  $("#server").val();		
		$('#ManagerMS').dialog({
		    title: '日志',
		    width: 1500,
		    height: 900,
		    closed: false,
		    cache: false,
		    modal: true,
		    buttons: [{
                text: 'camel_device_id',
                iconCls: 'icon-ok',
                handler: function () {
                	var  row=$("#ManagerMSTable").datagrid("getSelected");
                	var deviceIdValue = row["login_deviceid"];
	                GMTool.ajax({
	           			url:"ban_user",
	           			data:{
	           				group_id : 1,
           					ban_user_type : 0,
           					par_name : "device_id",
           					par_value : deviceIdValue ,
           					ban_chat_type : 1,
           					forever : true,
           					ban_time : 0,
           					reason : "代充监控",
           					server_id : 0,
           					is_send_mail : false,
           					title : "",
           					content: ""
	           				},
	           			dataType:"json",
	           			type:"post",
	           			success:function(data){
	           				alert("加入到支付设备黑名单下成功");
	           				},
	       				error:function(){
	    					alert("加入到支付设备黑名单下失败");
	    				}
	           		});
                	
                }
            }],
            onOpen : function() {
            	GMTool.ajax({
           			url:"getdataProxyPayTail",
           			data:{
           				usrid:usrid,
           				middtime:middtime,
           				server:server_id
           				},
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
            },
            onClose:function(){
            	 //$(this).dialog('destroy');
            	//$(this).dialog("close").remove();
            	//ManagerMSTable
            	//$("#ManagerMSTable tbody").empty();
            	 var item = $('#ManagerMSTable').datagrid('getRows');
                 if (item) {
                     for (var i = item.length - 1; i >= 0; i--) {
                         var index = $('#ManagerMSTable').datagrid('getRowIndex', item[i]);
                         $('#ManagerMSTable').datagrid('deleteRow', index);
                     }
                 }
                 $('#ManagerMSTable').datagrid('loadData', { total: 0, rows: [] });
            }
		});
	}
	function laod(){
		GMTool.ajax({
			url:"getdataProxyPay",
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
})()