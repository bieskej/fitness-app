package ba.sum.fsre.fitness.repository;

import android.content.Context;

import java.util.List;

import ba.sum.fsre.fitness.api.SupabaseAPI;
import ba.sum.fsre.fitness.api.RetrofitClient;
import ba.sum.fsre.fitness.models.Excercise;
import ba.sum.fsre.fitness.models.request.ExcerciseRequest;
import ba.sum.fsre.fitness.utils.AuthManager;
import ba.sum.fsre.fitness.utils.Constants;
import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;

public class ExcerciseRepository {

    private final SupabaseAPI api = RetrofitClient.getInstance().getApi();
    private final AuthManager auth;

    public ExcerciseRepository(Context ctx) {
        auth = new AuthManager(ctx);
    }

    // === Helper za Bearer token ===
    private String bearer() {
        return "Bearer " + auth.getToken();
    }

    // === GET sve vježbe ===
    public Call<List<Excercise>> getAll() {
        return api.getAll(bearer());
    }

    // === CREATE vježba ===
    // CREATE
    public Call<List<Excercise>> create(String name, String desc, String imageUrl, String userId) {
        return api.createExcercise(bearer(), new ExcerciseRequest(name, desc, imageUrl, userId));
    }

    // UPDATE
    public Call<List<Excercise>> update(String id, String name, String desc, String imageUrl, String userId) {
        return api.updateExcercise(bearer(), "eq." + id, new ExcerciseRequest(name, desc, imageUrl, userId));
    }


    // === DELETE vježba ===
    public Call<Void> delete(String id) {
        return api.deleteExcercise(bearer(), "eq." + id);
    }

    // === UPLOAD slike ===
    public Call<ResponseBody> uploadImage(String filename, MultipartBody.Part filePart) {
        return api.uploadExerciseImage(bearer(), Constants.ANON_KEY, filename, filePart);
    }
}
