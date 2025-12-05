package ba.sum.fsre.fitness.models.request;

import com.google.gson.annotations.SerializedName;

public class ExcerciseRequest {

    private String name;
    private String description;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("user_id") // Dodano za RLS politiku
    private String userId;

    // === Konstruktor sa imageUrl i userId ===
    public ExcerciseRequest(String name, String description, String imageUrl, String userId) {
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.userId = userId;
    }

    // === GETTERS & SETTERS ===
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
