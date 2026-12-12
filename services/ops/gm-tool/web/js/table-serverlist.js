$.getJSON("api/get_server_list", function(data) {
	data=$.parseJSON( data.result);
	var arr = data.result[0];
	var games = arr.game_servers;
	for(var i = 0; i < games.length; i++) {
		var tr1 = $("<tr></tr>");
		var name = $("<td rowspan='3'class='server_name'></td>");
		var url = $("<td colspan='8' class='url'></td>");
		name.text(games[i].name);
		url.text(games[i].url);
		tr1.append(name).append(url);

		var tr2 = $("<tr></tr>");

		var type = $("<td></td>");
		type.text("type");

		var dataUrl = $("<td></td>");
		dataUrl.text("data_db_url");

		var dataUser = $("<td></td>");
		dataUser.text("data_db_user");

		var dataPassword = $("<td></td>");
		dataPassword.text("data_db_password");

		var logUrl = $("<td></td>");
		logUrl.text("log_db_url");

		var logUser = $("<td></td>");
		logUser.text("log_db_user");

		var logPassword = $("<td></td>");
		logPassword.text("log_db_password");
		tr2.append(type).append(dataUrl).append(dataUser).append(dataPassword).append(logUrl).append(logUser).append(logPassword);

		var tr3 = $("<tr></tr>");

		var td1 = $("<td></td>");
		td1.text(games[i].type);

		var td2 = $("<td class='link'></td>");
		td2.text(games[i].data_db_url);

		var td3 = $("<td></td>");
		td3.text(games[i].data_db_user);

		var td4 = $("<td></td>");
		td4.text(games[i].data_db_password);

		var td5 = $("<td class='link'></td>");
		td5.text(games[i].log_db_url);

		var td6 = $("<td></td>");
		td6.text(games[i].log_db_user);

		var td7 = $("<td></td>");
		td7.text(games[i].log_db_password);
		tr3.append(td1).append(td2).append(td3).append(td4).append(td5).append(td6).append(td7);

		$(".game_table").append(tr1).append(tr2).append(tr3);
	}

	var activity = arr.activity_server;
	var alliancewar = arr.alliancewar_servers;
	var champion = arr.champion_servers;
	var icon = arr.icon_server;
	var kingdomwar = arr.kingdomwar_servers;
	var legend_war = arr.legend_war_servers;
	var payment = arr.payment_server;
	var sso = arr.sso_server;

	var creatkey = function() {
		var tr22 = $("<tr></tr>");
		var names = $("<td></td>");
		names.text("name");

		var id = $("<td></td>");
		id.text("id");

		var data_db_url = $("<td></td>");
		data_db_url.text("data_db_url.");

		var data_db_user = $("<td></td>");
		data_db_user.text("data_db_user");

		var data_db_password = $("<td></td>");
		data_db_password.text("data_db_password");

		var log_db_url = $("<td></td>");
		log_db_url.text("log_db_url");

		var log_db_user = $("<td></td>");
		log_db_user.text("log_db_user");

		var log_db_password = $("<td></td>");
		log_db_password.text("log_db_password");
		tr22.append(names).append(id).append(data_db_url).append(data_db_user).append(data_db_password).append(log_db_url).append(log_db_user).append(log_db_password);
		return tr22;
	}

	var addVelueCell = function(server) {
		var tr33 = $("<tr></tr>");
		var td_a = $("<td></td>");
		td_a.text(server.name);

		var td_b = $("<td></td>");
		if(server.id == undefined) {
			td_b.text("null");
		} else {
			td_b.text(server.id);
		}

		var td_c = $("<td class='link'></td>");
		td_c.text(server.data_db_url);

		var td_d = $("<td></td>");
		td_d.text(server.data_db_user);

		var td_e = $("<td></td>");
		td_e.text(server.data_db_password);

		var td_f = $("<td class='link'></td>");
		if(server.log_db_url == undefined) {
			td_f.text("null");
		} else {
			td_f.text(server.log_db_url);
		}

		var td_g = $("<td></td>");
		if(server.log_db_user == undefined) {
			td_g.text("null");
		} else {
			td_g.text(server.log_db_user);
		}

		var td_h = $("<td></td>");
		if(server.log_db_password == undefined) {
			td_h.text("null");
		} else {
			td_h.text(server.log_db_password);
		}

		tr33.append(td_a).append(td_b).append(td_c).append(td_d).append(td_e).append(td_f).append(td_g).append(td_h);
		return tr33;
	}

	var addTable = function(serverType, servers) {
		if(servers.constructor == Array || servers.length < 2) {
			var tr11 = $("<tr></tr>");
			var servers_type = $("<td class='server_type'></td>");
			servers_type.text(serverType);
			servers_type.attr("rowspan", (servers.length) * 3);

			var serverNumber = $("<td rowspan='3' class='server_number'></td>");
			serverNumber.text("servers1");

			var server_url = $("<td colspan='8' class='url'></td>");
			if(servers[0].url == "") {
				server_url.text("null");
			} else {
				server_url.text(servers[0].url);
			}
			tr11.append(servers_type).append(serverNumber).append(server_url);

			var tr22 = creatkey();

			var tr33 = addVelueCell(servers[0]);

			$(".type_table").append(tr11).append(tr22).append(tr33);

			for(var i = 1; i < servers.length; i++) {
				var tr_k = $("<tr></tr>");
				var serverNum = $("<td rowspan='3' class='server_number'></td>");
				serverNum.text("server" + (i + 1));
				var url = $("<td colspan='8' class='url'></td>");
				if(servers[i].url == "") {
					url.text("null");
				} else {
					url.text(servers[i].url);
				}

				tr_k.append(serverNum).append(url);
				var tr_o = creatkey();
				var tr_p = addVelueCell(servers[i]);
				$(".type_table").append(tr_k).append(tr_o).append(tr_p);
			}
		} else {
			var tr11 = $("<tr></tr>");
			var servers_type = $("<td class='server_type'></td>");
			servers_type.text(serverType);
			servers_type.attr("rowspan", "3");

			var serverNumber = $("<td rowspan='3' class='server_number'></td>");
			serverNumber.text("servers1");

			var server_url = $("<td colspan='8' class='url'></td>");
			if(servers.url == "") {
				server_url.text("null");
			} else {
				server_url.text(servers.url);
			}
			tr11.append(servers_type).append(serverNumber).append(server_url);

			var tr22 = creatkey();

			var tr33 = addVelueCell(servers);

			$(".type_table").append(tr11).append(tr22).append(tr33);

		}
	}

	addTable("activity_server", activity);
	addTable("alliancewar_servers", alliancewar);
	addTable("champion_servers", champion);
	addTable("icon_server", icon);
	addTable("kingdomwar_servers", kingdomwar);
	addTable("legend_war_servers", legend_war);
	addTable("payment_server", payment);
	addTable("sso_server", sso);
});

$("#type").click(function() {
	$(".game_table").hide();
	$(".type_table").show();
	$("#type").css({
		'background-color': 'white',
		'color': 'black',
		'border-color': 'black'
	});

	$("#games").css({
		'background-color': 'black',
		'color': 'white',
		'border-color': 'none'
	});
});

$("#games").click(function() {
	$(".game_table").show();
	$(".type_table").hide();
	$("#type").css({
		'background-color': 'black',
		'color': 'white',
		'border-color': 'none'
	});

	$("#games").css({
		'background-color': 'white',
		'color': 'black',
		'border-color': 'black'
	});
});