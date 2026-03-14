
package com.example.aiimagegenerator;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import com.bumptech.glide.Glide;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import okhttp3.*;

public class MainActivity extends AppCompatActivity {

    private EditText etPrompt;
    private Button btnGenerate;
    private ImageView ivResult;

    private final String apiKey = "YOUR_API_KEY"; // <-- Replace this with your key

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        etPrompt = findViewById(R.id.et_prompt);
        btnGenerate = findViewById(R.id.btn_generate);
        ivResult = findViewById(R.id.iv_result);

        btnGenerate.setOnClickListener(v -> {
            String prompt = etPrompt.getText().toString().trim();
            if (!prompt.isEmpty()) {
                generateImage(prompt);
            } else {
                Toast.makeText(this, "Please enter a prompt", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generateImage(String prompt) {
        CustomProgressDialog customProgressDialog = new CustomProgressDialog(this);
        customProgressDialog.show();

        OkHttpClient client = new OkHttpClient();

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("prompt", prompt);
            jsonBody.put("n", 1);
            jsonBody.put("size", "512x512");
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        RequestBody body = RequestBody.create(
            jsonBody.toString(), 
            MediaType.parse("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
            .url("https://api.openai.com/v1/images/generations")
            .post(body)
            .addHeader("Authorization", "Bearer " + apiKey)
            .addHeader("Content-Type", "application/json")
            .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                customProgressDialog.dismiss();
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                customProgressDialog.dismiss();
                if (response.isSuccessful()) {
                    try {
                        String resStr = response.body().string();
                        JSONObject json = new JSONObject(resStr);
                        JSONArray data = json.getJSONArray("data");
                        String imageUrl = data.getJSONObject(0).getString("url");

                        runOnUiThread(() -> {
                            Glide.with(MainActivity.this)
                                 .load(imageUrl)
                                 .into(ivResult);
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show());
                }
            }
        });
    }
}
