package com.alemdoequilibrio.game;

import com.alemdoequilibrio.core.ElectricPhysics;

/** Distâncias em unidades de d. O fecho mecânico trava quando ambos os pares estão seguros. */
public record CoulombCorridorPuzzle(boolean briefed, int positiveDistance, int negativeDistance) {
    public enum Rail {
        POSITIVE(1e-6), NEGATIVE(-2e-6);

        private final double mobileCharge;

        Rail(double mobileCharge) {
            this.mobileCharge = mobileCharge;
        }

        double forceAt(int distance) {
            return ElectricPhysics.coulombForce(mobileCharge, 1e-6, distance);
        }
    }

    private static final double SAFE_FORCE = Rail.POSITIVE.forceAt(2);

    public CoulombCorridorPuzzle {
        if (positiveDistance < 1 || positiveDistance > 3 || negativeDistance < 1
                || negativeDistance > 3 || (!briefed && (positiveDistance != 1 || negativeDistance != 1))) {
            throw new IllegalArgumentException("Posição inválida nos trilhos de Coulomb.");
        }
    }

    public static CoulombCorridorPuzzle initial() {
        return new CoulombCorridorPuzzle(false, 1, 1);
    }

    int distance(Rail rail) {
        return rail == Rail.POSITIVE ? positiveDistance : negativeDistance;
    }

    boolean isSafe(Rail rail) {
        return rail.forceAt(distance(rail)) <= SAFE_FORCE;
    }

    public boolean stabilized() {
        return briefed && isSafe(Rail.POSITIVE) && isSafe(Rail.NEGATIVE);
    }

    CoulombCorridorPuzzle move(Rail rail, int step) {
        if (step != -1 && step != 1) throw new IllegalArgumentException("Passo inválido.");
        int next = distance(rail) + step;
        if (!briefed || stabilized() || next < 1 || next > 3) return this;
        return rail == Rail.POSITIVE
                ? new CoulombCorridorPuzzle(true, next, negativeDistance)
                : new CoulombCorridorPuzzle(true, positiveDistance, next);
    }
}
