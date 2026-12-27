package com.aurum.effect;

import java.util.ArrayList;
import java.util.List;

/**
 * Precomputed, mirrored local-space wing skeleton and feather points.
 * Coordinates: +X is the wearer's right, +Y is up, +Z is behind the body.
 */
public final class WingGeometry {
    public record Point(double x, double y, double z, int layer, boolean accent) {}

    private static final List<Point> POINTS = build();

    private WingGeometry() {}

    /** A cached immutable point list; no geometry is rebuilt per render tick. */
    public static List<Point> points() {
        return POINTS;
    }

    private static List<Point> build() {
        List<Point> points = new ArrayList<>(64);

        // Main wing bone, mirrored around the spine.
        for (int i = 0; i <= 8; i++) {
            double t = i / 8.0;
            double x = 0.12 + 1.08 * t;
            double y = 0.10 + 0.58 * Math.sin(t * Math.PI * 0.72);
            double z = 0.04 + 0.30 * Math.sin(t * Math.PI);
            addMirrored(points, x, y, z, 0, i == 8);
        }

        // Primary flight feathers fan outward and backward from the curved bone.
        for (int feather = 0; feather < 7; feather++) {
            double anchor = 0.16 + feather * 0.125;
            double rootX = 0.12 + 1.08 * anchor;
            double rootY = 0.10 + 0.58 * Math.sin(anchor * Math.PI * 0.72);
            double rootZ = 0.04 + 0.30 * Math.sin(anchor * Math.PI);
            double length = 0.40 + feather * 0.075;

            for (int segment = 1; segment <= 4; segment++) {
                double t = segment / 4.0;
                double x = rootX + length * t;
                double y = rootY + 0.18 * t + 0.10 * t * t;
                double z = rootZ + (0.42 + feather * 0.025) * t + 0.10 * Math.sin(t * Math.PI);
                addMirrored(points, x, y, z, 1 + feather % 2, segment == 4 && feather % 3 == 0);
            }
        }

        // Short coverts form a softer inner layer and visually connect the bone.
        for (int feather = 0; feather < 5; feather++) {
            double t = feather / 4.0;
            double x = 0.18 + 0.70 * t;
            double y = 0.16 + 0.34 * t;
            double z = 0.02 + 0.18 * t;
            addMirrored(points, x, y, z, 2, false);
        }
        return List.copyOf(points);
    }

    private static void addMirrored(List<Point> points, double x, double y, double z,
                                    int layer, boolean accent) {
        points.add(new Point(-x, y, z, layer, accent));
        points.add(new Point(x, y, z, layer, accent));
    }
}
