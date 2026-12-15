package edu.course.lab04;

import java.util.HashMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MutableKeyExperimentTest {
    // Намеренно плохая учебная модель: находится только в тестах.
    private static final class MutableKey {
        private int number;

        MutableKey(int number) {
            this.number = number;
        }

        void setNumber(int number) {
            this.number = number;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof MutableKey)) {
                return false;
            }
            MutableKey other = (MutableKey) obj;
            return number == other.number;
        }

        @Override
        public int hashCode() {
            return number;
        }
    }

    @Test
    void changingKeyCanBreakLookupEvenBySameReference() {
        HashMap<MutableKey, String> map = new HashMap<>();
        MutableKey key = new MutableKey(1);
        map.put(key, "Наблюдение");
        assertEquals("Наблюдение", map.get(new MutableKey(1)));

        key.setNumber(2);

        // Запись осталась в map со старым сохранённым хешем.
        assertEquals(1, map.size());
        assertNull(map.get(key));
        assertNull(map.get(new MutableKey(1)));
        assertNull(map.get(new MutableKey(2)));

        // Возврат исходного поля восстанавливает поиск в этом эксперименте.
        key.setNumber(1);
        assertEquals("Наблюдение", map.get(key));
    }
}
