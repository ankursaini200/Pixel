package com.pixel.games.tetris;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * 7-bag randomizer ensuring every bag of 7 pieces contains each TetrominoType exactly once.
 */
public class PieceGenerator {

    private final Random random;
    private final Deque<TetrominoType> bag = new ArrayDeque<>(7);

    public PieceGenerator() {
        this(new Random());
    }

    public PieceGenerator(Random random) {
        this.random = random;
        refillBag();
    }

    public void reset() {
        bag.clear();
        refillBag();
    }

    public TetrominoType nextType() {
        if (bag.isEmpty()) {
            refillBag();
        }
        return bag.pollFirst();
    }

    public TetrominoType peekNext() {
        if (bag.isEmpty()) {
            refillBag();
        }
        return bag.peekFirst();
    }

    private void refillBag() {
        List<TetrominoType> items = new ArrayList<>(List.of(TetrominoType.values()));
        Collections.shuffle(items, random);
        bag.addAll(items);
    }
}
