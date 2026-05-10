package com.sudoku.app.ui.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.Pair;
import android.view.MotionEvent;
import android.view.View;
import androidx.core.content.ContextCompat;
import com.sudoku.app.R;
import java.util.HashSet;
import java.util.Set;

public class SudokuBoardView extends View {

    public interface OnCellSelectedListener {
        void onCellSelected(int row, int col);
    }

    private float cellSize = 0f;
    private int selectedRow = -1;
    private int selectedCol = -1;

    public int[] board = new int[81];
    public int[] puzzle = new int[81];
    public int[] solution = new int[81];
    public Set<Integer>[] notes = new HashSet[81];

    public boolean notesMode = false;
    public boolean moveByMoveValidation = true;
    public int accentColor = Color.parseColor("#9B59B6");

    public OnCellSelectedListener listener;

    private final Paint paintBackground = new Paint();
    private final Paint paintGridThin = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintGridThick = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintSelected = new Paint();
    private final Paint paintRelated = new Paint();
    private final Paint paintSameNumber = new Paint();
    private final Paint paintError = new Paint();
    private final Paint paintGivenNumber = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintUserNumber = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintErrorNumber = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintNote = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SudokuBoardView(Context context) {
        this(context, null);
    }

    public SudokuBoardView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SudokuBoardView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        for (int i = 0; i < 81; i++) {
            notes[i] = new HashSet<>();
        }

        Context ctx = getContext();


        paintBackground.setColor(ContextCompat.getColor(ctx, R.color.board_bg));

        paintGridThin.setColor(ContextCompat.getColor(ctx, R.color.grid_thin));
        paintGridThin.setStrokeWidth(2f);
        paintGridThin.setStyle(Paint.Style.STROKE);

        paintGridThick.setColor(ContextCompat.getColor(ctx, R.color.grid_thick));
        paintGridThick.setStrokeWidth(5f);
        paintGridThick.setStyle(Paint.Style.STROKE);

        paintSelected.setColor(ContextCompat.getColor(ctx, R.color.cell_selected));
        paintSelected.setStyle(Paint.Style.FILL);

        paintRelated.setColor(ContextCompat.getColor(ctx, R.color.cell_related));
        paintRelated.setStyle(Paint.Style.FILL);

        paintSameNumber.setStyle(Paint.Style.FILL);

        paintError.setColor(ContextCompat.getColor(ctx, R.color.error_bg));
        paintError.setStyle(Paint.Style.FILL);

        paintGivenNumber.setColor(ContextCompat.getColor(ctx, R.color.text_given));
        paintGivenNumber.setTextAlign(Paint.Align.CENTER);
        paintGivenNumber.setFakeBoldText(true);

        paintUserNumber.setColor(accentColor);
        paintUserNumber.setTextAlign(Paint.Align.CENTER);
        paintUserNumber.setFakeBoldText(false);

        paintErrorNumber.setColor(ContextCompat.getColor(ctx, R.color.text_primary));
        paintErrorNumber.setTextAlign(Paint.Align.CENTER);
        paintErrorNumber.setFakeBoldText(true);

