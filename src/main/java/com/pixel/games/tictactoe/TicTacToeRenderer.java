package com.pixel.games.tictactoe;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRenderer;

/**
 * Renders Tic-Tac-Toe difficulty selection, 3x3 board, match stats, and overlays via GameRenderer.
 */
public class TicTacToeRenderer {

    public void render(GameRenderer renderer, TicTacToeEngine engine) {
        int screenW = renderer.getWidth();
        int screenH = renderer.getHeight();

        if (engine.isSelectingDifficulty()) {
            renderDifficultySelection(renderer, screenW, screenH, engine);
            return;
        }

        int boardBoxW = 29;
        int boardBoxH = 13;
        int sidebarW = 32;
        int totalW = boardBoxW + 2 + sidebarW;

        int startX = Math.max(1, (screenW - totalW) / 2);
        int startY = Math.max(1, (screenH - boardBoxH - 4) / 2);

        renderer.drawBox(startX, startY, boardBoxW, boardBoxH, " TIC-TAC-TOE ", GameColor.BRIGHT_CYAN);
        renderBoardGrid(renderer, startX + 4, startY + 2, engine);

        // Status banner below board
        GameColor statusColor = switch (engine.getResult()) {
            case X_WINS -> GameColor.BRIGHT_GREEN;
            case O_WINS -> GameColor.RED;
            case DRAW -> GameColor.YELLOW;
            case IN_PROGRESS -> GameColor.BRIGHT_CYAN;
        };
        renderer.drawText(startX, startY + boardBoxH + 1, engine.getStatusMessage(), statusColor);

        // Sidebar with stats & controls
        if (startX + boardBoxW + 2 + sidebarW <= screenW) {
            int sideX = startX + boardBoxW + 2;
            renderer.drawBox(sideX, startY, sidebarW, 8, " MATCH STATS ", GameColor.BRIGHT_GREEN);
            String modeLabel = engine.getMode() == GameMode.HUMAN_VS_COMPUTER
                    ? "vs AI (" + engine.getDifficulty().getLabel() + ")"
                    : "Human vs Human";
            renderer.drawText(sideX + 2, startY + 2, "Mode    : " + modeLabel, GameColor.CYAN);
            renderer.drawText(sideX + 2, startY + 3, "X Wins  : " + engine.getXWins(), GameColor.BRIGHT_GREEN);
            renderer.drawText(sideX + 2, startY + 4, "O Wins  : " + engine.getOWins(), GameColor.RED);
            renderer.drawText(sideX + 2, startY + 5, "Draws   : " + engine.getDraws(), GameColor.YELLOW);
            renderer.drawText(sideX + 2, startY + 6, "Played  : " + engine.getMatchesPlayed(), GameColor.WHITE);

            renderer.drawBox(sideX, startY + 9, sidebarW, 7, " CONTROLS ", GameColor.GRAY);
            renderer.drawText(sideX + 2, startY + 11, "[Arrows/WASD] Move Cursor", GameColor.WHITE);
            renderer.drawText(sideX + 2, startY + 12, "[Enter/Space] Place Mark", GameColor.WHITE);
            renderer.drawText(sideX + 2, startY + 13, "[R] Rematch  [P] Pause", GameColor.WHITE);
            renderer.drawText(sideX + 2, startY + 14, "[Esc / Q]    Exit to Menu", GameColor.WHITE);
        }

        if (engine.isPaused() && !engine.getResult().isTerminal()) {
            int modalW = 32;
            int modalX = Math.max(1, (screenW - modalW) / 2);
            int modalY = Math.max(1, (screenH - 5) / 2);
            renderer.drawBox(modalX, modalY, modalW, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(modalX + 2, modalY + 2, "[P] Resume   [Esc] Exit", GameColor.WHITE);
        } else if (engine.getResult().isTerminal()) {
            renderer.drawText(startX, startY + boardBoxH + 2,
                    "[R] Rematch   [Enter / Esc / Q] Return to Launcher", GameColor.GRAY);
        }
    }

    private void renderBoardGrid(GameRenderer renderer, int x, int y, TicTacToeEngine engine) {
        TicTacToeBoard board = engine.getBoard();
        for (int r = 0; r < TicTacToeBoard.SIZE; r++) {
            int cellY = y + r * 3;
            for (int c = 0; c < TicTacToeBoard.SIZE; c++) {
                int cellX = x + c * 7;
                Cell cell = board.getCell(r, c);
                boolean isCursor = !engine.getResult().isTerminal()
                        && r == engine.getCursorRow()
                        && c == engine.getCursorCol();

                String symbol = cell.getSymbol();
                GameColor fg = switch (cell) {
                    case X -> GameColor.BRIGHT_GREEN;
                    case O -> GameColor.RED;
                    case EMPTY -> GameColor.GRAY;
                };

                if (isCursor) {
                    renderer.drawText(cellX, cellY, "[", GameColor.BRIGHT_CYAN);
                    renderer.drawText(cellX + 2, cellY, symbol, fg);
                    renderer.drawText(cellX + 4, cellY, "]", GameColor.BRIGHT_CYAN);
                } else {
                    renderer.drawText(cellX + 2, cellY, symbol, fg);
                }

                if (c < TicTacToeBoard.SIZE - 1) {
                    renderer.drawText(cellX + 5, cellY, "│", GameColor.GRAY);
                }
            }
            if (r < TicTacToeBoard.SIZE - 1) {
                renderer.drawText(x, cellY + 1, "─────┼──────┼──────", GameColor.GRAY);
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

        renderer.drawBox(modalX, modalY, modalW, modalH, " SELECT AI DIFFICULTY ", GameColor.BRIGHT_CYAN);
        renderer.drawText(modalX + 3, modalY + 2, "Choose computer opponent strength:", GameColor.WHITE);

        Difficulty[] values = Difficulty.values();
        for (int i = 0; i < values.length; i++) {
            int row = modalY + 4 + i * 2;
            boolean selected = (i == engine.getSelectedDifficultyIndex());
            String prefix = selected ? "▸ " : "  ";
            GameColor color = selected ? GameColor.BRIGHT_GREEN : GameColor.GRAY;
            renderer.drawText(modalX + 3, row, prefix + values[i].getLabel() + " — " + values[i].getDescription(), color);
        }

        renderer.drawText(modalX + 3, modalY + modalH - 2, "[↑↓] Choose  [Enter] Start Match  [Esc] Back", GameColor.CYAN);
    }
}
