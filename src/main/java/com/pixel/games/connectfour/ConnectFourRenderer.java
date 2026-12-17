package com.pixel.games.connectfour;

import com.pixel.engine.GameColor;
import com.pixel.engine.GameMode;
import com.pixel.engine.GameRenderer;
import com.pixel.engine.ascii.ParticleField;

/**
 * Neon ASCII arcade renderer for Connect Four with multi-color tokens and pure ASCII board.
 */
public class ConnectFourRenderer {

    private long frameCounter = 0;

    public void render(GameRenderer renderer, ConnectFourEngine engine) {
        frameCounter++;
        int screenW = renderer.getWidth();
        int screenH = renderer.getHeight();

        if (engine.isSelectingDifficulty()) {
            renderDifficultySelection(renderer, screenW, screenH, engine);
            return;
        }

        int boardBoxW = 31;
        int boardBoxH = 15;
        int sideW = 30;

        int startX = Math.max(1, (screenW - (boardBoxW + 2 + sideW)) / 2);
        int startY = Math.max(1, (screenH - boardBoxH - 4) / 2);

        // Column selector indicator above board
        for (int c = 0; c < ConnectFourBoard.COLS; c++) {
            int cx = startX + 2 + c * 4;
            if (c == engine.getSelectedColumn() && !engine.getResult().isTerminal()) {
                GameColor colColor = engine.getCurrentPlayer() == ConnectFourPlayer.ONE ? GameColor.RED : GameColor.YELLOW;
                renderer.drawText(cx, startY, "vVv", colColor);
            } else {
                renderer.drawText(cx + 1, startY, String.valueOf(c + 1), GameColor.DIM_CYAN);
            }
        }

        renderer.drawAsciiBox(startX, startY + 1, boardBoxW, boardBoxH, "=== CONNECT FOUR ===", GameColor.BRIGHT_CYAN);
        ParticleField.render(renderer, startX + 1, startY + 2, boardBoxW - 2, boardBoxH - 2, frameCounter / 6);

        ConnectFourBoard board = engine.getBoard();

        for (int r = 0; r < ConnectFourBoard.ROWS; r++) {
            int rowY = startY + 3 + r * 2;
            for (int c = 0; c < ConnectFourBoard.COLS; c++) {
                int cellX = startX + 2 + c * 4;
                ConnectFourPlayer cell = board.getCell(r, c);
                if (cell == ConnectFourPlayer.ONE) {
                    renderer.drawChar(cellX, rowY, '(', GameColor.ORANGE);
                    renderer.drawChar(cellX + 1, rowY, 'O', GameColor.RED);
                    renderer.drawChar(cellX + 2, rowY, ')', GameColor.ORANGE);
                } else if (cell == ConnectFourPlayer.TWO) {
                    renderer.drawChar(cellX, rowY, '(', GameColor.WHITE);
                    renderer.drawChar(cellX + 1, rowY, '@', GameColor.YELLOW);
                    renderer.drawChar(cellX + 2, rowY, ')', GameColor.WHITE);
                } else {
                    GameColor dotColor = (c == engine.getSelectedColumn()) ? GameColor.BRIGHT_CYAN : GameColor.DIM_BLUE;
                    renderer.drawChar(cellX + 1, rowY, '.', dotColor);
                }
            }
        }

        GameColor statusColor = switch (engine.getResult()) {
            case PLAYER_ONE_WINS -> GameColor.RED;
            case PLAYER_TWO_WINS -> GameColor.YELLOW;
            case DRAW -> GameColor.BRIGHT_CYAN;
            case IN_PROGRESS -> GameColor.BRIGHT_GREEN;
        };
        renderer.drawText(startX, startY + boardBoxH + 2, engine.getStatusMessage(), statusColor);

        if (startX + boardBoxW + 2 + sideW <= screenW) {
            int sx = startX + boardBoxW + 2;
            renderer.drawAsciiBox(sx, startY + 1, sideW, 7, " SCOREBOARD ", GameColor.BRIGHT_GREEN);
            String modeText = engine.getMode() == GameMode.HUMAN_VS_COMPUTER
                    ? "vs AI (" + engine.getDifficulty().getLabel() + ")"
                    : "Human vs Human";
            renderer.drawText(sx + 2, startY + 3, "MODE  : " + modeText, GameColor.BRIGHT_CYAN);
            renderer.drawText(sx + 2, startY + 4, "P1 (O): " + engine.getP1Wins(), GameColor.RED);
            renderer.drawText(sx + 2, startY + 5, "P2 (@): " + engine.getP2Wins(), GameColor.YELLOW);
            renderer.drawText(sx + 2, startY + 6, "DRAWS : " + engine.getDraws(), GameColor.WHITE);

            renderer.drawAsciiBox(sx, startY + 9, sideW, 7, " CONTROLS ", GameColor.DIM_CYAN);
            renderer.drawText(sx + 2, startY + 11, "[<-/-> or A/D] Column", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 12, "[Enter/Space]  Drop", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 13, "[R] Rematch    [P] Pause", GameColor.WHITE);
            renderer.drawText(sx + 2, startY + 14, "[Esc / Q]      Exit", GameColor.WHITE);
        }

        if (engine.isPaused() && !engine.getResult().isTerminal()) {
            int mx = Math.max(1, (screenW - 32) / 2);
            int my = Math.max(1, (screenH - 5) / 2);
            renderer.drawAsciiBox(mx, my, 32, 5, " PAUSED ", GameColor.YELLOW);
            renderer.drawText(mx + 2, my + 2, "[P] Resume   [Esc] Exit", GameColor.WHITE);
        } else if (engine.getResult().isTerminal()) {
            renderer.drawText(startX, startY + boardBoxH + 3,
                    "[R] Rematch   [Enter / Esc] Return to Launcher", GameColor.GRAY);
        }
    }

    private void renderDifficultySelection(
            GameRenderer renderer,
            int screenW,
            int screenH,
            ConnectFourEngine engine
    ) {
        int mw = Math.min(56, screenW - 4);
        int mh = 12;
        int mx = Math.max(1, (screenW - mw) / 2);
        int my = Math.max(1, (screenH - mh) / 2);

        renderer.drawAsciiBox(mx, my, mw, mh, " SELECT AI DIFFICULTY ", GameColor.BRIGHT_CYAN);
        renderer.drawText(mx + 3, my + 2, "Choose computer opponent strength:", GameColor.WHITE);

        Difficulty[] values = Difficulty.values();
        for (int i = 0; i < values.length; i++) {
            boolean sel = (i == engine.getSelectedDifficultyIndex());
            renderer.drawText(mx + 3, my + 4 + i * 2,
                    (sel ? "> " : "  ") + values[i].getLabel() + " - " + values[i].getDescription(),
                    sel ? GameColor.BRIGHT_GREEN : GameColor.GRAY);
        }
        renderer.drawText(mx + 3, my + mh - 2, "[Up/Down] Choose  [Enter] Start  [Esc] Back", GameColor.BRIGHT_CYAN);
    }
}
