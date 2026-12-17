package com.tournaments.chachhaesports.Models;

public class MissionModel {
    private String missionId;
    private String title;
    private String description;
    private double rewardAmount;
    private int targetCount;
    private int currentProgress;
    private boolean isCompleted;
    private boolean isClaimed;

    public MissionModel() {
    }

    public MissionModel(String missionId, String title, String description, double rewardAmount, int targetCount, int currentProgress, boolean isCompleted, boolean isClaimed) {
        this.missionId = missionId;
        this.title = title;
        this.description = description;
        this.rewardAmount = rewardAmount;
        this.targetCount = targetCount;
        this.currentProgress = currentProgress;
        this.isCompleted = isCompleted;
        this.isClaimed = isClaimed;
    }

    public String getMissionId() { return missionId; }
    public void setMissionId(String missionId) { this.missionId = missionId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getRewardAmount() { return rewardAmount; }
    public void setRewardAmount(double rewardAmount) { this.rewardAmount = rewardAmount; }

    public int getTargetCount() { return targetCount; }
    public void setTargetCount(int targetCount) { this.targetCount = targetCount; }

    public int getCurrentProgress() { return currentProgress; }
    public void setCurrentProgress(int currentProgress) {
        this.currentProgress = Math.min(currentProgress, targetCount);
        this.isCompleted = this.currentProgress >= this.targetCount;
    }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public boolean isClaimed() { return isClaimed; }
    public void setClaimed(boolean claimed) { isClaimed = claimed; }
}
