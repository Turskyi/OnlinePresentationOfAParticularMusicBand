package com.music.android.sensilence.features.photos;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import com.music.android.sensilence.R;
import com.music.android.sensilence.databinding.ActivityPhotosBinding;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;
import io.github.turskyi.domain.entities.pojo.PhotoItem;

@AndroidEntryPoint
public class PhotosActivity extends AppCompatActivity implements PhotoAdapter.PhotoCallback {
    private List<PhotoItem> photos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawableResource(android.R.color.black);
        WindowCompat.setDecorFitsSystemWindows(
                getWindow(),
                false
        );
        WindowInsetsControllerCompat insetsController =
                WindowCompat.getInsetsController(
                        getWindow(),
                        getWindow().getDecorView()
                );
        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(false);

        ActivityPhotosBinding binding = ActivityPhotosBinding.inflate(
                getLayoutInflater()
        );
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(
                binding.getRoot(),
                (v, windowInsets) -> {
                    Insets bars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                    );
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return windowInsets;
                }
        );
        ViewCompat.requestApplyInsets(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle(R.string.photos_title);
        }
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        photos = getBandPhotos();
        PhotoAdapter photoAdapter = new PhotoAdapter(this);
        binding.recyclerViewPhotos.setLayoutManager(
                new GridLayoutManager(this, 2)
        );
        binding.recyclerViewPhotos.setAdapter(photoAdapter);
        photoAdapter.setPhotos(photos);
    }

    @Override
    public void onPhotoClick(int position) {
        Log.d(
                "PhotosActivity",
                "onPhotoClick clicked at position: " + position
        );
        try {
            PhotoDetailDialog dialog = PhotoDetailDialog.newInstance(
                    photos,
                    position
            );
            dialog.show(getSupportFragmentManager(), "PhotoDetailDialog");
        } catch (Exception e) {
            Log.e(
                    "PhotosActivity",
                    "Error showing PhotoDetailDialog",
                    e
            );
        }
    }

    private List<PhotoItem> getBandPhotos() {
        List<PhotoItem> list = new ArrayList<>();
        list.add(new PhotoItem(
                "https://sensilence.vercel.app/images/band/vt.jpg",
                "Фото гурту",
                "Band photo",
                "Відчуття.Тиші — vt"
        ));
        list.add(
                new PhotoItem(
                        "https://sensilence.vercel.app/images/band/hero-singer-bw.jpg",
                        "Соліст біля мікрофону",
                        "Singer at the microphone",
                        "Відчуття.Тиші — Hero singer black and white"
                )
        );
        list.add(
                new PhotoItem(
                        "https://sensilence.vercel.app/images/band/keys-hands-bw.jpg",
                        "Гра на клавішних у чорно-білих тонах",
                        "Playing keyboards in black and white",
                        "Відчуття.Тиші — Keys hands black and white"
                )
        );
        list.add(
                new PhotoItem(
                        "https://sensilence.vercel.app/images/band/band-live-outside.jpg",
                        "Виступ під відкритим небом",
                        "Outdoor live performance",
                        "Відчуття.Тиші — Band live outside"
                )
        );
        list.add(
                new PhotoItem(
                        "https://sensilence.vercel.app/images/band/band-studio-dark.jpg",
                        "Студійна фотосесія",
                        "Dark studio photoshoot",
                        "Відчуття.Тиші — Band in dark studio"
                )
        );
        list.add(
                new PhotoItem(
                        "https://sensilence.vercel.app/images/band/band-walking-forest.jpg",
                        "Прогулянка у лісі",
                        "Walking in the forest",
                        "Відчуття.Тиші — Band walking in forest"
                )
        );
        list.add(
                new PhotoItem(
                        "https://sensilence.vercel.app/images/band/dima-vt.jpg",
                        "Дмитро Турський (клавішні)",
                        "Dmytro Turskyi (keyboards)",
                        "Відчуття.Тиші — Dima vt"
                )
        );
        list.add(
                new PhotoItem(
                        "https://sensilence.vercel.app/images/band/live.jpg",
                        "Концертний виступ",
                        "Live concert performance",
                        "Відчуття.Тиші — Live performance"
                )
        );
        list.add(
                new PhotoItem(
                        "https://sensilence.vercel.app/images/band/live-keys-blue.jpg",
                        "Клавішні наживо у синьому світлі",
                        "Live keyboards under blue lights",
                        "Відчуття.Тиші — Live keys blue lighting"
                )
        );
        list.add(
                new PhotoItem(
                        "https://sensilence.vercel.app/images/band/shooting.jpg",
                        "Зйомки кліпу та фотосесія",
                        "Music video shoot & photoshoot",
                        "Відчуття.Тиші — Photoshoot"
                )
        );
        list.add(
                new PhotoItem(
                        "https://sensilence.vercel.app/images/band/band-lineup-outside.jpg",
                        "Склад гурту на природі",
                        "Band lineup outdoors",
                        "Відчуття.Тиші — Band lineup outside"
                )
        );
        return list;
    }
}
