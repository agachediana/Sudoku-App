package com.sudoku.app;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.sudoku.app.databinding.ActivityMainBinding;
import com.sudoku.app.utils.PreferencesManager;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private PreferencesManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = new PreferencesManager(this);

        // Am scos optiunea System. Default va fi Dark daca nu e light.
        String mode = prefs.getDisplayMode();
        if ("light".equals(mode)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }

        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (navHost != null) {
            NavController navController = navHost.getNavController();
            NavigationUI.setupWithNavController(binding.bottomNav, navController);
        }

        updateBottomNavTheme();
    }

    // Metoda a devenit publica pentru a o apela din setari
    public void updateBottomNavTheme() {
        int selectedColor = prefs.getTheme().equals("blue") ? Color.parseColor("#3498DB") : Color.parseColor("#9B59B6");
        int unselectedColor = ContextCompat.getColor(this, R.color.nav_unselected);

        ColorStateList colorStateList = new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{
                        selectedColor,
                        unselectedColor
                }
        );

        binding.bottomNav.setItemIconTintList(colorStateList);
        binding.bottomNav.setItemTextColor(colorStateList);
    }
}