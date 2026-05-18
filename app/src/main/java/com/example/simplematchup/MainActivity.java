package com.example.simplematchup;

import android.os.Bundle;
import android.os.Handler;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    GridLayout gridLayout;

    ArrayList<Integer> cardImages = new ArrayList<>();

    int[] images = {
            R.drawable.racoon, R.drawable.racoon,
            R.drawable.cat, R.drawable.cat,
            R.drawable.fox, R.drawable.fox,
            R.drawable.frog, R.drawable.frog,
            R.drawable.giraffe, R.drawable.giraffe,
            R.drawable.elephant, R.drawable.elephant
    };

    ImageView firstCard, secondCard;
    int firstIndex = -1, secondIndex = -1;
    boolean isBusy = false;

    int matchedPairs = 0; //

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        gridLayout = findViewById(R.id.gridLayout);

        setupCards();
        createBoard();

        findViewById(R.id.btnReset).setOnClickListener(v -> resetGame());
    }

    private void setupCards() {
        cardImages.clear();
        for (int img : images) {
            cardImages.add(img);
        }
        Collections.shuffle(cardImages);
    }

    private void createBoard() {
        gridLayout.removeAllViews();

        for (int i = 0; i < cardImages.size(); i++) {

            ImageView card = new ImageView(this);
            card.setImageResource(R.drawable.card_back);
            card.setBackgroundResource(R.drawable.card_item);
            card.setPadding(20, 20, 20, 20);
            card.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            card.setElevation(8f);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(12, 12, 12, 12);

            card.setLayoutParams(params);

            final int index = i;

            card.setOnClickListener(v -> handleCardClick(card, index));

            gridLayout.addView(card);
        }
    }

    private void handleCardClick(ImageView card, int index) {

        if (isBusy || "flipped".equals(card.getTag())) return;

        card.setImageResource(cardImages.get(index));
        card.setTag("flipped");

        if (firstCard == null) {
            firstCard = card;
            firstIndex = index;
        } else {
            secondCard = card;
            secondIndex = index;
            isBusy = true;

            checkMatch();
        }
    }

    private void checkMatch() {

        new Handler().postDelayed(() -> {

            if (cardImages.get(firstIndex).equals(cardImages.get(secondIndex))) {

                firstCard.setEnabled(false);
                secondCard.setEnabled(false);

                matchedPairs++;
                checkGameEnd();

            } else {
                firstCard.setImageResource(R.drawable.card_back);
                secondCard.setImageResource(R.drawable.card_back);

                firstCard.setTag(null);
                secondCard.setTag(null);
            }

            resetTurn();

        }, 800);
    }

    private void resetTurn() {
        firstCard = null;
        secondCard = null;
        firstIndex = -1;
        secondIndex = -1;
        isBusy = false;
    }

    private void checkGameEnd() {
        if (matchedPairs == images.length / 2) {
            Toast.makeText(this, "🎉 You Win!", Toast.LENGTH_LONG).show();
        }
    }

    private void resetGame() {
        firstCard = null;
        secondCard = null;
        firstIndex = -1;
        secondIndex = -1;
        isBusy = false;
        matchedPairs = 0; //

        setupCards();
        createBoard();
    }
}