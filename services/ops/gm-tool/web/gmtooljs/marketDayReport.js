(function(){
	
	var editIndex = undefined;
	var $main=$("#gmtool-marketDayReport");
	var $table=$main.children(".table-content");
	var $combox=null;
	var $searchInput=null;
	var loadData=null;
	
	$table.datagrid({
		
		loadMsg:'数据载入中........',	//当从远程站点加载数据的时候，显示的提示信息
		fit:true,
		fitColumns:true,	//设置为 true，则会自动扩大或缩小列的尺寸以适应网格的宽度并且防止水平滚动。
		singleSelect:true,	//设置为 true，则只允许选中一行。
		onDblClickRow:clickRow,	//当用户双击一行时触发，参数包括：
		onOpen:bind,
		sortName:"platform",	//定义可以排序的列
		sortOrder:"desc",	//定义列的排序顺序，只能用 'asc' 或 'desc'。
		remoteSort:false,	//	定义是否从服务器排序数据。
		columns:[[
		          {field:'platform',title:'platform',width:100,align:'center',sortable:true},
		          {field:'media_source',title:'media_source',width:100,align:'center',sortable:true, formatter: function(value,row,index){
	        	        return '<a style="color:blue" target="_blank" href="/api/getdataMarket2?platform='+row.platform+'&media_source='+row.media_source+'&install_date_utc8='+row.install_date_utc8+'">'+row.media_source+'</a>'}},
		          {field:'install_date_utc8',title:'install_date_utc8',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'installs',title:'installs',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'cost',title:'cost',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'CPI',title:'CPI',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'lv5_installs',title:'lv5_installs',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'lv5%',title:'lv5',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'lv10_installs',title:'lv10_installs',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'lv10%',title:'lv10',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'pay_device_count',title:'pay_device_count',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'pay_rate',title:'pay_rate',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'total_currency',title:'total_currency',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'ARPU',title:'ARPU',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'r1',title:'r1',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'r3',title:'r3',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'r5',title:'r5',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'r7',title:'r7',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'r14',title:'r14',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'r30',title:'r30',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'c1',title:'c1',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'c3',title:'c3',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'c5',title:'c5',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'c7',title:'c7',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'c14',title:'c14',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }},
		          {field:'c30',title:'c30',width:100,align:'center',sortable:true,editor:{
		        	  type:"text",
		        	  options:{}
		          }}
		]],
		toolbar:'#gmtool-marketDayReport .tb'
	});
	getRealPath();
	/**
	 * 定义表头的各种按钮的工作
	 */
	function bind(){
		var $main=$("#gmtool-marketDayReport");
		var $tb=$main.children(".tb");
		$tb.children('.search').click(function(){search();});
		$combox=$tb.children(".searchType");
		$searchInput=$tb.children(".searchInput");
		$combox.combobox({
			height:25,
			width:75
		});
	}
	//获取绝对路径
	function getRealPath(){

        var localObj = window.location;
        var contextPath = localObj.pathname.split("/")[1];
        var basePath = localObj.protocol + "//" + localObj.host + "/"+ contextPath;

         return basePath ;
         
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
		var startTime =formateTime($("#startTime").val());
		var endTime = formateTime($("#endTime").val()); 
		if(startTime == "" || startTime == null){
			alert("请输入开始时间");
			return;
		}
		if(endTime == "" || endTime == null){
			alert("请输入时间");
			return;
		}
		GMTool.ajax({
			async: true,
			beforeSend: function () {
			    ShowDiv();
			},
			complete: function () {
			    HiddenDiv();
			},
			url:"getdataMarket",
			data:{
				startTime:startTime ,
				endTime:endTime
				},
			dataType:"json",
			type:"post",
			success:function(data){
				loadData=data.result;
				//dataJson = JSON.parse(loadData)
				$table.datagrid("loadData",loadData)
				$.parser.parse($table.parent());
				$table.datagrid("resize",{
					height:$("#gmtool-marketDayReport").height()
				});
			}
		});
	}
	
	
	
	
	function clickRow(index){
		if (editIndex != index	){
			if (endEditing()){
				$table.datagrid('selectRow', index)
						.datagrid('beginEdit', index);
				editIndex = index;
			} else {
				$table.datagrid('selectRow', editIndex);
			}
		}
	}
	function ShowDiv() {
		$("#loading").show();
		}
	function HiddenDiv() {
		$("#loading").hide();
		}

	
	 

})()