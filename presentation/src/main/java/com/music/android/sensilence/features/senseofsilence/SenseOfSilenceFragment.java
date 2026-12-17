package com.music.android.sensilence.features.senseofsilence;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.music.android.sensilence.R;
import com.music.android.sensilence.databinding.FragmentSenseOfSilenceBinding;
import com.music.android.sensilence.features.videos.VideosActivity;

import org.jetbrains.annotations.NotNull;

import io.github.turskyi.domain.entities.enums.Album;
import io.github.turskyi.domain.entities.enums.Band;

public class SenseOfSilenceFragment extends Fragment {
    public static final String EXTRA_ALBUM = "com.music.android.sensilence.EXTRA_ALBUM";
    private FragmentSenseOfSilenceBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentSenseOfSilenceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull @NotNull View view,
            @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);
        binding.titleSenseOfSilence.setOnClickListener(v -> {
            Toast.makeText(
                    v.getContext(),
                    getString(R.string.sensilence_sense_of_silence_songs),
                    Toast.LENGTH_SHORT
            ).show();
            Intent senseOfSilenceIntent = new Intent(getActivity(), SenseOfSilenceActivity.class);
            senseOfSilenceIntent.putExtra(EXTRA_ALBUM, Album.SENSE_OF_SILENCE_LP);
            startActivity(senseOfSilenceIntent);
        });

        binding.titleCrime.setOnClickListener(v -> {
            Toast.makeText(
                    v.getContext(),
                    getString(R.string.sensilence_crime_songs),
                    Toast.LENGTH_SHORT
            ).show();
            Intent crimeIntent = new Intent(getActivity(), SenseOfSilenceActivity.class);
            crimeIntent.putExtra(EXTRA_ALBUM, Album.CRIME);
            startActivity(crimeIntent);
        });

        binding.tvZombi.setOnClickListener(v -> {
            Toast.makeText(
                    v.getContext(),
                    getString(R.string.sensilence_zombi_songs),
                    Toast.LENGTH_SHORT
            ).show();
            Intent zombiIntent = new Intent(getActivity(), SenseOfSilenceActivity.class);
            zombiIntent.putExtra(EXTRA_ALBUM, Album.ZOMBI);
            startActivity(zombiIntent);
        });

        binding.tvSingles.setOnClickListener(v -> {
            Toast.makeText(
                    v.getContext(),
                    getString(R.string.sensilence_singles_songs),
                    Toast.LENGTH_SHORT
            ).show();
            Intent bonusIntent = new Intent(getActivity(), SenseOfSilenceActivity.class);
            bonusIntent.putExtra(EXTRA_ALBUM, Album.SINGLES);
            startActivity(bonusIntent);
        });

        binding.fabVideos.setOnClickListener(v -> {
            Intent videosIntent = new Intent(getActivity(), VideosActivity.class);
            videosIntent.putExtra(VideosActivity.EXTRA_BAND, Band.SENSE_OF_SILENCE);
            startActivity(videosIntent);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}