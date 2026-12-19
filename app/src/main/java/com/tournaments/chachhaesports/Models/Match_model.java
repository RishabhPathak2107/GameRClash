package com.tournaments.chachhaesports.Models;

import com.google.firebase.database.DataSnapshot;

public class Match_model {

    private String matchid;
    private String title;
    private String type;
    private String map;
    private String entryfee;
    private String date;
    private String prizepool;
    private String perkill;
    private String totalPrize;
    private String cUser;
    private String tUser;
    private String image;
    private String category;
    private String roomId;
    private String roomPass;
    private String joinCode;
    private String codeLink;

    public Match_model() {
        // Required empty constructor for Firebase
    }

    public static Match_model fromSnapshot(DataSnapshot snap) {
        Match_model model = new Match_model();
        if (!snap.exists()) return null;
        model.matchid = snap.getKey();
        model.title = parseString(snap.child("title").getValue());
        model.type = parseString(snap.child("type").getValue());
        model.map = parseString(snap.child("map").getValue());
        model.entryfee = parseString(snap.child("entryfee").getValue());
        model.date = parseString(snap.child("date").getValue());
        model.prizepool = parseString(snap.child("prizepool").getValue());
        model.perkill = parseString(snap.child("perkill").getValue());
        model.totalPrize = parseString(snap.child("totalPrize").getValue());
        model.cUser = parseString(snap.child("cUser").getValue());
        model.tUser = parseString(snap.child("tUser").getValue());
        model.image = parseString(snap.child("image").getValue());
        model.category = parseString(snap.child("category").getValue());
        model.roomId = parseString(snap.child("roomId").getValue());
        model.roomPass = parseString(snap.child("roomPass").getValue());
        model.joinCode = parseString(snap.child("joinCode").getValue());
        model.codeLink = parseString(snap.child("codeLink").getValue());
        return model;
    }

    private static String parseString(Object val) {
        if (val == null) return "";
        return String.valueOf(val);
    }

    public String getJoinCode() {
        return joinCode != null ? joinCode : "";
    }
    public void setJoinCode(String joinCode) {
        this.joinCode = joinCode;
    }

    public String getCodeLink() {
        return codeLink != null ? codeLink : "";
    }
    public void setCodeLink(String codeLink) {
        this.codeLink = codeLink;
    }

    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getcUser() {
        return cUser;
    }

    public void setcUser(String cUser) {
        this.cUser = cUser;
    }

    public String gettUser() {
        return tUser;
    }

    public void settUser(String tUser) {
        this.tUser = tUser;
    }

    public String getMatchid() {
        return matchid;
    }

    public void setMatchid(String matchid) {
        this.matchid = matchid;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMap() {
        return map;
    }

    public void setMap(String map) {
        this.map = map;
    }

    public String getEntryfee() {
        return entryfee;
    }

    public void setEntryfee(String entryfee) {
        this.entryfee = entryfee;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getPrizepool() {
        return prizepool;
    }

    public void setPrizepool(String prizepool) {
        this.prizepool = prizepool;
    }

    public String getPerkill() {
        return perkill;
    }

    public void setPerkill(String perkill) {
        this.perkill = perkill;
    }

    public String getTotalPrize() {
        return totalPrize;
    }

    public void setTotalPrize(String totalPrize) {
        this.totalPrize = totalPrize;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getRoomPass() {
        return roomPass;
    }

    public void setRoomPass(String roomPass) {
        this.roomPass = roomPass;
    }
}
