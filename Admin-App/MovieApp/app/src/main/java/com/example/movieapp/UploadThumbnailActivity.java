package com.example.movieapp;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
//import android.view.ScaleGestureDetector;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
//import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
//import androidx.core.graphics.Insets;
//import androidx.core.view.ViewCompat;
//import androidx.core.view.WindowInsetsCompat;
//
//import com.google.android.gms.tasks.OnFailureListener;
//import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
//import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.StorageTask;
//import com.google.firebase.storage.UploadTask;

import java.io.IOException;
import java.util.Objects;

public class UploadThumbnailActivity extends AppCompatActivity {

    Uri videothumburi;
    String thumbnail_url;
    ImageView thumbnail_image;
    StorageReference mStorageRefThumNails;
    DatabaseReference referenceVideos;
    TextView textSelected;
    RadioButton radioButtonLatest, radioButtonPopular, radioButtonNoType, radioButtonSlide;
    /** @noinspection rawtypes*/
    StorageTask mStorageTask;
    DatabaseReference UpdateDataRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_upload_thumbnail);


        textSelected = findViewById(R.id.textNoThumbnailSelected);
        thumbnail_image = findViewById(R.id.imageview);
        radioButtonLatest = findViewById(R.id.RadioLatestMovies);
        radioButtonPopular = findViewById(R.id.RadioBestPopularMovies);
        radioButtonNoType = findViewById(R.id.radioNoType);
        radioButtonSlide = findViewById(R.id.radioSlideMovies);
        mStorageRefThumNails = FirebaseStorage.getInstance().getReference().child("Video Thumbnails");
        referenceVideos = FirebaseDatabase.getInstance().getReference().child("videos");
        String currentUid = Objects.requireNonNull(getIntent().getExtras()).getString("currentUid");
        assert currentUid != null;
        UpdateDataRef = FirebaseDatabase.getInstance().getReference("videos").child(currentUid);

        radioButtonNoType.setOnClickListener(view -> {
            //String latestMovies = radioButtonNo type.getText().toString();
            UpdateDataRef.child("video_type").setValue("");
            UpdateDataRef.child("video_slide").setValue("");

            Toast.makeText(UploadThumbnailActivity.this, "selected: no type", Toast.LENGTH_SHORT).show();
        });

        radioButtonLatest.setOnClickListener(view -> {
         String latestMovies = radioButtonLatest.getText().toString();
            UpdateDataRef.child("video_type").setValue(latestMovies);
            UpdateDataRef.child("video_slide").setValue("");

            Toast.makeText(UploadThumbnailActivity.this, "selected: "+latestMovies , Toast.LENGTH_SHORT).show();
        });

        radioButtonPopular.setOnClickListener(view -> {
            String popularMovies = radioButtonPopular.getText().toString();
            UpdateDataRef.child("video_type").setValue(popularMovies);
            UpdateDataRef.child("video_slide").setValue("");

            Toast.makeText(UploadThumbnailActivity.this, "selected:"+popularMovies , Toast.LENGTH_SHORT).show();
        });

        radioButtonSlide.setOnClickListener(view -> {
            String slideMovies = radioButtonSlide.getText().toString();
            UpdateDataRef.child("video_slide").setValue(slideMovies);

            Toast.makeText(UploadThumbnailActivity.this, "selected:"+slideMovies , Toast.LENGTH_SHORT).show();
        });
        }

        /** @noinspection deprecation*/
        public void showimagechooser(View view) {
        Intent in = new Intent(Intent.ACTION_GET_CONTENT);
        in.setType("image/*");
        startActivityForResult(in, 102);
    }

    /** @noinspection CallToPrintStackTrace, deprecation */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 102 && resultCode == RESULT_OK) {
            assert data != null;
            if (data.getData() != null) {
                videothumburi = data.getData();

                    try {

                        String thumbname = getFileName(videothumburi);
                        textSelected.setText(thumbname);
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), videothumburi);
                        thumbnail_image.setImageBitmap(bitmap);

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
            }
        }
    }
    @SuppressLint("Range")
    private String getFileName (Uri uri){
        String result = null;
        if (Objects.equals(uri.getScheme(), "content")) {
            Cursor cursor = getContentResolver().query(uri, null, null, null, null);
           try {
               if (cursor != null && cursor.moveToFirst()){
                   result = cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME));

               }
           }finally {
               assert cursor != null;
               cursor.close();
           }
        }
        if (result == null){
            result = uri.getPath();
            assert result != null;
            int cut = result.lastIndexOf('/');
            if (cut != -1){
                result = result.substring(cut + 1);
            }

        }
        return result;
    }

    /** @noinspection deprecation*/
    private void uploadFiles(){
        if (videothumburi != null){
            ProgressDialog progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Wait uploading thumbnail ...");
            progressDialog.show();
            String video_title = Objects.requireNonNull(getIntent().getExtras()).getString("thumbnailsName");

            StorageReference sRef = mStorageRefThumNails.child(video_title + "." + getfileExtension(videothumburi));

            sRef.putFile(videothumburi).addOnSuccessListener(taskSnapshot -> sRef.getDownloadUrl().addOnSuccessListener(uri -> {

                thumbnail_url = uri.toString();
                UpdateDataRef.child("video_thumb").setValue(thumbnail_url);
                progressDialog.dismiss();
                Toast.makeText(UploadThumbnailActivity.this, "Files uploaded ",
                        Toast.LENGTH_SHORT).show();
            })).addOnFailureListener(e -> Toast.makeText(UploadThumbnailActivity.this,e.getMessage(),Toast.LENGTH_SHORT).show())
                    .addOnProgressListener(taskSnapshot -> {

                double progress =(100.0 * taskSnapshot.getBytesTransferred())/taskSnapshot.getTotalByteCount();
                progressDialog.setMessage("Uploaded "+((int) progress) + "% ...");
            });

        }
    }

    /** @noinspection EqualsBetweenInconvertibleTypes*/
    public void uploadfiletofirebase(View view){
        if (textSelected.equals("no_thumbnail_selected")){
            Toast.makeText(this,"First select an image",Toast.LENGTH_SHORT).show();
        }else {
            if (mStorageTask != null && mStorageTask.isInProgress()){
                Toast.makeText(this,"uploads is all ready in progress",Toast.LENGTH_SHORT).show();
            }else {
                uploadFiles();
            }
        }
    }

    public String getfileExtension(Uri uri) {
        ContentResolver cr = getContentResolver();
        MimeTypeMap mimeTypeMap = MimeTypeMap.getSingleton();
        return mimeTypeMap.getExtensionFromMimeType(cr.getType(uri));
    }
}