package com.loadtrackpro.util;

import java.util.ArrayList;
import java.util.List;

public class SessionManager {
    private static SessionManager instance;
    private int userId;
    private String username, fullName, role;
    private List<String> activePlatforms = new ArrayList<>();
    private boolean darkMode = true;
  // Add these to your SessionManager class
private String currentWallet = "MARIBANK"; // Default
public String getCurrentWallet() { return currentWallet; }
public void setCurrentWallet(String wallet) { this.currentWallet = wallet; }

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public void login(int userId, String username, String fullName, String role) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public void logout() {
        userId = 0; username = null; fullName = null; role = null;
    }

    public int     getUserId()   { return userId; }
    public String  getUsername() { return username; }
    public String  getFullName() { return fullName; }
    public String  getRole()     { return role; }
    public boolean isLoggedIn()  { return username != null; }

    public void         setActivePlatforms(List<String> p) { activePlatforms = p; }
    public List<String> getActivePlatforms()               { return activePlatforms; }
    public boolean      hasPlatform(String p)              { return activePlatforms.contains(p); }
    public boolean      isFirstLaunch()                    { return activePlatforms.isEmpty(); }

    public boolean isDarkMode()              { return darkMode; }
    public void    setDarkMode(boolean dark) { darkMode = dark; }
    public void    toggleTheme()             { darkMode = !darkMode; }
}
