package com.aurum.effect;

import java.util.List;

/** Dependency-free geometry invariants. */
public final class WingGeometryTest {
    private WingGeometryTest() {}

    public static void run() {
        List<WingGeometry.Point> points = WingGeometry.points();
        assert points.size() >= 50 : "wing must contain a skeleton and layered feathers";
        assert points == WingGeometry.points() : "geometry must be cached, not rebuilt";
        for (int i = 0; i < points.size(); i += 2) {
            WingGeometry.Point left = points.get(i);
            WingGeometry.Point right = points.get(i + 1);
            assert left.x() == -right.x() : "left/right wing must be mirrored";
            assert left.y() == right.y();
            assert left.z() == right.z();
        }
        assert points.stream().anyMatch(WingGeometry.Point::accent) : "outer tips need accents";
        assert points.stream().map(WingGeometry.Point::layer).distinct().count() >= 3
                : "wing must have multiple feather layers";
    }
}
