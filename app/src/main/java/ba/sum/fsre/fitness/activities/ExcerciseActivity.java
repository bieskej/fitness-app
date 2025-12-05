package ba.sum.fsre.fitness.activities;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import org.apache.commons.io.IOUtils;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;

import ba.sum.fsre.fitness.R;
import ba.sum.fsre.fitness.models.Excercise;
import ba.sum.fsre.fitness.repository.ExcerciseRepository;
import ba.sum.fsre.fitness.utils.AuthManager;
import ba.sum.fsre.fitness.utils.Constants;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExcerciseActivity extends AppCompatActivity {

    Button addExcerciseButton, pickImageBtn;
    EditText excerciseNameEditText, excerciseDescriptionEditText;
    ImageView imagePreview;

    AuthManager authManager;
    ExcerciseRepository repository;

    private Uri selectedImageUri;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    imagePreview.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excercise);

        authManager = new AuthManager(this);
        repository = new ExcerciseRepository(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        addExcerciseButton = findViewById(R.id.addNewExcerciseBtn);
        excerciseNameEditText = findViewById(R.id.excerciseNameTxt);
        excerciseDescriptionEditText = findViewById(R.id.excerciseDescTxt);
        imagePreview = findViewById(R.id.imagePreview);
        pickImageBtn = findViewById(R.id.pickImageBtn);
    }

    private void setupListeners() {
        pickImageBtn.setOnClickListener(v -> checkPermissionAndPickImage());

        addExcerciseButton.setOnClickListener(v -> {
            String name = excerciseNameEditText.getText().toString().trim();
            String description = excerciseDescriptionEditText.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter exercise name", Toast.LENGTH_SHORT).show();
                return;
            }

            String userId = authManager.getUserId(); // dobije UID korisnika

            if (selectedImageUri != null) {
                uploadImageAndCreateExcercise(name, description, selectedImageUri, userId);
            } else {
                repository.create(name, description, "", userId)
                        .enqueue(defaultCreateCallback());
            }
        });
    }

    private void checkPermissionAndPickImage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 100);
                return;
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 100);
                return;
            }
        }
        pickImageLauncher.launch("image/*");
    }

    private void uploadImageAndCreateExcercise(String name, String description, Uri imageUri, String userId) {
        try {
            InputStream is = getContentResolver().openInputStream(imageUri);
            byte[] bytes = IOUtils.toByteArray(is);
            String mimeType = getContentResolver().getType(imageUri);
            RequestBody body = RequestBody.create(bytes, MediaType.parse(mimeType));

            String filename = UUID.randomUUID().toString() + ".jpg";
            MultipartBody.Part part = MultipartBody.Part.createFormData("file", filename, body);

            repository.uploadImage(filename, part).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (!response.isSuccessful()) {
                        Toast.makeText(ExcerciseActivity.this, "Upload failed", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String imageUrl = Constants.BASE_URL + "storage/v1/object/public/excercise-images/" + filename;

                    repository.create(name, description, imageUrl, userId)
                            .enqueue(defaultCreateCallback());
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Toast.makeText(ExcerciseActivity.this, "Upload failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error reading image", Toast.LENGTH_SHORT).show();
        }
    }

    private Callback<List<Excercise>> defaultCreateCallback() {
        return new Callback<List<Excercise>>() {
            @Override
            public void onResponse(Call<List<Excercise>> call, Response<List<Excercise>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Toast.makeText(ExcerciseActivity.this,
                            "Excercise added: " + response.body().get(0).getName(),
                            Toast.LENGTH_SHORT).show();

                    excerciseNameEditText.setText("");
                    excerciseDescriptionEditText.setText("");
                    imagePreview.setImageURI(null);
                    selectedImageUri = null;
                } else {
                    Toast.makeText(ExcerciseActivity.this, "Error creating excercise", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Excercise>> call, Throwable t) {
                Toast.makeText(ExcerciseActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
    }

}
