package com.music.android.sensilence.features.photos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.music.android.sensilence.databinding.ItemPhotoBinding;

import java.util.ArrayList;
import java.util.List;

import io.github.turskyi.domain.entities.pojo.PhotoItem;

public class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder> {
    private final List<PhotoItem> photos = new ArrayList<>();
    private final PhotoCallback callback;

    public PhotoAdapter(PhotoCallback callback) {
        this.callback = callback;
    }

    public List<PhotoItem> getPhotos() {
        return photos;
    }

    public void setPhotos(List<PhotoItem> newPhotos) {
        photos.clear();
        photos.addAll(newPhotos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPhotoBinding binding = ItemPhotoBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new PhotoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        PhotoItem photo = photos.get(position);

        boolean isUk = AppCompatDelegate.getApplicationLocales().toLanguageTags().contains("uk");
        String caption = isUk ? photo.getCaptionUk() : photo.getCaptionEn();
        holder.binding.tvCaption.setText(caption);

        Glide.with(holder.binding.ivPhoto)
                .load(photo.getImageUrl())
                .centerCrop()
                .into(holder.binding.ivPhoto);

        View.OnClickListener listener = v -> {
            int adapterPos = holder.getAbsoluteAdapterPosition();
            if (adapterPos != RecyclerView.NO_POSITION && callback != null) {
                callback.onPhotoClick(adapterPos);
            }
        };

        holder.binding.getRoot().setOnClickListener(listener);
        holder.binding.ivPhoto.setOnClickListener(listener);
        holder.binding.tvCaption.setOnClickListener(listener);
        holder.itemView.setOnClickListener(listener);
    }

    @Override
    public int getItemCount() {
        return photos.size();
    }

    public interface PhotoCallback {
        void onPhotoClick(int position);
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        final ItemPhotoBinding binding;

        PhotoViewHolder(ItemPhotoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
