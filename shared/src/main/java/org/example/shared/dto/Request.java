package org.example.shared.dto;

import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    private String action;   // e.g. "LOGIN", "GET_PRODUCTS", "ADD_PRODUCT"
    private Object data;     // payload object
    private String token;    // session token after login

    public Request() {}

    public Request(String action, Object data) {
        this.action = action;
        this.data = data;
    }

    public Request(String action, Object data, String token) {
        this.action = action;
        this.data = data;
        this.token = token;
    }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
