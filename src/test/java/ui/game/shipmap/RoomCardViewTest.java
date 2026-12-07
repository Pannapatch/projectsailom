package ui.game.shipmap;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import model.Room;
import model.RoomStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;

import static org.junit.jupiter.api.Assertions.*;

class RoomCardViewTest {

    @BeforeAll
    static void startJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            Platform.runLater(latch::countDown);
        }

        latch.await();
    }

    private void runOnFxThread(Runnable action) throws Exception {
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

    private Room createRoom() {
        return new Room("Test Room", 4, 120) {};
    }

    @Test
    void shouldCreateRoomCardWithCorrectRoom() throws Exception {
        runOnFxThread(() -> {
            Room room = createRoom();

            RoomCardView card = new RoomCardView(
                    room, 65, 215, 220, 130,
                    r -> "02:00",
                    null, null, null
            );

            assertSame(room, card.getRoom());
        });
    }

    @Test
    void shouldReturnCorrectMapPositionAndDimensions() throws Exception {
        runOnFxThread(() -> {
            RoomCardView card = new RoomCardView(
                    createRoom(), 65, 215, 220, 130,
                    r -> "02:00",
                    null, null, null
            );

            assertEquals(65, card.getMapX());
            assertEquals(215, card.getMapY());
            assertEquals(220, card.getCardWidth());
            assertEquals(130, card.getCardHeight());

            assertEquals(65, card.getLayoutX());
            assertEquals(215, card.getLayoutY());
        });
    }

    @Test
    void shouldDisplayRoomNameAndCrewCount() throws Exception {
        runOnFxThread(() -> {
            RoomCardView card = new RoomCardView(
                    createRoom(), 0, 0, 220, 130,
                    r -> "02:00",
                    null, null, null
            );

            VBox content = (VBox) card.getChildren().get(1);

            Label nameLabel = (Label) content.getChildren().get(0);
            Label crewLabel = (Label) content.getChildren().get(2);

            assertEquals("TEST ROOM", nameLabel.getText());
            assertEquals("4 CREW MEMBERS", crewLabel.getText());
        });
    }

    @Test
    void shouldDisplayTimerFromFormatter() throws Exception {
        runOnFxThread(() -> {
            RoomCardView card = new RoomCardView(
                    createRoom(), 0, 0, 220, 130,
                    r -> "01:45",
                    null, null, null
            );

            VBox content = (VBox) card.getChildren().get(1);
            Label timerLabel = (Label) content.getChildren().get(1);

            assertEquals("01:45", timerLabel.getText());
        });
    }

    @Test
    void shouldDisplaySecureStatusInitially() throws Exception {
        runOnFxThread(() -> {
            RoomCardView card = new RoomCardView(
                    createRoom(), 0, 0, 220, 130,
                    r -> "02:00",
                    null, null, null
            );

            VBox content = (VBox) card.getChildren().get(1);
            Label statusLabel = (Label) content.getChildren().get(3);

            assertEquals("SECURE", statusLabel.getText());
        });
    }

    @Test
    void shouldUpdateAppearanceWhenRoomBecomesCritical() throws Exception {
        runOnFxThread(() -> {
            Room room = createRoom();

            RoomCardView card = new RoomCardView(
                    room, 0, 0, 220, 130,
                    r -> "00:30",
                    null, null, null
            );

            room.update(120);
            assertEquals(RoomStatus.CRITICAL, room.getStatus());

            card.updateAppearance();

            VBox content = (VBox) card.getChildren().get(1);
            Label statusLabel = (Label) content.getChildren().get(3);
            Label timerLabel = (Label) content.getChildren().get(1);

            assertEquals("CRITICAL", statusLabel.getText());
            assertEquals("00:30", timerLabel.getText());
        });
    }

    @Test
    void shouldUpdateTimerWhenAppearanceIsRefreshed() throws Exception {
        runOnFxThread(() -> {
            Room room = createRoom();

            RoomCardView card = new RoomCardView(
                    room, 0, 0, 220, 130,
                    r -> "01:30",
                    null, null, null
            );

            VBox content = (VBox) card.getChildren().get(1);
            Label timerLabel = (Label) content.getChildren().get(1);

            card.updateAppearance();

            assertEquals("01:30", timerLabel.getText());
        });
    }

    @Test
    void shouldCreateOutlineRectangle() throws Exception {
        runOnFxThread(() -> {
            RoomCardView card = new RoomCardView(
                    createRoom(), 0, 0, 220, 130,
                    r -> "02:00",
                    null, null, null
            );

            assertInstanceOf(
                    Rectangle.class,
                    card.getChildren().get(0)
            );
        });
    }
}
