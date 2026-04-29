package com.gs.ftt.cipher.common;

import com.gs.ftt.cipher.algorithms.enums.Algorithm;
import com.gs.ftt.cipher.annotations.Encrypted;
import com.gs.ftt.cipher.exception.CryptoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractMultiCipherToolTest {

    @Mock
    private ManagerFactoryCipher managerFactoryCipher;

    @Mock
    private ObjectCipher objectCipher;

    private AbstractMultiCipherTool cipherTool;

    // Clases de prueba
    static class TestDto {
        @Encrypted(algorithm = Algorithm.FERNET)
        private String encryptedField = "test";

        private String normalField = "normal";

        @Encrypted(algorithm = Algorithm.FERNET)
        private List<String> encryptedStringList = Arrays.asList("item1", "item2");

        @Encrypted(algorithm = Algorithm.FERNET)
        private List<NestedDto> encryptedObjectList = Arrays.asList(new NestedDto());

        // Getters y setters
        public String getEncryptedField() { return encryptedField; }
        public void setEncryptedField(String encryptedField) { this.encryptedField = encryptedField; }
        public String getNormalField() { return normalField; }
        public void setNormalField(String normalField) { this.normalField = normalField; }
        public List<String> getEncryptedStringList() { return encryptedStringList; }
        public void setEncryptedStringList(List<String> encryptedStringList) { this.encryptedStringList = encryptedStringList; }
        public List<NestedDto> getEncryptedObjectList() { return encryptedObjectList; }
        public void setEncryptedObjectList(List<NestedDto> encryptedObjectList) { this.encryptedObjectList = encryptedObjectList; }
    }

    static class NestedDto {
        @Encrypted(algorithm = Algorithm.FERNET)
        private String nestedField = "nested";

        public String getNestedField() { return nestedField; }
        public void setNestedField(String nestedField) { this.nestedField = nestedField; }
    }

    static class EmptyDto {
        @Encrypted(algorithm = Algorithm.FERNET)
        private String emptyField = "";

        public String getEmptyField() { return emptyField; }
        public void setEmptyField(String emptyField) { this.emptyField = emptyField; }
    }

    @BeforeEach
    void setUp() {
        // Implementación concreta mínima para pruebas
        cipherTool = new AbstractMultiCipherTool() {
            @Override
            public <T> void encrypt(T dto) {
                iterateObject(dto);
            }

            @Override
            public <T> void decrypt(T dto) {
                iterateObject(dto);
            }
        };
        cipherTool.managerFactoryCipher = managerFactoryCipher;
    }

    @Test
    void testValidateType_WithEncryptedStringField_ShouldCallCipher() throws Exception {
        // Arrange
        TestDto dto = new TestDto();
        Field field = TestDto.class.getDeclaredField("encryptedField");
        when(managerFactoryCipher.getCipher(Algorithm.FERNET)).thenReturn(objectCipher);

        try (MockedStatic<FieldAccessUtil> utilities = mockStatic(FieldAccessUtil.class)) {
            utilities.when(() -> FieldAccessUtil.getFieldValue(field, dto))
                    .thenReturn("test");

            // Act
            cipherTool.validateType(dto, field);

            // Assert
            verify(managerFactoryCipher).getCipher(Algorithm.FERNET);
            verify(objectCipher).apply(field, dto);
            verify(objectCipher).cleanUp();
        }
    }

    @Test
    void testValidateType_WithNonEncryptedField_ShouldNotCallCipher() throws Exception {
        // Arrange
        TestDto dto = new TestDto();
        Field field = TestDto.class.getDeclaredField("normalField");

        // Act
        cipherTool.validateType(dto, field);

        // Assert
        verifyNoInteractions(managerFactoryCipher);
        verifyNoInteractions(objectCipher);
    }

    @Test
    void testValidateType_WithEmptyString_ShouldNotCallCipher() throws Exception {
        // Arrange
        EmptyDto dto = new EmptyDto();
        Field field = EmptyDto.class.getDeclaredField("emptyField");

        try (MockedStatic<FieldAccessUtil> utilities = mockStatic(FieldAccessUtil.class)) {
            utilities.when(() -> FieldAccessUtil.getFieldValue(field, dto))
                    .thenReturn("");

            // Act
            cipherTool.validateType(dto, field);

            // Assert
            verifyNoInteractions(managerFactoryCipher);
            verifyNoInteractions(objectCipher);
        }
    }

    @Test
    void testValidateType_WithNullString_ShouldNotCallCipher() throws Exception {
        // Arrange
        TestDto dto = new TestDto();
        dto.setEncryptedField(null);
        Field field = TestDto.class.getDeclaredField("encryptedField");

        try (MockedStatic<FieldAccessUtil> utilities = mockStatic(FieldAccessUtil.class)) {
            utilities.when(() -> FieldAccessUtil.getFieldValue(field, dto))
                    .thenReturn(null);

            // Act
            cipherTool.validateType(dto, field);

            // Assert
            verifyNoInteractions(managerFactoryCipher);
            verifyNoInteractions(objectCipher);
        }
    }

    @Test
    void testValidateType_WithEncryptedStringList_ShouldCallCipher() throws Exception {
        // Arrange
        TestDto dto = new TestDto();
        Field field = TestDto.class.getDeclaredField("encryptedStringList");
        List<String> stringList = Arrays.asList("item1", "item2");
        when(managerFactoryCipher.getCipher(Algorithm.FERNET)).thenReturn(objectCipher);
        when(objectCipher.apply("item1")).thenReturn("encrypted1");
        when(objectCipher.apply("item2")).thenReturn("encrypted2");

        try (MockedStatic<FieldAccessUtil> utilities = mockStatic(FieldAccessUtil.class)) {
            utilities.when(() -> FieldAccessUtil.getFieldValue(field, dto))
                    .thenReturn(stringList);

            // Act
            cipherTool.validateType(dto, field);

            // Assert
            verify(managerFactoryCipher).getCipher(Algorithm.FERNET);
            verify(objectCipher).apply("item1");
            verify(objectCipher).apply("item2");
        }
    }

    @Test
    void testValidateType_WithEncryptedObjectList_ShouldIterateObjects() throws Exception {
        // Arrange
        TestDto dto = new TestDto();
        Field field = TestDto.class.getDeclaredField("encryptedObjectList");
        List<NestedDto> objectList = Arrays.asList(new NestedDto());
        when(managerFactoryCipher.getCipher(Algorithm.FERNET)).thenReturn(objectCipher);

        try (MockedStatic<FieldAccessUtil> utilities = mockStatic(FieldAccessUtil.class)) {
            utilities.when(() -> FieldAccessUtil.getFieldValue(field, dto))
                    .thenReturn(objectList);
            utilities.when(() -> FieldAccessUtil.getFieldValue(any(Field.class), any(NestedDto.class)))
                    .thenReturn("nested");

            // Act
            cipherTool.validateType(dto, field);

            // Assert
            verify(managerFactoryCipher, atLeastOnce()).getCipher(Algorithm.FERNET);
        }
    }

    @Test
    void testValidateType_WithCryptoException_ShouldThrowException() throws Exception {
        // Arrange
        TestDto dto = new TestDto();
        Field field = TestDto.class.getDeclaredField("encryptedField");
        when(managerFactoryCipher.getCipher(Algorithm.FERNET)).thenReturn(objectCipher);
        doThrow(new CryptoException("Error de cifrado")).when(objectCipher).apply(field, dto);

        try (MockedStatic<FieldAccessUtil> utilities = mockStatic(FieldAccessUtil.class)) {
            utilities.when(() -> FieldAccessUtil.getFieldValue(field, dto))
                    .thenReturn("test");

            // Act & Assert
            assertThatThrownBy(() -> cipherTool.validateType(dto, field))
                    .isInstanceOf(CryptoException.class)
                    .hasMessage("Error de cifrado");

            verify(objectCipher).cleanUp();
        }
    }

    @Test
    void testIterateObject_WithNullObject_ShouldHandleGracefully() {
        // Act & Assert
        assertThatCode(() -> cipherTool.iterateObject(null))
                .doesNotThrowAnyException();
    }

    @Test
    void testIterateObject_WithValidObject_ShouldProcessAllFields() {
        // Arrange
        TestDto dto = new TestDto();
        when(managerFactoryCipher.getCipher(Algorithm.FERNET)).thenReturn(objectCipher);

        try (MockedStatic<FieldAccessUtil> utilities = mockStatic(FieldAccessUtil.class)) {
            // Mock específico para cada tipo de campo
            utilities.when(() -> FieldAccessUtil.getFieldValue(argThat(field ->
                            field.getName().equals("encryptedField")), eq(dto)))
                    .thenReturn("test");

            utilities.when(() -> FieldAccessUtil.getFieldValue(argThat(field ->
                            field.getName().equals("normalField")), eq(dto)))
                    .thenReturn("normal");

            utilities.when(() -> FieldAccessUtil.getFieldValue(argThat(field ->
                            field.getName().equals("encryptedStringList")), eq(dto)))
                    .thenReturn(Arrays.asList("item1", "item2"));

            utilities.when(() -> FieldAccessUtil.getFieldValue(argThat(field ->
                            field.getName().equals("encryptedObjectList")), eq(dto)))
                    .thenReturn(Arrays.asList(new NestedDto()));

            // Act
            cipherTool.iterateObject(dto);

            // Assert
            verify(managerFactoryCipher, atLeastOnce()).getCipher(Algorithm.FERNET);
        }
    }

    @Test
    void testEncrypt_WithNullObject_ShouldHandleGracefully() {
        // Act & Assert
        assertThatCode(() -> cipherTool.encrypt(null))
                .doesNotThrowAnyException();
    }

    @Test
    void testDecrypt_WithNullObject_ShouldHandleGracefully() {
        // Act & Assert
        assertThatCode(() -> cipherTool.decrypt(null))
                .doesNotThrowAnyException();
    }
}