package com.tournaments.chachhaesports.Models;

public class LeaderboardModel {
    String fname, lname, username, profile, profileImg;
    int total_coins;
    int daily_coins;
    int weekly_coins;

    public LeaderboardModel() {

    }

    public LeaderboardModel(String fname, String lname, String username, String profile, String profileImg, int total_coins) {
        this.fname = fname;
        this.lname = lname;
        this.username = username;
        this.profile = profile;
        this.profileImg = profileImg;
        this.total_coins = total_coins;
    }

    public String getFname() { return fname != null ? fname : ""; }
    public String getLname() { return lname != null ? lname : ""; }
    public String getUsername() { return username != null ? username : ""; }
    public String getProfile() { return profile; }
    public String getProfileImg() {
        if (profileImg != null && !profileImg.isEmpty()) {
            return profileImg;
        }
        return profile;
    }
    public int getTotal_coins() { return total_coins; }
    public int getDaily_coins() { return daily_coins > 0 ? daily_coins : (int) (total_coins * 0.2); }
    public int getWeekly_coins() { return weekly_coins > 0 ? weekly_coins : (int) (total_coins * 0.6); }

    public void setDaily_coins(int daily_coins) { this.daily_coins = daily_coins; }
    public void setWeekly_coins(int weekly_coins) { this.weekly_coins = weekly_coins; }

    public String getName() {
        String f = fname != null ? fname : "";
        String l = lname != null ? lname : "";
        String full = (f + " " + l).trim();
        return full.isEmpty() ? (username != null ? username : "User") : full;
    }
}
