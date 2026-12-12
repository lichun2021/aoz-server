package com.camelgames.slg.gmtools.bean.configs.authorize;

import java.util.List;

import com.camelgames.slg.gmtools.bean.configs.authorize.AuthorizeConfigManager.AuthorizeGroupConfig;

public class Role {
    int id;
    String name;
    List<Page> pages;
    AuthorizeGroupConfig authorizedWorkingGroup;
    List<Integer>reportSqlIds;

    public AuthorizeGroupConfig getAuthorizedWorkingGroup() {
        return authorizedWorkingGroup;
    }

    public void setAuthorizedWorkingGroup(AuthorizeGroupConfig authorizedWorkingGroup) {
        this.authorizedWorkingGroup = authorizedWorkingGroup;
    }

    List<Api> apis;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Page> getPages() {
        return pages;
    }

    public void setPages(List<Page> pages) {
        this.pages = pages;
    }

    public List<Api> getApis() {
        return apis;
    }

    public void setApis(List<Api> apis) {
        this.apis = apis;
    }

    public List<Integer> getReportSqlIds() {
        return reportSqlIds;
    }

    public void setReportSqlIds(List<Integer> reportSqlIds) {
        this.reportSqlIds = reportSqlIds;
    }

}
