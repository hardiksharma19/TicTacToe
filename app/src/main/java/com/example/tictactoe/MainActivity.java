package com.example.tictactoe;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    Button[] buttons = new Button[9];
    Button btnReset;
    TextView tvStatus;

    String[] board = new String[9];
    boolean isXTurn = true;

    int[] winningLine = new int[3];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        btnReset = findViewById(R.id.btnReset);

        // Initialize 9 buttons
        for (int i = 0; i < 9; i++) {
            int id = getResources().getIdentifier("btn" + i, "id", getPackageName());
            buttons[i] = findViewById(id);
            buttons[i].setBackgroundResource(R.drawable.btn_default);
        }

        // Button click logic
        for (int i = 0; i < 9; i++) {
            final int index = i;

            buttons[index].setOnClickListener(v -> {

                if (board[index] != null) return; // prevent re-clicks

                playClickAnimation(buttons[index]);

                if (isXTurn) {
                    buttons[index].setText("X");
                    buttons[index].setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
                    board[index] = "X";
                    tvStatus.setText("Player O Turn");
                } else {
                    buttons[index].setText("O");
                    buttons[index].setTextColor(ContextCompat.getColor(this, android.R.color.holo_blue_dark));
                    board[index] = "O";
                    tvStatus.setText("Player X Turn");
                }

                // Change background to white when clicked
                buttons[index].setBackgroundColor(ContextCompat.getColor(this, android.R.color.white));
                buttons[index].setClickable(false);

                // CHECK WINNER
                if (checkWinner()) {
                    String winner = isXTurn ? "X" : "O";
                    tvStatus.setText("Player " + winner + " Wins!");

                    // Disable all buttons
                    for (Button b : buttons) b.setClickable(false);

                    // Animate winning buttons in green
                    for (int pos : winningLine) {
                        highlightWinningButton(buttons[pos]);
                    }
                    return;
                }

                // Check for Draw
                if (isDraw()) {
                    tvStatus.setText("It's a Draw!");
                    return;
                }

                isXTurn = !isXTurn;
            });
        }

        // Reset button
        btnReset.setOnClickListener(v -> resetGame());
    }

    // WIN CHECK LOGIC
    private boolean checkWinner() {
        int[][] winPositions = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
                {0, 4, 8}, {2, 4, 6}
        };

        for (int[] pos : winPositions) {
            String a = board[pos[0]];
            String b = board[pos[1]];
            String c = board[pos[2]];

            if (a != null && a.equals(b) && b.equals(c)) {
                winningLine = pos;
                return true;
            }
        }
        return false;
    }

    // DRAW CHECK
    private boolean isDraw() {
        for (String cell : board) {
            if (cell == null) return false;
        }
        return true;
    }

    // RESET GAME
    private void resetGame() {
        for (int i = 0; i < 9; i++) {
            buttons[i].setText("");
            buttons[i].setClickable(true); // ✅ allow new clicks
            buttons[i].setBackgroundResource(R.drawable.btn_default); // ✅ reset color
            board[i] = null;
        }

        isXTurn = true;
        tvStatus.setText("Player X Turn");
    }

    // ✨ Animation for button click
    private void playClickAnimation(View view) {
        ObjectAnimator scaleDown = ObjectAnimator.ofPropertyValuesHolder(
                view,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 0.9f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.9f),
                PropertyValuesHolder.ofFloat(View.ALPHA, 0.8f)
        );
        scaleDown.setDuration(100);
        scaleDown.setRepeatCount(1);
        scaleDown.setRepeatMode(ObjectAnimator.REVERSE);
        scaleDown.start();
    }

    // 💚 Animate winning button highlight (turn green)
    private void highlightWinningButton(Button button) {
        int winColor = ContextCompat.getColor(this, R.color.button_win);
        button.setBackgroundColor(winColor);
        button.invalidate(); // ensure immediate redraw

        ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(
                button,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1.1f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1.1f)
        );
        pulse.setDuration(200);
        pulse.setRepeatCount(3);
        pulse.setRepeatMode(ObjectAnimator.REVERSE);
        pulse.start();
    }
}
