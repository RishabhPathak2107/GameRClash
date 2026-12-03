package com.tournaments.chachhaesports.Models;

public class LeaderboardModel {
    String fname, lname, username, profile, profileImg;
    int total_coins;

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

    public String getName() {
        String f = fname != null ? fname : "";
        String l = lname != null ? lname : "";
        String full = (f + " " + l).trim();
        return full.isEmpty() ? (username != null ? username : "User") : full;
    }
}
