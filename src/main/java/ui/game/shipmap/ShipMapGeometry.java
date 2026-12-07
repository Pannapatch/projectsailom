package ui.game.shipmap;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

/** วาดรูปทรงคงที่ของแผนผังยาน ได้แก่ ตัวยาน ทางเดิน และศูนย์กลาง */
public final class ShipMapGeometry {

    /** ความกว้างทางเดิน (พิกเซล) */
    private static final double CORRIDOR_WIDTH = 18.0;
    private static final Color CORRIDOR_FILL = Color.rgb(105, 112, 122, 0.42);
    private static final Color CORRIDOR_STROKE = Color.rgb(220, 235, 245, 0.82);
    /** ป้องกันการสร้างอ็อบเจกต์ของคลาสยูทิลิตี */
    private ShipMapGeometry() {}

    /**
     * วาดตัวยาน ทางเดิน และศูนย์กลางลงในพื้นที่วาด
     *
     * @param drawing พื้นที่วาด
     */
    public static void drawOn(Pane drawing) {
        drawHull(drawing);
        drawCorridors(drawing);
        drawHub(drawing);
    }

    /**
     * กำหนดพื้นที่วาด
     *
     * @param drawing พื้นที่วาด
     */
    private static void drawHull(Pane drawing) {
        Polygon hull = new Polygon(42, 265, 115, 105, 265, 42, 790, 42, 930, 145, 965, 300, 895, 485, 760, 545, 230, 545, 95, 465, 42, 350);
        hull.setFill(Color.rgb(15, 20, 20, 0.50));
        hull.setStroke(Color.rgb(255, 255, 255, 0.82));
        hull.setStrokeWidth(1.5);
        drawing.getChildren().add(hull);
    }

    /**
     * กำหนดพื้นที่วาด
     *
     * @param drawing พื้นที่วาด
     */
    private static void drawCorridors(Pane drawing) {
        addCorridor(drawing, new double[][]{{390, 205}, {555, 205}, {555, 235}, {640, 235}, {640, 365}, {555, 365}, {555, 395}, {390, 395}, {390, 365}, {345, 365}, {345, 235}, {390, 235}, {390, 205}});
        addCorridor(drawing, new double[][]{{285, 280}, {320, 280}, {320, 260}, {345, 260}});
        addCorridor(drawing, new double[][]{{485, 180}, {485, 205}});
        addCorridor(drawing, new double[][]{{700, 215}, {675, 215}, {675, 250}, {640, 250}});
        addCorridor(drawing, new double[][]{{690, 420}, {665, 420}, {665, 350}, {640, 350}});
        addCorridor(drawing, new double[][]{{485, 405}, {485, 395}});
        addCorridor(drawing, new double[][]{{270, 435}, {310, 435}, {310, 350}, {345, 350}});
    }

    /**
     * กำหนดพื้นที่วาด
     *
     * @param drawing พื้นที่วาด
     * @param points จุดของเส้นทางเดิน
     */
    private static void addCorridor(Pane drawing, double[][] points) {
        if (points == null || points.length < 2) return;
        double half = CORRIDOR_WIDTH / 2.0;
        Shape corridor = null;
        for (int i = 0; i < points.length - 1; i++) {

            double x1 = points[i][0];
            double y1 = points[i][1];
            double x2 = points[i + 1][0];
            double y2 = points[i + 1][1];

            double dx = x2 - x1;
            double dy = y2 - y1;

            double length = Math.hypot(dx, dy);

            if (length < 0.001) continue;

            double nx = -dy / length;
            double ny = dx / length;

            double startX = x1 - (dx / length) * half;
            double startY = y1 - (dy / length) * half;

            double endX = x2 + (dx / length) * half;
            double endY = y2 + (dy / length) * half;

            Polygon segment = new Polygon(
                    startX + nx * half, startY + ny * half,
                    endX + nx * half, endY + ny * half,
                    endX - nx * half, endY - ny * half,
                    startX - nx * half, startY - ny * half
            );

            if (corridor == null) corridor = segment;
            else corridor = Shape.union(corridor, segment);
        }

        if (corridor == null) return;
        corridor.setFill(CORRIDOR_FILL);
        corridor.setStroke(CORRIDOR_STROKE);
        corridor.setStrokeWidth(1.2);
        drawing.getChildren().add(corridor);
    }

    /**
     * กำหนดพื้นที่วาด
     *
     * @param drawing พื้นที่วาด
     */
    private static void drawHub(Pane drawing) {
        Rectangle hub = new Rectangle(480, 290, 10, 10);
        hub.setFill(Color.rgb(255, 255, 255, 0.92));
        hub.setStroke(Color.WHITE);
        hub.setStrokeWidth(1);
        drawing.getChildren().add(hub);
    }
}
