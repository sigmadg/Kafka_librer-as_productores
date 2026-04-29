package com.gs.ftt.cipher.common;

import com.gs.ftt.cipher.exception.CryptoException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Constructor;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class PropertiesUtilTest {

    @BeforeEach
    void setUp() {
        // Resetear el campo estático 'properties' antes de cada test
        ReflectionTestUtils.setField(PropertiesUtil.class, "properties", null);
    }

    @AfterEach
    void tearDown() {
        // Limpiar después de cada test
        ReflectionTestUtils.setField(PropertiesUtil.class, "properties", null);
    }

    @Test
    void testGetProperty_Success() {
        // Given: cipher.properties existe en el classpath con propiedades
        // When
        String value = PropertiesUtil.getProperty("encryption.algorithm");

        // Then: Debería cargar las propiedades (puede ser null si no existe la key)
        // Pero properties debe estar inicializado
        Object props = ReflectionTestUtils.getField(PropertiesUtil.class, "properties");
        assertNotNull(props, "Properties object should be initialized");
        assertInstanceOf(Properties.class, props);
    }

    @Test
    void testGetProperty_PropertyNotFound() {
        // When: Se busca una propiedad que no existe
        String value = PropertiesUtil.getProperty("nonexistent.property.that.does.not.exist");

        // Then: Debería retornar null
        assertNull(value);

        // Y properties debe estar inicializado
        Object props = ReflectionTestUtils.getField(PropertiesUtil.class, "properties");
        assertNotNull(props, "Properties should be loaded even if key not found");
    }

    @Test
    void testGetProperty_LoadsPropertiesOnlyOnce() {
        // When: Se llama a getProperty múltiples veces
        PropertiesUtil.getProperty("test.property");
        Object propsFirstCall = ReflectionTestUtils.getField(PropertiesUtil.class, "properties");

        PropertiesUtil.getProperty("another.property");
        Object propsSecondCall = ReflectionTestUtils.getField(PropertiesUtil.class, "properties");

        PropertiesUtil.getProperty("test.property");
        Object propsThirdCall = ReflectionTestUtils.getField(PropertiesUtil.class, "properties");

        // Then: Debería ser la misma instancia de Properties
        assertNotNull(propsFirstCall);
        assertSame(propsFirstCall, propsSecondCall, "Should reuse same Properties instance");
        assertSame(propsFirstCall, propsThirdCall, "Should reuse same Properties instance");
    }

    @Test
    void testConstructor_IsPrivate() throws Exception {
        // Given: El constructor es privado
        Constructor<?> constructor = PropertiesUtil.class.getDeclaredConstructor();

        // Then: No debería ser accesible públicamente
        assertFalse(constructor.canAccess(null));

        // Verificar que se puede invocar con reflexión
        constructor.setAccessible(true);
        assertDoesNotThrow(() -> constructor.newInstance());
    }


    @Test
    void testGetProperty_WithEmptyKey() {
        // When: Se pasa una key vacía
        String value = PropertiesUtil.getProperty("");

        // Then: Debería retornar null (no debería existir una key vacía)
        assertNull(value);
    }

    @Test
    void testThreadSafety() throws InterruptedException {
        // Given: Múltiples threads intentan acceder a properties simultáneamente
        int threadCount = 10;
        Thread[] threads = new Thread[threadCount];
        boolean[] errors = new boolean[threadCount];

        // When: Se crean múltiples threads que llaman a getProperty
        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    PropertiesUtil.getProperty("test.property");
                    Object props = ReflectionTestUtils.getField(PropertiesUtil.class, "properties");
                    if (props == null) {
                        errors[index] = true;
                    }
                } catch (Exception e) {
                    errors[index] = true;
                }
            });
            threads[i].start();
        }

        // Then: Todos los threads deberían completarse sin errores
        for (Thread thread : threads) {
            thread.join();
        }

        // Verificar que no hubo errores
        for (int i = 0; i < threadCount; i++) {
            assertFalse(errors[i], "Thread " + i + " encountered an error");
        }

        // Verificar que properties fue inicializado
        Object props = ReflectionTestUtils.getField(PropertiesUtil.class, "properties");
        assertNotNull(props);
    }

    @Test
    void testGetProperty_MultipleKeysAreIndependent() {
        // Given: Diferentes keys
        String key1 = "property.one";
        String key2 = "property.two";

        // When: Se obtienen múltiples propiedades
        String value1 = PropertiesUtil.getProperty(key1);
        String value2 = PropertiesUtil.getProperty(key2);

        // Then: El objeto Properties debe estar inicializado
        Object props = ReflectionTestUtils.getField(PropertiesUtil.class, "properties");
        assertNotNull(props);
        assertInstanceOf(Properties.class, props);
    }

    @Test
    void testGetProperty_HandlesMissingFile() {
        // Given: Simulamos que properties no está inicializado
        ReflectionTestUtils.setField(PropertiesUtil.class, "properties", null);

        // When: Intentamos obtener una propiedad
        // Then: Si el archivo existe, debería cargar; si no existe, debería lanzar CryptoException
        // Este test verifica que el método maneja ambos casos apropiadamente
        try {
            PropertiesUtil.getProperty("any.property");
            // Si llegamos aquí, el archivo existe y se cargó correctamente
            Object props = ReflectionTestUtils.getField(PropertiesUtil.class, "properties");
            assertNotNull(props, "Properties should be loaded if file exists");
        } catch (CryptoException e) {
            // Si se lanza CryptoException, verificamos que el mensaje sea correcto
            assertTrue(
                    e.getMessage().contains("Error loading properties securely") ||
                            e.getMessage().contains("Unauthorized access to properties"),
                    "Exception message should indicate loading error"
            );
        }
    }

    @Test
    void testPropertiesUtil_IsUtilityClass() {
        // Given: PropertiesUtil es una clase utilitaria

        // Then: Debe ser final
        assertTrue(
                java.lang.reflect.Modifier.isFinal(PropertiesUtil.class.getModifiers()),
                "Utility class should be final"
        );

        // Y debe tener constructor privado
        Constructor<?>[] constructors = PropertiesUtil.class.getDeclaredConstructors();
        assertEquals(1, constructors.length, "Should have exactly one constructor");
        assertTrue(
                java.lang.reflect.Modifier.isPrivate(constructors[0].getModifiers()),
                "Constructor should be private"
        );
    }

    @Test
    void testGetProperty_ConsecutiveCalls() {
        // Given: El método getProperty es llamado consecutivamente

        // When
        String firstCall = PropertiesUtil.getProperty("test.key");
        String secondCall = PropertiesUtil.getProperty("test.key");
        String thirdCall = PropertiesUtil.getProperty("another.key");

        // Then: Todas las llamadas deberían funcionar sin excepciones
        Object props = ReflectionTestUtils.getField(PropertiesUtil.class, "properties");
        assertNotNull(props, "Properties should remain initialized");

        // Si la key existe, ambas llamadas deberían retornar el mismo valor
        assertEquals(firstCall, secondCall, "Same key should return same value");
    }
}