        paintNote.setColor(ContextCompat.getColor(ctx, R.color.text_secondary));
        paintNote.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int size = getMeasuredWidth();
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        cellSize = w / 9f;
        updatePaintSizes();
    }

    private void updatePaintSizes() {
        paintGivenNumber.setTextSize(cellSize * 0.60f);
        paintUserNumber.setTextSize(cellSize * 0.60f);
        paintErrorNumber.setTextSize(cellSize * 0.60f);
        paintNote.setTextSize(cellSize * 0.25f);
        paintSameNumber.setColor((accentColor & 0x00FFFFFF) | 0x33000000);
    }

    public void setAccentColor(int color) {
        accentColor = color;
        paintUserNumber.setColor(color);
        paintSameNumber.setColor((accentColor & 0x00FFFFFF) | 0x33000000);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float size = getWidth();
        canvas.drawRect(0f, 0f, size, size, paintBackground);

        drawCellBackgrounds(canvas);
        drawGrid(canvas);
        drawNumbers(canvas);
    }

    private void drawCellBackgrounds(Canvas canvas) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                float left = col * cellSize;
                float top = row * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;
                int idx = row * 9 + col;

                boolean isSelected = (row == selectedRow && col == selectedCol);
                boolean isRelated = isRelated(row, col);
                boolean isError = moveByMoveValidation && board[idx] != 0 && puzzle[idx] == 0 && board[idx] != solution[idx];
                boolean hasSameNum = selectedRow >= 0 && selectedCol >= 0
                        && board[selectedRow * 9 + selectedCol] != 0
                        && board[idx] == board[selectedRow * 9 + selectedCol]
                        && !isSelected;

                if (isError) {
                    canvas.drawRect(left, top, right, bottom, paintError);
                } else if (isSelected) {
                    canvas.drawRect(left, top, right, bottom, paintSelected);
                } else if (hasSameNum) {
                    canvas.drawRect(left, top, right, bottom, paintSameNumber);
                } else if (isRelated) {
                    canvas.drawRect(left, top, right, bottom, paintRelated);
                }
            }
        }
    }

    private boolean isRelated(int row, int col) {
        if (selectedRow < 0) return false;
        return row == selectedRow || col == selectedCol ||
                (row / 3 == selectedRow / 3 && col / 3 == selectedCol / 3);
    }

    private void drawGrid(Canvas canvas) {
        float size = getWidth();

        for (int i = 1; i < 9; i++) {
            if (i % 3 != 0) {
                float pos = i * cellSize;
                canvas.drawLine(pos, 0f, pos, size, paintGridThin);
                canvas.drawLine(0f, pos, size, pos, paintGridThin);
            }
        }

        for (int i = 0; i <= 9; i += 3) {
            float pos = i * cellSize;
            if (i == 0) pos += paintGridThick.getStrokeWidth() / 2;
            if (i == 9) pos -= paintGridThick.getStrokeWidth() / 2;

            canvas.drawLine(pos, 0f, pos, size, paintGridThick);
            canvas.drawLine(0f, pos, size, pos, paintGridThick);
        }
    }

    private void drawNumbers(Canvas canvas) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int idx = row * 9 + col;
                float cx = col * cellSize + cellSize / 2f;
                float cy = row * cellSize + cellSize / 2f - (paintGivenNumber.descent() + paintGivenNumber.ascent()) / 2f;

                if (puzzle[idx] != 0) {
                    canvas.drawText(String.valueOf(puzzle[idx]), cx, cy, paintGivenNumber);
                } else if (board[idx] != 0) {
                    boolean isError = moveByMoveValidation && board[idx] != solution[idx];
                    Paint paint = isError ? paintErrorNumber : paintUserNumber;
                    canvas.drawText(String.valueOf(board[idx]), cx, cy, paint);
                } else if (notes[idx] != null && !notes[idx].isEmpty()) {
                    drawNotes(canvas, row, col, notes[idx]);
                }
            }
        }
    }

    // Desenarea notelor sub formă de matrice 3x3
    private void drawNotes(Canvas canvas, int row, int col, Set<Integer> noteSet) {
        float noteSize = cellSize / 3f;
        for (int num = 1; num <= 9; num++) {
            if (noteSet.contains(num)) {
                int rowInCell = (num - 1) / 3;
                int colInCell = (num - 1) % 3;
                float nx = col * cellSize + colInCell * noteSize + noteSize / 2f;
                float ny = row * cellSize + rowInCell * noteSize + noteSize / 2f - (paintNote.descent() + paintNote.ascent()) / 2f;

                canvas.drawText(String.valueOf(num), nx, ny, paintNote);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            int col = Math.max(0, Math.min(8, (int) (event.getX() / cellSize)));
            int row = Math.max(0, Math.min(8, (int) (event.getY() / cellSize)));
            selectedRow = row;
            selectedCol = col;
            if (listener != null) listener.onCellSelected(row, col);
            invalidate();
            return true;
        }
        return super.onTouchEvent(event);
    }

    public void setNumber(int num) {
        if (selectedRow < 0 || selectedCol < 0) return;
        int idx = selectedRow * 9 + selectedCol;
        if (puzzle[idx] != 0) return;

        if (notesMode && num != 0) {
            if (notes[idx].contains(num)) {
                notes[idx].remove(num);
            } else {
                notes[idx].add(num);
            }
        } else {
            board[idx] = num;
        }
        invalidate();
    }

    public void clearSelected() {
        if (selectedRow < 0 || selectedCol < 0) return;
        int idx = selectedRow * 9 + selectedCol;
        if (puzzle[idx] != 0) return;
        board[idx] = 0;
        notes[idx].clear();
        invalidate();
    }

    public Pair<Integer, Integer> getSelectedCell() {
        return new Pair<>(selectedRow, selectedCol);
    }

    public void refreshBoard() {
        invalidate();
    }
}