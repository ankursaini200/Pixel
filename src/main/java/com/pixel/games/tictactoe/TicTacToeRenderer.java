package com.pixel.games.tictactoe;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRenderer;
import com.pixel.engine.ascii.AsciiSprite;
import com.pixel.engine.ascii.ParticleField;

import java.util.Map;

/**
 * Neon ASCII arcade renderer for Tic-Tac-Toe with multi-color 3x3 X/O sprites and pure ASCII grid.
 */
public class TicTacToeRenderer {

    private static final Map<Character, GameColor> LEGEND = Map.of(
            'C', GameColor.BRIGHT_CYAN,
            'W', GameColor.WHITE,
            'M', GameColor.MAGENTA,
            'Y', GameColor.YELLOW,
            'P', GameColor.PURPLE
    );

    private static final AsciiSprite X_SPRITE = new AsciiSprite(
            new String[]{"\\ /", " X ", "/ \\"},
            new String[]{"C C", " W ", "C C"},
            LEGEND
    );

    private static final AsciiSprite O_SPRITE = new AsciiSprite(
            new String[]{"/-\\", "| |", "\\-/"},
            new String[]{"MYM", "P P", "MYM"},
            LEGEND
    );

    private long frameCounter = 0;

    public void render(GameRenderer renderer, TicTacToeEngine engine) {
        frameCounter++;
        int screenW = renderer.getWidth();
        int screenH = renderer.getHeight();

        if (engine.isSelectingDifficulty()) {
            renderDifficultySelection(renderer, screenW, screenH, engine);
            return;
        }

        int boardBoxW = 29;
        int boardBoxH = 15;
        int sidebarW = 32;
        int totalW = boardBoxW + 2 + sidebarW;

        int startX = Math.max(1, (screenW - totalW) / 2);
        int startY = Math.max(1, (screenH - boardBoxH - 4) / 2);

        renderer.drawAsciiBox(startX, startY, boardBoxW, boardBoxH, "=== TIC-TAC-TOE ===", GameColor.BRIGHT_CYAN);
        ParticleField.render(renderer, startX + 1, startY + 1, boardBoxW - 2, boardBoxH - 2, frameCounter / 6);
        renderBoardGrid(renderer, startX + 3, startY + 2, engine);

        GameColor statusColor = switch (engine.getResult()) {
            case X_WINS -> GameColor.BRIGHT_CYAN;
            case O_WINS -> GameColor.MAGENTA;
            case DRAW -> GameColor.YELLOW;
            case IN_PROGRESS -> GameColor.BRIGHT_GREEN;
        };
        renderer.drawText(startX, startY + boardBoxH + 1, engine.getStatusMessage(), statusColor);

        if (startX + boardBoxW + 2 + sidebarW <= screenW) {
            int sideX = startX + boardBoxW + 2;
            renderer.drawAsciiBox(sideX, startY, sidebarW, 8, " MATCH STATS ", GameColor.BRIGHT_GREEN);
            String modeLabel = engine.getMode() == GameMode.HUMAN_VS_COMPUTER
                    ? "vs AI (" + engine.getDifficulty().getLabel() + ")"
                    : "Human vs Human";
            renderer.drawText(sideX + 2, startY + 2, "MODE   : " + modeLabel, GameColor.BRIGHT_CYAN);
            renderer.drawText(sideX + 2, startY + 3, "X WINS : " + engine.getXWins(), GameColor.BRIGHT_CYAN);
            renderer.drawText(sideX + 2, startY + 4, "O WINS : " + engine.getOWins(), GameColor.MAGENTA);
            renderer.drawText(sideX + 2, startY + 5, "DRAWS  : " + engine.getDraws(), GameColor.YELLOW);
            renderer.drawText(sideX + 2, startY + 6, "PLAYED : " + engine.getMatchesPlayed(), GameColor.WHITE);

            renderer.drawAsciiBox(sideX, startY + 9, sidebarW, 7, " CONTROLS ", GameColor.DIM_CYAN);
            renderer.drawText(sideX + 2, startY + 11, "[Arrows/WASD] Move Cursor", GameColor.WHITE);
            renderer.drawText(sideX + 2, startY + 12, "[Enter/Space] Place Mark", GameColor.WHITE);
            renderer.drawText(sideX + 2, startY + 13, "[R] Rematch  [P] Pause", GameColor.WHITE);
            renderer.drawText(sideX + 2, startY + 14, "[Esc / Q]    Exit to Menu", GameColor.WHITE);
        }

        if (engine.isPaused() && !engine.getResult().isTerminal()) {
            int modalW = 32;
            int modalX = Math.max(1, (screenW - modalW) / 2);
            int modalY = Math.max(1, (screenH - 5) / 2);
            renderer.drawAsciiBox(modalX, modalY, modalW, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(modalX + 2, modalY + 2, "[P] Resume   [Esc] Exit", GameColor.WHITE);
        } else if (engine.getResult().isTerminal()) {
            renderer.drawText(startX, startY + boardBoxH + 2,
                    "[R] Rematch   [Enter / Esc / Q] Return to Launcher", GameColor.GRAY);
        }
    }

    private void renderBoardGrid(GameRenderer renderer, int x, int y, TicTacToeEngine engine) {
        TicTacToeBoard board = engine.getBoard();
        for (int r = 0; r < TicTacToeBoard.SIZE; r++) {
            int cellY = y + r * 4;
            for (int c = 0; c < TicTacToeBoard.SIZE; c++) {
                int cellX = x + c * 8;
                Cell cell = board.getCell(r, c);
                boolean isCursor = !engine.getResult().isTerminal()
                        && r == engine.getCursorRow()
                        && c == engine.getCursorCol();

                if (cell == Cell.X) {
                    X_SPRITE.render(renderer, cellX + 1, cellY);
                } else if (cell == Cell.O) {
                    O_SPRITE.render(renderer, cellX + 1, cellY);
                } else {
                    renderer.drawChar(cellX + 2, cellY + 1, isCursor ? '*' : '.', isCursor ? GameColor.YELLOW : GameColor.DIM_BLUE);
                }

                if (isCursor) {
                    renderer.drawChar(cellX, cellY, '[', GameColor.BRIGHT_GREEN);
                    renderer.drawChar(cellX + 4, cellY, ']', GameColor.BRIGHT_GREEN);
                    renderer.drawChar(cellX, cellY + 2, '[', GameColor.BRIGHT_GREEN);
                    renderer.drawChar(cellX + 4, cellY + 2, ']', GameColor.BRIGHT_GREEN);
                }

                if (c < TicTacToeBoard.SIZE - 1) {
                    renderer.drawChar(cellX + 6, cellY, '|', GameColor.DIM_CYAN);
                    renderer.drawChar(cellX + 6, cellY + 1, '|', GameColor.DIM_CYAN);
                    renderer.drawChar(cellX + 6, cellY + 2, '|', GameColor.DIM_CYAN);
                }
            }
            if (r < TicTacToeBoard.SIZE - 1) {
                renderer.drawText(x, cellY + 3, "------+-------+------", GameColor.DIM_CYAN);
            }
        }
    }

    private void renderDifficultySelection(
            GameRenderer renderer,
            int screenW,
            int screenH,
            TicTacToeEngine engine
    ) {
        int modalW = Math.min(58, screenW - 4);
        int modalH = 12;
        int modalX = Math.max(1, (screenW - modalW) / 2);
        int modalY = Math.max(1, (screenH - modalH) / 2);

        renderer.drawAsciiBox(modalX, modalY, modalW, modalH, " SELECT AI DIFFICULTY ", GameColor.BRIGHT_CYAN);
        renderer.drawText(modalX + 3, modalY + 2, "Choose computer opponent strength:", GameColor.WHITE);

        Difficulty[] values = Difficulty.values();
        for (int i = 0; i < values.length; i++) {
            int row = modalY + 4 + i * 2;
            boolean selected = (i == engine.getSelectedDifficultyIndex());
            String prefix = selected ? "> " : "  ";
            GameColor color = selected ? GameColor.BRIGHT_GREEN : GameColor.GRAY;
            renderer.drawText(modalX + 3, row, prefix + values[i].getLabel() + " - " + values[i].getDescription(), color);
        }

        renderer.drawText(modalX + 3, modalY + modalH - 2, "[Up/Down] Choose  [Enter] Start Match  [Esc] Back", GameColor.BRIGHT_CYAN);
    }
}
