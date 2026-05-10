package com.sudoku.app.ui.statistics;

import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.sudoku.app.data.db.SudokuDatabase;
import com.sudoku.app.data.models.GameSession;
import com.sudoku.app.data.repository.SudokuRepository;
import com.sudoku.app.databinding.FragmentStatisticsBinding;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StatisticsFragment extends Fragment {

    private FragmentStatisticsBinding binding;
    private StatisticsViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStatisticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SudokuDatabase db = SudokuDatabase.getInstance(requireContext());
        SudokuRepository repo = new SudokuRepository(db.puzzleDao(), db.sessionDao(), db.progressDao());
        StatisticsViewModelFactory factory = new StatisticsViewModelFactory(repo);
        viewModel = new ViewModelProvider(this, factory).get(StatisticsViewModel.class);

        setupObservers();
        viewModel.loadStats();
    }

    private void setupObservers() {
        viewModel.streak.observe(getViewLifecycleOwner(), streak -> {
            binding.tvStreak.setText(streak + " days");
        });

        viewModel.bestTimes.observe(getViewLifecycleOwner(), times -> {
            long easy = times[0];
            long medium = times[1];
            long hard = times[2];

            String best = "--";
            if (hard != Long.MAX_VALUE) best = formatTime(hard) + " hard";
            else if (medium != Long.MAX_VALUE) best = formatTime(medium) + " medium";
            else if (easy != Long.MAX_VALUE) best = formatTime(easy) + " easy";

            binding.tvBestTime.setText(best);
        });

        viewModel.sessions.observe(getViewLifecycleOwner(), sessions -> {
            setupLineChart(sessions);
            setupPieChart(sessions);
        });
    }

    private int getThemeTextColor() {
        boolean isNightMode = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        return isNightMode ? Color.WHITE : Color.BLACK;
    }

    private void setupLineChart(List<GameSession> sessions) {
        int textColor = getThemeTextColor();

        binding.lineChart.getDescription().setEnabled(false);
        binding.lineChart.setTouchEnabled(false);
        binding.lineChart.getLegend().setTextColor(textColor);
        binding.lineChart.getAxisLeft().setTextColor(textColor);
        binding.lineChart.getAxisRight().setEnabled(false);
        binding.lineChart.getXAxis().setTextColor(textColor);
        binding.lineChart.setBackgroundColor(Color.TRANSPARENT);
        binding.lineChart.setGridBackgroundColor(Color.TRANSPARENT);

        List<Entry> easyEntries = new ArrayList<>();
        List<Entry> medEntries = new ArrayList<>();
        List<Entry> hardEntries = new ArrayList<>();

        List<GameSession> sortedSessions = new ArrayList<>(sessions);
        Collections.sort(sortedSessions, (s1, s2) -> Long.compare(s1.completedAt, s2.completedAt));

        for (int i = 0; i < sortedSessions.size(); i++) {
            GameSession s = sortedSessions.get(i);
            Entry entry = new Entry((float) i, (float) s.timeTakenSeconds);
            switch (s.difficulty) {
                case "easy": easyEntries.add(entry); break;
                case "medium": medEntries.add(entry); break;
                case "hard": hardEntries.add(entry); break;
            }
        }

        LineDataSet easySet = new LineDataSet(easyEntries, "Easy");
        easySet.setColor(Color.parseColor("#2ECC71"));
        easySet.setCircleColor(Color.parseColor("#2ECC71"));
        easySet.setLineWidth(2f);
        easySet.setCircleRadius(3f);
        easySet.setDrawValues(false);

        LineDataSet medSet = new LineDataSet(medEntries, "Medium");
        medSet.setColor(Color.parseColor("#F39C12"));
        medSet.setCircleColor(Color.parseColor("#F39C12"));
        medSet.setLineWidth(2f);
        medSet.setCircleRadius(3f);
        medSet.setDrawValues(false);

        LineDataSet hardSet = new LineDataSet(hardEntries, "Hard");
        hardSet.setColor(Color.parseColor("#E74C3C"));
        hardSet.setCircleColor(Color.parseColor("#E74C3C"));
        hardSet.setLineWidth(2f);
        hardSet.setCircleRadius(3f);
        hardSet.setDrawValues(false);

        List<ILineDataSet> dataSets = new ArrayList<>();
        if (!easyEntries.isEmpty()) dataSets.add(easySet);
        if (!medEntries.isEmpty()) dataSets.add(medSet);
        if (!hardEntries.isEmpty()) dataSets.add(hardSet);

        if (dataSets.isEmpty()) {
            binding.lineChart.setVisibility(View.GONE);
            binding.tvNoData.setVisibility(View.VISIBLE);
        } else {
            binding.lineChart.setVisibility(View.VISIBLE);
            binding.tvNoData.setVisibility(View.GONE);
            binding.lineChart.setData(new LineData(dataSets));
            binding.lineChart.invalidate(); // Refresh
        }
    }

    private void setupPieChart(List<GameSession> sessions) {
        int textColor = getThemeTextColor();

        binding.pieChart.getDescription().setEnabled(false);
        binding.pieChart.setUsePercentValues(true);
        binding.pieChart.setHoleColor(Color.TRANSPARENT);
        binding.pieChart.setHoleRadius(40f);
        binding.pieChart.getLegend().setTextColor(textColor);
        binding.pieChart.setEntryLabelColor(textColor);
        binding.pieChart.setBackgroundColor(Color.TRANSPARENT);

        float easy = 0, med = 0, hard = 0;
        for (GameSession s : sessions) {
            if (s.difficulty.equals("easy")) easy++;
            else if (s.difficulty.equals("medium")) med++;
            else if (s.difficulty.equals("hard")) hard++;
        }

        if (easy == 0 && med == 0 && hard == 0) {
            binding.pieChart.setVisibility(View.GONE);
            return;
        }

        List<PieEntry> entries = new ArrayList<>();
        if (easy > 0) entries.add(new PieEntry(easy, "Easy"));
        if (med > 0) entries.add(new PieEntry(med, "Medium"));
        if (hard > 0) entries.add(new PieEntry(hard, "Hard"));

        List<Integer> colors = new ArrayList<>();
        colors.add(Color.parseColor("#2ECC71"));
        colors.add(Color.parseColor("#F39C12"));
        colors.add(Color.parseColor("#E74C3C"));

        PieDataSet dataSet = new PieDataSet(entries, "Difficulty");
        dataSet.setColors(colors);
        dataSet.setValueTextColor(textColor);
        dataSet.setValueTextSize(12f);

        binding.pieChart.setData(new PieData(dataSet));
        binding.pieChart.invalidate();
    }

    private String formatTime(long secs) {
        long m = secs / 60;
        long s = secs % 60;
        return String.format("%02d:%02d", m, s);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}