package com.rota.facil.files.business.helpers;
import com.rota.facil.files.http.exceptions.InvalidFileException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import static org.junit.jupiter.api.Assertions.*;
class ValidatePDFHelperTest {
    private final ValidatePDFHelper helper = new ValidatePDFHelper();
    @Test void shouldAcceptValidContentType() {
        assertDoesNotThrow(() -> helper.execute(new MockMultipartFile("file", "sample", "application/pdf", new byte[]{1})));
    }
    @Test void shouldRejectNullFile() {
        assertThrows(InvalidFileException.class, () -> helper.execute(null));
    }
    @Test void shouldRejectEmptyFile() {
        assertThrows(InvalidFileException.class, () -> helper.execute(new MockMultipartFile("file", "sample", "application/pdf", new byte[0])));
    }
    @Test void shouldRejectMissingContentType() {
        assertThrows(InvalidFileException.class, () -> helper.execute(new MockMultipartFile("file", "sample", null, new byte[]{1})));
    }
    @Test void shouldRejectInvalidContentType() {
        assertThrows(InvalidFileException.class, () -> helper.execute(new MockMultipartFile("file", "sample", "text/plain", new byte[]{1})));
    }
}
