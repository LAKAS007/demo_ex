package com.store.model;

public class User {
    private final int id;
    private final String login;
    private final String fullName;
    private final int roleId;
    private final String roleName;

    public User(int id, String login, String fullName, int roleId, String roleName) {
        this.id = id;
        this.login = login;
        this.fullName = fullName;
        this.roleId = roleId;
        this.roleName = roleName;
    }

    public int getId() { return id; }
    public String getLogin() { return login; }
    public String getFullName() { return fullName; }
    public int getRoleId() { return roleId; }
    public String getRoleName() { return roleName; }

    public boolean isAdmin()   { return roleId == 1; }
    public boolean isManager() { return roleId == 2; }
    public boolean isClient()  { return roleId == 3; }
}
