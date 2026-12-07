package ui.game.shipmap;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShipMapRoomLayoutTest {

    @Test
    void shouldReturnSixRoomPositions() {
        double[][] positions = ShipMapRoomLayout.getPositions();

        assertEquals(6, positions.length);
    }

    @Test
    void eachPositionShouldContainFourValues() {
        double[][] positions = ShipMapRoomLayout.getPositions();

        for (double[] position : positions) {
            assertEquals(4, position.length);
        }
    }

    @Test
    void shouldReturnExpectedRoomPositions() {
        double[][] expected = {
                {65, 215, 220, 130},
                {390, 70, 190, 110},
                {700, 155, 210, 120},
                {690, 360, 210, 120},
                {390, 405, 190, 100},
                {80, 390, 190, 90}
        };

        double[][] actual = ShipMapRoomLayout.getPositions();

        assertArrayEquals(expected, actual);
    }

    @Test
    void shouldReturnIndependentArrayOnEachCall() {
        double[][] first = ShipMapRoomLayout.getPositions();
        double[][] second = ShipMapRoomLayout.getPositions();

        first[0][0] = -100;

        assertEquals(65, second[0][0]);
    }

    @Test
    void allRoomDimensionsShouldBePositive() {
        double[][] positions = ShipMapRoomLayout.getPositions();

        for (double[] position : positions) {
            assertTrue(position[2] > 0, "Room width must be positive");
            assertTrue(position[3] > 0, "Room height must be positive");
        }
    }
}
