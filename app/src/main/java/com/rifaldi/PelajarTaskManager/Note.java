package com.rifaldi.PelajarTaskManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;

public class Note implements Serializable {
    private String id;
    private String title;
    private String content;
    private String priority;
    private boolean isStarred;
    private String reminder;

    public Note(String id, String title, String content, String priority, boolean isStarred, String reminder) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.priority = priority;
        this.isStarred = isStarred;
        this.reminder = reminder;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public boolean isStarred() {
        return isStarred;
    }

    public void setStarred(boolean starred) {
        isStarred = starred;
    }

    public String getReminder() {
        return reminder;
    }

    public void setReminder(String reminder) {
        this.reminder = reminder;
    }

    public String toJson() {
        JSONObject obj = new JSONObject();
        try {
            obj.put("id", id);
            obj.put("title", title);
            obj.put("content", content);
            obj.put("priority", priority);
            obj.put("isStarred", isStarred);
            obj.put("reminder", reminder);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return obj.toString();
    }

    public static Note fromJson(String jsonStr) {
        try {
            JSONObject obj = new JSONObject(jsonStr);
            return new Note(
                obj.getString("id"),
                obj.getString("title"),
                obj.getString("content"),
                obj.getString("priority"),
                obj.getBoolean("isStarred"),
                obj.getString("reminder")
            );
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }
}
