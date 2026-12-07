package ui.game.component;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

import javafx.application.Platform;

class FxTestSupport {

    private static boolean started = false;

    private FxTestSupport() {
    }

    static synchronized void startToolkit() throws InterruptedException {
        if (started) {
            return;
        }

        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            Platform.runLater(latch::countDown);
        }

        latch.await();
        started = true;
    }

    static void runAndWait(Runnable action)
            throws InterruptedException, ExecutionException {

        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }

        FutureTask<Void> task = new FutureTask<>(() -> {
            action.run();
            return null;
        });

        Platform.runLater(task);
        task.get();
    }
}
