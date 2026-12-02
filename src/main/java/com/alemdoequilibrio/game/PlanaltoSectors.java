package com.alemdoequilibrio.game;

import java.util.List;
import static com.alemdoequilibrio.game.PlanaltoFieldMechanics.*;

/** Contrato do cenário: regiões em pixels do mundo e vetores na escala de marcha. */
public final class PlanaltoSectors {
    private PlanaltoSectors() {}

    public static final List<Sector> ALL = List.of(
            eastbound(Id.FIELD_1, 800, 1500, new Vector(0.8, 0)),
            eastbound(Id.FIELD_2, 1420, 1500, new Vector(-0.8, 0)),
            eastbound(Id.FIELD_3, 2020, 1500, new Vector(0.6, -0.5), new Vector(-0.6, -0.5)));

    private static Sector eastbound(Id id, double x, double y, Vector... fields) {
        return new Sector(id, new Region(x, y, 50, 160), new Region(x, y, 360, 160),
                new Region(x + 310, y + 30, 50, 100), new Vector(x + 400, y + 80),
                List.of(fields));
    }
}
