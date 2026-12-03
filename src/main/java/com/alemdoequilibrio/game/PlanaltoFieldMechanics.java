package com.alemdoequilibrio.game;

import java.util.List;

/** Coordenadas do centro da colisão em pixels do mundo. +x leste, +y sul. */
public final class PlanaltoFieldMechanics {
    public enum Id { FIELD_1, FIELD_2, FIELD_3 }

    public record Vector(double x, double y) {
        public Vector {
            // Canonicaliza zero: não existe sentido físico para uma componente nula.
            if (x == 0.0) x = 0.0;
            if (y == 0.0) y = 0.0;
        }
        public Vector times(double scale) { return new Vector(x * scale, y * scale); }
        double dot(Vector other) { return x * other.x + y * other.y; }
    }

    public record Region(double x, double y, double width, double height) {
        public boolean contains(double px, double py) {
            return px >= x && px <= x + width && py >= y && py <= y + height;
        }

        public Vector center() { return new Vector(x + width / 2, y + height / 2); }
    }

    /** safeCenter é a posição de retomada após concluir o setor. */
    public record Sector(Id id, Region entry, Region active, Region arrival,
                         Vector safeCenter, List<Vector> fields) {
        public Sector { fields = List.copyOf(fields); }

        public Vector force(ChargeType charge) {
            double x = 0, y = 0;
            for (Vector field : fields) {
                x += field.x();
                y += field.y();
            }
            return new Vector(x, y).times(charge.getSignValue());
        }
    }

    /** Campo local, independentemente da etapa de progresso. */
    public static Vector localForce(List<Sector> sectors, ChargeType charge, double x, double y) {
        double fx = 0, fy = 0;
        for (Sector sector : sectors) {
            if (sector.active().contains(x, y)) {
                Vector force = sector.force(charge);
                fx += force.x();
                fy += force.y();
            }
        }
        return new Vector(fx, fy);
    }

    private boolean entered;
    private double assisted;
    private double frontier;

    public boolean entered() { return entered; }

    public void reset() {
        entered = false;
        assisted = 0;
        frontier = 0;
    }

    /** Recebe as posições reais antes e depois da resolução de colisões. */
    public boolean advance(Sector sector, ChargeType charge, double x, double y,
                           double nextX, double nextY) {
        if (!sector.active.contains(x, y) || !sector.active.contains(nextX, nextY)) {
            reset();
            return false;
        }
        if (sector.entry.contains(x, y)) {
            if (frontier > 0 && !sector.entry.contains(nextX, nextY)) reset();
            entered = true;
        }
        if (!entered) return false;

        Vector start = sector.entry.center();
        Vector end = sector.arrival.center();
        double dx = end.x - start.x, dy = end.y - start.y;
        double length = Math.hypot(dx, dy);
        Vector axis = new Vector(dx / length, dy / length);
        double position = new Vector(nextX - start.x, nextY - start.y).dot(axis);
        double previous = new Vector(x - start.x, y - start.y).dot(axis);
        if (sector.id == Id.FIELD_3 ? charge == ChargeType.NEUTRAL : sector.force(charge).dot(axis) > 0) {
            assisted += Math.max(0, position - Math.max(frontier, previous));
        }
        frontier = Math.max(frontier, position);
        return sector.arrival.contains(nextX, nextY)
                && assisted >= length * (sector.id == Id.FIELD_3 ? 0.85 : 0.5)
                && (sector.id != Id.FIELD_3 || charge == ChargeType.NEUTRAL);
    }
}
