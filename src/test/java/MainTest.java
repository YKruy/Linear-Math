import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {

    @Test
    void mainPrintsMatrixAndItsDeterminant() {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setOut(original);
        }

        // Разные ОС используют разные разделители строк, поэтому приводим к \n.
        String output = buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");

        assertEquals("[7.0, 3.0, 8.0]\n"
                + "[12.0, 0.0, 2.0]\n"
                + "[4.0, 5.0, 5.0]\n"
                + "\n"          // println добавляет перевод строки после toString()
                + "254.0\n", output);
    }
}
