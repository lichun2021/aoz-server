(function(){
	var editIndex = undefined;
	var $main=$("#tt");
	var $table=$main.children(".table-content");
	var test = $("#tt .table-content").val();
	var $combox=null;
	var $searchInput=null;
	var loadData=null;
	$(".table-content").datagrid({
		loadMsg:'数据载入中........',
		fit:true,
		fitColumns:true,
		singleSelect:true,
		onDblClickRow:clickRow,
		onOpen:bind,
		sortOrder:"desc",
		remoteSort:false,
		columns:[[
		          {field:'id',title:'id',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'name',title:'名称',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }}
		]],
		toolbar:'#tt .tb'
	});
	laod();
	shownName();
	showPage();
	shownNameFour();
	showQueryName();
	shownNameThree();
	showServerName();
	selectAll();
	function bind(){
		var $main=$("#tt");
		//var $tb=$main.children(".tb");
		var $tb=$(".tb");
		$tb.children('[iconCls="icon-add"]').click(function(){append();});
		$tb.children('[iconCls="icon-reload"]').click(function(){laod();});
		$tb.children('[iconCls="icon-save"]').click(function(){accept();});
		$tb.children('[iconCls="icon-undo"]').click(function(){reject();});
		$tb.children('.unsave').click(function(){getChanges();});
		$tb.children('[iconCls="icon-remove"]').click(function(){remove();});
		$tb.children('.search').click(function(){search();});
		$combox=$tb.children(".searchType");
		$searchInput=$tb.children(".searchInput");
	}
	/**
	 * 页面权限的保存按钮
	 */
	$("#button").click(function(){
		var rowRole = $("#roleName").datagrid("getSelected");//权限
		if(rowRole == null){
			alert("请选择角色");
		}
		var rowRoleId = rowRole["id"];
		var rowPage = $("#tta").datagrid('getSelections');//页面
		var StringPage  ="";
		var count = 0;
		for(var i =0;i < rowPage.length; i++){
			var rowpageId = rowPage[i]["id"];
			if(count == 0){
				StringPage = rowpageId;
				count ++;
			}else{
				var a = "," + rowpageId;
				StringPage += a;
			}
		}
		GMTool.ajax({
			url:"save_role_page",
			data:{
				role_id:rowRoleId,
				page:StringPage
				},
			dataType:"json",
			type:"get",
			success:function(data){
				alert("修改成功")
				}
		});
	});
	/**
	 * 统计查询权限的保存按钮
	 */
	$("#button1").click(function(){
		var count =0;
		 var selectValFinshed ="";
		$("input:checkbox[name='queryName']:checked").each(function(){
			 var selectVal = $(this).val();
			 if(count ==0){
				 selectValFinshed = selectVal;
				 count ++;
			 }else{
				 selectValFinshed += "," + selectVal;
			 }
		  });
		var row = $("#roleNameFour").datagrid("getSelected");
		var rowQuery = row["id"];
		GMTool.ajax({
			url:"save_role_report_sql",
			data:{
				role_id:rowQuery,
				id:selectValFinshed},
			dataType:"json",
			type:"get",
			success:function(data){
				alert("修改成功");
			}
		});
	});
	/**
	 * 服务器权限保存[{"id":1,"zone_id":[1,2]}]
	 */
	$("#button2").click(function(){
		var count =0;
		var selectValFinshed ="";
		var listMap = new Array();
		var serverType = new Array();
		$("input:checkbox[name='zonesNametype']:checked").each(function(){
			 var selectVal = $(this).val();
			 if(selectVal == "1"){
				 serverType.push(1);
			 }else if (selectVal == "2"){
				 serverType.push(2);
			 }else if (selectVal == "99"){
				 serverType.push(99);
			 }
		  });
		listMap.push({"id":1,"zone_id":serverType});
		var row = $("#roleNameThree").datagrid("getSelected");
		var rowQuery = row["id"];
		GMTool.ajax({
			url:"save_role_group",
			data:{
				role_id:rowQuery,
				data:JSON.stringify(listMap)
				},
			dataType:"json",
			type:"get",
			success:function(data){
				alert("修改成功");
			}
		});
	});
	
	/**
	 * 显示基本信息
	 */
	function laod(){
		GMTool.ajax({
			url:"get_all_role_init",
			beforeSend: function () {
			    ShowDiv();
			},
			complete: function () {
			    HiddenDiv();
			},
			data:{key:0},
			dataType:"json",
			type:"get",
			success:function(data){
				loadData=data.result;
				$(".table-content").datagrid("loadData",data.result);
				$(".table-content").datagrid("resize",{
					height:$("#gmtool-seasData").height()
				});
				
			}
		});
	}
	/**
	 * 显示页面权限的角色
	 */
	function shownName(){
		GMTool.ajax({
			url:"get_all_role_init",
			dataType:"json",
			type:"get",
			success:function(data){
				loadData=data.result;
				$("#roleName").datagrid({
					loadMsg:'数据载入中........',
					//fit:true,
					fitColumns:true,
					singleSelect:true,
					width:200,
					onDblClickRow:clickRowName,
					onOpen:bind,
					sortOrder:"desc",
					remoteSort:false,
					columns:[[
					          {field:'name',title:'名称',width:100,align:'left',sortable:true,editor:{
					        	  type:"text",
					        	  options:{}
					          }}
					]]
				});
				
				$("#roleName").datagrid("loadData",loadData);
				function clickRowName(){
					
					var row = $("#roleName").datagrid("getSelected");
					var rowRole = row["page"];
					var rowsPage = $("#tta").datagrid('getData');
					var rowPage = rowsPage["rows"];
					var count = 0;
					$("#tta").datagrid('unselectAll')
					for(var i = 0; i < rowPage.length; i++){
						var role = rowRole[i];
						var roleName =role["name"];
						for(var j = 0; j<rowPage.length; j++){
							var page = rowPage[j];
							var pageName = page["name"];
							if(roleName == pageName){
								$("#tta").datagrid('selectRow',j);
								count = j;
							}
						}
					}
				}
			}
		});
	}
	/**
	 * 统计查询浏览权限-显示查询条件的名称
	 */
	function showQueryName(){
		GMTool.ajax({
			url:"showQueryName",
			dataType:"json",
			type:"post",
			success:function(data){
				var liStart = '<li>';
				var liEnd = '</li>';
				var $main = $("#NG").append(liStart);
				var $mainContent = "";
				loadData = data.result;
				var loadDataCat = data.resultCat; 
				for(var j = 0;j < loadDataCat.length;j++){
					var flagCategoryTem = loadDataCat[j];
					var flagCategory = flagCategoryTem["category"];
					var count = 0;
					var countBr = 1;
					for(var i = 0;i < loadData.length;i++){
						var queryName = loadData[i]["name"];
						var id = loadData[i]["id"];
						var category = loadData[i]["category"];
						if (countBr == i){
							var br ='<Br>'
							$("#queryName").append(br);
						}
						if (category == flagCategory){
							if(count == 0){
								var contentTitle ='<span style="font-weight:bold;font-size:large;padding-left:0;" >类别:'+category+'</span> <br>' ;
								count ++;
								$("#queryName").append(contentTitle);
							}
							var content = '<input type="checkbox" name="queryName" value = "'+id+'"><label style="display:inline-block; width:200px">'+queryName+'</label>'
							$("#queryName").append(content);
							
						}
						
					}
				}
				
				
			},
			error:function(){
				alert("糟糕，数据出现错误。");
			}
		});
	}
	/**
	 * 服务器权限--角色显示
	 */
	function shownNameThree(){
		GMTool.ajax({
			url:"get_all_role_init",
			dataType:"json",
			type:"get",
			success:function(data){
				loadData=data.result;
				$("#roleNameThree").datagrid({
					loadMsg:'数据载入中........',
					//fit:true,
					fitColumns:true,
					singleSelect:true,
					width:200,
					onDblClickRow:clickRowName,
					onOpen:bind,
					sortOrder:"desc",
					remoteSort:false,
					columns:[[
					          {field:'name',title:'名称',width:100,align:'left',sortable:true,editor:{
					        	  type:"text",
					        	  options:{}
					          }}
					]]
				});
				
				$("#roleNameThree").datagrid("loadData",loadData);
				function clickRowName(){
					$("input:checkbox").removeAttr("checked");
					var row = $("#roleNameThree").datagrid("getSelected"); 
					var seledct = row["serverGroup"];
					var serverType = seledct["1"];
					for (var i = 0; i < serverType.length; i++){
						var serverTypeOne = serverType[i];
						var selectServer = $("#zone_id_"+serverTypeOne+"").val();
						if(serverTypeOne == 1){
							$("input[name='zonesName']:checkbox").each(function(){ 
					              $(this).attr("checked", true);  
					        });
							$("#zone_id_"+serverTypeOne+"").attr("checked", "checked");  
					        
						}else if(serverTypeOne == 2){
							$("input[name='zonesNameAu']:checkbox").each(function(){ 
					              $(this).attr("checked", true);  
					        });
							$("#zone_id_"+serverTypeOne+"").attr("checked", "checked"); 
						}else{
							$("#zone_id_"+serverTypeOne+"").attr("checked", "checked"); 
						}
					}
					window.console.log(row);
				}
			}
		});
	}	
	
	function shownNameFour(){
		GMTool.ajax({
			url:"get_all_role_init",
			dataType:"json",
			type:"get",
			success:function(data){
				loadData=data.result;
				$("#roleNameFour").datagrid({
					loadMsg:'数据载入中........',
					//fit:true,
					fitColumns:true,
					singleSelect:true,
					width:200,
					onDblClickRow:clickRowName,
					onOpen:bind,
					sortOrder:"desc",
					remoteSort:false,
					columns:[[
					          {field:'name',title:'名称',width:100,align:'left',sortable:true,editor:{
					        	  type:"text",
					        	  options:{}
					          }}
					]]
				});
				
				$("#roleNameFour").datagrid("loadData",loadData);
				function clickRowName(){
					$("input:checkbox").removeAttr("checked");
					var row = $("#roleNameFour").datagrid("getSelected");
					var rowQuery = row["queryConfig"];
					for(var i =0;i<rowQuery.length;i++){
						var queyId = rowQuery[i];
						$("input:checkbox[name='queryName']").each(function(){
							 var selectVal = $(this).val();
							 if(queyId == selectVal){
								 $(this).attr('checked','checked');
							 }
						  });
					}
				}
			}
		});
	}
	
	
	function showServerName(){
		GMTool.ajax({
			url:"showServerName",
			dataType:"json",
			type:"post",
			success:function(data){
				loadDataZones=data.zones;
				loadDataGameServer = data.gameServer;
				for(var i = 0; i< loadDataZones.length; i++){
					var zonesName = loadDataZones[i]["name"];
					var id = loadDataZones[i]["zone_id"]; 
					var content = '<input type="checkbox" id = "zone_id_'+id+'"name="zonesNametype" value = "'+id+'"><label style="display:inline-block; width:200px">'+zonesName+'</label>';
					$("#serverTypeZones").append(content);
					if(zonesName.trim() =="正式"){
						var contentTitle ='<span style="font-weight:bold;font-size:large;padding-left:100px;" >zone名称:'+zonesName+'</span>'
						$("#zonName").append(contentTitle);
					}else if(zonesName.trim() =="审核区"){
						var contentTitle ='<span style="font-weight:bold;font-size:large;padding-left:100px;" >zone名称:'+zonesName+'</span>'
						$("#zonAuditName").append(contentTitle);
					}
				}
				for(var i = 0; i< loadDataGameServer.length; i++){
					var zonesName = loadDataGameServer[i]["name"];
					var id = loadDataGameServer[i]["server_id"]; 
					if(zonesName.trim() == "审核服"){
						var content = '<div id = "server'+id+'" style = "float:left;margin-right:15px;"><input type="checkbox" name="zonesNameAu" value = "'+id+'"><label style="display:inline-block; width:150px">'+zonesName+'</label></div>';
						$("#zoneNameAudit").append(content);
					}else{
						var content = '<div id = "server'+id+'" style = "float:left;margin-right:15px;"><input type="checkbox" name="zonesName" value = "'+id+'"><label style="display:inline-block; width:150px">'+zonesName+'</label></div>';
						$("#zoneNameOfficial").append(content);
					}
					
				}
				$("#zone_id_1").click(function() { 
					if (this.checked){  
				        $("input[name='zonesName']:checkbox").each(function(){ 
				              $(this).attr("checked", true);  
				        });
				    } else {   
				        $("input[name='zonesName']:checkbox").each(function() {   
				              $(this).attr("checked", false);  
				        });
				    }  
				});
				$("#zone_id_2").click(function() { 
					if (this.checked){  
				        $("input[name='zonesNameAu']:checkbox").each(function(){ 
				              $(this).attr("checked", true);  
				        });
				    } else {   
				        $("input[name='zonesNameAu']:checkbox").each(function() {   
				              $(this).attr("checked", false);  
				        });
				    }  
				});
				
				$("input[name='zonesName']:checkbox").click(function() { 
					if (this.checked){  
				       
				    } else {   
				    	$("#zone_id_1").attr("checked",false);
				    }  
				});
				$("input[name='zonesNameAu']:checkbox").click(function() { 
					if (this.checked){  
				       
				    } else {   
				    	$("#zone_id_2").attr("checked",false);
				    }  
				});
			},
			error:function(){
				alert("糟糕，数据出现错误。");
			}
		});
	}
	
	
	
	
	
	
	
	/**
	 * 显示页面
	 */
	function showPage(){
		GMTool.ajax({
			url:"getpage",
			dataType:"json",
			type:"post",
			success:function(data){
				loadData=data.result;
				$('#tta').datagrid("loadData",loadData);
			},
			error:function(){
				alert("糟糕，数据出现错误。");
			}
		});
	}
	
	function endEditing(){
		if (editIndex == undefined){return true}
		if ($(".table-content").datagrid('validateRow', editIndex)){
//			var ed = $table.datagrid('getEditor', {
//						index:editIndex,
//						field:'id'
//							});
			$(".table-content").datagrid('endEdit', editIndex);
			editIndex = undefined;
			return true;
		} else {
			return false;
		}
	}
	function clickRow(index){
		if (editIndex != index){
			if (endEditing()){
				$(".table-content").datagrid('selectRow', index).datagrid('beginEdit', index);
				editIndex = index;
			} else {
				$(".table-content").datagrid('selectRow', editIndex);
			}
		}
	}
	function append(){
		if (endEditing()){
			$(".table-content").datagrid('appendRow',{status:'P'});
			editIndex = $table.datagrid('getRows').length-1;
			$(".table-content").datagrid('selectRow', editIndex)
					.datagrid('beginEdit', editIndex);
		}
	}
	function remove(){
		var  row=$(".table-content").datagrid("getSelected");
		var id=row["id"];
		var index=$(".table-content").datagrid("getRowIndex",row);
		if (index==null||index==undefined){
			alert("获取行标失败");
			return
			}
		if(confirm("确认是否删除")){
			GMTool.ajax({
				url:"deleteRole",
				dataType:"json",
				data:{
					"record_id":id,
					"user_name":GMTool.user.name
					},
				success:function(data){
					alert("删除成功");
					if(!data.success){ 
						alert("删除失败");
						return;
						}
				$(".table-content").datagrid('cancelEdit', index).datagrid('deleteRow', index);
				editIndex = undefined;
			}});
		}
		
	}
	function accept(){
		if (endEditing()){
			var rows = $(".table-content").datagrid('getChanges'); 
			var rowsSelect = $(".table-content").datagrid('getSelected');
			var name = rowsSelect["name"];
			var id = rowsSelect["id"];
			var reg=/^[0-9]+.?[0-9]*$/;
			for(var i=0;i<rows.length;i++){
				rows[i].id = ""+rows[i].id;
				rows[i].name = ""+rows[i].name;
				rows[i].category = ""+rows[i].category;
				rows[i].clazz = ""+rows[i].clazz;
				rows[i].description = ""+rows[i].description;
				var s = rows[i];
			}	
			GMTool.ajax({ 
				url:"updateRole",
				dataType:"json", 
				data:{
					list:JSON.stringify(rows),
					selectList:name,
					id:id
					}, 
				success:function(data){
					if(data.result == "添加成功"){
						alert("添加成功");
					}else if (data.result == "修改成功"){
						alert("修改成功");
					}
					if(!data.success){ 
						alert("修改失败");
						return;
						}
					$table.datagrid('acceptChanges');
				}
			});
		}else{
			alert("没有发现修改项");
		}
	}
	function reject(){
		$(".table-content").datagrid('rejectChanges');
		editIndex = undefined;
	}
	function getChanges(){
		var rows = $(".table-content").datagrid('getChanges');
		alert(rows.length+' rows are changed!');
	}
	function ShowDiv() {
		$("#loading").show();
		}
	function HiddenDiv() {
		$("#loading").hide();
		}
})()