(function(){
	var editIndex = undefined;
	var $main=$("#gmtool-seasData");
	var $table=$main.children(".table-content");
	var $combox=null;
	var $searchInput=null;
	var loadData=null;
	$table.datagrid({
		loadMsg:'数据载入中........',
		fit:true,
		fitColumns:true,
		singleSelect:true,
		onDblClickRow:clickRow,
		onOpen:bind,
		sortOrder:"desc",
		remoteSort:false,
		columns:[[
		         // {field:'id',title:'id',width:100,align:'center',sortable:true},
		          {field:'name',title:'页面名称',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          //{field:'category',title:'类别',width:100,align:'center',sortable:true},
		          {field:'category',title:'类别',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'clazz',title:'类路径',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'description',title:'描述',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }}
		]],
		toolbar:'#gmtool-seasData .tb'
	});
	laod();
	
	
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
		$combox=$tb.children(".searchType");
		$searchInput=$tb.children(".searchInput");
		$combox.combobox({
			height:25,
			width:75
		});
	}
	//筛选
	function search(){
		var type=$combox.combobox("getValue");
		var value=$searchInput.val();
		var ids=[];
		if(!value){
			$table.datagrid("loadData",loadData);return;
		}
		if("0"===type){
			var arr=value.split(",");
			for(var i=0;i<arr.length;i++){
				var idstr=arr[i];
				if(idstr.indexOf("-")!=-1){
					var arr2=idstr.split("-");
					var m0=arr2[0];
					var m1=arr2[1];
					var max=(+m1)>(+m0)?(+m1):(+m0);
					var min=(+m1)>(+m0)?(+m0):(+m1);
					for(var j=min;j<=max;j++){
						ids.push(j);
					}
					continue;
				}
				ids.push(+idstr);
			}
			var data=$.grep(loadData, function(ele,index){
				if($.inArray(ele.id,ids)!=-1){
					return true;
				}	
				return false;
			});
			$table.datagrid("loadData",data);
		}else if("2"===type){
			var data=$.grep(loadData, function(ele,index){
				if(ele.platform===value){
					return true;
				}	
				return false;
			});
			$table.datagrid("loadData",data);
		}else if("4"===type){
			var data=$.grep(loadData, function(ele,index){
				if(ele.date_str===value){
					return true;
				}	
				return false;
			});
			$table.datagrid("loadData",data);
		}
	}
	function laod(){
		GMTool.ajax({
			url:"getpage",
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
		if (editIndex == undefined){return true}
		if ($table.datagrid('validateRow', editIndex)){
//			var ed = $table.datagrid('getEditor', {
//						index:editIndex,
//						field:'id'
//							});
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
				$table.datagrid('selectRow', index).datagrid('beginEdit', index);
				editIndex = index;
			} else {
				$table.datagrid('selectRow', editIndex);
			}
		}
	}
	function append(){
		if (endEditing()){
			$table.datagrid('appendRow',{status:'P'});
			editIndex = $table.datagrid('getRows').length-1;
			$table.datagrid('selectRow', editIndex)
					.datagrid('beginEdit', editIndex);
		}
	}
	function remove(){
		var  row=$table.datagrid("getSelected");
		var id=row["id"];
		var index=$table.datagrid("getRowIndex",row);
		if (index==null||index==undefined){
			alert("获取行标失败");
			return
			}
		if(confirm("确认是否删除")){
			GMTool.ajax({
				url:"deletePage",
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
				$table.datagrid('cancelEdit', index).datagrid('deleteRow', index);
				editIndex = undefined;
			}});
		}
		
	}
	function accept(){
		if (endEditing()){
			var rows = $table.datagrid('getChanges'); 
			var rowsSelect = $table.datagrid('getSelected');
			window.console.log("更改的数据" + JSON.stringify(rows));
			window.console.log("选择的数据" + JSON.stringify(rowsSelect));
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
				url:"updatePage",
				dataType:"json", 
				data:{
					records:JSON.stringify(rows)
					}, 
				success:function(data){
					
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
		$table.datagrid('rejectChanges');
		editIndex = undefined;
	}
	function getChanges(){
		var rows = $table.datagrid('getChanges');
		alert(rows.length+' rows are changed!');
	}
})()