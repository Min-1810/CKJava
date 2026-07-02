package org.example.client.service;

import org.example.shared.model.User;

public class ClientSession {
    private static User currentUser; private static String token;
    public static void setSession(String t,User u){token=t;currentUser=u;NetworkService.getInstance().setToken(t);}
    public static User getCurrentUser(){return currentUser;}
    public static String getToken(){return token;}
    public static boolean isAdmin(){return currentUser!=null&&currentUser.isAdmin();}
    public static void clear(){currentUser=null;token=null;}
}