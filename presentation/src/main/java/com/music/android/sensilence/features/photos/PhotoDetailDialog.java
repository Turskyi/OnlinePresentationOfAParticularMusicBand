package com.music.android.sensilence.features.photos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.os.BundleCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.music.android.sensilence.R;
import com.music.android.sensilence.databinding.DialogPhotoDetailBinding;
import com.music.android.sensilence.databinding.ItemPhotoDetailBinding;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import io.github.turskyi.domain.entities.pojo.PhotoItem;

public class PhotoDetailDialog extends DialogFragment {
    private static final String ARG_PHOTOS = "arg_photos";
    private static final String ARG_INDEX = "arg_index";

    private DialogPhotoDetailBinding binding;
    private List<PhotoItem> photos;
    private int currentIndex;

    public static PhotoDetailDialog newInstance(
            List<PhotoItem> photos,
            int index
    ) {
        PhotoDetailDialog dialog = new PhotoDetailDialog();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PHOTOS, (Serializable) photos);
        args.putInt(ARG_INDEX, index);
        dialog.setArguments(args);
        return dialog;
    }

    private static List<PhotoItem> extractPhotos(@NonNull Bundle args) {
        ArrayList<?> rawList = BundleCompat.getSerializable(
                args,
                ARG_PHOTOS,
                ArrayList.class
        );
        if (rawList == null) {
            return null;
        }
        List<PhotoItem> result = new ArrayList<>();
        for (Object item : rawList) {
            if (item instanceof PhotoItem) {
                result.add((PhotoItem) item);
            }
        }
        return result;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(
                DialogFragment.STYLE_NORMAL,
                android.R.style.Theme_Black_NoTitleBar_Fullscreen
        );
        if (getArguments() != null) {
            photos = extractPhotos(getArguments());
            currentIndex = getArguments().getInt(ARG_INDEX, 0);
        }
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = DialogPhotoDetailBinding.inflate(
                inflater,
                container,
                false
        );
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);
        if (photos == null || photos.isEmpty()) {
            dismiss();
            return;
        }

        ViewCompat.setOnApplyWindowInsetsListener(
                view,
                (v, windowInsets) -> {
                    Insets bars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                    );
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return windowInsets;
                }
        );
        ViewCompat.requestApplyInsets(view);

        binding.viewPagerPhotos.setAdapter(new PhotoPagerAdapter(photos));
        binding.viewPagerPhotos.setCurrentItem(currentIndex, false);
        updateCounter(currentIndex);

        binding.viewPagerPhotos.registerOnPageChangeCallback(
                new ViewPager2.OnPageChangeCallback() {
                    @Override
                    public void onPageSelected(int position) {
                        super.onPageSelected(position);
                        currentIndex = position;
                        updateCounter(currentIndex);
                    }
                }
        );

        binding.btnClose.setOnClickListener(v -> dismiss());
        binding.btnPrev.setOnClickListener(v -> {
            int current = binding.viewPagerPhotos.getCurrentItem();
            if (current > 0) {
                binding.viewPagerPhotos.setCurrentItem(
                        current - 1,
                        true
                );
            } else {
                binding.viewPagerPhotos.setCurrentItem(
                        photos.size() - 1,
                        true
                );
            }
        });
        binding.btnNext.setOnClickListener(v -> {
            int current = binding.viewPagerPhotos.getCurrentItem();
            if (current < photos.size() - 1) {
                binding.viewPagerPhotos.setCurrentItem(
                        current + 1,
                        true
                );
            } else {
                binding.viewPagerPhotos.setCurrentItem(
                        0,
                        true
                );
            }
        });
    }

    private void updateCounter(int index) {
        binding.tvCounter.setText(
                getString(R.string.photo_counter_format,
                        index + 1,
                        photos.size()
                )
        );
    }

    private static class PhotoPagerAdapter extends RecyclerView.Adapter<PhotoPagerAdapter.ViewHolder> {
        private final List<PhotoItem> photos;

        PhotoPagerAdapter(List<PhotoItem> photos) {
            this.photos = photos;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent,
                int viewType
        ) {
            ItemPhotoDetailBinding binding = ItemPhotoDetailBinding.inflate(
                    LayoutInflater.from(parent.getContext()),
                    parent,
                    false
            );
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            PhotoItem photo = photos.get(position);
            com.bumptech.glide.RequestBuilder<android.graphics.drawable.Drawable> requestBuilder = Glide.with(holder.binding.ivFullPhoto)
                    .load(photo.getImageUrl());
            if (photo.getImageUrl() != null && photo.getImageUrl().contains("band-lineup-outside.jpg")) {
                requestBuilder = requestBuilder.error(R.drawable.band_lineup_outside);
            }
            requestBuilder.fitCenter().into(holder.binding.ivFullPhoto);
        }

        @Override
        public int getItemCount() {
            return photos != null ? photos.size() : 0;
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            final ItemPhotoDetailBinding binding;

            ViewHolder(@NonNull ItemPhotoDetailBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
