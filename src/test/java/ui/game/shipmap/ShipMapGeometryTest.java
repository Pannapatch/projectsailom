package ui.game.shipmap;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShipMapGeometryTest {

    @Test
    void shouldDrawHullCorridorsAndHub() {
        Pane drawing = new Pane();

        ShipMapGeometry.drawOn(drawing);

        // 1 hull + 7 corridors + 1 hub
        assertEquals(9, drawing.getChildren().size());
    }

    @Test
    void shouldDrawHullAsFirstElement() {
        Pane drawing = new Pane();

        ShipMapGeometry.drawOn(drawing);

        assertInstanceOf(Polygon.class, drawing.getChildren().get(0));
    }

    @Test
    void shouldDrawCorridorsAsShapeElements() {
        Pane drawing = new Pane();

        ShipMapGeometry.drawOn(drawing);

        for (int i = 1; i <= 7; i++) {
            assertInstanceOf(
                    Shape.class,
                    drawing.getChildren().get(i)
            );
        }
    }

    @Test
    void shouldDrawHubAsLastElement() {
        Pane drawing = new Pane();

        ShipMapGeometry.drawOn(drawing);

        assertInstanceOf(
                Rectangle.class,
                drawing.getChildren().get(8)
        );
    }

    @Test
    void shouldAppendGeometryWhenDrawnMoreThanOnce() {
        Pane drawing = new Pane();

        ShipMapGeometry.drawOn(drawing);
        ShipMapGeometry.drawOn(drawing);

        assertEquals(18, drawing.getChildren().size());
    }
}
