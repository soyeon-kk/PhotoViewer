package com.example.photoviewer;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public class PostItem {
    private int id;
    private String title;
    private String text;
    private String created_date;
    private String published_date;
    private String image;
    private String author;

    public PostItem(int id, String title, String text,
                    String created_date, String published_date,
                    String image, String author) {
        this.id = id;
        this.title = title != null ? title : "";
        this.text = text != null ? text : "";
        this.created_date = created_date != null ? created_date : "";
        this.published_date = published_date != null ? published_date : "";
        this.image = image != null ? image : "";
        this.author = author != null ? author : "AnonymousUser";
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getText() { return text; }

    /** created_date 또는 published_date 둘 중 하나 표시용 */
    public String getDate() {
        if (published_date != null && !published_date.isEmpty())
            return published_date;
        return created_date;
    }

    public String getImageUrl() { return image; }

    /** 정렬용 LocalDateTime 변환 */
    public LocalDateTime getCreatedDate() {
        try {
            return OffsetDateTime.parse(created_date).toLocalDateTime();
        } catch (Exception e1) {
            try {
                return LocalDateTime.parse(created_date.substring(0, 19),
                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
            } catch (Exception e2) {
                return LocalDateTime.MIN;
            }
        }
    }
}
