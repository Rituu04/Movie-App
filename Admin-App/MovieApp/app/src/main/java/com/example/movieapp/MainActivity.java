package com.example.movieapp;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.icu.util.ULocale;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.movieapp.Model.VideoUploadDetails;
//import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.commons.io.FilenameUtils;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
//import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.StorageTask;
//import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity  implements AdapterView.OnItemSelectedListener {

    Uri videoUri;
    TextView text_video_selected;
    String videoCategory;
    String videoTitle;
    String currentUid;
    StorageReference mStorageRef;
    StorageTask mUploadsTask;
    DatabaseReference referenceVideos;
    EditText video_description;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        text_video_selected = findViewById(R.id.textvideoselected);
        video_description = findViewById(R.id.movies_description);
        referenceVideos = FirebaseDatabase.getInstance().getReference().child("videos");
        mStorageRef = FirebaseStorage.getInstance().getReference().child("videos");

        Spinner spinner = findViewById(R.id.spinner);
        spinner.setOnItemSelectedListener(this);
        List<String> categories = new ArrayList<>();
        categories.add("Action");
        categories.add("Adventure");
        categories.add("Sports");
        categories.add("Romantic");
        categories.add("Comedy");

        ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(dataAdapter);
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

        videoCategory = adapterView.getItemAtPosition(i).toString();
        Toast.makeText(this, "selected: " + videoCategory, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {}

    /**
     * @noinspection deprecation
     */
    public void openvideoFiles(View view) {
        Intent intent = new Intent();
        intent.setType("video/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, 101);
    }

    /**
     * @noinspection deprecation, ReassignedVariable
     */
    @SuppressLint("Recycle")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101 && resultCode == RESULT_OK && data.getData() != null) {
                videoUri = data.getData();

                String path;
                Cursor cursor;
                int coloum_index_data;
                String[] projection = {MediaStore.MediaColumns.DATA, MediaStore.Video.Media.BUCKET_DISPLAY_NAME
                        , MediaStore.Video.Media._ID, MediaStore.Video.Thumbnails.DATA};
                final String orderby = MediaStore.Video.Media.DEFAULT_SORT_ORDER;
                cursor = MainActivity.this.getContentResolver().query(videoUri, projection, null,
                        null, orderby);
                coloum_index_data = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA);
                while (cursor.moveToNext()) {
                    path = cursor.getString(coloum_index_data);
                    videoTitle = FilenameUtils.getBaseName(path);

                }
                text_video_selected.setText(videoTitle);

        }
    }

    /**
     * @noinspection EqualsBetweenInconvertibleTypes
     */
    public void uploadFileToFirebase(View v) {
        if (text_video_selected.equals("no video selected")) {
            Toast.makeText(this, "please selected an video!", Toast.LENGTH_SHORT).show();
        } else {
            if (mUploadsTask != null && mUploadsTask.isInProgress()) {
                Toast.makeText(this, "Video uploads is all ready in progress..", Toast.LENGTH_SHORT).show();
            } else {
                uploadFiles();
            }
        }
    }

    /**
     * @noinspection deprecation
     */
    private void uploadFiles() {
        if (videoUri != null) {
            final ProgressDialog progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Video uploading.......");
            progressDialog.show();
            final StorageReference storageReference = mStorageRef.child(videoTitle);
            mUploadsTask = storageReference.putFile(videoUri).addOnSuccessListener
                    (taskSnapshot -> storageReference.getDownloadUrl().addOnSuccessListener(uri -> {
                        String video_url = uri.toString();

                        VideoUploadDetails videoUploadDetails = new VideoUploadDetails("", "", "",
                                video_url, videoTitle, video_description.getText().toString(), videoCategory);
                        String uploadsid = referenceVideos.push().getKey();
                        assert uploadsid != null;
                        referenceVideos.child(uploadsid).setValue(videoUploadDetails);
                        currentUid = uploadsid;
                        progressDialog.dismiss();
                        if (currentUid.equals(uploadsid)) {
                            startThumbnailsActivity();
                        }
                    })).addOnProgressListener(taskSnapshot -> {

                double progress = (100.0 * taskSnapshot.getBytesTransferred() / taskSnapshot.getTotalByteCount());
                progressDialog.setMessage("uploaded " + ((int) progress) + "%...");
            });
        } else {
            Toast.makeText(this, "No video selected to upload", Toast.LENGTH_SHORT).show();
        }
    }

    public void startThumbnailsActivity() {
        Intent in = new Intent(MainActivity.this, UploadThumbnailActivity.class);
        in.putExtra("currentUid", currentUid);
        in.putExtra("thumbnailsName", videoTitle);
        startActivity(in);
        Toast.makeText(this, "Video uploaded successfully upload video thumbnail", Toast.LENGTH_LONG).show();
    }
}