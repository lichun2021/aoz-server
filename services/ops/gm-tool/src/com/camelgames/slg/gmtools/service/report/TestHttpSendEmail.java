package com.camelgames.slg.gmtools.service.report;

public class TestHttpSendEmail {
    private String address;
    private String userForm;
    public TestHttpSendEmail(String address, String userForm) {
        this.address = address;
        this.userForm = userForm;
        // TODO Auto-generated constructor stub
    }
    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }
    public String getUserForm() {
        return userForm;
    }
    public void setUserForm(String userForm) {
        this.userForm = userForm;
    }
    
}
