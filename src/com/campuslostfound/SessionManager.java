package com.campuslostfound;

// Static utility class — shared login state across the whole app.
// Singleton pattern in spirit: one shared loggedInUser, no object instances needed.
// Encapsulation (Week 2): private field, accessed only through public methods.
public class SessionManager {
    private static String loggedInUser = null;

    public static void setUser(String username) { loggedInUser = username; }
    public static String getUser()              { return loggedInUser; }
    public static void logout()                 { loggedInUser = null; }
}
