package pnnh.mcfloatingbackpack.oxygen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

class OxygenOpsTest {
    @Test
    void fillAddsOneUntilCapacity() {
        assertEquals(new OxygenOps.Fill(1, 1), OxygenOps.fill(0, 8));
        assertEquals(new OxygenOps.Fill(8, 0), OxygenOps.fill(8, 8));
        assertEquals(new OxygenOps.Fill(8, 0), OxygenOps.fill(9, 8));
    }

    @Test
    void useRemovesOneWhenAnyRemain() {
        assertEquals(new OxygenOps.Use(0, 0), OxygenOps.use(0));
        assertEquals(new OxygenOps.Use(2, 1), OxygenOps.use(3));
    }

    @Test
    void randomSequencesStayInRange() {
        Random random = new Random(42);
        for (int trial = 0; trial < 100; trial++) {
            int capacity = 8 + random.nextInt(121);
            int amount = 0;
            for (int step = 0; step < 200; step++) {
                if (random.nextBoolean()) {
                    amount = OxygenOps.fill(amount, capacity).next();
                } else {
                    amount = OxygenOps.use(amount).next();
                }
                assertTrue(amount >= 0 && amount <= capacity);
            }
        }
    }
}
