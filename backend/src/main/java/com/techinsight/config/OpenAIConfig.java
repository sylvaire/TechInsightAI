package com.techinsight.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.theokanning.openai.OpenAiApi;
import com.theokanning.openai.OpenAiService;
import com.theokanning.openai.client.OpenAiHttpClient;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.jackson.JacksonConverterFactory;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

/**
 * OpenAI 配置 - 支持第三方接口
 *
 * @author TechInsight Team
 */
@Configuration
public class OpenAIConfig {

    @Value("${spring.openai.api-key}")
    private String apiKey;

    @Value("${spring.openai.base-url}")
    private String baseUrl;

    @Value("${spring.openai.timeout}")
    private Duration timeout;

    @Value("${spring.openai.max-retries}")
    private int maxRetries;

    @Value("${spring.openai.model}")
    private String model;

    @Value("${spring.openai.proxy.enabled}")
    private boolean proxyEnabled;

    @Value("${spring.openai.proxy.host}")
    private String proxyHost;

    @Value("${spring.openai.proxy.port}")
    private int proxyPort;

    @Value("${spring.openai.proxy.username}")
    private String proxyUsername;

    @Value("${spring.openai.proxy.password}")
    private String proxyPassword;

    @Value("${spring.openai.connection-pool.max-idle-connections}")
    private int maxIdleConnections;

    @Value("${spring.openai.connection-pool.keep-alive-duration}")
    private Duration keepAliveDuration;

    @Value("${spring.openai.third-party.is-azure}")
    private boolean isAzure;

    @Value("${spring.openai.third-party.azure.api-version}")
    private String azureApiVersion;

    @Value("${spring.openai.third-party.azure.resource-name}")
    private String azureResourceName;

    @Value("${spring.openai.third-party.azure.deployment-name}")
    private String azureDeploymentName;

    @Value("${spring.openai.third-party.is-custom}")
    private boolean isCustom;

    @Value("${spring.openai.third-party.custom.api-version-path}")
    private String customApiVersionPath;

    @Value("${spring.openai.third-party.custom.include-model-in-url}")
    private boolean includeModelInUrl;

    /**
     * 创建自定义 OkHttpClient Builder
     */
    private OkHttpClient.Builder createHttpClientBuilder() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .readTimeout(timeout)
                .writeTimeout(timeout)
                .connectTimeout(timeout)
                .retryOnConnectionFailure(true)
                .connectionPool(new okhttp3.ConnectionPool(
                        maxIdleConnections,
                        keepAliveDuration.toMillis(),
                        TimeUnit.MILLISECONDS
                ));

        // 添加代理配置
        if (proxyEnabled && !proxyHost.isEmpty()) {
            Proxy proxy = new Proxy(Proxy.Type.HTTP,
                    new InetSocketAddress(proxyHost, proxyPort));
            builder.proxy(proxy);

            // 如果有代理认证信息
            if (!proxyUsername.isEmpty() && !proxyPassword.isEmpty()) {
                builder.proxyAuthenticator((route, response) -> {
                    String credential = okhttp3.Credentials.basic(proxyUsername, proxyPassword);
                    return response.request().newBuilder()
                            .header("Proxy-Authorization", credential)
                            .build();
                });
            }
        }

        // 添加认证拦截器
        builder.addInterceptor(chain -> {
            // 如果是 Azure OpenAI，使用不同的认证方式
            if (isAzure && !azureResourceName.isEmpty()) {
                return chain.proceed(chain.request().newBuilder()
                        .addHeader("api-key", apiKey)
                        .addHeader("Content-Type", "application/json")
                        .build());
            } else {
                return chain.proceed(chain.request().newBuilder()
                        .addHeader("Authorization", "Bearer " + apiKey)
                        .addHeader("Content-Type", "application/json")
                        .build());
            }
        });

