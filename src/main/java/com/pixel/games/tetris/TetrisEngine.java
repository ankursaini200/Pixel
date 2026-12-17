package com.pixel.games.tetris;

import java.util.Random;

/**
 * Pure Tetris game engine independent of Lanterna.
 */
public class TetrisEngine {

    private final Board board = new Board();
    private final PieceGenerator pieceGenerator;
    private final CollisionDetector collisionDetector = new CollisionDetector();
    private final PieceRotation pieceRotation = new PieceRotation(collisionDetector);
    private final LineClearManager lineClearManager = new LineClearManager();
    private final ScoreManager scoreManager = new ScoreManager();

    private Tetromino activePiece;
    private TetrominoType heldPiece;
    private boolean holdUsedThisTurn = false;
    private boolean paused = false;
    private boolean gameOver = false;
    private long gravityAccumulatorMs = 0L;

    public TetrisEngine() {
        this(new Random());
    }

    public TetrisEngine(Random random) {
        this.pieceGenerator = new PieceGenerator(random);
        reset();
    }

    public void reset() {
        board.clear();
        pieceGenerator.reset();
        scoreManager.resetForNewGame();
        this.heldPiece = null;
        this.holdUsedThisTurn = false;
        this.paused = false;
        this.gameOver = false;
        this.gravityAccumulatorMs = 0L;
        spawnNextPiece();
    }

    public void update(long elapsedMs) {
        if (paused || gameOver || activePiece == null) {
            return;
        }
        gravityAccumulatorMs += Math.max(0L, elapsedMs);
        int gravityInterval = scoreManager.getGravityIntervalMs();
        while (gravityAccumulatorMs >= gravityInterval && !gameOver) {
            gravityAccumulatorMs -= gravityInterval;
            stepDownOrLock();
        }
    }

    public boolean moveLeft() {
        if (cannotAct()) return false;
        if (collisionDetector.canPlace(board, activePiece, -1, 0)) {
            activePiece.setPosition(activePiece.getX() - 1, activePiece.getY());
            return true;
        }
        return false;
    }

    public boolean moveRight() {
        if (cannotAct()) return false;
        if (collisionDetector.canPlace(board, activePiece, 1, 0)) {
            activePiece.setPosition(activePiece.getX() + 1, activePiece.getY());
            return true;
        }
        return false;
    }

    public boolean softDrop() {
        if (cannotAct()) return false;
        if (collisionDetector.canPlace(board, activePiece, 0, 1)) {
            activePiece.setPosition(activePiece.getX(), activePiece.getY() + 1);
            scoreManager.recordSoftDrop(1);
            gravityAccumulatorMs = 0L;
            return true;
        }
        lockAndSpawnNext();
        return false;
    }

    public int hardDrop() {
        if (cannotAct()) return 0;
        int dropped = 0;
        while (collisionDetector.canPlace(board, activePiece, 0, 1)) {
            activePiece.setPosition(activePiece.getX(), activePiece.getY() + 1);
            dropped++;
        }
        scoreManager.recordHardDrop(dropped);
        lockAndSpawnNext();
        gravityAccumulatorMs = 0L;
        return dropped;
    }

    public boolean rotateClockwise() {
        if (cannotAct()) return false;
        return pieceRotation.rotateClockwise(board, activePiece);
    }

    public boolean rotateCounterClockwise() {
        if (cannotAct()) return false;
        return pieceRotation.rotateCounterClockwise(board, activePiece);
    }

    public boolean holdPiece() {
        if (cannotAct() || holdUsedThisTurn) {
            return false;
        }
        TetrominoType currentType = activePiece.getType();
        if (heldPiece == null) {
            heldPiece = currentType;
            spawnNextPiece();
        } else {
            TetrominoType swap = heldPiece;
            heldPiece = currentType;
            spawnSpecificPiece(swap);
        }
        holdUsedThisTurn = true;
        return true;
    }

    public int getGhostY() {
        if (activePiece == null) {
            return 0;
        }
        int ghostY = activePiece.getY();
        while (collisionDetector.canPlace(board, activePiece.getType(), activePiece.getRotation(),
                activePiece.getX(), ghostY + 1)) {
            ghostY++;
        }
        return ghostY;
    }

    private void stepDownOrLock() {
        if (collisionDetector.canPlace(board, activePiece, 0, 1)) {
            activePiece.setPosition(activePiece.getX(), activePiece.getY() + 1);
        } else {
            lockAndSpawnNext();
        }
    }

    private void lockAndSpawnNext() {
        board.lockPiece(activePiece);
        int cleared = lineClearManager.clearCompletedLines(board);
        scoreManager.recordLineClears(cleared);
        holdUsedThisTurn = false;
        spawnNextPiece();
    }

    private void spawnNextPiece() {
        spawnSpecificPiece(pieceGenerator.nextType());
    }

    private void spawnSpecificPiece(TetrominoType type) {
        int spawnX = (board.getWidth() - 4) / 2;
        int spawnY = 0;
        Tetromino next = new Tetromino(type, spawnX, spawnY);
        if (!collisionDetector.canPlace(board, next, 0, 0)) {
            this.activePiece = next;
            this.gameOver = true;
            return;
        }
        this.activePiece = next;
    }

    private boolean cannotAct() {
        return paused || gameOver || activePiece == null;
    }

    public Board getBoard() { return board; }
    public Tetromino getActivePiece() { return activePiece; }
    public TetrominoType getNextPieceType() { return pieceGenerator.peekNext(); }
    public TetrominoType getHeldPieceType() { return heldPiece; }
    public boolean isHoldUsedThisTurn() { return holdUsedThisTurn; }
    public ScoreManager getScoreManager() { return scoreManager; }
    public boolean isPaused() { return paused; }
    public void setPaused(boolean paused) { this.paused = paused; }
    public boolean isGameOver() { return gameOver; }
}
