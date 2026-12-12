package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import akka.pattern.Patterns;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuildingOperation;
import com.camelgames.robot.fsm2.constant.Constant;
import com.camelgames.robot.fsm2.model.fsm.data.Reply;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import scala.concurrent.Await;
import scala.concurrent.Future;
import scala.concurrent.duration.Duration;

import java.io.File;
import java.io.FileInputStream;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class SysBuildingOperation extends SysCommand {

    public final Logger log = LoggerFactory.getLogger(this.getClass());

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(SysData sysData, ActorRef sysRef) {
        Map<Long, Future<Object>> futureMap = Maps.newHashMap();
        for (Map.Entry<Long, ActorRef> user : sysData.getUsers().entrySet()) {
            // sysData.addRequestCount(user.getKey(), 1);
            // user.getValue().tell(new UserBuildingOperation(), sysRef);
            futureMap.put(user.getKey(), Patterns.ask(user.getValue(), new UserBuildingOperation(), Constant.TIMEOUT.id()));
        }
        for (Map.Entry<Long, Future<Object>> future : futureMap.entrySet()) {
            try {
                log.info("ask SysBuildingOperation [" + UserBuildingOperation.class.getSimpleName() + "]");
                Reply reply = (Reply) Await.result(future.getValue(), Duration.create(Constant.TIMEOUT.id(), TimeUnit.SECONDS));
                sysData.setNextCommand(future.getKey(), reply.getExtraCommand());
                log.info("received SysBuildingOperation: " + reply.toString());
            } catch (Exception e) {

            }
        }
    }

    public Reply reply(String message, Class extraCommand) {
        return new Reply(this.getClass(), extraCommand, message);
    }

    public void loadParams() {
        FileInputStream file = null;
        Workbook workbook = null;
        try {
            file = new FileInputStream(new File("/params/自动升级主城.xlsx"));
            workbook = new XSSFWorkbook(file);
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                RPCBuildingOperation.Request request = new RPCBuildingOperation.Request();
                // name	level	gid	useMojo	upgradeCode	RpcAction	id	position	type	directComplete
                // 主城	2	16842755	false	101839	10002	113243	99	1	true
                String level = row.getCell(1).getStringCellValue();
                request.gid = Integer.parseInt(row.getCell(2).getStringCellValue());
                request.useMojo = row.getCell(3).getBooleanCellValue();
                request.upgradeCode = Long.parseLong(row.getCell(4).getStringCellValue());
                // request.RpcAction = row.getCell(5).getStringCellValue();
                request.id = Long.parseLong(row.getCell(6).getStringCellValue());
                request.position = Integer.parseInt(row.getCell(7).getStringCellValue());
                request.type = IdEnum.get(GameEnums.BuildingOperationType.class, Integer.parseInt(row.getCell(8).getStringCellValue()));
                request.directComplete = row.getCell(8).getBooleanCellValue();
            }
        } catch (Exception e) {
            System.err.println(e.toString());
        } finally {
            try {
                if (workbook != null) {
                    workbook.close();
                }
            } catch (Exception e) {
                System.err.println(e.toString());
            }
            try {
                if (file != null) {
                    file.close();
                }
            } catch (Exception e) {
                System.err.println(e.toString());
            }
        }
    }
}
