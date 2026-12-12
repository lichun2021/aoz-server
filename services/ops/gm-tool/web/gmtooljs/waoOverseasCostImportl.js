(function(){
	var editIndex = undefined;
	var $main=$("#gmtool-seasData");
	var $table=$main.children(".table-content");
	var $combox=null;
	var $searchInput=null;
	var loadData=null;

	
	
	$("#booten").click(function uploadExcel(){
		$("#uploadExcel").form('submit'); 
	});
	$("#uploadExcel").form({  
        type : 'post',  
        url : 'uploadtoWaoOverseasCost',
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

})()