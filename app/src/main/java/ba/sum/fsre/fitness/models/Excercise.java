package ba.sum.fsre.fitness.models;

import com.google.gson.annotations.SerializedName;

public class Excercise {

    private String id;
    private String name;
    private String description;

    @SerializedName("muscle_group")
    private String muscleGroup;

    private String difficulty;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("created_at")
    private String createdAt;

    // Empty constructor za Retrofit/Gson
    public Excercise() {}

    public Excercise(String id, String name, String description, String muscleGroup,
                     String difficulty, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.muscleGroup = muscleGroup;
        this.difficulty = difficulty;
        this.imageUrl = imageUrl;
    }

    // === GETTERS ===
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getMuscleGroup() {
        return muscleGroup;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