        // 在开发环境下启用详细日志
        if (System.getenv("SPRING_PROFILES_ACTIVE") != null &&
            System.getenv("SPRING_PROFILES_ACTIVE").contains("dev")) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            builder.addInterceptor(loggingInterceptor);
        }

        return builder;
    }

    /**
     * 创建 OkHttpClient
     */
    private OkHttpClient createOkHttpClient() {
        return createHttpClientBuilder().build();
    }

    /**
     * 创建 OpenAI 服务 Bean
     */
    @Bean
    @Primary
    public OpenAiService openAiService(ObjectMapper objectMapper) {
        OkHttpClient client = createOkHttpClient();

        // 根据第三方接口类型调整 Base URL
        String adjustedBaseUrl = adjustBaseUrl();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(adjustedBaseUrl)
                .client(client)
                .addConverterFactory(JacksonConverterFactory.create(objectMapper))
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .build();

        OpenAiApi openAiApi = retrofit.create(OpenAiApi.class);
        return new OpenAiService(openAiApi);
    }

    /**
     * 创建 OpenAiApi Bean（用于响应式调用）
     */
    @Bean
    public OpenAiApi openAiApi(ObjectMapper objectMapper) {
        OkHttpClient client = createOkHttpClient();

        // 根据第三方接口类型调整 Base URL
        String adjustedBaseUrl = adjustBaseUrl();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(adjustedBaseUrl)
                .client(client)
                .addConverterFactory(JacksonConverterFactory.create(objectMapper))
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .build();

        return retrofit.create(OpenAiApi.class);
    }

    /**
     * 调整 Base URL 以适配不同第三方接口
     */
    private String adjustBaseUrl() {
        // 如果是 Azure OpenAI
        if (isAzure && !azureResourceName.isEmpty()) {
            // Azure 的 Base URL 格式需要包含资源名和部署名
            String base = "https://" + azureResourceName + ".openai.azure.com/";
            return base + "openai/deployments/" + azureDeploymentName + "/";
        }

        // 如果是自定义第三方接口
        if (isCustom && !customApiVersionPath.isEmpty()) {
            // 确保 Base URL 以 / 结尾
            String url = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
            // 移除可能的版本路径前缀，避免重复
            url = url.replace(customApiVersionPath + "/", "").replace(customApiVersionPath, "");
            return url;
        }

        // 默认返回原始 Base URL
        return baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    }

    /**
     * 获取当前配置的模型名称
     */
    @Bean
    public String openAiModel() {
        // Azure OpenAI 使用 deployment-name 作为模型名
        if (isAzure && !azureDeploymentName.isEmpty()) {
            return azureDeploymentName;
        }
        return model;
    }

    /**
     * 检查是否为 Azure OpenAI
     */
    @Bean
    public boolean isAzureOpenAi() {
        return isAzure;
    }

    /**
     * 检查是否为自定义第三方接口
     */
    @Bean
    public boolean isCustomOpenAi() {
        return isCustom;
    }

    /**
     * 获取第三方接口配置信息
     */
    @Bean
    public Map<String, Object> openAiConfigInfo() {
        Map<String, Object> config = new HashMap<>();
        config.put("baseUrl", adjustBaseUrl());
        config.put("model", openAiModel());
        config.put("isAzure", isAzure);
        config.put("isCustom", isCustom);
        config.put("timeout", timeout.toMillis());
        config.put("maxRetries", maxRetries);

        if (isAzure) {
            Map<String, String> azureConfig = new HashMap<>();
            azureConfig.put("apiVersion", azureApiVersion);
            azureConfig.put("resourceName", azureResourceName);
            azureConfig.put("deploymentName", azureDeploymentName);
            config.put("azureConfig", azureConfig);
        }

        if (isCustom) {
            Map<String, Object> customConfig = new HashMap<>();
            customConfig.put("apiVersionPath", customApiVersionPath);
            customConfig.put("includeModelInUrl", includeModelInUrl);
            config.put("customConfig", customConfig);
        }

        return config;
    }
}
