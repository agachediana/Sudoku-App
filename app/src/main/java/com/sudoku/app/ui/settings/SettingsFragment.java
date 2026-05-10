package com.sudoku.app.ui.settings;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import com.sudoku.app.MainActivity;
import com.sudoku.app.databinding.FragmentSettingsBinding;
import com.sudoku.app.utils.PreferencesManager;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private PreferencesManager prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefs = new PreferencesManager(requireContext());

        loadSettings();
        setupListeners();
    }

    private void loadSettings() {
        binding.switchMoveValidation.setChecked(prefs.isMoveByMoveValidation());
        binding.switchStopwatch.setChecked(prefs.isStopwatchEnabled());

        String mode = prefs.getDisplayMode();
        if ("light".equals(mode)) {
            binding.rgDisplayMode.check(binding.rbLight.getId());
        } else {
            binding.rgDisplayMode.check(binding.rbDark.getId());
            prefs.setDisplayMode("dark");
        }

        updateThemeSelectionIndicator(prefs.getTheme());
    }

    private void setupListeners() {
        binding.switchMoveValidation.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.setMoveByMoveValidation(isChecked);
        });

        binding.switchStopwatch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.setStopwatchEnabled(isChecked);
        });

        binding.rgDisplayMode.setOnCheckedChangeListener((group, checkedId) -> {
            String mode;
            if (checkedId == binding.rbLight.getId()) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                mode = "light";
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                mode = "dark";
            }
            prefs.setDisplayMode(mode);
        });

        binding.viewThemePurple.setOnClickListener(v -> {
            prefs.setTheme("purple");
            updateThemeSelectionIndicator("purple");
        });

        binding.viewThemeBlue.setOnClickListener(v -> {
            prefs.setTheme("blue");
            updateThemeSelectionIndicator("blue");
        });
    }

    private void updateThemeSelectionIndicator(String theme) {
        boolean isPurple = "purple".equals(theme);
        binding.viewThemePurple.setSelected(isPurple);
        binding.viewThemeBlue.setSelected(!isPurple);

        int mainColor = isPurple ? Color.parseColor("#9B59B6") : Color.parseColor("#3498DB");

        if (binding.ivCheck != null) binding.ivCheck.setColorFilter(mainColor);
        if (binding.ivTimer != null) binding.ivTimer.setColorFilter(mainColor);
        if (binding.ivMoon != null) binding.ivMoon.setColorFilter(mainColor);
        if (binding.ivPalette != null) binding.ivPalette.setColorFilter(mainColor);

        int trackColor = Color.argb(100, Color.red(mainColor), Color.green(mainColor), Color.blue(mainColor));

        ColorStateList thumbStates = new ColorStateList(
                new int[][]{ new int[]{android.R.attr.state_checked}, new int[]{} },
                new int[]{ mainColor, Color.parseColor("#BDBDBD") }
        );

        ColorStateList trackStates = new ColorStateList(
                new int[][]{ new int[]{android.R.attr.state_checked}, new int[]{} },
                new int[]{ trackColor, Color.parseColor("#757575") }
        );

        binding.switchMoveValidation.setThumbTintList(thumbStates);
        binding.switchMoveValidation.setTrackTintList(trackStates);
        binding.switchStopwatch.setThumbTintList(thumbStates);
        binding.switchStopwatch.setTrackTintList(trackStates);

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).updateBottomNavTheme();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}