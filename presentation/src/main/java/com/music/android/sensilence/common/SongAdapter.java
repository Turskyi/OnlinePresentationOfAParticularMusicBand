package com.music.android.sensilence.common;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.music.android.sensilence.R;
import com.music.android.sensilence.databinding.ItemListBinding;
import com.music.android.sensilence.player.PlaybackController;

import io.github.turskyi.domain.entities.pojo.Song;

public class SongAdapter extends ArrayAdapter<Song> {
    /**
     * Resource ID for the background color for this list of songs
     */
    private final int colorResourceId;
    private OnLyricsClickListener lyricsClickListener;
    private OnKaraokeClickListener karaokeClickListener;
    private OnPlayClickListener playClickListener;
    private OnVideoClickListener videoClickListener;
    @Nullable
    private Song currentPlaybackSong;
    private boolean isPlaying;
    private boolean isBuffering;
    private boolean karaokeEnabled;

    public SongAdapter(Activity context, int colorResourceId) {
        /* Here, we initialize the ArrayAdapter's internal storage for the
         * context and the list.
         * The second argument is used when the ArrayAdapter is populating a
         * single TextView.
         * Because this is a custom adapter for two TextViews and an
         * `ImageView`, the adapter is not going to use this second argument,
         * so it can be any value. Here, we used "0". */
        super(context, 0);
        this.colorResourceId = colorResourceId;
    }

    public void setOnLyricsClickListener(OnLyricsClickListener listener) {
        lyricsClickListener = listener;
    }

    public void setOnKaraokeClickListener(OnKaraokeClickListener listener) {
        karaokeClickListener = listener;
    }

    public void setOnPlayClickListener(OnPlayClickListener listener) {
        playClickListener = listener;
    }

    public void setOnVideoClickListener(OnVideoClickListener listener) {
        videoClickListener = listener;
    }

