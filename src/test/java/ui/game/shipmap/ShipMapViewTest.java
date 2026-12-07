package ui.game.shipmap;

import javafx.application.Platform;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import manager.GameManager;
import model.Room;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ShipMapViewTest {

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

    private ShipMapView createView(
            GameManager manager,
            java.util.function.Consumer<Room> openRoom,
            AtomicBoolean blocked
    ) {
        return new ShipMapView(
                manager,
                openRoom,
                blocked::get,
                room -> "01:30"
        );
    }

    @Test
    void shouldCreateRoomCardsForAllGameRooms() throws Exception {
        runOnFxThread(() -> {
            GameManager manager = new GameManager();

            ShipMapView view = createView(
                    manager,
                    room -> {},
                    new AtomicBoolean(false)
            );

            assertEquals(6, manager.getRooms().size());

            for (Room room : manager.getRooms()) {
                assertNotNull(view.getRoomCard(room));
            }
        });
    }

    @Test
    void shouldReturnCorrectCardForEachRoom() throws Exception {
        runOnFxThread(() -> {
            GameManager manager = new GameManager();

            ShipMapView view = createView(
                    manager,
                    room -> {},
                    new AtomicBoolean(false)
            );

            for (Room room : manager.getRooms()) {
                RoomCardView card = view.getRoomCard(room);

                assertNotNull(card);
                assertSame(room, card.getRoom());
            }
        });
    }

    @Test
    void shouldReturnNullForRoomNotOnMap() throws Exception {
        runOnFxThread(() -> {
            GameManager manager = new GameManager();

            ShipMapView view = createView(
                    manager,
                    room -> {},
                    new AtomicBoolean(false)
            );

            Room unknownRoom = new Room("Unknown Room", 2, 100) {};

            assertNull(view.getRoomCard(unknownRoom));
        });
    }

    @Test
    void shouldNotOpenRoomWhenInteractionIsBlocked() throws Exception {
        runOnFxThread(() -> {
            GameManager manager = new GameManager();
            AtomicBoolean blocked = new AtomicBoolean(true);
            AtomicBoolean opened = new AtomicBoolean(false);

            ShipMapView view = createView(
                    manager,
                    room -> opened.set(true),
                    blocked
            );

            RoomCardView card = view.getRoomCard(manager.getRooms().get(0));

            fireClick(card);

            assertFalse(opened.get());
        });
    }

    @Test
    void shouldOpenRoomWhenInteractionIsNotBlocked() throws Exception {
        runOnFxThread(() -> {
            GameManager manager = new GameManager();
            AtomicReference<Room> openedRoom = new AtomicReference<>();
            AtomicBoolean blocked = new AtomicBoolean(false);

            ShipMapView view = createView(
                    manager,
                    openedRoom::set,
                    blocked
            );

            Room expectedRoom = manager.getRooms().get(0);
            RoomCardView card = view.getRoomCard(expectedRoom);

            fireClick(card);

            assertSame(expectedRoom, openedRoom.get());
        });
    }

    @Test
    void shouldRespectUpdatedInteractionBlockedState() throws Exception {
        runOnFxThread(() -> {
            GameManager manager = new GameManager();
            AtomicBoolean blocked = new AtomicBoolean(true);
            AtomicReference<Room> openedRoom = new AtomicReference<>();

            ShipMapView view = createView(
                    manager,
                    openedRoom::set,
                    blocked
            );

            Room room = manager.getRooms().get(0);
            RoomCardView card = view.getRoomCard(room);

            fireClick(card);
            assertNull(openedRoom.get());

            blocked.set(false);
            fireClick(card);

            assertSame(room, openedRoom.get());
        });
    }

    @Test
    void shouldUpdateRoomCardsWithoutRemovingThem() throws Exception {
        runOnFxThread(() -> {
            GameManager manager = new GameManager();

            ShipMapView view = createView(
                    manager,
                    room -> {},
                    new AtomicBoolean(false)
            );

            view.updateRooms();

            for (Room room : manager.getRooms()) {
                assertNotNull(view.getRoomCard(room));
            }
        });
    }

    private void fireClick(RoomCardView card) {
        MouseEvent event = new MouseEvent(
                MouseEvent.MOUSE_CLICKED,
                10, 10,
                10, 10,
                MouseButton.PRIMARY,
                1,
                false, false, false, false,
                true, false, false,
                false, false, false,
                null
        );

        card.getOnMouseClicked().handle(event);
    }
}
