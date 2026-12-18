package com.minishop.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Representa a configuração de informações sobre a loja.
 *
 * <p>
 * As informações são lidas de um arquivo <code>config.properties</code>, na raíz do projeto.
 * </p>
 *
 * <p>
 * Essa classe usa o padrão <strong>Singleton</strong>
 * </p>
 *
 * @author rafaelsantiagosilva
 * @version 1.0
 * @see <a href="https://refactoring.guru/pt-br/design-patterns/singleton">Singleton - Refactoring.Guru</>
 * @since 1.0
 */
public class StoreConfig {
    private static final String DEFAULT_RESOURCE = "/config.properties";
    private static Properties props;

    private StoreConfig(Properties props) {
        this.props = props;
    }

    public static class Holder {
        public static final StoreConfig INSTANCE = fromResource(DEFAULT_RESOURCE);
    }

    public static StoreConfig getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * @param resource Caminho para o arquivo
     *                 {@return uma instância de StoreConfig }
     */
    static StoreConfig fromResource(String resource) {
        try (InputStream in = StoreConfig.class.getResourceAsStream(resource)) {
            if (in == null) throw new IllegalStateException(resource + " não encontrado no classpath");
            return fromStream(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao fechar " + resource, e);
        }
    }

    /**
     * @param in Stream de leitura -- do arquivo config.properties
     *           {@return uma instância de StoreConfig }
     */
    static StoreConfig fromStream(InputStream in) {
        try {
            Properties props = new Properties();
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return new StoreConfig(props);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao ler as configurações", e);
        }
    }

    public String get(String key) {
        return props.getProperty(key);
    }

    public String get(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }

    public String getRequired(String key) {
        String value = props.getProperty(key);
        if (value == null) {
            throw new IllegalStateException("Propriedade obrigatória ausente: " + key);
        }
        return value;
    }
}
