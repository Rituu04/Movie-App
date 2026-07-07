package com.example.movieappclient;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;


import com.example.movieappclient.Adapter.MovieShowAdapter;
import com.example.movieappclient.Adapter.SliderPagerAdapterNew;
import com.example.movieappclient.Model.GetVideoDetails;
import com.example.movieappclient.Model.MovieItemClickListenerNew;
import com.example.movieappclient.Model.SliderSide;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
//import java.util.Objects;
import java.util.ListIterator;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity implements MovieItemClickListenerNew, List<GetVideoDetails> {

    MovieShowAdapter movieShowAdapter;
    DatabaseReference mDatabasereference;
    private List<GetVideoDetails> uploads, uploadslistLatests, uploadsListPopular;
    private List<GetVideoDetails> actionsmovies, sportsmovies, comedymovies, romanticmovies, advanturemovies;
    private ViewPager sliderPager;
    private List<SliderSide> uploadsSlider;
    private TabLayout indicator, tabmoviesactions;
    private RecyclerView  moviesRvWeek,tab,MoviesRv;
    /** @noinspection deprecation*/
    ProgressDialog progressDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        getSupportActionBar().setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
        getSupportActionBar().setCustomView(R.layout.actionbar);



        progressDialog = new ProgressDialog(this);


        inViews();
        addAllMovies();
//        iniPopularMovies();
//        iniWeekMovies();
//        moviesViewTab();
    }


    private void addAllMovies(){

        uploads = new ArrayList<>();
        uploadslistLatests = new ArrayList<>();
        uploadsListPopular = new ArrayList<>();
        actionsmovies = new ArrayList<>();
        advanturemovies = new ArrayList<>();
        comedymovies = new ArrayList<>();
        sportsmovies = new ArrayList<>();
        romanticmovies = new ArrayList<>();
        uploadsSlider = new ArrayList<>();

        mDatabasereference = FirebaseDatabase.getInstance().getReference("videos");
        progressDialog.setMessage("loading...");
        progressDialog.show();

        mDatabasereference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                for(DataSnapshot postSnapshot : dataSnapshot.getChildren()){

                    GetVideoDetails upload = postSnapshot.getValue(GetVideoDetails.class);
                    SliderSide slide = postSnapshot.getValue(SliderSide.class);
                    if (upload.getVideo_type().equals("latest movies")){
                        uploadslistLatests.add(upload);
                    }

                    if (upload.getVideo_type().equals("Best popular Movies")){
                        uploadsListPopular.add(upload);
                    }

                    if (upload.getVideo_category().equals("Action")){
                        actionsmovies.add(upload);
                    }

                    if (upload.getVideo_category().equals("Adventure")){
                        advanturemovies.add(upload);
                    }

                    if (upload.getVideo_category().equals("Comedy")){
                        comedymovies.add(upload);
                    }

                    if (upload.getVideo_category().equals("Romantic")){
                        romanticmovies.add(upload);
                    }

                    if (upload.getVideo_category().equals("Sports")){
                        sportsmovies.add(upload);
                    }

                    if (upload.getVideo_slide().equals("Slide Movies")){
                        uploadsSlider.add(slide);
                    }

                    uploads.add(upload);
                }
                iniSlider();
                iniPopularMovies();
                iniWeekMovies();
                moviesViewTab();
                progressDialog.dismiss();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    private void iniSlider() {
        Log.d("TAG", "iniSlider: "+uploadsSlider);
        SliderPagerAdapterNew adapterNew = new SliderPagerAdapterNew(this, uploadsSlider);
        sliderPager.setAdapter(adapterNew);
        adapterNew.notifyDataSetChanged();
        // SetUp Timer
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new SliderTimer(),4000, 6000);
        indicator.setupWithViewPager(sliderPager,true);
    }

    private void iniWeekMovies(){

      movieShowAdapter = new MovieShowAdapter(this, uploadslistLatests, this);
      moviesRvWeek.setAdapter(movieShowAdapter);
      moviesRvWeek.setLayoutManager(new LinearLayoutManager(getApplicationContext(),
              LinearLayoutManager.HORIZONTAL,false));
      movieShowAdapter.notifyDataSetChanged();
    }


    private void iniPopularMovies(){
        Log.d("TAG", "iniPopularMovies: "+uploadsListPopular);
        movieShowAdapter = new MovieShowAdapter(this, uploadsListPopular, this);
        MoviesRv.setAdapter(movieShowAdapter);
        MoviesRv.setLayoutManager(new LinearLayoutManager(getApplicationContext(),
                LinearLayoutManager.HORIZONTAL,false));
        movieShowAdapter.notifyDataSetChanged();
    }

    private void moviesViewTab(){
        getActionMovies();
        tabmoviesactions.addTab(tabmoviesactions.newTab().setText("Action"));
        tabmoviesactions.addTab(tabmoviesactions.newTab().setText("Advanture"));
        tabmoviesactions.addTab(tabmoviesactions.newTab().setText("Comedy"));
        tabmoviesactions.addTab(tabmoviesactions.newTab().setText("Romantic"));
        tabmoviesactions.addTab(tabmoviesactions.newTab().setText("Sports"));
        tabmoviesactions.setTabGravity(TabLayout.GRAVITY_FILL);
        tabmoviesactions.setTabTextColors(ColorStateList.valueOf(Color.WHITE));

        tabmoviesactions.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {

                switch (tab.getPosition()){
                    case 0:
                        getActionMovies();
                        break;
                    case 1:
                        getAdventureMovies();
                        break;
                    case 2:
                        getComedyMovies();
                        break;
                    case 3:
                        getRomanticMovies();
                        break;
                    case 4:
                        getSportsMovies();
                        break;
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
    }

    private void inViews() {
        tabmoviesactions = findViewById(R.id.tabActionMovies);
        sliderPager = findViewById(R.id.slider_pager);
        indicator = findViewById(R.id.indicator);
        moviesRvWeek = findViewById(R.id.rv_movies_week);
        MoviesRv = findViewById(R.id.Rv_movies);
        tab = findViewById(R.id.tabrecyler);
    }

    @Override
    public void onMoviesClick(GetVideoDetails movie, ImageView imageView) {

        Intent in = new Intent(this, MoviesDetailsActivity.class);
        in.putExtra("title",movie.getVideo_name());
        in.putExtra("imgURL",movie.getVideo_thumb());
        in.putExtra("imgCover",movie.getVideo_thumb());
        in.putExtra("movieDetails",movie.getVideo_description());
        in.putExtra("moviesUrl",movie.getVideo_url());
        in.putExtra("moviesCategory",movie.getVideo_category());
        ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(MainActivity.this,
                imageView, "sharedName");
        startActivities(in, options.toBundle());
    }

    private void startActivities(Intent in, Bundle bundle) {}

    @Override
    public int size() {return 0;}

    @Override
    public boolean isEmpty() {return false;}

    @Override
    public boolean contains(@Nullable Object o) {return false;}

    @NonNull
    @Override
    public Iterator<GetVideoDetails> iterator() {
        return null;
    }

    @NonNull
    @Override
    public Object[] toArray() {
        return new Object[0];
    }

    @NonNull
    @Override
    public <T> T[] toArray(@NonNull T[] ts) {
        return null;
    }

    @Override
    public boolean add(GetVideoDetails getVideoDetails) {
        return false;
    }

    @Override
    public boolean remove(@Nullable Object o) {
        return false;
    }

    @Override
    public boolean containsAll(@NonNull Collection<?> collection) {
        return false;
    }

    @Override
    public boolean addAll(@NonNull Collection<? extends GetVideoDetails> collection) {
        return false;
    }

    @Override
    public boolean addAll(int i, @NonNull Collection<? extends GetVideoDetails> collection) {
        return false;
    }

    @Override
    public boolean removeAll(@NonNull Collection<?> collection) {
        return false;
    }

    @Override
    public boolean retainAll(@NonNull Collection<?> collection) {
        return false;
    }

    @Override
    public void clear() {}

    @Override
    public GetVideoDetails get(int i) {
        return null;
    }

    @Override
    public GetVideoDetails set(int i, GetVideoDetails getVideoDetails) {
        return null;
    }

    @Override
    public void add(int i, GetVideoDetails getVideoDetails) {

    }

    @Override
    public GetVideoDetails remove(int i) {
        return null;
    }

    @Override
    public int indexOf(@Nullable Object o) {
        return 0;
    }

    @Override
    public int lastIndexOf(@Nullable Object o) {
        return 0;
    }

    @NonNull
    @Override
    public ListIterator<GetVideoDetails> listIterator() {
        return null;
    }

    @NonNull
    @Override
    public ListIterator<GetVideoDetails> listIterator(int i) {
        return null;
    }

    @NonNull
    @Override
    public List<GetVideoDetails> subList(int i, int i1) {
        return Collections.emptyList();
    }

    public class SliderTimer extends TimerTask {
        @Override
        public void run() {

            MainActivity.this.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if(sliderPager.getCurrentItem()<uploadsSlider.size()-1){
                        sliderPager.setCurrentItem(sliderPager.getCurrentItem()+1);
                    }else  {
                        sliderPager.setCurrentItem(0);
                    }
                }
            });
        }
    }


    private void getActionMovies(){

        movieShowAdapter = new MovieShowAdapter(this, actionsmovies, this);
        tab.setAdapter(movieShowAdapter);
        tab.setLayoutManager(new LinearLayoutManager(getApplicationContext(),
                LinearLayoutManager.HORIZONTAL,false));
        movieShowAdapter.notifyDataSetChanged();

    }

    private void getSportsMovies(){

        movieShowAdapter = new MovieShowAdapter(this, sportsmovies,this);
        tab.setAdapter(movieShowAdapter);
        tab.setLayoutManager(new LinearLayoutManager(getApplicationContext(),
                LinearLayoutManager.HORIZONTAL,false));
        movieShowAdapter.notifyDataSetChanged();
    }


    private void getRomanticMovies(){

        movieShowAdapter = new MovieShowAdapter(this, romanticmovies, this);
        tab.setAdapter(movieShowAdapter);
        tab.setLayoutManager(new LinearLayoutManager(getApplicationContext(),
                LinearLayoutManager.HORIZONTAL,false));
        movieShowAdapter.notifyDataSetChanged();
    }

    private void getComedyMovies(){

        movieShowAdapter = new MovieShowAdapter(this, comedymovies, this);
        tab.setAdapter(movieShowAdapter);
        tab.setLayoutManager(new LinearLayoutManager(getApplicationContext(),
                LinearLayoutManager.HORIZONTAL,false));
        movieShowAdapter.notifyDataSetChanged();
    }


    private void getAdventureMovies(){

        movieShowAdapter = new MovieShowAdapter(this, advanturemovies, this);
        tab.setAdapter(movieShowAdapter);
        tab.setLayoutManager(new LinearLayoutManager(getApplicationContext(),
                LinearLayoutManager.HORIZONTAL,false));
        movieShowAdapter.notifyDataSetChanged();
    }
}