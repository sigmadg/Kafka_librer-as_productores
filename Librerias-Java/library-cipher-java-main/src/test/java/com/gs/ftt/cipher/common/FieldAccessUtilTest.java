package com.gs.ftt.cipher.common;

import com.gs.ftt.cipher.exception.CryptoException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import com.gs.ftt.cipher.exception.FieldAccessError;
import java.lang.reflect.Member;
import java.lang.reflect.Method;


@ExtendWith(MockitoExtension.class)
public class FieldAccessUtilTest {

  @Test
  public void testAccess() throws NoSuchFieldException {
    ObjetoCTest prueba = new ObjetoCTest();
    Field notAccesableField = ObjetoCTest.class.getDeclaredField("notAccesable");
    Assertions.assertThatExceptionOfType(CryptoException.class).isThrownBy(
            ()-> FieldAccessUtil.getFieldValue(notAccesableField, prueba)
    );
  }

  @Test
  public void testSetAccess() throws NoSuchFieldException {
    ObjetoCTest prueba = new ObjetoCTest();
    Field notAccesableField = ObjetoCTest.class.getDeclaredField("notAccesable");
    Assertions.assertThatExceptionOfType(CryptoException.class).isThrownBy(
            ()->FieldAccessUtil.setField(notAccesableField, prueba, "")
    );
  }

  @Test
  public void testAccessPrivate() throws NoSuchFieldException {
    ObjetoDTest prueba = new ObjetoDTest();
    Field notAccesableField = ObjetoDTest.class.getDeclaredField("fakeAccesable");

    Assertions.assertThatExceptionOfType(CryptoException.class).isThrownBy(
            ()->FieldAccessUtil.getFieldValue(notAccesableField, prueba)
    );
  }

  @Test
  public void testSetAccessPrivate() throws NoSuchFieldException {
    ObjetoDTest prueba = new ObjetoDTest();
    Field notAccesableField = ObjetoDTest.class.getDeclaredField("fakeAccesable");
    Assertions.assertThatExceptionOfType(CryptoException.class).isThrownBy(
            ()->FieldAccessUtil.setField(notAccesableField, prueba, "")
    );
  }

  //catch(CryptoException e)..
  @Test
  void testArrayContentsEqPrivate() throws Exception {
    Method method = FieldAccessUtil.class.getDeclaredMethod("arrayContentsEq", Object[].class, Object[].class);
    method.setAccessible(true); // hace accesible el método privado

    Object[] a1 = {1, 2};
    Object[] a2 = {1, 2};
    Boolean result = (Boolean) method.invoke(null, (Object) a1, (Object) a2);
    Assertions.assertThat(result).isTrue();

    Object[] b1 = {1};
    Object[] b2 = {2};
    result = (Boolean) method.invoke(null, (Object) b1, (Object) b2);
    Assertions.assertThat(result).isFalse();
  }

  @Test
  void testCheckBothEmptyPrivate() throws Exception {
    Method method = FieldAccessUtil.class.getDeclaredMethod("checkBothEmpty", Object[].class, Object[].class);
    method.setAccessible(true);

    Object[] empty = {};
    Object[] notEmpty = {1};

    Boolean result = (Boolean) method.invoke(null, (Object) empty, (Object) empty);
    Assertions.assertThat(result).isTrue();

    result = (Boolean) method.invoke(null, (Object) empty, (Object) notEmpty);
    Assertions.assertThat(result).isFalse();
  }

  @Test
  void testInvokeSetterPrivateThrowsFieldAccessError() throws Exception {
    Method method = FieldAccessUtil.class.getDeclaredMethod(
            "invokeSetter", Object.class, String.class, String.class, String.class
    );
    method.setAccessible(true);
    Object obj = new Object();
    Assertions.assertThatExceptionOfType(Exception.class)
            .isThrownBy(() -> method.invoke(null, obj, "value", "setFake", "fakeField"));
  }

  // 1.- Forzar InvocationTargetException en reflexionExceptionTreatment
  @Test
  void testInvocationTargetExceptionInGetter() throws NoSuchFieldException {
    Member field = Dummy.class.getDeclaredField("failGetter");
    Dummy dummy = new Dummy();

    Assertions.assertThatExceptionOfType(CryptoException.class)
            .isThrownBy(() -> FieldAccessUtil.getFieldValue(field, dummy))
            .withMessageContaining("Error al ejecutar el getter del campo");
  }

