package com.music.android.sensilence.features.photos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;

import com.bumptech.glide.Glide;
import com.music.android.sensilence.databinding.DialogPhotoDetailBinding;

import java.io.Serializable;
import java.util.List;

import io.github.turskyi.domain.entities.pojo.PhotoItem;

public class PhotoDetailDialog extends DialogFragment {
    private static final String ARG_PHOTOS = "arg_photos";
    private static final String ARG_INDEX = "arg_index";

    private DialogPhotoDetailBinding binding;
    private List<PhotoItem> photos;
    private int currentIndex;

    public static PhotoDetailDialog newInstance(List<PhotoItem> photos, int index) {
        PhotoDetailDialog dialog = new PhotoDetailDialog();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PHOTOS, (Serializable) photos);
        args.putInt(ARG_INDEX, index);
        dialog.setArguments(args);
        return dialog;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        if (getArguments() != null) {
            photos = (List<PhotoItem>) getArguments().getSerializable(ARG_PHOTOS);
            currentIndex = getArguments().getInt(ARG_INDEX, 0);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogPhotoDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (photos == null || photos.isEmpty()) {
            dismiss();
            return;
        }

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(view);

        updatePhoto();

        binding.btnClose.setOnClickListener(v -> dismiss());
        binding.btnPrev.setOnClickListener(v -> {
            if (currentIndex > 0) {
                currentIndex--;
            } else {
                currentIndex = photos.size() - 1;
            }
            updatePhoto();
        });
        binding.btnNext.setOnClickListener(v -> {
            if (currentIndex < photos.size() - 1) {
                currentIndex++;
            } else {
                currentIndex = 0;
            }
            updatePhoto();
        });
    }

    private void updatePhoto() {
        PhotoItem photo = photos.get(currentIndex);
        boolean isUk = AppCompatDelegate.getApplicationLocales().toLanguageTags().contains("uk");
        String caption = isUk ? photo.getCaptionUk() : photo.getCaptionEn();

        binding.tvCaption.setText(caption);
        binding.tvCounter.setText((currentIndex + 1) + " / " + photos.size());

        Glide.with(binding.ivFullPhoto)
                .load(photo.getImageUrl())
                .fitCenter()
                .into(binding.ivFullPhoto);
    }
}
