package com.minishop.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.assertj.core.api.Assertions.*;

@DisplayName("StoreConfig")
public class StoreConfigTest {
    private static final String TEST_RESOURCE = "/testconfig.properties";

    @Nested
    @DisplayName("Singleton")
    class SingletonTests {
        @Test
        @DisplayName("getInstance() always should return the same instance")
        void shouldReturnAlwaysTheSameInstance() {
            StoreConfig a = StoreConfig.getInstance();
            StoreConfig b = StoreConfig.getInstance();

            assertThat(a).isNotNull().isSameAs(b);
        }

        @Test
        @DisplayName("all constructors are private")
        void constructorsShouldBePrivate() {
            Constructor<?>[] constructors = StoreConfig.class.getDeclaredConstructors();

            assertThat(constructors)
                    .isNotEmpty()
                    .allSatisfy(c ->
                            assertThat(Modifier.isPrivate(c.getModifiers()))
                                    .as("constructor %s should be private", c)
                                    .isTrue());
        }
    }

    @Nested
    @DisplayName("File Loading")
    class LoadingTests {

        @Test
        @DisplayName("reads file properties")
        void shouldReadProperties() {
            StoreConfig config = StoreConfig.fromResource(TEST_RESOURCE);

            assertThat(config.get("store.name")).isEqualTo("MiniShop Test");
            assertThat(config.get("shipping.free-threshold")).isEqualTo("200.00");
            assertThat(config.get("order.max-items")).isEqualTo("20");
        }

        @Test
        @DisplayName("returns null for a non-existent key")
        void shouldReturnNullForNonExistentKey() {
            StoreConfig config = StoreConfig.fromResource(TEST_RESOURCE);

            assertThat(config.get("does.not.exist")).isNull();
        }

        @Test
        @DisplayName("get with a default value uses the default when the key is missing")
        void shouldUseDefaultValue() {
            StoreConfig config = StoreConfig.fromResource(TEST_RESOURCE);

            assertThat(config.get("does.not.exist", "default")).isEqualTo("default");
            assertThat(config.get("order.max-items", "100")).isEqualTo("20");
        }

        @Test
        @DisplayName("the actual testconfig.properties file loads without errors")
        void shouldLoadDefaultConfigurationFile() {
            assertThatCode(StoreConfig::getInstance).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Errors")
    class ErrorTests {

        @Test
        @DisplayName("throws IllegalStateException when the file does not exist")
        void shouldThrowExceptionWhenFileDoesNotExist() {
            assertThatThrownBy(() -> StoreConfig.fromResource("/does-not-exist.properties"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("/does-not-exist.properties")
                    .hasMessageContaining("não encontrado");
        }

        @Test
        @DisplayName("wraps read failures in UncheckedIOException")
        void shouldWrapReadFailure() {
            InputStream brokenStream = new InputStream() {
                @Override
                public int read() throws IOException {
                    throw new IOException("disco explodiu 💥");
                }
            };

            assertThatThrownBy(() -> StoreConfig.fromStream(brokenStream))
                    .isInstanceOf(UncheckedIOException.class)
                    .hasMessageContaining("Erro ao ler")
                    .hasCauseInstanceOf(IOException.class);   // the original cause was preserved
        }

        @Test
        @DisplayName("getRequired throws an exception when the key is missing")
        void shouldThrowExceptionWhenRequiredKeyIsMissing() {
            StoreConfig config = StoreConfig.fromResource(TEST_RESOURCE);

            assertThatIllegalStateException()
                    .isThrownBy(() -> config.getRequired("exception.free-threshold"))
                    .withMessage("Propriedade obrigatória ausente: exception.free-threshold");
        }

        @Test
        @DisplayName("getRequired returns the value when the key exists")
        void shouldReturnValueWhenRequiredKeyExists() {
            StoreConfig config = StoreConfig.fromResource(TEST_RESOURCE);

            assertThat(config.getRequired("store.name")).isEqualTo("MiniShop Test");
        }
    }
}