  // 4.- Cubrir condición (res == null || res.getReturnType().isAssignableFrom(m.getReturnType()))
  @Test
  void testSearchMethodsAssignableReturnType() throws Exception {
    Method search = FieldAccessUtil.class.getDeclaredMethod(
            "searchMethods", Object.class, String.class, Class[][].class
    );
    search.setAccessible(true);
    Class<?>[][] paramTypes = new Class[][] { { String.class } };
    Method result = (Method) search.invoke(null, new WithOverloadedSetter(), "setValue", paramTypes);
    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.getName()).isEqualTo("setValue");
  }

  // 5.- Probar arrayContentsEq con checkBothEmpty
  @Test
  void testArrayContentsEqBothEmpty() throws Exception {
    Method arrayEq = FieldAccessUtil.class.getDeclaredMethod(
            "arrayContentsEq", Object[].class, Object[].class
    );
    arrayEq.setAccessible(true);
    Boolean result = (Boolean) arrayEq.invoke(null, (Object) new Object[]{}, (Object) new Object[]{});
    Assertions.assertThat(result).isTrue();
  }

  // 6.- Probar arrayContentsEq con diferentes tamaños
  @Test
  void testArrayContentsEqDifferentLengths() throws Exception {
    Method arrayEq = FieldAccessUtil.class.getDeclaredMethod(
            "arrayContentsEq", Object[].class, Object[].class
    );
    arrayEq.setAccessible(true);
    Boolean result = (Boolean) arrayEq.invoke(null, (Object) new Object[]{1}, (Object) new Object[]{1,2});
    Assertions.assertThat(result).isFalse();
  }

  static class Dummy {
    private String failGetter;

    public String getFailGetter() {
      throw new RuntimeException("Forzando InvocationTargetException");
    }
  }

  static class PrivateDummy {

    private String secret;
    private String getSecret() { return "hidden"; }
    private void setSecret(String s) { this.secret = s; }
  }

  static class WithOverloadedSetter {
    public Number setValue(String s) { return 1; }
    public Integer setValue(CharSequence s) { return 2; }
  }

  //---else if (causeType == ilegalAccessException)
  @Test
  void testIllegalAccessExceptionInGetter() {
    ReflexionMethodInvoke<Object> callback = () -> {
      throw new FieldAccessError(new IllegalAccessException("no access"));
    };
    Assertions.assertThatExceptionOfType(CryptoException.class)
            .isThrownBy(() -> FieldAccessUtil.reflexionExceptionTreatment(callback, "secret", "getSecret"))
            .withMessageContaining("El getter del campo secret no es accesible");
  }

  @Test
  void testSearchMethodsCoversAssignableReturnType() throws Exception {
    Method search = FieldAccessUtil.class.getDeclaredMethod(
            "searchMethods", Object.class, String.class, Class[][].class
    );
    search.setAccessible(true);
    Class<?>[][] paramTypes = new Class[][] { { String.class }, { CharSequence.class } };
    Method result = (Method) search.invoke(null, new WithOverloadedSetter(), "setValue", paramTypes);
    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.getReturnType()).isEqualTo(Integer.class); // debe elegir el más específico
  }

  //---
  @Test
  void testInvokeSetterCatchesInvocationTargetException() throws Exception {
    Method method = FieldAccessUtil.class.getDeclaredMethod(
            "invokeSetter", Object.class, String.class, String.class, String.class
    );
    method.setAccessible(true);
    class SetterThrows {
      @SuppressWarnings("unused")
      public void setSecret(String value) {
        throw new RuntimeException("boom");
      }
    }
    SetterThrows obj = new SetterThrows();
    Throwable thrown = Assertions.catchThrowable(() ->
            method.invoke(null, obj, "value", "setSecret", "secret")
    );
    Assertions.assertThat(thrown)
            .isInstanceOf(InvocationTargetException.class)
            .hasCauseInstanceOf(FieldAccessError.class);
  }

  @Test
  void testSearchMethodsResNullPath() throws Exception {
    Method search = FieldAccessUtil.class.getDeclaredMethod(
            "searchMethods", Object.class, String.class, Class[][].class
    );
    search.setAccessible(true);
    class Simple {
      @SuppressWarnings("unused")
      public void setName(String s) {}
    }
    Class<?>[][] paramTypes = new Class[][]{{String.class}};
    Method result = (Method) search.invoke(null, new Simple(), "setName", paramTypes);
    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.getName()).isEqualTo("setName");
  }

  //&& (res == null || res.getReturnType().isAssignableFrom(m.getReturnType()))) {....
  // res == null
  @Test
  void testSearchMethodsWhenResIsNull() throws Exception {
    Method search = FieldAccessUtil.class.getDeclaredMethod(
            "searchMethods", Object.class, String.class, Class[][].class
    );
    search.setAccessible(true);
    class Simple {
      @SuppressWarnings("unused")
      public void setName(String s) {}
    }
    Class<?>[][] paramTypes = new Class[][] { { String.class } };
    Method result = (Method) search.invoke(null, new Simple(), "setName", paramTypes);
    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.getName()).isEqualTo("setName");
  }

  // res != null y res.getReturnType().isAssignableFrom(m.getReturnType())
  @Test
  void testSearchMethodsWhenReturnTypeIsAssignable() throws Exception {
    Method search = FieldAccessUtil.class.getDeclaredMethod(
            "searchMethods", Object.class, String.class, Class[][].class
    );
    search.setAccessible(true);
    Class<?>[][] paramTypes = new Class[][] { { String.class }, { CharSequence.class } };
    Method result = (Method) search.invoke(null, new WithOverloadedSetter(), "setValue", paramTypes);
    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.getReturnType()).isEqualTo(Integer.class);
  }

  //
  @Test
  void testSearchMethodsAssignableReturnTypeFullCoverage() throws Exception {
    Method search = FieldAccessUtil.class.getDeclaredMethod(
            "searchMethods", Object.class, String.class, Class[][].class
    );
    search.setAccessible(true);

    class Overloaded {
      public Number setValue(String s) { return 1; }
      public Integer setValue(CharSequence s) { return 2; }
    }

    Class<?>[][] paramTypes = new Class[][] { { String.class }, { CharSequence.class } };
    Method result = (Method) search.invoke(null, new Overloaded(), "setValue", paramTypes);

    Assertions.assertThat(result).isNotNull();
    // El resultado debe ser Integer (más específico), así se ejecuta la rama del OR
    Assertions.assertThat(result.getReturnType()).isEqualTo(Integer.class);
  }

}
