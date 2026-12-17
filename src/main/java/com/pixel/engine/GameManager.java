package com.pixel.engine;

import org.springframework.stereotype.Service;

import java.util.function.Consumer;

/**
 * Central coordinator for game sessions, lifecycle transitions, input forwarding, and cleanup.
 */
@Service
public class GameManager {

    private final GameRegistry gameRegistry;

    public GameManager(GameRegistry gameRegistry) {
        this.gameRegistry = gameRegistry;
    }

    public GameSession createAndStartSession(
            String gameId,
            GameMode mode,
            GameRenderer renderer,
            String themeName
    ) {
        return createAndStartSession(gameId, mode, renderer, themeName, report -> {});
    }

    public GameSession createAndStartSession(
            String gameId,
            GameMode mode,
            GameRenderer renderer,
            String themeName,
            Consumer<GameOutcomeReport> resultConsumer
    ) {
        ArcadeGame game = gameRegistry.findById(gameId)
                .orElseThrow(() -> new GameEngineException("Game not found in registry: " + gameId));

        GameSession session = new GameSession(game, mode);
        GameContext context = new GameContext(
                session.getSessionId(),
                mode,
                renderer,
                themeName,
                () -> finishSession(session),
                session::requestExit,
                resultConsumer
        );
        session.setContext(context);

        game.initialize(context);
        session.transitionTo(GameState.INITIALIZED);
        session.transitionTo(GameState.RUNNING);
        return session;
    }

    public void runInteractiveSession(
            String gameId,
            GameMode mode,
            GameRenderer renderer,
            GameInputSource inputSource,
            String themeName
    ) {
        runInteractiveSession(gameId, mode, renderer, inputSource, themeName, report -> {});
    }

    public void runInteractiveSession(
            String gameId,
            GameMode mode,
            GameRenderer renderer,
            GameInputSource inputSource,
            String themeName,
            Consumer<GameOutcomeReport> resultConsumer
    ) {
        GameSession session = createAndStartSession(gameId, mode, renderer, themeName, resultConsumer);
        GameLoop loop = new GameLoop(session, renderer, inputSource, this::handleInput);

        try {
            loop.start();
            loop.awaitCompletion();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            loop.stop();
            shutdownSession(session);
        }
    }

    public boolean handleInput(GameSession session, GameInput input) {
        if (session == null || input == null) {
            return false;
        }
        GameState state = session.getState();
        if (state == GameState.SHUTDOWN) {
            return false;
        }

        if (input.key() == GameInput.Key.ESCAPE || input.key() == GameInput.Key.Q) {
            session.requestExit();
            return true;
        }

        if (input.key() == GameInput.Key.P) {
            if (state == GameState.RUNNING) {
                pauseSession(session);
                return true;
            }
            if (state == GameState.PAUSED) {
                resumeSession(session);
                return true;
            }
        }

        if (input.key() == GameInput.Key.R && (state == GameState.PAUSED || state == GameState.FINISHED)) {
            restartSession(session);
            return true;
        }

        if (state == GameState.RUNNING) {
            session.getGame().handleInput(input);
            return true;
        }

        if (state == GameState.FINISHED && input.key() == GameInput.Key.ENTER) {
            session.requestExit();
            return true;
        }

        return false;
    }

    public void pauseSession(GameSession session) {
        if (session.getState() == GameState.RUNNING) {
            session.transitionTo(GameState.PAUSED);
            session.getGame().pause();
        }
    }

    public void resumeSession(GameSession session) {
        if (session.getState() == GameState.PAUSED) {
            session.getGame().resume();
            session.transitionTo(GameState.RUNNING);
        }
    }

    public void restartSession(GameSession session) {
        GameState state = session.getState();
        if (state == GameState.RUNNING || state == GameState.PAUSED || state == GameState.FINISHED) {
            session.transitionTo(GameState.INITIALIZED);
            session.getGame().initialize(session.getContext());
            session.transitionTo(GameState.RUNNING);
        } else {
            throw new GameEngineException("Cannot restart session from state: " + state);
        }
    }

    public void finishSession(GameSession session) {
        GameState state = session.getState();
        if (state == GameState.RUNNING || state == GameState.PAUSED) {
            session.transitionTo(GameState.FINISHED);
        }
    }

    public void shutdownSession(GameSession session) {
        if (session == null) {
            return;
        }
        if (session.getState() != GameState.SHUTDOWN) {
            try {
                session.getGame().shutdown();
            } finally {
                session.transitionTo(GameState.SHUTDOWN);
            }
        }
    }
}