    public void setPlaybackState(
            @Nullable Song song,
            boolean playing,
            boolean buffering,
            boolean karaoke
    ) {
        this.currentPlaybackSong = song;
        this.isPlaying = playing;
        this.isBuffering = buffering;
        this.karaokeEnabled = karaoke && song != null;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public View getView(
            int position,
            View convertView,
            @NonNull ViewGroup parent
    ) {
        // Check if the existing view is being reused, otherwise inflate the
        // view
        View listItemView = convertView;
        if (listItemView == null) {
            ItemListBinding binding = ItemListBinding.inflate(
                    LayoutInflater.from(parent.getContext()),
                    parent,
                    false
            );
            listItemView = binding.getRoot();
        }
        // Get the {@link Song} object located at this position in the list
        Song currentSong = getItem(position);
        // Find the TextView in the list_item.xml layout with the ID
        // `version_name`
        TextView bandTextView = listItemView.findViewById(
                R.id.sensilence_text_view
        );
        /* Get the version name from the current AndroidFlavor object and
         * set this text on the name TextView */
        assert currentSong != null;
        bandTextView.setText(currentSong.getNameOfTheBand());
        // Find the TextView in the list_item.xml layout with the ID
        // `default_text_view`
        TextView defaultTextView = listItemView.findViewById(
                R.id.default_text_view
        );
        /* Get the version number from the current Song object and
         * set this text on the number TextView */
        defaultTextView.setText(currentSong.getNameOfTheSong());
        // Find the ImageView in the list_item.xml layout with the ID image.
        ImageView imageView = listItemView.findViewById(R.id.image_view);
        Glide.with(imageView).clear(imageView);
        if (currentSong.hasImage()) {
            imageView.setVisibility(View.VISIBLE);
            if (currentSong.getImageResourceId() > 0) {
                imageView.setImageResource(currentSong.getImageResourceId());
            } else {
                Glide.with(imageView)
                        .load(currentSong.getImageResource())
                        .centerCrop()
                        .placeholder(R.drawable.ic_logo)
                        .error(R.drawable.ic_logo)
                        .into(imageView);
            }
        } else {
            imageView.setVisibility(View.GONE);
        }

        boolean isCurrentSong = PlaybackController.isSameSong(currentPlaybackSong, currentSong);
        ImageView playButton = listItemView.findViewById(R.id.iv_btn_play);
        ProgressBar loadingSpinner = listItemView.findViewById(R.id.loading_spinner);
        if (isCurrentSong && isBuffering) {
            loadingSpinner.setVisibility(View.VISIBLE);
            playButton.setVisibility(View.INVISIBLE);
        } else {
            loadingSpinner.setVisibility(View.INVISIBLE);
            playButton.setVisibility(View.VISIBLE);
            playButton.setImageResource(
                    isCurrentSong && isPlaying
                            ? R.drawable.ic_pause
                            : R.drawable.ic_play_arrow
            );
        }
        playButton.setOnClickListener(v -> {
            if (playClickListener != null) {
                playClickListener.onPlayClick(currentSong, position);
            }
        });

        ImageView lyricsButton = listItemView.findViewById(R.id.iv_btn_lyrics);
        if (currentSong.hasLyrics()) {
            lyricsButton.setVisibility(View.VISIBLE);
            lyricsButton.setOnClickListener(v -> {
                if (lyricsClickListener != null) {
                    lyricsClickListener.onLyricsClick(currentSong, position);
                }
            });
        } else {
            lyricsButton.setVisibility(View.GONE);
            lyricsButton.setOnClickListener(null);
        }
        ImageView karaokeButton = listItemView.findViewById(
                R.id.iv_btn_karaoke
        );
        if (currentSong.hasInstrumental()) {
            karaokeButton.setVisibility(View.VISIBLE);
            boolean isCurrentKaraokeSong = karaokeEnabled && isCurrentSong;
            karaokeButton.setSelected(isCurrentKaraokeSong);
            karaokeButton.setAlpha(isCurrentKaraokeSong ? 1f : 0.55f);
            karaokeButton.setOnClickListener(v -> {
                if (karaokeClickListener != null) {
                    karaokeClickListener.onKaraokeClick(currentSong);
                }
            });
        } else {
            karaokeButton.setVisibility(View.GONE);
            karaokeButton.setOnClickListener(null);
        }

        ImageView videoButton = listItemView.findViewById(R.id.iv_btn_video);
        if (currentSong.hasVideo()) {
            videoButton.setVisibility(View.VISIBLE);
            videoButton.setOnClickListener(v -> {
                if (videoClickListener != null) {
                    videoClickListener.onVideoClick(currentSong);
                }
            });
        } else {
            videoButton.setVisibility(View.GONE);
            videoButton.setOnClickListener(null);
        }

        View textContainer = listItemView.findViewById(R.id.text_container);
        android.widget.RelativeLayout.LayoutParams textParams = (android.widget.RelativeLayout.LayoutParams) textContainer.getLayoutParams();
        textParams.removeRule(android.widget.RelativeLayout.START_OF);
        if (currentSong.hasVideo()) {
            textParams.addRule(android.widget.RelativeLayout.START_OF, R.id.iv_btn_video);
        } else if (currentSong.hasLyrics()) {
            textParams.addRule(android.widget.RelativeLayout.START_OF, R.id.iv_btn_lyrics);
        } else if (currentSong.hasInstrumental()) {
            textParams.addRule(android.widget.RelativeLayout.START_OF, R.id.iv_btn_karaoke);
        } else {
            textParams.addRule(android.widget.RelativeLayout.START_OF, R.id.iv_btn_play);
        }
        textParams.rightMargin = getContext().getResources().getDimensionPixelSize(R.dimen.margin_end_play_btn);
        textContainer.setLayoutParams(textParams);

        // Set the theme color for the list item
        // Find the color that the resource ID maps to
        int color = ContextCompat.getColor(getContext(), colorResourceId);
        //Set the background color of the text container View
        textContainer.setBackgroundColor(color);
        /* Returns the whole list item layout (containing 2 TextViews and an
         * `ImageView`) so that it can be shown in the ListView */
        return listItemView;
    }

    public interface OnLyricsClickListener {
        void onLyricsClick(Song song, int position);
    }

    public interface OnKaraokeClickListener {
        void onKaraokeClick(Song song);
    }

    public interface OnPlayClickListener {
        void onPlayClick(Song song, int position);
    }

    public interface OnVideoClickListener {
        void onVideoClick(Song song);
    }
}
