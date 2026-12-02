package com.alemdoequilibrio.game;

/** Modelo de um sistema isolado de três dispositivos, com cinco prótons cada. */
public final class ChargeBalancePuzzle {
    static final String INTERACTION_ID = "MARA_CHARGE_BALANCE";
    public static final int DEVICE_COUNT = 3;
    private static final int PROTONS = 5;
    private final int[] electrons = new int[DEVICE_COUNT];

    public ChargeBalancePuzzle() {
        reset();
    }

    public void reset() {
        electrons[0] = 2;
        electrons[1] = 10;
        electrons[2] = 3;
    }

    /** Reconstitui o estado final a partir da conclusão persistida no save. */
    void prepareForInspection(boolean alreadyCompleted) {
        if (alreadyCompleted) {
            java.util.Arrays.fill(electrons, PROTONS);
        } else {
            reset();
        }
    }

    public int charge(int device) {
        return PROTONS - electrons[device];
    }

    public int totalCharge() {
        int total = 0;
        for (int i = 0; i < DEVICE_COUNT; i++) {
            total += charge(i);
        }
        return total;
    }

    /** Move exatamente um elétron, sem criar ou destruir partículas. */
    public boolean transferElectron(int origin, int destination) {
        if (origin < 0 || origin >= DEVICE_COUNT
                || destination < 0 || destination >= DEVICE_COUNT
                || origin == destination || electrons[origin] == 0) {
            return false;
        }
        electrons[origin]--;
        electrons[destination]++;
        return true;
    }

    public boolean isBalanced() {
        for (int i = 0; i < DEVICE_COUNT; i++) {
            if (charge(i) != 0) {
                return false;
            }
        }
        return true;
    }
}
